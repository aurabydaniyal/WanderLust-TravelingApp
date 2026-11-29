package com.example.visionlensai;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AdminBookingAdapter extends RecyclerView.Adapter<AdminBookingAdapter.ViewHolder> {

    public interface OnAdminBookingActionListener {
        void onConfirmBooking(Booking booking);
        void onDeleteBooking(Booking booking);
    }

    private final List<Booking> bookings;
    private final OnAdminBookingActionListener listener;

    public AdminBookingAdapter(List<Booking> bookings, OnAdminBookingActionListener listener) {
        this.bookings = bookings;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Booking booking = bookings.get(position);
        Context context = holder.itemView.getContext();

        holder.tvTicket.setText("🎫 #" + booking.bookingNumber);
        holder.tvUser.setText("👤 " + booking.userName + " (" + booking.userEmail + ")");
        holder.tvHeading.setText("🏛️ " + booking.placeTitle);
        holder.tvCityArea.setText("📍 City / Area: " + booking.cityArea + "  •  📅 " + booking.travelDate);
        holder.tvSeats.setText("💺 " + booking.seats + " Seat(s) × " + PriceUtils.formatCurrency(booking.pricePerSeat));
        holder.tvTotal.setText("Total: " + PriceUtils.formatCurrency(booking.totalPrice));

        if (booking.notes != null && !booking.notes.trim().isEmpty()) {
            holder.tvNotes.setVisibility(View.VISIBLE);
            holder.tvNotes.setText("📝 Note: " + booking.notes);
        } else {
            holder.tvNotes.setVisibility(View.GONE);
        }

        if (DatabaseHelper.STATUS_CONFIRMED.equalsIgnoreCase(booking.status)) {
            holder.tvStatus.setText("CONFIRMED & PAID");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_confirmed);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.accent_green_light));
            holder.btnConfirm.setVisibility(View.GONE);
        } else if (DatabaseHelper.STATUS_CANCELLED.equalsIgnoreCase(booking.status)) {
            holder.tvStatus.setText("CANCELLED");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_danger);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.accent_red));
            holder.btnConfirm.setVisibility(View.GONE);
        } else {
            holder.tvStatus.setText("RESERVED • PAY AT SIGHT");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_reserved);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.accent_gold));
            holder.btnConfirm.setVisibility(View.VISIBLE);
        }

        holder.btnConfirm.setOnClickListener(v -> {
            if (listener != null) {
                listener.onConfirmBooking(booking);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteBooking(booking);
            }
        });

        holder.itemView.setAlpha(0f);
        holder.itemView.setTranslationY(20f);
        holder.itemView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(260)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    @Override
    public int getItemCount() {
        return bookings != null ? bookings.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTicket;
        TextView tvStatus;
        TextView tvUser;
        TextView tvHeading;
        TextView tvCityArea;
        TextView tvSeats;
        TextView tvTotal;
        TextView tvNotes;
        Button btnConfirm;
        Button btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTicket = itemView.findViewById(R.id.tvAdminBookingTicket);
            tvStatus = itemView.findViewById(R.id.tvAdminBookingStatus);
            tvUser = itemView.findViewById(R.id.tvAdminBookingUser);
            tvHeading = itemView.findViewById(R.id.tvAdminBookingHeading);
            tvCityArea = itemView.findViewById(R.id.tvAdminBookingCityArea);
            tvSeats = itemView.findViewById(R.id.tvAdminBookingSeats);
            tvTotal = itemView.findViewById(R.id.tvAdminBookingTotal);
            tvNotes = itemView.findViewById(R.id.tvAdminBookingNotes);
            btnConfirm = itemView.findViewById(R.id.btnAdminConfirmBooking);
            btnDelete = itemView.findViewById(R.id.btnAdminDeleteBooking);
        }
    }
}
