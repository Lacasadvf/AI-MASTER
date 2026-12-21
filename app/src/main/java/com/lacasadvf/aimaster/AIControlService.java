package com.lacasadvf.aimaster;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Build;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

/**
 * User-enabled accessibility bridge. It never starts gameplay by itself.
 * Future AI decisions must pass through explicit session state and stop controls.
 */
public class AIControlService extends AccessibilityService {
    private static volatile AIControlService instance;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Observe UI events only. No automatic actions are taken in this foundation build.
    }

    @Override
    public void onInterrupt() {
        // Android interrupted the service; clear the bridge immediately.
        instance = null;
    }

    @Override
    public void onDestroy() {
        instance = null;
        super.onDestroy();
    }

    public static boolean isConnected() {
        return instance != null;
    }

    /** Returns a bounded, text-only snapshot of the active window for later AI analysis. */
    public static synchronized String getVisibleTextSnapshot() {
        AIControlService service = instance;
        if (service == null) return "";
        AccessibilityNodeInfo root = service.getRootInActiveWindow();
        if (root == null) return "";
        StringBuilder out = new StringBuilder();
        appendNodeText(root, out, 0);
        root.recycle();
        return out.toString();
    }

    private static void appendNodeText(AccessibilityNodeInfo node, StringBuilder out, int depth) {
        if (node == null || depth > 18 || out.length() >= 6000) return;
        CharSequence text = node.getText();
        CharSequence desc = node.getContentDescription();
        if (text != null && text.length() > 0) out.append(text).append(' ');
        if (desc != null && desc.length() > 0) out.append(desc).append(' ');
        for (int i = 0; i < node.getChildCount() && out.length() < 6000; i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                appendNodeText(child, out, depth + 1);
                child.recycle();
            }
        }
    }

    /** Executes one tap only when the user has enabled this service and the caller requests it. */
    public static boolean tap(float x, float y) {
        AIControlService service = instance;
        if (service == null || Build.VERSION.SDK_INT < 24) return false;
        Path path = new Path();
        path.moveTo(x, y);
        GestureDescription gesture = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path, 0, 90))
                .build();
        return service.dispatchGesture(gesture, null, null);
    }

    /** Executes one swipe only when the user has enabled this service and the caller requests it. */
    public static boolean swipe(float startX, float startY, float endX, float endY, long durationMs) {
        AIControlService service = instance;
        if (service == null || Build.VERSION.SDK_INT < 24) return false;
        long duration = Math.max(120, Math.min(durationMs, 1500));
        Path path = new Path();
        path.moveTo(startX, startY);
        path.lineTo(endX, endY);
        GestureDescription gesture = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path, 0, duration))
                .build();
        return service.dispatchGesture(gesture, null, null);
    }
}
