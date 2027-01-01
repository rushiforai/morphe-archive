package app.laftel.extension.clipboard;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;

import app.laftel.extension.player.PlayerOverlay;
import app.laftel.extension.shared.Utils;
import app.laftel.extension.shared.WindowTheme;

/**
 * The Title clipboard's layer over an activity's content, with the detail screen's button and the
 * window. The layer itself takes no touches and no focus: the window lives only while an input of the
 * app has the focus. Its tag is the host, which is how the other overlays recognize and skip it.
 */
public final class ClipboardHost {

    final View root;
    final ViewGroup content;
    final FrameLayout layer;
    final Handler handler = new Handler(Looper.getMainLooper());
    private final WeakReference<Activity> activity;
    private final float density;
    private final ClipboardButton button;
    private final ClipboardPanel panel;

    static ClipboardHost find(View root) {
        View content = root == null ? null : root.findViewById(android.R.id.content);
        if (!(content instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) content;
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            Object tag = group.getChildAt(i).getTag();
            if (tag instanceof ClipboardHost) return (ClipboardHost) tag;
        }
        return null;
    }

    ClipboardHost(Activity activity, ViewGroup content, View root) {
        this.activity = new WeakReference<>(activity);
        this.root = root;
        this.content = content;
        Context context = content.getContext();
        density = context.getResources().getDisplayMetrics().density;

        layer = new FrameLayout(context);
        layer.setTag(this);
        layer.setClickable(false);
        layer.setFocusable(false);
        layer.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        button = new ClipboardButton(this);
        panel = new ClipboardPanel(this);
        content.addView(layer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        ViewTreeObserver observer = root.getViewTreeObserver();
        observer.addOnGlobalFocusChangeListener((oldFocus, newFocus) -> panel.schedule(0));
        observer.addOnPreDrawListener(() -> {
            button.onPreDraw();
            panel.onPreDraw();
            return true;
        });
        Utils.logInfo("Title clipboard installed");
    }

    void update() {
        button.update();
        panel.update();
    }

    void refreshPanel() {
        panel.schedule(0);
    }

    /** Before something of the layer is shown: above the app's views, and in the content at all. */
    void toFront() {
        if (layer.getParent() == null) {
            content.addView(layer);
        } else if (PlayerOverlay.needsFront(content, layer)) {
            layer.bringToFront();
        }
    }

    /**
     * Above the other patch overlays too, for the window: it may lie over the bookmark button. They do not swap back (needsFront ignores patch overlays).
     */
    void toTop() {
        toFront();
        for (int i = content.getChildCount() - 1; i >= 0 && content.getChildAt(i) != layer; i--) {
            if (content.getChildAt(i).getVisibility() == View.VISIBLE) {
                layer.bringToFront();
                return;
            }
        }
    }

    int dp(float value) {
        return Math.round(value * density);
    }

    /** The layer fills the content: window coordinates of its top left corner. */
    int[] origin() {
        int[] at = new int[2];
        content.getLocationInWindow(at);
        return at;
    }

    /** Whether the page with the input is dark. */
    boolean isDark(EditText input) {
        return WindowTheme.isDark(input, activity.get());
    }

    boolean isInPictureInPicture() {
        Activity host = activity.get();
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && host != null && host.isInPictureInPictureMode();
    }
}
