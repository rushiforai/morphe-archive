package app.vaas1k.morphe.extension.youtube;

import android.content.res.Resources;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import app.morphe.extension.shared.patches.components.ContextInterface;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.youtube.patches.VideoInformation;

/**
 * Expands truncated text (multi-line titles/descriptions/comments/posts, single-line card titles,
 * "Read more" / "...more" / "See more" blocks, and server-ellipsized Element payloads) immediately
 * and in full without hiding or clipping content.
 */
@SuppressWarnings("unused")
public final class ExpandReadMore {
    private static final BooleanSetting ENABLED = new BooleanSetting("morphe_expand_read_more", true);
    private static final int MAX_TRUNCATION_LABEL_LENGTH = 64;

    private static final String[] EXCLUDED_LITHO_CONTEXT_TOKENS = {
            "pivot_bar",
            "chip",
            "action_bar",
            "button",
            "badge",
            "duration",
            "timestamp",
            "overlay_time",
            "tab_",
            "menu",
            "snackbar",
            "toast",
            "top_bar",
            "search_box",
            "filter_chip",
            "seekbar",
            "scrubber"
    };

    private static final String[] CONTENT_LITHO_CONTEXT_TOKENS = {
            "video_lockup",
            "video_with_context",
            "lockup_metadata",
            "video_metadata",
            "compact_video",
            "description",
            "comment",
            "post",
            "backstage",
            "shorts",
            "playlist",
            "channel",
            "player_overlay_video_heading",
            "title",
            "subtitle",
            "metadata",
            "expandable",
            "carousel_item",
            "feed_item",
            "shelf_header"
    };

    private static final String[] EXCLUDED_VIEW_ID_TOKENS = {
            "duration",
            "time",
            "badge",
            "tab",
            "chip",
            "button",
            "count",
            "bar",
            "toast",
            "snackbar"
    };

    private static final String[] EXPANDABLE_VIEW_ID_TOKENS = {
            "title",
            "description",
            "subtitle",
            "body",
            "content",
            "author",
            "channel",
            "headline",
            "details",
            "caption"
    };

    private static final ConcurrentHashMap<Integer, Boolean> EXPANDABLE_VIEW_ID_CACHE =
            new ConcurrentHashMap<>();

    private static final String STRUCTURED_DESC_STATE_KEY = "structured-description-body-state-id";
    private static final byte[] EXPANDED_DESCRIPTION_STATE = new byte[]{0x10, 0x01};
    private static final String[] WATCH_MORE_SUFFIXES = {
            "...more",
            "\u2026more",
            "more",
            "...ещё",
            "\u2026ещё",
            "ещё",
            "...еще",
            "\u2026еще",
            "еще"
    };
    private static final String[] EXCLUDED_METADATA_TOKENS = {
            "description_rich_text",
            "cell_description_body",
            "video_description",
            "comment",
            "action_bar",
            "carousel",
            "button"
    };

    private static final CopyOnWriteArrayList<WeakReference<Object>> BYTE_STORES =
            new CopyOnWriteArrayList<>();
    private static volatile Method byteStoreSetMethod;
    private static volatile String byteStoreSetMethodName;
    private static final ThreadLocal<Boolean> IN_BYTE_STORE_WRITE = new ThreadLocal<>();

    private ExpandReadMore() {
    }

    /**
     * Distinguishes action labels like "Read more", "...more", "See more", "Читать дальше", "…ещё"
     * from plain ellipsis indicators ("…", "...", "") used on single-line chips/buttons.
     */
    private static boolean isReadMoreTruncation(CharSequence truncationText) {
        if (truncationText == null) {
            return false;
        }
        int length = truncationText.length();
        if (length == 0 || length > MAX_TRUNCATION_LABEL_LENGTH) {
            return false;
        }
        for (int i = 0; i < length; i++) {
            if (Character.isLetter(truncationText.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsAnyToken(String haystack, String[] tokens) {
        for (String token : tokens) {
            if (haystack.contains(token)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isExpandableContentContext(Object conversionContext) {
        try {
            if (!(conversionContext instanceof ContextInterface)) {
                return false;
            }
            ContextInterface ctx = (ContextInterface) conversionContext;
            String id = ctx.patch_getIdentifier();
            StringBuilder pathBuilder = ctx.patch_getPathBuilder();
            String combined = ((id != null ? id : "") + "|" + (pathBuilder != null ? pathBuilder.toString() : ""))
                    .toLowerCase(Locale.ROOT);
            if (combined.length() <= 1) {
                return false;
            }
            if (containsAnyToken(combined, EXCLUDED_LITHO_CONTEXT_TOKENS)) {
                return false;
            }
            return containsAnyToken(combined, CONTENT_LITHO_CONTEXT_TOKENS);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean shouldExpand(int maxLines, CharSequence truncationText) {
        if (maxLines <= 0 || !ENABLED.get()) {
            return false;
        }
        return maxLines >= 2 || isReadMoreTruncation(truncationText);
    }

    private static boolean shouldExpand(int maxLines, CharSequence truncationText, Object conversionContext) {
        if (maxLines <= 0 || !ENABLED.get()) {
            return false;
        }
        if (maxLines >= 2 || isReadMoreTruncation(truncationText)) {
            return true;
        }
        return maxLines == 1 && isExpandableContentContext(conversionContext);
    }

    /** Removes maxLines cap for Litho TextComponent with ConversionContext awareness. */
    public static int overrideMaxLines(int maxLines, CharSequence truncationText, Object conversionContext) {
        return shouldExpand(maxLines, truncationText, conversionContext) ? Integer.MAX_VALUE : maxLines;
    }

    /** Removes maxLines cap for Litho TextComponent / TextViewComponent measure & layout. */
    public static int overrideMaxLines(int maxLines, CharSequence truncationText) {
        return shouldExpand(maxLines, truncationText) ? Integer.MAX_VALUE : maxLines;
    }

    /** Passes maxLines <= 0 to TextViewComponent's onLayoutChange truncator so it skips truncation. */
    public static int overrideMaxLinesForMount(int maxLines, CharSequence truncationText) {
        return shouldExpand(maxLines, truncationText) ? 0 : maxLines;
    }

    /** Expands any multi-line (maxLines >= 2) layout while preserving 1-line UI labels/chips. */
    public static int overrideMultiLineMaxLines(int maxLines) {
        if (maxLines >= 2 && ENABLED.get()) {
            return Integer.MAX_VALUE;
        }
        return maxLines;
    }

    /** Clears the custom "Read more" / "See more" ellipsis label on Litho Text components. */
    public static CharSequence overrideTruncationText(CharSequence truncationText) {
        if (ENABLED.get() && isReadMoreTruncation(truncationText)) {
            return null;
        }
        return truncationText;
    }

    /** Clears custom truncation / ellipsis label whenever TextComponent expanded maxLines. */
    public static CharSequence overrideTruncationTextIfExpanded(CharSequence truncationText, int currentMaxLines) {
        if (ENABLED.get() && (currentMaxLines == Integer.MAX_VALUE || isReadMoreTruncation(truncationText))) {
            return null;
        }
        return truncationText;
    }

    /** Disables TruncateAt (including MARQUEE and END) whenever TextComponent expanded maxLines. */
    public static TextUtils.TruncateAt overrideEllipsizeIfExpanded(
            TextUtils.TruncateAt truncateAt,
            int currentMaxLines
    ) {
        if (ENABLED.get() && currentMaxLines == Integer.MAX_VALUE) {
            return null;
        }
        return truncateAt;
    }

    /** Starts Litho ExpandableTextComponent in its expanded state. */
    public static Boolean overrideInitialExpandedState(Boolean initialExpanded) {
        return ENABLED.get() ? Boolean.TRUE : initialExpanded;
    }

    /** Expands legacy YouTubeTextView blocks when multi-line or capped by a "Read more" suffix. */
    public static boolean expandYouTubeTextView(TextView view, CharSequence truncationText) {
        if (view != null && !(view instanceof EditText) && ENABLED.get()
                && (view.getMaxLines() >= 2 || isReadMoreTruncation(truncationText))) {
            if (view.getMaxLines() != Integer.MAX_VALUE) {
                view.setMaxLines(Integer.MAX_VALUE);
            }
            if (view.getEllipsize() != null) {
                view.setEllipsize(null);
            }
            return true;
        }
        return false;
    }

    private static boolean isExpandableTextViewId(TextView view) {
        int id = view.getId();
        if (id == android.view.View.NO_ID) {
            return false;
        }
        Boolean cached = EXPANDABLE_VIEW_ID_CACHE.get(id);
        if (cached != null) {
            return cached;
        }
        boolean expandable = false;
        try {
            Resources res = view.getResources();
            if (res != null) {
                String entryName = res.getResourceEntryName(id);
                if (entryName != null) {
                    String lower = entryName.toLowerCase(Locale.ROOT);
                    if (!containsAnyToken(lower, EXCLUDED_VIEW_ID_TOKENS)
                            && containsAnyToken(lower, EXPANDABLE_VIEW_ID_TOKENS)) {
                        expandable = true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        EXPANDABLE_VIEW_ID_CACHE.put(id, expandable);
        return expandable;
    }

    /**
     * Expands multi-line or known title/description single-line Android TextViews in YouTube's
     * native layouts (YouTubeTextView & YouTubeAppCompatTextView).
     */
    public static void expandTextView(TextView view) {
        try {
            if (!ENABLED.get() || view == null || view instanceof EditText) {
                return;
            }
            int maxLines = view.getMaxLines();
            if (maxLines >= 2 && maxLines < Integer.MAX_VALUE) {
                view.setMaxLines(Integer.MAX_VALUE);
                if (view.getEllipsize() != null) {
                    view.setEllipsize(null);
                }
            } else if (maxLines == 1 && isExpandableTextViewId(view)) {
                view.setSingleLine(false);
                view.setMaxLines(Integer.MAX_VALUE);
                if (view.getEllipsize() != null) {
                    view.setEllipsize(null);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** Removes line clamp for Multiplatform Elements Paragraph when multi-line or truncated alt is present. */
    public static int overrideMaxLinesIfFlagged(int maxLines, boolean hasTruncatedAlt) {
        if (maxLines > 0 && ENABLED.get() && (maxLines >= 2 || hasTruncatedAlt)) {
            return Integer.MAX_VALUE;
        }
        return maxLines;
    }

    /**
     * Expands the watch-page header metadata line (`@handle  2,461 views  3h ago  more`) inline
     * by replacing the trailing "more" cue with the full video description while preserving spans.
     */
    /**
     * Expands the watch-page header metadata line (`@handle  2,461 views  3h ago  more`) inline
     * by replacing the trailing "more" cue with the full video description while preserving spans.
     */
    public static CharSequence onLithoTextLoaded(Object conversionContext, CharSequence text) {
        try {
            if (!ENABLED.get() || text == null || text.length() < 4) {
                return text;
            }
            if (!(conversionContext instanceof ContextInterface)) {
                return text;
            }
            ContextInterface ctx = (ContextInterface) conversionContext;
            String id = ctx.patch_getIdentifier();
            StringBuilder pathBuilder = ctx.patch_getPathBuilder();
            String combined = ((id != null ? id : "") + "|" + (pathBuilder != null ? pathBuilder.toString() : ""))
                    .toLowerCase(Locale.ROOT);
            if (!combined.contains("video_metadata")
                    || containsAnyToken(combined, EXCLUDED_METADATA_TOKENS)) {
                return text;
            }

            int endIdx = text.length();
            while (endIdx > 0 && isIgnorableTrailingChar(text.charAt(endIdx - 1))) {
                endIdx--;
            }
            if (endIdx < 6) {
                return text;
            }

            String rawStr = text.subSequence(0, endIdx).toString();
            String lower = rawStr.toLowerCase(Locale.ROOT);
            int cutIdx = -1;
            for (String suffix : WATCH_MORE_SUFFIXES) {
                if (lower.endsWith(suffix)) {
                    int candidateCut = endIdx - suffix.length();
                    if (candidateCut >= 4) {
                        char before = rawStr.charAt(candidateCut - 1);
                        if (isIgnorableTrailingChar(before) || before == '\u2026' || before == '.') {
                            cutIdx = candidateCut;
                            break;
                        }
                    }
                }
            }
            if (cutIdx < 0) {
                return text;
            }

            int cleanEnd = cutIdx;
            while (cleanEnd > 0) {
                char c = text.charAt(cleanEnd - 1);
                if (isIgnorableTrailingChar(c) || c == '\u2026' || c == '.') {
                    cleanEnd--;
                } else {
                    break;
                }
            }
            if (cleanEnd < 4) {
                return text;
            }

            String videoId;
            try {
                videoId = VideoInformation.getVideoId();
            } catch (Throwable ignored) {
                return text;
            }
            if (!VideoFullTextFetcher.isValidVideoId(videoId)) {
                return text;
            }

            boolean allowBlocking = Looper.myLooper() != Looper.getMainLooper();
            VideoFullTextFetcher.VideoText meta = VideoFullTextFetcher.getOrFetch(videoId, allowBlocking);
            if (meta == null || meta.description == null) {
                return text;
            }
            String desc = meta.description.trim();
            if (desc.isEmpty()) {
                return text;
            }

            String snippet = desc.substring(0, Math.min(30, desc.length()));
            if (text.length() > desc.length() && rawStr.contains(snippet)) {
                return text;
            }

            SpannableStringBuilder sb = new SpannableStringBuilder(text, 0, cleanEnd);
            sb.append("\n\n").append(desc);
            return sb;
        } catch (Throwable ignored) {
            return text;
        }
    }

    private static boolean isIgnorableTrailingChar(char c) {
        return Character.isWhitespace(c) || c == '\u00A0' || c == '\u200B';
    }

    /** Tracks live C++ ByteStore instances and initializes structured description expanded state. */
    public static void registerByteStore(Object byteStore, String setMethodName) {
        try {
            if (!ENABLED.get() || byteStore == null || setMethodName == null || setMethodName.isEmpty()) {
                return;
            }
            if (!setMethodName.equals(byteStoreSetMethodName) || byteStoreSetMethod == null) {
                Method m = byteStore.getClass().getDeclaredMethod(setMethodName, String.class, byte[].class);
                m.setAccessible(true);
                byteStoreSetMethodName = setMethodName;
                byteStoreSetMethod = m;
            }

            boolean alreadyTracked = false;
            for (WeakReference<Object> ref : BYTE_STORES) {
                Object existing = ref.get();
                if (existing == null) {
                    BYTE_STORES.remove(ref);
                } else if (existing == byteStore) {
                    alreadyTracked = true;
                }
            }
            if (!alreadyTracked) {
                while (BYTE_STORES.size() >= 8) {
                    BYTE_STORES.remove(0);
                }
                BYTE_STORES.add(new WeakReference<>(byteStore));
            }
            writeExpandedDescriptionState(byteStore);
        } catch (Throwable ignored) {
        }
    }

    /** Pushes expanded structured-description state into all active ByteStore instances. */
    static void ensureDescriptionExpanded() {
        try {
            if (!ENABLED.get() || byteStoreSetMethod == null) {
                return;
            }
            for (WeakReference<Object> ref : BYTE_STORES) {
                Object bs = ref.get();
                if (bs == null) {
                    BYTE_STORES.remove(ref);
                } else {
                    writeExpandedDescriptionState(bs);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void writeExpandedDescriptionState(Object byteStore) {
        Method m = byteStoreSetMethod;
        if (m == null || byteStore == null || Boolean.TRUE.equals(IN_BYTE_STORE_WRITE.get())) {
            return;
        }
        IN_BYTE_STORE_WRITE.set(Boolean.TRUE);
        try {
            m.invoke(byteStore, STRUCTURED_DESC_STATE_KEY, EXPANDED_DESCRIPTION_STATE.clone());
        } catch (Throwable ignored) {
        } finally {
            IN_BYTE_STORE_WRITE.remove();
        }
    }

    /** Forces structured description / expandable text ByteStore state to expanded=true (`{0x10, 0x01}`). */
    public static byte[] overrideByteStoreState(String key, byte[] value) {
        try {
            if (!ENABLED.get() || key == null) {
                return value;
            }
            if (STRUCTURED_DESC_STATE_KEY.equals(key)
                    || (key.contains("description") && key.contains("state"))) {
                if (value != null && Arrays.equals(value, EXPANDED_DESCRIPTION_STATE)) {
                    return value;
                }
                return EXPANDED_DESCRIPTION_STATE.clone();
            }
        } catch (Throwable ignored) {
        }
        return value;
    }

    /** Expands server-truncated titles/descriptions inside Elements protobuf payloads. */
    public static byte[] onElementLoaded(byte[] protoBytes) {
        try {
            if (!ENABLED.get() || protoBytes == null) {
                return protoBytes;
            }
            return ProtoWireRewriter.rewriteIfTruncated(protoBytes);
        } catch (Throwable ignored) {
            return protoBytes;
        }
    }
}
