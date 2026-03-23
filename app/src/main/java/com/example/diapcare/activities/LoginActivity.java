package com.example.diapcare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.example.diapcare.R;
import com.example.diapcare.database.AppDatabase;
import com.example.diapcare.models.User;
import com.example.diapcare.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private TextView tvRegister, tvForgotPassword;
    private CardView cardForm;
    private MaterialCardView btnFacebook, btnGoogle, btnApple;
    private AppDatabase database;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialiser la base de données et la session
        database = AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);

        // ✅ Vérifier si déjà connecté
        if (sessionManager.isLoggedIn()) {
            startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
            finish();
            return;
        }

        initViews();
        setupAnimations();

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });

        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });

        tvForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(LoginActivity.this, "Récupération de mot de passe - À venir", Toast.LENGTH_SHORT).show();
            }
        });

        setupSocialButtons();
    }

    private void initViews() {
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvRegister = findViewById(R.id.tv_register);
        tvForgotPassword = findViewById(R.id.tv_forgot_password);
        cardForm = findViewById(R.id.card_form);
        btnFacebook = findViewById(R.id.btn_facebook);
        btnGoogle = findViewById(R.id.btn_google);
        btnApple = findViewById(R.id.btn_apple);
    }

    private void setupSocialButtons() {
        if (btnFacebook != null) {
            btnFacebook.setOnClickListener(v ->
                    Toast.makeText(LoginActivity.this, "Facebook - À venir", Toast.LENGTH_SHORT).show());
        }
        if (btnGoogle != null) {
            btnGoogle.setOnClickListener(v ->
                    Toast.makeText(LoginActivity.this, "Google - À venir", Toast.LENGTH_SHORT).show());
        }
        if (btnApple != null) {
            btnApple.setOnClickListener(v ->
                    Toast.makeText(LoginActivity.this, "Apple - À venir", Toast.LENGTH_SHORT).show());
        }
    }

    private void setupAnimations() {
        Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        fadeIn.setDuration(600);
        if (cardForm != null) {
            cardForm.startAnimation(fadeIn);
        }
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validation des champs
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email requis");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Mot de passe requis");
            etPassword.requestFocus();
            return;
        }

        btnLogin.setText("Connexion...");
        btnLogin.setEnabled(false);

        // Vérifier dans la base de données
        new Thread(new Runnable() {
            @Override
            public void run() {
                User user = database.userDao().login(email, password);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (user != null) {
                            // ✅ Connexion réussie - Sauvegarder la session
                            sessionManager.createLoginSession(user);

                            Toast.makeText(LoginActivity.this,
                                    "Bienvenue " + user.getFullName() + " !",
                                    Toast.LENGTH_SHORT).show();

                            // ✅ REDIRECTION VERS DASHBOARD
                            Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();

                        } else {
                            Toast.makeText(LoginActivity.this,
                                    "Email ou mot de passe incorrect",
                                    Toast.LENGTH_SHORT).show();
                            resetButton();
                        }
                    }
                });
            }
        }).start();
    }

    private void resetButton() {
        btnLogin.setText("Se connecter");
        btnLogin.setEnabled(true);
    }
}