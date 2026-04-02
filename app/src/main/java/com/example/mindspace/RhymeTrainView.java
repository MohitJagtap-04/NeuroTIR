package com.example.mindspace;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class RhymeTrainView extends LinearLayout implements TextToSpeech.OnInitListener {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private TextToSpeech tts;
    private final String[][] wordPairs = {
        {"Cat", "Hat", "Dog"}, {"Ball", "Wall", "Sun"}, {"Moon", "Spoon", "Tree"},
        {"Cake", "Lake", "Bird"}, {"Bee", "Tree", "Car"}, {"Fox", "Box", "Fish"},
        {"Pen", "Hen", "Pig"}, {"Chair", "Bear", "Cup"}, {"Blue", "Glue", "Leaf"},
        {"Light", "Night", "Cloud"}, {"Mouse", "House", "Shoe"}, {"Frog", "Log", "Ant"},
        {"Play", "Day", "Book"}, {"Star", "Car", "Moon"}, {"Red", "Bed", "Hat"}
    };
    private int currentPairIndex;
    private int correctAnswers = 0;
    private final int targetAnswers;
    private TextView tvPrompt, tvStatus;
    private LinearLayout optionsLayout;
    private ProgressBar progressBar;
    private final Handler handler = new Handler(Looper.getMainLooper());

    public RhymeTrainView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        // Target answers scale with level
        this.targetAnswers = 5 + (level * 2);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setPadding(40, 40, 40, 40);
        tts = new TextToSpeech(context, this);
        init();
    }

    private void init() {
        tvPrompt = new TextView(getContext());
        tvPrompt.setTextSize(26);
        tvPrompt.setTypeface(null, Typeface.BOLD);
        tvPrompt.setGravity(Gravity.CENTER);
        tvPrompt.setTextColor(Color.parseColor("#4527A0"));
        tvPrompt.setPadding(0, 20, 0, 20);
        addView(tvPrompt);

        tvStatus = new TextView(getContext());
        tvStatus.setTextSize(16);
        tvStatus.setGravity(Gravity.CENTER);
        tvStatus.setTextColor(Color.GRAY);
        addView(tvStatus);

        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(targetAnswers);
        progressBar.setProgress(0);
        LayoutParams progressParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        progressParams.setMargins(60, 20, 60, 60);
        addView(progressBar, progressParams);

        Button btnListen = new Button(getContext());
        btnListen.setText("🔊 LISTEN TO WORD");
        btnListen.setBackgroundResource(R.drawable.btn_gradient);
        btnListen.setTextColor(Color.WHITE);
        btnListen.setPadding(60, 20, 60, 20);
        btnListen.setOnClickListener(v -> playAudio());
        addView(btnListen);

        optionsLayout = new LinearLayout(getContext());
        optionsLayout.setOrientation(VERTICAL);
        optionsLayout.setGravity(Gravity.CENTER);
        optionsLayout.setPadding(0, 60, 0, 0);
        addView(optionsLayout);

        nextRound();
    }

    private void nextRound() {
        currentPairIndex = new Random().nextInt(wordPairs.length);
        tvPrompt.setText("What rhymes with... ?");
        tvStatus.setText("Progress: " + correctAnswers + " / " + targetAnswers);
        progressBar.setProgress(correctAnswers);
        
        optionsLayout.removeAllViews();
        List<String> options = new ArrayList<>();
        options.add(wordPairs[currentPairIndex][1]); // Correct
        
        // Add more distractors at higher levels
        int distractorsCount = Math.min(4, 2 + (level / 3));
        while (options.size() < distractorsCount) {
            String wrong = wordPairs[new Random().nextInt(wordPairs.length)][2];
            if (!options.contains(wrong) && !wrong.equals(wordPairs[currentPairIndex][1])) {
                options.add(wrong);
            }
        }
        Collections.shuffle(options);

        for (String word : options) {
            Button btn = new Button(getContext());
            btn.setText(word);
            btn.setBackgroundResource(R.drawable.bg_pill);
            btn.setTextColor(Color.parseColor("#4527A0"));
            btn.setTextSize(18);
            btn.setAllCaps(false);
            btn.setTypeface(null, Typeface.BOLD);
            LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            params.setMargins(40, 15, 40, 15);
            btn.setLayoutParams(params);
            btn.setOnClickListener(v -> checkAnswer(word, btn));
            optionsLayout.addView(btn);
        }
        
        handler.postDelayed(this::playAudio, 800);
    }

    private void playAudio() {
        if (tts != null) {
            tts.speak(wordPairs[currentPairIndex][0], TextToSpeech.QUEUE_FLUSH, null, null);
            tvPrompt.setText("What rhymes with " + wordPairs[currentPairIndex][0].toUpperCase() + "?");
        }
    }

    private void checkAnswer(String word, Button btn) {
        if (word.equals(wordPairs[currentPairIndex][1])) {
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.GREEN));
            btn.setTextColor(Color.WHITE);
            correctAnswers++;
            if (correctAnswers >= targetAnswers) {
                progressBar.setProgress(targetAnswers);
                tvPrompt.setText("Perfect Matching!");
                handler.postDelayed(() -> callback.onComplete(100), 1000);
            } else {
                handler.postDelayed(this::nextRound, 800);
            }
        } else {
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.RED));
            btn.setTextColor(Color.WHITE);
            // Penalty at higher levels
            if (level > 5) {
                correctAnswers = Math.max(0, correctAnswers - 1);
                progressBar.setProgress(correctAnswers);
            }
            Toast.makeText(getContext(), "Listen closely and try again!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(Locale.US);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        handler.removeCallbacksAndMessages(null);
    }
}
