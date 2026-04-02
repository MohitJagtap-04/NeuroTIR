package com.example.mindspace;

import com.google.firebase.firestore.IgnoreExtraProperties;
import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

@IgnoreExtraProperties
public class Report extends RealmObject {
    @PrimaryKey
    private String _id = "";
    private String userId = "";
    private int score_adhd = 0;
    private int score_asd = 0;
    private int score_dys = 0;
    private String recommendation = "";
    private long timestamp = 0;

    public Report() {}

    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public int getScore_adhd() { return score_adhd; }
    public void setScore_adhd(int score_adhd) { this.score_adhd = score_adhd; }
    public int getScore_asd() { return score_asd; }
    public void setScore_asd(int score_asd) { this.score_asd = score_asd; }
    public int getScore_dys() { return score_dys; }
    public void setScore_dys(int score_dys) { this.score_dys = score_dys; }
    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
