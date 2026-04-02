package com.example.mindspace;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class SortingGameActivity extends AppCompatActivity {
    private TextView tvItem, tvScore;
    private String[] fruits = {"🍎", "🍌", "🍇", "🍓"};
    private String[] veggies = {"🥦", "🥕", "🌽", "🍆"};
    private boolean isFruit;
    private int score = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sorting_game);
        tvItem = findViewById(R.id.tvItem);
        tvScore = findViewById(R.id.tvScore);
        loadItem();
        findViewById(R.id.btnBasketFruit).setOnClickListener(v -> check(true));
        findViewById(R.id.btnBasketVeg).setOnClickListener(v -> check(false));
    }

    private void loadItem() {
        isFruit = new Random().nextBoolean();
        String[] arr = isFruit ? fruits : veggies;
        tvItem.setText(arr[new Random().nextInt(arr.length)]);
    }

    private void check(boolean choiceFruit) {
        if (choiceFruit == isFruit) {
            score += 10;
            Toast.makeText(this, "Correct!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Oops!", Toast.LENGTH_SHORT).show();
        }
        tvScore.setText("Score: " + score);
        loadItem();
    }
}