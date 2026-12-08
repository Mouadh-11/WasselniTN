package tn.wasselni.notification.service;

import tn.wasselni.notification.model.NotificationDoc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Envoi sur les canaux EMAIL / SMS / PUSH.
 * Ici l'envoi est simule dans les logs (pas de fournisseur reel) : pour un vrai envoi, il suffit
 * de remplacer le corps de {@link #dispatch} par un appel SMTP / SMS / FCM.
 */
@Slf4j
@Component
public class ChannelDispatcher {

    public void dispatch(NotificationDoc n) {
        for (String channel : n.getChannels()) {
            log.info("[{}] -> utilisateur {} | {} : {}", channel, n.getRecipientUserId(), n.getTitle(), n.getMessage());
        }
    }
}
