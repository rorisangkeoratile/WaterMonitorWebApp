/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.entities;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.DiscriminatorColumn;
import javax.persistence.DiscriminatorType;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 *
 * @author Kgomotso Lebeloane
 */
@Entity
@Table(name = "sensor")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "DTYPE", discriminatorType = DiscriminatorType.STRING)
public class Sensor implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "tank_id")
    private Tank tank;
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="reading_time", nullable=false)
    private Date readingTime;
    @Column(name = "distance")
    private Double sensorDistance;
    @Column(name = "status")
    private String sensorStatus;
    @Column(name = "quality")
    private String sensorQuality;
    @Column(name = "tds_value")
    private Double sensorTdsValue;
    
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

    public Date getReadingTime() {
        return readingTime;
    }

    public void setReadingTime(Date readingTime) {
        this.readingTime = readingTime;
    }

    public Double getSensorDistance() {
        return sensorDistance;
    }

    protected void setSensorDistance(Double sensorDistance) {
        this.sensorDistance = sensorDistance;
    }

    public Double getDistance() {
        return sensorDistance;
    }

    public void setDistance(Double distance) {
        this.sensorDistance = distance;
    }

    public String getSensorStatus() {
        return sensorStatus;
    }

    protected void setSensorStatus(String sensorStatus) {
        this.sensorStatus = sensorStatus;
    }

    public String getStatus() {
        return sensorStatus;
    }

    public void setStatus(String status) {
        this.sensorStatus = status;
    }

    public String getSensorQuality() {
        return sensorQuality;
    }

    protected void setSensorQuality(String sensorQuality) {
        this.sensorQuality = sensorQuality;
    }

    public String getQuality() {
        return sensorQuality;
    }

    public void setQuality(String quality) {
        this.sensorQuality = quality;
    }

    public Double getTdsValue() {
        return sensorTdsValue;
    }

    public void setTdsValue(Double tdsValue) {
        this.sensorTdsValue = tdsValue;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // Note: equality is based on the id, so it is only meaningful once the entity has been saved
        if (!(object instanceof Sensor)) {
            return false;
        }
        Sensor other = (Sensor) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "za.ac.tut.web.entities.Sensor[ id=" + id + " ]";
    }
    
}
