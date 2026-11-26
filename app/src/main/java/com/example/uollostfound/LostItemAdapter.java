package com.example.uollostfound;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class LostItemAdapter extends RecyclerView.Adapter<LostItemAdapter.ViewHolder> {

    // Click interface (same idea as Lab Task 2)
    public interface OnItemClickListener {
        void onItemClick(LostItem item);
    }

    private final ArrayList<LostItem> items;
    private final OnItemClickListener listener;

    public LostItemAdapter(ArrayList<LostItem> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    // Static inner ViewHolder: holds the views of one card
    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        TextView tvItemName, tvType, tvLocation, tvContact, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            card       = itemView.findViewById(R.id.cardItem);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvType     = itemView.findViewById(R.id.tvType);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvContact  = itemView.findViewById(R.id.tvContact);
            tvStatus   = itemView.findViewById(R.id.tvStatus);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lost, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LostItem item = items.get(position);

        holder.tvItemName.setText(item.getItemName());
        holder.tvLocation.setText("📍 " + item.getLocation());
        holder.tvContact.setText("📞 " + item.getContact());

        boolean isLost = "Lost".equals(item.getType());
        holder.tvType.setText(isLost ? "LOST" : "FOUND");
        holder.tvType.setTextColor(Color.parseColor(isLost ? "#B91C1C" : "#15803D"));
        holder.tvType.setBackgroundColor(Color.parseColor(isLost ? "#FEE2E2" : "#DCFCE7"));

        if ("Returned".equals(item.getStatus())) {
            // Returned cards look different: grey and faded
            holder.card.setCardBackgroundColor(Color.parseColor("#E5E7EB"));
            holder.tvStatus.setText("✓ Returned");
            holder.tvStatus.setTextColor(Color.parseColor("#15803D"));
            holder.itemView.setAlpha(0.7f);
        } else {
            holder.card.setCardBackgroundColor(Color.WHITE);
            holder.tvStatus.setText("● Open");
            holder.tvStatus.setTextColor(Color.parseColor("#B45309"));
            holder.itemView.setAlpha(1f);
        }

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && listener != null) {
                listener.onItemClick(items.get(pos));
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}