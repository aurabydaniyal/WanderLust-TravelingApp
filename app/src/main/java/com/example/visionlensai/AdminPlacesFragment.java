package com.example.visionlensai;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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

public class AdminPlacesFragment extends Fragment {

    private TextView tvCount;
    private TextView tvEmpty;
    private EditText etSearch;

    private final List<Product> allPlaces = new ArrayList<>();
    private final List<Product> filteredPlaces = new ArrayList<>();
    private AdminPlaceAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_places, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rvPlaces = view.findViewById(R.id.rvAdminPlaces);
        tvCount = view.findViewById(R.id.tvAdminPlacesCount);
        tvEmpty = view.findViewById(R.id.tvPlacesEmpty);
        etSearch = view.findViewById(R.id.etSearchPlaces);
        Button btnAddPlace = view.findViewById(R.id.btnAddPlace);

        rvPlaces.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new AdminPlaceAdapter(filteredPlaces, new AdminPlaceAdapter.OnAdminPlaceActionListener() {
            @Override
            public void onEditPlace(Product place) {
                AdminPlaceFormDialogFragment dialog = AdminPlaceFormDialogFragment.newInstance(place.getId());
                dialog.setOnPlaceSavedListener(AdminPlacesFragment.this::loadPlaces);
                dialog.show(getChildFragmentManager(), "EditPlaceForm");
            }

            @Override
            public void onDeletePlace(Product place) {
                new AlertDialog.Builder(requireContext(), R.style.DarkAlertDialogTheme)
                        .setTitle("Delete Tour Place")
                        .setMessage("Are you sure you want to delete \"" + place.getTitle() + "\"? It will be removed from all user dashboards.")
                        .setPositiveButton("Delete", (d, w) -> {
                            try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
                                db.deletePlace(place.getId());
                            }
                            FirebaseSyncManager.deletePlace(place.getId());
                            Toast.makeText(getContext(), "Place deleted", Toast.LENGTH_SHORT).show();
                            loadPlaces();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
        rvPlaces.setAdapter(adapter);

        btnAddPlace.setOnClickListener(v -> {
            AdminPlaceFormDialogFragment dialog = AdminPlaceFormDialogFragment.newInstance(0);
            dialog.setOnPlaceSavedListener(this::loadPlaces);
            dialog.show(getChildFragmentManager(), "AddPlaceForm");
        });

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

        loadPlaces();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadPlaces();
    }

    public void loadPlaces() {
        allPlaces.clear();
        try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
            allPlaces.addAll(db.getAllPlaces());
            adapter.setReservedSeatsMap(db.getAllReservedSeatsMap());
        }
        String query = etSearch != null ? etSearch.getText().toString() : "";
        applyFilter(query);
    }

    private void applyFilter(String rawQuery) {
        String q = rawQuery.trim().toLowerCase(Locale.US);
        filteredPlaces.clear();
        if (q.isEmpty()) {
            filteredPlaces.addAll(allPlaces);
        } else {
            for (Product p : allPlaces) {
                if (p.getTitle().toLowerCase(Locale.US).contains(q)
                        || p.getCountry().toLowerCase(Locale.US).contains(q)
                        || p.getContinent().toLowerCase(Locale.US).contains(q)) {
                    filteredPlaces.add(p);
                }
            }
        }
        tvCount.setText(allPlaces.size() + " Places Active (Showing " + filteredPlaces.size() + ")");
        tvEmpty.setVisibility(filteredPlaces.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.notifyDataSetChanged();
    }
}
