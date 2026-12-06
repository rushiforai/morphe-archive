/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.restore;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;

import android.text.style.ReplacementSpan;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TextView;

import androidx.annotation.NonNull;

import org.json.JSONObject;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Utils;

@SuppressWarnings("unused")
public final class RemovalIndicator {
    private static final int MAX_IDS = 4000;
    private static final int MAX_SHOWN = 2000;
    private static final String SEPARATOR = " • ";
    private static final String ARCHIVE = "archive";
    private static final String AUTHOR = "author";
    private static final String HIDDEN = "🥷";
    // Hosts a post's own page: the post atop its comments.
    private static final String COMMENTS_LAYOUT =
            "com.laurencedawson.reddit_sync.ui.views.comments.CommentsCoordinatorLayout";
    // Reddit's body placeholders, e.g. "[removed]", "[deleted by user]", "[ Removed by Reddit ]",
    // "[ Removed by Reddit on account of violating the content policy. ]".
    private static final Pattern PLACEHOLDER = Pattern.compile(
            "(?i)\\[\\s*(?:removed|deleted)(?: by [a-z ]+?)?(?: on account of [^\\]]*)?\\s*]");
    private static final Map<Class<?>, Method> contentValuesMethods = new HashMap<>();
    private static final Map<String, Boolean> ANSWERED = new LinkedHashMap<String, Boolean>(16, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
            return size() > MAX_IDS;
        }
    };
    private static final Map<View, Integer> rowHeights = new WeakHashMap<>();
    private static final Map<TextView, Row> pending = new WeakHashMap<>();
    private static final View.OnAttachStateChangeListener DEFERRED = new View.OnAttachStateChangeListener() {
        @Override
        public void onViewAttachedToWindow(@NonNull View view) {
            Row row;
            synchronized (pending) {
                row = pending.get((TextView) view);
            }
            if (row != null) decorate((TextView) view, row.item, row.post);
        }

        @Override
        public void onViewDetachedFromWindow(@NonNull View view) {
        }
    };
    private static SharedPreferences preferences;
    private static int count = -1;
    /** Rows listed this session, with the removal reason known when they were listed. */
    private static final Map<String, String> SHOWN = new LinkedHashMap<String, String>(16, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > MAX_SHOWN;
        }
    };

    private RemovalIndicator() {
    }

    public static String reason(JSONObject content, boolean post) {
        String category = content.optString("removed_by_category");
        switch (category) {
            case "legal":
            case "content_takedown":
                return "🚓";
            case "copyright_takedown":
                return "©️";
            case "anti_evil_ops":
                return "👿";
            case "reddit":
                return "🤖";
            case "moderator":
                return "🧹";
            case "deleted":
                return "🗑️";
        }
        if ("legal".equals(content.optString("removal_reason"))) return "🚓";
        String text = content.optString(post ? "selftext" : "body");
        if (PLACEHOLDER.matcher(text.trim()).matches()) {
            String placeholder = text.toLowerCase(Locale.ROOT);
            if (placeholder.contains("removed by reddit")) return "🤖";
            return placeholder.contains("removed") ? "🧹" : "🗑️";
        }
        if (post && text.isEmpty()
                && content.optString("title").equalsIgnoreCase("[ Removed by moderator ]")) {
            return "🧹";
        }
        return null;
    }

    /**
     * Whether an archived post kept nothing of what was posted: its text was already a removal notice
     * when it was archived and it has no link or media. Such a restore shows only an empty stub.
     */
    public static boolean lossy(JSONObject archived) {
        if (archived == null || !archived.optBoolean("is_self", true)) return false;
        if (archived.optBoolean("is_gallery") || archived.optJSONObject("media_metadata") != null
                || archived.optJSONObject("preview") != null || archived.optJSONObject("media") != null)
            return false;
        String body = archived.optString("selftext").trim();
        return !body.isEmpty() && PLACEHOLDER.matcher(body).matches();
    }
    public static void observe(int kind, JSONObject content) {
        if (content == null || kind != 1 && kind != 3 && kind != 9) return;
        remember(content.optString("id"), reason(content, kind != 1));
    }

    /** The removal reason remembered for an item, such as one learned by opening it. */
    public static String rememberedReason(String id) {
        id = normalize(id);
        Entry entry = id == null ? null : entry(id);
        return entry == null || entry.reason.isEmpty() ? null : entry.reason;
    }

    public static boolean restorable(String id, String author) {
        return restorable(id,
                "[removed]".equalsIgnoreCase(author) || "[deleted]".equalsIgnoreCase(author));
    }

    public static boolean restorable(String id, boolean placeholderAuthor) {
        if (placeholderAuthor) return true;
        id = normalize(id);
        Entry entry = id == null ? null : entry(id);
        return entry != null && (!entry.reason.isEmpty() || AUTHOR.equals(entry.archived));
    }

    /** A removed comment that has replies, which stays in its thread whatever the filters say. */
    static void markAnswered(String id) {
        synchronized (ANSWERED) {
            ANSWERED.put(id, Boolean.TRUE);
        }
    }

    private static boolean answered(String id) {
        synchronized (ANSWERED) {
            return ANSWERED.containsKey(id);
        }
    }

    /** A deleted account's name was filled in, so Restore comment stays offered for it. */
    static void markAuthorRestored(String id) {
        id = normalize(id);
        if (id == null) return;
        Entry previous = entry(id);
        if (previous != null && (ARCHIVE.equals(previous.archived) || AUTHOR.equals(previous.archived))) return;
        store(id, new Entry(previous == null ? "" : previous.reason, AUTHOR));
    }

    public static String failedRestore(String body) {
        return body != null && PLACEHOLDER.matcher(body.trim()).matches()
                ? "[failed to restore comment]" : body;
    }

    /**
     * Records why an item was removed. Restored content reads as not removed, so seeing an item without
     * a reason never clears the one already recorded.
     */
    public static void remember(String id, String reason) {
        id = normalize(id);
        if (id == null || reason == null) return;
        Entry previous = entry(id);
        store(id, new Entry(reason, previous == null ? "" : previous.archived));
    }

    public static void markArchive(String id) {
        id = normalize(id);
        if (id == null) return;
        Entry previous = entry(id);
        store(id, new Entry(previous == null ? "" : previous.reason, ARCHIVE));
    }

    public static void markLive(String id) {
        id = normalize(id);
        if (id == null) return;
        Entry previous = entry(id);
        if (previous == null || !ARCHIVE.equals(previous.archived)) return;
        store(id, new Entry(previous.reason, ""));
    }

    private static Entry entry(String id) {
        String value = preferences().getString(id, null);
        if (value == null) return null;
        int at = value.indexOf('\u0001');
        return at < 0 ? new Entry(value, "") : new Entry(value.substring(0, at), value.substring(at + 1));
    }

    private static void store(String id, Entry entry) {
        String value = entry.reason + '\u0001' + entry.archived;
        SharedPreferences prefs = preferences();
        synchronized (RemovalIndicator.class) {
            if (count < 0) count = prefs.getAll().size();
            SharedPreferences.Editor editor = prefs.edit().putString(id, value);
            if (!prefs.contains(id) && count >= MAX_IDS) {
                editor = prefs.edit().clear().putString(id, value);
                count = 1;
            } else if (!prefs.contains(id)) {
                count++;
            }
            editor.apply();
        }
    }

    private static SharedPreferences preferences() {
        if (preferences == null) {
            preferences = Utils.getContext().getSharedPreferences("mix_removal_indicators", Context.MODE_PRIVATE);
        }
        return preferences;
    }

    private static void setRowVisible(TextView view, boolean visible) {
        View row = view;
        while (row.getParent() instanceof View
                && !row.getParent().getClass().getName().endsWith("RecyclerView")) {
            row = (View) row.getParent();
        }
        if (row.getParent() == null
                || !row.getParent().getClass().getName().endsWith("RecyclerView")) return;

        ViewGroup.LayoutParams layout = row.getLayoutParams();
        if (layout != null) {
            if (!visible && !rowHeights.containsKey(row)) {
                rowHeights.put(row, layout.height);
                layout.height = 0;
                row.setLayoutParams(layout);
            } else if (visible) {
                Integer height = rowHeights.remove(row);
                if (height != null) {
                    layout.height = height;
                    row.setLayoutParams(layout);
                }
            }
        }
        int target = visible ? View.VISIBLE : View.GONE;
        if (row.getVisibility() != target) row.setVisibility(target);
    }

    private static String normalize(String id) {
        if (id == null) return null;
        if (id.isEmpty()) return null;
        if (id.startsWith("t1_") || id.startsWith("t3_")) id = id.substring(3);
        return id.isEmpty() ? null : id;
    }

    /**
     * Adds the marker to the row's text while Sync builds it, so it is part of every text Sync sets,
     * including one it lays out later in the background (as when a comment is highlighted).
     */
    public static void decoratePost(TextView view, Object post, Object builder) {
        mark(post, builder);
        decorate(view, post, true);
    }

    public static void decorateComment(TextView view, Object comment, Object builder) {
        mark(comment, builder);
        decorate(view, comment, false);
    }

    private static void mark(Object item, Object builder) {
        ContentValues values = values(item);
        String id = normalize(values == null ? null : values.getAsString("_id"));
        Entry entry = id == null ? null : entry(id);
        if (entry == null) return;
        // Removed items show their removal marker. Hidden items carry no reason, so they use the
        // unhide marker instead.
        String indicator = !entry.reason.isEmpty() ? entry.reason
                : ARCHIVE.equals(entry.archived) && UndeleteSettings.archiveMarker() ? HIDDEN : null;
        if (indicator != null) appendStyled(builder, "\uFFFC", new Object[]{new IndicatorSpan(SEPARATOR + indicator)});
    }

    // Bridge to Sync's text builder, filled in by the patch.
    private static void appendStyled(Object builder, String text, Object[] spans) {
        throw new IllegalStateException("Sync text builder bridge not installed");
    }

    private static void decorate(TextView view, Object item, boolean post) {
        // A row bound before it is attached has neither its list nor its feed's filter chip to
        // resolve, so it is decorated once it attaches.
        if (!view.isAttachedToWindow()) {
            boolean listening;
            synchronized (pending) {
                listening = pending.containsKey(view);
                pending.put(view, new Row(item, post));
            }
            if (!listening) view.addOnAttachStateChangeListener(DEFERRED);
            return;
        }
        synchronized (pending) {
            if (pending.remove(view) != null) view.removeOnAttachStateChangeListener(DEFERRED);
        }
        ContentValues values = values(item);
        String id = normalize(values == null ? null : values.getAsString("_id"));
        if (id == null) {
            setRowVisible(view, true);
            return;
        }
        Entry entry = entry(id);
        String reason = entry == null || entry.reason.isEmpty() ? null : entry.reason;
        boolean archived = entry != null && ARCHIVE.equals(entry.archived);

        // Feed filters choose what a feed lists. On a post's own page the post is always shown, and its
        // comments follow the thread's comment filters, except a removed comment with replies, which
        // keeps them in place.
        boolean thread = onCommentsPage(view);
        boolean filtered = !thread
                ? (archived && !UndeleteSettings.unhideProfileFeed())
                || (reason != null && !UndeleteSettings.allows(reason, UndeleteFilterChips.feedFor(view)))
                : !post && reason != null && !answered(id)
                && !UndeleteSettings.allowsComment(reason, values.getAsString("link_id"));
        if (filtered) {
            // A reason learned after the row was listed (by opening the post) does not pull the row
            // out of the list. The feed leaves it out from its next load instead.
            boolean listedWithout;
            synchronized (SHOWN) {
                listedWithout = SHOWN.containsKey(id) && !Objects.equals(SHOWN.get(id), reason);
            }
            if (!listedWithout || archived && !UndeleteSettings.unhideProfileFeed()) {
                setRowVisible(view, false);
                return;
            }
        } else {
            synchronized (SHOWN) {
                SHOWN.put(id, reason);
            }
        }
        setRowVisible(view, true);
    }

    private static final class Entry {
        final String reason;
        final String archived;

        Entry(String reason, String archived) {
            this.reason = reason;
            this.archived = archived;
        }
    }

    /** A row waiting to be decorated: its post or comment, and which of the two it is. */
    private static final class Row {
        final Object item;
        final boolean post;

        Row(Object item, boolean post) {
            this.item = item;
            this.post = post;
        }
    }

    private static final class IndicatorSpan extends ReplacementSpan {
        private final String indicator;

        IndicatorSpan(String indicator) {
            this.indicator = indicator;
        }

        @Override
        public int getSize(@NonNull Paint paint, @NonNull CharSequence text,
                           int start, int end, Paint.FontMetricsInt metrics) {
            return (int) Math.ceil(paint.measureText(indicator));
        }

        @Override
        public void draw(@NonNull Canvas canvas, @NonNull CharSequence text,
                         int start, int end, float x, int top, int y, int bottom,
                         @NonNull Paint paint) {
            canvas.drawText(indicator, x, y, paint);
        }
    }

    private static boolean onCommentsPage(View view) {
        for (ViewParent parent = view.getParent(); parent != null; parent = parent.getParent()) {
            if (parent.getClass().getName().equals(COMMENTS_LAYOUT)) return true;
        }
        return false;
    }

    /** The stored fields of Sync's post or comment model. */
    private static ContentValues values(Object item) {
        if (item == null) return null;
        try {
            Method cached;
            synchronized (contentValuesMethods) {
                cached = contentValuesMethods.get(item.getClass());
            }
            if (cached != null) {
                Object result = cached.invoke(item);
                return result instanceof ContentValues ? (ContentValues) result : null;
            }
            for (Method method : item.getClass().getMethods()) {
                if (method.getParameterTypes().length != 0
                        || method.getReturnType() != ContentValues.class) continue;
                ContentValues values = (ContentValues) method.invoke(item);
                if (values != null && values.containsKey("_id")) {
                    synchronized (contentValuesMethods) {
                        contentValuesMethods.put(item.getClass(), method);
                    }
                    return values;
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
