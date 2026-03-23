package com.example.diapcare.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.diapcare.R;
import com.example.diapcare.database.AppDatabase;
import com.example.diapcare.models.User;
import com.example.diapcare.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class EditProfileActivity extends AppCompatActivity {

    private TextInputEditText etFullName, etEmail, etPhone;
    private Spinner spinnerDiabetesType;
    private TextInputEditText etPassword, etConfirmPassword;
    private MaterialButton btnSave, btnCancel;

    private AppDatabase database;
    private SessionManager sessionManager;
    private User currentUser;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        database = AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();

        initViews();
        setupToolbar();
        setupSpinner();
        loadUserData();
        setupListeners();
    }

    private void initViews() {
        etFullName = findViewById(R.id.et_full_name);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        spinnerDiabetesType = findViewById(R.id.spinner_diabetes_type);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Modifier mon profil");
        }
    }

    private void setupSpinner() {
        String[] diabetesTypes = {"Type 1", "Type 2", "Diabète gestationnel", "Prédiabète"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, diabetesTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDiabetesType.setAdapter(adapter);
    }

    private void loadUserData() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                currentUser = database.userDao().getUserById(userId);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (currentUser != null) {
                            etFullName.setText(currentUser.getFullName());
                            etEmail.setText(currentUser.getEmail());
                            etPhone.setText(currentUser.getPhoneNumber());

                            // Sélectionner le type de diabète dans le spinner
                            String diabetesType = currentUser.getDiabetesType();
                            if (diabetesType != null) {
                                String[] types = {"Type 1", "Type 2", "Diabète gestationnel", "Prédiabète"};
                                for (int i = 0; i < types.length; i++) {
                                    if (types[i].equals(diabetesType)) {
                                        spinnerDiabetesType.setSelection(i);
                                        break;
                                    }
                                }
                            }
                        }
                    }
                });
            }
        }).start();
    }

    private void setupListeners() {
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateProfile();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void updateProfile() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String diabetesType = spinnerDiabetesType.getSelectedItem().toString();
        String newPassword = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(fullName)) {
            etFullName.setError("Nom complet requis");
            etFullName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email requis");
            etEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Email invalide");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Téléphone requis");
            etPhone.requestFocus();
            return;
        }

        // Vérifier si l'email a changé et s'il n'est pas déjà utilisé
        if (!email.equals(currentUser.getEmail())) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    User existingUser = database.userDao().getUserByEmail(email);

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (existingUser != null) {
                                etEmail.setError("Cet email est déjà utilisé");
                                etEmail.requestFocus();
                                return;
                            }
                            saveProfile(fullName, email, phone, diabetesType, newPassword, confirmPassword);
                        }
                    });
                }
            }).start();
        } else {
            saveProfile(fullName, email, phone, diabetesType, newPassword, confirmPassword);
        }
    }

    private void saveProfile(String fullName, String email, String phone,
                             String diabetesType, String newPassword, String confirmPassword) {

        // Vérifier le mot de passe si modifié
        if (!TextUtils.isEmpty(newPassword)) {
            if (newPassword.length() < 4) {
                etPassword.setError("Minimum 4 caractères");
                etPassword.requestFocus();
                return;
            }
            if (!newPassword.equals(confirmPassword)) {
                etConfirmPassword.setError("Les mots de passe ne correspondent pas");
                etConfirmPassword.requestFocus();
                return;
            }
        }

        btnSave.setEnabled(false);
        btnSave.setText("Enregistrement...");

        new Thread(new Runnable() {
            @Override
            public void run() {
                // Mettre à jour les informations
                currentUser.setFullName(fullName);
                currentUser.setEmail(email);
                currentUser.setPhoneNumber(phone);
                currentUser.setDiabetesType(diabetesType);

                // Mettre à jour le mot de passe si modifié
                if (!TextUtils.isEmpty(newPassword)) {
                    currentUser.setPassword(newPassword);
                }

                database.userDao().update(currentUser);

                // Mettre à jour la session
                sessionManager.createLoginSession(currentUser);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(EditProfileActivity.this,
                                "✅ Profil mis à jour avec succès !", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    }
                });
            }
        }).start();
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