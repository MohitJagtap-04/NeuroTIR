package com.example.mindspace;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {

    private List<Message> list;

    public ChatAdapter(List<Message> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Message message = list.get(position);

        if (message.isUser()) {
            holder.tvUser.setText(message.getText());
            holder.tvUser.setVisibility(View.VISIBLE);
            holder.tvBot.setVisibility(View.GONE);
        } else {
            holder.tvBot.setText(message.getText());
            holder.tvBot.setVisibility(View.VISIBLE);
            holder.tvUser.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvUser, tvBot;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUser = itemView.findViewById(R.id.tvUserMessage);
            tvBot = itemView.findViewById(R.id.tvBotMessage);
        }
    }
}