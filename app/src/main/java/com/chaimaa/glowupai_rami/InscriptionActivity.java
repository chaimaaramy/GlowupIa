package com.chaimaa.glowupai_rami;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class InscriptionActivity extends AppCompatActivity {

    private EditText etNom, etEmail, etPassword, etConfirmPassword, etDateNaissance;
    private CheckBox cbConditions;
    private Button btnInscription;
    private TextView tvLogin;
    private OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inscription);

        initViews();
        setupListeners();
    }

    private void initViews() {
        etNom = findViewById(R.id.etNom);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etDateNaissance = findViewById(R.id.etDateNaissance);
        cbConditions = findViewById(R.id.cbConditions);
        btnInscription = findViewById(R.id.btnInscription);
        tvLogin = findViewById(R.id.tvLogin);
    }

    private void setupListeners() {
        // Suppression du DatePickerDialog pour permettre la saisie manuelle
        btnInscription.setOnClickListener(v -> {
            if (validateFields()) {
                registerUser();
            }
        });

        tvLogin.setOnClickListener(v -> finish());
    }

    private boolean validateFields() {
        String nom = etNom.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String dateNaiss = etDateNaissance.getText().toString().trim();

        if (nom.isEmpty()) {
            etNom.setError("Nom requis");
            return false;
        }
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Email invalide");
            return false;
        }
        if (password.length() < 6) {
            etPassword.setError("Minimum 6 caractères");
            return false;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Les mots de passe ne correspondent pas");
            return false;
        }
        if (dateNaiss.isEmpty()) {
            etDateNaissance.setError("Date de naissance requise");
            return false;
        }
        if (!cbConditions.isChecked()) {
            Toast.makeText(this, "Acceptez les conditions", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void registerUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String nom = etNom.getText().toString().trim();
        String dateNaiss = etDateNaissance.getText().toString().trim();

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("email", email);
            jsonBody.put("password", password);

            // Ajout des métadonnées (nom et date de naissance) pour Supabase
            JSONObject userMetadata = new JSONObject();
            userMetadata.put("full_name", nom);
            userMetadata.put("birth_date", dateNaiss);
            jsonBody.put("data", userMetadata);

            RequestBody body = RequestBody.create(
                    jsonBody.toString(),
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(Config.SUPABASE_URL + "/auth/v1/signup")
                    .post(body)
                    .addHeader("apikey", Config.SUPABASE_ANON_KEY)
                    .addHeader("Content-Type", "application/json")
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> Toast.makeText(InscriptionActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String responseData = response.body().string();
                    runOnUiThread(() -> {
                        if (response.isSuccessful()) {
                            Toast.makeText(InscriptionActivity.this, "Inscription réussie !", Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            try {
                                JSONObject errorJson = new JSONObject(responseData);
                                String message = errorJson.optString("msg", errorJson.optString("error_description", "Échec de l'inscription"));
                                Toast.makeText(InscriptionActivity.this, message, Toast.LENGTH_LONG).show();
                            } catch (Exception e) {
                                Toast.makeText(InscriptionActivity.this, "Erreur inconnue", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }
            });

        } catch (Exception e) {
            Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
