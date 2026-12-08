package za.ac.tut.bl;

import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import za.ac.tut.entities.Complaint;

@Stateless
public class ComplaintFacade extends AbstractFacade<Complaint> implements ComplaintFacadeLocal {

    @PersistenceContext(unitName = "WaterMonitorWebAppV1PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public ComplaintFacade() {
        super(Complaint.class);
    }

    @Override
    public List<Complaint> findBySubmittedUser(Long userId) {
        return getEntityManager().createQuery(
                "SELECT c FROM Complaint c WHERE c.submittedBy.id = :userId "
                + "ORDER BY c.createdDate DESC, c.id DESC",
                Complaint.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public List<Complaint> findAllForAdmin() {
        return getEntityManager().createQuery(
                "SELECT c FROM Complaint c ORDER BY c.createdDate DESC, c.id DESC",
                Complaint.class)
                .getResultList();
    }

    @Override
    public List<Complaint> findForTechnician(Long technicianId) {
        return getEntityManager().createQuery(
                "SELECT c FROM Complaint c WHERE c.status IS NULL OR c.status <> :resolvedStatus "
                + "ORDER BY c.createdDate DESC, c.id DESC",
                Complaint.class)
                .setParameter("resolvedStatus", Complaint.STATUS_RESOLVED)
                .getResultList();
    }
}
