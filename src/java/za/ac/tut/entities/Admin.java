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
import javax.persistence.Table;

/**
 *
 * @author Kgomotso Lebeloane
 */

@Entity
@Table(name = "admin")
@DiscriminatorValue("Admin")
public class Admin extends User implements Serializable {

    private static final long serialVersionUID = 1L;
    
    @Column(name="staff_no", unique =true,nullable=false)
    private String staffno;

    public Admin() {
        super();
    }

    public String getStaffno() {
        return staffno;
    }

    public void setStaffno(String staffno) {
        this.staffno = staffno;
    }
    @Override
    public String toString() {
        return "za.ac.tut.web.entities.Admin[ id=" + getId() + " ]";
    }
    
}