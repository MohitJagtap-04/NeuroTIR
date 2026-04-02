package com.example.mindspace;

import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.UUID;

public class BaseGameActivity extends AppCompatActivity {

    private String gameId;
    private String gameTitle;
    private int currentLevel = 1;
    private FrameLayout gameContainer;
    private TextView tvGameTitle, tvLevel;
    private View levelCompleteOverlay;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_base_game);

        db = FirebaseFirestore.getInstance();
        gameId = getIntent().getStringExtra("GAME_ID");
        gameTitle = getIntent().getStringExtra("GAME_TITLE");

        gameContainer = findViewById(R.id.gameContainer);
        tvGameTitle = findViewById(R.id.tvGameTitle);
        tvLevel = findViewById(R.id.tvLevel);
        levelCompleteOverlay = findViewById(R.id.levelCompleteOverlay);

        tvGameTitle.setText(gameTitle);
        findViewById(R.id.btnExitGame).setOnClickListener(v -> finish());
        findViewById(R.id.btnNextLevel).setOnClickListener(v -> startNextLevel());

        loadGame();
    }

    private void loadGame() {
        gameContainer.removeAllViews();
        tvLevel.setText("Level " + currentLevel + "/10");
        levelCompleteOverlay.setVisibility(View.GONE);

        View gameView = GameViewFactory.createGameView(this, gameId, currentLevel, this::onLevelComplete);
        if (gameView != null) {
            gameContainer.addView(gameView);
        } else {
            Toast.makeText(this, "Game logic not implemented yet", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void onLevelComplete(int score) {
        logActivity(score);
        levelCompleteOverlay.setVisibility(View.VISIBLE);
        if (currentLevel >= 10) {
            ((TextView)findViewById(android.R.id.text1)).setText("All Levels Complete!"); // Assuming there is a text1 in the overlay or similar
            // Let's refine the overlay in the layout if needed, but for now just showing it.
            Toast.makeText(this, "Congratulations! You've mastered this game!", Toast.LENGTH_LONG).show();
        }
    }

    private void startNextLevel() {
        if (currentLevel >= 10) {
            finish();
            return;
        }
        currentLevel++;
        loadGame();
    }

    private void logActivity(int score) {
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser != null) {
            ActivityLog log = new ActivityLog();
            log.set_id(UUID.randomUUID().toString());
            log.setUserId(firebaseUser.getUid());
            log.setActivityType("GAME");
            log.setDetail(gameTitle + " - Level " + currentLevel);
            log.setScore(score);
            log.setTimestamp(System.currentTimeMillis());

            db.collection("activity_logs").document(log.get_id()).set(log);
        }
    }

    public interface GameCallback {
        void onComplete(int score);
    }
}
