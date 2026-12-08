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
@Table(name = "waterqualitysensor")
@PrimaryKeyJoinColumn(name = "id")
@DiscriminatorValue("CombinedSensorReading")
public class WaterQualitySensor extends Sensor implements Serializable {

    private static final long serialVersionUID = 1L;
    @Column(name = "quality")
    private String quality;
    @Column(name = "tds_value")
    private Double tdsValue;

    public WaterQualitySensor() {
        super();
    }
    
    public String getQuality() {
        return quality;
    }

    public void setQuality(String quality) {
        this.quality = quality;
        setSensorQuality(quality);
    }

    public Double getTdsValue() {
        return tdsValue;
    }

    public void setTdsValue(Double tdsValue) {
        this.tdsValue = tdsValue;
        super.setTdsValue(tdsValue);
    }
    
    @Override
    public String toString() {
        return "za.ac.tut.web.entities.WaterQualitySensor[ id=" + getId() + " ]";
    }
    
}
