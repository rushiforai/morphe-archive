package semicoloncolonel.mobilestream.extension.libby;

import android.app.Activity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;

/**
 * "Volume buttons turn pages" for Libby. While the reader is on screen, volume
 * down sends the reader's WebView a right-arrow press and volume up sends a
 * left-arrow press. Everywhere else the buttons keep changing the volume.
 */
public final class VolumePageTurner {

    // The container Libby shows only while a title is open.
    private static final String READER_HOLDER_ID = "bifocalHolder";

    private VolumePageTurner() {
    }

    /** Returns true when the press was used, so the volume must not change. */
    public static boolean onKeyDown(Activity activity, int keyCode, KeyEvent event, boolean audiobook) {
        if (keyCode != KeyEvent.KEYCODE_VOLUME_UP && keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) {
            return false;
        }
        if (audiobook) {
            return false;
        }
        int id = activity.getResources().getIdentifier(READER_HOLDER_ID, "id", activity.getPackageName());
        View holder = id == 0 ? null : activity.findViewById(id);
        if (holder == null || holder.getVisibility() != View.VISIBLE) {
            return false;
        }
        WebView reader = findWebView(holder);
        if (reader == null) {
            return false;
        }
        // One page per press. A held button does not race through the book.
        if (event.getRepeatCount() == 0) {
            int arrow = keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
                    ? KeyEvent.KEYCODE_DPAD_RIGHT
                    : KeyEvent.KEYCODE_DPAD_LEFT;
            reader.requestFocus();
            reader.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, arrow));
            reader.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, arrow));
        }
        return true;
    }

    private static WebView findWebView(View view) {
        if (view instanceof WebView) {
            return (WebView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                WebView found = findWebView(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
