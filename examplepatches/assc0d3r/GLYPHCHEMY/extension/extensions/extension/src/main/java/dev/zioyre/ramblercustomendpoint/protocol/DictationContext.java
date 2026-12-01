package dev.zioyre.ramblercustomendpoint.protocol;

import java.util.Collections;
import java.util.List;

/**
 * Raw, unfiltered context gathered from the editor. {@link StartMessageBuilder} decides what
 * (if anything) leaves the device according to the user's privacy toggles.
 */
public final class DictationContext {
    public final String packageName;
    public final String appName;
    public final String inputType;
    public final String hint;
    public final boolean sensitiveField;
    public final String beforeCursor;
    public final String selectedText;
    public final String afterCursor;
    public final List<String> dictionaryWords;
    /** Effective custom instruction from Rambler Enhancements rules (null if unavailable). */
    public final String ramblerEnhancementsInstruction;

    public DictationContext(String packageName, String appName, String inputType, String hint,
            boolean sensitiveField, String beforeCursor, String selectedText, String afterCursor,
            List<String> dictionaryWords, String ramblerEnhancementsInstruction) {
        this.packageName = packageName;
        this.appName = appName;
        this.inputType = inputType;
        this.hint = hint;
        this.sensitiveField = sensitiveField;
        this.beforeCursor = beforeCursor;
        this.selectedText = selectedText;
        this.afterCursor = afterCursor;
        this.dictionaryWords = dictionaryWords == null
                ? Collections.<String>emptyList() : dictionaryWords;
        this.ramblerEnhancementsInstruction = ramblerEnhancementsInstruction;
    }

    public static DictationContext empty() {
        return new DictationContext(null, null, null, null, false, null, null, null, null, null);
    }
}
