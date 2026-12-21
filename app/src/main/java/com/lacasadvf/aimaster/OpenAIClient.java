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

/**
 * OpenAI-compatible Chat Completions client.
 * Works with OpenRouter and providers exposing a compatible HTTPS endpoint.
 */
public final class OpenAIClient {
    public interface Callback {
        void onSuccess(String text);
        void onError(String message);
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private OpenAIClient() {}

    public static void send(Context context, String prompt, Callback callback) {
        EXECUTOR.execute(() -> {
            HttpURLConnection connection = null;
            try {
                String apiKey = ApiKeyStore.read(context);
                if (apiKey == null || apiKey.trim().isEmpty()) {
                    throw new IllegalStateException("أضف مفتاح مزود الذكاء الاصطناعي من الإعدادات أولاً.");
                }

                JSONObject body = new JSONObject();
                body.put("model", AIProviderSettings.model(context));
                JSONArray messages = new JSONArray();
                JSONObject system = new JSONObject();
                system.put("role", "system");
                system.put("content", "أنت مساعد AI MASTER. أجب بالعربية بوضوح. لا تدّع تنفيذ أي إجراء على الهاتف؛ أنت تقدم إرشادات فقط ما لم تتوفر أداة تنفيذ موثوقة.");
                messages.put(system);
                JSONObject user = new JSONObject();
                user.put("role", "user");
                user.put("content", prompt);
                messages.put(user);
                body.put("messages", messages);
                body.put("temperature", 0.2);
                body.put("max_tokens", 700);

                connection = (HttpURLConnection) new URL(AIProviderSettings.endpoint(context)).openConnection();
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
                JSONObject response = new JSONObject(readAll(stream));

                if (status < 200 || status >= 300) {
                    String message = "خطأ API (" + status + ")";
                    JSONObject error = response.optJSONObject("error");
                    if (error != null) message += ": " + error.optString("message", "تعذر تنفيذ الطلب");
                    throw new IllegalStateException(message);
                }

                JSONArray choices = response.optJSONArray("choices");
                if (choices == null || choices.length() == 0) {
                    throw new IllegalStateException("لم يُرجع المزود أي إجابة.");
                }
                JSONObject message = choices.getJSONObject(0).optJSONObject("message");
                String answer = message == null ? "" : message.optString("content", "");
                if (answer.trim().isEmpty()) throw new IllegalStateException("وصل رد فارغ من مزود الذكاء الاصطناعي.");
                callback.onSuccess(answer.trim());
            } catch (Exception e) {
                String message = e.getMessage();
                callback.onError(message == null ? "تعذر الاتصال بمزود الذكاء الاصطناعي." : message);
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
