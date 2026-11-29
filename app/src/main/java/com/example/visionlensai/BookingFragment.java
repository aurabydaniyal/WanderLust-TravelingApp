package com.example.visionlensai;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.Calendar;
import java.util.Locale;

public class BookingFragment extends BottomSheetDialogFragment {

    private static final String ARG_EMAIL = "email";
    private static final String ARG_PLACE_ID = "place_id";
    private static final String ARG_PLACE = "place";
    private static final String ARG_COUNTRY = "country";
    private static final String ARG_PRICE = "price";
    private static final String ARG_IMG = "img";
    private static final String ARG_IMG_NAME = "img_name";
    private static final String ARG_IMG_URI = "img_uri";
    private static final String ARG_AVAILABLE_SEATS = "available_seats";

    private double pricePerSeat = 0.0;
    private int availableSeats = 50;
    private TextView tvTotalBalance;
    private TextView tvBalanceBreakdown;
    private EditText etGuests;

    public static BookingFragment newInstance(String email, int placeId, String placeName, String country,
                                              String priceStr, int imageResId, String imageResName,
                                              String imageUri, int availableSeats) {
        BookingFragment fragment = new BookingFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EMAIL, email);
        args.putInt(ARG_PLACE_ID, placeId);
        args.putString(ARG_PLACE, placeName);
        args.putString(ARG_COUNTRY, country);
        args.putString(ARG_PRICE, priceStr);
        args.putInt(ARG_IMG, imageResId);
        args.putString(ARG_IMG_NAME, imageResName);
        args.putString(ARG_IMG_URI, imageUri);
        args.putInt(ARG_AVAILABLE_SEATS, availableSeats);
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
        return inflater.inflate(R.layout.fragment_booking, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView ivImage = view.findViewById(R.id.ivBookingImage);
        TextView tvPlace = view.findViewById(R.id.tvBookingPlace);
        TextView tvPriceAvail = view.findViewById(R.id.tvBookingPriceAvail);
        EditText etName = view.findViewById(R.id.etBookingName);
        EditText etEmail = view.findViewById(R.id.etBookingEmail);
        EditText etCityArea = view.findViewById(R.id.etBookingCityArea);
        EditText etDate = view.findViewById(R.id.etBookingDate);
        etGuests = view.findViewById(R.id.etBookingGuests);
        EditText etNotes = view.findViewById(R.id.etBookingNotes);
        Button btnMinus = view.findViewById(R.id.btnSeatMinus);
        Button btnPlus = view.findViewById(R.id.btnSeatPlus);
        tvTotalBalance = view.findViewById(R.id.tvTotalBalance);
        tvBalanceBreakdown = view.findViewById(R.id.tvBalanceBreakdown);
        Button btnSubmit = view.findViewById(R.id.btnSubmitBooking);

        Bundle args = getArguments();
        final int placeId = args != null ? args.getInt(ARG_PLACE_ID, 0) : 0;
        final String placeTitle = args != null ? args.getString(ARG_PLACE, "Tour Package") : "Tour Package";
        final String country = args != null ? args.getString(ARG_COUNTRY, "") : "";
        final String priceStr = args != null ? args.getString(ARG_PRICE, "$0") : "$0";
        availableSeats = args != null ? args.getInt(ARG_AVAILABLE_SEATS, 50) : 50;
        pricePerSeat = PriceUtils.parsePrice(priceStr);

        if (args != null) {
            String email = args.getString(ARG_EMAIL, "");
            int img = args.getInt(ARG_IMG, R.drawable.app_logo);
            String imgName = args.getString(ARG_IMG_NAME, "");
            String imgUri = args.getString(ARG_IMG_URI, "");

            ImageUtils.loadTourImage(requireContext(), ivImage, imgUri, img, imgName);
            tvPlace.setText(placeTitle);
            tvPriceAvail.setText(PriceUtils.formatCurrency(pricePerSeat) + " / seat • " + availableSeats + " seats available");
            etCityArea.setText(country);

            try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
                String name = db.getUserName(email);
                etName.setText(name);
            }
            etEmail.setText(email);
        }

        // Default date to 7 days from today for smooth UX
        Calendar defaultCal = Calendar.getInstance();
        defaultCal.add(Calendar.DAY_OF_MONTH, 7);
        etDate.setText(String.format(Locale.US, "%04d-%02d-%02d",
                defaultCal.get(Calendar.YEAR),
                defaultCal.get(Calendar.MONTH) + 1,
                defaultCal.get(Calendar.DAY_OF_MONTH)));

        View.OnClickListener openDatePicker = v -> {
            Calendar cal = Calendar.getInstance();
            DatePickerDialog picker = new DatePickerDialog(
                    requireContext(),
                    R.style.DarkDatePickerTheme,
                    (dp, year, month, dayOfMonth) -> etDate.setText(
                            String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                    ),
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
            );
            picker.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            picker.show();
        };
        etDate.setOnClickListener(openDatePicker);
        view.findViewById(R.id.llDatePickerContainer).setOnClickListener(openDatePicker);

        updateTotalBalance(1);

        btnMinus.setOnClickListener(v -> {
            int current = parseSeatCount();
            if (current > 1) {
                etGuests.setText(String.valueOf(current - 1));
            }
        });

        btnPlus.setOnClickListener(v -> {
            int current = parseSeatCount();
            if (current < availableSeats) {
                etGuests.setText(String.valueOf(current + 1));
            } else {
                Toast.makeText(getContext(), "Maximum available seats (" + availableSeats + ") reached", Toast.LENGTH_SHORT).show();
            }
        });

        etGuests.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateTotalBalance(parseSeatCount());
            }
        });

        btnSubmit.setOnClickListener(v -> {
            String userName = etName.getText().toString().trim();
            String userEmail = etEmail.getText().toString().trim();
            String cityArea = etCityArea.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String notes = etNotes.getText().toString().trim();
            int seats = parseSeatCount();

            if (TextUtils.isEmpty(userName)) {
                etName.setError("Name is required");
                return;
            }
            if (TextUtils.isEmpty(userEmail)) {
                etEmail.setError("Email is required");
                return;
            }
            if (TextUtils.isEmpty(cityArea)) {
                etCityArea.setError("City / Area is required");
                return;
            }
            if (TextUtils.isEmpty(date)) {
                Toast.makeText(getContext(), "Please choose a travel date", Toast.LENGTH_SHORT).show();
                return;
            }
            if (seats < 1) {
                Toast.makeText(getContext(), "Please select at least 1 seat", Toast.LENGTH_SHORT).show();
                return;
            }

            Booking saved;
            try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
                if (placeId > 0) {
                    Product latestPlace = db.getPlaceById(placeId);
                    int maxSeats = latestPlace != null ? latestPlace.getTotalSeats() : availableSeats;
                    availableSeats = db.getAvailableSeatsForPlace(placeId, maxSeats);
                }
                if (seats > availableSeats) {
                    Toast.makeText(getContext(), "Only " + availableSeats + " seats available for this tour!", Toast.LENGTH_SHORT).show();
                    tvPriceAvail.setText(PriceUtils.formatCurrency(pricePerSeat) + " / seat • " + availableSeats + " seats available");
                    return;
                }

                double totalPrice = seats * pricePerSeat;
                Booking booking = new Booking();
                booking.userEmail = userEmail;
                booking.userName = userName;
                booking.placeId = placeId;
                booking.placeTitle = placeTitle;
                booking.cityArea = cityArea;
                booking.travelDate = date;
                booking.seats = seats;
                booking.pricePerSeat = pricePerSeat;
                booking.totalPrice = totalPrice;
                booking.status = DatabaseHelper.STATUS_RESERVED;
                booking.notes = notes;
                saved = db.createBooking(booking);
            }

            if (saved != null) {
                FirebaseSyncManager.syncBooking(saved);
                String toastMsg = "Seat Reserved! Booking #" + saved.bookingNumber +
                        "\n" + seats + " seat(s) • Total: " + PriceUtils.formatCurrency(saved.totalPrice) +
                        "\nPay at sight using this ticket # in your Profile.";
                Toast.makeText(requireContext(), toastMsg, Toast.LENGTH_LONG).show();

                if (getActivity() instanceof DashboardActivity) {
                    ((DashboardActivity) getActivity()).refreshPlaces();
                }
                dismiss();
            } else {
                Toast.makeText(getContext(), "Booking failed. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private int parseSeatCount() {
        try {
            String raw = etGuests.getText().toString().trim();
            if (raw.isEmpty()) {
                return 0;
            }
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private void updateTotalBalance(int seats) {
        int safeSeats = Math.max(0, seats);
        double total = safeSeats * pricePerSeat;
        tvTotalBalance.setText(PriceUtils.formatCurrency(total));
        tvTotalBalance.animate().scaleX(1.06f).scaleY(1.06f).setDuration(90)
                .withEndAction(() -> tvTotalBalance.animate().scaleX(1f).scaleY(1f).setDuration(90).start())
                .start();
        tvBalanceBreakdown.setText(safeSeats + " seat(s) × " + PriceUtils.formatCurrency(pricePerSeat) +
                " • Pay at sight with Ticket #");
    }
}
