/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.bl;

import java.util.List;
import javax.ejb.Local;
import za.ac.tut.entities.WaterLevelSensor;

/**
 *
 * @author Lunga Ngcane
 */
@Local
public interface WaterLevelSensorFacadeLocal {

    void create(WaterLevelSensor waterLevelSensor);

    void edit(WaterLevelSensor waterLevelSensor);

    void remove(WaterLevelSensor waterLevelSensor);

    WaterLevelSensor find(Object id);

    List<WaterLevelSensor> findAll();

    List<WaterLevelSensor> findRange(int[] range);

    int count();
    
}
