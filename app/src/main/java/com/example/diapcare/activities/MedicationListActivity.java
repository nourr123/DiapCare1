package com.example.diapcare.activities;

import android.content.Intent;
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

public class MedicationListActivity extends AppCompatActivity {

    private ListView listViewMedications;
    private FloatingActionButton fabAdd;
    private LinearLayout llEmpty;
    private AppDatabase database;
    private SessionManager sessionManager;
    private List<Medication> medicationList;
    private MedicationAdapter adapter;

    private static final int REQUEST_EDIT_MEDICATION = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medication_list);

        database = AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);

        initViews();
        setupToolbar();
        loadMedications();

        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MedicationListActivity.this, AddMedicationActivity.class);
                startActivity(intent);
            }
        });
    }

    private void initViews() {
        listViewMedications = findViewById(R.id.list_view_medications);
        fabAdd = findViewById(R.id.fab_add);
        llEmpty = findViewById(R.id.ll_empty);
        medicationList = new ArrayList<>();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void loadMedications() {
        int userId = sessionManager.getUserId();

        new Thread(new Runnable() {
            @Override
            public void run() {
                medicationList = database.medicationDao().getActiveMedications(userId);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (medicationList == null || medicationList.isEmpty()) {
                            showEmptyMessage();
                        } else {
                            hideEmptyMessage();
                            adapter = new MedicationAdapter(MedicationListActivity.this, medicationList);
                            listViewMedications.setAdapter(adapter);
                        }
                    }
                });
            }
        }).start();
    }

    public void showEmptyMessage() {
        if (llEmpty != null) {
            llEmpty.setVisibility(View.VISIBLE);
        }
        if (listViewMedications != null) {
            listViewMedications.setVisibility(View.GONE);
        }
    }

    public void hideEmptyMessage() {
        if (llEmpty != null) {
            llEmpty.setVisibility(View.GONE);
        }
        if (listViewMedications != null) {
            listViewMedications.setVisibility(View.VISIBLE);
        }
    }

    public void openEditMedication(Medication medication) {
        Intent intent = new Intent(MedicationListActivity.this, EditMedicationActivity.class);
        intent.putExtra("medication_id", medication.getId());
        startActivityForResult(intent, REQUEST_EDIT_MEDICATION);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMedications();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_EDIT_MEDICATION && resultCode == RESULT_OK) {
            loadMedications();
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