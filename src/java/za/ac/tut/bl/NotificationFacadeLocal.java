/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.bl;

import java.util.List;
import javax.ejb.Local;
import za.ac.tut.entities.Notification;
import za.ac.tut.entities.User;

/**
 *
 * @author Lunga Ngcane
 */
@Local
public interface NotificationFacadeLocal {

    void create(Notification notification);

    void edit(Notification notification);

    void remove(Notification notification);

    Notification find(Object id);

    List<Notification> findAll();

    List<Notification> findRange(int[] range);

    List<Notification> findByRecipient(User user);

    boolean isAlertEmailEnabled(User user);

    void setAlertEmailEnabled(User user, boolean enabled);

    List<User> findAlertEmailSubscribers();
    
    int count();
    
}
