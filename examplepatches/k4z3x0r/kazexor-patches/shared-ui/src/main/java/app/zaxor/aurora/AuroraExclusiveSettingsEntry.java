/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// shared-ui/src/main/java/app/zaxor/aurora/AuroraExclusiveSettingsEntry.java
// Java / Android API 26+ / Exclusive compact 1-row Aurora X0R native Settings entry card & universal Settings injector

package app.zaxor.aurora;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Collections;
import java.util.Locale;

/**
 * Exclusive, compact, Zalo-inspired native Settings entry row for all KazeXor Patches apps.
 *
 * <p>Provides:
 * <ul>
 *   <li>A signature 1-row Aurora X0R Studio capsule (~58dp) with an app-accented {@code X0R}
 *       emblem squircle, {@code STUDIO} micro-badge, live active-feature subtitle, live status dot,
 *       and tactile spring press micro-interaction.</li>
 *   <li>Zero-obfuscation, non-overlapping injection into native Settings screens (both scrollable
 *       {@link ScrollView}/{@link LinearLayout} and RecyclerView/Compose Settings containers).</li>
 *   <li>A fallback dynamic launcher shortcut via {@link ShortcutManager} so users can always reach
 *       the Aurora X0R Settings Hub with the floating {@code X0R} pill OFF by default.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class AuroraExclusiveSettingsEntry {

    public static final String ENTRY_TAG = "kazexor_exclusive_settings_entry";
    private static final String SUBTITLE_TAG = "kazexor_exclusive_entry_subtitle";
    private static final String DOT_TAG = "kazexor_exclusive_entry_dot";
    private static final String PADDED_LIST_TAG = "kazexor_exclusive_padded_list";
    private static final int TAG_SCROLL_LISTENER = 0x58305203;

    private AuroraExclusiveSettingsEntry() {
    }

    /** Immutable configuration for an app's exclusive native Settings entry card. */
    public static final class EntrySpec {
        public final String title;
        public final String subtitle;
        public final String badgeText;
        public final int accentPrimary;
        public final int accentSecondary;
        public final boolean paused;
        public final Runnable onClick;

        public EntrySpec(
                String title,
                String subtitle,
                String badgeText,
                int accentPrimary,
                int accentSecondary,
                boolean paused,
                Runnable onClick
        ) {
            this.title = title != null ? title : "KazeXor X0R";
            this.subtitle = subtitle != null ? subtitle : "Aurora X0R v5.1";
            this.badgeText = badgeText != null && !badgeText.isEmpty() ? badgeText : "X0R";
            this.accentPrimary = accentPrimary;
            this.accentSecondary = accentSecondary;
            this.paused = paused;
            this.onClick = onClick;
        }
    }

    /**
     * Builds a Zalo-style flat, native-looking 1-row Settings item (zero floating elevation bar).
     * Adapts automatically to Light / Dark / AMOLED host themes with WCAG 2.2 AA contrast.
     */
    public static View buildCard(Context context, EntrySpec spec) {
        boolean dark = isNightMode(context);
        DisplayMetrics dm = context.getResources().getDisplayMetrics();

        // Outer wrapper — flat native Settings row container (zero floating margin/shadow)
        LinearLayout wrapper = new LinearLayout(context);
        wrapper.setTag(ENTRY_TAG);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setBackgroundColor(dark ? Color.parseColor("#FF0E1117") : Color.parseColor("#FFFFFFFF"));

        // Native Settings list item row (Zalo-style flush row)
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setClickable(true);
        card.setFocusable(true);
        card.setContentDescription(spec.title + " — " + spec.subtitle);
        AuroraComponents.setButtonRole(card);
        int padH = dp(dm, 16f);
        int padV = dp(dm, 12f);
        card.setPadding(padH, padV, padH, padV);
        card.setMinimumHeight(dp(dm, 58f));
        card.setBackgroundColor(Color.TRANSPARENT);

        // 1. Left Native Settings Icon Squircle (32dp x 32dp, Zalo-style)
        TextView emblem = new TextView(context);
        emblem.setText("X0R");
        emblem.setTextColor(Color.WHITE);
        emblem.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        emblem.setTypeface(Typeface.DEFAULT_BOLD);
        emblem.setGravity(Gravity.CENTER);
        emblem.setLetterSpacing(0.04f);
        GradientDrawable emblemBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{spec.accentPrimary, spec.accentSecondary}
        );
        emblemBg.setCornerRadius(dp(dm, 9f));
        emblem.setBackground(emblemBg);
        int emblemSize = dp(dm, 32f);
        LinearLayout.LayoutParams emblemLp = new LinearLayout.LayoutParams(emblemSize, emblemSize);
        emblemLp.setMarginEnd(dp(dm, 14f));
        card.addView(emblem, emblemLp);

        // 2. Center Dual-Line Native Settings Copy (Title + micro-tag / Live Subtitle)
        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        colLp.setMarginEnd(dp(dm, 8f));

        LinearLayout titleRow = new LinearLayout(context);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(context);
        titleView.setText(spec.title);
        titleView.setTextColor(dark ? Color.parseColor("#F5F7FA") : Color.parseColor("#0F172A"));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        AuroraTextSafety.configureTitle(titleView, 2);
        titleRow.addView(titleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Subtle inline badge ("X0R")
        TextView chip = new TextView(context);
        chip.setText(spec.badgeText.toUpperCase(Locale.ROOT));
        chip.setTextColor(dark ? blendWithWhite(spec.accentPrimary, 0.55f) : spec.accentPrimary);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 8.5f);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setLetterSpacing(0.06f);
        chip.setPadding(dp(dm, 5f), dp(dm, 1.5f), dp(dm, 5f), dp(dm, 1.5f));
        GradientDrawable chipBg = new GradientDrawable();
        chipBg.setCornerRadius(dp(dm, 5f));
        chipBg.setColor(((dark ? 0x26 : 0x16) << 24) | (spec.accentPrimary & 0x00FFFFFF));
        chip.setBackground(chipBg);
        LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chipLp.setMarginStart(dp(dm, 7f));
        titleRow.addView(chip, chipLp);

        textCol.addView(titleRow);

        TextView subtitleView = new TextView(context);
        subtitleView.setTag(SUBTITLE_TAG);
        subtitleView.setText(spec.subtitle);
        subtitleView.setTextColor(dark ? Color.parseColor("#9AA4B2") : Color.parseColor("#475569"));
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        AuroraTextSafety.configureSubtitle(subtitleView, 2);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(dm, 2f);
        textCol.addView(subtitleView, subLp);

        card.addView(textCol, colLp);

        // 3. Right Live Status Dot + Native Chevron
        View dot = new View(context);
        dot.setTag(DOT_TAG);
        int dotSize = dp(dm, 7f);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(spec.paused ? Color.parseColor("#F59E0B") : Color.parseColor("#22C55E"));
        dot.setBackground(dotBg);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dotSize, dotSize);
        dotLp.setMarginEnd(dp(dm, 8f));
        card.addView(dot, dotLp);

        TextView chevron = new TextView(context);
        chevron.setText("\u203A");
        chevron.setTextColor(dark ? Color.parseColor("#7D8898") : Color.parseColor("#64748B"));
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        chevron.setTypeface(Typeface.DEFAULT_BOLD);
        chevron.setIncludeFontPadding(false);
        card.addView(chevron);

        // Native ripple-like press highlight (no floating scale bounce)
        final int pressColor = dark ? Color.parseColor("#18FFFFFF") : Color.parseColor("#10000000");
        card.setOnTouchListener((v, ev) -> {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                v.setBackgroundColor(pressColor);
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                v.setBackgroundColor(Color.TRANSPARENT);
            }
            return false;
        });

        card.setOnClickListener(v -> {
            if (spec.onClick != null) {
                spec.onClick.run();
            }
        });

        wrapper.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Subtle 1px hairline bottom divider (Zalo native Settings row separator)
        View divider = new View(context);
        divider.setBackgroundColor(dark ? Color.parseColor("#1FFFFFFF") : Color.parseColor("#18000000"));
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(dm, 0.75f)));
        divLp.setMarginStart(dp(dm, 62f));
        wrapper.addView(divider, divLp);

        return wrapper;
    }

    /**
     * Attaches (or live-updates) the exclusive Aurora X0R Settings entry card inside a host app's
     * native Settings Activity without overlapping toolbars or list items.
     *
     * @return {@code true} if the card is now mounted and visible in the Activity.
     */
    public static boolean attachToSettingsActivity(Activity activity, EntrySpec spec) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || spec == null) {
            return false;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return false;
        }
        View decor = window.getDecorView();
        if (!(decor instanceof ViewGroup)) {
            return false;
        }
        ViewGroup contentRoot = decor.findViewById(android.R.id.content);
        ViewGroup host = contentRoot != null ? contentRoot : (ViewGroup) decor;

        // Idempotent live update when returning from the X0R Hub
        View existing = host.findViewWithTag(ENTRY_TAG);
        if (existing != null) {
            updateExistingCard(existing, spec);
            return true;
        }

        // Strategy 1: Native ScrollView / NestedScrollView containing a vertical LinearLayout (Zalo-style)
        LinearLayout scrollList = findPrimarySettingsLinearLayout(host);
        if (scrollList != null) {
            View card = buildCard(activity, spec);
            int insertIdx = 0;
            // If index 0 looks like a Toolbar / ActionBar, place right below it
            if (scrollList.getChildCount() > 0 && isHeaderLikeView(scrollList.getChildAt(0))) {
                insertIdx = 1;
            }
            scrollList.addView(card, insertIdx, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return true;
        }

        // Strategy 1B: Native ListView — embed directly as a real scrolling header row (Zalo-style)
        View scrollableList = findFirstScrollableList(host);
        if (scrollableList instanceof android.widget.ListView) {
            try {
                android.widget.ListView lv = (android.widget.ListView) scrollableList;
                View row = buildCard(activity, spec);
                lv.addHeaderView(row, null, true);
                return true;
            } catch (Throwable ignored) {
                // Fall through to Strategy 2 if ListView adapter rejects late header insertion.
            }
        }

        // Strategy 2: Native top Settings row coupled 1:1 to RecyclerView/Compose scroll (never floats over content)
        View card = buildCard(activity, spec);
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        int topOffset = computeSafeTopOffset(activity, host, dm);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.TOP;
        lp.topMargin = topOffset;
        host.addView(card, lp);

        // Push down any direct scrollable list underneath AND scroll the row away 1:1 with list scroll
        Runnable applyListClearance = () -> {
            View scrollable = findFirstScrollableList(host);
            if (scrollable == null) return;
            int cardH = card.getHeight() > 0 ? card.getHeight() : card.getMeasuredHeight();
            int extraTop = cardH > 0 ? cardH : dp(dm, 60f);
            Object savedOrig = scrollable.getTag(0x58305202);
            int origTop = savedOrig instanceof Integer ? (Integer) savedOrig : scrollable.getPaddingTop();
            if (!(savedOrig instanceof Integer)) {
                scrollable.setTag(0x58305202, origTop);
            }
            int targetTop = origTop + extraTop;
            if (scrollable.getPaddingTop() != targetTop) {
                scrollable.setPadding(
                        scrollable.getPaddingLeft(),
                        targetTop,
                        scrollable.getPaddingRight(),
                        scrollable.getPaddingBottom()
                );
            }
            if (scrollable instanceof ViewGroup) {
                ((ViewGroup) scrollable).setClipToPadding(false);
            }
            scrollable.setTag(0x58305201, Boolean.TRUE);

            // Couple the native row 1:1 with the list's vertical scroll so it behaves like a real list item
            if (!Boolean.TRUE.equals(scrollable.getTag(TAG_SCROLL_LISTENER))) {
                scrollable.setTag(TAG_SCROLL_LISTENER, Boolean.TRUE);
                scrollable.setOnScrollChangeListener((v, scrollX, scrollY, oldX, oldY) -> {
                    int offset = readVerticalScrollOffset(v, scrollY);
                    int h = card.getHeight() > 0 ? card.getHeight() : extraTop;
                    float shift = Math.min(offset, h + dp(dm, 16f));
                    card.setTranslationY(-shift);
                    card.setVisibility(shift >= h ? View.INVISIBLE : View.VISIBLE);
                });
            }
        };
        applyListClearance.run();
        card.post(applyListClearance);
        host.postDelayed(applyListClearance, 220L);
        return true;
    }

    /** Removes the exclusive Settings entry card if currently mounted in {@code activity}. */
    public static void detachFromActivity(Activity activity) {
        if (activity == null) {
            return;
        }
        Window w = activity.getWindow();
        if (w == null || !(w.getDecorView() instanceof ViewGroup)) {
            return;
        }
        ViewGroup decor = (ViewGroup) w.getDecorView();
        View existing = decor.findViewWithTag(ENTRY_TAG);
        if (existing != null && existing.getParent() instanceof ViewGroup) {
            ((ViewGroup) existing.getParent()).removeView(existing);
        }
        View scrollable = findFirstScrollableList(decor);
        if (scrollable != null && Boolean.TRUE.equals(scrollable.getTag(0x58305201))) {
            Object savedOrig = scrollable.getTag(0x58305202);
            if (savedOrig instanceof Integer) {
                scrollable.setPadding(
                        scrollable.getPaddingLeft(),
                        (Integer) savedOrig,
                        scrollable.getPaddingRight(),
                        scrollable.getPaddingBottom()
                );
            }
            scrollable.setTag(0x58305201, null);
            scrollable.setTag(0x58305202, null);
        }
    }

    /**
     * Heuristic detector for host app native Settings screens using Activity class name and visible
     * Toolbar/TextView titles (zero hardcoded obfuscated class names).
     */
    public static boolean isLikelySettingsScreen(Activity activity, String... extraClassKeywords) {
        if (activity == null) {
            return false;
        }
        String cls = activity.getClass().getName();
        String lower = cls.toLowerCase(Locale.ROOT);
        // Never treat our own KazeXor Hub Activities as host Settings screens
        if (lower.startsWith("app.zaxor.")) {
            return false;
        }
        if (lower.contains("settingsactivity")
                || lower.contains("preferenceactivity")
                || lower.contains("appsettings")
                || lower.contains("settingsandprivacy")
                || lower.contains("mesettings")
                || lower.contains(".settings.")) {
            return true;
        }
        if (extraClassKeywords != null) {
            for (String kw : extraClassKeywords) {
                if (kw != null && !kw.isEmpty() && lower.contains(kw.toLowerCase(Locale.ROOT))) {
                    return true;
                }
            }
        }
        // Fallback: inspect top-of-screen Toolbar / ActionBar title text (covers single-Activity Compose/Fragment apps)
        Window w = activity.getWindow();
        if (w != null && w.getDecorView() instanceof ViewGroup) {
            return hasSettingsHeaderTitle((ViewGroup) w.getDecorView(), 0);
        }
        return false;
    }

    /**
     * Registers a dynamic launcher shortcut (long-press app icon) opening the given internal URI
     * so users can always open Aurora X0R Settings even when the floating pill is OFF.
     */
    public static void ensureLauncherShortcut(
            Context context,
            String shortcutId,
            String shortLabel,
            String longLabel,
            String deepLinkUri
    ) {
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) {
            return;
        }
        try {
            ShortcutManager sm = context.getSystemService(ShortcutManager.class);
            if (sm == null) {
                return;
            }
            java.util.List<ShortcutInfo> current = sm.getDynamicShortcuts();
            if (current != null) {
                for (ShortcutInfo existing : current) {
                    if (shortcutId.equals(existing.getId())) {
                        return;
                    }
                }
            }
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(deepLinkUri));
            intent.setPackage(context.getPackageName());
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ShortcutInfo.Builder builder = new ShortcutInfo.Builder(context, shortcutId)
                    .setShortLabel(shortLabel)
                    .setLongLabel(longLabel)
                    .setRank(0)
                    .setIntent(intent);
            int appIcon = context.getApplicationInfo().icon;
            if (appIcon != 0) {
                builder.setIcon(Icon.createWithResource(context, appIcon));
            }
            ShortcutInfo info = builder.build();
            int max = sm.getMaxShortcutCountPerActivity();
            if (Build.VERSION.SDK_INT >= 30) {
                // pushDynamicShortcut automatically evicts the lowest-ranked shortcut when at capacity
                // (e.g. Instagram already registers 4/4 dynamic shortcuts).
                Api30ShortcutPusher.push(sm, info);
            } else if (max > 0 && current != null && current.size() >= max) {
                java.util.ArrayList<ShortcutInfo> updated = new java.util.ArrayList<>(max);
                updated.add(info);
                for (int i = 0; i < current.size() && updated.size() < max; i++) {
                    ShortcutInfo item = current.get(i);
                    if (item != null && !shortcutId.equals(item.getId())) {
                        updated.add(item);
                    }
                }
                sm.setDynamicShortcuts(updated);
            } else {
                sm.addDynamicShortcuts(Collections.singletonList(info));
            }
        } catch (Throwable ignored) {
            // Best-effort shortcut registration.
        }
    }

    private static final class Api30ShortcutPusher {
        static void push(ShortcutManager sm, ShortcutInfo info) {
            sm.pushDynamicShortcut(info);
        }
    }

    /** Formats a localized live status subtitle (e.g. "12 đang bật • Aurora X0R v5.1"). */
    public static String formatLiveSubtitle(boolean vietnamese, int activeCount, boolean paused) {
        if (paused) {
            return vietnamese
                    ? "Đang tạm dừng (Safe Mode) • Nhấn để mở"
                    : "Paused (Safe Mode) • Tap to open";
        }
        if (activeCount > 0) {
            return vietnamese
                    ? activeCount + " tính năng đang bật • Aurora X0R"
                    : activeCount + " active features • Aurora X0R";
        }
        return vietnamese
                ? "Trung tâm điều khiển • Aurora X0R v5.1"
                : "Control Hub • Aurora X0R v5.1";
    }

    private static void updateExistingCard(View existing, EntrySpec spec) {
        View sub = existing.findViewWithTag(SUBTITLE_TAG);
        if (sub instanceof TextView) {
            ((TextView) sub).setText(spec.subtitle);
        }
        View dot = existing.findViewWithTag(DOT_TAG);
        if (dot != null && dot.getBackground() instanceof GradientDrawable) {
            ((GradientDrawable) dot.getBackground()).setColor(
                    spec.paused ? Color.parseColor("#F59E0B") : Color.parseColor("#22C55E"));
        }
    }

    private static LinearLayout findPrimarySettingsLinearLayout(ViewGroup root) {
        return findScrollLinear(root, 0);
    }

    private static LinearLayout findScrollLinear(ViewGroup group, int depth) {
        if (group == null || depth > 8) {
            return null;
        }
        if (group instanceof ScrollView || group.getClass().getName().endsWith("NestedScrollView")) {
            if (group.getChildCount() > 0 && group.getChildAt(0) instanceof LinearLayout) {
                LinearLayout ll = (LinearLayout) group.getChildAt(0);
                if (ll.getOrientation() == LinearLayout.VERTICAL) {
                    return ll;
                }
            }
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ViewGroup) {
                LinearLayout found = findScrollLinear((ViewGroup) child, depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static View findFirstScrollableList(ViewGroup group) {
        return findListRecursive(group, 0);
    }

    private static View findListRecursive(ViewGroup group, int depth) {
        if (group == null || depth > 8) {
            return null;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (ENTRY_TAG.equals(child.getTag())) {
                continue;
            }
            String name = child.getClass().getName();
            if (name.endsWith("RecyclerView") || child instanceof android.widget.ListView) {
                return child;
            }
            if (child instanceof ViewGroup) {
                View found = findListRecursive((ViewGroup) child, depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean isHeaderLikeView(View v) {
        if (v == null) {
            return false;
        }
        String name = v.getClass().getName().toLowerCase(Locale.ROOT);
        return name.contains("toolbar") || name.contains("actionbar") || name.contains("appbar");
    }

    private static volatile int cachedStatusBarHeightResId = -1;

    private static int computeSafeTopOffset(Activity activity, ViewGroup host, DisplayMetrics dm) {
        int toolbarBottom = findHeaderBottomPx(host, 0);
        if (toolbarBottom > dp(dm, 36f) && toolbarBottom < dp(dm, 160f)) {
            return toolbarBottom + dp(dm, 4f);
        }
        int statusBar = 0;
        try {
            int resId = cachedStatusBarHeightResId;
            if (resId < 0) {
                resId = activity.getResources().getIdentifier("status_bar_height", "dimen", "android");
                cachedStatusBarHeightResId = resId;
            }
            if (resId > 0) {
                statusBar = activity.getResources().getDimensionPixelSize(resId);
            }
        } catch (Throwable ignored) {
        }
        return statusBar + dp(dm, 56f);
    }

    private static int findHeaderBottomPx(ViewGroup group, int depth) {
        if (group == null || depth > 6) {
            return 0;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (isHeaderLikeView(child) && child.getVisibility() == View.VISIBLE && child.getHeight() > 0) {
                return child.getBottom();
            }
            if (child instanceof ViewGroup) {
                int sub = findHeaderBottomPx((ViewGroup) child, depth + 1);
                if (sub > 0) {
                    return sub;
                }
            }
        }
        return 0;
    }

    private static boolean hasSettingsHeaderTitle(ViewGroup group, int depth) {
        if (group == null || depth > 7) {
            return false;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) {
                continue;
            }
            if (child instanceof TextView && !(child instanceof android.widget.Button)) {
                CharSequence cs = ((TextView) child).getText();
                if (cs != null && cs.length() >= 5 && cs.length() <= 36) {
                    String t = cs.toString().trim().toLowerCase(Locale.ROOT);
                    if (t.equals("settings")
                            || t.equals("cài đặt")
                            || t.equals("app settings")
                            || t.equals("cài đặt ứng dụng")
                            || t.equals("settings and privacy")
                            || t.equals("settings and activity")
                            || t.equals("cài đặt và quyền riêng tư")
                            || t.equals("cài đặt và hoạt động")
                            || t.equals("preferences")) {
                        // Only match titles near the top of the screen (header/toolbar area)
                        int[] loc = new int[2];
                        child.getLocationOnScreen(loc);
                        if (loc[1] >= 0 && loc[1] <= 380) {
                            return true;
                        }
                    }
                }
            } else if (child instanceof ViewGroup) {
                if (hasSettingsHeaderTitle((ViewGroup) child, depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static int readVerticalScrollOffset(View v, int fallbackScrollY) {
        if (v == null) return Math.max(0, fallbackScrollY);
        Object res = AuroraReflectCache.invoke(v, "computeVerticalScrollOffset");
        if (res instanceof Integer) {
            return Math.max(0, (Integer) res);
        }
        return Math.max(0, fallbackScrollY);
    }

    private static boolean isNightMode(Context ctx) {
        try {
            int uiMode = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return uiMode == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static int blendWithWhite(int color, float ratio) {
        int r = Math.min(255, Math.round(Color.red(color) + (255 - Color.red(color)) * ratio));
        int g = Math.min(255, Math.round(Color.green(color) + (255 - Color.green(color)) * ratio));
        int b = Math.min(255, Math.round(Color.blue(color) + (255 - Color.blue(color)) * ratio));
        return Color.rgb(r, g, b);
    }

    private static int dp(DisplayMetrics dm, float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, dm));
    }
}
