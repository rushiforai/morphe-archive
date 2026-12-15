package app.ra1nify.f4t.keyboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.ra1nify.f4t.shared.findApplicationOnCreate
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val KEYBOARD_ENTRY_CLASS = "Lapp/ra1nify/f4t/extension/keyboard/KeyboardEntry;"
private const val VIEW_ROOT_MANAGER = "Lcom/oplus/view/ViewRootManager;"
private const val EDGE_DRAWABLE = "Lcom/coui/appcompat/shadowedge/COUIShadowEdgeDrawable;"
private const val FLOAT_OBJECT = "Ljava/lang/Float;"

/** Liquid glass material, blur/corner and key-alpha rewrites. */
internal fun injectLiquidGlass() {
    injectMaterialParams()
    rewriteBlurCallSites()
    injectKeyAlpha()
    injectKeyBufferRefresh()
}

/** After the stock blur parameter object is created, rewrite its material tint when enabled. */
private fun injectMaterialParams() {
    var createMethod: Method? = null
    var createCount = 0
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes.isEmpty() &&
                method.returnType.endsWith("OplusBlurParam;") &&
                method.usesString("bgKeyboardBlur")
            ) {
                createCount += 1
                createMethod = method
            }
        }
    }
    if (createCount != 1) {
        throw PatchException(
            "found $createCount blur parameter create method(s) (static ()->OplusBlurParam using " +
                "\"bgKeyboardBlur\"), expected exactly 1"
        )
    }
    val create = createMethod
        ?: throw PatchException("blur parameter create method vanished during scan (count=$createCount)")
    val mutable = mutableClassDefBy(create.definingClass).methods
        .filterIsInstance<MutableMethod>()
        .single { it.matches(create) }

    val returnIndices = mutable.instructions.indices.filter { index ->
        mutable.instructions[index].opcode == Opcode.RETURN_OBJECT
    }
    if (returnIndices.isEmpty()) {
        throw PatchException("${create.definingClass}->${create.name} has no return-object to hook its result")
    }
    for (index in returnIndices.sortedDescending()) {
        val register = (mutable.instructions[index] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException(
                "return-object at index $index in ${create.definingClass}->${create.name} " +
                    "has no readable register"
            )
        mutable.addInstructions(
            index,
            "invoke-static {v$register}, $KEYBOARD_ENTRY_CLASS->applyMaterialParams(Ljava/lang/Object;)V",
        )
    }
    println("[keyboard] material params hook in ${create.definingClass}->${create.name} (${returnIndices.size} return(s))")

    // Bake the create method into the extension so live mask updates can build a fresh
    // parameter object and push it through setBlurParams (mutating a pushed object is invisible).
    val factoryClass = create.definingClass.removePrefix("L").removeSuffix(";").replace('/', '.')
    val (@Suppress("UNUSED_VARIABLE") _, onCreate, _) = findApplicationOnCreate()
    onCreate.addInstructions(
        0,
        """
        const-string v0, "$factoryClass|${create.name}"
        invoke-static {v0}, $KEYBOARD_ENTRY_CLASS->configureBlurFactory(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/** Rewrites blur radius and corner arguments at every host call site of the framework setters. */
private fun rewriteBlurCallSites() {
    var radiusSites = 0
    var cornerSites = 0
    var edgeSites = 0

    classDefForEach { classDef ->
        // Only classes that actually call a blur setter become mutable; touching every class
        // would make the patcher rewrite the whole host.
        val hasBlurCall = classDef.methods.any { method ->
            method.implementation?.instructions?.any { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference != null && (
                    (reference.definingClass == VIEW_ROOT_MANAGER &&
                        (reference.name == "setBlurRadius" || reference.name == "setCornerRadius")) ||
                        (reference.definingClass == EDGE_DRAWABLE && reference.name == "setCornerRadius")
                    )
            } == true
        }
        if (!hasBlurCall) return@classDefForEach

        val mutableClass = mutableClassDefBy(classDef)
        mutableClass.methods.filterIsInstance<MutableMethod>().forEach { method ->
            data class Site(val index: Int, val registers: IntArray, val kind: String)

            val sites = mutableListOf<Site>()
            method.instructions.forEachIndexed { index, instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@forEachIndexed
                val kind = when {
                    reference.definingClass == VIEW_ROOT_MANAGER &&
                        reference.name == "setBlurRadius" &&
                        reference.parameterTypes == listOf("I") &&
                        reference.returnType == "V" -> "radius"
                    reference.definingClass == VIEW_ROOT_MANAGER &&
                        reference.name == "setCornerRadius" &&
                        reference.parameterTypes == listOf("F", "F", "F", "F") &&
                        reference.returnType == "V" -> "corner"
                    reference.definingClass == EDGE_DRAWABLE &&
                        reference.name == "setCornerRadius" &&
                        reference.parameterTypes == listOf("F", "F", "F", "F") &&
                        reference.returnType == EDGE_DRAWABLE -> "edge"
                    else -> return@forEachIndexed
                }
                val five = instruction as? FiveRegisterInstruction
                    ?: throw PatchException(
                        "unsupported call form at ${method.definingClass}->${method.name} index $index " +
                            "for ${reference.definingClass}->${reference.name}; expected a 35c invoke"
                    )
                sites += Site(
                    index,
                    intArrayOf(
                        five.registerC, five.registerD, five.registerE, five.registerF, five.registerG
                    ),
                    kind,
                )
            }
            // One original call becomes getter calls plus a rewritten call. The whole sequence
            // is inserted with temporary registers (the patcher may add registers when none are
            // free), then the original call right behind it is removed. Sites are processed
            // back to front so earlier indices stay valid.
            for (site in sites.sortedByDescending { it.index }) {
                val (thisReg, arg1, arg2, arg3, arg4) = site.registers
                val rewrite = when (site.kind) {
                    // The effective value is written back into the original argument register
                    // (dead right after the call at every examined site) instead of a temporary
                    // register, so no injection ever needs a register beyond the original count.
                    "radius" -> {
                        radiusSites += 1
                        CallRewrite(
                            """
                            invoke-static {v$thisReg}, $KEYBOARD_ENTRY_CLASS->captureBlurTarget(Ljava/lang/Object;)V
                            invoke-static {v$arg1}, $KEYBOARD_ENTRY_CLASS->effectiveBlurRadius(I)I
                            move-result v$arg1
                            invoke-virtual {v$thisReg, v$arg1}, $VIEW_ROOT_MANAGER->setBlurRadius(I)V
                            """.trimIndent(),
                            VIEW_ROOT_MANAGER,
                            "setBlurRadius",
                        )
                    }
                    "corner" -> {
                        cornerSites += 1
                        CallRewrite(
                            """
                            invoke-static {v$thisReg, v$arg1, v$arg2, v$arg3, v$arg4}, $KEYBOARD_ENTRY_CLASS->captureCornerTarget(Ljava/lang/Object;FFFF)V
                            invoke-static {v$arg1, v$arg2, v$arg3, v$arg4}, $KEYBOARD_ENTRY_CLASS->effectiveCornerTopLeft(FFFF)F
                            move-result v$arg1
                            invoke-static {v$arg1, v$arg2, v$arg3, v$arg4}, $KEYBOARD_ENTRY_CLASS->effectiveCornerTopRight(FFFF)F
                            move-result v$arg2
                            invoke-virtual {v$thisReg, v$arg1, v$arg2, v$arg3, v$arg4}, $VIEW_ROOT_MANAGER->setCornerRadius(FFFF)V
                            """.trimIndent(),
                            VIEW_ROOT_MANAGER,
                            "setCornerRadius",
                        )
                    }
                    else -> {
                        edgeSites += 1
                        CallRewrite(
                            """
                            invoke-static {v$thisReg, v$arg1, v$arg2, v$arg3, v$arg4}, $KEYBOARD_ENTRY_CLASS->captureEdgeTarget(Ljava/lang/Object;FFFF)V
                            invoke-static {v$thisReg, v$arg1, v$arg2, v$arg3, v$arg4}, $KEYBOARD_ENTRY_CLASS->effectiveEdgeCornerTopLeft(Ljava/lang/Object;FFFF)F
                            move-result v$arg1
                            invoke-static {v$thisReg, v$arg1, v$arg2, v$arg3, v$arg4}, $KEYBOARD_ENTRY_CLASS->effectiveEdgeCornerTopRight(Ljava/lang/Object;FFFF)F
                            move-result v$arg2
                            invoke-virtual {v$thisReg, v$arg1, v$arg2, v$arg3, v$arg4}, $EDGE_DRAWABLE->setCornerRadius(FFFF)$EDGE_DRAWABLE
                            """.trimIndent(),
                            EDGE_DRAWABLE,
                            "setCornerRadius",
                        )
                    }
                }

                method.addInstructions(site.index, rewrite.sequence)

                // The inserted copy of the setter call sits at the site index; the original is
                // the next matching call behind it. Remove only that second one.
                val body = method.implementation
                    ?: throw PatchException("${method.definingClass}->${method.name} has no mutable implementation")
                var seenInserted = false
                var originalIndex = -1
                for (candidate in site.index until body.instructions.size) {
                    val reference = (body.instructions[candidate] as? ReferenceInstruction)?.reference
                        as? MethodReference
                    if (reference != null &&
                        reference.definingClass == rewrite.targetClass &&
                        reference.name == rewrite.targetName
                    ) {
                        if (seenInserted) {
                            originalIndex = candidate
                            break
                        }
                        seenInserted = true
                    }
                }
                if (originalIndex < 0) {
                    throw PatchException(
                        "original ${rewrite.targetName} call not found behind its rewrite at " +
                            "${method.definingClass}->${method.name} index ${site.index}"
                    )
                }
                body.removeInstruction(originalIndex)
            }
        }
    }

    if (radiusSites == 0 || cornerSites == 0 || edgeSites == 0) {
        throw PatchException(
            "blur call sites: setBlurRadius=$radiusSites, setCornerRadius=$cornerSites, " +
                "edge setCornerRadius=$edgeSites; expected at least 1 of each"
        )
    }
    println("[keyboard] blur radius call sites rewritten: $radiusSites, corner: $cornerSites, edge: $edgeSites")
}

/**
 * Hooks both key-alpha paths: the precomputed 0..255 skin-group value (scaled on its way out)
 * and the legacy no-arg Float getters on theme work objects plus the theme facade.
 */
private fun injectKeyAlpha() {
    var alpha255Method: Method? = null
    var alpha255Count = 0
    val legacyGetters = mutableListOf<Method>()
    var skippedWorkClasses = 0
    val facadeCandidates = mutableListOf<Method>()

    classDefForEach { classDef ->
        val type = classDef.type
        val isThemeData = type.startsWith("Lcom/oplus/keyboard/base/theme/data/")
        val isThemeWork = type.startsWith("Lcom/oplus/keyboard/base/theme/work/")
        val isThemeExact = Regex("^Lcom/oplus/keyboard/base/theme/[^/]+;$").matches(type)

        classDef.methods.forEach { method ->
            if (isThemeData &&
                method.name == "getKeyBGAlpha255" &&
                method.parameterTypes.isEmpty() &&
                method.returnType == "I"
            ) {
                alpha255Count += 1
                alpha255Method = method
            }
        }

        if (isThemeWork) {
            val eligible = classDef.methods.filter { it.isFloatGetter() }
            when (eligible.size) {
                1 -> legacyGetters += eligible.single()
                0 -> Unit
                else -> skippedWorkClasses += 1
            }
        }
        if (isThemeExact) {
            val eligible = classDef.methods.filter { it.isFloatGetter() }
            if (eligible.size == 1) facadeCandidates += eligible.single()
        }
    }

    if (alpha255Count > 1) {
        throw PatchException(
            "found $alpha255Count getKeyBGAlpha255 methods in base.theme.data, expected at most 1"
        )
    }
    val facade = facadeCandidates.singleOrNull()
    if (facade != null && legacyGetters.none {
            it.name == facade.name && it.definingClass == facade.definingClass
        }) {
        legacyGetters += facade
    }

    var hooked = 0
    alpha255Method?.let { method ->
        val mutable = mutableClassDefBy(method.definingClass).methods
            .filterIsInstance<MutableMethod>()
            .single { it.matches(method) }
        val returnIndices = mutable.instructions.indices.filter { index ->
            mutable.instructions[index].opcode == Opcode.RETURN
        }
        if (returnIndices.isEmpty()) {
            throw PatchException("${method.definingClass}->${method.name} has no int return to scale")
        }
        for (index in returnIndices.sortedDescending()) {
            val register = (mutable.instructions[index] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException(
                    "return at index $index in ${method.definingClass}->${method.name} " +
                        "has no readable register"
                )
            mutable.addInstructions(
                index,
                """
                invoke-static {v$register}, $KEYBOARD_ENTRY_CLASS->scaleKeyAlpha255(I)I
                move-result v$register
                """.trimIndent(),
            )
        }
        hooked += 1
        println("[keyboard] key alpha 255 scale hook in ${method.definingClass}->${method.name}")
    }

    for (getter in legacyGetters) {
        val mutable = mutableClassDefBy(getter.definingClass).methods
            .filterIsInstance<MutableMethod>()
            .single { it.matches(getter) }
        val body = mutable.implementation
            ?: throw PatchException("${getter.definingClass}->${getter.name} has no mutable implementation")
        var insWords = if (AccessFlags.STATIC.isSet(mutable.accessFlags)) 0 else 1
        for (param in mutable.parameterTypes) insWords += if (param == "J" || param == "D") 2 else 1
        val paramStart = body.registerCount - insWords
        val excluded = (paramStart until body.registerCount).toList()
        // Prefer an existing free register; tiny getters have none (only `this`), so they
        // fall back to a temporary register (one-register expansion, no wide invoke args).
        val free = try {
            mutable.findFreeRegister(0, *excluded.toIntArray())
        } catch (e: Exception) {
            -1
        }
        if (free >= 0) {
            mutable.addInstructions(
                0,
                """
                invoke-static {}, $KEYBOARD_ENTRY_CLASS->liquidKeyAlpha()$FLOAT_OBJECT
                move-result-object v$free
                if-eqz v$free, :f4t_skip
                return-object v$free
                :f4t_skip
                nop
                """.trimIndent(),
            )
        } else {
            mutable.addInstructions(
                0,
                """
                invoke-static {}, $KEYBOARD_ENTRY_CLASS->liquidKeyAlpha()$FLOAT_OBJECT
                move-result-object t0
                if-eqz t0, :f4t_skip
                return-object t0
                :f4t_skip
                nop
                """.trimIndent(),
            )
        }
        hooked += 1
        println("[keyboard] key alpha getter gated in ${getter.definingClass}->${getter.name}")
    }

    if (hooked == 0) {
        throw PatchException(
            "no key alpha path found: getKeyBGAlpha255 count=$alpha255Count, " +
                "legacy Float getters=${legacyGetters.size} (skipped $skippedWorkClasses ambiguous work class(es))"
        )
    }
    println(
        "[keyboard] key alpha hooks: $hooked path(s), facade=${facade != null}, " +
            "skipped ambiguous work classes=$skippedWorkClasses"
    )
}

private data class CallRewrite(
    val sequence: String,
    val targetClass: String,
    val targetName: String,
)

private fun Method.isFloatGetter(): Boolean =
    !AccessFlags.STATIC.isSet(accessFlags) &&
        !AccessFlags.ABSTRACT.isSet(accessFlags) &&
        parameterTypes.isEmpty() &&
        returnType == FLOAT_OBJECT

private fun MutableMethod.matches(method: Method): Boolean =
    name == method.name &&
        parameterTypes == method.parameterTypes &&
        returnType == method.returnType &&
        definingClass == method.definingClass

private fun Method.usesString(value: String): Boolean =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference
        reference is StringReference && reference.string == value
    } == true

/** Wires buffered key renderer refresh hooks. */
private fun injectKeyBufferRefresh() {
    var wired = 0
    classDefForEach { classDef ->
        val booleanSetters = classDef.methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                !AccessFlags.ABSTRACT.isSet(method.accessFlags) &&
                method.parameterTypes == listOf("Z") &&
                method.returnType == "V"
        }
        val setter = booleanSetters.firstOrNull { it.name == "setDrawRefresh" }
            ?: booleanSetters.singleOrNull()
        if (setter == null) return@classDefForEach
        val hasBitmap = classDef.fields.any { field ->
            !AccessFlags.STATIC.isSet(field.accessFlags) && field.type == "Landroid/graphics/Bitmap;"
        }
        val hasCanvas = classDef.fields.any { field ->
            !AccessFlags.STATIC.isSet(field.accessFlags) && field.type == "Landroid/graphics/Canvas;"
        }
        if (!hasBitmap || !hasCanvas) return@classDefForEach
        val onDraws = classDef.methods.filter { method ->
            method.name == "onDraw" &&
                method.parameterTypes == listOf("Landroid/graphics/Canvas;") &&
                method.returnType == "V"
        }
        if (onDraws.size != 1) return@classDefForEach

        val mutableDraw = mutableClassDefBy(classDef).methods
            .filterIsInstance<MutableMethod>()
            .singleOrNull { candidate ->
                candidate.name == "onDraw" &&
                    candidate.parameterTypes == listOf("Landroid/graphics/Canvas;") &&
                    candidate.returnType == "V"
            } ?: return@classDefForEach
        mutableDraw.addInstructions(
            0,
            "invoke-static {p0}, $KEYBOARD_ENTRY_CLASS->onKeyRendererDraw(Ljava/lang/Object;)V",
        )
        wired += 1
        println("[keyboard] key renderer refresh wired in ${classDef.type}//onDraw (setter ${setter.name})")
    }
    if (wired == 0) {
        throw PatchException(
            "no buffered key renderer (onDraw + Bitmap/Canvas fields + boolean refresh setter) found; " +
                "key alpha cannot be applied live"
        )
    }
    println("[keyboard] key buffer refresh hooks: $wired renderer(s)")
}
