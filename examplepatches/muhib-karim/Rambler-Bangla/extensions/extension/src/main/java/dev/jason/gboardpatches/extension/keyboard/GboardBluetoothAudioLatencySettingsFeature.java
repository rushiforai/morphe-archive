package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches → AI &amp; Voice Tools: Bluetooth Earbuds Low-Latency Audio controls (instant phone mic
 * or keep-warm Bluetooth SCO earbuds mic with reduced handshake timeout).
 */
public final class GboardBluetoothAudioLatencySettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final String UNUSED_CUSTOM_VALUE = "__unused__";

    private final Context textContext;

    public GboardBluetoothAudioLatencySettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_bt_audio_latency_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_bt_audio_latency_summary);
    }

    @Override
    public String getEntryBadge(Context context) {
        return GboardRamblerKeyboardPrefs.readBluetoothAudioBadge(context);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.BOLT;
    }

    @Override
    public String getEntryTone() {
        return "teal";
    }

    @Override
    public String getRootSectionKey() {
        return GboardPatchesSettingsContract.ROOT_SECTION_VOICE_INPUT;
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardRamblerKeyboardPrefs.isRamblerEnhancementsAvailable();
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host == null ? textContext : host.getContext();
        String mode = GboardRamblerKeyboardPrefs.readBluetoothAudioMode(ctx);
        int keepWarmSec = GboardRamblerKeyboardPrefs.readBluetoothScoKeepWarmSec(ctx);

        String title = text(R.string.gboard_patches_bt_audio_latency_title);
        String summary = text(R.string.gboard_patches_bt_audio_latency_summary);
        String badge = text(R.string.gboard_patches_header_badge);

        List<GboardPatchesSettingsContract.Row> rows =
                new ArrayList<GboardPatchesSettingsContract.Row>();
        rows.add(new GboardPatchesSettingsContract.SelectorRow(
                text(R.string.gboard_patches_bt_audio_mode_title),
                text(R.string.gboard_patches_bt_audio_mode_summary),
                modeLabel(mode),
                true,
                () -> showModeDialog(host, ctx, mode)));
        rows.add(new GboardPatchesSettingsContract.SelectorRow(
                text(R.string.gboard_patches_bt_audio_keep_warm_title),
                text(R.string.gboard_patches_bt_audio_keep_warm_summary),
                keepWarmSec + "s",
                GboardRamblerKeyboardPrefs.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(mode),
                () -> showKeepWarmDialog(host, ctx, keepWarmSec)));

        return new GboardPatchesSettingsContract.Screen(
                title,
                badge,
                title,
                summary,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        text(R.string.gboard_patches_bt_audio_note_title),
                        text(R.string.gboard_patches_bt_audio_note_summary),
                        GboardPatchesSettingsContract.StatusTone.INFO)),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        text(R.string.gboard_patches_bt_audio_section),
                        rows)));
    }

    private void showModeDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            Context ctx,
            String currentMode) {
        String[] labels = {
                text(R.string.gboard_patches_bt_audio_mode_phone_mic),
                text(R.string.gboard_patches_bt_audio_mode_earbuds_fast),
                text(R.string.gboard_patches_bt_audio_mode_stock)
        };
        String[] values = {
                GboardRamblerKeyboardPrefs.BLUETOOTH_AUDIO_MODE_PHONE_MIC,
                GboardRamblerKeyboardPrefs.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST,
                GboardRamblerKeyboardPrefs.BLUETOOTH_AUDIO_MODE_STOCK
        };
        GboardPatchesSettingsContract.showChoiceDialog(
                host,
                text(R.string.gboard_patches_bt_audio_mode_title),
                labels,
                values,
                currentMode,
                UNUSED_CUSTOM_VALUE,
                () -> { },
                selected -> {
                    GboardRamblerKeyboardPrefs.writeBluetoothAudioMode(ctx, selected);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private void showKeepWarmDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            Context ctx,
            int currentSec) {
        String[] labels = {"15s", "30s (Recommended)", "60s", "120s"};
        String[] values = {"15", "30", "60", "120"};
        GboardPatchesSettingsContract.showChoiceDialog(
                host,
                text(R.string.gboard_patches_bt_audio_keep_warm_title),
                labels,
                values,
                String.valueOf(currentSec),
                UNUSED_CUSTOM_VALUE,
                () -> { },
                selected -> {
                    try {
                        int sec = Integer.parseInt(selected);
                        GboardRamblerKeyboardPrefs.writeBluetoothScoKeepWarmSec(ctx, sec);
                    } catch (NumberFormatException ignored) {
                    }
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private String modeLabel(String mode) {
        if (GboardRamblerKeyboardPrefs.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(mode)) {
            return text(R.string.gboard_patches_bt_audio_mode_earbuds_fast);
        }
        if (GboardRamblerKeyboardPrefs.BLUETOOTH_AUDIO_MODE_STOCK.equals(mode)) {
            return text(R.string.gboard_patches_bt_audio_mode_stock);
        }
        return text(R.string.gboard_patches_bt_audio_mode_phone_mic);
    }

    private String text(int resId) {
        return GboardSettingsText.get(textContext, resId);
    }
}
