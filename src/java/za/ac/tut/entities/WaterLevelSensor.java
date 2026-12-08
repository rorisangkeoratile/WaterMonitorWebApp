/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.entities;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;

/**
 *
 * @author Kgomotso Lebeloane
 */
@Entity
@Table(name = "WaterLevelSensor")
@PrimaryKeyJoinColumn(name = "id")
@DiscriminatorValue("WaterLevelSensor")
public class WaterLevelSensor extends Sensor implements Serializable {

    private static final long serialVersionUID = 1L;
   @Column(name = "distance")
    private Double distance;

    @Column(name = "status")
    private String status;

    public WaterLevelSensor() {
        super();
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
        setSensorDistance(distance);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        setSensorStatus(status);
    }

    @Override
    public String toString() {
        return "za.ac.tut.entities.WaterLevelSensor[ id=" + getId() + " ]";
    }
    
}
