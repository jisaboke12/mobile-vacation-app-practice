package com.vacations.myapplicationnewest.entities;

import androidx.room.Entity;

import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(tableName = "vacations")
public class Vacation {

    @PrimaryKey(autoGenerate = true)
    private Long ID;

    private String vacationName;
    private String destination;
    private Date startDate;
    private Date endDate;
    private boolean hasAlert;

    public Vacation(String vacationName, String destination) {
        this.vacationName = vacationName;
        this.destination = destination;
        this.startDate = null;
        this.endDate = null;
        this.hasAlert = false;
    }

    @Ignore
    public Vacation(String vacationName, String destination, Date startDate, Date endDate) {
        this.vacationName = vacationName;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.hasAlert = false;
    }

    @Ignore
    public Vacation() {
    }

    public Long getID() {
        return ID;
    }

    public void setID(Long ID) {
        this.ID = ID;
    }

    public String getVacationName() {
        return vacationName;
    }

    public void setVacationName(String vacationName) {
        this.vacationName = vacationName;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public boolean isHasAlert() {
        return hasAlert;
    }

    public void setHasAlert(boolean hasAlert) {
        this.hasAlert = hasAlert;
    }

    @Override
    public String toString() {
        return vacationName + "-" + destination;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if(!(o instanceof Vacation)) return false;
        Vacation vacation = (Vacation) o;
        return ID != null && ID.equals(vacation.ID);
    }

    @Override
    public int hashCode() {
        return ID != null ? ID.hashCode() : 0;
    }

}
