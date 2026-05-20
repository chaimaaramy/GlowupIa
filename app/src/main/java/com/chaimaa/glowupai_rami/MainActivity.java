package com.chaimaa.glowupai_rami;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private TextView tvNomUtilisateur, tvAvatarInitiale, tvConseilJour, tvVoirTout, tvEmptyHistorique, tvLocation;
    private MaterialButton btnAnalyser;
    private MaterialCardView cardTip, cardMakeup, cardCoiffure, cardTeint, cardProfile, cardChatMain;
    private ImageView btnCloseTip;
    private RecyclerView recyclerHistorique;

    private final String[] conseils = {
            "Hydratez votre peau avant l'analyse pour de meilleurs résultats.",
            "Nettoyez votre visage avant de lancer l'analyse IA.",
            "Utilisez un éclairage naturel pour une meilleure précision.",
            "Retirez vos lunettes avant l'analyse faciale.",
            "Attachez vos cheveux pour dégager votre visage lors de l'analyse."
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupUser();
        setupBoutons();
        setupConseilDuJour();
        setupRecyclerView();
        
        // Démarrer la récupération de la localisation
        checkLocationPermissionAndFetch();
    }

    private void initViews() {
        tvNomUtilisateur = findViewById(R.id.tv_nom_utilisateur);
        tvAvatarInitiale = findViewById(R.id.tv_avatar_initiale);
        tvLocation = findViewById(R.id.tv_location);
        btnAnalyser = findViewById(R.id.btn_analyser);
        cardTip = findViewById(R.id.card_tip);
        cardProfile = findViewById(R.id.card_profile);
        btnCloseTip = findViewById(R.id.btn_close_tip);
        tvConseilJour = findViewById(R.id.tv_conseil_jour);
        tvVoirTout = findViewById(R.id.tv_voir_tout);
        tvEmptyHistorique = findViewById(R.id.tv_empty_historique);
        recyclerHistorique = findViewById(R.id.recycler_historique);

        cardMakeup = findViewById(R.id.card_makeup);
        cardCoiffure = findViewById(R.id.card_coiffure);
        cardTeint = findViewById(R.id.card_teint);
        cardChatMain = findViewById(R.id.card_chat_ia_main);
    }

    private void setupUser() {
        SharedPreferences prefs = getSharedPreferences("glowup_prefs", MODE_PRIVATE);
        String nom = prefs.getString("user_name", "Chaimaa");
        tvNomUtilisateur.setText("Bonjour, " + nom + " ✨");
        if (!nom.isEmpty()) {
            tvAvatarInitiale.setText(nom.substring(0, Math.min(nom.length(), 2)).toUpperCase());
        }
    }

    private void checkLocationPermissionAndFetch() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            fetchLocation();
        }
    }

    private void fetchLocation() {
        if (tvLocation != null) tvLocation.setText("Recherche de votre ville...");
        LocationHelper.getLastLocation(this, new LocationHelper.LocationCallback() {
            @Override
            public void onLocationReceived(String address) {
                if (tvLocation != null) tvLocation.setText("📍 " + address);
            }

            @Override
            public void onError(String error) {
                if (tvLocation != null) tvLocation.setText("📍 Localisation indisponible");
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchLocation();
            } else {
                if (tvLocation != null) tvLocation.setText("📍 Permission refusée");
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupUser();
    }

    private void setupBoutons() {
        View.OnClickListener goToProfile = v -> {
            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
        };

        if (cardProfile != null) cardProfile.setOnClickListener(goToProfile);
        if (tvNomUtilisateur != null) tvNomUtilisateur.setOnClickListener(goToProfile);

        if (btnAnalyser != null) {
            btnAnalyser.setOnClickListener(v -> {
                startActivity(new Intent(this, CameraActivity.class));
            });
        }

        if (cardMakeup != null) cardMakeup.setOnClickListener(v -> ouvrirAnalyseSpecifique("Makeup"));
        if (cardCoiffure != null) cardCoiffure.setOnClickListener(v -> ouvrirAnalyseSpecifique("Coiffure"));
        if (cardTeint != null) cardTeint.setOnClickListener(v -> ouvrirAnalyseSpecifique("Teint"));

        if (cardChatMain != null) {
            cardChatMain.setOnClickListener(v -> {
                startActivity(new Intent(MainActivity.this, ChatActivity.class));
            });
        }

        if (tvVoirTout != null) {
            tvVoirTout.setOnClickListener(v -> {
                startActivity(new Intent(this, HistoriqueActivity.class));
            });
        }
    }

    private void ouvrirAnalyseSpecifique(String categorie) {
        Toast.makeText(this, "Lancement de l'analyse : " + categorie, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, CameraActivity.class);
        intent.putExtra("categorie", categorie);
        startActivity(intent);
    }

    private void setupConseilDuJour() {
        int index = (int) (Math.random() * conseils.length);
        tvConseilJour.setText(conseils[index]);
        if (btnCloseTip != null) {
            btnCloseTip.setOnClickListener(v -> cardTip.setVisibility(View.GONE));
        }
    }

    private void setupRecyclerView() {
        if (recyclerHistorique != null) {
            recyclerHistorique.setLayoutManager(new LinearLayoutManager(this));
            tvEmptyHistorique.setVisibility(View.VISIBLE);
        }
    }
}
