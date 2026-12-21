package app.southstar21.patches.instagram.layout.look

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.southstar21.patches.instagram.misc.extension.sharedExtensionPatch
import app.southstar21.patches.instagram.shared.Constants.COMPATIBILITY_INSTAGRAM
import app.southstar21.patches.instagram.shared.isOwnCode
import app.southstar21.util.markExtensionIncluded
import app.southstar21.util.optionalHook
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/instagram/look/LookPatch;"
private const val POST_GLOW = "Lapp/southstar21/extension/instagram/look/PostGlow;"
private const val CODE_COLORS = "Lapp/southstar21/extension/instagram/look/LookCodeColors;"

/** The patch's name, as Look's parts report their optional hooks. */
internal const val LOOK_PATCH = "Look"

/** True when [ins] shifts the long in [reg] (and [reg] + 1) left. */
private fun shiftsLong(ins: Instruction, reg: Int): Boolean = when (ins.opcode) {
    Opcode.SHL_LONG_2ADDR -> (ins as TwoRegisterInstruction).registerA == reg
    Opcode.SHL_LONG -> (ins as ThreeRegisterInstruction).registerB == reg
    else -> false
}

/**
 * The index of the sput-wide that stores the long in [reg] within 4 instructions after [from],
 * when nothing before it writes the pair, jumps or returns.
 */
private fun storeOf(list: List<Instruction>, from: Int, reg: Int): Int? {
    for (k in from + 1..minOf(from + 4, list.size - 1)) {
        val ins = list[k]
        if (ins.opcode == Opcode.SPUT_WIDE && (ins as OneRegisterInstruction).registerA == reg) return k
        if (ins is OffsetInstruction || !ins.opcode.canContinue()) return null
        if (ins.opcode.setsRegister()) {
            val a = (ins as? OneRegisterInstruction)?.registerA ?: return null
            if (a == reg || a == reg + 1 || (ins.opcode.setsWideRegister() && a + 1 == reg)) return null
        }
    }
    return null
}

/**
 * Colors in the Compose palettes are long literals that a shift packs into a Compose color right
 * after, stored straight into the color's static field. The first one of a run has the shift
 * amount loaded between the literal and the shift, into another register. Each stored color is
 * passed through LookCodeColors.mapPacked right after its store and stored again, so the literal,
 * shift and store stay back to back for other patches that look for them. These run in a static
 * initializer, so it happens once. Returns how many colors were wrapped.
 */
private fun MutableMethod.wrapPaletteLiterals(): Int {
    val list = instructions
    var count = 0
    for (i in list.indices.reversed()) {
        val ins = list[i]
        if (ins.opcode !in WIDE_CONSTS) continue
        val reg = (ins as OneRegisterInstruction).registerA
        var next = i + 1
        if (next < list.size && list[next].opcode in NARROW_CONSTS) {
            val other = (list[next] as OneRegisterInstruction).registerA
            if (other == reg || other == reg + 1) continue
            next++
        }
        if (next >= list.size || !shiftsLong(list[next], reg)) continue
        // The shift's result register: shl-long/2addr writes back to the literal's.
        val packed = (list[next] as OneRegisterInstruction).registerA
        // The store, at most a few plain instructions on (one palette reads an object in between).
        val at = storeOf(list, next, packed) ?: continue
        val field = (list[at] as ReferenceInstruction).reference
        addInstructions(
            at + 1,
            """
                invoke-static/range { v$packed .. v${packed + 1} }, $CODE_COLORS->mapPacked(J)J
                move-result-wide v$packed
                sput-wide v$packed, $field
            """,
        )
        count++
    }
    return count
}

/** Wraps each int literal in [values] in this method, and returns how many. */
private fun MutableMethod.wrapIntLiterals(values: Set<Int>): Int {
    val list = instructions
    var count = 0
    for (i in list.indices.reversed()) {
        val ins = list[i]
        if (ins.opcode !in NARROW_CONSTS || (ins as NarrowLiteralInstruction).narrowLiteral !in values) continue
        val reg = (ins as OneRegisterInstruction).registerA
        addInstructions(
            i + 1,
            """
                invoke-static/range { v$reg .. v$reg }, $CODE_COLORS->map(I)I
                move-result v$reg
            """,
        )
        count++
    }
    return count
}

/** Wraps each literal of the stock indigo in this method that matches [wide], and returns how many. */
private fun MutableMethod.wrapIndigo(wide: Boolean): Int {
    val list = instructions
    var count = 0
    for (i in list.indices.reversed()) {
        val ins = list[i]
        val hit = if (wide) {
            ins.opcode in WIDE_CONSTS && (ins as WideLiteralInstruction).wideLiteral == INDIGO_LONG
        } else {
            ins.opcode in NARROW_CONSTS && (ins as NarrowLiteralInstruction).narrowLiteral == INDIGO_INT
        }
        if (!hit) continue
        val reg = (ins as OneRegisterInstruction).registerA
        // The range forms take any register; the plain invoke only v0 to v15.
        addInstructions(
            i + 1,
            if (wide) {
                """
                    invoke-static/range { v$reg .. v${reg + 1} }, $CODE_COLORS->mapLong(J)J
                    move-result-wide v$reg
                """
            } else {
                """
                    invoke-static/range { v$reg .. v$reg }, $CODE_COLORS->map(I)I
                    move-result v$reg
                """
            },
        )
        count++
    }
    return count
}

/**
 * Glow: PostGlow.onImage runs when a picture is final on an image view, on the image pipeline's
 * path (feed pictures) and on the older bitmap path. PostGlow.bitmapOf becomes Instagram's own
 * lookup of the shown bitmap, and PostGlow.onPagerState hears when a carousel settles. Returns
 * how many points were hooked.
 */
private fun BytecodePatchContext.hookGlow(): Int {
    val lookup = IgImageViewBitmapFingerprint.method
    Fingerprint(
        definingClass = POST_GLOW,
        name = "bitmapOf",
        returnType = "Landroid/graphics/Bitmap;",
        parameters = listOf("Landroid/widget/ImageView;"),
    ).method.addInstructions(
        0,
        """
            check-cast p0, $IG_IMAGE_VIEW
            invoke-static { p0 }, ${lookup.definingClass}->${lookup.name}($IG_IMAGE_VIEW)Landroid/graphics/Bitmap;
            move-result-object v0
            return-object v0
        """,
    )
    var count = 0
    VitoFinalImageSetFingerprint.method.apply {
        // The listener gets its view back, checks it for null and drops a picture that was meant
        // for an older URL of the view. The hook goes right after it records the load's timing,
        // which only a picture that is still current reaches.
        val list = instructions
        val cast = list.indexOfFirst {
            it.opcode == Opcode.CHECK_CAST && (it as ReferenceInstruction).reference.toString() == IG_IMAGE_VIEW
        }
        if (cast < 0 || list[cast + 1].opcode != Opcode.IF_EQZ) {
            throw IllegalStateException("no image view in the listener")
        }
        val reg = (list[cast] as OneRegisterInstruction).registerA
        val boxed = (cast + 2 until list.size).firstOrNull { i ->
            ((list[i] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.definingClass == "Ljava/lang/Long;" && it.name == "valueOf"
            } == true
        } ?: throw IllegalStateException("no timing after the URL check")
        if (list[boxed + 1].opcode != Opcode.MOVE_RESULT_OBJECT || list[boxed + 2].opcode != Opcode.INVOKE_VIRTUAL) {
            throw IllegalStateException("unexpected timing call")
        }
        val at = boxed + 3
        if ((list[at] as BuilderInstruction).location.labels.isNotEmpty()) throw IllegalStateException("branch target")
        // The view must still be in its register there.
        for (i in cast + 1 until at) {
            val ins = list[i]
            if (ins !is OneRegisterInstruction) continue
            val wide = ins.opcode.setsWideRegister()
            if (ins.opcode.setsRegister() && (ins.registerA == reg || (wide && ins.registerA + 1 == reg))) {
                throw IllegalStateException("view register reused")
            }
        }
        addInstructions(at, "invoke-static/range { v$reg .. v$reg }, $POST_GLOW->onImage(Landroid/widget/ImageView;)V")
        count++
    }
    IgImageViewSetBitmapFingerprint.method.apply {
        val returns = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        for (i in returns.reversed()) {
            addInstructions(i, "invoke-static { p0 }, $POST_GLOW->onImage(Landroid/widget/ImageView;)V")
            count++
        }
    }
    // A carousel coming to rest on a page, so the light follows the page. Optional.
    optionalHook(LOOK_PATCH, "glow carousel pages") {
        ReboundViewPagerScrollStateFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, $POST_GLOW->onPagerState(Landroid/view/View;Ljava/lang/Object;)V",
        )
        count++
    }
    return count
}

private fun Method.sameSignature(other: Method) = name == other.name && returnType == other.returnType &&
    parameterTypes.map { it.toString() } == other.parameterTypes.map { it.toString() }

private val STRING_INT = listOf("Ljava/lang/String;", "I")

private fun Instruction.methodRef(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference

/**
 * Instagram's parser for a chat theme's hex colors ("4a5df9" to an int), which caches what it
 * parsed in a static map. The theme's colors come from the server as text, so neither the table
 * nor a literal reaches them; the default theme paints the send button in the stock indigo.
 */
private fun isThemeColorParser(classDef: ClassDef, method: Method): Boolean = method.returnType == "I" &&
    method.parameterTypes.map { it.toString() } == STRING_INT &&
    classDef.staticFields.any { it.type == "Ljava/util/concurrent/ConcurrentHashMap;" } &&
    method.implementation?.instructions?.any { ins ->
        ins.methodRef()?.let { it.definingClass == "Landroid/graphics/Color;" && it.name == "parseColor" } == true
    } == true

/** Whether [method] calls some method that takes a String and an int and returns an int. */
private fun callsStringIntToInt(method: Method): Boolean = method.implementation?.instructions?.any { ins ->
    ins.methodRef()?.let { it.returnType == "I" && it.parameterTypes.map { p -> p.toString() } == STRING_INT } == true
} == true

/**
 * Every value the theme color parser returns goes through LookCodeColors.map, right after the call:
 * Instagram's own blue or indigo becomes Look's, any other color stays. A theme is parsed when a
 * chat opens or its theme changes, never while drawing. Returns how many calls were wrapped.
 */
private fun MutableMethod.wrapThemeColorCalls(parser: Method): Int {
    val list = instructions
    var count = 0
    for (i in list.indices.reversed()) {
        val ref = list[i].methodRef() ?: continue
        if (ref.definingClass != parser.definingClass || ref.name != parser.name || ref.returnType != "I" ||
            ref.parameterTypes.map { it.toString() } != STRING_INT
        ) {
            continue
        }
        val next = list.getOrNull(i + 1) ?: continue
        if (next.opcode != Opcode.MOVE_RESULT) continue
        val reg = (next as OneRegisterInstruction).registerA
        addInstructions(
            i + 2,
            """
                invoke-static/range { v$reg .. v$reg }, $CODE_COLORS->map(I)I
                move-result v$reg
            """,
        )
        count++
    }
    return count
}

@Suppress("unused")
val lookPatch = bytecodePatch(
    name = "Look",
    description = "Gives Instagram one accent color of your choice across its buttons, links and Compose " +
        "screens, and your chat bubbles if you like. Pick a whole look in one tap, or set the font, " +
        "button and picture shapes, spacing, Home header and a glow behind posts yourself. Needs " +
        "Android 11 or newer, and a restart to apply. Each part is applied once as a screen or post appears. " +
        "Off until you pick a look in the settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    // The extension reads Instagram's colors at runtime and lays a small resource table over
    // them from the shared main activity hook. The parts below rewrite resources and hook the
    // code that draws shapes, type, layout, avatars and the glow.
    dependsOn(
        sharedExtensionPatch,
        lookThemePatch,
        lookCornersPatch,
        lookPostsPatch,
        lookTypePatch,
        lookLayoutPatch,
        lookAvatarsPatch,
        lookRepostPatch,
    )

    execute {
        markExtensionIncluded(EXTENSION_CLASS)

        // The two indigo literals sit in obfuscated classes, so they are found by value in one
        // pass. Each is only wrapped when exactly one of Instagram's methods holds it.
        val styleHits = mutableListOf<Pair<ClassDef, Method>>()
        val linkHits = mutableListOf<Pair<ClassDef, Method>>()
        // The chat theme's color parser, and the methods that may call it (checked once it is known).
        val parsers = mutableListOf<Method>()
        val parserCallers = mutableListOf<Pair<ClassDef, Method>>()
        // Meta's design system themes (Bloks sheets such as Add account) and their blues.
        val dspHits = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            if (isOwnCode(classDef.type)) return@classDefForEach
            classDef.methods.forEach { method ->
                if (isIndigoStyle(method)) styleHits += classDef to method
                if (isIndigoLink(method)) linkHits += classDef to method
                if (isThemeColorParser(classDef, method)) parsers += method
                if (callsStringIntToInt(method)) parserCallers += classDef to method
                if (isDspMetaBlue(method)) dspHits += classDef to method
            }
        }

        fun wrapThemeColors(): Int {
            val parser = parsers.singleOrNull() ?: throw IllegalStateException("${parsers.size} parsers match")
            var count = 0
            for ((classDef, method) in parserCallers) {
                val calls = method.implementation!!.instructions.any { ins ->
                    ins.methodRef()?.let { it.definingClass == parser.definingClass && it.name == parser.name } == true
                }
                if (!calls) continue
                val mutable = mutableClassDefBy(classDef).methods.first { it.sameSignature(method) }
                count += mutable.wrapThemeColorCalls(parser)
            }
            if (count == 0) throw IllegalStateException("no calls to the parser")
            return count
        }

        fun wrapOnly(hits: List<Pair<ClassDef, Method>>, wide: Boolean): Int {
            if (hits.size != 1) {
                throw IllegalStateException(
                    "${hits.size} methods match" +
                        hits.take(5).joinToString(prefix = if (hits.isEmpty()) "" else ": ") { (c, m) ->
                            "${c.type}->${m.name}"
                        },
                )
            }
            val (classDef, method) = hits.single()
            return mutableClassDefBy(classDef).methods.first { it.sameSignature(method) }.wrapIndigo(wide)
        }

        // Colors that Instagram keeps as literals in code, so the resource table can't reach them.
        // Each part is optional: a build where one doesn't match keeps the rest of Look.
        val parts = listOf<Pair<String, () -> Int>>(
            "BasePrismColors" to { BasePrismColorsInitFingerprint.method.wrapPaletteLiterals() },
            "BasePrismColorsV2" to { BasePrismColorsV2InitFingerprint.method.wrapPaletteLiterals() },
            "BaseColors" to { BaseColorsInitFingerprint.method.wrapPaletteLiterals() },
            "indigo button style" to { wrapOnly(styleHits, wide = false) },
            "indigo link" to { wrapOnly(linkHits, wide = true) },
            "chat theme colors" to { wrapThemeColors() },
            "Meta blue" to {
                if (dspHits.isEmpty()) throw IllegalStateException("no design system theme holds it")
                dspHits.sumOf { (classDef, method) ->
                    mutableClassDefBy(classDef).methods.first { it.sameSignature(method) }.wrapIntLiterals(META_BLUES)
                }
            },
            "glow" to { hookGlow() },
        )
        for ((name, run) in parts) {
            optionalHook(LOOK_PATCH, name) {
                val n = run()
                println("Look: $name wrapped $n literal(s)")
            }
        }
    }
}
