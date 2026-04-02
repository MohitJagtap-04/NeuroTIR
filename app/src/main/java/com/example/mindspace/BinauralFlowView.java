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
import java.util.Random;

public class BinauralFlowView extends View {
    private int level;
    private BaseGameActivity.GameCallback callback;
    private Paint ballPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint targetPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint hudPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint hintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float ballX, ballY;
    private float targetX, targetY;
    private float targetRadius = 150;
    private long lastTime;
    private long totalFocusTime = 0;
    private long targetFocusTime;
    private boolean isFocused = false;
    private Random random = new Random();
    private boolean isPaused = true;

    public BinauralFlowView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        this.targetFocusTime = (15 + level * 5) * 1000L;
        
        hudPaint.setColor(Color.WHITE);
        hudPaint.setTextSize(45);
        hudPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        hudPaint.setTextAlign(Paint.Align.CENTER);

        hintPaint.setColor(Color.parseColor("#B3E5FC"));
        hintPaint.setTextSize(35);
        hintPaint.setTextAlign(Paint.Align.CENTER);

        targetPaint.setStyle(Paint.Style.STROKE);
        targetPaint.setStrokeWidth(8);
        
        setOnClickListener(v -> {
            if (isPaused) {
                isPaused = false;
                lastTime = System.currentTimeMillis();
                invalidate();
            }
        });
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        targetX = w / 2f;
        targetY = h / 2f;
        ballX = w / 2f;
        ballY = h / 2f + 200;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.parseColor("#01579B")); // Calm deep blue

        if (isPaused) {
            canvas.drawText("BINAURAL FLOW", getWidth() / 2, getHeight() / 2 - 50, hudPaint);
            canvas.drawText("TAP TO START", getWidth() / 2, getHeight() / 2 + 50, hudPaint);
            canvas.drawText("Keep the orb inside the moving circle", getWidth() / 2, getHeight() / 2 + 120, hintPaint);
            return;
        }

        // Draw HUD
        canvas.drawText("Focus: " + (totalFocusTime / 1000) + "s / " + (targetFocusTime / 1000) + "s", getWidth() / 2, 100, hudPaint);

        // Move target with smooth flow
        float speed = 3 + level;
        targetX += (random.nextFloat() * speed * 4 - speed * 2);
        targetY += (random.nextFloat() * speed * 4 - speed * 2);
        
        // Boundaries
        targetX = Math.max(targetRadius + 50, Math.min(getWidth() - targetRadius - 50, targetX));
        targetY = Math.max(targetRadius + 50, Math.min(getHeight() - targetRadius - 200, targetY));

        double dist = Math.sqrt(Math.pow(ballX - targetX, 2) + Math.pow(ballY - targetY, 2));
        boolean currentlyIn = dist < targetRadius;

        if (currentlyIn) {
            totalFocusTime += (System.currentTimeMillis() - lastTime);
            targetPaint.setColor(Color.parseColor("#B2FF59")); // Glow green when focused
            targetPaint.setAlpha(255);
        } else {
            targetPaint.setColor(Color.parseColor("#81D4FA")); // Calm blue when not
            targetPaint.setAlpha(150);
        }
        lastTime = System.currentTimeMillis();

        canvas.drawCircle(targetX, targetY, targetRadius, targetPaint);
        
        // Draw Ball (Orb)
        RadialGradient orbGradient = new RadialGradient(ballX, ballY, 40, 
            Color.WHITE, Color.parseColor("#E91E63"), Shader.TileMode.CLAMP);
        ballPaint.setShader(orbGradient);
        canvas.drawCircle(ballX, ballY, 40, ballPaint);

        if (totalFocusTime >= targetFocusTime) {
            hudPaint.setTextSize(60);
            canvas.drawText("ZEN ACHIEVED", getWidth() / 2, getHeight() / 2, hudPaint);
            postDelayed(() -> callback.onComplete(100), 1000);
        } else {
            invalidate();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isPaused) {
            ballX = event.getX();
            ballY = event.getY();
        }
        return true;
    }
}
