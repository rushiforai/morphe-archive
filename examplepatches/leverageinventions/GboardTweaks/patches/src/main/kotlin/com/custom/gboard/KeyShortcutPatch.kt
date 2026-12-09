package com.custom.gboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val GBOARD_PACKAGE = "com.google.android.inputmethod.latin"

private const val POLICY_CLASS =
    "Ldev/jason/gboardpatches/extension/longpressquickactions/GboardLongPressQuickActionsPolicy;"
private const val QUICK_ACTION_CLASS =
    "Ldev/jason/gboardpatches/extension/longpressquickactions/GboardLongPressQuickActionsPolicy\$QuickAction;"
private const val SHORTCUT_CLASS =
    "Ldev/jason/gboardpatches/extension/longpressquickactions/GboardEditingShortcutPolicy\$Shortcut;"
private const val PLACEMENT_CLASS =
    "Ldev/jason/gboardpatches/extension/longpressquickactions/GboardLongPressShortcutPlacement;"
private const val REFLECTION_HANDLES_CLASS =
    "Ldev/jason/gboardpatches/extension/longpressquickactions/GboardLongPressQuickActionsReflectionHandles;"
private const val RUNTIME_CLASS =
    "Ldev/jason/gboardpatches/extension/longpressquickactions/GboardLongPressQuickActionsRuntime;"
private const val EDITOR_ACTIONS_CLASS =
    "Ldev/jason/gboardpatches/extension/core/input/GboardEditorActions;"
private const val CUSTOM_HELPER_CLASS =
    "Lcom/custom/gboard/extension/KeyShortcutHelper;"
private const val CUSTOM_SETTINGS_HELPER_CLASS =
    "Lcom/custom/gboard/extension/CustomSettingsHelper;"

private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val IMS_TYPE = "Landroid/inputmethodservice/InputMethodService;"
private const val INPUT_CONNECTION_TYPE = "Landroid/view/inputmethod/InputConnection;"
private const val BOOLEAN_SUPPLIER_TYPE = "Ljava/util/function/BooleanSupplier;"

// Bit flags used to route custom actions inside GboardEditorActions.perform().
private const val KEY_EVENT_DISPATCH_FLAG = 0x40000000
private const val SPECIAL_ACTION_FLAG = 0x20000000

// Special action IDs matching KeyShortcutHelper.java.
private const val SPECIAL_INDENT = SPECIAL_ACTION_FLAG or 0x1
private const val SPECIAL_DOC_START = SPECIAL_ACTION_FLAG or 0x2
private const val SPECIAL_DOC_END = SPECIAL_ACTION_FLAG or 0x3
private const val SPECIAL_LINE_START = SPECIAL_ACTION_FLAG or 0x4
private const val SPECIAL_LINE_END = SPECIAL_ACTION_FLAG or 0x5
private const val SPECIAL_SELECT_LINE = SPECIAL_ACTION_FLAG or 0x6
private const val SPECIAL_CASE_UPPER = SPECIAL_ACTION_FLAG or 0x7
private const val SPECIAL_CASE_LOWER = SPECIAL_ACTION_FLAG or 0x8
private const val SPECIAL_CASE_CAPITALIZE = SPECIAL_ACTION_FLAG or 0x9
private const val SPECIAL_UNINDENT = SPECIAL_ACTION_FLAG or 0xA
private const val SPECIAL_SELECT_WORD = SPECIAL_ACTION_FLAG or 0xB
private const val SPECIAL_TOGGLE_COMMENT = SPECIAL_ACTION_FLAG or 0xC
private const val SPECIAL_CLEAR_ALL = SPECIAL_ACTION_FLAG or 0xD
private const val SPECIAL_UNDO = SPECIAL_ACTION_FLAG or 0xE
private const val SPECIAL_REDO = SPECIAL_ACTION_FLAG or 0xF
private const val SPECIAL_CASUAL_MSG = SPECIAL_ACTION_FLAG or 0x10
private const val SPECIAL_FIND_NEXT = SPECIAL_ACTION_FLAG or 0x11
private const val SPECIAL_FIND_PREV = SPECIAL_ACTION_FLAG or 0x12
private const val SPECIAL_REPLACE_ALL = SPECIAL_ACTION_FLAG or 0x13
private const val SPECIAL_SELECT_ALL = SPECIAL_ACTION_FLAG or 0x14
private const val SPECIAL_COPY = SPECIAL_ACTION_FLAG or 0x15
private const val SPECIAL_CUT = SPECIAL_ACTION_FLAG or 0x16
private const val SPECIAL_PASTE_PLAIN = SPECIAL_ACTION_FLAG or 0x17
private const val SPECIAL_DIGIT_SNIPPET_BASE = SPECIAL_ACTION_FLAG or 0x100

// Android KeyEvent keycodes and ContextMenu IDs.
private const val KEYCODE_ESCAPE = 111
private const val KEYCODE_FORWARD_DEL = 112
private const val CONTEXT_MENU_PASTE = 0x01020022 // android.R.id.paste (formatted)

// Native Gboard drawable resource IDs.
private const val GBOARD_SELECT_ALL_ICON_RES_ID = 0x7f0804c1
private const val GBOARD_COPY_ICON_RES_ID = 0x7f08042b
private const val GBOARD_CUT_ICON_RES_ID = 0x7f08042c
private const val GBOARD_PASTE_ICON_RES_ID = 0x7f08042e
private const val GBOARD_UNDO_ICON_RES_ID = 0x7f0804fd
private const val GBOARD_REDO_ICON_RES_ID = 0x7f0804bd

private data class ExtraShortcut(
    val letter: String,
    val actionCode: Int,
    val label: String,
    val dispatchId: Int,
    val iconResId: Int = 0,
)

private data class DigitSnippetShortcut(
    val digit: Int,
    val actionCode: Int,
    val label: String,
    val dispatchId: Int,
)

/**
 * Editable table of all 26 long-press editing shortcuts (A-Z).
 */
private val EXTRA_SHORTCUTS = listOf(
    ExtraShortcut(
        letter = "a",
        actionCode = -0x2766,
        label = "Select All",
        dispatchId = SPECIAL_SELECT_ALL,
        iconResId = GBOARD_SELECT_ALL_ICON_RES_ID,
    ),
    ExtraShortcut(
        letter = "c",
        actionCode = -0x2767,
        label = "Copy",
        dispatchId = SPECIAL_COPY,
        iconResId = GBOARD_COPY_ICON_RES_ID,
    ),
    ExtraShortcut(
        letter = "x",
        actionCode = -0x2769,
        label = "Cut",
        dispatchId = SPECIAL_CUT,
        iconResId = GBOARD_CUT_ICON_RES_ID,
    ),
    ExtraShortcut(
        letter = "v",
        actionCode = -0x2768,
        label = "Paste",
        dispatchId = SPECIAL_PASTE_PLAIN,
        iconResId = GBOARD_PASTE_ICON_RES_ID,
    ),
    ExtraShortcut(
        letter = "f",
        actionCode = -0x27b5,
        label = "Paste",
        dispatchId = CONTEXT_MENU_PASTE,
        iconResId = GBOARD_PASTE_ICON_RES_ID,
    ),
    ExtraShortcut(
        letter = "z",
        actionCode = -0x273d,
        label = "Undo",
        dispatchId = SPECIAL_UNDO,
        iconResId = GBOARD_UNDO_ICON_RES_ID,
    ),
    ExtraShortcut(
        letter = "y",
        actionCode = -0x27a3,
        label = "Redo",
        dispatchId = SPECIAL_REDO,
        iconResId = GBOARD_REDO_ICON_RES_ID,
    ),
    ExtraShortcut(
        letter = "h",
        actionCode = -0x27b0,
        label = "⇤",
        dispatchId = SPECIAL_LINE_START,
    ),
    ExtraShortcut(
        letter = "j",
        actionCode = -0x27b7,
        label = "⇥",
        dispatchId = SPECIAL_LINE_END,
    ),
    ExtraShortcut(
        letter = "b",
        actionCode = -0x27b1,
        label = "⤒",
        dispatchId = SPECIAL_DOC_START,
    ),
    ExtraShortcut(
        letter = "e",
        actionCode = -0x27b2,
        label = "⤓",
        dispatchId = SPECIAL_DOC_END,
    ),
    ExtraShortcut(
        letter = "t",
        actionCode = -0x27b3,
        label = "→|",
        dispatchId = SPECIAL_INDENT,
    ),
    ExtraShortcut(
        letter = "r",
        actionCode = -0x27bc,
        label = "|←",
        dispatchId = SPECIAL_UNINDENT,
    ),
    ExtraShortcut(
        letter = "d",
        actionCode = -0x27b4,
        label = "⌦",
        dispatchId = KEY_EVENT_DISPATCH_FLAG or KEYCODE_FORWARD_DEL,
    ),
    ExtraShortcut(
        letter = "g",
        actionCode = -0x27bf,
        label = "✕",
        dispatchId = SPECIAL_CLEAR_ALL,
    ),
    ExtraShortcut(
        letter = "q",
        actionCode = -0x27b6,
        label = "Esc",
        dispatchId = KEY_EVENT_DISPATCH_FLAG or KEYCODE_ESCAPE,
    ),
    ExtraShortcut(
        letter = "u",
        actionCode = -0x27b8,
        label = "AAA",
        dispatchId = SPECIAL_CASE_UPPER,
    ),
    ExtraShortcut(
        letter = "l",
        actionCode = -0x27b9,
        label = "aaa",
        dispatchId = SPECIAL_CASE_LOWER,
    ),
    ExtraShortcut(
        letter = "s",
        actionCode = -0x27ba,
        label = "Aaa",
        dispatchId = SPECIAL_CASE_CAPITALIZE,
    ),
    ExtraShortcut(
        letter = "k",
        actionCode = -0x27bb,
        label = "[↔]",
        dispatchId = SPECIAL_SELECT_LINE,
    ),
    ExtraShortcut(
        letter = "w",
        actionCode = -0x27bd,
        label = "[w]",
        dispatchId = SPECIAL_SELECT_WORD,
    ),
    ExtraShortcut(
        letter = "i",
        actionCode = -0x27be,
        label = "//",
        dispatchId = SPECIAL_TOGGLE_COMMENT,
    ),
    ExtraShortcut(
        letter = "m",
        actionCode = -0x27c0,
        label = "msg",
        dispatchId = SPECIAL_CASUAL_MSG,
    ),
    ExtraShortcut(
        letter = "n",
        actionCode = -0x27c1,
        label = "Nxt",
        dispatchId = SPECIAL_FIND_NEXT,
    ),
    ExtraShortcut(
        letter = "p",
        actionCode = -0x27c2,
        label = "Prv",
        dispatchId = SPECIAL_FIND_PREV,
    ),
    ExtraShortcut(
        letter = "o",
        actionCode = -0x27c3,
        label = "Rep",
        dispatchId = SPECIAL_REPLACE_ALL,
    ),
)

/**
 * Dynamic 0-9 number key snippet shortcuts (shown only when configured in Customization Settings).
 */
private val SUBSCRIPT_DIGITS = charArrayOf('₀', '₁', '₂', '₃', '₄', '₅', '₆', '₇', '₈', '₉')

private val DIGIT_SNIPPET_SHORTCUTS = (0..9).map { digit ->
    DigitSnippetShortcut(
        digit = digit,
        actionCode = -0x27f0 - digit,
        label = "★${SUBSCRIPT_DIGITS[digit]}",
        dispatchId = SPECIAL_DIGIT_SNIPPET_BASE + digit,
    )
}

private fun Int.toSmaliHex(): String =
    if (this < 0) "-0x${(-this.toLong()).toString(16)}" else "0x${this.toString(16)}"

private fun String.escapeSmali(): String = buildString(length) {
    for (ch in this@escapeSmali) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\t' -> append("\\t")
            '\n' -> append("\\n")
            else -> append(ch)
        }
    }
}

@Suppress("unused")
val keyShortcutPatch = patch(
    name = "KeyShortcut",
    description = "Full A-Z long-press editing suite plus dynamic 0-9 number key snippets (★₀-★₉) configured via Customization Settings.",
    default = true,
) {
    compatibleWith(
        Compatibility(
            name = "Gboard",
            packageName = GBOARD_PACKAGE,
        ),
    )

    extendWith("extensions/gboard-custom-actions.mpe")

    finalize {
        val quickActionClass = runCatching { mutableClassDefBy(QUICK_ACTION_CLASS) }.getOrNull()
            ?: return@finalize
        val policyClass = runCatching { mutableClassDefBy(POLICY_CLASS) }.getOrNull()
            ?: return@finalize
        val placementClass = runCatching { mutableClassDefBy(PLACEMENT_CLASS) }.getOrNull()
            ?: return@finalize
        val reflectionHandlesClass = runCatching { mutableClassDefBy(REFLECTION_HANDLES_CLASS) }.getOrNull()
            ?: return@finalize
        val editorActionsClass = runCatching { mutableClassDefBy(EDITOR_ACTIONS_CLASS) }.getOrNull()
            ?: return@finalize

        // 0. Ensure CustomSettingsHelper cache initializes before key metadata binding.
        runCatching { mutableClassDefBy(RUNTIME_CLASS) }.getOrNull()?.let { runtimeClass ->
            runtimeClass.methods.firstOrNull { method ->
                method.name == "maybePatchMetadata" && method.parameterTypes.size == 2
            }?.addInstructions(
                0,
                """
                invoke-static { p1 }, $CUSTOM_SETTINGS_HELPER_CLASS->ensureInitializedFromView(Landroid/view/View;)V
                """.trimIndent(),
            )
        }

        // 1. Add a public constructor to QuickAction that accepts a custom label and dispatch ID.
        val customQuickActionCtor = ImmutableMethod(
            QUICK_ACTION_CLASS,
            "<init>",
            listOf(
                ImmutableMethodParameter("I", null, "actionCode"),
                ImmutableMethodParameter("I", null, "iconResId"),
                ImmutableMethodParameter("Ljava/lang/String;", null, "label"),
                ImmutableMethodParameter("I", null, "contextMenuActionId"),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
            null,
            null,
            MutableMethodImplementation(6),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                invoke-direct { p0 }, Ljava/lang/Object;-><init>()V
                iput p1, p0, $QUICK_ACTION_CLASS->actionCode:I
                iput p2, p0, $QUICK_ACTION_CLASS->iconResId:I
                iput-object p3, p0, $QUICK_ACTION_CLASS->debugName:Ljava/lang/String;
                iput p4, p0, $QUICK_ACTION_CLASS->contextMenuActionId:I
                const/4 v0, 0x0
                iput-object v0, p0, $QUICK_ACTION_CLASS->shortcut:$SHORTCUT_CLASS
                return-void
                """.trimIndent(),
            )
        }
        quickActionClass.methods.add(customQuickActionCtor)

        // 2. Add resolveCustom(String) to GboardLongPressQuickActionsPolicy and hook resolve(int, String).
        val resolveCustomSmali = buildString {
            appendLine("if-eqz p0, :return_null")
            EXTRA_SHORTCUTS.forEachIndexed { idx, shortcut ->
                appendLine("const-string v0, \"${shortcut.letter.escapeSmali()}\"")
                appendLine("invoke-virtual { p0, v0 }, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z")
                appendLine("move-result v0")
                appendLine("if-eqz v0, :next_$idx")
                appendLine("new-instance v0, $QUICK_ACTION_CLASS")
                appendLine("const v1, ${shortcut.actionCode.toSmaliHex()}")
                appendLine("const v2, ${shortcut.iconResId.toSmaliHex()}")
                appendLine("const-string v3, \"${shortcut.label.escapeSmali()}\"")
                appendLine("const v4, ${shortcut.dispatchId.toSmaliHex()}")
                appendLine("invoke-direct/range { v0 .. v4 }, $QUICK_ACTION_CLASS-><init>(IILjava/lang/String;I)V")
                appendLine("return-object v0")
                appendLine(":next_$idx")
            }
            DIGIT_SNIPPET_SHORTCUTS.forEach { snippet ->
                appendLine("const-string v0, \"${snippet.digit}\"")
                appendLine("invoke-virtual { p0, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z")
                appendLine("move-result v0")
                appendLine("if-eqz v0, :next_digit_${snippet.digit}")
                appendLine("const v0, ${snippet.digit.toSmaliHex()}")
                appendLine("invoke-static { v0 }, $CUSTOM_HELPER_CLASS->hasDigitSnippet(I)Z")
                appendLine("move-result v0")
                appendLine("if-eqz v0, :return_null")
                appendLine("new-instance v0, $QUICK_ACTION_CLASS")
                appendLine("const v1, ${snippet.actionCode.toSmaliHex()}")
                appendLine("const v2, 0x0")
                appendLine("const-string v3, \"${snippet.label.escapeSmali()}\"")
                appendLine("const v4, ${snippet.dispatchId.toSmaliHex()}")
                appendLine("invoke-direct/range { v0 .. v4 }, $QUICK_ACTION_CLASS-><init>(IILjava/lang/String;I)V")
                appendLine("return-object v0")
                appendLine(":next_digit_${snippet.digit}")
            }
            appendLine(":return_null")
            appendLine("const/4 v0, 0x0")
            appendLine("return-object v0")
        }.trimEnd()

        val resolveCustomMethod = ImmutableMethod(
            POLICY_CLASS,
            "resolveCustom",
            listOf(ImmutableMethodParameter("Ljava/lang/String;", null, "pressText")),
            QUICK_ACTION_CLASS,
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(6),
        ).toMutable().apply {
            addInstructions(0, resolveCustomSmali)
        }
        policyClass.methods.add(resolveCustomMethod)

        val resolveMethod = policyClass.methods.firstOrNull {
            it.name == "resolve" && it.parameterTypes == listOf("I", "Ljava/lang/String;")
        } ?: return@finalize

        resolveMethod.addInstructions(
            0,
            """
            invoke-static { p1 }, $POLICY_CLASS->resolveCustom(Ljava/lang/String;)$QUICK_ACTION_CLASS
            move-result-object v0
            if-eqz v0, :original_resolve
            return-object v0
            :original_resolve
            """.trimIndent(),
        )

        // 3. Add applyCustomLabel(...) to GboardLongPressShortcutPlacement and hook insertLongPressAction(...).
        val applyCustomLabelMethod = ImmutableMethod(
            PLACEMENT_CLASS,
            "applyCustomLabel",
            listOf(
                ImmutableMethodParameter("[Ljava/lang/String;", null, "labels"),
                ImmutableMethodParameter(QUICK_ACTION_CLASS, null, "action"),
                ImmutableMethodParameter("Z", null, "first"),
            ),
            "[Ljava/lang/String;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(5),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                if-eqz p0, :done
                if-eqz p1, :done
                iget v0, p1, $QUICK_ACTION_CLASS->iconResId:I
                if-nez v0, :done
                iget-object v0, p1, $QUICK_ACTION_CLASS->debugName:Ljava/lang/String;
                if-eqz v0, :done
                array-length v1, p0
                if-lez v1, :done
                if-eqz p2, :last_slot
                const/4 v1, 0x0
                goto :store_label
                :last_slot
                add-int/lit8 v1, v1, -0x1
                :store_label
                aput-object v0, p0, v1
                :done
                return-object p0
                """.trimIndent(),
            )
        }
        placementClass.methods.add(applyCustomLabelMethod)

        val insertMethod = reflectionHandlesClass.methods.firstOrNull {
            it.name == "insertLongPressAction"
        } ?: return@finalize

        val insertInstructions = insertMethod.implementation?.instructions ?: return@finalize
        val labelsCallIndex = insertInstructions.indexOfFirst { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == PLACEMENT_CLASS && ref.name == "labels"
        }
        if (labelsCallIndex >= 0 && labelsCallIndex + 1 < insertInstructions.size) {
            val moveResultInstruction = insertInstructions[labelsCallIndex + 1] as? OneRegisterInstruction
            if (moveResultInstruction != null) {
                val resultReg = moveResultInstruction.registerA
                insertMethod.addInstructions(
                    labelsCallIndex + 2,
                    """
                    invoke-static { v$resultReg, p3, p4 }, $PLACEMENT_CLASS->applyCustomLabel([Ljava/lang/String;${QUICK_ACTION_CLASS}Z)[Ljava/lang/String;
                    move-result-object v$resultReg
                    """.trimIndent(),
                )
            }
        }

        // 4. Route KEY_EVENT_DISPATCH_FLAG and SPECIAL_ACTION_FLAG inside both perform() overloads.
        val imsPerformMethod = editorActionsClass.methods.firstOrNull { method ->
            method.name == "perform" &&
                method.parameterTypes == listOf(IMS_TYPE, "I", "Z", BOOLEAN_SUPPLIER_TYPE)
        }
        imsPerformMethod?.addInstructions(
            0,
            """
            const/high16 v0, ${KEY_EVENT_DISPATCH_FLAG.toSmaliHex()}
            and-int v0, p1, v0
            if-eqz v0, :check_special
            const/high16 v0, ${KEY_EVENT_DISPATCH_FLAG.toSmaliHex()}
            xor-int v0, p1, v0
            invoke-static { p0, v0, p3 }, $EDITOR_ACTIONS_CLASS->sendKey(${IMS_TYPE}I${BOOLEAN_SUPPLIER_TYPE})Z
            move-result v0
            return v0
            :check_special
            const/high16 v0, ${SPECIAL_ACTION_FLAG.toSmaliHex()}
            and-int v0, p1, v0
            if-eqz v0, :original_perform
            if-nez p0, :get_ic
            const/4 v0, 0x0
            return v0
            :get_ic
            invoke-virtual { p0 }, Landroid/inputmethodservice/InputMethodService;->getCurrentInputConnection()Landroid/view/inputmethod/InputConnection;
            move-result-object v0
            invoke-static { p0, v0, p1, p2 }, $CUSTOM_HELPER_CLASS->perform(${CONTEXT_TYPE}${INPUT_CONNECTION_TYPE}IZ)Z
            move-result v0
            return v0
            :original_perform
            """.trimIndent(),
        )

        val icPerformMethod = editorActionsClass.methods.firstOrNull { method ->
            method.name == "perform" &&
                method.parameterTypes == listOf(INPUT_CONNECTION_TYPE, "I", "Z", BOOLEAN_SUPPLIER_TYPE)
        }
        icPerformMethod?.addInstructions(
            0,
            """
            const/high16 v0, ${KEY_EVENT_DISPATCH_FLAG.toSmaliHex()}
            and-int v0, p1, v0
            if-eqz v0, :check_special
            const/high16 v0, ${KEY_EVENT_DISPATCH_FLAG.toSmaliHex()}
            xor-int v0, p1, v0
            invoke-static { p0, v0, p3 }, $EDITOR_ACTIONS_CLASS->sendKey(${INPUT_CONNECTION_TYPE}I${BOOLEAN_SUPPLIER_TYPE})Z
            move-result v0
            return v0
            :check_special
            const/high16 v0, ${SPECIAL_ACTION_FLAG.toSmaliHex()}
            and-int v0, p1, v0
            if-eqz v0, :original_perform
            const/4 v0, 0x0
            invoke-static { v0, p0, p1, p2 }, $CUSTOM_HELPER_CLASS->perform(${CONTEXT_TYPE}${INPUT_CONNECTION_TYPE}IZ)Z
            move-result v0
            return v0
            :original_perform
            """.trimIndent(),
        )
    }
}
