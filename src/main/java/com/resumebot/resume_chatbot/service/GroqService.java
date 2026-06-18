package com.resumebot.resume_chatbot.service;

import okhttp3.*;
import org.json.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GroqService {

    @Value("${groq.api.key}")
    private String apiKey;

    private static final String URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final OkHttpClient client = new OkHttpClient();

    public String analyze(String resume, String jobDesc) throws Exception {

        String prompt = "Analyze this resume for the job below.\n\n" +
                "RESUME:\n" + resume + "\n\n" +
                "JOB DESCRIPTION:\n" + jobDesc + "\n\n" +
                "Reply in this exact format:\n" +
                "MATCH: X/10\n" +
                "STRENGTHS:\n- point 1\n- point 2\n" +
                "MISSING SKILLS:\n- point 1\n- point 2\n" +
                "TIPS:\n- point 1\n- point 2";

        // Build message
        JSONObject message = new JSONObject();
        message.put("role", "user");
        message.put("content", prompt);

        JSONArray messages = new JSONArray();
        messages.put(message);

        // Build body
        JSONObject body = new JSONObject();
        body.put("model", "llama-3.1-8b-instant");
        body.put("messages", messages);
        body.put("max_tokens", 400);
        body.put("temperature", 0.7);

        Request req = new Request.Builder()
                .url(URL)
                .post(RequestBody.create(
                        body.toString(), MediaType.parse("application/json")))
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .build();

        Response res = client.newCall(req).execute();
        String rawResponse = res.body().string();
        System.out.println("Groq Response: " + rawResponse); // debug

        JSONObject json = new JSONObject(rawResponse);

        // Check for errors
        if (json.has("error")) {
            return "API Error: " + json.getJSONObject("error").getString("message");
        }

        // Extract response
        return json.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content");
    }
}