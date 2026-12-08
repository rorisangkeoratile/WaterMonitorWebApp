package za.ac.tut.bl;

import java.util.Calendar;
import java.util.Date;
import javax.ejb.EJB;
import javax.ejb.Stateless;

@Stateless
public class EnrollmentMaintenanceService {

    @EJB
    private StudentFacadeLocal studentFacade;

    public int expirePreviousYearEnrollments() {
        return studentFacade.expireEnrollmentsBefore(startOfCurrentYear());
    }

    private Date startOfCurrentYear() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.MONTH, Calendar.JANUARY);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }
}
