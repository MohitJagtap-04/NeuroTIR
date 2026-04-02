package com.example.mindspace;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class QuizGameActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_game);
        TextView tvQuestion = findViewById(R.id.tvQuestion);
        Button b1 = findViewById(R.id.btnOpt1);
        Button b2 = findViewById(R.id.btnOpt2);

        if ("SCENARIO".equals(getIntent().getStringExtra("MODE"))) {
            tvQuestion.setText("Your friend is sad. What do you do?");
            b1.setText("Ask if they are okay");
            b2.setText("Ignore them");
            b1.setOnClickListener(v -> Toast.makeText(this, "That is kind!", Toast.LENGTH_SHORT).show());
            b2.setOnClickListener(v -> Toast.makeText(this, "Try to be nicer.", Toast.LENGTH_SHORT).show());
        } else {
            tvQuestion.setText("Match the word: 🚗");
            b1.setText("Car");
            b2.setText("Plane");
            b1.setOnClickListener(v -> Toast.makeText(this, "Correct!", Toast.LENGTH_SHORT).show());
            b2.setOnClickListener(v -> Toast.makeText(this, "Wrong.", Toast.LENGTH_SHORT).show());
        }
    }
}