package com.yuyustore.sipromu;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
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

public class RegisterActivity extends AppCompatActivity {

    EditText etNama, etEmail, etPassword, etUsaha, etKategori, etKecamatan, etDesa;
    Button btnRegister;
    TextView tvBackToLogin; // ✅ TAMBAHAN INI

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etNama = findViewById(R.id.etNama);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etUsaha = findViewById(R.id.etUsaha);
        etKategori = findViewById(R.id.etKategori);
        etKecamatan = findViewById(R.id.etKecamatan);
        etDesa = findViewById(R.id.etDesa);
        btnRegister = findViewById(R.id.btnRegister);

        tvBackToLogin = findViewById(R.id.tvBackToLogin); // ✅ HUBUNGKAN ID

        btnRegister.setOnClickListener(v -> registerUser());

        // ✅✅✅ INI YANG MEMBUAT TEKS BISA DIKLIK KE LOGIN
        tvBackToLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String nama = etNama.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String usaha = etUsaha.getText().toString().trim();
        String kategori = etKategori.getText().toString().trim();
        String kecamatan = etKecamatan.getText().toString().trim();
        String desa = etDesa.getText().toString().trim();

        if (nama.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> data = new HashMap<>();
        data.put("nama_lengkap", nama);
        data.put("email", email);
        data.put("password", password);
        data.put("nama_usaha", usaha);
        data.put("kategori_usaha", kategori);
        data.put("lokasi_kecamatan", kecamatan);
        data.put("lokasi_desa", desa);

        ApiService apiService = ApiConfig.getClient().create(ApiService.class);
        Call<Map<String, Object>> call = apiService.registerUser(data);

        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> res = response.body();
                    String status = (String) res.get("status");
                    String message = (String) res.get("message");

                    Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show();

                    if ("success".equals(status)) {
                        finish(); // ✅ Balik otomatis ke Login
                    }
                } else {
                    Toast.makeText(RegisterActivity.this, "Gagal mendaftar!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(RegisterActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
