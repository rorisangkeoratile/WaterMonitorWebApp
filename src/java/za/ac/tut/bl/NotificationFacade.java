/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.bl;

import java.util.ArrayList;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import za.ac.tut.entities.Notification;
import za.ac.tut.entities.User;

/**
 *
 * @author Lunga Ngcane
 */
@Stateless
public class NotificationFacade extends AbstractFacade<Notification> implements NotificationFacadeLocal {

    private static final String ALERT_EMAIL_PREFERENCE = "ALERT_EMAIL_PREFERENCE";
    private static final String ALERT_EMAIL_ENABLED = "ENABLED";

    @PersistenceContext(unitName = "WaterMonitorWebAppV1PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public NotificationFacade() {
        super(Notification.class);
    }
    
        public List<Notification> findByRecipient(User user) {
            return getEntityManager().createQuery(
            "SELECT n FROM Notification n JOIN n.recipients r WHERE r = :user ORDER BY n.id DESC",
            Notification.class)
            .setParameter("user", user)
            .getResultList();
        }

    @Override
    public boolean isAlertEmailEnabled(User user) {
        if (user == null || user.getId() == null) {
            return false;
        }

        Long count = getEntityManager().createQuery(
                "SELECT COUNT(n) FROM Notification n JOIN n.recipients r "
                + "WHERE r.id = :userId AND n.notificationType = :type AND n.message = :message",
                Long.class)
                .setParameter("userId", user.getId())
                .setParameter("type", ALERT_EMAIL_PREFERENCE)
                .setParameter("message", ALERT_EMAIL_ENABLED)
                .getSingleResult();
        return count != null && count > 0;
    }

    @Override
    public void setAlertEmailEnabled(User user, boolean enabled) {
        if (user == null || user.getId() == null) {
            return;
        }

        List<Notification> preferences = findAlertEmailPreferences(user);
        if (enabled) {
            if (!preferences.isEmpty()) {
                return;
            }

            User managedUser = getEntityManager().find(User.class, user.getId());
            Notification preference = new Notification();
            preference.setNotificationType(ALERT_EMAIL_PREFERENCE);
            preference.setMessage(ALERT_EMAIL_ENABLED);
            preference.getRecipients().add(managedUser);
            getEntityManager().persist(preference);
        } else {
            for (Notification preference : preferences) {
                getEntityManager().remove(preference);
            }
        }
    }

    @Override
    public List<User> findAlertEmailSubscribers() {
        return getEntityManager().createQuery(
                "SELECT DISTINCT r FROM Notification n JOIN n.recipients r "
                + "WHERE n.notificationType = :type AND n.message = :message",
                User.class)
                .setParameter("type", ALERT_EMAIL_PREFERENCE)
                .setParameter("message", ALERT_EMAIL_ENABLED)
                .getResultList();
    }

    private List<Notification> findAlertEmailPreferences(User user) {
        if (user == null || user.getId() == null) {
            return new ArrayList<>();
        }

        return getEntityManager().createQuery(
                "SELECT n FROM Notification n JOIN n.recipients r "
                + "WHERE r.id = :userId AND n.notificationType = :type AND n.message = :message",
                Notification.class)
                .setParameter("userId", user.getId())
                .setParameter("type", ALERT_EMAIL_PREFERENCE)
                .setParameter("message", ALERT_EMAIL_ENABLED)
                .getResultList();
    }
    
}
