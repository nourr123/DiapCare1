package com.example.diapcare.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.diapcare.R;
import com.example.diapcare.database.AppDatabase;
import com.example.diapcare.models.Medication;
import com.example.diapcare.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewHistory;
    private LinearLayout llEmpty;
    private AppDatabase database;
    private SessionManager sessionManager;
    private List<Medication> medicationList;
    private HistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        database = AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);

        initViews();
        setupToolbar();
        loadHistory();
    }

    private void initViews() {
        listViewHistory = findViewById(R.id.list_view_history);
        llEmpty = findViewById(R.id.ll_empty);
        medicationList = new ArrayList<>();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Historique");
        }
    }

    private void loadHistory() {
        int userId = sessionManager.getUserId();

        new Thread(() -> {
            // Récupérer les médicaments désactivés
            medicationList = database.medicationDao().getInactiveMedications(userId);

            runOnUiThread(() -> {
                if (medicationList == null || medicationList.isEmpty()) {
                    showEmptyMessage();
                } else {
                    hideEmptyMessage();
                    adapter = new HistoryAdapter(HistoryActivity.this, medicationList);
                    listViewHistory.setAdapter(adapter);
                }
            });
        }).start();
    }

    public void showEmptyMessage() {
        if (llEmpty != null) {
            llEmpty.setVisibility(View.VISIBLE);
        }
        if (listViewHistory != null) {
            listViewHistory.setVisibility(View.GONE);
        }
    }

    public void hideEmptyMessage() {
        if (llEmpty != null) {
            llEmpty.setVisibility(View.GONE);
        }
        if (listViewHistory != null) {
            listViewHistory.setVisibility(View.VISIBLE);
        }
    }

    // Méthode pour réactiver un médicament
    public void reactivateMedication(Medication medication, int position) {
        new Thread(() -> {
            database.medicationDao().reactivateMedication(medication.getId());

            runOnUiThread(() -> {
                medicationList.remove(position);
                adapter.notifyDataSetChanged();
                Toast.makeText(HistoryActivity.this,
                        "✅ " + medication.getName() + " a été réactivé",
                        Toast.LENGTH_SHORT).show();

                if (medicationList.isEmpty()) {
                    showEmptyMessage();
                }
            });
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistory();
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