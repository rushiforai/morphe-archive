package app.template.extension.aquamail;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.webkit.ValueCallback;
import android.webkit.WebView;
import android.widget.EditText;

import org.json.JSONTokener;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Asks once per message before it is sent, when its own text mentions an attachment and none is attached.
 *
 * <p>Sending always wins: a text that cannot be read, comes late or fails in any way is sent like stock, and so is a
 * message whose screen is left while its text is still being read. The text is only looked at, never kept or logged.
 *
 * <p>{@code screen} is the app's compose screen. The methods marked "patched" are stubs: the patch writes their bodies,
 * because the app's members have no stable names. Everything runs on the main thread.
 */
@SuppressWarnings("unused") // called from the patched app
public final class AttachmentReminder {
    private AttachmentReminder() {
    }

    private static final String KEY_ASKED = "app.template.aquamail.attachment_asked";

    /** How long the web editor may take to hand out its text. */
    private static final long TEXT_TIMEOUT_MS = 800;

    /**
     * The text of the web editor without greeting, signature, original message and quotes, as the editor marks them (ids).
     * Only reads the page. No answer (null) when the editor is not there yet.
     */
    private static final String OWN_TEXT = "(function(){var r=document.getElementById('aqm-editor');if(!r)return null;var s='';"
            + "function w(n){if(s.length>" + AttachmentWords.MAX_LENGTH + ")return;"
            + "if(n.nodeType==3){s+=n.nodeValue;return}if(n.nodeType!=1)return;var i=n.id,t=n.tagName;"
            + "if(i=='aqm-greeting'||i=='aqm-signature'||i=='aqm-original'||i=='aqm-toggle'||t=='STYLE'||t=='SCRIPT'"
            + "||(t=='BLOCKQUOTE'&&(n.getAttribute('type')=='cite'||n.classList.contains('gmail_quote'))))return;"
            + "for(var c=n.firstChild;c;c=c.nextSibling)w(c);"
            + "if(/^(BR|DIV|P|LI|TR|TD|H[1-6]|BLOCKQUOTE)$/.test(t))s+='\\n'}"
            + "w(r);return s})()";

    /** The app's part type of an image inside the text. */
    private static final int INLINE = 3;

    /** The compose screens that asked already. */
    private static final Set<Object> asked = Collections.newSetFromMap(new WeakHashMap<Object, Boolean>());

    private static Reading reading;
    private static Object sending;
    private static AlertDialog question;
    private static Object questionScreen;

    /** Right before a message is sent, now or later: true when sending waits for the text or for the user's answer. */
    public static boolean hold(Object screen, Context context, boolean later) {
        try {
            if (sending == screen || asked.contains(screen)) return false;
            Reading running = reading;
            if (running != null && running.screen == screen) { // a second tap: the first one is about to send
                running.later = later;
                return true;
            }
            if (!(context instanceof Activity) || hasFile(screen)) return false;
            Activity activity = (Activity) context;
            String signature = signature(screen);
            EditText plain = plainEditor(screen);
            if (plain != null) {
                return AttachmentWords.mentioned(plain.getText(), signature) && ask(screen, activity, later);
            }
            WebView web = webEditor(screen);
            if (web == null) return false;
            Reading started = new Reading(screen, activity, later, signature);
            try {
                web.evaluateJavascript(OWN_TEXT, started);
            } catch (Throwable failure) {
                started.over = true;
                return false;
            }
            reading = started;
            started.handler.postDelayed(started, TEXT_TIMEOUT_MS);
            return true;
        } catch (Throwable failure) {
            return false;
        }
    }

    /**
     * The compose screen is left. A message still waiting for its text is sent now, as the tap on Send would have done; when
     * the app then wants to ask something itself (Send later, confirm before sending), it stays a draft. A question without
     * an answer closes and comes again with the next Send.
     */
    public static void onPause(Object screen) {
        Reading running = reading;
        if (running != null && running.screen == screen) running.send();
        AlertDialog open = question;
        if (open != null && questionScreen == screen) {
            asked.remove(screen);
            try {
                open.dismiss();
            } catch (Throwable ignored) {
                // its window is gone already
            }
        }
    }

    public static void save(Object screen, Bundle state) {
        if (state != null && asked.contains(screen)) state.putBoolean(KEY_ASKED, true);
    }

    public static void restore(Object screen, Bundle state) {
        if (state != null && state.getBoolean(KEY_ASKED, false)) asked.add(screen);
    }

    /** Shows the question; false when it cannot be shown, so the message is sent. */
    private static boolean ask(Object screen, Activity activity, boolean later) {
        if (activity.isFinishing() || activity.isDestroyed()) return false;
        asked.add(screen);
        try {
            AlertDialog dialog = new AlertDialog.Builder(activity)
                    .setMessage("Your message mentions an attachment, but nothing is attached.")
                    .setPositiveButton("Send anyway", (d, which) -> release(screen, later))
                    .setNegativeButton("Go back", null)
                    .create();
            dialog.setOnDismissListener(d -> {
                if (question != d) return;
                question = null;
                questionScreen = null;
            });
            dialog.show();
            question = dialog;
            questionScreen = screen;
            return true;
        } catch (Throwable failure) {
            return false;
        }
    }

    /** Sends through the app's own method, which passes {@link #hold} this time. */
    private static void release(Object screen, boolean later) {
        sending = screen;
        try {
            send(screen, later, false);
        } finally {
            sending = null;
        }
    }

    private static boolean hasFile(Object screen) {
        for (Object part : parts(screen)) if (!isRemoved(part) && typeOf(part) != INLINE) return true;
        return false;
    }

    /** One look at the web editor's text. Ends once: with the question or by sending. */
    private static final class Reading implements ValueCallback<String>, Runnable {
        final Handler handler = new Handler(Looper.getMainLooper());
        final Object screen;
        final Activity activity;
        final String signature;
        boolean later;
        boolean over;

        Reading(Object screen, Activity activity, boolean later, String signature) {
            this.screen = screen;
            this.activity = activity;
            this.later = later;
            this.signature = signature;
        }

        @Override
        public void onReceiveValue(String json) {
            if (over) return;
            boolean mentioned = false;
            try {
                Object text = json == null ? null : new JSONTokener(json).nextValue();
                mentioned = text instanceof String && AttachmentWords.mentioned((String) text, signature) && !hasFile(screen);
            } catch (Throwable ignored) {
                // unreadable: send
            }
            if (mentioned && ask(screen, activity, later)) end();
            else send();
        }

        @Override
        public void run() {
            send();
        }

        void send() {
            if (over) return;
            end();
            release(screen, later);
        }

        private void end() {
            over = true;
            if (reading == this) reading = null;
            handler.removeCallbacks(this);
        }
    }

    // Patched accessors (stubs; the patch writes their bodies)

    /** The app's send method. {@code later} is its own flag, handed back as it came; the contacts permission is asked already. */
    static void send(Object screen, boolean later, boolean askPermission) {
    }

    /** The message's parts: files, inline images and removed ones. */
    static List<?> parts(Object screen) {
        return null;
    }

    static boolean isRemoved(Object part) {
        return false;
    }

    static int typeOf(Object part) {
        return 0;
    }

    /** The rich text editor, or null. */
    static WebView webEditor(Object screen) {
        return null;
    }

    /** The plain editor, or null. */
    static EditText plainEditor(Object screen) {
        return null;
    }

    /** The signature the app would put into this message, or null. */
    static String signature(Object screen) {
        return null;
    }
}
