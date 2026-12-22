package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.dp;

import android.app.Activity;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsAnimation;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ListView;

import java.util.List;

/** Coordinates keyboard visibility and bottom insets for the active list and match bar. */
final class ChatSearchKeyboard {

    private final Activity activity;
    private final ViewGroup content;
    private final View root;
    private final EditText input;
    private final View bar;
    private ListView list;
    private int bottomOffset;

    ChatSearchKeyboard(Activity activity, ViewGroup content, View root, EditText input, View bar) {
        this.activity = activity;
        this.content = content;
        this.root = root;
        this.input = input;
        this.bar = bar;
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            applyBottomInset(obscuredBottom(insets));
            return insets;
        });
    }

    void activate(ListView list) {
        this.list = list;
        list.setPadding(0, 0, 0, bottomOffset);
    }

    private int obscuredBottom(WindowInsets insets) {
        int obscured = Build.VERSION.SDK_INT >= 30
                ? insets.getInsets(WindowInsets.Type.ime() | WindowInsets.Type.navigationBars()).bottom
                : insets.getSystemWindowInsetBottom();
        int[] window = new int[2];
        content.getLocationInWindow(window);
        int below = root.getRootView().getHeight() - (window[1] + content.getHeight());
        return Math.max(0, obscured - below);
    }

    private void applyBottomInset(int offset) {
        if (offset == bottomOffset && bar.getLayoutParams() != null
                && ((FrameLayout.LayoutParams) bar.getLayoutParams()).bottomMargin == offset) return;
        bottomOffset = offset;
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) bar.getLayoutParams();
        params.bottomMargin = offset;
        bar.setLayoutParams(params);
        list.setPadding(0, 0, 0, offset);
    }

    void followKeyboard() {
        if (Build.VERSION.SDK_INT < 30) return;
        root.setWindowInsetsAnimationCallback(new WindowInsetsAnimation.Callback(
                WindowInsetsAnimation.Callback.DISPATCH_MODE_CONTINUE_ON_SUBTREE) {
            @Override
            public WindowInsets onProgress(WindowInsets insets, List<WindowInsetsAnimation> running) {
                applyBottomInset(obscuredBottom(insets));
                return insets;
            }
        });
    }

    void show() {
        InputMethodManager imm = activity.getSystemService(InputMethodManager.class);
        if (imm != null) imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
    }

    void hide() {
        if (input == null) return;
        InputMethodManager imm = activity.getSystemService(InputMethodManager.class);
        if (imm != null) imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
        // Enter ends touch mode. Without a place for the focus Android would light up the first button it finds.
        root.requestFocus();
    }

    boolean visible() {
        WindowInsets insets = root.getRootWindowInsets();
        if (Build.VERSION.SDK_INT >= 30 && insets != null) return insets.isVisible(WindowInsets.Type.ime());
        return bottomOffset > dp(activity, 100);
    }
}
