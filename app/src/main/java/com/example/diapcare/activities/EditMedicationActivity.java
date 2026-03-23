package com.example.diapcare.activities;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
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
import java.util.ArrayList;
import java.util.List;

public class EditMedicationActivity extends AppCompatActivity {

    private TextInputEditText etMedName, etDosage;
    private Spinner spFrequency;
    private EditText etIntervalHours;
    private ChipGroup chipGroupTimes;
    private MaterialButton btnAddTime, btnSave, btnCancel, btnDeactivate;
    private TextView tvIntervalInfo;

    private AppDatabase database;
    private SessionManager sessionManager;
    private List<String> selectedTimes = new ArrayList<>();
    private int frequencyPerDay = 1;
    private int intervalHours = 8;
    private Medication currentMedication;
    private int medicationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_medication);

        database = AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);

        medicationId = getIntent().getIntExtra("medication_id", -1);

        if (medicationId == -1) {
            Toast.makeText(this, "Erreur: ID médicament non trouvé", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupToolbar();
        setupSpinner();
        setupListeners();
        loadMedication();
    }

    private void initViews() {
        etMedName = findViewById(R.id.et_med_name);
        etDosage = findViewById(R.id.et_dosage);
        spFrequency = findViewById(R.id.sp_frequency);
        etIntervalHours = findViewById(R.id.et_interval_hours);
        chipGroupTimes = findViewById(R.id.chip_group_times);
        btnAddTime = findViewById(R.id.btn_add_time);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);
        btnDeactivate = findViewById(R.id.btn_deactivate);
        tvIntervalInfo = findViewById(R.id.tv_interval_info);

        etIntervalHours.setText("8");
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Modifier médicament");
        }
    }

    private void setupSpinner() {
        String[] frequencies = {"1 fois par jour", "2 fois par jour", "3 fois par jour", "4 fois par jour"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, frequencies);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFrequency.setAdapter(adapter);

        spFrequency.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                frequencyPerDay = position + 1;
                int recommendedInterval = 24 / frequencyPerDay;
                etIntervalHours.setText(String.valueOf(recommendedInterval));
                updateIntervalInfo();
                if (currentMedication != null) {
                    suggestTimes();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateIntervalInfo() {
        try {
            intervalHours = Integer.parseInt(etIntervalHours.getText().toString());
            if (intervalHours < 1) intervalHours = 1;
            if (intervalHours > 24) intervalHours = 24;

            int totalHours = intervalHours * frequencyPerDay;
            if (totalHours > 24) {
                tvIntervalInfo.setText("⚠️ Attention: " + totalHours + " heures totales dépasse 24h !");
                tvIntervalInfo.setTextColor(getColor(R.color.error));
            } else {
                tvIntervalInfo.setText("⏰ Espacement: " + intervalHours + " heures entre chaque prise");
                tvIntervalInfo.setTextColor(getColor(R.color.accent_dark));
            }
        } catch (NumberFormatException e) {
            intervalHours = 8;
        }
    }

    private void loadMedication() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                currentMedication = database.medicationDao().getMedicationById(medicationId);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (currentMedication != null) {
                            displayMedication();
                        } else {
                            Toast.makeText(EditMedicationActivity.this,
                                    "Médicament non trouvé", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    }
                });
            }
        }).start();
    }

    private void displayMedication() {
        etMedName.setText(currentMedication.getName());
        etDosage.setText(currentMedication.getDosage());

        frequencyPerDay = currentMedication.getFrequencyPerDay();
        spFrequency.setSelection(frequencyPerDay - 1);

        // Récupérer l'espacement
        intervalHours = currentMedication.getIntervalHours();
        if (intervalHours > 0) {
            etIntervalHours.setText(String.valueOf(intervalHours));
        }

        // Charger les horaires existants
        String times = currentMedication.getTimes();
        if (times != null && !times.isEmpty()) {
            times = times.replace("[", "").replace("]", "").replace("\"", "");
            String[] timeArray = times.split(",");
            selectedTimes.clear();
            chipGroupTimes.removeAllViews();
            for (String t : timeArray) {
                String time = t.trim();
                selectedTimes.add(time);
                addTimeChip(time);
            }
        } else {
            suggestTimes();
        }

        updateIntervalInfo();
    }

    private void suggestTimes() {
        if (!selectedTimes.isEmpty()) return;

        selectedTimes.clear();
        chipGroupTimes.removeAllViews();

        try {
            intervalHours = Integer.parseInt(etIntervalHours.getText().toString());
        } catch (NumberFormatException e) {
            intervalHours = 8;
        }

        int startHour = 8;

        for (int i = 0; i < frequencyPerDay; i++) {
            int hour = (startHour + (i * intervalHours)) % 24;
            String time = String.format("%02d:00", hour);
            selectedTimes.add(time);
            addTimeChip(time);
        }
    }

    private void addTimeChip(String time) {
        Chip chip = new Chip(this);
        chip.setText(time);
        chip.setCloseIconVisible(true);
        chip.setOnCloseIconClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                chipGroupTimes.removeView(chip);
                selectedTimes.remove(time);
            }
        });
        chipGroupTimes.addView(chip);
    }

    private void setupListeners() {
        etIntervalHours.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    updateIntervalInfo();
                    if (selectedTimes.isEmpty()) {
                        suggestTimes();
                    }
                }
            }
        });

        btnAddTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePickerDialog();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateMedication();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnDeactivate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deactivateMedication();
            }
        });
    }

    private void showTimePickerDialog() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    String time = String.format("%02d:%02d", hourOfDay, minute);
                    selectedTimes.add(time);
                    addTimeChip(time);
                },
                8, 0, true
        );
        timePickerDialog.show();
    }

    private void updateMedication() {
        String name = etMedName.getText().toString().trim();
        String dosage = etDosage.getText().toString().trim();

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

        if (selectedTimes.isEmpty()) {
            Toast.makeText(this, "Veuillez ajouter au moins un horaire", Toast.LENGTH_SHORT).show();
            return;
        }

        // Récupérer l'espacement
        try {
            intervalHours = Integer.parseInt(etIntervalHours.getText().toString());
            if (intervalHours < 1) intervalHours = 1;
            if (intervalHours > 24) intervalHours = 24;
        } catch (NumberFormatException e) {
            intervalHours = 8;
        }

        // Convertir les horaires en JSON
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < selectedTimes.size(); i++) {
            sb.append("\"").append(selectedTimes.get(i)).append("\"");
            if (i < selectedTimes.size() - 1) sb.append(",");
        }
        sb.append("]");
        String timesJson = sb.toString();

        currentMedication.setName(name);
        currentMedication.setDosage(dosage);
        currentMedication.setFrequencyPerDay(frequencyPerDay);
        currentMedication.setIntervalHours(intervalHours);
        currentMedication.setTimes(timesJson);

        btnSave.setEnabled(false);
        btnSave.setText("Enregistrement...");

        new Thread(new Runnable() {
            @Override
            public void run() {
                database.medicationDao().update(currentMedication);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        btnSave.setEnabled(true);
                        btnSave.setText("Enregistrer");
                        Toast.makeText(EditMedicationActivity.this,
                                "✅ Médicament modifié avec succès !", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    }
                });
            }
        }).start();
    }

    private void deactivateMedication() {
        new AlertDialog.Builder(this)
                .setTitle("Désactiver le médicament")
                .setMessage("Voulez-vous désactiver " + currentMedication.getName() + " ?\n\n" +
                        "Il ne vous sera plus rappelé mais restera dans l'historique.")
                .setPositiveButton("Désactiver", (dialog, which) -> {
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            currentMedication.setActive(false);
                            database.medicationDao().update(currentMedication);

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Toast.makeText(EditMedicationActivity.this,
                                            "Médicament désactivé", Toast.LENGTH_SHORT).show();
                                    setResult(RESULT_OK);
                                    finish();
                                }
                            });
                        }
                    }).start();
                })
                .setNegativeButton("Annuler", null)
                .show();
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