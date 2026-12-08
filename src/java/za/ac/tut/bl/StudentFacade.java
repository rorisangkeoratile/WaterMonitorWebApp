/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.bl;

import java.util.Date;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import za.ac.tut.entities.Student;

/**
 *
 * @author Lunga Ngcane
 */
@Stateless
public class StudentFacade extends AbstractFacade<Student> implements StudentFacadeLocal {

    @PersistenceContext(unitName = "WaterMonitorWebAppV1PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public StudentFacade() {
        super(Student.class);
    }

    @Override
    public Student findByStudentNo(String studentNo) {
        return getEntityManager().createQuery(
                "SELECT s FROM Student s WHERE s.studentNo = :studentNo", Student.class)
                .setParameter("studentNo", studentNo)
                .getSingleResult();
    }

    @Override
    public int expireEnrollmentsBefore(Date cutoffDate) {
        return getEntityManager().createQuery(
                "UPDATE Student s SET s.isEnrolled = FALSE "
                + "WHERE s.isEnrolled = TRUE AND s.enrolledDate < :cutoffDate")
                .setParameter("cutoffDate", cutoffDate)
                .executeUpdate();
    }
    
}
