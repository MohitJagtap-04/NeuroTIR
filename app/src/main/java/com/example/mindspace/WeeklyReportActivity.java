package com.example.mindspace;

import android.content.ContentValues;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class WeeklyReportActivity extends AppCompatActivity {

    private TextView tvWeeklySummary, tvNeuroAnalysis;
    private ProgressBar progressBar;
    private BarChart barChart;
    private FirebaseFirestore db;
    
    private long totalMusicDuration = 0;
    private int totalGamesPlayed = 0;
    private int averageGameScore = 0;
    private String userCondition = "N/A";
    private String userAgeGroup = "N/A";

    private int[] musicMinsPerDay = new int[7];
    private int[] gamesCountPerDay = new int[7];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weekly_report);

        db = FirebaseFirestore.getInstance();
        tvWeeklySummary = findViewById(R.id.tvWeeklySummary);
        tvNeuroAnalysis = findViewById(R.id.tvNeuroAnalysis);
        progressBar = findViewById(R.id.progressBar);
        barChart = findViewById(R.id.weeklyBarChart);
        
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        Button btnDownload = findViewById(R.id.btnDownloadWeeklyPDF);
        btnDownload.setOnClickListener(v -> generateWeeklyPDF());

        setupChartStyle();
        fetchUserInfoAndLoadData();
    }

    private void setupChartStyle() {
        barChart.getDescription().setEnabled(false);
        barChart.setDrawGridBackground(false);
        barChart.setDrawBarShadow(false);
        barChart.setPinchZoom(false);
        barChart.setScaleEnabled(false);
        
        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(7);
        
        String[] days = new String[7];
        Calendar cal = Calendar.getInstance();
        for (int i = 6; i >= 0; i--) {
            days[i] = new SimpleDateFormat("E", Locale.getDefault()).format(cal.getTime());
            cal.add(Calendar.DAY_OF_YEAR, -1);
        }
        xAxis.setValueFormatter(new IndexAxisValueFormatter(days));
    }

    private void fetchUserInfoAndLoadData() {
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser == null) return;

        db.collection("users").document(firebaseUser.getUid()).get()
            .addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    userCondition = doc.getString("diagnosed_condition");
                    userAgeGroup = doc.getString("age_group");
                }
                loadWeeklyData();
            });
    }

    private void loadWeeklyData() {
        progressBar.setVisibility(View.VISIBLE);
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser == null) {
            progressBar.setVisibility(View.GONE);
            return;
        }

        long currentTime = System.currentTimeMillis();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -6);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long startTime = cal.getTimeInMillis();

        db.collection("activity_logs")
                .whereEqualTo("userId", firebaseUser.getUid())
                .whereGreaterThanOrEqualTo("timestamp", startTime)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    totalMusicDuration = 0;
                    totalGamesPlayed = 0;
                    int totalScore = 0;
                    
                    for (int i = 0; i < 7; i++) {
                        musicMinsPerDay[i] = 0;
                        gamesCountPerDay[i] = 0;
                    }

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        try {
                            ActivityLog log = document.toObject(ActivityLog.class);
                            
                            long diff = currentTime - log.getTimestamp();
                            int dayIndex = 6 - (int)(diff / (24 * 60 * 60 * 1000));
                            
                            if (dayIndex >= 0 && dayIndex <= 6) {
                                if ("MUSIC".equals(log.getActivityType())) {
                                    totalMusicDuration += log.getDuration();
                                    musicMinsPerDay[dayIndex] += (int)(log.getDuration() / 60000);
                                } else if ("GAME".equals(log.getActivityType())) {
                                    totalGamesPlayed++;
                                    totalScore += log.getScore();
                                    gamesCountPerDay[dayIndex]++;
                                }
                            }
                        } catch (Exception e) {
                            Log.e("WeeklyReport", "Error parsing log", e);
                        }
                    }

                    if (totalGamesPlayed > 0) averageGameScore = totalScore / totalGamesPlayed;

                    updateUI();
                    progressBar.setVisibility(View.GONE);
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e("WeeklyReport", "Firestore error", e);
                    Toast.makeText(this, "Error loading weekly data. Check connectivity.", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateUI() {
        String summary = String.format(Locale.getDefault(),
                "User Profile: %s (%s)\n\n" +
                "Last 7 Days Activity:\n" +
                "• Music Therapy: %d total minutes\n" +
                "• Cognitive Games: %d sessions\n" +
                "• Avg Session Performance: %d%%",
                userCondition != null ? userCondition : "N/A", 
                userAgeGroup != null ? userAgeGroup : "N/A", 
                totalMusicDuration / 60000, totalGamesPlayed, averageGameScore);

        tvWeeklySummary.setText(summary);
        displayChart();
        generateNeuroAnalysis();
    }

    private void displayChart() {
        ArrayList<BarEntry> entries = new ArrayList<>();
        boolean hasData = false;
        for (int i = 0; i < 7; i++) {
            entries.add(new BarEntry(i, new float[]{musicMinsPerDay[i], gamesCountPerDay[i]}));
            if (musicMinsPerDay[i] > 0 || gamesCountPerDay[i] > 0) hasData = true;
        }

        if (!hasData) {
            barChart.setNoDataText("No activity recorded this week.");
            barChart.setData(null);
            barChart.invalidate();
            return;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Activity (Music mins vs Game counts)");
        dataSet.setStackLabels(new String[]{"Music (mins)", "Games (count)"});
        dataSet.setColors(Color.parseColor("#00E5FF"), Color.parseColor("#FF4081"));
        dataSet.setValueTextColor(Color.GRAY);

        BarData data = new BarData(dataSet);
        barChart.setData(data);
        barChart.invalidate();
    }

    private void generateNeuroAnalysis() {
        StringBuilder analysis = new StringBuilder("Analysis: ");
        int musicMins = (int)(totalMusicDuration / 60000);

        if (totalGamesPlayed == 0 && musicMins == 0) {
            analysis.append("Start your journey today! Consistent interaction helps rewire neural pathways.");
        } else if (musicMins > totalGamesPlayed * 10) {
            analysis.append("Strong focus on emotional regulation. The high music therapy engagement suggests a period of seeking sensory calm.");
        } else if (totalGamesPlayed > 5 && averageGameScore > 80) {
            analysis.append("Excellent cognitive resilience! High scores across multiple sessions indicate effective neural engagement and focus.");
        } else if (totalGamesPlayed > 0 && averageGameScore < 50) {
            analysis.append("Cognitive fatigue detected. Consider increasing Music Therapy sessions to lower stress levels before gaming.");
        } else {
            analysis.append("Balanced training plan. You are effectively alternating between calming auditory stimuli and active cognitive challenges.");
        }

        if (userCondition != null && userCondition.contains("ADHD")) {
            analysis.append(" \nNote: Short, frequent game sessions are proving beneficial for your attention span.");
        }

        tvNeuroAnalysis.setText(analysis.toString());
    }

    private void generateWeeklyPDF() {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();

        // Header Structure (Matches Assessment Report)
        paint.setTextSize(24);
        paint.setFakeBoldText(true);
        canvas.drawText("NeuroTIR AI Diagnostic System", 50, 50, paint);

        paint.setTextSize(14);
        paint.setFakeBoldText(false);
        int y = 100;
        canvas.drawText("Weekly Activity Report", 50, y, paint); y += 30;
        canvas.drawText("Date: " + new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()), 50, y, paint); y += 30;
        canvas.drawText("Age Group: " + userAgeGroup, 50, y, paint); y += 30;
        canvas.drawText("Condition: " + userCondition, 50, y, paint); y += 50;

        // Activity Summary Section
        canvas.drawText("Weekly Activity Summary:", 50, y, paint); y += 30;
        canvas.drawText("Total Music Therapy: " + (totalMusicDuration / 60000) + " mins", 70, y, paint); y += 25;
        canvas.drawText("Cognitive Games Played: " + totalGamesPlayed, 70, y, paint); y += 25;
        canvas.drawText("Average Cognitive Score: " + averageGameScore + "%", 70, y, paint); y += 50;

        // Neuro-Analysis Section
        canvas.drawText("AI Neuro-Analysis:", 50, y, paint); y += 30;
        paint.setTextSize(12);
        String analysisText = tvNeuroAnalysis.getText().toString();
        String[] lines = analysisText.split("\n");
        for(String line : lines) {
            canvas.drawText(line, 50, y, paint);
            y += 20;
        }

        // Visual Progress Section
        y += 30;
        paint.setTextSize(14);
        canvas.drawText("Visual Progress (7-Day Overview):", 50, y, paint);
        y += 40;
        
        paint.setStrokeWidth(2);
        paint.setColor(Color.BLACK);
        canvas.drawLine(50, y + 100, 500, y + 100, paint); // X axis
        
        for (int i = 0; i < 7; i++) {
            int x = 80 + (i * 60);
            // Music bar
            paint.setColor(Color.parseColor("#00E5FF"));
            float mH = Math.min(80, musicMinsPerDay[i] * 2);
            canvas.drawRect(x, y + 100 - mH, x + 20, y + 100, paint);
            // Game bar
            paint.setColor(Color.parseColor("#FF4081"));
            float gH = Math.min(80, gamesCountPerDay[i] * 10);
            canvas.drawRect(x + 22, y + 100 - gH, x + 42, y + 100, paint);
        }
        
        // Footer (Matches Assessment Report)
        y = 800;
        paint.setTextSize(10);
        paint.setColor(Color.GRAY);
        paint.setFakeBoldText(false);
        canvas.drawText("NeuroTIR AI Diagnostic System", 50, y, paint);
        canvas.drawText("Confidential Medical Summary", 400, y, paint);

        document.finishPage(page);

        try {
            String fileName = "NeuroTIR_Weekly_" + System.currentTimeMillis() + ".pdf";
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI;
                Uri uri = getContentResolver().insert(collection, values);
                if (uri != null) {
                    OutputStream outputStream = getContentResolver().openOutputStream(uri);
                    document.writeTo(outputStream);
                    outputStream.close();
                    Toast.makeText(this, "Weekly PDF Saved to Downloads!", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "PDF Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            document.close();
        }
    }
}
