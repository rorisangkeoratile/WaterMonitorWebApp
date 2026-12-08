package za.ac.tut.entities;

import javax.annotation.Generated;
import javax.persistence.metamodel.ListAttribute;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;
import za.ac.tut.entities.Maintenance;
import za.ac.tut.entities.Sensor;

@Generated(value="EclipseLink-2.5.2.v20140319-rNA", date="2026-06-21T17:02:30")
@StaticMetamodel(Tank.class)
public class Tank_ { 

    public static volatile ListAttribute<Tank, Sensor> sensors;
    public static volatile SingularAttribute<Tank, String> tankName;
    public static volatile SingularAttribute<Tank, Boolean> available;
    public static volatile SingularAttribute<Tank, String> location;
    public static volatile SingularAttribute<Tank, Long> id;
    public static volatile SingularAttribute<Tank, Double> capacity;
    public static volatile ListAttribute<Tank, Maintenance> maintenanceLogs;

}