package com.yuyustore.sipromu;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etNama, etUsaha, etKategori, etKecamatan, etDesa;
    private Button btnSimpanProfil;

    private String emailUser = "";
    private String idUser = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // Ambil session
        SharedPreferences session = getSharedPreferences("USER_SESSION", MODE_PRIVATE);
        emailUser = session.getString("email", "");
        idUser = session.getString("id_user", "");

        if (emailUser.isEmpty() || idUser.isEmpty()) {
            Toast.makeText(this, "Session habis, silakan login ulang.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Inisialisasi view
        etNama      = findViewById(R.id.etNama);
        etUsaha     = findViewById(R.id.etUsaha);
        etKategori  = findViewById(R.id.etKategori);
        etKecamatan = findViewById(R.id.etKecamatan);
        etDesa      = findViewById(R.id.etDesa);
        btnSimpanProfil = findViewById(R.id.btnSimpanProfil);

        // Prefill data dari server
        loadProfileToForm();

        // Tombol Simpan
        btnSimpanProfil.setOnClickListener(v -> simpanPerubahan());
    }

    // ================= LOAD PROFIL KE FORM =================
    private void loadProfileToForm() {
        ApiService api = ApiConfig.getClient().create(ApiService.class);
        api.getProfile(emailUser).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(EditProfileActivity.this, "Gagal memuat profil.", Toast.LENGTH_SHORT).show();
                    return;
                }

                Map<String, Object> res = response.body();
                if (!"success".equalsIgnoreCase(String.valueOf(res.get("status")))) {
                    Toast.makeText(EditProfileActivity.this, "Profil tidak ditemukan.", Toast.LENGTH_SHORT).show();
                    return;
                }

                Map<String, Object> user = (Map<String, Object>) res.get("user");

                etNama.setText(String.valueOf(user.get("nama_lengkap")));
                etUsaha.setText(String.valueOf(user.get("nama_usaha")));
                etKategori.setText(String.valueOf(user.get("kategori_usaha")));
                etKecamatan.setText(String.valueOf(user.get("lokasi_kecamatan")));
                etDesa.setText(String.valueOf(user.get("lokasi_desa")));
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(EditProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // ================= SIMPAN PERUBAHAN =================
    private void simpanPerubahan() {
        String nama      = etNama.getText().toString().trim();
        String usaha     = etUsaha.getText().toString().trim();
        String kategori  = etKategori.getText().toString().trim();
        String kecamatan = etKecamatan.getText().toString().trim();
        String desa      = etDesa.getText().toString().trim();

        if (nama.isEmpty() || usaha.isEmpty()) {
            Toast.makeText(this, "Nama lengkap dan nama usaha wajib diisi.", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> data = new HashMap<>();
        data.put("id_user", idUser);                // ✅ PENTING!
        data.put("nama_lengkap", nama);
        data.put("nama_usaha", usaha);
        data.put("kategori_usaha", kategori);
        data.put("lokasi_kecamatan", kecamatan);
        data.put("lokasi_desa", desa);

        ApiService api = ApiConfig.getClient().create(ApiService.class);
        api.updateProfile(data).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(EditProfileActivity.this, "Gagal menyimpan profile.", Toast.LENGTH_SHORT).show();
                    return;
                }

                Map<String, Object> res = response.body();
                String status  = String.valueOf(res.get("status"));
                String message = String.valueOf(res.get("message"));

                Toast.makeText(EditProfileActivity.this, message, Toast.LENGTH_SHORT).show();

                if ("success".equalsIgnoreCase(status)) {
                    finish(); // kembali ke ProfileActivity
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(EditProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
