package app.zaxor.aurora;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Futuristic searchable native-script Global Language & Region Picker for Aurora X0R v3.0
 * (38 verified global languages + Follow System + automatic RTL detection & live mirroring).
 *
 * <p>Users can search by native script name (e.g. {@code العربية}, {@code 日本語}, {@code Tiếng Việt}),
 * English name, region, or BCP-47 code ({@code ar}, {@code ja}, {@code pt-BR}, {@code zh-CN}).
 */
public final class AuroraLanguagePickerDialog {
    private AuroraLanguagePickerDialog() { }

    public interface OnLanguageSelected {
        void onSelected(String languageMode);
    }

    public static Dialog show(Activity activity, AuroraTokens.BrandSpec brand,
            String currentMode, OnLanguageSelected listener) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;

        final String initialMode = AuroraI18n.normalizeMode(
            currentMode != null ? currentMode : AuroraConfig.getLanguageMode(activity));
        final String uiLang = AuroraI18n.resolveEffective(initialMode);
        AuroraConfig cfg = AuroraConfig.load(activity);
        AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);

        Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        AuroraI18n.applyLayoutDirection(host, uiLang);
        dialog.setContentView(host);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        AuroraI18n.applyLayoutDirection(root, uiLang);
        AuroraMotion.applySafeSystemBarInsets(root, 16, 12, 12, 680);

        // --- Header ---
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPaddingRelative(0, AuroraMotion.dp(activity, 2), 0, AuroraMotion.dp(activity, 12));

        AuroraGraphics.IconMedallionView globe = new AuroraGraphics.IconMedallionView(
            activity, AuroraGraphics.Icon.GLOBE, p.accent, p);
        int gSz = AuroraMotion.dp(activity, 38);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(gSz, gSz);
        glp.setMarginEnd(AuroraMotion.dp(activity, 10));
        header.addView(globe, glp);

        LinearLayout titleCol = new LinearLayout(activity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        title.setText(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_TITLE));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(p.textPrimary);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        if (android.os.Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        titleCol.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(AuroraI18n.sf(uiLang, AuroraGlobalStrings.K_LANG_SUBTITLE,
            AuroraGlobalStrings.LOCALE_COUNT));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        sub.setTextColor(p.textSecondary);
        sub.setMaxLines(2);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        titleCol.addView(sub);
        header.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout closeBtn = AuroraComponents.makeIconButton(
            activity, p, AuroraGraphics.Icon.CLOSE, p.textPrimary,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), v -> dialog.dismiss());
        header.addView(closeBtn);
        root.addView(header);

        // --- Live Search Container ---
        final LinearLayout listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPadding(0, AuroraMotion.dp(activity, 8), 0, AuroraMotion.dp(activity, 20));

        final Runnable[] renderList = new Runnable[1];
        final String[] queryHolder = { "" };

        LinearLayout searchBar = AuroraComponents.makeSearchBar(
            activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_SEARCH_HINT),
            "",
            new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    queryHolder[0] = s != null ? s.toString() : "";
                    if (renderList[0] != null) renderList[0].run();
                }
                @Override public void afterTextChanged(Editable s) { }
            });
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sblp.bottomMargin = AuroraMotion.dp(activity, 10);
        root.addView(searchBar, sblp);

        final OnLanguageSelected commitSelection = chosen -> {
            String norm = AuroraI18n.normalizeMode(chosen);
            AuroraConfig.setLanguageMode(activity, norm);
            AuroraI18n.syncActiveLanguageMode(norm);
            String targetLang = AuroraI18n.resolveEffective(norm);
            String label = AuroraI18n.displayLabel(norm);
            try {
                Toast.makeText(activity,
                    AuroraI18n.sf(targetLang, AuroraGlobalStrings.K_LANG_APPLIED_TOAST, label),
                    Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) { }
            dialog.dismiss();
            if (listener != null) listener.onSelected(norm);
        };

        renderList[0] = () -> {
            listContainer.removeAllViews();
            String q = AuroraI18n.foldForSearch(queryHolder[0]);
            int gap = AuroraMotion.dp(activity, 8);
            String sysCode = AuroraI18n.resolveSystemLanguage();
            AuroraGlobalStrings.LocaleInfo sysInfo = AuroraGlobalStrings.findLocale(sysCode);

            // Follow System Card (always shown when query empty or matches "auto"/"system")
            boolean showAuto = q.isEmpty()
                || AuroraI18n.foldForSearch(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_FOLLOW_SYSTEM)).contains(q)
                || "auto".contains(q) || "system".contains(q);
            if (showAuto) {
                boolean isAutoSel = AuroraI18n.LANG_AUTO.equals(initialMode);
                View autoRow = buildLocaleRow(
                    activity, p,
                    AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_FOLLOW_SYSTEM),
                    AuroraI18n.sf(uiLang, AuroraGlobalStrings.K_LANG_FOLLOW_SYSTEM_DESC,
                        sysInfo.nativeName + " (" + sysInfo.code + ")"),
                    "AUTO", sysInfo.rtl, isAutoSel,
                    v -> commitSelection.onSelected(AuroraI18n.LANG_AUTO));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = gap;
                listContainer.addView(autoRow, lp);
            }

            int shown = 0;
            for (AuroraGlobalStrings.LocaleInfo info : AuroraI18n.supportedLocales()) {
                if (!q.isEmpty()) {
                    String hay = AuroraI18n.foldForSearch(
                        info.nativeName + " " + info.englishName + " " + info.code + " " + info.region);
                    if (!hay.contains(q)) continue;
                }
                boolean selected = info.code.equals(initialMode);
                View row = buildLocaleRow(
                    activity, p,
                    info.nativeName,
                    info.englishName + " • " + info.region,
                    info.code.toUpperCase(java.util.Locale.ROOT),
                    info.rtl,
                    selected,
                    v -> commitSelection.onSelected(info.code));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = gap;
                listContainer.addView(row, lp);
                shown++;
            }

            if (shown == 0 && !showAuto) {
                TextView empty = new TextView(activity);
                empty.setText(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_NO_RESULTS));
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                empty.setTextColor(p.textSecondary);
                empty.setGravity(Gravity.CENTER);
                empty.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
                empty.setPadding(0, AuroraMotion.dp(activity, 32), 0, AuroraMotion.dp(activity, 32));
                listContainer.addView(empty);
            }
        };

        ScrollView scroll = new ScrollView(activity);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scroll.addView(listContainer);
        root.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // --- Bottom Bar: Reset to System + Close ---
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setPadding(0, AuroraMotion.dp(activity, 10), 0, AuroraMotion.dp(activity, 6));

        TextView resetBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_RESET_SYSTEM), 1,
            v -> commitSelection.onSelected(AuroraI18n.LANG_AUTO));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rlp.setMarginEnd(AuroraMotion.dp(activity, 8));
        footer.addView(resetBtn, rlp);

        TextView closeFooterBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), 0, v -> dialog.dismiss());
        footer.addView(closeFooterBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(footer);

        renderList[0].run();
        host.addView(root, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        return dialog;
    }

    private static View buildLocaleRow(Activity activity, AuroraTokens.AuroraPalette p,
            String primaryLabel, String secondaryLabel, String codeBadge,
            boolean isRtl, boolean selected, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(AuroraMotion.dp(activity, 56));
        int hPad = AuroraMotion.dp(activity, 14);
        int vPad = AuroraMotion.dp(activity, 10);
        row.setPaddingRelative(hPad, vPad, hPad, vPad);
        row.setBackground(AuroraGraphics.makeGlassCard(
            activity, p, selected, true, selected ? p.accent : 0));
        row.setSelected(selected);
        row.setClickable(true);
        row.setFocusable(true);
        AuroraComponents.setButtonRole(row);

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView primary = new TextView(activity);
        primary.setText(primaryLabel);
        primary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        primary.setTypeface(Typeface.DEFAULT_BOLD);
        primary.setTextColor(selected ? p.accentInk : p.textPrimary);
        primary.setMaxLines(2);
        primary.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(primary);

        TextView secondary = new TextView(activity);
        secondary.setText(secondaryLabel);
        secondary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        secondary.setTextColor(p.textSecondary);
        secondary.setMaxLines(2);
        secondary.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(secondary);

        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.setMarginEnd(AuroraMotion.dp(activity, 8));
        row.addView(textCol, tlp);

        if (isRtl) {
            TextView rtlBadge = makeSmallBadge(activity, p, "RTL", p.warning);
            LinearLayout.LayoutParams rblp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rblp.setMarginEnd(AuroraMotion.dp(activity, 6));
            row.addView(rtlBadge, rblp);
        }

        TextView codePill = makeSmallBadge(activity, p, codeBadge, selected ? p.accent : p.info);
        row.addView(codePill);

        if (selected) {
            TextView check = new TextView(activity);
            check.setText("✓");
            check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            check.setTypeface(Typeface.DEFAULT_BOLD);
            check.setTextColor(p.accentInk);
            check.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams ckLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ckLp.setMarginStart(AuroraMotion.dp(activity, 6));
            row.addView(check, ckLp);
        }

        AuroraMotion.attachSpringPress(row, p);
        row.setOnClickListener(v -> {
            AuroraMotion.hapticTick(v, p);
            if (onClick != null) onClick.onClick(v);
        });
        return row;
    }

    private static TextView makeSmallBadge(Activity activity, AuroraTokens.AuroraPalette p,
            String text, int tint) {
        TextView badge = new TextView(activity);
        badge.setText(text);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        int badgeBgColor = AuroraTokens.blend(p.cardBase, tint, p.dark ? 0.16f : 0.10f);
        badge.setTextColor(AuroraTokens.ensureReadableInk(tint, badgeBgColor, 4.6));
        badge.setPadding(AuroraMotion.dp(activity, 7), AuroraMotion.dp(activity, 3),
            AuroraMotion.dp(activity, 7), AuroraMotion.dp(activity, 3));
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(AuroraTokens.withAlpha(tint, p.dark ? 42 : 26));
        gd.setCornerRadius(AuroraMotion.dp(activity, 8));
        badge.setBackground(gd);
        return badge;
    }
}
