package dev.jason.gboardpatches.extension.longpressquickactions;

import android.inputmethodservice.InputMethodService;
import android.view.View;

final class GboardGlobeDragAdapter implements GboardGlobeDragPort {
    private static final String GLOBE_VIEW_NAME = "key_pos_qwerty_globe", NEXT_LANGUAGE_VIEW_NAME = "key_pos_switch_to_next_language";
    private static final int MARKER_DOWN = -0x2730, MARKER_UP = -0x2731, SWITCH_TO_NEXT_LANGUAGE = -0x271b,
            CHORD_EVENT_SUBTYPE = 3, TYPING_PULSE_KEY_CODE = -10043, PLAIN_TEXT_KEY_CODE = -10009;
    private static final GboardGlobeDragBoundSlotRegistry BOUND_SLOTS = GboardGlobeDragBoundSlotRegistry.shared();
    private final GboardLongPressQuickActionsReflectionHandles handles;

    GboardGlobeDragAdapter(GboardLongPressQuickActionsReflectionHandles handles) {
        if (handles == null) throw new IllegalArgumentException("18.5.4 globe adapter requires handles");
        this.handles = handles;
    }

    @Override public boolean isGlobeView(View view) {
        if (view == null) return false;
        try { String n = view.getResources().getResourceEntryName(view.getId()); return GLOBE_VIEW_NAME.equals(n) || NEXT_LANGUAGE_VIEW_NAME.equals(n); }
        catch (Throwable ignored) { return false; }
    }

    @Override public Object patchGlobeMetadata(Object md, Object marker) throws Throwable {
        return handles.isStockGlobeMetadata(md) ? handles.appendShiftChordActions(md, MARKER_DOWN, marker, MARKER_UP) : null;
    }

    @Override public Object extractSoftKeyMetadata(Object skv) throws Throwable { return handles.extractSoftKeyMetadata(skv); }

    @Override public void observeBoundKey(Object md, View view) throws Throwable {
        if (md == null || view == null) return;
        int keyId = handles.extractKeyId(md);
        if (GboardLongPressQuickActionsPolicy.isZhuyinKeyId(keyId)) return;
        String viewName;
        try { viewName = view.getResources().getResourceEntryName(view.getId()); } catch (Throwable ignored) { return; }
        BOUND_SLOTS.observe(md, shortcutSlot(viewName), keyId, handles.extractPressText(md), handles.extractPressCarrierCode(md), TYPING_PULSE_KEY_CODE);
    }

    @Override public InputSignal inspectInputEvent(Object event, Object marker) throws Throwable {
        Object md = handles.extractEventMetadata(event);
        String type = handles.extractEventActionTypeName(event); int code = handles.extractSelectedEventCode(event);
        boolean down = "DOWN".equals(type) && code == MARKER_DOWN && marker.equals(handles.extractSelectedEventPayload(event)),
                up = "UP".equals(type) && code == MARKER_UP;
        int sub = requiresEventSubtype(down, up) ? handles.extractEventSubtype(event) : 0;
        return new InputSignal(type, code, md, down, up, "PRESS".equals(type) && code == SWITCH_TO_NEXT_LANGUAGE, sub == CHORD_EVENT_SUBTYPE);
    }

    static boolean requiresEventSubtype(boolean markerDown, boolean markerUp) { return !markerDown && !markerUp; }

    @Override public GestureSignal inspectGesture(Object actionType, Object entry, Object md) throws Throwable {
        String type = handles.extractActionTypeName(actionType); int code = handles.extractEntryCode(entry);
        return new GestureSignal(type, code, md, "PRESS".equals(type) && code == SWITCH_TO_NEXT_LANGUAGE,
                inspectTerminalTarget(md, code, handles.extractEntryPayload(entry)));
    }

    @Override public TargetSignal inspectPointerTarget(Object skv, Object md) throws Throwable {
        if (GboardLongPressQuickActionsPolicy.isZhuyinKeyId(handles.extractKeyId(md))) return inspectPointerTarget(null, md);
        return inspectPointerTarget(skv instanceof View v ? v.getResources().getResourceEntryName(v.getId()) : null, md);
    }

    TargetSignal inspectPointerTarget(String viewEntryName, Object md) throws Throwable {
        int keyId = handles.extractKeyId(md), carrier = handles.extractPressCarrierCode(md); String pt = handles.extractPressText(md);
        boolean zhuyin = GboardLongPressQuickActionsPolicy.isZhuyinKeyId(keyId);
        GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot slot = zhuyin ? null : shortcutSlot(viewEntryName);
        GboardEditingShortcutPolicy.Shortcut sc = zhuyin
                ? GboardLongPressQuickActionsPolicy.shortcutForPointerTarget(keyId, pt, carrier, TYPING_PULSE_KEY_CODE)
                : GboardGlobeDragPhysicalSlotPolicy.resolve(slot, pt, carrier, TYPING_PULSE_KEY_CODE);
        return new TargetSignal(md, slot, keyId, pt, Integer.valueOf(carrier), sc, pt != null);
    }

    @Override public TargetSignal inspectTerminalTarget(Object md, int code) throws Throwable { return inspectTerminalTarget(md, code, null); }

    private TargetSignal inspectTerminalTarget(Object md, int code, Object payload) throws Throwable {
        int keyId = handles.extractKeyId(md), carrier = handles.extractPressCarrierCode(md); String pt = handles.extractPressText(md);
        boolean zhuyin = GboardLongPressQuickActionsPolicy.isZhuyinKeyId(keyId);
        GboardEditingShortcutPolicy.Shortcut zhSc = zhuyin ? GboardLongPressQuickActionsPolicy.shortcutForChord(keyId, pt, code, TYPING_PULSE_KEY_CODE, PLAIN_TEXT_KEY_CODE) : null;
        GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot slot = zhuyin ? null : BOUND_SLOTS.resolveSlot(md, keyId, pt, carrier, TYPING_PULSE_KEY_CODE);
        GboardEditingShortcutPolicy.Shortcut slSc = GboardGlobeDragPhysicalSlotPolicy.resolve(slot, pt, carrier, TYPING_PULSE_KEY_CODE);
        return new TargetSignal(md, slot, keyId, pt, payload, resolveTerminalShortcut(zhuyin, zhSc, slSc), pt != null);
    }

    @Override public boolean cancelScheduledLongPress(Object pt) throws Throwable { return handles.cancelScheduledLongPress(pt); }

    @Override public boolean dispatchNativeUndoRedo(InputMethodService svc, GboardEditingShortcutPolicy.Shortcut sc) throws Throwable {
        int code = GboardLongPressQuickActionsPolicy.nativeUndoRedoActionCode(sc);
        return code != 0 && handles.dispatchNativeKeyEvent(svc, code);
    }

    static GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot shortcutSlot(String name) {
        if (name == null) return null;
        return switch (name) {
            case "C01" -> GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot.SELECT_ALL;
            case "B01" -> GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot.UNDO;
            case "B02" -> GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot.CUT;
            case "B03" -> GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot.COPY;
            case "B04" -> GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot.PASTE;
            case "D06" -> GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot.REDO;
            default -> null;
        };
    }

    static GboardEditingShortcutPolicy.Shortcut resolveTerminalShortcut(boolean zhuyin,
            GboardEditingShortcutPolicy.Shortcut zhuyinSc, GboardEditingShortcutPolicy.Shortcut slotSc) {
        return zhuyin ? zhuyinSc : slotSc;
    }
}
