package com.example.mindspace;

import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AssessmentActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private static final String TAG = "AssessmentActivity";
    private TextView tvQuestion, tvCounter, tvCategory;
    private ImageView ivQuestionImage;
    private RadioGroup radioGroup;
    private LinearLayout inputGroup;
    private ImageButton btnPlayAudio;
    private EditText etAnswer;
    private ProgressBar progressBar;
    private Button btnNext;
    private FrameLayout loadingOverlay;
    private int currentQuestionIndex = 0;

    private List<Question> questionList = new ArrayList<>();
    private int scoreADHD = 0, scoreASD = 0, scoreDYS = 0;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private TextToSpeech tts;
    private MediaPlayer mediaPlayer;
    private FirebaseFirestore db;
    private String userAgeGroup = "Teen";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assessment);

        db = FirebaseFirestore.getInstance();

        tvQuestion = findViewById(R.id.tvQuestion);
        tvCounter = findViewById(R.id.tvCounter);
        tvCategory = findViewById(R.id.tvCategory);
        ivQuestionImage = findViewById(R.id.ivQuestionImage);
        radioGroup = findViewById(R.id.radioGroup);
        inputGroup = findViewById(R.id.inputGroup);
        btnPlayAudio = findViewById(R.id.btnPlayAudio);
        etAnswer = findViewById(R.id.etAnswer);
        progressBar = findViewById(R.id.progressBar);
        btnNext = findViewById(R.id.btnNext);
        loadingOverlay = findViewById(R.id.loadingOverlay);

        tts = new TextToSpeech(this, this);
        mediaPlayer = new MediaPlayer();

        fetchUserAgeGroupAndLoadQuestions();

        btnNext.setOnClickListener(v -> handleNextQuestion());
        btnPlayAudio.setOnClickListener(v -> playAudio());
    }

    private void handleNextQuestion() {
        Question currentQuestion = questionList.get(currentQuestionIndex);

        if (currentQuestion.getQuestionType() == Question.QuestionType.MULTIPLE_CHOICE) {
            int selectedId = radioGroup.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show();
                return;
            }
            RadioButton selectedRb = findViewById(selectedId);
            String answer = selectedRb.getText().toString();
            int points = 0;
            
            if (answer.equalsIgnoreCase("Sometimes") || answer.equalsIgnoreCase("Rarely") || answer.equalsIgnoreCase("Some") || answer.equalsIgnoreCase("One") || answer.equalsIgnoreCase("With help") || answer.equalsIgnoreCase("Slight drift") || answer.equalsIgnoreCase("Partial") || answer.equalsIgnoreCase("A little hard") || answer.equalsIgnoreCase("A little distracted")) points = 1;
            else if (answer.equalsIgnoreCase("Often") || answer.equalsIgnoreCase("Inaccurate") || answer.equalsIgnoreCase("Unclear") || answer.equalsIgnoreCase("Cannot remember") || answer.equalsIgnoreCase("Very hard") || answer.equalsIgnoreCase("Disorganized") || answer.equalsIgnoreCase("Moderate")) points = 2;
            else if (answer.equalsIgnoreCase("Always") || answer.equalsIgnoreCase("Very Often") || answer.equalsIgnoreCase("No") || answer.equalsIgnoreCase("None") || answer.equalsIgnoreCase("No response") || answer.equalsIgnoreCase("Frequent pauses") || answer.equalsIgnoreCase("Very difficult") || answer.equalsIgnoreCase("Cannot focus")) points = 3;
            
            updateScore(currentQuestion.getCategory(), points);
        } else {
            String userAnswer = etAnswer.getText().toString().trim().toLowerCase();
            if (userAnswer.isEmpty()) {
                Toast.makeText(this, "Please type your answer", Toast.LENGTH_SHORT).show();
                return;
            }
            
            String modelAnswer = currentQuestion.getCorrectAnswer().toLowerCase();
            String[] keywords = modelAnswer.split("\\|");
            boolean isCorrect = false;
            for (String keyword : keywords) {
                if (userAnswer.contains(keyword.trim())) {
                    isCorrect = true;
                    break;
                }
            }

            if (!isCorrect) {
                updateScore(currentQuestion.getCategory(), 3);
            }
        }

        currentQuestionIndex++;
        if (currentQuestionIndex < questionList.size()) {
            loadQuestion();
        } else {
            finishAssessment();
        }
    }

    private void fetchUserAgeGroupAndLoadQuestions() {
        showLoading(true);
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser == null) {
            loadQuestionsInBackground("Teen");
            return;
        }

        db.collection("users").document(firebaseUser.getUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        userAgeGroup = (user != null) ? user.getAge_group() : "Teen";
                    }
                    loadQuestionsInBackground(userAgeGroup);
                })
                .addOnFailureListener(e -> loadQuestionsInBackground("Teen"));
    }

    private void loadQuestionsInBackground(String ageGroup) {
        executorService.execute(() -> {
            List<Question> questions = QuestionBank.getQuestionsForAge(ageGroup);
            runOnUiThread(() -> {
                showLoading(false);
                if (questions != null && !questions.isEmpty()) {
                    questionList = questions;
                    btnNext.setEnabled(true);
                    loadQuestion();
                } else {
                    Toast.makeText(this, "Error: Questions could not be loaded.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        });
    }

    private void showLoading(boolean show) {
        if (loadingOverlay != null) {
            loadingOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    private void loadQuestion() {
        if (currentQuestionIndex < questionList.size()) {
            Question q = questionList.get(currentQuestionIndex);
            tvQuestion.setText(q.getText());
            tvCategory.setText("Category: " + q.getCategory());
            tvCounter.setText("Question " + (currentQuestionIndex + 1) + " of " + questionList.size());

            if (q.getQuestionType() == Question.QuestionType.MULTIPLE_CHOICE) {
                ivQuestionImage.setVisibility(View.GONE);
                radioGroup.setVisibility(View.VISIBLE);
                inputGroup.setVisibility(View.GONE);
                radioGroup.clearCheck();
                setupRadioButtons(q);
            } else if (q.getQuestionType() == Question.QuestionType.IMAGE_QUESTION) {
                ivQuestionImage.setVisibility(View.VISIBLE);
                ivQuestionImage.setImageResource(q.getImageResId());
                radioGroup.setVisibility(View.GONE);
                inputGroup.setVisibility(View.VISIBLE);
                btnPlayAudio.setVisibility(View.GONE);
                etAnswer.setText("");
                etAnswer.setHint("Type your observation here...");
            } else { // AUDIO_TRANSCRIPTION
                ivQuestionImage.setVisibility(View.GONE);
                radioGroup.setVisibility(View.GONE);
                inputGroup.setVisibility(View.VISIBLE);
                btnPlayAudio.setVisibility(View.VISIBLE);
                etAnswer.setText("");
                etAnswer.setHint("Type what you hear...");
            }

            int progress = (int) (((float) currentQuestionIndex / questionList.size()) * 100);
            progressBar.setProgress(progress);
        }
    }

    private void setupRadioButtons(Question q) {
        radioGroup.removeAllViews();
        String[] options;
        String text = q.getText().toLowerCase();
        
        if (text.contains("letters like 'b' and 'd'") || text.contains("interrupting others") || text.contains("seated") || text.contains("lines or lose your place") || text.contains("hyperfocus") || text.contains("spell common words") || text.contains("manage your time") || text.contains("restless") || text.contains("books or tools") || text.contains("forget to complete") || text.contains("zoning out") || text.contains("re-read") || text.contains("careless")) {
            options = new String[]{"Never", "Sometimes", "Often", "Always"};
        } else if (text.contains("appropriate for the situation")) {
            options = new String[]{"Normal", "Limited", "Off-topic", "No response"};
        } else if (text.contains("busy or cluttered picture") || text.contains("identify items")) {
            options = new String[]{"Yes", "Takes time", "No"};
        } else if (text.contains("identify what someone is feeling") || text.contains("identify complex emotions") || text.contains("how much can you complete")) {
            options = new String[]{"All", "Some", "None"};
        } else if (text.contains("2-step instruction")) {
            options = new String[]{"Both", "One", "None"};
        } else if (text.contains("kids playing") || text.contains("explain a plan") || text.contains("social scene") || text.contains("summarize the main point") || text.contains("infer what someone is feeling")) {
            options = new String[]{"Accurate", "Partial", "Inaccurate"};
        } else if (text.contains("clear are your sentences")) {
            options = new String[]{"Clear", "Partially clear", "Unclear"};
        } else if (text.contains("retell a simple story")) {
            options = new String[]{"Full story", "Some parts", "Cannot remember"};
        } else if (text.contains("make-believe") || text.contains("make new friends")) {
            options = new String[]{"Always", "Sometimes", "Rarely", "Never"};
        } else if (text.contains("draw a simple shape")) {
            options = new String[]{"Yes", "With help", "No"};
        } else if (text.contains("wait your turn") || text.contains("lose your things") || text.contains("forget to bring") || text.contains("misinterpret the 'tone'")) {
            options = new String[]{"Never", "Rarely", "Sometimes", "Often"};
        } else if (text.contains("locker organized")) {
            options = new String[]{"Easy", "A bit messy", "Very disorganized"};
        } else if (text.contains("summarize a long chapter") || text.contains("follow a fast-paced conversation") || text.contains("organize your thoughts")) {
            options = new String[]{"Easily", "With effort", "Very difficult"};
        } else if (text.contains("personal story")) {
            options = new String[]{"Coherent", "Slight drift", "Off-topic"};
        } else if (text.contains("repeat back a series")) {
            options = new String[]{"Fully", "Partially", "Incorrect"};
        } else if (text.contains("fluency when speaking")) {
            options = new String[]{"Fluent", "Some pauses", "Frequent pauses"};
        } else if (text.contains("ignore background noise")) {
            options = new String[]{"Very well", "A little distracted", "Cannot focus"};
        } else if (text.contains("board game") || text.contains("metaphor")) {
            options = new String[]{"Yes", "Sometimes", "No"};
        } else {
            options = new String[]{"Never", "Sometimes", "Often", "Always"};
        }

        TypedValue typedValue = new TypedValue();
        getTheme().resolveAttribute(R.attr.customTextColor, typedValue, true);
        int textColor = typedValue.data;

        for (String option : options) {
            RadioButton rb = new RadioButton(this);
            rb.setText(option);
            rb.setTextColor(textColor);
            rb.setTextSize(16);
            rb.setPadding(0, 16, 0, 16);
            radioGroup.addView(rb);
        }
    }

    private void playAudio() {
        Question q = questionList.get(currentQuestionIndex);
        if (q.getQuestionType() == Question.QuestionType.AUDIO_TRANSCRIPTION) {
            if (q.getAudioAssetName() != null) {
                try {
                    mediaPlayer.reset();
                    AssetFileDescriptor afd = getAssets().openFd(q.getAudioAssetName());
                    mediaPlayer.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                    afd.close();
                    mediaPlayer.prepare();
                    mediaPlayer.start();
                } catch (IOException e) {
                    Log.e(TAG, "Error playing asset audio", e);
                    Toast.makeText(this, "Error playing audio file", Toast.LENGTH_SHORT).show();
                }
            } else {
                tts.speak(q.getCorrectAnswer(), TextToSpeech.QUEUE_FLUSH, null, null);
            }
        }
    }

    private void updateScore(String category, int points) {
        if ("ADHD".equals(category)) scoreADHD += points;
        else if ("ASD".equals(category)) scoreASD += points;
        else if ("DYS".equals(category)) scoreDYS += points;
    }

    private void finishAssessment() {
        RandomForestEvaluator.Prediction prediction = RandomForestEvaluator.predict(scoreADHD, scoreASD, scoreDYS);
        
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser != null) {
            db.collection("users").document(firebaseUser.getUid())
                    .update("assessment_taken", true,
                            "last_adhd", scoreADHD,
                            "last_asd", scoreASD,
                            "last_dys", scoreDYS,
                            "diagnosed_condition", prediction.name())
                    .addOnSuccessListener(aVoid -> {
                        Intent intent = new Intent(AssessmentActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error saving assessment: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(Locale.US);
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        super.onDestroy();
        executorService.shutdown();
    }
}
