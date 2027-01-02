/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3758
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-23
 * Modified by lavinhoque33, 2026-11-24
 * Modified by lavinhoque33, 2026-11-25
 * Modified by lavinhoque33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.LocaleList;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.text.TextUtils;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.facebook.litho.ComponentHost;
import com.facebook.litho.TextContent;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import app.morphe.extension.shared.innertube.utils.AuthUtils;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.StringRef;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.innertube.PlaylistEdit.PlaylistEditAction;
import app.morphe.extension.youtube.innertube.PlaylistEdit.PlaylistEditActionType;
import app.morphe.extension.youtube.innertube.queue.PlaylistQueueRenderer;
import app.morphe.extension.youtube.patches.feed.FeedViewCountPatch;
import app.morphe.extension.youtube.patches.general.DownloadActionsPatch;
import app.morphe.extension.youtube.patches.queue.ThumbnailQueueButton;
import app.morphe.extension.youtube.patches.queue.ThumbnailQueuePatch;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import app.morphe.extension.youtube.patches.utils.NativeFeedCard;
import app.morphe.extension.youtube.patches.utils.requests.PlaylistSearchRequest;
import app.morphe.extension.youtube.patches.utils.FlyoutUtils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.utils.ExtendedUtils;

/**
 * Feed video actions.
 * <p>
 * Feed videos are drawn by Litho, so a video has no view of its own. The root
 * {@link ComponentHost} of a full width video is recognized by its shape:
 * a 16:9 thumbnail at the top, and the menu button below it on the right.
 * <ul>
 *   <li>Tap and hold anywhere on the video: clicks the menu button of the video.</li>
 *   <li>Watch later button: drawn on the overlay of the root host. Tapping toggles membership in
 *       Watch later, and tapping and holding it opens the Save to playlist panel. Both run the
 *       command of the app directly, so they do not depend on the menu of the video.</li>
 *   <li>Add to queue button: tapping the upper-left thumbnail button starts or queues its video.</li>
 * </ul>
 * The content description of the menu button is localized and contains the title of its
 * video. The texts of the video are removed from it, and the remaining pattern is learned
 * the first time the menu of a video is opened. Until then, only videos with a duration or
 * a live badge are used, because posts with an image have the same shape.
 */
@SuppressWarnings("unused")
public final class FeedVideoActionsPatch {

    private static final boolean LONG_PRESS_MENU = isPatchIncluded() && Settings.FEED_LONG_PRESS_MENU.get();
    private static final boolean WATCH_LATER_BUTTON = isPatchIncluded() && Settings.FEED_WATCH_LATER_BUTTON.get();
    private static final boolean FEED_ACTIONS_ENABLED = LONG_PRESS_MENU || WATCH_LATER_BUTTON;
    private static final boolean QUEUE_BUTTON = ThumbnailQueuePatch.isEnabled();
    private static final boolean ENABLED = FEED_ACTIONS_ENABLED || QUEUE_BUTTON;

    private static final boolean USE_EXPERIMENTAL_ICONS = ExtendedUtils.IS_20_31_OR_GREATER
            && !ExtendedUtils.isSpoofingToLessThan("20.31.00");

    /** A video must be almost as wide as the screen. Shelves and grids are not changed. */
    private static final float MIN_WIDTH_OF_SCREEN = 0.7f;
    private static final float THUMBNAIL_RATIO = 9f / 16f;
    private static final int MIN_WIDTH_DP = 240;
    /** Minimum height of the video details below the thumbnail. */
    private static final int MIN_DETAILS_HEIGHT_DP = 40;
    /** Allowed overlap of the video details and the thumbnail. */
    private static final int THUMBNAIL_OVERLAP_DP = 8;
    private static final int MENU_BUTTON_MIN_DP = 20;
    private static final int MENU_BUTTON_MAX_DP = 72;
    /** The menu button is near the end of the video details. */
    private static final float MENU_BUTTON_MIN_CENTER_X = 0.8f;

    private static final int BADGE_SIZE_DP = 34;
    private static final int BADGE_ICON_DP = 20;
    private static final int BADGE_MARGIN_DP = 10;
    /** Same end inset as the duration and like-count badges. */
    private static final int BADGE_END_MARGIN_DP = 8;
    private static final int BADGE_TOUCH_SLOP_DP = 8;
    private static final int BADGE_COLOR = 0xA6000000;
    private static final int BADGE_ALPHA = 0xB3;
    private static final int BADGE_PRESSED_ALPHA = 0xFF;
    private static final int BADGE_ICON_COLOR = 0xFFFFFFFF;
    private static final int INLINE_CONTROL_SPACE_DP = 48;

    /** Space between the duration badge and the bottom of the thumbnail. */
    private static final int DURATION_BOTTOM_MARGIN_DP = 8;
    /** The menu button of a video is at most this far below the thumbnail. */
    private static final int MAX_MENU_BUTTON_BELOW_THUMBNAIL_DP = 64;

    /** Movement of the video on the screen that cancels a long press. */
    private static final int HOST_MOVE_TOLERANCE_DP = 2;

    /** Video texts shorter than this are not removed from the menu button description. */
    private static final int MIN_VIDEO_TEXT_LENGTH = 3;
    /** Separates the language from the learned pattern, which has only letters and spaces. */
    private static final char LANGUAGE_SEPARATOR = '|';
    /** Length of the fixed start or end a description must share with the learned one. */
    private static final int MIN_SHARED_LENGTH = 6;

    /** Duration of a video, such as 4:05 or 1:02:33. */
    private static final Pattern DURATION_PATTERN = Pattern.compile("^\\d{1,2}([:.]\\d{2}){1,2}$");
    private static final Pattern NOT_LETTERS_PATTERN = Pattern.compile("[^\\p{L}]+");

    private static final Pattern LETTERS_PATTERN = Pattern.compile("\\p{L}{2,}");

    private static final Pattern VIDEO_ID_PATTERN = Pattern.compile("^[\\w-]{11}$");

    // Main-thread state. A late response must never cross accounts or overwrite a newer edit.
    private static final Map<String, String> savedVideos = new HashMap<>();
    private static Object savedAccount;
    private static long nextSavedFetch;
    private static int savedGeneration;
    private static boolean fetchingSaved;
    @Nullable
    private static Drawable checkIcon;

    private static final StringRef VIDEO_ID_NOT_FOUND = StringRef.sfc("morphe_queue_manager_check_failed_video_id");

    private static final int GESTURE_NONE = 0;
    private static final int GESTURE_LONG_PRESS_PENDING = 1;
    private static final int GESTURE_BADGE = 2;
    private static final int GESTURE_CONSUMED = 3;
    private static final int GESTURE_QUEUE_BUTTON = 4;

    private static final Handler handler = new Handler(Looper.getMainLooper());

    /** Root hosts that currently show a video. Used only on the main thread. */
    private static final Map<ViewGroup, VideoCard> cards = new WeakHashMap<>();
    private static final Map<ViewGroup, ThumbnailQueueButton> queueButtons = new WeakHashMap<>();

    /**
     * Root hosts with a layout change, which are checked once the layout pass is done.
     * The root host is a LithoView, which may not call the layout method of its super class,
     * so the layout of any host schedules its root host.
     */
    private static final Map<ComponentHost, Boolean> rootsToUpdate = new WeakHashMap<>();
    private static boolean rootsUpdateScheduled;
    private static final Runnable updateRootsRunnable = FeedVideoActionsPatch::updateRoots;

    private static WeakReference<ViewGroup> gestureHostRef = new WeakReference<>(null);
    /** Card that Litho mounts whole for its menu, see {@link #mountMenuButton}. */
    private static WeakReference<ViewGroup> wholeCardRef = new WeakReference<>(null);
    private static final Rect visibleRect = new Rect();
    private static int gestureMode = GESTURE_NONE;
    @Nullable
    private static ThumbnailQueueButton pressedQueueButton;
    @Nullable
    private static String pressedVideoId;
    private static float downX, downY;
    private static float downRawX, downRawY;
    /** Position of the video on the screen when touched, to notice that the feed has moved. */
    private static final int[] downLocation = new int[2];
    private static final int[] currentLocation = new int[2];
    private static final int[] queueButtonLocation = new int[2];

    /** Longer than a normal long press, so resting a finger before scrolling does not open it. */
    private static final long LONG_PRESS_TIMEOUT_MS = ViewConfiguration.getLongPressTimeout() * 5L / 4;
    private static boolean dispatchingCancel;

    private static final Runnable longPressRunnable = FeedVideoActionsPatch::onLongPressTimeout;
    /** Shorter than a normal long press, but longer than any tap. */
    private static final long BADGE_LONG_PRESS_TIMEOUT_MS = 300;
    private static final Runnable badgeLongPressRunnable = FeedVideoActionsPatch::onBadgeLongPressTimeout;

    /** Sender of the last menu, which is learned once the menu really opens for a video. */
    private static WeakReference<View> lastSenderRef = new WeakReference<>(null);

    @Nullable
    private static Drawable clockIcon;

    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    /** @return If feed thumbnails show the Watch later button, at the end corner of the thumbnail. */
    public static boolean showsWatchLaterBadge() {
        return WATCH_LATER_BUTTON;
    }

    static final class VideoCard {
        WeakReference<View> menuButtonRef = new WeakReference<>(null);
        final WatchLaterBadge badge = new WatchLaterBadge();
        boolean badgeAdded;
        private final Rect mountedThumbnail = new Rect();
        private int thumbnailHostWidth;
        @Nullable
        private String menuDescription;

        @Nullable
        View getMenuButton() {
            View menuButton = menuButtonRef.get();
            return menuButton != null && menuButton.isAttachedToWindow() ? menuButton : null;
        }

        void bind(ViewGroup host, View menuButton, boolean showBadge) {
            final boolean sameMenu = menuButtonRef.get() == menuButton;
            if (!sameMenu) {
                menuButtonRef = new WeakReference<>(menuButton);
            }
            if (!showBadge) {
                return;
            }

            final int width = host.getWidth();
            CharSequence description = menuButton.getContentDescription();
            if (!sameMenu || width != thumbnailHostWidth || !TextUtils.equals(menuDescription, description)) {
                // Litho can retain the same view when it binds a different video.
                mountedThumbnail.setEmpty();
                thumbnailHostWidth = width;
                menuDescription = description == null ? null : description.toString();
                cancelBadgePress(host);
            }

            FeedViewCountPatch.ThumbnailFrame frame = FeedViewCountPatch.findThumbnailFrame(host);
            if (frame.mountedThumbnail != null) {
                mountedThumbnail.set(frame.mountedThumbnail);
            }
            // Litho may unmount the thumbnail while the same card is only partly visible.
            if (!mountedThumbnail.isEmpty()) {
                placeBadge(host, mountedThumbnail.left, mountedThumbnail.top, mountedThumbnail.right);
                return;
            }

            // With no image mounted, use the native duration inset if available, then the old
            // duration/menu heuristic for cards which do not expose their thumbnail bounds.
            Rect duration = frame.duration;
            final int inset = duration == null ? 0
                    : Math.max(0, width - duration.right - dp(host, BADGE_END_MARGIN_DP));
            final int top = findThumbnailTop((ComponentHost) host, menuButton, duration, width - 2 * inset);
            if (top >= 0) {
                placeBadge(host, inset, top, width - inset);
            } else {
                removeBadge(host);
            }
        }

        private void placeBadge(ViewGroup host, int thumbnailLeft, int thumbnailTop, int thumbnailRight) {
            final int size = dp(host, BADGE_SIZE_DP);
            final int top = thumbnailTop + dp(host, BADGE_MARGIN_DP);
            final int margin = dp(host, BADGE_END_MARGIN_DP);
            final int left = host.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL
                    ? thumbnailLeft + margin
                    : thumbnailRight - margin - size;
            badge.setBounds(left, top, left + size, top + size);
            if (!badgeAdded) {
                badge.hostRef = new WeakReference<>(host);
                host.getOverlay().add(badge);
                badgeAdded = true;
            }
        }

        void removeBadge(ViewGroup host) {
            cancelBadgePress(host);
            if (badgeAdded) {
                badge.releaseGlass();
                host.getOverlay().remove(badge);
                badgeAdded = false;
            }
        }

        private void cancelBadgePress(ViewGroup host) {
            if (gestureMode == GESTURE_BADGE && gestureHostRef.get() == host) {
                badge.setPressed(false);
                gestureMode = GESTURE_CONSUMED;
                handler.removeCallbacks(badgeLongPressRunnable);
            }
        }

        boolean isBadgeHit(ViewGroup host, float x, float y) {
            if (!badgeAdded || FeedVideoCardsPatch.isPlaylistCard(host)) return false;

            if (FeedVideoCardsPatch.isCardPlayingInline(host)) {
                if (!badge.drawnInline) return false;
                x -= badge.inlineOffset(host);
            }
            Rect bounds = badge.getBounds();
            final int slop = dp(host, BADGE_TOUCH_SLOP_DP);
            return x >= bounds.left - slop && x <= bounds.right + slop
                    && y >= bounds.top - slop && y <= bounds.bottom + slop;
        }
    }

    /**
     * Round dark button with the clock icon of the app, like on the desktop site.
     */
    static final class WatchLaterBadge extends Drawable {
        private final Paint backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final InlinePlayerControls inlineControls = new InlinePlayerControls();
        @Nullable
        private final GlassThumbnailBadgesPatch.Glass glass = GlassThumbnailBadgesPatch.ENABLED
                ? new GlassThumbnailBadgesPatch.Glass() : null;
        private boolean pressed;
        @Nullable
        String videoId;
        private boolean drawnInline;
        WeakReference<ViewGroup> hostRef = new WeakReference<>(null);

        WatchLaterBadge() {
            backgroundPaint.setColor(BADGE_COLOR);
        }

        void setPressed(boolean pressed) {
            if (this.pressed != pressed) {
                this.pressed = pressed;
                invalidateSelf();
            }
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            if (GlassThumbnailBadgesPatch.isDrawingCopy()) return;

            drawnInline = false;
            ViewGroup host = hostRef.get();
            if (host == null || FeedVideoCardsPatch.isPlaylistCard(host)) {
                releaseGlass();
                return;
            }

            final boolean inline = FeedVideoCardsPatch.isCardPlayingInline(host);
            if (!inline) inlineControls.stopWatching();
            if (inline && glass == null) return;

            Rect bounds = getBounds();
            final int offset = inline ? inlineOffset(host) : 0;
            final int saveCount = canvas.save();
            canvas.translate(offset, 0);
            if (glass == null || !glass.drawButton(canvas, host, host, bounds, pressed, offset, inline)) {
                if (inline) {
                    canvas.restoreToCount(saveCount);
                    return;
                }
                backgroundPaint.setAlpha(pressed ? BADGE_PRESSED_ALPHA : BADGE_ALPHA);
                canvas.drawCircle(bounds.exactCenterX(), bounds.exactCenterY(),
                        bounds.width() / 2f, backgroundPaint);
            }
            drawnInline = inline;

            Drawable icon = getBadgeIcon(isSaved(videoId));
            if (icon != null) {
                final int iconSize = bounds.width() * BADGE_ICON_DP / BADGE_SIZE_DP;
                final int left = bounds.centerX() - iconSize / 2;
                final int top = bounds.centerY() - iconSize / 2;
                icon.setBounds(left, top, left + iconSize, top + iconSize);
                icon.draw(canvas);
            }
            canvas.restoreToCount(saveCount);
        }

        void releaseGlass() {
            drawnInline = false;
            inlineControls.stopWatching();
            if (glass != null) glass.releaseWindowBlur();
        }

        /**
         * @return How far the button moves while the card plays inline: away from the mute and captions
         *         buttons of the inline player, but only where the player shows them. The Subscriptions feed
         *         does not, so the button stays in the corner there.
         */
        int inlineOffset(View host) {
            inlineControls.watch(host);
            if (!inlineControls.areShown(host)) return 0;

            final int offset = dp(host, INLINE_CONTROL_SPACE_DP);
            return host.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? offset : -offset;
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    @Nullable
    private static Drawable getBadgeIcon(boolean saved) {
        Drawable icon = saved ? checkIcon : clockIcon;
        if (icon != null) return icon;
        String name = saved
                ? (USE_EXPERIMENTAL_ICONS ? "yt_outline_experimental_check_vd_theme_24" : "yt_outline_check_black_24")
                : (USE_EXPERIMENTAL_ICONS ? "yt_outline_experimental_clock_vd_theme_24" : "yt_outline_clock_black_24");
        icon = ResourceUtils.getDrawable(name);
        if (icon != null) {
            icon = icon.mutate();
            icon.setColorFilter(new PorterDuffColorFilter(BADGE_ICON_COLOR, PorterDuff.Mode.SRC_IN));
            if (saved) checkIcon = icon;
            else clockIcon = icon;
        }
        return icon;
    }

    private static boolean isSaved(@Nullable String id) {
        return id != null && savedAccount == AuthUtils.getAccountEpoch() && savedVideos.containsKey(id);
    }

    private static void redrawBadges() {
        for (VideoCard card : cards.values()) card.badge.invalidateSelf();
    }

    private static void refreshSavedVideos() {
        var account = AuthUtils.getAccountSnapshot();
        if (savedAccount != account.getEpoch()) {
            savedAccount = account.getEpoch();
            savedVideos.clear();
            savedGeneration++;
            nextSavedFetch = 0;
            fetchingSaved = false;
            redrawBadges();
        }
        if (!account.isSignedIn() || account.isIncognito() || fetchingSaved
                || android.os.SystemClock.elapsedRealtime() < nextSavedFetch) return;
        int generation = savedGeneration;
        fetchingSaved = true;
        Utils.runOnBackgroundThread(() -> {
            var ids = PlaylistSearchRequest.fetchIds(SaveToWatchLaterPatch.WATCH_LATER_PLAYLIST_ID,
                    account.getRequestHeader(), () -> account.getEpoch() != AuthUtils.getAccountEpoch());
            handler.post(() -> {
                if (savedAccount != account.getEpoch()) return;
                fetchingSaved = false;
                if (generation != savedGeneration) {
                    refreshSavedVideos();
                    return;
                }
                nextSavedFetch = android.os.SystemClock.elapsedRealtime() + (ids == null ? 60_000L : 1_800_000L);
                if (ids == null) return;
                savedVideos.clear();
                savedVideos.putAll(ids);
                redrawBadges();
            });
        });
    }

    static void updateSaved(Object account, String id, boolean saved) {
        if (!WATCH_LATER_BUTTON || account != savedAccount || account != AuthUtils.getAccountEpoch()) return;
        if (saved) savedVideos.putIfAbsent(id, "");
        else savedVideos.remove(id);
        savedGeneration++;
        redrawBadges();
    }

    static void onSavedPlaylistEdited(List<? extends com.google.protobuf.MessageLite> actions) {
        if (!WATCH_LATER_BUTTON) return;
        Object account = AuthUtils.getAccountEpoch();
        handler.post(() -> {
            if (savedAccount != account || account != AuthUtils.getAccountEpoch()) return;
            try {
                for (var message : actions) {
                    var action = PlaylistEditAction.parseFrom(message.toByteArray());
                    switch (action.getAction()) {
                        case ACTION_ADD_VIDEO -> savedVideos.putIfAbsent(action.getAddedVideoId(), "");
                        case ACTION_REMOVE_VIDEO_BY_VIDEO_ID -> savedVideos.remove(action.getRemovedVideoId());
                        case ACTION_REMOVE_VIDEO -> {
                            if (action.getSetVideoId().isEmpty()
                                    || !savedVideos.values().remove(action.getSetVideoId())) {
                                nextSavedFetch = 0;
                            }
                        }
                        default -> { continue; }
                    }
                    savedGeneration++;
                }
            } catch (com.google.protobuf.InvalidProtocolBufferException ex) {
                nextSavedFetch = 0;
            }
            redrawBadges();
            if (nextSavedFetch == 0) refreshSavedVideos();
        });
    }

    private static int dp(View view, int dp) {
        return Math.round(dp * view.getResources().getDisplayMetrics().density);
    }

    private static boolean isRootHost(ViewGroup host) {
        return !(host.getParent() instanceof ComponentHost);
    }

    @Nullable
    private static ComponentHost findRootHost(View view) {
        ComponentHost root = null;
        ViewParent parent = view instanceof ComponentHost ? (ViewParent) view : view.getParent();
        while (parent instanceof ComponentHost host) {
            root = host;
            parent = host.getParent();
        }
        return root;
    }

    private static boolean isVideoShaped(ComponentHost host) {
        final int width = host.getWidth();
        final int screenWidth = host.getResources().getDisplayMetrics().widthPixels;
        return width >= dp(host, MIN_WIDTH_DP)
                && width >= screenWidth * MIN_WIDTH_OF_SCREEN
                && host.getHeight() >= width * THUMBNAIL_RATIO + dp(host, MIN_DETAILS_HEIGHT_DP);
    }

    /**
     * @return If the view is where the menu button of a video is:
     *         small, below the thumbnail and at the end of the details.
     */
    private static boolean isMenuButtonShaped(ComponentHost root, View view, Rect rect) {
        rect.set(0, 0, view.getWidth(), view.getHeight());
        root.offsetDescendantRectToMyCoords(view, rect);

        final int min = dp(root, MENU_BUTTON_MIN_DP);
        final int max = dp(root, MENU_BUTTON_MAX_DP);
        final int width = root.getWidth();
        final int centerFromStart = root.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL
                ? width - rect.centerX()
                : rect.centerX();
        return rect.width() >= min && rect.width() <= max
                && rect.height() >= min && rect.height() <= max
                && centerFromStart >= width * MENU_BUTTON_MIN_CENTER_X
                && rect.top >= width * THUMBNAIL_RATIO - dp(root, THUMBNAIL_OVERLAP_DP);
    }

    /**
     * @return If the view is where the menu button of the video card is, see {@link #isMenuButtonShaped}.
     *         The other buttons of a card, such as the comment button of a post with an image, are not.
     */
    public static boolean isMenuButton(ComponentHost root, View view) {
        return isMenuButtonShaped(root, view, new Rect());
    }

    /**
     * Posts are shaped like videos when they have an image, and their buttons below the image
     * are not the menu. Only videos show a duration (or a live badge) on the thumbnail.
     */
    private static boolean hasVideoBadge(ComponentHost root) {
        final int thumbnailBottom = Math.round(root.getWidth() * THUMBNAIL_RATIO) + dp(root, THUMBNAIL_OVERLAP_DP);
        return hasVideoBadge(root, root, thumbnailBottom, new Rect());
    }

    private static boolean hasVideoBadge(ComponentHost root, View view, int thumbnailBottom, Rect rect) {
        List<CharSequence> texts = getTexts(view);
        if (texts != null && !texts.isEmpty()) {
            setRectInRoot(root, view, rect);
            final boolean inThumbnail = rect.bottom <= thumbnailBottom;

            for (CharSequence text : texts) {
                if (text == null) {
                    continue;
                }
                String item = text.toString().trim();
                if (DURATION_PATTERN.matcher(item).matches()
                        || (inThumbnail && FeedVideoCardsPatch.isVideoBadgeText(item))) {
                    return true;
                }
            }
        }

        if (view instanceof ViewGroup group) {
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                View child = group.getChildAt(i);
                if (child.getVisibility() == View.VISIBLE
                        && hasVideoBadge(root, child, thumbnailBottom, rect)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * @return The texts drawn by the view itself, or null if it draws none.
     */
    @Nullable
    private static List<CharSequence> getTexts(View view) {
        if (view instanceof ComponentHost host) {
            TextContent textContent = host.getTextContent();
            return textContent == null ? null : textContent.getTextItems();
        }
        if (view instanceof TextView textView) {
            return List.of(textView.getText());
        }
        return null;
    }

    private static void setRectInRoot(ComponentHost root, View view, Rect rect) {
        rect.set(0, 0, view.getWidth(), view.getHeight());
        if (view != root) {
            root.offsetDescendantRectToMyCoords(view, rect);
        }
    }

    /**
     * @return The bottom of the lowest duration badge in the host, or -1 if none is shown.
     */
    private static int findDurationBottom(ComponentHost root, View view, Rect rect) {
        int bottom = -1;
        List<CharSequence> texts = getTexts(view);
        if (texts != null) {
            for (CharSequence text : texts) {
                if (text != null && DURATION_PATTERN.matcher(text.toString().trim()).matches()) {
                    setRectInRoot(root, view, rect);
                    bottom = rect.bottom;
                    break;
                }
            }
        }

        if (view instanceof ViewGroup group) {
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                View child = group.getChildAt(i);
                if (child.getVisibility() == View.VISIBLE) {
                    bottom = Math.max(bottom, findDurationBottom(root, child, rect));
                }
            }
        }
        return bottom;
    }

    /**
     * @return If the host shows a text above the position, such as the header
     *         and the text of a post above its video.
     */
    private static boolean hasTextAbove(ComponentHost root, View view, int y, Rect rect) {
        List<CharSequence> texts = getTexts(view);
        if (texts != null) {
            for (CharSequence text : texts) {
                if (text != null && LETTERS_PATTERN.matcher(text).find()) {
                    setRectInRoot(root, view, rect);
                    if (rect.bottom <= y) {
                        return true;
                    }
                    break;
                }
            }
        }

        if (view instanceof ViewGroup group) {
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                View child = group.getChildAt(i);
                if (child.getVisibility() == View.VISIBLE && hasTextAbove(root, child, y, rect)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * The thumbnail of a video card is at the top, but the video of a post is below the
     * header and the text of the post. The duration badge is at the bottom of the thumbnail.
     * Thumbnails can be square, such as of music, so a thumbnail is at the top of the card
     * unless a text is shown above it.
     *
     * @return The top of the thumbnail in the host, or -1 if it is not known.
     */
    private static int findThumbnailTop(ComponentHost host, View menuButton, @Nullable Rect duration, int width) {
        final int thumbnailHeight = Math.round(width * THUMBNAIL_RATIO);
        Rect rect = new Rect();
        final int durationBottom = duration != null ? duration.bottom : findDurationBottom(host, host, rect);
        if (durationBottom >= 0) {
            final int top = durationBottom + dp(host, DURATION_BOTTOM_MARGIN_DP) - thumbnailHeight;
            return top > 0 && hasTextAbove(host, host, top, rect) ? top : 0;
        }

        // Live videos have no duration. The thumbnail is above the menu button,
        // and at most as tall as it is wide.
        setRectInRoot(host, menuButton, rect);
        final int highestTop = rect.top - width - dp(host, MAX_MENU_BUTTON_BELOW_THUMBNAIL_DP);
        return highestTop > 0 && hasTextAbove(host, host, highestTop, rect) ? -1 : 0;
    }

    /**
     * @return The language of the app, which the description of the menu button is in.
     */
    private static String getLanguage(View view) {
        LocaleList locales = view.getResources().getConfiguration().getLocales();
        return (locales.isEmpty() ? Locale.getDefault() : locales.get(0)).toLanguageTag();
    }

    /**
     * The pattern is learned in the language of the app, so a pattern of another language,
     * such as after the language of the app is changed, is not used until it is learned again.
     *
     * @return The learned pattern of the menu button description, or an empty string if it is
     *         not learned in the language of the app.
     */
    private static String getLearnedPattern(View view) {
        String learned = Settings.FEED_MENU_BUTTON_DESCRIPTION.get();
        final int separator = learned.indexOf(LANGUAGE_SEPARATOR);
        if (separator < 0 || !learned.substring(0, separator).equals(getLanguage(view))) {
            return "";
        }
        return learned.substring(separator + 1);
    }

    /**
     * The description of the menu button contains the title of its video, such as
     * "Action menu: [title]", so it differs on every video. The texts of the video are
     * removed from it, and what remains is the same on every video.
     */
    private static String getDescriptionPattern(CharSequence description, List<String> videoTexts) {
        String pattern = description.toString();
        for (String text : videoTexts) {
            if (pattern.contains(text)) {
                pattern = pattern.replace(text, " ");
            }
        }
        return NOT_LETTERS_PATTERN.matcher(pattern).replaceAll(" ").trim();
    }

    /**
     * If a text of the video is not drawn by Litho, it is still in the description.
     * The fixed part of the description is then at its start or at its end.
     */
    private static boolean isSamePattern(String pattern, String learned) {
        if (pattern.isEmpty() || learned.isEmpty()) {
            return false;
        }
        if (pattern.equals(learned)) {
            return true;
        }
        final int length = Math.min(pattern.length(), learned.length());
        if (length < MIN_SHARED_LENGTH) {
            return false;
        }
        int prefix = 0;
        while (prefix < length && pattern.charAt(prefix) == learned.charAt(prefix)) {
            prefix++;
        }
        int suffix = 0;
        while (suffix < length && pattern.charAt(pattern.length() - 1 - suffix)
                == learned.charAt(learned.length() - 1 - suffix)) {
            suffix++;
        }
        return prefix >= MIN_SHARED_LENGTH || suffix >= MIN_SHARED_LENGTH;
    }

    /**
     * @return The texts drawn on the video, longest first so a title is removed before its words.
     */
    private static List<String> collectVideoTexts(ComponentHost root) {
        List<String> texts = new ArrayList<>();
        collectVideoTexts(root, texts);
        texts.sort((a, b) -> b.length() - a.length());
        return texts;
    }

    private static void collectVideoTexts(ComponentHost host, List<String> texts) {
        TextContent textContent = host.getTextContent();
        if (textContent != null) {
            for (CharSequence text : textContent.getTextItems()) {
                if (text != null) {
                    String item = text.toString().trim();
                    if (item.length() >= MIN_VIDEO_TEXT_LENGTH && !texts.contains(item)) {
                        texts.add(item);
                    }
                }
            }
        }
        for (int i = 0, count = host.getChildCount(); i < count; i++) {
            if (host.getChildAt(i) instanceof ComponentHost child) {
                collectVideoTexts(child, texts);
            }
        }
    }

    /**
     * Once the pattern of the menu button description is learned, only a button with that
     * pattern is used, so other buttons of the right shape, such as the comment button
     * of posts, never are.
     */
    @Nullable
    private static View findMenuButton(ComponentHost root, String learned) {
        List<String> videoTexts = learned.isEmpty() ? List.of() : collectVideoTexts(root);
        View[] bestMatch = new View[1];
        if (findMenuButton(root, root, learned, videoTexts, new Rect(), bestMatch)) {
            return bestMatch[0];
        }
        return learned.isEmpty() ? bestMatch[0] : null;
    }

    /**
     * @return If a button with the learned pattern was found,
     *         otherwise the topmost button of the right shape is kept.
     */
    private static boolean findMenuButton(ComponentHost root, ViewGroup group, String learned,
                                          List<String> videoTexts, Rect rect, View[] bestMatch) {
        for (int i = 0, count = group.getChildCount(); i < count; i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) {
                continue;
            }
            if (child.isClickable() && isMenuButtonShaped(root, child, rect)) {
                if (!learned.isEmpty()) {
                    CharSequence description = child.getContentDescription();
                    if (!TextUtils.isEmpty(description)
                            && isSamePattern(getDescriptionPattern(description, videoTexts), learned)) {
                        bestMatch[0] = child;
                        return true;
                    }
                } else if (bestMatch[0] == null) {
                    bestMatch[0] = child;
                }
            }
            if (child instanceof ViewGroup childGroup
                    && findMenuButton(root, childGroup, learned, videoTexts, rect, bestMatch)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return The mounted menu button of a Litho card that shows a single video, or null if none.
     */
    @Nullable
    private static View findVideoMenuButton(ComponentHost host) {
        // Multi-image posts can have the same shape as a video and a similar menu button.
        if (!isVideoShaped(host) || FeedVideoCardsPatch.hasHorizontalList(host)) {
            return null;
        }
        String learned = getLearnedPattern(host);
        View menuButton = findMenuButton(host, learned);
        // Until the menu button is learned, buttons are found only by their shape,
        // which posts with an image also have, so only videos with a badge are used.
        return menuButton != null && learned.isEmpty() && !hasVideoBadge(host) ? null : menuButton;
    }

    /**
     * @return If the bottom of a Litho card that is shaped like a video is below the screen edge
     *         or covered, where the row with the menu button is. Litho mounts only what is visible.
     */
    private static boolean isBottomHidden(ViewGroup host) {
        return host instanceof ComponentHost litho && !(host instanceof NativeFeedCard.Owner)
                && isVideoShaped(litho) && !FeedVideoCardsPatch.hasHorizontalList(host)
                && host.getLocalVisibleRect(visibleRect) && visibleRect.bottom < host.getHeight();
    }

    /**
     * Mounts the menu button of a video whose details are below the screen edge, so its menu can open.
     * Litho mounts the whole view while it has transient state, which animations need.
     * The card stays whole until the next touch of a feed card, see {@link #releaseWholeCard},
     * as the menu is positioned at its button.
     *
     * @return The menu button, or null if the card is not a video.
     */
    @Nullable
    private static View mountMenuButton(ViewGroup host) {
        if (!isBottomHidden(host)) {
            return null;
        }
        host.setHasTransientState(true);
        View menuButton = findVideoMenuButton((ComponentHost) host);
        if (menuButton == null) {
            host.setHasTransientState(false);
            Logger.printDebug(() -> "No menu to open: the whole card " + host.getWidth() + "x" + host.getHeight()
                    + " has no menu button, video badge " + hasVideoBadge((ComponentHost) host));
            return null;
        }
        wholeCardRef = new WeakReference<>(host);
        return menuButton;
    }

    /**
     * Lets Litho again mount only the visible part of the card mounted by {@link #mountMenuButton}.
     */
    private static void releaseWholeCard() {
        ViewGroup host = wholeCardRef.get();
        if (host != null) {
            wholeCardRef = new WeakReference<>(null);
            host.setHasTransientState(false);
        }
    }

    @Nullable
    private static VideoCard updateCard(ViewGroup host) {
        VideoCard card = cards.get(host);
        View menuButton = null;
        if (host instanceof NativeFeedCard.Owner) {
            NativeFeedCard nativeCard = NativeFeedCard.get(host);
            if (nativeCard != null && (WATCH_LATER_BUTTON || nativeCard.hasMenu())) menuButton = host;
        } else {
            menuButton = findVideoMenuButton((ComponentHost) host);
        }

        if (menuButton == null) {
            if (card != null) {
                card.removeBadge(host);
                cards.remove(host);
            }
            return null;
        }

        if (card == null) {
            card = new VideoCard();
            cards.put(host, card);
        }
        card.bind(host, menuButton, WATCH_LATER_BUTTON);
        if (WATCH_LATER_BUTTON) {
            String id = findCardVideoId(host);
            if (!TextUtils.equals(id, card.badge.videoId)) {
                card.badge.videoId = id;
                card.badge.invalidateSelf();
            }
            refreshSavedVideos();
        }
        return card;
    }

    private static void updateRoots() {
        rootsUpdateScheduled = false;
        try {
            ComponentHost[] roots = rootsToUpdate.keySet().toArray(new ComponentHost[0]);
            rootsToUpdate.clear();
            for (ComponentHost root : roots) {
                if (root != null && root.isAttachedToWindow() && isRootHost(root)) {
                    if (QUEUE_BUTTON) {
                        updateQueueButton(root);
                    }
                    if (FEED_ACTIONS_ENABLED) {
                        updateCard(root);
                    }
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "updateRoots failure", ex);
        }
    }

    private static void updateQueueButton(ViewGroup root) {
        ThumbnailQueueButton button = ThumbnailQueueButton.bind(root, queueButtons.get(root));
        if (button == null) {
            queueButtons.remove(root);
        } else {
            queueButtons.put(root, button);
        }
    }

    /** Re-record the actual thumbnail host, which can retain its overlay when only the card redraws. */
    public static void invalidateInlineQueueButton(ViewGroup card) {
        ThumbnailQueueButton button = queueButtons.get(card);
        if (button != null) button.invalidateForInlinePlayback(card);
    }

    public static void invalidateQueueButtons() {
        if (QUEUE_BUTTON) {
            Utils.runOnMainThreadNowOrLater(() -> {
                for (ThumbnailQueueButton button : queueButtons.values()) {
                    button.invalidateSelf();
                }
            });
        }
    }

    /** Injection point, after the native Litho host and its delegate populate the node. */
    public static void addQueueAccessibilityAction(ComponentHost host, AccessibilityNodeInfo info) {
        if (QUEUE_BUTTON) {
            ThumbnailQueueButton button = queueButtons.get(findRootHost(host));
            if (button != null) {
                button.addAccessibilityAction(host, info, StringRef.str("revanced_queue_manager_add_to_queue"));
            }
        }
    }

    /** Injection point. Normal actions, including the virtual-node provider's actions, follow the stock path. */
    public static boolean performQueueAccessibilityAction(ComponentHost host, int action) {
        if (!QUEUE_BUTTON || !ThumbnailQueueButton.isQueueActionId(action)) {
            return false;
        }
        ThumbnailQueueButton button = queueButtons.get(findRootHost(host));
        return button != null && button.performAccessibilityAction(host, action);
    }

    /**
     * Rechecks actions after the shared tracker checks a card, including while the feed scrolls.
     * Litho mounts only the visible part of a card. Its menu or duration may be missing at layout
     * and mount later without another layout, so a known video without actions needs a scroll check.
     */
    public static void onCardLaidOut(ViewGroup host, @Nullable String videoId) {
        if (!FEED_ACTIONS_ENABLED && !QUEUE_BUTTON) {
            return;
        }
        try {
            if (QUEUE_BUTTON) {
                updateQueueButton(host);
            }
            if (FEED_ACTIONS_ENABLED) {
                VideoCard card = updateCard(host);
                if (videoId != null && (card == null || (WATCH_LATER_BUTTON && card.mountedThumbnail.isEmpty()))) {
                    FeedVideoCardsPatch.scheduleScrollCheck(host);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onCardLaidOut failure", ex);
        }
    }

    /**
     * Injection point.
     * Called after a host has laid out its children.
     */
    public static void onComponentHostLayout(ComponentHost host) {
        if (!ENABLED) {
            return;
        }
        try {
            ComponentHost root = findRootHost(host);
            if (root == null) {
                return;
            }
            rootsToUpdate.put(root, Boolean.TRUE);
            if (!rootsUpdateScheduled) {
                rootsUpdateScheduled = true;
                handler.post(updateRootsRunnable);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onComponentHostLayout failure", ex);
        }
    }

    /**
     * Injection point.
     *
     * @return If the touch was handled and must not be given to the children.
     */
    public static boolean onComponentHostTouch(ViewGroup host, MotionEvent event) {
        if (!ENABLED || dispatchingCancel || !isRootHost(host)) {
            return false;
        }
        try {
            final int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                return onTouchDown(host, event);
            }
            if (gestureHostRef.get() != host || gestureMode == GESTURE_NONE) {
                return false;
            }

            final boolean gestureEnded = action == MotionEvent.ACTION_UP
                    || action == MotionEvent.ACTION_CANCEL;

            // A second finger is a zoom or a scroll, never a long press.
            if (action == MotionEvent.ACTION_POINTER_DOWN && gestureMode == GESTURE_LONG_PRESS_PENDING) {
                resetGesture();
                return false;
            }
            switch (gestureMode) {
                case GESTURE_QUEUE_BUTTON -> {
                    onQueueButtonTouch(host, event, action, gestureEnded);
                    return true;
                }
                case GESTURE_BADGE -> {
                    VideoCard card = cards.get(host);
                    if (action == MotionEvent.ACTION_MOVE && card != null
                            && !card.isBadgeHit(host, event.getX(), event.getY())) {
                        // Leaving the button cancels the tap and the long press.
                        card.badge.setPressed(false);
                        gestureMode = GESTURE_CONSUMED;
                        handler.removeCallbacks(badgeLongPressRunnable);
                        return true;
                    }
                    if (gestureEnded) {
                        if (card != null) {
                            card.badge.setPressed(false);
                            if (action == MotionEvent.ACTION_UP
                                    && card.isBadgeHit(host, event.getX(), event.getY())) {
                                vibrate(host, false);
                                runVideoCommand(host, false);
                            }
                        }
                        resetGesture();
                    }
                    return true;
                }
                case GESTURE_LONG_PRESS_PENDING -> {
                    if (gestureEnded) {
                        resetGesture();
                    } else if (action == MotionEvent.ACTION_MOVE && hasMoved(host, event)) {
                        Logger.printDebug(() -> "Long press cancelled: the finger or the card moved");
                        resetGesture();
                    }
                    return false;
                }
                case GESTURE_CONSUMED -> {
                    if (gestureEnded) {
                        resetGesture();
                    }
                    return true;
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onComponentHostTouch failure", ex);
            resetGesture();
        }
        return false;
    }

    private static boolean onTouchDown(ViewGroup host, MotionEvent event) {
        resetGesture();
        releaseWholeCard();

        if (QUEUE_BUTTON) {
            ThumbnailQueueButton button = queueButtons.get(host);
            if (button != null && button.hit(host, event.getX(), event.getY(), currentLocation, queueButtonLocation)) {
                recordTouchDown(host, event);
                gestureMode = GESTURE_QUEUE_BUTTON;
                pressedQueueButton = button;
                button.setPressed(true);
                return true;
            }
        }
        if (!FEED_ACTIONS_ENABLED) {
            return false;
        }

        VideoCard card = cards.get(host);
        if (card == null || card.getMenuButton() == null) {
            // The host may show another video since its last layout.
            card = updateCard(host);
            if (card == null) {
                // Litho does not mount a menu button that is below the screen edge.
                // Mounting it is left to the long press, so a tap or a scroll costs nothing.
                if (LONG_PRESS_MENU && isBottomHidden(host)) {
                    recordTouchDown(host, event);
                    gestureMode = GESTURE_LONG_PRESS_PENDING;
                    handler.postDelayed(longPressRunnable, LONG_PRESS_TIMEOUT_MS);
                } else {
                    logNoVideoActions(host);
                }
                return false;
            }
        }

        recordTouchDown(host, event);

        if (WATCH_LATER_BUTTON && card.isBadgeHit(host, downX, downY)) {
            gestureMode = GESTURE_BADGE;
            pressedVideoId = findCardVideoId(host);
            card.badge.setPressed(true);
            // Tapping and holding the button opens the Save to playlist panel.
            handler.postDelayed(badgeLongPressRunnable, BADGE_LONG_PRESS_TIMEOUT_MS);
            return true;
        }

        if (LONG_PRESS_MENU) {
            gestureMode = GESTURE_LONG_PRESS_PENDING;
            handler.postDelayed(longPressRunnable, LONG_PRESS_TIMEOUT_MS);
        }
        return false;
    }

    /**
     * A card of a video that has no actions is the first thing to know for a report, so the debug log says why.
     */
    private static void logNoVideoActions(ViewGroup host) {
        if (!BaseSettings.DEBUG.get()) return;
        if (host instanceof NativeFeedCard.Owner) {
            NativeFeedCard.log(host, "No video actions");
        } else if (isVideoShaped((ComponentHost) host) && !FeedVideoCardsPatch.hasHorizontalList(host)) {
            String learned = getLearnedPattern(host);
            // Litho draws the menu button only while the row below the thumbnail is on screen.
            Logger.printDebug(() -> "No video actions: no menu button is drawn in the card "
                    + host.getWidth() + "x" + host.getHeight() + ", learned description '" + learned
                    + "', video badge " + hasVideoBadge((ComponentHost) host));
        }
    }

    private static void recordTouchDown(ViewGroup host, MotionEvent event) {
        gestureHostRef = new WeakReference<>(host);
        downX = event.getX();
        downY = event.getY();
        downRawX = event.getRawX();
        downRawY = event.getRawY();
        host.getLocationOnScreen(downLocation);
    }

    private static void onQueueButtonTouch(ViewGroup host, MotionEvent event, int action, boolean ended) {
        ThumbnailQueueButton button = pressedQueueButton;
        boolean stillOnButton = button != null && button == queueButtons.get(host)
                && button.hit(host, event.getX(), event.getY(), currentLocation, queueButtonLocation)
                && !hasMoved(host, event);
        if (ended) {
            resetGesture();
            if (action == MotionEvent.ACTION_UP && stillOnButton) {
                vibrate(host, false);
                button.click();
            }
        } else if (action == MotionEvent.ACTION_POINTER_DOWN || !stillOnButton) {
            // The enclosing list can intercept the drag. Never hand an up event to the thumbnail underneath.
            releaseQueueButton();
            gestureMode = GESTURE_CONSUMED;
        }
    }

    /**
     * Movement much smaller than a scroll already cancels the long press,
     * both of the finger and of the feed below the finger.
     */
    private static boolean hasMoved(ViewGroup host, MotionEvent event) {
        final float tolerance = ViewConfiguration.get(host.getContext()).getScaledTouchSlop() / 2f;
        return Math.abs(event.getX() - downX) > tolerance
                || Math.abs(event.getY() - downY) > tolerance
                || Math.abs(event.getRawX() - downRawX) > tolerance
                || Math.abs(event.getRawY() - downRawY) > tolerance
                || hasHostMoved(host);
    }

    private static boolean hasHostMoved(ViewGroup host) {
        host.getLocationOnScreen(currentLocation);
        final int tolerance = dp(host, HOST_MOVE_TOLERANCE_DP);
        return Math.abs(currentLocation[0] - downLocation[0]) > tolerance
                || Math.abs(currentLocation[1] - downLocation[1]) > tolerance;
    }

    private static void resetGesture() {
        handler.removeCallbacks(longPressRunnable);
        handler.removeCallbacks(badgeLongPressRunnable);
        releaseQueueButton();
        pressedVideoId = null;
        gestureMode = GESTURE_NONE;
        gestureHostRef = new WeakReference<>(null);
    }

    private static void releaseQueueButton() {
        if (pressedQueueButton != null) {
            pressedQueueButton.setPressed(false);
            pressedQueueButton = null;
        }
    }

    private static void onLongPressTimeout() {
        try {
            ViewGroup host = gestureHostRef.get();
            if (host == null || gestureMode != GESTURE_LONG_PRESS_PENDING) {
                return;
            }
            // The feed can still move without new touch events, such as after a fling.
            if (hasHostMoved(host)) {
                Logger.printDebug(() -> "Long press cancelled: the card moved");
                resetGesture();
                return;
            }
            VideoCard card = cards.get(host);
            View mountedButton = card == null ? null : card.getMenuButton();
            final boolean wholeCard = mountedButton == null;
            View menuButton = wholeCard ? mountMenuButton(host) : mountedButton;
            if (menuButton == null) {
                Logger.printDebug(() -> "Long press cancelled: the card has no menu button");
                resetGesture();
                return;
            }
            NativeFeedCard nativeCard = null;
            if (host instanceof NativeFeedCard.Owner) {
                nativeCard = NativeFeedCard.get(host);
                // The card has the Watch later button, but no menu was found in it.
                // The touch stays with the app, as nothing would open.
                if (nativeCard == null || !nativeCard.hasMenu()) {
                    NativeFeedCard.log(host, "No menu to open");
                    resetGesture();
                    return;
                }
            }

            // The rest of the gesture is not given to the children,
            // so lifting the finger does not open the video.
            gestureMode = GESTURE_CONSUMED;
            cancelChildrenTouch(host);

            host.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            Logger.printDebug(() -> "Opening the menu of the card: " + (host instanceof NativeFeedCard.Owner
                    ? NativeFeedCard.id(host) : menuButton.getContentDescription())
                    + (wholeCard ? " (menu button below the screen edge)" : ""));
            if (nativeCard != null) {
                dispatchingCancel = true;
                try {
                    nativeCard.openMenu(host);
                } finally {
                    dispatchingCancel = false;
                }
            } else {
                menuButton.performClick();
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onLongPressTimeout failure", ex);
            resetGesture();
        }
    }

    /**
     * Removes the pressed state of the children, and their own pending clicks.
     */
    private static void cancelChildrenTouch(ViewGroup host) {
        final long now = SystemClock.uptimeMillis();
        MotionEvent cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, downX, downY, 0);
        dispatchingCancel = true;
        try {
            host.dispatchTouchEvent(cancel);
        } finally {
            dispatchingCancel = false;
            cancel.recycle();
        }
    }

    private static void onBadgeLongPressTimeout() {
        try {
            ViewGroup host = gestureHostRef.get();
            if (host == null || gestureMode != GESTURE_BADGE) {
                return;
            }
            VideoCard card = cards.get(host);
            // The rest of the gesture is consumed, so lifting the finger does not also save to Watch later.
            gestureMode = GESTURE_CONSUMED;
            if (card == null) {
                return;
            }
            card.badge.setPressed(false);
            if (!card.isBadgeHit(host, downX, downY) || hasHostMoved(host)) {
                return;
            }
            vibrate(host, true);
            runVideoCommand(host, true);
        } catch (Exception ex) {
            Logger.printException(() -> "onBadgeLongPressTimeout failure", ex);
            resetGesture();
        }
    }

    /**
     * The Litho host can have haptic feedback turned off, so the vibrator is used when possible.
     */
    private static void vibrate(View view, boolean longPress) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Vibrator vibrator = view.getContext().getSystemService(Vibrator.class);
                if (vibrator != null && vibrator.hasVibrator()) {
                    vibrator.vibrate(VibrationEffect.createPredefined(longPress
                            ? VibrationEffect.EFFECT_HEAVY_CLICK
                            : VibrationEffect.EFFECT_CLICK));
                    return;
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "Vibrator not available: " + ex);
        }
        view.performHapticFeedback(longPress
                        ? HapticFeedbackConstants.LONG_PRESS
                        : HapticFeedbackConstants.VIRTUAL_KEY,
                HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING);
    }

    @Nullable
    private static String findCardVideoId(ViewGroup host) {
        if (!(host instanceof ComponentHost litho)) return NativeFeedCard.id(host);
        String id = FeedVideoCardsPatch.findVideoIdForAction(litho);
        return id != null && VIDEO_ID_PATTERN.matcher(id).matches() ? id : null;
    }

    private static void runVideoCommand(ViewGroup host, boolean saveToPlaylist) {
        String videoId = findCardVideoId(host);
        if (videoId == null || !videoId.equals(pressedVideoId)) {
            Logger.printDebug(() -> "Video of the card not found");
            Utils.showToastShort(VIDEO_ID_NOT_FOUND.toString());
            return;
        }

        boolean saved = isSaved(videoId);
        Object account = AuthUtils.getAccountEpoch();
        var command = PlaylistQueueRenderer.NavigationEndpoint.newBuilder();
        if (saveToPlaylist) {
            command.setAddToPlaylistEndpoint(PlaylistQueueRenderer.AddToPlaylistEndpoint.newBuilder()
                    .setVideoId(videoId));
        } else {
            var edit = PlaylistQueueRenderer.PlaylistEditAction.newBuilder();
            if (saved) {
                edit.setAction(PlaylistEditActionType.ACTION_REMOVE_VIDEO_BY_VIDEO_ID_VALUE).setRemovedVideoId(videoId);
            } else {
                edit.setAction(PlaylistEditActionType.ACTION_ADD_VIDEO_VALUE).setAddedVideoId(videoId);
            }
            command.setPlaylistEditEndpoint(PlaylistQueueRenderer.PlaylistEditEndpoint.newBuilder()
                    .setPlaylistId(SaveToWatchLaterPatch.WATCH_LATER_PLAYLIST_ID).addActions(edit));
        }
        if (!CommandRouterPatch.executeCommand(command.build().toByteArray(), new HashMap<>())) {
            Logger.printDebug(() -> "No command router of a shown activity");
        } else if (!saveToPlaylist) {
            updateSaved(account, videoId, !saved);
        }
    }

    /**
     * Called by {@link FlyoutUtils} when a feed button is clicked, after the ids are found.
     * Not every such button opens a menu, such as the comment button of posts.
     */
    public static void onFlyoutSender(@Nullable View sender) {
        MarkAsWatchedFlyoutButton.onFeedClick(sender);
        if (FEED_ACTIONS_ENABLED && sender != null) {
            lastSenderRef = new WeakReference<>(sender);
        }
    }

    /**
     * Called by {@link FlyoutUtils} when a feed menu is created.
     * Saves the localized description of the menu button, so the menu button of other videos
     * is found by it. Only a sender that opened a menu with a video id is the menu button.
     */
    public static void onFlyoutCreated() {
        if (!FEED_ACTIONS_ENABLED) {
            return;
        }
        try {
            View sender = lastSenderRef.get();
            lastSenderRef = new WeakReference<>(null);
            if (sender == null || DownloadActionsPatch.getFlyoutVideoId().isEmpty()) {
                return;
            }

            CharSequence description = sender.getContentDescription();
            if (TextUtils.isEmpty(description)) {
                return;
            }
            ComponentHost root = findRootHost(sender);
            if (root == null || !isVideoShaped(root) || !isMenuButtonShaped(root, sender, new Rect())) {
                return;
            }

            String pattern = getDescriptionPattern(description, collectVideoTexts(root));
            if (pattern.isEmpty()) {
                return;
            }
            String learned = getLanguage(root) + LANGUAGE_SEPARATOR + pattern;
            if (!learned.equals(Settings.FEED_MENU_BUTTON_DESCRIPTION.get())) {
                Logger.printDebug(() -> "Learned feed menu button pattern: " + learned
                        + " (description: " + description + ")");
                Settings.FEED_MENU_BUTTON_DESCRIPTION.save(learned);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onFlyoutCreated failure", ex);
        }
    }
}
