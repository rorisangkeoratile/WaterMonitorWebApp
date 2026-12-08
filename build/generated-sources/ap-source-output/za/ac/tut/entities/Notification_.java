package za.ac.tut.entities;

import javax.annotation.Generated;
import javax.persistence.metamodel.ListAttribute;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;
import za.ac.tut.entities.Alert;
import za.ac.tut.entities.User;

@Generated(value="EclipseLink-2.5.2.v20140319-rNA", date="2026-06-21T17:02:30")
@StaticMetamodel(Notification.class)
public class Notification_ { 

    public static volatile SingularAttribute<Notification, Alert> alert;
    public static volatile ListAttribute<Notification, User> recipients;
    public static volatile SingularAttribute<Notification, Long> id;
    public static volatile SingularAttribute<Notification, String> notificationType;
    public static volatile SingularAttribute<Notification, String> message;

}