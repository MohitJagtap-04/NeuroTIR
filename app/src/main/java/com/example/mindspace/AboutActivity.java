package com.example.mindspace;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        String type = getIntent().getStringExtra("TYPE");
        String title = getIntent().getStringExtra("TITLE");
        
        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvContent = findViewById(R.id.tvContent);
        ImageButton btnBack = findViewById(R.id.btnBack);

        if (title != null) tvTitle.setText(title);
        btnBack.setOnClickListener(v -> finish());

        if (type != null) {
            tvContent.setText(getContentForType(type));
        }
    }

    private String getContentForType(String type) {
        switch (type) {
            case "ABOUT":
                return "NeuroTIR is a dedicated platform designed to empower neurodiverse individuals through the power of music and cognitive play.\n\nOur mission is to provide accessible, engaging, and science-backed tools that help users build focus, emotional regulation, and cognitive skills in a supportive environment.\n\nDeveloped with care for the neurodivergent community.";
            case "PRIVACY":
                return "Your privacy is our priority. NeuroTIR collects minimal data required to personalize your experience.\n\n- We secure your assessment results to track progress.\n- Your audio recordings for exercises are processed locally when possible.\n- We never sell your data to third parties.\n\nYou can request data deletion at any time from the account settings.";
            case "SECURITY":
                return "NeuroTIR uses industry-standard encryption to protect your account and data.\n\n- Firebase Authentication ensures secure login.\n- Cloud Firestore uses security rules to restrict data access to only you.\n- Regular security audits are performed to keep your journey safe.";
            case "WHATS_NEW":
                return "What's New in Version 1.0.0:\n\n- Initial release of NeuroTIR.\n- AI-Powered Chatbot for personalized assistance.\n- Music Therapy playlists curated for focus.\n- Cognitive games for memory and attention.\n- Detailed assessment and reporting tools.";
            case "FAQ":
                return "Q: How do I take an assessment?\nA: New users are prompted automatically. Existing users can retake it from the menu.\n\nQ: Is the chatbot a real doctor?\nA: No, the AI chatbot provides support and suggestions but is not a clinical tool.\n\nQ: Can I use the app offline?\nA: Some features like Music and Games work offline once loaded, but sync requires an internet connection.";
            case "HELP":
                return "Need help? Contact our support team at support@neurotir.com.\n\nCommon Help Topics:\n- Resetting your password\n- Understanding your report scores\n- Troubleshooting audio playback\n- Navigating the dashboard";
            case "FEEDBACK":
                return "We value your input! Help us make NeuroTIR better by sharing your thoughts.\n\nPlease email us at feedback@neurotir.com or use our community forums.\n\nTell us what features you'd like to see next!";
            default:
                return "Information for this section is coming soon. Stay tuned for updates!";
        }
    }
}
