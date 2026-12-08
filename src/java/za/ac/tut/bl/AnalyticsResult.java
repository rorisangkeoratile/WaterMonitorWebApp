package za.ac.tut.bl;

import java.io.Serializable;
import java.util.List;
import za.ac.tut.entities.History;
import za.ac.tut.entities.Prediction;
import za.ac.tut.entities.Sensor;
import za.ac.tut.entities.Tank;

public class AnalyticsResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private Tank tank;
    private Sensor latestReading;
    private History history;
    private Prediction prediction;
    private List<Sensor> recentReadings;
    private Double currentDistance;
    private Double emptyDistance;
    private Double hoursRemaining;
    private Long sampleCount;
    private String message;

    public Tank getTank() {
        return tank;
    }

    public void setTank(Tank tank) {
        this.tank = tank;
    }

    public Sensor getLatestReading() {
        return latestReading;
    }

    public void setLatestReading(Sensor latestReading) {
        this.latestReading = latestReading;
    }

    public History getHistory() {
        return history;
    }

    public void setHistory(History history) {
        this.history = history;
    }

    public Prediction getPrediction() {
        return prediction;
    }

    public void setPrediction(Prediction prediction) {
        this.prediction = prediction;
    }

    public List<Sensor> getRecentReadings() {
        return recentReadings;
    }

    public void setRecentReadings(List<Sensor> recentReadings) {
        this.recentReadings = recentReadings;
    }

    public Double getCurrentDistance() {
        return currentDistance;
    }

    public void setCurrentDistance(Double currentDistance) {
        this.currentDistance = currentDistance;
    }

    public Double getEmptyDistance() {
        return emptyDistance;
    }

    public void setEmptyDistance(Double emptyDistance) {
        this.emptyDistance = emptyDistance;
    }

    public Double getHoursRemaining() {
        return hoursRemaining;
    }

    public void setHoursRemaining(Double hoursRemaining) {
        this.hoursRemaining = hoursRemaining;
    }

    public Long getSampleCount() {
        return sampleCount;
    }

    public void setSampleCount(Long sampleCount) {
        this.sampleCount = sampleCount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
