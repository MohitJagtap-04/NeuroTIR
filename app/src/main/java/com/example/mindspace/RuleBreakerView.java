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
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Random;

public class RuleBreakerView extends LinearLayout {
    private int level;
    private BaseGameActivity.GameCallback callback;
    private int currentRule; // 0: Match Color, 1: Match Shape
    private int correctStreak = 0;
    private int targetStreak;
    private TextView tvStatus, tvRule;
    private Random random = new Random();
    private GridLayout grid;
    private ProgressBar progressBar;
    private Handler handler = new Handler(Looper.getMainLooper());
    
    private int targetColor, targetShape;
    private final int[] colors = {Color.parseColor("#F44336"), Color.parseColor("#2196F3"), Color.parseColor("#4CAF50")};
    private final String[] shapes = {"■", "●", "▲"};

    public RuleBreakerView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        this.targetStreak = 8 + level;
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
        progressBar.setMax(targetStreak);
        progressBar.setProgress(0);
        LayoutParams progressParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        progressParams.setMargins(60, 0, 60, 40);
        addView(progressBar, progressParams);

        tvRule = new TextView(getContext());
        tvRule.setTextSize(24);
        tvRule.setGravity(Gravity.CENTER);
        tvRule.setTypeface(null, Typeface.BOLD);
        tvRule.setTextColor(Color.BLACK);
        tvRule.setPadding(0, 20, 0, 60);
        addView(tvRule);

        grid = new GridLayout(getContext());
        grid.setColumnCount(3);
        grid.setRowCount(3);
        grid.setPadding(10, 10, 10, 10);
        addView(grid);

        for (int i = 0; i < 9; i++) {
            Button btn = new Button(getContext());
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 220;
            params.height = 220;
            params.setMargins(10, 10, 10, 10);
            btn.setLayoutParams(params);
            btn.setTextSize(30);
            btn.setTextColor(Color.WHITE);
            grid.addView(btn);
        }

        currentRule = random.nextInt(2);
        nextRound();
    }

    private void nextRound() {
        tvStatus.setText("Streak: " + correctStreak + " / " + targetStreak);
        progressBar.setProgress(correctStreak);

        // Periodically change the rule
        if (correctStreak > 0 && correctStreak % 3 == 0) {
            currentRule = 1 - currentRule; // Toggle between color and shape
            Toast.makeText(getContext(), "RULE CHANGED!", Toast.LENGTH_SHORT).show();
        }

        targetColor = random.nextInt(3);
        targetShape = random.nextInt(3);

        String ruleText = currentRule == 0 ? "MATCH COLOR: " + getColorName(targetColor) : "MATCH SHAPE: " + getShapeName(targetShape);
        tvRule.setText(ruleText);
        tvRule.setTextColor(currentRule == 0 ? colors[targetColor] : Color.BLACK);

        Animation anim = new AlphaAnimation(0, 1);
        anim.setDuration(400);
        tvRule.startAnimation(anim);

        for (int i = 0; i < grid.getChildCount(); i++) {
            Button btn = (Button) grid.getChildAt(i);
            int c = random.nextInt(3);
            int s = random.nextInt(3);
            
            // Ensure at least two buttons match the rule
            if (i < 2) {
                if (currentRule == 0) c = targetColor;
                else s = targetShape;
            }

            final int finalC = c;
            final int finalS = s;
            btn.setTag(new int[]{c, s});
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(colors[c]));
            btn.setText(shapes[s]);
            
            btn.setOnClickListener(v -> checkChoice((int[]) v.getTag(), btn));
        }
    }

    private void checkChoice(int[] choice, Button btn) {
        boolean correct = false;
        if (currentRule == 0 && choice[0] == targetColor) correct = true;
        else if (currentRule == 1 && choice[1] == targetShape) correct = true;

        if (correct) {
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            correctStreak++;
            if (correctStreak >= targetStreak) {
                progressBar.setProgress(targetStreak);
                tvRule.setText("Cognitive Mastery!");
                handler.postDelayed(() -> callback.onComplete(100), 1000);
            } else {
                handler.postDelayed(this::nextRound, 500);
            }
        } else {
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#F44336")));
            correctStreak = 0;
            progressBar.setProgress(0);
            Toast.makeText(getContext(), "Wrong! Streak reset.", Toast.LENGTH_SHORT).show();
            handler.postDelayed(this::nextRound, 800);
        }
    }

    private String getColorName(int c) {
        if (c == 0) return "RED";
        if (c == 1) return "BLUE";
        return "GREEN";
    }

    private String getShapeName(int s) {
        if (s == 0) return "SQUARE";
        if (s == 1) return "CIRCLE";
        return "TRIANGLE";
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacksAndMessages(null);
    }
}
