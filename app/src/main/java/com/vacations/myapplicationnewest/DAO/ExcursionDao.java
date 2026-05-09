package com.vacations.myapplicationnewest.DAO;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.vacations.myapplicationnewest.entities.Excursion;

import java.util.List;

@Dao
public interface ExcursionDao {

    @Query("SELECT * FROM excursions")
    List<Excursion> getAllExcursions();

    @Query("SELECT * FROM excursions WHERE vacationID = :vacationId")
    List<Excursion> getExcursionsForVacation(long vacationId);

    @Insert
    long insert(Excursion excursion);

    @Update
    void update(Excursion excursion);

    @Delete
    void delete(Excursion excursion);

    @Query("SELECT COUNT(*) FROM excursions WHERE vacationID = :vacationId")
    int countExcursions(Long vacationId);

    @Query("SELECT * FROM excursions WHERE ID = :excursionId")
    Excursion getExcursionById(long excursionId);

}
