package com.example.diapcare.activities;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.diapcare.R;
import com.example.diapcare.database.AppDatabase;
import com.example.diapcare.models.Appointment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Calendar;

public class AppointmentFormActivity extends AppCompatActivity {

    TextInputEditText etTitre, etMedecin, etDate, etHeure, etNotes;
    MaterialButton btnSave, btnCancel;
    AppDatabase db;
    Appointment existingAppointment = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment_form);

        db = AppDatabase.getInstance(this);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        etTitre = findViewById(R.id.et_titre);
        etMedecin = findViewById(R.id.et_medecin);
        etDate = findViewById(R.id.et_date);
        etHeure = findViewById(R.id.et_heure);
        etNotes = findViewById(R.id.et_notes);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);

        // DatePicker au clic sur le champ date
        etDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, y, m, d) ->
                    etDate.setText(String.format("%04d-%02d-%02d", y, m + 1, d)),
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        // TimePicker au clic sur le champ heure
        etHeure.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new TimePickerDialog(this, (view, h, min) ->
                    etHeure.setText(String.format("%02d:%02d", h, min)),
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE), true).show();
        });

        // Mode modification : si on reçoit un ID
        int rdvId = getIntent().getIntExtra("appointment_id", -1);
        if (rdvId != -1) {
            new Thread(() -> {
                existingAppointment = db.appointmentDao().getById(rdvId);
                runOnUiThread(() -> {
                    if (existingAppointment != null) {
                        etTitre.setText(existingAppointment.getTitre());
                        etMedecin.setText(existingAppointment.getMedecin());
                        etDate.setText(existingAppointment.getDate());
                        etHeure.setText(existingAppointment.getHeure());
                        etNotes.setText(existingAppointment.getNotes());
                        if (getSupportActionBar() != null)
                            getSupportActionBar().setTitle("Modifier rendez-vous");
                    }
                });
            }).start();
        }

        btnSave.setOnClickListener(v -> enregistrer());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void enregistrer() {
        String titre = etTitre.getText().toString().trim();
        String medecin = etMedecin.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String heure = etHeure.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        if (titre.isEmpty() || date.isEmpty() || heure.isEmpty()) {
            Toast.makeText(this, "Titre, date et heure sont obligatoires", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            Appointment rdv = existingAppointment != null ? existingAppointment : new Appointment();
            rdv.setTitre(titre);
            rdv.setMedecin(medecin);
            rdv.setDate(date);
            rdv.setHeure(heure);
            rdv.setNotes(notes);

            if (existingAppointment != null) {
                db.appointmentDao().update(rdv);
            } else {
                long newId = db.appointmentDao().insert(rdv);
                rdv.setId((int) newId);
            }

            runOnUiThread(() -> {
                planifierNotification(rdv);
                Toast.makeText(this, "Rendez-vous enregistré ✅", Toast.LENGTH_SHORT).show();
                finish();
            });
        }).start();
    }

    private void planifierNotification(Appointment rdv) {
        try {
            String[] dp = rdv.getDate().split("-");
            String[] hp = rdv.getHeure().split(":");

            Calendar cal = Calendar.getInstance();
            cal.set(Integer.parseInt(dp[0]),
                    Integer.parseInt(dp[1]) - 1,
                    Integer.parseInt(dp[2]),
                    Integer.parseInt(hp[0]),
                    Integer.parseInt(hp[1]), 0);
            cal.add(Calendar.MINUTE, -30); // Rappel 30 min avant

            // Ne pas planifier si la date est déjà passée
            if (cal.getTimeInMillis() <= System.currentTimeMillis()) return;

            Intent intent = new Intent(this, NotificationReceiver.class);
            intent.putExtra("titre", "Rappel Rendez-vous 📅");
            intent.putExtra("message", rdv.getTitre() + " dans 30 minutes");

            PendingIntent pi = PendingIntent.getBroadcast(
                    this, rdv.getId(), intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
            } else {
                am.setExact(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}