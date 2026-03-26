package com.example.diapcare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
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

    // Variables pour les tentatives
    private int tentatives = 0;
    private static final int MAX_TENTATIVES = 3;
    private static final long DELAI_BLOCAGE = 30000; // 30 secondes
    private boolean estBloque = false;
    private CountDownTimer countDownTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        database = AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) {
            startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
            finish();
            return;
        }

        initViews();
        setupAnimations();

        btnLogin.setOnClickListener(v -> loginUser());

        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        tvForgotPassword.setOnClickListener(v ->
                Toast.makeText(LoginActivity.this,
                        "Récupération de mot de passe - À venir", Toast.LENGTH_SHORT).show());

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
                    Toast.makeText(this, "Facebook - À venir", Toast.LENGTH_SHORT).show());
        }
        if (btnGoogle != null) {
            btnGoogle.setOnClickListener(v ->
                    Toast.makeText(this, "Google - À venir", Toast.LENGTH_SHORT).show());
        }
        if (btnApple != null) {
            btnApple.setOnClickListener(v ->
                    Toast.makeText(this, "Apple - À venir", Toast.LENGTH_SHORT).show());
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
        // Vérifier si bloqué
        if (estBloque) return;

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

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

        new Thread(() -> {
            User user = database.userDao().login(email, password);

            runOnUiThread(() -> {
                if (user != null) {
                    // ✅ Connexion réussie — réinitialiser les tentatives
                    tentatives = 0;
                    sessionManager.createLoginSession(user);

                    Toast.makeText(this,
                            "Bienvenue " + user.getFullName() + " !",
                            Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(this, DashboardActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();

                } else {
                    // ❌ Connexion échouée
                    tentatives++;
                    int restantes = MAX_TENTATIVES - tentatives;

                    if (tentatives >= MAX_TENTATIVES) {
                        // Bloquer l'utilisateur 30 secondes
                        bloquerConnexion();
                    } else {
                        // Afficher le nombre de tentatives restantes
                        Toast.makeText(this,
                                "❌ Mot de passe incorrect — " + restantes
                                        + " tentative(s) restante(s)",
                                Toast.LENGTH_SHORT).show();
                        resetButton();
                    }
                }
            });
        }).start();
    }

    private void bloquerConnexion() {
        estBloque = true;
        btnLogin.setEnabled(false);
        etEmail.setEnabled(false);
        etPassword.setEnabled(false);

        // Compte à rebours 30 secondes
        countDownTimer = new CountDownTimer(DELAI_BLOCAGE, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long secondes = millisUntilFinished / 1000;
                btnLogin.setText("⏳ Attendez " + secondes + " sec...");
                btnLogin.setBackgroundTintList(
                        getColorStateList(R.color.gray_medium));
            }

            @Override
            public void onFinish() {
                // Débloquer après 30 secondes
                estBloque = false;
                tentatives = 0;
                etEmail.setEnabled(true);
                etPassword.setEnabled(true);
                etPassword.setText("");
                resetButton();
                Toast.makeText(LoginActivity.this,
                        "✅ Vous pouvez réessayer maintenant",
                        Toast.LENGTH_SHORT).show();
            }
        }.start();
    }

    private void resetButton() {
        btnLogin.setText("Se connecter");
        btnLogin.setEnabled(true);
        btnLogin.setBackgroundTintList(
                getColorStateList(R.color.primary));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Arrêter le timer si l'activité est détruite
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}