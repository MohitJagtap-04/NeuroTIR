package com.example.mindspace;

import android.content.ClipData;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class WordBuilderView extends LinearLayout {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private final String[][] puzzles = {
        {"happy", "un", "ness"},
        {"connect", "dis", "ion"},
        {"play", "re", "ful"},
        {"act", "inter", "ive"},
        {"friend", "un", "ly"},
        {"read", "pre", "ing"},
        {"view", "pre", "er"},
        {"build", "re", "ing"},
        {"match", "mis", "ed"},
        {"sense", "non", "ical"},
        {"form", "trans", "ation"},
        {"comfort", "dis", "able"},
        {"agree", "dis", "ment"},
        {"like", "un", "able"},
        {"courage", "en", "ment"}
    };
    private int solvedCount = 0;
    private final int targetCount;
    private TextView tvStatus, tvInstruction;
    private LinearLayout slotsContainer, choicesContainer;
    private ProgressBar progressBar;

    public WordBuilderView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        // Increase target count with level
        this.targetCount = 3 + level / 2;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setPadding(40, 40, 40, 40);
        init();
    }

    private void init() {
        tvStatus = new TextView(getContext());
        tvStatus.setTextSize(16);
        tvStatus.setTextColor(Color.GRAY);
        tvStatus.setPadding(0, 0, 0, 20);
        addView(tvStatus);

        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(targetCount);
        progressBar.setProgress(0);
        LayoutParams progressParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        progressParams.setMargins(60, 0, 60, 40);
        addView(progressBar, progressParams);

        tvInstruction = new TextView(getContext());
        tvInstruction.setText("Build the word by adding prefix and suffix!");
        tvInstruction.setTextSize(20);
        tvInstruction.setTypeface(null, Typeface.BOLD);
        tvInstruction.setGravity(Gravity.CENTER);
        tvInstruction.setPadding(0, 20, 0, 80);
        addView(tvInstruction);

        slotsContainer = new LinearLayout(getContext());
        slotsContainer.setOrientation(HORIZONTAL);
        slotsContainer.setGravity(Gravity.CENTER);
        slotsContainer.setPadding(0, 0, 0, 100);
        addView(slotsContainer);

        choicesContainer = new LinearLayout(getContext());
        choicesContainer.setOrientation(HORIZONTAL);
        choicesContainer.setGravity(Gravity.CENTER);
        choicesContainer.setPadding(0, 40, 0, 0);
        addView(choicesContainer);

        nextPuzzle();
    }

    private void nextPuzzle() {
        slotsContainer.removeAllViews();
        choicesContainer.removeAllViews();
        String[] puzzle = puzzles[new Random().nextInt(puzzles.length)];

        tvStatus.setText("Solved: " + solvedCount + " / " + targetCount);
        progressBar.setProgress(solvedCount);

        addSlot(puzzle[1], "Prefix"); 
        
        TextView tvRoot = new TextView(getContext());
        tvRoot.setText(puzzle[0].toUpperCase());
        tvRoot.setTextSize(28);
        tvRoot.setTypeface(null, Typeface.BOLD);
        tvRoot.setPadding(30, 20, 30, 20);
        tvRoot.setTextColor(Color.parseColor("#3F51B5"));
        slotsContainer.addView(tvRoot);

        addSlot(puzzle[2], "Suffix");

        List<String> choices = new ArrayList<>();
        choices.add(puzzle[1]);
        choices.add(puzzle[2]);
        String[] extra = {"pre", "ing", "ed", "ly", "mis", "non", "able", "ment", "re", "dis", "un", "tion"};
        // More distractors at higher levels
        int distractorsCount = Math.min(6, 2 + level / 2);
        while (choices.size() < distractorsCount) {
            String s = extra[new Random().nextInt(extra.length)];
            if (!choices.contains(s)) choices.add(s);
        }
        Collections.shuffle(choices);

        for (String s : choices) {
            TextView choice = new TextView(getContext());
            choice.setText(s);
            choice.setPadding(40, 25, 40, 25);
            choice.setBackgroundResource(R.drawable.bg_pill);
            choice.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#4FC3F7")));
            choice.setTextColor(Color.WHITE);
            choice.setTypeface(null, Typeface.BOLD);
            LayoutParams params = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            params.setMargins(15, 15, 15, 15);
            choice.setLayoutParams(params);
            
            choice.setOnLongClickListener(v -> {
                ClipData data = ClipData.newPlainText("part", s);
                DragShadowBuilder shadowBuilder = new View.DragShadowBuilder(v);
                v.startDragAndDrop(data, shadowBuilder, v, 0);
                v.setVisibility(INVISIBLE);
                return true;
            });
            choicesContainer.addView(choice);
        }
    }

    private void addSlot(String tag, String hint) {
        TextView slot = new TextView(getContext());
        slot.setText(hint);
        slot.setTag(tag);
        slot.setBackgroundResource(R.drawable.bg_card_white);
        slot.setPadding(30, 30, 30, 30);
        slot.setGravity(Gravity.CENTER);
        slot.setTextColor(Color.LTGRAY);
        slot.setTextSize(14);
        LayoutParams params = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        params.setMargins(15, 0, 15, 0);
        slot.setLayoutParams(params);
        slot.setOnDragListener(new SlotDragListener());
        slotsContainer.addView(slot);
    }

    private class SlotDragListener implements OnDragListener {
        @Override
        public boolean onDrag(View v, DragEvent event) {
            TextView slot = (TextView) v;
            switch (event.getAction()) {
                case DragEvent.ACTION_DRAG_ENTERED:
                    v.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#E1F5FE")));
                    break;
                case DragEvent.ACTION_DRAG_EXITED:
                    v.setBackgroundTintList(null);
                    break;
                case DragEvent.ACTION_DROP:
                    TextView dropped = (TextView) event.getLocalState();
                    String droppedText = event.getClipData().getItemAt(0).getText().toString();
                    if (slot.getTag().equals(droppedText)) {
                        slot.setText(droppedText.toUpperCase());
                        slot.setTextColor(Color.parseColor("#2E7D32"));
                        slot.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#C8E6C9")));
                        if (dropped != null) dropped.setVisibility(GONE);
                        checkWin();
                    } else {
                        if (dropped != null) dropped.setVisibility(VISIBLE);
                        v.setBackgroundTintList(null);
                        Toast.makeText(getContext(), "That doesn't go there!", Toast.LENGTH_SHORT).show();
                    }
                    break;
                case DragEvent.ACTION_DRAG_ENDED:
                    View view = (View) event.getLocalState();
                    if (!event.getResult() && view != null) {
                        view.setVisibility(VISIBLE);
                    }
                    break;
            }
            return true;
        }
    }

    private void checkWin() {
        int filled = 0;
        for (int i = 0; i < slotsContainer.getChildCount(); i++) {
            View child = slotsContainer.getChildAt(i);
            if (child.getTag() != null) {
                String text = ((TextView)child).getText().toString();
                if (!text.equals("Prefix") && !text.equals("Suffix")) {
                    filled++;
                }
            }
        }
        if (filled == 2) {
            solvedCount++;
            if (solvedCount >= targetCount) {
                progressBar.setProgress(targetCount);
                tvInstruction.setText("Word Complete!");
                postDelayed(() -> callback.onComplete(100), 1000);
            } else {
                postDelayed(this::nextPuzzle, 800);
            }
        }
    }
}
