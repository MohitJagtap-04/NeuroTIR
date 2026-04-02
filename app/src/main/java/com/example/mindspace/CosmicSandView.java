package com.example.mindspace;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CosmicSandView extends FrameLayout {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private SandDrawingView sandDrawingView;
    private final int[] cosmicColors = {
        Color.parseColor("#00E5FF"), // Cyan
        Color.parseColor("#FF4081"), // Pink
        Color.parseColor("#EA80FC"), // Purple
        Color.parseColor("#B2FF59"), // Lime
        Color.parseColor("#FFD740"), // Amber
        Color.parseColor("#FF5722"), // Deep Orange
        Color.parseColor("#7C4DFF"), // Deep Purple
        Color.parseColor("#64FFDA")  // Teal
    };
    private int currentColorIndex = 0;

    public CosmicSandView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        init();
    }

    private void init() {
        sandDrawingView = new SandDrawingView(getContext());
        addView(sandDrawingView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        LinearLayout topBar = new LinearLayout(getContext());
        topBar.setOrientation(LinearLayout.VERTICAL);
        topBar.setGravity(Gravity.CENTER);
        topBar.setPadding(0, 40, 0, 0);
        
        TextView tvHint = new TextView(getContext());
        tvHint.setText("Sensory Play: Draw with cosmic sand (Lvl " + level + ")");
        tvHint.setTextColor(Color.WHITE);
        tvHint.setTextSize(18);
        topBar.addView(tvHint);
        
        addView(topBar);

        LinearLayout controls = new LinearLayout(getContext());
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER);
        LayoutParams controlParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        controlParams.gravity = Gravity.BOTTOM;
        controlParams.bottomMargin = 80;
        controls.setLayoutParams(controlParams);

        Button btnColor = new Button(getContext());
        btnColor.setText("CHANGE COLOR");
        btnColor.setBackgroundResource(R.drawable.bg_pill);
        btnColor.setTextColor(Color.WHITE);
        btnColor.setOnClickListener(v -> {
            currentColorIndex = (currentColorIndex + 1) % Math.min(cosmicColors.length, 3 + level);
            sandDrawingView.setPaintColor(cosmicColors[currentColorIndex]);
        });
        
        Button btnDone = new Button(getContext());
        btnDone.setText("I'M RELAXED");
        btnDone.setBackgroundResource(R.drawable.btn_gradient);
        btnDone.setTextColor(Color.WHITE);
        btnDone.setOnClickListener(v -> callback.onComplete(100));

        LayoutParams buttonParams = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        buttonParams.setMargins(20, 0, 20, 0);
        btnColor.setLayoutParams(buttonParams);
        btnDone.setLayoutParams(buttonParams);

        controls.addView(btnColor);
        controls.addView(btnDone);
        addView(controls);
    }

    private class SandDrawingView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final List<Particle> particles = new ArrayList<>();
        private final Random random = new Random();

        public SandDrawingView(Context context) {
            super(context);
            paint.setColor(cosmicColors[0]);
            paint.setStyle(Paint.Style.FILL);
        }

        public void setPaintColor(int color) {
            paint.setColor(color);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_MOVE || event.getAction() == MotionEvent.ACTION_DOWN) {
                // More particles as level increases
                int count = 5 + level;
                for (int i = 0; i < count; i++) {
                    particles.add(new Particle(event.getX(), event.getY(), paint.getColor()));
                }
            }
            return true;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(Color.parseColor("#0A001F")); 
            
            for (int i = particles.size() - 1; i >= 0; i--) {
                Particle p = particles.get(i);
                p.update();
                paint.setColor(p.color);
                paint.setAlpha(p.alpha);
                canvas.drawCircle(p.x, p.y, p.size, paint);
                if (p.alpha <= 0) {
                    particles.remove(i);
                }
            }
            invalidate();
        }

        private class Particle {
            float x, y, size, vx, vy;
            int alpha = 255;
            final int color;

            Particle(float x, float y, int color) {
                this.x = x + random.nextInt(60) - 30;
                this.y = y + random.nextInt(60) - 30;
                // Particles get smaller or more varied as level increases?
                this.size = random.nextFloat() * (12 + level) + 4;
                this.vx = random.nextFloat() * 4 - 2;
                this.vy = random.nextFloat() * 4 - 1; 
                this.color = color;
            }

            void update() {
                x += vx;
                y += vy;
                // Fade out speed can vary
                alpha -= Math.max(2, 5 - level/3);
                if (alpha < 0) alpha = 0;
            }
        }
    }
}
