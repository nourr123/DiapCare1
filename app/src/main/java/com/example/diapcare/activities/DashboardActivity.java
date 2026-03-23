package com.example.diapcare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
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

public class DashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private SessionManager sessionManager;
    private AppDatabase database;
    private User currentUser;

    // UI Elements
    private TextView tvWelcome, tvDate;
    private TextView tvNavName, tvNavEmail;
    private CardView cardMedications, cardAppointments, cardPharmacies, cardHistory, cardSettings;
    private LinearLayout llRemindersList;
    private TextView tvNoReminders;
    private TextView tvMedCount;
    private TextView tvAppointmentCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Initialisation
        sessionManager = new SessionManager(this);
        database = AppDatabase.getInstance(this);

        // Vérifier si l'utilisateur est connecté
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Charger les informations de l'utilisateur
        loadUserInfo();

        initViews();
        setupToolbar();
        setupNavigationDrawer();
        setupClickListeners();
        displayWelcomeMessage();
        displayCurrentDate();
        displayReminders();

        // Charger les nombres
        loadMedicationCount();
    }

    private void loadUserInfo() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                int userId = sessionManager.getUserId();
                currentUser = database.userDao().getUserById(userId);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (currentUser != null) {
                            sessionManager.createLoginSession(currentUser);
                        }
                    }
                });
            }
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

        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();

                if (id == R.id.nav_home) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (id == R.id.nav_medications) {
                    startActivity(new Intent(DashboardActivity.this, MedicationListActivity.class));
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (id == R.id.nav_appointments) {
                    Toast.makeText(DashboardActivity.this, "Rendez-vous - À venir", Toast.LENGTH_SHORT).show();
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (id == R.id.nav_pharmacies) {
                    Toast.makeText(DashboardActivity.this, "Pharmacies - À venir", Toast.LENGTH_SHORT).show();
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (id == R.id.nav_history) {
                    Intent intent = new Intent(DashboardActivity.this, HistoryActivity.class);
                    startActivity(intent);
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (id == R.id.nav_settings) {
                    startActivity(new Intent(DashboardActivity.this, SettingsActivity.class));
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (id == R.id.nav_about) {
                    Intent intent = new Intent(DashboardActivity.this, AboutActivity.class);
                    startActivity(intent);
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (id == R.id.nav_logout) {
                    logout();
                }

                return true;
            }
        });
    }

    private void setupClickListeners() {
        cardMedications.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardActivity.this, MedicationListActivity.class));
            }
        });

        cardAppointments.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(DashboardActivity.this, "Rendez-vous - À venir", Toast.LENGTH_SHORT).show();
            }
        });

        cardPharmacies.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(DashboardActivity.this, "Pharmacies de garde - À venir", Toast.LENGTH_SHORT).show();
            }
        });

        cardHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, HistoryActivity.class);
                startActivity(intent);
            }
        });

        cardSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardActivity.this, SettingsActivity.class));
            }
        });
    }

    private void displayWelcomeMessage() {
        String userName = sessionManager.getUserName();
        if (userName != null && !userName.isEmpty()) {
            tvWelcome.setText("Bonjour " + userName + " !");
        } else {
            tvWelcome.setText("Bonjour !");
        }
    }

    private void displayCurrentDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE dd MMMM yyyy", Locale.FRENCH);
        String currentDate = dateFormat.format(new Date());
        currentDate = currentDate.substring(0, 1).toUpperCase() + currentDate.substring(1);
        tvDate.setText(currentDate);
    }

    private void loadMedicationCount() {
        int userId = sessionManager.getUserId();

        new Thread(new Runnable() {
            @Override
            public void run() {
                List<Medication> medications = database.medicationDao().getActiveMedications(userId);
                int count = medications != null ? medications.size() : 0;

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (tvMedCount != null) {
                            if (count == 0) {
                                tvMedCount.setText("Aucun");
                                tvMedCount.setTextColor(getColor(R.color.text_secondary));
                            } else if (count == 1) {
                                tvMedCount.setText("1 médicament");
                                tvMedCount.setTextColor(getColor(R.color.accent_dark));
                            } else {
                                tvMedCount.setText(count + " médicaments");
                                tvMedCount.setTextColor(getColor(R.color.accent_dark));
                            }
                        }
                    }
                });
            }
        }).start();
    }

    private void displayReminders() {
        boolean hasReminders = false;

        if (hasReminders) {
            llRemindersList.setVisibility(View.VISIBLE);
            tvNoReminders.setVisibility(View.GONE);
        } else {
            llRemindersList.setVisibility(View.GONE);
            tvNoReminders.setVisibility(View.VISIBLE);
        }
    }

    private void logout() {
        sessionManager.logout();
        startActivity(new Intent(DashboardActivity.this, LoginActivity.class));
        finish();
        Toast.makeText(this, "Déconnecté", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMedicationCount();
        displayWelcomeMessage();
    }
}