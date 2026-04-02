package com.example.mindspace;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class BubblePopView extends View {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private final List<Bubble> bubbles = new ArrayList<>();
    private final Paint bubblePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint scorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int score = 0;
    private final int targetScore;
    private final Random random = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isGameOver = false;
    private boolean isPaused = true;

    public BubblePopView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        this.targetScore = 15 + (level * 5);
        
        scorePaint.setColor(Color.parseColor("#3F51B5"));
        scorePaint.setTextSize(50);
        scorePaint.setFakeBoldText(true);
        scorePaint.setTextAlign(Paint.Align.CENTER);

        textPaint.setColor(Color.DKGRAY);
        textPaint.setTextSize(40);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.ITALIC));
        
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
                    bubbles.add(new Bubble());
                    // Higher levels spawn faster
                    handler.postDelayed(this, Math.max(200, 1200 - (level * 100)));
                }
            }
        }, 500);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.parseColor("#F0F4C3")); 

        if (isPaused) {
            canvas.drawText("TAP TO START", getWidth() / 2f, getHeight() / 2f, scorePaint);
            canvas.drawText("Pop BLUE, Avoid RED!", getWidth() / 2f, getHeight() / 2f + 80, textPaint);
            return;
        }

        canvas.drawText("Score: " + score + " / " + targetScore, getWidth() / 2f, 100, scorePaint);
        canvas.drawText("Level " + level, getWidth() / 2f, 160, textPaint);

        Iterator<Bubble> iterator = bubbles.iterator();
        while (iterator.hasNext()) {
            Bubble b = iterator.next();
            b.update();
            
            int color = b.isTarget ? Color.parseColor("#00BCD4") : Color.parseColor("#F44336");
            // Still allocating RadialGradient here, but it's okay for a small game if performance allows. 
            // To be truly optimized we'd cache it or use a simpler fill.
            RadialGradient gradient = new RadialGradient(b.x - b.radius/3, b.y - b.radius/3, b.radius, 
                Color.WHITE, color, Shader.TileMode.CLAMP);
            bubblePaint.setShader(gradient);
            canvas.drawCircle(b.x, b.y, b.radius, bubblePaint);
            
            if (b.y < -b.radius) {
                iterator.remove();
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
            
            Iterator<Bubble> iterator = bubbles.iterator();
            while (iterator.hasNext()) {
                Bubble b = iterator.next();
                double dist = Math.sqrt(Math.pow(tx - b.x, 2) + Math.pow(ty - b.y, 2));
                if (dist < b.radius * 1.3) { 
                    if (b.isTarget) {
                        score++;
                        if (score >= targetScore) {
                            isGameOver = true;
                            callback.onComplete(100);
                        }
                    } else {
                        score = Math.max(0, score - 5);
                    }
                    iterator.remove();
                    break;
                }
            }
        }
        return true;
    }

    private class Bubble {
        float x, y, radius, speed;
        boolean isTarget;

        Bubble() {
            this.radius = random.nextInt(40) + 70;
            this.x = random.nextInt((int)(getWidth() - radius * 2)) + radius;
            this.y = getHeight() + radius;
            // Speed increases with level
            this.speed = random.nextFloat() * 6 + 6 + (level * 2.0f);
            this.isTarget = random.nextFloat() > (0.2 + (level * 0.02)); // More red bubbles at higher levels
        }

        void update() {
            y -= speed;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacksAndMessages(null);
    }
}
