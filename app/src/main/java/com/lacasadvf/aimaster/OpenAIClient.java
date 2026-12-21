package com.lacasadvf.aimaster;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Minimal Responses API client. Never logs or persists the API key. */
public final class OpenAIClient {
    public interface Callback {
        void onSuccess(String text);
        void onError(String message);
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final String ENDPOINT = "https://api.openai.com/v1/responses";
    private static final String MODEL = "gpt-6.3-astra";

    private OpenAIClient() {}

    public static void send(Context context, String prompt, Callback callback) {
        EXECUTOR.execute(() -> {
            HttpURLConnection connection = null;
            try {
                String apiKey = ApiKeyStore.read(context);
                if (apiKey == null || apiKey.trim().isEmpty()) {
                    throw new IllegalStateException("أضف مفتاح OpenAI API من صفحة الإعدادات أولاً.");
                }
                JSONObject body = new JSONObject();
                body.put("model", MODEL);
                body.put("input", prompt);
                body.put("max_output_tokens", 500);

                connection = (HttpURLConnection) new URL(ENDPOINT).openConnection();
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(20000);
                connection.setReadTimeout(60000);
                connection.setDoOutput(true);
                connection.setRequestProperty("Authorization", "Bearer " + apiKey);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Accept", "application/json");

                byte[] payload = body.toString().getBytes(StandardCharsets.UTF_8);
                connection.setFixedLengthStreamingMode(payload.length);
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(payload);
                }

                int status = connection.getResponseCode();
                InputStream stream = status >= 200 && status < 300
                        ? connection.getInputStream() : connection.getErrorStream();
                String responseBody = readAll(stream);
                JSONObject response = new JSONObject(responseBody);

                if (status < 200 || status >= 300) {
                    String message = "خطأ API (" + status + ")";
                    JSONObject error = response.optJSONObject("error");
                    if (error != null) message += ": " + error.optString("message", "تعذر تنفيذ الطلب");
                    throw new IllegalStateException(message);
                }

                String outputText = response.optString("output_text", "");
                if (outputText.isEmpty()) {
                    JSONArray output = response.optJSONArray("output");
                    if (output != null) {
                        StringBuilder collected = new StringBuilder();
                        for (int i = 0; i < output.length(); i++) {
                            JSONObject item = output.optJSONObject(i);
                            if (item == null) continue;
                            JSONArray content = item.optJSONArray("content");
                            if (content == null) continue;
                            for (int j = 0; j < content.length(); j++) {
                                JSONObject part = content.optJSONObject(j);
                                if (part != null && "output_text".equals(part.optString("type"))) {
                                    collected.append(part.optString("text"));
                                }
                            }
                        }
                        outputText = collected.toString();
                    }
                }
                if (outputText.trim().isEmpty()) {
                    throw new IllegalStateException("وصل رد من OpenAI لكن لم أجد نصاً قابلاً للعرض.");
                }
                callback.onSuccess(outputText.trim());
            } catch (Exception e) {
                String message = e.getMessage();
                callback.onError(message == null ? "تعذر الاتصال بخدمة OpenAI." : message);
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private static String readAll(InputStream stream) throws Exception {
        if (stream == null) return "";
        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) result.append(line);
        }
        return result.toString();
    }
}
