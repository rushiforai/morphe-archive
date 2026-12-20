package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardBluetoothAudioLatencySettingsFeature implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;
    public GboardBluetoothAudioLatencySettingsFeature(Context context) { this.textContext = context; }

    @Override public String getEntryTitle() { return t(R.string.gboard_patches_bt_audio_latency_title); }
    @Override public String getEntrySummary() { return t(R.string.gboard_patches_bt_audio_latency_summary); }
    @Override public String getEntryBadge(Context c) { return GboardRamblerKeyboardPrefs.readBluetoothAudioBadge(c); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.BOLT; }
    @Override public String getEntryTone() { return "teal"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_VOICE_INPUT; }
    @Override public boolean isAvailable(Context c) { return GboardRamblerKeyboardPrefs.isRamblerEnhancementsAvailable(); }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = GboardKeyboardFeatureSupport.ctx(host, textContext);
        String mode = GboardRamblerKeyboardPrefs.readBluetoothAudioMode(ctx);
        int keepWarmSec = GboardRamblerKeyboardPrefs.readBluetoothScoKeepWarmSec(ctx);
        return GboardKeyboardFeatureSupport.screen(textContext, R.string.gboard_patches_bt_audio_latency_title, R.string.gboard_patches_bt_audio_latency_summary,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(t(R.string.gboard_patches_bt_audio_note_title),
                        t(R.string.gboard_patches_bt_audio_note_summary), GboardPatchesSettingsContract.StatusTone.INFO)),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_bt_audio_section), Arrays.asList(
                        new GboardPatchesSettingsContract.SelectorRow(t(R.string.gboard_patches_bt_audio_mode_title), t(R.string.gboard_patches_bt_audio_mode_summary), modeLabel(mode), true,
                                () -> GboardKeyboardFeatureSupport.showChoice(host, t(R.string.gboard_patches_bt_audio_mode_title),
                                        new String[] { t(R.string.gboard_patches_bt_audio_mode_phone_mic), t(R.string.gboard_patches_bt_audio_mode_earbuds_fast), t(R.string.gboard_patches_bt_audio_mode_stock) },
                                        new String[] { GboardRamblerKeyboardPrefs.BLUETOOTH_AUDIO_MODE_PHONE_MIC, GboardRamblerKeyboardPrefs.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST, GboardRamblerKeyboardPrefs.BLUETOOTH_AUDIO_MODE_STOCK },
                                        mode, s -> GboardRamblerKeyboardPrefs.writeBluetoothAudioMode(ctx, s))),
                        new GboardPatchesSettingsContract.SelectorRow(t(R.string.gboard_patches_bt_audio_keep_warm_title), t(R.string.gboard_patches_bt_audio_keep_warm_summary),
                                keepWarmSec + "s", GboardRamblerKeyboardPrefs.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(mode),
                                () -> GboardKeyboardFeatureSupport.showChoice(host, t(R.string.gboard_patches_bt_audio_keep_warm_title),
                                        new String[] {"15s", "30s (Recommended)", "60s", "120s"}, new String[] {"15", "30", "60", "120"}, String.valueOf(keepWarmSec),
                                        s -> { try { GboardRamblerKeyboardPrefs.writeBluetoothScoKeepWarmSec(ctx, Integer.parseInt(s)); } catch (NumberFormatException ignored) {} }))))));
    }

    private String modeLabel(String mode) {
        if (GboardRamblerKeyboardPrefs.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(mode)) return t(R.string.gboard_patches_bt_audio_mode_earbuds_fast);
        return t(GboardRamblerKeyboardPrefs.BLUETOOTH_AUDIO_MODE_STOCK.equals(mode) ? R.string.gboard_patches_bt_audio_mode_stock : R.string.gboard_patches_bt_audio_mode_phone_mic);
    }
    private String t(int id) { return GboardKeyboardFeatureSupport.t(textContext, id); }
}
