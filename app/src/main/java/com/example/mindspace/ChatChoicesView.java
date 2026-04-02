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

public class ChatChoicesView extends LinearLayout {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private final String[][] scenarios = {
        {"Friend: I'm really sad my dog died.", "I'm so sorry, that's tough.", "LOL", "Can I have your dog's toy?"},
        {"Mom: Did you finish your homework?", "Yes, I just finished it!", "Why are you asking?", "Whatever."},
        {"Teacher: Good morning, class.", "Good morning, teacher!", "Shut up.", "I want to go home."},
        {"Peer: I like your new shoes.", "Thanks! I like yours too.", "I know they are expensive.", "They are okay."},
        {"Sibling: Can I play with your game?", "Sure, for a little while.", "No, go away.", "Get your own."},
        {"Coach: You did great today!", "Thanks, I worked hard!", "I know, I'm the best.", "Whatever."},
        {"Doctor: How are you feeling?", "A bit better, thank you.", "Why do you care?", "I don't know."},
        {"Stranger: Do you know where the park is?", "Yes, it's just around the corner.", "Go away.", "Maybe, maybe not."},
        {"Boss: Can you help with this project?", "Sure, I'd be happy to help!", "I'm too busy.", "Do it yourself."},
        {"Partner: I had a long day at work.", "I'm here for you, want to talk about it?", "Everyone has long days.", "Can we eat now?"}
    };
    private int currentScenario;
    private int correctCount = 0;
    private final int targetCount;
    private TextView tvContext, tvStatus;
    private LinearLayout optionsLayout;
    private ProgressBar progressBar;
    private final Handler handler = new Handler(Looper.getMainLooper());

    public ChatChoicesView(Context context, int level, BaseGameActivity.GameCallback callback) {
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

        tvContext = new TextView(getContext());
        tvContext.setTextSize(22);
        tvContext.setTypeface(null, Typeface.BOLD);
        tvContext.setGravity(Gravity.CENTER);
        tvContext.setTextColor(Color.parseColor("#37474F"));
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
        tvStatus.setText("Identify the best response: " + correctCount + " / " + targetCount);
        progressBar.setProgress(correctCount);

        Animation fadeIn = new AlphaAnimation(0, 1);
        fadeIn.setDuration(500);
        tvContext.startAnimation(fadeIn);

        optionsLayout.removeAllViews();
        List<String> options = new ArrayList<>();
        options.add(scenarios[currentScenario][1]); // Correct
        
        // Add more distractors at higher levels
        int distractorsCount = Math.min(4, 2 + level / 3);
        while (options.size() < distractorsCount) {
            int randIdx = new Random().nextInt(scenarios.length);
            String wrong = scenarios[randIdx][1 + new Random().nextInt(3)];
            if (!options.contains(wrong) && !wrong.equals(scenarios[currentScenario][1])) {
                options.add(wrong);
            }
        }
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
                tvStatus.setText("Social Skills Mastered!");
                handler.postDelayed(() -> callback.onComplete(100), 1000);
            } else {
                handler.postDelayed(this::nextRound, 800);
            }
        } else {
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.RED));
            // Penalty at higher levels
            if (level > 5) {
                correctCount = Math.max(0, correctCount - 1);
                progressBar.setProgress(correctCount);
            }
            Toast.makeText(getContext(), "Think about how the other person might feel.", Toast.LENGTH_SHORT).show();
        }
    }
}
