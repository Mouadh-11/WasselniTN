package tn.wasselni.booking.security;

import tn.wasselni.booking.exception.UnauthenticatedException;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * Permet d'ecrire simplement {@code public ... methode(AuthUser user)} dans les controleurs.
 * L'identite vient des en-tetes ajoutes par la Gateway : le service ne revalide pas le JWT.
 */
public class AuthUserArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return AuthUser.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        String id = webRequest.getHeader("X-User-Id");
        if (id == null || id.isBlank()) {
            throw new UnauthenticatedException("Authentification requise");
        }
        String name = webRequest.getHeader("X-User-Name");
        return new AuthUser(
            Long.valueOf(id),
            webRequest.getHeader("X-User-Email"),
            name == null ? "" : URLDecoder.decode(name, StandardCharsets.UTF_8),
            webRequest.getHeader("X-User-Role")
        );
    }
}
