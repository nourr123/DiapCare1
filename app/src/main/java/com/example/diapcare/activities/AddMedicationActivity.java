package com.example.diapcare.activities;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.diapcare.R;
import com.example.diapcare.database.AppDatabase;
import com.example.diapcare.models.Medication;
import com.example.diapcare.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddMedicationActivity extends AppCompatActivity {

    private TextInputEditText etMedName, etDosage, etIntervalMinutes, etFirstTime;
    private Spinner spFrequency;
    private ChipGroup chipGroupTimes;
    private MaterialButton btnSave, btnCancel;
    private TextView tvIntervalInfo;

    private AppDatabase database;
    private SessionManager sessionManager;
    private List<String> selectedTimes = new ArrayList<>();
    private int frequencyPerDay = 1;
    private int intervalMinutes = 0; // ← en minutes maintenant

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medication);

        database = AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);

        initViews();
        setupToolbar();
        setupSpinner();
        setupListeners();
    }

    private void initViews() {
        etMedName = findViewById(R.id.et_med_name);
        etDosage = findViewById(R.id.et_dosage);
        spFrequency = findViewById(R.id.sp_frequency);
        etIntervalMinutes = findViewById(R.id.et_interval_hours); // même ID XML
        etFirstTime = findViewById(R.id.et_first_time);
        chipGroupTimes = findViewById(R.id.chip_group_times);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);
        tvIntervalInfo = findViewById(R.id.tv_interval_info);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void setupSpinner() {
        String[] frequencies = {
                "1 fois par jour",
                "2 fois par jour",
                "3 fois par jour",
                "4 fois par jour"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, frequencies);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFrequency.setAdapter(adapter);

        spFrequency.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view,
                                       int position, long id) {
                frequencyPerDay = position + 1;
                generateTimesIfReady();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void generateTimesIfReady() {
        String intervalStr = etIntervalMinutes.getText().toString().trim();
        String firstTime = etFirstTime.getText().toString().trim();

        if (!TextUtils.isEmpty(intervalStr) && !TextUtils.isEmpty(firstTime)) {
            try {
                intervalMinutes = Integer.parseInt(intervalStr);
                if (intervalMinutes >= 1 && intervalMinutes <= 1440) {
                    generateTimes(firstTime);
                }
            } catch (NumberFormatException e) {
                // Ignorer
            }
        }
    }

    private void generateTimes(String firstTime) {
        String intervalStr = etIntervalMinutes.getText().toString().trim();

        if (TextUtils.isEmpty(intervalStr)) {
            tvIntervalInfo.setText("Veuillez saisir l'espacement entre les prises");
            tvIntervalInfo.setVisibility(View.VISIBLE);
            return;
        }

        try {
            intervalMinutes = Integer.parseInt(intervalStr);

            if (intervalMinutes < 1) {
                tvIntervalInfo.setText("L'espacement doit être au moins 1 minute");
                tvIntervalInfo.setVisibility(View.VISIBLE);
                return;
            }

            if (intervalMinutes > 1440) {
                tvIntervalInfo.setText(
                        "L'espacement ne peut pas dépasser 1440 minutes (24h)");
                tvIntervalInfo.setVisibility(View.VISIBLE);
                return;
            }

            // Vérification cohérence totale
            int totalMinutes = intervalMinutes * frequencyPerDay;
            if (totalMinutes > 1440) {
                int totalH = totalMinutes / 60;
                int totalM = totalMinutes % 60;
                String totalStr = totalM == 0
                        ? totalH + "h"
                        : totalH + "h" + totalM + "min";
                tvIntervalInfo.setText(
                        "⚠️ Attention: " + totalStr + " au total dépasse 24h !");
                tvIntervalInfo.setVisibility(View.VISIBLE);
            } else {
                tvIntervalInfo.setVisibility(View.GONE);
            }

        } catch (NumberFormatException e) {
            tvIntervalInfo.setText("Veuillez saisir un nombre valide");
            tvIntervalInfo.setVisibility(View.VISIBLE);
            return;
        }

        if (TextUtils.isEmpty(firstTime)) return;

        selectedTimes.clear();
        chipGroupTimes.removeAllViews();

        String[] parts = firstTime.split(":");
        if (parts.length != 2) {
            Toast.makeText(this,
                    "Format d'heure invalide. Utilisez HH:MM",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int startHour = Integer.parseInt(parts[0]);
            int startMinute = Integer.parseInt(parts[1]);

            if (startHour < 0 || startHour > 23
                    || startMinute < 0 || startMinute > 59) {
                Toast.makeText(this,
                        "Heure invalide. Utilisez 00:00 à 23:59",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, startHour);
            calendar.set(Calendar.MINUTE, startMinute);

            SimpleDateFormat timeFormat =
                    new SimpleDateFormat("HH:mm", Locale.getDefault());

            for (int i = 0; i < frequencyPerDay; i++) {
                String time = timeFormat.format(calendar.getTime());
                selectedTimes.add(time);
                addTimeChip(time);
                calendar.add(Calendar.MINUTE, intervalMinutes); // ← MINUTE
            }

            if (selectedTimes.size() == frequencyPerDay) {
                // Affichage lisible de l'intervalle
                String intervalDisplay;
                if (intervalMinutes >= 60 && intervalMinutes % 60 == 0) {
                    intervalDisplay = (intervalMinutes / 60) + "h";
                } else if (intervalMinutes >= 60) {
                    intervalDisplay = (intervalMinutes / 60) + "h"
                            + (intervalMinutes % 60) + "min";
                } else {
                    intervalDisplay = intervalMinutes + " min";
                }

                tvIntervalInfo.setText("✅ " + frequencyPerDay
                        + " horaires générés (toutes les " + intervalDisplay + ")");
                tvIntervalInfo.setTextColor(getColor(R.color.accent_dark));
                tvIntervalInfo.setVisibility(View.VISIBLE);
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Format d'heure invalide. Utilisez HH:MM",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void addTimeChip(String time) {
        Chip chip = new Chip(this);
        chip.setText(time);
        chip.setCloseIconVisible(false);
        chip.setEnabled(false);
        chip.setChipBackgroundColorResource(R.color.primary_light);
        chipGroupTimes.addView(chip);
    }

    private void setupListeners() {
        etIntervalMinutes.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) generateTimesIfReady();
        });

        etFirstTime.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) generateTimesIfReady();
        });

        etIntervalMinutes.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                generateTimesIfReady();
            }
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        etFirstTime.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                generateTimesIfReady();
            }
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        btnSave.setOnClickListener(v -> saveMedication());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveMedication() {
        String name = etMedName.getText().toString().trim();
        String dosage = etDosage.getText().toString().trim();
        String intervalStr = etIntervalMinutes.getText().toString().trim();
        String firstTime = etFirstTime.getText().toString().trim();

        if (name.isEmpty()) {
            etMedName.setError("Nom du médicament requis");
            etMedName.requestFocus();
            return;
        }

        if (dosage.isEmpty()) {
            etDosage.setError("Dosage requis");
            etDosage.requestFocus();
            return;
        }

        if (intervalStr.isEmpty()) {
            etIntervalMinutes.setError("Espacement requis");
            etIntervalMinutes.requestFocus();
            return;
        }

        int interval;
        try {
            interval = Integer.parseInt(intervalStr);
            if (interval < 1 || interval > 1440) {
                etIntervalMinutes.setError(
                        "Espacement entre 1 minute et 1440 minutes (24h)");
                etIntervalMinutes.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etIntervalMinutes.setError("Veuillez saisir un nombre");
            etIntervalMinutes.requestFocus();
            return;
        }

        if (firstTime.isEmpty()) {
            etFirstTime.setError("Premier horaire requis");
            etFirstTime.requestFocus();
            return;
        }

        if (selectedTimes.isEmpty()) {
            generateTimes(firstTime);
            if (selectedTimes.isEmpty()) {
                Toast.makeText(this,
                        "Veuillez vérifier vos informations",
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (selectedTimes.size() != frequencyPerDay) {
            generateTimes(firstTime);
            if (selectedTimes.size() != frequencyPerDay) {
                Toast.makeText(this, "Erreur: " + selectedTimes.size()
                                + " horaires générés au lieu de " + frequencyPerDay,
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Sérialiser les horaires en JSON
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < selectedTimes.size(); i++) {
            sb.append("\"").append(selectedTimes.get(i)).append("\"");
            if (i < selectedTimes.size() - 1) sb.append(",");
        }
        sb.append("]");
        String timesJson = sb.toString();

        int userId = sessionManager.getUserId();

        Medication medication = new Medication(
                userId, name, dosage, frequencyPerDay, timesJson);
        medication.setIntervalHours(interval);
        // ↑ On réutilise setIntervalHours pour stocker les minutes
        //   (le champ du modèle reste compatible)

        btnSave.setEnabled(false);
        btnSave.setText("Enregistrement...");

        new Thread(() -> {
            long id = database.medicationDao().insert(medication);

            runOnUiThread(() -> {
                btnSave.setEnabled(true);
                btnSave.setText("Enregistrer");

                if (id > 0) {
                    medication.setId((int) id);
                    planifierNotificationsMedicament(medication);
                    Toast.makeText(AddMedicationActivity.this,
                            "✅ Médicament ajouté avec succès !",
                            Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AddMedicationActivity.this,
                            "❌ Erreur lors de l'ajout",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private void planifierNotificationsMedicament(Medication medication) {
        try {
            String timesJson = medication.getTimes();
            timesJson = timesJson
                    .replace("[", "")
                    .replace("]", "")
                    .replace("\"", "");
            String[] times = timesJson.split(",");

            AlarmManager alarmManager =
                    (AlarmManager) getSystemService(ALARM_SERVICE);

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

                // Si l'heure est déjà passée → demain
                if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
                    cal.add(Calendar.DAY_OF_MONTH, 1);
                }

                Intent intent = new Intent(this, NotificationReceiver.class);
                intent.putExtra("titre", "💊 Rappel médicament");
                intent.putExtra("message", "Il est l'heure de prendre : "
                        + medication.getName() + " — " + medication.getDosage());

                // ID unique : medicationId × 100 + index
                int alarmId = medication.getId() * 100 + i;

                PendingIntent pendingIntent = PendingIntent.getBroadcast(
                        this, alarmId, intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            cal.getTimeInMillis(),
                            pendingIntent);
                } else {
                    alarmManager.setExact(
                            AlarmManager.RTC_WAKEUP,
                            cal.getTimeInMillis(),
                            pendingIntent);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}