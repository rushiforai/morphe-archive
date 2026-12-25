package dev.jason.gboardpatches.patches.gboard.features.toolbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.shared.assertTailReturnUntargeted

internal const val HOTKEY_SLOTS = 8

internal const val HOTKEY_ID_PREFIX = "flexboard_hotkey_"

internal fun BytecodePatchContext.emitNativeHotkeys(builder: AccessPointBuilder) {
    val (canvas, init, tailIndex) = resolveControllerInit(scratch = listOf(0, 1, 2, 4))

    val emission = ((1..HOTKEY_SLOTS).joinToString("\n\n") { slot ->
        hotkeyBlock(slot, builder, HOTKEY_CTOR_SITE, canvas.registerCall)
    } + "\n\nnop\n").trimIndent()
    init.addInstructionsWithLabels(tailIndex, emission)
}

private class HotkeySite(
    val labelPrefix: String,
    val prelude: String,
    val ctx: String,
    val guard: String,
    val arg: String,
    val ordinal: String,
    val tailLoad: String,
    val receiver: String,
)

private val HOTKEY_CTOR_SITE = HotkeySite(
    labelPrefix = HOTKEY_SKIP_LABEL,
    prelude = "",
    ctx = "p1",
    guard = "v4",
    arg = "v1",
    ordinal = "v2",
    tailLoad = "",
    receiver = "p0",
)

private fun hotkeyRefreshSite(
    controllerField: String,
    moduleContextGetter: String = MODULE_CONTEXT,
    argRegister: String = "v2",
) = HotkeySite(
    labelPrefix = HOTKEY_REFRESH_LABEL,
    prelude = """
        invoke-virtual { p0 }, $moduleContextGetter
        move-result-object v1
    """.trimIndent(),
    ctx = "v1",
    guard = "v0",
    arg = argRegister,
    ordinal = "v1",
    tailLoad = "iget-object v1, p0, $controllerField",
    receiver = "v1",
)

private fun hotkeyBlock(
    slot: Int,
    builder: AccessPointBuilder,
    site: HotkeySite,
    registerCall: String,
): String {
    val constOp = if (slot in 1..7) "const/4" else "const/16"
    val pre = site.prelude
    val lab = site.labelPrefix
    val ctx = site.ctx
    val g = site.guard
    val a = site.arg
    val ord = site.ordinal
    val tail = site.tailLoad
    val recv = site.receiver

    return """
        $pre
        $constOp $g, $slot
        invoke-static { $ctx, $g }, $HOTKEYS_SHOWN
        move-result $g
        if-eqz $g, :$lab$slot

        invoke-static { }, ${builder.newBuilder}
        move-result-object v0

        const-string $a, "$HOTKEY_ID_PREFIX$slot"
        invoke-virtual { v0, $a }, ${builder.setId}

        $constOp $a, $slot
        invoke-static { $ctx, $a }, $HOTKEYS_ICON
        move-result $a
        invoke-virtual { v0, $a }, ${builder.setIcon}

        const/4 $a, 0x0
        invoke-virtual { v0, $a }, ${builder.setLabel}
        $constOp $a, $slot
        invoke-static { $ctx, $a }, $HOTKEYS_LABEL
        move-result-object $a
        iput-object $a, v0, ${builder.labelField}

        const/4 $a, 0x0
        invoke-virtual { v0, $a }, ${builder.setContentDescription}
        $constOp $a, $slot
        invoke-static { $ctx, $a }, $HOTKEYS_LABEL
        move-result-object $a
        iput-object $a, v0, ${builder.contentDescriptionField}

        new-instance $a, $HOTKEY_CLASS
        $constOp $ord, $slot
        invoke-direct { $a, $ord }, $HOTKEY_CTOR
        invoke-virtual { v0, $a }, ${builder.setAction}

        invoke-virtual { v0 }, ${builder.build}
        move-result-object v0

        $tail
        const/4 $a, 0x1
        invoke-virtual { $recv, v0, $a }, $registerCall

        :$lab$slot
    """.trimIndent()
}

private const val HOTKEYS_CLASS = "Ldev/jason/gboardpatches/extension/toolbar/Hotkeys;"

private const val HOTKEYS_SHOWN = "$HOTKEYS_CLASS->shown(Landroid/content/Context;I)Z"

private const val HOTKEYS_ICON = "$HOTKEYS_CLASS->iconOf(Landroid/content/Context;I)I"

private const val HOTKEYS_LABEL = "$HOTKEYS_CLASS->labelOf(Landroid/content/Context;I)Ljava/lang/String;"

private const val HOTKEY_CLASS = "Ldev/jason/gboardpatches/extension/toolbar/Hotkey;"

private const val HOTKEY_CTOR = "$HOTKEY_CLASS-><init>(I)V"

private const val HOTKEY_SKIP_LABEL = "flexboard_hotkey_skip_"

internal fun BytecodePatchContext.emitHotkeyRefresh(builder: AccessPointBuilder) {
    val canvas = resolveControllerCanvas()

    val owning = methodsMatching { it.signatureMatchesToolbarStartInput() }
        .filter { moduleMethod ->
            val cls = classDefByOrNull(moduleMethod.definingClass) ?: return@filter false
            cls.getStaticFields().plus(cls.getInstanceFields()).any { it.getType() == canvas.controllerType }
        }
    check(owning.size == 1) {
        "The toolbar module start-input anchor moved: expected exactly one start-input method " +
            "on a class that also fields the bar controller, found ${owning.size}: " +
            owning.map { it.toDescriptor() }
    }
    val modules = owning
    val startDef = modules.single()
    val moduleType = startDef.definingClass
    val moduleClass = classDefByOrNull(moduleType)
        ?: error("$moduleType is not in the APK; the toolbar module cannot be hooked")
    val controllerFields = moduleClass.getStaticFields().plus(moduleClass.getInstanceFields()).filter { it.getType() == canvas.controllerType }.toList()
    check(controllerFields.size == 1) {
        "$moduleType should carry exactly one ${canvas.controllerType} field, found ${controllerFields.size}: " +
            controllerFields.joinToString(", ") { "${it.getDefiningClass()}->${it.getName()}:${it.getType()}" }
    }
    val controllerField = controllerFields.single()
    val controllerFieldDesc = "${controllerField.getDefiningClass()}->${controllerField.getName()}:${controllerField.getType()}"

    val startDescriptor = startDef.toDescriptor()
    val start = mutableClassDefBy(moduleType).methods.single {
        it.toDescriptor() == startDescriptor
    }
    val registerCount = start.getToolbarStartInputRegisterCount()
    start.assertRegisterCount(registerCount, startDescriptor)

    // Safe scratch registers.
    // 18.8.3 has 8 registers and 5 params + this (p0=v2..p5=v7), so only v0/v1 are locals.
    // The refresh code runs at the sole return, after all params are dead, so p1 (v3) is a
    // safe third scratch; p0 (v2) must never be touched because the tail reads myl.r from it.
    // 18.8.1 (registerCount=14, 6 params + this): avoid=[8..13], safe=[0,1,2,4] (legacy).
    val safeScratch = if (registerCount == 8) listOf(0, 1, 3) else listOf(0, 1, 2, 4)
    val avoid = if (registerCount == 8) {
        listOf(2, 4, 5, 6, 7)
    } else {
        (registerCount - 6 until registerCount).toList()
    }

    validateScratchRegisters(
        scratch = safeScratch,
        avoid = avoid,
        what = startDescriptor,
        registerCount = registerCount,
    )

    // Determine the correct Context getter for the module class
    // 18.8.1: controller class (Lnvd;) uses ac() -> Context
    // 18.8.3: module class (Lmyl;) extends Lojv; which has ag()/af() -> Context
    val implementsOjv = moduleClass.getInterfaces().any { it == "Lojv;" } || moduleClass.superclass == "Lojv;"
    val moduleContextGetter = if (implementsOjv) {
        "Lojv;->ag()Landroid/content/Context;"
    } else {
        MODULE_CONTEXT
    }
    checkInvokeKind(moduleContextGetter, InvokeKind.VIRTUAL, "the module's Context getter the refresh reads")

    val returns = start.implementation!!.instructions
        .count { it.opcodeName().startsWith("RETURN") }
    check(returns == 1) {
        "$startDescriptor has $returns return sites, expected 1 — splicing the hotkey refresh " +
            "before the last one would leave the other paths without it"
    }

    val returnIndex = start.implementation!!.instructions
        .indexOfLast { it.opcodeName().startsWith("RETURN") }
    check(returnIndex >= 0) { "$startDescriptor has no return — shape moved" }
    assertTailReturnUntargeted(start.implementation!!.instructions.toList(), returnIndex, startDescriptor)

    val refreshSite = hotkeyRefreshSite(
        controllerFieldDesc,
        moduleContextGetter,
        argRegister = if (registerCount == 8) "v3" else "v2",
    )
    val emission = ((1..HOTKEY_SLOTS).joinToString("\n\n") { slot ->
        hotkeyBlock(slot, builder, refreshSite, canvas.registerCall)
    } + "\n\nnop\n").trimIndent()
    start.addInstructionsWithLabels(returnIndex, emission)
}

private fun Method.signatureMatchesToolbarStartInput(): Boolean {
    if (returnType != "Z") return false
    val params = parameterTypes.map(Any::toString)
    // 18.8.1 signature: (Loru;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lnve;)Z
    // 18.8.3 release signature: (Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    return params == listOf("Loru;", "Landroid/view/inputmethod/EditorInfo;", "Z", "Ljava/util/Map;", "Lnve;")
        || params == listOf("Lpho;", "Landroid/view/inputmethod/EditorInfo;", "Z", "Ljava/util/Map;", "Lojw;")
}

internal fun Method.getToolbarStartInputRegisterCount(): Int {
    val params = parameterTypes.map(Any::toString)
    // 18.8.1: (Loru;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lnve;)Z - expects 14 registers
    // 18.8.3: (Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z - actually uses 8 registers
    return if (params == listOf("Lpho;", "Landroid/view/inputmethod/EditorInfo;", "Z", "Ljava/util/Map;", "Lojw;")) {
        8
    } else {
        14 // 18.8.1 default
    }
}

private const val MODULE_CONTEXT = "Lnvd;->ac()Landroid/content/Context;"

private const val HOTKEY_REFRESH_LABEL = "flexboard_hotkey_refresh_"

private const val START_INPUT_REGISTER_COUNT = 14

private const val START_INPUT_ARGUMENT_COUNT = 6