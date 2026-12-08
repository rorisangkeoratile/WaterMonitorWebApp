/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.bl;

import java.util.List;
import javax.ejb.Local;
import za.ac.tut.entities.Admin;

/**
 *
 * @author Lunga Ngcane
 */
@Local
public interface AdminFacadeLocal {

    void create(Admin admin);

    void edit(Admin admin);

    void remove(Admin admin);

    Admin find(Object id);

    Admin findByStaffno(String staffno);

    List<Admin> findAll();

    List<Admin> findRange(int[] range);

    int count();
    
}
