package com.lacasadvf.aimaster;

import android.app.Activity;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.view.accessibility.AccessibilityManager;
import android.os.Bundle;
import android.os.Build;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(13, 18, 25);
    private static final int PANEL = Color.rgb(25, 34, 45);
    private static final int ACCENT = Color.rgb(63, 156, 245);
    private LinearLayout content;
    private TextView pageTitle;
    private boolean diagnosticsVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showHome();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.argb(172, Color.red(color), Color.green(color), Color.blue(color)));
        shape.setCornerRadius(dp(radius));
        shape.setStroke(dp(1), Color.argb(72, 235, 246, 255));
        return shape;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private void addSpace(LinearLayout parent, int height) {
        View space = new View(this);
        parent.addView(space, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private void addLabel(LinearLayout parent, String value, int size, boolean bold) {
        TextView label = text(value, size, Color.WHITE, bold);
        label.setPadding(0, dp(5), 0, dp(5));
        parent.addView(label);
    }

    private void addCard(LinearLayout parent, String heading, String description) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(rounded(PANEL, 22));
        TextView title = text(heading, 17, Color.WHITE, true);
        TextView detail = text(description, 14, Color.rgb(190, 202, 216), false);
        detail.setPadding(0, dp(7), 0, 0);
        card.addView(title);
        card.addView(detail);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(12);
        parent.addView(card, params);
    }

    private void addAction(LinearLayout parent, String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(15);
        button.setTextColor(Color.WHITE);
        button.setBackground(rounded(ACCENT, 1000));
        button.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        params.bottomMargin = dp(10);
        parent.addView(button, params);
    }

    private void buildShell(String title) {
        diagnosticsVisible = false;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(18), dp(18), dp(18), dp(10));

        pageTitle = text(title, 25, Color.WHITE, true);
        pageTitle.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(pageTitle, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(54)));

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(8), 0, dp(12));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(0, dp(8), 0, 0);
        addNavButton(nav, "الرئيسية", () -> showHome());
        addNavButton(nav, "الأدوات", () -> showTools());
        addNavButton(nav, "الإعدادات", () -> showSettings());
        root.addView(nav, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(58)));
        setContentView(root);
    }

    private void addNavButton(LinearLayout nav, String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(12);
        button.setTextColor(Color.WHITE);
        button.setBackgroundColor(Color.TRANSPARENT);
        button.setOnClickListener(v -> action.run());
        nav.addView(button, new LinearLayout.LayoutParams(0, dp(50), 1));
    }

    private void showHome() {
        buildShell("AI MASTER");
        TextView welcome = text("مساعدك الذكي للألعاب", 20, Color.WHITE, true);
        welcome.setGravity(Gravity.CENTER);
        welcome.setPadding(0, dp(18), 0, dp(8));
        content.addView(welcome);
        TextView intro = text(
                "أهلاً بك. من هنا يمكنك فحص جاهزية هاتفك وإدارة إعدادات المساعد.",
                15, Color.rgb(198, 209, 221), false);
        intro.setGravity(Gravity.CENTER);
        intro.setPadding(dp(8), 0, dp(8), dp(18));
        content.addView(intro);

        addCard(content, "لوحة التحكم",
                "تابع حالة الأذونات وإعدادات تشغيل المساعد من مكان واحد.");
        addAction(content, "فحص جاهزية الهاتف", () -> showDiagnostics());
        addAction(content, "تفعيل المساعد العائم ✦", () -> {
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "امنح إذن الظهور فوق التطبيقات لتفعيل الفقاعة.", Toast.LENGTH_LONG).show();
                openOverlaySettings();
                return;
            }
            try {
                startService(new Intent(this, AssistantBubbleService.class));
                Toast.makeText(this, "ظهرت فقاعة AI MASTER العائمة.", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "تعذر تفعيل المساعد العائم.", Toast.LENGTH_LONG).show();
            }
        });
        addAction(content, "استكشاف الأدوات", () -> showTools());

        addCard(content, "حالة الإصدار",
                "الإصدار 0.3.0 • خدمة التحكم المصرّح بها قيد التجربة. اللعب التلقائي غير مفعّل بعد.");
    }

    private void showTools() {
        buildShell("الأدوات");
        addCard(content, "فحص الجهاز",
                "اعرض إصدار أندرويد وحالة الإذن المطلوب للظهور فوق التطبيقات.");
        addAction(content, "تشغيل فحص الجهاز", () -> showDiagnostics());
        addCard(content, "النافذة العائمة",
                "يتطلب إظهار عناصر فوق التطبيقات موافقتك من إعدادات أندرويد.");
        addAction(content, "إعداد إذن الظهور فوق التطبيقات", () -> openOverlaySettings());
        addAction(content, "إعداد خدمة إمكانية الوصول", () -> openAccessibilitySettings());
        addCard(content, "مساعدة الألعاب",
                "سيتم تفعيل تحليل الشاشة وأدوات المساعدة بعد إضافة خدماتها واختبارها. لا ينفذ هذا الإصدار نقرات داخل الألعاب.");
    }

    private void showSettings() {
        buildShell("الإعدادات");

        addCard(content, "مركز مزودي الذكاء الاصطناعي",
                "يدعم OpenRouter الذي يتيح الوصول إلى مئات النماذج من أكثر من 100 مزود، كما يمكنك إدخال رابط API متوافق مع OpenAI لأي مزود آخر.");
        EditText apiKeyInput = new EditText(this);
        apiKeyInput.setSingleLine(true);
        apiKeyInput.setTextSize(14);
        apiKeyInput.setTextColor(Color.WHITE);
        apiKeyInput.setHintTextColor(Color.rgb(150, 164, 180));
        apiKeyInput.setHint("مفتاح API للمزود أو OpenRouter");
        apiKeyInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        apiKeyInput.setPadding(dp(14), dp(12), dp(14), dp(12));
        apiKeyInput.setBackground(rounded(PANEL, 12));
        LinearLayout.LayoutParams keyParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(54));
        keyParams.bottomMargin = dp(10);
        content.addView(apiKeyInput, keyParams);

        EditText endpointInput = new EditText(this);
        endpointInput.setSingleLine(true);
        endpointInput.setTextColor(Color.WHITE);
        endpointInput.setHintTextColor(Color.rgb(150, 164, 180));
        endpointInput.setText(AIProviderSettings.endpoint(this));
        endpointInput.setTextSize(12);
        endpointInput.setPadding(dp(14), dp(10), dp(14), dp(10));
        endpointInput.setBackground(rounded(PANEL, 12));
        content.addView(endpointInput, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        addLabel(content, "رابط Chat Completions API (HTTPS)", 13, true);

        EditText modelInput = new EditText(this);
        modelInput.setSingleLine(true);
        modelInput.setTextColor(Color.WHITE);
        modelInput.setHintTextColor(Color.rgb(150, 164, 180));
        modelInput.setText(AIProviderSettings.model(this));
        modelInput.setHint("معرف النموذج مثل provider/model");
        modelInput.setTextSize(13);
        modelInput.setPadding(dp(14), dp(10), dp(14), dp(10));
        modelInput.setBackground(rounded(PANEL, 12));
        content.addView(modelInput, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        addLabel(content, "معرف النموذج", 13, true);

        addAction(content, "حفظ إعدادات المزود والنموذج", () -> {
            try {
                AIProviderSettings.save(this, endpointInput.getText().toString(),
                        modelInput.getText().toString());
                Toast.makeText(this, "تم حفظ إعدادات الاتصال", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        TextView keyStatus = text(ApiKeyStore.hasKey(this)
                ? "الحالة: يوجد مفتاح محفوظ على هذا الهاتف"
                : "الحالة: لم تتم إضافة مفتاح بعد", 13,
                Color.rgb(190, 202, 216), false);
        keyStatus.setPadding(0, dp(2), 0, dp(10));
        content.addView(keyStatus);

        addAction(content, "حفظ المفتاح / استبدال المفتاح الحالي", () -> {
            String value = apiKeyInput.getText().toString().trim();
            if (value.length() < 16) {
                Toast.makeText(this, "أدخل مفتاح API صالحاً من مزود الخدمة.", Toast.LENGTH_LONG).show();
                return;
            }
            try {
                ApiKeyStore.save(this, value);
                apiKeyInput.setText("");
                keyStatus.setText("الحالة: تم حفظ المفتاح مشفّراً على هذا الهاتف");
                Toast.makeText(this, "تم حفظ المفتاح بأمان على الجهاز", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "تعذر حفظ المفتاح: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
        addAction(content, "اختبار اتصال OpenAI", () -> {
            Toast.makeText(this, "جارٍ اختبار اتصال مزود الذكاء الاصطناعي...", Toast.LENGTH_SHORT).show();
            OpenAIClient.send(getApplicationContext(),
                    "أجب بالعربية بجملة قصيرة: هل اتصال AI MASTER بمزود الذكاء الاصطناعي يعمل؟",
                    new OpenAIClient.Callback() {
                        @Override public void onSuccess(String answer) {
                            runOnUiThread(() -> new android.app.AlertDialog.Builder(MainActivity.this)
                                    .setTitle("نجح اتصال مزود الذكاء الاصطناعي")
                                    .setMessage(answer)
                                    .setPositiveButton("حسناً", null)
                                    .show());
                        }
                        @Override public void onError(String message) {
                            runOnUiThread(() -> new android.app.AlertDialog.Builder(MainActivity.this)
                                    .setTitle("فشل الاتصال")
                                    .setMessage(message)
                                    .setPositiveButton("حسناً", null)
                                    .show());
                        }
                    });
        });
        addAction(content, "حذف المفتاح المحفوظ", () -> {
            ApiKeyStore.clear(this);
            apiKeyInput.setText("");
            keyStatus.setText("الحالة: لم تتم إضافة مفتاح بعد");
            Toast.makeText(this, "تم حذف المفتاح من هذا الجهاز", Toast.LENGTH_SHORT).show();
        });
        addCard(content, "معلومة عن التوافق",
                "يعمل الاتصال المباشر مع المزودين الذين يقدمون واجهة OpenAI-compatible. ليس كل موقع ذكاء اصطناعي يتيح API أو يستخدم الصيغة نفسها. OpenRouter يوفر بوابة موحدة لأكثر من 100 مزود ومئات النماذج.\n\nتنبيه أمني",
                "المفتاح محفوظ مشفّراً باستخدام Android Keystore. إدخاله داخل التطبيق يجعل المفتاح متاحاً للتطبيق على جهازك؛ للاستخدام العام أو توزيع التطبيق يُفضّل تمرير الطلبات عبر خادم آمن حتى لا يمكن استخراج مفتاحك من التطبيق أو حركة الشبكة.");

        addCard(content, "أذونات التطبيق",
                "يمكنك مراجعة إذن الظهور فوق التطبيقات من إعدادات النظام.");
        addAction(content, "فتح إعدادات الظهور فوق التطبيقات", () -> openOverlaySettings());
        addAction(content, "معلومات التطبيق", () -> {
            try {
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "تعذر فتح إعدادات التطبيق", Toast.LENGTH_SHORT).show();
            }
        });
        addCard(content, "الخصوصية والسلامة",
                "لن يبدأ التطبيق تسجيل الشاشة أو تنفيذ أي إجراء دون موافقتك الصريحة. يمكنك إيقاف الأذونات من إعدادات أندرويد.");
        addCard(content, "حول AI MASTER",
                "مساعد ألعاب لنظام أندرويد. هذه نسخة أولية، والميزات المتقدمة ما زالت قيد التطوير.");
    }

    private void showDiagnostics() {
        buildShell("فحص الجاهزية");
        diagnosticsVisible = true;
        boolean overlay = Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this);
        addCard(content, "إصدار أندرويد", "Android " + Build.VERSION.RELEASE
                + " (API " + Build.VERSION.SDK_INT + ")");
        addCard(content, "إذن الظهور فوق التطبيقات",
                overlay ? "مسموح" : "غير ممنوح — افتح الإعدادات لمنحه إذا رغبت.");
        addCard(content, "خدمة التحكم المساعد",
                isAccessibilityEnabled() ? "مفعّلة — يمكن للتطبيق قراءة عناصر الواجهة وتنفيذ إيماءات بعد موافقتك." : "غير مفعّلة — افتح إعدادات إمكانية الوصول وفعّل AI MASTER.");
        addCard(content, "حالة المساعد",
                "إصدار تأسيسي للتحكم المصرّح به. تحليل الشاشة بالذكاء الاصطناعي واللعب التلقائي يحتاجان إلى ربط خدمة النموذج واختبارهما لاحقاً.");
        if (!isAccessibilityEnabled()) addAction(content, "تفعيل خدمة إمكانية الوصول", () -> openAccessibilitySettings());
        if (!overlay) {
            addAction(content, "منح إذن الظهور فوق التطبيقات", () -> openOverlaySettings());
        }
        addAction(content, "إعادة الفحص", () -> showDiagnostics());
        addAction(content, "العودة للرئيسية", () -> showHome());
    }

    private boolean isAccessibilityEnabled() {
        AccessibilityManager manager = (AccessibilityManager) getSystemService(ACCESSIBILITY_SERVICE);
        if (manager == null) return false;

        final String appPackage = getPackageName();
        final String fullServiceName = AIControlService.class.getName();
        final String shortServiceId = appPackage + "/." + AIControlService.class.getSimpleName();
        final String fullServiceId = appPackage + "/" + fullServiceName;

        for (AccessibilityServiceInfo info :
                manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
            // Android/OEM versions may format getId() differently. Prefer the resolved
            // component's package + class, then accept both documented ID formats.
            android.content.pm.ResolveInfo resolved = info.getResolveInfo();
            if (resolved != null && resolved.serviceInfo != null) {
                String servicePackage = resolved.serviceInfo.packageName;
                String serviceName = resolved.serviceInfo.name;
                if (appPackage.equals(servicePackage) &&
                        (fullServiceName.equals(serviceName) ||
                         (serviceName != null && serviceName.endsWith("." + AIControlService.class.getSimpleName())))) {
                    return true;
                }
            }

            String id = info.getId();
            if (id != null && (id.equalsIgnoreCase(shortServiceId) ||
                               id.equalsIgnoreCase(fullServiceId))) {
                return true;
            }
        }
        return false;
    }

    private void openAccessibilitySettings() {
        try {
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        } catch (Exception e) {
            Toast.makeText(this, "تعذر فتح إعدادات إمكانية الوصول", Toast.LENGTH_LONG).show();
        }
    }

    private void openOverlaySettings() {
        if (Build.VERSION.SDK_INT < 23) {
            Toast.makeText(this, "هذا الإذن غير مطلوب على إصدار أندرويد الحالي", Toast.LENGTH_LONG).show();
            return;
        }
        if (Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "الإذن ممنوح بالفعل", Toast.LENGTH_SHORT).show();
            showDiagnostics();
            return;
        }
        try {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "تعذر فتح إعدادات الإذن", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Re-check after the user returns from Android Accessibility settings.
        if (diagnosticsVisible) showDiagnostics();
    }
}
