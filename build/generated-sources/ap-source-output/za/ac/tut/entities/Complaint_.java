package za.ac.tut.entities;

import java.util.Date;
import javax.annotation.Generated;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;
import za.ac.tut.entities.Tank;
import za.ac.tut.entities.Technician;
import za.ac.tut.entities.User;

@Generated(value="EclipseLink-2.5.2.v20140319-rNA", date="2026-06-21T17:02:30")
@StaticMetamodel(Complaint.class)
public class Complaint_ { 

    public static volatile SingularAttribute<Complaint, User> submittedBy;
    public static volatile SingularAttribute<Complaint, Date> createdDate;
    public static volatile SingularAttribute<Complaint, String> complaintType;
    public static volatile SingularAttribute<Complaint, String> description;
    public static volatile SingularAttribute<Complaint, Technician> technician;
    public static volatile SingularAttribute<Complaint, Long> id;
    public static volatile SingularAttribute<Complaint, Tank> tank;
    public static volatile SingularAttribute<Complaint, String> status;

}