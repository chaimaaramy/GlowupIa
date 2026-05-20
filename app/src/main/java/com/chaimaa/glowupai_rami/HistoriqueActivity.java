package com.chaimaa.glowupai_rami;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HistoriqueActivity extends AppCompatActivity {

    private RecyclerView              recyclerHistorique;
    private TextView                  tvEmptyHistorique;
    private HistoriqueAdapter         adapter;
    private final List<AnalyseItem>   analyseList = new ArrayList<>();

    // ══════════════════════════════════════════════════════════════════════
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historique);

        initViews();
        setupRecyclerView();
        chargerAnalyses();
    }

    // ── Init vues ──────────────────────────────────────────────────────────
    private void initViews() {
        recyclerHistorique = findViewById(R.id.recycler_historique);
        tvEmptyHistorique  = findViewById(R.id.tv_empty_historique);

        // Bouton retour via ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    // ── RecyclerView ───────────────────────────────────────────────────────
    private void setupRecyclerView() {
        adapter = new HistoriqueAdapter(analyseList, item -> {
            Intent intent = new Intent(HistoriqueActivity.this, ResultActivity.class);
            intent.putExtra("analyse_id",      item.getId());
            intent.putExtra("analyse_titre",   item.getTitre());
            intent.putExtra("analyse_forme",   item.getForme());
            intent.putExtra("analyse_teint",   item.getTeint());
            intent.putExtra("analyse_conseil", item.getConseil());
            startActivity(intent);
        });

        recyclerHistorique.setLayoutManager(new LinearLayoutManager(this));
        recyclerHistorique.setNestedScrollingEnabled(false);
        recyclerHistorique.setAdapter(adapter);
    }

    // ── Chargement des donnees ─────────────────────────────────────────────
    private void chargerAnalyses() {
        // TODO : remplacer par Firebase Firestore
        analyseList.clear();
        analyseList.add(new AnalyseItem("1", "Analyse du 15 jan", "Ovale", "Teint dore",   "Makeup naturel recommande"));
        analyseList.add(new AnalyseItem("2", "Analyse du 10 jan", "Carre", "Teint clair",  "Contouring doux conseille"));
        analyseList.add(new AnalyseItem("3", "Analyse du 05 jan", "Rond",  "Teint chaud",  "Fards a paupieres smoky"));
        analyseList.add(new AnalyseItem("4", "Analyse du 28 dec", "Ovale", "Teint neutre", "Levres colorees recommandees"));

        majAffichage();
    }

    // ── Affichage vide ou liste ────────────────────────────────────────────
    private void majAffichage() {
        if (analyseList.isEmpty()) {
            tvEmptyHistorique.setVisibility(View.VISIBLE);
            recyclerHistorique.setVisibility(View.GONE);
        } else {
            tvEmptyHistorique.setVisibility(View.GONE);
            recyclerHistorique.setVisibility(View.VISIBLE);
            adapter.notifyDataSetChanged();
        }
    }

    // ── Gestion bouton retour toolbar ─────────────────────────────────────
    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}