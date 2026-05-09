package com.vacations.myapplicationnewest.viewmodel;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.vacations.myapplicationnewest.R;
import com.vacations.myapplicationnewest.database.AppDatabase;
import com.vacations.myapplicationnewest.entities.Vacation;
import com.vacations.myapplicationnewest.utils.AlarmReceiver;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddVacationActivity extends AppCompatActivity {
    private static final String TAG = "AddVacationActivity";
    private EditText vacationNameInput;
    private EditText destinationInput;
    private Button startDateButton;
    private Button endDateButton;
    private CheckBox setAlertCheckbox;
    private String startDateStr = null;
    private String endDateStr = null;
    private AppDatabase db;
    private boolean isEdit = false;
    private Long vacationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_vacation);
        
        db = AppDatabase.getDatabase(getApplicationContext());

        vacationNameInput = findViewById(R.id.vacation_name_input);
        destinationInput = findViewById(R.id.vacation_destination_input);
        startDateButton = findViewById(R.id.start_date_button);
        endDateButton = findViewById(R.id.end_date_button);
        setAlertCheckbox = findViewById(R.id.set_alert_checkbox);

        isEdit = getIntent().getBooleanExtra("is_edit", false);
        vacationId = getIntent().getLongExtra("vacation_id", -1);

        if (isEdit && vacationId != -1) {
            loadVacationData();
        }

        startDateButton.setOnClickListener(v -> showDatePicker(true));
        endDateButton.setOnClickListener(v -> showDatePicker(false));

        Button buttonSave = findViewById(R.id.save_vacation_button);
        buttonSave.setOnClickListener(v -> saveVacation());

        ImageButton buttonBack = findViewById(R.id.back_button);
        buttonBack.setOnClickListener(v -> finish());

        Button addExcursionsButton = findViewById(R.id.add_excursions_button);

        if (!isEdit) {
            addExcursionsButton.setEnabled(false);
            addExcursionsButton.setAlpha(0.5f);
        }

        addExcursionsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (vacationId != null && vacationId != -1) {
                    Intent intent = new Intent(AddVacationActivity.this, AddExcursionActivity.class);
                    intent.putExtra("vacation_id", vacationId);
                    startActivity(intent);
                } else {
                    Toast.makeText(AddVacationActivity.this,
                            "Please save the vacation first", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadVacationData() {
        new Thread(() -> {
            final Vacation vacation = db.vacationDao().getVacationById(vacationId);
            runOnUiThread(() -> {
                vacationNameInput.setText(vacation.getVacationName());
                destinationInput.setText(vacation.getDestination());

                SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
                if (vacation.getStartDate() != null) {
                    startDateStr = dateFormat.format(vacation.getStartDate());
                    startDateButton.setText("Start Date: " + startDateStr);
                }
                if (vacation.getEndDate() != null) {
                    endDateStr = dateFormat.format(vacation.getEndDate());
                    endDateButton.setText("End Date: " + endDateStr);
                }
                setAlertCheckbox.setChecked(vacation.isHasAlert());
            });
        }).start();
    }

    private void showDatePicker(boolean isStartDate) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                new ContextThemeWrapper(this, R.style.CustomDatePickerDialog),
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth);
                    String dateString = new SimpleDateFormat("MM/dd/yyyy", Locale.US)
                            .format(selectedDate.getTime());

                    if (isStartDate) {
                        startDateStr = dateString;
                        startDateButton.setText(dateString);
                    } else {
                        endDateStr = dateString;
                        endDateButton.setText(dateString);
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void saveVacation() {
        String title = vacationNameInput.getText().toString().trim();
        String destination = destinationInput.getText().toString().trim();

        if (title.isEmpty() || destination.isEmpty() ||
                startDateStr == null || endDateStr == null) {
            Toast.makeText(this, "Please fill in all fields and select dates", Toast.LENGTH_SHORT).show();
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
        final Date startDate;
        final Date endDate;
        try {
            startDate = sdf.parse(startDateStr);
            endDate = sdf.parse(endDateStr);
        } catch (java.text.ParseException e) {
            Toast.makeText(this, "Error parsing dates", Toast.LENGTH_SHORT).show();
            return;
        }

        if (startDate == null || endDate == null) {
            Toast.makeText(this, "Please select a start and end date", Toast.LENGTH_SHORT).show();
            return;
        }

        if (endDate.before(startDate)) {
            Toast.makeText(this, "End date must be after start date", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                Vacation vacationToSchedule;
                if (isEdit && vacationId != null) {
                    Vacation vacation = db.vacationDao().getVacationById(vacationId);
                    if (vacation == null) {
                        throw new Exception("Could not find vacation to update");
                    }
                    vacation.setVacationName(title);
                    vacation.setDestination(destination);
                    vacation.setStartDate(startDate);
                    vacation.setEndDate(endDate);
                    vacation.setHasAlert(setAlertCheckbox.isChecked());
                    db.vacationDao().update(vacation);
                    vacationToSchedule = vacation;

                    runOnUiThread(() -> {
                        Toast.makeText(this, "Vacation updated successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                } else {
                    Vacation newVacation = new Vacation(title, destination, startDate, endDate);
                    newVacation.setHasAlert(setAlertCheckbox.isChecked());
                    long newId = db.vacationDao().insert(newVacation);
                    newVacation.setID(newId);  // Set the ID after insertion
                    vacationId = newId;
                    isEdit = true;
                    vacationToSchedule = newVacation;

                    runOnUiThread(() -> {
                        Button addExcursionsButton = findViewById(R.id.add_excursions_button);
                        addExcursionsButton.setEnabled(true);
                        addExcursionsButton.setAlpha(1.0f);
                        Toast.makeText(this, "Vacation saved. You can now add excursions.",
                                Toast.LENGTH_SHORT).show();
                    });
                }
                if (setAlertCheckbox.isChecked()) {
                    scheduleAlarms(vacationToSchedule);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error saving vacation: " + e.getMessage());
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error saving vacation: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void scheduleAlarms(Vacation vacation) {
        if (!canScheduleAlarms()) {
            runOnUiThread(() -> {
                Toast.makeText(this, "Please allow the app to schedule exact alarms in settings.",
                        Toast.LENGTH_LONG).show();
            });
            return;
        }

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        if (vacation.getStartDate() != null) {
            Intent startIntent = new Intent(this, AlarmReceiver.class);
            startIntent.putExtra("alert_type", "vacation");
            startIntent.putExtra("vacation_title", vacation.getVacationName());
            startIntent.putExtra("is_start", true);

            PendingIntent startPendingIntent = PendingIntent.getBroadcast(this,
                    (int) (vacation.getID() * 2), startIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            alarmManager.setExact(AlarmManager.RTC_WAKEUP,
                    vacation.getStartDate().getTime(), startPendingIntent);
        }

        if (vacation.getEndDate() != null) {
            Intent endIntent = new Intent(this, AlarmReceiver.class);
            endIntent.putExtra("alert_type", "vacation");
            endIntent.putExtra("vacation_title", vacation.getVacationName());
            endIntent.putExtra("is_start", false);

            PendingIntent endPendingIntent = PendingIntent.getBroadcast(this,
                    (int) (vacation.getID() * 2 + 1), endIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            alarmManager.setExact(AlarmManager.RTC_WAKEUP,
                    vacation.getEndDate().getTime(), endPendingIntent);
        }
    }

    private boolean canScheduleAlarms() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            return alarmManager.canScheduleExactAlarms();
        }
        return true;
    }

} 