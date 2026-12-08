package za.ac.tut.entities;

import javax.annotation.Generated;
import javax.persistence.metamodel.ListAttribute;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;
import za.ac.tut.entities.Notification;

@Generated(value="EclipseLink-2.5.2.v20140319-rNA", date="2026-06-21T17:02:30")
@StaticMetamodel(User.class)
public class User_ { 

    public static volatile SingularAttribute<User, String> password;
    public static volatile SingularAttribute<User, String> phoneNumber;
    public static volatile SingularAttribute<User, String> usertype;
    public static volatile SingularAttribute<User, Long> id;
    public static volatile SingularAttribute<User, String> fullname;
    public static volatile SingularAttribute<User, String> idno;
    public static volatile SingularAttribute<User, String> email;
    public static volatile ListAttribute<User, Notification> notifications;

}