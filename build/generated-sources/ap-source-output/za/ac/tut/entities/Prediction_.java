package za.ac.tut.entities;

import java.util.Date;
import javax.annotation.Generated;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;
import za.ac.tut.entities.Tank;

@Generated(value="EclipseLink-2.5.2.v20140319-rNA", date="2026-06-21T17:02:30")
@StaticMetamodel(Prediction.class)
public class Prediction_ { 

    public static volatile SingularAttribute<Prediction, Date> predictedForTime;
    public static volatile SingularAttribute<Prediction, String> confidenceLevel;
    public static volatile SingularAttribute<Prediction, Double> predictedLevel;
    public static volatile SingularAttribute<Prediction, Long> id;
    public static volatile SingularAttribute<Prediction, Tank> tank;

}