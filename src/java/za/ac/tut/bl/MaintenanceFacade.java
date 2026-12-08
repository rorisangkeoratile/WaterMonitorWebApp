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
import za.ac.tut.entities.Maintenance;

/**
 *
 * @author Lunga Ngcane
 */
@Stateless
public class MaintenanceFacade extends AbstractFacade<Maintenance> implements MaintenanceFacadeLocal {

    @PersistenceContext(unitName = "WaterMonitorWebAppV1PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public MaintenanceFacade() {
        super(Maintenance.class);
    }
    
    public List<Maintenance> findByTank(Long tankId) {
        return getEntityManager().createQuery(
        "SELECT m FROM Maintenance m WHERE m.tank.id = :tid ORDER BY m.serviceDate DESC",
        Maintenance.class)
        .setParameter("tid", tankId)
        .getResultList();
    }
    
}
