package com.example.visionlensai;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CountryAdapter extends RecyclerView.Adapter<CountryAdapter.CountryViewHolder> {

    public interface OnCountrySelectedListener {
        void onCountrySelected(String countryName);
    }

    private final List<String> countryList;
    private final OnCountrySelectedListener listener;
    private int selectedPosition = -1;

    public CountryAdapter(List<String> countryList, OnCountrySelectedListener listener) {
        this.countryList = countryList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CountryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_country, parent, false);
        return new CountryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CountryViewHolder holder, int position) {
        String country = countryList.get(position);
        holder.tvCountryName.setText(country);

        holder.ivCheck.setVisibility(position == selectedPosition ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            int previousPosition = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(previousPosition);
            notifyItemChanged(selectedPosition);

            if (listener != null) {
                listener.onCountrySelected(country);
            }
        });
    }

    @Override
    public int getItemCount() {
        return countryList != null ? countryList.size() : 0;
    }

    public static class CountryViewHolder extends RecyclerView.ViewHolder {
        TextView tvCountryName;
        ImageView ivCheck;

        public CountryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCountryName = itemView.findViewById(R.id.tvCountryName);
            ivCheck = itemView.findViewById(R.id.ivCheck);
        }
    }
}