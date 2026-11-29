package com.example.visionlensai;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.List;
import java.util.Objects;

public class UserProfileFragment extends BottomSheetDialogFragment {

    private static final String ARG_EMAIL = "email";

    private LinearLayout llTicketsContainer;
    private TextView tvTicketsSummary;
    private TextView tvNoTicketsEmpty;
    private String userEmail = "";

    public static UserProfileFragment newInstance(String email) {
        UserProfileFragment fragment = new UserProfileFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EMAIL, email);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public int getTheme() {
        return R.style.GlassyBottomSheetDialogTheme;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog instanceof BottomSheetDialog) {
            FrameLayout bottomSheet = ((BottomSheetDialog) dialog).findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                bottomSheet.setBackgroundColor(android.graphics.Color.TRANSPARENT);
                BottomSheetBehavior<FrameLayout> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_user_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView ivProfileImage = view.findViewById(R.id.ivUserProfileImage);
        TextView tvName = view.findViewById(R.id.tvProfileName);
        TextView tvEmail = view.findViewById(R.id.tvProfileEmail);
        TextView tvCountry = view.findViewById(R.id.tvProfileCountry);
        TextView tvAccountType = view.findViewById(R.id.tvProfileAccountType);
        TextView tvPreferences = view.findViewById(R.id.tvProfilePreferences);

        llTicketsContainer = view.findViewById(R.id.llUserTicketsContainer);
        tvTicketsSummary = view.findViewById(R.id.tvProfileTicketsSummary);
        tvNoTicketsEmpty = view.findViewById(R.id.tvNoTicketsEmpty);

        EditText etOldPwd = view.findViewById(R.id.etOldPassword);
        EditText etNewPwd = view.findViewById(R.id.etNewPassword);
        EditText etConfirmPwd = view.findViewById(R.id.etConfirmPassword);

        Button btnChangePwd = view.findViewById(R.id.btnChangePassword);
        Button btnDeleteProfile = view.findViewById(R.id.btnDeleteProfile);

        if (getArguments() != null) {
            userEmail = getArguments().getString(ARG_EMAIL, "");
        }

        try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
            User user = db.getUser(userEmail);
            if (user != null && user.name != null) {
                tvName.setText(getString(R.string.profile_name_format, user.name));
                tvEmail.setText(getString(R.string.profile_email_format, user.email));
                tvCountry.setText(getString(R.string.profile_country_format, Objects.requireNonNullElse(user.country, "N/A")));
                tvAccountType.setText(getString(R.string.profile_account_format, Objects.requireNonNullElse(user.accountType, "N/A")));

                String prefs = "✓ Newsletter: " + (user.newsletter ? "Yes" : "No") + "\n" +
                        "✓ Keep Logged In: " + (user.keepLoggedIn ? "Yes" : "No");
                tvPreferences.setText(prefs);

                ImageUtils.loadProfileImage(requireContext(), ivProfileImage, user.profileImageUri);
            } else {
                tvName.setText(getString(R.string.app_name));
                tvEmail.setText(userEmail);
            }
        }

        loadUserTickets();
        FirebaseSyncManager.pullBookingsFromFirebase(requireContext(), changed -> {
            if (changed && isAdded()) {
                loadUserTickets();
            }
        });

        btnChangePwd.setOnClickListener(v -> {
            String oldPwd = etOldPwd.getText().toString().trim();
            String newPwd = etNewPwd.getText().toString().trim();
            String confirmPwd = etConfirmPwd.getText().toString().trim();

            if (TextUtils.isEmpty(oldPwd) || TextUtils.isEmpty(newPwd) || TextUtils.isEmpty(confirmPwd)) {
                Toast.makeText(getContext(), "Please fill all password fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!Objects.equals(newPwd, confirmPwd)) {
                etConfirmPwd.setError("Passwords do not match");
                return;
            }

            try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
                boolean isUpdated = db.updatePassword(userEmail, oldPwd, newPwd);
                if (isUpdated) {
                    User updatedUser = db.getUser(userEmail);
                    FirebaseSyncManager.syncUser(updatedUser);
                    Toast.makeText(getContext(), "Password updated successfully!", Toast.LENGTH_SHORT).show();
                    dismiss();
                } else {
                    Toast.makeText(getContext(), "Incorrect old password", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnDeleteProfile.setOnClickListener(v -> new AlertDialog.Builder(requireContext(), R.style.DarkAlertDialogTheme)
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to permanently delete your account?")
                .setPositiveButton("Delete", (d, w) -> {
                    try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
                        boolean isDeleted = db.deleteUser(userEmail);
                        if (isDeleted) {
                            FirebaseSyncManager.deleteUser(userEmail);
                            Toast.makeText(getContext(), "Account deleted successfully.", Toast.LENGTH_LONG).show();
                            dismiss();
                            if (getActivity() != null) {
                                Intent intent = new Intent(getActivity(), MainActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                getActivity().finish();
                            }
                        } else {
                            Toast.makeText(getContext(), "Failed to delete account.", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show());
    }

    private void loadUserTickets() {
        llTicketsContainer.removeAllViews();
        List<Booking> bookings;
        try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
            bookings = db.getBookingsByUser(userEmail);
        }

        if (bookings.isEmpty()) {
            tvNoTicketsEmpty.setVisibility(View.VISIBLE);
            tvTicketsSummary.setText("0 Bookings");
            return;
        }

        tvNoTicketsEmpty.setVisibility(View.GONE);
        int activeCount = 0;
        double activeTotal = 0.0;
        for (Booking b : bookings) {
            if (!DatabaseHelper.STATUS_CANCELLED.equalsIgnoreCase(b.status)) {
                activeCount++;
                activeTotal += b.totalPrice;
            }
        }
        tvTicketsSummary.setText(activeCount + " Active • " + PriceUtils.formatCurrency(activeTotal));

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (Booking booking : bookings) {
            View card = inflater.inflate(R.layout.item_user_ticket, llTicketsContainer, false);
            TextView tvNum = card.findViewById(R.id.tvTicketNumber);
            TextView tvStatus = card.findViewById(R.id.tvTicketStatus);
            TextView tvPlace = card.findViewById(R.id.tvTicketPlace);
            TextView tvDetails = card.findViewById(R.id.tvTicketDetails);
            TextView tvInstr = card.findViewById(R.id.tvTicketInstruction);
            Button btnCancel = card.findViewById(R.id.btnCancelTicket);

            tvNum.setText("🎫 Ticket #" + booking.bookingNumber);
            tvPlace.setText(booking.placeTitle + " • " + booking.cityArea);
            tvDetails.setText("📅 " + booking.travelDate + "  •  💺 " + booking.seats +
                    " Seat(s)  •  Total: " + PriceUtils.formatCurrency(booking.totalPrice));

            if (DatabaseHelper.STATUS_CONFIRMED.equalsIgnoreCase(booking.status)) {
                tvStatus.setText("CONFIRMED & PAID");
                tvStatus.setBackgroundResource(R.drawable.bg_badge_confirmed);
                tvStatus.setTextColor(getResources().getColor(R.color.accent_green_light, requireContext().getTheme()));
                tvInstr.setText("Booking confirmed! Present ticket #" + booking.bookingNumber + " at check-in to board.");
                btnCancel.setVisibility(View.GONE);
            } else if (DatabaseHelper.STATUS_CANCELLED.equalsIgnoreCase(booking.status)) {
                tvStatus.setText("CANCELLED");
                tvStatus.setBackgroundResource(R.drawable.bg_badge_danger);
                tvStatus.setTextColor(getResources().getColor(R.color.accent_red, requireContext().getTheme()));
                tvInstr.setText("This reservation has been cancelled.");
                btnCancel.setVisibility(View.GONE);
            } else {
                tvStatus.setText("SEAT RESERVED • WAIT");
                tvStatus.setBackgroundResource(R.drawable.bg_badge_reserved);
                tvStatus.setTextColor(getResources().getColor(R.color.accent_gold, requireContext().getTheme()));
                tvInstr.setText("Use ticket #" + booking.bookingNumber +
                        " to pay at sight (" + PriceUtils.formatCurrency(booking.totalPrice) +
                        ") and take your physical ticket. Your " + booking.seats +
                        " seat(s) are reserved — please wait for booking confirmation.");
                btnCancel.setVisibility(View.VISIBLE);
                btnCancel.setOnClickListener(v -> new AlertDialog.Builder(requireContext(), R.style.DarkAlertDialogTheme)
                        .setTitle("Cancel Reservation #" + booking.bookingNumber)
                        .setMessage("Release your " + booking.seats + " reserved seat(s) for " + booking.placeTitle + "?")
                        .setPositiveButton("Yes, Cancel", (d, w) -> {
                            try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
                                db.updateBookingStatus(booking.id, DatabaseHelper.STATUS_CANCELLED);
                            }
                            FirebaseSyncManager.updateBookingStatus(booking.bookingNumber, DatabaseHelper.STATUS_CANCELLED);
                            Toast.makeText(getContext(), "Reservation #" + booking.bookingNumber + " cancelled.", Toast.LENGTH_SHORT).show();
                            loadUserTickets();
                            if (getActivity() instanceof DashboardActivity) {
                                ((DashboardActivity) getActivity()).refreshPlaces();
                            }
                        })
                        .setNegativeButton("Keep", null)
                        .show());
            }

            llTicketsContainer.addView(card);
        }
    }
}
