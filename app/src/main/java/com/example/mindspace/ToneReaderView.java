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

public class ToneReaderView extends LinearLayout implements TextToSpeech.OnInitListener {
    private int level;
    private BaseGameActivity.GameCallback callback;
    private TextToSpeech tts;
    private String[][] scenarios = {
        {"I am so happy to see you!", "Excited", "Angry", "Bored"},
        {"Can you please be quiet?", "Annoyed", "Happy", "Excited"},
        {"I don't really care what we do.", "Bored", "Surprised", "Sad"},
        {"Wow! I can't believe it!", "Surprised", "Angry", "Bored"},
        {"This is just what I needed.", "Sarcastic", "Happy", "Scared"},
        {"I'm not sure if I can do this.", "Doubtful", "Angry", "Excited"},
        {"That's enough! Stop it now.", "Angry", "Calm", "Happy"}
    };
    private int currentScenario;
    private int correctCount = 0;
    private int targetCount;
    private TextView tvStatus, tvPrompt;
    private LinearLayout optionsLayout;
    private ProgressBar progressBar;
    private Handler handler = new Handler(Looper.getMainLooper());

    public ToneReaderView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        this.targetCount = 4 + level / 2;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setPadding(40, 40, 40, 40);
        tts = new TextToSpeech(context, this);
        init();
    }

    private void init() {
        tvStatus = new TextView(getContext());
        tvStatus.setTextSize(16);
        tvStatus.setGravity(Gravity.CENTER);
        tvStatus.setTextColor(Color.GRAY);
        tvStatus.setPadding(0, 0, 0, 20);
        addView(tvStatus);

        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(targetCount);
        progressBar.setProgress(0);
        LayoutParams progressParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        progressParams.setMargins(60, 0, 60, 40);
        addView(progressBar, progressParams);

        tvPrompt = new TextView(getContext());
        tvPrompt.setText("Listen to the voice...");
        tvPrompt.setTextSize(22);
        tvPrompt.setTypeface(null, Typeface.BOLD);
        tvPrompt.setGravity(Gravity.CENTER);
        tvPrompt.setTextColor(Color.parseColor("#455A64"));
        tvPrompt.setPadding(30, 40, 30, 60);
        tvPrompt.setBackgroundResource(R.drawable.bg_card_white);
        addView(tvPrompt);

        Button btnListen = new Button(getContext());
        btnListen.setText("🔊 PLAY VOICE");
        btnListen.setBackgroundResource(R.drawable.btn_gradient);
        btnListen.setTextColor(Color.WHITE);
        btnListen.setTextSize(18);
        LayoutParams btnParams = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        btnParams.setMargins(0, 40, 0, 40);
        btnListen.setLayoutParams(btnParams);
        btnListen.setOnClickListener(v -> playAudio());
        addView(btnListen);

        optionsLayout = new LinearLayout(getContext());
        optionsLayout.setOrientation(VERTICAL);
        optionsLayout.setGravity(Gravity.CENTER);
        addView(optionsLayout);

        nextRound();
    }

    private void nextRound() {
        currentScenario = new Random().nextInt(scenarios.length);
        tvStatus.setText("Solved: " + correctCount + " / " + targetCount);
        progressBar.setProgress(correctCount);
        tvPrompt.setText("Listen to the voice...");
        
        optionsLayout.removeAllViews();
        List<String> options = new ArrayList<>();
        options.add(scenarios[currentScenario][1]); // Correct
        options.add(scenarios[currentScenario][2]); // Wrong
        options.add(scenarios[currentScenario][3]); // Wrong
        Collections.shuffle(options);

        for (String option : options) {
            Button btn = new Button(getContext());
            btn.setText(option);
            btn.setAllCaps(false);
            btn.setBackgroundResource(R.drawable.bg_pill);
            btn.setTextColor(Color.parseColor("#455A64"));
            btn.setTextSize(16);
            LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            params.setMargins(40, 10, 40, 10);
            btn.setLayoutParams(params);
            btn.setOnClickListener(v -> checkAnswer(option, btn));
            optionsLayout.addView(btn);
        }

        handler.postDelayed(this::playAudio, 800);
    }

    private void playAudio() {
        if (tts != null) {
            tts.speak(scenarios[currentScenario][0], TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    private void checkAnswer(String selected, Button btn) {
        if (selected.equals(scenarios[currentScenario][1])) {
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.GREEN));
            btn.setTextColor(Color.WHITE);
            correctCount++;
            if (correctCount >= targetCount) {
                progressBar.setProgress(targetCount);
                tvPrompt.setText("Great Listening!");
                handler.postDelayed(() -> callback.onComplete(100), 1000);
            } else {
                handler.postDelayed(this::nextRound, 800);
            }
        } else {
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.RED));
            btn.setTextColor(Color.WHITE);
            Toast.makeText(getContext(), "Listen to the words and the way they are said.", Toast.LENGTH_SHORT).show();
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
