package dev.jason.gboardpatches.extension.advancedvoice;

/** Resolves the effective voice backend selected by Patches settings. */
public enum GboardVoiceInputMode {
    STANDARD, ADVANCED, RAMBLER;

    public static GboardVoiceInputMode resolve(boolean enhancedVoiceEnabled, String selectedBackend) {
        if (!enhancedVoiceEnabled) return STANDARD;
        return GboardAdvancedVoiceSettings.BACKEND_RAMBLER.equals(selectedBackend) ? RAMBLER : ADVANCED;
    }
}
