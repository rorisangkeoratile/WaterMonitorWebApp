package za.ac.tut.entities;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

@Entity(name = "TankPrediction")
@Table(name = "prediction")
public class Prediction implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tank_id")
    private Tank tank;

    @Column(name = "predicted_level")
    private Double predictedLevel;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "predicted_for_time")
    private Date predictedForTime;

    @Column(name = "confidence_level")
    private String confidenceLevel;

    public Prediction() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Tank getTank() {
        return tank;
    }

    public void setTank(Tank tank) {
        this.tank = tank;
    }

    public Double getPredictedLevel() {
        return predictedLevel;
    }

    public void setPredictedLevel(Double predictedLevel) {
        this.predictedLevel = predictedLevel;
    }

    public Date getPredictedForTime() {
        return predictedForTime;
    }

    public void setPredictedForTime(Date predictedForTime) {
        this.predictedForTime = predictedForTime;
    }

    public String getConfidenceLevel() {
        return confidenceLevel;
    }

    public void setConfidenceLevel(String confidenceLevel) {
        this.confidenceLevel = confidenceLevel;
    }
}
