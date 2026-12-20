package dev.jason.gboardpatches.extension.ocr;

import android.content.*;
import android.util.Log;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import static dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.*;

public final class GboardOcrSettingsFeature implements Feature {
    private static final String TAG = "GboardPatches";
    private static final int[] ENGINE_LABEL_IDS = {
            R.string.gboard_patches_ocr_engine_latin_label, R.string.gboard_patches_ocr_engine_chinese_label,
            R.string.gboard_patches_ocr_engine_japanese_label, R.string.gboard_patches_ocr_engine_korean_label,
            R.string.gboard_patches_ocr_engine_devanagari_label};
    private static volatile GboardOcrEngine pendingEngine, failedEngine;
    private enum ModuleState { CHECKING, INSTALLED, NOT_INSTALLED, CHECK_FAILED }

    private final Context textContext;
    private final GboardOcrModuleInstallRequester moduleInstallRequester;
    private final GboardOcrModuleAvailabilityChecker moduleAvailabilityChecker;
    private final Map<GboardOcrEngine, ModuleState> moduleStates = new EnumMap<>(GboardOcrEngine.class);

    public GboardOcrSettingsFeature(Context context) { this(context, GboardOcrModuleInstaller::request, GboardOcrModuleInstaller::checkAvailability); }
    GboardOcrSettingsFeature(Context context, GboardOcrModuleInstallRequester requester, GboardOcrModuleAvailabilityChecker checker) {
        this.textContext = context; this.moduleInstallRequester = requester; this.moduleAvailabilityChecker = checker;
    }

    private String t(int id) { return GboardSettingsText.get(textContext, id); }
    @Override public String getEntryTitle() { return t(R.string.gboard_patches_ocr_title); }
    @Override public String getEntrySummary() { return t(R.string.gboard_patches_ocr_summary); }
    @Override public boolean isAvailable(Context ctx) {
        return GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_OCR_SCAN_TEXT);
    }

    @Override public Screen buildScreen(FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return buildErrorScreen();
            SharedPreferences prefs = GboardOcrSettings.preferences(host.getContext());
            GboardOcrSettings.ensureDefaults(prefs);
            ensureAvailabilityChecks(host);
            GboardOcrEngine cur = GboardOcrSettings.readEngine(prefs), downloading = pendingEngine;
            List<Row> rows = new ArrayList<>();
            for (GboardOcrEngine e : GboardOcrEngine.values()) {
                ModuleState st = moduleState(e);
                rows.add(new NavigationRow(e.ordinal() < ENGINE_LABEL_IDS.length ? t(ENGINE_LABEL_IDS[e.ordinal()]) : e.name(),
                        statusFor(e, st, downloading), e == cur ? t(R.string.gboard_patches_ocr_status_current) : null,
                        downloading == null && st != ModuleState.CHECKING, () -> selectEngine(host, prefs, e), false));
            }
            return new Screen(getEntryTitle(), t(R.string.gboard_patches_header_badge), getEntryTitle(),
                    t(R.string.gboard_patches_ocr_header_summary), Collections.emptyList(),
                    Collections.singletonList(new Section(t(R.string.gboard_patches_ocr_engine_title), rows)),
                    RefreshPolicy.none(), PanelStyle.FLAT);
        } catch (Throwable f) { logFailure("Failed to render OCR settings screen", f); return buildErrorScreen(); }
    }

    private String statusFor(GboardOcrEngine e, ModuleState st, GboardOcrEngine dl) {
        if (e == dl) return t(R.string.gboard_patches_ocr_status_downloading);
        if (st == ModuleState.CHECKING) return t(R.string.gboard_patches_ocr_status_checking);
        if (st == ModuleState.INSTALLED) return t(R.string.gboard_patches_ocr_status_installed);
        if (e == failedEngine) return t(R.string.gboard_patches_ocr_status_download_failed);
        return t(st == ModuleState.CHECK_FAILED ? R.string.gboard_patches_ocr_status_check_failed : R.string.gboard_patches_ocr_status_not_installed);
    }

    private void selectEngine(FeatureHost host, SharedPreferences prefs, GboardOcrEngine e) {
        if (moduleState(e) == ModuleState.INSTALLED) {
            failedEngine = null;
            if (GboardOcrSettings.readEngine(prefs) != e) {
                if (!GboardOcrSettings.writeEngine(prefs, e.getSettingsValue())) logFailure("Failed to save OCR engine", null);
                else refreshSafely(host);
            }
            return;
        }
        pendingEngine = e; failedEngine = null; refreshSafely(host);
        moduleInstallRequester.request(host.getContext(), e, new GboardOcrModuleInstaller.Callback() {
            @Override public void onSuccess() {
                pendingEngine = null; setModuleState(e, ModuleState.INSTALLED);
                if (!GboardOcrSettings.writeEngine(prefs, e.getSettingsValue())) { failedEngine = e; logFailure("Failed to save OCR engine", null); }
                else failedEngine = null;
                refreshSafely(host);
            }
            @Override public void onFailure(Throwable f) {
                pendingEngine = null; failedEngine = e; setModuleState(e, ModuleState.NOT_INSTALLED);
                logFailure("Failed to install OCR modules for " + e.getSettingsValue(), f); refreshSafely(host);
            }
        });
    }

    private void ensureAvailabilityChecks(FeatureHost host) {
        for (GboardOcrEngine e : GboardOcrEngine.values()) {
            synchronized (moduleStates) { if (moduleStates.containsKey(e)) continue; moduleStates.put(e, ModuleState.CHECKING); }
            try {
                moduleAvailabilityChecker.check(host.getContext(), e, new GboardOcrModuleInstaller.AvailabilityCallback() {
                    @Override public void onResult(boolean installed) {
                        setModuleState(e, installed ? ModuleState.INSTALLED : ModuleState.NOT_INSTALLED); refreshSafely(host);
                    }
                    @Override public void onFailure(Throwable f) {
                        setModuleState(e, ModuleState.CHECK_FAILED);
                        logFailure("Failed to inspect OCR module for " + e.getSettingsValue(), f); refreshSafely(host);
                    }
                });
            } catch (Throwable f) {
                setModuleState(e, ModuleState.CHECK_FAILED);
                logFailure("Failed to request OCR module availability for " + e.getSettingsValue(), f);
            }
        }
    }

    private ModuleState moduleState(GboardOcrEngine e) { synchronized (moduleStates) { return moduleStates.getOrDefault(e, ModuleState.CHECKING); } }
    private void setModuleState(GboardOcrEngine e, ModuleState s) { synchronized (moduleStates) { moduleStates.put(e, s); } }
    private static void refreshSafely(FeatureHost host) {
        try { refresh(host); } catch (Throwable f) { logFailure("Failed to refresh OCR settings", f); }
    }
    private Screen buildErrorScreen() {
        return new Screen(getEntryTitle(), t(R.string.gboard_patches_header_badge), getEntryTitle(), t(R.string.gboard_patches_ocr_header_summary),
                Collections.singletonList(new StatusBlock(t(R.string.gboard_patches_ocr_error_title),
                        t(R.string.gboard_patches_ocr_error_summary), StatusTone.WARNING)), Collections.emptyList());
    }
    private static void logFailure(String msg, Throwable f) {
        try { if (f == null) Log.w(TAG, msg); else Log.w(TAG, msg, f); } catch (Throwable ignored) {}
    }
    static void resetForTests() { pendingEngine = failedEngine = null; }
}
