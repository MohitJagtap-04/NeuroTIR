package com.example.mindspace;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MindMapMakerView extends FrameLayout {
    private int level;
    private BaseGameActivity.GameCallback callback;
    private List<Node> nodes = new ArrayList<>();
    private List<TargetZone> targets = new ArrayList<>();
    private Node selectedNode = null;
    private Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint nodePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint targetPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private DrawingView drawingView;
    private TextView tvCaseDescription, tvFeedback;
    private Case currentCase;

    public MindMapMakerView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        init();
    }

    private void init() {
        setBackgroundColor(Color.parseColor("#F0F4F8"));
        linePaint.setColor(Color.parseColor("#B0BEC5"));
        linePaint.setStrokeWidth(6);
        
        targetPaint.setColor(Color.parseColor("#CFD8DC"));
        targetPaint.setStyle(Paint.Style.STROKE);
        targetPaint.setStrokeWidth(5);
        targetPaint.setPathEffect(new android.graphics.DashPathEffect(new float[]{15, 15}, 0));

        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(28);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextAlign(Paint.Align.CENTER);

        tvCaseDescription = new TextView(getContext());
        tvCaseDescription.setTextSize(16);
        tvCaseDescription.setTextColor(Color.parseColor("#37474F"));
        tvCaseDescription.setGravity(Gravity.CENTER);
        tvCaseDescription.setPadding(50, 40, 50, 0);
        addView(tvCaseDescription);

        tvFeedback = new TextView(getContext());
        tvFeedback.setText("");
        tvFeedback.setTextSize(18);
        tvFeedback.setGravity(Gravity.CENTER);
        LayoutParams fbParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        fbParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        fbParams.bottomMargin = 220;
        tvFeedback.setLayoutParams(fbParams);
        addView(tvFeedback);

        setupLevel();

        drawingView = new DrawingView(getContext());
        addView(drawingView);

        Button btnCheck = new Button(getContext());
        btnCheck.setText("SOLVE CASE");
        btnCheck.setBackgroundResource(R.drawable.btn_gradient);
        btnCheck.setTextColor(Color.WHITE);
        btnCheck.setPadding(50, 20, 50, 20);
        LayoutParams btnParams = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        btnParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        btnParams.bottomMargin = 60;
        btnCheck.setLayoutParams(btnParams);
        btnCheck.setOnClickListener(v -> solveCase());
        addView(btnCheck);
    }

    private void setupLevel() {
        nodes.clear();
        targets.clear();
        currentCase = getCaseForLevel(level);
        tvCaseDescription.setText("MISSION: " + currentCase.description);

        float centerX = 540; 
        float centerY = 550;

        // The Case Node (Fixed Center)
        Node caseNode = new Node(currentCase.title, centerX, centerY);
        caseNode.isFixed = true;
        caseNode.color = Color.parseColor("#263238"); // Darker for the mystery
        nodes.add(caseNode);

        Random rand = new Random();
        int correctCount = 0;
        for (Evidence ev : currentCase.evidences) {
            if (ev.isCorrect) correctCount++;
        }

        // Create target zones for correct evidence
        for (int i = 0; i < correctCount; i++) {
            float angle = (float) (i * 2 * Math.PI / correctCount);
            float radius = 320;
            float tx = centerX + (float)(radius * Math.cos(angle));
            float ty = centerY + (float)(radius * Math.sin(angle));
            targets.add(new TargetZone(tx, ty));
        }

        // Create Evidence Nodes at the bottom
        for (Evidence ev : currentCase.evidences) {
            float sx = 150 + rand.nextInt(750);
            float sy = 1100 + rand.nextInt(450);
            Node n = new Node(ev.text, sx, sy);
            n.isEvidence = true;
            n.isCorrectEvidence = ev.isCorrect;
            n.color = Color.parseColor("#546E7A");
            nodes.add(n);
        }
    }

    private void solveCase() {
        int correctlyPlaced = 0;
        int incorrectlyPlaced = 0;
        int totalCorrectNeeded = targets.size();

        for (int i = 1; i < nodes.size(); i++) {
            Node n = nodes.get(i);
            boolean inZone = false;
            for (TargetZone t : targets) {
                if (Math.sqrt(Math.pow(n.x - t.x, 2) + Math.pow(n.y - t.y, 2)) < 110) {
                    inZone = true;
                    break;
                }
            }

            if (inZone) {
                if (n.isCorrectEvidence) correctlyPlaced++;
                else incorrectlyPlaced++;
            }
        }

        if (correctlyPlaced == totalCorrectNeeded && incorrectlyPlaced == 0) {
            tvFeedback.setText("CASE SOLVED! Your logical deduction is flawless.");
            tvFeedback.setTextColor(Color.parseColor("#2E7D32"));
            postDelayed(() -> callback.onComplete(100), 1500);
        } else if (incorrectlyPlaced > 0) {
            tvFeedback.setText("DANGER: Red herring detected! Some evidence is misleading.");
            tvFeedback.setTextColor(Color.RED);
        } else {
            tvFeedback.setText("INCOMPLETE: Missing key evidence to solve the mystery.");
            tvFeedback.setTextColor(Color.parseColor("#FF8F00"));
        }
    }

    private class DrawingView extends View {
        public DrawingView(Context context) { super(context); }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            
            for (TargetZone t : targets) {
                canvas.drawCircle(t.x, t.y, 100, targetPaint);
            }

            Node root = nodes.get(0);
            for (int i = 1; i < nodes.size(); i++) {
                Node n = nodes.get(i);
                // Only draw line if close to center or in a target zone to simulate 'linking'
                boolean isLinked = false;
                for(TargetZone t : targets) {
                    if (Math.sqrt(Math.pow(n.x - t.x, 2) + Math.pow(n.y - t.y, 2)) < 110) {
                        isLinked = true;
                        canvas.drawLine(root.x, root.y, t.x, t.y, linePaint);
                        break;
                    }
                }
            }

            for (Node n : nodes) {
                nodePaint.setColor(n.color);
                nodePaint.setShadowLayer(10, 0, 5, Color.parseColor("#90A4AE"));
                canvas.drawCircle(n.x, n.y, 95, nodePaint);
                
                // Text wrapping helper
                String text = n.text;
                if (text.length() > 10) {
                    String[] words = text.split(" ");
                    if (words.length > 1) {
                        canvas.drawText(words[0], n.x, n.y - 5, textPaint);
                        canvas.drawText(words[1], n.x, n.y + 30, textPaint);
                    } else {
                        canvas.drawText(text, n.x, n.y + 10, textPaint);
                    }
                } else {
                    canvas.drawText(text, n.x, n.y + 10, textPaint);
                }
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            float x = event.getX();
            float y = event.getY();
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    for (int i = nodes.size() - 1; i >= 0; i--) {
                        Node n = nodes.get(i);
                        if (!n.isFixed && Math.sqrt(Math.pow(x - n.x, 2) + Math.pow(y - n.y, 2)) < 95) {
                            selectedNode = n;
                            break;
                        }
                    }
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (selectedNode != null) {
                        selectedNode.x = x;
                        selectedNode.y = y;
                        invalidate();
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    selectedNode = null;
                    break;
            }
            return true;
        }
    }

    private static class Node {
        float x, y;
        String text;
        boolean isFixed = false;
        boolean isEvidence = false;
        boolean isCorrectEvidence = false;
        int color;
        Node(String text, float x, float y) { this.text = text; this.x = x; this.y = y; }
    }

    private static class TargetZone {
        float x, y;
        TargetZone(float x, float y) { this.x = x; this.y = y; }
    }

    private static class Evidence {
        String text;
        boolean isCorrect;
        Evidence(String text, boolean isCorrect) { this.text = text; this.isCorrect = isCorrect; }
    }

    private static class Case {
        String title, description;
        List<Evidence> evidences = new ArrayList<>();
        Case(String title, String description) { this.title = title; this.description = description; }
        void add(String text, boolean isCorrect) { evidences.add(new Evidence(text, isCorrect)); }
    }

    private Case getCaseForLevel(int level) {
        Case c;
        switch (level) {
            case 1:
                c = new Case("Cookie Jar", "Find the culprit who ate the last cookie!");
                c.add("Crumbs", true);
                c.add("Milk Glass", true);
                c.add("Wet Paint", false);
                break;
            case 2:
                c = new Case("The Loft", "Who entered the restricted lab last night?");
                c.add("ID Card", true);
                c.add("Log Book", true);
                c.add("Coffee Mug", false);
                c.add("Muddy Shoes", true);
                break;
            case 3:
                c = new Case("Gold Heist", "Track the getaway vehicle from the vault.");
                c.add("Tire Marks", true);
                c.add("GPS Data", true);
                c.add("Old Map", false);
                c.add("Broken Gate", true);
                c.add("CCTV Blur", true);
                break;
            default:
                c = new Case("The Ghost", "Level " + level + ": solve the ultimate logic puzzle.");
                c.add("Evidence A", true);
                c.add("Evidence B", true);
                c.add("Red Herring", false);
                c.add("Evidence C", true);
                c.add("False Lead", false);
                c.add("Evidence D", true);
                break;
        }
        return c;
    }
}
