package com.yuyustore.sipromu;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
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

public class TambahTransaksiActivity extends AppCompatActivity {

    private EditText etItem1, etItem2, etItem3, etKecamatan;
    private Button btnSimpan;
    private String idUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_transaksi);

        etItem1 = findViewById(R.id.etItem1);
        etItem2 = findViewById(R.id.etItem2);
        etItem3 = findViewById(R.id.etItem3);
        etKecamatan = findViewById(R.id.etKecamatan);
        btnSimpan = findViewById(R.id.btnSimpan);

        // ✅ AMBIL SESSION LOGIN
        SharedPreferences sp = getSharedPreferences("USER_SESSION", MODE_PRIVATE);
        boolean isLogin = sp.getBoolean("is_login", false);
        idUser = sp.getString("id_user", null);

        if (!isLogin || idUser == null || idUser.isEmpty()) {
            Toast.makeText(this, "Session login habis. Silakan login ulang.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        btnSimpan.setOnClickListener(v -> simpanData());
    }

    private void simpanData() {

        String item1 = etItem1.getText().toString().trim();
        String item2 = etItem2.getText().toString().trim();
        String item3 = etItem3.getText().toString().trim();
        String kecamatan = etKecamatan.getText().toString().trim();

        if (item1.isEmpty() || kecamatan.isEmpty()) {
            Toast.makeText(this, "Item 1 dan Kecamatan wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService apiService = ApiConfig.getClient().create(ApiService.class);

        Map<String, String> params = new HashMap<>();
        params.put("id_user", idUser); // ✅ LANGSUNG DARI LOGIN
        params.put("item1", item1);
        params.put("item2", item2);
        params.put("item3", item3);
        params.put("wilayah_kecamatan", kecamatan);

        Call<Map<String, Object>> call = apiService.tambahTransaksi(params);

        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {

                if (response.isSuccessful() && response.body() != null) {

                    Object status = response.body().get("status");
                    Object message = response.body().get("message");

                    if ("success".equals(status)) {
                        Toast.makeText(TambahTransaksiActivity.this,
                                "✅ " + message,
                                Toast.LENGTH_SHORT).show();

                        // ✅ KEMBALI KE DASHBOARD
                        Intent intent = new Intent(TambahTransaksiActivity.this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish(); // Tutup halaman tambah transaksi

                    } else {
                        Toast.makeText(TambahTransaksiActivity.this,
                                "⚠️ Gagal: " + message,
                                Toast.LENGTH_SHORT).show();
                    }

                } else {
                    Toast.makeText(TambahTransaksiActivity.this,
                            "Server error",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(TambahTransaksiActivity.this,
                        "Koneksi gagal: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
