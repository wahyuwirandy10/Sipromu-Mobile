package com.yuyustore.sipromu.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.view.animation.AlphaAnimation;

import com.yuyustore.sipromu.R;
import com.yuyustore.sipromu.model.RekomendasiModel;
import java.util.List;

public class RekomendasiAdapter extends RecyclerView.Adapter<RekomendasiAdapter.ViewHolder> {

    private List<RekomendasiModel> rekomendasiList;

    public RekomendasiAdapter(List<RekomendasiModel> rekomendasiList) {
        this.rekomendasiList = rekomendasiList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_rekomendasi, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RekomendasiModel model = rekomendasiList.get(position);

        holder.tvProduk.setText(model.getAntecedent());
        holder.tvRekom.setText(model.getConsequent());
        holder.tvConfidence.setText("Confidence: " + String.format("%.2f", model.getConfidence() * 100) + "%");
        holder.tvLift.setText("Lift: " + String.format("%.2f", model.getLift()));

        // 🌟 Efek animasi fade-in setiap item muncul
        setFadeAnimation(holder.itemView);
    }

    private void setFadeAnimation(View view) {
        AlphaAnimation anim = new AlphaAnimation(0.0f, 1.0f);
        anim.setDuration(500);
        view.startAnimation(anim);
    }

    @Override
    public int getItemCount() {
        return rekomendasiList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvProduk, tvRekom, tvConfidence, tvLift;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProduk = itemView.findViewById(R.id.tvProduk);
            tvRekom = itemView.findViewById(R.id.tvRekom);
            tvConfidence = itemView.findViewById(R.id.tvConfidence);
            tvLift = itemView.findViewById(R.id.tvLift);
        }
    }
}
