package com.example.mindspace;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.ViewHolder> {

    private List<GameInfo> list;

    public GameAdapter(List<GameInfo> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dashboard_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GameInfo game = list.get(position);
        holder.tvTitle.setText(game.getTitle());
        holder.tvDesc.setText(game.getDescription());
        holder.ivIcon.setImageResource(game.getIconResId());
        
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), game.getActivityClass());
            intent.putExtra("GAME_ID", game.getId());
            intent.putExtra("GAME_TITLE", game.getTitle());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc;
        ImageView ivIcon;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.cardTitle);
            tvDesc = itemView.findViewById(R.id.cardDesc);
            ivIcon = itemView.findViewById(R.id.cardIcon);
        }
    }
}
