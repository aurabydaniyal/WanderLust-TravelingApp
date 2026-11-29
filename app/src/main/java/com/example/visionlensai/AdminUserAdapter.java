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
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.ViewHolder> {

    public interface OnAdminUserActionListener {
        void onEditUser(User user);
        void onDeleteUser(User user);
    }

    private final List<User> users;
    private final OnAdminUserActionListener listener;
    private Map<String, Integer> bookingCountsMap = new HashMap<>();

    public AdminUserAdapter(List<User> users, OnAdminUserActionListener listener) {
        this.users = users;
        this.listener = listener;
    }

    public void setBookingCountsMap(Map<String, Integer> map) {
        this.bookingCountsMap = map != null ? map : new HashMap<>();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = users.get(position);
        Context context = holder.itemView.getContext();

        holder.tvName.setText(Objects.requireNonNullElse(user.name, "Student"));
        holder.tvEmail.setText(Objects.requireNonNullElse(user.email, ""));

        int bookingCount = 0;
        if (user.email != null) {
            Integer countObj = bookingCountsMap.get(user.email.toLowerCase(Locale.US));
            if (countObj != null) {
                bookingCount = countObj;
            }
        }

        String country = Objects.requireNonNullElse(user.country, "N/A");
        String type = Objects.requireNonNullElse(user.accountType, "Leisure Tour");
        holder.tvMeta.setText("🌍 " + country + " • 💼 " + type + " • 🎫 " + bookingCount + " Booking(s)");

        ImageUtils.loadProfileImage(context, holder.ivAvatar, user.profileImageUri);

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditUser(user);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteUser(user);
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
        return users != null ? users.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAvatar;
        TextView tvName;
        TextView tvEmail;
        TextView tvMeta;
        Button btnEdit;
        Button btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAvatar = itemView.findViewById(R.id.ivAdminUserAvatar);
            tvName = itemView.findViewById(R.id.tvAdminUserName);
            tvEmail = itemView.findViewById(R.id.tvAdminUserEmail);
            tvMeta = itemView.findViewById(R.id.tvAdminUserMeta);
            btnEdit = itemView.findViewById(R.id.btnAdminEditUser);
            btnDelete = itemView.findViewById(R.id.btnAdminDeleteUser);
        }
    }
}
