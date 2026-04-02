package com.example.mindspace;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public class MazeMasterPlannerView extends LinearLayout {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private final int gridSize;
    private int playerX = 0, playerY = 0;
    private final int targetX, targetY;
    private final List<String> plan = new ArrayList<>();
    private TextView tvPlan, tvStatus;
    private MazeCanvas mazeCanvas;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isExecuting = false;

    public MazeMasterPlannerView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        // Grid size increases with level
        this.gridSize = Math.min(10, 4 + level / 2);
        this.targetX = gridSize - 1;
        this.targetY = gridSize - 1;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setPadding(40, 40, 40, 40);
        init();
    }

    private void init() {
        tvStatus = new TextView(getContext());
        tvStatus.setText("PLAN YOUR ROUTE");
        tvStatus.setTextSize(22);
        tvStatus.setTypeface(null, Typeface.BOLD);
        tvStatus.setGravity(Gravity.CENTER);
        tvStatus.setPadding(0, 0, 0, 20);
        addView(tvStatus);

        mazeCanvas = new MazeCanvas(getContext());
        LayoutParams canvasParams = new LayoutParams(700, 700);
        canvasParams.gravity = Gravity.CENTER;
        mazeCanvas.setLayoutParams(canvasParams);
        addView(mazeCanvas);

        tvPlan = new TextView(getContext());
        tvPlan.setPadding(0, 30, 0, 30);
        tvPlan.setText("Path: [Empty]");
        tvPlan.setTextSize(16);
        tvPlan.setTextColor(Color.DKGRAY);
        tvPlan.setGravity(Gravity.CENTER);
        addView(tvPlan);

        GridLayout controls = new GridLayout(getContext());
        controls.setColumnCount(3);
        controls.setRowCount(2);
        controls.setPadding(20, 20, 20, 20);
        
        String[] directions = {"UP", "DOWN", "LEFT", "RIGHT", "CLEAR", "GO!"};
        for (String dir : directions) {
            Button btn = new Button(getContext());
            btn.setText(dir);
            btn.setBackgroundResource(R.drawable.bg_pill);
            if (dir.equals("GO!")) btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            if (dir.equals("CLEAR")) btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#F44336")));
            
            btn.setOnClickListener(v -> handleAction(dir));
            controls.addView(btn);
        }
        addView(controls);
    }

    private void handleAction(String action) {
        if (isExecuting) return;
        if (action.equals("CLEAR")) {
            plan.clear();
            tvPlan.setText("Path: [Empty]");
        } else if (action.equals("GO!")) {
            if (plan.isEmpty()) return;
            executePlan();
        } else {
            // Max steps limit
            if (plan.size() < 30) {
                plan.add(action);
                updatePlanText();
            }
        }
    }

    private void updatePlanText() {
        StringBuilder sb = new StringBuilder("Path: ");
        for (int i = 0; i < plan.size(); i++) {
            sb.append(plan.get(i).substring(0, 1));
            if (i < plan.size() - 1) sb.append(" -> ");
        }
        tvPlan.setText(sb.toString());
    }

    private void executePlan() {
        isExecuting = true;
        tvStatus.setText("EXECUTING...");
        executeStep(0, playerX, playerY);
    }

    private void executeStep(int stepIndex, int curX, int curY) {
        if (stepIndex >= plan.size()) {
            finishExecution(curX, curY);
            return;
        }

        String move = plan.get(stepIndex);
        int nextX = curX, nextY = curY;
        if (move.equals("UP")) nextY--;
        else if (move.equals("DOWN")) nextY++;
        else if (move.equals("LEFT")) nextX--;
        else if (move.equals("RIGHT")) nextX++;

        if (nextX < 0 || nextX >= gridSize || nextY < 0 || nextY >= gridSize) {
            Toast.makeText(getContext(), "Oops! Hit a wall.", Toast.LENGTH_SHORT).show();
            resetMaze();
            return;
        }

        final int finalX = nextX;
        final int finalY = nextY;
        // Execution speed could be faster?
        handler.postDelayed(() -> {
            playerX = finalX;
            playerY = finalY;
            mazeCanvas.invalidate();
            executeStep(stepIndex + 1, finalX, finalY);
        }, 400);
    }

    private void finishExecution(int curX, int curY) {
        if (curX == targetX && curY == targetY) {
            tvStatus.setText("GOAL REACHED!");
            handler.postDelayed(() -> callback.onComplete(100), 1000);
        } else {
            Toast.makeText(getContext(), "Target missed! Need to plan better.", Toast.LENGTH_SHORT).show();
            resetMaze();
        }
    }

    private void resetMaze() {
        playerX = 0;
        playerY = 0;
        plan.clear();
        tvPlan.setText("Path: [Empty]");
        tvStatus.setText("PLAN YOUR ROUTE");
        isExecuting = false;
        mazeCanvas.invalidate();
    }

    private class MazeCanvas extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        public MazeCanvas(Context context) {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cellW = getWidth() / (float)gridSize;
            float cellH = getHeight() / (float)gridSize;

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            paint.setColor(Color.LTGRAY);
            for (int i = 0; i <= gridSize; i++) {
                canvas.drawLine(i * cellW, 0, i * cellW, getHeight(), paint);
                canvas.drawLine(0, i * cellH, getWidth(), i * cellH, paint);
            }

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.parseColor("#FF5252"));
            canvas.drawRect(targetX * cellW + 10, targetY * cellH + 10, (targetX + 1) * cellW - 10, (targetY + 1) * cellH - 10, paint);
            
            paint.setColor(Color.parseColor("#2979FF"));
            canvas.drawCircle(playerX * cellW + cellW/2f, playerY * cellH + cellH/2f, cellW/2f - 15, paint);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacksAndMessages(null);
    }
}
