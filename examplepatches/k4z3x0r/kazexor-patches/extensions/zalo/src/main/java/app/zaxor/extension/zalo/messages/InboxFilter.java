/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.navigation.ChatScreenGlass;
import app.zaxor.extension.zalo.navigation.LiquidGlassNav;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Floating iOS 27.3 RC Liquid Glass chat-classifier tab dock at the top of Zalo's Messages tab
 * (All, custom colored frosted-glass user tabs, Priority, Other, Unread, Direct, Groups,
 * Strangers, OA) with glowing 18dp red unread badges, in-place {@code ZdsTabBar} replacement,
 * 1-tap {@code +} quick tab creation, anchored color popover, and direct top inline editor.
 */
public final class InboxFilter {
    private InboxFilter() { }

    private static final String TAG = "InboxFilter";
    private static final String BAR_TAG = "zaxor-inbox-filter-bar";
    private static final String ZDS_TAB_BAR_CLASS = "com.zing.zalo.zdesign.component.tab.ZdsTabBar";
    private static final int TAG_HIDDEN_NATIVE_LABEL_ROW = 0x5A584E4C;
    private static final String MY_CLOUD_UID = "204278670";
    private static final String ZALO_SYSTEM_UID = "68386082";
    public static final String DEFAULT_VISIBLE_MODES = "PRIORITY,OTHER";
    public static final String NONE_VISIBLE_TOKEN = "NONE";

    /** All built-in tabs that the user can individually show or hide on the floating dock (ALL stays pinned). */
    public static final Mode[] TOGGLEABLE_MODES = {
        Mode.PRIORITY,
        Mode.OTHER,
        Mode.UNREAD,
        Mode.DIRECT,
        Mode.GROUPS,
        Mode.STRANGERS,
        Mode.OA,
    };

    public enum Mode {
        ALL,
        PRIORITY,
        OTHER,
        UNREAD,
        DIRECT,
        GROUPS,
        STRANGERS,
        OA;

        public String label(boolean vietnamese) {
            switch (this) {
                case ALL: return vietnamese ? "T\u1ea5t c\u1ea3" : "All";
                case PRIORITY: return vietnamese ? "\u01afu ti\u00ean" : "Priority";
                case OTHER: return vietnamese ? "Kh\u00e1c" : "Other";
                case UNREAD: return vietnamese ? "Ch\u01b0a \u0111\u1ecdc" : "Unread";
                case DIRECT: return vietnamese ? "C\u00e1 nh\u00e2n" : "Direct";
                case GROUPS: return vietnamese ? "Nh\u00f3m" : "Groups";
                case STRANGERS: return vietnamese ? "Ng\u01b0\u1eddi l\u1ea1" : "Strangers";
                case OA: return "OA";
                default: return name();
            }
        }
    }

    /** Immutable snapshot of unread conversation counts across built-in tabs and custom tags. */
    public static final class CountSnapshot {
        public final int[] modeUnread;
        public final Map<String, Integer> tagUnread;

        public CountSnapshot(int[] modeUnread, Map<String, Integer> tagUnread) {
            this.modeUnread = modeUnread;
            this.tagUnread = tagUnread;
        }

        public int unreadFor(Mode mode) {
            if (mode == null || mode == Mode.ALL) return 0;
            int idx = mode.ordinal();
            return idx >= 0 && idx < modeUnread.length ? modeUnread[idx] : 0;
        }

        public int unreadForTag(String tagId) {
            if (tagId == null || tagUnread == null) return 0;
            Integer v = tagUnread.get(tagId);
            return v != null ? v : 0;
        }

        public boolean sameAs(CountSnapshot other) {
            if (other == null) return false;
            return Arrays.equals(this.modeUnread, other.modeUnread)
                && this.tagUnread.equals(other.tagUnread);
        }

        static CountSnapshot empty() {
            return new CountSnapshot(new int[Mode.values().length], Collections.emptyMap());
        }
    }

    private static final Object LOCK = new Object();
    /**
     * Store WeakReference values so BarHandle's strong reference to rootView never pins the
     * WeakHashMap key in memory across Activity / MessagesView recreations.
     */
    private static final WeakHashMap<View, WeakReference<BarHandle>> BARS = new WeakHashMap<>();
    private static final WeakHashMap<View, InboxSwipeTouchController> SWIPE_INSTALLED = new WeakHashMap<>();
    private static volatile RecyclerTouchBridge cachedTouchBridge;
    private static volatile Mode activeMode = Mode.ALL;
    private static volatile String activeTagId;
    private static volatile String pendingScrollTagId;
    private static volatile boolean defaultApplied;
    private static volatile CountSnapshot lastCounts = CountSnapshot.empty();

    private static volatile Field convTimestampField;
    private static volatile Method pinStoreLookupMethod;
    private static volatile Object cachedPinStore;
    private static volatile boolean pinStoreLookupFailed;

    private static final String LEGACY_FILTER_ROW_TYPE = "g74";
    private static String bakedFilterRowType() { return ""; }
    private static String bakedFilterRowModel() { return ""; }
    private static String bakedFilterRowId() { return ""; }

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.INBOX_FILTER_CHIPS, false);
    }

    public static boolean isShowCountsEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.INBOX_FILTER_SHOW_COUNTS, false);
    }

    public static void setShowCountsEnabled(Context context, boolean enabled) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.INBOX_FILTER_SHOW_COUNTS, enabled).apply();
        refreshAllBars(false);
    }

    public static boolean isGlassBarEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.INBOX_FILTER_GLASS, true)
            && LiquidGlassNav.isEnabled(context);
    }

    public static void setGlassBarEnabled(Context context, boolean enabled) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.INBOX_FILTER_GLASS, enabled).apply();
        refreshAllBars(false);
    }

    public static boolean isSwipeTabsEnabled(Context context) {
        return isEnabled(context) && ZaxorPrefs.bool(context, ZaxorPrefs.INBOX_FILTER_SWIPE_TABS, false);
    }

    public static void setSwipeTabsEnabled(Context context, boolean enabled) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.INBOX_FILTER_SWIPE_TABS, enabled).apply();
    }

    public static boolean isHideNativeTabsEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_NATIVE_INBOX_TABS, false);
    }

    public static void setHideNativeTabsEnabled(Context context, boolean enabled) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.HIDE_NATIVE_INBOX_TABS, enabled).apply();
        refreshAllBars(false);
    }

    /** Immutable entry describing one tab position on the floating InboxTabDock (left to right). */
    public static final class TabSlot {
        public final Mode mode;
        public final String tagId;

        private TabSlot(Mode mode, String tagId) {
            this.mode = mode;
            this.tagId = tagId;
        }

        public static TabSlot ofMode(Mode mode) {
            return new TabSlot(mode == null ? Mode.ALL : mode, null);
        }

        public static TabSlot ofTag(String tagId) {
            return new TabSlot(Mode.ALL, tagId);
        }

        public boolean matches(Mode currentMode, String currentTagId) {
            if (tagId != null) {
                return tagId.equals(currentTagId);
            }
            return currentTagId == null && mode == (currentMode == null ? Mode.ALL : currentMode);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof TabSlot)) return false;
            TabSlot other = (TabSlot) o;
            return mode == other.mode && (tagId == null ? other.tagId == null : tagId.equals(other.tagId));
        }

        @Override
        public int hashCode() {
            return 31 * mode.hashCode() + (tagId != null ? tagId.hashCode() : 0);
        }
    }

    /**
     * Pure tab-order builder matching {@link InboxTabDock#renderState} left-to-right:
     * {@code ALL}, then custom user tags (when enabled), then visible built-in modes.
     */
    public static List<TabSlot> buildTabOrder(boolean tagsEnabled, List<ChatTags.Tag> customTags, Set<Mode> visibleModes) {
        List<TabSlot> order = new ArrayList<>();
        order.add(TabSlot.ofMode(Mode.ALL));
        if (tagsEnabled && customTags != null) {
            for (ChatTags.Tag tag : customTags) {
                if (tag != null && tag.id != null && !tag.id.isEmpty()) {
                    order.add(TabSlot.ofTag(tag.id));
                }
            }
        }
        for (Mode mode : TOGGLEABLE_MODES) {
            if (visibleModes == null || visibleModes.contains(mode)) {
                order.add(TabSlot.ofMode(mode));
            }
        }
        return order;
    }

    /** Returns the index of the active tab in {@code tabs}, defaulting to 0 ({@link Mode#ALL}). */
    public static int findActiveTabIndex(List<TabSlot> tabs, Mode currentMode, String currentTagId) {
        if (tabs == null || tabs.isEmpty()) return 0;
        for (int i = 0; i < tabs.size(); i++) {
            if (tabs.get(i).matches(currentMode, currentTagId)) return i;
        }
        return 0;
    }

    /**
     * Pure horizontal swipe target resolver: {@code delta = +1} moves right to the next tab,
     * {@code delta = -1} moves left to the previous tab; returns {@code null} at boundaries.
     */
    public static TabSlot resolveSwipedTab(List<TabSlot> tabs, Mode currentMode, String currentTagId, int delta) {
        if (tabs == null || tabs.size() <= 1 || delta == 0) return null;
        int cur = findActiveTabIndex(tabs, currentMode, currentTagId);
        int next = cur + (delta > 0 ? 1 : -1);
        if (next < 0 || next >= tabs.size()) return null;
        return tabs.get(next);
    }

    /**
     * Pure swipe-gesture classifier returning {@code +1} (swipe left -> next tab), {@code -1}
     * (swipe right -> previous tab), or {@code 0} (cancel / stay on current tab).
     */
    public static int computeSwipeDirection(
            float dx,
            float dy,
            float velocityX,
            float touchSlop,
            float distanceThreshold,
            float velocityThreshold
    ) {
        float absDx = Math.abs(dx);
        float absDy = Math.abs(dy);
        if (absDx <= touchSlop || absDx <= absDy * 1.15f) return 0;
        boolean passedDistance = absDx >= distanceThreshold;
        boolean passedFling = Math.abs(velocityX) >= velocityThreshold
            && absDx >= touchSlop * 1.5f
            && (dx * velocityX > 0f);
        if (!passedDistance && !passedFling) return 0;
        return dx < 0f ? 1 : -1;
    }

    /** Pure damped drag visual offset (rubber-banded stronger when at first/last tab boundary). */
    public static float computeDampedSwipeOffset(float dx, boolean canStepInDirection, float maxOffsetPx) {
        if (dx == 0f || maxOffsetPx <= 0f) return 0f;
        float ceiling = canStepInDirection ? maxOffsetPx : maxOffsetPx * 0.35f;
        float ratio = Math.min(1f, Math.abs(dx) / (maxOffsetPx * 4f));
        float eased = ceiling * (1f - (1f - ratio) * (1f - ratio));
        return Math.copySign(eased, dx);
    }

    static List<TabSlot> currentTabOrder(Context context) {
        if (context == null) return Collections.singletonList(TabSlot.ofMode(Mode.ALL));
        boolean tagsEnabled = ChatTags.isEnabled(context);
        List<ChatTags.Tag> tags = tagsEnabled ? ChatTags.getTags(context) : Collections.emptyList();
        return buildTabOrder(tagsEnabled, tags, getEffectiveVisibleModes(context));
    }

    /** Pure check: should horizontal swipe hand off to the outer MainTab dock ViewPager? */
    public static boolean shouldAllowDockHandoff(List<TabSlot> tabs, Mode currentMode, String currentTagId, int swipeDir) {
        if (tabs == null || tabs.size() <= 1 || swipeDir == 0) return true;
        return resolveSwipedTab(tabs, currentMode, currentTagId, swipeDir) == null;
    }

    static boolean canStepActiveTab(Context context, int delta) {
        return resolveSwipedTab(currentTabOrder(context), activeMode, activeTagId, delta) != null;
    }

    /** Switches to the adjacent visible inbox tab ({@code +1} next, {@code -1} previous). */
    public static boolean stepActiveTab(Context context, int delta) {
        if (context == null || !isEnabled(context)) return false;
        TabSlot next = resolveSwipedTab(currentTabOrder(context), activeMode, activeTagId, delta);
        if (next == null) return false;
        if (next.tagId != null) {
            selectTagId(next.tagId);
        } else {
            setActiveMode(next.mode);
        }
        return true;
    }

    /** Returns the clean default visible built-in modes ({@link Mode#PRIORITY}, {@link Mode#OTHER}). */
    public static Set<Mode> defaultVisibleModes() {
        return EnumSet.of(Mode.PRIORITY, Mode.OTHER);
    }

    /** Returns all 7 toggleable built-in modes. */
    public static Set<Mode> allToggleableModes() {
        return EnumSet.of(
            Mode.PRIORITY, Mode.OTHER, Mode.UNREAD, Mode.DIRECT, Mode.GROUPS, Mode.STRANGERS, Mode.OA);
    }

    /**
     * Parses a persisted comma-separated visible-modes preference string into a {@link Set}.
     * Blank/unset falls back to {@link #defaultVisibleModes()} (Ưu tiên + Khác); {@code "NONE"}
     * hides every optional built-in tab so only {@code Tất cả} and custom tabs remain.
     */
    public static Set<Mode> parseVisibleModes(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return defaultVisibleModes();
        }
        String trimmed = raw.trim().toUpperCase(Locale.ROOT);
        if (NONE_VISIBLE_TOKEN.equals(trimmed)) {
            return EnumSet.noneOf(Mode.class);
        }
        EnumSet<Mode> out = EnumSet.noneOf(Mode.class);
        String[] parts = trimmed.split(",");
        for (String part : parts) {
            String token = part.trim();
            if (token.isEmpty()) continue;
            for (Mode m : TOGGLEABLE_MODES) {
                if (m.name().equals(token)) {
                    out.add(m);
                    break;
                }
            }
        }
        return out;
    }

    /** Serializes a set of visible built-in modes into canonical comma-separated order (or {@code "NONE"}). */
    public static String serializeVisibleModes(Set<Mode> modes) {
        if (modes == null || modes.isEmpty()) return NONE_VISIBLE_TOKEN;
        StringBuilder sb = new StringBuilder();
        for (Mode m : TOGGLEABLE_MODES) {
            if (modes.contains(m)) {
                if (sb.length() > 0) sb.append(',');
                sb.append(m.name());
            }
        }
        return sb.length() == 0 ? NONE_VISIBLE_TOKEN : sb.toString();
    }

    /** Strict sanitizer used by {@code SettingsBackup} when importing {@code INBOX_FILTER_VISIBLE_MODES}. */
    public static String sanitizeVisibleModes(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "";
        return serializeVisibleModes(parseVisibleModes(raw));
    }

    /** Formats a human-readable summary of currently visible built-in tabs for Settings subtitles. */
    public static String formatVisibleModesSummary(Set<Mode> visible, boolean vietnamese) {
        if (visible == null || visible.isEmpty()) {
            return vietnamese
                ? "Ch\u1ec9 hi\u1ec7n T\u1ea5t c\u1ea3 & tab t\u00f9y ch\u1ec9nh (0/" + TOGGLEABLE_MODES.length + ")"
                : "Only All & custom tabs (0/" + TOGGLEABLE_MODES.length + ")";
        }
        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (Mode m : TOGGLEABLE_MODES) {
            if (visible.contains(m)) {
                if (count > 0) sb.append(" \u00b7 ");
                sb.append(m.label(vietnamese));
                count++;
            }
        }
        return sb.toString() + " (" + count + "/" + TOGGLEABLE_MODES.length + ")";
    }

    public static Set<Mode> getVisibleModes(Context context) {
        if (context == null) return defaultVisibleModes();
        String raw = ZaxorPrefs.of(context).getString(ZaxorPrefs.INBOX_FILTER_VISIBLE_MODES, "");
        return parseVisibleModes(raw);
    }

    private static boolean hasStatusBinding() {
        String bound = bakedFilterRowType();
        return bound.isEmpty() || LEGACY_FILTER_ROW_TYPE.equals(bound);
    }

    static Set<Mode> supportedModes(Set<Mode> modes, boolean hasStatus) {
        Set<Mode> visible = EnumSet.noneOf(Mode.class);
        for (Mode mode : modes) {
            if (canApplyFilter(mode, false, hasStatus)) visible.add(mode);
        }
        return visible;
    }

    public static Set<Mode> getEffectiveVisibleModes(Context context) {
        return supportedModes(getVisibleModes(context), hasStatusBinding());
    }

    public static Mode[] supportedModeOptions(boolean includeAll) {
        Set<Mode> options = supportedModes(EnumSet.allOf(Mode.class), hasStatusBinding());
        if (!includeAll) options.remove(Mode.ALL);
        return options.toArray(new Mode[0]);
    }

    public static boolean isModeVisible(Context context, Mode mode) {
        if (mode == null || mode == Mode.ALL) return true;
        return getVisibleModes(context).contains(mode);
    }

    public static void setVisibleModes(Context context, Set<Mode> modes) {
        if (context == null) return;
        Set<Mode> clean = modes == null ? EnumSet.noneOf(Mode.class) : EnumSet.copyOf(
            modes.isEmpty() ? EnumSet.noneOf(Mode.class) : modes);
        clean.remove(Mode.ALL);
        ZaxorPrefs.of(context).edit()
            .putString(ZaxorPrefs.INBOX_FILTER_VISIBLE_MODES, serializeVisibleModes(clean))
            .apply();
        boolean switchedActive = activeTagId == null && activeMode != Mode.ALL && !clean.contains(activeMode);
        if (switchedActive) {
            activeMode = Mode.ALL;
            MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
        }
        refreshAllBars(switchedActive);
    }

    public static void setModeVisible(Context context, Mode mode, boolean visible) {
        if (context == null || mode == null || mode == Mode.ALL) return;
        Set<Mode> next = getVisibleModes(context);
        if (visible) {
            next.add(mode);
        } else {
            next.remove(mode);
        }
        setVisibleModes(context, next);
    }

    public static void resetVisibleModes(Context context) {
        setVisibleModes(context, defaultVisibleModes());
    }

    /**
     * Opens a Liquid Glass dialog allowing the user to toggle each built-in filter tab
     * (Ưu tiên, Khác, Chưa đọc, Cá nhân, Nhóm, Người lạ, OA) individually, with 1-tap presets.
     */
    public static void showVisibleTabsDialog(Context context, boolean dark, boolean vi, Runnable onChanged) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 18), ZaloUi.px(activity, 18),
            ZaloUi.px(activity, 18), ZaloUi.px(activity, 14));
        GradientDrawable fallback = new GradientDrawable();
        fallback.setColor(ZaloUi.dialogColor(activity, dark));
        fallback.setCornerRadius(ZaloUi.px(activity, 18));
        box.setBackground(fallback);

        TextView title = ZaloUi.text(activity,
            vi ? "B\u1eadt / t\u1eaft tab m\u1eb7c \u0111\u1ecbnh" : "Show / hide built-in tabs", dark);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.create(title.getTypeface(), Typeface.BOLD));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.bottomMargin = ZaloUi.px(activity, 4);
        box.addView(title, tlp);

        TextView subtitle = ZaloUi.text(activity,
            vi ? "Ch\u1ecdn c\u00e1c tab hi\u1ec7n tr\u00ean thanh k\u00ednh l\u1ecfng (T\u1ea5t c\u1ea3 lu\u00f4n ghim b\u00ean tr\u00e1i)."
               : "Choose which built-in tabs appear on the glass dock (All stays pinned on the left).", dark);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTextColor(ZaloUi.secondaryText(dark));
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.bottomMargin = ZaloUi.px(activity, 10);
        box.addView(subtitle, subLp);

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final Set<Mode> current = getVisibleModes(activity);
        final Mode[] options = supportedModeOptions(false);
        final CheckBox[] boxes = new CheckBox[options.length];
        final boolean[] syncing = { false };

        for (int i = 0; i < options.length; i++) {
            final Mode mode = options[i];
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(ZaloUi.px(activity, 4), ZaloUi.px(activity, 6),
                ZaloUi.px(activity, 4), ZaloUi.px(activity, 6));

            CheckBox cb = new CheckBox(activity);
            cb.setChecked(current.contains(mode));
            cb.setOnCheckedChangeListener((btn, checked) -> {
                if (syncing[0]) return;
                try { btn.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) { }
                if (checked) current.add(mode);
                else current.remove(mode);
                setVisibleModes(activity, current);
                if (onChanged != null) onChanged.run();
            });
            boxes[i] = cb;
            row.addView(cb);

            TextView label = ZaloUi.text(activity, mode.label(vi), dark);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            llp.setMarginStart(ZaloUi.px(activity, 8));
            row.addView(label, llp);

            row.setOnClickListener(v -> cb.setChecked(!cb.isChecked()));
            list.addView(row);
        }

        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.bottomMargin = ZaloUi.px(activity, 12);
        box.addView(scroll, scrollLp);

        Runnable applyPreset = () -> {
            syncing[0] = true;
            for (int i = 0; i < options.length; i++) {
                boxes[i].setChecked(current.contains(options[i]));
            }
            syncing[0] = false;
            setVisibleModes(activity, current);
            if (onChanged != null) onChanged.run();
        };

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        TextView minimalBtn = ZaloUi.text(activity, vi ? "T\u1ed1i gi\u1ea3n" : "Minimal", dark);
        minimalBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        minimalBtn.setTextColor(ZaloUi.accentColor(dark));
        minimalBtn.setTypeface(Typeface.DEFAULT_BOLD);
        minimalBtn.setPadding(ZaloUi.px(activity, 4), ZaloUi.px(activity, 8),
            ZaloUi.px(activity, 8), ZaloUi.px(activity, 8));
        minimalBtn.setOnClickListener(v -> {
            for (Mode mode : options) {
                if (defaultVisibleModes().contains(mode)) current.add(mode);
                else current.remove(mode);
            }
            applyPreset.run();
        });
        actions.addView(minimalBtn);

        TextView allBtn = ZaloUi.text(activity, vi ? "Hi\u1ec7n h\u1ebft" : "Show all", dark);
        allBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        allBtn.setTextColor(ZaloUi.secondaryText(dark));
        allBtn.setPadding(ZaloUi.px(activity, 6), ZaloUi.px(activity, 8),
            ZaloUi.px(activity, 6), ZaloUi.px(activity, 8));
        allBtn.setOnClickListener(v -> {
            Collections.addAll(current, options);
            applyPreset.run();
        });
        actions.addView(allBtn);

        TextView noneBtn = ZaloUi.text(activity, vi ? "\u1ea8n h\u1ebft" : "Hide all", dark);
        noneBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        noneBtn.setTextColor(ZaloUi.secondaryText(dark));
        noneBtn.setPadding(ZaloUi.px(activity, 6), ZaloUi.px(activity, 8),
            ZaloUi.px(activity, 6), ZaloUi.px(activity, 8));
        noneBtn.setOnClickListener(v -> {
            for (Mode mode : options) current.remove(mode);
            applyPreset.run();
        });
        actions.addView(noneBtn);

        actions.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));

        TextView doneBtn = ZaloUi.button(activity, vi ? "Xong" : "Done", true, dark);
        doneBtn.setOnClickListener(v -> dialog.dismiss());
        actions.addView(doneBtn);

        box.addView(actions, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        dialog.setContentView(box);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        ChatScreenGlass.applyDialogGlass(dialog, box, activity, dark);
        dialog.show();
        if (window != null) {
            int width = Math.min(
                activity.getResources().getDisplayMetrics().widthPixels - ZaloUi.px(activity, 32),
                ZaloUi.px(activity, 360));
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    public static Mode activeMode() {
        return activeMode;
    }

    public static String activeTagId() {
        return activeTagId;
    }

    /** Formats a filter chip label with optional compact unread count (e.g. "Nhóm · 3" or "Nhóm · 99+"). */
    public static String formatChipLabel(String baseLabel, int unreadCount, boolean showCounts) {
        String safe = baseLabel == null ? "" : baseLabel;
        if (!showCounts || unreadCount <= 0) return safe;
        String suffix = unreadCount > 99 ? "99+" : String.valueOf(unreadCount);
        return safe + " \u00b7 " + suffix;
    }

    /** Parses a persisted mode name into a valid {@link Mode}, defaulting to {@link Mode#ALL}. */
    public static Mode parseMode(String name) {
        if (name == null || name.trim().isEmpty()) return Mode.ALL;
        String clean = name.trim().toUpperCase(Locale.ROOT);
        for (Mode m : Mode.values()) {
            if (m.name().equals(clean)) return m;
        }
        return Mode.ALL;
    }

    public static Mode defaultMode(Context context) {
        if (context == null) return Mode.ALL;
        Mode saved = parseMode(ZaxorPrefs.of(context).getString(ZaxorPrefs.DEFAULT_INBOX_FILTER, "ALL"));
        return canApplyFilter(saved, false, hasStatusBinding()) ? saved : Mode.ALL;
    }

    public static void setDefaultMode(Context context, Mode mode) {
        if (context == null) return;
        Mode next = mode == null ? Mode.ALL : mode;
        if (!canApplyFilter(next, false, hasStatusBinding())) return;
        ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.DEFAULT_INBOX_FILTER, next.name()).apply();
        if (next != Mode.ALL && !isModeVisible(context, next)) {
            setModeVisible(context, next, true);
        }
        defaultApplied = true;
        setActiveMode(next);
    }

    public static void resetSessionDefault() {
        boolean changed = activeMode != Mode.ALL || activeTagId != null;
        activeMode = Mode.ALL;
        activeTagId = null;
        defaultApplied = false;
        if (changed) {
            refreshAllBars(true);
            MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
        }
    }

    public static void setActiveMode(Mode mode) {
        Mode next = mode == null || !canApplyFilter(mode, false, hasStatusBinding()) ? Mode.ALL : mode;
        defaultApplied = true;
        if (activeMode == next && activeTagId == null) return;
        activeMode = next;
        activeTagId = null;
        refreshAllBars(true);
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
    }

    /** Selects a custom tag directly without toggling off (used by the floating glass tab dock). */
    public static void selectTagId(String tagId) {
        String clean = ChatTags.sanitizeTagId(tagId);
        if (clean.isEmpty()) {
            setActiveMode(Mode.ALL);
            return;
        }
        defaultApplied = true;
        if (clean.equals(activeTagId) && activeMode == Mode.ALL) return;
        activeTagId = clean;
        activeMode = Mode.ALL;
        refreshAllBars(true);
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
    }

    public static void setActiveTagId(String tagId) {
        String clean = ChatTags.sanitizeTagId(tagId);
        if (clean.isEmpty()) {
            setActiveMode(Mode.ALL);
            return;
        }
        defaultApplied = true;
        if (clean.equals(activeTagId)) {
            // Tapping the already-active tag chip toggles cleanly back to All.
            activeTagId = null;
            activeMode = Mode.ALL;
        } else {
            activeTagId = clean;
            activeMode = Mode.ALL;
        }
        refreshAllBars(true);
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
    }

    public static void clearActiveTagIfSet() {
        if (activeTagId != null) {
            activeTagId = null;
            activeMode = Mode.ALL;
            refreshAllBars(true);
            MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
        }
    }

    public static void validateActiveTag(Context context) {
        String current = activeTagId;
        if (current != null && ChatTags.findTagById(context, current) == null) {
            activeTagId = null;
            activeMode = Mode.ALL;
        }
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.INBOX_FILTER_CHIPS, enabled).apply();
        if (!enabled && (activeMode != Mode.ALL || activeTagId != null)) {
            activeMode = Mode.ALL;
            activeTagId = null;
        } else if (enabled && !defaultApplied) {
            defaultApplied = true;
            Mode def = defaultMode(context);
            if (def != Mode.ALL && activeMode != def && activeTagId == null) {
                activeMode = def;
            }
        }
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
        refreshAllBars(false);
    }

    /** Called by LiquidGlassNav.applyConfig / Master Pause to refresh glass styling live. */
    public static void refreshGlassTheme(Context context) {
        refreshAllBars(false);
    }

    /** Pure filter predicate for unit tests and runtime list filtering. */
    public static boolean matches(Mode mode, boolean unread, boolean group, boolean stranger, boolean official) {
        if (mode == null || mode == Mode.ALL) return true;
        switch (mode) {
            case PRIORITY: return !stranger && !official;
            case OTHER: return stranger || official;
            case UNREAD: return unread;
            case GROUPS: return group;
            case OA: return official;
            case STRANGERS: return !group && !official && stranger;
            case DIRECT: return !group && !official && !stranger;
            default: return true;
        }
    }

    static boolean canApplyFilter(Mode mode, boolean hasTagFilter, boolean hasLegacyStatus) {
        return hasTagFilter || hasLegacyStatus || mode == Mode.ALL || mode == Mode.GROUPS;
    }

    /** Pure unread-count accumulator for JVM unit tests and runtime list scans. */
    public static void recordUnreadRow(int[] modeUnread, Map<String, Integer> tagUnread,
            boolean unread, boolean group, boolean stranger, boolean official, List<String> assignedTagIds) {
        if (!unread) return;
        modeUnread[Mode.UNREAD.ordinal()]++;
        if (group) {
            modeUnread[Mode.GROUPS.ordinal()]++;
        } else if (official) {
            modeUnread[Mode.OA.ordinal()]++;
        } else if (stranger) {
            modeUnread[Mode.STRANGERS.ordinal()]++;
        } else {
            modeUnread[Mode.DIRECT.ordinal()]++;
        }
        if (!stranger && !official) {
            modeUnread[Mode.PRIORITY.ordinal()]++;
        } else {
            modeUnread[Mode.OTHER.ordinal()]++;
        }
        if (tagUnread != null && assignedTagIds != null && !assignedTagIds.isEmpty()) {
            for (String tagId : assignedTagIds) {
                if (tagId == null || tagId.isEmpty()) continue;
                Integer cur = tagUnread.get(tagId);
                tagUnread.put(tagId, cur == null ? 1 : cur + 1);
            }
        }
    }

    /** Pure comparator keeping filtered tab & custom tag rows sorted pinned-first, newest-first, stable index tie-break. */
    public static int compareRowEntries(boolean aPinned, long aTimestamp, int aIndex,
            boolean bPinned, long bTimestamp, int bIndex) {
        if (aPinned != bPinned) return aPinned ? -1 : 1;
        int byTime = Long.compare(bTimestamp, aTimestamp);
        return byTime != 0 ? byTime : Integer.compare(aIndex, bIndex);
    }

    /** Hooked at MessagesListFingerprint (gng.u) to compute unread counts and filter conversations. */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public static List filterList(List items) {
        items = app.zaxor.extension.zalo.settings.ConversationTools.filterRows(items);
        if (!app.zaxor.extension.zalo.chat.ConversationMenuRegistry.isChatTagsPatchApplied()) return items;
        if (items == null || items.isEmpty()) {
            if (!lastCounts.sameAs(CountSnapshot.empty())) {
                lastCounts = CountSnapshot.empty();
                refreshAllBars(false);
            }
            return items;
        }
        Context context = ZaloEnv.appContext(Patch.INBOX_FILTER_CHIPS);
        if (context == null || !isEnabled(context)) return items;
        if (!defaultApplied) {
            defaultApplied = true;
            Mode def = defaultMode(context);
            if (def != Mode.ALL && activeMode == Mode.ALL && activeTagId == null) {
                activeMode = def;
                refreshAllBars(false);
            }
        }
        boolean tagsEnabled = ChatTags.isEnabled(context);
        String tagFilter = tagsEnabled ? activeTagId : null;
        if (tagFilter != null && ChatTags.findTagById(context, tagFilter) == null) {
            activeTagId = null;
            tagFilter = null;
        }
        Mode mode = activeMode;
        boolean hasLegacyStatus = hasStatusBinding();
        if (!canApplyFilter(mode, tagFilter != null, hasLegacyStatus)) {
            return items;
        }
        boolean showCounts = hasLegacyStatus && isShowCountsEnabled(context);
        boolean needFilter = tagFilter != null || mode != Mode.ALL;

        if (!needFilter && !showCounts) {
            return items;
        }

        int[] modeUnread = showCounts ? new int[Mode.values().length] : null;
        Map<String, Integer> tagUnread = (showCounts && tagsEnabled) ? new LinkedHashMap<>() : null;
        ArrayList filtered = needFilter ? new ArrayList(items.size()) : null;
        List<app.zaxor.extension.zalo.chat.StealthUnreadDigest.UnreadEntry> unreadSnapshot = new ArrayList<>();

        for (Object item : items) {
            try {
                if (item == null || !isConversationRow(item)) {
                    if (filtered != null) filtered.add(item);
                    continue;
                }
                Object conv = conversationOf(item);
                String uid = conv == null ? null : conversationUid(item, conv);
                if (uid == null || uid.isEmpty()) {
                    if (filtered != null) filtered.add(item);
                    continue;
                }
                boolean group = uid.startsWith("group_");
                boolean official = hasLegacyStatus && !group && (ZALO_SYSTEM_UID.equals(uid)
                    || OfficialAccounts.isOfficialAccount(context, uid, conv));
                boolean unread = hasLegacyStatus && isUnread(item);
                boolean stranger = hasLegacyStatus && !group && !official && !MY_CLOUD_UID.equals(uid) && isStranger(conv);
                List<String> rowTags = tagsEnabled ? ChatTags.getAssignedTagIds(context, uid) : Collections.emptyList();

                if (unread
                        && unreadSnapshot.size() < app.zaxor.extension.zalo.chat.StealthUnreadDigest.MAX_SNAPSHOT_ENTRIES) {
                    String title = app.zaxor.extension.zalo.chat.ConversationMenuRegistry.extractConversationTitle(item, uid);
                    unreadSnapshot.add(new app.zaxor.extension.zalo.chat.StealthUnreadDigest.UnreadEntry(
                        uid, title, group, stranger));
                }
                if (showCounts) {
                    recordUnreadRow(modeUnread, tagUnread, unread, group, stranger, official, rowTags);
                }
                if (needFilter) {
                    boolean keep = tagFilter != null
                        ? rowTags.contains(tagFilter)
                        : matches(mode, unread, group, stranger, official);
                    if (keep) {
                        filtered.add(item);
                    }
                }
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.INBOX_FILTER_CHIPS, TAG, "filterList item check failed", failure);
                if (filtered != null) filtered.add(item);
            }
        }

        if (hasLegacyStatus) {
            app.zaxor.extension.zalo.chat.StealthUnreadDigest.updateSnapshot(unreadSnapshot);
        }
        if (showCounts) {
            CountSnapshot nextCounts = new CountSnapshot(
                modeUnread, tagUnread != null ? tagUnread : Collections.emptyMap());
            if (!nextCounts.sameAs(lastCounts)) {
                lastCounts = nextCounts;
                refreshAllBars(false);
            }
        }
        if (!needFilter) return items;
        if (hasLegacyStatus && filtered.size() > 1) {
            sortFilteredPinnedFirst(filtered);
        }
        return filtered;
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static void sortFilteredPinnedFirst(ArrayList filtered) {
        try {
            int n = filtered.size();
            boolean[] pinned = new boolean[n];
            long[] timestamps = new long[n];
            Integer[] order = new Integer[n];
            ClassLoader loader = filtered.get(0).getClass().getClassLoader();
            Object pinStore = resolvePinStore(loader);
            for (int i = 0; i < n; i++) {
                Object item = filtered.get(i);
                if (item == null || !isConversationRow(item)) return;
                order[i] = i;
                Object conv = null;
                String uid = null;
                try {
                    conv = conversationOf(item);
                    if (conv != null) uid = conversationUid(item, conv);
                } catch (ReflectiveOperationException | RuntimeException unavailable) {
                    return;
                }
                if (uid == null || uid.isEmpty()) return;
                pinned[i] = isRowPinned(item, uid, pinStore);
                timestamps[i] = readRowTimestamp(conv);
            }
            Arrays.sort(order, (a, b) -> compareRowEntries(pinned[a], timestamps[a], a, pinned[b], timestamps[b], b));
            ArrayList reordered = new ArrayList(n);
            for (int i = 0; i < n; i++) reordered.add(filtered.get(order[i]));
            filtered.clear();
            filtered.addAll(reordered);
        } catch (Throwable ignored) {
            // Preserve Zalo's existing order on any reflective mismatch.
        }
    }

    /**
     * Pure top-padding calculator ensuring the conversation list clears a floating or overlapping
     * {@link InboxTabDock} without stacking duplicate padding across layout passes or leaving row 0
     * occluded underneath the glass capsule.
     */
    public static int computeRequiredListTopPadding(
            int currentPaddingTop,
            int appliedExtraTop,
            int dockBottomInWindow,
            int listTopInWindow,
            int fallbackHeightPx,
            boolean overlayMode,
            int gapPx,
            boolean barVisible
    ) {
        int baseTop = Math.max(0, currentPaddingTop - Math.max(0, appliedExtraTop));
        if (!barVisible) {
            return baseTop;
        }
        int overlap = dockBottomInWindow - listTopInWindow;
        int safeGap = Math.max(0, gapPx);
        // `listTopInWindow == 0` is valid in Full-Bleed mode where RecyclerView starts at window y=0;
        // requiring `listTopInWindow > 0` caused Full-Bleed to fall back to `fallbackHeightPx` (44dp)
        // or `baseTop` (0px), pulling chat rows up over the Search bar (#160).
        boolean measured = dockBottomInWindow > 0 && listTopInWindow >= 0;
        if (measured) {
            // `overlap` is already measured from listView's top edge (listTopInWindow) down to
            // dockBottomInWindow, so the required absolute top padding is max(baseTop, overlap + gap)
            // — never `baseTop + overlap + gap`, which double-counts Zalo/Full-Bleed's existing top
            // padding and creates a ~52dp empty gap below the filter dock.
            return overlap > 0 ? Math.max(baseTop, overlap + safeGap) : baseTop;
        }
        if (overlayMode) {
            return Math.max(baseTop, Math.max(0, fallbackHeightPx) + safeGap);
        }
        return baseTop;
    }

    /** Hooked at the end of MessagesView.o5(...) to attach the floating Liquid Glass tab dock. */
    public static void attachFilterBar(View root) {
        if (root == null) return;
        try {
            Context context = root.getContext();
            if (context == null) return;
            if (root.findViewWithTag(BAR_TAG) != null) return;

            View listView = findMessagesListView(root, context);
            if (listView == null || !(listView.getParent() instanceof ViewGroup)) {
                ZaxorLog.w(Patch.INBOX_FILTER_CHIPS, TAG, "recycler_view_msgList unavailable");
                return;
            }

            BarHandle handle = tryMountInPlaceOfNativeTabBar(root, context, listView);
            if (handle == null) {
                handle = mountFallbackAboveList(context, listView);
            }
            if (handle == null) return;

            final BarHandle mounted = handle;
            bindListClearanceGuard(mounted);
            synchronized (LOCK) {
                BARS.put(mounted.rootView, new WeakReference<>(mounted));
            }
            mounted.rootView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {
                    synchronized (LOCK) {
                        BARS.put(v, new WeakReference<>(mounted));
                    }
                    v.post(() -> ensureListClearsDock(mounted, isEnabled(v.getContext())));
                }
                @Override public void onViewDetachedFromWindow(View v) {
                    synchronized (LOCK) {
                        BARS.remove(v);
                    }
                }
            });
            boolean enabled = isEnabled(context);
            if (enabled && !defaultApplied) {
                defaultApplied = true;
                Mode def = defaultMode(context);
                if (def != Mode.ALL && activeMode == Mode.ALL && activeTagId == null) {
                    activeMode = def;
                    MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
                }
            }
            if (mounted.overlayMode) {
                LabelRowPin.install(mounted);
            }
            applyBarState(mounted, enabled);
            attachSwipeTabSwitcher(listView);
            ZaxorLog.i(Patch.INBOX_FILTER_CHIPS, TAG,
                "floating tab dock attached inPlace=" + mounted.inPlaceMode + " overlay=" + mounted.overlayMode);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.INBOX_FILTER_CHIPS, TAG, "attachFilterBar failed", failure);
        }
    }

    private static int bindSiblingEmptyViews(View listView, InboxSwipeTouchController controller) {
        if (listView == null || controller == null) return 0;
        ViewParent listParent = listView.getParent();
        if (!(listParent instanceof ViewGroup)) return 0;
        ViewGroup container = (ViewGroup) listParent;
        int count = 0;
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (!isEligibleEmptySwipeSibling(child, listView)) continue;
            bindEmptyViewSwipeFallback(child, controller);
            count++;
        }
        return count;
    }

    /**
     * Guards against hijacking interactive siblings of {@code recycler_view_msgList} such as
     * {@code ZdsTabBar} (Ưu tiên / Khác), filter buttons, or clickable banners (Issue #158).
     */
    static boolean isEligibleEmptySwipeSibling(View child, View listView) {
        if (child == null || child == listView || BAR_TAG.equals(child.getTag())) return false;
        if (child instanceof android.view.ViewStub) return false;
        if (isInteractiveOrTabView(child)) return false;
        if (findViewByClassName(child, ZDS_TAB_BAR_CLASS) != null) return false;
        return true;
    }

    private static boolean isInteractiveOrTabView(View view) {
        if (view == null) return false;
        String cls = view.getClass().getName();
        if (ZDS_TAB_BAR_CLASS.equals(cls) || cls.contains("TabBar") || cls.contains("TabLayout")
                || cls.contains("ActionBar") || cls.contains("Toolbar")) {
            return true;
        }
        if (view instanceof android.widget.Button
                || view instanceof android.widget.ImageButton
                || view instanceof android.widget.EditText
                || view instanceof android.widget.CompoundButton) {
            return true;
        }
        if (view.hasOnClickListeners()) return true;
        return false;
    }

    private static void bindEmptyViewSwipeFallback(View emptyView, InboxSwipeTouchController controller) {
        if (emptyView == null || controller == null) return;
        if (isInteractiveOrTabView(emptyView)) return;
        View.OnTouchListener fallback = (v, ev) -> controller.onEmptyViewTouchFallback(v, ev);
        emptyView.setOnTouchListener(fallback);
        if (emptyView instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) emptyView;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View child = vg.getChildAt(i);
                if (child != null && !isInteractiveOrTabView(child)) {
                    bindEmptyViewSwipeFallback(child, controller);
                }
            }
        }
    }

    private static View findSiblingById(ViewGroup parent, Context context, String resName) {
        if (parent == null || context == null || resName == null) return null;
        String pkg = context.getPackageName();
        int id = context.getResources().getIdentifier(resName, "id", pkg);
        if (id == 0 && !"com.zing.zalo".equals(pkg)) {
            id = context.getResources().getIdentifier(resName, "id", "com.zing.zalo");
        }
        return id != 0 ? parent.findViewById(id) : null;
    }

    private static View findMessagesListView(View root, Context context) {
        String pkg = context.getPackageName();
        for (String name : new String[] { "recycler_view_msgList", "messageslist" }) {
            int id = context.getResources().getIdentifier(name, "id", pkg);
            if (id == 0 && !"com.zing.zalo".equals(pkg)) {
                id = context.getResources().getIdentifier(name, "id", "com.zing.zalo");
            }
            if (id != 0) {
                View candidate = root.findViewById(id);
                if (candidate != null && candidate.getParent() instanceof ViewGroup) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private static void bindListClearanceGuard(BarHandle handle) {
        if (handle == null || handle.rootView == null || handle.listView == null) return;
        View.OnLayoutChangeListener guard = (v, l, t, r, b, ol, ot, or, ob) -> {
            if (handle.adjustingPadding) return;
            Context ctx = handle.rootView.getContext();
            if (ctx == null) return;
            boolean enabled = isEnabled(ctx);
            if (enabled && handle.inPlaceMode && handle.backup != null
                    && handle.backup.zdsTabBar.getVisibility() != View.INVISIBLE) {
                applyInPlaceRowState(handle, true);
            }
            updateFullBleedTopOffset(handle, enabled);
            ensureListClearsDock(handle, enabled);
        };
        handle.rootView.addOnLayoutChangeListener(guard);
        handle.listView.addOnLayoutChangeListener(guard);
        handle.rootView.post(() -> {
            Context ctx = handle.rootView.getContext();
            if (ctx != null) {
                boolean enabled = isEnabled(ctx);
                updateFullBleedTopOffset(handle, enabled);
                ensureListClearsDock(handle, enabled);
            }
        });
    }

    /**
     * Pure top-padding calculator for in-place {@code tabRow} under Full-Bleed Floating Glass:
     * keeps the row (whether showing {@link InboxTabDock} OR native {@code Ưu tiên / Khác})
     * strictly below {@code zalo_action_bar} so it never collides with the status bar (Issue #109).
     */
    public static int resolveInPlaceFullBleedPadTop(int origPadTop, int fullBleedTopOverlap) {
        return origPadTop + Math.max(0, fullBleedTopOverlap);
    }

    /**
     * Re-applies Full-Bleed top offsets across all mounted Inbox bars once {@code zalo_action_bar}
     * finishes measuring (called from {@link LiquidGlassNav}).
     */
    public static void refreshFullBleedOffsets() {
        List<BarHandle> snapshot;
        synchronized (LOCK) {
            snapshot = new ArrayList<>();
            for (WeakReference<BarHandle> ref : BARS.values()) {
                BarHandle h = ref == null ? null : ref.get();
                if (h != null && h.rootView != null) snapshot.add(h);
            }
        }
        if (snapshot.isEmpty()) return;
        Handler main = new Handler(Looper.getMainLooper());
        main.post(() -> {
            for (BarHandle handle : snapshot) {
                Context ctx = handle.rootView.getContext();
                if (ctx != null) {
                    boolean enabled = isEnabled(ctx);
                    updateFullBleedTopOffset(handle, enabled);
                    ensureListClearsDock(handle, enabled);
                }
            }
        });
    }

    /**
     * When opt-in Full-Bleed Floating Liquid Glass is enabled, {@code pager} starts at y = 0 behind
     * the floating top {@code zalo_action_bar}. Offset the floating {@link InboxTabDock} (and native
     * {@code Ưu tiên / Khác} row when {@link InboxFilter} is disabled) cleanly below the top capsule
     * so nothing overlaps the status bar and the Search bar always sits on top (Issue #109).
     */
    static void updateFullBleedTopOffset(BarHandle handle, boolean visible) {
        if (handle == null || handle.rootView == null) return;
        Context ctx = handle.rootView.getContext();
        if (ctx == null) return;
        int fullBleedTop = LiquidGlassNav.topOverlapFor(handle.rootView);
        if (handle.inPlaceMode && handle.backup != null) {
            ViewGroup.LayoutParams rlp = handle.backup.tabRow.getLayoutParams();
            if (rlp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) rlp;
                int desiredTopMargin = resolveInPlaceFullBleedPadTop(handle.backup.origTopMargin, fullBleedTop);
                if (mlp.topMargin != desiredTopMargin) {
                    mlp.topMargin = desiredTopMargin;
                    handle.backup.tabRow.setLayoutParams(mlp);
                }
            } else {
                int desiredPadTop = resolveInPlaceFullBleedPadTop(handle.backup.origPadTop, fullBleedTop);
                if (fullBleedTop > 0) {
                    handle.backup.tabRow.setBackground(null);
                }
                if (handle.backup.tabRow.getPaddingTop() != desiredPadTop) {
                    handle.backup.tabRow.setPaddingRelative(
                        handle.backup.tabRow.getPaddingStart(),
                        desiredPadTop,
                        handle.backup.tabRow.getPaddingEnd(),
                        handle.backup.tabRow.getPaddingBottom());
                }
            }
            if (visible && fullBleedTop > 0) {
                handle.dock.setConversationBackdrop(handle.listView, true);
            }
            return;
        }
        if (!visible) {
            if (handle.rootView.getVisibility() != View.GONE) {
                handle.rootView.setVisibility(View.GONE);
            }
        }
        int topOverlap = visible ? fullBleedTop : 0;
        int nativeTabOffset = visible ? findVisibleNativeTabBarHeight(handle.rootView) : 0;
        if (nativeTabOffset > 0 || handle.nativeTabBar == null || handle.nativeTabBar.get() == null) {
            WeakReference<View> beside = tabBarBesideStrip(handle);
            if (beside != null) {
                handle.nativeTabBar = beside;
            }
        }
        int targetMargin = resolveOverlayDockTopMargin(
            visible, topOverlap, nativeTabOffset, ZaloUi.px(ctx, 4), ZaloUi.px(ctx, 2));
        ViewGroup.LayoutParams lp = handle.rootView.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
            if (mlp.topMargin != targetMargin) {
                mlp.topMargin = targetMargin;
                handle.rootView.setLayoutParams(mlp);
            }
        }
        if (topOverlap > 0) {
            handle.dock.setConversationBackdrop(handle.listView, true);
        }
    }

    /**
     * Computes top margin for fallback overlay mode so the floating glass dock ALWAYS clears
     * Zalo's native {@code ZdsTabBar} (Ưu tiên / Khác) even when Full-Bleed mode is OFF (#158).
     */
    static int resolveOverlayDockTopMargin(
            boolean visible, int fullBleedTop, int nativeTabOffset, int fullBleedGapPx, int nativeTabGapPx) {
        if (!visible) return 0;
        int tabH = Math.max(0, nativeTabOffset);
        if (fullBleedTop > 0) {
            return fullBleedTop + tabH + Math.max(0, fullBleedGapPx);
        }
        return tabH > 0 ? tabH + Math.max(0, nativeTabGapPx) : 0;
    }

    /**
     * Measures the height of any visible native {@code ZdsTabBar} (Ưu tiên / Khác) sharing the
     * Messages page when {@link InboxFilter} is mounted in fallback overlay mode so the floating
     * glass dock sits cleanly below it instead of hiding behind it with a 4px rim peeking out (#143).
     */
    private static int findVisibleNativeTabBarHeight(View anchor) {
        if (anchor == null) return 0;
        View cur = anchor;
        for (int up = 0; up < 4 && cur.getParent() instanceof View; up++) {
            cur = (View) cur.getParent();
            View zds = findViewByClassName(cur, ZDS_TAB_BAR_CLASS);
            if (zds != null && isSelfAndAncestorsVisible(zds, cur)) {
                int h = zds.getHeight() > 0 ? zds.getHeight() : zds.getMeasuredHeight();
                if (h > 0) return h;
            }
        }
        return 0;
    }

    private static boolean isSelfAndAncestorsVisible(View view, View stopAt) {
        for (View v = view; v != null; ) {
            if (v.getVisibility() != View.VISIBLE) return false;
            if (v == stopAt || !(v.getParent() instanceof View)) break;
            v = (View) v.getParent();
        }
        return true;
    }

    static void ensureListClearsDock(BarHandle handle, boolean visible) {
        if (handle == null || handle.rootView == null || handle.listView == null || handle.adjustingPadding) return;
        View listView = handle.listView;
        View dockView = handle.rootView;
        // Skip no-op work when hidden and no extra padding was ever applied, and preserve existing
        // padding across transient zero-height transition frames (e.g. returning from Chat, #115).
        if (!visible && handle.appliedExtraTop == 0) return;
        if (visible && (!dockView.isShown() || dockView.getHeight() <= 0 || listView.getHeight() <= 0)) return;
        int dockBottom = 0;
        int listTop = 0;
        if (dockView.getHeight() > 0 && listView.getHeight() > 0) {
            dockView.getLocationInWindow(handle.dockLoc);
            listView.getLocationInWindow(handle.listLoc);
            dockBottom = handle.dockLoc[1] + dockView.getHeight();
            listTop = handle.listLoc[1];
        }
        int curTop = listView.getPaddingTop();
        int gapPx = ZaloUi.px(dockView.getContext(), 4);
        int targetTop = computeRequiredListTopPadding(
            curTop, handle.appliedExtraTop, dockBottom, listTop,
            handle.heightPx, handle.overlayMode, gapPx, visible);
        int baseTop = Math.max(0, curTop - Math.max(0, handle.appliedExtraTop));
        int nextExtra = visible ? Math.max(0, targetTop - baseTop) : 0;

        if (visible && nextExtra > 0 && listView instanceof ViewGroup) {
            ((ViewGroup) listView).setClipToPadding(false);
        }
        handle.adjustingPadding = true;
        try {
            if (curTop != targetTop) {
                listView.setPadding(
                    listView.getPaddingLeft(),
                    targetTop,
                    listView.getPaddingRight(),
                    listView.getPaddingBottom());
            }
            handle.appliedExtraTop = nextExtra;
            // If RecyclerView already laid out row 0 at y=0 before top padding arrived, shift row 0 cleanly below dock
            // via post() so RecyclerView.scrollBy runs outside its layout pass (and works even when R8 obfuscates scrollToPosition).
            if (visible && nextExtra > 0 && listView instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) listView;
                if (vg.getChildCount() > 0 && !listView.canScrollVertically(-1)) {
                    View first = vg.getChildAt(0);
                    if (first != null && first.getTop() < targetTop - 2) {
                        final int wanted = targetTop;
                        listView.post(() -> {
                            if (!listView.isAttachedToWindow() || listView.canScrollVertically(-1)) return;
                            if (((ViewGroup) listView).getChildCount() == 0) return;
                            View topChild = ((ViewGroup) listView).getChildAt(0);
                            if (topChild != null && topChild.getTop() < wanted - 2) {
                                int delta = topChild.getTop() - wanted;
                                try {
                                    listView.scrollBy(0, delta);
                                } catch (RuntimeException ignored) {
                                    try {
                                        listView.getClass().getMethod("scrollToPosition", int.class).invoke(listView, 0);
                                    } catch (ReflectiveOperationException | RuntimeException ignored2) { }
                                }
                            }
                        });
                    }
                }
            }
        } finally {
            handle.adjustingPadding = false;
        }
    }

    /**
     * Replaces Zalo's native {@code ZdsTabBar} in-place inside its {@link LinearLayout} row so
     * there is a single floating iOS 27.3 RC Liquid Glass tab dock right below the floating search bar.
     */
    private static BarHandle tryMountInPlaceOfNativeTabBar(View root, Context context, View listView) {
        View zdsTabBar = findViewByClassName(root, ZDS_TAB_BAR_CLASS);
        if (zdsTabBar == null || !(zdsTabBar.getParent() instanceof View)) return null;
        View nativeSlot = (View) zdsTabBar.getParent();
        if (!(nativeSlot.getParent() instanceof LinearLayout)) return null;
        if (!(nativeSlot.getLayoutParams() instanceof LinearLayout.LayoutParams)) return null;

        LinearLayout tabRow = (LinearLayout) nativeSlot.getParent();
        InboxTabDock dock = createDock(context, listView, false);
        dock.setTag(BAR_TAG);

        LinearLayout.LayoutParams dockLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, InboxTabDock.DOCK_HEIGHT_DP));
        dockLp.gravity = Gravity.BOTTOM;
        int sideMargin = ZaloUi.px(context, InboxTabDock.DOCK_SIDE_MARGIN_DP);
        dockLp.setMarginStart(sideMargin);
        dockLp.setMarginEnd(sideMargin);

        // Save stock geometry so disabling InboxFilter restores native ZdsTabBar cleanly.
        LinearLayout.LayoutParams origSlotLp = (LinearLayout.LayoutParams) nativeSlot.getLayoutParams();
        NativeRowBackup backup = new NativeRowBackup(
            tabRow, nativeSlot, zdsTabBar,
            tabRow.getBackground(), tabRow.getPaddingStart(), tabRow.getPaddingTop(),
            tabRow.getPaddingEnd(), tabRow.getPaddingBottom(),
            origSlotLp.width, origSlotLp.weight, origSlotLp.getMarginStart(), origSlotLp.getMarginEnd());

        // Detect optional native filter funnel sibling inside tabRow and float it onto the left of "Tất cả".
        View filterSibling = findNativeFilterSibling(tabRow, nativeSlot);
        if (filterSibling != null && filterSibling.getLayoutParams() instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams flp = (LinearLayout.LayoutParams) filterSibling.getLayoutParams();
            backup.attachFilterSibling(filterSibling, flp.width, flp.weight, flp.getMarginEnd(), flp.gravity);
        }

        int insertIndex = Math.max(0, tabRow.indexOfChild(nativeSlot) + 1);
        tabRow.addView(dock, insertIndex, dockLp);

        return new BarHandle(dock, dock, listView, ZaloUi.px(context, InboxTabDock.DOCK_HEIGHT_DP),
            false, true, backup);
    }

    private static BarHandle mountFallbackAboveList(Context context, View listView) {
        ViewGroup parent = (ViewGroup) listView.getParent();
        int wrapperHeightPx = ZaloUi.px(context, InboxTabDock.DOCK_HEIGHT_DP + 8);
        boolean overlayMode = !(parent instanceof LinearLayout
            && ((LinearLayout) parent).getOrientation() == LinearLayout.VERTICAL);

        FrameLayout wrapper = new FrameLayout(context);
        wrapper.setTag(BAR_TAG);
        wrapper.setClipChildren(false);
        wrapper.setClipToPadding(false);

        InboxTabDock dock = createDock(context, listView, overlayMode);
        FrameLayout.LayoutParams dockLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, InboxTabDock.DOCK_HEIGHT_DP),
            Gravity.CENTER_VERTICAL);
        int sideMargin = ZaloUi.px(context, InboxTabDock.DOCK_SIDE_MARGIN_DP);
        dockLp.setMarginStart(sideMargin);
        dockLp.setMarginEnd(sideMargin);
        wrapper.addView(dock, dockLp);

        BarHandle handle = new BarHandle(wrapper, dock, listView, wrapperHeightPx, overlayMode, false, null);
        if (!overlayMode) {
            int idx = parent.indexOfChild(listView);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, wrapperHeightPx);
            parent.addView(wrapper, Math.max(0, idx), lp);
        } else {
            handle.baseTopPadding = listView.getPaddingTop();
            ViewGroup.LayoutParams lp;
            if (parent instanceof FrameLayout) {
                FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, wrapperHeightPx);
                flp.gravity = Gravity.TOP;
                lp = flp;
            } else if (parent instanceof RelativeLayout) {
                RelativeLayout.LayoutParams rlp = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, wrapperHeightPx);
                rlp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
                lp = rlp;
            } else {
                lp = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, wrapperHeightPx);
            }
            parent.addView(wrapper, lp);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                wrapper.setElevation(ZaloUi.px(context, 4));
            }
            if (listView instanceof ViewGroup) {
                ((ViewGroup) listView).setClipToPadding(false);
            }
        }
        return handle;
    }

    /**
     * Keeps Zalo's "Ưu tiên | Khác" row in place while the overlay dock is shown under it. When the
     * conversation list is scrolled, Zalo's hide-on-scroll animation ({@code MessagesView.R6/S6})
     * slides the row up by its height with {@code translationY}, with no layout pass. The dock's
     * top margin keeps it under the row as laid out, so the row slid away from above the dock and
     * left a band of the scrolling list between the top bar and the dock. With the dock shown, the
     * row stays put like a header: before each frame, a translation Zalo's animation has left on
     * the row is set back to 0, so the moved row is never drawn. Zalo's own state is untouched,
     * and with the dock hidden (the chips turned off) Zalo slides the row as before.
     */
    private static final class LabelRowPin implements ViewTreeObserver.OnPreDrawListener,
            View.OnAttachStateChangeListener {
        private final BarHandle handle;
        private ViewTreeObserver observer;

        private LabelRowPin(BarHandle handle) {
            this.handle = handle;
        }

        static void install(BarHandle handle) {
            LabelRowPin pin = new LabelRowPin(handle);
            handle.rootView.addOnAttachStateChangeListener(pin);
            if (handle.rootView.isAttachedToWindow()) pin.onViewAttachedToWindow(handle.rootView);
        }

        @Override
        public boolean onPreDraw() {
            try {
                pinLabelRow(handle);
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.INBOX_FILTER_CHIPS, TAG, "label row pin failed", failure);
            }
            return true;
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            ViewTreeObserver current = v.getViewTreeObserver();
            if (current == observer) return;
            stopObserving();
            observer = current;
            current.addOnPreDrawListener(this);
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            stopObserving();
        }

        private void stopObserving() {
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
            observer = null;
        }
    }

    /** Sets Zalo's row back where it is laid out while the overlay dock is shown; see {@link LabelRowPin}. */
    private static void pinLabelRow(BarHandle handle) {
        View strip = handle.rootView;
        if (strip.getVisibility() != View.VISIBLE || !(strip.getParent() instanceof ViewGroup)) return;
        if (syncNativeLabelRowVisibility(handle, true)) {
            updateFullBleedTopOffset(handle, true);
            ensureListClearsDock(handle, true);
            return;
        }
        View bar = handle.nativeTabBar == null ? null : handle.nativeTabBar.get();
        if (bar == null) return;
        View row = childHolding(bar, (ViewGroup) strip.getParent());
        if (row != null && row.getVisibility() == View.VISIBLE && row.getTranslationY() != 0f) {
            row.setTranslationY(0f);
        }
    }

    /**
     * Hides Zalo's native {@code Ưu tiên | Khác} row in overlay mode when the user has turned off
     * both {@link Mode#PRIORITY} and {@link Mode#OTHER} in {@link #showVisibleTabsDialog}, and
     * restores it if either mode is re-enabled or the glass dock is turned off.
     */
    private static boolean syncNativeLabelRowVisibility(BarHandle handle, boolean barVisible) {
        if (handle == null || handle.inPlaceMode || handle.rootView == null) return false;
        Context ctx = handle.rootView.getContext();
        if (ctx == null) return false;

        View bar = handle.nativeTabBar == null ? null : handle.nativeTabBar.get();
        if (bar == null) {
            WeakReference<View> ref = tabBarBesideStrip(handle);
            if (ref != null) {
                handle.nativeTabBar = ref;
                bar = ref.get();
            }
        }
        if (bar == null) return false;

        View row = resolveNativeLabelRowRoot(bar, handle);
        if (row == null) return false;

        Set<Mode> modes = getEffectiveVisibleModes(ctx);
        boolean hideNativePriorityOther = barVisible
            && (isHideNativeTabsEnabled(ctx)
                || (!modes.contains(Mode.PRIORITY) && !modes.contains(Mode.OTHER)));
        if (hideNativePriorityOther) {
            boolean changed = false;
            if (row.getVisibility() != View.GONE) {
                row.setTag(TAG_HIDDEN_NATIVE_LABEL_ROW, Boolean.TRUE);
                row.setVisibility(View.GONE);
                changed = true;
            }
            if (bar != row && bar.getVisibility() != View.GONE) {
                bar.setTag(TAG_HIDDEN_NATIVE_LABEL_ROW, Boolean.TRUE);
                bar.setVisibility(View.GONE);
                changed = true;
            }
            return changed;
        }
        boolean restored = false;
        if (Boolean.TRUE.equals(row.getTag(TAG_HIDDEN_NATIVE_LABEL_ROW))) {
            row.setTag(TAG_HIDDEN_NATIVE_LABEL_ROW, null);
            if (row.getVisibility() == View.GONE) {
                row.setVisibility(View.VISIBLE);
                restored = true;
            }
        }
        if (bar != row && Boolean.TRUE.equals(bar.getTag(TAG_HIDDEN_NATIVE_LABEL_ROW))) {
            bar.setTag(TAG_HIDDEN_NATIVE_LABEL_ROW, null);
            if (bar.getVisibility() == View.GONE) {
                bar.setVisibility(View.VISIBLE);
                restored = true;
            }
        }
        return restored;
    }

    /** The child of {@code parent} that holds {@code view}, or null when {@code view} is not inside it. */
    private static View childHolding(View view, ViewGroup parent) {
        for (View v = view; ; ) {
            ViewParent up = v.getParent();
            if (up == parent) return v;
            if (!(up instanceof View)) return null;
            v = (View) up;
        }
    }

    /**
     * Zalo's {@code ZdsTabBar} in a sibling of the overlay strip (the row inflated from
     * {@code stub_conversation_label_tab}). Looked up when the strip's margin is set, so the pin
     * reads only that reference before each frame. The conversation list is not searched.
     */
    private static WeakReference<View> tabBarBesideStrip(BarHandle handle) {
        if (handle == null || handle.rootView == null) return null;
        View cur = handle.rootView;
        for (int up = 0; up < 5 && cur.getParent() instanceof ViewGroup; up++) {
            ViewGroup parent = (ViewGroup) cur.getParent();
            for (int i = 0; i < parent.getChildCount(); i++) {
                View child = parent.getChildAt(i);
                if (child == cur || child == handle.rootView || child == handle.listView) continue;
                View hit = findViewByClassName(child, ZDS_TAB_BAR_CLASS);
                if (hit != null) return new WeakReference<>(hit);
            }
            cur = parent;
        }
        return null;
    }

    /**
     * Returns the highest ancestor of {@code bar} that does not contain {@code rootView} or
     * {@code listView}, so hiding it collapses the entire native {@code Ưu tiên | Khác} row
     * regardless of how many wrapper containers Zalo places around {@code ZdsTabBar}.
     */
    private static View resolveNativeLabelRowRoot(View bar, BarHandle handle) {
        if (bar == null || handle == null) return null;
        View candidate = bar;
        for (View v = bar; v.getParent() instanceof ViewGroup; ) {
            ViewGroup parent = (ViewGroup) v.getParent();
            if (containsDescendant(parent, handle.rootView) || containsDescendant(parent, handle.listView)) {
                return candidate;
            }
            candidate = parent;
            v = parent;
        }
        return candidate;
    }

    private static boolean containsDescendant(ViewGroup ancestor, View target) {
        if (ancestor == null || target == null) return false;
        if (ancestor == target) return true;
        for (ViewParent p = target.getParent(); p != null; p = p.getParent()) {
            if (p == ancestor) return true;
        }
        return false;
    }

    private static InboxTabDock createDock(Context context, View listView, boolean alwaysSample) {
        InboxTabDock dock = new InboxTabDock(context, new InboxTabDock.Callbacks() {
            @Override
            public void onSelectAll() {
                setActiveMode(Mode.ALL);
            }

            @Override
            public void onSelectMode(Mode mode) {
                setActiveMode(mode);
            }

            @Override
            public void onSelectCustomTag(ChatTags.Tag tag, View tabView, boolean alreadySelected) {
                if (tag == null) return;
                if (alreadySelected) {
                    boolean dark = ZaloUi.isDarkMode(tabView.getContext(), tabView);
                    boolean vi = ZaloEnv.isVietnamese(Patch.INBOX_FILTER_CHIPS, tabView.getContext());
                    ChatTags.showColorPopover(tabView, tag.id, dark, vi, () -> refreshAllBars(false));
                } else {
                    selectTagId(tag.id);
                }
            }

            @Override
            public void onLongPressTab(String initialTagId) {
                boolean dark = ZaloUi.isDarkMode(context);
                boolean vi = ZaloEnv.isVietnamese(Patch.INBOX_FILTER_CHIPS, context);
                ChatTags.showInlineTabEditor(context, initialTagId, dark, vi, () -> refreshAllBars(false));
            }

            @Override
            public void onQuickAddTab() {
                boolean vi = ZaloEnv.isVietnamese(Patch.INBOX_FILTER_CHIPS, context);
                ChatTags.Tag created = ChatTags.createQuickTag(context, vi);
                if (created != null) {
                    pendingScrollTagId = created.id;
                    refreshAllBars(false);
                } else {
                    Toast.makeText(context,
                        vi ? "\u0110\u00e3 \u0111\u1ea1t t\u1ed1i \u0111a " + ChatTags.MAX_TAGS + " tab t\u00f9y ch\u1ec9nh"
                           : "Maximum " + ChatTags.MAX_TAGS + " custom tabs reached",
                        Toast.LENGTH_SHORT).show();
                }
            }
        });
        dock.setConversationBackdrop(listView, alwaysSample);
        return dock;
    }

    public static void refreshAllBars(boolean scrollToTop) {
        List<BarHandle> snapshot = new ArrayList<>();
        synchronized (LOCK) {
            for (WeakReference<BarHandle> ref : BARS.values()) {
                BarHandle h = ref != null ? ref.get() : null;
                if (h != null) snapshot.add(h);
            }
        }
        if (snapshot.isEmpty()) return;
        Handler main = new Handler(Looper.getMainLooper());
        main.post(() -> {
            for (BarHandle handle : snapshot) {
                Context context = handle.rootView.getContext();
                applyBarState(handle, isEnabled(context));
                if (handle.listView != null) {
                    InboxSwipeTouchController ctrl;
                    synchronized (LOCK) {
                        ctrl = SWIPE_INSTALLED.get(handle.listView);
                    }
                    if (ctrl != null) {
                        bindSiblingEmptyViews(handle.listView, ctrl);
                    }
                }
                if (scrollToTop && handle.listView != null) {
                    try {
                        handle.listView.getClass().getMethod("scrollToPosition", int.class)
                            .invoke(handle.listView, 0);
                    } catch (ReflectiveOperationException | RuntimeException ignored) { }
                }
            }
        });
    }

    private static void applyBarState(BarHandle handle, boolean visible) {
        try {
            handle.rootView.setVisibility(visible ? View.VISIBLE : View.GONE);
            if (handle.inPlaceMode && handle.backup != null) {
                applyInPlaceRowState(handle, visible);
            } else {
                syncNativeLabelRowVisibility(handle, visible);
            }
            updateFullBleedTopOffset(handle, visible);
            ensureListClearsDock(handle, visible);
            if (!visible) return;

            Context context = handle.rootView.getContext();
            boolean dark = ZaloUi.isDarkMode(context, handle.rootView);
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.INBOX_FILTER_CHIPS, context);
            boolean glassOn = isGlassBarEnabled(context);
            boolean softBlur = ChatScreenGlass.isSoftBlurEnabled(context);
            boolean showCounts = isShowCountsEnabled(context);
            boolean tagsEnabled = ChatTags.isEnabled(context);
            List<ChatTags.Tag> tags = tagsEnabled ? ChatTags.getTags(context) : Collections.emptyList();
            Set<Mode> visibleModes = getEffectiveVisibleModes(context);
            String scrollTarget = pendingScrollTagId;
            pendingScrollTagId = null;

            handle.dock.renderState(
                dark, vietnamese, glassOn, softBlur, showCounts, tagsEnabled,
                tags, visibleModes, activeMode, tagsEnabled ? activeTagId : null, lastCounts, scrollTarget);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.INBOX_FILTER_CHIPS, TAG, "applyBarState failed", failure);
        }
    }

    private static void applyInPlaceRowState(BarHandle handle, boolean active) {
        NativeRowBackup b = handle.backup;
        Context ctx = handle.rootView.getContext();
        LinearLayout.LayoutParams slotLp = (LinearLayout.LayoutParams) b.nativeSlot.getLayoutParams();
        if (active) {
            if (isGlassBarEnabled(ctx)) {
                b.tabRow.setBackground(null);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    b.tabRow.setForeground(null);
                }
            }
            b.tabRow.setClipChildren(false);
            b.tabRow.setClipToPadding(false);
            b.tabRow.setPaddingRelative(0, b.origPadTop, 0, 0);

            if (slotLp.width != 0 || slotLp.weight != 0f) {
                slotLp.width = 0;
                slotLp.weight = 0f;
                slotLp.setMarginStart(0);
                slotLp.setMarginEnd(0);
                b.nativeSlot.setLayoutParams(slotLp);
            }
            if (b.zdsTabBar.getVisibility() != View.INVISIBLE) {
                b.zdsTabBar.setVisibility(View.INVISIBLE);
            }
            if (b.filterSibling != null && b.filterSibling.getVisibility() == View.VISIBLE) {
                floatNativeFilter(b, handle.dock, ctx);
                handle.dock.setNativeFilterFloated(true);
            } else {
                handle.dock.setNativeFilterFloated(false);
            }
        } else {
            int fullBleedTop = LiquidGlassNav.topOverlapFor(handle.rootView);
            b.tabRow.setBackground(b.origRowBg);
            ViewGroup.LayoutParams rlp = b.tabRow.getLayoutParams();
            if (rlp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) rlp;
                int desiredTopMargin = resolveInPlaceFullBleedPadTop(b.origTopMargin, fullBleedTop);
                if (mlp.topMargin != desiredTopMargin) {
                    mlp.topMargin = desiredTopMargin;
                    b.tabRow.setLayoutParams(mlp);
                }
                b.tabRow.setPaddingRelative(b.origPadStart, b.origPadTop, b.origPadEnd, b.origPadBottom);
            } else {
                if (fullBleedTop > 0) b.tabRow.setBackground(null);
                b.tabRow.setPaddingRelative(
                    b.origPadStart,
                    resolveInPlaceFullBleedPadTop(b.origPadTop, fullBleedTop),
                    b.origPadEnd,
                    b.origPadBottom);
            }
            slotLp.width = b.origSlotWidth;
            slotLp.weight = b.origSlotWeight;
            slotLp.setMarginStart(b.origSlotMarginStart);
            slotLp.setMarginEnd(b.origSlotMarginEnd);
            b.nativeSlot.setLayoutParams(slotLp);
            b.zdsTabBar.setVisibility(View.VISIBLE);
            if (b.filterSibling != null && b.filterSibling.getLayoutParams() instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams flp = (LinearLayout.LayoutParams) b.filterSibling.getLayoutParams();
                flp.width = b.origFilterWidth;
                flp.weight = b.origFilterWeight;
                flp.setMarginEnd(b.origFilterMarginEnd);
                flp.gravity = b.origFilterGravity;
                b.filterSibling.setLayoutParams(flp);
                b.filterSibling.setTranslationX(0f);
                if (Build.VERSION.SDK_INT >= 21) b.filterSibling.setTranslationZ(0f);
            }
        }
    }

    private static void floatNativeFilter(NativeRowBackup b, InboxTabDock dock, Context ctx) {
        View sibling = b.filterSibling;
        if (sibling == null || !(sibling.getLayoutParams() instanceof LinearLayout.LayoutParams)) return;
        int w = ZaloUi.px(ctx, 42);
        LinearLayout.LayoutParams flp = (LinearLayout.LayoutParams) sibling.getLayoutParams();
        if (flp.width != w || flp.getMarginEnd() != -w || flp.weight != 0f) {
            flp.width = w;
            flp.weight = 0f;
            flp.setMarginEnd(-w);
            flp.gravity = Gravity.CENTER_VERTICAL;
            sibling.setLayoutParams(flp);
        }
        if (Build.VERSION.SDK_INT >= 21) {
            sibling.setTranslationZ(ZaloUi.px(ctx, 2));
        }
        clearSiblingRipples(sibling);
        if (!b.filterAlignedBound) {
            b.filterAlignedBound = true;
            Runnable align = () -> {
                if (dock.getVisibility() != View.VISIBLE || !sibling.isShown()) return;
                float tx = dock.getLeft() - sibling.getLeft();
                if (Math.abs(sibling.getTranslationX() - tx) >= 0.5f) {
                    sibling.setTranslationX(tx);
                }
            };
            sibling.addOnLayoutChangeListener((v, l, t, r, bot, ol, ot, or, ob) -> align.run());
            dock.addOnLayoutChangeListener((v, l, t, r, bot, ol, ot, or, ob) -> align.run());
            dock.post(align);
        }
    }

    private static void clearSiblingRipples(View view) {
        Drawable bg = view.getBackground();
        if (bg instanceof RippleDrawable) {
            ((RippleDrawable) bg).setColor(ColorStateList.valueOf(0));
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                clearSiblingRipples(vg.getChildAt(i));
            }
        }
    }

    private static View findNativeFilterSibling(LinearLayout tabRow, View nativeSlot) {
        for (int i = 0; i < tabRow.getChildCount(); i++) {
            View child = tabRow.getChildAt(i);
            if (child == nativeSlot || child instanceof InboxTabDock) continue;
            if (child instanceof LinearLayout
                    && child.getVisibility() == View.VISIBLE
                    && ((ViewGroup) child).getChildCount() > 0) {
                return child;
            }
        }
        return null;
    }

    private static View findViewByClassName(View node, String className) {
        if (node == null) return null;
        if (className.equals(node.getClass().getName())) return node;
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View hit = findViewByClassName(vg.getChildAt(i), className);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static boolean isConversationRow(Object item) {
        String bound = bakedFilterRowType();
        Class<?> cls = ZaloReflectCache.findClass(item.getClass().getClassLoader(),
                bound.isEmpty() ? LEGACY_FILTER_ROW_TYPE : bound);
        return cls != null && cls.isInstance(item);
    }

    /** Only classify structurally bound conversation rows, never stock placeholder rows. */
    public static String boundConversationId(Object item) {
        if (item == null || bakedFilterRowType().isEmpty() || bakedFilterRowId().isEmpty()) return null;
        try {
            if (!isConversationRow(item)) return null;
            Object conversation = conversationOf(item);
            return conversation == null ? null : conversationUid(item, conversation);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return null;
        }
    }

    private static Object conversationOf(Object item) throws ReflectiveOperationException {
        String bound = bakedFilterRowModel();
        String name = bound.isEmpty() ? "f" : bound;
        Field field = ZaloReflectCache.findPublicField(item.getClass(), name);
        if (field == null) throw new NoSuchFieldException(name);
        return field.get(item);
    }

    private static String conversationUid(Object item, Object conv) throws ReflectiveOperationException {
        String getter = bakedFilterRowId();
        if (!getter.isEmpty()) {
            Method method = ZaloReflectCache.findPublicMethod(item.getClass(), getter);
            if (method == null || method.getReturnType() != String.class) return null;
            return (String) method.invoke(item);
        }
        Field field = ZaloReflectCache.findPublicField(conv.getClass(), "b");
        if (field == null) throw new NoSuchFieldException("b");
        Object value = field.get(conv);
        return value instanceof String ? (String) value : null;
    }

    private static boolean isUnread(Object item) {
        try {
            Method m = ZaloReflectCache.findPublicMethod(item.getClass(), "h");
            if (m != null && Boolean.TRUE.equals(m.invoke(item))) return true;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        try {
            Field f = ZaloReflectCache.findPublicField(item.getClass(), "h");
            return f != null && f.getBoolean(item);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    private static boolean isStranger(Object conv) {
        try {
            Method m = ZaloReflectCache.findPublicMethod(conv.getClass(), "u0");
            return m != null && Boolean.TRUE.equals(m.invoke(conv));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    private static Object resolvePinStore(ClassLoader loader) {
        if (pinStoreLookupFailed) return null;
        Object cur = cachedPinStore;
        if (cur != null) return cur;
        try {
            Class<?> storeCls = ZaloReflectCache.findClass(loader, "vfj");
            Field compField = ZaloReflectCache.findPublicField(storeCls, "Companion");
            Object companion = compField == null ? null : compField.get(null);
            Method getStore = companion == null ? null : ZaloReflectCache.findPublicMethod(companion.getClass(), "a");
            Object store = getStore == null ? null : getStore.invoke(companion);
            if (store != null) {
                pinStoreLookupMethod = ZaloReflectCache.findPublicMethod(store.getClass(), "c", String.class);
                cachedPinStore = store;
            }
            return store;
        } catch (Throwable ignored) {
            pinStoreLookupFailed = true;
            return null;
        }
    }

    private static boolean isRowPinned(Object item, String uid, Object pinStore) {
        if (item == null) return false;
        try {
            Field f = ZaloReflectCache.findPublicField(item.getClass(), "e");
            if (f != null && f.getType() == boolean.class && f.getBoolean(item)) return true;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        try {
            Method m = ZaloReflectCache.findPublicMethod(item.getClass(), "r");
            if (m != null && Boolean.TRUE.equals(m.invoke(item))) return true;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        if (pinStore != null && pinStoreLookupMethod != null && uid != null && !uid.isEmpty()) {
            try {
                return Boolean.TRUE.equals(pinStoreLookupMethod.invoke(pinStore, uid));
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        }
        return false;
    }

    private static long readRowTimestamp(Object conv) {
        if (conv == null) return 0L;
        try {
            Field f = convTimestampField;
            if (f != null && f.getDeclaringClass().isInstance(conv)) {
                return f.getLong(conv);
            }
            for (String candidate : new String[] { "lastMessageTime", "timestamp", "time", "g", "j", "k" }) {
                Field field = ZaloReflectCache.findPublicField(conv.getClass(), candidate);
                if (field != null && field.getType() == long.class) {
                    long v = field.getLong(conv);
                    if (v > 1_000_000_000_000L) {
                        convTimestampField = field;
                        return v;
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        return 0L;
    }

    private static final class NativeRowBackup {
        final LinearLayout tabRow;
        final View nativeSlot;
        final View zdsTabBar;
        final Drawable origRowBg;
        final int origPadStart;
        final int origPadTop;
        final int origPadEnd;
        final int origPadBottom;
        final int origTopMargin;
        final int origSlotWidth;
        final float origSlotWeight;
        final int origSlotMarginStart;
        final int origSlotMarginEnd;
        View filterSibling;
        int origFilterWidth;
        float origFilterWeight;
        int origFilterMarginEnd;
        int origFilterGravity;
        boolean filterAlignedBound;

        NativeRowBackup(LinearLayout tabRow, View nativeSlot, View zdsTabBar,
                Drawable origRowBg, int origPadStart, int origPadTop, int origPadEnd, int origPadBottom,
                int origSlotWidth, float origSlotWeight, int origSlotMarginStart, int origSlotMarginEnd) {
            this.tabRow = tabRow;
            this.nativeSlot = nativeSlot;
            this.zdsTabBar = zdsTabBar;
            this.origRowBg = origRowBg;
            this.origPadStart = origPadStart;
            this.origPadTop = origPadTop;
            this.origPadEnd = origPadEnd;
            this.origPadBottom = origPadBottom;
            ViewGroup.LayoutParams rlp = tabRow != null ? tabRow.getLayoutParams() : null;
            this.origTopMargin = rlp instanceof ViewGroup.MarginLayoutParams
                ? ((ViewGroup.MarginLayoutParams) rlp).topMargin : 0;
            this.origSlotWidth = origSlotWidth;
            this.origSlotWeight = origSlotWeight;
            this.origSlotMarginStart = origSlotMarginStart;
            this.origSlotMarginEnd = origSlotMarginEnd;
        }

        void attachFilterSibling(View sibling, int width, float weight, int marginEnd, int gravity) {
            this.filterSibling = sibling;
            this.origFilterWidth = width;
            this.origFilterWeight = weight;
            this.origFilterMarginEnd = marginEnd;
            this.origFilterGravity = gravity;
        }
    }

    private static final class BarHandle {
        final View rootView;
        final InboxTabDock dock;
        final View listView;
        final int heightPx;
        final boolean overlayMode;
        final boolean inPlaceMode;
        final NativeRowBackup backup;
        final int[] dockLoc = new int[2];
        final int[] listLoc = new int[2];
        int baseTopPadding;
        int appliedExtraTop;
        boolean adjustingPadding;
        /** Zalo's {@code ZdsTabBar} next to the overlay strip, once Zalo has built its row. */
        WeakReference<View> nativeTabBar;

        BarHandle(View rootView, InboxTabDock dock, View listView, int heightPx,
                boolean overlayMode, boolean inPlaceMode, NativeRowBackup backup) {
            this.rootView = rootView;
            this.dock = dock;
            this.listView = listView;
            this.heightPx = heightPx;
            this.overlayMode = overlayMode;
            this.inPlaceMode = inPlaceMode;
            this.backup = backup;
        }
    }

    // ==================== horizontal swipe on conversation list -> switch inbox tabs ====================

    static boolean attachSwipeTabSwitcher(View listView) {
        if (listView == null) return false;
        synchronized (LOCK) {
            InboxSwipeTouchController existing = SWIPE_INSTALLED.get(listView);
            if (existing != null) {
                bindSiblingEmptyViews(listView, existing);
                return true;
            }
        }
        InboxSwipeTouchController controller = new InboxSwipeTouchController(listView);
        boolean bridgeOk = RecyclerTouchBridge.attach(listView, controller);
        // Keep RecyclerView clickable so empty/short classifier tabs still receive ACTION_DOWN/MOVE
        // instead of dropping touches straight through to the outer MainTab dock ViewPager.
        listView.setClickable(true);
        // CRITICAL: On empty tabs or empty space below the last chat row, Android ViewGroup has
        // mFirstTouchTarget == null, so ViewGroup.dispatchTouchEvent NEVER calls
        // RecyclerView.onInterceptTouchEvent(ACTION_MOVE) — it routes ACTION_MOVE straight to
        // onTouchEvent / OnTouchListener. Hooking OnTouchListener on BOTH listView AND its sibling
        // empty_view + ScrollView guarantees bidirectional swipes work on EVERY tab (populated OR empty)!
        listView.setOnTouchListener((v, ev) -> controller.onRecyclerTouchFallback(v, ev));
        int boundSiblings = bindSiblingEmptyViews(listView, controller);
        ZaxorLog.i(Patch.INBOX_FILTER_CHIPS, TAG,
            "swipe switcher attached bridge=" + bridgeOk + " siblings=" + boundSiblings);
        synchronized (LOCK) {
            SWIPE_INSTALLED.put(listView, controller);
        }
        listView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { }
            @Override public void onViewDetachedFromWindow(View v) {
                controller.resetImmediate();
            }
        });
        return true;
    }

    /**
     * Structurally discovers {@code RecyclerView.OnItemTouchListener} & {@code addOnItemTouchListener}
     * without hardcoding R8-obfuscated names, confirming registration via list-field containment.
     */
    private static final class RecyclerTouchBridge {
        final Class<?> rvClass;
        final Class<?> listenerInterface;
        final Method addMethod;
        final Method interceptMethod;
        final Method touchMethod;
        final Method disallowMethod;

        RecyclerTouchBridge(Class<?> rvClass, Class<?> listenerInterface, Method addMethod,
                Method interceptMethod, Method touchMethod, Method disallowMethod) {
            this.rvClass = rvClass;
            this.listenerInterface = listenerInterface;
            this.addMethod = addMethod;
            this.interceptMethod = interceptMethod;
            this.touchMethod = touchMethod;
            this.disallowMethod = disallowMethod;
        }

        static boolean attach(View listView, InboxSwipeTouchController controller) {
            try {
                Class<?> rvClass = findRecyclerViewClass(listView.getClass());
                if (rvClass == null) return false;

                RecyclerTouchBridge cached = cachedTouchBridge;
                if (cached != null && cached.rvClass == rvClass) {
                    Object proxy = cached.newProxy(controller);
                    cached.addMethod.invoke(listView, proxy);
                    return true;
                }

                List<Method> candidates = new ArrayList<>();
                Class<?> listenerIface = null;
                Method interceptM = null;
                Method touchM = null;
                Method disallowM = null;

                for (Method m : rvClass.getMethods()) {
                    if (m.getReturnType() != void.class) continue;
                    Class<?>[] params = m.getParameterTypes();
                    if (params.length != 1 || !params[0].isInterface()) continue;
                    Class<?> iface = params[0];
                    Method[] ifaceMethods = iface.getMethods();
                    if (ifaceMethods.length != 3) continue;
                    Method candIntercept = null;
                    Method candTouch = null;
                    Method candDisallow = null;
                    for (Method im : ifaceMethods) {
                        Class<?>[] ip = im.getParameterTypes();
                        if (im.getReturnType() == boolean.class && ip.length == 2
                                && ip[0].isAssignableFrom(rvClass) && ip[1] == MotionEvent.class) {
                            candIntercept = im;
                        } else if (im.getReturnType() == void.class && ip.length == 2
                                && ip[0].isAssignableFrom(rvClass) && ip[1] == MotionEvent.class) {
                            candTouch = im;
                        } else if (im.getReturnType() == void.class && ip.length == 1
                                && ip[0] == boolean.class) {
                            candDisallow = im;
                        }
                    }
                    if (candIntercept != null && candTouch != null && candDisallow != null) {
                        if (listenerIface == null) {
                            listenerIface = iface;
                            interceptM = candIntercept;
                            touchM = candTouch;
                            disallowM = candDisallow;
                        }
                        if (iface == listenerIface) {
                            candidates.add(m);
                        }
                    }
                }
                if (listenerIface == null || candidates.isEmpty()) return false;

                // Prefer unobfuscated addOnItemTouchListener when present.
                for (Method m : candidates) {
                    if ("addOnItemTouchListener".equals(m.getName())) {
                        RecyclerTouchBridge bridge = new RecyclerTouchBridge(
                            rvClass, listenerIface, m, interceptM, touchM, disallowM);
                        Object proxy = bridge.newProxy(controller);
                        m.invoke(listView, proxy);
                        cachedTouchBridge = bridge;
                        return true;
                    }
                }

                // Obfuscated R8 build: probe candidate (OnItemTouchListener)->void methods
                // (add vs remove) and verify the proxy landed inside one of RecyclerView's List fields.
                List<Field> listFields = collectListFields(rvClass);
                RecyclerTouchBridge probeBridge = new RecyclerTouchBridge(
                    rvClass, listenerIface, candidates.get(0), interceptM, touchM, disallowM);
                Object proxy = probeBridge.newProxy(controller);
                for (Method m : candidates) {
                    m.invoke(listView, proxy);
                    if (containsIdentity(listView, listFields, proxy)) {
                        cachedTouchBridge = new RecyclerTouchBridge(
                            rvClass, listenerIface, m, interceptM, touchM, disallowM);
                        return true;
                    }
                }
                return false;
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.INBOX_FILTER_CHIPS, TAG, "swipe listener attach failed", failure);
                return false;
            }
        }

        private Object newProxy(InboxSwipeTouchController controller) {
            InvocationHandler handler = (proxy, method, args) -> {
                if (method.getDeclaringClass() == Object.class) {
                    String name = method.getName();
                    if ("equals".equals(name)) return proxy == (args != null && args.length > 0 ? args[0] : null);
                    if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                    if ("toString".equals(name)) return "InboxSwipeTouchListener";
                }
                if (method.equals(interceptMethod)) {
                    View rv = args != null && args.length > 0 && args[0] instanceof View ? (View) args[0] : null;
                    MotionEvent ev = args != null && args.length > 1 && args[1] instanceof MotionEvent ? (MotionEvent) args[1] : null;
                    return controller.onInterceptTouchEvent(rv, ev);
                }
                if (method.equals(touchMethod)) {
                    View rv = args != null && args.length > 0 && args[0] instanceof View ? (View) args[0] : null;
                    MotionEvent ev = args != null && args.length > 1 && args[1] instanceof MotionEvent ? (MotionEvent) args[1] : null;
                    controller.onTouchEvent(rv, ev);
                    return null;
                }
                if (method.equals(disallowMethod)) {
                    boolean disallow = args != null && args.length > 0 && Boolean.TRUE.equals(args[0]);
                    controller.onRequestDisallowInterceptTouchEvent(disallow);
                    return null;
                }
                return null;
            };
            return Proxy.newProxyInstance(listenerInterface.getClassLoader(),
                new Class<?>[] { listenerInterface }, handler);
        }

        private static Class<?> findRecyclerViewClass(Class<?> start) {
            Class<?> fallback = null;
            for (Class<?> c = start; c != null && c != View.class && c != Object.class; c = c.getSuperclass()) {
                if ("androidx.recyclerview.widget.RecyclerView".equals(c.getName())) return c;
                if (fallback == null && c.getSimpleName().contains("RecyclerView")) fallback = c;
            }
            return fallback != null ? fallback : start;
        }

        private static List<Field> collectListFields(Class<?> rvClass) {
            List<Field> out = new ArrayList<>();
            for (Field f : rvClass.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                if (List.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    out.add(f);
                }
            }
            return out;
        }

        private static boolean containsIdentity(Object target, List<Field> fields, Object needle) {
            for (Field f : fields) {
                try {
                    Object val = f.get(target);
                    if (val instanceof List) {
                        List<?> list = (List<?>) val;
                        for (int i = 0; i < list.size(); i++) {
                            if (list.get(i) == needle) return true;
                        }
                    }
                } catch (IllegalAccessException | RuntimeException ignored) { }
            }
            return false;
        }
    }

    /**
     * Intercepts horizontal swipes on {@code recycler_view_msgList} to switch between active
     * {@link InboxFilter} tabs while preventing Zalo's main {@code ViewPager} from switching
     * bottom dock tabs (Tin nhắn -> Danh bạ). Preserves vertical scrolling, pull-to-refresh,
     * row taps/long-presses, and horizontal child carousels (e.g. Stories).
     */
    private static final class InboxSwipeTouchController {
        private final WeakReference<View> listRef;
        private final int touchSlop;
        private final int minFlingVelocity;
        private final int maxFlingVelocity;
        private final float distanceThresholdPx;
        private final float maxDragOffsetPx;
        private final float entrySlidePx;

        private WeakReference<ViewParent> pagerRef;
        private VelocityTracker velocityTracker;
        private int activePointerId = MotionEvent.INVALID_POINTER_ID;
        private float downX;
        private float downY;
        private float lastX;
        private float lastY;
        private boolean tracking;
        private boolean lockedVertical;
        private boolean lockedChild;
        private boolean swiping;

        InboxSwipeTouchController(View listView) {
            this.listRef = new WeakReference<>(listView);
            Context ctx = listView.getContext();
            ViewConfiguration vc = ViewConfiguration.get(ctx);
            float density = ctx.getResources().getDisplayMetrics().density;
            this.touchSlop = Math.max(8, vc.getScaledTouchSlop());
            this.minFlingVelocity = vc.getScaledMinimumFlingVelocity();
            this.maxFlingVelocity = vc.getScaledMaximumFlingVelocity();
            this.distanceThresholdPx = 52f * density;
            this.maxDragOffsetPx = 28f * density;
            this.entrySlidePx = 14f * density;
        }

        boolean onInterceptTouchEvent(View rv, MotionEvent ev) {
            if (rv == null || ev == null) return false;
            Context ctx = rv.getContext();
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                resetGesture(rv, false);
                if (!isSwipeTabsEnabled(ctx) || currentTabOrder(ctx).size() <= 1) {
                    return false;
                }
                activePointerId = ev.getPointerId(0);
                downX = lastX = ev.getRawX();
                downY = lastY = ev.getRawY();
                tracking = true;
                velocityTracker = VelocityTracker.obtain();
                velocityTracker.addMovement(ev);
                // Block ALL ancestor ViewPagers (both inner Messages pager AND outer MainTab bottom dock)
                // on ACTION_DOWN so horizontal classifier swipes work across every tab in both directions.
                setAllAncestorPagersDisallow(rv, true);
                return false;
            }
            if (!tracking) return false;
            if (action == MotionEvent.ACTION_POINTER_DOWN) {
                lockedVertical = true;
                return false;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                resetGesture(rv, true);
                return false;
            }
            if (action != MotionEvent.ACTION_MOVE) return false;
            if (lockedVertical || lockedChild) return false;

            if (velocityTracker != null) velocityTracker.addMovement(ev);
            int idx = ev.findPointerIndex(activePointerId);
            if (idx < 0) idx = 0;
            lastX = ev.getRawX();
            lastY = ev.getRawY();
            float dx = lastX - downX;
            float dy = lastY - downY;
            float absDx = Math.abs(dx);
            float absDy = Math.abs(dy);

            if (absDy > touchSlop && absDy >= absDx) {
                lockedVertical = true;
                return false;
            }
            if (absDx > touchSlop && absDx > absDy * 1.15f) {
                int dir = dx < 0f ? 1 : -1;
                boolean canStep = canStepActiveTab(ctx, dir);
                if (!canStep) {
                    // User is already at the first or last classifier tab and swiping outward:
                    // release ancestor ViewPagers cleanly so the outer bottom dock can switch tabs.
                    setAllAncestorPagersDisallow(rv, false);
                    tracking = false;
                    return false;
                }
                if (rv instanceof ViewGroup && canChildScrollHorizontally((ViewGroup) rv, dx, downX, downY)) {
                    lockedChild = true;
                    return false;
                }
                swiping = true;
                setAllAncestorPagersDisallow(rv, true);
                ViewParent parent = rv.getParent();
                if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                return true;
            }
            return false;
        }

        void onTouchEvent(View rv, MotionEvent ev) {
            if (rv == null || ev == null || !swiping) return;
            Context ctx = rv.getContext();
            if (velocityTracker != null) velocityTracker.addMovement(ev);
            int action = ev.getActionMasked();
            int idx = ev.findPointerIndex(activePointerId);
            if (idx < 0) idx = 0;

            switch (action) {
                case MotionEvent.ACTION_MOVE: {
                    lastX = ev.getRawX();
                    lastY = ev.getRawY();
                    float dx = lastX - downX;
                    int dir = dx < 0f ? 1 : -1;
                    boolean canStep = canStepActiveTab(ctx, dir);
                    rv.animate().cancel();
                    rv.setTranslationX(computeDampedSwipeOffset(dx, canStep, maxDragOffsetPx));
                    break;
                }
                case MotionEvent.ACTION_UP: {
                    lastX = ev.getRawX();
                    lastY = ev.getRawY();
                    float dx = lastX - downX;
                    float dy = lastY - downY;
                    float vx = 0f;
                    if (velocityTracker != null) {
                        velocityTracker.computeCurrentVelocity(1000, maxFlingVelocity);
                        vx = velocityTracker.getXVelocity(activePointerId);
                    }
                    float distThresh = rv.getWidth() > 0
                        ? Math.min(distanceThresholdPx, rv.getWidth() * 0.16f)
                        : distanceThresholdPx;
                    int delta = computeSwipeDirection(
                        dx, dy, vx, touchSlop, distThresh, Math.max(minFlingVelocity * 2f, 450f));
                    boolean switched = delta != 0 && stepActiveTab(ctx, delta);
                    resetGesture(rv, false);
                    if (switched) {
                        try { rv.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) { }
                        animateSettle(rv, delta * entrySlidePx);
                    } else {
                        animateSettle(rv, rv.getTranslationX());
                    }
                    break;
                }
                case MotionEvent.ACTION_CANCEL:
                    resetGesture(rv, true);
                    break;
                default:
                    break;
            }
        }

        void onRequestDisallowInterceptTouchEvent(boolean disallow) {
            if (disallow) {
                // A child inside RecyclerView requested disallow-intercept: pause our own tracking
                // WITHOUT calling setAllAncestorPagersDisallow(rv, false), so the outer MainTab
                // ViewPager never steals the gesture mid-swipe!
                tracking = false;
                swiping = false;
                activePointerId = MotionEvent.INVALID_POINTER_ID;
                if (velocityTracker != null) {
                    velocityTracker.recycle();
                    velocityTracker = null;
                }
            }
        }

        /**
         * Touch fallback for non-interactive empty-state views (already filtered by
         * {@link #isInteractiveOrTabView}): claims {@code ACTION_DOWN} when tab swiping is active
         * so Android continues delivering {@code ACTION_MOVE} and {@code ACTION_UP} on empty tabs.
         */
        boolean onEmptyViewTouchFallback(View emptyView, MotionEvent ev) {
            if (emptyView == null || ev == null) return false;
            Context ctx = emptyView.getContext();
            if (!isEnabled(ctx) || !isSwipeTabsEnabled(ctx) || currentTabOrder(ctx).size() <= 1) {
                return false;
            }
            if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
                if (!tracking) {
                    onInterceptTouchEvent(emptyView, ev);
                }
                return true;
            }
            return onRecyclerTouchFallback(emptyView, ev);
        }

        /**
         * Fallback path when {@code RecyclerView} has {@code mFirstTouchTarget == null} (empty
         * classifier tab or empty space below the last conversation row), where Android skips
         * {@code onInterceptTouchEvent(ACTION_MOVE)} and delivers directly to {@code onTouchEvent}.
         */
        boolean onRecyclerTouchFallback(View rv, MotionEvent ev) {
            if (rv == null || ev == null) return false;
            if (!isEnabled(rv.getContext())) return false;
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                if (!tracking) {
                    onInterceptTouchEvent(rv, ev);
                }
                return false;
            }
            if (swiping) {
                onTouchEvent(rv, ev);
                return true;
            }
            if (tracking && action == MotionEvent.ACTION_MOVE) {
                if (onInterceptTouchEvent(rv, ev)) {
                    onTouchEvent(rv, ev);
                    return true;
                }
                return false;
            }
            if (tracking && (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL)) {
                resetGesture(rv, true);
            }
            return false;
        }

        void resetImmediate() {
            View rv = listRef.get();
            resetGesture(rv, false);
            if (rv != null) {
                rv.animate().cancel();
                if (rv.getTranslationX() != 0f) rv.setTranslationX(0f);
            }
        }

        private void resetGesture(View rv, boolean settleTranslation) {
            tracking = false;
            lockedVertical = false;
            lockedChild = false;
            swiping = false;
            activePointerId = MotionEvent.INVALID_POINTER_ID;
            if (velocityTracker != null) {
                velocityTracker.recycle();
                velocityTracker = null;
            }
            if (rv != null) {
                setAllAncestorPagersDisallow(rv, false);
            } else {
                ViewParent pager = pagerRef != null ? pagerRef.get() : null;
                if (pager != null) pager.requestDisallowInterceptTouchEvent(false);
            }
            if (settleTranslation && rv != null && rv.getTranslationX() != 0f) {
                animateSettle(rv, rv.getTranslationX());
            }
        }

        private static void animateSettle(View rv, float fromTx) {
            if (rv == null) return;
            rv.animate().cancel();
            boolean animOn = true;
            try {
                animOn = Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ValueAnimator.areAnimatorsEnabled();
            } catch (Throwable ignored) { }
            if (!animOn || Math.abs(fromTx) < 0.5f) {
                rv.setTranslationX(0f);
                return;
            }
            rv.setTranslationX(fromTx);
            rv.animate()
                .translationX(0f)
                .setDuration(175L)
                .setInterpolator(new DecelerateInterpolator(1.5f))
                .start();
        }

        private void setAllAncestorPagersDisallow(View start, boolean disallow) {
            if (start == null) return;
            Context ctx = start.getContext();
            int pagerId = ctx.getResources().getIdentifier("pager", "id", ctx.getPackageName());
            ViewParent firstPager = null;
            for (ViewParent p = start.getParent(); p != null; p = p.getParent()) {
                if (isViewPager(p, pagerId)) {
                    if (firstPager == null) firstPager = p;
                    p.requestDisallowInterceptTouchEvent(disallow);
                }
            }
            if (firstPager != null) {
                pagerRef = new WeakReference<>(firstPager);
            }
        }

        private static boolean isViewPager(ViewParent parent, int pagerId) {
            if (parent instanceof View && pagerId != 0 && ((View) parent).getId() == pagerId) {
                return true;
            }
            for (Class<?> c = parent.getClass(); c != null && c != ViewGroup.class && c != Object.class; c = c.getSuperclass()) {
                String name = c.getName();
                if ("com.zing.v4.view.ViewPager".equals(name)
                        || "androidx.viewpager.widget.ViewPager".equals(name)
                        || "androidx.viewpager2.widget.ViewPager2".equals(name)
                        || c.getSimpleName().contains("ViewPager")) {
                    return true;
                }
            }
            return false;
        }

        private static boolean canChildScrollHorizontally(ViewGroup group, float dx, float x, float y) {
            int direction = dx > 0f ? -1 : 1;
            int scrollX = group.getScrollX();
            int scrollY = group.getScrollY();
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View child = group.getChildAt(i);
                if (child.getVisibility() != View.VISIBLE) continue;
                float cx = x + scrollX - child.getLeft() - child.getTranslationX();
                float cy = y + scrollY - child.getTop() - child.getTranslationY();
                if (cx < 0f || cx >= child.getWidth() || cy < 0f || cy >= child.getHeight()) continue;
                if (child.canScrollHorizontally(direction)) return true;
                if (child instanceof ViewGroup
                        && canChildScrollHorizontally((ViewGroup) child, dx, cx, cy)) {
                    return true;
                }
            }
            return false;
        }
    }
}
