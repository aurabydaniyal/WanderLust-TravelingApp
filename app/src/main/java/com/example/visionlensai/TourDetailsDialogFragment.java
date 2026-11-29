package com.example.visionlensai;

import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class TourDetailsDialogFragment extends BottomSheetDialogFragment {

    private static final String ARG_EMAIL = "email";
    private static final String ARG_PLACE_ID = "place_id";
    private static final String ARG_TITLE = "title";
    private static final String ARG_COUNTRY = "country";
    private static final String ARG_CONTINENT = "continent";
    private static final String ARG_DURATION = "duration";
    private static final String ARG_PRICE = "price";
    private static final String ARG_DESC = "desc";
    private static final String ARG_IMG = "img";
    private static final String ARG_IMG_NAME = "img_name";
    private static final String ARG_IMG_URI = "img_uri";
    private static final String ARG_MAP = "map";
    private static final String ARG_TOTAL_SEATS = "total_seats";

    public static TourDetailsDialogFragment newInstance(
            String email, int placeId, String title, String country, String continent,
            String duration, String price, String description,
            int imageResId, String imageResName, String imageUri, String mapUrl, int totalSeats) {

        TourDetailsDialogFragment fragment = new TourDetailsDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EMAIL, email);
        args.putInt(ARG_PLACE_ID, placeId);
        args.putString(ARG_TITLE, title);
        args.putString(ARG_COUNTRY, country);
        args.putString(ARG_CONTINENT, continent);
        args.putString(ARG_DURATION, duration);
        args.putString(ARG_PRICE, price);
        args.putString(ARG_DESC, description);
        args.putInt(ARG_IMG, imageResId);
        args.putString(ARG_IMG_NAME, imageResName);
        args.putString(ARG_IMG_URI, imageUri);
        args.putString(ARG_MAP, mapUrl);
        args.putInt(ARG_TOTAL_SEATS, totalSeats);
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
        return inflater.inflate(R.layout.fragment_tour_details_dialog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView ivImage = view.findViewById(R.id.ivDialogImage);
        TextView tvSeatsBadge = view.findViewById(R.id.tvDialogSeatsBadge);
        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);
        TextView tvCountryContinent = view.findViewById(R.id.tvDialogCountryContinent);
        TextView tvDuration = view.findViewById(R.id.tvDialogDuration);
        TextView tvPrice = view.findViewById(R.id.tvDialogPrice);
        TextView tvDesc = view.findViewById(R.id.tvDialogDescription);
        Button btnBookNow = view.findViewById(R.id.btnDialogBookNow);
        Button btnViewMap = view.findViewById(R.id.btnDialogViewMap);

        Bundle args = getArguments();
        if (args != null) {
            String email = args.getString(ARG_EMAIL, "");
            int placeId = args.getInt(ARG_PLACE_ID, 0);
            String title = args.getString(ARG_TITLE, "");
            String country = args.getString(ARG_COUNTRY, "");
            String continent = args.getString(ARG_CONTINENT, "");
            String duration = args.getString(ARG_DURATION, "");
            String price = args.getString(ARG_PRICE, "");
            String desc = args.getString(ARG_DESC, "");
            int img = args.getInt(ARG_IMG, R.drawable.app_logo);
            String imgName = args.getString(ARG_IMG_NAME, "");
            String imgUri = args.getString(ARG_IMG_URI, "");
            String mapUrl = args.getString(ARG_MAP, "https://maps.google.com");
            int totalSeats = args.getInt(ARG_TOTAL_SEATS, 50);

            int availableSeats = totalSeats;
            if (placeId > 0) {
                try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
                    availableSeats = db.getAvailableSeatsForPlace(placeId, totalSeats);
                }
            }

            tvTitle.setText(title);
            tvCountryContinent.setText("📍 " + country + "  •  " + continent + " Continent");
            tvDuration.setText("⏳ " + duration);
            tvPrice.setText("💰 " + price + " / seat");
            tvDesc.setText(desc);

            ImageUtils.loadTourImage(requireContext(), ivImage, imgUri, img, imgName);

            if (availableSeats > 0) {
                tvSeatsBadge.setText(availableSeats + " / " + totalSeats + " Seats Available");
                tvSeatsBadge.setBackgroundResource(R.drawable.bg_badge_confirmed);
            } else {
                tvSeatsBadge.setText("Fully Booked");
                tvSeatsBadge.setBackgroundResource(R.drawable.bg_badge_danger);
            }

            final int finalAvailableSeats = availableSeats;
            btnBookNow.setOnClickListener(v -> {
                if (finalAvailableSeats <= 0) {
                    Toast.makeText(getContext(), "Sorry, all seats for this tour are currently reserved.", Toast.LENGTH_SHORT).show();
                    return;
                }
                dismiss();
                if (getActivity() != null) {
                    BookingFragment bookingFragment = BookingFragment.newInstance(
                            email, placeId, title, country, price, img, imgName, imgUri, finalAvailableSeats
                    );
                    bookingFragment.show(getActivity().getSupportFragmentManager(), "BookingDialog");
                }
            });

            btnViewMap.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(mapUrl));
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(getContext(), "Unable to open map link", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
