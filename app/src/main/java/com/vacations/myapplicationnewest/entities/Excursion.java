package com.vacations.myapplicationnewest.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.vacations.myapplicationnewest.utils.DateConverter;

import java.util.Date;

@Entity(tableName = "excursions",
        foreignKeys = @ForeignKey(
                entity = Vacation.class,
                parentColumns = "ID",
                childColumns = "vacationID",
                onDelete = ForeignKey.RESTRICT),
        indices = {@Index("vacationID")})
public class Excursion {

    @PrimaryKey(autoGenerate = true)
    private long ID;

    @ColumnInfo(name = "vacationID")
    private long vacationID;

    private String excursionName;

    @TypeConverters(DateConverter.class)
    private Date excursionDate;

    private boolean hasAlert;

    public Excursion(String excursionName, long vacationID, Date excursionDate) {
        this.excursionName = excursionName;
        this.vacationID = vacationID;
        this.excursionDate = excursionDate;
        this.hasAlert = false;
    }

    @Ignore
    public Excursion(String excursionName, long vacationID) {
        this.excursionName = excursionName;
        this.vacationID = vacationID;
        this.excursionDate = null;
        this.hasAlert = false;
    }

    public long getID() {
        return ID;
    }

    public void setID(long ID) {
        this.ID = ID;
    }

    public String getExcursionName() {
        return excursionName;
    }

    public void setExcursionName(String excursionName) {
        this.excursionName = excursionName;
    }

    public long getVacationID() {
        return vacationID;
    }

    public void setVacationID(long vacationID) {
        this.vacationID = vacationID;
    }

    public Date getExcursionDate() {
        return excursionDate;
    }

    public void setExcursionDate(Date excursionDate) {
        this.excursionDate = excursionDate;
    }

    public boolean isHasAlert() {
        return hasAlert;
    }

    public void setHasAlert(boolean hasAlert) {
        this.hasAlert = hasAlert;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Excursion)) return false;
        Excursion excursion = (Excursion) o;
        return ID == excursion.ID;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(ID);
    }

    @Override
    public String toString() {
        return excursionName + " on " + excursionDate;
    }

}
