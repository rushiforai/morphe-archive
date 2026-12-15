package app.morphe.extension.syncforreddit.ui.clipboard;

import android.content.Context;
import android.os.Build;

import androidx.annotation.Nullable;

/**
 * Leaves Android to say that something was copied, from Android 13 on.
 *
 * <p>Android 13 shows its own confirmation whenever an app puts something on the clipboard, with
 * a preview of what was copied, so Sync's own message said the same thing a second time. Each of
 * Sync's messages in a method that copies something comes through here. Only a confirmation of a
 * copy is held back; anything else, such as "No text copied", is said as Sync always said it.
 *
 * @noinspection unused
 */
public final class CopiedMessages {
    private CopiedMessages() {}

    /** Overridden by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    /** @return Whether Android has already said this, so Sync need not. */
    static boolean saidByAndroid(@Nullable String said) {
        if (said != null && said.toLowerCase(java.util.Locale.ENGLISH).contains("copied")) {
            // Felt whoever says it, as Android's own copy is.
            app.morphe.extension.syncforreddit.ui.haptics.Haptics.felt(
                    app.morphe.extension.syncforreddit.ui.haptics.Haptics.CONFIRM,
                    app.morphe.extension.syncforreddit.ui.haptics.Haptics.COPYING);
        }
        if (!isPatchIncluded() || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || said == null) {
            return false;
        }
        String words = said.trim().toLowerCase(java.util.Locale.ENGLISH);
        return words.contains("copied") && !words.startsWith("no ");
    }

    /** In place of Sync's {@code d(String)}, its message said wherever the app is. */
    public static void d(String said) {
        if (!saidByAndroid(said)) {
            gb.p.d(app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.said(said));
        }
    }

    /** In place of {@code gb.p.c(Context, String)}. */
    public static void c(Context context, String said) {
        if (!saidByAndroid(said)) {
            gb.p.c(context, app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.said(said));
        }
    }

    /** In place of {@code gb.p.e(String, Context)}. */
    public static void e(String said, Context context) {
        if (!saidByAndroid(said)) {
            gb.p.e(app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.said(said), context);
        }
    }
}
