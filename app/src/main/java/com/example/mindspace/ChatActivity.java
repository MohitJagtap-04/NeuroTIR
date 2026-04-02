package com.example.mindspace;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.java.ChatFutures;
import com.google.ai.client.generativeai.java.GenerativeModelFutures;
import com.google.ai.client.generativeai.type.Content;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.ai.client.generativeai.type.GenerationConfig;
import com.google.ai.client.generativeai.type.RequestOptions;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private static final String TAG = "ChatActivity";
    private RecyclerView recyclerView;
    private ChatAdapter adapter;
    private List<Message> messageList;
    private EditText etMessage;
    private ChatFutures chat;
    private ProgressBar progressBar;
    private ImageButton btnSend;
    private final Executor executor = Executors.newFixedThreadPool(4);

    // API Key for Clover
    private static final String API_KEY = "AIzaSyDU2GU7aJvkN__e_nNeBjuxOnby6Ek0Pmk";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        recyclerView = findViewById(R.id.recyclerView);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        progressBar = findViewById(R.id.progressBar);

        messageList = new ArrayList<>();
        adapter = new ChatAdapter(messageList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);

        // Reverting to short model name as the SDK handles the "models/" prefix internally.
        initializeChat("gemini-1.5-flash"); 

        btnSend.setOnClickListener(v -> {
            String text = etMessage.getText().toString().trim();
            if (!text.isEmpty()) {
                if (chat != null) {
                    sendMessage(text);
                    etMessage.setText("");
                } else {
                    Toast.makeText(this, "Reconnecting to Clover...", Toast.LENGTH_SHORT).show();
                    initializeChat("gemini-1.5-flash");
                }
            }
        });
    }

    private void initializeChat(String modelName) {
        try {
            Log.d(TAG, "Initializing Clover with model: " + modelName);
            
            GenerationConfig.Builder configBuilder = new GenerationConfig.Builder();
            configBuilder.temperature = 0.7f;
            GenerationConfig generationConfig = configBuilder.build();

            Content systemInstruction = new Content.Builder()
                .addText("You are Clover, a supportive and empathetic AI companion for NeuroTIR, an app designed for neurodivergent individuals (ADHD, Autism, Dyslexia). " +
                        "Your goal is to provide emotional support, listen without judgment, and offer gentle encouragement. " +
                        "Keep your responses concise, friendly, and focused on the user's well-being. " +
                        "Always maintain context of the conversation. Do not use markdown like bold or bullet points.")
                .build();

            // v1beta is required for system_instruction support.
            RequestOptions requestOptions = new RequestOptions(Long.MAX_VALUE, "v1beta");

            // Gemini 1.0 Pro doesn't support system instructions, so we only use them for 1.5 models.
            Content effectiveSystemInstruction = modelName.contains("1.5") ? systemInstruction : null;

            GenerativeModel gm = new GenerativeModel(
                modelName,
                API_KEY,
                generationConfig,
                null, // safetySettings
                requestOptions, 
                null, // tools
                null, // toolConfig
                effectiveSystemInstruction 
            );
            
            GenerativeModelFutures model = GenerativeModelFutures.from(gm);
            chat = model.startChat();
            
            if (messageList.isEmpty()) {
                addMessage("Hi! I'm Clover. I'm here to listen and support you. How are you feeling today?", false);
            }

        } catch (Exception e) {
            Log.e(TAG, "Init Error", e);
            if (modelName.equals("gemini-1.5-flash")) {
                Log.d(TAG, "Retrying with fallback model gemini-1.0-pro");
                initializeChat("gemini-1.0-pro");
            } else {
                addMessage("System: Clover is having trouble waking up. (Error: " + e.getMessage() + ")", false);
            }
        }
    }

    private void sendMessage(String userText) {
        addMessage(userText, true);
        setLoading(true);
        
        Content userContent = new Content.Builder().addText(userText).build();
        
        try {
            ListenableFuture<GenerateContentResponse> response = chat.sendMessage(userContent);

            Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
                @Override
                public void onSuccess(GenerateContentResponse result) {
                    runOnUiThread(() -> {
                        setLoading(false);
                        try {
                            String botText = result.getText();
                            if (botText != null && !botText.isEmpty()) {
                                addMessage(botText, false);
                            } else {
                                addMessage("Clover: I'm listening, but I'm not sure how to respond to that. Could you try saying it differently?", false);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error getting response text", e);
                            addMessage("Clover: I'm sorry, I'm having trouble processing that right now.", false);
                        }
                    });
                }

                @Override
                public void onFailure(Throwable t) {
                    runOnUiThread(() -> {
                        setLoading(false);
                        Log.e(TAG, "Chat failed", t);
                        String errorMsg = t.getMessage();
                        
                        if (errorMsg != null && (errorMsg.contains("404") || errorMsg.contains("not found"))) {
                             if (!messageList.get(messageList.size()-1).getText().startsWith("System:")) {
                                 addMessage("System: Model not found. Switching to stable backup...", false);
                             }
                             initializeChat("gemini-1.0-pro");
                             return;
                        }

                        if (errorMsg != null) {
                            if (errorMsg.contains("API_KEY_INVALID") || errorMsg.contains("API key not valid")) {
                                addMessage("System: Invalid API Key. The bot cannot connect.", false);
                            } else if (errorMsg.contains("403") || errorMsg.contains("PERMISSION_DENIED")) {
                                addMessage("System: Service unavailable (403).", false);
                            } else if (errorMsg.contains("429") || errorMsg.contains("QUOTA_EXCEEDED")) {
                                addMessage("System: Too many messages. Please wait a minute.", false);
                            } else if (errorMsg.toLowerCase().contains("network") || errorMsg.toLowerCase().contains("unable to resolve host")) {
                                addMessage("System: Network error.", false);
                            } else {
                                addMessage("System Error: " + errorMsg, false);
                            }
                        } else {
                            addMessage("System: An unknown error occurred.", false);
                        }
                    });
                }
            }, executor);
        } catch (Exception e) {
            setLoading(false);
            Log.e(TAG, "SendMessage Exception", e);
            addMessage("System Error: " + e.getMessage(), false);
        }
    }

    private void addMessage(String text, boolean isUser) {
        runOnUiThread(() -> {
            messageList.add(new Message(text, isUser));
            adapter.notifyItemInserted(messageList.size() - 1);
            recyclerView.scrollToPosition(messageList.size() - 1);
        });
    }

    private void setLoading(boolean isLoading) {
        runOnUiThread(() -> {
            if (progressBar != null) {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
            if (btnSend != null) {
                btnSend.setEnabled(!isLoading);
                btnSend.setAlpha(isLoading ? 0.5f : 1.0f);
            }
        });
    }
}
