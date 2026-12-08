/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.bl;

import java.util.List;
import javax.ejb.Local;
import za.ac.tut.entities.Maintenance;

/**
 *
 * @author Lunga Ngcane
 */
@Local
public interface MaintenanceFacadeLocal {

    void create(Maintenance maintenance);

    void edit(Maintenance maintenance);

    void remove(Maintenance maintenance);

    Maintenance find(Object id);

    List<Maintenance> findAll();

    List<Maintenance> findRange(int[] range);
    
    List<Maintenance> findByTank(Long tankId);

    int count();
    
}
