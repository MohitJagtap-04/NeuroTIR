package com.example.mindspace;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import io.realm.Realm;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class MusicActivity extends AppCompatActivity implements MusicAdapter.OnItemClickListener {

    private RecyclerView rvMusic;
    private MusicAdapter adapter;
    private List<Song> allSongs;
    private List<Song> currentPlaylist;
    private int currentSongIndex = -1;

    private MediaPlayer mediaPlayer;
    private ImageButton btnPlayPause, btnNext, btnPrev;
    private ImageView imgCurrentSong;
    private TextView tvMiniTitle, tvMiniArtist;
    private SeekBar seekBar;
    private final Handler handler = new Handler();
    
    private long songStartTime = 0;
    private String userCondition = "";
    private String userAgeGroup = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music);

        initViews();
        initMusicPlayer();
        fetchUserPreferencesAndSetupUI();
    }

    private void initViews() {
        rvMusic = findViewById(R.id.rvMusic);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnNext = findViewById(R.id.btnNext);
        btnPrev = findViewById(R.id.btnPrev);
        imgCurrentSong = findViewById(R.id.imgCurrentSong);
        tvMiniTitle = findViewById(R.id.tvMiniTitle);
        tvMiniArtist = findViewById(R.id.tvMiniArtist);
        seekBar = findViewById(R.id.seekBar);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        
        // Hide category filters as the playlist is now strictly personalized
        View filters = findViewById(R.id.categoryScroll);
        if (filters != null) filters.setVisibility(View.GONE);
    }

    private void initMusicPlayer() {
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setOnCompletionListener(mp -> playNextSong());

        btnPlayPause.setOnClickListener(v -> togglePlayPause());
        btnNext.setOnClickListener(v -> playNextSong());
        btnPrev.setOnClickListener(v -> playPreviousSong());

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });
    }

    private void fetchUserPreferencesAndSetupUI() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            FirebaseFirestore.getInstance().collection("users").document(user.getUid()).get()
                .addOnSuccessListener(doc -> {
                    userCondition = doc.getString("diagnosed_condition");
                    userAgeGroup = doc.getString("age_group");
                    setupRecyclerView();
                });
        } else {
            // Default fallback
            userCondition = "ADHD";
            userAgeGroup = "Teen";
            setupRecyclerView();
        }
    }

    private void setupRecyclerView() {
        allSongs = MusicData.getSongs();
        
        if (userCondition != null && !userCondition.isEmpty() && userAgeGroup != null && !userAgeGroup.isEmpty()) {
            // Strictly filter by condition and age group
            currentPlaylist = allSongs.stream()
                    .filter(s -> s.getCondition().equalsIgnoreCase(userCondition) && s.getAgeGroup().equalsIgnoreCase(userAgeGroup))
                    .collect(Collectors.toList());
            
            // If the filtered list is larger than 10 (though currently it's exactly 10), we could sublist it.
            if (currentPlaylist.size() > 10) {
                currentPlaylist = currentPlaylist.subList(0, 10);
            }
            
            if (currentPlaylist.isEmpty()) {
                // Emergency fallback to avoid empty screen
                currentPlaylist = allSongs.stream().limit(10).collect(Collectors.toList());
            }
        } else {
            currentPlaylist = allSongs.stream().limit(10).collect(Collectors.toList());
        }

        adapter = new MusicAdapter(currentPlaylist, this);
        rvMusic.setLayoutManager(new LinearLayoutManager(this));
        rvMusic.setAdapter(adapter);
    }

    @Override
    public void onItemClick(Song song) {
        currentSongIndex = currentPlaylist.indexOf(song);
        playSong(song);
    }

    private void playSong(Song song) {
        try {
            if (mediaPlayer.isPlaying()) {
                logActivity();
            }
            mediaPlayer.reset();
            mediaPlayer.setDataSource(song.getUrl());
            mediaPlayer.prepareAsync();
            mediaPlayer.setOnPreparedListener(mp -> {
                mp.start();
                songStartTime = System.currentTimeMillis();
                updateUI(song);
                updateSeekBar();
            });
        } catch (IOException e) {
            Toast.makeText(this, "Error playing song: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void togglePlayPause() {
        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            logActivity();
            btnPlayPause.setImageResource(android.R.drawable.ic_media_play);
        } else {
            mediaPlayer.start();
            songStartTime = System.currentTimeMillis();
            btnPlayPause.setImageResource(android.R.drawable.ic_media_pause);
        }
    }

    private void logActivity() {
        long duration = System.currentTimeMillis() - songStartTime;
        if (duration < 5000) return;

        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser != null && currentSongIndex != -1) {
            Song song = currentPlaylist.get(currentSongIndex);
            Realm realm = Realm.getDefaultInstance();
            realm.executeTransactionAsync(r -> {
                ActivityLog log = r.createObject(ActivityLog.class, UUID.randomUUID().toString());
                log.setUserId(firebaseUser.getUid());
                log.setActivityType("MUSIC");
                log.setDetail(song.getTitle());
                log.setDuration(duration);
                log.setTimestamp(System.currentTimeMillis());
            }, realm::close);
        }
    }

    private void playNextSong() {
        if (currentPlaylist.isEmpty()) return;
        currentSongIndex = (currentSongIndex + 1) % currentPlaylist.size();
        playSong(currentPlaylist.get(currentSongIndex));
    }

    private void playPreviousSong() {
        if (currentPlaylist.isEmpty()) return;
        currentSongIndex = (currentSongIndex - 1 + currentPlaylist.size()) % currentPlaylist.size();
        playSong(currentPlaylist.get(currentSongIndex));
    }

    private void updateUI(Song song) {
        tvMiniTitle.setText(song.getTitle());
        tvMiniArtist.setText(song.getArtist());
        imgCurrentSong.setImageResource(song.getImageResId());
        btnPlayPause.setImageResource(android.R.drawable.ic_media_pause);
    }

    private void updateSeekBar() {
        if (mediaPlayer != null) {
            try {
                seekBar.setMax(mediaPlayer.getDuration());
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                            seekBar.setProgress(mediaPlayer.getCurrentPosition());
                            handler.postDelayed(this, 1000);
                        }
                    }
                }, 1000);
            } catch (Exception e) {}
        }
    }
    
    @Override
    protected void onDestroy() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            logActivity();
        }
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        handler.removeCallbacksAndMessages(null);
    }
}
