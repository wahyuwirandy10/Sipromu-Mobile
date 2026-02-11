package com.yuyustore.sipromu;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;
    TextView tvRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        btnLogin.setOnClickListener(v -> loginUser());

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email dan Password harus diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService apiService = ApiConfig.getClient().create(ApiService.class);

        Map<String, String> data = new HashMap<>();
        data.put("email", email);
        data.put("password", password);

        Call<Map<String, Object>> call = apiService.loginUser(data);

        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {

                    Map<String, Object> res = response.body();

                    if (res.get("status") == null || res.get("message") == null) {
                        Toast.makeText(LoginActivity.this, "Response server tidak valid!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String status = res.get("status").toString();
                    String message = res.get("message").toString();

                    Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();

                    if (status.equals("success")) {

                        // ✅ AMBIL OBJECT "user"
                        if (res.get("user") == null) {
                            Toast.makeText(LoginActivity.this, "Data user tidak ditemukan di response!", Toast.LENGTH_LONG).show();
                            return;
                        }

                        Map<String, Object> user = (Map<String, Object>) res.get("user");

                        if (user.get("id_user") == null) {
                            Toast.makeText(LoginActivity.this, "ID User tidak dikirim oleh server!", Toast.LENGTH_LONG).show();
                            return;
                        }

                        String idUser = user.get("id_user").toString();

                        // ✅ SIMPAN SESSION + ID USER
                        SharedPreferences sp = getSharedPreferences("USER_SESSION", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sp.edit();
                        editor.putBoolean("is_login", true);
                        editor.putString("email", etEmail.getText().toString().trim());
                        editor.putString("id_user", idUser);
                        editor.apply();

                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    }

                } else {
                    Toast.makeText(LoginActivity.this, "Login gagal!", Toast.LENGTH_SHORT).show();
                }
            }


            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Server error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
