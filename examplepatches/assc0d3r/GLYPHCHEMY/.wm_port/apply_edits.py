import io, os, sys

root = r"C:/Users/80U2N3 53N7IN3L/.copilot/copilot-worktrees/118ae4d9276f2b816f097515b940c4ccc55aac9683c9d220/assc0d3r-refactored-journey"

def replace(path, old, new):
    full = os.path.join(root, path)
    with io.open(full, "r", encoding="utf-8", newline="") as h:
        text = h.read()
    if old not in text:
        crlf_old = old.replace("\n", "\r\n")
        crlf_new = new.replace("\n", "\r\n")
        if crlf_old in text:
            old = crlf_old
            new = crlf_new
        else:
            print("MISSING in", path, repr(old[:80]))
            sys.exit(1)
    text = text.replace(old, new, 1)
    with io.open(full, "w", encoding="utf-8", newline="") as h:
        h.write(text)
    print("patched", path)

ed = "extension/extensions/extension/src/main/java/dev/jason/gboardpatches/extension/"

# 1. GboardEditorActions
p = ed + "core/input/GboardEditorActions.java"
replace(p,
"import java.util.function.BooleanSupplier;\n",
"import java.util.function.BooleanSupplier;\n\nimport dev.jason.gboardpatches.extension.editing.EditGuardRuntime;\n")
replace(p,
"""        BooleanSupplier current = () -> isCurrentEditor.getAsBoolean()
                && service.getCurrentInputConnection() == connection
                && service.getCurrentInputEditorInfo() == info;
        if ((actionId == android.R.id.paste || actionId == android.R.id.pasteAsPlainText)""",
"""        BooleanSupplier current = () -> isCurrentEditor.getAsBoolean()
                && service.getCurrentInputConnection() == connection
                && service.getCurrentInputEditorInfo() == info;
        if ((actionId == android.R.id.copy || actionId == android.R.id.cut) && info != null) {
            boolean wholeField = EditGuardRuntime.isWholeFieldEnabled(service);
            if (wholeField || selectAllWhenUnselected) {
                return EditGuardRuntime.performCopyOrCut(
                        connection, info, actionId, selectAllWhenUnselected, wholeField, current);
            }
        }
        if ((actionId == android.R.id.paste || actionId == android.R.id.pasteAsPlainText)""")
replace(p,
"""        BooleanSupplier current = () -> isCurrentEditor.getAsBoolean()
                && service.getCurrentInputConnection() == connection
                && service.getCurrentInputEditorInfo() == info;
        return sendKey(connection, keyCode, current);""",
"""        BooleanSupplier current = () -> isCurrentEditor.getAsBoolean()
                && service.getCurrentInputConnection() == connection
                && service.getCurrentInputEditorInfo() == info;
        if (keyCode == KeyEvent.KEYCODE_Z
                && EditGuardRuntime.tryRestoreWholeCut(connection, info)) {
            return true;
        }
        if (keyCode != KeyEvent.KEYCODE_Z) {
            EditGuardRuntime.onNonUndoKey();
        }
        return sendKey(connection, keyCode, current);""")
replace(p,
"""        if (connection == null || keyCode <= 0 || !isCurrentEditor.getAsBoolean()) {
            return false;
        }
        long eventTime = SystemClock.uptimeMillis();""",
"""        if (connection == null || keyCode <= 0 || !isCurrentEditor.getAsBoolean()) {
            return false;
        }
        if (keyCode == KeyEvent.KEYCODE_Z
                && EditGuardRuntime.tryRestoreWholeCut(connection, null)) {
            return true;
        }
        if (keyCode != KeyEvent.KEYCODE_Z) {
            EditGuardRuntime.onNonUndoKey();
        }
        long eventTime = SystemClock.uptimeMillis();""")

# 2. KeyShortcutHelper
p = ed + "longpressquickactions/KeyShortcutHelper.java"
replace(p,
"import androidx.annotation.Nullable;\n",
"import androidx.annotation.Nullable;\n\nimport dev.jason.gboardpatches.extension.editing.EditGuardRuntime;\n")
replace(p,
"""        if (connection == null) {
            return false;
        }
        try {
            int keyCode = mapSpecialActionToKeyCode(specialActionCode);""",
"""        if (connection == null) {
            return false;
        }
        if (specialActionCode == 10
                && EditGuardRuntime.tryRestoreWholeCut(connection, null)) {
            return true;
        }
        if (specialActionCode != 10) {
            EditGuardRuntime.onNonUndoKey();
        }
        try {
            int keyCode = mapSpecialActionToKeyCode(specialActionCode);""")

# 3. GboardLongPressQuickActionsRuntime
p = ed + "longpressquickactions/GboardLongPressQuickActionsRuntime.java"
replace(p,
"import dev.jason.gboardpatches.extension.core.input.GboardEditorActions;\n",
"import dev.jason.gboardpatches.extension.core.input.GboardEditorActions;\nimport dev.jason.gboardpatches.extension.editing.EditGuardRuntime;\nimport dev.jason.gboardpatches.extension.typing.GboardTypingRuntime;\n")
replace(p,
"""            int selectedCode = handles.extractSelectedEventCode(event);
            boolean enabled = GboardLongPressQuickActionsRuntimeSettings.isEnabled();""",
"""            int selectedCode = handles.extractSelectedEventCode(event);
            if (GboardTypingRuntime.beforeInputEvent(service, actionTypeName, selectedCode)) {
                return true;
            }
            boolean enabled = GboardLongPressQuickActionsRuntimeSettings.isEnabled();""")
replace(p,
"""            if (nativeShortcut != null && quickActionEvent) {
                if (maybeHandleScriptUndoRedo(service, nativeShortcut)) {""",
"""            if (nativeShortcut != null && quickActionEvent) {
                if (nativeShortcut == GboardEditingShortcutPolicy.Shortcut.UNDO
                        && EditGuardRuntime.tryRestoreWholeCut(
                                service.getCurrentInputConnection(),
                                service.getCurrentInputEditorInfo())) {
                    logInfo(ACTION_LOG_COUNT, 30, "restored whole-field cut");
                    return true;
                }
                if (maybeHandleScriptUndoRedo(service, nativeShortcut)) {""")

# 4. GboardGlobeDragRuntime
p = ed + "longpressquickactions/GboardGlobeDragRuntime.java"
replace(p,
"import dev.jason.gboardpatches.extension.toprowswipe.GboardScriptUndoStack;\n",
"import dev.jason.gboardpatches.extension.toprowswipe.GboardScriptUndoStack;\nimport dev.jason.gboardpatches.extension.typing.LayerDragGuard;\n")
replace(p,
"""            GboardGlobeDragPort.GestureSignal signal =
                    port.inspectGesture(actionType, entry, metadata);
            long now = SystemClock.uptimeMillis();""",
"""            GboardGlobeDragPort.GestureSignal signal =
                    port.inspectGesture(actionType, entry, metadata);
            if (LayerDragGuard.shouldDropLayerDrag(actionType, signal.selectedCode, entry)) {
                return true;
            }
            long now = SystemClock.uptimeMillis();""")

# 5. PromptConfigStore emoji preset
p = ed + "dev/arch/gboardairewrite/PromptConfigStore.java"
replace(p,
"""        List<PresetPrompt> list = new ArrayList<PresetPrompt>(6);""",
"""        List<PresetPrompt> list = new ArrayList<PresetPrompt>(7);""")
replace(p,
"""        list.add(new PresetPrompt(
                "translate",
                "Translate (" + translateLang + ")",
                "Translate this naturally into " + translateLang + "."));""",
"""        list.add(new PresetPrompt(
                "emoji",
                "Emoji",
                "Rewrite the message as fitting emojis or add expressive emojis that keep the meaning clear."));
        list.add(new PresetPrompt(
                "translate",
                "Translate (" + translateLang + ")",
                "Translate this naturally into " + translateLang + "."));""")

print("all edits applied")
