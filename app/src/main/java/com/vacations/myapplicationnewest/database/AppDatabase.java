package com.vacations.myapplicationnewest.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.vacations.myapplicationnewest.DAO.ExcursionDao;
import com.vacations.myapplicationnewest.DAO.VacationDao;
import com.vacations.myapplicationnewest.entities.Excursion;
import com.vacations.myapplicationnewest.entities.Vacation;
import com.vacations.myapplicationnewest.utils.DateConverter;

@Database(entities = {Vacation.class, Excursion.class}, version = 2, exportSchema = false)
@TypeConverters({DateConverter.class})
public abstract class AppDatabase extends RoomDatabase{
    public abstract VacationDao vacationDao();
    public abstract ExcursionDao excursionDao();

    private static volatile AppDatabase INSTANCE;

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE vacations ADD COLUMN startDate INTEGER");
            database.execSQL("ALTER TABLE vacations ADD COLUMN endDate INTEGER");
        }
    };

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "app_database")
                            .fallbackToDestructiveMigration()
                            .addMigrations(MIGRATION_1_2)
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
