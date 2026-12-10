package app.aqua.extension.facebook.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceScreen;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import app.aqua.extension.facebook.browser.FacebookExternalBrowser;
import app.aqua.extension.facebook.media.FacebookMediaDownloader;
import app.aqua.extension.facebook.privacy.FacebookPrivacy;
import app.aqua.extension.facebook.shared.FacebookEnv;
import app.aqua.extension.facebook.shared.FacebookUi;
import app.aqua.extension.facebook.ui.FacebookCleanUi;
import app.aqua.extension.facebook.ui.FacebookLiquidGlassNavBar;
import app.aqua.extension.facebook.update.FacebookPatchUpdateChecker;

/**
 * Exposes Aqua Settings exclusively inside Facebook's "Cài đặt và quyền riêng tư"
 * ("Settings & privacy") screen:
 * <ol>
 *   <li>A compact "Aqua" gear pill in the header and a native "Cài đặt Aqua" footer card inside
 *       modern Bloks {@code ImmersiveActivity} ("Cài đặt và quyền riêng tư").</li>
 *   <li>A native preference row inside legacy {@code SettingsActivity} (when opened).</li>
 * </ol>
 */
@SuppressWarnings({"unused", "deprecation"})
public final class FacebookSettingsPage {
    private static final String TAG = "AquaFbSettings";
    private static final String PREF_KEY = "aqua_fb_settings_entry";
    private static final int SETTINGS_FOOTER_TAG = 0x7A0C0011;
    private static final int IMMERSIVE_WATCH_TAG = 0x7A0C0013;
    private static final int IMMERSIVE_HEADER_BTN_TAG = 0x7A0C0014;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Method scrollOffsetMethod;
    private static Method scrollExtentMethod;
    private static Method scrollRangeMethod;

    private FacebookSettingsPage() { }

    /** Called from FbFragmentActivity.onResume() to keep context, cleaners, and UI hooks active. */
    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        FacebookEnv.init(activity);
        FacebookExternalBrowser.installClipboardCleaner(activity);
        FacebookPrivacy.clearFlagSecure(activity);
        FacebookCleanUi.onActivityResume(activity);
        FacebookMediaDownloader.onActivityResume(activity);
        String clsName = activity.getClass().getName();
        if (clsName.endsWith("FbMainTabActivity")) {
            if (FacebookSettings.liquidGlassNavRegistered()) {
                FacebookLiquidGlassNavBar.onActivityResume(activity);
            }
            FacebookPatchUpdateChecker.checkOnActivityResume(activity);
        } else if (clsName.endsWith("ImmersiveActivity")
            || clsName.contains("Settings")
            || clsName.contains("Bloks")) {
            installImmersiveSettingsWatcher(activity);
        }
    }

    /**
     * Watches Facebook's modern Bloks/React {@code ImmersiveActivity} (used for "Cài đặt và quyền
     * riêng tư" / "Settings & privacy" in Facebook 590+) and injects:
     * <ol>
     *   <li>A native Aqua gear button cleanly placed in the top-right header (next to Search), so
     *       it is immediately visible without scrolling.</li>
     *   <li>A native Facebook-styled "Cài đặt Aqua" footer card at the bottom of the Settings list.</li>
     * </ol>
     */
    private static void installImmersiveSettingsWatcher(Activity activity) {
        try {
            Window window = activity.getWindow();
            if (window == null) return;
            View decor = window.getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup decorGroup = (ViewGroup) decor;

            Runnable scan = () -> scanImmersiveSettingsScreen(activity, decorGroup);
            MAIN.postDelayed(scan, 160L);
            MAIN.postDelayed(scan, 520L);
            MAIN.postDelayed(scan, 1100L);

            if (Boolean.TRUE.equals(decorGroup.getTag(IMMERSIVE_WATCH_TAG))) return;
            decorGroup.setTag(IMMERSIVE_WATCH_TAG, Boolean.TRUE);

            final long[] lastScanMs = { 0L };
            ViewTreeObserver.OnGlobalLayoutListener listener = () -> {
                long now = android.os.SystemClock.uptimeMillis();
                if (now - lastScanMs[0] < 240L) return;
                lastScanMs[0] = now;
                scanImmersiveSettingsScreen(activity, decorGroup);
            };
            ViewTreeObserver vto = decorGroup.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.addOnGlobalLayoutListener(listener);
            }
        } catch (Throwable failure) {
            Log.d(TAG, "Immersive settings watcher skipped", failure);
        }
    }

    private static void scanImmersiveSettingsScreen(Activity activity, ViewGroup decor) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || !decor.isAttachedToWindow()) {
            return;
        }
        try {
            View headerAnchor = findSettingsHeaderView(decor, 0);
            View existingBtn = decor.findViewWithTag(IMMERSIVE_HEADER_BTN_TAG);
            View existingFooter = decor.findViewWithTag(SETTINGS_FOOTER_TAG);
            if (headerAnchor == null) {
                if (existingBtn != null) {
                    existingBtn.setVisibility(View.GONE);
                }
                if (existingFooter != null) {
                    existingFooter.setVisibility(View.GONE);
                }
                return;
            }

            View contentObj = activity.findViewById(android.R.id.content);
            if (!(contentObj instanceof FrameLayout)) return;
            FrameLayout contentRoot = (FrameLayout) contentObj;

            boolean dark = FacebookEnv.isDarkMode(activity, headerAnchor);
            boolean vi = FacebookEnv.isVietnamese(activity);

            // 1. Place compact "Aqua" gear button in top header (left of Search icon, aligned vertically with header).
            LinearLayout headerBtn;
            if (existingBtn instanceof LinearLayout) {
                headerBtn = (LinearLayout) existingBtn;
                headerBtn.setVisibility(View.VISIBLE);
            } else {
                headerBtn = buildHeaderAquaPill(activity, dark, vi);
                headerBtn.setTag(IMMERSIVE_HEADER_BTN_TAG);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.END
                );
                contentRoot.addView(headerBtn, lp);
            }

            int[] anchorLoc = new int[2];
            int[] rootLoc = new int[2];
            headerAnchor.getLocationOnScreen(anchorLoc);
            contentRoot.getLocationOnScreen(rootLoc);
            int headerCenterY = (anchorLoc[1] - rootLoc[1]) + (headerAnchor.getHeight() / 2);
            int btnH = headerBtn.getHeight() > 0 ? headerBtn.getHeight() : FacebookUi.dp(activity, 34);
            int topMargin = Math.max(FacebookUi.dp(activity, 8), headerCenterY - (btnH / 2));
            int rightMargin = FacebookUi.dp(activity, 56); // leaves clean room for Facebook's Search icon

            ViewGroup.LayoutParams rawLp = headerBtn.getLayoutParams();
            if (rawLp instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) rawLp;
                if (Math.abs(flp.topMargin - topMargin) > 2 || flp.rightMargin != rightMargin) {
                    flp.topMargin = topMargin;
                    flp.rightMargin = rightMargin;
                    headerBtn.setLayoutParams(flp);
                }
            }
            headerBtn.bringToFront();

            // 2. Also attach a native "Cài đặt Aqua" card at the bottom of the Settings scroll list.
            attachSettingsFooterRow(contentRoot);
        } catch (Throwable ignored) {
            // Never disrupt Facebook's Bloks Settings layout.
        }
    }

    private static LinearLayout buildHeaderAquaPill(Context ctx, boolean dark, boolean vi) {
        LinearLayout pill = new LinearLayout(ctx);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setClickable(true);
        pill.setFocusable(true);
        int padH = FacebookUi.dp(ctx, 10);
        int padV = FacebookUi.dp(ctx, 6);
        pill.setPadding(padH, padV, padH, padV);

        float radius = FacebookUi.dpF(ctx, 18f);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(dark ? 0xFF2D3A4F : 0xFFE7F3FF);
        bg.setCornerRadius(radius);
        bg.setStroke(Math.max(1, FacebookUi.dp(ctx, 1)), dark ? 0x554E9BFF : 0x440866FF);

        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(radius);
        pill.setBackground(new RippleDrawable(
            ColorStateList.valueOf(dark ? 0x33FFFFFF : 0x220866FF), bg, mask
        ));
        pill.setElevation(FacebookUi.dpF(ctx, 2f));

        AquaGearBadge icon = new AquaGearBadge(ctx, dark);
        int iconSize = FacebookUi.dp(ctx, 20);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(iconSize, iconSize);
        iconLp.rightMargin = FacebookUi.dp(ctx, 6);
        pill.addView(icon, iconLp);

        TextView label = new TextView(ctx);
        label.setText("Aqua");
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        label.setTextColor(dark ? 0xFF7BB4FF : 0xFF0866FF);
        pill.addView(label);

        pill.setOnClickListener(v -> {
            Activity host = FacebookEnv.activityOf(v.getContext());
            if (host == null) host = FacebookEnv.currentActivity();
            if (host != null) {
                showSettingsDialog(host);
            }
        });
        return pill;
    }

    private static View findSettingsHeaderView(View view, int depth) {
        if (view == null || depth > 16 || view.getVisibility() != View.VISIBLE) return null;
        if (view instanceof TextView) {
            CharSequence cs = ((TextView) view).getText();
            if (cs != null && isSettingsTitle(cs.toString())) {
                if (view.getHeight() > 0) return view;
            }
        }
        CharSequence cd = view.getContentDescription();
        if (cd != null && isSettingsTitle(cd.toString()) && view.getHeight() > 0) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View hit = findSettingsHeaderView(vg.getChildAt(i), depth + 1);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static boolean isSettingsTitle(String raw) {
        if (raw == null) return false;
        String s = raw.trim().toLowerCase(java.util.Locale.ROOT);
        return s.equals("cài đặt và quyền riêng tư")
            || s.equals("cài đặt & quyền riêng tư")
            || s.equals("settings & privacy")
            || s.equals("settings and privacy")
            || s.equals("cài đặt")
            || s.equals("settings")
            || (s.length() < 60 && (
                s.contains("cài đặt và quyền riêng tư")
                    || s.contains("settings & privacy")
                    || s.contains("settings and privacy")
            ));
    }

    /**
     * Attaches a native Facebook-styled "Cài đặt Aqua" row at the bottom of the
     * "Cài đặt và quyền riêng tư" scroll list, tracking the list 1:1 during scroll.
     */
    private static void attachSettingsFooterRow(FrameLayout container) {
        if (container == null) return;
        try {
            if (container.findViewWithTag(SETTINGS_FOOTER_TAG) != null) return;

            Context ctx = container.getContext();
            FacebookEnv.init(ctx);
            boolean dark = FacebookEnv.isDarkMode(ctx, container);
            boolean vi = FacebookEnv.isVietnamese(ctx);

            LinearLayout row = buildSettingsFooterRow(ctx, dark, vi);
            row.setTag(SETTINGS_FOOTER_TAG);
            row.setVisibility(View.INVISIBLE);

            int hMargin = FacebookUi.dp(ctx, 16);
            FrameLayout.LayoutParams rowLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
            );
            rowLp.leftMargin = hMargin;
            rowLp.rightMargin = hMargin;
            container.addView(row, rowLp);

            final int topGapPx = FacebookUi.dp(ctx, 10);
            final int bottomGapPx = FacebookUi.dp(ctx, 20);
            final java.util.concurrent.atomic.AtomicReference<WeakReference<ViewGroup>> scrollTargetRef =
                new java.util.concurrent.atomic.AtomicReference<>(new WeakReference<>(null));
            final int[] basePad = { 0 };
            final int[] lastAppliedPad = { -1 };

            ViewTreeObserver.OnPreDrawListener syncListener = () -> {
                try {
                    if (!container.isAttachedToWindow()) return true;
                    ViewGroup scrollable = scrollTargetRef.get().get();
                    if (scrollable == null || !scrollable.isAttachedToWindow()) {
                        scrollable = findMenuScrollable(container, row, 0);
                        if (scrollable != null) {
                            scrollTargetRef.set(new WeakReference<>(scrollable));
                            lastAppliedPad[0] = -1;
                        }
                    }
                    if (scrollable == null || scrollable.getHeight() <= 0) {
                        return true;
                    }

                    int rowHeight = row.getHeight();
                    if (rowHeight <= 0) {
                        rowHeight = FacebookUi.dp(ctx, 64);
                    }
                    int reservePx = topGapPx + rowHeight + bottomGapPx;

                    if (scrollable.getClipToPadding()) {
                        scrollable.setClipToPadding(false);
                    }
                    int currentPad = scrollable.getPaddingBottom();
                    if (currentPad != lastAppliedPad[0]) {
                        basePad[0] = currentPad;
                        lastAppliedPad[0] = basePad[0] + reservePx;
                        scrollable.setPadding(
                            scrollable.getPaddingLeft(),
                            scrollable.getPaddingTop(),
                            scrollable.getPaddingRight(),
                            lastAppliedPad[0]
                        );
                    }
                    int basePadBottom = basePad[0];

                    int scrollTopInRoot = computeTopOffsetInAncestor(scrollable, container);
                    int scrollHeight = scrollable.getHeight();
                    int maxChildBottom = 0;
                    for (int i = 0; i < scrollable.getChildCount(); i++) {
                        View c = scrollable.getChildAt(i);
                        if (c == null || c.getVisibility() == View.GONE) continue;
                        int b = c.getBottom() + Math.round(c.getTranslationY());
                        if (b > maxChildBottom) maxChildBottom = b;
                    }

                    int offset = readScrollMetric(scrollable, 0);
                    int extent = readScrollMetric(scrollable, 1);
                    int range = readScrollMetric(scrollable, 2);
                    boolean canScrollDown = scrollable.canScrollVertically(1);

                    boolean show = false;
                    float targetY = scrollTopInRoot + scrollHeight;

                    if (range > 0 && extent > 0 && range >= scrollHeight) {
                        int remainingPx = Math.max(0, range - (offset + extent));
                        if (!canScrollDown) remainingPx = 0;
                        if (remainingPx <= reservePx + FacebookUi.dp(ctx, 12)) {
                            float slotTop = scrollTopInRoot + scrollHeight - basePadBottom - rowHeight - bottomGapPx;
                            float fromRange = slotTop + remainingPx;
                            float fromChild = scrollTopInRoot + maxChildBottom + topGapPx;
                            targetY = (maxChildBottom > 0) ? Math.max(fromChild, fromRange) : fromRange;
                            show = targetY < (scrollTopInRoot + scrollHeight)
                                && (targetY + rowHeight) > scrollTopInRoot;
                        }
                    } else if (!canScrollDown && maxChildBottom > 0) {
                        targetY = scrollTopInRoot + maxChildBottom + topGapPx;
                        show = targetY < (scrollTopInRoot + scrollHeight)
                            && (targetY + rowHeight) > scrollTopInRoot;
                    }

                    if (show) {
                        if (row.getVisibility() != View.VISIBLE) {
                            row.setVisibility(View.VISIBLE);
                        }
                        if (Math.abs(row.getTranslationY() - targetY) > 0.5f) {
                            row.setTranslationY(targetY);
                        }
                        if (container.getChildCount() > 1
                            && container.getChildAt(container.getChildCount() - 1) != row) {
                            row.bringToFront();
                        }
                    } else if (row.getVisibility() == View.VISIBLE) {
                        row.setVisibility(View.INVISIBLE);
                    }
                } catch (Throwable ignored) {
                    // Never interfere with Facebook's Menu draw loop.
                }
                return true;
            };

            container.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    ViewTreeObserver vto = v.getViewTreeObserver();
                    if (vto.isAlive()) {
                        vto.removeOnPreDrawListener(syncListener);
                        vto.addOnPreDrawListener(syncListener);
                    }
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    ViewTreeObserver vto = v.getViewTreeObserver();
                    if (vto.isAlive()) {
                        vto.removeOnPreDrawListener(syncListener);
                    }
                }
            });

            ViewTreeObserver vto = container.getViewTreeObserver();
            if (vto.isAlive()) {
                vto.addOnPreDrawListener(syncListener);
            }
        } catch (Throwable failure) {
            Log.w(TAG, "Failed attaching Aqua Settings row to Bookmarks menu", failure);
        }
    }

    /** Builds a clean native Facebook Settings-styled card row placed at the bottom of Settings. */
    private static LinearLayout buildSettingsFooterRow(Context ctx, boolean dark, boolean vi) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClickable(true);
        row.setFocusable(true);
        int padH = FacebookUi.dp(ctx, 14);
        int padV = FacebookUi.dp(ctx, 12);
        row.setPadding(padH, padV, padH, padV);

        float radius = FacebookUi.dpF(ctx, 12f);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(dark ? 0xFF242526 : 0xFFFFFFFF);
        bg.setCornerRadius(radius);
        bg.setStroke(Math.max(1, FacebookUi.dp(ctx, 1)), dark ? 0x26FFFFFF : 0x16000000);

        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(radius);
        row.setBackground(new RippleDrawable(
            ColorStateList.valueOf(dark ? 0x28FFFFFF : 0x18000000), bg, mask
        ));
        row.setElevation(FacebookUi.dpF(ctx, 2f));

        AquaGearBadge icon = new AquaGearBadge(ctx, dark);
        int iconSize = FacebookUi.dp(ctx, 36);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(iconSize, iconSize);
        iconLp.rightMargin = FacebookUi.dp(ctx, 12);
        row.addView(icon, iconLp);

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(ctx);
        title.setText(vi ? "Cài đặt Aqua" : "Aqua Settings");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setTextColor(dark ? 0xFFE4E6EB : 0xFF050505);
        textCol.addView(title);

        TextView subtitle = new TextView(ctx);
        subtitle.setText(vi
            ? "Quảng cáo · Tải video · Liquid Glass · Quyền riêng tư"
            : "Ad blocker · Media download · Liquid Glass · Privacy");
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        subtitle.setTextColor(dark ? 0xFFB0B3B8 : 0xFF65676B);
        subtitle.setSingleLine(true);
        textCol.addView(subtitle);

        row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView chevron = new TextView(ctx);
        chevron.setText("›");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        chevron.setTextColor(dark ? 0xFFB0B3B8 : 0xFF65676B);
        chevron.setPadding(FacebookUi.dp(ctx, 8), 0, FacebookUi.dp(ctx, 2), 0);
        row.addView(chevron);

        row.setOnClickListener(v -> {
            Activity host = FacebookEnv.activityOf(v.getContext());
            if (host == null) host = FacebookEnv.mainTabActivity();
            if (host == null) host = FacebookEnv.currentActivity();
            if (host != null) {
                showSettingsDialog(host);
            }
        });
        return row;
    }

    private static ViewGroup findMenuScrollable(ViewGroup root, View skip, int depth) {
        if (root == null || depth > 10) return null;
        ViewGroup best = null;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child == skip || !(child instanceof ViewGroup)) continue;
            ViewGroup candidate = (ViewGroup) child;
            String name = candidate.getClass().getName();
            if (name.contains("RecyclerView") || candidate instanceof ScrollView || name.contains("NestedScrollView")) {
                if (best == null || candidate.getHeight() > best.getHeight()) {
                    best = candidate;
                }
            }
            ViewGroup nested = findMenuScrollable(candidate, skip, depth + 1);
            if (nested != null && (best == null || nested.getHeight() > best.getHeight())) {
                best = nested;
            }
        }
        return best;
    }

    private static int computeTopOffsetInAncestor(View child, ViewGroup ancestor) {
        int top = 0;
        View cur = child;
        int guard = 0;
        while (cur != null && cur != ancestor && guard++ < 16) {
            top += cur.getTop();
            ViewParent parent = cur.getParent();
            cur = parent instanceof View ? (View) parent : null;
        }
        return top;
    }

    private static int readScrollMetric(View view, int which) {
        try {
            Method m;
            if (which == 0) {
                if (scrollOffsetMethod == null) {
                    scrollOffsetMethod = View.class.getDeclaredMethod("computeVerticalScrollOffset");
                    scrollOffsetMethod.setAccessible(true);
                }
                m = scrollOffsetMethod;
            } else if (which == 1) {
                if (scrollExtentMethod == null) {
                    scrollExtentMethod = View.class.getDeclaredMethod("computeVerticalScrollExtent");
                    scrollExtentMethod.setAccessible(true);
                }
                m = scrollExtentMethod;
            } else {
                if (scrollRangeMethod == null) {
                    scrollRangeMethod = View.class.getDeclaredMethod("computeVerticalScrollRange");
                    scrollRangeMethod.setAccessible(true);
                }
                m = scrollRangeMethod;
            }
            Object result = m.invoke(view);
            return result instanceof Integer ? (Integer) result : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /** Called from SettingsActivity.onActivityCreate / onResume to inject the Aqua Settings row. */
    public static void attachToSettingsActivity(Activity activity) {
        if (activity == null) return;
        FacebookEnv.init(activity);
        MAIN.postDelayed(() -> {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                PreferenceScreen screen = findPreferenceScreen(activity);
                if (screen == null) return;
                if (screen.findPreference(PREF_KEY) != null) return;

                boolean vi = FacebookEnv.isVietnamese(activity);
                Preference entry = new Preference(activity);
                entry.setKey(PREF_KEY);
                entry.setOrder(-1000);
                entry.setTitle(vi ? "Cài đặt Aqua" : "Aqua Settings");
                entry.setSummary(vi
                    ? "Chặn quảng cáo, tải video/ảnh, thanh nổi trong suốt & quyền riêng tư"
                    : "Ad blocker, media downloader, translucent floating nav & privacy");
                entry.setOnPreferenceClickListener(pref -> {
                    showSettingsDialog(activity);
                    return true;
                });
                screen.addPreference(entry);
            } catch (Throwable failure) {
                Log.w(TAG, "Failed attaching Aqua Settings preference", failure);
            }
        }, 180L);
    }

    private static PreferenceScreen findPreferenceScreen(Activity activity) {
        if (activity instanceof PreferenceActivity) {
            PreferenceScreen ps = ((PreferenceActivity) activity).getPreferenceScreen();
            if (ps != null) return ps;
        }
        try {
            Field f = activity.getClass().getDeclaredField("A0E");
            f.setAccessible(true);
            Object val = f.get(activity);
            if (val instanceof PreferenceScreen) return (PreferenceScreen) val;
        } catch (Throwable ignored) {
            // Fall through.
        }
        return null;
    }

    /** Opens the dedicated Aqua Settings dialog screen. */
    public static void showSettingsDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            boolean dark = FacebookEnv.isDarkMode(activity, decor);
            boolean vi = FacebookEnv.isVietnamese(activity);

            Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_Light_NoActionBar);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);

            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(dark ? 0xFF18191A : 0xFFF0F2F5);

            // Top Header Bar
            LinearLayout header = new LinearLayout(activity);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setBackgroundColor(dark ? 0xFF242526 : 0xFFFFFFFF);
            int padH = FacebookUi.dp(activity, 18);
            int padV = FacebookUi.dp(activity, 14);
            header.setPadding(padH, padV, padV, padV);
            header.setOnApplyWindowInsetsListener((v, insets) -> {
                int topInset = insets.getSystemWindowInsetTop();
                v.setPadding(padH, padV + topInset, padV, padV);
                return insets;
            });
            header.setElevation(FacebookUi.dpF(activity, 3f));

            LinearLayout titleCol = new LinearLayout(activity);
            titleCol.setOrientation(LinearLayout.VERTICAL);
            titleCol.addView(FacebookUi.label(
                activity,
                vi ? "Cài đặt Aqua" : "Aqua Settings",
                18.5f,
                dark ? 0xFFE4E6EB : 0xFF050505,
                true
            ));
            String ver = FacebookPatchUpdateChecker.currentVersion();
            String subtitle = "Aqua Patches" + (ver != null && !ver.isEmpty() ? " v" + ver : "");
            titleCol.addView(FacebookUi.label(activity, subtitle, 12f, dark ? 0xFFB0B3B8 : 0xFF65676B, false));
            header.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView closeBtn = FacebookUi.label(activity, vi ? "Xong" : "Done", 15f, FacebookUi.accent(dark), true);
            closeBtn.setPadding(FacebookUi.dp(activity, 12), FacebookUi.dp(activity, 8), FacebookUi.dp(activity, 12), FacebookUi.dp(activity, 8));
            closeBtn.setOnClickListener(v -> dialog.dismiss());
            header.addView(closeBtn);
            root.addView(header);

            ScrollView scroll = new ScrollView(activity);
            LinearLayout content = new LinearLayout(activity);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(
                FacebookUi.dp(activity, 14),
                FacebookUi.dp(activity, 6),
                FacebookUi.dp(activity, 14),
                FacebookUi.dp(activity, 36)
            );

            // 1. Feed & Ad Blocker
            if (FacebookSettings.hideAdsRegistered()
                || FacebookSettings.focusModeRegistered()
                || FacebookSettings.disableAutoRefreshRegistered()) {
                FacebookUi.addCategoryHeader(content, activity, vi ? "Bảng tin & Quảng cáo" : "Feed & Ad Blocker", dark);
                LinearLayout card = FacebookUi.makeCard(activity, dark);
                boolean first = true;

                if (FacebookSettings.hideAdsRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Chặn bài quảng cáo (Sponsored)" : "Block Sponsored ads",
                        vi ? "Lọc bài Được tài trợ và Multi-Ads khỏi Bảng tin."
                            : "Filter Sponsored posts and Multi-Ads from News Feed.",
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_FEED_ADS, FacebookPrefs.DEFAULT_HIDE_FEED_ADS),
                        dark, !first,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_FEED_ADS, checked)
                    );
                    first = false;

                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn gợi ý rác (PYMK, Trang gợi ý)" : "Hide suggestions (PYMK, Pages)",
                        vi ? "Ẩn Gợi ý cho bạn, Những người bạn có thể biết & Quick Promotion."
                            : "Hide Suggested for you, People You May Know, and promotions.",
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_SUGGESTIONS, FacebookPrefs.DEFAULT_HIDE_SUGGESTIONS),
                        dark, true,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_SUGGESTIONS, checked)
                    );
                }

                if (FacebookSettings.focusModeRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Chế độ Tập trung bạn bè (Focus Mode)" : "Friends-Only Focus Mode",
                        vi ? "Ẩn Reels, tab Reels và nội dung khám phá từ trang lạ trên Bảng tin."
                            : "Hide Reels, Reels tab, and discovery posts from unfamiliar pages.",
                        FacebookPrefs.bool(activity, FacebookPrefs.FOCUS_MODE, FacebookPrefs.DEFAULT_FOCUS_MODE),
                        dark, !first,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.FOCUS_MODE, checked);
                            FacebookCleanUi.refresh(activity);
                        }
                    );
                    first = false;
                }

                if (FacebookSettings.disableAutoRefreshRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Chống tự động tải lại Bảng tin" : "Disable feed auto-refresh",
                        vi ? "Giữ nguyên vị trí đang đọc khi quay lại app; vẫn vuốt tải lại thủ công được."
                            : "Keep your scroll position on resume; manual pull-to-refresh still works.",
                        FacebookPrefs.bool(activity, FacebookPrefs.DISABLE_AUTO_REFRESH, FacebookPrefs.DEFAULT_DISABLE_AUTO_REFRESH),
                        dark, !first,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.DISABLE_AUTO_REFRESH, checked)
                    );
                }
                content.addView(card);
            }

            // 2. Privacy & Protection
            if (FacebookSettings.anonymousStoryViewRegistered()
                || FacebookSettings.allowScreenshotsRegistered()
                || FacebookSettings.antiStalkConfirmRegistered()) {
                FacebookUi.addCategoryHeader(content, activity, vi ? "Quyền riêng tư & Bảo vệ" : "Privacy & Protection", dark);
                LinearLayout card = FacebookUi.makeCard(activity, dark);
                boolean first = true;

                if (FacebookSettings.anonymousStoryViewRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Xem Story ẩn danh" : "Anonymous Story view",
                        vi ? "Xem Story bạn bè không gửi trạng thái đã xem."
                            : "View Stories without sending seen receipts.",
                        FacebookPrefs.bool(activity, FacebookPrefs.ANONYMOUS_STORY_VIEW, FacebookPrefs.DEFAULT_ANONYMOUS_STORY_VIEW),
                        dark, !first,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.ANONYMOUS_STORY_VIEW, checked)
                    );
                    first = false;
                }

                if (FacebookSettings.allowScreenshotsRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Vượt Khiên ảnh đại diện & Mở chụp màn hình" : "Allow screenshots & bypass Profile Guard",
                        vi ? "Gỡ FLAG_SECURE và Khiên bảo vệ ảnh đại diện (Bật/tắt trực tiếp)."
                            : "Remove FLAG_SECURE and Profile Picture Guard restrictions (Live).",
                        FacebookPrefs.bool(activity, FacebookPrefs.ALLOW_SCREENSHOTS, FacebookPrefs.DEFAULT_ALLOW_SCREENSHOTS),
                        dark, !first,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.ALLOW_SCREENSHOTS, checked);
                            FacebookPrivacy.refresh(activity);
                        }
                    );
                    first = false;
                }

                if (FacebookSettings.antiStalkConfirmRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Anti-Stalk: Hỏi trước khi Like / Kết bạn" : "Anti-Stalk: Confirm Like & Add Friend",
                        vi ? "Hiện hộp thoại xác nhận khi bấm Thích, Thêm bạn bè, Theo dõi hoặc Chọc."
                            : "Ask for confirmation before tapping Like, Add Friend, Follow, or Poke.",
                        FacebookPrefs.bool(activity, FacebookPrefs.ANTI_STALK_CONFIRM, FacebookPrefs.DEFAULT_ANTI_STALK_CONFIRM),
                        dark, !first,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.ANTI_STALK_CONFIRM, checked)
                    );
                }
                content.addView(card);
            }

            // 3. Utilities & Links
            if (FacebookSettings.mediaDownloaderRegistered()
                || FacebookSettings.copyEverythingRegistered()
                || FacebookSettings.externalBrowserRegistered()) {
                FacebookUi.addCategoryHeader(content, activity, vi ? "Tiện ích & Liên kết" : "Utilities & Links", dark);
                LinearLayout card = FacebookUi.makeCard(activity, dark);
                boolean first = true;

                if (FacebookSettings.mediaDownloaderRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Nút tải nhanh Video / Reels / Ảnh gốc" : "One-tap Media Downloader",
                        vi ? "Hiện nút nổi ↓ Tải khi xem Video, Reels, Story hoặc Ảnh (lưu vào thư mục Aqua)."
                            : "Show floating ↓ Save button on Videos, Reels, Stories, and Photos.",
                        FacebookPrefs.bool(activity, FacebookPrefs.MEDIA_DOWNLOADER, FacebookPrefs.DEFAULT_MEDIA_DOWNLOADER),
                        dark, !first,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.MEDIA_DOWNLOADER, checked);
                            FacebookMediaDownloader.refresh(activity);
                        }
                    );
                    first = false;
                }

                if (FacebookSettings.copyEverythingRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Sao chép chữ tự do (Nhấn giữ)" : "Copy post & comment text freely",
                        vi ? "Nhấn giữ bất kỳ bài viết, bình luận hoặc tiểu sử nào để chọn & sao chép."
                            : "Long-press any post, comment, or bio text to select and copy freely.",
                        FacebookPrefs.bool(activity, FacebookPrefs.COPY_EVERYTHING, FacebookPrefs.DEFAULT_COPY_EVERYTHING),
                        dark, !first,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.COPY_EVERYTHING, checked)
                    );
                    first = false;
                }

                if (FacebookSettings.externalBrowserRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Mở link bằng trình duyệt ngoài" : "Open links in external browser",
                        vi ? "Bỏ trình duyệt tích hợp Facebook, mở thẳng trình duyệt mặc định."
                            : "Bypass Facebook's in-app browser and open in your default browser.",
                        FacebookPrefs.bool(activity, FacebookPrefs.EXTERNAL_BROWSER, FacebookPrefs.DEFAULT_EXTERNAL_BROWSER),
                        dark, !first,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.EXTERNAL_BROWSER, checked)
                    );
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Xóa mã theo dõi liên kết (Clean Link)" : "Strip tracking params from links",
                        vi ? "Tự động xóa fbclid, mibextid, utm_* khi mở link hoặc sao chép liên kết."
                            : "Automatically remove fbclid, mibextid, utm_* on open and clipboard copy.",
                        FacebookPrefs.bool(activity, FacebookPrefs.CLEAN_LINKS, FacebookPrefs.DEFAULT_CLEAN_LINKS),
                        dark, true,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.CLEAN_LINKS, checked)
                    );
                }
                content.addView(card);
            }

            // 4. Interface & Navigation
            if (FacebookSettings.liquidGlassNavRegistered()
                || FacebookSettings.hideMetaAiRegistered()
                || FacebookSettings.hideNavTabsRegistered()
                || FacebookSettings.disableUpdatePromptsRegistered()) {
                FacebookUi.addCategoryHeader(content, activity, vi ? "Giao diện & Thanh điều hướng" : "Interface & Navigation", dark);
                LinearLayout card = FacebookUi.makeCard(activity, dark);
                boolean first = true;

                if (FacebookSettings.liquidGlassNavRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Chuyển thanh điều hướng xuống dưới (Bottom Bar)" : "Move navigation tabs to bottom",
                        vi ? "Đưa toàn bộ thanh tab Facebook xuống cạnh dưới màn hình giống iPhone (Tự làm mới ngay)."
                            : "Move Facebook's navigation tab bar to the bottom of the screen (Applies immediately).",
                        FacebookPrefs.bool(activity, FacebookPrefs.BOTTOM_NAV_BAR, FacebookPrefs.DEFAULT_BOTTOM_NAV_BAR),
                        dark, !first,
                        checked -> {
                            dialog.dismiss();
                            FacebookLiquidGlassNavBar.toggleBottomTabBar(activity, checked);
                        }
                    );
                    first = false;

                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Thanh điều hướng Kính lỏng (Liquid Glass)" : "Liquid Glass navigation bar",
                        vi ? "Kính lỏng khúc xạ GPU thời gian thực (Android 13+), nhún lò xo & tự ẩn khi cuộn."
                            : "Real-time GPU refraction glass bar (Android 13+), spring capsule & auto-hide on scroll.",
                        FacebookPrefs.bool(activity, FacebookPrefs.LIQUID_GLASS_NAV, FacebookPrefs.DEFAULT_LIQUID_GLASS_NAV),
                        dark, true,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.LIQUID_GLASS_NAV, checked);
                            FacebookLiquidGlassNavBar.refresh(activity);
                        }
                    );
                }

                if (FacebookSettings.hideMetaAiRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn Meta AI" : "Hide Meta AI",
                        vi ? "Ẩn gợi ý Meta AI trong bình luận, tìm kiếm và nút AI nổi."
                            : "Hide Meta AI comment pills, banners, search prompts, and buttons.",
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_META_AI, FacebookPrefs.DEFAULT_HIDE_META_AI),
                        dark, !first,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_META_AI, checked);
                            FacebookCleanUi.refresh(activity);
                        }
                    );
                    first = false;
                }

                if (FacebookSettings.hideNavTabsRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn tab Reels" : "Hide Reels tab",
                        null,
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_TAB_REELS, FacebookPrefs.DEFAULT_HIDE_TAB_REELS),
                        dark, !first,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_TAB_REELS, checked);
                            FacebookCleanUi.refresh(activity);
                        }
                    );
                    first = false;

                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn tab Video / Watch" : "Hide Video / Watch tab",
                        null,
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_TAB_VIDEO, FacebookPrefs.DEFAULT_HIDE_TAB_VIDEO),
                        dark, true,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_TAB_VIDEO, checked);
                            FacebookCleanUi.refresh(activity);
                        }
                    );

                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn tab Marketplace" : "Hide Marketplace tab",
                        null,
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_TAB_MARKETPLACE, FacebookPrefs.DEFAULT_HIDE_TAB_MARKETPLACE),
                        dark, true,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_TAB_MARKETPLACE, checked);
                            FacebookCleanUi.refresh(activity);
                        }
                    );

                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn tab Bạn bè (Friends)" : "Hide Friends tab",
                        null,
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_TAB_FRIENDS, FacebookPrefs.DEFAULT_HIDE_TAB_FRIENDS),
                        dark, true,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_TAB_FRIENDS, checked);
                            FacebookCleanUi.refresh(activity);
                        }
                    );

                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn tab Hẹn hò (Dating)" : "Hide Dating tab",
                        null,
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_TAB_DATING, FacebookPrefs.DEFAULT_HIDE_TAB_DATING),
                        dark, true,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_TAB_DATING, checked);
                            FacebookCleanUi.refresh(activity);
                        }
                    );
                }

                if (FacebookSettings.disableUpdatePromptsRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Chặn popup nhắc cập nhật" : "Disable update prompts",
                        vi ? "Ngăn Facebook tự hiện thông báo ép cập nhật ứng dụng."
                            : "Block in-app update dialogs and upgrade workers.",
                        FacebookPrefs.bool(activity, FacebookPrefs.DISABLE_UPDATE_PROMPTS, FacebookPrefs.DEFAULT_DISABLE_UPDATE_PROMPTS),
                        dark, !first,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.DISABLE_UPDATE_PROMPTS, checked)
                    );
                }
                content.addView(card);
            }

            // 5. Aqua Updates
            if (FacebookSettings.checkPatchUpdatesRegistered()) {
                FacebookUi.addCategoryHeader(content, activity, vi ? "Cập nhật Aqua" : "Aqua Updates", dark);
                LinearLayout card = FacebookUi.makeCard(activity, dark);
                FacebookUi.addSwitchRow(
                    card, activity,
                    vi ? "Tự động kiểm tra bản patch mới" : "Check for patch updates",
                    vi ? "Tự động kiểm tra bản phát hành Aqua mới trên GitHub."
                        : "Automatically check GitHub for newer Aqua patch releases.",
                    FacebookPrefs.bool(activity, FacebookPrefs.CHECK_PATCH_UPDATES, FacebookPrefs.DEFAULT_CHECK_PATCH_UPDATES),
                    dark, false,
                    checked -> FacebookPrefs.setBool(activity, FacebookPrefs.CHECK_PATCH_UPDATES, checked)
                );
                FacebookUi.addActionRow(
                    card, activity,
                    vi ? "Kiểm tra cập nhật ngay" : "Check for updates now",
                    ver != null && !ver.isEmpty() ? ("v" + ver) : null,
                    vi ? "Kiểm tra" : "Check",
                    dark, true,
                    v -> FacebookPatchUpdateChecker.checkNow(activity)
                );
                content.addView(card);
            }

            scroll.addView(content);
            root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            ));

            dialog.setContentView(root);
            dialog.show();
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(dark ? 0xFF18191A : 0xFFF0F2F5));
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            }
        } catch (Throwable failure) {
            Log.e(TAG, "Failed to open Facebook Aqua Settings dialog", failure);
        }
    }

    /** Crisp vector Aqua badge (soft Facebook blue circle + clean gear glyph) for the Menu pill. */
    private static final class AquaGearBadge extends View {
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        AquaGearBadge(Context context, boolean dark) {
            super(context);
            bgPaint.setColor(dark ? 0xFF2374E1 : 0xFF0866FF);
            fgPaint.setColor(Color.WHITE);
            fgPaint.setStyle(Paint.Style.STROKE);
            fgPaint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return;
            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float r = Math.min(w, h) * 0.5f;
            canvas.drawCircle(cx, cy, r, bgPaint);

            float gearR = r * 0.38f;
            fgPaint.setStrokeWidth(Math.max(2f, r * 0.16f));
            canvas.drawCircle(cx, cy, gearR, fgPaint);

            float inner = r * 0.44f;
            float outer = r * 0.62f;
            for (int i = 0; i < 6; i++) {
                double angle = Math.toRadians(i * 60.0);
                float cos = (float) Math.cos(angle);
                float sin = (float) Math.sin(angle);
                canvas.drawLine(
                    cx + cos * inner, cy + sin * inner,
                    cx + cos * outer, cy + sin * outer,
                    fgPaint
                );
            }
        }
    }
}
