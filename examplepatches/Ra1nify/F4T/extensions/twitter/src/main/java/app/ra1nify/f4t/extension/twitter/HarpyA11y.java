package app.ra1nify.f4t.extension.twitter;

import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

/** Accessibility helpers for custom views. */
final class HarpyA11y {

    private static final String BUTTON_CLASS = "android.widget.Button";

    private static final View.AccessibilityDelegate BUTTON_DELEGATE =
            new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host,
                                                              AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    if (info != null) {
                        info.setClassName(BUTTON_CLASS);
                    }
                }
            };

    private HarpyA11y() { }

    /** Marks an interactive view as a focusable Button with an accessible label. */
    static void button(View view, CharSequence description) {
        if (view == null) return;
        if (description != null && description.length() > 0) {
            view.setContentDescription(description);
        }
        view.setFocusable(true);
        view.setAccessibilityDelegate(BUTTON_DELEGATE);
    }

    /** Marks a tab control with label, selected state, and Button semantics. */
    static void tab(View view, CharSequence description, final boolean selected) {
        if (view == null) return;
        if (description != null && description.length() > 0) {
            view.setContentDescription(description);
        }
        view.setFocusable(true);
        view.setSelected(selected);
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host,
                                                          AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                if (info != null) {
                    info.setClassName(BUTTON_CLASS);
                    info.setSelected(selected);
                }
            }
        });
    }

    /** Marks a decorative child icon. */
    static void decorative(View view) {
        if (view == null) return;
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
}
