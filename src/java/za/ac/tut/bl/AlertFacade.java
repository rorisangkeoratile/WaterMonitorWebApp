/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.bl;

import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import za.ac.tut.entities.Alert;

/**
 *
 * @author Lunga Ngcane
 */
@Stateless
public class AlertFacade extends AbstractFacade<Alert> implements AlertFacadeLocal {

    @PersistenceContext(unitName = "WaterMonitorWebAppV1PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public AlertFacade() {
        super(Alert.class);
    }
    
    public List<Alert> findByTank(Long tankId, int maxResults) {
        return getEntityManager().createQuery(
            "SELECT a FROM Alert a WHERE a.sensor.tank.id = :tid ORDER BY a.alertDate DESC",
            Alert.class)
        .setParameter("tid", tankId)
        .setMaxResults(maxResults)
        .getResultList();
    }

    @Override
    public List<Alert> findLatestForList(int maxResults) {
        return getEntityManager().createQuery(
            "SELECT DISTINCT a FROM Alert a "
            + "LEFT JOIN FETCH a.sensor s "
            + "LEFT JOIN FETCH s.tank "
            + "ORDER BY a.alertDate DESC, a.id DESC",
            Alert.class)
        .setMaxResults(maxResults)
        .getResultList();
    }
    
}
