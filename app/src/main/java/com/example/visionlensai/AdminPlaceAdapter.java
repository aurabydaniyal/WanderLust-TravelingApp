package com.example.visionlensai;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminPlaceAdapter extends RecyclerView.Adapter<AdminPlaceAdapter.ViewHolder> {

    public interface OnAdminPlaceActionListener {
        void onEditPlace(Product place);
        void onDeletePlace(Product place);
    }

    private final List<Product> places;
    private final OnAdminPlaceActionListener listener;
    private Map<Integer, Integer> reservedSeatsMap = new HashMap<>();

    public AdminPlaceAdapter(List<Product> places, OnAdminPlaceActionListener listener) {
        this.places = places;
        this.listener = listener;
    }

    public void setReservedSeatsMap(Map<Integer, Integer> map) {
        this.reservedSeatsMap = map != null ? map : new HashMap<>();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_place, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product place = places.get(position);
        Context context = holder.itemView.getContext();

        holder.tvTitle.setText(place.getTitle());
        holder.tvMeta.setText(place.getCountry() + " • " + place.getContinent() + " • " + place.getPrice());
        holder.tvDesc.setText(place.getDescription());

        Integer reservedObj = reservedSeatsMap.get(place.getId());
        int reserved = reservedObj != null ? reservedObj : 0;
        int availableSeats = Math.max(0, place.getTotalSeats() - reserved);
        holder.tvDurationSeats.setText(place.getDuration() + " • " + availableSeats + "/" + place.getTotalSeats() + " seats free");

        ImageUtils.loadTourImage(context, holder.ivImage, place.getImageUri(), place.getImageResId(), place.getImageResName());

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditPlace(place);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeletePlace(place);
            }
        });

        holder.itemView.setAlpha(0f);
        holder.itemView.setTranslationY(20f);
        holder.itemView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(240)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    @Override
    public int getItemCount() {
        return places != null ? places.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvTitle;
        TextView tvMeta;
        TextView tvDurationSeats;
        TextView tvDesc;
        Button btnEdit;
        Button btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivAdminPlaceImage);
            tvTitle = itemView.findViewById(R.id.tvAdminPlaceTitle);
            tvMeta = itemView.findViewById(R.id.tvAdminPlaceMeta);
            tvDurationSeats = itemView.findViewById(R.id.tvAdminPlaceDurationSeats);
            tvDesc = itemView.findViewById(R.id.tvAdminPlaceDesc);
            btnEdit = itemView.findViewById(R.id.btnAdminEditPlace);
            btnDelete = itemView.findViewById(R.id.btnAdminDeletePlace);
        }
    }
}
