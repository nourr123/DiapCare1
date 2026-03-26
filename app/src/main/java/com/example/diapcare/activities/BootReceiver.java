package com.example.diapcare.activities;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import com.example.diapcare.database.AppDatabase;
import com.example.diapcare.models.Medication;
import java.util.Calendar;
import java.util.List;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            replanifierMedicaments(context);
        }
    }

    private void replanifierMedicaments(Context context) {
        new Thread(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(context);
                List<Medication> medications = db.medicationDao().getAllActiveMedications();

                if (medications == null || medications.isEmpty()) return;

                AlarmManager alarmManager = (AlarmManager)
                        context.getSystemService(Context.ALARM_SERVICE);

                for (Medication medication : medications) {
                    String timesJson = medication.getTimes();
                    if (timesJson == null) continue;

                    timesJson = timesJson.replace("[", "")
                            .replace("]", "")
                            .replace("\"", "");
                    String[] times = timesJson.split(",");

                    for (int i = 0; i < times.length; i++) {
                        String time = times[i].trim();
                        String[] parts = time.split(":");
                        if (parts.length != 2) continue;

                        int heure = Integer.parseInt(parts[0]);
                        int minute = Integer.parseInt(parts[1]);

                        Calendar cal = Calendar.getInstance();
                        cal.set(Calendar.HOUR_OF_DAY, heure);
                        cal.set(Calendar.MINUTE, minute);
                        cal.set(Calendar.SECOND, 0);

                        if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
                            cal.add(Calendar.DAY_OF_MONTH, 1);
                        }

                        Intent notifIntent = new Intent(context, NotificationReceiver.class);
                        notifIntent.putExtra("titre", "💊 Rappel médicament");
                        notifIntent.putExtra("message", "Il est l'heure de prendre : "
                                + medication.getName() + " — " + medication.getDosage());

                        int alarmId = medication.getId() * 100 + i;

                        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                                context, alarmId, notifIntent,
                                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

                        // Correction erreur canScheduleExactAlarms
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            if (alarmManager.canScheduleExactAlarms()) {
                                alarmManager.setExactAndAllowWhileIdle(
                                        AlarmManager.RTC_WAKEUP,
                                        cal.getTimeInMillis(), pendingIntent);
                            } else {
                                // Fallback si permission non accordée
                                alarmManager.set(
                                        AlarmManager.RTC_WAKEUP,
                                        cal.getTimeInMillis(), pendingIntent);
                            }
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            alarmManager.setExactAndAllowWhileIdle(
                                    AlarmManager.RTC_WAKEUP,
                                    cal.getTimeInMillis(), pendingIntent);
                        } else {
                            alarmManager.setExact(
                                    AlarmManager.RTC_WAKEUP,
                                    cal.getTimeInMillis(), pendingIntent);
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}