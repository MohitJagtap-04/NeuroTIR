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

public class InterviewSimulatorView extends LinearLayout {
    private int level;
    private BaseGameActivity.GameCallback callback;
    private String[][] scenarios = {
        {"Interviewer: Tell me about yourself.", "I'm a hardworking student with a passion for learning.", "I don't know, I just need a job.", "I like video games and sleeping."},
        {"Interviewer: Why should we hire you?", "I have the skills and dedication to contribute to your team.", "Because I'm the best.", "I'm not sure, maybe you shouldn't."},
        {"Interviewer: How do you handle pressure?", "I stay organized and focus on one task at a time.", "I usually panic and give up.", "I avoid pressure at all costs."},
        {"Interviewer: What is your greatest strength?", "My ability to adapt and learn new things quickly.", "I'm really good at eating pizza.", "I don't have any strengths."},
        {"Interviewer: Where do you see yourself in five years?", "Working in a professional environment and growing my skills.", "I have no idea.", "Probably still on my couch."},
        {"Interviewer: Tell me about a time you made a mistake.", "I admitted it, learned from it, and fixed it.", "I blamed someone else.", "I tried to hide it."},
        {"Interviewer: Do you have any questions for me?", "What is the team culture like here?", "How much will you pay me?", "Can I leave early today?"}
    };
    private int currentScenario;
    private int correctCount = 0;
    private int targetCount;
    private TextView tvContext, tvStatus;
    private LinearLayout optionsLayout;
    private ProgressBar progressBar;
    private Handler handler = new Handler(Looper.getMainLooper());

    public InterviewSimulatorView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        this.targetCount = 4 + level / 2;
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

        tvContext = new TextView(getContext());
        tvContext.setTextSize(22);
        tvContext.setTypeface(null, Typeface.BOLD);
        tvContext.setGravity(Gravity.CENTER);
        tvContext.setTextColor(Color.parseColor("#1A237E"));
        tvContext.setPadding(30, 40, 30, 60);
        tvContext.setBackgroundResource(R.drawable.bg_card_white);
        addView(tvContext);

        optionsLayout = new LinearLayout(getContext());
        optionsLayout.setOrientation(VERTICAL);
        optionsLayout.setGravity(Gravity.CENTER);
        optionsLayout.setPadding(0, 60, 0, 0);
        addView(optionsLayout);

        nextRound();
    }

    private void nextRound() {
        currentScenario = new Random().nextInt(scenarios.length);
        tvContext.setText(scenarios[currentScenario][0]);
        tvStatus.setText("Identify the professional response: " + correctCount + " / " + targetCount);
        progressBar.setProgress(correctCount);

        Animation fadeIn = new AlphaAnimation(0, 1);
        fadeIn.setDuration(500);
        tvContext.startAnimation(fadeIn);

        optionsLayout.removeAllViews();
        List<String> options = new ArrayList<>();
        options.add(scenarios[currentScenario][1]); // Correct
        options.add(scenarios[currentScenario][2]); // Wrong
        options.add(scenarios[currentScenario][3]); // Wrong
        Collections.shuffle(options);

        for (String option : options) {
            Button btn = new Button(getContext());
            btn.setText(option);
            btn.setAllCaps(false);
            btn.setTextSize(16);
            btn.setBackgroundResource(R.drawable.btn_gradient);
            btn.setTextColor(Color.WHITE);
            LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            params.setMargins(20, 15, 20, 15);
            btn.setLayoutParams(params);
            btn.setOnClickListener(v -> checkAnswer(option, btn));
            optionsLayout.addView(btn);
        }
    }

    private void checkAnswer(String selected, Button btn) {
        if (selected.equals(scenarios[currentScenario][1])) {
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.GREEN));
            correctCount++;
            if (correctCount >= targetCount) {
                progressBar.setProgress(targetCount);
                tvStatus.setText("Hired! Great interview.");
                handler.postDelayed(() -> callback.onComplete(100), 1000);
            } else {
                handler.postDelayed(this::nextRound, 800);
            }
        } else {
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.RED));
            Toast.makeText(getContext(), "Think about the best impression you can make.", Toast.LENGTH_SHORT).show();
        }
    }
}
