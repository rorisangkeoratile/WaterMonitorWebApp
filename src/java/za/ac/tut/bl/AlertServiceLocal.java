package za.ac.tut.bl;

import za.ac.tut.entities.WaterLevelSensor;
import za.ac.tut.entities.WaterQualitySensor;
import za.ac.tut.entities.Sensor;
import javax.ejb.Local;

@Local
public interface AlertServiceLocal {
    void evaluateWaterLevel(Sensor sensor);
    void evaluateWaterLevel(WaterLevelSensor sensor);
    void createPoorQualityAlert(Sensor sensor);
    void createPoorQualityAlert(WaterQualitySensor sensor);
}
