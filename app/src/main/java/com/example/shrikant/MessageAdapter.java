package com.example.shrikant;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {
    private List<Message> messages;

    public MessageAdapter(List<Message> messages) {
        this.messages = messages;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message message = messages.get(position);
        holder.tvMessage.setText(message.getText());

        // Dynamic alignment and styling
        LinearLayout messageContainer = holder.itemView.findViewById(R.id.messageContainer);
        if (message.isUser()) {
            messageContainer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            holder.tvMessage.setBackgroundResource(R.drawable.message_bubble_user);
            holder.tvMessage.setTextColor(holder.itemView.getResources().getColor(android.R.color.white, null));
        } else {
            messageContainer.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            holder.tvMessage.setBackgroundResource(R.drawable.message_bubble_ai);
            holder.tvMessage.setTextColor(holder.itemView.getResources().getColor(android.R.color.black, null));
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage;

        MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tvMessage);
        }
    }
}