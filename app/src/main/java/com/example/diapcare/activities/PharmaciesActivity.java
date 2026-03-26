package com.example.diapcare.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.example.diapcare.R;
import com.google.android.material.button.MaterialButton;

public class PharmaciesActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_LOCATION = 100;
    MaterialButton btnNearby, btnGarde;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacies);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        btnNearby = findViewById(R.id.btn_nearby);
        btnGarde = findViewById(R.id.btn_garde);

        // Bouton pharmacies proches
        btnNearby.setOnClickListener(v -> {
            if (checkLocationPermission()) {
                ouvrirPharmaciesProches();
            } else {
                demanderPermission();
            }
        });

        // Bouton pharmacies de garde
        btnGarde.setOnClickListener(v -> {
            if (checkLocationPermission()) {
                ouvrirPharmaciesDeGarde();
            } else {
                demanderPermission();
            }
        });
    }

    private boolean checkLocationPermission() {
        return ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void demanderPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                PERMISSION_REQUEST_LOCATION);
    }

    private void ouvrirPharmaciesProches() {
        // Ouvre Google Maps avec recherche pharmacies autour
        Uri uri = Uri.parse("geo:0,0?q=pharmacie");
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        intent.setPackage("com.google.android.apps.maps");

        // Si Google Maps n'est pas installé, ouvre le navigateur
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Uri browserUri = Uri.parse("https://www.google.com/maps/search/pharmacie+près+de+moi");
            startActivity(new Intent(Intent.ACTION_VIEW, browserUri));
        }
    }

    private void ouvrirPharmaciesDeGarde() {
        // Ouvre Google Maps avec recherche pharmacies de garde
        Uri uri = Uri.parse("geo:0,0?q=pharmacie+de+garde");
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        intent.setPackage("com.google.android.apps.maps");

        // Si Google Maps n'est pas installé, ouvre le navigateur
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Uri browserUri = Uri.parse("https://www.google.com/maps/search/pharmacie+de+garde");
            startActivity(new Intent(Intent.ACTION_VIEW, browserUri));
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_LOCATION) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                ouvrirPharmaciesProches();
            }
        }
    }
}