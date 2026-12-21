package com.lacasadvf.aimaster;

import android.content.Context;
import android.content.SharedPreferences;

/** Non-secret routing settings. API keys remain encrypted by ApiKeyStore. */
public final class AIProviderSettings {
    private static final String PREFS = "ai_provider_routing";
    private static final String ENDPOINT = "chat_completions_endpoint";
    private static final String MODEL = "model_id";
    public static final String DEFAULT_ENDPOINT = "https://openrouter.ai/api/v1/chat/completions";
    public static final String DEFAULT_MODEL = "openai/gpt-4o-mini";

    private AIProviderSettings() {}

    public static void save(Context context, String endpoint, String model) {
        if (endpoint == null || !endpoint.startsWith("https://")) {
            throw new IllegalArgumentException("يجب أن يبدأ رابط API بـ https://");
        }
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("أدخل معرف النموذج");
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(ENDPOINT, endpoint.trim())
                .putString(MODEL, model.trim())
                .apply();
    }

    public static String endpoint(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(ENDPOINT, DEFAULT_ENDPOINT);
    }

    public static String model(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(MODEL, DEFAULT_MODEL);
    }
}
