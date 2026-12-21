package com.lacasadvf.aimaster;

import android.app.AlertDialog;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * User-started floating AI MASTER orb.
 * The command dialog is a UI shell; model execution is intentionally not faked.
 */
public class AssistantBubbleService extends Service {
    private WindowManager windowManager;
    private View bubble;
    private boolean showing = false;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "امنح إذن الظهور فوق التطبيقات أولاً", Toast.LENGTH_LONG).show();
            stopSelf();
            return START_NOT_STICKY;
        }
        showBubble();
        return START_NOT_STICKY;
    }

    private GradientDrawable glass(int fill, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(fill);
        d.setCornerRadius(1000f);
        d.setStroke(2, stroke);
        return d;
    }

    private void showBubble() {
        if (showing) return;
        TextView orb = new TextView(this);
        orb.setText("✦");
        orb.setTextSize(27);
        orb.setTextColor(Color.WHITE);
        orb.setTypeface(Typeface.DEFAULT_BOLD);
        orb.setGravity(Gravity.CENTER);
        orb.setBackground(glass(Color.argb(220, 35, 105, 170), Color.argb(210, 190, 225, 255)));
        orb.setElevation(18f);
        orb.setOnClickListener(v -> showCommandDialog());

        int type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                dp(60), dp(60), type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        params.x = dp(12);
        params.y = 0;
        try {
            windowManager.addView(orb, params);
            bubble = orb;
            showing = true;
        } catch (Exception e) {
            Toast.makeText(this, "تعذر إظهار الفقاعة العائمة", Toast.LENGTH_LONG).show();
            stopSelf();
        }
    }

    private void showCommandDialog() {
        final EditText command = new EditText(this);
        command.setTextColor(Color.WHITE);
        command.setHintTextColor(Color.LTGRAY);
        command.setHint("اكتب أمرك للمساعد...");
        command.setTextSize(16);
        command.setMinLines(2);
        command.setGravity(Gravity.TOP | Gravity.RIGHT);
        command.setPadding(dp(14), dp(12), dp(14), dp(12));
        command.setBackground(glass(Color.rgb(29, 39, 53), Color.rgb(110, 170, 225)));

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(18), dp(12), dp(18), dp(8));
        layout.setBackground(glass(Color.rgb(20, 29, 42), Color.rgb(125, 190, 235)));
        TextView heading = new TextView(this);
        heading.setText("AI MASTER  •  مساعدك");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(18);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setPadding(0, 0, 0, dp(12));
        layout.addView(heading);
        layout.addView(command, new LinearLayout.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT, dp(105)));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(layout)
                .setPositiveButton("إرسال الأمر", (d, which) -> {
                    String value = command.getText().toString().trim();
                    if (!value.isEmpty()) {
                        Toast.makeText(this, "جارٍ إرسال الأمر إلى OpenAI...", Toast.LENGTH_SHORT).show();
                        OpenAIClient.send(getApplicationContext(), value, new OpenAIClient.Callback() {
                            @Override public void onSuccess(String answer) {
                                mainHandler.post(() -> showModelReply(answer));
                            }
                            @Override public void onError(String message) {
                                mainHandler.post(() -> Toast.makeText(AssistantBubbleService.this,
                                        message, Toast.LENGTH_LONG).show());
                            }
                        });
                    }
                })
                .setNegativeButton("إغلاق", (d, which) -> d.dismiss())
                .setNeutralButton("إيقاف الفقاعة", (d, which) -> stopSelf())
                .create();
        try {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
                dialog.getWindow().setBackgroundDrawable(glass(Color.rgb(20, 29, 42), Color.rgb(125, 190, 235)));
            }
            dialog.show();
        } catch (Exception e) {
            Toast.makeText(this, "تعذر فتح نافذة الأوامر", Toast.LENGTH_SHORT).show();
        }
    }

    private void showModelReply(String answer) {
        TextView reply = new TextView(this);
        reply.setText(answer);
        reply.setTextColor(Color.WHITE);
        reply.setTextSize(16);
        reply.setPadding(dp(18), dp(16), dp(18), dp(16));
        reply.setBackground(glass(Color.rgb(20, 29, 42), Color.rgb(125, 190, 235)));
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("رد OpenAI")
                .setView(reply)
                .setPositiveButton("حسناً", (d, w) -> d.dismiss())
                .create();
        try {
            dialog.show();
            if (dialog.getWindow() != null) {
                dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
            }
        } catch (Exception e) {
            Toast.makeText(this, answer, Toast.LENGTH_LONG).show();
        }
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onDestroy() {
        if (bubble != null && windowManager != null) {
            try { windowManager.removeView(bubble); } catch (Exception ignored) {}
        }
        bubble = null;
        showing = false;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
