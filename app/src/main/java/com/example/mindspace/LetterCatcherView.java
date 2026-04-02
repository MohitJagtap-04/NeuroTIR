package com.example.mindspace;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class LetterCatcherView extends View {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private final List<FallingLetter> letters = new ArrayList<>();
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint basketPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hudPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float basketX;
    private final float basketWidth;
    private final float basketHeight = 60;
    private int score = 0;
    private final int targetScore;
    private final Random random = new Random();
    private boolean isGameOver = false;
    private final RectF basketRect = new RectF();

    public LetterCatcherView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        this.targetScore = 15 + (level * 5);
        // Basket gets smaller as level increases
        this.basketWidth = Math.max(120, 250 - (level * 10));
        
        textPaint.setColor(Color.parseColor("#37474F"));
        textPaint.setTextSize(90);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextAlign(Paint.Align.CENTER);
        
        basketPaint.setColor(Color.parseColor("#FF9800"));
        basketPaint.setShadowLayer(10, 0, 5, Color.GRAY);
        setLayerType(LAYER_TYPE_SOFTWARE, null);

        hudPaint.setColor(Color.BLACK);
        hudPaint.setTextSize(40);
        hudPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        hudPaint.setTextAlign(Paint.Align.CENTER);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        basketX = w / 2f - basketWidth / 2f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.parseColor("#E0F7FA")); 

        if (isGameOver) return;

        hudPaint.setTextSize(45);
        canvas.drawText("Score: " + score + " / " + targetScore, getWidth() / 2f, 80, hudPaint);
        hudPaint.setTextSize(35);
        hudPaint.setColor(Color.GRAY);
        canvas.drawText("Catch 'b', Dodge 'd'!", getWidth() / 2f, 130, hudPaint);

        basketRect.set(basketX, getHeight() - 150, basketX + basketWidth, getHeight() - 150 + basketHeight);
        canvas.drawRoundRect(basketRect, 20, 20, basketPaint);
        
        basketPaint.setStyle(Paint.Style.STROKE);
        basketPaint.setStrokeWidth(5);
        basketPaint.setColor(Color.parseColor("#E65100"));
        canvas.drawRoundRect(basketRect, 20, 20, basketPaint);
        basketPaint.setStyle(Paint.Style.FILL);
        basketPaint.setColor(Color.parseColor("#FF9800"));

        // Spawning frequency increases with level
        if (random.nextFloat() < (0.04 + (level * 0.01))) {
            letters.add(new FallingLetter());
        }

        Iterator<FallingLetter> it = letters.iterator();
        while (it.hasNext()) {
            FallingLetter l = it.next();
            // Speed increases with level
            l.y += 6 + level + (random.nextFloat() * 2);
            
            textPaint.setColor(l.letter.equals("b") ? Color.parseColor("#1B5E20") : Color.parseColor("#B71C1C"));
            canvas.drawText(l.letter, l.x, l.y, textPaint);

            if (l.y > getHeight() - 170 && l.y < getHeight() - 100) {
                if (l.x > basketX - 20 && l.x < basketX + basketWidth + 20) {
                    if (l.letter.equals("b")) {
                        score++;
                        if (score >= targetScore) {
                            isGameOver = true;
                            callback.onComplete(100);
                        }
                    } else {
                        // Penalty increases with level
                        score = Math.max(0, score - (5 + level));
                    }
                    it.remove();
                    continue;
                }
            }

            if (l.y > getHeight() + 100) {
                it.remove();
            }
        }
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_MOVE || event.getAction() == MotionEvent.ACTION_DOWN) {
            basketX = event.getX() - basketWidth / 2f;
            if (basketX < 0) basketX = 0;
            if (basketX > getWidth() - basketWidth) basketX = getWidth() - basketWidth;
        }
        return true;
    }

    private class FallingLetter {
        float x, y;
        String letter;

        FallingLetter() {
            this.x = random.nextInt((int)(getWidth() - 100)) + 50;
            this.y = -50;
            // Higher levels have more 'd's to dodge
            this.letter = random.nextFloat() > (0.4 + level * 0.02) ? "b" : "d";
        }
    }
}
