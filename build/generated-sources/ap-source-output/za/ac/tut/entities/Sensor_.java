package za.ac.tut.entities;

import java.util.Date;
import javax.annotation.Generated;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;
import za.ac.tut.entities.Tank;

@Generated(value="EclipseLink-2.5.2.v20140319-rNA", date="2026-06-21T17:02:30")
@StaticMetamodel(Sensor.class)
public class Sensor_ { 

    public static volatile SingularAttribute<Sensor, Date> readingTime;
    public static volatile SingularAttribute<Sensor, String> sensorStatus;
    public static volatile SingularAttribute<Sensor, String> sensorQuality;
    public static volatile SingularAttribute<Sensor, Double> sensorTdsValue;
    public static volatile SingularAttribute<Sensor, Long> id;
    public static volatile SingularAttribute<Sensor, Tank> tank;
    public static volatile SingularAttribute<Sensor, Double> sensorDistance;

}