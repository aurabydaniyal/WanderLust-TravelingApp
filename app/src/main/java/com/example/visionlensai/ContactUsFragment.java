package com.example.visionlensai;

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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class ContactUsFragment extends BottomSheetDialogFragment {

    public static ContactUsFragment newInstance() {
        return new ContactUsFragment();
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
        return inflater.inflate(R.layout.fragment_contact_us, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        EditText etName = view.findViewById(R.id.etContactName);
        EditText etMessage = view.findViewById(R.id.etContactMessage);
        Button btnSubmit = view.findViewById(R.id.btnSubmitContact);
        Button btnCall = view.findViewById(R.id.btnCallSupport);
        Button btnEmail = view.findViewById(R.id.btnEmailSupport);

        btnSubmit.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String message = etMessage.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                etName.setError("Name is required");
                return;
            }
            if (TextUtils.isEmpty(message)) {
                etMessage.setError("Message is required");
                return;
            }

            Toast.makeText(getContext(), "Inquiry submitted! Our travel agent will contact " + name + " shortly.", Toast.LENGTH_LONG).show();
            dismiss();
        });

        btnCall.setOnClickListener(v -> {
            try {
                Intent callIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:+18005550199"));
                startActivity(callIntent);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Calling WanderLust Agent at +1 800-555-0199...", Toast.LENGTH_SHORT).show();
            }
        });

        btnEmail.setOnClickListener(v -> {
            try {
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:support@wanderlusttravel.com"));
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Travel Inquiry - WanderLust App");
                startActivity(Intent.createChooser(emailIntent, "Send Email via..."));
            } catch (Exception e) {
                Toast.makeText(getContext(), "Emailing support@wanderlusttravel.com...", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
