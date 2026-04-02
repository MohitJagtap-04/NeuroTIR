package com.example.mindspace;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.util.Random;

public class LetterTraceView extends FrameLayout {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private DrawingView drawingView;
    private final String[] letters = {"A", "B", "C", "D", "E", "F", "G", "S", "M", "P", "T", "R", "K", "L", "H", "N"};
    private String currentLetter;
    private int lettersTraced = 0;
    private final int targetLetters;
    private TextView tvStatus;
    private ProgressBar progressBar;

    public LetterTraceView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        // More letters to trace as level increases
        this.targetLetters = 3 + (level / 2);
        init();
    }

    private void init() {
        setBackgroundColor(Color.parseColor("#FAFAFA"));
        
        tvStatus = new TextView(getContext());
        tvStatus.setTextSize(22);
        tvStatus.setTypeface(null, Typeface.BOLD);
        tvStatus.setTextColor(Color.parseColor("#424242"));
        tvStatus.setGravity(Gravity.CENTER_HORIZONTAL);
        tvStatus.setPadding(0, 40, 0, 0);
        addView(tvStatus);

        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(targetLetters);
        progressBar.setProgress(0);
        LayoutParams progressParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        progressParams.setMargins(100, 110, 100, 0);
        addView(progressBar, progressParams);

        drawingView = new DrawingView(getContext());
        addView(drawingView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        Button btnDone = new Button(getContext());
        btnDone.setText("FINISHED TRACING");
        btnDone.setBackgroundResource(R.drawable.btn_gradient);
        btnDone.setTextColor(Color.WHITE);
        btnDone.setTypeface(null, Typeface.BOLD);
        LayoutParams params = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        params.bottomMargin = 80;
        btnDone.setLayoutParams(params);
        btnDone.setOnClickListener(v -> checkTrace());
        addView(btnDone);

        nextLetter();
    }

    private void nextLetter() {
        // Higher levels might pick more complex letters if we categorize them, 
        // but for now just picking from the list.
        currentLetter = letters[new Random().nextInt(Math.min(letters.length, 5 + level))];
        drawingView.clear();
        tvStatus.setText("Trace the letter: " + currentLetter);
        progressBar.setProgress(lettersTraced);
    }

    private void checkTrace() {
        lettersTraced++;
        if (lettersTraced >= targetLetters) {
            progressBar.setProgress(targetLetters);
            tvStatus.setText("Awesome Writing!");
            postDelayed(() -> callback.onComplete(100), 800);
        } else {
            nextLetter();
        }
    }

    private class DrawingView extends View {
        private final Paint tracePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint guidePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        public DrawingView(Context context) {
            super(context);
            tracePaint.setColor(Color.parseColor("#EC407A"));
            tracePaint.setStyle(Paint.Style.STROKE);
            tracePaint.setStrokeJoin(Paint.Join.ROUND);
            tracePaint.setStrokeCap(Paint.Cap.ROUND);
            // Trace width could get thinner at higher levels for precision?
            tracePaint.setStrokeWidth(Math.max(15, 40 - level * 2));
            tracePaint.setShadowLayer(5, 0, 3, Color.LTGRAY);
            setLayerType(LAYER_TYPE_SOFTWARE, null);

            guidePaint.setColor(Color.parseColor("#E0E0E0"));
            guidePaint.setTextSize(750);
            guidePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            guidePaint.setTextAlign(Paint.Align.CENTER);
        }

        public void clear() {
            path.reset();
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawText(currentLetter, getWidth() / 2f, getHeight() / 2f + 250, guidePaint);
            canvas.drawPath(path, tracePaint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            float x = event.getX();
            float y = event.getY();
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    path.moveTo(x, y);
                    break;
                case MotionEvent.ACTION_MOVE:
                    path.lineTo(x, y);
                    break;
            }
            invalidate();
            return true;
        }
    }
}
