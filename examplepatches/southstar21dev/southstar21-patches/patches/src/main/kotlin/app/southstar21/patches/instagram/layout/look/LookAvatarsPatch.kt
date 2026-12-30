package app.southstar21.patches.instagram.layout.look

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.southstar21.patches.instagram.misc.extension.sharedExtensionPatch
import app.southstar21.patches.instagram.shared.isOwnCode
import app.southstar21.util.optionalHook
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val AVATAR_SHAPES = "Lapp/southstar21/extension/instagram/look/AvatarShapes;"
private const val SHAPES = "Lapp/southstar21/extension/instagram/look/Shapes;"

private const val CIRCULAR_IMAGE_VIEW = "Lcom/instagram/common/ui/widget/imageview/CircularImageView;"
private const val GRADIENT_SPINNER = "Lcom/instagram/ui/widget/gradientspinner/GradientSpinner;"

/** The avatar's border, and its bitmap drawable (round profile pictures from the image pipeline). */
private val AVATAR_DRAWABLES = listOf("LX/01pT;", "LX/00Q6;")

/**
 * Pictures drawn with drawCircle: the picture drawable of Instagram's facepiles (the two pictures of
 * a collab post's header, mutual friends: picture, border and the gap around it), and the image
 * pipeline's circle rounding (the profile tab's picture).
 */
private val CIRCLE_DRAWABLES = listOf("LX/07ya;", "LX/00Q9;")

/**
 * The feed post header's picture without a story ring is a plain image under a mask drawable that
 * paints the row's background outside a rounded rectangle; the header passes half the picture's
 * side as its corner. The string is the image's tag in the same method.
 */
private val feedHeaderAvatarFingerprint = Fingerprint(strings = listOf("media_header_avatar"))
private const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"
private val MASK_INIT_PARAMETERS = listOf("Landroid/content/Context;", "F", "I", "I")

/*
 * Compose pictures (the DM inbox, the chat's profile card): Compose's circle shape, a static
 * field, used to clip a picture or draw its border, in a function that loads an image by URL.
 */
private const val COMPOSE_CIRCLE = "LX/07zB;->A00:LX/07zE;"

/** The circle's class and its base: a method that needs them can't take the shape AvatarShapes hands back. */
private val CORNER_SHAPE_TYPES = setOf("LX/07zE;", "LX/07Wj;")
private val COMPOSE_PICTURE_USES = setOf(
    "LX/08OA;->A01(LX/08DU;LX/0a6p;)LX/08DU;",
    "LX/02KP;->A02(LX/08DU;LX/02HP;LX/0a6p;F)LX/08DU;",
    "LX/02KP;->A03(LX/08DU;LX/0a6p;FJ)LX/08DU;",
    "LX/02KP;->A04(LX/08DU;LX/0a6p;J)LX/08DU;",
)

/**
 * A background drawn in the circle before the same circle clips the picture: look past it. The last
 * one clips to the circle and fills it (the "+2" at the end of a facepile), the border comes after.
 */
private val COMPOSE_BACKGROUNDS = setOf(
    "LX/08AR;->A00(LX/08DU;LX/02HP;LX/0a6p;)LX/08DU;",
    "LX/08AR;->A02(LX/08DU;LX/0a6p;J)LX/08DU;",
    "LX/0C2C;->A0e(LX/08DU;LX/0a6p;J)LX/08DU;",
)

/** The shape of Instagram's design system profile picture (the chat's profile card), from its style. */
private const val PICTURE_STYLE_SHAPE = "LX/0F5H;->DMW()LX/0a6p;"
private const val SHAPE_INTERFACE = "LX/0a6p;"
private const val PICTURE_SHAPE = "$AVATAR_SHAPES->pictureShape(Ljava/lang/Object;)Ljava/lang/Object;"
private const val IMAGE_URL = "Lcom/instagram/common/typedurl/ImageUrl;"
private const val PICTURE_TAG = "igds_profile_picture"
private const val COMPOSE_SHAPE = "$AVATAR_SHAPES->composeShape(Ljava/lang/Object;)Ljava/lang/Object;"

/** The profile's Discover people button: an icon button that sets its background's corner in code. */
private const val CHAINING_BUTTON = "Lcom/instagram/follow/chaining/FollowChainingButton;"

/** The base of Instagram's text button styles: each draws its background with one drawRoundRect. */
private const val BUTTON_STYLE = "LX/072g;"

/** Follow buttons that are Views of their own and set their background's corner radius in code. */
private const val FOLLOW_BUTTON_BASE = "Lcom/instagram/user/follow/FollowButtonBase;"
private val FOLLOW_BUTTONS = listOf("Lcom/instagram/user/follow/redesign/ui/IgdsFollowButton;")
private const val GRADIENT_DRAWABLE = "Landroid/graphics/drawable/GradientDrawable;"

private const val CANVAS = "Landroid/graphics/Canvas;"
private const val DRAW_OVAL = "$AVATAR_SHAPES->drawOval($CANVAS" + "Landroid/graphics/RectF;Landroid/graphics/Paint;)V"
private const val DRAW_ARC = "$AVATAR_SHAPES->drawArc($CANVAS" + "Landroid/graphics/RectF;FFZLandroid/graphics/Paint;)V"
private const val DRAW_CIRCLE = "$AVATAR_SHAPES->drawCircle($CANVAS" + "FFFLandroid/graphics/Paint;)V"
private const val SET_OUTLINE =
    "$AVATAR_SHAPES->setOutlineProvider(Landroid/view/View;Landroid/view/ViewOutlineProvider;)V"
private const val BUTTON_ROUND_RECT = "$SHAPES->buttonRoundRect($CANVAS" +
    "Landroid/graphics/RectF;FFLandroid/graphics/Paint;)V"
private const val BUTTON_CORNER_RADIUS = "$SHAPES->buttonCornerRadius($GRADIENT_DRAWABLE" + "F)V"

/**
 * Turns every call of [owner].[name] in this method into a static call of [to], which takes the
 * receiver as its first argument. The registers stay as they are. Returns how many were changed.
 */
private fun MutableMethod.redirect(owner: String, name: String, to: String): Int {
    var count = 0
    for (i in instructions.indices.reversed()) {
        val ins = instructions[i]
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (ref.definingClass != owner || ref.name != name) continue
        if (ins !is FiveRegisterInstruction && ins !is RegisterRangeInstruction) continue
        val call = staticCall(ins, to)
        replaceInstruction(i, call)
        count++
    }
    return count
}

/** [base] and every class that extends it, directly or not. */
private fun BytecodePatchContext.withSubclasses(base: String): Set<String> {
    val types = mutableSetOf(base)
    val all = mutableListOf<Pair<String, String>>()
    classDefForEach { all += it.type to (it.superclass ?: "") }
    var grew = true
    while (grew) {
        grew = false
        for ((type, sup) in all) if (sup in types && types.add(type)) grew = true
    }
    return types
}

/**
 * Hands the corner of the feed header's mask drawable to AvatarShapes.maskRadius before the
 * drawable is made. Returns how many were changed.
 */
private fun BytecodePatchContext.hookHeaderMask(): Int {
    val method = feedHeaderAvatarFingerprint.method
    var count = 0
    for (i in method.instructions.indices.reversed()) {
        val ins = method.instructions[i]
        if (ins.opcode != Opcode.INVOKE_DIRECT || ins !is FiveRegisterInstruction) continue
        val ref = (ins as ReferenceInstruction).reference as? MethodReference ?: continue
        if (ref.name != "<init>" || ref.parameterTypes.map { it.toString() } != MASK_INIT_PARAMETERS) continue
        if (mutableClassDefBy(ref.definingClass).superclass != DRAWABLE) continue
        val radius = "v${ins.registerE}"
        method.addInstructions(
            i,
            """
                invoke-static { $radius }, $AVATAR_SHAPES->maskRadius(F)F
                move-result $radius
            """,
        )
        count++
    }
    return count
}

private fun Method.signature() = name + parameterTypes.joinToString("", "(", ")") + returnType

private val MOVE_OBJECTS = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

/**
 * Whether register [reg] (or a register it is copied to) may be used anywhere in this method as
 * the circle's own class: passed, stored, cast, read or returned as one. Only the shape interface
 * is safe for the shape AvatarShapes hands back. Register numbers are reused, so this errs on the
 * side of leaving a read alone.
 */
private fun Method.needsCornerShape(list: List<Instruction>, reg: Int): Boolean {
    val regs = mutableSetOf(reg)
    var grew = true
    while (grew) {
        grew = false
        for (ins in list) {
            if (ins.opcode in MOVE_OBJECTS && (ins as TwoRegisterInstruction).registerB in regs) {
                if (regs.add(ins.registerA)) grew = true
            }
        }
    }
    fun corner(type: CharSequence) = CORNER_SHAPE_TYPES.any { it in type.toString() }
    return list.any { ins ->
        val ref = (ins as? ReferenceInstruction)?.reference
        when {
            ins.opcode == Opcode.RETURN_OBJECT ->
                (ins as OneRegisterInstruction).registerA in regs && corner(returnType)

            ins.opcode == Opcode.APUT_OBJECT -> (ins as OneRegisterInstruction).registerA in regs

            ref is MethodReference -> regs.any { passes(ins, it) } && (
                ref.parameterTypes.any { corner(it) } ||
                    (corner(ref.definingClass) && ins.opcode != Opcode.INVOKE_STATIC)
                )

            ref is FieldReference && ins is TwoRegisterInstruction ->
                (ins.registerB in regs && corner(ref.definingClass)) || (ins.registerA in regs && corner(ref.type))

            ref is FieldReference && ins.opcode == Opcode.SPUT_OBJECT ->
                (ins as OneRegisterInstruction).registerA in regs && corner(ref.type)

            ref is TypeReference && ins.opcode == Opcode.CHECK_CAST ->
                (ins as OneRegisterInstruction).registerA in regs && corner(ref.type)

            ref is TypeReference -> regs.any { passes(ins, it) } && corner(ref.type)

            else -> false
        }
    }
}

/** The register a static field read writes, when [ins] reads [field]. */
private fun circleRead(ins: Instruction, field: String): Int? {
    if (ins.opcode != Opcode.SGET_OBJECT) return null
    val ref = (ins as ReferenceInstruction).reference.toString()
    return if (ref == field) (ins as OneRegisterInstruction).registerA else null
}

/** Whether [ins] is a call that passes register [reg]. */
private fun passes(ins: Instruction, reg: Int): Boolean = when (ins) {
    is FiveRegisterInstruction -> listOf(ins.registerC, ins.registerD, ins.registerE, ins.registerF, ins.registerG)
        .take(ins.registerCount).contains(reg)

    is RegisterRangeInstruction -> reg in ins.startRegister until ins.startRegister + ins.registerCount

    else -> false
}

private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)

/**
 * The first call after [start] that passes register [reg], past backgrounds and following plain
 * jumps (Kotlin often reads the circle in one branch and jumps to the shared call). Null when the
 * register is written
 * first, a branch or return comes first, or 30 instructions pass.
 */
private fun nextUse(list: List<Instruction>, addresses: IntArray, start: Int, reg: Int): Instruction? = nextUseIndex(list, addresses, start, reg)?.let { list[it] }

/** The place of [nextUse]'s call in [list]. */
private fun nextUseIndex(list: List<Instruction>, addresses: IntArray, start: Int, reg: Int): Int? {
    var i = start + 1
    repeat(30) {
        val ins = list.getOrNull(i) ?: return null
        if (ins.opcode in GOTOS) {
            val target = addresses[i] + (ins as OffsetInstruction).codeOffset
            i = addresses.indexOfFirst { it == target }.takeIf { it >= 0 } ?: return null
            return@repeat
        }
        if (passes(ins, reg)) {
            if ((ins as? ReferenceInstruction)?.reference?.toString() !in COMPOSE_BACKGROUNDS) return i
            i++
            return@repeat
        }
        if (ins.opcode.setsRegister() && (ins as? OneRegisterInstruction)?.registerA == reg) return null
        if (ins is OffsetInstruction || !ins.opcode.canContinue()) return null
        i++
    }
    return null
}

/**
 * Whether [ins] marks a function that shows a picture: it takes or loads an image by URL, or it is
 * Instagram's design system picture (Activity rows, Accounts to follow, the chat's profile card),
 * which gets its URL as a string and is found by its test tag.
 */
private fun loadsPicture(ins: Instruction): Boolean {
    val ref = (ins as? ReferenceInstruction)?.reference ?: return false
    return if (ins.opcode == Opcode.CONST_STRING) {
        ref.toString() == PICTURE_TAG
    } else {
        ref.toString().contains(IMAGE_URL)
    }
}

/**
 * The DM inbox's Map entry: a round globe picture (a drawable, not a profile picture) in a ring,
 * clipped and ringed with the circle in a function that also loads the friends' pictures on it.
 * A rounded square ring would sit around a round globe, so the entry stays round.
 */
private const val MAP_ENTRY_TAG = "friend_map_pin_avatar"

private fun keepsRound(ins: Instruction): Boolean {
    if (ins.opcode != Opcode.CONST_STRING) return false
    return (ins as ReferenceInstruction).reference.toString() == MAP_ENTRY_TAG
}

/**
 * Hands Compose's circle to AvatarShapes.composeShape where a function that loads an image by URL
 * clips or borders something with it (the next call that takes the circle is a clip or a border).
 * The shape handed back keeps the circle for small things (online and unread dots) and is only of
 * the shape interface, so methods that use the circle's own class are left alone.
 * Returns how many reads were changed.
 */
private fun BytecodePatchContext.hookComposePictures(): Int {
    val targets = mutableListOf<Pair<String, String>>()
    var skipped = 0
    classDefForEach { cls ->
        if (isOwnCode(cls.type)) return@classDefForEach
        for (m in cls.methods) {
            val list = m.implementation?.instructions?.toList() ?: continue
            if (list.none { circleRead(it, COMPOSE_CIRCLE) != null }) continue
            if (list.none { loadsPicture(it) } || list.any { keepsRound(it) }) continue
            targets += cls.type to m.signature()
        }
    }
    var count = 0
    for ((type, signature) in targets) {
        val cls = mutableClassDefBy(type)
        val method = cls.methods.first { it.signature() == signature }
        val list = method.instructions.toList()
        val addresses = IntArray(list.size)
        for (i in 1 until list.size) addresses[i] = addresses[i - 1] + list[i - 1].codeUnits
        val reads = list.indices.mapNotNull { i ->
            val reg = circleRead(list[i], COMPOSE_CIRCLE) ?: return@mapNotNull null
            val call = (nextUse(list, addresses, i, reg) as? ReferenceInstruction)?.reference?.toString()
            if (call !in COMPOSE_PICTURE_USES) return@mapNotNull null
            if (method.needsCornerShape(list, reg)) {
                skipped++
                return@mapNotNull null
            }
            i to reg
        }
        for ((i, reg) in reads.reversed()) {
            method.addInstructions(
                i + 1,
                """
                    invoke-static/range { v$reg .. v$reg }, $COMPOSE_SHAPE
                    move-result-object v$reg
                    check-cast v$reg, $SHAPE_INTERFACE
                """,
            )
            count++
        }
    }
    if (skipped > 0) println("Look: compose pictures left $skipped read(s) used as the circle's class")
    return count
}

private const val PICTURE_SHAPE_CLASS = "Lapp/southstar21/extension/instagram/look/PictureShape;"

/**
 * Makes PictureShape a Compose shape: its outline method asks PictureShape.pick for the circle or
 * the rounded copy and hands the call on to it. Without this, AvatarShapes keeps the circle.
 */
private fun BytecodePatchContext.addPictureShape(): Int {
    // Its one abstract method: 460 put a static helper next to it.
    val outline = classDefBy(SHAPE_INTERFACE).methods.singleOrNull { AccessFlags.ABSTRACT.isSet(it.accessFlags) }
    val params = outline?.parameterTypes?.map { it.toString() }
    if (outline == null || params?.size != 3 || params[2] != "J") throw PatchException("shape interface changed")
    val cls = mutableClassDefBy(PICTURE_SHAPE_CLASS)
    val method = ImmutableMethod(
        PICTURE_SHAPE_CLASS,
        outline.name,
        params.map { ImmutableMethodParameter(it, null, null) },
        outline.returnType,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        null,
        null,
        MutableMethodImplementation(6),
    ).toMutable()
    method.addInstructions(
        0,
        """
            invoke-virtual { p0, p3, p4 }, $PICTURE_SHAPE_CLASS->pick(J)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, $SHAPE_INTERFACE
            invoke-interface { v0, p1, p2, p3, p4 }, $SHAPE_INTERFACE->${outline.signature()}
            move-result-object v0
            return-object v0
        """,
    )
    cls.methods.add(method)
    cls.interfaces.add(SHAPE_INTERFACE)
    return 1
}

/**
 * Hands the design system picture's shape to AvatarShapes.pictureShape where its style is asked
 * for it. Returns how many calls were changed.
 */
private fun BytecodePatchContext.hookPictureStyleShapes(): Int {
    val targets = mutableListOf<Pair<String, String>>()
    classDefForEach { cls ->
        if (isOwnCode(cls.type)) return@classDefForEach
        for (m in cls.methods) {
            val list = m.implementation?.instructions ?: continue
            if (list.any { (it as? ReferenceInstruction)?.reference?.toString() == PICTURE_STYLE_SHAPE }) {
                targets += cls.type to m.signature()
            }
        }
    }
    var count = 0
    for ((type, signature) in targets) {
        val method = mutableClassDefBy(type).methods.first { it.signature() == signature }
        val list = method.instructions.toList()
        for (i in list.indices.reversed()) {
            if ((list[i] as? ReferenceInstruction)?.reference?.toString() != PICTURE_STYLE_SHAPE) continue
            val result = list.getOrNull(i + 1)
            if (result?.opcode != Opcode.MOVE_RESULT_OBJECT) continue
            val reg = (result as OneRegisterInstruction).registerA
            method.addInstructions(
                i + 2,
                """
                    invoke-static/range { v$reg .. v$reg }, $PICTURE_SHAPE
                    move-result-object v$reg
                    check-cast v$reg, $SHAPE_INTERFACE
                """,
            )
            count++
        }
    }
    return count
}

/*
 * Compose's helpers that clip a modifier to the circle, one of them after sizing it, used for big
 * pictures such as the chat's profile card (and for icons elsewhere). 460 moved more pictures to the
 * plain one, some of a chat's among them. A copy of each that hands the circle to
 * AvatarShapes.composeShape is added next to it, and only calls whose clipped modifier goes into a
 * call that loads an image by URL are pointed at the copy.
 */
private const val MODIFIER = "LX/08DU;"

private class ClipHelper(val owner: String, name: String, val sized: Boolean, val copyName: String) {
    private val signature = "($MODIFIER" + (if (sized) "F" else "") + ")$MODIFIER"
    val original = "$owner->$name$signature"
    val copy = "$owner->$copyName$signature"
}

private val CLIP_HELPERS = listOf(
    ClipHelper("LX/0C2C;", "A0d", sized = true, copyName = "lookPictureClip"),
    ClipHelper("LX/0BTa;", "A0c", sized = false, copyName = "lookPicturePlainClip"),
)

/** How many steps (a size, a click, a border) may be added to a clipped modifier before the picture takes it. */
private const val PICTURE_WITHIN = 3

/** Adds the picture copy of a circle clip helper; fails unless the helper is (size,) circle, clip. */
private fun BytecodePatchContext.addPictureClip(helper: ClipHelper) {
    val cls = mutableClassDefBy(helper.owner)
    val original = cls.methods.first { "${helper.owner}->${it.signature()}" == helper.original }
    val refs = original.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
    val size = if (helper.sized) refs.firstOrNull() else null
    val clip = refs.lastOrNull()
    if (refs.size != (if (helper.sized) 3 else 2) || refs[refs.size - 2] != COMPOSE_CIRCLE ||
        (helper.sized && size?.endsWith("($MODIFIER" + "F)$MODIFIER") != true) || clip !in COMPOSE_PICTURE_USES
    ) {
        throw PatchException("circle clip helper changed")
    }
    val parameters = listOfNotNull(MODIFIER, "F".takeIf { helper.sized })
    val method = ImmutableMethod(
        helper.owner,
        helper.copyName,
        parameters.map { ImmutableMethodParameter(it, null, null) },
        MODIFIER,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(2 + parameters.size),
    ).toMutable()
    val sizing = if (size == null) {
        "move-object v0, p0"
    } else {
        """
            invoke-static { p0, p1 }, $size
            move-result-object v0
        """
    }
    method.addInstructions(
        0,
        """
            $sizing
            sget-object v1, $COMPOSE_CIRCLE
            invoke-static { v1 }, $COMPOSE_SHAPE
            move-result-object v1
            check-cast v1, $SHAPE_INTERFACE
            invoke-static { v0, v1 }, $clip
            move-result-object v0
            return-object v0
        """,
    )
    cls.methods.add(method)
}

/**
 * Whether the modifier the call at [call] returns ends up in a call that takes an image URL, as it is
 * or after static calls that take it first and return a modifier again (something added to it).
 */
private fun reachesPicture(list: List<Instruction>, addresses: IntArray, call: Int): Boolean {
    var at = call
    repeat(PICTURE_WITHIN + 1) {
        val result = list.getOrNull(at + 1)
        if (result?.opcode != Opcode.MOVE_RESULT_OBJECT) return false
        val reg = (result as OneRegisterInstruction).registerA
        at = nextUseIndex(list, addresses, at + 1, reg) ?: return false
        val ins = list[at]
        val next = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return false
        if (next.parameterTypes.any { it.toString() == IMAGE_URL }) return true
        val first = when (ins) {
            is FiveRegisterInstruction -> ins.registerC
            is RegisterRangeInstruction -> ins.startRegister
            else -> return false
        }
        val adds = (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
            first == reg && next.parameterTypes.firstOrNull()?.toString() == MODIFIER && next.returnType == MODIFIER
        if (!adds) return false
    }
    return false
}

/**
 * Points calls of the circle clip helpers at their picture copies where the clipped modifier goes
 * into a call that takes an image URL. Returns how many calls were changed.
 */
private fun BytecodePatchContext.hookPictureClips(): Int = CLIP_HELPERS.sumOf { hookPictureClips(it) }

private fun BytecodePatchContext.hookPictureClips(helper: ClipHelper): Int {
    val targets = mutableListOf<Pair<String, String>>()
    classDefForEach { cls ->
        if (isOwnCode(cls.type)) return@classDefForEach
        for (m in cls.methods) {
            val list = m.implementation?.instructions ?: continue
            if (list.none { (it as? ReferenceInstruction)?.reference?.toString() == helper.original }) continue
            if (list.any { keepsRound(it) }) continue
            targets += cls.type to m.signature()
        }
    }
    val picked = mutableListOf<Triple<String, String, List<Int>>>()
    for ((type, signature) in targets) {
        val method = mutableClassDefBy(type).methods.first { it.signature() == signature }
        val list = method.instructions.toList()
        val addresses = IntArray(list.size)
        for (i in 1 until list.size) addresses[i] = addresses[i - 1] + list[i - 1].codeUnits
        val calls = list.indices.filter { i ->
            (list[i] as? ReferenceInstruction)?.reference?.toString() == helper.original &&
                reachesPicture(list, addresses, i)
        }
        if (calls.isNotEmpty()) picked += Triple(type, signature, calls)
    }
    if (picked.isEmpty()) return 0
    addPictureClip(helper)
    for ((type, signature, calls) in picked) {
        val method = mutableClassDefBy(type).methods.first { it.signature() == signature }
        val list = method.instructions.toList()
        for (i in calls) method.replaceInstruction(i, staticCall(list[i], helper.copy))
    }
    val count = picked.sumOf { it.third.size }
    println("Look: ${helper.copyName} takes $count call(s)")
    return count
}

/** The smali of a static call of [to] with the registers [ins] passes. */
private fun staticCall(ins: Instruction, to: String): String = when (ins) {
    is FiveRegisterInstruction -> {
        val regs = listOf(ins.registerC, ins.registerD, ins.registerE, ins.registerF, ins.registerG)
            .take(ins.registerCount).joinToString { "v$it" }
        "invoke-static { $regs }, $to"
    }

    is RegisterRangeInstruction ->
        "invoke-static/range { v${ins.startRegister} .. v${ins.startRegister + ins.registerCount - 1} }, $to"

    else -> throw PatchException("not a call: $ins")
}

/**
 * The image pipeline's round picture drawable, found by what it does: the one Drawable that
 * paints a bitmap (a BitmapShader) through Canvas.drawOval. Its obfuscated name changes with every
 * Instagram build; the names in [AVATAR_DRAWABLES] are kept for when this finds none or several.
 */
private fun BytecodePatchContext.roundPictureDrawables(): Set<String> {
    val found = mutableSetOf<String>()
    classDefForEach { cls ->
        if (cls.superclass != "Landroid/graphics/drawable/Drawable;") return@classDefForEach
        if (isOwnCode(cls.type)) return@classDefForEach
        var oval = false
        var shader = false
        for (method in cls.methods) {
            for (ins in method.implementation?.instructions ?: continue) {
                val ref = (ins as? ReferenceInstruction)?.reference ?: continue
                val text = ref.toString()
                if (text.startsWith("$CANVAS->drawOval(")) oval = true
                if (text.startsWith("Landroid/graphics/BitmapShader;")) shader = true
            }
        }
        if (oval && shader) found += cls.type
    }
    return if (found.size == 1) found else emptySet()
}

private fun BytecodePatchContext.redirectIn(
    type: String,
    owner: String,
    name: String,
    to: String,
): Int = mutableClassDefBy(type).methods.sumOf { it.redirect(owner, name, to) }

/**
 * Look's avatars and buttons. Rounded square profile pictures: Instagram's round avatar view
 * clips to an oval outline and draws its picture, border and the story ring as ovals and arcs,
 * facepiles draw circles and the feed header's ringless picture sits under a round mask; each is
 * handed to AvatarShapes, which hands it straight back unless Profile pictures is set to Rounded
 * square. Buttons: Instagram's text buttons draw their background in code with a rounded
 * rectangle, handed to Shapes.buttonRoundRect, which changes it with Corners and Buttons.
 * Each part is optional, so a build where one doesn't match keeps the rest.
 */
internal val lookAvatarsPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        val parts = listOf<Pair<String, () -> Int>>(
            "avatar outline" to {
                redirectIn(CIRCULAR_IMAGE_VIEW, "Landroid/view/View;", "setOutlineProvider", SET_OUTLINE)
            },
            "avatar border" to { redirectIn(CIRCULAR_IMAGE_VIEW, CANVAS, "drawOval", DRAW_OVAL) },
            "avatar drawables" to {
                (roundPictureDrawables() + AVATAR_DRAWABLES).sumOf {
                    try {
                        redirectIn(it, CANVAS, "drawOval", DRAW_OVAL)
                    } catch (e: Exception) {
                        0
                    }
                }
            },
            "circle pictures" to { CIRCLE_DRAWABLES.sumOf { redirectIn(it, CANVAS, "drawCircle", DRAW_CIRCLE) } },
            "feed header mask" to { hookHeaderMask() },
            "compose picture shape" to { addPictureShape() },
            "compose pictures" to { hookComposePictures() },
            "compose picture styles" to { hookPictureStyleShapes() },
            "compose picture clips" to { hookPictureClips() },
            "story ring" to { redirectIn(GRADIENT_SPINNER, CANVAS, "drawArc", DRAW_ARC) },
            "button styles" to {
                val styles = withSubclasses(BUTTON_STYLE) - BUTTON_STYLE
                styles.sumOf { redirectIn(it, CANVAS, "drawRoundRect", BUTTON_ROUND_RECT) }
            },
            "follow buttons" to {
                (withSubclasses(FOLLOW_BUTTON_BASE) + FOLLOW_BUTTONS + CHAINING_BUTTON).sumOf {
                    redirectIn(it, GRADIENT_DRAWABLE, "setCornerRadius", BUTTON_CORNER_RADIUS)
                }
            },
        )
        for ((name, run) in parts) {
            optionalHook(LOOK_PATCH, name) {
                val n = run()
                if (n == 0) throw PatchException("no call found")
                println("Look: $name redirected $n call(s)")
            }
        }
    }
}
