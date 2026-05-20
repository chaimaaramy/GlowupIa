package com.chaimaa.glowupai_rami;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2500; // 2.5 secondes

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(this::naviguerVers, SPLASH_DELAY);
    }

    // ── Décision de navigation après le splash ─────────────────────────────
    private void naviguerVers() {
        Intent intent;

        if (estConnecte()) {
            // Utilisateur déjà connecté → MainActivity
            intent = new Intent(SplashActivity.this, MainActivity.class);
        } else {
            // Première visite ou déconnecté → LoginActivity
            intent = new Intent(SplashActivity.this, LoginActivity.class);
        }

        startActivity(intent);
        finish(); // empêche le retour au Splash
    }

    // ── Vérification session (SharedPreferences) ───────────────────────────
    private boolean estConnecte() {
        SharedPreferences prefs = getSharedPreferences("glowup_prefs", MODE_PRIVATE);
        return prefs.getBoolean("is_logged_in", false);
    }
}