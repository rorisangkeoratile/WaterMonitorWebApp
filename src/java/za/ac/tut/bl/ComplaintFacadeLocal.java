package za.ac.tut.bl;

import java.util.List;
import javax.ejb.Local;
import za.ac.tut.entities.Complaint;

@Local
public interface ComplaintFacadeLocal {

    void create(Complaint complaint);

    void edit(Complaint complaint);

    void remove(Complaint complaint);

    Complaint find(Object id);

    List<Complaint> findAll();

    List<Complaint> findRange(int[] range);

    List<Complaint> findBySubmittedUser(Long userId);

    List<Complaint> findAllForAdmin();

    List<Complaint> findForTechnician(Long technicianId);

    int count();
}
