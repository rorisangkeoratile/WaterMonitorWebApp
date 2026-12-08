package za.ac.tut.entities;

import javax.annotation.Generated;
import javax.persistence.metamodel.ListAttribute;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;
import za.ac.tut.entities.Maintenance;

@Generated(value="EclipseLink-2.5.2.v20140319-rNA", date="2026-06-21T17:02:30")
@StaticMetamodel(Technician.class)
public class Technician_ extends User_ {

    public static volatile SingularAttribute<Technician, Integer> technicianId;
    public static volatile ListAttribute<Technician, Maintenance> maintenanceLogs;

}