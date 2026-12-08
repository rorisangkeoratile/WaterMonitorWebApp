package za.ac.tut.entities;

import java.util.Date;
import javax.annotation.Generated;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;

@Generated(value="EclipseLink-2.5.2.v20140319-rNA", date="2026-06-21T17:02:30")
@StaticMetamodel(Student.class)
public class Student_ extends User_ {

    public static volatile SingularAttribute<Student, Date> enrolledDate;
    public static volatile SingularAttribute<Student, String> studentNo;
    public static volatile SingularAttribute<Student, Boolean> isEnrolled;

}