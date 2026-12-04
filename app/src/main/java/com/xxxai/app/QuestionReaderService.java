package com.xxxai.app;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

public class QuestionReaderService extends AccessibilityService {
    public static final String ACTION_TEXT_UPDATED = "com.xxxai.app.SCREEN_TEXT_UPDATED";
    public static final String PREFS = "xxx_ai_reader";
    public static final String KEY_TEXT = "latest_screen_text";

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        StringBuilder result = new StringBuilder();
        collectText(root, result, 0);
        root.recycle();

        String text = result.toString().trim();
        if (!text.isEmpty()) {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(KEY_TEXT, text).apply();
            Intent update = new Intent(ACTION_TEXT_UPDATED);
            update.setPackage(getPackageName());
            sendBroadcast(update);
        }
    }

    private void collectText(AccessibilityNodeInfo node, StringBuilder out, int depth) {
        if (node == null || depth > 28 || out.length() > 10000) return;
        CharSequence label = node.getText();
        if (label == null) label = node.getContentDescription();
        if (label != null) {
            String value = label.toString().trim();
            if (!value.isEmpty() && out.indexOf(value) < 0) {
                if (out.length() > 0) out.append('\n');
                out.append(value);
            }
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) collectText(child, out, depth + 1);
        }
    }

    @Override public void onInterrupt() { }
}
