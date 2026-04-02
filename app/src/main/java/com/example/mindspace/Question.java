package com.example.mindspace;

public class Question {
    public enum QuestionType {
        MULTIPLE_CHOICE,
        AUDIO_TRANSCRIPTION,
        IMAGE_QUESTION
    }

    private final String text;
    private final String category;
    private final QuestionType questionType;
    private final String correctAnswer; 
    private final int imageResId;
    private final String audioAssetName;

    // Constructor for MULTIPLE_CHOICE questions
    public Question(String text, String category) {
        this.text = text;
        this.category = category;
        this.questionType = QuestionType.MULTIPLE_CHOICE;
        this.correctAnswer = null;
        this.imageResId = 0;
        this.audioAssetName = null;
    }

    // Constructor for AUDIO_TRANSCRIPTION questions (using TTS)
    public Question(String text, String category, String correctAnswer) {
        this.text = text;
        this.category = category;
        this.questionType = QuestionType.AUDIO_TRANSCRIPTION;
        this.correctAnswer = correctAnswer;
        this.imageResId = 0;
        this.audioAssetName = null;
    }

    // Constructor for AUDIO_TRANSCRIPTION questions (using Asset File)
    public Question(String text, String category, String audioAssetName, String correctAnswer) {
        this.text = text;
        this.category = category;
        this.questionType = QuestionType.AUDIO_TRANSCRIPTION;
        this.correctAnswer = correctAnswer;
        this.imageResId = 0;
        this.audioAssetName = audioAssetName;
    }

    // Constructor for IMAGE_QUESTION
    public Question(String text, String category, int imageResId, String correctAnswer) {
        this.text = text;
        this.category = category;
        this.questionType = QuestionType.IMAGE_QUESTION;
        this.correctAnswer = correctAnswer;
        this.imageResId = imageResId;
        this.audioAssetName = null;
    }

    public String getText() {
        return text;
    }

    public String getCategory() {
        return category;
    }

    public QuestionType getQuestionType() {
        return questionType;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public int getImageResId() {
        return imageResId;
    }

    public String getAudioAssetName() {
        return audioAssetName;
    }
}
