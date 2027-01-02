/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3862
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-10-24 and 2026-11-20
 * Modified by lavinhoque33, 2026-11-25
 * Modified by lavinhoque33, 2026-12-04 and 2026-12-08
 */

package app.morphe.extension.youtube.patches.feed;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.icu.text.CompactDecimalFormat;
import android.text.SpannableString;
import android.text.Spanned;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.facebook.litho.ComponentHost;
import com.facebook.litho.TextContent;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.patches.components.ContextInterface;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.youtube.patches.GlassThumbnailBadgesPatch;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import app.morphe.extension.youtube.patches.utils.NativeFeedCard;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Shows the view count of feed videos at the bottom left of their thumbnails,
 * lined up with the duration badge at the bottom right.
 * <p>
 * The view count is the text YouTube shows below the title, such as
 * "Channel - 4.7M views - 2 days ago". When that text is created, the shortened view count
 * is attached to it as a span, so the card that draws the text knows its view count.
 * The independent feed subtitle switches change only the visible text. The badge still uses
 * the original count when it is hidden from a subtitle. No request is made.
 * <p>
 * Some Litho cards, including recommendations below the player, receive an element whose subtitle
 * was already edited before the text was created. They share the original count with native cards
 * through the video ID.
 */
@SuppressWarnings("unused")
public final class FeedViewCountPatch {

    public static final boolean ENABLED = isPatchIncluded() && Settings.FEED_VIEW_COUNT.get();
    static final boolean HIDE_SUBTITLE_VIEWS = isPatchIncluded() && Settings.HIDE_FEED_SUBTITLE_VIEWS.get();
    static final boolean HIDE_SUBTITLE_AGE = isPatchIncluded() && Settings.HIDE_FEED_SUBTITLE_AGE.get();

    /**
     * Delimiters of the texts below the title. Older layouts show a dot as text,
     * such as "Channel (dot) 4.7M views (dot) 2 days ago". Newer layouts draw the dot as an icon
     * in place of spaces, such as "Channel      4.7M   2 days ago".
     * A no-break space is used inside a view count, such as "4.7 M", so it is not a delimiter.
     */
    private static final Pattern SEGMENT_DELIMITER_PATTERN =
            Pattern.compile("[ \\t]{2,}|[ \\t\u00A0\u202F]*[\u00B7\u2022][ \\t\u00A0\u202F]*");
    private static final int MAX_SUBTITLE_LENGTH = 150;
    private static final int MAX_SEGMENT_LENGTH = 40;

    /**
     * A number, such as 457, 4,7 or 1 234. Some languages show words before it.
     */
    private static final Pattern NUMBER_PATTERN =
            Pattern.compile("\\p{Nd}+(?:[.,'\u2019\u066B\u066C\u00A0\u202F ]\\p{Nd}+)*");

    /** Different words of view counts that were seen, such as "views" and "watching". */
    private static final int MAX_VIEW_WORDS = 8;

    /** Allowed difference of sizes and positions that are compared. */
    private static final int TOLERANCE_DP = 4;
    /**
     * Largest space between the thumbnail and the left, top and right edges of the card.
     * Cards of some layouts show the thumbnail inset from their edges, such as by 12 dp.
     */
    private static final int MAX_THUMBNAIL_INSET_DP = 16;

    /** Space between the duration badge and the edges of the thumbnail, if the badge is not found. */
    private static final int FALLBACK_MARGIN_DP = 8;
    /** A little more space than the duration badge has, so the count is not at the very edge. */
    public static final int EXTRA_LEFT_MARGIN_DP = 2;
    /** A square thumbnail is this much taller than 16:9, at least. */
    private static final int SQUARE_MIN_EXTRA_DP = 40;
    /** Space between the thumbnail and the title. */
    private static final int THUMBNAIL_TEXT_GAP_DP = 12;
    private static final int FALLBACK_HEIGHT_DP = 20;
    /** The duration badge, if it is estimated, see {@link #estimateDurationBadge(View, Rect, String)}. */
    private static final float ESTIMATED_DURATION_TEXT_SP = 12f;
    private static final int ESTIMATED_DURATION_PADDING_DP = 5;
    private static final String ESTIMATED_DURATION_TEXT = "00:00";
    /** Thumbnails of the rows of a list, which have the duration badge closer to their edges. */
    private static final int SMALL_THUMBNAIL_WIDTH_DP = 240;
    private static final int SMALL_THUMBNAIL_MARGIN_DP = 6;
    /** Cards of a grid of up to three columns, such as the feed in landscape. */
    private static final float MIN_GRID_CARD_WIDTH_OF_SCREEN = 0.3f;
    /** A duration badge larger than this is not the badge itself, but a host around it. */
    private static final int MAX_DURATION_WIDTH_DP = 120;
    private static final int MAX_DURATION_HEIGHT_DP = 32;
    private static final int MIN_DURATION_HEIGHT_DP = 12;
    /** Space between the edges of the badge and its content. */
    public static final int PADDING_DP = 5;
    private static final int GAP_DP = 3;
    /** Same as the like count badge, close to the corners of the duration badge. */
    private static final int RADIUS_DP = 8;
    /** As large as the text of the duration badge. */
    private static final float TEXT_SP = 12.5f;
    private static final float ICON_STROKE_DP = 1.4f;
    /** Text size of the badge, relative to its height. */
    private static final float TEXT_SIZE_OF_HEIGHT = 0.66f;
    /** Size of the play icon, relative to the text size. */
    private static final float ICON_SIZE_OF_TEXT = 0.72f;
    /** Width of the play icon, relative to its height. */
    private static final float ICON_WIDTH_OF_HEIGHT = 0.88f;

    private static final int BACKGROUND_COLOR = 0xA6000000;
    private static final int TEXT_COLOR = 0xFFFFFFFF;

    /** Shortened number units of the language of the app, such as K and M, longest first. */
    @Nullable
    private static List<String> units;
    @Nullable
    private static Locale unitsLocale;

    /** Used on more than one thread. */
    private static final Set<String> viewWords = new LinkedHashSet<>();

    /** Root hosts that show a view count. Used only on the main thread. */
    private static final Map<ViewGroup, ViewCountBadge> badges = new WeakHashMap<>();

    /**
     * Hosts of a video whose view count is not known yet, as the texts below the title are not shown,
     * such as while the card enters from the bottom of the list behind the glass navigation bar.
     * The like count badge shown next to the view count waits for it. Used only on the main thread.
     */
    private static final Map<ComponentHost, Boolean> pendingViewCounts = new WeakHashMap<>();

    private FeedViewCountPatch() {
    }

    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    /**
     * Shortened view count attached to the texts below the title. Not a {@link android.text.NoCopySpan},
     * so it is copied with the text. Equal by value, so texts with it are still equal
     * to the same texts created again.
     */
    private record ViewCountSpan(String viewCount, boolean removed) {}

    // region view count text

    private static synchronized List<String> getUnits(Locale locale) {
        if (units == null || !locale.equals(unitsLocale)) {
            Set<String> found = new LinkedHashSet<>();
            // Short units, such as M, and long units, such as million.
            for (CompactDecimalFormat.CompactStyle style : CompactDecimalFormat.CompactStyle.values()) {
                try {
                    CompactDecimalFormat format = CompactDecimalFormat.getInstance(locale, style);
                    // 1 thousand up to 1 quadrillion.
                    long value = 1_000;
                    for (int i = 0; i < 13; i++) {
                        // Units of more words keep the space between them, such as thousand crore.
                        String unit = format.format(value).replaceAll("[\\p{Nd}.,'\u2019]", "")
                                .replaceAll("[\\s\u00A0\u202F]+", " ").trim();
                        if (!unit.isEmpty()) {
                            found.add(unit);
                        }
                        value *= 10;
                    }
                } catch (Exception ex) {
                    Logger.printException(() -> "Units failure", ex);
                }
            }
            // The app can be in another language than its locale.
            found.add("K");
            found.add("M");
            found.add("B");
            // English (India) shows lakh and crore, but its short units are L and Cr.
            found.add("lakh");
            found.add("crore");
            List<String> list = new ArrayList<>(found);
            list.sort((a, b) -> b.length() - a.length());
            units = list;
            unitsLocale = locale;
        }
        return units;
    }

    private static boolean isSeparator(char c) {
        return Character.isWhitespace(c) || c == '\u00A0' || c == '\u202F';
    }

    /**
     * Languages written without spaces show the unit attached to the word, such as Chinese.
     */
    private static boolean isWrittenWithoutSpaces(char c) {
        Character.UnicodeScript script = Character.UnicodeScript.of(c);
        return script == Character.UnicodeScript.HAN
                || script == Character.UnicodeScript.HANGUL
                || script == Character.UnicodeScript.HIRAGANA
                || script == Character.UnicodeScript.KATAKANA
                || script == Character.UnicodeScript.THAI;
    }

    /**
     * Result of {@link #parseViewCount}: the shortened count, such as 4,7Mn, and the words of it,
     * such as "views", which are the same for every video.
     */
    private static final class ParsedViewCount {
        final String count;
        final String words;

        ParsedViewCount(String count, String words) {
            this.count = count;
            this.words = words;
        }
    }

    /**
     * @return The number and its unit, such as 4,7Mn from "4,7 Mn views", or null if there is no number.
     */
    @Nullable
    private static ParsedViewCount parseViewCount(String text, Locale locale) {
        Matcher matcher = NUMBER_PATTERN.matcher(text);
        if (!matcher.find()) {
            return null;
        }
        String number = matcher.group().trim();
        final int length = text.length();
        int index = matcher.end();
        while (index < length && isSeparator(text.charAt(index))) {
            index++;
        }

        String unit = "";
        for (String candidate : getUnits(locale)) {
            if (!text.regionMatches(true, index, candidate, 0, candidate.length())) {
                continue;
            }
            final int end = index + candidate.length();
            final boolean wordEnds = end >= length
                    || !Character.isLetterOrDigit(text.charAt(end))
                    || isWrittenWithoutSpaces(candidate.charAt(candidate.length() - 1));
            if (wordEnds) {
                unit = text.substring(index, end);
                index = end;
                break;
            }
        }

        String words = (text.substring(0, matcher.start()) + " " + text.substring(index))
                .replaceAll("[\\s\u00A0\u202F]+", " ").trim();
        // A space keeps the unit apart from the number, so 78 B is not read as 788.
        // Languages written without spaces show the unit attached to the number.
        final boolean attachUnit = unit.isEmpty() || isWrittenWithoutSpaces(unit.charAt(0));
        return new ParsedViewCount(attachUnit ? number + unit : number + "\u00A0" + unit, words);
    }

    private static void addViewWords(String words) {
        if (words.isEmpty()) {
            return;
        }
        synchronized (viewWords) {
            if (viewWords.size() < MAX_VIEW_WORDS) {
                viewWords.add(words);
            }
        }
    }

    private static boolean isViewWords(String words) {
        synchronized (viewWords) {
            return viewWords.contains(words);
        }
    }

    /**
     * A part of the texts below the title, such as the channel, the view count or the upload time.
     */
    private static final class Segment {
        final String text;

        Segment(String text) {
            this.text = text;
        }

        boolean startsWithNumber() {
            return !text.isEmpty() && Character.isDigit(text.charAt(0));
        }

        boolean hasNumber() {
            for (int i = 0, length = text.length(); i < length; i++) {
                if (Character.isDigit(text.charAt(i))) {
                    return true;
                }
            }
            return false;
        }
    }

    private static List<Segment> splitSegments(String text) {
        List<Segment> segments = new ArrayList<>();
        Matcher matcher = SEGMENT_DELIMITER_PATTERN.matcher(text);
        int start = 0;
        while (matcher.find()) {
            addSegment(text, start, matcher.start(), segments);
            start = matcher.end();
        }
        addSegment(text, start, text.length(), segments);
        return segments;
    }

    /**
     * Adds the text without the spaces around it, such as the space after an icon.
     */
    private static void addSegment(String text, int start, int end, List<Segment> segments) {
        while (start < end && isSeparator(text.charAt(start))) {
            start++;
        }
        while (end > start && isSeparator(text.charAt(end - 1))) {
            end--;
        }
        if (end > start) {
            segments.add(new Segment(text.substring(start, end)));
        }
    }

    /**
     * @return The view count of the texts below the title, or null if not found.
     */
    @Nullable
    private static ParsedViewCount findViewCount(String text, Locale locale) {
        if (text.length() > MAX_SUBTITLE_LENGTH) {
            return null;
        }
        List<Segment> segments = splitSegments(text);
        final int size = segments.size();
        if (size < 2 || size > 3) {
            return null;
        }
        ParsedViewCount[] parsed = new ParsedViewCount[size];
        for (int i = 0; i < size; i++) {
            Segment segment = segments.get(i);
            if (segment.text.length() <= MAX_SEGMENT_LENGTH) {
                parsed[i] = parseViewCount(segment.text, locale);
            }
        }

        int index = -1;
        for (int i = 0; i < size; i++) {
            // Words of view counts that were seen before, such as "views".
            if (parsed[i] != null && !parsed[i].words.isEmpty() && isViewWords(parsed[i].words)) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            if (size == 3) {
                // The channel, the view count and the upload time.
                if (parsed[1] != null && segments.get(2).hasNumber()) {
                    index = 1;
                }
            } else if (parsed[0] != null && segments.get(0).startsWithNumber()
                    && segments.get(1).startsWithNumber()) {
                // The view count and the upload time, such as on the channel page.
                index = 0;
            }
        }
        if (index < 0) {
            return null;
        }
        addViewWords(parsed[index].words);
        return parsed[index];
    }

    @Nullable
    private static ViewCountSpan getViewCountSpan(CharSequence text) {
        if (text instanceof Spanned spanned) {
            ViewCountSpan[] spans = spanned.getSpans(0, spanned.length(), ViewCountSpan.class);
            if (spans.length > 0) {
                return spans[0];
            }
        }
        return null;
    }

    private static SpannableString withSpan(CharSequence text, ViewCountSpan span) {
        return setViewCountSpan(new SpannableString(text), span);
    }

    private static SpannableString setViewCountSpan(SpannableString spannable, ViewCountSpan span) {
        for (ViewCountSpan old : spannable.getSpans(0, spannable.length(), ViewCountSpan.class)) {
            spannable.removeSpan(old);
        }
        spannable.setSpan(span, 0, spannable.length(), Spanned.SPAN_INCLUSIVE_INCLUSIVE);
        return spannable;
    }

    /**
     * Injection point.
     * <p>
     * Called when the text below the title
     * of a video is created, such as "Channel - 4.7M views - 2 days ago".
     * The view count is attached to the text as a span.
     * The text still shows it, as the same text is used by lists that do not show the badge.
     */
    public static SpannableString onFeedSubtitleCreated(SpannableString text) {
        if (!ENABLED || text == null) {
            return text;
        }
        try {
            return attachOriginalViewCount(text);
        } catch (Exception ex) {
            Logger.printException(() -> "onFeedSubtitleCreated failure", ex);
        }
        return text;
    }

    @Nullable
    static String subtitleViewCount(String text) {
        ParsedViewCount match = findViewCount(text, Locale.getDefault());
        return match == null ? null : match.count;
    }

    static SpannableString attachOriginalViewCount(SpannableString text) {
        String count = subtitleViewCount(text.toString());
        return count == null ? text : withSpan(text, new ViewCountSpan(count, false));
    }

    @Nullable
    static String attachedViewCount(CharSequence text) {
        ViewCountSpan span = getViewCountSpan(text);
        return span == null ? null : span.viewCount;
    }

    /**
     * Injection point.
     * <p>
     * Called when a Litho text is created or reused. Usually called off the main thread.
     * Showing a badge does not change which fields are visible below the title.
     */
    public static CharSequence onLithoTextLoaded(@Nullable Object conversionContext, CharSequence text) {
        if ((!HIDE_SUBTITLE_VIEWS && !HIDE_SUBTITLE_AGE) || text == null
                || !(conversionContext instanceof ContextInterface context)) {
            return text;
        }
        try {
            return transformSubtitle(context.patch_getPathBuilder(), text,
                    ENABLED, HIDE_SUBTITLE_VIEWS, HIDE_SUBTITLE_AGE);
        } catch (Exception ex) {
            Logger.printException(() -> "onLithoTextLoaded failure", ex);
        }
        return text;
    }

    static CharSequence transformSubtitle(@Nullable CharSequence rawPath, CharSequence text, boolean badge,
                                          boolean hideViews, boolean hideAge) {
        if (!hideViews && !hideAge) return text;
        ViewCountSpan span = badge ? getViewCountSpan(text) : null;
        if (span != null && span.removed) return text;

        FeedSubtitle.Edit edit = FeedSubtitle.hide(rawPath, text, hideViews, hideAge);
        if (edit == null) return text;
        if (!badge) return edit.text();
        String count = span == null ? shortenViewCount(edit.views()) : span.viewCount;
        if (count == null) return edit.text();

        // Litho can discard empty text items. Keep the badge span mounted without visible text.
        SpannableString badgeText = edit.text().length() == 0 ? new SpannableString("\u200b") : edit.text();
        return setViewCountSpan(badgeText, new ViewCountSpan(count, edit.viewsRemoved()));
    }

    @Nullable
    static String shortenViewCount(@Nullable String label) {
        if (label == null) {
            return null;
        }
        ParsedViewCount parsed = parseViewCount(label, Locale.getDefault());
        return parsed == null ? null : parsed.count;
    }

    // endregion

    // region card

    /**
     * What is found on a card: its view count, and where its duration badge is.
     */
    private static final class CardInfo {
        @Nullable
        String viewCount;
        @Nullable
        Rect duration;
        /** If the card shows a duration or a live badge, which videos do. */
        boolean hasDuration;
        /**
         * The text of the first duration or live badge on the thumbnail, even if the badge itself is not found,
         * such as when the host of the whole thumbnail draws it.
         */
        @Nullable
        String durationText;
        /**
         * The thumbnail, if a host of its size shows the duration, or else its image.
         * Cards of some layouts show it inset from their edges.
         */
        @Nullable
        Rect thumbnail;
        /** The actual image even when the count badges use its duration host instead. */
        @Nullable
        Rect thumbnailImage;
        /** If the thumbnail is the host that shows the duration, not only the image. */
        boolean thumbnailShowsDuration;
        /** Texts below the thumbnail, with their top and left. */
        final List<PlacedText> texts = new ArrayList<>();
        /** Texts above this are on the thumbnail, such as the duration. */
        final int textsTop;

        CardInfo(int textsTop) {
            this.textsTop = textsTop;
        }

        void addText(CharSequence text, Rect rect) {
            if (viewCount == null) {
                ViewCountSpan span = getViewCountSpan(text);
                if (span != null) {
                    viewCount = span.viewCount;
                }
            }
            String item = text.toString().trim();
            if (!item.isEmpty() && rect.top >= textsTop && item.length() <= MAX_SUBTITLE_LENGTH) {
                texts.add(new PlacedText(item, rect.top, rect.left));
            }
        }
    }

    private static final class PlacedText {
        final String text;
        final int top;
        final int left;

        PlacedText(String text, int top, int left) {
            this.text = text;
            this.top = top;
            this.left = left;
        }
    }

    private static void findCardInfo(ComponentHost root, View view, CardInfo info, Rect rect) {
        if (view instanceof ImageView) {
            rect.set(0, 0, view.getWidth(), view.getHeight());
            root.offsetDescendantRectToMyCoords(view, rect);
            // The smallest, as a background can be as large as the card.
            if (isThumbnailShaped(root, rect)
                    && (info.thumbnailImage == null || rect.height() < info.thumbnailImage.height())) {
                info.thumbnailImage = new Rect(rect);
                if (!info.thumbnailShowsDuration) {
                    info.thumbnail = info.thumbnailImage;
                }
            }
        }
        if (view instanceof TextView textView) {
            CharSequence text = textView.getText();
            if (text != null) {
                rect.set(0, 0, view.getWidth(), view.getHeight());
                root.offsetDescendantRectToMyCoords(view, rect);
                info.addText(text, rect);
            }
        }
        if (view instanceof ComponentHost host) {
            TextContent textContent = host.getTextContent();
            if (textContent != null) {
                for (CharSequence text : textContent.getTextItems()) {
                    if (text == null) {
                        continue;
                    }
                    rect.set(0, 0, host.getWidth(), host.getHeight());
                    if (host != root) {
                        root.offsetDescendantRectToMyCoords(host, rect);
                    }
                    info.addText(text, rect);
                    final String badgeText = text.toString().trim();
                    if (!FeedVideoCardsPatch.isVideoBadgeText(badgeText)) {
                        continue;
                    }
                    info.hasDuration = true;
                    if (info.durationText == null && rect.top < info.textsTop) {
                        info.durationText = badgeText;
                    }
                    if (info.duration == null) {
                        if (isDurationBadgeShaped(root, rect)) {
                            info.duration = new Rect(rect);
                        } else if (!info.thumbnailShowsDuration && isThumbnailShaped(root, rect)) {
                            // The duration is drawn by the host of the whole thumbnail.
                            info.thumbnail = new Rect(rect);
                            info.thumbnailShowsDuration = true;
                        }
                    }
                }
            }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                View child = group.getChildAt(i);
                if (child.getVisibility() == View.VISIBLE && !FeedVideoCardsPatch.isHorizontalList(child)) {
                    findCardInfo(root, child, info, rect);
                }
            }
        }
    }

    private static int getTextsTop(ComponentHost root) {
        final float density = root.getResources().getDisplayMetrics().density;
        return Math.round(root.getWidth() * FeedVideoCardsPatch.THUMBNAIL_RATIO - TOLERANCE_DP * density);
    }

    /**
     * @return The view count of the texts below the thumbnail, such as
     *         "Channel - 4.7M views - 2 days ago", or null if not found.
     *         Used when the text was not created with the view count span.
     */
    @Nullable
    private static String findViewCountInTexts(List<PlacedText> texts) {
        texts.sort((a, b) -> a.top != b.top ? a.top - b.top : a.left - b.left);
        Locale locale = Locale.getDefault();
        // The texts below the title are below it, so they are checked first.
        // The title is the first text, and can have numbers and delimiters too.
        final int first = texts.size() > 1 ? 1 : 0;
        for (int i = texts.size() - 1; i >= first; i--) {
            ParsedViewCount match = findViewCount(texts.get(i).text, locale);
            if (match != null) {
                return match.count;
            }
        }
        return null;
    }

    /** Videos whose texts were logged, so each is logged once. Used only on the main thread. */
    private static final Set<String> loggedVideoIds = new LinkedHashSet<>();
    private static final int MAX_LOGGED_VIDEOS = 200;

    private static void logTexts(String videoId, List<PlacedText> texts) {
        if (!loggedVideoIds.add(videoId)) {
            return;
        }
        if (loggedVideoIds.size() > MAX_LOGGED_VIDEOS) {
            loggedVideoIds.clear();
        }
        Logger.printDebug(() -> {
            StringBuilder builder = new StringBuilder();
            for (PlacedText placed : texts) {
                builder.append(" [").append(placed.text).append(']');
            }
            return "View count not found: " + videoId + " texts:" + builder;
        });
    }

    /**
     * @return The bottom of a square thumbnail, found from the texts below it, or -1.
     *         A square thumbnail is taller than 16:9, so the first text is lower.
     */
    private static int findSquareThumbnailBottom(ComponentHost root, List<PlacedText> texts) {
        final float density = root.getResources().getDisplayMetrics().density;
        int firstTextTop = Integer.MAX_VALUE;
        for (PlacedText placed : texts) {
            if (!FeedVideoCardsPatch.isVideoBadgeText(placed.text)) {
                firstTextTop = Math.min(firstTextTop, placed.top);
            }
        }
        final float wideBottom = root.getWidth() * FeedVideoCardsPatch.THUMBNAIL_RATIO;
        if (firstTextTop == Integer.MAX_VALUE || firstTextTop < wideBottom + SQUARE_MIN_EXTRA_DP * density) {
            return -1;
        }
        return Math.round(firstTextTop - THUMBNAIL_TEXT_GAP_DP * density);
    }

    /**
     * A view almost as wide as the card at its top, such as a 16:9 or a square thumbnail.
     * Cards of some layouts show the thumbnail inset from their edges, so its shape is
     * checked with its own width.
     */
    private static boolean isThumbnailShaped(ComponentHost root, Rect rect) {
        final float density = root.getResources().getDisplayMetrics().density;
        final int maxInset = Math.round(MAX_THUMBNAIL_INSET_DP * density);
        final int width = rect.width();
        return width > 0
                && rect.left <= maxInset
                && root.getWidth() - rect.right <= maxInset
                && rect.top <= maxInset
                && rect.height() >= width * FeedVideoCardsPatch.THUMBNAIL_RATIO - TOLERANCE_DP * density
                && rect.height() <= width + TOLERANCE_DP * density;
    }

    /**
     * A host only as large as the badge, at the bottom right of the thumbnail.
     */
    private static boolean isDurationBadgeShaped(ComponentHost root, Rect rect) {
        final float density = root.getResources().getDisplayMetrics().density;
        // Thumbnails are 16:9 or square, such as of music videos.
        return rect.width() > 0
                && rect.width() <= MAX_DURATION_WIDTH_DP * density
                && rect.height() >= MIN_DURATION_HEIGHT_DP * density
                && rect.height() <= MAX_DURATION_HEIGHT_DP * density
                && rect.centerX() > root.getWidth() / 2
                && rect.bottom <= root.getWidth() + TOLERANCE_DP * density;
    }

    /**
     * Where the duration badge and the thumbnail of a card are, relative to the card.
     */
    public static final class ThumbnailFrame {
        /** The duration badge, or null if not found. */
        @Nullable
        public final Rect duration;
        /** The thumbnail, or null if not found. */
        @Nullable
        public final Rect thumbnail;
        /** Measured image or thumbnail host bounds, without the square-thumbnail estimate. */
        @Nullable
        public final Rect mountedThumbnail;
        /**
         * The text of the duration or live badge of the card, or null if it has none. It is not null while
         * the badge itself is not found, such as when the host of the whole thumbnail draws it.
         */
        @Nullable
        public final String durationText;

        ThumbnailFrame(@Nullable Rect duration, @Nullable Rect thumbnail, @Nullable Rect mountedThumbnail,
                       @Nullable String durationText) {
            this.duration = duration;
            this.thumbnail = thumbnail;
            this.mountedThumbnail = mountedThumbnail;
            this.durationText = durationText;
        }
    }

    /**
     * Finds the duration badge and the thumbnail of a card, the same way as for the view count badge.
     * Also used by the like count badge of the Return YouTube Dislike patch, so both badges are placed
     * on cards whose thumbnail is inset from their edges, such as the shelves of a channel,
     * or is below other content, such as the video of a channel post.
     * Must be called on the main thread.
     */
    public static ThumbnailFrame findThumbnailFrame(ViewGroup host) {
        NativeFeedCard nativeCard = NativeFeedCard.get(host);
        if (nativeCard != null) {
            return new ThumbnailFrame(nativeCard.hasTimer() ? nativeCard.duration : null,
                    nativeCard.thumbnail, nativeCard.thumbnail, nativeCard.durationText);
        }
        if (!(host instanceof ComponentHost litho)) return new ThumbnailFrame(null, null, null, null);
        CardInfo info = new CardInfo(getTextsTop(litho));
        findCardInfo(litho, host, info, new Rect());
        Rect thumbnail = info.thumbnail;
        if (info.duration == null && thumbnail == null) {
            final int squareBottom = findSquareThumbnailBottom(litho, info.texts);
            if (squareBottom > 0) {
                thumbnail = new Rect(0, 0, host.getWidth(), squareBottom);
            }
        }
        Rect mountedThumbnail = info.thumbnailImage != null ? info.thumbnailImage : info.thumbnail;
        return new ThumbnailFrame(info.duration, thumbnail, mountedThumbnail, info.durationText);
    }

    /**
     * Estimates where the duration badge of a thumbnail is, if it can not be found, such as when the host of
     * the whole thumbnail draws it. Its size is estimated from its text, with the font size of the app,
     * a little larger than it is.
     *
     * @param text The text of the duration badge, or null if not known.
     */
    public static Rect estimateDurationBadge(View view, Rect thumbnail, @Nullable String text) {
        final float density = view.getResources().getDisplayMetrics().density;
        final float fontScale = view.getResources().getConfiguration().fontScale;

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        paint.setTextSize(ESTIMATED_DURATION_TEXT_SP * density * fontScale);
        Paint.FontMetrics metrics = paint.getFontMetrics();

        final int width = Math.round(paint.measureText(text != null ? text : ESTIMATED_DURATION_TEXT)
                + 2 * ESTIMATED_DURATION_PADDING_DP * density);
        final int height = Math.max(Math.round(FALLBACK_HEIGHT_DP * density),
                Math.round(metrics.descent - metrics.ascent + ESTIMATED_DURATION_PADDING_DP * density));
        // Small thumbnails have the badge closer to their edges.
        final int margin = Math.round((thumbnail.width() < SMALL_THUMBNAIL_WIDTH_DP * density
                ? SMALL_THUMBNAIL_MARGIN_DP : FALLBACK_MARGIN_DP) * density);

        final int bottom = thumbnail.bottom - margin;
        final int left = thumbnail.right - margin - width;
        return new Rect(left, bottom - height, left + width, bottom);
    }

    /**
     * Called on the main thread after a root host is laid out.
     *
     * @param videoId The video of the card, or null if the host is not a video card
     *                or its video is not known.
     */
    public static void onCardLaidOut(ComponentHost host, @Nullable String videoId, boolean modelBound) {
        if (!ENABLED) {
            return;
        }
        String viewCount = null;
        Rect duration = null;
        Rect thumbnail = null;
        // Videos of shelves are not known, but the view count is shown by the card itself,
        // so it is shown on any card shaped like a video with a duration.
        // Cards of a grid, such as in landscape, are narrower than the screen and their video is not known.
        final boolean checkCard = videoId != null
                || (!modelBound && FeedVideoCardsPatch.isVideoShaped(host, MIN_GRID_CARD_WIDTH_OF_SCREEN)
                && !FeedVideoCardsPatch.isPlaylistCard(host)
                && !FeedVideoCardsPatch.hasHorizontalList(host));
        if (checkCard && !FeedVideoCardsPatch.isInDialog(host)) {
            CardInfo info = new CardInfo(getTextsTop(host));
            findCardInfo(host, host, info, new Rect());
            if (videoId != null || info.hasDuration) {
                duration = info.duration;
                thumbnail = info.thumbnail;
                if (duration == null && thumbnail == null) {
                    final int squareBottom = findSquareThumbnailBottom(host, info.texts);
                    if (squareBottom > 0) {
                        thumbnail = new Rect(0, 0, host.getWidth(), squareBottom);
                    }
                }
                // The previous video's subtitle and its span may outlive a model rebind.
                // Never pair those values with the new video's rating.
                if (modelBound) {
                    // A confirmed byline belongs to the video even when its timer says LIVE.
                    if (duration != null || thumbnail != null) {
                        var original = NativeFeedMetadata.lithoCount(videoId);
                        viewCount = original != null ? original.confirmed()
                                : findElementViewCount(videoId, info, duration, thumbnail, false);
                    }
                } else {
                    viewCount = info.viewCount;
                }
                if (!modelBound && viewCount == null) {
                    final int textsTop = duration != null
                            ? duration.bottom
                            : thumbnail != null ? thumbnail.bottom : -1;
                    if (textsTop > 0) {
                        // Texts on a square thumbnail are not texts of the video.
                        info.texts.removeIf(placed -> placed.top < textsTop);
                    }
                    viewCount = findViewCountInTexts(info.texts);
                    if (viewCount == null) {
                        viewCount = findElementViewCount(videoId, info, duration, thumbnail, HIDE_SUBTITLE_VIEWS);
                    }
                }
                final String id = videoId == null ? "unknown" : videoId;
                if (viewCount == null) {
                    // The texts can be drawn after the layout of the card.
                    FeedVideoCardsPatch.scheduleRetry(host);
                    logTexts(id, info.texts);
                } else if (duration == null) {
                    final Rect found = thumbnail;
                    Logger.printDebug(() -> "Duration badge not found: " + id + " thumbnail: " + found);
                }
            }
        }

        // Only the text-based path can gain a count when the subtitle scrolls into view.
        // A missing or conflicting model count must not hide the adjacent ratings row.
        setViewCountPending(host, !modelBound && viewCount == null && videoId != null
                && isEnteringFromBottom(host) && !FeedVideoCardsPatch.isInDialog(host));
        bindBadge(host, viewCount, duration, thumbnail);
    }

    public static void bindNative(ViewGroup host, @Nullable NativeFeedCard card, @Nullable String count) {
        if (!ENABLED) return;
        if (card == null || count == null || FeedVideoCardsPatch.isInDialog(host)) {
            bindBadge(host, null, null, null);
            return;
        }
        bindBadge(host, count, card.hasTimer() ? card.duration : null, card.thumbnail);
    }

    static void bindBadge(ViewGroup host, @Nullable String viewCount, @Nullable Rect duration, @Nullable Rect thumbnail) {
        ViewCountBadge badge = badges.get(host);
        if (viewCount == null) {
            if (badge != null) {
                badge.detach(host);
                badges.remove(host);
            }
            return;
        }
        if (badge == null) {
            badge = new ViewCountBadge(host);
            badges.put(host, badge);
        }
        badge.bind(host, viewCount, duration, thumbnail);
    }

    /**
     * @return The view count that the element of the video has in a part of its own, such as "171K" with the
     *         play icon next to it, or null. It is used only for a card that shows a duration and has a thumbnail
     *         to draw the badge on: not for a live video or another badge, and not if no thumbnail is placed.
     */
    @Nullable
    private static String findElementViewCount(@Nullable String videoId, CardInfo info,
                                               @Nullable Rect duration, @Nullable Rect thumbnail, boolean useOriginal) {
        if (videoId == null || !info.hasDuration || (duration == null && thumbnail == null)
                || (info.durationText != null && !FeedVideoCardsPatch.isDurationText(info.durationText))) {
            return null;
        }
        return elementBadgeCount(videoId, useOriginal);
    }

    @Nullable
    static String elementBadgeCount(String videoId, boolean useOriginal) {
        // NativeFeedMetadata runs before the Litho element analyzer, which sees only the remaining parts.
        if (useOriginal) {
            var original = NativeFeedMetadata.lithoCount(videoId);
            if (original != null) return original.confirmed();
        }

        return shortenViewCount(FeedElementViewCounts.get(videoId));
    }

    /**
     * @return If the card is shown only down to the edge of the list, such as while it enters from the bottom.
     */
    private static boolean isEnteringFromBottom(ComponentHost host) {
        Rect visible = new Rect();
        return host.getLocalVisibleRect(visible) && visible.top == 0 && visible.bottom < host.getHeight();
    }

    private static void setViewCountPending(ComponentHost host, boolean pending) {
        if (pending) {
            pendingViewCounts.put(host, Boolean.TRUE);
        } else {
            pendingViewCounts.remove(host);
        }
    }

    /**
     * @return If the view count of the video of a card is not known yet, as the texts below the title are not
     *         shown, so the like count badge waits for it. Must be called on the main thread.
     */
    public static boolean isViewCountPending(ViewGroup host) {
        return pendingViewCounts.containsKey(host);
    }

    /**
     * @return The text size of a badge of this height, the same as of the view count badge.
     */
    public static float getBadgeTextSize(View view, int height) {
        final float maxTextSize = TEXT_SP * view.getResources().getDisplayMetrics().density
                * view.getResources().getConfiguration().fontScale;
        return Math.min(maxTextSize, height * TEXT_SIZE_OF_HEIGHT);
    }

    /**
     * @return Where the view count badge of a card is, relative to the card, or null if it is not shown.
     *         Must be called on the main thread.
     */
    @Nullable
    public static Rect getBadgeBounds(ViewGroup host) {
        ViewCountBadge badge = badges.get(host);
        return badge == null || !badge.added ? null : new Rect(badge.getBounds());
    }

    /**
     * Sets if the like count badge of the Return YouTube Dislike patch is shown right after the view count badge,
     * as one badge. Then the view count badge has no rounded corners at its right.
     * Must be called on the main thread.
     */
    public static void setBadgeJoined(ViewGroup host, boolean joined) {
        ViewCountBadge badge = badges.get(host);
        if (badge != null && badge.joined != joined) {
            badge.joined = joined;
            badge.invalidateSelf();
        }
    }

    // endregion

    /**
     * Dark rounded badge with a play icon and the view count, drawn on the overlay of the card.
     */
    private static final class ViewCountBadge extends Drawable {
        private final Paint backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path iconPath = new Path();
        private final Path backgroundPath = new Path();
        private final float[] radii = new float[8];
        private final RectF rect = new RectF();
        @Nullable
        private final GlassThumbnailBadgesPatch.Glass glass = GlassThumbnailBadgesPatch.ENABLED
                ? new GlassThumbnailBadgesPatch.Glass() : null;
        private final float density;
        private final float maxTextSize;
        private final WeakReference<ViewGroup> hostRef;

        @Nullable
        private String viewCount;
        private boolean added;
        /** If the like count badge is shown right after this badge, at its right. */
        private boolean joined;
        private int thumbnailEdgesSum;
        private final Rect inlineBounds = new Rect();
        private int alpha = 255;
        @Nullable
        private ValueAnimator fadeIn;

        ViewCountBadge(ViewGroup host) {
            hostRef = new WeakReference<>(host);
            density = host.getResources().getDisplayMetrics().density;
            maxTextSize = TEXT_SP * density * host.getResources().getConfiguration().fontScale;

            backgroundPaint.setColor(BACKGROUND_COLOR);

            textPaint.setColor(TEXT_COLOR);
            textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            textPaint.setTextSize(maxTextSize);

            iconPaint.setColor(TEXT_COLOR);
            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setStrokeJoin(Paint.Join.ROUND);
            iconPaint.setStrokeCap(Paint.Cap.ROUND);
            iconPaint.setStrokeWidth(ICON_STROKE_DP * density);
        }

        private int px(float dp) {
            return Math.round(dp * density);
        }

        /**
         * @param thumbnail The thumbnail, or null if not found.
         *                  Then a 16:9 thumbnail as wide as the card is used.
         */
        void bind(ViewGroup host, String newViewCount, @Nullable Rect duration, @Nullable Rect thumbnail) {
            // Fades in when shown, or when the card shows another video.
            // Not when the card is only laid out again.
            final boolean changed = !newViewCount.equals(viewCount);
            viewCount = newViewCount;

            // Cards of some layouts show the thumbnail inset from their edges,
            // so the margins are from the edges of the thumbnail, not of the card.
            final Rect frame = thumbnail != null
                    ? thumbnail
                    : new Rect(0, 0, host.getWidth(),
                    Math.round(host.getWidth() * FeedVideoCardsPatch.THUMBNAIL_RATIO));

            // Same height, bottom and margin as the duration badge.
            final int top;
            final int bottom;
            final int left;
            if (duration != null) {
                top = duration.top;
                bottom = duration.bottom;
                // A neighboring icon can push the timer inward. Do not mirror that icon as empty space.
                int margin = Math.max(0, frame.right - duration.right);
                if (margin > duration.height()) margin = px(FALLBACK_MARGIN_DP);
                left = frame.left + margin + px(EXTRA_LEFT_MARGIN_DP);
            } else {
                bottom = frame.bottom - px(FALLBACK_MARGIN_DP);
                top = bottom - px(FALLBACK_HEIGHT_DP);
                left = frame.left + px(FALLBACK_MARGIN_DP + EXTRA_LEFT_MARGIN_DP);
            }
            final int height = bottom - top;

            textPaint.setTextSize(Math.min(maxTextSize, height * TEXT_SIZE_OF_HEIGHT));
            final float iconSize = textPaint.getTextSize() * ICON_SIZE_OF_TEXT;
            final int width = Math.round(px(PADDING_DP) * 2 + iconSize + px(GAP_DP)
                    + textPaint.measureText(viewCount));

            thumbnailEdgesSum = frame.left + frame.right;
            setBounds(left, top, left + width, bottom);
            if (!added) {
                host.getOverlay().add(this);
                added = true;
            }
            if (changed) {
                startFadeIn();
            } else {
                invalidateSelf();
            }
        }

        private void startFadeIn() {
            endFadeIn();
            ValueAnimator animator = ValueAnimator.ofInt(0, 255);
            animator.setDuration(FeedVideoCardsPatch.BADGE_FADE_IN_MS);
            animator.addUpdateListener(animation -> setAlpha((int) animation.getAnimatedValue()));
            fadeIn = animator;
            setAlpha(0);
            animator.start();
        }

        /**
         * Ends the fade in, so the badge is fully shown.
         */
        private void endFadeIn() {
            if (fadeIn != null) {
                ValueAnimator animator = fadeIn;
                fadeIn = null;
                animator.end();
            }
        }

        void detach(ViewGroup host) {
            if (glass != null) glass.releaseWindowBlur();
            endFadeIn();
            if (added) {
                host.getOverlay().remove(this);
                added = false;
            }
        }

        private void setBackgroundRadii(float radius) {
            // The like count badge continues this badge on the right.
            final float right = joined ? 0 : radius;
            radii[0] = radii[1] = radii[6] = radii[7] = radius;
            radii[2] = radii[3] = radii[4] = radii[5] = right;
        }

        private void drawBackground(Canvas canvas) {
            final float radius = px(RADIUS_DP);
            if (joined) {
                setBackgroundRadii(radius);
                backgroundPath.reset();
                backgroundPath.addRoundRect(rect, radii, Path.Direction.CW);
                canvas.drawPath(backgroundPath, backgroundPaint);
            } else {
                canvas.drawRoundRect(rect, radius, radius, backgroundPaint);
            }
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            if (GlassThumbnailBadgesPatch.isDrawingCopy()) return;

            ViewGroup host = hostRef.get();
            // The processor can switch models before the next layout pass. Never paint the previous count.
            if (host instanceof NativeFeedCard.Owner && NativeFeedCard.get(host) == null) {
                if (glass != null) glass.releaseWindowBlur();
                return;
            }
            if (viewCount == null || host == null) {
                if (glass != null) glass.releaseWindowBlur();
                if (viewCount == null) return;
            }
            final boolean inline = host != null && FeedVideoCardsPatch.isCardPlayingInline(host);
            if (inline && glass == null) return;
            backgroundPaint.setAlpha(Color.alpha(BACKGROUND_COLOR) * alpha / 255);
            textPaint.setAlpha(alpha);
            iconPaint.setAlpha(alpha);

            Rect bounds = getBounds();
            if (inline && host.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
                inlineBounds.set(bounds);
                inlineBounds.offset(thumbnailEdgesSum - bounds.left - bounds.right, 0);
                bounds = inlineBounds;
            }
            rect.set(bounds);
            if (glass != null && host != null) {
                setBackgroundRadii(GlassThumbnailBadgesPatch.getCornerRadius(bounds.height()));
                if (!glass.draw(canvas, host, rect, radii, 0, 0, alpha, inline)) {
                    if (inline) return;
                    drawBackground(canvas);
                }
            } else {
                drawBackground(canvas);
            }

            final float centerY = bounds.exactCenterY();
            final float iconSize = textPaint.getTextSize() * ICON_SIZE_OF_TEXT;
            final float iconLeft = bounds.left + px(PADDING_DP) + iconPaint.getStrokeWidth() / 2;
            final float iconHeight = iconSize - iconPaint.getStrokeWidth();
            final float iconWidth = iconHeight * ICON_WIDTH_OF_HEIGHT;
            iconPath.reset();
            iconPath.moveTo(iconLeft, centerY - iconHeight / 2);
            iconPath.lineTo(iconLeft + iconWidth, centerY);
            iconPath.lineTo(iconLeft, centerY + iconHeight / 2);
            iconPath.close();
            canvas.drawPath(iconPath, iconPaint);

            Paint.FontMetrics metrics = textPaint.getFontMetrics();
            final float textX = bounds.left + px(PADDING_DP) + iconSize + px(GAP_DP);
            final float baseline = centerY - (metrics.ascent + metrics.descent) / 2;
            canvas.drawText(viewCount, textX, baseline, textPaint);
        }

        @Override
        public void setAlpha(int alpha) {
            this.alpha = alpha;
            invalidateSelf();
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
