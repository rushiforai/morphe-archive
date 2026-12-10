/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.messages;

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
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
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
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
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
    private static volatile Mode activeMode = Mode.ALL;
    private static volatile String activeTagId;
    private static volatile String pendingScrollTagId;
    private static volatile boolean defaultApplied;
    private static volatile CountSnapshot lastCounts = CountSnapshot.empty();

    private static volatile Class<?> g74Class;
    private static volatile Field g74ConvField;
    private static volatile Method g74UnreadMethod;
    private static volatile Field g74UnreadField;
    private static volatile Field g74PinnedField;
    private static volatile Method g74PinnedMethod;
    private static volatile Field convUidField;
    private static volatile Method convStrangerMethod;
    private static volatile Field convTimestampField;
    private static volatile Method pinStoreLookupMethod;
    private static volatile Object cachedPinStore;
    private static volatile boolean pinStoreLookupFailed;

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.INBOX_FILTER_CHIPS, true);
    }

    public static boolean isShowCountsEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.INBOX_FILTER_SHOW_COUNTS, true);
    }

    public static void setShowCountsEnabled(Context context, boolean enabled) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.INBOX_FILTER_SHOW_COUNTS, enabled).apply();
        refreshAllBars(false);
    }

    public static boolean isGlassBarEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.INBOX_FILTER_GLASS, true)
            && ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_NAV, true);
    }

    public static void setGlassBarEnabled(Context context, boolean enabled) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.INBOX_FILTER_GLASS, enabled).apply();
        refreshAllBars(false);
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
        final CheckBox[] boxes = new CheckBox[TOGGLEABLE_MODES.length];
        final boolean[] syncing = { false };

        for (int i = 0; i < TOGGLEABLE_MODES.length; i++) {
            final Mode mode = TOGGLEABLE_MODES[i];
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
            for (int i = 0; i < TOGGLEABLE_MODES.length; i++) {
                boxes[i].setChecked(current.contains(TOGGLEABLE_MODES[i]));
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
            current.clear();
            current.addAll(defaultVisibleModes());
            applyPreset.run();
        });
        actions.addView(minimalBtn);

        TextView allBtn = ZaloUi.text(activity, vi ? "Hi\u1ec7n h\u1ebft" : "Show all", dark);
        allBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        allBtn.setTextColor(ZaloUi.secondaryText(dark));
        allBtn.setPadding(ZaloUi.px(activity, 6), ZaloUi.px(activity, 8),
            ZaloUi.px(activity, 6), ZaloUi.px(activity, 8));
        allBtn.setOnClickListener(v -> {
            current.clear();
            current.addAll(allToggleableModes());
            applyPreset.run();
        });
        actions.addView(allBtn);

        TextView noneBtn = ZaloUi.text(activity, vi ? "\u1ea8n h\u1ebft" : "Hide all", dark);
        noneBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        noneBtn.setTextColor(ZaloUi.secondaryText(dark));
        noneBtn.setPadding(ZaloUi.px(activity, 6), ZaloUi.px(activity, 8),
            ZaloUi.px(activity, 6), ZaloUi.px(activity, 8));
        noneBtn.setOnClickListener(v -> {
            current.clear();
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
        return parseMode(ZaxorPrefs.of(context).getString(ZaxorPrefs.DEFAULT_INBOX_FILTER, "ALL"));
    }

    public static void setDefaultMode(Context context, Mode mode) {
        if (context == null) return;
        Mode next = mode == null ? Mode.ALL : mode;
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
        Mode next = mode == null ? Mode.ALL : mode;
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
            MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
        } else if (enabled && !defaultApplied) {
            defaultApplied = true;
            Mode def = defaultMode(context);
            if (def != Mode.ALL && activeMode != def && activeTagId == null) {
                activeMode = def;
                MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
            }
        }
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
        boolean showCounts = isShowCountsEnabled(context);
        boolean needFilter = tagFilter != null || mode != Mode.ALL;

        if (!needFilter && !showCounts) {
            return items;
        }

        int[] modeUnread = showCounts ? new int[Mode.values().length] : null;
        Map<String, Integer> tagUnread = (showCounts && tagsEnabled) ? new LinkedHashMap<>() : null;
        ArrayList filtered = needFilter ? new ArrayList(items.size()) : null;

        for (Object item : items) {
            try {
                if (item == null || !isConversationRow(item)) continue;
                Object conv = conversationOf(item);
                if (conv == null) continue;
                String uid = conversationUid(conv);
                boolean group = uid != null && uid.startsWith("group_");
                boolean official = !group && (ZALO_SYSTEM_UID.equals(uid)
                    || OfficialAccounts.isOfficialAccount(context, uid, conv));
                boolean unread = isUnread(item);
                boolean stranger = !group && !official && !MY_CLOUD_UID.equals(uid) && isStranger(conv);
                List<String> rowTags = tagsEnabled ? ChatTags.getAssignedTagIds(context, uid) : Collections.emptyList();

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

        if (showCounts) {
            CountSnapshot nextCounts = new CountSnapshot(
                modeUnread, tagUnread != null ? tagUnread : Collections.emptyMap());
            if (!nextCounts.sameAs(lastCounts)) {
                lastCounts = nextCounts;
                refreshAllBars(false);
            }
        }
        if (!needFilter) return items;
        if (filtered.size() > 1) {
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
                order[i] = i;
                Object conv = null;
                String uid = null;
                try {
                    conv = conversationOf(item);
                    if (conv != null) uid = conversationUid(conv);
                } catch (ReflectiveOperationException | RuntimeException ignored) { }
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

    /** Hooked at the end of MessagesView.o5(...) to attach the floating Liquid Glass tab dock. */
    public static void attachFilterBar(View root) {
        if (root == null) return;
        try {
            Context context = root.getContext();
            if (context == null) return;
            if (root.findViewWithTag(BAR_TAG) != null) return;

            int rvId = context.getResources().getIdentifier(
                "recycler_view_msgList", "id", context.getPackageName());
            View listView = rvId == 0 ? null : root.findViewById(rvId);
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
            synchronized (LOCK) {
                BARS.put(mounted.rootView, new WeakReference<>(mounted));
            }
            mounted.rootView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {
                    synchronized (LOCK) {
                        BARS.put(v, new WeakReference<>(mounted));
                    }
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
            applyBarState(mounted, enabled);
            ZaxorLog.i(Patch.INBOX_FILTER_CHIPS, TAG,
                "floating tab dock attached inPlace=" + mounted.inPlaceMode + " overlay=" + mounted.overlayMode);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.INBOX_FILTER_CHIPS, TAG, "attachFilterBar failed", failure);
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
            if (listView instanceof ViewGroup) {
                ((ViewGroup) listView).setClipToPadding(false);
            }
        }
        return handle;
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
            } else if (handle.overlayMode && handle.listView != null) {
                int targetTop = visible ? handle.baseTopPadding + handle.heightPx : handle.baseTopPadding;
                if (handle.listView.getPaddingTop() != targetTop) {
                    handle.listView.setPadding(
                        handle.listView.getPaddingLeft(),
                        targetTop,
                        handle.listView.getPaddingRight(),
                        handle.listView.getPaddingBottom());
                }
            }
            if (!visible) return;

            Context context = handle.rootView.getContext();
            boolean dark = ZaloUi.isDarkMode(context, handle.rootView);
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.INBOX_FILTER_CHIPS, context);
            boolean glassOn = isGlassBarEnabled(context);
            boolean softBlur = ChatScreenGlass.isSoftBlurEnabled(context);
            boolean showCounts = isShowCountsEnabled(context);
            boolean tagsEnabled = ChatTags.isEnabled(context);
            List<ChatTags.Tag> tags = tagsEnabled ? ChatTags.getTags(context) : Collections.emptyList();
            Set<Mode> visibleModes = getVisibleModes(context);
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
            b.tabRow.setBackground(b.origRowBg);
            b.tabRow.setPaddingRelative(b.origPadStart, b.origPadTop, b.origPadEnd, b.origPadBottom);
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

    private static boolean isConversationRow(Object item) throws ClassNotFoundException {
        Class<?> cls = g74Class;
        if (cls == null) {
            cls = Class.forName("g74", false, item.getClass().getClassLoader());
            g74Class = cls;
        }
        return cls.isInstance(item);
    }

    private static Object conversationOf(Object item) throws ReflectiveOperationException {
        Field field = g74ConvField;
        if (field == null) {
            field = item.getClass().getField("f");
            g74ConvField = field;
        }
        return field.get(item);
    }

    private static String conversationUid(Object conv) throws ReflectiveOperationException {
        Field field = convUidField;
        if (field == null) {
            field = conv.getClass().getField("b");
            convUidField = field;
        }
        Object value = field.get(conv);
        return value instanceof String ? (String) value : null;
    }

    private static boolean isUnread(Object item) {
        try {
            Method m = g74UnreadMethod;
            if (m == null) {
                m = item.getClass().getMethod("h");
                g74UnreadMethod = m;
            }
            if (Boolean.TRUE.equals(m.invoke(item))) return true;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        try {
            Field f = g74UnreadField;
            if (f == null) {
                f = item.getClass().getField("h");
                g74UnreadField = f;
            }
            return f.getBoolean(item);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    private static boolean isStranger(Object conv) {
        try {
            Method m = convStrangerMethod;
            if (m == null) {
                m = conv.getClass().getMethod("u0");
                convStrangerMethod = m;
            }
            return Boolean.TRUE.equals(m.invoke(conv));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    private static Object resolvePinStore(ClassLoader loader) {
        if (pinStoreLookupFailed) return null;
        Object cur = cachedPinStore;
        if (cur != null) return cur;
        try {
            Class<?> storeCls = Class.forName("vfj", false, loader);
            Object companion = storeCls.getField("Companion").get(null);
            Object store = companion.getClass().getMethod("a").invoke(companion);
            if (store != null) {
                pinStoreLookupMethod = store.getClass().getMethod("c", String.class);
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
            Field f = g74PinnedField;
            if (f == null) {
                f = item.getClass().getField("e");
                g74PinnedField = f;
            }
            if (f.getType() == boolean.class && f.getBoolean(item)) return true;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        try {
            Method m = g74PinnedMethod;
            if (m == null) {
                m = item.getClass().getMethod("r");
                g74PinnedMethod = m;
            }
            if (Boolean.TRUE.equals(m.invoke(item))) return true;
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
                try {
                    Field field = conv.getClass().getField(candidate);
                    if (field.getType() == long.class) {
                        long v = field.getLong(conv);
                        if (v > 1_000_000_000_000L) {
                            convTimestampField = field;
                            return v;
                        }
                    }
                } catch (NoSuchFieldException ignored) { }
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
        int baseTopPadding;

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
}
