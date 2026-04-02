package com.example.mindspace;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class FractalPuzzlesView extends View {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private final List<PatternShape> pattern = new ArrayList<>();
    private PatternShape missingShape;
    private final List<PatternShape> options = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hudPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private int solvedRounds = 0;
    private final int targetRounds;

    public FractalPuzzlesView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        // Target rounds increases with level
        this.targetRounds = 3 + (level / 2);
        
        hudPaint.setColor(Color.BLACK);
        hudPaint.setTextSize(45);
        hudPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        hudPaint.setTextAlign(Paint.Align.CENTER);
        
        generatePattern();
    }

    private void generatePattern() {
        pattern.clear();
        options.clear();

        int type = random.nextInt(3); 
        int colorBase = random.nextInt(5);
        int[] colors = {Color.parseColor("#F44336"), Color.parseColor("#2196F3"), 
                        Color.parseColor("#4CAF50"), Color.parseColor("#FFEB3B"), 
                        Color.parseColor("#9C27B0"), Color.parseColor("#FF9800"),
                        Color.parseColor("#795548")};

        // Logic patterns get more complex at higher levels
        boolean alternateShape = random.nextBoolean();
        boolean reverseColor = level > 5 && random.nextBoolean();

        for (int i = 0; i < 4; i++) {
            int currentType = alternateShape ? (type + i) % 3 : type;
            int colorIdx = reverseColor ? (colorBase - i + colors.length) % colors.length : (colorBase + i) % colors.length;
            int currentColor = colors[colorIdx];
            pattern.add(new PatternShape(0, 0, currentType, currentColor));
        }

        missingShape = pattern.get(3);
        
        // Options: more options at higher levels
        options.add(new PatternShape(0, 0, missingShape.type, missingShape.color));
        int maxOptions = Math.min(6, 3 + level / 3);
        while (options.size() < maxOptions) {
            PatternShape wrong = new PatternShape(0, 0, random.nextInt(3), colors[random.nextInt(colors.length)]);
            boolean duplicate = false;
            for (PatternShape o : options) {
                if (o.type == wrong.type && o.color == wrong.color) {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate) options.add(wrong);
        }
        Collections.shuffle(options);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.parseColor("#FAFAFA"));

        canvas.drawText("COMPLETE THE PATTERN", getWidth() / 2f, 80, hudPaint);
        hudPaint.setTextSize(35);
        hudPaint.setTypeface(Typeface.DEFAULT);
        canvas.drawText("Solved: " + solvedRounds + " / " + targetRounds, getWidth() / 2f, 130, hudPaint);
        hudPaint.setTextSize(45);
        hudPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        float startX = getWidth() / 2f - 225;
        float centerY = 400;

        for (int i = 0; i < 4; i++) {
            float x = startX + i * 150;
            if (i < 3) {
                PatternShape s = pattern.get(i);
                s.x = x; s.y = centerY;
                drawShape(canvas, s);
            } else {
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(Color.LTGRAY);
                paint.setStrokeWidth(5);
                canvas.drawRect(x - 60, centerY - 60, x + 60, centerY + 60, paint);
                paint.setStyle(Paint.Style.FILL);
            }
        }

        float optionY = getHeight() - 250;
        float optionSpacing = Math.min(150, (getWidth() - 100) / options.size());
        float optionStartX = getWidth() / 2f - (optionSpacing * (options.size() - 1)) / 2f;
        for (int i = 0; i < options.size(); i++) {
            PatternShape opt = options.get(i);
            opt.x = optionStartX + i * optionSpacing;
            opt.y = optionY;
            drawShape(canvas, opt);
        }
    }

    private void drawShape(Canvas canvas, PatternShape s) {
        paint.setColor(s.color);
        paint.setStyle(Paint.Style.FILL);
        if (s.type == 0) { 
            canvas.drawCircle(s.x, s.y, 55, paint);
        } else if (s.type == 1) { 
            canvas.drawRect(s.x - 55, s.y - 55, s.x + 55, s.y + 55, paint);
        } else { 
            Path p = new Path();
            p.moveTo(s.x, s.y - 65);
            p.lineTo(s.x - 65, s.y + 65);
            p.lineTo(s.x + 65, s.y + 65);
            p.close();
            canvas.drawPath(p, paint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float tx = event.getX();
            float ty = event.getY();
            for (PatternShape option : options) {
                if (Math.abs(tx - option.x) < 80 && Math.abs(ty - option.y) < 80) {
                    if (option.type == missingShape.type && option.color == missingShape.color) {
                        solvedRounds++;
                        if (solvedRounds >= targetRounds) {
                            callback.onComplete(100);
                        } else {
                            generatePattern();
                            invalidate();
                        }
                    } else {
                        // Penalty at higher levels
                        if (level > 5) {
                            solvedRounds = Math.max(0, solvedRounds - 1);
                        }
                        Toast.makeText(getContext(), "Look closely at the sequence!", Toast.LENGTH_SHORT).show();
                        invalidate();
                    }
                    break;
                }
            }
        }
        return true;
    }

    private static class PatternShape {
        float x, y;
        int type, color;
        PatternShape(float x, float y, int type, int color) {
            this.x = x; this.y = y; this.type = type; this.color = color;
        }
    }
}
