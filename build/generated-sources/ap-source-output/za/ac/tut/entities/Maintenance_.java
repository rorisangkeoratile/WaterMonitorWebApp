package za.ac.tut.entities;

import java.util.Date;
import javax.annotation.Generated;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;
import za.ac.tut.entities.Tank;
import za.ac.tut.entities.Technician;

@Generated(value="EclipseLink-2.5.2.v20140319-rNA", date="2026-06-21T17:02:30")
@StaticMetamodel(Maintenance.class)
public class Maintenance_ { 

    public static volatile SingularAttribute<Maintenance, Date> serviceDate;
    public static volatile SingularAttribute<Maintenance, String> service;
    public static volatile SingularAttribute<Maintenance, String> fault;
    public static volatile SingularAttribute<Maintenance, Technician> technician;
    public static volatile SingularAttribute<Maintenance, Long> id;
    public static volatile SingularAttribute<Maintenance, Double> invoice;
    public static volatile SingularAttribute<Maintenance, Tank> tank;

}