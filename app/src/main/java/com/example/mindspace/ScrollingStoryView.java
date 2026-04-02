package com.example.mindspace;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class ScrollingStoryView extends LinearLayout {
    private final int level;
    private final BaseGameActivity.GameCallback callback;
    private TextView tvStory;
    private ScrollView scrollView;
    private final String[] stories = {
        "The quick brown fox jumps over the lazy dog. Reading is a superpower.",
        "In a small village, a boy named Leo found a magic map hidden in an old oak tree.",
        "Space travel is the ultimate adventure. Rockets blast off into the vast unknown reaching for distant stars.",
        "The ocean is full of mysteries. Giant whales sing songs that travel for miles under the deep blue water.",
        "Technology changes fast. Robots can now help us cook, clean, and even learn new languages with ease.",
        "Ancient legends tell of a hidden city made of gold, buried deep within the heart of the Amazon rainforest.",
        "Mindfulness means paying attention to the present moment without judgment. It helps us feel calm and focused.",
        "The human brain is more complex than any computer. It stores memories, processes feelings, and controls every breath.",
        "Environmental protection is vital. We must plant more trees, reduce plastic waste, and care for our beautiful planet.",
        "Artificial intelligence is transforming the world. Machine learning allows computers to recognize patterns and make decisions."
    };
    private final String story;
    private String[] words;
    private int currentWordIndex = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Button btnStart;

    public ScrollingStoryView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        this.story = stories[Math.min(stories.length - 1, level - 1)];
        setOrientation(VERTICAL);
        setPadding(50, 50, 50, 50);
        words = story.split("\\s+");
        init();
    }

    private void init() {
        TextView tvTitle = new TextView(getContext());
        tvTitle.setText("Reading Focus - Level " + level);
        tvTitle.setTextSize(24);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setGravity(Gravity.CENTER);
        tvTitle.setPadding(0, 0, 0, 40);
        addView(tvTitle);

        scrollView = new ScrollView(getContext());
        scrollView.setBackgroundResource(R.drawable.bg_card_white);
        scrollView.setPadding(30, 30, 30, 30);
        
        tvStory = new TextView(getContext());
        tvStory.setText(story);
        tvStory.setTextSize(22);
        tvStory.setLineSpacing(15, 1.3f);
        tvStory.setTextColor(Color.parseColor("#9E9E9E"));
        scrollView.addView(tvStory);
        
        LayoutParams scrollParams = new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1);
        addView(scrollView, scrollParams);

        btnStart = new Button(getContext());
        btnStart.setText("START READING");
        btnStart.setBackgroundResource(R.drawable.btn_gradient);
        btnStart.setTextColor(Color.WHITE);
        btnStart.setTextSize(18);
        LayoutParams btnParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        btnParams.setMargins(0, 40, 0, 0);
        btnStart.setLayoutParams(btnParams);
        btnStart.setOnClickListener(v -> {
            btnStart.setVisibility(GONE);
            tvStory.setTextColor(Color.parseColor("#BDBDBD"));
            startHighlighting();
        });
        addView(btnStart);
    }

    private void startHighlighting() {
        if (currentWordIndex >= words.length) {
            tvStory.setText(story);
            tvStory.setTextColor(Color.parseColor("#2E7D32"));
            handler.postDelayed(() -> callback.onComplete(100), 1000);
            return;
        }

        SpannableString spannable = new SpannableString(story);
        
        int start = 0;
        for (int i = 0; i < currentWordIndex; i++) {
            int found = story.indexOf(words[i], start);
            if (found != -1) start = found + words[i].length();
        }
        int wordStart = story.indexOf(words[currentWordIndex], start);
        if (wordStart == -1) {
             currentWordIndex++;
             startHighlighting();
             return;
        }
        int wordEnd = wordStart + words[currentWordIndex].length();

        spannable.setSpan(new BackgroundColorSpan(Color.parseColor("#FFF59D")), wordStart, wordEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new ForegroundColorSpan(Color.BLACK), wordStart, wordEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new StyleSpan(Typeface.BOLD), wordStart, wordEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new RelativeSizeSpan(1.1f), wordStart, wordEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        
        tvStory.setText(spannable);

        if (tvStory.getLayout() != null) {
            int line = tvStory.getLayout().getLineForOffset(wordStart);
            int y = tvStory.getLayout().getLineTop(line);
            scrollView.smoothScrollTo(0, Math.max(0, y - 200));
        }

        currentWordIndex++;
        // Faster scrolling at higher levels
        long delay = Math.max(100, 700 - (level * 50));
        handler.postDelayed(this::startHighlighting, delay);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacksAndMessages(null);
    }
}
