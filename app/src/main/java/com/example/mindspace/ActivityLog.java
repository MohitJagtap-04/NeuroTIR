package com.example.mindspace;

import com.google.firebase.firestore.IgnoreExtraProperties;
import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

@IgnoreExtraProperties
public class ActivityLog extends RealmObject {
    @PrimaryKey
    private String _id = "";
    private String userId = "";
    private String activityType = "";
    private String detail = "";
    private int score = 0;
    private long duration = 0;
    private long timestamp = 0;

    public ActivityLog() {}

    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getActivityType() { return activityType; }
    public void setActivityType(String activityType) { this.activityType = activityType; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public long getDuration() { return duration; }
    public void setDuration(long duration) { this.duration = duration; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
