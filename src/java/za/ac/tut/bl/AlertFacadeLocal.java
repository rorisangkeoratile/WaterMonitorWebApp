/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.bl;

import java.util.List;
import javax.ejb.Local;
import za.ac.tut.entities.Alert;

/**
 *
 * @author Lunga Ngcane
 */
@Local
public interface AlertFacadeLocal {

    void create(Alert alert);

    void edit(Alert alert);

    void remove(Alert alert);

    Alert find(Object id);

    List<Alert> findAll();

    List<Alert> findRange(int[] range);
    
    List<Alert> findByTank(Long tankId, int maxResults);

    List<Alert> findLatestForList(int maxResults);

    int count();
    
}
