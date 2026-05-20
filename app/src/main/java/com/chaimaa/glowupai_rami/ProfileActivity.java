package com.chaimaa.glowupai_rami;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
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

public class ProfileActivity extends AppCompatActivity {

    private EditText etNom, etEmail, etPassword;
    private TextView tvInitiale;
    private Button btnSave, btnLogout;
    private ImageButton btnBack;
    private final OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        etNom = findViewById(R.id.etProfileNom);
        etEmail = findViewById(R.id.etProfileEmail);
        etPassword = findViewById(R.id.etProfilePassword);
        tvInitiale = findViewById(R.id.tvProfileInitiale);
        btnSave = findViewById(R.id.btnSaveProfile);
        btnLogout = findViewById(R.id.btnLogout);
        btnBack = findViewById(R.id.btnBack);

        loadUserData();

        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveProfile());
        btnLogout.setOnClickListener(v -> logout());
    }

    private void loadUserData() {
        SharedPreferences prefs = getSharedPreferences("glowup_prefs", MODE_PRIVATE);
        String name = prefs.getString("user_name", "Chaimaa");
        String email = prefs.getString("user_email", "utilisateur@gmail.com");

        etNom.setText(name);
        etEmail.setText(email);
        if (!name.isEmpty()) {
            tvInitiale.setText(name.substring(0, 1).toUpperCase());
        }
    }

    private void saveProfile() {
        String newName = etNom.getText().toString().trim();
        String newPassword = etPassword.getText().toString().trim();

        if (newName.isEmpty()) {
            etNom.setError("Le nom ne peut pas être vide");
            return;
        }

        // Sauvegarde locale du nom
        SharedPreferences prefs = getSharedPreferences("glowup_prefs", MODE_PRIVATE);
        prefs.edit().putString("user_name", newName).apply();
        tvInitiale.setText(newName.substring(0, 1).toUpperCase());

        // Si un nouveau mot de passe est saisi, on tente de le mettre à jour sur Supabase
        if (!newPassword.isEmpty()) {
            if (newPassword.length() < 6) {
                etPassword.setError("Minimum 6 caractères");
                return;
            }
            updatePasswordOnSupabase(newPassword);
        } else {
            Toast.makeText(this, "Profil mis à jour !", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void updatePasswordOnSupabase(String password) {
        SharedPreferences prefs = getSharedPreferences("glowup_prefs", MODE_PRIVATE);
        String token = prefs.getString("access_token", "");

        try {
            JSONObject json = new JSONObject();
            json.put("password", password);

            RequestBody body = RequestBody.create(
                    json.toString(),
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(Config.SUPABASE_URL + "/auth/v1/user")
                    .put(body)
                    .addHeader("apikey", Config.SUPABASE_ANON_KEY)
                    .addHeader("Authorization", "Bearer " + token)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> Toast.makeText(ProfileActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    runOnUiThread(() -> {
                        if (response.isSuccessful()) {
                            Toast.makeText(ProfileActivity.this, "Mot de passe mis à jour !", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(ProfileActivity.this, "Échec de mise à jour du mot de passe", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void logout() {
        SharedPreferences prefs = getSharedPreferences("glowup_prefs", MODE_PRIVATE);
        prefs.edit().clear().apply();
        
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
