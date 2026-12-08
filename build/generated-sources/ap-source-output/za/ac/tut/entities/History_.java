package za.ac.tut.entities;

import java.util.Date;
import javax.annotation.Generated;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;
import za.ac.tut.entities.Tank;

@Generated(value="EclipseLink-2.5.2.v20140319-rNA", date="2026-06-21T17:02:30")
@StaticMetamodel(History.class)
public class History_ { 

    public static volatile SingularAttribute<History, Double> maxLevel;
    public static volatile SingularAttribute<History, Double> avgLevel;
    public static volatile SingularAttribute<History, Double> hourlyDepletionRate;
    public static volatile SingularAttribute<History, Long> id;
    public static volatile SingularAttribute<History, Tank> tank;
    public static volatile SingularAttribute<History, Date> calcDate;

}