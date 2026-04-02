package com.example.mindspace;

import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import io.realm.Realm;
import java.util.ArrayList;
import java.util.Collections;
import java.util.UUID;

public class MemoryGameActivity extends AppCompatActivity {
    private GridLayout gridLayout;
    private TextView tvStatus;
    private String[] icons = {"🐶", "🐶", "🐱", "🐱", "🦊", "🦊", "🐸", "🐸", "🐵", "🐵", "🦁", "🦁", "🦄", "🦄", "🐼", "🐼"};
    private Button firstClick, secondClick;
    private boolean isBusy = false;
    private int pairsFound = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_memory_game);
        
        gridLayout = findViewById(R.id.gridLayout);
        tvStatus = findViewById(R.id.tvStatus);
        setupBoard();
        findViewById(R.id.btnReset).setOnClickListener(v -> setupBoard());
    }

    private void setupBoard() {
        gridLayout.removeAllViews();
        ArrayList<String> list = new ArrayList<>();
        Collections.addAll(list, icons);
        Collections.shuffle(list);
        firstClick = null; secondClick = null; isBusy = false;
        pairsFound = 0;
        tvStatus.setText("Find Pairs!");

        for (String icon : list) {
            Button btn = new Button(this);
            btn.setText("❓");
            btn.setTag(icon);
            btn.setTextSize(24);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 150; params.height = 150; params.setMargins(10,10,10,10);
            btn.setLayoutParams(params);
            btn.setOnClickListener(v -> onCardClick((Button)v));
            gridLayout.addView(btn);
        }
    }

    private void onCardClick(Button btn) {
        if (isBusy || btn == firstClick || !btn.getText().equals("❓")) return;
        btn.setText((String) btn.getTag());
        if (firstClick == null) firstClick = btn;
        else {
            secondClick = btn;
            isBusy = true;
            if (firstClick.getTag().equals(secondClick.getTag())) {
                firstClick = null; secondClick = null; isBusy = false;
                tvStatus.setText("Match!");
                pairsFound++;
                if (pairsFound == icons.length / 2) {
                    tvStatus.setText("You Won!");
                    logActivity();
                }
            } else {
                new Handler().postDelayed(() -> {
                    firstClick.setText("❓"); secondClick.setText("❓");
                    firstClick = null; secondClick = null; isBusy = false;
                    tvStatus.setText("Try Again");
                }, 1000);
            }
        }
    }

    private void logActivity() {
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser != null) {
            Realm realm = Realm.getDefaultInstance();
            realm.executeTransactionAsync(r -> {
                ActivityLog log = r.createObject(ActivityLog.class, UUID.randomUUID().toString());
                log.setUserId(firebaseUser.getUid());
                log.setActivityType("GAME");
                log.setDetail("Memory Game Completed");
                log.setScore(100); // Fixed score for completion
                log.setTimestamp(System.currentTimeMillis());
            }, realm::close);
        }
    }
}
