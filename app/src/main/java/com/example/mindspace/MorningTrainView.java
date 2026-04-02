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

public class MorningTrainView extends LinearLayout {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private final String[] routineSteps = {
        "Wake up", "Brush Teeth", "Get Dressed", "Eat Breakfast", "Go to School", 
        "Pack Bag", "Wash Face", "Comb Hair", "Put on Shoes", "Check Schedule",
        "Make Bed", "Pack Lunch", "Take Vitamins", "Say Goodbye"
    };
    private final List<String> currentSteps = new ArrayList<>();
    private LinearLayout slotsContainer, choicesContainer;
    private int completedSteps = 0;

    public MorningTrainView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setPadding(40, 40, 40, 40);
        init();
    }

    private void init() {
        TextView instruction = new TextView(getContext());
        instruction.setText("Order your morning routine!");
        instruction.setTextSize(22);
        instruction.setTypeface(null, Typeface.BOLD);
        instruction.setPadding(0, 20, 0, 10);
        instruction.setGravity(Gravity.CENTER);
        addView(instruction);

        TextView subInstruction = new TextView(getContext());
        subInstruction.setText("Long press a pill and drag it to the correct step.");
        subInstruction.setTextSize(14);
        subInstruction.setPadding(0, 0, 0, 40);
        subInstruction.setGravity(Gravity.CENTER);
        addView(subInstruction);

        slotsContainer = new LinearLayout(getContext());
        slotsContainer.setOrientation(VERTICAL);
        slotsContainer.setGravity(Gravity.CENTER);
        addView(slotsContainer);

        choicesContainer = new LinearLayout(getContext());
        choicesContainer.setOrientation(HORIZONTAL);
        choicesContainer.setGravity(Gravity.CENTER);
        choicesContainer.setPadding(0, 60, 0, 0);
        // Ensure it wraps if there are many choices
        choicesContainer.setDividerDrawable(null);
        addView(choicesContainer);

        setupLevel();
    }

    private void setupLevel() {
        slotsContainer.removeAllViews();
        choicesContainer.removeAllViews();
        currentSteps.clear();
        completedSteps = 0;

        // More steps as level increases
        int stepsCount = Math.min(routineSteps.length, 3 + (level / 2));
        for (int i = 0; i < stepsCount; i++) {
            currentSteps.add(routineSteps[i]);
            
            LinearLayout slotRow = new LinearLayout(getContext());
            slotRow.setOrientation(HORIZONTAL);
            slotRow.setGravity(Gravity.CENTER_VERTICAL);
            slotRow.setPadding(20, 15, 20, 15);
            
            TextView stepNum = new TextView(getContext());
            stepNum.setText((i + 1) + ".");
            stepNum.setTextSize(20);
            stepNum.setPadding(0, 0, 20, 0);
            slotRow.addView(stepNum);

            TextView slot = new TextView(getContext());
            slot.setText("_________");
            slot.setTag(routineSteps[i]);
            slot.setBackgroundResource(R.drawable.bg_card_white);
            slot.setPadding(40, 30, 40, 30);
            slot.setGravity(Gravity.CENTER);
            slot.setTextSize(16);
            LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            slot.setLayoutParams(params);
            slot.setOnDragListener(new StepDragListener());
            slotRow.addView(slot);

            slotsContainer.addView(slotRow);
        }

        List<String> shuffled = new ArrayList<>(currentSteps);
        Collections.shuffle(shuffled);

        for (String step : shuffled) {
            TextView choice = new TextView(getContext());
            choice.setText(step);
            choice.setPadding(35, 20, 35, 20);
            choice.setBackgroundResource(R.drawable.bg_pill);
            choice.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#4FC3F7")));
            choice.setTextColor(Color.WHITE);
            choice.setTextSize(14);
            choice.setTypeface(null, Typeface.BOLD);
            LayoutParams params = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            params.setMargins(10, 10, 10, 10);
            choice.setLayoutParams(params);
            
            choice.setOnLongClickListener(v -> {
                ClipData data = ClipData.newPlainText("step", choice.getText().toString());
                DragShadowBuilder shadowBuilder = new View.DragShadowBuilder(v);
                v.startDragAndDrop(data, shadowBuilder, v, 0);
                v.setVisibility(INVISIBLE);
                return true;
            });
            choicesContainer.addView(choice);
        }
    }

    private class StepDragListener implements OnDragListener {
        @Override
        public boolean onDrag(View v, DragEvent event) {
            int action = event.getAction();
            switch (action) {
                case DragEvent.ACTION_DRAG_ENTERED:
                    v.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#E1F5FE")));
                    break;
                case DragEvent.ACTION_DRAG_EXITED:
                    v.setBackgroundTintList(null);
                    break;
                case DragEvent.ACTION_DROP:
                    TextView slot = (TextView) v;
                    String droppedText = event.getClipData().getItemAt(0).getText().toString();
                    
                    if (slot.getTag().equals(droppedText)) {
                        slot.setText(droppedText);
                        slot.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#C8E6C9")));
                        slot.setTextColor(Color.parseColor("#2E7D32"));
                        slot.setTypeface(null, Typeface.BOLD);
                        completedSteps++;
                        checkWin();
                    } else {
                        // Penalty or feedback
                        Toast.makeText(getContext(), "Not the right place!", Toast.LENGTH_SHORT).show();
                        // Reset the visibility of the source view
                        View source = (View) event.getLocalState();
                        if (source != null) source.setVisibility(VISIBLE);
                        v.setBackgroundTintList(null);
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
        if (completedSteps == currentSteps.size()) {
            Toast.makeText(getContext(), "Ready for the day!", Toast.LENGTH_SHORT).show();
            postDelayed(() -> callback.onComplete(100), 1000);
        }
    }
}
