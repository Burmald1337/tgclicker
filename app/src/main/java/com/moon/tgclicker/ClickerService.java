package com.moon.tgclicker;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.Random;

public class ClickerService extends AccessibilityService {

    private Handler handler = new Handler(Looper.getMainLooper());
    private boolean running = false;

    private String[] nextLabels = {"До наступного поста", "Продовжити", "Далее", "Дальше"};

    @Override
    public void onServiceConnected() {
        super.onServiceConnected();
        running = true;
        handler.postDelayed(tick, 1500);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {}

    @Override
    public void onInterrupt() { running = false; }

    private Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root != null) {
                for (String label : nextLabels) {
                    AccessibilityNodeInfo node = findByText(root, label);
                    if (node != null) {
                        clickNode(node);
                        break;
                    }
                }
            }
            handler.postDelayed(this, new Random().nextInt(1400) + 900);
        }
    };

    private AccessibilityNodeInfo findByText(AccessibilityNodeInfo root, String text) {
        if (root.getText() != null && root.getText().toString().toLowerCase().contains(text.toLowerCase())) {
            return root;
        }
        for (int i = 0; i < root.getChildCount(); i++) {
            AccessibilityNodeInfo child = root.getChild(i);
            if (child != null) {
                AccessibilityNodeInfo res = findByText(child, text);
                if (res != null) return res;
            }
        }
        return null;
    }

    private void clickNode(AccessibilityNodeInfo node) {
        AccessibilityNodeInfo clickable = node;
        while (clickable != null && !clickable.isClickable()) {
            clickable = clickable.getParent();
        }
        if (clickable != null && clickable.isClickable()) {
            clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        } else {
            Rect rect = new Rect();
            node.getBoundsInScreen(rect);
            Path path = new Path();
            path.moveTo(rect.centerX(), rect.centerY());
            GestureDescription.Builder builder = new GestureDescription.Builder();
            builder.addStroke(new GestureDescription.StrokeDescription(path, 0, 60));
            dispatchGesture(builder.build(), null, null);
        }
    }
}
