/*
 * Copyright (C) 2022-2026 anddea
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Original author(s):
 * - anddea (https://github.com/anddea)
 * - inotia00 (https://github.com/inotia00)
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-10-24
 * Modified by lavinhoque33, 2026-12-04
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.extension.youtube.returnyoutubedislike;

import static app.morphe.extension.shared.returnyoutubedislike.ReturnYouTubeDislike.Vote;
import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.shared.utils.Utils.isSDKAbove;
import static app.morphe.extension.shared.utils.Utils.newSpanUsingStylingOfAnotherSpan;
import static app.morphe.extension.youtube.utils.ExtendedUtils.isSpoofingToLessThan;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;
import android.graphics.drawable.shapes.RectShape;
import android.icu.number.LocalizedNumberFormatter;
import android.icu.number.Notation;
import android.icu.number.NumberFormatter;
import android.icu.text.CompactDecimalFormat;
import android.icu.text.DecimalFormat;
import android.icu.text.DecimalFormatSymbols;
import android.icu.text.NumberFormat;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.ImageSpan;
import android.text.style.ReplacementSpan;

import androidx.annotation.GuardedBy;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

import app.morphe.extension.shared.returnyoutubedislike.requests.RYDVoteData;
import app.morphe.extension.shared.returnyoutubedislike.requests.ReturnYouTubeDislikeApi;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.utils.ThemeUtils;

/**
 * Handles fetching and creation/replacing of RYD dislike text spans.
 * <p>
 * Because Litho creates spans using multiple threads, this entire class supports multithreading as well.
 */
public class ReturnYouTubeDislike {

    /**
     * How long to retain successful RYD fetches.
     */
    private static final long CACHE_TIMEOUT_SUCCESS_MILLISECONDS = 7 * 60 * 1000; // 7 Minutes

    /**
     * How long to retain unsuccessful RYD fetches,
     * and also the minimum time before retrying again.
     */
    private static final long CACHE_TIMEOUT_FAILURE_MILLISECONDS = 3 * 60 * 1000; // 3 Minutes

    /**
     * Unique placeholder character, used to detect if a segmented span already has dislikes added to it.
     * Must be something YouTube is unlikely to use, as it's searched for in all usage of Rolling Number.
     */
    private static final char MIDDLE_SEPARATOR_CHARACTER = '◎'; // 'bullseye'

    public static final boolean IS_SPOOFING_TO_OLD_SEPARATOR_COLOR =
            isSpoofingToLessThan("18.10.00");

    /**
     * Cached lookup of all video ids.
     */
    @GuardedBy("itself")
    private static final Map<String, ReturnYouTubeDislike> fetchCache = new HashMap<>();

    /**
     * Used to send votes, one by one, in the same order the user created them.
     */
    private static final ExecutorService voteSerialExecutor = Executors.newSingleThreadExecutor();

    /**
     * For formatting dislikes as number.
     */
    @GuardedBy("ReturnYouTubeDislike.class") // not thread safe
    private static CompactDecimalFormat dislikeCountFormatter;

    /**
     * For formatting dislikes as percentage.
     */
    @GuardedBy("ReturnYouTubeDislike.class")
    private static NumberFormat dislikePercentageFormatter;

    /**
     * For formatting dislikes as a full count with grouping.
     */
    @GuardedBy("ReturnYouTubeDislike.class")
    private static NumberFormat fullCountFormatter;

    // Used for segmented dislike spans in Litho regular player.
    public static final Rect leftSeparatorBounds;
    private static final Rect middleSeparatorBounds;

    /**
     * Horizontal padding between the left and middle separator.
     */
    public static final int leftSeparatorShapePaddingPixels;
    private static final ShapeDrawable leftSeparatorShape;

    static {
        leftSeparatorBounds = new Rect(0, 0,
                Utils.dipToPixels(1.2f),
                Utils.dipToPixels(14f));
        final int middleSeparatorSize = Utils.dipToPixels(3.7f);
        middleSeparatorBounds = new Rect(0, 0, middleSeparatorSize, middleSeparatorSize);

        leftSeparatorShapePaddingPixels = Utils.dipToPixels(8.4f);

        leftSeparatorShape = new ShapeDrawable(new RectShape());
        leftSeparatorShape.setBounds(leftSeparatorBounds);

        ReturnYouTubeDislikeApi.toastOnConnectionError = Settings.RYD_TOAST_ON_CONNECTION_ERROR.get();
    }

    private final String videoId;

    private volatile boolean fetchCompleted;
    @Nullable
    private volatile RYDVoteData fetchedVotes;
    private volatile int revision;

    /** Main-thread listeners, owned by their live bindings rather than by the request cache. */
    private final Set<Runnable> listeners = Collections.newSetFromMap(new WeakHashMap<>());
    private volatile boolean hasListeners;
    @GuardedBy("this")
    private boolean publicationPosted;

    /**
     * Time this request was created.
     */
    private final long timeFetched;

    /**
     * Optional current vote status of the UI.  Used to apply a user vote that was done on a previous video viewing.
     */
    @Nullable
    @GuardedBy("this")
    private Vote userVote;

    /**
     * Color of the left and middle separator, based on the color of the right separator.
     * It's unknown where YT gets the color from, and the values here are approximated by hand.
     * Ideally, this would be the actual color YT uses at runtime.
     * <p>
     * Older versions before the 'Me' library tab use a slightly different color.
     * If spoofing was previously used and is now turned off,
     * or an old version was recently upgraded then the old colors are sometimes still used.
     */
    private static int getSeparatorColor() {
        if (IS_SPOOFING_TO_OLD_SEPARATOR_COLOR) {
            return ThemeUtils.isDarkModeEnabled()
                    ? 0x29AAAAAA  // transparent dark gray
                    : 0xFFD9D9D9; // light gray
        }

        return ThemeUtils.isDarkModeEnabled()
                ? 0x33FFFFFF
                : 0xFFD9D9D9;
    }

    public static ShapeDrawable getLeftSeparatorDrawable() {
        leftSeparatorShape.getPaint().setColor(getSeparatorColor());
        return leftSeparatorShape;
    }

    @NonNull
    private SpannableString createSegmentedCountSpan(@NonNull Spanned oldSpannable,
                                                     boolean isRollingNumber,
                                                     @NonNull RYDVoteData voteData,
                                                     @NonNull Object watchSession,
                                                     @Nullable Vote userVote) {

        // Note: Some locales use right to left layout (Arabic, Hebrew, etc.).
        // If making changes to this code, change device settings to an RTL language and verify layout is correct.
        CharSequence oldLikes = oldSpannable;

        // YouTube creators can hide the like count on a video,
        // and the like count appears as a device language specific string that says 'Like'.
        // Check if the string contains any numbers.
        if (!Utils.containsNumber(oldLikes)) {
            Long originalLikeCount = getOriginalLikeCount(userVote);

            if (originalLikeCount != null) {
                Logger.printDebug(() -> "Using original like count");
                oldLikes = formatDislikeCount(originalLikeCount);
            } else if (Settings.RYD_ESTIMATED_LIKE.get()) {
                // Likes are hidden by video creator
                //
                // RYD does not directly provide like data, but can use an estimated likes
                // using the same scale factor RYD applied to the raw dislikes.
                //
                // example video: https://www.youtube.com/watch?v=UnrU5vxCHxw
                // RYD data: https://returnyoutubedislikeapi.com/votes?videoId=UnrU5vxCHxw
                Logger.printDebug(() -> "Using estimated likes");
                oldLikes = formatDislikeCount(voteData.getLikeCount());
            } else {
                // Change the "Likes" string to show that likes and dislikes are hidden.
                String hiddenMessageString = str("revanced_ryd_video_likes_hidden_by_video_owner");
                if (DislikePill.isEnabled()) {
                    DislikePill.update(watchSession, "", 0);
                }
                return newSpanUsingStylingOfAnotherSpan(oldSpannable, hiddenMessageString);
            }
        }

        if (DislikePill.isEnabled()) {
            ForegroundColorSpan[] colors = oldSpannable.getSpans(0, oldSpannable.length(), ForegroundColorSpan.class);
            int color = colors.length == 0 ? 0 : colors[0].getForegroundColor();
            DislikePill.update(watchSession, formatDislikes(voteData), color);

            return newSpanUsingStylingOfAnotherSpan(oldSpannable, oldLikes);
        }

        SpannableStringBuilder builder = new SpannableStringBuilder();
        final boolean compactLayout = Settings.RYD_COMPACT_LAYOUT.get();

        if (!compactLayout) {
            String leftSeparatorString = Utils.getTextDirectionString();
            final Spannable leftSeparatorSpan;
            if (isRollingNumber) {
                leftSeparatorSpan = new SpannableString(leftSeparatorString);
            } else {
                leftSeparatorString += "  ";
                leftSeparatorSpan = new SpannableString(leftSeparatorString);
                // Styling spans cannot overwrite RTL or LTR character.
                leftSeparatorSpan.setSpan(
                        new VerticallyCenteredImageSpan(getLeftSeparatorDrawable(), false),
                        1, 2, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                leftSeparatorSpan.setSpan(
                        new FixedWidthEmptySpan(leftSeparatorShapePaddingPixels),
                        2, 3, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            }
            builder.append(leftSeparatorSpan);
        }

        // likes
        builder.append(newSpanUsingStylingOfAnotherSpan(oldSpannable, oldLikes));

        // middle separator
        String middleSeparatorString = compactLayout
                ? "  " + MIDDLE_SEPARATOR_CHARACTER + "  "
                : "  \u2009" + MIDDLE_SEPARATOR_CHARACTER + "\u2009  "; // u2009 = 'narrow space' character
        final int shapeInsertionIndex = middleSeparatorString.length() / 2;
        Spannable middleSeparatorSpan = new SpannableString(middleSeparatorString);
        ShapeDrawable shapeDrawable = new ShapeDrawable(new OvalShape());
        shapeDrawable.getPaint().setColor(getSeparatorColor());
        shapeDrawable.setBounds(middleSeparatorBounds);
        // Use original text width if using Rolling Number,
        // to ensure the replacement styled span has the same width as the measured String,
        // otherwise layout can be broken (especially on devices with small system font sizes).
        middleSeparatorSpan.setSpan(
                new VerticallyCenteredImageSpan(shapeDrawable, isRollingNumber),
                shapeInsertionIndex, shapeInsertionIndex + 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        builder.append(middleSeparatorSpan);

        // dislikes
        builder.append(newSpannableWithDislikes(oldSpannable, voteData));

        return new SpannableString(builder);
    }

    /**
     * @return If the text is likely for a previously created likes/dislikes segmented span.
     */
    public static boolean isPreviouslyCreatedSegmentedSpan(@NonNull String text) {
        return text.indexOf(MIDDLE_SEPARATOR_CHARACTER) >= 0;
    }

    /**
     * Gets the original like count of the video, adjusted dynamically to match the public button count.
     * <p>
     * The cached count in {@link VideoInformation} represents the
     * "base unliked count" (the like count when the user has not liked the video).
     * If the user's current vote state is {@link Vote#LIKE}, we increment this base count by 1 to
     * dynamically reflect the user's like in the displayed count overlay.
     * Otherwise, we return the base unliked count directly.
     *
     * @param userVote Current user's vote state.
     * @return Adjusted original like count or null if not available.
     */
    @Nullable
    private static Long getOriginalLikeCount(@Nullable Vote userVote) {
        Long baseUnlikedCount = VideoInformation.getOriginalLikeCount();
        if (baseUnlikedCount == null) {
            return null;
        }
        return (userVote == Vote.LIKE) ? baseUnlikedCount + 1 : baseUnlikedCount;
    }

    private static SpannableString newSpannableWithLikes(@NonNull Spanned sourceStyling, @NonNull RYDVoteData voteData, @Nullable Long originalLikeCount) {
        Logger.printDebug(() -> "newSpannableWithLikes: sourceStyling='" + sourceStyling 
                + "', containsNumber=" + Utils.containsNumber(sourceStyling)
                + ", originalLikeCount=" + originalLikeCount 
                + ", voteData.getLikeCount()=" + voteData.getLikeCount());

        if (originalLikeCount != null && !Utils.containsNumber(sourceStyling)) {
            Logger.printDebug(() -> "newSpannableWithLikes: APPLIED ORIGINAL LIKE COUNT=" + originalLikeCount + " (ignoring RYD count=" + voteData.getLikeCount() + ")");
            return newSpanUsingStylingOfAnotherSpan(sourceStyling, formatDislikeCount(originalLikeCount));
        }

        if (originalLikeCount == null && !Settings.RYD_ESTIMATED_LIKE.get()) {
            Logger.printDebug(() -> "newSpannableWithLikes: Likes are hidden or unavailable, and estimated likes are disabled");
            return newSpanUsingStylingOfAnotherSpan(sourceStyling, "");
        }

        Logger.printDebug(() -> "newSpannableWithLikes: FALLING BACK TO RYD ESTIMATED LIKES=" + voteData.getLikeCount() + " (originalLikeCount=" + originalLikeCount + ")");
        return newSpanUsingStylingOfAnotherSpan(sourceStyling, formatDislikeCount(voteData.getLikeCount()));
    }

    private static SpannableString newSpannableWithDislikes(@NonNull Spanned sourceStyling, @NonNull RYDVoteData voteData) {
        return newSpanUsingStylingOfAnotherSpan(sourceStyling, formatDislikes(voteData));
    }

    private static String formatDislikes(@NonNull RYDVoteData voteData) {
        return Settings.RYD_DISLIKE_PERCENTAGE.get()
                ? formatDislikePercentage(voteData.getDislikePercentage())
                : formatDislikeCount(voteData.getDislikeCount());
    }

    /**
     * @return The full dislike count with grouping (such as 12,345), or the percentage if dislikes are shown
     *         as a percentage. Null if the fetch has not completed or it failed, so no count is made up.
     */
    @Nullable
    public String getFormattedDislikesFullCount() {
        RYDVoteData voteData = fetchedVotes;
        if (voteData == null) {
            return null;
        }

        return Settings.RYD_DISLIKE_PERCENTAGE.get()
                ? formatDislikePercentage(voteData.getDislikePercentage())
                : formatFullCount(voteData.getDislikeCount());
    }

    private static String formatFullCount(long count) {
        if (isSDKAbove(24)) {
            synchronized (ReturnYouTubeDislike.class) { // Number formatter is not thread safe.
                if (fullCountFormatter == null) {
                    Locale locale = Locale.getDefault();
                    fullCountFormatter = NumberFormat.getIntegerInstance(locale);
                    useEnglishDigits(fullCountFormatter, locale);
                }
                return fullCountFormatter.format(count);
            }
        }

        // Will never be reached, as the oldest supported YouTube app requires Android N or greater.
        return String.valueOf(count);
    }

    /**
     * YouTube disregards locale specific number characters and instead shows English number characters
     * everywhere. To use the same behavior, override the digit characters to use English
     * so languages such as Arabic will show "1.234" instead of the native "۱,۲۳٤".
     */
    private static void useEnglishDigits(NumberFormat formatter, Locale locale) {
        if (isSDKAbove(28) && formatter instanceof DecimalFormat decimalFormat) {
            DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(locale);
            symbols.setDigitStrings(DecimalFormatSymbols.getInstance(Locale.ENGLISH).getDigitStrings());
            decimalFormat.setDecimalFormatSymbols(symbols);
        }
    }

    /**
     * Formats a raw number count to a localized short string (e.g. 5.5M or 5,5 млн.).
     * <p>
     * Sets the rounding mode of the formatter to {@link android.icu.math.BigDecimal#ROUND_HALF_UP}
     * so that numbers like 5,497,264 correctly round to 5.5M instead of truncating.
     *
     * @param dislikeCount Raw count to format.
     * @return Localized formatted count string.
     */
    private static String formatDislikeCount(long dislikeCount) {
        if (isSDKAbove(24)) {
            synchronized (ReturnYouTubeDislike.class) { // Number formatter is not thread safe.
                if (dislikeCountFormatter == null) {
                    // Must use default locale and not Utils context locale,
                    // otherwise if using a different settings language then the
                    // formatting will use that of the different language.
                     Locale locale = Locale.getDefault();
                     dislikeCountFormatter = CompactDecimalFormat.getInstance(locale, CompactDecimalFormat.CompactStyle.SHORT);
                     dislikeCountFormatter.setRoundingMode(android.icu.math.BigDecimal.ROUND_HALF_UP);

                    useEnglishDigits(dislikeCountFormatter, locale);
                }
                return dislikeCountFormatter.format(dislikeCount);
            }
        }

        // Will never be reached, as the oldest supported YouTube app requires Android N or greater.
        return String.valueOf(dislikeCount);
    }

    /**
     * Formats the like count the way YouTube does, which truncates instead of rounding (2,589 is 2.5K).
     * Android 10 and lower lack the formatter that can truncate, and round instead.
     */
    public static String formatLikeCount(long likeCount) {
        if (isSDKAbove(30)) {
            return TruncatingLikeCountFormatter.format(likeCount);
        }

        return formatDislikeCount(likeCount);
    }

    /**
     * CompactDecimalFormat ignores its rounding mode, so this uses the newer ICU number formatter.
     * A separate class keeps the Android 11 classes from loading on older devices.
     */
    @RequiresApi(30)
    private static final class TruncatingLikeCountFormatter {
        // Immutable and thread safe without synchronization.
        private static final LocalizedNumberFormatter formatter;

        static {
            Locale locale = Locale.getDefault();
            DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(locale);
            symbols.setDigitStrings(DecimalFormatSymbols.getInstance(Locale.ENGLISH).getDigitStrings());

            formatter = NumberFormatter.withLocale(locale)
                    .notation(Notation.compactShort())
                    .roundingMode(RoundingMode.DOWN)
                    .symbols(symbols);
        }

        static String format(long count) {
            return formatter.format(count).toString();
        }
    }

    private static String formatDislikePercentage(float dislikePercentage) {
        if (isSDKAbove(24)) {
            synchronized (ReturnYouTubeDislike.class) { // number formatter is not thread safe, must synchronize
                if (dislikePercentageFormatter == null) {
                    Locale locale = Locale.getDefault();
                    dislikePercentageFormatter = NumberFormat.getPercentInstance(locale);

                    useEnglishDigits(dislikePercentageFormatter, locale);
                }
                if (dislikePercentage >= 0.01) { // at least 1%
                    dislikePercentageFormatter.setMaximumFractionDigits(0); // show only whole percentage points
                } else {
                    dislikePercentageFormatter.setMaximumFractionDigits(1); // show up to 1 digit precision
                }
                return dislikePercentageFormatter.format(dislikePercentage);
            }
        }

        // Will never be reached, as the oldest supported YouTube app requires Android N or greater.
        return String.valueOf((int) (dislikePercentage * 100));
    }

    @NonNull
    public static ReturnYouTubeDislike getFetchForVideoId(@NonNull String videoId) {
        return getFetchForVideoId(videoId, true);
    }

    /**
     * @return The cached fetch of the video, or null if the video was not fetched.
     */
    @Nullable
    public static ReturnYouTubeDislike getFetchForVideoIdOrNull(@NonNull String videoId) {
        return getFetchForVideoId(videoId, false);
    }

    @Nullable
    private static ReturnYouTubeDislike getFetchForVideoId(@NonNull String videoId, boolean createIfNeeded) {
        Objects.requireNonNull(videoId);
        synchronized (fetchCache) {
            // Remove any expired entries.
            final long now = System.currentTimeMillis();
            if (isSDKAbove(24)) {
                fetchCache.values().removeIf(value -> {
                    final boolean expired = value.isExpired(now);
                    if (expired)
                        Logger.printDebug(() -> "Removing expired fetch: " + value.videoId);
                    return expired;
                });
            } else {
                final Iterator<Map.Entry<String, ReturnYouTubeDislike>> itr = fetchCache.entrySet().iterator();
                while (itr.hasNext()) {
                    final Map.Entry<String, ReturnYouTubeDislike> entry = itr.next();
                    if (entry.getValue().isExpired(now)) {
                        Logger.printDebug(() -> "Removing expired fetch: " + entry.getValue().videoId);
                        itr.remove();
                    }
                }
            }

            ReturnYouTubeDislike fetch = fetchCache.get(videoId);
            if (fetch == null && createIfNeeded) {
                fetch = new ReturnYouTubeDislike(videoId);
                fetchCache.put(videoId, fetch);
            }
            return fetch;
        }
    }

    /**
     * Should be called if the user changes dislikes appearance settings.
     */
    public static void clearAllUICaches() {
        synchronized (fetchCache) {
            for (ReturnYouTubeDislike fetch : fetchCache.values()) {
                fetch.clearUICache();
            }
        }
    }

    private ReturnYouTubeDislike(@NonNull String videoId) {
        this(videoId, () -> ReturnYouTubeDislikeApi.fetchVotes(videoId), Utils::runOnBackgroundThread);
    }

    ReturnYouTubeDislike(String videoId, Supplier<RYDVoteData> fetch, Executor executor) {
        this.videoId = Objects.requireNonNull(videoId);
        this.timeFetched = System.currentTimeMillis();
        executor.execute(() -> {
            RYDVoteData votes = null;
            try {
                votes = fetch.get();
            } catch (RuntimeException ex) {
                Logger.printException(() -> "Vote request failed: " + videoId, ex);
            } finally {
                completeFetch(votes);
            }
        });
    }

    private synchronized void completeFetch(@Nullable RYDVoteData votes) {
        if (votes != null && !videoId.equals(votes.videoId)) {
            votes = null;
        }
        if (votes != null && userVote != null) {
            votes.updateUsingVote(userVote);
        }
        fetchedVotes = votes;
        fetchCompleted = true;
        invalidateCounts();
    }

    private boolean isExpired(long now) {
        final long timeSinceCreation = now - timeFetched;
        if (timeSinceCreation < CACHE_TIMEOUT_FAILURE_MILLISECONDS) {
            return false; // Not expired, even if the API call failed.
        }
        if (timeSinceCreation > CACHE_TIMEOUT_SUCCESS_MILLISECONDS) {
            return true; // Always expired.
        }
        // Pending requests are shared, including when a card and the player request the same ID.
        return fetchCompleted && fetchedVotes == null;
    }

    /** A feed card may retry a failed request when the existing failure-cache period ends. */
    public boolean isFailedAndExpired() {
        return fetchCompleted && fetchedVotes == null && isExpired(System.currentTimeMillis());
    }

    @Nullable
    public RYDVoteData getFetchedVotes() {
        return fetchedVotes;
    }

    public int getRevision() {
        return revision;
    }

    /** Called only by a main-thread binding. The binding also reads the current snapshot on attach. */
    public void addDataListener(Runnable listener) {
        listeners.add(listener);
        hasListeners = true;
    }

    public void removeDataListener(Runnable listener) {
        listeners.remove(listener);
        hasListeners = !listeners.isEmpty();
    }

    private synchronized void invalidateCounts() {
        ++revision;
        if (hasListeners && !publicationPosted) {
            publicationPosted = true;
            Utils.runOnMainThread(this::publishCounts);
        }
    }

    private void publishCounts() {
        synchronized (this) {
            publicationPosted = false;
        }
        if (listeners.isEmpty()) {
            return;
        }
        // A binding can detach while another listener is updating the native hierarchy.
        for (Runnable listener : new ArrayList<>(listeners)) {
            if (listeners.contains(listener)) {
                try {
                    listener.run();
                } catch (Exception ex) {
                    Logger.printException(() -> "Updating RYD counts failed: " + videoId, ex);
                }
            }
        }
    }

    public void clearUICache() {
        invalidateCounts();
    }

    /**
     * Must call off main thread, as this will make a network call if user is not yet registered.
     *
     * @return ReturnYouTubeDislike user ID. If user registration has never happened
     * and the network call fails, this returns NULL.
     */
    @Nullable
    private static String getUserId() {
        Utils.verifyOffMainThread();

        String userId = Settings.RYD_USER_ID.get();
        if (!userId.isEmpty()) {
            return userId;
        }

        userId = ReturnYouTubeDislikeApi.registerAsNewUser();
        if (userId != null) {
            Settings.RYD_USER_ID.save(userId);
        }
        return userId;
    }

    @NonNull
    public String getVideoId() {
        return videoId;
    }

    /**
     * @return the replacement span containing dislikes, or the original span if RYD is not available.
     */
    @NonNull
    public synchronized Spanned getSegmentedCountSpan(
            @NonNull Spanned original, boolean isRollingNumber, @NonNull Object watchSession) {
        RYDVoteData votes = fetchedVotes;
        // Fullscreen descriptions can use the same rolling-number component for a view count.
        if (votes == null || PlayerType.getCurrent().isFullScreenOrSlidingFullScreen()) {
            return original;
        }
        return createSegmentedCountSpan(original, isRollingNumber, votes, watchSession, userVote);
    }

    /**
     * Called when a regular video action bar like count label is created.
     */
    @NonNull
    public Spanned getLikeSpanForRegularVideoActionButton(@NonNull Spanned original) {
        return updateRegularActionButtonSpan(original, true);
    }

    /**
     * Called when a regular video action bar dislike count label is created.
     */
    @NonNull
    public Spanned getDislikeSpanForRegularVideoActionButton(@NonNull Spanned original) {
        return updateRegularActionButtonSpan(original, false);
    }

    @NonNull
    private synchronized Spanned updateRegularActionButtonSpan(@NonNull Spanned original, boolean spanIsForLikes) {
        if (PlayerType.getCurrent().isFullScreenOrSlidingFullScreen()) {
            return original;
        }

        RYDVoteData votes = fetchedVotes;
        Long originalLikeCount = spanIsForLikes ? getOriginalLikeCount(userVote) : null;
        if (votes == null) {
            // The native count is independent of the request (including a failed request).
            return originalLikeCount == null ? original
                    : newSpanUsingStylingOfAnotherSpan(original, formatDislikeCount(originalLikeCount));
        }

        return spanIsForLikes ? newSpannableWithLikes(original, votes, originalLikeCount)
                : newSpannableWithDislikes(original, votes);
    }

    public void sendVote(@NonNull Vote vote) {
        Utils.verifyOnMainThread();
        Objects.requireNonNull(vote);
        try {
            setUserVote(vote);

            voteSerialExecutor.execute(() -> {
                try { // Must wrap in try/catch to properly log exceptions.
                    ReturnYouTubeDislikeApi.sendVote(getUserId(), videoId, vote);
                } catch (Exception ex) {
                    Logger.printException(() -> "Failed to send vote", ex);
                }
            });
        } catch (Exception ex) {
            Logger.printException(() -> "Error trying to send vote", ex);
        }
    }

    /**
     * Sets the current user vote value, and does not send the vote to the RYD API.
     * <p>
     * Only used to set value if thumbs up/down is already selected on video load.
     */
    public synchronized void setUserVote(@NonNull Vote vote) {
        Objects.requireNonNull(vote);
        if (userVote != vote) {
            userVote = vote;
            if (fetchedVotes != null) {
                fetchedVotes.updateUsingVote(vote);
            }
            invalidateCounts();
        }
    }

    @Nullable
    public synchronized Vote getUserVote() {
        return userVote;
    }
}

/**
 * Styles a Spannable with an empty fixed width.
 */
class FixedWidthEmptySpan extends ReplacementSpan {
    final int fixedWidth;

    /**
     * @param fixedWith Fixed width in screen pixels.
     */
    FixedWidthEmptySpan(int fixedWith) {
        this.fixedWidth = fixedWith;
        if (fixedWith < 0) throw new IllegalArgumentException();
    }

    @Override
    public int getSize(@NonNull Paint paint, @NonNull CharSequence text,
                       int start, int end, @Nullable Paint.FontMetricsInt fontMetrics) {
        return fixedWidth;
    }

    @Override
    public void draw(@NonNull Canvas canvas, CharSequence text, int start, int end,
                     float x, int top, int y, int bottom, @NonNull Paint paint) {
        // Nothing to draw.
    }
}

/**
 * Vertically centers a Spanned Drawable.
 */
class VerticallyCenteredImageSpan extends ImageSpan {
    final boolean useOriginalWidth;

    /**
     * @param useOriginalWidth Use the original layout width of the text this span is applied to,
     *                         and not the bounds of the Drawable. Drawable is always displayed using its own bounds,
     *                         and this setting only affects the layout width of the entire span.
     */
    public VerticallyCenteredImageSpan(Drawable drawable, boolean useOriginalWidth) {
        super(drawable);
        this.useOriginalWidth = useOriginalWidth;
    }

    @Override
    public int getSize(@NonNull Paint paint, @NonNull CharSequence text,
                       int start, int end, @Nullable Paint.FontMetricsInt fontMetrics) {
        Drawable drawable = getDrawable();
        Rect bounds = drawable.getBounds();
        if (fontMetrics != null) {
            Paint.FontMetricsInt paintMetrics = paint.getFontMetricsInt();
            final int fontHeight = paintMetrics.descent - paintMetrics.ascent;
            final int drawHeight = bounds.bottom - bounds.top;
            final int halfDrawHeight = drawHeight / 2;
            final int yCenter = paintMetrics.ascent + fontHeight / 2;

            fontMetrics.ascent = yCenter - halfDrawHeight;
            fontMetrics.top = fontMetrics.ascent;
            fontMetrics.bottom = yCenter + halfDrawHeight;
            fontMetrics.descent = fontMetrics.bottom;
        }
        if (useOriginalWidth) {
            return (int) paint.measureText(text, start, end);
        }
        return bounds.right;
    }

    @Override
    public void draw(@NonNull Canvas canvas, CharSequence text, int start, int end,
                     float x, int top, int y, int bottom, @NonNull Paint paint) {
        Drawable drawable = getDrawable();
        canvas.save();
        Paint.FontMetricsInt paintMetrics = paint.getFontMetricsInt();
        final int fontHeight = paintMetrics.descent - paintMetrics.ascent;
        final int yCenter = y + paintMetrics.descent - fontHeight / 2;
        final Rect drawBounds = drawable.getBounds();
        float translateX = x;
        if (useOriginalWidth) {
            // Horizontally center the drawable in the same space as the original text.
            translateX += (paint.measureText(text, start, end) - (drawBounds.right - drawBounds.left)) / 2;
        }
        final int translateY = yCenter - (drawBounds.bottom - drawBounds.top) / 2;
        canvas.translate(translateX, translateY);
        drawable.draw(canvas);
        canvas.restore();
    }
}
