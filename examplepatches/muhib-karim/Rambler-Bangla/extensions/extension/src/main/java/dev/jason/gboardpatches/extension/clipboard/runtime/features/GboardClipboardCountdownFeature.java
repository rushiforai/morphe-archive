package dev.jason.gboardpatches.extension.clipboard;

import android.widget.TextView;
import java.util.regex.Pattern;

final class GboardClipboardCountdownFeature {
    private static final Pattern COUNTDOWN_PATTERN = Pattern.compile("(?:\\d+h\\d+m)?(?:\\d+m)?\\d+s(?: primary)?");
    private final GboardClipboardRuntimeSupport support;
    private final GboardClipboardRetentionFeature retentionFeature;

    GboardClipboardCountdownFeature(GboardClipboardRuntimeSupport support, GboardClipboardRetentionFeature retentionFeature) {
        this.support = support; this.retentionFeature = retentionFeature;
    }

    boolean shouldContinueUpdates(GboardClipboardRuntimeSupport.CountdownBinding binding, GboardClipboardRuntimeSupport.RuntimeSettings settings) {
        return support.runSafely("check clipboard countdown continuation", () -> {
            if (binding == null || settings == null) return Boolean.FALSE;
            TextView view = binding.textView();
            if (!settings.showExpiryCountdown || binding.pinned || binding.special || binding.clipboardTtlMs < 0L || !binding.isVisible(view)) return Boolean.FALSE;
            return retentionFeature.remainingMs(binding.clipTimestamp, binding.clipboardTtlMs) > 0L
                    && support.activeCountdownByTextView.get(view) == binding;
        }, Boolean.FALSE);
    }

    String formatToken(GboardClipboardRuntimeSupport.ReflectionHandles handles, GboardClipboardRuntimeSupport.CountdownBinding binding) {
        return support.runSafely("format clipboard countdown token", () -> {
            if (binding == null) return null;
            if (binding.pinned) return "pinned";
            if (binding.special) return "special";
            if (binding.clipboardTtlMs < 0L) return "inf";
            long remainingMs = retentionFeature.remainingMs(binding.clipTimestamp, binding.clipboardTtlMs);
            TextView view = binding.textView();
            long primaryTs = view == null ? 0L : support.readPrimaryTimestamp(handles, view.getContext());
            String text = formatRemainingDuration(Math.max(0L, (remainingMs + 999L) / 1000L));
            return primaryTs == binding.clipTimestamp && primaryTs > 0L ? text + " primary" : text;
        }, null);
    }

    boolean isToken(String token) {
        return token != null && ("pinned".equals(token) || "special".equals(token) || "inf".equals(token) || COUNTDOWN_PATTERN.matcher(token).matches());
    }

    private static String formatRemainingDuration(long s) {
        long h = s / 3600L, m = (s % 3600L) / 60L, sec = s % 60L;
        StringBuilder sb = new StringBuilder();
        if (h > 0L) sb.append(h).append('h').append(m).append('m');
        else if (m > 0L) sb.append(m).append('m');
        return sb.append(sec).append('s').toString();
    }
}
