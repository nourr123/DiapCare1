package com.example.diapcare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import com.example.diapcare.R;
import com.example.diapcare.activities.LoginActivity;  // Import de LoginActivity



public class SplashActivity extends AppCompatActivity {

    // Durée d'affichage : 3 secondes
    private static final int SPLASH_DURATION = 3000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Attendre 3 secondes puis passer à LoginActivity
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);
                finish(); // Fermer SplashActivity
            }
        }, SPLASH_DURATION);
    }
}