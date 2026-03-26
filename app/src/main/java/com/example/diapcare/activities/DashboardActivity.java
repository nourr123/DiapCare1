package com.example.diapcare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.example.diapcare.R;
import com.example.diapcare.database.AppDatabase;
import com.example.diapcare.models.Medication;
import com.example.diapcare.models.User;
import com.example.diapcare.utils.SessionManager;
import com.google.android.material.navigation.NavigationView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import android.view.LayoutInflater;
import com.example.diapcare.models.Appointment;

public class DashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private SessionManager sessionManager;
    private AppDatabase database;
    private User currentUser;

    private TextView tvWelcome, tvDate;
    private TextView tvNavName, tvNavEmail;
    private CardView cardMedications, cardAppointments, cardPharmacies,
            cardHistory, cardSettings, cardNutrition;
    private LinearLayout llRemindersList;
    private TextView tvNoReminders;
    private TextView tvMedCount;
    private TextView tvAppointmentCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        sessionManager = new SessionManager(this);
        database = AppDatabase.getInstance(this);

        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        loadUserInfo();
        initViews();
        setupToolbar();
        setupNavigationDrawer();
        setupClickListeners();
        displayWelcomeMessage();
        displayCurrentDate();
        displayReminders();
        loadMedicationCount();
        loadAppointmentCount();
    }

    private void loadUserInfo() {
        new Thread(() -> {
            int userId = sessionManager.getUserId();
            currentUser = database.userDao().getUserById(userId);
            runOnUiThread(() -> {
                if (currentUser != null)
                    sessionManager.createLoginSession(currentUser);
            });
        }).start();
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        toolbar = findViewById(R.id.toolbar);
        tvWelcome = findViewById(R.id.tv_welcome);
        tvDate = findViewById(R.id.tv_date);
        llRemindersList = findViewById(R.id.ll_reminders_list);
        tvNoReminders = findViewById(R.id.tv_no_reminders);
        cardMedications = findViewById(R.id.card_medications);
        cardAppointments = findViewById(R.id.card_appointments);
        cardPharmacies = findViewById(R.id.card_pharmacies);
        cardHistory = findViewById(R.id.card_history);
        cardSettings = findViewById(R.id.card_settings);
        cardNutrition = findViewById(R.id.card_nutrition);
        tvMedCount = findViewById(R.id.tv_med_count);
        tvAppointmentCount = findViewById(R.id.tv_appointment_count);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }
    }

    private void setupNavigationDrawer() {
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        View headerView = navigationView.getHeaderView(0);
        tvNavName = headerView.findViewById(R.id.tv_nav_name);
        tvNavEmail = headerView.findViewById(R.id.tv_nav_email);

        if (sessionManager.isLoggedIn()) {
            tvNavName.setText(sessionManager.getUserName());
            tvNavEmail.setText(sessionManager.getUserEmail());
        }

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else if (id == R.id.nav_medications) {
                startActivity(new Intent(this, MedicationListActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
            } else if (id == R.id.nav_appointments) {
                startActivity(new Intent(this, AppointmentListActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
            } else if (id == R.id.nav_pharmacies) {
                startActivity(new Intent(this, PharmaciesActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
            } else if (id == R.id.nav_history) {
                startActivity(new Intent(this, HistoryActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
            } else if (id == R.id.nav_about) {
                startActivity(new Intent(this, AboutActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
            } else if (id == R.id.nav_logout) {
                logout();
            }

            return true;
        });
    }

    private void setupClickListeners() {
        cardMedications.setOnClickListener(v ->
                startActivity(new Intent(this, MedicationListActivity.class)));

        cardAppointments.setOnClickListener(v ->
                startActivity(new Intent(this, AppointmentListActivity.class)));

        cardPharmacies.setOnClickListener(v ->
                startActivity(new Intent(this, PharmaciesActivity.class)));

        cardHistory.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        cardSettings.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        cardNutrition.setOnClickListener(v ->
                startActivity(new Intent(this, NutritionActivity.class)));
    }

    private void displayWelcomeMessage() {
        String userName = sessionManager.getUserName();
        tvWelcome.setText((userName != null && !userName.isEmpty())
                ? "Bonjour " + userName + " !" : "Bonjour !");
    }

    private void displayCurrentDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE dd MMMM yyyy", Locale.FRENCH);
        String currentDate = dateFormat.format(new Date());
        currentDate = currentDate.substring(0, 1).toUpperCase() + currentDate.substring(1);
        tvDate.setText(currentDate);
    }

    private void loadMedicationCount() {
        int userId = sessionManager.getUserId();
        new Thread(() -> {
            List<Medication> medications = database.medicationDao().getActiveMedications(userId);
            int count = medications != null ? medications.size() : 0;
            runOnUiThread(() -> {
                if (tvMedCount != null) {
                    tvMedCount.setText(count == 0 ? "Aucun" :
                            count == 1 ? "1 médicament" : count + " médicaments");
                    tvMedCount.setTextColor(getColor(
                            count == 0 ? R.color.text_secondary : R.color.accent_dark));
                }
            });
        }).start();
    }

    private void loadAppointmentCount() {
        new Thread(() -> {
            int count = database.appointmentDao().count();
            runOnUiThread(() -> {
                if (tvAppointmentCount != null) {
                    tvAppointmentCount.setText(count == 0 ? "Aucun" :
                            count == 1 ? "1 rendez-vous" : count + " rendez-vous");
                    tvAppointmentCount.setTextColor(getColor(
                            count == 0 ? R.color.text_secondary : R.color.accent_dark));
                }
            });
        }).start();
    }

    private void displayReminders() {
        int userId = sessionManager.getUserId();
        new Thread(() -> {
            List<Medication> medications = database.medicationDao().getActiveMedications(userId);
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(new Date());
            List<Appointment> appointments = database.appointmentDao().getByDate(today);

            runOnUiThread(() -> {
                llRemindersList.removeAllViews();
                boolean hasReminders = false;

                if (medications != null && !medications.isEmpty()) {
                    for (Medication med : medications) {
                        ajouterRappelMedicament(med);
                        hasReminders = true;
                    }
                }

                if (appointments != null && !appointments.isEmpty()) {
                    for (Appointment rdv : appointments) {
                        ajouterRappelRendezVous(rdv);
                        hasReminders = true;
                    }
                }

                if (hasReminders) {
                    llRemindersList.setVisibility(View.VISIBLE);
                    tvNoReminders.setVisibility(View.GONE);
                } else {
                    llRemindersList.setVisibility(View.GONE);
                    tvNoReminders.setVisibility(View.VISIBLE);
                }
            });
        }).start();
    }

    private void ajouterRappelMedicament(Medication med) {
        String timesJson = med.getTimes();
        if (timesJson == null) return;
        timesJson = timesJson.replace("[", "").replace("]", "").replace("\"", "");
        String[] times = timesJson.split(",");

        for (String time : times) {
            View item = LayoutInflater.from(this)
                    .inflate(R.layout.item_reminder, llRemindersList, false);

            TextView tvIcon = item.findViewById(R.id.tv_reminder_icon);
            TextView tvTitle = item.findViewById(R.id.tv_reminder_title);
            TextView tvTime = item.findViewById(R.id.tv_reminder_time);
            TextView tvTimeBadge = item.findViewById(R.id.tv_reminder_time_badge);

            tvIcon.setText("💊");
            tvTitle.setText(med.getName());
            tvTime.setText(med.getDosage());
            tvTimeBadge.setText(time.trim());

            View divider = new View(this);
            divider.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1));
            divider.setBackgroundColor(getColor(R.color.gray_light));

            llRemindersList.addView(item);
            llRemindersList.addView(divider);
        }
    }

    private void ajouterRappelRendezVous(Appointment rdv) {
        View item = LayoutInflater.from(this)
                .inflate(R.layout.item_reminder, llRemindersList, false);

        TextView tvIcon = item.findViewById(R.id.tv_reminder_icon);
        TextView tvTitle = item.findViewById(R.id.tv_reminder_title);
        TextView tvTime = item.findViewById(R.id.tv_reminder_time);
        TextView tvTimeBadge = item.findViewById(R.id.tv_reminder_time_badge);

        tvIcon.setText("📅");
        tvTitle.setText(rdv.getTitre());
        tvTime.setText(rdv.getMedecin() != null && !rdv.getMedecin().isEmpty()
                ? "Dr. " + rdv.getMedecin() : "Rendez-vous médical");
        tvTimeBadge.setText(rdv.getHeure());

        View divider = new View(this);
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1));
        divider.setBackgroundColor(getColor(R.color.gray_light));

        llRemindersList.addView(item);
        llRemindersList.addView(divider);
    }

    // ✅ Added logout method
    private void logout() {
        sessionManager.logout();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMedicationCount();
        loadAppointmentCount();
        displayWelcomeMessage();
        displayReminders();
    }
}