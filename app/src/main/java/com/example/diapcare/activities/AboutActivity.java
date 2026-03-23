package com.example.diapcare.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.diapcare.R;

public class AboutActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tvVersion, tvDescription, tvFeatures, tvTeam;
    private ImageView ivLogo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        initViews();
        setupToolbar();
        setupContent();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvVersion = findViewById(R.id.tv_version);
        tvDescription = findViewById(R.id.tv_description);
        tvFeatures = findViewById(R.id.tv_features);
        tvTeam = findViewById(R.id.tv_team);
        ivLogo = findViewById(R.id.iv_logo);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void setupContent() {
        // Version
        tvVersion.setText("Version 1.0.0");

        // Description
        tvDescription.setText("DiapCare est une application mobile dédiée aux personnes diabétiques. " +
                "Elle vous aide à gérer votre traitement médicamenteux et vos rendez-vous médicaux " +
                "au quotidien, avec un système de rappels intelligents.");

        // Fonctionnalités
        tvFeatures.setText("📋 Gestion des médicaments\n" +
                "🔔 Rappels personnalisés\n" +
                "📅 Suivi des rendez-vous\n" +
                "📜 Historique des traitements\n" +
                "🏪 Pharmacies de garde à proximité\n" +
                "👤 Gestion du profil utilisateur");

        // Équipe
        tvTeam.setText("Développé avec 💙 pour la communauté diabétique");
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