package za.ac.tut.bl;

import za.ac.tut.entities.Alert;
import za.ac.tut.entities.Notification;
import za.ac.tut.entities.Sensor;
import za.ac.tut.entities.User;
import za.ac.tut.entities.WaterLevelSensor;
import za.ac.tut.entities.WaterQualitySensor;
import java.util.Date;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

@Stateless
public class AlertService implements AlertServiceLocal {

    @PersistenceContext(unitName = "WaterMonitorWebAppV1PU")
    private EntityManager em;

    @EJB
    private AlertFacadeLocal alertFacade;
    @EJB
    private NotificationFacadeLocal notificationFacade;
    private final za.ac.tut.web.RecoveryEmailService emailService = new za.ac.tut.web.RecoveryEmailService();

    @Override
    public void evaluateWaterLevel(Sensor sensor) {
        String status = sensor.getStatus();
        String alertType = null;

        if (status == null || status.trim().isEmpty()) {
            status = determineStatus(sensor.getDistance());
        }

        String previousStatus = findPreviousWaterLevelStatus(sensor);
        if (status.equals(previousStatus)) {
            sensor.setStatus(status);
            em.merge(sensor);
            return;
        }

        if ("LOW".equals(status)) {
            alertType = "LOW_LEVEL";
        } else if ("FULL".equals(status)) {
            alertType = "HIGH_LEVEL";
        } else if ("MEDIUM".equals(status)) {
            alertType = "MEDIUM_LEVEL";
        } else if ("CRITICAL / OUT OF RANGE".equals(status)) {
            alertType = "LEVEL_OUT_OF_RANGE";
        }

        sensor.setStatus(status);
        em.merge(sensor);

        if (alertType != null) {
            Alert alert = new Alert();
            alert.setSensor(sensor);
            alert.setAlert_type(alertType);
            alert.setMessage(String.format("Water level changed from %s to %s for tank %s (distance %.1f cm)",
                    previousStatus != null ? previousStatus : "NO PREVIOUS READING",
                    status,
                    sensor.getTank().getTankName(),
                    sensor.getDistance()));
            alert.setAlertDate(new Date());
            alertFacade.create(alert);
            createNotificationForAlert(alert);
        }
    }

    @Override
    public void evaluateWaterLevel(WaterLevelSensor sensor) {
        String status = sensor.getStatus();
        String alertType = null;

        if (status == null || status.trim().isEmpty()) {
            status = determineStatus(sensor.getDistance());
        }

        String previousStatus = findPreviousWaterLevelStatus(sensor);
        if (status.equals(previousStatus)) {
            sensor.setStatus(status);
            em.merge(sensor);
            return;
        }

        if ("LOW".equals(status)) {
            alertType = "LOW_LEVEL";
        } else if ("FULL".equals(status)) {
            alertType = "HIGH_LEVEL";
        } else if ("MEDIUM".equals(status)) {
            alertType = "MEDIUM_LEVEL";
        } else if ("CRITICAL / OUT OF RANGE".equals(status)) {
            alertType = "LEVEL_OUT_OF_RANGE";
        }

        sensor.setStatus(status);
        em.merge(sensor);

        if (alertType != null) {
            Alert alert = new Alert();
            alert.setSensor(sensor);
            alert.setAlert_type(alertType);
            alert.setMessage(String.format("Water level changed from %s to %s for tank %s (distance %.1f cm)",
                    previousStatus != null ? previousStatus : "NO PREVIOUS READING",
                    status,
                    sensor.getTank().getTankName(),
                    sensor.getDistance()));
            alert.setAlertDate(new Date());
            alertFacade.create(alert);
            createNotificationForAlert(alert);
        }
    }

    @Override
    public void createPoorQualityAlert(Sensor sensor) {
        Alert alert = new Alert();
        alert.setSensor(sensor);
        alert.setAlert_type("POOR_QUALITY");
        alert.setMessage("Water quality is POOR for tank " + sensor.getTank().getTankName());
        alert.setAlertDate(new Date());
        alertFacade.create(alert);
        createNotificationForAlert(alert);
    }

    @Override
    public void createPoorQualityAlert(WaterQualitySensor sensor) {
        Alert alert = new Alert();
        alert.setSensor(sensor);
        alert.setAlert_type("POOR_QUALITY");
        alert.setMessage("Water quality is POOR for tank " + sensor.getTank().getTankName());
        alert.setAlertDate(new Date());
        alertFacade.create(alert);
        createNotificationForAlert(alert);
    }

    private void createNotificationForAlert(Alert alert) {
        // Find all users with role 'Admin'
        List<User> admins = em.createQuery("SELECT u FROM User u WHERE u.usertype = 'Admin'", User.class)
                              .getResultList();
        Notification notif = new Notification();
        notif.setAlert(alert);
        notif.setMessage(alert.getMessage());
        notif.setNotificationType("ALERT");
        notif.setRecipients(admins);
        notificationFacade.create(notif);
        sendAlertEmails(alert);
    }

    private void sendAlertEmails(Alert alert) {
        List<User> recipients = notificationFacade.findAlertEmailSubscribers();
        for (User user : recipients) {
            try {
                emailService.sendEmail(
                        user.getEmail(),
                        user.getFullname(),
                        "Water monitor alert: " + alert.getAlert_type(),
                        alert.getMessage() + "\n\nAlert date: " + alert.getAlertDate());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private String findPreviousWaterLevelStatus(Sensor sensor) {
        if (sensor.getTank() == null || sensor.getTank().getId() == null) {
            return null;
        }

        String query = "SELECT s FROM Sensor s WHERE s.tank.id = :tankId AND s.sensorDistance IS NOT NULL ";
        if (sensor.getId() != null) {
            query += "AND s.id <> :currentId ";
        }
        query += "ORDER BY s.readingTime DESC, s.id DESC";

        javax.persistence.TypedQuery<Sensor> typedQuery = em.createQuery(query, Sensor.class)
                .setParameter("tankId", sensor.getTank().getId())
                .setMaxResults(1);

        if (sensor.getId() != null) {
            typedQuery.setParameter("currentId", sensor.getId());
        }

        List<Sensor> previousReadings = typedQuery.getResultList();

        if (previousReadings.isEmpty()) {
            return null;
        }

        return previousReadings.get(0).getStatus();
    }

    private String findPreviousWaterLevelStatus(WaterLevelSensor sensor) {
        if (sensor.getTank() == null || sensor.getTank().getId() == null) {
            return null;
        }

        String query = "SELECT w FROM WaterLevelSensor w WHERE w.tank.id = :tankId ";
        if (sensor.getId() != null) {
            query += "AND w.id <> :currentId ";
        }
        query += "ORDER BY w.readingTime DESC, w.id DESC";

        javax.persistence.TypedQuery<WaterLevelSensor> typedQuery = em.createQuery(query, WaterLevelSensor.class)
                .setParameter("tankId", sensor.getTank().getId())
                .setMaxResults(1);

        if (sensor.getId() != null) {
            typedQuery.setParameter("currentId", sensor.getId());
        }

        List<WaterLevelSensor> previousReadings = typedQuery.getResultList();

        if (previousReadings.isEmpty()) {
            return null;
        }

        return previousReadings.get(0).getStatus();
    }

    private String determineStatus(Double distance) {
        if (distance == null) {
            return "CRITICAL / OUT OF RANGE";
        }

        if (distance >= 20 && distance < 30) {
            return "FULL";
        } else if (distance >= 30 && distance < 40) {
            return "MEDIUM";
        } else if (distance >= 40 && distance <= 55) {
            return "LOW";
        } else {
            return "CRITICAL / OUT OF RANGE";
        }
    }
}
