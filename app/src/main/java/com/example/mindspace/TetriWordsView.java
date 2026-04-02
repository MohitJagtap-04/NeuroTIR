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
import java.util.List;
import java.util.Random;

public class TetriWordsView extends View {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private final List<WordBlock> blocks = new ArrayList<>();
    private final List<TargetSlot> targets = new ArrayList<>();
    private final Paint blockPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint slotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hudPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private WordBlock selectedBlock = null;
    private float offsetX, offsetY;
    private int completedCount = 0;

    public TetriWordsView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        
        hudPaint.setColor(Color.BLACK);
        hudPaint.setTextSize(45);
        hudPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        hudPaint.setTextAlign(Paint.Align.CENTER);

        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(35);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.setTextAlign(Paint.Align.CENTER);

        blockPaint.setShadowLayer(8, 0, 4, Color.LTGRAY);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        setupLevel();
    }

    private void setupLevel() {
        blocks.clear();
        targets.clear();
        completedCount = 0;
        
        String[] pool = {"GALAXY", "PLANET", "ROCKET", "STAR", "COMET", "MOON", "ORBIT", "SOLAR", "SPACE", "NEBULA", "COSMOS", "METEOR", "ASTEROID", "VOID"};
        // Increase number of blocks with level
        int count = Math.min(pool.length, 3 + level / 2);
        
        java.util.List<String> selectedWords = new ArrayList<>();
        while(selectedWords.size() < count) {
            String word = pool[random.nextInt(pool.length)];
            if(!selectedWords.contains(word)) selectedWords.add(word);
        }

        for (int i = 0; i < count; i++) {
            String word = selectedWords.get(i);
            float width = word.length() * 30 + 60;
            float height = 80;
            
            // Random target positions but somewhat ordered
            float targetX = 50 + random.nextInt(Math.max(1, getWidth() - (int)width - 100));
            float targetY = 200 + i * 100;
            targets.add(new TargetSlot(new RectF(targetX, targetY, targetX + width, targetY + height), word));
            
            float blockX = 50 + random.nextInt(Math.max(1, getWidth() - (int)width - 50));
            float blockY = getHeight() - 350 - (random.nextInt(Math.max(1, (int)getHeight() / 3)));
            blocks.add(new WordBlock(word, blockX, blockY, width, height));
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.parseColor("#F5F5F5"));

        canvas.drawText("SPATIAL WORD PUZZLE - LEVEL " + level, getWidth() / 2f, 80, hudPaint);
        hudPaint.setTextSize(35);
        hudPaint.setTypeface(Typeface.DEFAULT);
        canvas.drawText("Drag blocks to matching slots!", getWidth() / 2f, 130, hudPaint);
        hudPaint.setTextSize(45);
        hudPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        // Draw slots
        slotPaint.setStyle(Paint.Style.STROKE);
        slotPaint.setStrokeWidth(4);
        slotPaint.setColor(Color.LTGRAY);
        for (TargetSlot slot : targets) {
            canvas.drawRoundRect(slot.rect, 15, 15, slotPaint);
            Paint hintPaint = new Paint(textPaint);
            hintPaint.setColor(Color.LTGRAY);
            canvas.drawText(slot.word, slot.rect.centerX(), slot.rect.centerY() + 12, hintPaint);
        }

        // Draw blocks
        blockPaint.setStyle(Paint.Style.FILL);
        for (WordBlock block : blocks) {
            blockPaint.setColor(block.isSnapped ? Color.parseColor("#4CAF50") : Color.parseColor("#00BCD4"));
            canvas.drawRoundRect(block.rect, 15, 15, blockPaint);
            canvas.drawText(block.text, block.rect.centerX(), block.rect.centerY() + 12, textPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                for (int i = blocks.size() - 1; i >= 0; i--) {
                    WordBlock block = blocks.get(i);
                    if (block.rect.contains(x, y) && !block.isSnapped) {
                        selectedBlock = block;
                        offsetX = x - block.rect.left;
                        offsetY = y - block.rect.top;
                        blocks.remove(i);
                        blocks.add(selectedBlock); // Move to top
                        break;
                    }
                }
                break;
            case MotionEvent.ACTION_MOVE:
                if (selectedBlock != null) {
                    float w = selectedBlock.rect.width();
                    float h = selectedBlock.rect.height();
                    selectedBlock.rect.set(x - offsetX, y - offsetY, x - offsetX + w, y - offsetY + h);
                    invalidate();
                }
                break;
            case MotionEvent.ACTION_UP:
                if (selectedBlock != null) {
                    checkSnap(selectedBlock);
                    selectedBlock = null;
                    invalidate();
                }
                break;
        }
        return true;
    }

    private void checkSnap(WordBlock block) {
        for (TargetSlot slot : targets) {
            if (slot.word.equals(block.text)) {
                float dist = (float) Math.sqrt(Math.pow(block.rect.left - slot.rect.left, 2) + Math.pow(block.rect.top - slot.rect.top, 2));
                // Snapping distance gets stricter at higher levels?
                float snapDist = Math.max(30, 100 - level * 5);
                if (dist < snapDist) {
                    block.rect.set(slot.rect);
                    block.isSnapped = true;
                    completedCount++;
                    if (completedCount == targets.size()) {
                        postDelayed(() -> callback.onComplete(100), 500);
                    }
                    return;
                }
            }
        }
    }

    private static class WordBlock {
        String text;
        RectF rect;
        boolean isSnapped = false;
        WordBlock(String text, float x, float y, float w, float h) {
            this.text = text;
            this.rect = new RectF(x, y, x + w, y + h);
        }
    }

    private static class TargetSlot {
        RectF rect;
        String word;
        TargetSlot(RectF rect, String word) { this.rect = rect; this.word = word; }
    }
}
