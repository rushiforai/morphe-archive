// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramSupersetHooks.java
// Java / Android API 26+ / Wave M Superset Runtime Hooks for Instagram X0R (GPL-3.0, adapted from SysAdminDoc/HushGram)
// Zero-stub, 100% fail-open, thread-safe, API-26 pure.

package app.zaxor.extension.instagram;

import android.content.Context;
import android.text.format.DateUtils;
import android.view.View;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused")
public final class InstagramSupersetHooks {

    // NDX contacts & location setup Bloks app IDs
    private static final String CONTACTS_SETUP_APP_ID = "com.bloks.www.bloks.ig.ndx.ci.entry.screen";
    private static final String LOCATION_SETUP_APP_ID = "com.bloks.www.bloks.ig.ndx.ls.entry.screen";

    // Smooth story opening spring targets (critically damped, gentler zoom)
    private static final float SMOOTH_STIFFNESS_MAX = 250f;
    private static final float SMOOTH_DAMPING_MIN = 1.0f;

    // Story exact time formatting
    private static final int STORY_DATE_TIME_FORMAT =
            DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME | DateUtils.FORMAT_ABBREV_MONTH;
    private static final long LAST_VALID_SECOND = Long.MAX_VALUE / 1000L;

    // Keep Home top bar sentinel empty list
    private static final List<Object> KEPT_HOME_TOP_BAR_LIST = Collections.unmodifiableList(new ArrayList<>());

    // Main tab ViewPager2 weak reference for Stop Tab Swiping
    private static volatile WeakReference<View> mainTabPagerRef = new WeakReference<>(null);

    private InstagramSupersetHooks() {}

    // ==================== 1. Hide Instants ====================

    public static boolean hideInstants() {
        return InstagramSettings.isActive(InstagramPatchFeature.HIDE_INSTANTS);
    }

    // ==================== 2. Primary and General Tabs ====================

    public static boolean enableInboxTabs(int stock) {
        if (InstagramSettings.isActive(InstagramPatchFeature.INBOX_TABS)) return true;
        return stock != 0;
    }

    // ==================== 3. Split the Notes Row ====================

    public static boolean splitNotesRow(int stock) {
        if (InstagramSettings.isActive(InstagramPatchFeature.SPLIT_NOTES_ROW)) return true;
        return stock != 0;
    }

    public static boolean splitNotesStoriesOff(int stock) {
        if (InstagramSettings.isActive(InstagramPatchFeature.SPLIT_NOTES_ROW)) return false;
        return stock != 0;
    }

    // ==================== 4. Hide Community Standards Reminder ====================

    public static int filterKindnessMayShow(int wanted) {
        if (wanted != 0 && InstagramSettings.isActive(InstagramPatchFeature.HIDE_KINDNESS_REMINDER)) {
            return 0;
        }
        return wanted;
    }

    public static int filterKindnessTimesShown(int times) {
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_KINDNESS_REMINDER)) {
            return Integer.MAX_VALUE;
        }
        return times;
    }

    // ==================== 5. Hide Instagram Plus Prompts ====================

    public static boolean filterPlusOffer(int stock) {
        if (stock == 0) return false;
        return !InstagramSettings.isActive(InstagramPatchFeature.HIDE_PLUS_UPSELL);
    }

    public static boolean hidePlusOfferBuilder() {
        return InstagramSettings.isActive(InstagramPatchFeature.HIDE_PLUS_UPSELL);
    }

    // ==================== 6. Skip Contacts & Location Popups ====================

    public static boolean skipSetupPopup(String appId) {
        if (appId == null) return false;
        if (!CONTACTS_SETUP_APP_ID.equals(appId) && !LOCATION_SETUP_APP_ID.equals(appId)) {
            return false;
        }
        return InstagramSettings.isActive(InstagramPatchFeature.SKIP_SETUP_POPUPS);
    }

    // ==================== 7. Loop a Story ====================

    public static boolean loopStoryFlag(int stock) {
        if (InstagramSettings.isActive(InstagramPatchFeature.LOOP_STORY)) return true;
        return stock != 0;
    }

    // ==================== 8. Smooth Story Opening ====================

    public static float easeStoryStiffness(float stiffness) {
        if (stiffness > SMOOTH_STIFFNESS_MAX && InstagramSettings.isActive(InstagramPatchFeature.SMOOTH_STORY_OPEN)) {
            return SMOOTH_STIFFNESS_MAX;
        }
        return stiffness;
    }

    public static float easeStoryDamping(float damping) {
        if (damping < SMOOTH_DAMPING_MIN && InstagramSettings.isActive(InstagramPatchFeature.SMOOTH_STORY_OPEN)) {
            return SMOOTH_DAMPING_MIN;
        }
        return damping;
    }

    // ==================== 9. Show a Story's Exact Time ====================

    public static String storyExactTimeLabel(long postedSeconds) {
        try {
            if (postedSeconds <= 0L || postedSeconds > LAST_VALID_SECOND) return null;
            if (InstagramSettings.isActive(InstagramPatchFeature.CUSTOM_STORY_TIMESTAMP_FORMAT)) {
                String custom = InstagramWaveTSupersetHelpers.formatCustomStoryTimestamp(postedSeconds);
                if (custom != null && !custom.isEmpty()) {
                    return custom;
                }
            }
            if (!InstagramSettings.isActive(InstagramPatchFeature.SHOW_STORY_EXACT_TIME)) return null;
            Context ctx = InstagramRuntime.getAppContext();
            if (ctx == null) return null;
            return DateUtils.formatDateTime(ctx, postedSeconds * 1000L, STORY_DATE_TIME_FORMAT);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean storyRelativeHeaderFlag(int stock) {
        if (stock == 0) return false;
        return !InstagramSettings.isActive(InstagramPatchFeature.SHOW_STORY_EXACT_TIME)
                && !InstagramSettings.isActive(InstagramPatchFeature.CUSTOM_STORY_TIMESTAMP_FORMAT);
    }

    // ==================== 10. Pinch to Zoom on Reels ====================

    public static boolean enableReelPinchZoom(int stock) {
        if (InstagramSettings.isActive(InstagramPatchFeature.PINCH_ZOOM_REELS)) return true;
        return stock != 0;
    }

    // ==================== 11. Keep the Reels Top Bar ====================

    public static boolean keepReelsTopBarInPlace(int stockHidden) {
        if (InstagramSettings.isActive(InstagramPatchFeature.KEEP_REELS_TOP_BAR)) return false;
        return stockHidden != 0;
    }

    // ==================== 12. Hide the 2x Popup on Reels ====================

    public static Object filterReelFastPlayLabel(Object label) {
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_REEL_FAST_PLAY_LABEL)) {
            return null;
        }
        return label;
    }

    public static void filterReelSpeedLockToast(Toast toast) {
        if (toast == null) return;
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_REEL_FAST_PLAY_LABEL)) {
            return;
        }
        toast.show();
    }

    // ==================== 13. Hide Activity Bubbles ====================

    public static boolean hideActivityBubbles(int stock) {
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_ACTIVITY_BUBBLES)) return true;
        return stock != 0;
    }

    // ==================== 14. Hide Notes on Profile Pictures ====================

    public static boolean disableProfileNotes(int stock) {
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_PROFILE_NOTES)) return true;
        return stock != 0;
    }

    // ==================== 15. Stop Swiping Between Tabs ====================

    public static void rememberMainTabPager(View pager) {
        if (pager != null) {
            mainTabPagerRef = new WeakReference<>(pager);
        }
    }

    public static boolean allowTabPagerInput(View list, int stockEnabled) {
        if (stockEnabled == 0) return false;
        try {
            View pager = mainTabPagerRef.get();
            if (list == null || pager == null || list.getParent() != pager) return true;
            return !InstagramSettings.isActive(InstagramPatchFeature.STOP_TAB_SWIPING);
        } catch (Throwable ignored) {
            return true;
        }
    }

    // ==================== 16. Open Comments Without Keyboard ====================

    public static boolean keepCommentKeyboardDown() {
        return InstagramSettings.isActive(InstagramPatchFeature.OPEN_COMMENTS_NO_KEYBOARD);
    }

    // ==================== 17. Keep Home's Top Bar ====================

    public static List<?> filterHomeSlidingViews(List<?> views) {
        try {
            if (views == null) return null;
            if (!InstagramSettings.isActive(InstagramPatchFeature.KEEP_HOME_TOP_BAR)) return views;
            for (Object v : views) {
                if (v instanceof View) {
                    ((View) v).setTranslationY(0f);
                }
            }
            return KEPT_HOME_TOP_BAR_LIST;
        } catch (Throwable ignored) {
            return views;
        }
    }

    public static float filterHomeSlideBy(List<?> sliding, float delta) {
        return sliding == KEPT_HOME_TOP_BAR_LIST ? -Float.MAX_VALUE : delta;
    }

    // ==================== 18. Back Leaves Home ====================

    public static int backLeavesHome() {
        return InstagramSettings.isActive(InstagramPatchFeature.BACK_LEAVES_HOME) ? 1 : 0;
    }

    // ==================== 19. Hide Audio & Tag Icons on Posts ====================

    public static boolean hideFeedAudioIcon(int stockHidden) {
        if (stockHidden != 0) return true;
        return InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_AUDIO_ICON);
    }

    public static Object filterFeedTagIndicator(Object state, Object kind) {
        if (state == null) return null;
        try {
            if (!InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_AUDIO_ICON)) return state;
            if (kind instanceof Enum) {
                String name = ((Enum<?>) kind).name();
                if ("PEOPLE".equals(name) || "FB_USER".equals(name)) {
                    return null;
                }
            }
        } catch (Throwable ignored) {}
        return state;
    }

    // ==================== 20. Hide Comment Emoji Row ====================

    public static boolean hideCommentEmojiRow(int stockIsEmpty) {
        if (stockIsEmpty != 0) return true;
        return InstagramSettings.isActive(InstagramPatchFeature.HIDE_COMMENT_EMOJI_ROW);
    }
}
