package com.example.mindspace;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;

public class ConditionsInfoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_conditions_info);

        ImageButton btnBack = findViewById(R.id.btnBack);
        Button btnContinue = findViewById(R.id.btnContinue);

        // Check if this is the first-time flow
        boolean isFirstTime = getIntent().getBooleanExtra("FIRST_TIME", false);

        if (isFirstTime) {
            btnBack.setVisibility(View.GONE);
            btnContinue.setVisibility(View.VISIBLE);
        } else {
            btnBack.setVisibility(View.VISIBLE);
            btnContinue.setVisibility(View.GONE);
        }

        btnBack.setOnClickListener(v -> finish());

        btnContinue.setOnClickListener(v -> {
            startActivity(new Intent(ConditionsInfoActivity.this, AssessmentActivity.class));
            finish();
        });
    }
}
