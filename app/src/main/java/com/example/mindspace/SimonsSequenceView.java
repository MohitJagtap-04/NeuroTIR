package com.example.mindspace;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SimonsSequenceView extends LinearLayout {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private final List<Integer> sequence = new ArrayList<>();
    private final List<Integer> userSequence = new ArrayList<>();
    private final Button[] buttons = new Button[4];
    private final int[] colors = {
        Color.parseColor("#F44336"), // Red
        Color.parseColor("#4CAF50"), // Green
        Color.parseColor("#2196F3"), // Blue
        Color.parseColor("#FFEB3B")  // Yellow
    };
    private final int[] brightColors = {
        Color.parseColor("#FFCDD2"), 
        Color.parseColor("#C8E6C9"), 
        Color.parseColor("#BBDEFB"), 
        Color.parseColor("#FFF9C4")
    };
    private boolean isDisplaying = false;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private TextView statusText;
    private ProgressBar progressBar;
    private final int targetLength;

    public SimonsSequenceView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        // Increase target sequence length with level
        this.targetLength = 3 + (level * 2);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setPadding(40, 40, 40, 40);
        init();
    }

    private void init() {
        TextView instructionText = new TextView(getContext());
        instructionText.setText("Memorize the sequence!");
        instructionText.setTextSize(18);
        instructionText.setTextColor(Color.DKGRAY);
        instructionText.setGravity(Gravity.CENTER);
        instructionText.setPadding(0, 0, 0, 20);
        addView(instructionText);

        statusText = new TextView(getContext());
        statusText.setTextSize(24);
        statusText.setTypeface(null, Typeface.BOLD);
        statusText.setGravity(Gravity.CENTER);
        statusText.setTextColor(Color.BLACK);
        statusText.setPadding(0, 0, 0, 40);
        addView(statusText);

        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(targetLength);
        progressBar.setProgress(0);
        LayoutParams progressParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        progressParams.setMargins(60, 0, 60, 60);
        addView(progressBar, progressParams);

        GridLayout grid = new GridLayout(getContext());
        grid.setColumnCount(2);
        grid.setRowCount(2);
        grid.setAlignmentMode(GridLayout.ALIGN_BOUNDS);
        addView(grid);

        for (int i = 0; i < 4; i++) {
            final int index = i;
            buttons[i] = new Button(getContext());
            setButtonStyle(buttons[i], colors[i]);
            
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 300;
            params.height = 300;
            params.setMargins(15, 15, 15, 15);
            buttons[i].setLayoutParams(params);
            buttons[i].setOnClickListener(v -> handleButtonClick(index));
            grid.addView(buttons[i]);
        }

        Button btnStart = new Button(getContext());
        btnStart.setText("START ROUND");
        btnStart.setBackgroundResource(R.drawable.btn_gradient);
        btnStart.setTextColor(Color.WHITE);
        LayoutParams btnParams = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        btnParams.setMargins(0, 60, 0, 0);
        btnStart.setLayoutParams(btnParams);
        btnStart.setOnClickListener(v -> {
            btnStart.setVisibility(GONE);
            startNewRound();
        });
        addView(btnStart);
    }

    private void setButtonStyle(Button btn, int color) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(30);
        gd.setStroke(4, Color.WHITE);
        btn.setBackground(gd);
    }

    private void startNewRound() {
        userSequence.clear();
        sequence.add(random.nextInt(4));
        displaySequence();
    }

    private void displaySequence() {
        isDisplaying = true;
        statusText.setText("WATCH...");
        statusText.setTextColor(Color.parseColor("#FF9800"));
        
        // Faster flash time at higher levels
        long flashDuration = Math.max(200, 500 - (level * 30));
        long interval = Math.max(400, 1000 - (level * 50));

        for (int i = 0; i < sequence.size(); i++) {
            final int step = i;
            handler.postDelayed(() -> {
                int btnIndex = sequence.get(step);
                flashButton(btnIndex, flashDuration);
                if (step == sequence.size() - 1) {
                    handler.postDelayed(() -> {
                        isDisplaying = false;
                        statusText.setText("YOUR TURN!");
                        statusText.setTextColor(Color.parseColor("#4CAF50"));
                    }, interval);
                }
            }, (i + 1) * interval);
        }
    }

    private void flashButton(int index, long duration) {
        setButtonStyle(buttons[index], brightColors[index]);
        handler.postDelayed(() -> setButtonStyle(buttons[index], colors[index]), duration);
    }

    private void handleButtonClick(int index) {
        if (isDisplaying) return;

        userSequence.add(index);
        flashButton(index, 300);

        if (userSequence.get(userSequence.size() - 1) != sequence.get(userSequence.size() - 1)) {
            statusText.setText("WRONG! RE-WATCHING...");
            statusText.setTextColor(Color.RED);
            userSequence.clear();
            isDisplaying = true;
            handler.postDelayed(this::displaySequence, 1500);
            return;
        }

        if (userSequence.size() == sequence.size()) {
            progressBar.setProgress(sequence.size());
            if (sequence.size() >= targetLength) {
                statusText.setText("EXCELLENT!");
                isDisplaying = true;
                handler.postDelayed(() -> callback.onComplete(100), 1000);
            } else {
                statusText.setText("GOOD! NEXT...");
                isDisplaying = true;
                handler.postDelayed(this::startNewRound, 1000);
            }
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacksAndMessages(null);
    }
}
