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
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class DetectiveDeskView extends LinearLayout {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private final String[][] cases = {
        {"Sarah just won a race and is jumping up and down.", "Excited", "Sad", "Angry"},
        {"Tom's ice cream fell on the ground and he is looking down.", "Sad", "Happy", "Surprised"},
        {"The room is dark and Mark hears a loud noise.", "Scared", "Bored", "Calm"},
        {"Julia's friend shared a secret she wasn't supposed to.", "Betrayed", "Proud", "Confused"},
        {"Ben finished a very difficult puzzle all by himself.", "Proud", "Jealous", "Scared"},
        {"Leo is waiting for his turn but the line is not moving.", "Frustrated", "Excited", "Sleepy"},
        {"Mia received a gift she didn't expect at all!", "Surprised", "Angry", "Sad"},
        {"The teacher is waiting for the noisy class to be quiet.", "Patient", "Happy", "Excited"},
        {"Someone took the toy Jack was playing with without asking.", "Angry", "Calm", "Bored"},
        {"The movie was very long and nothing much happened.", "Bored", "Excited", "Scared"}
    };
    private int currentCase;
    private int solvedCount = 0;
    private final int targetCount;
    private TextView tvClue, tvStatus;
    private LinearLayout optionsLayout;
    private ProgressBar progressBar;
    private final Handler handler = new Handler(Looper.getMainLooper());

    public DetectiveDeskView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        // Increase target count with level
        this.targetCount = 4 + (level / 2);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setPadding(40, 40, 40, 40);
        init();
    }

    private void init() {
        tvStatus = new TextView(getContext());
        tvStatus.setTextSize(16);
        tvStatus.setGravity(Gravity.CENTER);
        tvStatus.setTextColor(Color.GRAY);
        tvStatus.setPadding(0, 0, 0, 20);
        addView(tvStatus);

        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(targetCount);
        progressBar.setProgress(0);
        LayoutParams progressParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        progressParams.setMargins(60, 0, 60, 40);
        addView(progressBar, progressParams);

        TextView tvDetectiveLabel = new TextView(getContext());
        tvDetectiveLabel.setText("DETECTIVE CLUE");
        tvDetectiveLabel.setTextSize(14);
        tvDetectiveLabel.setTypeface(null, Typeface.BOLD);
        tvDetectiveLabel.setTextColor(Color.parseColor("#795548"));
        tvDetectiveLabel.setGravity(Gravity.CENTER);
        addView(tvDetectiveLabel);

        tvClue = new TextView(getContext());
        tvClue.setTextSize(20);
        tvClue.setTypeface(null, Typeface.ITALIC);
        tvClue.setGravity(Gravity.CENTER);
        tvClue.setTextColor(Color.parseColor("#212121"));
        tvClue.setPadding(40, 20, 40, 60);
        tvClue.setBackgroundResource(R.drawable.bg_card_white);
        addView(tvClue);

        TextView tvQuestion = new TextView(getContext());
        tvQuestion.setText("How is the person feeling?");
        tvQuestion.setPadding(0, 40, 0, 20);
        tvQuestion.setGravity(Gravity.CENTER);
        addView(tvQuestion);

        optionsLayout = new LinearLayout(getContext());
        optionsLayout.setOrientation(VERTICAL);
        optionsLayout.setGravity(Gravity.CENTER);
        addView(optionsLayout);

        nextCase();
    }

    private void nextCase() {
        currentCase = new Random().nextInt(cases.length);
        tvClue.setText(String.format("\"%s\"", cases[currentCase][0]));
        tvStatus.setText(String.format("Case solved: %d / %d", solvedCount, targetCount));
        progressBar.setProgress(solvedCount);

        Animation anim = new AlphaAnimation(0, 1);
        anim.setDuration(600);
        tvClue.startAnimation(anim);

        optionsLayout.removeAllViews();
        List<String> options = new ArrayList<>();
        options.add(cases[currentCase][1]); // Correct
        
        // Add more distractors as level increases
        int distractorsCount = Math.min(4, 2 + level / 3);
        while (options.size() < distractorsCount) {
            String wrong = cases[new Random().nextInt(cases.length)][1];
            if (!options.contains(wrong)) {
                options.add(wrong);
            }
        }
        Collections.shuffle(options);

        for (String option : options) {
            Button btn = new Button(getContext());
            btn.setText(option);
            btn.setAllCaps(false);
            btn.setBackgroundResource(R.drawable.btn_gradient);
            btn.setTextColor(Color.WHITE);
            LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            params.setMargins(30, 15, 30, 15);
            btn.setLayoutParams(params);
            btn.setOnClickListener(v -> checkAnswer(option, btn));
            optionsLayout.addView(btn);
        }
    }

    private void checkAnswer(String selected, Button btn) {
        if (selected.equals(cases[currentCase][1])) {
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.GREEN));
            solvedCount++;
            if (solvedCount >= targetCount) {
                progressBar.setProgress(targetCount);
                tvStatus.setText("Case Closed! Well done Detective.");
                handler.postDelayed(() -> callback.onComplete(100), 1000);
            } else {
                handler.postDelayed(this::nextCase, 800);
            }
        } else {
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.RED));
            // Penalty at higher levels
            if (level > 5) {
                solvedCount = Math.max(0, solvedCount - 1);
                progressBar.setProgress(solvedCount);
            }
            Toast.makeText(getContext(), "Look for keywords in the clue!", Toast.LENGTH_SHORT).show();
        }
    }
}
