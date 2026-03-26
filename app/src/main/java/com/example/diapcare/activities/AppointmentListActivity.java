package com.example.diapcare.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.diapcare.R;
import com.example.diapcare.database.AppDatabase;
import com.example.diapcare.models.Appointment;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class AppointmentListActivity extends AppCompatActivity {

    RecyclerView rv;
    TextView tvEmpty;
    FloatingActionButton fab;
    AppointmentAdapter adapter;
    AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment_list);

        db = AppDatabase.getInstance(this);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        rv = findViewById(R.id.rv_appointments);
        tvEmpty = findViewById(R.id.tv_empty);
        fab = findViewById(R.id.fab_add);

        // Adapter
        adapter = new AppointmentAdapter(new ArrayList<>(), new AppointmentAdapter.OnAppointmentAction() {
            @Override
            public void onEdit(Appointment a) {
                // Ouvrir le formulaire en mode modification
                Intent i = new Intent(AppointmentListActivity.this, AppointmentFormActivity.class);
                i.putExtra("appointment_id", a.getId());
                startActivity(i);
            }

            @Override
            public void onDelete(Appointment a) {
                // Confirmation avant suppression
                new AlertDialog.Builder(AppointmentListActivity.this)
                        .setTitle("Supprimer")
                        .setMessage("Supprimer ce rendez-vous ?")
                        .setPositiveButton("Oui", (d, w) -> {
                            new Thread(() -> {
                                db.appointmentDao().delete(a);
                                runOnUiThread(() -> loadAppointments());
                            }).start();
                        })
                        .setNegativeButton("Non", null)
                        .show();
            }
        });

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        // Bouton ajouter
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, AppointmentFormActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAppointments();
    }

    private void loadAppointments() {
        new Thread(() -> {
            List<Appointment> list = db.appointmentDao().getAll();
            runOnUiThread(() -> {
                adapter.setList(list);
                if (list == null || list.isEmpty()) {
                    rv.setVisibility(View.GONE);
                    tvEmpty.setVisibility(View.VISIBLE);
                } else {
                    rv.setVisibility(View.VISIBLE);
                    tvEmpty.setVisibility(View.GONE);
                }
            });
        }).start();
    }
}