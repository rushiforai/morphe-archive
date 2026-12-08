package dev.jason.gboardpatches.extension.micunblock;

import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches → Keyboard: Auto unblock microphone.
 *
 * <p>Off by default. The screen exists to turn the feature on and to explain or request the
 * Shizuku access it needs; the runtime itself never asks for permission from the keyboard.</p>
 */
public final class GboardMicUnblockSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;

    public GboardMicUnblockSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_mic_unblock_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_mic_unblock_entry_summary);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.PLAY;
    }

    @Override
    public String getEntryTone() {
        return "blue";
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_MIC_UNBLOCK);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        try {
            Context ctx = host == null ? textContext : host.getContext();
            if (ctx == null) {
                return unavailableScreen();
            }
            boolean enabled = MicUnblockRuntime.isEnabled(ctx);
            int state = MicUnblockRuntime.shizukuState();
            String title = text(R.string.gboard_patches_mic_unblock_title);

            List<GboardPatchesSettingsContract.Row> featureRows = new ArrayList<>();
            featureRows.add(new GboardPatchesSettingsContract.ToggleRow(
                    text(R.string.gboard_patches_mic_unblock_enabled_title),
                    text(R.string.gboard_patches_mic_unblock_enabled_summary),
                    true, enabled,
                    value -> {
                        MicUnblockRuntime.writeEnabled(ctx, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }).setMasterToggle(true));

            List<GboardPatchesSettingsContract.StatusBlock> statuses = new ArrayList<>();
            statuses.add(new GboardPatchesSettingsContract.StatusBlock(
                    statusTitle(state),
                    statusSummary(state),
                    state == MicUnblockRuntime.STATE_READY
                            ? GboardPatchesSettingsContract.StatusTone.NEUTRAL
                            : GboardPatchesSettingsContract.StatusTone.WARNING));

            List<GboardPatchesSettingsContract.Row> shizukuRows = new ArrayList<>();
            shizukuRows.add(new GboardPatchesSettingsContract.CommandRow(
                    text(R.string.gboard_patches_mic_unblock_request_title),
                    text(R.string.gboard_patches_mic_unblock_request_summary),
                    state == MicUnblockRuntime.STATE_PERMISSION_REQUIRED,
                    () -> MicUnblockRuntime.requestPermission(
                            ctx, () -> GboardPatchesSettingsContract.refresh(host))));
            shizukuRows.add(new GboardPatchesSettingsContract.InfoRow(
                    text(R.string.gboard_patches_mic_unblock_shizuku_row_title),
                    text(R.string.gboard_patches_mic_unblock_shizuku_row_summary),
                    true));

            List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
            sections.add(new GboardPatchesSettingsContract.Section(
                    text(R.string.gboard_patches_mic_unblock_section_feature), featureRows));
            sections.add(new GboardPatchesSettingsContract.Section(
                    text(R.string.gboard_patches_mic_unblock_section_shizuku), shizukuRows));

            return new GboardPatchesSettingsContract.Screen(
                    title,
                    text(R.string.gboard_patches_header_badge),
                    title,
                    text(R.string.gboard_patches_mic_unblock_summary),
                    statuses,
                    sections,
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable unavailable) {
            try {
                Log.w("GboardPatches", "Failed to render microphone settings", unavailable);
            } catch (Throwable ignored) {
                // The unavailable screen remains the fallback.
            }
            return unavailableScreen();
        }
    }

    private String statusTitle(int state) {
        if (state == MicUnblockRuntime.STATE_READY) {
            return text(R.string.gboard_patches_mic_unblock_shizuku_ready_title);
        }
        if (state == MicUnblockRuntime.STATE_PERMISSION_REQUIRED) {
            return text(R.string.gboard_patches_mic_unblock_shizuku_permission_title);
        }
        return text(R.string.gboard_patches_mic_unblock_shizuku_unavailable_title);
    }

    private String statusSummary(int state) {
        if (state == MicUnblockRuntime.STATE_READY) {
            return text(R.string.gboard_patches_mic_unblock_shizuku_ready_summary);
        }
        if (state == MicUnblockRuntime.STATE_PERMISSION_REQUIRED) {
            return text(R.string.gboard_patches_mic_unblock_shizuku_permission_summary);
        }
        return text(R.string.gboard_patches_mic_unblock_shizuku_unavailable_summary);
    }

    private GboardPatchesSettingsContract.Screen unavailableScreen() {
        return new GboardPatchesSettingsContract.Screen(
                text(R.string.gboard_patches_mic_unblock_title),
                text(R.string.gboard_patches_header_badge),
                text(R.string.gboard_patches_mic_unblock_title),
                text(R.string.gboard_patches_mic_unblock_summary),
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        text(R.string.gboard_patches_mic_unblock_error_title),
                        text(R.string.gboard_patches_mic_unblock_error_summary),
                        GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }

    private String text(int resId) {
        return GboardSettingsText.get(textContext, resId);
    }
}
