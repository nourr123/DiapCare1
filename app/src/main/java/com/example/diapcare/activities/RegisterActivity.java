package com.example.diapcare.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.example.diapcare.R;
import com.example.diapcare.database.AppDatabase;
import com.example.diapcare.models.User;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etFullName, etEmail, etPhone, etPassword, etConfirmPassword;
    private AutoCompleteTextView spinnerDiabetesType;
    private MaterialButton btnRegister;
    private TextView tvLogin;
    private CardView cardForm;
    private AppDatabase database;

    private String[] diabetesTypes = {"Type 1", "Type 2", "Diabète gestationnel", "Prédiabète"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialiser la base de données
        database = AppDatabase.getInstance(this);

        initViews();
        setupSpinner();
        setupAnimations();

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });

        tvLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Retour à l'écran de connexion
            }
        });
    }

    private void initViews() {
        etFullName = findViewById(R.id.et_fullname);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        spinnerDiabetesType = findViewById(R.id.spinner_diabetes_type);
        btnRegister = findViewById(R.id.btn_register);
        tvLogin = findViewById(R.id.tv_login);
        cardForm = findViewById(R.id.card_form);
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, diabetesTypes);
        spinnerDiabetesType.setAdapter(adapter);
        spinnerDiabetesType.setThreshold(1);
    }

    private void setupAnimations() {
        Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        fadeIn.setDuration(600);
        if (cardForm != null) {
            cardForm.startAnimation(fadeIn);
        }
    }

    private void registerUser() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String diabetesType = spinnerDiabetesType.getText().toString();

        // Validation des champs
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

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Mot de passe requis");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 4) {
            etPassword.setError("Le mot de passe doit contenir au moins 4 caractères");
            etPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Les mots de passe ne correspondent pas");
            etConfirmPassword.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(diabetesType)) {
            spinnerDiabetesType.setError("Type de diabète requis");
            spinnerDiabetesType.requestFocus();
            return;
        }

        // Vérifier si l'email existe déjà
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

                        // Créer le nouvel utilisateur
                        User newUser = new User(fullName, email, password, diabetesType, phone);

                        // Insérer dans la base de données (dans un thread séparé)
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                long userId = database.userDao().insert(newUser);

                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (userId > 0) {
                                            Toast.makeText(RegisterActivity.this,
                                                    "Inscription réussie ! Veuillez vous connecter",
                                                    Toast.LENGTH_LONG).show();
                                            finish(); // Retour à l'écran de connexion
                                        } else {
                                            Toast.makeText(RegisterActivity.this,
                                                    "Erreur lors de l'inscription",
                                                    Toast.LENGTH_SHORT).show();
                                            btnRegister.setText("S'inscrire");
                                            btnRegister.setEnabled(true);
                                        }
                                    }
                                });
                            }
                        }).start();
                    }
                });
            }
        }).start();

        // Animation du bouton
        btnRegister.setText("Inscription...");
        btnRegister.setEnabled(false);
    }
}