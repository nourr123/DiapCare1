package com.example.diapcare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import com.example.diapcare.R;
import com.example.diapcare.database.AppDatabase;
import com.example.diapcare.models.User;
import com.example.diapcare.utils.SessionManager;

public class SettingsActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tvProfileName, tvProfileEmail, tvProfileDiabetes;
    private Button btnEditProfile, btnLogout;
    private SwitchCompat switchNotifications, switchMedicationReminder, switchAppointmentReminder, switchSnooze;

    private SessionManager sessionManager;
    private AppDatabase database;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        sessionManager = new SessionManager(this);
        database = AppDatabase.getInstance(this);

        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        initViews();
        setupToolbar();
        loadUserInfo();
        setupClickListeners();
        loadNotificationSettings();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvProfileName = findViewById(R.id.tv_profile_name);
        tvProfileEmail = findViewById(R.id.tv_profile_email);
        tvProfileDiabetes = findViewById(R.id.tv_profile_diabetes);
        btnEditProfile = findViewById(R.id.btn_edit_profile);
        btnLogout = findViewById(R.id.btn_logout);

        switchNotifications = findViewById(R.id.switch_notifications);
        switchMedicationReminder = findViewById(R.id.switch_medication_reminder);
        switchAppointmentReminder = findViewById(R.id.switch_appointment_reminder);
        switchSnooze = findViewById(R.id.switch_snooze);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void loadUserInfo() {
        new Thread(() -> {
            int userId = sessionManager.getUserId();
            currentUser = database.userDao().getUserById(userId);

            runOnUiThread(() -> {
                if (currentUser != null) {
                    tvProfileName.setText(currentUser.getFullName());
                    tvProfileEmail.setText(currentUser.getEmail());
                    tvProfileDiabetes.setText(currentUser.getDiabetesType());
                } else {
                    tvProfileName.setText("Non défini");
                    tvProfileEmail.setText("Non défini");
                    tvProfileDiabetes.setText("Non défini");
                }
            });
        }).start();
    }

    private void loadNotificationSettings() {
        // Valeurs par défaut - pas de toast ici
        if (switchNotifications != null) switchNotifications.setChecked(true);
        if (switchMedicationReminder != null) switchMedicationReminder.setChecked(true);
        if (switchAppointmentReminder != null) switchAppointmentReminder.setChecked(true);
        if (switchSnooze != null) switchSnooze.setChecked(true);
    }

    private void setupClickListeners() {
        if (btnEditProfile != null) {
            btnEditProfile.setOnClickListener(v -> {
                Intent intent = new Intent(SettingsActivity.this, EditProfileActivity.class);
                startActivityForResult(intent, 100);
            });
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> logout());
        }

        // ✅ SUPPRIMER LES TOASTS - On garde juste les switches sans message
        // Les switches fonctionnent sans afficher de toast
    }

    private void logout() {
        sessionManager.logout();
        startActivity(new Intent(SettingsActivity.this, LoginActivity.class));
        finish();
        Toast.makeText(this, "Déconnecté", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK) {
            loadUserInfo();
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