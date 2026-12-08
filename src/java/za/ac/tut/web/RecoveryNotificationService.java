package za.ac.tut.web;

import java.util.ArrayList;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import za.ac.tut.bl.NotificationFacadeLocal;
import za.ac.tut.entities.Notification;
import za.ac.tut.entities.User;

@Stateless
public class RecoveryNotificationService {

    @EJB
    private NotificationFacadeLocal notificationFacade;

    public void createRecoveryNotification(String notificationType, String message, User recipient) {
        Notification notification = new Notification();
        notification.setNotificationType(notificationType);
        notification.setMessage(message);

        List<User> recipients = new ArrayList<>();
        recipients.add(recipient);
        notification.setRecipients(recipients);

        notificationFacade.create(notification);
    }
}
