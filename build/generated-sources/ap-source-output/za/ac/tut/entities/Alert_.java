package za.ac.tut.entities;

import java.util.Date;
import javax.annotation.Generated;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;
import za.ac.tut.entities.Notification;
import za.ac.tut.entities.Sensor;

@Generated(value="EclipseLink-2.5.2.v20140319-rNA", date="2026-06-21T17:02:30")
@StaticMetamodel(Alert.class)
public class Alert_ { 

    public static volatile SingularAttribute<Alert, Notification> notification;
    public static volatile SingularAttribute<Alert, Date> alertDate;
    public static volatile SingularAttribute<Alert, Sensor> sensor;
    public static volatile SingularAttribute<Alert, Long> id;
    public static volatile SingularAttribute<Alert, String> message;
    public static volatile SingularAttribute<Alert, String> alert_type;

}