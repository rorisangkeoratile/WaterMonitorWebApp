/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.bl;

import java.util.List;
import javax.ejb.Local;
import za.ac.tut.entities.WaterQualitySensor;

/**
 *
 * @author Lunga Ngcane
 */
@Local
public interface WaterQualitySensorFacadeLocal {

    void create(WaterQualitySensor waterQualitySensor);

    void edit(WaterQualitySensor waterQualitySensor);

    void remove(WaterQualitySensor waterQualitySensor);

    WaterQualitySensor find(Object id);

    List<WaterQualitySensor> findAll();

    List<WaterQualitySensor> findRange(int[] range);

    int count();
    
}
