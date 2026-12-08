/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.bl;

import java.util.List;
import javax.ejb.Local;
import za.ac.tut.entities.Sensor;

/**
 *
 * @author Lunga Ngcane
 */
@Local
public interface SensorFacadeLocal {

    void create(Sensor sensor);

    void edit(Sensor sensor);

    void remove(Sensor sensor);

    Sensor find(Object id);

    List<Sensor> findAll();

    List<Sensor> findRange(int[] range);

   Sensor findLatestWaterLevelByTank(Long tankId);

   void createWaterLevelChild(Long sensorId, Double distance, String status);
   
   String determineStatus(double distance);
    
    int count();
    
}
