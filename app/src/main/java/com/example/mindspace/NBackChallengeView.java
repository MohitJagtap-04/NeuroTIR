package com.example.mindspace;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class NBackChallengeView extends LinearLayout {
    private int level;
    private BaseGameActivity.GameCallback callback;
    private int n; // N-back value
    private List<String> sequence = new ArrayList<>();
    private String[] items = {"A", "B", "C", "D", "E", "F"};
    private TextView tvDisplay, tvStatus, tvNLabel;
    private int rounds = 0;
    private int totalRounds;
    private int correctMatches = 0;
    private Random random = new Random();
    private Handler handler = new Handler(Looper.getMainLooper());
    private ProgressBar progressBar;
    private boolean isAcceptingInput = false;
    private boolean matchClickedThisRound = false;

    public NBackChallengeView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        this.n = 1 + (level / 4); 
        this.totalRounds = 15 + level;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setPadding(40, 40, 40, 40);
        init();
    }

    private void init() {
        tvNLabel = new TextView(getContext());
        tvNLabel.setText(n + "-BACK CHALLENGE");
        tvNLabel.setTextSize(24);
        tvNLabel.setTypeface(null, Typeface.BOLD);
        tvNLabel.setTextColor(Color.parseColor("#311B92"));
        tvNLabel.setGravity(Gravity.CENTER);
        addView(tvNLabel);

        tvStatus = new TextView(getContext());
        tvStatus.setText("Match if current matches " + n + " steps ago!");
        tvStatus.setTextSize(16);
        tvStatus.setGravity(Gravity.CENTER);
        tvStatus.setPadding(0, 10, 0, 40);
        addView(tvStatus);

        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(totalRounds);
        progressBar.setProgress(0);
        LayoutParams progressParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        progressParams.setMargins(60, 0, 60, 60);
        addView(progressBar, progressParams);

        tvDisplay = new TextView(getContext());
        tvDisplay.setTextSize(100);
        tvDisplay.setGravity(Gravity.CENTER);
        tvDisplay.setTypeface(null, Typeface.BOLD);
        tvDisplay.setTextColor(Color.BLACK);
        tvDisplay.setBackgroundResource(R.drawable.bg_card_white);
        tvDisplay.setPadding(60, 60, 60, 60);
        addView(tvDisplay);

        Button btnMatch = new Button(getContext());
        btnMatch.setText("MATCH!");
        btnMatch.setBackgroundResource(R.drawable.btn_gradient);
        btnMatch.setTextColor(Color.WHITE);
        btnMatch.setTextSize(20);
        btnMatch.setTypeface(null, Typeface.BOLD);
        btnMatch.setOnClickListener(v -> handleMatchClick());
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, 150);
        params.setMargins(60, 80, 60, 0);
        btnMatch.setLayoutParams(params);
        addView(btnMatch);

        startSequence();
    }

    private void startSequence() {
        if (rounds >= totalRounds) {
            tvDisplay.setText("Done!");
            handler.postDelayed(() -> callback.onComplete(100), 1000);
            return;
        }

        matchClickedThisRound = false;
        String nextItem = items[random.nextInt(items.length)];
        
        // Logical forcing of matches
        if (sequence.size() >= n && random.nextFloat() < 0.35f) {
            nextItem = sequence.get(sequence.size() - n);
        }
        
        sequence.add(nextItem);
        tvDisplay.setText(nextItem);
        isAcceptingInput = true;
        rounds++;
        progressBar.setProgress(rounds);

        Animation fadeIn = new AlphaAnimation(0, 1);
        fadeIn.setDuration(300);
        tvDisplay.startAnimation(fadeIn);

        handler.postDelayed(() -> {
            tvDisplay.setText("");
            isAcceptingInput = false;
            handler.postDelayed(this::startSequence, 800);
        }, Math.max(1000, 2200 - (level * 100)));
    }

    private void handleMatchClick() {
        if (!isAcceptingInput || matchClickedThisRound) return;
        matchClickedThisRound = true;

        if (sequence.size() > n) {
            String current = sequence.get(sequence.size() - 1);
            String target = sequence.get(sequence.size() - 1 - n);
            if (current.equals(target)) {
                correctMatches++;
                tvDisplay.setTextColor(Color.parseColor("#4CAF50"));
                tvStatus.setText("Match Found! Total: " + correctMatches);
            } else {
                tvDisplay.setTextColor(Color.parseColor("#F44336"));
                tvStatus.setText("Not a match!");
            }
        }
        
        handler.postDelayed(() -> tvDisplay.setTextColor(Color.BLACK), 500);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacksAndMessages(null);
    }
}
