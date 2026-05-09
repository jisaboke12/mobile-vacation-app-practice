package com.vacations.myapplicationnewest.DAO;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.vacations.myapplicationnewest.entities.Vacation;

import java.util.List;

@Dao
public interface VacationDao {

    @Query("SELECT * FROM vacations")
    List<Vacation> getAllVacations();

    @Query("SELECT * FROM vacations WHERE ID = :vacationId")
    Vacation getVacationById(Long vacationId);

    @Insert
    long insert(Vacation vacation);

    @Update
    void update(Vacation vacation);

    @Delete
    void delete(Vacation vacation);

    @Query("SELECT * FROM vacations WHERE startDate >= :startDate AND endDate <= :endDate")
    List<Vacation> getVacationsBetweenDates(long startDate, long endDate);

    @Query("SELECT * FROM vacations WHERE vacationName LIKE '%' || :searchQuery || '%'")
    List<Vacation> searchVacations(String searchQuery);

}
