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

public class FaceMatchView extends LinearLayout {
    private int level;
    private BaseGameActivity.GameCallback callback;
    private String[] emotions = {"Happy", "Sad", "Surprised", "Angry", "Thinking", "Cool"};
    private String[] faceEmojis = {"😊", "😢", "😲", "😠", "🤔", "😎"};
    private int currentEmotionIndex;
    private int matchesFound = 0;
    private int targetMatches;
    private TextView tvEmotionPrompt, tvEmoji;
    private ProgressBar progressBar;
    private LinearLayout buttonsLayout;
    private Handler handler = new Handler(Looper.getMainLooper());

    public FaceMatchView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        this.targetMatches = 5 + level;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setPadding(40, 40, 40, 40);
        init();
    }

    private void init() {
        TextView tvInstructions = new TextView(getContext());
        tvInstructions.setText("Identify the emotion shown by the emoji!");
        tvInstructions.setTextSize(18);
        tvInstructions.setGravity(Gravity.CENTER);
        tvInstructions.setPadding(0, 0, 0, 40);
        addView(tvInstructions);

        tvEmotionPrompt = new TextView(getContext());
        tvEmotionPrompt.setTextSize(20);
        tvEmotionPrompt.setTypeface(null, Typeface.BOLD);
        tvEmotionPrompt.setGravity(Gravity.CENTER);
        tvEmotionPrompt.setTextColor(Color.DKGRAY);
        addView(tvEmotionPrompt);

        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(targetMatches);
        progressBar.setProgress(0);
        LayoutParams progressParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        progressParams.setMargins(60, 20, 60, 40);
        addView(progressBar, progressParams);

        tvEmoji = new TextView(getContext());
        tvEmoji.setTextSize(100);
        tvEmoji.setGravity(Gravity.CENTER);
        LayoutParams emojiParams = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        emojiParams.setMargins(0, 40, 0, 80);
        tvEmoji.setLayoutParams(emojiParams);
        addView(tvEmoji);

        buttonsLayout = new LinearLayout(getContext());
        buttonsLayout.setOrientation(VERTICAL);
        buttonsLayout.setGravity(Gravity.CENTER);
        addView(buttonsLayout);

        nextRound();
    }

    private void nextRound() {
        currentEmotionIndex = new Random().nextInt(Math.min(emotions.length, 3 + level / 2));
        tvEmoji.setText(faceEmojis[currentEmotionIndex]);
        tvEmotionPrompt.setText("Matches: " + matchesFound + " / " + targetMatches);
        progressBar.setProgress(matchesFound);

        // Pop animation for emoji
        Animation anim = new ScaleAnimation(0.5f, 1.0f, 0.5f, 1.0f, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        anim.setDuration(300);
        tvEmoji.startAnimation(anim);

        buttonsLayout.removeAllViews();
        int count = Math.min(emotions.length, 3 + level / 2);
        for (int i = 0; i < count; i++) {
            final int index = i;
            Button btn = new Button(getContext());
            btn.setText(emotions[i]);
            btn.setBackgroundResource(R.drawable.btn_gradient);
            btn.setTextColor(Color.WHITE);
            btn.setTextSize(16);
            LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            params.setMargins(40, 10, 40, 10);
            btn.setLayoutParams(params);
            btn.setOnClickListener(v -> checkMatch(index, btn));
            buttonsLayout.addView(btn);
        }
    }

    private void checkMatch(int selectedIndex, Button btn) {
        if (selectedIndex == currentEmotionIndex) {
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.GREEN));
            matchesFound++;
            if (matchesFound >= targetMatches) {
                progressBar.setProgress(matchesFound);
                tvEmotionPrompt.setText("Great Job!");
                handler.postDelayed(() -> callback.onComplete(100), 800);
            } else {
                handler.postDelayed(this::nextRound, 500);
            }
        } else {
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.RED));
            tvEmoji.animate().translationX(20).setDuration(50).withEndAction(() ->
                tvEmoji.animate().translationX(-20).setDuration(50).withEndAction(() -> 
                    tvEmoji.animate().translationX(0).setDuration(50))).start();
        }
    }
}
