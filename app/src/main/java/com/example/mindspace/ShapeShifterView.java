package com.example.mindspace;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class ShapeShifterView extends View {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private final List<FallingItem> items = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hudPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint binPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int score = 0;
    private final int targetScore;
    private final Random random = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isGameOver = false;
    private boolean sortByColor = true; 
    private String currentRule = "Sort by COLOR";
    private int spawnCount = 0;
    private FallingItem selectedItem = null;

    public ShapeShifterView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        this.targetScore = 15 + level * 5;
        
        hudPaint.setColor(Color.BLACK);
        hudPaint.setTextSize(45);
        hudPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        hudPaint.setTextAlign(Paint.Align.CENTER);
        
        binPaint.setTextSize(35);
        binPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        binPaint.setTextAlign(Paint.Align.CENTER);

        startSpawning();
    }

    private void startSpawning() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!isGameOver) {
                    items.add(new FallingItem());
                    spawnCount++;
                    // Rules change more frequently at higher levels
                    int changeInterval = Math.max(4, 10 - level / 2);
                    if (spawnCount % changeInterval == 0) {
                        sortByColor = !sortByColor;
                        currentRule = sortByColor ? "RULE: SORT BY COLOR" : "RULE: SORT BY SHAPE";
                    }
                    // Faster spawning at higher levels
                    long delay = Math.max(400, 2200 - (level * 180));
                    handler.postDelayed(this, delay);
                }
            }
        }, 1000);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.parseColor("#F5F5F5"));

        // HUD
        hudPaint.setColor(sortByColor ? Color.parseColor("#1976D2") : Color.parseColor("#388E3C"));
        canvas.drawText(currentRule, getWidth() / 2f, 80, hudPaint);
        hudPaint.setColor(Color.BLACK);
        canvas.drawText("Score: " + score + " / " + targetScore, getWidth() / 2f, 140, hudPaint);

        // Draw bins
        float binWidth = getWidth() / 3f;
        float binTop = getHeight() - 220;

        for (int i = 0; i < 3; i++) {
            paint.setStyle(Paint.Style.FILL);
            if (sortByColor) {
                paint.setColor(i == 0 ? Color.RED : (i == 1 ? Color.BLUE : Color.GREEN));
                canvas.drawRect(i * binWidth + 10, binTop, (i + 1) * binWidth - 10, getHeight() - 20, paint);
                binPaint.setColor(Color.WHITE);
                canvas.drawText(i == 0 ? "RED" : (i == 1 ? "BLUE" : "GREEN"), i * binWidth + binWidth/2f, binTop + 100, binPaint);
            } else {
                paint.setColor(Color.LTGRAY);
                canvas.drawRect(i * binWidth + 10, binTop, (i + 1) * binWidth - 10, getHeight() - 20, paint);
                binPaint.setColor(Color.BLACK);
                canvas.drawText(i == 0 ? "CIRCLE" : (i == 1 ? "SQUARE" : "TRIANGLE"), i * binWidth + binWidth/2f, binTop + 100, binPaint);
            }
        }

        Iterator<FallingItem> it = items.iterator();
        while (it.hasNext()) {
            FallingItem item = it.next();
            if (item != selectedItem) {
                // Gravity increases with level
                item.y += 4 + level * 1.2f;
            }

            paint.setColor(item.color);
            drawShape(canvas, item);

            if (item.y > binTop && item != selectedItem) {
                checkSorting(item);
                it.remove();
            }
        }
        invalidate();
    }

    private void drawShape(Canvas canvas, FallingItem item) {
        if (item.shape == 0) {
            canvas.drawCircle(item.x, item.y, 50, paint);
        } else if (item.shape == 1) {
            canvas.drawRect(item.x - 50, item.y - 50, item.x + 50, item.y + 50, paint);
        } else {
            Path path = new Path();
            path.moveTo(item.x, item.y - 60);
            path.lineTo(item.x - 60, item.y + 60);
            path.lineTo(item.x + 60, item.y + 60);
            path.close();
            canvas.drawPath(path, paint);
        }
    }

    private void checkSorting(FallingItem item) {
        int bin = (int) (item.x / (getWidth() / 3f));
        if (bin > 2) bin = 2;
        boolean correct = false;
        if (sortByColor) {
            if (item.color == Color.RED && bin == 0) correct = true;
            else if (item.color == Color.BLUE && bin == 1) correct = true;
            else if (item.color == Color.GREEN && bin == 2) correct = true;
        } else {
            if (item.shape == 0 && bin == 0) correct = true;
            else if (item.shape == 1 && bin == 1) correct = true;
            else if (item.shape == 2 && bin == 2) correct = true;
        }

        if (correct) {
            score++;
            if (score >= targetScore) {
                isGameOver = true;
                callback.onComplete(100);
            }
        } else {
            // Penalty increases with level
            score = Math.max(0, score - (2 + level / 2));
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float tx = event.getX();
        float ty = event.getY();
        
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                for (FallingItem item : items) {
                    if (Math.abs(tx - item.x) < 80 && Math.abs(ty - item.y) < 80) {
                        selectedItem = item;
                        break;
                    }
                }
                break;
            case MotionEvent.ACTION_MOVE:
                if (selectedItem != null) {
                    selectedItem.x = tx;
                    selectedItem.y = ty;
                }
                break;
            case MotionEvent.ACTION_UP:
                selectedItem = null;
                break;
        }
        return true;
    }

    private class FallingItem {
        float x, y;
        final int color;
        final int shape; // 0: Circle, 1: Square, 2: Triangle

        FallingItem() {
            this.x = random.nextInt(Math.max(1, (int)(getWidth() - 100))) + 50;
            this.y = -50;
            int c = random.nextInt(3);
            this.color = (c == 0) ? Color.RED : (c == 1 ? Color.BLUE : Color.GREEN);
            this.shape = random.nextInt(3);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacksAndMessages(null);
    }
}
