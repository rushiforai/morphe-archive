package dev.jason.gboardpatches.extension.settings;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;

/**
 * Bottom "Buy me a coffee" support entry with a sleek dark/light card layout
 * (warm Boosty card + color-accented crypto wallet cards with tap-to-copy).
 */
public final class GboardSupportCoffeeFeature implements GboardPatchesSettingsContract.Feature {
    private static final String BOOSTY_URL = "https://boosty.to/vortexnode/donate";
    private static final String USDT_TRC20_ADDRESS = "TL1dvN9DLJMgo1zoKQ682BoUNr2wVYB6rW";
    private static final String USDT_TON_ADDRESS = "UQBy-hdr5yjVBPV8W4cz-stesuYvvHRghALfqltCEyagM-8N";
    private static final String BTC_ADDRESS = "17tzAY6JXuy6KzfZcDmb22DiHsxDKiNpx1";

    private final String entryTitle;
    private final String entrySummary;
    private final String headerBadge;
    private final String cardTitle;
    private final String cardSubtitle;
    private final String boostyTitle;
    private final String boostySummary;
    private final String usdtTrc20Title;
    private final String usdtTonTitle;
    private final String btcTitle;
    private final String tapToCopyHint;
    private final String copiedFormat;

    public GboardSupportCoffeeFeature(Context context) {
        this.entryTitle = GboardSettingsText.get(context, R.string.gboard_patches_support_coffee_title);
        this.entrySummary = GboardSettingsText.get(context, R.string.gboard_patches_support_coffee_summary);
        this.headerBadge = GboardSettingsText.get(context, R.string.gboard_patches_header_badge);
        this.cardTitle = GboardSettingsText.get(context, R.string.gboard_patches_support_card_title);
        this.cardSubtitle = GboardSettingsText.get(context, R.string.gboard_patches_support_card_subtitle);
        this.boostyTitle = GboardSettingsText.get(context, R.string.gboard_patches_support_boosty_title);
        this.boostySummary = GboardSettingsText.get(context, R.string.gboard_patches_support_boosty_summary);
        this.usdtTrc20Title = GboardSettingsText.get(context, R.string.gboard_patches_support_usdt_trc20_title);
        this.usdtTonTitle = GboardSettingsText.get(context, R.string.gboard_patches_support_usdt_ton_title);
        this.btcTitle = GboardSettingsText.get(context, R.string.gboard_patches_support_btc_title);
        this.tapToCopyHint = GboardSettingsText.get(context, R.string.gboard_patches_support_tap_to_copy);
        this.copiedFormat = GboardSettingsText.get(context, R.string.gboard_patches_support_copied_format);
    }

    @Override
    public String getEntryTitle() {
        return entryTitle;
    }

    @Override
    public String getEntrySummary() {
        return entrySummary;
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.HEART;
    }

    @Override
    public String getEntryTone() {
        return "pink";
    }

    @Override
    public boolean isAvailable(Context context) {
        return true;
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        GboardPatchesSettingsContract.CustomViewRow cardRow =
                new GboardPatchesSettingsContract.CustomViewRow(h -> buildSupportCard(h));

        return new GboardPatchesSettingsContract.Screen(
                entryTitle,
                headerBadge,
                entryTitle,
                entrySummary,
                Collections.emptyList(),
                Collections.singletonList(
                        new GboardPatchesSettingsContract.Section(
                                null,
                                null,
                                GboardPatchesSettingsContract.SectionStyle.DEFAULT,
                                Collections.singletonList(cardRow))),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    private View buildSupportCard(GboardPatchesSettingsContract.FeatureHost host) {
        Context context = host.getContext();
        boolean nightMode = isNightMode(context);

        int containerBgColor = nightMode ? 0xFF161A23 : 0xFFF7F8FC;
        int containerStrokeColor = nightMode ? 0xFF2B3140 : 0xFFDCE1EC;
        int titleColor = nightMode ? 0xFFF5F7FA : 0xFF15181F;
        int subtitleColor = nightMode ? 0xFF9AA3B2 : 0xFF5C6473;

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        int padH = dp(context, 20);
        int padV = dp(context, 22);
        container.setPadding(padH, padV, padH, padV);
        GradientDrawable containerBg = new GradientDrawable();
        containerBg.setColor(containerBgColor);
        containerBg.setCornerRadius(dp(context, 26));
        containerBg.setStroke(dp(context, 1), containerStrokeColor);
        container.setBackground(containerBg);

        // Header title ("Поддержать автора ☕")
        TextView titleView = new TextView(context);
        titleView.setText(cardTitle);
        titleView.setTextColor(titleColor);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.bottomMargin = dp(context, 6);
        container.addView(titleView, titleLp);

        // Subtitle ("Угостить чашечкой кофе")
        TextView subtitleView = new TextView(context);
        subtitleView.setText(cardSubtitle);
        subtitleView.setTextColor(subtitleColor);
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.bottomMargin = dp(context, 20);
        container.addView(subtitleView, subLp);

        // 1. Boosty warm orange-brown card
        LinearLayout boostyCard = new LinearLayout(context);
        boostyCard.setOrientation(LinearLayout.HORIZONTAL);
        boostyCard.setGravity(Gravity.CENTER_VERTICAL);
        boostyCard.setPadding(dp(context, 18), dp(context, 16), dp(context, 18), dp(context, 16));
        boostyCard.setClickable(true);
        boostyCard.setFocusable(true);
        GradientDrawable boostyBg = new GradientDrawable();
        boostyBg.setColor(nightMode ? 0xFF472A1A : 0xFFFFF3E8);
        boostyBg.setCornerRadius(dp(context, 18));
        boostyBg.setStroke(dp(context, 1.2f), nightMode ? 0xFFAD6434 : 0xFFE6853C);
        boostyCard.setBackground(boostyBg);

        LinearLayout boostyTextCol = new LinearLayout(context);
        boostyTextCol.setOrientation(LinearLayout.VERTICAL);
        TextView boostyTitleView = new TextView(context);
        boostyTitleView.setText(boostyTitle);
        boostyTitleView.setTextColor(nightMode ? 0xFFFF9838 : 0xFFC85A17);
        boostyTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f);
        boostyTitleView.setTypeface(Typeface.DEFAULT_BOLD);
        boostyTextCol.addView(boostyTitleView);

        TextView boostySubView = new TextView(context);
        boostySubView.setText(boostySummary);
        boostySubView.setTextColor(nightMode ? 0xFFB8BFC9 : 0xFF5F6570);
        boostySubView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        LinearLayout.LayoutParams bsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bsLp.topMargin = dp(context, 4);
        boostyTextCol.addView(boostySubView, bsLp);

        LinearLayout.LayoutParams btcLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        btcLp.rightMargin = dp(context, 10);
        boostyCard.addView(boostyTextCol, btcLp);

        TextView arrowView = new TextView(context);
        arrowView.setText("\u2192");
        arrowView.setTextColor(nightMode ? 0xFFFF9838 : 0xFFC85A17);
        arrowView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        arrowView.setTypeface(Typeface.DEFAULT_BOLD);
        boostyCard.addView(arrowView);

        boostyCard.setOnClickListener(v ->
                GboardPatchesSettingsContract.openExternalUrl(host, BOOSTY_URL));

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = dp(context, 12);
        container.addView(boostyCard, cardLp);

        // 2. Crypto cards (USDT TRC20 emerald, USDT TON blue, Bitcoin gold)
        addCryptoCard(context, container, nightMode,
                usdtTrc20Title, USDT_TRC20_ADDRESS,
                nightMode ? 0xFF22E584 : 0xFF0F9D58,
                nightMode ? 0xFF133325 : 0xFFECFDF3,
                nightMode ? 0xFF237A50 : 0xFF34B876,
                true);
        addCryptoCard(context, container, nightMode,
                usdtTonTitle, USDT_TON_ADDRESS,
                nightMode ? 0xFF5FA8FF : 0xFF1A73E8,
                nightMode ? 0xFF142947 : 0xFFEFF6FF,
                nightMode ? 0xFF2C63B0 : 0xFF4A90E2,
                true);
        addCryptoCard(context, container, nightMode,
                btcTitle, BTC_ADDRESS,
                nightMode ? 0xFFF5C33B : 0xFFB87A00,
                nightMode ? 0xFF3A2E12 : 0xFFFFFBEB,
                nightMode ? 0xFF9C7622 : 0xFFE0A82E,
                false);

        return container;
    }

    private void addCryptoCard(
            Context context,
            LinearLayout parent,
            boolean nightMode,
            String label,
            String address,
            int accentColor,
            int cardBgColor,
            int cardStrokeColor,
            boolean addBottomMargin) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(context, 18), dp(context, 15), dp(context, 18), dp(context, 16));
        card.setClickable(true);
        card.setFocusable(true);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cardBgColor);
        bg.setCornerRadius(dp(context, 18));
        bg.setStroke(dp(context, 1.2f), cardStrokeColor);
        card.setBackground(bg);

        LinearLayout topRow = new LinearLayout(context);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView labelView = new TextView(context);
        labelView.setText(label);
        labelView.setTextColor(accentColor);
        labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        labelView.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lLp.rightMargin = dp(context, 8);
        topRow.addView(labelView, lLp);

        TextView hintView = new TextView(context);
        hintView.setText(tapToCopyHint);
        hintView.setTextColor(nightMode ? 0xFF9AA3B2 : 0xFF6B7280);
        hintView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        topRow.addView(hintView);

        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trLp.bottomMargin = dp(context, 8);
        card.addView(topRow, trLp);

        TextView addrView = new TextView(context);
        addrView.setText(address);
        addrView.setTextColor(nightMode ? 0xFFE8ECF2 : 0xFF1F242D);
        addrView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        addrView.setTypeface(Typeface.MONOSPACE);
        addrView.setLineSpacing(dp(context, 2), 1.0f);
        card.addView(addrView);

        card.setOnClickListener(v -> copyAddress(context, label, address));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (addBottomMargin) {
            lp.bottomMargin = dp(context, 12);
        }
        parent.addView(card, lp);
    }

    private void copyAddress(Context context, String label, String address) {
        if (context == null) {
            return;
        }
        try {
            ClipboardManager clipboard =
                    (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText(label, address));
            }
            Toast.makeText(
                    context.getApplicationContext(),
                    String.format(copiedFormat, label),
                    Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // Clipboard copy is best-effort.
        }
    }

    private static boolean isNightMode(Context context) {
        if (context == null || context.getResources() == null) {
            return true;
        }
        int mask = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return mask == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }
}
