package dev.jason.gboardpatches.extension.longpressquickactions;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardGlobeDragAdapterTest {
    @Test public void syntheticMarkerEventsDoNotDependOnLazyChordSubtypeBinding() {
        assertFalse(GboardGlobeDragAdapter.requiresEventSubtype(true, false)); assertFalse(GboardGlobeDragAdapter.requiresEventSubtype(false, true));
        assertTrue(GboardGlobeDragAdapter.requiresEventSubtype(false, false));
    }
    @Test public void privateViewNamesNormalizeAtTheVersionAdapterSeam() {
        assertSame(GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot.SELECT_ALL, GboardGlobeDragAdapter.shortcutSlot("C01"));
        assertSame(GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot.UNDO, GboardGlobeDragAdapter.shortcutSlot("B01"));
        assertSame(GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot.REDO, GboardGlobeDragAdapter.shortcutSlot("D06"));
        assertNull(GboardGlobeDragAdapter.shortcutSlot("C02")); assertNull(GboardGlobeDragAdapter.shortcutSlot("B04_dup"));
    }
    @Test public void nonZhuyinTerminalDoesNotFallBackToSemanticLetterMapping() {
        assertNull(GboardGlobeDragAdapter.resolveTerminalShortcut(false, GboardEditingShortcutPolicy.Shortcut.REDO, null));
        assertSame(GboardEditingShortcutPolicy.Shortcut.UNDO, GboardGlobeDragAdapter.resolveTerminalShortcut(false, GboardEditingShortcutPolicy.Shortcut.REDO, GboardEditingShortcutPolicy.Shortcut.UNDO));
        assertSame(GboardEditingShortcutPolicy.Shortcut.CUT, GboardGlobeDragAdapter.resolveTerminalShortcut(true, GboardEditingShortcutPolicy.Shortcut.CUT, GboardEditingShortcutPolicy.Shortcut.COPY));
    }
}
