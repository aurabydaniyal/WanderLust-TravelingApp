package com.example.visionlensai;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminBookingsFragment extends Fragment {

    private TextView tvStatsCount;
    private TextView tvStatsSeats;
    private TextView tvStatsRevenue;
    private TextView tvEmpty;
    private EditText etSearch;

    private final List<Booking> allBookings = new ArrayList<>();
    private final List<Booking> filteredBookings = new ArrayList<>();
    private AdminBookingAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_bookings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvStatsCount = view.findViewById(R.id.tvStatsBookingsCount);
        tvStatsSeats = view.findViewById(R.id.tvStatsTotalSeats);
        tvStatsRevenue = view.findViewById(R.id.tvStatsTotalRevenue);
        tvEmpty = view.findViewById(R.id.tvBookingsEmpty);
        etSearch = view.findViewById(R.id.etSearchBookings);
        RecyclerView rvBookings = view.findViewById(R.id.rvAdminBookings);

        rvBookings.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new AdminBookingAdapter(filteredBookings, new AdminBookingAdapter.OnAdminBookingActionListener() {
            @Override
            public void onConfirmBooking(Booking booking) {
                try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
                    db.updateBookingStatus(booking.id, DatabaseHelper.STATUS_CONFIRMED);
                }
                FirebaseSyncManager.updateBookingStatus(booking.bookingNumber, DatabaseHelper.STATUS_CONFIRMED);
                Toast.makeText(getContext(), "Ticket #" + booking.bookingNumber + " marked Confirmed & Paid!", Toast.LENGTH_SHORT).show();
                loadBookings();
            }

            @Override
            public void onDeleteBooking(Booking booking) {
                new AlertDialog.Builder(requireContext(), R.style.DarkAlertDialogTheme)
                        .setTitle("Delete Booking #" + booking.bookingNumber)
                        .setMessage("Remove booking for " + booking.userName + " (" + booking.placeTitle + ")?")
                        .setPositiveButton("Delete", (d, w) -> {
                            try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
                                db.deleteBooking(booking.id);
                            }
                            FirebaseSyncManager.deleteBooking(booking.bookingNumber);
                            Toast.makeText(getContext(), "Booking deleted", Toast.LENGTH_SHORT).show();
                            loadBookings();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
        rvBookings.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                applyFilter(s.toString());
            }
        });

        loadBookings();
        FirebaseSyncManager.pullBookingsFromFirebase(requireContext(), changed -> {
            if (changed && isAdded()) {
                loadBookings();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadBookings();
    }

    public void loadBookings() {
        allBookings.clear();
        int totalSeats;
        double totalRevenue;
        try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
            allBookings.addAll(db.getAllBookings());
            totalSeats = db.getTotalBookedSeats();
            totalRevenue = db.getTotalRevenue();
        }
        tvStatsCount.setText(String.valueOf(allBookings.size()));
        tvStatsSeats.setText(String.valueOf(totalSeats));
        tvStatsRevenue.setText(PriceUtils.formatCurrency(totalRevenue));

        String query = etSearch != null ? etSearch.getText().toString() : "";
        applyFilter(query);
    }

    private void applyFilter(String rawQuery) {
        String q = rawQuery.trim().toLowerCase(Locale.US);
        filteredBookings.clear();
        if (q.isEmpty()) {
            filteredBookings.addAll(allBookings);
        } else {
            for (Booking b : allBookings) {
                if ((b.bookingNumber != null && b.bookingNumber.toLowerCase(Locale.US).contains(q))
                        || (b.userName != null && b.userName.toLowerCase(Locale.US).contains(q))
                        || (b.userEmail != null && b.userEmail.toLowerCase(Locale.US).contains(q))
                        || (b.placeTitle != null && b.placeTitle.toLowerCase(Locale.US).contains(q))
                        || (b.cityArea != null && b.cityArea.toLowerCase(Locale.US).contains(q))) {
                    filteredBookings.add(b);
                }
            }
        }
        tvEmpty.setVisibility(filteredBookings.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.notifyDataSetChanged();
    }
}
