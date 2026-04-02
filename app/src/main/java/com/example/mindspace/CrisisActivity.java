package com.example.mindspace;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.animation.CycleInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class CrisisActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crisis);

        // 1. Setup Breathing Animation
        ImageView circle = findViewById(R.id.imgBreathingCircle);
        startBreathingAnimation(circle);

        // 2. Setup Help Button (Opens Dialer with generic emergency number)
        findViewById(R.id.btnCallHelp).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:112")); // 112 is a common global emergency number
            startActivity(intent);
        });

        // 3. Close Button
        findViewById(R.id.btnClose).setOnClickListener(v -> finish());
    }

    private void startBreathingAnimation(View view) {
        // Scale X and Y from 1.0 to 1.5
        PropertyValuesHolder scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, 1.0f, 1.5f);
        PropertyValuesHolder scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 1.0f, 1.5f);

        ObjectAnimator animator = ObjectAnimator.ofPropertyValuesHolder(view, scaleX, scaleY);
        animator.setDuration(4000); // 4 Seconds for Inhale
        animator.setRepeatCount(ObjectAnimator.INFINITE);
        animator.setRepeatMode(ObjectAnimator.REVERSE); // Reverses for Exhale
        animator.setInterpolator(new LinearInterpolator());
        animator.start();
    }
}