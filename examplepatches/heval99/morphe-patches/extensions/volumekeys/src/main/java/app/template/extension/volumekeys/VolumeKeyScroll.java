package app.template.extension.volumekeys;

import android.app.Activity;
import android.content.Context;
import android.media.AudioManager;
import android.os.Build;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.inputmethod.InputMethodManager;

/** "Scroll with volume keys": turns volume down/up into Page Down/Up before the browser sees the key. */
public final class VolumeKeyScroll {
    private static final PageKeys KEYS = new PageKeys();

    private VolumeKeyScroll() { }

    /** Called first in the browser activity's dispatchKeyEvent; returns the event it goes on with. */
    public static KeyEvent translate(Activity activity, KeyEvent event) {
        try {
            int keyCode = event.getKeyCode();
            if (PageKeys.pageKey(keyCode) == 0) return event;
            int action = event.getAction();
            int repeat = event.getRepeatCount();
            int page = KEYS.translate(action, keyCode, repeat, PageKeys.startsPress(action, repeat) && mayScroll(activity));
            if (page == 0) return event;
            // Scan code 0: the volume key's own would tell a web page which key it really was.
            return new KeyEvent(event.getDownTime(), event.getEventTime(), action, page, repeat, event.getMetaState(),
                    event.getDeviceId(), 0, event.getFlags(), event.getSource());
        } catch (Throwable ignored) {
            return event;
        }
    }

    private static boolean mayScroll(Activity activity) {
        View focused = activity.getCurrentFocus();
        View target = focused != null ? focused : geckoPage(activity.getWindow().getDecorView());
        AudioManager audio = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
        return PageKeys.mayScroll(target != null, target != null && isTyping(activity, target),
                audio.isMusicActive(), audio.getMode()) && (focused != null || target.requestFocus());
    }

    /** Firefox gives a page the focus only at its first touch, and keys go to the focused view. Null when no page shows. */
    private static View geckoPage(View view) {
        if (view.getVisibility() != View.VISIBLE) return null;
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().equals("org.mozilla.geckoview.GeckoView")) return view;
        }
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            View page = geckoPage(group.getChildAt(i));
            if (page != null) return page;
        }
        return null;
    }

    /** GeckoView does not say when a text field on the page has the focus, so an open keyboard counts too. */
    private static boolean isTyping(Activity activity, View focused) {
        if (focused.onCheckIsTextEditor()) return true;
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsets insets = focused.getRootWindowInsets();
            return insets != null && insets.isVisible(WindowInsets.Type.ime());
        }
        return ((InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE)).isAcceptingText();
    }
}
