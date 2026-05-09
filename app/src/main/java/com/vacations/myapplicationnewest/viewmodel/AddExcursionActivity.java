package com.vacations.myapplicationnewest.viewmodel;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.vacations.myapplicationnewest.R;
import com.vacations.myapplicationnewest.database.AppDatabase;
import com.vacations.myapplicationnewest.entities.Excursion;
import com.vacations.myapplicationnewest.entities.Vacation;
import com.vacations.myapplicationnewest.utils.AlarmReceiver;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddExcursionActivity extends AppCompatActivity {

    private static final String TAG = "AddExcursionActivity";
    private EditText excursionNameInput;
    private Button dateButton;
    private CheckBox setAlertCheckbox;
    private Date excursionDate;
    private AppDatabase db;
    private Long vacationId;
    private Long excursionId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_excursion);

        db = AppDatabase.getDatabase(getApplicationContext());

        vacationId = getIntent().getLongExtra("vacation_id", -1);
        excursionId = getIntent().getLongExtra("excursion_id", -1);

        Log.d(TAG, "onCreate: vacationId = " + vacationId + ", excursionId = " + excursionId);

        excursionNameInput = findViewById(R.id.excursion_name_input);
        dateButton = findViewById(R.id.excursion_date_button);
        setAlertCheckbox = findViewById(R.id.set_alert_checkbox);

        dateButton.setOnClickListener(v -> showDatePicker());

        Button saveButton = findViewById(R.id.save_excursion_button);
        saveButton.setText(excursionId != -1 ? "Update Excursion" : "Save Excursion");
        saveButton.setOnClickListener(v -> saveExcursion());

        if (excursionId != -1) {
            loadExcursionData();
        }

        ImageButton backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> finish());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        if (excursionDate != null) {
            calendar.setTime(excursionDate);
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                new ContextThemeWrapper(this, R.style.CustomDatePickerDialog),
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth);
                    excursionDate = selectedDate.getTime();
                    dateButton.setText(String.format("Date: %d/%d/%d", month + 1, dayOfMonth, year));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.show();
    }

    private void loadExcursionData() {
        Log.d(TAG, "Loading excursion data for ID: " + excursionId);
        new Thread(() -> {
            try {
                Excursion excursion = db.excursionDao().getExcursionById(excursionId);
                if (excursion != null) {
                    Log.d(TAG, "Found excursion: " + excursion.getExcursionName());
                    runOnUiThread(() -> {
                        excursionNameInput.setText(excursion.getExcursionName());
                        excursionDate = excursion.getExcursionDate();
                        setAlertCheckbox.setChecked(excursion.isHasAlert());
                        if (excursionDate != null) {
                            updateDateButtonText();
                        }
                    });
                } else {
                    Log.e(TAG, "Excursion not found for ID: " + excursionId);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error loading excursion: " + e.getMessage());
            }
        }).start();
    }

    private void updateDateButtonText() {
        if (excursionDate != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
            String dateStr = dateFormat.format(excursionDate);
            dateButton.setText("Date: " + dateStr);
        }
    }

    private void saveExcursion() {
        String name = excursionNameInput.getText().toString().trim();
        Log.d("AddExcursionActivity", "Save button clicked - Name: " + name +
                ", Date: " + excursionDate + ", VacationId: " + vacationId +
                ", ExcursionId: " + excursionId);

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter an excursion title", Toast.LENGTH_SHORT).show();
            return;
        }

        if (excursionDate == null) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                Vacation vacation = db.vacationDao().getVacationById(vacationId);
                if (vacation == null) {
                    Log.e(TAG, "Vacation not found for ID: " + vacationId);
                    runOnUiThread(() -> Toast.makeText(this, "Error: Vacation not found",
                            Toast.LENGTH_SHORT).show());
                    return;
                }

                if (excursionDate.before(vacation.getStartDate()) ||
                        excursionDate.after(vacation.getEndDate())) {
                    Log.d(TAG, "Date validation failed");
                    runOnUiThread(() -> Toast.makeText(this,
                            "Excursion date must be within vacation dates",
                            Toast.LENGTH_SHORT).show());
                    return;
                }

                Excursion excursion = new Excursion(name, vacationId, excursionDate);
                excursion.setHasAlert(setAlertCheckbox.isChecked());

                if (excursionId != -1) {
                    // Update existing excursion
                    excursion.setID(excursionId);
                    Log.d(TAG, "Updating excursion with ID: " + excursionId);
                    db.excursionDao().update(excursion);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Excursion updated", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                } else {
                    Log.d(TAG, "Creating new excursion");
                    long newId = db.excursionDao().insert(excursion);
                    Log.d(TAG, "Created excursion with ID: " + newId);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Excursion saved successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }
                scheduleExcursionAlarm(excursion);
            } catch (Exception e) {
                Log.e(TAG, "Error saving excursion: " + e.getMessage());
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error saving excursion: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private boolean canScheduleAlarms() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            return alarmManager.canScheduleExactAlarms();
        }
        return true;
    }

    private void scheduleExcursionAlarm(Excursion excursion) {
        if (!canScheduleAlarms()) {
            Toast.makeText(this, "Please allow the app to schedule exact alarms in settings.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("alert_type", "excursion");
        intent.putExtra("excursion_title", excursion.getExcursionName());



        if (excursion.getExcursionDate() != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (!alarmManager.canScheduleExactAlarms()) {
                    new AlertDialog.Builder(this)
                            .setTitle("Permission Required")
                            .setMessage("This app needs permission to schedule exact alarms for notifications. Please enable it in settings.")
                            .setPositiveButton("Open Settings", (dialog, which) -> {
                                openAlarmSettings();
                            })
                            .setNegativeButton("Cancel", (dialog, which) -> {
                                Toast.makeText(this, "Alarms won't be scheduled without permission",
                                        Toast.LENGTH_LONG).show();
                            })
                            .show();
                    return;
                }
            }
        }


        PendingIntent pendingIntent = PendingIntent.getBroadcast(this,
                (int) excursion.getID(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarmManager.setExact(AlarmManager.RTC_WAKEUP,
                excursion.getExcursionDate().getTime(), pendingIntent);
    }


    private void openAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent intent = new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
            intent.setData(Uri.parse("package:" + getPackageName()));
            try {
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Unable to open settings", Toast.LENGTH_SHORT).show();
            }
        }
    }

}
