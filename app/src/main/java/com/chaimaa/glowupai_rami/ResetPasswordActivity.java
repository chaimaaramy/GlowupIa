package com.chaimaa.glowupai_rami;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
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

public class ResetPasswordActivity extends AppCompatActivity {

    private EditText etNewPassword, etConfirmNewPassword;
    private Button btnUpdate;
    private String accessToken;
    private final OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmNewPassword = findViewById(R.id.etConfirmNewPassword);
        btnUpdate = findViewById(R.id.btnUpdatePassword);

        // Récupérer le token depuis le Deep Link
        handleDeepLink();

        btnUpdate.setOnClickListener(v -> {
            String password = etNewPassword.getText().toString().trim();
            String confirmPassword = etConfirmNewPassword.getText().toString().trim();

            if (validate(password, confirmPassword)) {
                updatePassword(password);
            }
        });
    }

    private void handleDeepLink() {
        Uri data = getIntent().getData();
        if (data != null) {
            // Supabase met souvent le token dans le fragment (#access_token=...)
            String fragment = data.getFragment();
            if (fragment != null && fragment.contains("access_token=")) {
                accessToken = fragment.split("access_token=")[1].split("&")[0];
                Log.d("RESET_PWD", "Token récupéré : " + accessToken);
            } else {
                // Parfois c'est dans les paramètres de requête (?access_token=...)
                accessToken = data.getQueryParameter("access_token");
            }
        }

        if (accessToken == null) {
            Toast.makeText(this, "Lien de réinitialisation invalide ou expiré.", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private boolean validate(String password, String confirmPassword) {
        if (password.length() < 6) {
            etNewPassword.setError("Minimum 6 caractères");
            return false;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmNewPassword.setError("Les mots de passe ne correspondent pas");
            return false;
        }
        return true;
    }

    private void updatePassword(String newPassword) {
        try {
            JSONObject json = new JSONObject();
            json.put("password", newPassword);

            RequestBody body = RequestBody.create(
                    json.toString(),
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(Config.SUPABASE_URL + "/auth/v1/user")
                    .put(body)
                    .addHeader("apikey", Config.SUPABASE_ANON_KEY)
                    .addHeader("Authorization", "Bearer " + accessToken)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> Toast.makeText(ResetPasswordActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    final String responseBody = response.body().string();
                    runOnUiThread(() -> {
                        if (response.isSuccessful()) {
                            Toast.makeText(ResetPasswordActivity.this, "Mot de passe mis à jour avec succès !", Toast.LENGTH_LONG).show();
                            finish(); // Retour au Login
                        } else {
                            Log.e("RESET_PWD_ERROR", responseBody);
                            Toast.makeText(ResetPasswordActivity.this, "Échec de la mise à jour.", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
