package com.example.mindspace;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class GameMenuActivity extends AppCompatActivity {

    private RecyclerView rvGames;
    private GameAdapter adapter;
    private List<GameInfo> filteredGames = new ArrayList<>();
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_menu);

        rvGames = findViewById(R.id.rvGames);
        progressBar = findViewById(R.id.progressBar);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        rvGames.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GameAdapter(filteredGames);
        rvGames.setAdapter(adapter);

        fetchUserAndLoadGames();
    }

    private void fetchUserAndLoadGames() {
        progressBar.setVisibility(View.VISIBLE);
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser == null) {
            progressBar.setVisibility(View.GONE);
            return;
        }

        FirebaseFirestore.getInstance().collection("users").document(firebaseUser.getUid()).get()
            .addOnSuccessListener(doc -> {
                String ageGroup = doc.getString("age_group");
                String condition = doc.getString("diagnosed_condition");

                if (ageGroup != null && condition != null) {
                    filteredGames.clear();
                    filteredGames.addAll(GameBank.getFilteredGames(ageGroup, condition));
                    adapter.notifyDataSetChanged();
                }
                progressBar.setVisibility(View.GONE);
            })
            .addOnFailureListener(e -> progressBar.setVisibility(View.GONE));
    }
}
