package com.chaimaa.glowupai_rami;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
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

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvInscription, tvForgotPassword;
    private final OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialisation des vues
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvInscription = findViewById(R.id.tvInscription);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        // Action du bouton de connexion
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (validateInput(email, password)) {
                loginToSupabase(email, password);
            }
        });

        // Lien vers l'inscription
        tvInscription.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, InscriptionActivity.class);
            startActivity(intent);
        });

        // Lien vers le mot de passe oublié
        tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }

    private boolean validateInput(String email, String password) {
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Email invalide");
            return false;
        }
        if (password.length() < 6) {
            etPassword.setError("Le mot de passe doit faire au moins 6 caractères");
            return false;
        }
        return true;
    }

    private void loginToSupabase(String email, String password) {
        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("email", email);
            jsonBody.put("password", password);

            RequestBody body = RequestBody.create(
                    jsonBody.toString(),
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(Config.SUPABASE_URL + "/auth/v1/token?grant_type=password")
                    .post(body)
                    .addHeader("apikey", Config.SUPABASE_ANON_KEY)
                    .addHeader("Content-Type", "application/json")
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Erreur réseau : " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    final String responseData = response.body().string();
                    runOnUiThread(() -> {
                        if (response.isSuccessful()) {
                            try {
                                JSONObject json = new JSONObject(responseData);
                                String accessToken = json.getString("access_token");
                                // Sauvegarde de la session avec le token et l'email
                                saveSession(email, accessToken);
                                
                                Toast.makeText(LoginActivity.this, "Connexion réussie !", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                                startActivity(intent);
                                finish();
                            } catch (Exception e) {
                                Toast.makeText(LoginActivity.this, "Erreur de traitement", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            handleError(responseData);
                        }
                    });
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleError(String responseData) {
        try {
            JSONObject json = new JSONObject(responseData);
            String errorDescription = json.optString("error_description", "Identifiants invalides");
            
            if (errorDescription.contains("Email not confirmed")) {
                Toast.makeText(this, "Veuillez confirmer votre email avant de vous connecter", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, errorDescription, Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Échec de l'authentification", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveSession(String email, String token) {
        SharedPreferences prefs = getSharedPreferences("glowup_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("is_logged_in", true);
        editor.putString("user_email", email);
        editor.putString("access_token", token);
        
        // On extrait le nom avant le @ pour l'affichage
        String name = email.contains("@") ? email.split("@")[0] : email;
        editor.putString("user_name", name);
        editor.apply();
    }
}
