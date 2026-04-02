package com.example.mindspace;

public class GameInfo {
    private String id;
    private String title;
    private String description;
    private String ageGroup;
    private String condition;
    private Class<?> activityClass;
    private int iconResId;

    public GameInfo(String id, String title, String description, String ageGroup, String condition, Class<?> activityClass, int iconResId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.ageGroup = ageGroup;
        this.condition = condition;
        this.activityClass = activityClass;
        this.iconResId = iconResId;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getAgeGroup() { return ageGroup; }
    public String getCondition() { return condition; }
    public Class<?> getActivityClass() { return activityClass; }
    public int getIconResId() { return iconResId; }
}
