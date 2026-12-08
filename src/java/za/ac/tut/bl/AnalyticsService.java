package za.ac.tut.bl;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import za.ac.tut.entities.History;
import za.ac.tut.entities.Prediction;
import za.ac.tut.entities.Sensor;
import za.ac.tut.entities.Tank;

@Stateless
public class AnalyticsService implements AnalyticsServiceLocal {

    private static final double EMPTY_DISTANCE_CM = 55.0;
    private static final long LIVE_READING_WINDOW_MILLIS = 30000L;

    @PersistenceContext(unitName = "WaterMonitorWebAppV1PU")
    private EntityManager em;

    @Override
    public AnalyticsResult analyzeTank(Long tankId) {
        AnalyticsResult result = new AnalyticsResult();
        Tank tank = em.find(Tank.class, tankId);
        result.setTank(tank);
        result.setEmptyDistance(EMPTY_DISTANCE_CM);

        if (tank == null) {
            result.setMessage("Tank not found.");
            return result;
        }

        try {
            Sensor latest = findLatestSensorReading(tankId);
            result.setLatestReading(latest);

            if (latest == null) {
                result.setCurrentDistance(EMPTY_DISTANCE_CM);
                result.setRecentReadings(Collections.<Sensor>emptyList());
                result.setSampleCount(0L);
                result.setMessage("No data is currently being received for this tank.");
                return result;
            }

            List<Sensor> recentReadings = findRecentSensorReadings(tankId);
            Long sampleCount = countRecentReadings(tankId);

            result.setRecentReadings(recentReadings);
            result.setSampleCount(sampleCount);

            calculateTankHistory(tank);

            History history = findLatestHistory(tankId);

            result.setHistory(history);

            if (history == null) {
                result.setMessage("Not enough data for prediction yet.");
                return result;
            }

            Double currentDistance = latest != null && latest.getDistance() != null
                    ? latest.getDistance()
                    : history.getAvgLevel();
            Double rate = history.getHourlyDepletionRate();
            Double fallbackRate = calculateRecentDepletionRate(tankId);
            if ((rate == null || rate <= 0) && fallbackRate != null && fallbackRate > 0) {
                rate = fallbackRate;
                history.setHourlyDepletionRate(rate);
            }
            result.setCurrentDistance(currentDistance);

            if (currentDistance == null || rate == null || rate <= 0) {
                result.setMessage("Prediction needs increasing distance readings over time.");
                return result;
            }

            double remainingDistance = EMPTY_DISTANCE_CM - currentDistance;
            if (remainingDistance <= 0) {
                result.setMessage("Tank is already at or beyond the configured empty distance.");
                return result;
            }

            double hoursRemaining = remainingDistance / rate;
            result.setHoursRemaining(hoursRemaining);

            Prediction prediction = new Prediction();
            prediction.setTank(tank);
            prediction.setPredictedLevel(EMPTY_DISTANCE_CM);
            prediction.setPredictedForTime(new Date(System.currentTimeMillis() + (long) (hoursRemaining * 3600000)));
            prediction.setConfidenceLevel(determineConfidence(sampleCount));
            em.persist(prediction);

            result.setPrediction(prediction);
            return result;
        } catch (Exception e) {
            result.setMessage("Analytics cannot run yet. Make sure the History and Prediction tables exist.");
            return result;
        }
    }

    /**
     * Java version of the former sp_CalculateTankHistory stored procedure
     * (moved into the app so it also runs on databases without stored
     * procedures, e.g. TiDB Cloud). Uses the last 24 hours of readings.
     */
    private void calculateTankHistory(Tank tank) {
        Long tankId = tank.getId();
        Date since = new Date(System.currentTimeMillis() - 86400000L);

        Object[] stats = em.createQuery(
                "SELECT MAX(s.sensorDistance), AVG(s.sensorDistance) FROM Sensor s "
                + "WHERE s.tank.id = :tankId AND s.sensorDistance IS NOT NULL AND s.readingTime >= :since",
                Object[].class)
                .setParameter("tankId", tankId)
                .setParameter("since", since)
                .getSingleResult();

        Sensor first = findDayEdgeReading(tankId, since, "ASC");
        Sensor last = findDayEdgeReading(tankId, since, "DESC");

        double depletion = 0;
        if (first != null && last != null) {
            double hoursBetween = ((last.getReadingTime().getTime() - first.getReadingTime().getTime()) / 1000L) / 3600.0;
            if (hoursBetween > 0) {
                depletion = (last.getDistance() - first.getDistance()) / hoursBetween;
            }
        }
        if (depletion < 0) {
            depletion = 0;
        }

        History history = new History();
        history.setTank(tank);
        history.setMaxLevel(stats[0] == null ? null : ((Number) stats[0]).doubleValue());
        history.setAvgLevel(stats[1] == null ? null : ((Number) stats[1]).doubleValue());
        history.setHourlyDepletionRate(depletion);
        history.setCalcDate(new Date());
        em.persist(history);
        em.flush();
    }

    private Sensor findDayEdgeReading(Long tankId, Date since, String direction) {
        List<Sensor> results = em.createQuery(
                "SELECT s FROM Sensor s WHERE s.tank.id = :tankId AND s.sensorDistance IS NOT NULL AND s.readingTime >= :since "
                + "ORDER BY s.readingTime " + direction + ", s.id " + direction,
                Sensor.class)
                .setParameter("tankId", tankId)
                .setParameter("since", since)
                .setMaxResults(1)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    private History findLatestHistory(Long tankId) {
        List<History> results = em.createQuery(
                "SELECT h FROM TankHistory h WHERE h.tank.id = :tankId ORDER BY h.calcDate DESC, h.id DESC",
                History.class)
                .setParameter("tankId", tankId)
                .setMaxResults(1)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    private Sensor findLatestSensorReading(Long tankId) {
        List<Sensor> results = em.createQuery(
                "SELECT s FROM Sensor s WHERE s.tank.id = :tankId AND s.sensorDistance IS NOT NULL AND s.readingTime >= :since ORDER BY s.readingTime DESC, s.id DESC",
                Sensor.class)
                .setParameter("tankId", tankId)
                .setParameter("since", liveReadingSince())
                .setMaxResults(1)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    private List<Sensor> findRecentSensorReadings(Long tankId) {
        List<Sensor> readings = em.createQuery(
                "SELECT s FROM Sensor s WHERE s.tank.id = :tankId AND s.sensorDistance IS NOT NULL AND s.readingTime >= :since ORDER BY s.readingTime DESC, s.id DESC",
                Sensor.class)
                .setParameter("tankId", tankId)
                .setParameter("since", liveReadingSince())
                .setMaxResults(24)
                .getResultList();
        Collections.reverse(readings);
        return readings;
    }

    private Long countRecentReadings(Long tankId) {
        return em.createQuery(
                "SELECT COUNT(s) FROM Sensor s WHERE s.tank.id = :tankId AND s.sensorDistance IS NOT NULL AND s.readingTime >= :since",
                Long.class)
                .setParameter("tankId", tankId)
                .setParameter("since", liveReadingSince())
                .getSingleResult();
    }

    private Date liveReadingSince() {
        return new Date(System.currentTimeMillis() - LIVE_READING_WINDOW_MILLIS);
    }

    private Double calculateRecentDepletionRate(Long tankId) {
        List<Sensor> readings = em.createQuery(
                "SELECT s FROM Sensor s WHERE s.tank.id = :tankId AND s.sensorDistance IS NOT NULL AND s.readingTime >= :since ORDER BY s.readingTime ASC, s.id ASC",
                Sensor.class)
                .setParameter("tankId", tankId)
                .setParameter("since", new Date(System.currentTimeMillis() - 86400000L))
                .getResultList();

        if (readings.size() < 2) {
            return null;
        }

        double positiveDistanceChange = 0;
        long positiveMillis = 0;

        for (int i = 1; i < readings.size(); i++) {
            Sensor previous = readings.get(i - 1);
            Sensor current = readings.get(i);
            if (previous.getReadingTime() == null || current.getReadingTime() == null
                    || previous.getDistance() == null || current.getDistance() == null) {
                continue;
            }

            double distanceChange = current.getDistance() - previous.getDistance();
            long millisChange = current.getReadingTime().getTime() - previous.getReadingTime().getTime();
            if (distanceChange > 0 && millisChange > 0) {
                positiveDistanceChange += distanceChange;
                positiveMillis += millisChange;
            }
        }

        if (positiveDistanceChange <= 0 || positiveMillis <= 0) {
            return null;
        }

        return positiveDistanceChange / (positiveMillis / 3600000.0);
    }

    private String determineConfidence(Long sampleCount) {
        if (sampleCount != null && sampleCount >= 12) {
            return "High";
        }
        if (sampleCount != null && sampleCount >= 4) {
            return "Medium";
        }
        return "Low";
    }
}
