package com.example.mindspace;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class MeteorShieldView extends View {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private final List<Meteor> meteors = new ArrayList<>();
    private final Paint planetPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint meteorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hudPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int score = 0;
    private final int targetScore;
    private final Random random = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isGameOver = false;
    private boolean isPaused = true;

    public MeteorShieldView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        // Target score increases with level
        this.targetScore = 20 + level * 8;
        
        hudPaint.setColor(Color.WHITE);
        hudPaint.setTextSize(45);
        hudPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        hudPaint.setTextAlign(Paint.Align.CENTER);

        hintPaint.setColor(Color.parseColor("#BBDEFB"));
        hintPaint.setTextSize(35);
        hintPaint.setTextAlign(Paint.Align.CENTER);

        setOnClickListener(v -> {
            if (isPaused) {
                isPaused = false;
                startSpawning();
            }
        });
    }

    private void startSpawning() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!isGameOver && !isPaused) {
                    meteors.add(new Meteor());
                    // Faster spawning at higher levels
                    long delay = Math.max(250, 1100 - (level * 80));
                    handler.postDelayed(this, delay);
                }
            }
        }, 1000);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.parseColor("#0D47A1")); // Deep space blue

        if (isPaused) {
            hudPaint.setTextSize(60);
            canvas.drawText("PLANET DEFENSE", getWidth() / 2f, getHeight() / 2f - 50, hudPaint);
            canvas.drawText("TAP TO START", getWidth() / 2f, getHeight() / 2f + 50, hudPaint);
            canvas.drawText("Protect the planet from falling meteors!", getWidth() / 2f, getHeight() / 2f + 120, hintPaint);
            return;
        }

        // Draw Planet at the bottom
        planetPaint.setColor(Color.parseColor("#4CAF50")); 
        canvas.drawCircle(getWidth() / 2f, getHeight() + 400, 600, planetPaint);
        planetPaint.setColor(Color.parseColor("#2196F3")); 
        canvas.drawCircle(getWidth() / 2f + 100, getHeight() + 450, 400, planetPaint);

        // HUD
        hudPaint.setTextSize(45);
        canvas.drawText("Shields: " + score + "/" + targetScore, getWidth() / 2f, 100, hudPaint);

        Iterator<Meteor> it = meteors.iterator();
        while (it.hasNext()) {
            Meteor m = it.next();
            m.update();
            
            // Draw Meteor trail (optional visual juice)
            meteorPaint.setColor(Color.parseColor("#FF5722"));
            canvas.drawCircle(m.x, m.y - m.radius, m.radius * 1.5f, meteorPaint);
            
            meteorPaint.setColor(Color.parseColor("#757575"));
            canvas.drawCircle(m.x, m.y, m.radius, meteorPaint);

            if (m.y > getHeight() - 50) {
                // Penalty for impact increases with level
                score = Math.max(0, score - (5 + level));
                it.remove();
            }
        }
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (isPaused) return super.onTouchEvent(event);

        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float tx = event.getX();
            float ty = event.getY();
            Iterator<Meteor> it = meteors.iterator();
            while (it.hasNext()) {
                Meteor m = it.next();
                double dist = Math.sqrt(Math.pow(tx - m.x, 2) + Math.pow(ty - m.y, 2));
                // Hit detection box slightly generous but gets harder?
                if (dist < m.radius * 2.0) {
                    score++;
                    it.remove();
                    if (score >= targetScore) {
                        isGameOver = true;
                        callback.onComplete(100);
                    }
                    break;
                }
            }
        }
        return true;
    }

    private class Meteor {
        float x, y, radius, speed;

        Meteor() {
            // Smaller meteors at higher levels?
            this.radius = Math.max(30, 60 - level * 2);
            this.x = random.nextInt(Math.max(1, (int)(getWidth() - radius * 2))) + radius;
            this.y = -radius;
            // Speed increases with level
            this.speed = random.nextFloat() * 5 + 6 + (level * 1.8f);
        }

        void update() {
            y += speed;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacksAndMessages(null);
    }
}
