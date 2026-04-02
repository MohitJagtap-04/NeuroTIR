package com.example.mindspace;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.charts.RadarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.RadarData;
import com.github.mikephil.charting.data.RadarDataSet;
import com.github.mikephil.charting.data.RadarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class ReportActivity extends AppCompatActivity {

    private RadarChart radarChart;
    private HorizontalBarChart barChart;
    private TextView tvScoreADHD, tvScoreASD, tvScoreDYS, tvRecommendation;
    private ProgressBar progressADHD, progressASD, progressDYS;
    private int scoreADHD, scoreASD, scoreDYS;
    private String prediction, ageGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        radarChart = findViewById(R.id.radarChart);
        barChart = findViewById(R.id.barChart);
        tvScoreADHD = findViewById(R.id.tvScoreADHD);
        tvScoreASD = findViewById(R.id.tvScoreASD);
        tvScoreDYS = findViewById(R.id.tvScoreDYS);
        tvRecommendation = findViewById(R.id.tvRecommendation);
        progressADHD = findViewById(R.id.progressADHD);
        progressASD = findViewById(R.id.progressASD);
        progressDYS = findViewById(R.id.progressDYS);

        scoreADHD = getIntent().getIntExtra("SCORE_ADHD", 0);
        scoreASD = getIntent().getIntExtra("SCORE_ASD", 0);
        scoreDYS = getIntent().getIntExtra("SCORE_DYS", 0);
        prediction = getIntent().getStringExtra("PREDICTION");
        ageGroup = getIntent().getStringExtra("AGE_GROUP");

        displayScores();
        setupRadarChart();
        setupBarChart();
        generateRecommendation();

        findViewById(R.id.btnDownload).setOnClickListener(v -> generatePDF());
        findViewById(R.id.btnHome).setOnClickListener(v -> finish());
    }

    private void displayScores() {
        tvScoreADHD.setText("ADHD: " + scoreADHD + "/30");
        tvScoreASD.setText("ASD: " + scoreASD + "/30");
        tvScoreDYS.setText("DYS: " + scoreDYS + "/30");

        progressADHD.setProgress(scoreADHD);
        progressASD.setProgress(scoreASD);
        progressDYS.setProgress(scoreDYS);
    }

    private void setupRadarChart() {
        List<RadarEntry> entries = new ArrayList<>();
        entries.add(new RadarEntry(scoreADHD));
        entries.add(new RadarEntry(scoreASD));
        entries.add(new RadarEntry(scoreDYS));

        RadarDataSet dataSet = new RadarDataSet(entries, "Assessment Scores");
        dataSet.setColor(Color.parseColor("#9333EA"));
        dataSet.setFillColor(Color.parseColor("#A855F7"));
        dataSet.setDrawFilled(true);
        dataSet.setFillAlpha(180);
        dataSet.setLineWidth(2f);

        RadarData data = new RadarData(dataSet);
        String[] labels = {"ADHD", "ASD", "DYS"};
        XAxis xAxis = radarChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setTextColor(Color.GRAY);

        radarChart.setData(data);
        radarChart.getDescription().setEnabled(false);
        radarChart.getYAxis().setDrawLabels(false);
        radarChart.getYAxis().setAxisMinimum(0f);
        radarChart.getYAxis().setAxisMaximum(30f);
        radarChart.invalidate();
    }

    private void setupBarChart() {
        List<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0f, scoreADHD));
        entries.add(new BarEntry(1f, scoreASD));
        entries.add(new BarEntry(2f, scoreDYS));

        BarDataSet dataSet = new BarDataSet(entries, "Scores");
        dataSet.setColors(new int[]{Color.parseColor("#00E5FF"), Color.parseColor("#FFEB3B"), Color.parseColor("#E91E63")});
        
        BarData data = new BarData(dataSet);
        data.setBarWidth(0.5f);

        barChart.setData(data);
        barChart.setFitBars(true);
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.getXAxis().setDrawGridLines(false);
        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisLeft().setAxisMaximum(30f);
        
        String[] labels = {"ADHD", "ASD", "DYS"};
        barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        barChart.invalidate();
    }

    private void generateRecommendation() {
        tvRecommendation.setText(AssistancePlanProvider.getPlan(prediction, ageGroup));
    }

    private void generatePDF() {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();

        paint.setTextSize(24);
        paint.setFakeBoldText(true);
        canvas.drawText("NeuroTIR AI Diagnostic System", 50, 50, paint);

        paint.setTextSize(14);
        paint.setFakeBoldText(false);
        int y = 100;
        canvas.drawText("Assessment Result for User", 50, y, paint); y += 30;
        canvas.drawText("Age Group: " + ageGroup, 50, y, paint); y += 30;
        canvas.drawText("AI Prediction: " + prediction, 50, y, paint); y += 50;

        canvas.drawText("Scores:", 50, y, paint); y += 30;
        canvas.drawText("ADHD: " + scoreADHD + "/30", 70, y, paint); y += 25;
        canvas.drawText("ASD: " + scoreASD + "/30", 70, y, paint); y += 25;
        canvas.drawText("DYS: " + scoreDYS + "/30", 70, y, paint); y += 50;

        canvas.drawText("AI Assistance Plan:", 50, y, paint); y += 30;
        paint.setTextSize(12);
        String plan = tvRecommendation.getText().toString();
        String[] lines = plan.split("\n");
        for (String line : lines) {
            canvas.drawText(line, 50, y, paint);
            y += 20;
        }

        y = 800;
        paint.setTextSize(10);
        paint.setColor(Color.GRAY);
        canvas.drawText("NeuroTIR AI Diagnostic System", 50, y, paint);
        canvas.drawText("Confidential Medical Summary", 400, y, paint);

        document.finishPage(page);
        savePdfToFile(document);
    }

    private void savePdfToFile(PdfDocument document) {
        try {
            String fileName = "NeuroTIR_Medical_Report_" + System.currentTimeMillis() + ".pdf";
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            }
            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri != null) {
                OutputStream os = getContentResolver().openOutputStream(uri);
                document.writeTo(os);
                os.close();
                Toast.makeText(this, "Medical PDF Saved to Downloads!", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "PDF Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            document.close();
        }
    }
}
