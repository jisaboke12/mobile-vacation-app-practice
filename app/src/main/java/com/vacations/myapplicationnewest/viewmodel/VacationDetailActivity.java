package com.vacations.myapplicationnewest.viewmodel;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextThemeWrapper;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.vacations.myapplicationnewest.R;
import com.vacations.myapplicationnewest.adapter.ExcursionAdapter;
import com.vacations.myapplicationnewest.database.AppDatabase;
import com.vacations.myapplicationnewest.entities.Excursion;
import com.vacations.myapplicationnewest.entities.Vacation;
import com.vacations.myapplicationnewest.utils.AlarmReceiver;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class VacationDetailActivity extends AppCompatActivity {

    private AppDatabase db;
    private Long vacationId;
    private RecyclerView excursionsRecyclerView;
    private ExcursionAdapter adapter;
    private TextView vacationTitle;
    private TextView destinationText;
    private TextView datesText;
    private TextView alertStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_details);

        vacationId = getIntent().getLongExtra("vacation_id", -1);
        if (vacationId == -1) {
            Toast.makeText(this, "Error: Vacation not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeViews();

        db = AppDatabase.getDatabase(getApplicationContext());

        setupRecyclerView();

        setupButtons();

        loadVacationData();

        Button shareButton = findViewById(R.id.share_vacation_button);
        shareButton.setOnClickListener(v -> shareVacationDetails());
    }

    private void initializeViews() {
        vacationTitle = findViewById(R.id.vacation_title);
        destinationText = findViewById(R.id.destination_text);
        datesText = findViewById(R.id.dates_text);
        alertStatus = findViewById(R.id.alert_status);
        excursionsRecyclerView = findViewById(R.id.excursions_list);
    }

    private void setupRecyclerView() {
        excursionsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ExcursionAdapter(new ExcursionAdapter.ExcursionClickListener() {
            @Override
            public void onEditClick(Excursion excursion) {
                Intent intent = new Intent(VacationDetailActivity.this, AddExcursionActivity.class);
                intent.putExtra("excursion_id", excursion.getID());
                intent.putExtra("vacation_id", vacationId);
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Excursion excursion) {
                showDeleteExcursionDialog(excursion);
            }
        }, this);

        excursionsRecyclerView.setAdapter(adapter);
    }

    private void setupButtons() {
        Button editVacationButton = findViewById(R.id.edit_vacation_button);
        editVacationButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddVacationActivity.class);
            intent.putExtra("vacation_id", vacationId);
            intent.putExtra("is_edit", true);
            startActivity(intent);
        });

        Button addExcursionButton = findViewById(R.id.add_excursion_button);
        addExcursionButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddExcursionActivity.class);
            intent.putExtra("vacation_id", vacationId);
            startActivity(intent);
        });

        ImageButton backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadVacationData();
    }

    private void loadVacationData() {
        new Thread(() -> {
            try {
                Vacation vacation = db.vacationDao().getVacationById(vacationId);
                if (vacation != null) {
                    runOnUiThread(() -> {
                        updateVacationUI(vacation);
                    });
                }

                List<Excursion> excursions = db.excursionDao().getExcursionsForVacation(vacationId);
                runOnUiThread(() -> adapter.setExcursions(excursions));
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error loading data: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void updateVacationUI(Vacation vacation) {
        vacationTitle.setText(vacation.getVacationName());
        destinationText.setText("Destination: " + vacation.getDestination());

        SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
        String startDateStr = vacation.getStartDate() != null ?
                dateFormat.format(vacation.getStartDate()) : "Not set";
        String endDateStr = vacation.getEndDate() != null ?
                dateFormat.format(vacation.getEndDate()) : "Not set";
        datesText.setText("Dates: " + startDateStr + " - " + endDateStr);

        alertStatus.setText("Alerts: " + (vacation.isHasAlert() ? "On" : "Off"));
    }

    private void showDeleteExcursionDialog(Excursion excursion) {
        Context dialogContext = new ContextThemeWrapper(this, R.style.CustomDatePickerDialog);
        new AlertDialog.Builder(dialogContext)
                .setTitle("Delete Excursion")
                .setMessage("Are you sure you want to delete this excursion?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    new Thread(() -> {
                        try {
                            db.excursionDao().delete(excursion);
                            runOnUiThread(() -> {
                                loadVacationData();
                                Toast.makeText(this, "Excursion deleted",
                                        Toast.LENGTH_SHORT).show();
                            });
                        } catch (Exception e) {
                            runOnUiThread(() -> {
                                Toast.makeText(this, "Error deleting excursion: " +
                                        e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                        }
                    }).start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void shareVacationDetails() {
        // Create the share message
        String shareMessage = "Vacation Details:\n" +
                "Place: " + vacationTitle.getText().toString() + "\n" +
                destinationText.getText().toString() + "\n" +
                datesText.getText().toString() + "\n" +
                alertStatus.getText().toString();

        // Create an intent to share the message
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);

        // Start the sharing activity
        startActivity(Intent.createChooser(shareIntent, "Share Vacation Details"));
    }

    private void cancelVacationAlarms(Vacation vacation) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);


        Intent startIntent = new Intent(this, AlarmReceiver.class);
        PendingIntent startPendingIntent = PendingIntent.getBroadcast(this,
                (int) (vacation.getID() * 2), startIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarmManager.cancel(startPendingIntent);


        Intent endIntent = new Intent(this, AlarmReceiver.class);
        PendingIntent endPendingIntent = PendingIntent.getBroadcast(this,
                (int) (vacation.getID() * 2 + 1), endIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarmManager.cancel(endPendingIntent);
    }

}
