package com.example.shrikant;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private EditText editTextInput;
    private ProgressBar progressBar;
    private List<Message> messages;
    private MessageAdapter adapter;
    private OkHttpClient client;
    private static final String API_KEY = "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";
    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        editTextInput = findViewById(R.id.editTextInput);
        progressBar = findViewById(R.id.progressBar);

        messages = new ArrayList<>();
        adapter = new MessageAdapter(messages);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        client = new OkHttpClient();

        findViewById(R.id.sendButton).setOnClickListener(v -> sendMessage());
        editTextInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });

        // New: Logout button listener
        findViewById(R.id.logoutButton).setOnClickListener(v -> logout());

        // Welcome message
        messages.add(new Message("Hi! I'm your Coding Assistant. Ask me about Android, Java, or any coding topic!", false));
        adapter.notifyItemInserted(messages.size() - 1);
        scrollToBottom();
    }

    private void sendMessage() {
        String input = editTextInput.getText().toString().trim();
        if (input.isEmpty()) return;

        messages.add(new Message(input, true));
        adapter.notifyItemInserted(messages.size() - 1);
        editTextInput.setText("");
        scrollToBottom();
        progressBar.setVisibility(View.VISIBLE);

        // Groq/OpenAI-compatible payload
        JsonObject json = new JsonObject();
        json.addProperty("model", "llama-3.1-8b-instant"); // Updated to current supported model

        JsonArray messagesArray = new JsonArray();
        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", input);
        messagesArray.add(userMsg);
        json.add("messages", messagesArray);

        json.addProperty("max_tokens", 200);
        String jsonString = new Gson().toJson(json);

        RequestBody body = RequestBody.create(jsonString, MediaType.get("application/json; charset=utf-8"));
        Request request = new Request.Builder()
                .url(API_URL)
                .header("Authorization", "Bearer " + API_KEY)
                .post(body)
                .build();

        // Retry with exponential backoff
        retryRequest(request, 0, 3);
    }

    private void retryRequest(Request request, int attempt, int maxRetries) {
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    if (attempt < maxRetries) {
                        long delay = (long) Math.pow(2, attempt) * 1000; // 1s, 2s, 4s
                        Toast.makeText(MainActivity.this, "Retry in " + delay + "ms (" + (attempt + 1) + "/" + maxRetries + ")", Toast.LENGTH_SHORT).show();
                        new Handler(Looper.getMainLooper()).postDelayed(() -> retryRequest(request, attempt + 1, maxRetries), delay);
                    } else {
                        Toast.makeText(MainActivity.this, "Connection failed. Check internet.", Toast.LENGTH_SHORT).show();
                        messages.add(new Message("Sorry, network error. Try again!", false));
                        adapter.notifyItemInserted(messages.size() - 1);
                        scrollToBottom();
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseBody = response.body().string();
                    JsonObject respJson = new Gson().fromJson(responseBody, JsonObject.class);
                    String aiMessage = respJson.getAsJsonArray("choices").get(0).getAsJsonObject()
                            .getAsJsonObject("message").get("content").getAsString();

                    runOnUiThread(() -> {
                        progressBar.setVisibility(View.GONE);
                        messages.add(new Message(aiMessage.trim(), false));
                        adapter.notifyItemInserted(messages.size() - 1);
                        scrollToBottom();
                    });
                } else if (response.code() == 429 && attempt < maxRetries) {
                    runOnUiThread(() -> {
                        progressBar.setVisibility(View.GONE);
                        long delay = (long) Math.pow(2, attempt) * 1000;
                        Toast.makeText(MainActivity.this, "Rate limit – retry in " + delay + "ms", Toast.LENGTH_SHORT).show();
                        new Handler(Looper.getMainLooper()).postDelayed(() -> retryRequest(request, attempt + 1, maxRetries), delay);
                    });
                } else {
                    // Debug: Show exact error code and body
                    String errorBody = response.body() != null ? response.body().string() : "No body";
                    runOnUiThread(() -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(MainActivity.this, "API Error " + response.code() + ": " + errorBody, Toast.LENGTH_LONG).show();
                        messages.add(new Message("API issue (code " + response.code() + "). Check key?", false));
                        adapter.notifyItemInserted(messages.size() - 1);
                        scrollToBottom();
                    });
                }
            }
        });
    }

    // New: Logout method
    private void logout() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        prefs.edit().putBoolean("isLoggedIn", false).apply();
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    private void scrollToBottom() {
        if (!messages.isEmpty()) {
            recyclerView.scrollToPosition(messages.size() - 1);
        }
    }
}