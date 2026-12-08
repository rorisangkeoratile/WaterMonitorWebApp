/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.bl;

import java.util.List;
import javax.ejb.Local;
import za.ac.tut.entities.Technician;

/**
 *
 * @author Lunga Ngcane
 */
@Local
public interface TechnicianFacadeLocal {

    void create(Technician technician);

    void edit(Technician technician);

    void remove(Technician technician);

    Technician find(Object id);

    Technician findByTechnicianId(Integer technicianId);

    List<Technician> findAll();

    List<Technician> findRange(int[] range);

    int count();
    
}
