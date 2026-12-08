package za.ac.tut.bl;

import javax.ejb.Local;

@Local
public interface AnalyticsServiceLocal {

    AnalyticsResult analyzeTank(Long tankId);
}
