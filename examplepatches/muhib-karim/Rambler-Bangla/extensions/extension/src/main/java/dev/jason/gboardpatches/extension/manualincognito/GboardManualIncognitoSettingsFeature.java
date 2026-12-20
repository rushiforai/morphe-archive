package dev.jason.gboardpatches.extension.manualincognito;

import android.content.Context;
import android.util.Log;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import static dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.*;

public final class GboardManualIncognitoSettingsFeature implements Feature {
    private static final String TAG = "GboardPatches", PREVIEW_IMG = "settings-previews/manualincognito/access_point.png";
    private static final int[] TEXT_IDS = {
            R.string.gboard_patches_manual_incognito_title, R.string.gboard_patches_manual_incognito_summary,
            R.string.gboard_patches_header_badge, R.string.gboard_patches_manual_incognito_section_behavior,
            R.string.gboard_patches_manual_incognito_enabled_title, R.string.gboard_patches_manual_incognito_enabled_summary,
            R.string.gboard_patches_manual_incognito_clipboard_title, R.string.gboard_patches_manual_incognito_clipboard_summary,
            R.string.gboard_patches_manual_incognito_voice_title, R.string.gboard_patches_manual_incognito_voice_summary,
            R.string.gboard_patches_manual_incognito_error_title, R.string.gboard_patches_manual_incognito_error_summary};
    private final String[] texts;

    public GboardManualIncognitoSettingsFeature(Context ctx) { this(resolveTexts(ctx)); }
    GboardManualIncognitoSettingsFeature(String t0, String t1, String t2, String t3, String t4, String t5,
            String t6, String t7, String t8, String t9, String t10, String t11) {
        this(new String[]{t0, t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11});
    }
    private GboardManualIncognitoSettingsFeature(String[] texts) { this.texts = texts; }

    private static String[] resolveTexts(Context ctx) {
        String[] out = new String[TEXT_IDS.length];
        for (int i = 0; i < TEXT_IDS.length; i++) out[i] = GboardSettingsText.get(ctx, TEXT_IDS[i]);
        return out;
    }

    @Override public String getEntryTitle() { return texts[0]; }
    @Override public String getEntrySummary() { return texts[1]; }
    @Override public boolean isAvailable(Context ctx) {
        return GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_MANUAL_INCOGNITO);
    }

    @Override public Screen buildScreen(FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return errScreen();
            Context ctx = host.getContext();
            return buildScreenForState(GboardManualIncognitoSettings.read(ctx),
                    v -> { if (GboardManualIncognitoSettings.writeFeatureEnabled(ctx, v)) refresh(host); },
                    v -> GboardManualIncognitoSettings.writeAllowClipboard(ctx, v),
                    v -> GboardManualIncognitoSettings.writeAllowVoiceTyping(ctx, v));
        } catch (Throwable f) { Log.w(TAG, "Failed to render manual incognito settings", f); return errScreen(); }
    }

    Screen buildScreenForState(GboardManualIncognitoSettings.RequestedPolicy req,
            ToggleAction ft, ToggleAction ct, ToggleAction vt) {
        var s = req == null ? GboardManualIncognitoSettings.RequestedPolicy.defaults() : req;
        return new Screen(texts[0], texts[2], texts[0], "", Collections.emptyList(), Collections.singletonList(new Section(texts[3], Arrays.asList(
                new ToggleRow(texts[4], texts[5], true, s.featureEnabled, ft,
                        new PreviewSpec(texts[4], "", new PreviewImage(PREVIEW_IMG, "")))
                        .setRestartRequired(GboardManualIncognitoSettings.PREF_FEATURE_ENABLED).setMasterToggle(true),
                new ToggleRow(texts[6], texts[7], s.featureEnabled, s.allowClipboardRequested, ct),
                new ToggleRow(texts[8], texts[9], s.featureEnabled, s.allowVoiceRequested, vt)))),
                RefreshPolicy.none(), PanelStyle.FLAT);
    }

    private Screen errScreen() {
        return new Screen(texts[0], texts[2], texts[0], "", Collections.singletonList(new StatusBlock(texts[10], texts[11], StatusTone.WARNING)), Collections.emptyList());
    }
}
