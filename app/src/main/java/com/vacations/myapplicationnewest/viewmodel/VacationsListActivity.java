package com.vacations.myapplicationnewest.viewmodel;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.vacations.myapplicationnewest.R;
import com.vacations.myapplicationnewest.adapter.VacationAdapter;
import com.vacations.myapplicationnewest.database.AppDatabase;
import com.vacations.myapplicationnewest.entities.Vacation;

import java.util.List;

public class VacationsListActivity extends AppCompatActivity {
    private AppDatabase db;
    private VacationAdapter adapter;

    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacations_list);

        db = AppDatabase.getDatabase(getApplicationContext());


        recyclerView = findViewById(R.id.recyclerview);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new VacationAdapter(new VacationAdapter.VacationClickListener() {
            @Override
            public void onVacationClick(Vacation vacation) {
                Intent intent = new Intent(VacationsListActivity.this, VacationDetailActivity.class);
                intent.putExtra("vacation_id", vacation.getID());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Vacation vacation) {
                showDeleteDialog(vacation);
            }
        });
        recyclerView.setAdapter(adapter);

//        FloatingActionButton fab = findViewById(R.id.fab_add_vacation);
//        fab.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(VacationsListActivity.this, AddVacationActivity.class);
//                startActivity(intent);
//            }
//        });

        Button addVacationButton = findViewById(R.id.add_vacation_button);
        addVacationButton.setOnClickListener(v -> {
            Intent intent = new Intent(VacationsListActivity.this, AddVacationActivity.class);
            startActivity(intent);
        });

        ImageButton backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> finish());

        loadVacations();
    }

    private void loadVacations() {
        new Thread(() -> {
            List<Vacation> vacations = db.vacationDao().getAllVacations();
            runOnUiThread(() -> adapter.setVacations(vacations));
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadVacations();
    }

    private void showDeleteDialog(final Vacation vacation) {
        new Thread(() -> {
            final int excursionCount = db.excursionDao().countExcursions(vacation.getID());

            runOnUiThread(() -> {
                Context dialogContext = new ContextThemeWrapper(VacationsListActivity.this, R.style.CustomDatePickerDialog);
                if (excursionCount > 0) {
                    new AlertDialog.Builder(dialogContext)
                            .setTitle("Cannot Delete Vacation")
                            .setMessage("This vacation has associated excursions. Please delete all excursions first.")
                            .setPositiveButton("OK", null)
                            .show();
                } else {
                    new AlertDialog.Builder(dialogContext)
                            .setTitle("Delete Vacation")
                            .setMessage("Are you sure you want to delete this vacation?")
                            .setPositiveButton("Delete", (dialog, which) -> deleteVacation(vacation))
                            .setNegativeButton("Cancel", null)
                            .show();
                }
            });
        }).start();
    }

    private void deleteVacation(final Vacation vacation) {
        new Thread(() -> {
            db.vacationDao().delete(vacation);
            runOnUiThread(() -> {
                loadVacations();
                Toast.makeText(VacationsListActivity.this,
                        "Vacation deleted", Toast.LENGTH_SHORT).show();
            });
        }).start();
    }

}
