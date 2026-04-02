package com.example.mindspace;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private List<Report> list;
    private int expandedPosition = -1;

    public HistoryAdapter(List<Report> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Report model = list.get(position);

        // Format Date
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy - HH:mm", Locale.getDefault());
        holder.tvDate.setText(sdf.format(new Date(model.getTimestamp())));

        // Set Scores & Colors for summary
        setScoreText(holder.tvADHD, "ADHD", model.getScore_adhd());
        setScoreText(holder.tvASD, "ASD", model.getScore_asd());
        setScoreText(holder.tvDYS, "DYS", model.getScore_dys());

        // Handle Expandable Charts
        boolean isExpanded = position == expandedPosition;
        holder.expandableLayout.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        
        if (isExpanded) {
            holder.progressADHD.setProgress(model.getScore_adhd());
            holder.progressASD.setProgress(model.getScore_asd());
            holder.progressDYS.setProgress(model.getScore_dys());
            holder.tvRecommendation.setText(model.getRecommendation());
        }

        holder.itemView.setOnClickListener(v -> {
            int currentPos = holder.getAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;

            int previousExpanded = expandedPosition;
            expandedPosition = isExpanded ? -1 : currentPos;

            notifyItemChanged(previousExpanded);
            notifyItemChanged(expandedPosition);
        });
    }

    private void setScoreText(TextView tv, String label, int score) {
        String risk = "Low";
        int color = 0xFF388E3C; // Green

        if (score >= 4) { risk = "Med"; color = 0xFFFBC02D; } // Yellow
        if (score >= 7) { risk = "High"; color = 0xFFD32F2F; } // Red

        tv.setText(label + ": " + risk);
        tv.setTextColor(color);
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvADHD, tvASD, tvDYS, tvRecommendation;
        LinearLayout expandableLayout;
        ProgressBar progressADHD, progressASD, progressDYS;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvADHD = itemView.findViewById(R.id.tvADHD);
            tvASD = itemView.findViewById(R.id.tvASD);
            tvDYS = itemView.findViewById(R.id.tvDYS);
            
            expandableLayout = itemView.findViewById(R.id.expandableLayout);
            progressADHD = itemView.findViewById(R.id.progressADHD);
            progressASD = itemView.findViewById(R.id.progressASD);
            progressDYS = itemView.findViewById(R.id.progressDYS);
            tvRecommendation = itemView.findViewById(R.id.tvRecommendation);
        }
    }
}
