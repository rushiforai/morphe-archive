// patches/src/main/kotlin/app/zaxor/patches/gboard/flags/GboardFeatureFlagPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Gboard Typing, Toolbar & Clipboard patches (21 patches)

package app.zaxor.patches.gboard.flags

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.gboard.settings.gboardSettingsMenuPatch
import app.zaxor.patches.gboard.shared.GboardConstants.CATEGORY_CLIPBOARD
import app.zaxor.patches.gboard.shared.GboardConstants.CATEGORY_TOOLBAR
import app.zaxor.patches.gboard.shared.GboardConstants.CATEGORY_TYPING
import app.zaxor.patches.gboard.shared.GboardConstants.COMPATIBILITY_GBOARD
import app.zaxor.patches.gboard.shared.GboardConstants.EXTENSION_PREFIX
import app.zaxor.patches.gboard.shared.GboardConstants.HOOKS_CLASS
import app.zaxor.patches.gboard.shared.GboardFeatureId
import app.zaxor.patches.gboard.shared.applyGboardDefault
import app.zaxor.patches.gboard.shared.ensureGboardFlagEngineHooked
import app.zaxor.patches.gboard.shared.gbContainsAllStrings
import app.zaxor.patches.gboard.shared.gbContainsString
import app.zaxor.patches.gboard.shared.gbFieldRef
import app.zaxor.patches.gboard.shared.gbIntLiteral
import app.zaxor.patches.gboard.shared.gbMethodRef
import app.zaxor.patches.gboard.shared.markGboardFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private fun gboardFlagFeaturePatch(
    name: String,
    description: String,
    categoryName: String,
    featureId: String,
    default: Boolean = true,
) = patch(
    name = name,
    description = description,
    default = default,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(categoryName)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        ensureGboardFlagEngineHooked()
        markGboardFeatureApplied(featureId)
    }
}

// =========================================================================
// Typing, Grammar & Smart Input (10)
// =========================================================================

@Suppress("unused")
val gboardGrammarCheckerPatch = gboardFlagFeaturePatch(
    name = "Grammar checker and Smart Compose",
    description = "Enables Gboard inline grammar correction and client-side Smart Compose predictions via the Dynamic Flag Engine (GPL-3.0 credits: JZ6/Flexboard, jasonwu1994, assc0d3r/GLYPHCHEMY).",
    categoryName = CATEGORY_TYPING,
    featureId = GboardFeatureId.GRAMMAR_CHECKER,
    default = true,
)

@Suppress("unused")
val gboardCursorTrackpadPatch = gboardFlagFeaturePatch(
    name = "2D cursor trackpad and lock mode",
    description = "Enables 2D spacebar cursor trackpad navigation and cursor lock mode via free_cursor / free_cursor_lock_mode / free_cursor_trackpadlike (GPL-3.0 credits: jasonwu1994, kveld9, assc0d3r/GLYPHCHEMY).",
    categoryName = CATEGORY_TYPING,
    featureId = GboardFeatureId.CURSOR_TRACKPAD,
    default = true,
)

@Suppress("unused")
val gboardCloseProactiveSuggestionsPatch = gboardFlagFeaturePatch(
    name = "Close proactive suggestions button",
    description = "Adds an (X) dismiss button to proactive suggestion chips via enable_close_proactive_suggestions_access_point (GPL-3.0 credit: JZ6/Flexboard, jasonwu1994).",
    categoryName = CATEGORY_TYPING,
    featureId = GboardFeatureId.CLOSE_PROACTIVE_SUGGESTIONS,
    default = true,
)

@Suppress("unused")
val gboardQuickSuperInsertPatch = gboardFlagFeaturePatch(
    name = "Quick Insert / Super Insert",
    description = "Opt-in dynamic override for super_insert & super_insert_vk quick-insert suggestions (off by default for privacy; GPL-3.0 credit: jasonwu1994, ImNoammm).",
    categoryName = CATEGORY_TYPING,
    featureId = GboardFeatureId.QUICK_SUPER_INSERT,
    default = false,
)

@Suppress("unused")
val gboardDeviceIntelligencePatch = gboardFlagFeaturePatch(
    name = "Device intelligence and email completion",
    description = "Enables local device intelligence suggestions and email provider auto-completion via the Dynamic Flag Engine (GPL-3.0 credit: jasonwu1994, assc0d3r/GLYPHCHEMY).",
    categoryName = CATEGORY_TYPING,
    featureId = GboardFeatureId.DEVICE_INTELLIGENCE,
    default = true,
)

@Suppress("unused")
val gboardRemoveTranslateLimitPatch = patch(
    name = "Remove inline translate character limit",
    description = "Removes the 200-character LengthFilter on Gboard's inline TranslateKeyboard EditTextOnKeyboard (runtime toggleable; GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_TYPING)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.REMOVE_TRANSLATE_LIMIT)
        val targetCls = classDefByOrNull("Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;")
            ?: throw PatchException("Gboard: TranslateKeyboard class not found.")
        val mutableCls = mutableClassDefBy(targetCls.type)
        val layoutReady = mutableCls.methods.firstOrNull { m ->
            m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf(
                    "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;",
                    "Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;",
                ) &&
                m.implementation != null
        } ?: throw PatchException("Gboard: TranslateKeyboard layout-ready method not found.")

        val insns = layoutReady.instructions.toList()
        val editPutIdx = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.IPUT_OBJECT &&
                insn.gbFieldRef()?.type == "Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;"
        }
        if (editPutIdx < 0) {
            throw PatchException("Gboard: EditTextOnKeyboard field write not found in TranslateKeyboard.")
        }
        val reg = (insns[editPutIdx] as TwoRegisterInstruction).registerA
        layoutReady.addInstructions(
            editPutIdx + 1,
            "invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->removeTranslateLimit(Landroid/widget/EditText;)V",
        )
    }
}

@Suppress("unused")
val gboardAiWritingToolsPatch = gboardFlagFeaturePatch(
    name = "AI Writing Tools and stylization",
    description = "Opt-in toggle exposing Gboard AI Writing Tools & text stylization flags on AICore-capable phones (defaults OFF to avoid AICore startup crashes; GPL-3.0 credit: jasonwu1994).",
    categoryName = CATEGORY_TYPING,
    featureId = GboardFeatureId.AI_WRITING_TOOLS,
    default = false,
)

@Suppress("unused")
val gboardOcrScanTextPatch = gboardFlagFeaturePatch(
    name = "OCR Scan Text tool",
    description = "Opt-in toggle unlocking Gboard camera OCR text scanning across locales via enable_ocr & enabled_ocr_language_tags (GPL-3.0 credit: jasonwu1994).",
    categoryName = CATEGORY_TYPING,
    featureId = GboardFeatureId.OCR_SCAN_TEXT,
    default = false,
)

@Suppress("unused")
val gboardRamblerDictationPatch = gboardFlagFeaturePatch(
    name = "Agentic dictation and Rambler toolbar",
    description = "Opt-in toggle unlocking experimental Agentic Dictation & Rambler toolbar flags (GPL-3.0 credit: JZ6/Flexboard, assc0d3r/GLYPHCHEMY).",
    categoryName = CATEGORY_TYPING,
    featureId = GboardFeatureId.RAMBLER_AGENTIC_DICTATION,
    default = false,
)

@Suppress("unused")
val gboardAdvancedVoiceBluetoothPatch = gboardFlagFeaturePatch(
    name = "Bluetooth microphone and advanced voice",
    description = "Enables Bluetooth microphone dictation setting and longform voice typing flags (GPL-3.0 credit: jasonwu1994, kveld9, assc0d3r/GLYPHCHEMY).",
    categoryName = CATEGORY_TYPING,
    featureId = GboardFeatureId.ADVANCED_VOICE_BLUETOOTH,
    default = true,
)

// =========================================================================
// Toolbar, Keys & Layout (6)
// =========================================================================

@Suppress("unused")
val gboardAccessPointsRedesignPatch = gboardFlagFeaturePatch(
    name = "Redesigned access points toolbar",
    description = "Enables Gboard's Panel V2 access-points toolbar redesign via enable_access_points_menu_redesign (GPL-3.0 credit: jasonwu1994, kveld9).",
    categoryName = CATEGORY_TOOLBAR,
    featureId = GboardFeatureId.ACCESS_POINTS_REDESIGN,
    default = true,
)

private val toolbarCountOption = intOption(
    key = "defaultToolbarCount",
    default = 6,
    title = "Default top toolbar icons",
    description = "Initial maximum icons on Gboard's top toolbar (4–10, adjustable live in Gboard X0R Toolbar Studio).",
    required = false,
) { it != null && it in 4..10 }

@Suppress("unused")
val gboardCustomToolbarCountPatch = patch(
    name = "Custom top toolbar item count",
    description = "Raises the top toolbar slot capacity (4–10 icons, live configurable) via Dynamic Flag Engine overrides on config_max_access_points & config_default_access_points_num_on_bar (GPL-3.0 credit: JZ6/Flexboard, jasonwu1994, assc0d3r/GLYPHCHEMY).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_TOOLBAR)
    dependsOn(gboardSettingsMenuPatch)
    toolbarCountOption()

    execute {
        ensureGboardFlagEngineHooked()
        markGboardFeatureApplied(GboardFeatureId.CUSTOM_TOOLBAR_ITEM_COUNT)
        applyGboardDefault("gboard_toolbar_item_count", (toolbarCountOption.value ?: 6).toString())
    }
}

@Suppress("unused")
val gboardKeyBorderShapesPatch = gboardFlagFeaturePatch(
    name = "Key border shapes and pill keys",
    description = "Enables pill-shaped and customizable key border geometry options via more_pill_keys (GPL-3.0 credit: jasonwu1994, ImNoammm, kveld9).",
    categoryName = CATEGORY_TOOLBAR,
    featureId = GboardFeatureId.KEY_BORDER_SHAPES,
    default = true,
)

@Suppress("unused")
val gboardZeroBottomInsetPatch = patch(
    name = "Zero bottom inset and gesture chin",
    description = "Eliminates the empty gesture-navigation chin below Gboard with live pixel padding and optional Android 11+ IME nav bar hiding (GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_TOOLBAR)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.ZERO_BOTTOM_INSET)
        var hooksApplied = 0

        // 1. KeyboardModeUtils.getKeyboardBottomOffset(Context, int, int, boolean) -> I
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val target = cls.methods.firstOrNull { m ->
                m.returnType == "I" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I", "I", "Z") &&
                    m.gbContainsAllStrings("KeyboardModeUtils.java", "getKeyboardBottomOffset")
            } ?: return@classDefForEach
            val mutable = mutableClassDefBy(cls.type).methods.single {
                it.name == target.name && it.parameterTypes == target.parameterTypes && it.returnType == target.returnType
            }
            if ((mutable.implementation?.registerCount ?: 0) >= 5) {
                mutable.addInstructions(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->getBottomPadding()I
                        move-result v0
                        if-ltz v0, :gb_skip_km_inset
                        return v0
                        :gb_skip_km_inset
                    """.trimIndent(),
                )
                hooksApplied++
            }
        }

        // 2. WindowMetricsNotification static ()I bottom inset getter
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasAnchor = cls.methods.any { m ->
                m.gbContainsAllStrings("WindowMetricsNotification.java", "No window/display metrics has been notified.")
            }
            if (!hasAnchor) return@classDefForEach
            val target = cls.directMethods.firstOrNull { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.isEmpty() && m.returnType == "I" && m.implementation != null
            } ?: return@classDefForEach
            val mutable = mutableClassDefBy(cls.type).methods.single {
                it.name == target.name && it.parameterTypes.isEmpty() && it.returnType == "I"
            }
            if ((mutable.implementation?.registerCount ?: 0) >= 1) {
                mutable.addInstructions(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->getBottomPadding()I
                        move-result v0
                        if-ltz v0, :gb_skip_wm_inset
                        return v0
                        :gb_skip_wm_inset
                    """.trimIndent(),
                )
                hooksApplied++
            }
        }

        // 3. GoogleInputMethodService.onWindowShown()V
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val target = cls.virtualMethods.firstOrNull { m ->
                m.name == "onWindowShown" && m.parameterTypes.isEmpty() && m.returnType == "V" &&
                    m.gbContainsAllStrings("GoogleInputMethodService.java", "onWindowShown")
            } ?: return@classDefForEach
            val mutable = mutableClassDefBy(cls.type).methods.single {
                it.name == "onWindowShown" && it.parameterTypes.isEmpty() && it.returnType == "V"
            }
            mutable.addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, $HOOKS_CLASS->applyImeNavBarInset(Landroid/inputmethodservice/InputMethodService;)V",
            )
            hooksApplied++
        }

        if (hooksApplied == 0) {
            throw PatchException("Gboard: Could not locate any bottom-inset target methods.")
        }
    }
}

@Suppress("unused")
val gboardExpressiveUiPatch = gboardFlagFeaturePatch(
    name = "Expressive settings and UI polish",
    description = "Enables Material 3 Expressive settings styling and enhanced layout flags (GPL-3.0 credit: jasonwu1994, assc0d3r/GLYPHCHEMY).",
    categoryName = CATEGORY_TOOLBAR,
    featureId = GboardFeatureId.EXPRESSIVE_UI_LAYOUT,
    default = true,
)

@Suppress("unused")
val gboardVoiceTypingIncognitoPatch = patch(
    name = "Voice typing in incognito",
    description = "Allows microphone voice dictation inside private fields and forced incognito mode (runtime toggleable; GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_TOOLBAR)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.VOICE_TYPING_INCOGNITO)
        var hooked = false
        val pattern = listOf(
            Opcode.INVOKE_STATIC,
            Opcode.MOVE_RESULT,
            Opcode.IF_NEZ,
            Opcode.INVOKE_STATIC,
            Opcode.MOVE_RESULT,
            Opcode.IF_NEZ,
            Opcode.IF_EQZ,
        )
        classDefForEach { cls ->
            if (hooked || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType != "Z" ||
                    m.parameterTypes.map(CharSequence::toString) != listOf("Landroid/content/Context;", "Landroid/view/inputmethod/EditorInfo;", "Z")
                ) continue
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in 0..(insns.size - pattern.size)) {
                    if (pattern.indices.all { k -> insns[i + k].opcode == pattern[k] }) {
                        val reg = (insns[i + 2] as? OneRegisterInstruction)?.registerA ?: continue
                        val mutable = mutableClassDefBy(cls.type).methods.single {
                            it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType
                        }
                        mutable.addInstructions(
                            i + 2,
                            """
                                invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->overrideVoiceTypingIncognito(Z)Z
                                move-result v$reg
                            """.trimIndent(),
                        )
                        hooked = true
                        return@classDefForEach
                    }
                }
            }
        }
        if (!hooked) {
            throw PatchException("Gboard: Could not locate voice-typing incognito predicate.")
        }
    }
}

// =========================================================================
// Clipboard Power Suite (5)
// =========================================================================

@Suppress("unused")
val gboardClipboardRetentionPatch = patch(
    name = "Extended clipboard retention TTL",
    description = "Extends unpinned clipboard history expiration from 1 hour up to 168 hours (configurable live in Clipboard Studio; GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_CLIPBOARD)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.CLIPBOARD_EXTENDED_RETENTION)
        var hooked = false
        classDefForEach { cls ->
            if (hooked || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val target = cls.methods.firstOrNull { m ->
                m.returnType == "J" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") &&
                    m.gbContainsString("getUnpinnedItemTimeLimitInMilliSeconds")
            } ?: return@classDefForEach
            val mutable = mutableClassDefBy(cls.type).methods.single {
                it.name == target.name && it.parameterTypes == target.parameterTypes && it.returnType == "J"
            }
            mutable.addInstructions(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->getClipboardRetentionMillis()J
                    move-result-wide v0
                    return-wide v0
                """.trimIndent(),
            )
            hooked = true
        }
        if (!hooked) {
            throw PatchException("Gboard: Could not locate getUnpinnedItemTimeLimitInMilliSeconds method.")
        }
    }
}

@Suppress("unused")
val gboardClipboardRaiseLimitPatch = patch(
    name = "Raise unpinned clipboard limit",
    description = "Raises unpinned clipboard item capacity beyond stock 5/100 caps (live configurable 10–200 in Clipboard Studio; GPL-3.0 credit: jasonwu1994, kveld9, assc0d3r/GLYPHCHEMY).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_CLIPBOARD)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.CLIPBOARD_RAISE_LIMIT)
        var hookedSites = 0

        // 1. Locate clipboard adapter via "Incompatible type for view holder."
        var adapterClass: String? = null
        classDefForEach { cls ->
            if (adapterClass != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.methods.any { it.gbContainsString("Incompatible type for view holder.") }) {
                adapterClass = cls.type
            }
        }
        if (adapterClass != null) {
            val mutAdapter = mutableClassDefBy(adapterClass)
            // Prune cap (CONST_4 = 5 with Set.size())
            mutAdapter.methods.firstOrNull { m ->
                m.returnType == "V" && m.parameterTypes.isEmpty() && m.implementation != null &&
                    m.instructions.any { it.opcode == Opcode.CONST_4 && it.gbIntLiteral() == 5 } &&
                    m.instructions.any { it.gbMethodRef()?.let { r -> r.definingClass == "Ljava/util/Set;" && r.name == "size" } == true }
            }?.let { pruneMethod ->
                val body = pruneMethod.instructions.toList()
                val idx = body.indexOfFirst { it.opcode == Opcode.CONST_4 && it.gbIntLiteral() == 5 }
                if (idx >= 0) {
                    val reg = (body[idx] as OneRegisterInstruction).registerA
                    pruneMethod.replaceInstruction(idx, "invoke-static {}, $HOOKS_CLASS->getClipboardUnpinnedLimit()I")
                    pruneMethod.addInstructions(idx + 1, "move-result v$reg")
                    hookedSites++
                }
            }

            // Residual RSUB_INT_LIT8 = 100 in adapter prune path
            mutAdapter.methods.filter { m ->
                m.returnType == "V" && m.parameterTypes.isEmpty() && m.implementation != null &&
                    m.instructions.any { it.opcode == Opcode.RSUB_INT_LIT8 && it.gbIntLiteral() == 100 }
            }.forEach { m ->
                val sites = m.instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RSUB_INT_LIT8 && it.value.gbIntLiteral() == 100 }
                    .map { it.index to (it.value as TwoRegisterInstruction) }
                    .toList()
                for ((idx, twoReg) in sites.asReversed()) {
                    m.replaceInstruction(idx, "invoke-static { v${twoReg.registerB} }, $HOOKS_CLASS->getClipboardRemainingBudget(I)I")
                    m.addInstructions(idx + 1, "move-result v${twoReg.registerA}")
                    hookedSites++
                }
            }
        }

        // 2. Clipboard loader SQLite caps ("timestamp DESC limit %d")
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val target = cls.methods.firstOrNull { m ->
                m.returnType == "Ljava/lang/Object;" && m.parameterTypes.isEmpty() &&
                    m.gbContainsAllStrings("timestamp DESC limit %d", "(%s & %d) = 0 AND (%s & %d) = 0 AND %s >= ?")
            } ?: return@classDefForEach
            val mutable = mutableClassDefBy(cls.type).methods.single {
                it.name == target.name && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;"
            }
            val sites = mutable.instructions.withIndex()
                .filter { (_, insn) ->
                    (insn.opcode == Opcode.CONST_16 || insn.opcode == Opcode.RSUB_INT_LIT8) &&
                        insn.gbIntLiteral() == 100
                }
                .map { it.index to it.value }
                .toList()
            for ((idx, insn) in sites.asReversed()) {
                when (insn.opcode) {
                    Opcode.CONST_16 -> {
                        val reg = (insn as OneRegisterInstruction).registerA
                        mutable.replaceInstruction(idx, "invoke-static {}, $HOOKS_CLASS->getClipboardUnpinnedLimit()I")
                        mutable.addInstructions(idx + 1, "move-result v$reg")
                        hookedSites++
                    }
                    Opcode.RSUB_INT_LIT8 -> {
                        val two = insn as TwoRegisterInstruction
                        mutable.replaceInstruction(idx, "invoke-static { v${two.registerB} }, $HOOKS_CLASS->getClipboardRemainingBudget(I)I")
                        mutable.addInstructions(idx + 1, "move-result v${two.registerA}")
                        hookedSites++
                    }
                    else -> Unit
                }
            }
        }

        if (hookedSites == 0) {
            throw PatchException("Gboard: Could not locate clipboard unpinned cap sites.")
        }
    }
}

@Suppress("unused")
val gboardClipboardGridColumnsPatch = patch(
    name = "Custom clipboard grid columns",
    description = "Lets you switch Gboard's clipboard history grid between 1, 2, or 3 columns dynamically (GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_CLIPBOARD)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.CLIPBOARD_GRID_COLUMNS)
        val clsDef = classDefByOrNull("Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;")
            ?: throw PatchException("Gboard: ClipboardKeyboard class not found.")
        val mutableCls = mutableClassDefBy(clsDef.type)
        val target = mutableCls.methods.firstOrNull { m ->
            m.returnType == "I" && m.parameterTypes.isEmpty() && m.implementation != null &&
                !AccessFlags.STATIC.isSet(m.accessFlags) && !AccessFlags.SYNTHETIC.isSet(m.accessFlags)
        } ?: throw PatchException("Gboard: ClipboardKeyboard grid-column ()I method not found.")

        target.addInstructions(
            0,
            """
                invoke-static {}, $HOOKS_CLASS->getClipboardGridColumns()I
                move-result v0
                return v0
            """.trimIndent(),
        )
    }
}

@Suppress("unused")
val gboardClipboardCharLimitPatch = gboardFlagFeaturePatch(
    name = "Raise per-clip character limit",
    description = "Raises text_clip_item_char_limit up to 100k characters per clipboard item via the Dynamic Flag Engine (live configurable in Clipboard Studio; GPL-3.0 credit: jasonwu1994, assc0d3r/GLYPHCHEMY).",
    categoryName = CATEGORY_CLIPBOARD,
    featureId = GboardFeatureId.CLIPBOARD_CHAR_LIMIT,
    default = true,
)

@Suppress("unused")
val gboardClipboardQuickPasteIncognitoPatch = patch(
    name = "Quick paste and clipboard in incognito",
    description = "Enables direct system clipboard quick-paste flag and allows clipboard capture/paste in incognito mode (runtime toggleable; GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_CLIPBOARD)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        ensureGboardFlagEngineHooked()
        markGboardFeatureApplied(GboardFeatureId.CLIPBOARD_QUICK_PASTE_INCOGNITO)

        // Hook onPrimaryClipChanged incognito gate via string "clipboard_primary_uri"
        val pat = listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_NEZ, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID)
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val target = cls.methods.firstOrNull { m ->
                m.name == "onPrimaryClipChanged" && m.parameterTypes.isEmpty() && m.returnType == "V" &&
                    m.gbContainsString("clipboard_primary_uri")
            } ?: return@classDefForEach
            val mutable = mutableClassDefBy(cls.type).methods.single {
                it.name == "onPrimaryClipChanged" && it.parameterTypes.isEmpty() && it.returnType == "V"
            }
            val insns = mutable.instructions.toList()
            for (i in 0..(insns.size - pat.size)) {
                if (pat.indices.all { k -> insns[i + k].opcode == pat[k] }) {
                    val reg = (insns[i + 1] as? OneRegisterInstruction)?.registerA ?: continue
                    mutable.addInstructions(
                        i + 2,
                        """
                            invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->overrideClipboardIncognito(Z)Z
                            move-result v$reg
                        """.trimIndent(),
                    )
                    return@classDefForEach
                }
            }
        }
    }
}
