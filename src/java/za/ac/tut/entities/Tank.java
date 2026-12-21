/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.entities;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;

/**
 *
 * @author Kgomotso Lebeloane
 */
@Entity
@Table(name = "tank")
public class Tank implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column( name ="tank_name", nullable=false)
    private String tankName;
    @Column( name ="capacity", nullable=false)
    private Double capacity;
    @Column( name ="location", nullable=false)
    private String location;
    @Column(name = "available")
    private Boolean available = Boolean.TRUE;
    @OneToMany(mappedBy = "tank", cascade=CascadeType.ALL)
    private List<Sensor> sensors;
    @OneToMany(mappedBy = "tank")
    private List<Maintenance> maintenanceLogs;

    public Tank() {
        this.sensors = new ArrayList<>();
    }
    

    public String getTankName() {
        return tankName;
    }

    public void setTankName(String tankName) {
        this.tankName = tankName;
    }

    public Double getCapacity() {
        return capacity;
    }

    public void setCapacity(Double capacity) {
        this.capacity = capacity;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Boolean getAvailable() {
        return available;
    }

    public boolean isAvailable() {
        return available == null || available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<Sensor> getSensors() {
        return sensors;
    }

    public void setSensors(List<Sensor> sensors) {
        this.sensors = sensors;
    }
    
    public List<Maintenance> getMaintenanceLogs() {
        return maintenanceLogs;
    }

    public void setMaintenanceLogs(List<Maintenance> maintenanceLogs) {
        this.maintenanceLogs = maintenanceLogs;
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
        if (!(object instanceof Tank)) {
            return false;
        }
        Tank other = (Tank) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

  @Override
    public String toString() {
        // Corrected the package name to match your actual package
        return "za.ac.tut.entities.Tank[ id=" + id + " ]";
    }
    
}
