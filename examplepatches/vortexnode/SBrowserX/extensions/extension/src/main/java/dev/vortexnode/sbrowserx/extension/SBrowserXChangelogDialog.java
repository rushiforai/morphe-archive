package dev.vortexnode.sbrowserx.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Path;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.net.Uri;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Method;

/**
 * Full-screen One UI Quick-Panel-style live blurred backdrop + sleek frosted-glass "What's New" sheet.
 * Shown once on first launch after updating SBrowserX.
 */
public final class SBrowserXChangelogDialog {
    public static final String CURRENT_VERSION = "1.6.5";
    private static final String ACK_KEY_VERSION = CURRENT_VERSION + "-release";
    private static volatile boolean sShowing = false;

    private SBrowserXChangelogDialog() {}

    public static boolean isShowing() {
        return sShowing;
    }

    public static void showIfNeeded(Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed() || sShowing) return;
        String seen = SBrowserXPrefs.getLastSeenChangelogVersion(act);
        if (ACK_KEY_VERSION.equals(seen)) return;
        final boolean freshInstall = isFreshInstall(act, seen);
        showInternal(act, freshInstall, false, false);
    }

    public static void showWhatsNew(Activity act) {
        showInternal(act, false, true, false);
    }

    public static void showVersionHistory(Activity act) {
        showInternal(act, false, true, true);
    }

    private static void showInternal(Activity act, boolean freshInstall, boolean manualMode, boolean scrollToHistory) {
        if (act == null || act.isFinishing() || act.isDestroyed() || sShowing) return;
        sShowing = true;
        try {
            final boolean night = SBrowserXHooks.isBrowserNightMode(act);
            final float d = act.getResources().getDisplayMetrics().density;
            final int oneUiBlue = night ? 0xFF3E82F7 : 0xFF0381FE;
            final int uncheckedCol = night ? 0xFF7B8190 : 0xFF9CA3AF;
            final int backdropTint = night ? 0x8C0D0F14 : 0x7AEEF0F5;
            final int sheetBg = night ? 0xE2171A23 : 0xEEFFFFFF;
            final int sheetBorder = night ? 0x26FFFFFF : 0x18000000;
            final int promoBg = night ? 0x36EF4444 : 0x16DC2626;
            final int promoBorder = night ? 0x80F87171 : 0x55DC2626;
            final int promoHeader = night ? 0xFFF87171 : 0xFFDC2626;

            final int addedBg = night ? 0x3010B981 : 0x16059669;
            final int addedBorder = night ? 0x7A34D399 : 0x55059669;
            final int addedHeader = night ? 0xFF34D399 : 0xFF059669;

            final int improvedBg = night ? 0x382563EB : 0x180381FE;
            final int improvedBorder = night ? 0x853E82F7 : 0x600381FE;
            final int improvedHeader = night ? 0xFF60A5FA : 0xFF0381FE;

            final int removedBg = night ? 0x309333EA : 0x167C3AED;
            final int removedBorder = night ? 0x7AC084FC : 0x557C3AED;
            final int removedHeader = night ? 0xFFC084FC : 0xFF7C3AED;

            // Card 5 (History accordion): Soft warm amber/gold (distinct from red/green/blue/purple)
            final int historyBg = night ? 0x2AEAB308 : 0x14D97706;
            final int historyBorder = night ? 0x70FBBF24 : 0x50D97706;
            final int historyHeader = night ? 0xFFFBBF24 : 0xFFD97706;

            // Card (Closed issues): Soft teal/cyan (distinct from red/green/blue/amber/purple)
            final int issuesBg = night ? 0x3014B8A6 : 0x160D9488;
            final int issuesBorder = night ? 0x7A2DD4BF : 0x550D9488;
            final int issuesHeader = night ? 0xFF2DD4BF : 0xFF0D9488;
            final int textPrimary = night ? 0xFFF8FAFC : 0xFF111827;
            final int textSecondary = night ? 0xFFD8DEE9 : 0xFF374151;

            SBrowserXStrings.updateUiContext(act);
            String lang = SBrowserXStrings.getAppLang(act);
            String[] L = freshInstall ? SBrowserXChangelogLocales.getWelcome(lang) : SBrowserXChangelogLocales.get(lang);
            String title = L[0];
            String hPromo = L[1];
            String promoBody = L[2];
            String hAdded = L[3];
            String addedBody = L[4];
            String hImproved = L[5];
            String improvedBody = L[6];
            String hRemoved = L[7];
            String removedBody = L[8];
            String cbText = L[9];
            String scrollHint = L[10];
            String hIssues = L.length >= 13 ? L[11] : null;
            String issuesBody = L.length >= 13 ? L[12] : null;

            // Full-screen blurred backdrop (One UI Quick Settings shade look)
            FrameLayout backdrop = new FrameLayout(act);
            backdrop.setLayoutParams(new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            backdrop.setBackgroundColor(backdropTint);
            applyOneUiWindowBlur(backdrop, 220, backdropTint);

            // Sleek frosted-glass sheet positioned slightly below vertical center
            LinearLayout root = new LinearLayout(act);
            root.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable rootBg = new GradientDrawable();
            rootBg.setColor(sheetBg);
            rootBg.setCornerRadius(dp(d, 28));
            rootBg.setStroke(Math.max(1, dp(d, 1)), sheetBorder);
            root.setBackground(rootBg);
            root.setPadding(dp(d, 20), dp(d, 20), dp(d, 20), dp(d, 16));

            // Header row with title + version pill
            LinearLayout headerRow = new LinearLayout(act);
            headerRow.setOrientation(LinearLayout.HORIZONTAL);
            headerRow.setGravity(Gravity.CENTER_VERTICAL);
            headerRow.setPadding(dp(d, 4), 0, dp(d, 4), dp(d, 14));

            TextView tvTitle = new TextView(act);
            tvTitle.setText(scrollToHistory
                    ? ("ru".equals(lang) ? "История версий" : ("uk".equals(lang) ? "Історія версій" : "Version history"))
                    : title);
            tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19.5f);
            tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tvTitle.setTextColor(textPrimary);
            headerRow.addView(tvTitle, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView badge = new TextView(act);
            badge.setText("v" + CURRENT_VERSION);
            if (scrollToHistory) {
                badge.setVisibility(View.GONE);
            }
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            badge.setTextColor(0xFFFFFFFF);
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(oneUiBlue);
            badgeBg.setCornerRadius(dp(d, 12));
            badge.setBackground(badgeBg);
            badge.setPadding(dp(d, 10), dp(d, 4), dp(d, 10), dp(d, 4));
            headerRow.addView(badge);
            root.addView(headerRow);

            // Scrollable cards area
            final ScrollView sv = new ScrollView(act);
            sv.setVerticalScrollBarEnabled(false);
            sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            final LinearLayout cards = new LinearLayout(act);
            cards.setOrientation(LinearLayout.VERTICAL);

            int cardStroke = Math.max(2, dp(d, 1));

            if (!scrollToHistory) {
                if (hPromo != null && !hPromo.isEmpty() && promoBody != null && !promoBody.isEmpty()) {
                    cards.addView(buildSectionCard(act, d, promoBg, promoBorder,
                            promoHeader, textPrimary, hPromo, promoBody, cardStroke, night, null));
                }
                if (hAdded != null && !hAdded.isEmpty() && addedBody != null && !addedBody.isEmpty()) {
                    cards.addView(buildSectionCard(act, d, addedBg, addedBorder,
                            addedHeader, textPrimary, hAdded, addedBody, cardStroke, night, null));
                }
                if (hImproved != null && !hImproved.isEmpty() && improvedBody != null && !improvedBody.isEmpty()) {
                    cards.addView(buildSectionCard(act, d, improvedBg, improvedBorder,
                            improvedHeader, textPrimary, hImproved, improvedBody, cardStroke, night, null));
                }
            }
            if (!manualMode && !freshInstall && hIssues != null && !hIssues.isEmpty() && issuesBody != null && !issuesBody.isEmpty()) {
                cards.addView(buildSectionCard(act, d, issuesBg, issuesBorder,
                        issuesHeader, textPrimary, hIssues, issuesBody, cardStroke));
            }
            if (!manualMode && !freshInstall) {
                cards.addView(buildCommunityCard(act, d, textPrimary, night, lang, cardStroke));
            }
            if (!manualMode && hRemoved != null && !hRemoved.isEmpty() && removedBody != null && !removedBody.isEmpty()) {
                cards.addView(buildSectionCard(act, d, removedBg, removedBorder,
                        removedHeader, textPrimary, hRemoved, removedBody, cardStroke));
            }
            final LinearLayout[] historyCardRef = new LinearLayout[] { null };
            if (scrollToHistory) {
                String[][] historyEntries = SBrowserXChangelogLocales.getHistory(lang);
                String historyTitle = SBrowserXChangelogLocales.getHistoryTitle(lang);
                if (historyEntries != null && historyEntries.length > 0) {
                    LinearLayout hc = buildHistoryAccordionCard(act, d, historyBg, historyBorder,
                            historyHeader, textPrimary, textSecondary, night, historyTitle, historyEntries, cardStroke, scrollToHistory);
                    historyCardRef[0] = hc;
                    cards.addView(hc);
                }
            }

            sv.addView(cards);
            int maxScrollH = Math.round(act.getResources().getDisplayMetrics().heightPixels * 0.54f);
            root.addView(sv, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, maxScrollH));

            // Scroll hint (shown only while content needs scrolling)
            final TextView tvHint = new TextView(act);
            tvHint.setText(scrollHint);
            tvHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            tvHint.setTextColor(oneUiBlue);
            tvHint.setGravity(Gravity.CENTER);
            tvHint.setPadding(0, dp(d, 6), 0, 0);
            tvHint.setVisibility(View.GONE);
            root.addView(tvHint);

            // One UI Blue Checkbox
            ColorStateList cbTint = new ColorStateList(
                    new int[][] { new int[] { android.R.attr.state_checked }, new int[] {} },
                    new int[] { oneUiBlue, uncheckedCol });
            final CheckBox cb = new CheckBox(act);
            cb.setText(cbText);
            cb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            cb.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            cb.setTextColor(textPrimary);
            cb.setButtonTintList(cbTint);
            cb.setPadding(dp(d, 6), dp(d, 10), 0, dp(d, 10));
            root.addView(cb);

            // Pill-shaped One UI OK button
            final TextView okBtn = new TextView(act);
            okBtn.setText("OK");
            okBtn.setGravity(Gravity.CENTER);
            okBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            okBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            okBtn.setPadding(0, dp(d, 12), 0, dp(d, 12));
            final GradientDrawable okBg = new GradientDrawable();
            okBg.setCornerRadius(dp(d, 22));
            okBg.setColor(night ? 0x336B7280 : 0x269CA3AF);
            okBtn.setBackground(okBg);
            okBtn.setTextColor(uncheckedCol);
            okBtn.setEnabled(false);
            root.addView(okBtn, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            // Center horizontally and shift slightly below vertical center (One UI ergonomic position)
            int sheetW = Math.round(act.getResources().getDisplayMetrics().widthPixels * 0.92f);
            FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                    sheetW, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
            sheetLp.topMargin = dp(d, 30);
            backdrop.addView(root, sheetLp);

            // Smart scroll-to-bottom lock (automatic update popup only; manual view is immediately dismissible)
            final boolean[] unlocked = new boolean[] { manualMode };
            if (manualMode) {
                cb.setVisibility(View.GONE);
                tvHint.setVisibility(View.GONE);
                okBtn.setEnabled(true);
                okBg.setColor(oneUiBlue);
                okBtn.setTextColor(0xFFFFFFFF);
            } else {
                Runnable checkScrollBottom = () -> {
                    if (unlocked[0]) return;
                    int contentH = cards.getHeight();
                    int viewH = sv.getHeight();
                    if (viewH <= 0) return;
                    if (contentH <= viewH + dp(d, 12) || (sv.getScrollY() + viewH) >= contentH - dp(d, 24)) {
                        unlocked[0] = true;
                        cb.setEnabled(true);
                        cb.setAlpha(1.0f);
                        tvHint.setVisibility(View.GONE);
                    } else {
                        cb.setEnabled(false);
                        cb.setAlpha(0.42f);
                        tvHint.setVisibility(View.VISIBLE);
                    }
                };
                sv.post(checkScrollBottom);
                sv.getViewTreeObserver().addOnScrollChangedListener(checkScrollBottom::run);
            }

            final Dialog dlg = new Dialog(act, android.R.style.Theme_Translucent_NoTitleBar);
            dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dlg.setContentView(backdrop);
            dlg.setCancelable(manualMode);
            dlg.setCanceledOnTouchOutside(manualMode);
            if (manualMode) {
                backdrop.setOnClickListener(v -> dlg.dismiss());
                root.setOnClickListener(v -> {});
            }
            if (scrollToHistory && historyCardRef[0] != null) {
                sv.postDelayed(() -> {
                    try {
                        sv.smoothScrollTo(0, historyCardRef[0].getTop());
                    } catch (Throwable ignored) {}
                }, 120L);
            }

            Window win = dlg.getWindow();
            if (win != null) {
                win.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
                win.setStatusBarColor(0x00000000);
                win.setNavigationBarColor(0x00000000);
                win.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                if (Build.VERSION.SDK_INT >= 31) {
                    win.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                    try {
                        WindowManager.LayoutParams lp = win.getAttributes();
                        lp.setBlurBehindRadius(90);
                        win.setAttributes(lp);
                    } catch (Throwable ignored) {}
                }
            }

            cb.setOnCheckedChangeListener((btn, checked) -> {
                okBtn.setEnabled(checked);
                okBg.setColor(checked ? oneUiBlue : (night ? 0x336B7280 : 0x269CA3AF));
                okBtn.setTextColor(checked ? 0xFFFFFFFF : uncheckedCol);
            });

            okBtn.setOnClickListener(v -> {
                if (!manualMode) {
                    SBrowserXPrefs.setLastSeenChangelogVersion(act, ACK_KEY_VERSION);
                }
                dlg.dismiss();
            });

            dlg.setOnDismissListener(di -> sShowing = false);
            dlg.show();
        } catch (Throwable t) {
            sShowing = false;
        }
    }

    private static LinearLayout buildCommunityCard(Activity act, float d, int textPrimary, boolean night, String lang, int strokePx) {
        String header = SBrowserXChangelogLocales.getCommunityHeader(lang);
        String body = SBrowserXChangelogLocales.getCommunityBody(lang);
        int bgCol = night ? 0x2826A5E4 : 0x140284C7;
        int borderCol = night ? 0x7A38BDF8 : 0x550284C7;
        int headerCol = night ? 0xFF38BDF8 : 0xFF0284C7;
        LinearLayout card = buildSectionCard(act, d, bgCol, borderCol,
                headerCol, textPrimary, header, body, strokePx, night, null);

        final String tgUrl = SBrowserXSupportDialog.TELEGRAM_URL;
        final String ghUrl = "https://github.com/vortexnode/SBrowserX";

        LinearLayout btnRow = new LinearLayout(act);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(d, 12);

        TextView tgBtn = new TextView(act);
        tgBtn.setText("Telegram");
        tgBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tgBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tgBtn.setTextColor(0xFFFFFFFF);
        tgBtn.setGravity(Gravity.CENTER);
        tgBtn.setPadding(dp(d, 12), dp(d, 9), dp(d, 12), dp(d, 9));
        GradientDrawable tgBg = new GradientDrawable();
        tgBg.setColor(0xFF26A5E4);
        tgBg.setCornerRadius(dp(d, 16));
        tgBtn.setBackground(tgBg);
        tgBtn.setOnClickListener(v -> openUrl(act, tgUrl));
        LinearLayout.LayoutParams tglp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tglp.rightMargin = dp(d, 6);
        btnRow.addView(tgBtn, tglp);

        TextView ghBtn = new TextView(act);
        ghBtn.setText("GitHub");
        ghBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        ghBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        ghBtn.setTextColor(0xFFFFFFFF);
        ghBtn.setGravity(Gravity.CENTER);
        ghBtn.setPadding(dp(d, 12), dp(d, 9), dp(d, 12), dp(d, 9));
        GradientDrawable ghBg = new GradientDrawable();
        ghBg.setColor(night ? 0xFF7C3AED : 0xFF6D28D9);
        ghBg.setCornerRadius(dp(d, 16));
        ghBtn.setBackground(ghBg);
        ghBtn.setOnClickListener(v -> openUrl(act, ghUrl));
        LinearLayout.LayoutParams ghlp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        ghlp.leftMargin = dp(d, 6);
        btnRow.addView(ghBtn, ghlp);

        card.addView(btnRow, rlp);
        return card;
    }

    private static void openUrl(Activity act, String url) {
        if (url != null && url.contains("t.me/")) {
            try {
                act.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                return;
            } catch (Throwable ignored) {}
        }
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.setPackage(act.getPackageName());
            act.startActivity(i);
        } catch (Throwable t) {
            try {
                act.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (Throwable ignored) {}
        }
    }

    private static boolean isFreshInstall(Activity act, String seen) {
        if (seen != null && !seen.isEmpty()) return false;
        try {
            android.content.pm.PackageInfo pi = act.getPackageManager().getPackageInfo(act.getPackageName(), 0);
            if (pi != null && pi.firstInstallTime > 0 && pi.lastUpdateTime > pi.firstInstallTime + 5000L) {
                return false;
            }
        } catch (Throwable ignored) {}
        return true;
    }

    private static void applyOneUiWindowBlur(View view, int radius, int tintColor) {
        if (view == null) return;
        try {
            Class<?> blurInfoCls = Class.forName("android.view.SemBlurInfo");
            Class<?> builderCls = Class.forName("android.view.SemBlurInfo$Builder");
            Object builder = builderCls.getConstructor(int.class).newInstance(0); // BLUR_MODE_WINDOW
            try { builderCls.getMethod("setRadius", int.class).invoke(builder, radius); } catch (Throwable ignored) {}
            try { builderCls.getMethod("setBackgroundColor", int.class).invoke(builder, tintColor); } catch (Throwable ignored) {}
            Object info = builderCls.getMethod("build").invoke(builder);
            Method setBlur = View.class.getMethod("semSetBlurInfo", blurInfoCls);
            setBlur.invoke(view, info);
        } catch (Throwable ignored) {}
    }

    private static LinearLayout buildSectionCard(
            Activity act, float d, int bgColor, int strokeColor, int headerColor,
            int bodyColor, String header, String body, int strokePx
    ) {
        return buildSectionCard(act, d, bgColor, strokeColor, headerColor, bodyColor, header, body, strokePx, true, null);
    }

    private static LinearLayout buildSectionCard(
            Activity act, float d, int bgColor, int strokeColor, int headerColor,
            int bodyColor, String header, String body, int strokePx, boolean night, String[] mediaKeys
    ) {
        LinearLayout card = new LinearLayout(act);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setCornerRadius(dp(d, 20));
        gd.setStroke(strokePx, strokeColor);
        card.setBackground(gd);
        card.setPadding(dp(d, 16), dp(d, 14), dp(d, 16), dp(d, 14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(d, 10);
        card.setLayoutParams(lp);

        TextView tvH = new TextView(act);
        tvH.setText(header);
        tvH.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.2f);
        tvH.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvH.setTextColor(headerColor);
        tvH.setPadding(0, 0, 0, dp(d, 6));
        card.addView(tvH);

        if (body != null && body.contains("[[img:")) {
            String[] parts = body.split("\n\n");
            StringBuilder textBuf = new StringBuilder();
            boolean firstBlock = true;
            for (int pIdx = 0; pIdx < parts.length; pIdx++) {
                String part = parts[pIdx].trim();
                if (part.startsWith("[[img:") && part.endsWith("]]")) {
                    if (textBuf.length() > 0) {
                        TextView tvPart = new TextView(act);
                        tvPart.setText(textBuf.toString());
                        tvPart.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
                        tvPart.setLineSpacing(dp(d, 3), 1.04f);
                        tvPart.setTextColor(bodyColor);
                        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                        if (!firstBlock) tlp.topMargin = dp(d, 10);
                        card.addView(tvPart, tlp);
                        textBuf.setLength(0);
                        firstBlock = false;
                    }
                    final String mKey = part.substring(6, part.length() - 2).trim();
                    final boolean isAnim = SBrowserXChangelogMedia.isAnimated(mKey);
                    final android.graphics.drawable.Drawable animDr = isAnim ? SBrowserXChangelogMedia.decodeDrawable(act, mKey) : null;
                    final Bitmap bmp = (animDr == null) ? SBrowserXChangelogMedia.decode(act, mKey) : null;
                    if (animDr != null || bmp != null) {
                        boolean isWide = (bmp != null) && (bmp.getWidth() > bmp.getHeight() * 2);
                        FrameLayout imgBox = new FrameLayout(act);
                        GradientDrawable ibBg = new GradientDrawable();
                        ibBg.setCornerRadius(dp(d, 14));
                        ibBg.setColor(night ? 0x33000000 : 0x14000000);
                        ibBg.setStroke(Math.max(1, dp(d, 1)), night ? 0x38FFFFFF : 0x28000000);
                        imgBox.setBackground(ibBg);
                        imgBox.setClipToOutline(true);
                        imgBox.setPadding(dp(d, 1), dp(d, 1), dp(d, 1), dp(d, 1));
                        imgBox.setClickable(true);

                        ImageView iv = new ImageView(act);
                        if (animDr != null) {
                            iv.setImageDrawable(animDr);
                        } else {
                            iv.setImageBitmap(bmp);
                        }
                        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                        iv.setAdjustViewBounds(true);
                        if (!isWide) {
                            iv.setMaxHeight(dp(d, 250));
                        }
                        iv.setOnClickListener(v -> showZoomedMedia(act, mKey, bmp, d));
                        imgBox.addView(iv, new FrameLayout.LayoutParams(
                                isWide ? FrameLayout.LayoutParams.MATCH_PARENT : FrameLayout.LayoutParams.WRAP_CONTENT,
                                FrameLayout.LayoutParams.WRAP_CONTENT,
                                Gravity.CENTER));
                        imgBox.addView(makeExpandBadge(act, d), makeExpandBadgeLp(d));
                        imgBox.setOnClickListener(v -> showZoomedMedia(act, mKey, bmp, d));

                        LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(
                                isWide ? LinearLayout.LayoutParams.MATCH_PARENT : LinearLayout.LayoutParams.WRAP_CONTENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT);
                        if (!isWide) boxLp.gravity = Gravity.CENTER_HORIZONTAL;
                        boxLp.topMargin = dp(d, 8);
                        boxLp.bottomMargin = dp(d, 2);
                        card.addView(imgBox, boxLp);
                        firstBlock = false;
                    }
                } else {
                    if (textBuf.length() > 0) textBuf.append("\n\n");
                    textBuf.append(part);
                }
            }
            if (textBuf.length() > 0) {
                TextView tvPart = new TextView(act);
                tvPart.setText(textBuf.toString());
                tvPart.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
                tvPart.setLineSpacing(dp(d, 3), 1.04f);
                tvPart.setTextColor(bodyColor);
                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                if (!firstBlock) tlp.topMargin = dp(d, 10);
                card.addView(tvPart, tlp);
            }
        } else {
            TextView tvB = new TextView(act);
            tvB.setText(body);
            tvB.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            tvB.setLineSpacing(dp(d, 3), 1.04f);
            tvB.setTextColor(bodyColor);
            card.addView(tvB);
        }

        if (mediaKeys != null && mediaKeys.length > 0) {
            Bitmap[] bmps = new Bitmap[mediaKeys.length];
            int validCount = 0;
            for (int i = 0; i < mediaKeys.length; i++) {
                bmps[i] = SBrowserXChangelogMedia.decode(act, mediaKeys[i]);
                if (bmps[i] != null) validCount++;
            }
            if (validCount > 0) {
                LinearLayout mediaCol = new LinearLayout(act);
                mediaCol.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams mcLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                mcLp.topMargin = dp(d, 12);
                mediaCol.setLayoutParams(mcLp);

                int imgBorder = night ? 0x38FFFFFF : 0x28000000;
                LinearLayout currentRow = null;
                int rowCount = 0;
                int colRowsAdded = 0;

                for (int i = 0; i < bmps.length; i++) {
                    final Bitmap bmp = bmps[i];
                    if (bmp == null) continue;
                    boolean isWide = bmp.getWidth() > bmp.getHeight() * 2;

                    FrameLayout imgBox = new FrameLayout(act);
                    GradientDrawable ibBg = new GradientDrawable();
                    ibBg.setCornerRadius(dp(d, 14));
                    ibBg.setColor(night ? 0x33000000 : 0x14000000);
                    ibBg.setStroke(Math.max(1, dp(d, 1)), imgBorder);
                    imgBox.setBackground(ibBg);
                    imgBox.setClipToOutline(true);
                    imgBox.setPadding(dp(d, 1), dp(d, 1), dp(d, 1), dp(d, 1));

                    ImageView iv = new ImageView(act);
                    iv.setImageBitmap(bmp);
                    iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    iv.setAdjustViewBounds(true);
                    imgBox.addView(iv, new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));
                    imgBox.addView(makeExpandBadge(act, d), makeExpandBadgeLp(d));
                    imgBox.setOnClickListener(v -> showZoomedPreview(act, bmp, d));

                    if (isWide) {
                        currentRow = null;
                        rowCount = 0;
                        LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                        if (colRowsAdded > 0) boxLp.topMargin = dp(d, 8);
                        mediaCol.addView(imgBox, boxLp);
                        colRowsAdded++;
                    } else {
                        if (currentRow == null || rowCount >= 2) {
                            currentRow = new LinearLayout(act);
                            currentRow.setOrientation(LinearLayout.HORIZONTAL);
                            currentRow.setGravity(Gravity.CENTER_VERTICAL);
                            LinearLayout.LayoutParams rlLp = new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                            if (colRowsAdded > 0) rlLp.topMargin = dp(d, 8);
                            mediaCol.addView(currentRow, rlLp);
                            colRowsAdded++;
                            rowCount = 0;
                        }
                        LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                        if (rowCount > 0) boxLp.leftMargin = dp(d, 8);
                        currentRow.addView(imgBox, boxLp);
                        rowCount++;
                    }
                }
                if (colRowsAdded > 0) {
                    card.addView(mediaCol);
                }
            }
        }
        return card;
    }

    private static void showZoomedPreview(Activity act, Bitmap bmp, float d) {
        showZoomedMedia(act, null, bmp, d);
    }

    private static void showZoomedMedia(Activity act, String mediaKey, Bitmap bmp, float d) {
        android.graphics.drawable.Drawable animDr = (mediaKey != null && SBrowserXChangelogMedia.isAnimated(mediaKey))
                ? SBrowserXChangelogMedia.decodeDrawable(act, mediaKey) : null;
        if (act == null || (animDr == null && bmp == null) || act.isFinishing()) return;
        try {
            final Dialog zoomDlg = new Dialog(act, android.R.style.Theme_Translucent_NoTitleBar);
            zoomDlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
            FrameLayout wrap = new FrameLayout(act);
            wrap.setBackgroundColor(0xCC0A0C12);
            wrap.setPadding(dp(d, 20), dp(d, 36), dp(d, 20), dp(d, 36));
            wrap.setOnClickListener(v -> zoomDlg.dismiss());

            FrameLayout frame = new FrameLayout(act);
            GradientDrawable fBg = new GradientDrawable();
            fBg.setCornerRadius(dp(d, 20));
            fBg.setStroke(dp(d, 1), 0x44FFFFFF);
            frame.setBackground(fBg);
            frame.setClipToOutline(true);

            ImageView iv = new ImageView(act);
            if (animDr != null) {
                iv.setImageDrawable(animDr);
            } else {
                iv.setImageBitmap(bmp);
            }
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setAdjustViewBounds(true);
            iv.setMaxHeight(Math.round(act.getResources().getDisplayMetrics().heightPixels * 0.82f));
            iv.setOnClickListener(v -> zoomDlg.dismiss());
            frame.addView(iv, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));

            wrap.addView(frame, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            zoomDlg.setContentView(wrap);
            if (zoomDlg.getWindow() != null) {
                zoomDlg.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            }
            zoomDlg.show();
        } catch (Throwable ignored) {}
    }

    private static LinearLayout buildHistoryAccordionCard(
            Activity act, float d, int bgColor, int strokeColor, int headerColor,
            int textPrimary, int textSecondary, boolean night, String sectionTitle,
            String[][] entries, int strokePx, boolean startExpanded
    ) {
        LinearLayout card = new LinearLayout(act);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setCornerRadius(dp(d, 20));
        gd.setStroke(strokePx, strokeColor);
        card.setBackground(gd);
        card.setPadding(dp(d, 16), dp(d, 12), dp(d, 16), dp(d, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(d, 10);
        card.setLayoutParams(lp);

        LinearLayout outerHdr = new LinearLayout(act);
        outerHdr.setOrientation(LinearLayout.HORIZONTAL);
        outerHdr.setGravity(Gravity.CENTER_VERTICAL);
        outerHdr.setPadding(0, dp(d, 2), 0, dp(d, 2));

        TextView tvH = new TextView(act);
        tvH.setText(sectionTitle);
        tvH.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.2f);
        tvH.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvH.setTextColor(headerColor);
        outerHdr.addView(tvH, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        final TextView tvOuterArrow = new TextView(act);
        tvOuterArrow.setText(startExpanded ? "▾" : "▸");
        tvOuterArrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        tvOuterArrow.setTextColor(headerColor);
        tvOuterArrow.setPadding(dp(d, 8), 0, 0, 0);
        outerHdr.addView(tvOuterArrow);
        card.addView(outerHdr);

        final LinearLayout listContainer = new LinearLayout(act);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPadding(0, dp(d, 8), 0, 0);
        listContainer.setVisibility(startExpanded ? View.VISIBLE : View.GONE);
        card.addView(listContainer);

        final java.util.List<Runnable> collapseChildren = new java.util.ArrayList<>();
        outerHdr.setOnClickListener(v -> {
            boolean opening = listContainer.getVisibility() != View.VISIBLE;
            listContainer.setVisibility(opening ? View.VISIBLE : View.GONE);
            tvOuterArrow.setText(opening ? "▾" : "▸");
            if (!opening) {
                for (Runnable r : collapseChildren) r.run();
            }
        });

        int divCol = night ? 0x22FFFFFF : 0x18000000;
        for (int i = 0; i < entries.length; i++) {
            String ver = entries[i][0];
            String shortTitle = entries[i][1];
            String details = entries[i][2];

            if (i > 0) {
                View div = new View(act);
                div.setBackgroundColor(divCol);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, dp(d, 1)));
                dlp.topMargin = dp(d, 4);
                dlp.bottomMargin = dp(d, 4);
                listContainer.addView(div, dlp);
            }

            LinearLayout rowHdr = new LinearLayout(act);
            rowHdr.setOrientation(LinearLayout.HORIZONTAL);
            rowHdr.setGravity(Gravity.CENTER_VERTICAL);
            rowHdr.setPadding(0, dp(d, 6), 0, dp(d, 6));

            TextView tvVer = new TextView(act);
            tvVer.setText(ver);
            tvVer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            tvVer.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tvVer.setTextColor(headerColor);
            tvVer.setPadding(0, 0, dp(d, 8), 0);
            rowHdr.addView(tvVer);

            TextView tvShort = new TextView(act);
            tvShort.setText(shortTitle);
            tvShort.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.8f);
            tvShort.setTextColor(textPrimary);
            rowHdr.addView(tvShort, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            final TextView tvArrow = new TextView(act);
            tvArrow.setText("▸");
            tvArrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            tvArrow.setTextColor(headerColor);
            tvArrow.setPadding(dp(d, 8), 0, 0, 0);
            rowHdr.addView(tvArrow);

            final LinearLayout bodyWrap = new LinearLayout(act);
            bodyWrap.setOrientation(LinearLayout.VERTICAL);
            bodyWrap.setVisibility(View.GONE);
            bodyWrap.setPadding(0, dp(d, 2), 0, dp(d, 8));

            final TextView tvBody = new TextView(act);
            tvBody.setText(details);
            tvBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            tvBody.setLineSpacing(dp(d, 2), 1.04f);
            tvBody.setTextColor(textSecondary);
            bodyWrap.addView(tvBody);

            final String[] vMediaKeys = getHistoryMediaKeys(ver, night);
            final LinearLayout mediaWrap = new LinearLayout(act);
            mediaWrap.setOrientation(LinearLayout.VERTICAL);
            mediaWrap.setVisibility(View.GONE);
            bodyWrap.addView(mediaWrap);

            rowHdr.setOnClickListener(v -> {
                boolean opening = bodyWrap.getVisibility() != View.VISIBLE;
                bodyWrap.setVisibility(opening ? View.VISIBLE : View.GONE);
                tvArrow.setText(opening ? "▾" : "▸");
                if (opening) {
                    if (vMediaKeys != null && vMediaKeys.length > 0 && mediaWrap.getChildCount() == 0) {
                        populateHistoryMediaLazy(act, d, night, vMediaKeys, mediaWrap);
                    }
                    if (mediaWrap.getChildCount() > 0) {
                        mediaWrap.setVisibility(View.VISIBLE);
                    }
                } else {
                    mediaWrap.removeAllViews();
                    mediaWrap.setVisibility(View.GONE);
                }
            });

            collapseChildren.add(() -> {
                bodyWrap.setVisibility(View.GONE);
                tvArrow.setText("▸");
                mediaWrap.removeAllViews();
                mediaWrap.setVisibility(View.GONE);
            });
            listContainer.addView(rowHdr);
            listContainer.addView(bodyWrap);
        }
        return card;
    }


    private static String[] getHistoryMediaKeys(String ver, boolean night) {
        if (ver == null) return null;
        if (ver.startsWith("v1.6.5")) {
            return new String[] {
                "v165_wp_settings", "v165_wp_gallery"
            };
        }
        if (ver.startsWith("v1.6.4")) {
            return new String[] {
                "v164_tile_row", "v164_tile_dialog"
            };
        }
        if (ver.startsWith("v1.6.1")) {
            return new String[] {
                "v161_va_mute", "v161_tabs_longpress", "v161_pip_audio", "v161_shortcuts_anim"
            };
        }
        if (ver.startsWith("v1.6.0")) {
            return new String[] {
                "v160_pill_gray", "v160_pill_blue", "v160_va_settings",
                "v160_bing_gallery", "v160_debug_logs", "v160_sp_longpress"
            };
        }
        if (ver.startsWith("v1.5.0")) {
            return new String[] { "oneglass_icon" };
        }
        if (ver.startsWith("v1.4.9")) {
            return new String[] { "webapk_patches", "webapk_youtube" };
        }
        if (ver.startsWith("v1.4.8")) {
            return new String[] {
                "va_bar", "va_speed",
                night ? "va_menu_dark" : "va_menu_light",
                night ? "va_stream_dark" : "va_stream_light",
                night ? "va_sleep_dark" : "va_sleep_light",
                night ? "va_dtap_dark" : "va_dtap_light",
                night ? "va_settings_dark" : "va_settings_light"
            };
        }
        return null;
    }

    private static void populateHistoryMediaLazy(
            Activity act, float d, boolean night, String[] keys, LinearLayout container
    ) {
        int imgBorder = night ? 0x38FFFFFF : 0x28000000;
        LinearLayout currentRow = null;
        int rowCount = 0;
        int rowsAdded = 0;
        container.setPadding(0, dp(d, 8), 0, 0);

        for (int i = 0; i < keys.length; i++) {
            final String mKey = keys[i];
            final boolean isAnim = SBrowserXChangelogMedia.isAnimated(mKey);
            final android.graphics.drawable.Drawable animDr = isAnim ? SBrowserXChangelogMedia.decodeDrawable(act, mKey) : null;
            final Bitmap bmp = (animDr == null) ? SBrowserXChangelogMedia.decode(act, mKey) : null;
            if (animDr == null && bmp == null) continue;

            boolean isWide = (animDr != null) || (bmp != null && bmp.getWidth() > bmp.getHeight() * 2);

            FrameLayout imgBox = new FrameLayout(act);
            GradientDrawable ibBg = new GradientDrawable();
            ibBg.setCornerRadius(dp(d, 12));
            ibBg.setColor(night ? 0x33000000 : 0x14000000);
            ibBg.setStroke(Math.max(1, dp(d, 1)), imgBorder);
            imgBox.setBackground(ibBg);
            imgBox.setClipToOutline(true);
            imgBox.setPadding(dp(d, 1), dp(d, 1), dp(d, 1), dp(d, 1));
            imgBox.setClickable(true);

            ImageView iv = new ImageView(act);
            if (animDr != null) {
                iv.setImageDrawable(animDr);
            } else {
                iv.setImageBitmap(bmp);
            }
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setAdjustViewBounds(true);
            iv.setMaxHeight(dp(d, isWide ? 220 : 180));
            iv.setOnClickListener(v -> showZoomedMedia(act, mKey, bmp, d));
            imgBox.addView(iv, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            imgBox.addView(makeExpandBadge(act, d), makeExpandBadgeLp(d));
            imgBox.setOnClickListener(v -> showZoomedMedia(act, mKey, bmp, d));

            if (isWide) {
                currentRow = null;
                rowCount = 0;
                LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                if (rowsAdded > 0) boxLp.topMargin = dp(d, 8);
                container.addView(imgBox, boxLp);
                rowsAdded++;
            } else {
                if (currentRow == null || rowCount >= 2) {
                    currentRow = new LinearLayout(act);
                    currentRow.setOrientation(LinearLayout.HORIZONTAL);
                    currentRow.setGravity(Gravity.CENTER_VERTICAL);
                    LinearLayout.LayoutParams rlLp = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    if (rowsAdded > 0) rlLp.topMargin = dp(d, 8);
                    container.addView(currentRow, rlLp);
                    rowsAdded++;
                    rowCount = 0;
                }
                LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                if (rowCount > 0) boxLp.leftMargin = dp(d, 8);
                currentRow.addView(imgBox, boxLp);
                rowCount++;
            }
        }
    }

    private static int dp(float d, int v) {
        return Math.round(v * d);
    }

    private static View makeExpandBadge(Context context, float density) {
        View icon = new View(context) {
            private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            {
                strokePaint.setColor(Color.WHITE);
                strokePaint.setStyle(Paint.Style.STROKE);
                strokePaint.setStrokeWidth(2.0f * density);
                strokePaint.setStrokeCap(Paint.Cap.ROUND);
                strokePaint.setStrokeJoin(Paint.Join.ROUND);
            }
            @Override
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                float w = getWidth();
                float h = getHeight();
                float cx = w * 0.5f;
                float cy = h * 0.5f;
                float reach = Math.min(w, h) * 0.25f;
                float gap = Math.min(w, h) * 0.065f;
                float head = Math.min(w, h) * 0.135f;

                // Top-right arrow
                canvas.drawLine(cx + gap, cy - gap, cx + reach, cy - reach, strokePaint);
                Path topHead = new Path();
                topHead.moveTo(cx + reach - head, cy - reach);
                topHead.lineTo(cx + reach, cy - reach);
                topHead.lineTo(cx + reach, cy - reach + head);
                canvas.drawPath(topHead, strokePaint);

                // Bottom-left arrow
                canvas.drawLine(cx - gap, cy + gap, cx - reach, cy + reach, strokePaint);
                Path botHead = new Path();
                botHead.moveTo(cx - reach + head, cy + reach);
                botHead.lineTo(cx - reach, cy + reach);
                botHead.lineTo(cx - reach, cy + reach - head);
                canvas.drawPath(botHead, strokePaint);
            }
        };
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xCC0F172A);
        bg.setCornerRadius(dp(density, 999));
        bg.setStroke(Math.max(1, Math.round(1.0f * density)), 0x88FFFFFF);
        icon.setBackground(bg);
        return icon;
    }

    private static FrameLayout.LayoutParams makeExpandBadgeLp(float density) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                dp(density, 32), dp(density, 32),
                Gravity.BOTTOM | Gravity.END);
        lp.rightMargin = dp(density, 7);
        lp.bottomMargin = dp(density, 7);
        return lp;
    }
}
