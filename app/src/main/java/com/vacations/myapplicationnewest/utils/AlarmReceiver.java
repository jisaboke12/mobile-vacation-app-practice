package com.vacations.myapplicationnewest.utils;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;

import com.vacations.myapplicationnewest.R;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String alertType = intent.getStringExtra("alert_type");
        String message = "";

        if ("vacation".equals(alertType)) {
            String vacationTitle = intent.getStringExtra("vacation_title");
            boolean isStart = intent.getBooleanExtra("is_start", true);

            if (vacationTitle != null) {
                message = "Your vacation \"" + vacationTitle + "\" is " +
                        (isStart ? "starting" : "ending") + "!";
            } else {
                message = "Your vacation is " + (isStart ? "starting" : "ending") + "!";
            }
        } else if ("excursion".equals(alertType)) {
            String excursionTitle = intent.getStringExtra("excursion_title");
            if (excursionTitle != null) {
                message = "Your excursion \"" + excursionTitle + "\" is starting!";
            } else {
                message = "Your excursion is starting!";
            }
        } else {
            return;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "VACATION_ALERTS")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(alertType.substring(0, 1).toUpperCase() +
                        alertType.substring(1) + " Alert")
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

}
