// extensions/gboard/src/main/java/app/zaxor/extension/gboard/GboardHooks.java
// Java / Android API 26+ / Runtime DEX bridge hooks for Gboard X0R (Clipboard, Toolbar, Inset, Translate, Haptics, Privacy)

package app.zaxor.extension.gboard;

import android.app.Dialog;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.text.InputFilter;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.Window;
import android.widget.EditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings("unused")
public final class GboardHooks {

    private static final Map<String, AtomicInteger> HIT_COUNTS = new ConcurrentHashMap<>();

    private GboardHooks() {
    }

    public static void recordHit(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            HIT_COUNTS.computeIfAbsent(featureId, k -> new AtomicInteger(0)).incrementAndGet();
        }
    }

    public static int getHitCount(String featureId) {
        AtomicInteger c = HIT_COUNTS.get(featureId);
        return c != null ? c.get() : 0;
    }

    // ---- Top Toolbar Item Count ----

    public static int getToolbarItemCount(int stockValue) {
        if (!GboardSettings.isFeatureActive(GboardPatchFeature.CUSTOM_TOOLBAR_ITEM_COUNT)) {
            return stockValue;
        }
        recordHit(GboardPatchFeature.CUSTOM_TOOLBAR_ITEM_COUNT.featureId);
        return GboardSettings.getToolbarItemCount();
    }

    public static int getToolbarItemCount() {
        return getToolbarItemCount(5);
    }

    // ---- Zero Bottom Inset & Gesture Chin ----

    public static int getBottomPadding() {
        if (!GboardSettings.isFeatureActive(GboardPatchFeature.ZERO_BOTTOM_INSET)) {
            return -1;
        }
        recordHit(GboardPatchFeature.ZERO_BOTTOM_INSET.featureId);
        return GboardSettings.getBottomPaddingPx();
    }

    public static void applyImeNavBarInset(InputMethodService service) {
        if (service == null) return;
        if (!GboardSettings.isFeatureActive(GboardPatchFeature.ZERO_BOTTOM_INSET)) return;
        if (!GboardSettings.isHideImeNavBar()) return;
        try {
            Dialog d = service.getWindow();
            if (d == null) return;
            Window w = d.getWindow();
            if (w == null) return;
            View decor = w.getDecorView();
            if (decor != null && Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsetsController ctrl = decor.getWindowInsetsController();
                if (ctrl != null) {
                    ctrl.hide(android.view.WindowInsets.Type.navigationBars());
                }
            }
            recordHit(GboardPatchFeature.ZERO_BOTTOM_INSET.featureId);
        } catch (Throwable ignored) {
        }
    }

    // ---- Remove Inline Translate Character Limit ----

    public static void removeTranslateLimit(EditText editText) {
        if (editText == null || !GboardSettings.isFeatureActive(GboardPatchFeature.REMOVE_TRANSLATE_LIMIT)) {
            return;
        }
        try {
            InputFilter[] current = editText.getFilters();
            if (current == null || current.length == 0) return;
            List<InputFilter> kept = new ArrayList<>();
            boolean removed = false;
            for (InputFilter f : current) {
                if (f instanceof InputFilter.LengthFilter) {
                    removed = true;
                } else if (f != null) {
                    kept.add(f);
                }
            }
            if (removed) {
                editText.setFilters(kept.toArray(new InputFilter[0]));
                recordHit(GboardPatchFeature.REMOVE_TRANSLATE_LIMIT.featureId);
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Clipboard Power Suite ----

    public static long getClipboardRetentionMillis() {
        if (!GboardSettings.isFeatureActive(GboardPatchFeature.CLIPBOARD_EXTENDED_RETENTION)) {
            return 3_600_000L; // 1 hour stock default
        }
        recordHit(GboardPatchFeature.CLIPBOARD_EXTENDED_RETENTION.featureId);
        return GboardSettings.getClipboardRetentionHours() * 3_600_000L;
    }

    public static int getClipboardGridColumns() {
        if (!GboardSettings.isFeatureActive(GboardPatchFeature.CLIPBOARD_GRID_COLUMNS)) {
            return 2;
        }
        recordHit(GboardPatchFeature.CLIPBOARD_GRID_COLUMNS.featureId);
        return GboardSettings.getClipboardGridColumns();
    }

    public static int getClipboardUnpinnedLimit() {
        if (!GboardSettings.isFeatureActive(GboardPatchFeature.CLIPBOARD_RAISE_LIMIT)) {
            return 5;
        }
        recordHit(GboardPatchFeature.CLIPBOARD_RAISE_LIMIT.featureId);
        return GboardSettings.getClipboardUnpinnedLimit();
    }

    public static int getClipboardRemainingBudget(int existingCount) {
        int cap = GboardSettings.isFeatureActive(GboardPatchFeature.CLIPBOARD_RAISE_LIMIT)
                ? GboardSettings.getClipboardUnpinnedLimit()
                : 100;
        if (GboardSettings.isFeatureActive(GboardPatchFeature.CLIPBOARD_RAISE_LIMIT)) {
            recordHit(GboardPatchFeature.CLIPBOARD_RAISE_LIMIT.featureId);
        }
        return Math.max(0, cap - existingCount);
    }

    public static long getClipboardCharLimit() {
        if (!GboardSettings.isFeatureActive(GboardPatchFeature.CLIPBOARD_CHAR_LIMIT)) {
            return 1000L;
        }
        recordHit(GboardPatchFeature.CLIPBOARD_CHAR_LIMIT.featureId);
        return GboardSettings.getClipboardCharLimitK() * 1000L;
    }

    public static boolean overrideClipboardIncognito(boolean isIncognito) {
        if (!isIncognito) return false;
        if (GboardSettings.isFeatureActive(GboardPatchFeature.CLIPBOARD_QUICK_PASTE_INCOGNITO)) {
            recordHit(GboardPatchFeature.CLIPBOARD_QUICK_PASTE_INCOGNITO.featureId);
            return false;
        }
        return true;
    }

    // ---- Voice Typing in Incognito ----

    public static boolean overrideVoiceTypingIncognito(boolean isIncognito) {
        if (!isIncognito) return false;
        if (GboardSettings.isFeatureActive(GboardPatchFeature.VOICE_TYPING_INCOGNITO)) {
            recordHit(GboardPatchFeature.VOICE_TYPING_INCOGNITO.featureId);
            return false;
        }
        return true;
    }

    // ---- Force Incognito Mode ----

    public static boolean isForceIncognitoActive() {
        boolean active = GboardSettings.isFeatureActive(GboardPatchFeature.FORCE_INCOGNITO);
        if (active) {
            recordHit(GboardPatchFeature.FORCE_INCOGNITO.featureId);
        }
        return active;
    }

    public static boolean shouldHideIncognitoIcon() {
        return isForceIncognitoActive() && GboardSettings.isHideIncognitoIcon();
    }

    // ---- Independent Keyboard Vibration ----

    public static boolean isDecoupleHapticsActive() {
        boolean active = GboardSettings.isFeatureActive(GboardPatchFeature.INDEPENDENT_VIBRATION);
        if (active) {
            recordHit(GboardPatchFeature.INDEPENDENT_VIBRATION.featureId);
        }
        return active;
    }

    public static int overrideSystemHapticStatus(int stockStatus) {
        if (!GboardSettings.isFeatureActive(GboardPatchFeature.INDEPENDENT_VIBRATION)) {
            return stockStatus;
        }
        recordHit(GboardPatchFeature.INDEPENDENT_VIBRATION.featureId);
        return 1;
    }

    public static boolean overrideSystemHapticAllowed(boolean stockAllowed) {
        if (!GboardSettings.isFeatureActive(GboardPatchFeature.INDEPENDENT_VIBRATION)) {
            return stockAllowed;
        }
        recordHit(GboardPatchFeature.INDEPENDENT_VIBRATION.featureId);
        return true;
    }

    @SuppressWarnings("deprecation")
    public static boolean performHapticFeedback(View view, int feedbackConstant) {
        if (view == null) return false;
        if (GboardSettings.isFeatureActive(GboardPatchFeature.INDEPENDENT_VIBRATION)) {
            recordHit(GboardPatchFeature.INDEPENDENT_VIBRATION.featureId);
            return view.performHapticFeedback(
                    feedbackConstant,
                    HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
                            | HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
            );
        }
        return view.performHapticFeedback(feedbackConstant);
    }

    public static int getVibrationUsage(int stockUsage) {
        if (!GboardSettings.isFeatureActive(GboardPatchFeature.INDEPENDENT_VIBRATION)) {
            return stockUsage;
        }
        recordHit(GboardPatchFeature.INDEPENDENT_VIBRATION.featureId);
        // USAGE_ASSISTANCE_SONIFICATION (13) or USAGE_HARDWARE_FEEDBACK (50) bypasses touch-feedback mute
        return 50;
    }

    // ---- Telemetry & Phenotype Sync Guards ----

    public static boolean isTelemetryBlocked() {
        boolean blocked = GboardSettings.isFeatureActive(GboardPatchFeature.BLOCK_TELEMETRY);
        if (blocked) recordHit(GboardPatchFeature.BLOCK_TELEMETRY.featureId);
        return blocked;
    }

    public static boolean isPhenotypeSyncBlocked() {
        boolean blocked = GboardSettings.isFeatureActive(GboardPatchFeature.DISABLE_PHENOTYPE_SYNC);
        if (blocked) recordHit(GboardPatchFeature.DISABLE_PHENOTYPE_SYNC.featureId);
        return blocked;
    }

    public static String formatHitStats() {
        StringBuilder sb = new StringBuilder();
        sb.append("Flag Engine: ")
                .append(GboardFlagEngine.getTotalOverrides())
                .append(" overrides / ")
                .append(GboardFlagEngine.getTotalIntercepts())
                .append(" lookups\n");
        if (HIT_COUNTS.isEmpty() && GboardFlagEngine.getFlagHits().isEmpty()) {
            sb.append(GboardI18n.t("No runtime hook triggers recorded yet.", "Chưa ghi nhận lượt kích hoạt hook nào."));
            return sb.toString();
        }
        for (Map.Entry<String, AtomicInteger> e : HIT_COUNTS.entrySet()) {
            sb.append("• ").append(e.getKey()).append(": ").append(e.getValue().get()).append('\n');
        }
        for (Map.Entry<String, java.util.concurrent.atomic.AtomicLong> e : GboardFlagEngine.getFlagHits().entrySet()) {
            sb.append("⚑ ").append(e.getKey()).append(": ").append(e.getValue().get()).append('\n');
        }
        return sb.toString().trim();
    }

    static void resetStatsForTests() {
        HIT_COUNTS.clear();
    }
}
