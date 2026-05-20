package com.chaimaa.glowupai_rami;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class ResultActivity extends AppCompatActivity {

    private ImageView ivPhotoAnalyse, btnRetour, btnPartager;
    private TextView tvFormeHeader, tvBadgeForme, tvBadgeTeint, tvBadgeMakeup, tvBadgeCoiffure;
    private TextView tvFormeBadge, tvFormeDescription, tvTeintDescription;
    private MaterialButton btnSauvegarder, btnNouvelleAnalyse;
    private MaterialCardView cardChatIA;

    private String forme, teint;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        initViews();
        recupererDonnees();
        setupActions();
    }

    private void initViews() {
        // Header
        ivPhotoAnalyse = findViewById(R.id.iv_photo_analyse);
        btnRetour = findViewById(R.id.btn_retour);
        btnPartager = findViewById(R.id.btn_partager);
        tvFormeHeader = findViewById(R.id.tv_forme_visage_header);

        // Badges (les 4 petites cartes)
        tvBadgeForme = findViewById(R.id.tv_badge_forme);
        tvBadgeTeint = findViewById(R.id.tv_badge_teint);
        tvBadgeMakeup = findViewById(R.id.tv_badge_makeup);
        tvBadgeCoiffure = findViewById(R.id.tv_badge_coiffure);

        // Sections Détails
        tvFormeBadge = findViewById(R.id.tv_forme_badge);
        tvFormeDescription = findViewById(R.id.tv_forme_description);
        tvTeintDescription = findViewById(R.id.tv_teint_description);

        // Agent Chatbot
        cardChatIA = findViewById(R.id.card_chat_ia);

        // Boutons du bas
        btnSauvegarder = findViewById(R.id.btn_sauvegarder);
        btnNouvelleAnalyse = findViewById(R.id.btn_nouvelle_analyse);
    }

    private void recupererDonnees() {
        forme = getIntent().getStringExtra("analyse_forme");
        teint = getIntent().getStringExtra("analyse_teint");

        if (forme == null) forme = "Ovale";
        if (teint == null) teint = "Doré";

        // Affichage
        tvFormeHeader.setText("Visage " + forme);
        tvBadgeForme.setText(forme);
        tvBadgeTeint.setText(teint);
        tvFormeBadge.setText(forme);
        tvFormeDescription.setText("D'après notre IA, votre visage est de forme " + forme + ". C'est une structure très harmonieuse.");
        tvTeintDescription.setText("Votre teint est " + teint + ". Nous vous conseillons des tons chauds.");
    }

    private void setupActions() {
        btnRetour.setOnClickListener(v -> finish());

        // Lancer l'Agent IA (Chatbot)
        if (cardChatIA != null) {
            cardChatIA.setOnClickListener(v -> {
                Intent intent = new Intent(this, ChatActivity.class);
                intent.putExtra("forme", forme);
                startActivity(intent);
            });
        }

        btnPartager.setOnClickListener(v -> {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, "Mon score GlowUp : Visage " + forme);
            startActivity(Intent.createChooser(share, "Partager via"));
        });

        btnSauvegarder.setOnClickListener(v ->
                Toast.makeText(this, "Analyse sauvegardée !", Toast.LENGTH_SHORT).show()
        );

        btnNouvelleAnalyse.setOnClickListener(v -> {
            startActivity(new Intent(this, CameraActivity.class));
            finish();
        });
    }
}