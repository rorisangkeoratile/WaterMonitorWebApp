/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.bl;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import za.ac.tut.entities.Technician;

/**
 *
 * @author Lunga Ngcane
 */
@Stateless
public class TechnicianFacade extends AbstractFacade<Technician> implements TechnicianFacadeLocal {

    @PersistenceContext(unitName = "WaterMonitorWebAppV1PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public TechnicianFacade() {
        super(Technician.class);
    }

    @Override
    public Technician findByTechnicianId(Integer technicianId) {
        return getEntityManager().createQuery(
                "SELECT t FROM Technician t WHERE t.technicianId = :technicianId", Technician.class)
                .setParameter("technicianId", technicianId)
                .getSingleResult();
    }
    
}
