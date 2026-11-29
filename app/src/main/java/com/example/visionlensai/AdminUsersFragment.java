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

public class AdminUsersFragment extends Fragment {

    private TextView tvCount;
    private TextView tvEmpty;
    private EditText etSearch;

    private final List<User> allUsers = new ArrayList<>();
    private final List<User> filteredUsers = new ArrayList<>();
    private AdminUserAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_users, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rvUsers = view.findViewById(R.id.rvAdminUsers);
        tvCount = view.findViewById(R.id.tvAdminUsersCount);
        tvEmpty = view.findViewById(R.id.tvUsersEmpty);
        etSearch = view.findViewById(R.id.etSearchUsers);
        Button btnAddUser = view.findViewById(R.id.btnAddUser);

        rvUsers.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new AdminUserAdapter(filteredUsers, new AdminUserAdapter.OnAdminUserActionListener() {
            @Override
            public void onEditUser(User user) {
                AdminUserFormDialogFragment dialog = AdminUserFormDialogFragment.newInstance(user.email);
                dialog.setOnUserSavedListener(AdminUsersFragment.this::loadUsers);
                dialog.show(getChildFragmentManager(), "EditUserForm");
            }

            @Override
            public void onDeleteUser(User user) {
                new AlertDialog.Builder(requireContext(), R.style.DarkAlertDialogTheme)
                        .setTitle("Delete Student / User")
                        .setMessage("Delete user \"" + user.name + "\" (" + user.email + ")?")
                        .setPositiveButton("Delete", (d, w) -> {
                            try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
                                db.deleteUserById(user.id);
                            }
                            FirebaseSyncManager.deleteUser(user.email);
                            Toast.makeText(getContext(), "User deleted", Toast.LENGTH_SHORT).show();
                            loadUsers();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
        rvUsers.setAdapter(adapter);

        btnAddUser.setOnClickListener(v -> {
            AdminUserFormDialogFragment dialog = AdminUserFormDialogFragment.newInstance(null);
            dialog.setOnUserSavedListener(this::loadUsers);
            dialog.show(getChildFragmentManager(), "AddUserForm");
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

        loadUsers();
        FirebaseSyncManager.pullUsersFromFirebase(requireContext(), changed -> {
            if (changed && isAdded()) {
                loadUsers();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUsers();
    }

    public void loadUsers() {
        allUsers.clear();
        try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
            allUsers.addAll(db.getAllUsers());
            adapter.setBookingCountsMap(db.getAllUserBookingCountsMap());
        }
        String query = etSearch != null ? etSearch.getText().toString() : "";
        applyFilter(query);
    }

    private void applyFilter(String rawQuery) {
        String q = rawQuery.trim().toLowerCase(Locale.US);
        filteredUsers.clear();
        if (q.isEmpty()) {
            filteredUsers.addAll(allUsers);
        } else {
            for (User u : allUsers) {
                String name = u.name != null ? u.name.toLowerCase(Locale.US) : "";
                String email = u.email != null ? u.email.toLowerCase(Locale.US) : "";
                String country = u.country != null ? u.country.toLowerCase(Locale.US) : "";
                if (name.contains(q) || email.contains(q) || country.contains(q)) {
                    filteredUsers.add(u);
                }
            }
        }
        tvCount.setText(allUsers.size() + " Registered Users (Showing " + filteredUsers.size() + ")");
        tvEmpty.setVisibility(filteredUsers.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.notifyDataSetChanged();
    }
}
