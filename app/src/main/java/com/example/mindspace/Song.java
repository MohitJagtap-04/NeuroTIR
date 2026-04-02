package com.example.mindspace;

public class Song {
    private String title;
    private String artist;
    private String url;
    private String condition; 
    private String ageGroup;  
    private int imageResId;

    public Song(String title, String artist, String url, String condition, String ageGroup, int imageResId) {
        this.title = title;
        this.artist = artist;
        this.url = url;
        this.condition = condition;
        this.ageGroup = ageGroup;
        this.imageResId = imageResId;
    }

    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public String getUrl() { return url; }
    public String getCondition() { return condition; }
    public String getAgeGroup() { return ageGroup; }
    public int getImageResId() { return imageResId; }
}
