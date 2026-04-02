package com.example.mindspace;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.cardview.widget.CardView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private TextView tvGreeting;
    private ImageButton btnMenu, btnThemeToggle, btnSettings;
    private String[] greetings = {"Hello There!", "Welcome Back!", "Good to See You!", "Stay Focused!"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvGreeting = findViewById(R.id.tvGreeting);
        btnMenu = findViewById(R.id.btnMenu);
        btnThemeToggle = findViewById(R.id.btnThemeToggle);
        btnSettings = findViewById(R.id.btnSettings);

        setDynamicGreeting();

        setupCard(R.id.cardMusic, "Music Therapy", "Calming Binaural Beats", R.drawable.ic_music_dashboard, MusicActivity.class);
        setupCard(R.id.cardChat, "Clover AI", "Personal Assistance Chat", R.drawable.ic_chatbot_dashboard, ChatActivity.class);
        setupCard(R.id.cardGames, "Brain Training", "Memory and Attention", R.drawable.ic_game_dashboard, GameMenuActivity.class);
        setupCard(R.id.cardWeeklyReport, "Weekly Report", "Track Your Progress", R.drawable.ic_weeklyreport_dashboard, WeeklyReportActivity.class);

        btnMenu.setOnClickListener(this::showMenuPopup);
        btnThemeToggle.setOnClickListener(v -> toggleTheme());
        btnSettings.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SettingsActivity.class)));
    }

    private void setupCard(int cardId, String title, String desc, int iconRes, Class<?> targetClass) {
        CardView card = findViewById(cardId);
        TextView tvTitle = card.findViewById(R.id.cardTitle);
        TextView tvDesc = card.findViewById(R.id.cardDesc);
        ImageView ivIcon = card.findViewById(R.id.cardIcon);

        tvTitle.setText(title);
        tvDesc.setText(desc);
        ivIcon.setImageResource(iconRes);

        card.setOnClickListener(v -> {
            v.setAlpha(0.7f);
            v.postDelayed(() -> v.setAlpha(1.0f), 100);
            startActivity(new Intent(MainActivity.this, targetClass));
        });
    }

    private void setDynamicGreeting() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String uid = user.getUid();
            FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    String name = doc.getString("name");
                    if (name != null && !name.isEmpty()) {
                        tvGreeting.setText("Hello, " + name + "!");
                    } else {
                        applyRandomGreeting();
                    }
                })
                .addOnFailureListener(e -> applyRandomGreeting());
        } else {
            applyRandomGreeting();
        }
    }

    private void applyRandomGreeting() {
        int index = new Random().nextInt(greetings.length);
        tvGreeting.setText(greetings[index]);
    }

    private void showMenuPopup(View v) {
        PopupMenu popup = new PopupMenu(this, v);
        popup.getMenu().add("Understanding Neurodiversity");
        popup.getMenu().add("About NeuroTIR");
        popup.getMenu().add("Assessment Report");
        popup.setOnMenuItemClickListener(item -> {
            if (item.getTitle().equals("Understanding Neurodiversity")) {
                startActivity(new Intent(this, ConditionsInfoActivity.class));
                return true;
            } else if (item.getTitle().equals("About NeuroTIR")) {
                Intent intent = new Intent(this, AboutActivity.class);
                intent.putExtra("TYPE", "ABOUT");
                intent.putExtra("TITLE", "About Us");
                startActivity(intent);
                return true;
            } else if (item.getTitle().equals("Assessment Report")) {
                redirectToReport();
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void redirectToReport() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            FirebaseFirestore.getInstance().collection("users").document(user.getUid()).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Intent intent = new Intent(this, ReportActivity.class);
                        intent.putExtra("SCORE_ADHD", doc.getLong("last_adhd").intValue());
                        intent.putExtra("SCORE_ASD", doc.getLong("last_asd").intValue());
                        intent.putExtra("SCORE_DYS", doc.getLong("last_dys").intValue());
                        intent.putExtra("PREDICTION", doc.getString("diagnosed_condition"));
                        intent.putExtra("AGE_GROUP", doc.getString("age_group"));
                        startActivity(intent);
                    } else {
                        Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error fetching data", Toast.LENGTH_SHORT).show());
        }
    }

    private void toggleTheme() {
        int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        }
    }
}
