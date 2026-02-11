package com.yuyustore.sipromu;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.yuyustore.sipromu.R;

import java.util.ArrayList;

public class DiagramActivity extends AppCompatActivity {

    private BarChart barChart;
    private PieChart pieChart;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_diagram);

        // Inisialisasi view
        barChart = findViewById(R.id.barChart);
        pieChart = findViewById(R.id.pieChart);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        // Tampilkan chart
        tampilkanBarChart();
        tampilkanPieChart();

        // 🔹 Setup navigasi bawah
        bottomNavigationView.setSelectedItemId(R.id.nav_diagram);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(DiagramActivity.this, MainActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_rekomendasi) {
                startActivity(new Intent(DiagramActivity.this, RekomendasiActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_diagram) {
                return true; // sudah di halaman ini
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(DiagramActivity.this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    private void tampilkanBarChart() {
        ArrayList<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(1, 0.66f));
        entries.add(new BarEntry(2, 0.4f));
        entries.add(new BarEntry(3, 0.8f));

        BarDataSet dataSet = new BarDataSet(entries, "Confidence");
        dataSet.setColors(
                Color.parseColor("#2563EB"),
                Color.parseColor("#34D399"),
                Color.parseColor("#FBBF24")
        );
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.6f);
        barChart.setData(barData);
        barChart.setFitBars(true);
        barChart.getDescription().setEnabled(false);
        barChart.animateY(1000);
    }

    private void tampilkanPieChart() {
        ArrayList<PieEntry> pieEntries = new ArrayList<>();
        pieEntries.add(new PieEntry(40, "Support"));
        pieEntries.add(new PieEntry(66, "Confidence"));
        pieEntries.add(new PieEntry(120, "Lift"));

        PieDataSet pieDataSet = new PieDataSet(pieEntries, "Distribusi Nilai");
        pieDataSet.setColors(
                Color.parseColor("#2563EB"),
                Color.parseColor("#34D399"),
                Color.parseColor("#FBBF24")
        );
        pieDataSet.setValueTextColor(Color.WHITE);
        pieDataSet.setValueTextSize(14f);

        PieData pieData = new PieData(pieDataSet);
        pieChart.setData(pieData);
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.animateY(1200);
    }
}
