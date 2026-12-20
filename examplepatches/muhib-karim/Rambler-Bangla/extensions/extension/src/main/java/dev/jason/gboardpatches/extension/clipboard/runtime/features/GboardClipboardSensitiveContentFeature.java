package dev.jason.gboardpatches.extension.clipboard;

import android.widget.TextView;

final class GboardClipboardSensitiveContentFeature {
    private final GboardClipboardRuntimeSupport support;
    GboardClipboardSensitiveContentFeature(GboardClipboardRuntimeSupport support) { this.support = support; }

    void apply(GboardClipboardRuntimeSupport.ReflectionHandles handles, TextView textView, Object clip,
            GboardClipboardRuntimeSupport.RuntimeSettings settings) throws Throwable {
        Object sensitiveValue = handles.clipIsSensitiveMethod.invoke(clip);
        if (!(sensitiveValue instanceof Boolean) || !((Boolean) sensitiveValue)) return;
        Object model = handles.clipModelField.get(clip);
        Object rawText = model == null ? null : handles.clipModelTextField.get(model);
        if (!(rawText instanceof String originalText)) return;
        boolean reveal = settings.enabled && settings.showSensitiveClipboardContent;
        String resolvedText = resolveSensitiveClipboardText(reveal, originalText, settings.cardPreviewLimitEnabled);
        textView.setText(resolvedText);
        if (reveal) {
            support.logLimited(support.sensitiveContentRevealCount, 20,
                    GboardClipboardRuntimeSupport.LOG_PREFIX + " sensitive clipboard content revealed length=" + resolvedText.length());
        }
    }

    static String resolveSensitiveClipboardText(boolean showSensitiveContent, String originalText, boolean cardPreviewLimitEnabled) {
        if (originalText == null) return "";
        String displayText = cardPreviewLimitEnabled && originalText.length() > GboardClipboardCardPreviewFeature.PREVIEW_CHARACTER_LIMIT
                ? originalText.substring(0, GboardClipboardCardPreviewFeature.PREVIEW_CHARACTER_LIMIT) : originalText;
        if (showSensitiveContent) return displayText;
        StringBuilder masked = new StringBuilder(displayText.length());
        for (int i = 0; i < displayText.length(); i++) masked.append('\u2022');
        return masked.toString();
    }
}
