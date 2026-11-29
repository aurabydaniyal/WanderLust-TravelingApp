package com.example.visionlensai;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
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
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class AdminPlaceFormDialogFragment extends BottomSheetDialogFragment {

    public interface OnPlaceSavedListener {
        void onPlaceSaved();
    }

    private static final String ARG_PLACE_ID = "place_id";

    private OnPlaceSavedListener listener;
    private ImageView ivPreview;
    private TextView tvImageStatus;
    private String selectedImageUri = "";
    private String existingResName = "app_logo";
    private int existingResId = R.drawable.app_logo;
    private int editingPlaceId = 0;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri pickedUri = result.getData().getData();
                    if (pickedUri != null) {
                        try {
                            requireContext().getContentResolver().takePersistableUriPermission(
                                    pickedUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        } catch (SecurityException ignored) {
                        }
                        selectedImageUri = ImageUtils.savePickedImageToInternalStorage(requireContext(), pickedUri, "place");
                        ImageUtils.loadTourImage(requireContext(), ivPreview, selectedImageUri, existingResId, existingResName);
                        if (tvImageStatus != null) {
                            tvImageStatus.setText("Custom photo selected & ready!");
                        }
                    }
                }
            }
    );

    public static AdminPlaceFormDialogFragment newInstance(int placeId) {
        AdminPlaceFormDialogFragment fragment = new AdminPlaceFormDialogFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_PLACE_ID, placeId);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnPlaceSavedListener(OnPlaceSavedListener listener) {
        this.listener = listener;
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
        return inflater.inflate(R.layout.dialog_admin_place_form, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvFormTitle = view.findViewById(R.id.tvPlaceFormTitle);
        LinearLayout btnUploadImage = view.findViewById(R.id.btnUploadPlaceImage);
        ivPreview = view.findViewById(R.id.ivFormPlacePreview);
        tvImageStatus = view.findViewById(R.id.tvFormImageStatus);

        EditText etTitle = view.findViewById(R.id.etFormPlaceTitle);
        EditText etCountry = view.findViewById(R.id.etFormPlaceCountry);
        RadioGroup rgContinent = view.findViewById(R.id.rgFormContinent);
        EditText etDuration = view.findViewById(R.id.etFormPlaceDuration);
        EditText etPrice = view.findViewById(R.id.etFormPlacePrice);
        EditText etSeats = view.findViewById(R.id.etFormPlaceSeats);
        EditText etMapUrl = view.findViewById(R.id.etFormPlaceMapUrl);
        EditText etDesc = view.findViewById(R.id.etFormPlaceDesc);

        Button btnSave = view.findViewById(R.id.btnFormPlaceSave);
        Button btnCancel = view.findViewById(R.id.btnFormPlaceCancel);

        editingPlaceId = getArguments() != null ? getArguments().getInt(ARG_PLACE_ID, 0) : 0;

        if (editingPlaceId > 0) {
            tvFormTitle.setText("Edit Tour Place Card");
            try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
                Product existing = db.getPlaceById(editingPlaceId);
                if (existing != null) {
                    etTitle.setText(existing.getTitle());
                    etCountry.setText(existing.getCountry());
                    etDuration.setText(existing.getDuration());
                    double parsedPrice = PriceUtils.parsePrice(existing.getPrice());
                    if (Math.abs(parsedPrice - Math.round(parsedPrice)) < 0.01) {
                        etPrice.setText(String.valueOf(Math.round(parsedPrice)));
                    } else {
                        etPrice.setText(String.valueOf(parsedPrice));
                    }
                    etSeats.setText(String.valueOf(existing.getTotalSeats()));
                    etMapUrl.setText(existing.getMapUrl());
                    etDesc.setText(existing.getDescription());

                    selectedImageUri = existing.getImageUri();
                    existingResName = existing.getImageResName();
                    existingResId = existing.getImageResId();
                    ImageUtils.loadTourImage(requireContext(), ivPreview, selectedImageUri, existingResId, existingResName);

                    if ("Asia".equalsIgnoreCase(existing.getContinent())) {
                        rgContinent.check(R.id.rbContAsia);
                    } else if ("North America".equalsIgnoreCase(existing.getContinent())) {
                        rgContinent.check(R.id.rbContNAmerica);
                    } else if ("Europe".equalsIgnoreCase(existing.getContinent())) {
                        rgContinent.check(R.id.rbContEurope);
                    } else {
                        rgContinent.check(R.id.rbContOther);
                    }
                }
            }
        } else {
            tvFormTitle.setText("Add New Tour Place");
        }

        btnUploadImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            imagePickerLauncher.launch(Intent.createChooser(intent, "Select Tour Picture"));
        });

        btnCancel.setOnClickListener(v -> dismiss());

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String country = etCountry.getText().toString().trim();
            String duration = etDuration.getText().toString().trim();
            String priceRaw = etPrice.getText().toString().trim();
            String seatsRaw = etSeats.getText().toString().trim();
            String mapUrl = etMapUrl.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();

            if (TextUtils.isEmpty(title)) {
                etTitle.setError("Place heading is required");
                return;
            }
            if (TextUtils.isEmpty(country)) {
                etCountry.setError("City / Country is required");
                return;
            }
            if (TextUtils.isEmpty(duration)) {
                duration = "5 Days / 4 Nights";
            }
            if (TextUtils.isEmpty(priceRaw)) {
                etPrice.setError("Price is required");
                return;
            }
            int totalSeats = 50;
            try {
                if (!seatsRaw.isEmpty()) {
                    totalSeats = Math.max(1, Integer.parseInt(seatsRaw));
                }
            } catch (NumberFormatException ignored) {
            }

            if (TextUtils.isEmpty(mapUrl)) {
                mapUrl = "https://maps.google.com/?q=" + Uri.encode(title + " " + country);
            }
            if (TextUtils.isEmpty(desc)) {
                desc = "Explore " + title + " in " + country + " with full luxury package & guided sightseeing.";
            }

            String continent = "Europe";
            int checkedId = rgContinent.getCheckedRadioButtonId();
            if (checkedId == R.id.rbContAsia) {
                continent = "Asia";
            } else if (checkedId == R.id.rbContNAmerica) {
                continent = "North America";
            } else if (checkedId == R.id.rbContOther) {
                continent = "Other";
            }

            String formattedPrice = PriceUtils.normalizePriceDisplay(priceRaw);
            Product place = new Product(
                    editingPlaceId,
                    title,
                    country,
                    continent,
                    duration,
                    formattedPrice,
                    desc,
                    existingResId,
                    existingResName,
                    selectedImageUri,
                    mapUrl,
                    totalSeats
            );

            try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
                if (editingPlaceId > 0) {
                    db.updatePlace(place);
                    FirebaseSyncManager.syncPlace(place);
                    Toast.makeText(getContext(), "Place updated & synced to Firebase!", Toast.LENGTH_SHORT).show();
                } else {
                    long newId = db.addPlace(place);
                    if (newId > 0) {
                        place.setId((int) newId);
                        FirebaseSyncManager.syncPlace(place);
                    }
                    Toast.makeText(getContext(), "New place added & synced to Firebase!", Toast.LENGTH_SHORT).show();
                }
            }

            if (listener != null) {
                listener.onPlaceSaved();
            }
            dismiss();
        });
    }
}
