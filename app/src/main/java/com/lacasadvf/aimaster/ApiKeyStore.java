package com.lacasadvf.aimaster;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Stores the user's API key encrypted with an Android Keystore AES-GCM key.
 * The plaintext key is never written to preferences or logs.
 */
public final class ApiKeyStore {
    private static final String STORE = "ai_master_secure_settings";
    private static final String KEY_ALIAS = "ai_master_openai_key_v1";
    private static final String VALUE = "openai_key_ciphertext";
    private static final String IV = "openai_key_iv";

    private ApiKeyStore() {}

    private static SecretKey getOrCreateSecretKey() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);
        java.security.Key existing = keyStore.getKey(KEY_ALIAS, null);
        if (existing instanceof SecretKey) return (SecretKey) existing;

        KeyGenerator generator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build());
        return generator.generateKey();
    }

    public static synchronized void save(Context context, String apiKey) throws Exception {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("المفتاح فارغ");
        }
        String normalized = apiKey.trim();
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey());
        byte[] encrypted = cipher.doFinal(normalized.getBytes(StandardCharsets.UTF_8));
        SharedPreferences prefs = context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
        boolean saved = prefs.edit()
                .putString(VALUE, Base64.encodeToString(encrypted, Base64.NO_WRAP))
                .putString(IV, Base64.encodeToString(cipher.getIV(), Base64.NO_WRAP))
                .commit();
        if (!saved) throw new IllegalStateException("تعذر حفظ المفتاح");
    }

    public static synchronized String read(Context context) throws Exception {
        SharedPreferences prefs = context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
        String encoded = prefs.getString(VALUE, null);
        String encodedIv = prefs.getString(IV, null);
        if (encoded == null || encodedIv == null) return null;

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(),
                new GCMParameterSpec(128, Base64.decode(encodedIv, Base64.NO_WRAP)));
        byte[] plain = cipher.doFinal(Base64.decode(encoded, Base64.NO_WRAP));
        return new String(plain, StandardCharsets.UTF_8);
    }

    public static synchronized void clear(Context context) {
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)
                .edit().remove(VALUE).remove(IV).commit();
        try {
            KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
            keyStore.load(null);
            keyStore.deleteEntry(KEY_ALIAS);
        } catch (Exception ignored) {
            // The encrypted value has already been removed.
        }
    }

    public static boolean hasKey(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
        return prefs.contains(VALUE) && prefs.contains(IV);
    }
}
