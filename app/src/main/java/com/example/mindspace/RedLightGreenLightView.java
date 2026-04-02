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
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.util.Random;

public class RedLightGreenLightView extends FrameLayout {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private TextView gameText, statusText;
    private boolean isGreen = false;
    private int score = 0;
    private final int totalTapsNeeded;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private ProgressBar progressBar;
    private Button btnStart;

    public RedLightGreenLightView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        // Increase taps needed per level
        this.totalTapsNeeded = 15 + (level * 5);
        init();
    }

    private void init() {
        setBackgroundColor(Color.parseColor("#EEEEEE"));

        statusText = new TextView(getContext());
        statusText.setTextSize(18);
        statusText.setGravity(Gravity.CENTER_HORIZONTAL);
        statusText.setPadding(0, 50, 0, 0);
        statusText.setText("Tap only when it's GREEN!");
        addView(statusText);

        gameText = new TextView(getContext());
        gameText.setTextSize(48);
        gameText.setGravity(Gravity.CENTER);
        gameText.setTypeface(null, Typeface.BOLD);
        gameText.setText("WAIT");
        addView(gameText, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(totalTapsNeeded);
        progressBar.setProgress(0);
        LayoutParams progressParams = new LayoutParams(LayoutParams.MATCH_PARENT, 30);
        progressParams.gravity = Gravity.BOTTOM;
        progressParams.bottomMargin = 200;
        progressParams.leftMargin = 50;
        progressParams.rightMargin = 50;
        addView(progressBar, progressParams);

        btnStart = new Button(getContext());
        btnStart.setText("START GAME");
        btnStart.setBackgroundResource(R.drawable.btn_gradient);
        btnStart.setTextColor(Color.WHITE);
        LayoutParams btnParams = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        btnParams.gravity = Gravity.CENTER;
        btnStart.setLayoutParams(btnParams);
        btnStart.setOnClickListener(v -> startGame());
        addView(btnStart);

        setOnClickListener(v -> {
            if (btnStart.getVisibility() == VISIBLE) return;
            if (isGreen) {
                score++;
                progressBar.setProgress(score);
                if (score >= totalTapsNeeded) {
                    win();
                }
            } else {
                // Harsher penalty at higher levels
                score = Math.max(0, score - (2 + level));
                progressBar.setProgress(score);
                statusText.setText("Ouch! -" + (2 + level) + " points");
                statusText.setTextColor(Color.RED);
            }
        });
    }

    private void startGame() {
        btnStart.setVisibility(GONE);
        switchLights();
    }

    private void switchLights() {
        isGreen = !isGreen;
        if (isGreen) {
            setBackgroundColor(Color.parseColor("#A5D6A7"));
            gameText.setText("GO!");
            gameText.setTextColor(Color.parseColor("#1B5E20"));
        } else {
            setBackgroundColor(Color.parseColor("#EF9A9A"));
            gameText.setText("STOP");
            gameText.setTextColor(Color.parseColor("#B71C1C"));
        }

        Animation anim = new AlphaAnimation(0.5f, 1.0f);
        anim.setDuration(200);
        gameText.startAnimation(anim);

        // Faster switching at higher levels
        long baseDelay = isGreen ? 1500 : 2000;
        long variableDelay = random.nextInt(Math.max(300, 3000 - (level * 250)));
        long totalDelay = Math.max(400, baseDelay + variableDelay - (level * 100));
        
        handler.postDelayed(this::switchLights, totalDelay);
    }

    private void win() {
        handler.removeCallbacksAndMessages(null);
        isGreen = false;
        setBackgroundColor(Color.WHITE);
        gameText.setText("WELL DONE!");
        gameText.setTextColor(Color.BLACK);
        postDelayed(() -> callback.onComplete(100), 1000);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacksAndMessages(null);
    }
}
