package tn.wasselni.payment.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.ws.context.MessageContext;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.soap.SoapHeader;
import org.springframework.ws.soap.SoapHeaderElement;
import org.springframework.ws.soap.SoapMessage;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.namespace.QName;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMResult;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Iterator;
import java.util.Locale;

/**
 * Securite WS-Security (profil UsernameToken, mot de passe en clair) : chaque requete SOAP doit
 * porter un en-tete wsse:Security / wsse:UsernameToken avec les identifiants du service appelant.
 * Sans en-tete valide, la requete est rejetee par une SOAP Fault avant d'atteindre l'endpoint.
 *
 * Le WSDL reste public. En production, ce mecanisme doit etre combine avec TLS (HTTPS) car le
 * mot de passe circule en clair ; pour du digest/signature, utiliser Wss4jSecurityInterceptor.
 */
@Slf4j
@Component
public class UsernameTokenInterceptor implements EndpointInterceptor {

    public static final String WSSE_NS =
        "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd";
    private static final QName SECURITY = new QName(WSSE_NS, "Security");

    private final boolean enabled;
    private final String expectedUsername;
    private final String expectedPassword;

    public UsernameTokenInterceptor(@Value("${payment.security.enabled}") boolean enabled,
                                    @Value("${payment.security.username}") String expectedUsername,
                                    @Value("${payment.security.password}") String expectedPassword) {
        this.enabled = enabled;
        this.expectedUsername = expectedUsername;
        this.expectedPassword = expectedPassword;
    }

    @Override
    public boolean handleRequest(MessageContext messageContext, Object endpoint) throws Exception {
        if (!enabled) {
            return true;
        }
        if (isAuthenticated((SoapMessage) messageContext.getRequest())) {
            return true;
        }
        log.warn("Requete SOAP rejetee : en-tete WS-Security absent ou invalide");
        SoapMessage response = (SoapMessage) messageContext.getResponse();
        response.getSoapBody().addClientOrSenderFault(
            "Authentification WS-Security requise ou invalide", Locale.FRENCH);
        return false;   // stoppe la chaine : l'endpoint n'est pas appele
    }

    private boolean isAuthenticated(SoapMessage request) throws Exception {
        SoapHeader header = request.getSoapHeader();
        if (header == null) {
            return false;
        }
        Iterator<SoapHeaderElement> elements = header.examineHeaderElements(SECURITY);
        if (!elements.hasNext()) {
            return false;
        }
        DOMResult dom = new DOMResult();
        TransformerFactory.newInstance().newTransformer().transform(elements.next().getSource(), dom);
        Node node = dom.getNode();
        Document doc = node instanceof Document d ? d : node.getOwnerDocument();

        String username = text(doc, "Username");
        String password = text(doc, "Password");
        if (username == null || password == null) {
            return false;
        }
        // comparaison a temps constant
        boolean userOk = MessageDigest.isEqual(bytes(username), bytes(expectedUsername));
        boolean passOk = MessageDigest.isEqual(bytes(password), bytes(expectedPassword));
        return userOk && passOk;
    }

    private String text(Document doc, String localName) {
        NodeList list = doc.getElementsByTagNameNS(WSSE_NS, localName);
        return list.getLength() == 0 ? null : list.item(0).getTextContent().trim();
    }

    private byte[] bytes(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public boolean handleResponse(MessageContext messageContext, Object endpoint) {
        return true;
    }

    @Override
    public boolean handleFault(MessageContext messageContext, Object endpoint) {
        return true;
    }

    @Override
    public void afterCompletion(MessageContext messageContext, Object endpoint, Exception ex) {
        // rien a nettoyer
    }
}
