package dev.jason.gboardpatches.extension.longpressquickactions;

import android.content.Context;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardNewSettingsHighlight;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Top-level Keyboard Tools entry for Enter key instead of Send in WhatsApp. */
public final class GboardWhatsAppEnterSettingsFeature
        implements GboardPatchesSettingsContract.Feature {

    private final Context context;

    public GboardWhatsAppEnterSettingsFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return text(context, R.string.gboard_patches_whatsapp_enter_title);
    }

    @Override
    public String getEntrySummary() {
        return text(context, R.string.gboard_patches_whatsapp_enter_summary);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.KEYBOARD;
    }

    @Override
    public String getEntryTone() {
        return "green";
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_WHATSAPP_ENTER_KEY);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        GboardNewSettingsHighlight.markItemViewed(ctx, GboardNewSettingsHighlight.ITEM_WHATSAPP_ENTER_KEY);
        boolean enabled = GboardLongPressQuickActionsSettings.isWhatsAppEnterKeyEnabled(ctx);
        GboardPatchesSettingsContract.ToggleRow toggle = new GboardPatchesSettingsContract.ToggleRow(
                text(ctx, R.string.gboard_patches_whatsapp_enter_title),
                text(ctx, R.string.gboard_patches_whatsapp_enter_summary),
                true,
                enabled,
                value -> GboardLongPressQuickActionsSettings.writeWhatsAppEnterKey(ctx, value));
        return new GboardPatchesSettingsContract.Screen(
                text(ctx, R.string.gboard_patches_whatsapp_enter_title),
                text(ctx, R.string.gboard_patches_header_badge),
                text(ctx, R.string.gboard_patches_whatsapp_enter_title),
                text(ctx, R.string.gboard_patches_whatsapp_enter_summary),
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        text(ctx, R.string.gboard_patches_whatsapp_enter_title),
                        Collections.singletonList(toggle))));
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }
}
