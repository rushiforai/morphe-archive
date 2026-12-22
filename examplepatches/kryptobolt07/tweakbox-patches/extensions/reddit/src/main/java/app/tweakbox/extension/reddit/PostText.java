package app.tweakbox.extension.reddit;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * "Copy post text" in a post's menu. Reddit's own "Copy text" copies only the title for most posts. The entry is
 * there only for a post that has text, and sits right after Reddit's.
 */
public final class PostText {
    private static final String LOG_TAG = "TweakboxPosts";
    /** Ids of our entries, away from Android resource ids. A menu keeps its own, so a late one cannot change another's. */
    private static final int FIRST_ID = 0x7f91_0000, IDS = 0x1000;
    private static final Map<Integer, String> OFFERED = new LinkedHashMap<Integer, String>() {
        @Override protected boolean removeEldestEntry(Map.Entry<Integer, String> eldest) { return size() > 4; }
    };
    private static int made;

    private PostText() {}

    /** Called when Reddit has added its "Copy text" entry {@code after} to the menu of {@code post}, which may be null. */
    public static void offer(Object post, List<Object> entries, Object after) {
        try {
            if (post == null || entries == null || !ExtraFeatures.read(ExtraFeatures.COPY_POST_TEXT)) return;
            String text = text(selftext(post));
            List<?> parents = text.isEmpty() ? crosspostParents(post) : null;
            if (parents != null && !parents.isEmpty()) text = text(selftext(parents.get(0)));
            if (text.isEmpty()) return;
            Object entry = newEntry(remember(text), RecoveryInterceptor.label("post_copy_text"));
            entries.add(place(labels(entries), label(after)), entry);
        } catch (RuntimeException | LinkageError failed) {
            Log.w(LOG_TAG, "Copy post text unavailable (" + failed.getClass().getSimpleName() + ")");
        }
    }

    /** Called with the id of every tapped entry. Reddit closes the menu afterwards. */
    public static void tapped(int id) {
        String text = offered(id);
        Context context = text == null ? null : AppContext.get();
        if (context == null) return;
        try {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText("", text));
            Toast.makeText(context, RecoveryInterceptor.label("post_text_copied"), Toast.LENGTH_SHORT).show();
        } catch (RuntimeException failed) {
            Log.w(LOG_TAG, "Post text not copied (" + failed.getClass().getSimpleName() + ")");
            Toast.makeText(context, RecoveryInterceptor.label("post_text_not_copied"), Toast.LENGTH_SHORT).show();
        }
    }

    static synchronized int remember(String text) {
        int id = FIRST_ID + made++ % IDS;
        OFFERED.put(id, text);
        return id;
    }

    static synchronized String offered(int id) { return OFFERED.get(id); }

    /** The text as written, without the escapes Reddit stores it with. */
    static String text(String raw) {
        return raw == null ? "" : RichText.decode(raw).trim();
    }

    /** Pure: right after the entry named {@code after}, or at the end when the menu has none. */
    static int place(List<String> labels, String after) {
        for (int i = 0; i < labels.size(); i++) if (labels.get(i).equalsIgnoreCase(after)) return i + 1;
        return labels.size();
    }

    private static List<String> labels(List<Object> entries) {
        List<String> labels = new java.util.ArrayList<>();
        for (Object entry : entries) labels.add(String.valueOf(label(entry)));
        return labels;
    }

    // Replaced at patch time with reads of the host's post and menu entry.
    private static String selftext(Object post) { throw new IllegalStateException(); }
    private static List<?> crosspostParents(Object post) { throw new IllegalStateException(); }
    private static String label(Object entry) { throw new IllegalStateException(); }
    private static Object newEntry(int id, String label) { throw new IllegalStateException(); }
}
