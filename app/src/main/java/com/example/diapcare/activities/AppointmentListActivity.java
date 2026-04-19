package com.example.diapcare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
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
    LinearLayout llEmpty;
    FloatingActionButton fab;
    AppointmentAdapter adapter;
    AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment_list);

        db = AppDatabase.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        rv = findViewById(R.id.rv_appointments);
        llEmpty = findViewById(R.id.ll_empty);
        fab = findViewById(R.id.fab_add);

        adapter = new AppointmentAdapter(new ArrayList<>(), new AppointmentAdapter.OnAppointmentAction() {
            @Override
            public void onEdit(Appointment a) {
                Intent i = new Intent(AppointmentListActivity.this, AppointmentFormActivity.class);
                i.putExtra("appointment_id", a.getId());
                startActivity(i);
            }

            @Override
            public void onDelete(Appointment a) {
                // Inflate le layout personnalisé
                View dialogView = LayoutInflater.from(AppointmentListActivity.this)
                        .inflate(R.layout.dialog_confirm_delete_appointment, null);

                // Mettre le titre du rendez-vous dans le message
                TextView tvMessage = dialogView.findViewById(R.id.tv_dialog_message);
                tvMessage.setText("Voulez-vous vraiment supprimer \"" + a.getTitre() + "\" ?");

                // Créer le dialog
                androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(AppointmentListActivity.this)
                        .setView(dialogView)
                        .create();

                // Coins arrondis
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                }

                // Bouton Annuler
                dialogView.findViewById(R.id.btn_cancel).setOnClickListener(v -> dialog.dismiss());

                // Bouton Supprimer
                dialogView.findViewById(R.id.btn_confirm).setOnClickListener(v -> {
                    new Thread(() -> {
                        db.appointmentDao().delete(a);
                        runOnUiThread(() -> loadAppointments());
                    }).start();
                    dialog.dismiss();
                });

                dialog.show();
            }
        });

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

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
                    llEmpty.setVisibility(View.VISIBLE);
                } else {
                    rv.setVisibility(View.VISIBLE);
                    llEmpty.setVisibility(View.GONE);
                }
            });
        }).start();
    }
}