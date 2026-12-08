/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.entities;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.ManyToMany;
import javax.persistence.Temporal;

/**
 *
 * @author Kgomotso Lebeloane
 */
@Entity
@Table(name = "student")
@DiscriminatorValue("Student")
public class Student extends User implements Serializable {

    private static final long serialVersionUID = 1L;
    
    @Column(name="student_no", unique =true, nullable=false)
    private String studentNo; 
    @Column(name="is_enrolled", nullable=false)
    private Boolean isEnrolled;
    @Temporal(javax.persistence.TemporalType.TIMESTAMP)
    @Column(name="enrolled_date", nullable=false)
    private Date enrolledDate;

    public Student() {
        super();
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }
     public void setIsEnrolled(Boolean isEnrolled) {
        this.isEnrolled = isEnrolled;
    }

    public void setEnrolledTime(Date enrolledDate) {
        this.enrolledDate = enrolledDate;
    }

    public Boolean getIsEnrolled() {
        return isEnrolled;
    }

    public Date getEnrolledTime() {
        return enrolledDate;
    }
   
    @Override
    public String toString() {
        return "za.ac.tut.web.entities.Student[ id=" + getId() + " ]";
    }
    
}