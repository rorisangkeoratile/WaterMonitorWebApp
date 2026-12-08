/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package za.ac.tut.bl;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import za.ac.tut.entities.Tank;

/**
 *
 * @author Lunga Ngcane
 */
@Stateless
public class TankFacade extends AbstractFacade<Tank> implements TankFacadeLocal {

    @PersistenceContext(unitName = "WaterMonitorWebAppV1PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public TankFacade() {
        super(Tank.class);
    }

    @Override
    public void deleteTank(Long tankId) {
        if (tankId == null) {
            return;
        }

        em.createQuery("DELETE FROM TankPrediction p WHERE p.tank.id = :tankId")
                .setParameter("tankId", tankId)
                .executeUpdate();
        em.createQuery("DELETE FROM TankHistory h WHERE h.tank.id = :tankId")
                .setParameter("tankId", tankId)
                .executeUpdate();
        em.createQuery("DELETE FROM Maintenance m WHERE m.tank.id = :tankId")
                .setParameter("tankId", tankId)
                .executeUpdate();

        Tank tank = em.find(Tank.class, tankId);
        if (tank != null) {
            em.remove(tank);
        }
    }
    
}
