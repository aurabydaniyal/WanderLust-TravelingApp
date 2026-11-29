package com.example.visionlensai;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class AdminUserFormDialogFragment extends BottomSheetDialogFragment {

    public interface OnUserSavedListener {
        void onUserSaved();
    }

    private static final String ARG_EMAIL = "email";

    private OnUserSavedListener listener;
    private User editingUser = null;

    public static AdminUserFormDialogFragment newInstance(@Nullable String email) {
        AdminUserFormDialogFragment fragment = new AdminUserFormDialogFragment();
        Bundle args = new Bundle();
        if (email != null) {
            args.putString(ARG_EMAIL, email);
        }
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnUserSavedListener(OnUserSavedListener listener) {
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
        return inflater.inflate(R.layout.dialog_admin_user_form, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvTitle = view.findViewById(R.id.tvUserFormTitle);
        EditText etName = view.findViewById(R.id.etFormUserName);
        EditText etEmail = view.findViewById(R.id.etFormUserEmail);
        EditText etPassword = view.findViewById(R.id.etFormUserPassword);
        EditText etCountry = view.findViewById(R.id.etFormUserCountry);
        RadioGroup rgType = view.findViewById(R.id.rgFormUserAccountType);
        CheckBox cbNewsletter = view.findViewById(R.id.cbFormUserNewsletter);
        CheckBox cbKeepLogged = view.findViewById(R.id.cbFormUserKeepLogged);
        Button btnSave = view.findViewById(R.id.btnFormUserSave);
        Button btnCancel = view.findViewById(R.id.btnFormUserCancel);

        String targetEmail = getArguments() != null ? getArguments().getString(ARG_EMAIL, null) : null;
        if (targetEmail != null && !targetEmail.isEmpty()) {
            tvTitle.setText("Edit Student / User");
            try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
                editingUser = db.getUser(targetEmail);
            }
            if (editingUser != null && editingUser.email != null) {
                etName.setText(editingUser.name);
                etEmail.setText(editingUser.email);
                etPassword.setText(editingUser.password);
                etCountry.setText(editingUser.country);
                cbNewsletter.setChecked(editingUser.newsletter);
                cbKeepLogged.setChecked(editingUser.keepLoggedIn);
                if ("Business Travel".equalsIgnoreCase(editingUser.accountType)) {
                    rgType.check(R.id.rbFormBusiness);
                } else {
                    rgType.check(R.id.rbFormLeisure);
                }
            }
        } else {
            tvTitle.setText("Add New Student / User");
            etPassword.setHint("Password (required)");
        }

        btnCancel.setOnClickListener(v -> dismiss());

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String pwd = etPassword.getText().toString().trim();
            String country = etCountry.getText().toString().trim();
            String accountType = rgType.getCheckedRadioButtonId() == R.id.rbFormBusiness
                    ? "Business Travel" : "Leisure Tour";

            if (TextUtils.isEmpty(name)) {
                etName.setError("Name is required");
                return;
            }
            if (TextUtils.isEmpty(email)) {
                etEmail.setError("Email is required");
                return;
            }
            if (TextUtils.isEmpty(country)) {
                country = "United States";
            }

            try (DatabaseHelper db = new DatabaseHelper(requireContext())) {
                if (editingUser != null && editingUser.id > 0) {
                    String oldEmail = editingUser.email;
                    if (!email.equalsIgnoreCase(oldEmail) && db.checkEmailExists(email)) {
                        etEmail.setError("Email already exists");
                        return;
                    }
                    editingUser.name = name;
                    editingUser.email = email;
                    editingUser.country = country;
                    editingUser.accountType = accountType;
                    editingUser.newsletter = cbNewsletter.isChecked();
                    editingUser.keepLoggedIn = cbKeepLogged.isChecked();

                    db.updateUserByAdmin(editingUser, oldEmail, pwd);
                    User syncedUser = db.getUser(email);
                    FirebaseSyncManager.updateUserEmailChange(syncedUser, oldEmail);
                    Toast.makeText(getContext(), "User updated & synced!", Toast.LENGTH_SHORT).show();
                } else {
                    if (TextUtils.isEmpty(pwd)) {
                        etPassword.setError("Password is required");
                        return;
                    }
                    if (db.checkEmailExists(email)) {
                        etEmail.setError("Email already exists");
                        return;
                    }
                    User newUser = new User(
                            name,
                            email,
                            country,
                            accountType,
                            "",
                            cbNewsletter.isChecked(),
                            cbKeepLogged.isChecked()
                    );
                    if (db.addUser(newUser, pwd)) {
                        User syncedUser = db.getUser(email);
                        FirebaseSyncManager.syncUser(syncedUser);
                    }
                    Toast.makeText(getContext(), "New student added & synced!", Toast.LENGTH_SHORT).show();
                }
            }

            if (listener != null) {
                listener.onUserSaved();
            }
            dismiss();
        });
    }
}
