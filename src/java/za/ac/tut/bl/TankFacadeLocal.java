/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.bl;

import java.util.List;
import javax.ejb.Local;
import za.ac.tut.entities.Tank;

/**
 *
 * @author Lunga Ngcane
 */
@Local
public interface TankFacadeLocal {

    void create(Tank tank);

    void edit(Tank tank);

    void remove(Tank tank);

    void deleteTank(Long tankId);

    Tank find(Object id);

    List<Tank> findAll();

    List<Tank> findRange(int[] range);

    int count();
    
}
