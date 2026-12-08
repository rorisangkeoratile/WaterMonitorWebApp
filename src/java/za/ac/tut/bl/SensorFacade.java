/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.bl;

import java.util.Date;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import za.ac.tut.entities.Sensor;

/**
 *
 * @author Lunga Ngcane
 */
@Stateless
public class SensorFacade extends AbstractFacade<Sensor> implements SensorFacadeLocal {

    private static final long LIVE_READING_WINDOW_MILLIS = 30000L;

    @PersistenceContext(unitName = "WaterMonitorWebAppV1PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public SensorFacade() {
        super(Sensor.class);
    }
    
   @Override
public Sensor findLatestWaterLevelByTank(Long tankId) {
    try {
        Date earliestLiveReading = new Date(System.currentTimeMillis() - LIVE_READING_WINDOW_MILLIS);
        List<Sensor> results = getEntityManager().createQuery(
            "SELECT s FROM Sensor s WHERE s.tank.id = :tid AND s.sensorDistance IS NOT NULL AND s.readingTime >= :earliestLiveReading ORDER BY s.readingTime DESC, s.id DESC",
            Sensor.class)
            .setParameter("tid", tankId)
            .setParameter("earliestLiveReading", earliestLiveReading)
            .setMaxResults(1)
            .getResultList();

        if (results.isEmpty()) {
            return null;
        }
        return results.get(0);
        
    } catch (Exception e) {
        // This will print the actual error to the GlassFish console so you can see it
        e.printStackTrace(); 
        return null;
    }
}

    @Override
    public void createWaterLevelChild(Long sensorId, Double distance, String status) {
        getEntityManager().createNativeQuery(
                "INSERT INTO WaterLevelSensor (id, distance, status) VALUES (?, ?, ?)")
                .setParameter(1, sensorId)
                .setParameter(2, distance)
                .setParameter(3, status)
                .executeUpdate();
    }
    
    // Inside SensorFacade.java
public String determineStatus(double distance) {
    System.out.println("DEBUG: Java received distance: " + distance);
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
