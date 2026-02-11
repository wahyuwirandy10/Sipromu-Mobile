package com.yuyustore.sipromu;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    Button btnTambah, btnRekomendasi, btnDiagram, btnLogout;
    BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 🔹 Inisialisasi tombol
        btnTambah = findViewById(R.id.btnTambah);
        btnRekomendasi = findViewById(R.id.btnRekomendasi);
        btnDiagram = findViewById(R.id.btnDiagram);
       // btnLogout = findViewById(R.id.btnLogout);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        // 🔹 Set default item aktif ke Beranda
        bottomNavigationView.setSelectedItemId(R.id.nav_home);

        // 🔹 Aksi tombol utama di tengah layar
        btnTambah.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, TambahTransaksiActivity.class)));

        btnRekomendasi.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, RekomendasiActivity.class)));

        btnDiagram.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, DiagramActivity.class)));

       // btnLogout.setOnClickListener(v -> {
         //   finishAffinity(); // keluar dari semua activity
       // });

        // 🔹 Aksi untuk navigasi bawah
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true; // sudah di halaman ini
            } else if (id == R.id.nav_rekomendasi) {
                startActivity(new Intent(MainActivity.this, RekomendasiActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_diagram) {
                startActivity(new Intent(MainActivity.this, DiagramActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }
}
