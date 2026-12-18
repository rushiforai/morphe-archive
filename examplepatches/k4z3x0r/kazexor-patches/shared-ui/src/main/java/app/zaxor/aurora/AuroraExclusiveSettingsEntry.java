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
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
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
    public static final String CANONICAL_LABEL = "k4z3x0r Setting";
    public static final String EXTRA_OPEN_HUB = "kazexor_open_hub";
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
            this.title = CANONICAL_LABEL;
            this.subtitle = subtitle != null ? subtitle : "";
            this.badgeText = badgeText != null && !badgeText.isEmpty() ? badgeText : "X0R";
            this.accentPrimary = accentPrimary;
            this.accentSecondary = accentSecondary;
            this.paused = paused;
            this.onClick = onClick;
        }
    }

    /**
     * Builds a sleek, flush 1-row native Settings button (Zalo-style) labeled {@code k4z3x0r Setting}
     * with zero bulky banner chrome, squircles, or multi-line clutter.
     */
    public static View buildCard(Context context, EntrySpec spec) {
        boolean dark = isNightMode(context);
        DisplayMetrics dm = context.getResources().getDisplayMetrics();

        // Outer wrapper — flat native host background (Zalo minimalist style, zero flashy card clutter)
        LinearLayout wrapper = new LinearLayout(context);
        wrapper.setTag(ENTRY_TAG);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setBackgroundColor(dark ? Color.parseColor("#0B0D12") : Color.WHITE);

        // Clean flush 1-row native Settings item aligned to the exact pixel with Messenger/Zalo lists
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription(CANONICAL_LABEL);
        AuroraComponents.setButtonRole(row);
        int padH = dp(dm, 16f);
        int padV = dp(dm, 13f);
        row.setPadding(padH, padV, padH, padV);
        row.setMinimumHeight(dp(dm, 56f));

        TypedValue rippleOut = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, rippleOut, true)) {
            row.setBackgroundResource(rippleOut.resourceId);
        } else {
            row.setBackgroundColor(Color.TRANSPARENT);
        }

        // Clean monochrome vector KazeXor "X" emblem (26x26dp + 22dp gap = 64dp / 192px exact text column)
        final int inkColor = dark ? Color.parseColor("#E5E7EB") : Color.parseColor("#111827");
        View emblem = new View(context) {
            private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final RectF box = new RectF();

            @Override
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                float w = getWidth();
                float h = getHeight();
                if (w <= 0f || h <= 0f) return;
                float sw = Math.max(2f, w * 0.088f);
                strokePaint.setStyle(Paint.Style.STROKE);
                strokePaint.setStrokeWidth(sw);
                strokePaint.setStrokeCap(Paint.Cap.ROUND);
                strokePaint.setStrokeJoin(Paint.Join.ROUND);
                strokePaint.setColor(inkColor);

                // Crisp rounded-square monochrome frame (matches native flat monochrome icon weight)
                float pad = sw * 0.9f;
                box.set(pad, pad, w - pad, h - pad);
                float corner = w * 0.28f;
                canvas.drawRoundRect(box, corner, corner, strokePaint);

                // Minimalist sharp "X" inside
                float cx = w * 0.5f;
                float cy = h * 0.5f;
                float d = w * 0.19f;
                canvas.drawLine(cx - d, cy - d, cx + d, cy + d, strokePaint);
                canvas.drawLine(cx + d, cy - d, cx - d, cy + d, strokePaint);
            }
        };
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(dm, 26f), dp(dm, 26f));
        iconLp.setMarginEnd(dp(dm, 22f));
        row.addView(emblem, iconLp);

        // Crisp single-line label aligned at exact 64dp (192px) with native Settings text
        TextView titleView = new TextView(context);
        titleView.setText(CANONICAL_LABEL);
        titleView.setTextColor(inkColor);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleView.setLetterSpacing(-0.01f);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleView.setIncludeFontPadding(true);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.setMarginEnd(dp(dm, 8f));
        row.addView(titleView, titleLp);

        // Subtle muted right chevron
        TextView chevron = new TextView(context);
        chevron.setText("\u203A");
        chevron.setTextColor(dark ? Color.parseColor("#6B7280") : Color.parseColor("#9CA3AF"));
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        chevron.setGravity(Gravity.CENTER);
        chevron.setIncludeFontPadding(false);
        row.addView(chevron);

        row.setOnClickListener(v -> {
            if (spec.onClick != null) {
                spec.onClick.run();
            }
        });

        wrapper.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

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

        // Strategy 2: Dock native Settings row cleanly at the BOTTOM of RecyclerView/Compose Settings
        // so the top profile avatar & header remain 100% stock and thumb-reachable at the bottom.
        View card = buildCard(activity, spec);
        // Add crisp top hairline border separating the scrolling list from the docked bottom row
        boolean dark = isNightMode(activity);
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        if (card instanceof LinearLayout) {
            View topDiv = new View(activity);
            topDiv.setBackgroundColor(dark ? Color.parseColor("#1AFFFFFF") : Color.parseColor("#14000000"));
            ((LinearLayout) card).addView(topDiv, 0, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(dm, 0.75f))));
        }
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.BOTTOM;
        lp.bottomMargin = computeSafeBottomOffset(activity, dm);
        host.addView(card, lp);

        // Pin card flush at the list's bottom edge and shift the list's bottomMargin up above it
        Runnable applyListClearance = () -> {
            View scrollable = findFirstScrollableList(host);
            if (scrollable == null) return;
            int cardH = card.getHeight() > 0 ? card.getHeight() : card.getMeasuredHeight();
            int extraBottom = cardH > 0 ? cardH : dp(dm, 56f);

            int[] decorLoc = new int[2];
            int[] hostLoc = new int[2];
            int[] listLoc = new int[2];
            decor.getLocationInWindow(decorLoc);
            host.getLocationInWindow(hostLoc);
            scrollable.getLocationInWindow(listLoc);

            int decorBottom = decorLoc[1] + decor.getHeight();
            int hostBottom = hostLoc[1] + host.getHeight();
            int listBottom = listLoc[1] + scrollable.getHeight();
            int navInsetBottom = resolveSystemNavInsetBottom(decor, activity, dm);
            int unconsumedNavOverlap = (decor.getHeight() > 0 && host.getHeight() > 0)
                    ? Math.max(0, navInsetBottom - Math.max(0, decorBottom - hostBottom))
                    : navInsetBottom;

            Object savedBaseBottom = scrollable.getTag(0x58305204);
            int baseListBottomInset;
            if (savedBaseBottom instanceof Integer) {
                baseListBottomInset = (Integer) savedBaseBottom;
            } else {
                baseListBottomInset = Math.max(0, hostBottom - listBottom - host.getPaddingBottom());
                if (host.getHeight() > 0 && scrollable.getHeight() > 0) {
                    scrollable.setTag(0x58305204, baseListBottomInset);
                }
            }
            int effectiveBottomMargin = Math.max(baseListBottomInset, unconsumedNavOverlap);
            if (host.getHeight() > 0 && scrollable.getHeight() > 0) {
                ViewGroup.LayoutParams rawCardLp = card.getLayoutParams();
                if (rawCardLp instanceof FrameLayout.LayoutParams) {
                    FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) rawCardLp;
                    if (flp.bottomMargin != effectiveBottomMargin) {
                        flp.bottomMargin = effectiveBottomMargin;
                        card.setLayoutParams(flp);
                    }
                }
            }

            int listClearanceNeeded = extraBottom + Math.max(0, effectiveBottomMargin - baseListBottomInset);
            ViewGroup.LayoutParams listLp = scrollable.getLayoutParams();
            if (listLp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) listLp;
                Object savedOrigMargin = scrollable.getTag(0x58305205);
                int origMarginBottom = savedOrigMargin instanceof Integer ? (Integer) savedOrigMargin : mlp.bottomMargin;
                if (!(savedOrigMargin instanceof Integer)) {
                    scrollable.setTag(0x58305205, origMarginBottom);
                }
                int targetMargin = origMarginBottom + listClearanceNeeded;
                if (mlp.bottomMargin != targetMargin) {
                    mlp.bottomMargin = targetMargin;
                    scrollable.setLayoutParams(mlp);
                }
                scrollable.setTag(0x58305201, Boolean.TRUE);
            } else {
                Object savedOrig = scrollable.getTag(0x58305202);
                int origBottom = savedOrig instanceof Integer ? (Integer) savedOrig : scrollable.getPaddingBottom();
                if (!(savedOrig instanceof Integer)) {
                    scrollable.setTag(0x58305202, origBottom);
                }
                int targetBottom = origBottom + listClearanceNeeded + dp(dm, 8f);
                if (scrollable.getPaddingBottom() != targetBottom) {
                    scrollable.setPadding(
                            scrollable.getPaddingLeft(),
                            scrollable.getPaddingTop(),
                            scrollable.getPaddingRight(),
                            targetBottom
                    );
                }
                if (scrollable instanceof ViewGroup) {
                    ((ViewGroup) scrollable).setClipToPadding(false);
                }
                scrollable.setTag(0x58305201, Boolean.TRUE);
            }
        };
        applyListClearance.run();
        card.post(applyListClearance);
        host.postDelayed(applyListClearance, 220L);
        host.postDelayed(applyListClearance, 650L);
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
            Object savedOrigMargin = scrollable.getTag(0x58305205);
            if (savedOrigMargin instanceof Integer && scrollable.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) scrollable.getLayoutParams();
                mlp.bottomMargin = (Integer) savedOrigMargin;
                scrollable.setLayoutParams(mlp);
            }
            Object savedOrig = scrollable.getTag(0x58305202);
            if (savedOrig instanceof Integer) {
                scrollable.setPadding(
                        scrollable.getPaddingLeft(),
                        scrollable.getPaddingTop(),
                        scrollable.getPaddingRight(),
                        (Integer) savedOrig
                );
            }
            scrollable.setTag(0x58305201, null);
            scrollable.setTag(0x58305202, null);
            scrollable.setTag(0x58305204, null);
            scrollable.setTag(0x58305205, null);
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
     * Registers (or upgrades) a dynamic launcher shortcut (long-press app icon) that reliably opens
     * the Aurora X0R Settings Hub on Android 8–16 (including Safer Intents enforcement on Android 15/16).
     */
    public static void ensureLauncherShortcut(
            Context context,
            String shortcutId,
            String shortLabel,
            String longLabel,
            String deepLinkUri
    ) {
        ensureLauncherShortcut(context, shortcutId, shortLabel, longLabel, deepLinkUri, null);
    }

    /**
     * Registers (or upgrades) a dynamic launcher shortcut with an explicit {@code targetActivityClassName}
     * resolved via {@link android.content.pm.PackageManager}, falling back to the host app's own
     * launcher intent + {@link #EXTRA_OPEN_HUB} so launchers NEVER report "App not installed".
     */
    public static void ensureLauncherShortcut(
            Context context,
            String shortcutId,
            String shortLabel,
            String longLabel,
            String deepLinkUri,
            String targetActivityClassName
    ) {
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) {
            return;
        }
        try {
            ShortcutManager sm = context.getSystemService(ShortcutManager.class);
            if (sm == null) {
                return;
            }
            Intent intent = buildSafeShortcutIntent(context, deepLinkUri, targetActivityClassName);
            if (intent == null) {
                return;
            }
            java.util.List<ShortcutInfo> current = sm.getDynamicShortcuts();
            if (current != null) {
                for (ShortcutInfo existing : current) {
                    if (shortcutId.equals(existing.getId())) {
                        Intent exIntent = existing.getIntent();
                        if (exIntent != null
                                && exIntent.getComponent() != null
                                && intent.getComponent() != null
                                && exIntent.getComponent().equals(intent.getComponent())
                                && exIntent.getBooleanExtra(EXTRA_OPEN_HUB, false)
                                == intent.getBooleanExtra(EXTRA_OPEN_HUB, false)) {
                            return;
                        }
                        break;
                    }
                }
            }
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
                // pushDynamicShortcut replaces stale shortcuts with the same ID and evicts the
                // lowest-ranked shortcut when at capacity (e.g. Instagram's 4/4 shortcuts).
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

    private static Intent buildSafeShortcutIntent(
            Context context,
            String deepLinkUri,
            String targetActivityClassName
    ) {
        String pkg = context.getPackageName();
        android.content.pm.PackageManager pm = context.getPackageManager();
        Uri uri = deepLinkUri != null && !deepLinkUri.isEmpty() ? Uri.parse(deepLinkUri) : null;

        // Tier 1: Explicit target SettingsActivity ComponentName (immune to Android 15/16 Safer Intents)
        if (targetActivityClassName != null && !targetActivityClassName.isEmpty()) {
            Intent explicit = uri != null
                    ? new Intent(Intent.ACTION_VIEW, uri)
                    : new Intent(Intent.ACTION_MAIN);
            explicit.setClassName(pkg, targetActivityClassName);
            explicit.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            android.content.pm.ResolveInfo ri = pm != null ? pm.resolveActivity(explicit, 0) : null;
            if (ri != null && ri.activityInfo != null && ri.activityInfo.exported) {
                return explicit;
            }
        }

        // Tier 2: Resolve deepLinkUri inside this package and pin its concrete ComponentName
        if (uri != null && pm != null) {
            Intent implicit = new Intent(Intent.ACTION_VIEW, uri);
            implicit.setPackage(pkg);
            android.content.pm.ResolveInfo ri = pm.resolveActivity(implicit, 0);
            if (ri != null && ri.activityInfo != null && ri.activityInfo.exported) {
                Intent pinned = new Intent(Intent.ACTION_VIEW, uri);
                pinned.setClassName(ri.activityInfo.packageName, ri.activityInfo.name);
                pinned.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                return pinned;
            }
        }

        // Tier 3: Guaranteed fallback — host app's own launcher Activity + EXTRA_OPEN_HUB (never "App not installed")
        if (pm != null) {
            Intent launch = pm.getLaunchIntentForPackage(pkg);
            if (launch != null) {
                Intent fallback = new Intent(launch);
                fallback.putExtra(EXTRA_OPEN_HUB, true);
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                return fallback;
            }
        }
        return null;
    }

    /**
     * Checks and consumes {@link #EXTRA_OPEN_HUB} from {@code activity}'s intent so the fallback
     * launcher shortcut opens the Aurora X0R Settings Hub cleanly on any Android launcher.
     */
    public static boolean consumeOpenHubIntent(Activity activity) {
        if (activity == null) return false;
        try {
            Intent intent = activity.getIntent();
            if (intent != null && intent.getBooleanExtra(EXTRA_OPEN_HUB, false)) {
                intent.removeExtra(EXTRA_OPEN_HUB);
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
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

    private static boolean isScrollableListView(View v) {
        if (v == null) return false;
        if (v instanceof android.widget.ListView) return true;
        Class<?> c = v.getClass();
        while (c != null && c != View.class && c != Object.class) {
            String n = c.getName();
            if (n.endsWith("RecyclerView")) {
                return true;
            }
            c = c.getSuperclass();
        }
        return false;
    }

    private static View findListRecursive(ViewGroup group, int depth) {
        if (group == null || depth > 24) {
            return null;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (ENTRY_TAG.equals(child.getTag())) {
                continue;
            }
            if (isScrollableListView(child)) {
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

    @SuppressWarnings("deprecation")
    private static int resolveSystemNavInsetBottom(View decor, Activity activity, DisplayMetrics dm) {
        try {
            if (decor != null && Build.VERSION.SDK_INT >= 23) {
                android.view.WindowInsets insets = decor.getRootWindowInsets();
                if (insets != null) {
                    int sysBottom = insets.getSystemWindowInsetBottom();
                    if (sysBottom >= 0) {
                        return sysBottom;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return computeSafeBottomOffset(activity, dm);
    }

    private static int computeSafeBottomOffset(Activity activity, DisplayMetrics dm) {
        try {
            int resId = activity.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
            if (resId > 0) {
                return activity.getResources().getDimensionPixelSize(resId);
            }
        } catch (Throwable ignored) {
        }
        return dp(dm, 16f);
    }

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
        if (group == null || depth > 14) {
            return false;
        }
        int n = Math.min(group.getChildCount(), 48);
        for (int i = 0; i < n; i++) {
            View child = group.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) {
                continue;
            }
            if (child instanceof TextView && !(child instanceof android.widget.Button)) {
                if (matchesSettingsHeaderLabel(((TextView) child).getText(), child)) {
                    return true;
                }
            } else {
                if (matchesSettingsHeaderLabel(child.getContentDescription(), child)) {
                    return true;
                }
                if (matchesComposeOrVirtualSettingsHeader(child)) {
                    return true;
                }
            }
            if (child instanceof ViewGroup) {
                if (hasSettingsHeaderTitle((ViewGroup) child, depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean matchesSettingsHeaderLabel(CharSequence cs, View anchor) {
        if (cs == null || cs.length() < 5 || cs.length() > 42) {
            return false;
        }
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
            int[] loc = new int[2];
            anchor.getLocationOnScreen(loc);
            return loc[1] >= 0 && loc[1] <= 420;
        }
        return false;
    }

    /**
     * Inspects Jetpack Compose ({@code AndroidComposeView}) and Meta Bloks/Litho virtual
     * accessibility nodes near the top of the screen so Settings screens without {@link TextView}
     * widgets (e.g. Spotify 9.x Compose Settings, Instagram 458 Bloks Settings) are detected reliably.
     */
    private static boolean matchesComposeOrVirtualSettingsHeader(View view) {
        try {
            android.view.accessibility.AccessibilityNodeProvider provider = view.getAccessibilityNodeProvider();
            if (provider == null) return false;
            int maxTopPx = Math.round(210f * view.getResources().getDisplayMetrics().density);
            android.graphics.Rect bounds = new android.graphics.Rect();
            for (int id = -1; id <= 32; id++) {
                android.view.accessibility.AccessibilityNodeInfo info = provider.createAccessibilityNodeInfo(id);
                if (info == null) continue;
                try {
                    CharSequence label = info.getText() != null ? info.getText() : info.getContentDescription();
                    if (label != null && label.length() >= 5 && label.length() <= 42) {
                        String t = label.toString().trim().toLowerCase(Locale.ROOT);
                        if (t.equals("settings")
                                || t.equals("cài đặt")
                                || t.equals("app settings")
                                || t.equals("cài đặt ứng dụng")
                                || t.equals("settings and privacy")
                                || t.equals("settings and activity")
                                || t.equals("cài đặt và quyền riêng tư")
                                || t.equals("cài đặt và hoạt động")
                                || t.equals("preferences")) {
                            info.getBoundsInScreen(bounds);
                            if (bounds.isEmpty() || (bounds.top >= 0 && bounds.top <= maxTopPx)) {
                                return true;
                            }
                        }
                    }
                } finally {
                    info.recycle();
                }
            }
        } catch (Throwable ignored) {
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
