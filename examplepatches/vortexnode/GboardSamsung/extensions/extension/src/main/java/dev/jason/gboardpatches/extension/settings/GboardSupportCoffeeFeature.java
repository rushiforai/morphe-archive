package dev.jason.gboardpatches.extension.settings;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.Toast;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;

/**
 * Bottom "Buy me a coffee" support entry with a heart icon and Morphe-style highlight dot
 * until opened by the user.
 */
public final class GboardSupportCoffeeFeature implements GboardPatchesSettingsContract.Feature {
    private static final String BOOSTY_URL = "https://boosty.to/vortexnode/donate";
    private static final String USDT_TRC20_ADDRESS = "TL1dvN9DLJMgo1zoKQ682BoUNr2wVYB6rW";
    private static final String USDT_TON_ADDRESS = "UQBy-hdr5yjVBPV8W4cz-stesuYvvHRghALfqltCEyagM-8N";
    private static final String BTC_ADDRESS = "17tzAY6JXuy6KzfZcDmb22DiHsxDKiNpx1";

    private final String entryTitle;
    private final String entrySummary;
    private final String headerBadge;
    private final String sectionDirect;
    private final String sectionCrypto;
    private final String boostyTitle;
    private final String boostySummary;
    private final String usdtTrc20Title;
    private final String usdtTonTitle;
    private final String btcTitle;
    private final String copiedFormat;

    public GboardSupportCoffeeFeature(Context context) {
        this.entryTitle = GboardSettingsText.get(context, R.string.gboard_patches_support_coffee_title);
        this.entrySummary = GboardSettingsText.get(context, R.string.gboard_patches_support_coffee_summary);
        this.headerBadge = GboardSettingsText.get(context, R.string.gboard_patches_header_badge);
        this.sectionDirect = GboardSettingsText.get(context, R.string.gboard_patches_support_section_direct);
        this.sectionCrypto = GboardSettingsText.get(context, R.string.gboard_patches_support_section_crypto);
        this.boostyTitle = GboardSettingsText.get(context, R.string.gboard_patches_support_boosty_title);
        this.boostySummary = GboardSettingsText.get(context, R.string.gboard_patches_support_boosty_summary);
        this.usdtTrc20Title = GboardSettingsText.get(context, R.string.gboard_patches_support_usdt_trc20_title);
        this.usdtTonTitle = GboardSettingsText.get(context, R.string.gboard_patches_support_usdt_ton_title);
        this.btcTitle = GboardSettingsText.get(context, R.string.gboard_patches_support_btc_title);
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
        Context context = host == null ? null : host.getContext();
        List<GboardPatchesSettingsContract.Row> directRows = Collections.singletonList(
                new GboardPatchesSettingsContract.CommandRow(
                        boostyTitle,
                        boostySummary,
                        true,
                        () -> GboardPatchesSettingsContract.openExternalUrl(host, BOOSTY_URL)));

        List<GboardPatchesSettingsContract.Row> cryptoRows = Arrays.asList(
                new GboardPatchesSettingsContract.CommandRow(
                        usdtTrc20Title,
                        USDT_TRC20_ADDRESS,
                        true,
                        () -> copyAddress(context, usdtTrc20Title, USDT_TRC20_ADDRESS)),
                new GboardPatchesSettingsContract.CommandRow(
                        usdtTonTitle,
                        USDT_TON_ADDRESS,
                        true,
                        () -> copyAddress(context, usdtTonTitle, USDT_TON_ADDRESS)),
                new GboardPatchesSettingsContract.CommandRow(
                        btcTitle,
                        BTC_ADDRESS,
                        true,
                        () -> copyAddress(context, btcTitle, BTC_ADDRESS)));

        return new GboardPatchesSettingsContract.Screen(
                entryTitle,
                headerBadge,
                entryTitle,
                entrySummary,
                Collections.emptyList(),
                Arrays.asList(
                        new GboardPatchesSettingsContract.Section(sectionDirect, directRows),
                        new GboardPatchesSettingsContract.Section(sectionCrypto, cryptoRows)),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT);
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
}
