package dev.jason.gboardpatches.extension.longpressquickactions;

/** Capability-gates canonical alphabet slots without language-specific IDs. */
final class GboardGlobeDragPhysicalSlotPolicy {
    enum ShortcutSlot { SELECT_ALL, UNDO, CUT, COPY, PASTE, REDO }

    private GboardGlobeDragPhysicalSlotPolicy() {}

    static GboardEditingShortcutPolicy.Shortcut resolve(ShortcutSlot slot, String pressText, int pressCarrierCode, int alphabetCarrierCode) {
        if (slot == null || !isAlphabetKey(pressText, pressCarrierCode, alphabetCarrierCode)) return null;
        return GboardEditingShortcutPolicy.Shortcut.values()[slot.ordinal()];
    }

    static boolean isAlphabetKey(String pressText, int pressCarrierCode, int alphabetCarrierCode) {
        return pressText != null && !pressText.isEmpty() && pressText.codePointCount(0, pressText.length()) == 1
                && Character.isLetter(pressText.codePointAt(0)) && pressCarrierCode == alphabetCarrierCode;
    }
}
