package za.ac.tut.entities;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

@Entity(name = "TankHistory")
@Table(name = "history")
public class History implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tank_id")
    private Tank tank;

    @Column(name = "max_level")
    private Double maxLevel;

    @Column(name = "avg_level")
    private Double avgLevel;

    @Column(name = "hourly_depletion_rate")
    private Double hourlyDepletionRate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "calc_date")
    private Date calcDate;

    public History() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Tank getTank() {
        return tank;
    }

    public void setTank(Tank tank) {
        this.tank = tank;
    }

    public Double getMaxLevel() {
        return maxLevel;
    }

    public void setMaxLevel(Double maxLevel) {
        this.maxLevel = maxLevel;
    }

    public Double getAvgLevel() {
        return avgLevel;
    }

    public void setAvgLevel(Double avgLevel) {
        this.avgLevel = avgLevel;
    }

    public Double getHourlyDepletionRate() {
        return hourlyDepletionRate;
    }

    public void setHourlyDepletionRate(Double hourlyDepletionRate) {
        this.hourlyDepletionRate = hourlyDepletionRate;
    }

    public Date getCalcDate() {
        return calcDate;
    }

    public void setCalcDate(Date calcDate) {
        this.calcDate = calcDate;
    }
}
