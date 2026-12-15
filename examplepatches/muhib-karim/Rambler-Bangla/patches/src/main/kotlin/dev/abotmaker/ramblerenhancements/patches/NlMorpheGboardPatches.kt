/*
 * Rambler Bangla - Gboard 18.5.4 ports of nl-morphe-patches features:
 *   1. AMOLED Dark Keyboard (pure #000000 Material 3 dark surfaces)
 *   2. Rambler Toolbar & Revert Extras (overflow menu, keep rewritten on revert, quick-paste)
 *   3. Hidden Flags Override (native Gboard override-store toggles)
 *
 * Adapted from johninnld/nl-morphe-patches (GPL-3.0). See ATTRIBUTION.md and THIRD-PARTY-NOTICES.md.
 */
package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val AMOLED_DARK_BACKGROUND = "0xff000000"
internal const val SETTINGS_CLASS_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerEnhancementsSettings;"
internal const val CLIPBOARD_REORDER_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerClipboardReorderRuntime;"
private const val CLIPBOARD_STOCK_MOVE_HELPER = "ramblerStockMovementFlags"
private const val CLIPBOARD_STOCK_DRAW_HELPER = "ramblerStockOnChildDraw"

private val AMOLED_SURFACE_TOKENS = listOf(
    "color_gm3_surface_dim",
    "color_gm3_surface_container",
    "color_gm3_surface_container_low",
    "color_gm3_surface_container_lowest",
)

@Suppress("unused")
val gboardAmoledDarkKeyboardPatch = bytecodePatch(
    name = "AMOLED Dark Keyboard",
    description = "Adds a live Settings toggle (off by default) to turn Gboard's Material You dark " +
        "keyboard surfaces pure AMOLED black (#000000) while preserving stock dark gray contrast " +
        "whenever turned off, and leaving the light theme, accent colors, and key faces unchanged. " +
        "Ported from nl-morphe-patches for Gboard 18.5.4.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerSharedExtensionPatch, ramblerSharedSettingsResourcePatch, gboardAmoledDarkKeyboardResourcePatch)

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.AMOLED_DARK_KEYBOARD)
        val targets = resolveAmoledPaletteTargets(this)
        targets.constructor.applyAmoledDarkPalette(targets.isLightField, targets.surfaceFields)
    }
}

@Suppress("unused")
val gboardClipboardReorderPatch = bytecodePatch(
    name = "Clipboard Drag-to-Reorder",
    description = "Enables tap-and-hold drag-to-reorder on Gboard 18.5.4's clipboard grid/list " +
        "(rearranges within Pinned or Recent and persists across reopens/reboots) while preserving " +
        "stationary long-press Pin/Delete popup, swipe-to-delete with Undo, and a live Settings toggle.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerSharedExtensionPatch, ramblerSharedSettingsResourcePatch, gboardClipboardReorderResourcePatch)

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.CLIPBOARD_REORDER)
        applyClipboardDragReorder(resolveClipboardTouchCallbackTargets(this))
    }
}

@Suppress("unused")
val ramblerToolbarExtrasPatch = ramblerFeaturePatch(
    name = "Rambler Toolbar & Revert Extras",
    description = "Enables Gboard 18.5.4's floating Rambler toolbar overflow menu, keeps rewritten " +
        "text when reverting from the full transcript, and activates one-tap direct clipboard " +
        "quick-paste. Ported from nl-morphe-patches for Gboard 18.5.4.",
    feature = RamblerFeature.RAMBLER_EXTRAS,
    ramblerToolbarExtrasResourcePatch,
)

@Suppress("unused")
val gboardHiddenFlagsOverridePatch = ramblerFeaturePatch(
    name = "Hidden Flags Override",
    description = "Applies curated Gboard 18.5.4 hidden/beta flags (direct quick-paste chip, " +
        "Rambler toolbar overflow, preserve rewritten on revert, auto parallel retry, toolbar " +
        "entry, UI persistence, emoji skin-tone replacement, email provider completion) through " +
        "Gboard's own OVERRIDE flag store with live toggles inside Settings. Ported from " +
        "nl-morphe-patches for Gboard 18.5.4.",
    feature = RamblerFeature.HIDDEN_FLAGS,
    gboardHiddenFlagsOverrideResourcePatch,
)

@Suppress("unused")
val ramblerAtMentionSuggestionsPatch = ramblerFeaturePatch(
    name = "At-Mention & Email Strip Suggestions",
    description = "Native Gboard suggestion-strip personalized @handle and email domain suggestions: " +
        "renders directly inside Gboard's own themed suggestion bar (zero floating overlay; matches " +
        "AMOLED Dark, Material You, Frosted Glass & Custom Themes), learns typed/sent/dictated " +
        "@mentions (e.g. @username, @team) without fixed standalone defaults, supports native " +
        "drag-up-to-remove and Settings add/manage, and stays fail-closed in password/incognito " +
        "fields for Gboard 18.5.4.",
    feature = RamblerFeature.AT_MENTION_SUGGESTIONS,
    ramblerAtMentionSuggestionsResourcePatch,
)

internal data class AmoledPaletteTargets(
    val constructor: MutableMethod,
    val isLightField: String,
    val surfaceFields: List<String>,
)

internal fun resolveAmoledPaletteTargets(context: BytecodePatchContext): AmoledPaletteTargets {
    val matches = mutableListOf<Pair<ClassDef, Method>>()
    context.classDefForEach { cls ->
        cls.methods.filter { it.containsAllStrings(*AMOLED_SURFACE_TOKENS.toTypedArray()) }
            .forEach { matches += cls to it }
    }
    val (paletteClass, builderMethod) = matches.singleOrNull()
        ?: throw PatchException(
            "FAIL-CLOSED: Expected exactly 1 Material 3 GM3 palette class owning $AMOLED_SURFACE_TOKENS, found ${matches.size}",
        )

    val builderInsns = builderMethod.implementation!!.instructions.toList()
    val fieldsByToken = linkedMapOf<String, String>()
    for (idx in builderInsns.indices) {
        val str = builderInsns[idx].stringRefOrNull ?: continue
        if (str !in AMOLED_SURFACE_TOKENS || str in fieldsByToken) continue
        ((idx + 1) until minOf(idx + 7, builderInsns.size))
            .firstNotNullOfOrNull { builderInsns[it].fieldRefIf(Opcode.IGET, paletteClass.type, "I")?.toString() }
            ?.let { fieldsByToken[str] = it }
    }
    if (fieldsByToken.size != AMOLED_SURFACE_TOKENS.size) {
        throw PatchException(
            "FAIL-CLOSED: Expected all 4 GM3 surface fields in ${paletteClass.type}, resolved ${fieldsByToken.keys}",
        )
    }

    val ctor = context.mutableClassDefBy(paletteClass.type).methods.singleOrNull {
        it.matchesSig("<init>", listOf(TYPE_CONTEXT, "Z"), "V")
    } ?: throw PatchException("FAIL-CLOSED: Missing <init>(Context, Z)V on GM3 palette class ${paletteClass.type}")

    val boolFields = paletteClass.instanceFields.filter { it.type == "Z" }
    val isLightFieldRef = boolFields.singleOrNull()?.let { "${paletteClass.type}->${it.name}:Z" }
        ?: throw PatchException("FAIL-CLOSED: Expected 1 boolean isLight field on ${paletteClass.type}, found ${boolFields.size}")

    return AmoledPaletteTargets(
        constructor = ctor,
        isLightField = isLightFieldRef,
        surfaceFields = AMOLED_SURFACE_TOKENS.map(fieldsByToken::getValue),
    )
}

internal fun MutableMethod.applyAmoledDarkPalette(
    isLightField: String,
    surfaceFields: List<String>,
) {
    require(surfaceFields.isNotEmpty()) { "No palette fields to override in $definingClass->$name" }
    val impl = implementation ?: throw PatchException("No instructions in $definingClass->$name")
    val instructions = impl.instructions.toList()
    if (instructions.any {
            it.isInvokeStatic() && it.methodRefIf(SETTINGS_CLASS_TYPE, "isAmoledDarkKeyboardEnabled") != null
        }
    ) return

    for (field in surfaceFields) {
        if (instructions.none { it.opcode == Opcode.IPUT && it.fieldRefOrNull?.toString() == field }) {
            throw PatchException("FAIL-CLOSED: Could not find stock $field write in $definingClass->$name")
        }
    }
    val returns = returnVoidIndices()
    if (returns.size != 1) {
        throw PatchException("FAIL-CLOSED: Expected 1 RETURN_VOID in $definingClass->$name, found ${returns.size}")
    }

    val localCount = impl.registerCount - (1 + paramWordCount)
    val scratch = minOf(localCount - 1, 15)
    if (scratch < 0) throw PatchException("FAIL-CLOSED: No local register available in $definingClass->$name")
    if (localCount > 15 && localCount < 2) {
        throw PatchException("FAIL-CLOSED: Need 2 low local registers for high p0 in $definingClass->$name")
    }

    val (objReg, valReg, preamble) = if (localCount <= 15) {
        Triple("p0", "v$scratch", "")
    } else {
        Triple("v0", "v1", "move-object/from16 v0, p0\n")
    }
    val returnIndex = returns.single()
    val snippet = buildString {
        append(preamble)
        appendLine("iget-boolean $valReg, $objReg, $isLightField")
        appendLine("if-nez $valReg, :amoled_dark_surface_done")
        appendLine("invoke-static {}, $SETTINGS_CLASS_TYPE->isAmoledDarkKeyboardEnabled()Z")
        appendLine("move-result $valReg")
        appendLine("if-eqz $valReg, :amoled_dark_surface_done")
        appendLine("const/high16 $valReg, $AMOLED_DARK_BACKGROUND")
        surfaceFields.forEach { appendLine("iput $valReg, $objReg, $it") }
    }
    addInstructionsWithLabels(
        returnIndex,
        snippet,
        ExternalLabel("amoled_dark_surface_done", getInstruction(returnIndex)),
    )
}

internal data class ClipboardTouchCallbackTargets(
    val callbackClass: MutableClass,
    val superClass: String,
    val adapterFieldRef: String,
    val recyclerViewType: String,
    val viewHolderType: String,
    val getMovementFlagsMethod: MutableMethod,
    val onChildDrawMethod: MutableMethod,
    val isLongPressDragMethod: MutableMethod,
    val onMoveMethod: MutableMethod,
    val clearViewMethodName: String,
    val onSelectedChangedMethodName: String,
)

private fun Method.isClipboardOnChildDraw(): Boolean =
    name != CLIPBOARD_STOCK_DRAW_HELPER &&
        returnType == "V" &&
        parameterTypes.size == 7 &&
        parameterTypes[0].toString() == TYPE_CANVAS &&
        parameterTypes[3].toString() == "F" &&
        parameterTypes[4].toString() == "F" &&
        parameterTypes[5].toString() == "I" &&
        parameterTypes[6].toString() == "Z"

internal fun resolveClipboardTouchCallbackTargets(
    context: BytecodePatchContext,
): ClipboardTouchCallbackTargets {
    val classesByType = hashMapOf<String, ClassDef>()
    var adapterClassType: String? = null
    context.classDefForEach { cls ->
        classesByType[cls.type] = cls
        if (cls.methods.any { it.containsString("com/google/android/apps/inputmethod/libs/clipboard/ClipboardAdapter") }) {
            if (adapterClassType != null && adapterClassType != cls.type) {
                throw PatchException("FAIL-CLOSED: Multiple ClipboardAdapter classes found: $adapterClassType and ${cls.type}")
            }
            adapterClassType = cls.type
        }
    }
    val resolvedAdapterType = adapterClassType
        ?: throw PatchException("FAIL-CLOSED: Could not find Gboard ClipboardAdapter class")

    val callbackCandidates = classesByType.values.filter { cls ->
        cls.instanceFields.any { it.type == resolvedAdapterType } &&
            cls.methods.any(Method::isClipboardOnChildDraw)
    }
    val callbackDef = callbackCandidates.singleOrNull() ?: throw PatchException(
        "FAIL-CLOSED: Expected 1 Clipboard ItemTouchHelper.Callback class referencing " +
            "$resolvedAdapterType, found ${callbackCandidates.size}",
    )
    val superType = callbackDef.superclass
        ?: throw PatchException("FAIL-CLOSED: Clipboard callback ${callbackDef.type} has no superclass")
    val adapterField = callbackDef.instanceFields.singleOrNull { it.type == resolvedAdapterType }
        ?: throw PatchException("FAIL-CLOSED: Expected 1 $resolvedAdapterType field on ${callbackDef.type}")
    val onChildDrawDef = callbackDef.methods.single(Method::isClipboardOnChildDraw)
    val recyclerType = onChildDrawDef.parameterTypes[1].toString()
    val holderType = onChildDrawDef.parameterTypes[2].toString()

    val (clearViewName, onSelectedName) =
        resolveItemTouchCallbackBaseMethods(superType, recyclerType, holderType, classesByType)

    val mutableCallback = context.mutableClassDefBy(callbackDef.type)
    val getMovementFlags = mutableCallback.methods.singleOrNull {
        it.name != CLIPBOARD_STOCK_MOVE_HELPER && it.matchesSig(params = listOf(recyclerType, holderType), returnType = "I")
    } ?: throw PatchException("FAIL-CLOSED: Missing getMovementFlags on ${callbackDef.type}")
    val onChildDraw = mutableCallback.methods.single {
        it.name == onChildDrawDef.name && it.parameterTypes.size == 7 && it.returnType == "V"
    }
    val isLongPressDrag = mutableCallback.methods.singleOrNull {
        it.matchesSig(params = emptyList(), returnType = "Z")
    } ?: throw PatchException("FAIL-CLOSED: Missing isLongPressDragEnabled on ${callbackDef.type}")
    val onMove = mutableCallback.methods.singleOrNull {
        it.matchesSig(params = listOf(recyclerType, holderType, holderType), returnType = "Z")
    } ?: throw PatchException("FAIL-CLOSED: Missing onMove on ${callbackDef.type}")

    return ClipboardTouchCallbackTargets(
        callbackClass = mutableCallback,
        superClass = superType,
        adapterFieldRef = "${callbackDef.type}->${adapterField.name}:$resolvedAdapterType",
        recyclerViewType = recyclerType,
        viewHolderType = holderType,
        getMovementFlagsMethod = getMovementFlags,
        onChildDrawMethod = onChildDraw,
        isLongPressDragMethod = isLongPressDrag,
        onMoveMethod = onMove,
        clearViewMethodName = clearViewName,
        onSelectedChangedMethodName = onSelectedName,
    )
}

internal fun resolveItemTouchCallbackBaseMethods(
    superType: String,
    recyclerType: String,
    holderType: String,
    classesByType: Map<String, ClassDef>,
): Pair<String, String> {
    val superChain = buildList {
        var cursor: ClassDef? = classesByType[superType]
        while (cursor != null && cursor.type != TYPE_OBJECT) {
            add(cursor)
            cursor = cursor.superclass?.let(classesByType::get)
        }
    }
    val abstractVhIntNames = superChain.flatMap { it.methods }
        .filter { it.matchesSig(params = listOf(holderType, "I"), returnType = "V", static = false, abstract = true) }
        .map { it.name }
        .toSet()

    var clearViewName: String? = null
    var onSelectedName: String? = null
    for (baseDef in superChain) {
        if (clearViewName == null) {
            clearViewName = baseDef.methods.singleOrNull {
                it.matchesSig(params = listOf(recyclerType, holderType), returnType = "V", static = false, abstract = false)
            }?.name
        }
        if (onSelectedName == null) {
            val concreteVhInt = baseDef.methods.filter {
                it.matchesSig(params = listOf(holderType, "I"), returnType = "V", static = false, abstract = false) &&
                    it.name !in abstractVhIntNames
            }
            if (concreteVhInt.size > 1) {
                throw PatchException(
                    "FAIL-CLOSED: Ambiguous concrete ($holderType, I)V methods on ${baseDef.type}: ${concreteVhInt.map { it.name }}",
                )
            }
            onSelectedName = concreteVhInt.singleOrNull()?.name
        }
        if (clearViewName != null && onSelectedName != null) break
    }
    if (clearViewName == null || onSelectedName == null) {
        throw PatchException(
            "FAIL-CLOSED: Could not resolve ItemTouchHelper.Callback clearView ($clearViewName) / " +
                "onSelectedChanged ($onSelectedName) above $superType",
        )
    }
    return clearViewName to onSelectedName
}

internal fun applyClipboardDragReorder(targets: ClipboardTouchCallbackTargets) {
    val owner = targets.callbackClass
    if (owner.methods.any { it.name == CLIPBOARD_STOCK_MOVE_HELPER }) return
    val rv = targets.recyclerViewType
    val vh = targets.viewHolderType
    val adapterField = targets.adapterFieldRef
    val superCls = targets.superClass
    val publicFinal = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value

    owner.wrapMethodWithHelper(
        original = targets.getMovementFlagsMethod,
        helperName = CLIPBOARD_STOCK_MOVE_HELPER,
        wrapperRegisters = 5,
        wrapperAccessFlags = publicFinal,
        copyWrapperMetadata = false,
        copyHelperMetadata = true,
        withLabels = true,
        body = """
            invoke-direct {p0, p1, p2}, ${owner.type}->$CLIPBOARD_STOCK_MOVE_HELPER($rv$vh)I
            move-result v0
            iget-object v1, p0, $adapterField
            invoke-static {v1, p2, v0}, $CLIPBOARD_REORDER_RUNTIME_TYPE->computeMovementFlags(Ljava/lang/Object;Ljava/lang/Object;I)I
            move-result v0
            return v0
        """,
    )

    owner.replaceMethodBody(
        original = targets.isLongPressDragMethod,
        registers = 2,
        accessFlags = publicFinal,
        body = """
            iget-object v0, p0, $adapterField
            invoke-static {v0}, $CLIPBOARD_REORDER_RUNTIME_TYPE->isLongPressDragEnabled(Ljava/lang/Object;)Z
            move-result v0
            return v0
        """,
    )

    owner.replaceMethodBody(
        original = targets.onMoveMethod,
        registers = 5,
        accessFlags = publicFinal,
        body = """
            iget-object v0, p0, $adapterField
            invoke-static {v0, p1, p2, p3}, $CLIPBOARD_REORDER_RUNTIME_TYPE->onMove(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            return v0
        """,
    )

    owner.wrapMethodWithHelper(
        original = targets.onChildDrawMethod,
        helperName = CLIPBOARD_STOCK_DRAW_HELPER,
        wrapperRegisters = 10,
        wrapperAccessFlags = publicFinal,
        copyWrapperMetadata = false,
        copyHelperMetadata = true,
        withLabels = true,
        body = """
            const/4 v0, 0x2
            if-ne p6, v0, :rambler_stock_draw
            invoke-super/range {p0 .. p7}, $superCls->${targets.onChildDrawMethod.name}(Landroid/graphics/Canvas;$rv${vh}FFIZ)V
            iget-object v0, p0, $adapterField
            invoke-static {v0, p3, p4, p5}, $CLIPBOARD_REORDER_RUNTIME_TYPE->onDragDraw(Ljava/lang/Object;Ljava/lang/Object;FF)V
            return-void
            :rambler_stock_draw
            invoke-direct/range {p0 .. p7}, ${owner.type}->$CLIPBOARD_STOCK_DRAW_HELPER(Landroid/graphics/Canvas;$rv${vh}FFIZ)V
            return-void
        """,
    )

    fun wrapOrOverrideVoidCallback(
        methodName: String,
        params: List<String>,
        stockHelperName: String,
        runtimeCall: String,
    ) {
        val desc = params.joinToString("")
        val existing = owner.methods.singleOrNull { it.matchesSig(methodName, params, "V") }
        val delegateInsn = if (existing?.implementation != null) {
            owner.renameToPrivateHelper(existing, stockHelperName, copyMetadata = true)
            "invoke-direct {p0, p1, p2}, ${owner.type}->$stockHelperName($desc)V"
        } else {
            owner.methods.removeAll { it.matchesSig(methodName, params, "V") }
            "invoke-super {p0, p1, p2}, $superCls->$methodName($desc)V"
        }
        val method = ImmutableMethod(
            owner.type,
            methodName,
            params.map { ImmutableMethodParameter(it, emptySet(), null) },
            "V",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(4),
        ).toMutable()
        method.addInstructionsWithLabels(
            0,
            """
            $delegateInsn
            iget-object v0, p0, $adapterField
            $runtimeCall
            return-void
            """.trimIndent(),
        )
        owner.methods.add(method)
    }

    wrapOrOverrideVoidCallback(
        methodName = targets.onSelectedChangedMethodName,
        params = listOf(vh, "I"),
        stockHelperName = "ramblerStockOnSelectedChanged",
        runtimeCall = "invoke-static {v0, p1, p2}, $CLIPBOARD_REORDER_RUNTIME_TYPE->onSelectedChanged(Ljava/lang/Object;Ljava/lang/Object;I)V",
    )
    wrapOrOverrideVoidCallback(
        methodName = targets.clearViewMethodName,
        params = listOf(rv, vh),
        stockHelperName = "ramblerStockClearView",
        runtimeCall = "invoke-static {v0, p1, p2}, $CLIPBOARD_REORDER_RUNTIME_TYPE->onClearView(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
    )
}
