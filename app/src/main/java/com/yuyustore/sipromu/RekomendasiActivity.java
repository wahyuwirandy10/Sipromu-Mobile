package com.yuyustore.sipromu;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.yuyustore.sipromu.adapter.RekomendasiAdapter;
import com.yuyustore.sipromu.model.RekomendasiModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RekomendasiActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EditText etKecamatan;
    private Button btnCari;
    private RekomendasiAdapter adapter;
    private List<RekomendasiModel> listRekomendasi = new ArrayList<>();
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rekomendasi);

        // Inisialisasi komponen
        recyclerView = findViewById(R.id.recyclerView);
        etKecamatan = findViewById(R.id.etKecamatan);
        btnCari = findViewById(R.id.btnCari);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RekomendasiAdapter(listRekomendasi);
        recyclerView.setAdapter(adapter);

        // 🔹 Saat pertama kali dibuka, tampilkan semua data
        getRekomendasi("");

        // Tombol cari berdasarkan kecamatan
        btnCari.setOnClickListener(v -> {
            String kecamatan = etKecamatan.getText().toString().trim();
            getRekomendasi(kecamatan);
        });

        // 🔹 Navigasi bawah
        bottomNavigationView.setSelectedItemId(R.id.nav_rekomendasi);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(RekomendasiActivity.this, MainActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_rekomendasi) {
                return true; // sudah di halaman ini
            } else if (id == R.id.nav_diagram) {
                startActivity(new Intent(RekomendasiActivity.this, DiagramActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(RekomendasiActivity.this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    private void getRekomendasi(String kecamatan) {
        ApiService apiService = ApiConfig.getClient().create(ApiService.class);
        Call<Map<String, Object>> call = apiService.getRekomendasi(kecamatan);

        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Object dataObj = response.body().get("data");
                    if (dataObj instanceof List<?>) {
                        listRekomendasi.clear();
                        List<?> rawList = (List<?>) dataObj;
                        for (Object o : rawList) {
                            if (o instanceof Map<?, ?>) {
                                Map<?, ?> map = (Map<?, ?>) o;
                                String antecedent = String.valueOf(map.get("antecedent"));
                                String consequent = String.valueOf(map.get("consequent"));
                                double confidence = Double.parseDouble(String.valueOf(map.get("confidence")));
                                double lift = Double.parseDouble(String.valueOf(map.get("lift")));

                                listRekomendasi.add(new RekomendasiModel(antecedent, consequent, confidence, lift));
                            }
                        }
                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(RekomendasiActivity.this, "Tidak ada data rekomendasi.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(RekomendasiActivity.this, "Gagal memuat data dari server.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(RekomendasiActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
