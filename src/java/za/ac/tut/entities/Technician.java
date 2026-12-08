/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.entities;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.OneToMany;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;

/**
 *
 * @author Kgomotso Lebeloane
 */
@Entity
@Table(name = "Technician")
@PrimaryKeyJoinColumn(name = "id") // Connects to the 'id' in the Users table
@DiscriminatorValue("Technician")
public class Technician extends User implements Serializable {

    private static final long serialVersionUID = 1L;
   // Mapping: Java Variable (technicianId) -> DB Column (staff_no)
    @Column(name="staff_no", unique=true, nullable=false) 
    private Integer technicianId;
    @OneToMany(mappedBy = "technician")
    private List<Maintenance> maintenanceLogs = new ArrayList<>();
    

    public Technician() {
        super();
        
    }

    public Integer getTechnicianId() {
        return technicianId;
    }

    public void setTechnicianId(Integer technicianId) {
        this.technicianId = technicianId;
    }

    public List<Maintenance> getMaintenanceLogs() {
        return maintenanceLogs;
    }

    public void setMaintenanceLogs(List<Maintenance> maintenanceLogs) {
        this.maintenanceLogs = maintenanceLogs;
    }
    
    @Override
    public String toString() {
        return "za.ac.tut.web.entities.Technican[ id=" + getId() + " ]";
    }
    
}