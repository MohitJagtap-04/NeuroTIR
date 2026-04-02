package com.example.mindspace;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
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

public class RootWeaverView extends LinearLayout {
    private int level;
    private BaseGameActivity.GameCallback callback;
    private String[][] roots = {
        {"Bio", "Life", "Biology, Biography"},
        {"Geo", "Earth", "Geology, Geography"},
        {"Phon", "Sound", "Phonetic, Telephone"},
        {"Tele", "Far", "Television, Telescope"},
        {"Graph", "Write", "Graphic, Autograph"},
        {"Psych", "Mind", "Psychology, Psychic"},
        {"Astr", "Star", "Astronomy, Astronaut"},
        {"Chron", "Time", "Chronological, Chronic"},
        {"Path", "Feeling", "Empathy, Pathos"},
        {"Phil", "Love", "Philosophy, Philanthropy"},
        {"Dict", "Say", "Dictate, Predict"},
        {"Spec", "Look", "Spectacles, Inspect"}
    };
    private int currentRoot;
    private int correctCount = 0;
    private int targetCount;
    private TextView tvRoot, tvStatus, tvPrompt;
    private LinearLayout optionsLayout;
    private ProgressBar progressBar;

    public RootWeaverView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        this.targetCount = 5 + level / 2;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setPadding(40, 40, 40, 40);
        init();
    }

    private void init() {
        tvStatus = new TextView(getContext());
        tvStatus.setTextSize(16);
        tvStatus.setTextColor(Color.GRAY);
        tvStatus.setPadding(0, 0, 0, 20);
        addView(tvStatus);

        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(targetCount);
        progressBar.setProgress(0);
        LayoutParams progressParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        progressParams.setMargins(0, 0, 0, 40);
        addView(progressBar, progressParams);

        tvPrompt = new TextView(getContext());
        tvPrompt.setText("What does this root mean?");
        tvPrompt.setTextSize(18);
        tvPrompt.setGravity(Gravity.CENTER);
        addView(tvPrompt);

        tvRoot = new TextView(getContext());
        tvRoot.setTextSize(48);
        tvRoot.setTypeface(null, Typeface.BOLD);
        tvRoot.setGravity(Gravity.CENTER);
        tvRoot.setPadding(0, 20, 0, 60);
        tvRoot.setTextColor(Color.parseColor("#3F51B5"));
        addView(tvRoot);

        optionsLayout = new LinearLayout(getContext());
        optionsLayout.setOrientation(VERTICAL);
        optionsLayout.setGravity(Gravity.CENTER);
        addView(optionsLayout);

        nextRound();
    }

    private void nextRound() {
        currentRoot = new Random().nextInt(roots.length);
        tvRoot.setText(roots[currentRoot][0]);
        tvStatus.setText("Progress: " + correctCount + "/" + targetCount);
        progressBar.setProgress(correctCount);
        
        // Fade in animation for root
        Animation fadeIn = new AlphaAnimation(0, 1);
        fadeIn.setDuration(500);
        tvRoot.startAnimation(fadeIn);

        optionsLayout.removeAllViews();
        List<String> options = new ArrayList<>();
        options.add(roots[currentRoot][1]); // Correct
        while (options.size() < 3) {
            String wrong = roots[new Random().nextInt(roots.length)][1];
            if (!options.contains(wrong)) options.add(wrong);
        }
        Collections.shuffle(options);

        for (String option : options) {
            Button btn = new Button(getContext());
            btn.setText(option);
            btn.setAllCaps(false);
            btn.setTextSize(18);
            btn.setTextColor(Color.WHITE);
            btn.setBackgroundResource(R.drawable.btn_gradient);
            LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            params.setMargins(40, 15, 40, 15);
            btn.setLayoutParams(params);
            btn.setOnClickListener(v -> checkAnswer(option, btn));
            optionsLayout.addView(btn);
        }
    }

    private void checkAnswer(String selected, Button clickedButton) {
        if (selected.equals(roots[currentRoot][1])) {
            clickedButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.GREEN));
            correctCount++;
            if (correctCount >= targetCount) {
                tvStatus.setText("Excellent!");
                postDelayed(() -> callback.onComplete(100), 800);
            } else {
                postDelayed(this::nextRound, 600);
            }
        } else {
            clickedButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.RED));
            Toast.makeText(getContext(), "Hint: " + roots[currentRoot][2], Toast.LENGTH_SHORT).show();
        }
    }
}
