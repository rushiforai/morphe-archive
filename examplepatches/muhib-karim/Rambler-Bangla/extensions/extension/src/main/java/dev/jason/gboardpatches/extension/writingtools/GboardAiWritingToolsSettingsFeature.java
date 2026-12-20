package dev.jason.gboardpatches.extension.writingtools;

import android.content.*;
import android.util.Log;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import static dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.*;

public final class GboardAiWritingToolsSettingsFeature implements Feature {
    private static final String TAG = "GboardPatches", VALUE_UNUSED = "__unused__";
    private static final int[] TEXT_IDS = {
            R.string.gboard_patches_header_badge, R.string.gboard_patches_ai_writing_tools_title,
            R.string.gboard_patches_ai_writing_tools_summary, R.string.gboard_patches_ai_writing_tools_header_summary,
            R.string.gboard_patches_ai_writing_tools_error_title, R.string.gboard_patches_ai_writing_tools_error_summary,
            R.string.gboard_patches_ai_writing_tools_enabled_title, R.string.gboard_patches_ai_writing_tools_enabled_summary,
            R.string.gboard_patches_ai_writing_tools_all_keyboards_title, R.string.gboard_patches_ai_writing_tools_all_keyboards_summary,
            R.string.gboard_patches_ai_writing_tools_backend_type_title, R.string.gboard_patches_ai_writing_tools_backend_type_summary,
            R.string.gboard_patches_ai_writing_tools_backend_type_dialog_title, R.string.gboard_patches_ai_writing_tools_section_behavior};
    private static final String[] BACKEND_VALUES = {
            GboardAiWritingToolsSettings.BACKEND_GBOARD_SERVER, GboardAiWritingToolsSettings.BACKEND_PRIVATE_INFERENCE_AICORE,
            GboardAiWritingToolsSettings.BACKEND_PRIVATE_INFERENCE_ASTREA};
    private final String[] texts = new String[TEXT_IDS.length];

    public GboardAiWritingToolsSettingsFeature(Context ctx) {
        for (int i = 0; i < TEXT_IDS.length; i++) texts[i] = GboardSettingsText.get(ctx, TEXT_IDS[i]);
    }
    @Override public String getEntryTitle() { return texts[1]; }
    @Override public String getEntrySummary() { return texts[2]; }
    @Override public boolean isAvailable(Context ctx) {
        return GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_AI_WRITING_TOOLS);
    }

    @Override public Screen buildScreen(FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return errScreen();
            SharedPreferences p = GboardAiWritingToolsSettings.preferences(host.getContext());
            GboardAiWritingToolsSettings.ensureDefaults(p);
            boolean en = GboardAiWritingToolsSettings.readEnabled(p), ak = GboardAiWritingToolsSettings.readAllKeyboardsEnabled(p);
            String bt = GboardAiWritingToolsSettings.readBackendType(p);
            return new Screen(texts[1], texts[0], texts[1], texts[3], Collections.emptyList(), Collections.singletonList(new Section(texts[13], Arrays.asList(
                    new ToggleRow(texts[6], texts[7], true, en, v -> GboardAiWritingToolsSettings.writeEnabled(p, v))
                            .setRestartRequired(GboardAiWritingToolsSettings.PREF_KEY_ENABLED),
                    new ToggleRow(texts[8], texts[9], en, ak, v -> GboardAiWritingToolsSettings.writeAllKeyboardsEnabled(p, v))
                            .setRestartRequired(GboardAiWritingToolsSettings.PREF_KEY_ALL_KEYBOARDS),
                    new SelectorRow(texts[10], texts[11], bt, en, () -> showChoiceDialog(host, texts[12], BACKEND_VALUES, BACKEND_VALUES,
                            bt, VALUE_UNUSED, () -> {}, v -> { GboardAiWritingToolsSettings.writeBackendType(p, v); refresh(host); }))))),
                    RefreshPolicy.none(), PanelStyle.FLAT);
        } catch (Throwable t) { Log.w(TAG, "Failed to render AI Writing Tools settings screen", t); return errScreen(); }
    }

    private Screen errScreen() {
        return new Screen(texts[1], texts[0], texts[1], texts[3], Collections.singletonList(new StatusBlock(texts[4], texts[5], StatusTone.WARNING)), Collections.emptyList());
    }
}
