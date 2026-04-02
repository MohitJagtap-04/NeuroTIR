package com.example.mindspace;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.util.Random;

public class RapidWordDisplayView extends LinearLayout {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private final String[] words = {
        "DETERMINATION", "CONCENTRATION", "PERSEVERANCE", "ACHIEVEMENT", "KNOWLEDGE", 
        "OPPORTUNITY", "SUCCESS", "IMAGINATION", "INNOVATION", "CREATIVITY", 
        "ADAPTABILITY", "RESILIENCE", "MINDFULNESS", "LEADERSHIP", "INTEGRITY",
        "PERSPECTIVE", "ENTHUSIASM", "DISCIPLINE", "COLLABORATION", "EXCELLENCE"
    };
    private TextView tvWord;
    private TextView tvInstructions;
    private int wordCount = 0;
    private final int targetWords;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private ProgressBar progressBar;
    private Button btnStart;

    public RapidWordDisplayView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        // Difficulty scaling: more words
        this.targetWords = 5 + (level * 3);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setPadding(40, 40, 40, 40);
        init();
    }

    private void init() {
        tvInstructions = new TextView(getContext());
        tvInstructions.setText("Focus session: Watch the words as they flash.");
        tvInstructions.setTextSize(18);
        tvInstructions.setTextColor(Color.DKGRAY);
        tvInstructions.setGravity(Gravity.CENTER);
        tvInstructions.setPadding(0, 0, 0, 40);
        addView(tvInstructions);

        tvWord = new TextView(getContext());
        tvWord.setTextSize(44);
        tvWord.setGravity(Gravity.CENTER);
        tvWord.setTextColor(Color.parseColor("#1A237E"));
        tvWord.setTypeface(null, Typeface.BOLD);
        tvWord.setPadding(0, 100, 0, 100);
        tvWord.setVisibility(GONE);
        addView(tvWord);

        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(targetWords);
        progressBar.setProgress(0);
        progressBar.setVisibility(GONE);
        LayoutParams progressParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        progressParams.setMargins(0, 40, 0, 40);
        addView(progressBar, progressParams);

        btnStart = new Button(getContext());
        btnStart.setText("START LEVEL " + level);
        btnStart.setBackgroundResource(R.drawable.btn_gradient);
        btnStart.setTextColor(Color.WHITE);
        btnStart.setTextSize(18);
        btnStart.setPadding(60, 20, 60, 20);
        btnStart.setOnClickListener(v -> startSession());
        addView(btnStart);
    }

    private void startSession() {
        btnStart.setVisibility(GONE);
        tvInstructions.setText("Ready...");
        handler.postDelayed(() -> {
            tvInstructions.setText("Focus!");
            tvWord.setVisibility(VISIBLE);
            progressBar.setVisibility(VISIBLE);
            showNextWord();
        }, 1000);
    }

    private void showNextWord() {
        if (wordCount >= targetWords) {
            tvWord.setText("Great Focus!");
            handler.postDelayed(() -> callback.onComplete(100), 1000);
            return;
        }

        String word = words[new Random().nextInt(words.length)];
        tvWord.setText(word);
        wordCount++;
        progressBar.setProgress(wordCount);

        Animation anim = new ScaleAnimation(0.8f, 1.1f, 0.8f, 1.1f, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        anim.setDuration(150);
        tvWord.startAnimation(anim);

        // Difficulty scaling: faster flashing
        long displayTime = Math.max(200, 1200 - (level * 100));
        handler.postDelayed(() -> {
            tvWord.animate().alpha(0f).setDuration(100).withEndAction(() -> {
                tvWord.setText("");
                tvWord.setAlpha(1f);
                handler.postDelayed(this::showNextWord, Math.max(100, 400 - (level * 20)));
            });
        }, displayTime);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacksAndMessages(null);
    }
}
