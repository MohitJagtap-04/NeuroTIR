package com.example.mindspace;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class SettingsActivity extends AppCompatActivity {

    private TextView tvUserName, tvUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        tvUserName = findViewById(R.id.tvUserName);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        TextView btnClose = findViewById(R.id.btnClose);
        TextView btnSignOut = findViewById(R.id.btnSignOut);
        TextView btnDeleteAccount = findViewById(R.id.btnDeleteAccount);
        View rowProfile = findViewById(R.id.rowProfile);

        btnClose.setOnClickListener(v -> finish());
        btnSignOut.setOnClickListener(v -> signOut());
        btnDeleteAccount.setOnClickListener(v -> showDeleteConfirmation());
        
        if (rowProfile != null) {
            rowProfile.setOnClickListener(v -> showSwitchAccountConfirmation());
        }

        loadUserProfile();
        setupSettingRows();
    }

    private void loadUserProfile() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            tvUserEmail.setText(user.getEmail());
            FirebaseFirestore.getInstance().collection("users").document(user.getUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    String name = documentSnapshot.getString("name");
                    if (name != null) tvUserName.setText(name);
                });
        }
    }

    private void setupSettingRows() {
        setupRow(R.id.rowAppearance, "Appearance", android.R.drawable.ic_menu_gallery, "APPEARANCE");
        setupRow(R.id.rowAppData, "App Data", android.R.drawable.ic_menu_save, "APP_DATA");
        setupRow(R.id.rowAnalytics, "Analytics", android.R.drawable.ic_menu_sort_by_size, "ANALYTICS");
        setupRow(R.id.rowPrivacy, "Privacy", android.R.drawable.ic_lock_idle_lock, "PRIVACY");
        setupRow(R.id.rowSecurity, "Security", android.R.drawable.ic_lock_lock, "SECURITY");
        setupRow(R.id.rowWhatsNew, "What's new in this update", android.R.drawable.ic_menu_info_details, "WHATS_NEW");
        setupRow(R.id.rowFAQ, "FAQ", android.R.drawable.ic_menu_help, "FAQ");
        setupRow(R.id.rowHelp, "Help Articles", android.R.drawable.ic_menu_agenda, "HELP");
        setupRow(R.id.rowFeedback, "Feedback", android.R.drawable.ic_menu_edit, "FEEDBACK");
        
        // Share and Rate are specialized actions
        setupActionRow(R.id.rowShare, "Share", android.R.drawable.ic_menu_share, () -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, "Check out NeuroTIR, the app for neurodiverse individuals!");
            startActivity(Intent.createChooser(intent, "Share via"));
        });
        
        setupActionRow(R.id.rowRate, "Rate Our App", android.R.drawable.btn_star, () -> {
            Toast.makeText(this, "Redirecting to App Store...", Toast.LENGTH_SHORT).show();
        });

        setupRow(R.id.rowAboutUs, "About Us", android.R.drawable.ic_menu_info_details, "ABOUT");
    }

    private void setupRow(int rowId, String title, int iconRes, String type) {
        View row = findViewById(rowId);
        if (row != null) {
            TextView text = row.findViewById(R.id.rowText);
            ImageView icon = row.findViewById(R.id.rowIcon);
            text.setText(title);
            icon.setImageResource(iconRes);
            row.setOnClickListener(v -> {
                Intent intent = new Intent(this, AboutActivity.class);
                intent.putExtra("TYPE", type);
                intent.putExtra("TITLE", title);
                startActivity(intent);
            });
        }
    }

    private void setupActionRow(int rowId, String title, int iconRes, Runnable action) {
        View row = findViewById(rowId);
        if (row != null) {
            TextView text = row.findViewById(R.id.rowText);
            ImageView icon = row.findViewById(R.id.rowIcon);
            text.setText(title);
            icon.setImageResource(iconRes);
            row.setOnClickListener(v -> action.run());
        }
    }

    private void showSwitchAccountConfirmation() {
        new AlertDialog.Builder(this)
            .setTitle("Switch Account")
            .setMessage("You will be signed out to switch accounts. Continue?")
            .setPositiveButton("Yes", (dialog, which) -> signOut())
            .setNegativeButton("No", null)
            .show();
    }

    private void signOut() {
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
            .setTitle("Delete Account")
            .setMessage("Are you sure you want to permanently delete your account? This action cannot be undone.")
            .setPositiveButton("Delete", (dialog, which) -> deleteAccount())
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void deleteAccount() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String uid = user.getUid();
            FirebaseFirestore.getInstance().collection("users").document(uid).delete()
                .addOnSuccessListener(aVoid -> {
                    user.delete().addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(SettingsActivity.this, "Account deleted successfully", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(SettingsActivity.this, SignupActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(SettingsActivity.this, "Failed to delete account. Re-authentication may be required.", Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error deleting user data", Toast.LENGTH_SHORT).show());
        }
    }
}
