package com.vacations.myapplicationnewest.viewmodel;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.vacations.myapplicationnewest.R;
import com.vacations.myapplicationnewest.adapter.ExcursionAdapter;
import com.vacations.myapplicationnewest.database.AppDatabase;
import com.vacations.myapplicationnewest.entities.Excursion;

import java.util.List;

public class ExcursionsActivity extends AppCompatActivity {

    private AppDatabase db;
    private RecyclerView recyclerView;
    private ExcursionAdapter adapter;
    private Long vacationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursions);

        vacationId = getIntent().getLongExtra("vacation_id", -1);
        if (vacationId == -1) {
            Toast.makeText(this, "Error: No vacation selected", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = AppDatabase.getDatabase(getApplicationContext());

        recyclerView = findViewById(R.id.excursions_recyclerview);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ExcursionAdapter(new ExcursionAdapter.ExcursionClickListener() {
            @Override
            public void onEditClick(Excursion excursion) {
                Intent intent = new Intent(ExcursionsActivity.this, AddExcursionActivity.class);
                intent.putExtra("excursion_id", excursion.getID());
                intent.putExtra("vacation_id", vacationId);
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Excursion excursion) {
                showDeleteDialog(excursion);
            }
        }, this);

        recyclerView.setAdapter(adapter);

        Button addButton = findViewById(R.id.add_excursion_button);
        addButton.setOnClickListener(v -> {
            Intent intent = new Intent(ExcursionsActivity.this, AddExcursionActivity.class);
            intent.putExtra("vacation_id", vacationId);
            startActivity(intent);
        });

        ImageButton backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> finish());

        loadExcursions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExcursions();
    }

    private void loadExcursions() {
        new Thread(() -> {
            List<Excursion> excursions = db.excursionDao().getExcursionsForVacation(vacationId);
            runOnUiThread(() -> adapter.setExcursions(excursions));
        }).start();
    }

    private void showDeleteDialog(Excursion excursion) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Excursion")
                .setMessage("Are you sure you want to delete this excursion?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    new Thread(() -> {
                        db.excursionDao().delete(excursion);
                        runOnUiThread(() -> {
                            loadExcursions(); // Reload the list after deletion
                            Toast.makeText(this, "Excursion deleted", Toast.LENGTH_SHORT).show();
                        });
                    }).start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

}
