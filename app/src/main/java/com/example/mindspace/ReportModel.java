package com.example.mindspace;

public class ReportModel {
    private int score_adhd, score_asd, score_dys;
    private long timestamp;
    private String recommendation;

    // Empty constructor for Firestore
    public ReportModel() {}

    public ReportModel(int adhd, int asd, int dys, long time, String rec) {
        this.score_adhd = adhd;
        this.score_asd = asd;
        this.score_dys = dys;
        this.timestamp = time;
        this.recommendation = rec;
    }

    public int getScore_adhd() { return score_adhd; }
    public int getScore_asd() { return score_asd; }
    public int getScore_dys() { return score_dys; }
    public long getTimestamp() { return timestamp; }
    public String getRecommendation() { return recommendation; }
}