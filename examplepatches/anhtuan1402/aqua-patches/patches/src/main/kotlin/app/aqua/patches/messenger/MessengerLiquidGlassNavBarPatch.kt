package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val AQUA_EXT_PREFIX = "Lapp/aqua/extension/"
private const val TAB_BAR_FLAGS = "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;"
private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"

// Verified MobileConfig flags for Messenger 589.x and 591.1.0.72.94.
private val FLOATING_TAB_BAR_FLAGS = setOf(
    0x0101054000014a08L, // 593.0.0.0.56
    0x0101055000014a46L, // 591.1.0.72.94
    0x01010555000147beL, // 589.0.0.118.98
    0x0101055400014977L, // newer 589
)
private val FLOATING_OVERLAY_FLAGS = setOf(
    0x0101054000004a07L, // 593.0.0.0.56
    0x0101055000004a45L, // 591.1.0.72.94
)
private val CHATS_SCROLL_AWAY_FLAGS = setOf(
    0x0101037c00033350L, // 593.0.0.0.56
    0x0101038800033443L, // 591.1.0.72.94
    0x0101038b000333fbL, // 589.0.0.118.98
    0x0101038a0003344cL, // newer 589
)
private val CHATS_SLIDE_FLAGS = setOf(
    0x0101037c0000334fL, // 593.0.0.0.56
    0x0101038800003442L, // 591.1.0.72.94
    0x0101038b000033faL, // 589.0.0.118.98
    0x0101038a0000344bL, // newer 589
)
private val CHATS_PAGE_FLAGS = CHATS_SCROLL_AWAY_FLAGS + CHATS_SLIDE_FLAGS

private val TAB_BAR_BUILDER_PARAMS = listOf(
    "Landroid/content/Context;",
    "Lcom/facebook/auth/usersession/FbUserSession;",
    "Z",
)
private val TAB_BAR_FRAGMENT_PARAMS = listOf(
    "Landroid/view/LayoutInflater;",
    "Landroid/view/ViewGroup;",
    "Landroid/os/Bundle;",
)
private val OVERLAY_GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)

// See-through / frosted floating pill paint matching (HushMessenger SeeThroughTabBar).
private const val FLOATING_PILL_LOG = "Selected tab %d is outside the %d tabs"
private const val PILL_SHADOW = "->setOutlineAmbientShadowColor(I)V"
private const val PILL_DRAWABLE = "Landroid/graphics/drawable/GradientDrawable;"
private val PILL_PAINTS = listOf(
    "$PILL_DRAWABLE->setColor(I)V" to 1,
    "$PILL_DRAWABLE->setStroke(II)V" to 2,
    PILL_SHADOW to 1,
    "->setOutlineSpotShadowColor(I)V" to 1,
)

private class TabBarGate(val index: Int, val answer: Int)

private fun Method.insns(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

private fun Instruction.wideLit() = (this as? WideLiteralInstruction)?.wideLiteral

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.stringLit() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.regA() = (this as? OneRegisterInstruction)?.registerA

private fun Instruction.readRegs(): List<Int> =
    if (this is FiveRegisterInstruction) {
        listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    } else {
        emptyList()
    }

private fun Instruction.argReg(argument: Int): Int = when (this) {
    is RegisterRangeInstruction -> startRegister + argument
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG)[argument]
    else -> -1
}

private fun Instruction.writesReg(register: Int): Boolean =
    opcode.setsRegister() && this is OneRegisterInstruction &&
        (registerA == register || (opcode.setsWideRegister() && registerA + 1 == register))

private fun Method.isTabBarBuilder(): Boolean =
    returnType.startsWith("L") &&
        parameterTypes.map { it.toString() }.let {
            it == TAB_BAR_BUILDER_PARAMS || (name == "onCreateView" && it == TAB_BAR_FRAGMENT_PARAMS)
        }

/** Matches Messenger's floating pill MobileConfig gate inside the tab bar builder / fragment. */
private fun Method.floatingTabBarGate(): TabBarGate? {
    if (!isTabBarBuilder()) return null
    val code = insns()
    val at = code.indices.singleOrNull {
        code[it].opcode == Opcode.CONST_WIDE && code[it].wideLit() in FLOATING_TAB_BAR_FLAGS
    } ?: return null
    val flag = code[at].regA() ?: return null
    val read = (at + 1..at + 3).firstOrNull { code.getOrNull(it)?.opcode == Opcode.INVOKE_INTERFACE } ?: return null
    for (between in at + 1 until read) {
        val step = code[between]
        if (step.opcode !in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.CHECK_CAST)) return null
        if (step.regA() == flag || step.regA() == flag + 1) return null
    }
    val call = code[read].methodRef() ?: return null
    val args = code[read].readRegs()
    if (call.definingClass != TAB_BAR_FLAGS ||
        call.returnType != "Z" ||
        call.parameterTypes.map { it.toString() } != listOf("J") ||
        args.size != 3 || args[1] != flag || args[2] != flag + 1
    ) {
        return null
    }
    val result = code.getOrNull(read + 1) ?: return null
    val answer = result.regA() ?: return null
    if (result.opcode != Opcode.MOVE_RESULT || answer > 15) return null
    val gate = read + 2
    val gateOp = code.getOrNull(gate)?.opcode
    if ((gateOp != Opcode.IF_EQZ && gateOp != Opcode.IF_NEZ) ||
        code[gate].regA() != answer ||
        code.branchTarget(gate) <= gate
    ) {
        return null
    }
    if (gate in jumpTargets()) return null
    return TabBarGate(gate, answer)
}

private fun List<Instruction>.lazyOverlayCheck(at: Int): Boolean {
    val get = this[at].methodRef() ?: return false
    val box = this[at + 1].regA()
    return this[at].opcode == Opcode.INVOKE_INTERFACE &&
        get.name == "getValue" &&
        get.parameterTypes.isEmpty() &&
        get.returnType == "Ljava/lang/Object;" &&
        this[at].readRegs().size == 1 &&
        this[at + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
        this[at + 2].opcode == Opcode.CHECK_CAST &&
        this[at + 2].regA() == box &&
        (this[at + 2] as ReferenceInstruction).reference.toString() == "Ljava/lang/Boolean;" &&
        this[at + 3].opcode == Opcode.INVOKE_VIRTUAL &&
        this[at + 3].methodRef()?.toString() == "Ljava/lang/Boolean;->booleanValue()Z" &&
        this[at + 3].readRegs() == listOf(box) &&
        this[at + 4].opcode == Opcode.MOVE_RESULT &&
        this[at + 5].opcode == Opcode.IF_EQZ &&
        this[at + 5].regA() == this[at + 4].regA()
}

/** Matches Messenger's overlay container gate in the same tab bar builder. */
private fun Method.tabBarOverlayGate(): TabBarGate? {
    if (!isTabBarBuilder()) return null
    val code = insns()
    val flag = code.indexOfFirst { it.opcode == Opcode.CONST_WIDE && it.wideLit() in FLOATING_TAB_BAR_FLAGS }
    if (flag < 0) return null
    val sites = (flag + 2 until code.size - 2).filter { at ->
        val check = code[at].methodRef()
        code[at - 1].opcode == Opcode.IF_NEZ &&
            code[at].opcode == Opcode.INVOKE_STATIC &&
            check != null &&
            check.returnType == "Z" &&
            check.parameterTypes.size == 1 &&
            check.parameterTypes[0].startsWith("L") &&
            code[at].readRegs().size == 1 &&
            code[at + 1].opcode == Opcode.MOVE_RESULT &&
            code[at + 2].opcode == Opcode.IF_NEZ &&
            code[at + 2].regA() == code[at + 1].regA() &&
            code[at - 1].regA() != code[at + 1].regA() &&
            code.branchTarget(at - 1) == code.branchTarget(at + 2) &&
            code.branchTarget(at + 2) > at + 2
    }.map { it + 2 } + (flag + 2 until code.size - 6).filter { at ->
        if (!code.lazyOverlayCheck(at)) return@filter false
        val column = code.branchTarget(at + 5)
        val skips = (at - 1 downTo flag + 1).takeWhile { code[it].opcode == Opcode.IF_NEZ }
        if (column <= at + 6 || skips.isEmpty()) return@filter false
        if (code.branchTarget(skips.last()) == at + 6) {
            return@filter skips.dropLast(1).all { code.branchTarget(it) == column }
        }
        val onto = code.indices.filter {
            code[it].opcode in OVERLAY_GOTOS && code.branchTarget(it) == skips.last()
        }.singleOrNull() ?: return@filter false
        onto > flag + 2 &&
            code[onto - 1].opcode == Opcode.IF_NEZ &&
            code.branchTarget(onto - 1) == at + 6 &&
            skips.all { code.branchTarget(it) == column }
    }.map { it + 5 }

    val legacyGate = sites.singleOrNull()
    if (legacyGate != null) {
        val answer = code[legacyGate - 1].regA() ?: return null
        if (answer > 15 || legacyGate in jumpTargets()) return null
        return TabBarGate(legacyGate, answer)
    }

    // Messenger 591.x checks the overlay MobileConfig flag directly (0x0101055000004a45).
    val flagSites = (flag + 1 until code.size - 2).filter { at ->
        if (code[at].opcode != Opcode.CONST_WIDE || code[at].wideLit() !in FLOATING_OVERLAY_FLAGS) {
            return@filter false
        }
        val call = code.getOrNull(at + 1)?.methodRef() ?: return@filter false
        code[at + 1].opcode == Opcode.INVOKE_INTERFACE &&
            call.definingClass == TAB_BAR_FLAGS &&
            call.returnType == "Z" &&
            call.parameterTypes.map { it.toString() } == listOf("J") &&
            code.getOrNull(at + 2)?.opcode == Opcode.MOVE_RESULT
    }
    val overlayFlagAt = flagSites.singleOrNull() ?: return null
    val insertAt = overlayFlagAt + 3
    val answer = code[overlayFlagAt + 2].regA() ?: return null
    if (answer > 15 || insertAt in jumpTargets()) return null
    return TabBarGate(insertAt, answer)
}

/** Matches Chats page scroll-away / slide answers (both 586-588 return form and 589 either form). */
private fun Method.chatsPageAnswer(): Pair<Long, TabBarGate>? {
    if (AccessFlags.STATIC.isSet(accessFlags) || parameterTypes.isNotEmpty() || returnType != "Z") return null
    val code = insns()
    return chatsPageReturn(code) ?: chatsPageEither(code)
}

private fun Method.chatsPageEither(code: List<Instruction>): Pair<Long, TabBarGate>? {
    val at = code.indices.singleOrNull {
        code[it].opcode == Opcode.CONST_WIDE && code[it].wideLit() in CHATS_PAGE_FLAGS
    } ?: return null
    val flag = code[at].regA() ?: return null
    val cast = code.getOrNull(at + 1)?.takeIf { it.opcode == Opcode.CHECK_CAST } ?: return null
    val call = code.getOrNull(at + 2)?.methodRef() ?: return null
    val held = cast.regA() ?: return null
    if ((cast as ReferenceInstruction).reference.toString() != TAB_BAR_FLAGS ||
        held == flag || held == flag + 1 ||
        code[at + 2].opcode != Opcode.INVOKE_INTERFACE ||
        call.definingClass != TAB_BAR_FLAGS ||
        call.returnType != "Z" ||
        call.parameterTypes.map { it.toString() } != listOf("J") ||
        code[at + 2].readRegs() != listOf(held, flag, flag + 1)
    ) {
        return null
    }
    val answer = code.getOrNull(at + 3)?.takeIf { it.opcode == Opcode.MOVE_RESULT }?.regA() ?: return null
    val gate = at + 4
    if (code.getOrNull(gate)?.opcode != Opcode.IF_NEZ ||
        code[gate].regA() != answer ||
        answer > 15 ||
        gate in jumpTargets()
    ) {
        return null
    }
    val yes = code.branchTarget(gate)
    if (yes <= gate) return null
    val one = code.getOrNull(yes)?.takeIf {
        it.opcode == Opcode.CONST_4 && (it as NarrowLiteralInstruction).narrowLiteral == 1
    }
    if (one != null) {
        if (code.getOrNull(yes + 1)?.opcode != Opcode.RETURN || code[yes + 1].regA() != one.regA()) return null
    } else {
        val ret = code.getOrNull(yes)?.takeIf { it.opcode == Opcode.RETURN } ?: return null
        val retReg = ret.regA() ?: return null
        val lastWrite = (yes - 1 downTo 0).firstOrNull { code[it].writesReg(retReg) } ?: return null
        val load = code[lastWrite]
        if (load.opcode != Opcode.CONST_4 || (load as NarrowLiteralInstruction).narrowLiteral != 1) return null
    }
    return code[at].wideLit()!! to TabBarGate(gate, answer)
}

private fun Method.chatsPageReturn(code: List<Instruction>): Pair<Long, TabBarGate>? {
    val end = code.size - 1
    if (end < 3 || code[end].opcode != Opcode.RETURN) return null
    val cast = code[end - 3].takeIf { it.opcode == Opcode.CHECK_CAST }
    val load = code.getOrNull(if (cast == null) end - 3 else end - 4) ?: return null
    val read = load.wideLit()?.takeIf { load.opcode == Opcode.CONST_WIDE && it in CHATS_PAGE_FLAGS } ?: return null
    val flag = load.regA() ?: return null
    val call = code[end - 2].methodRef() ?: return null
    val args = code[end - 2].readRegs()
    val form = if (cast == null) {
        code[end - 2].opcode == Opcode.INVOKE_STATIC &&
            call.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;", "J")
    } else {
        code[end - 2].opcode == Opcode.INVOKE_INTERFACE &&
            call.definingClass == TAB_BAR_FLAGS &&
            (cast as ReferenceInstruction).reference.toString() == TAB_BAR_FLAGS &&
            args.firstOrNull() == cast.regA() &&
            args.firstOrNull() != flag + 1 &&
            call.parameterTypes.map { it.toString() } == listOf("J")
    }
    if (!form || call.returnType != "Z" || args.size != 3 || args[1] != flag || args[2] != flag + 1) return null
    val answer = code[end - 1].regA() ?: return null
    if (code[end - 1].opcode != Opcode.MOVE_RESULT || code[end].regA() != answer || answer > 15) return null
    if (!earlyNosOnly(code, end, answer)) return null
    return read to TabBarGate(end, answer)
}

private fun Method.earlyNosOnly(code: List<Instruction>, end: Int, answer: Int): Boolean {
    if (end in jumpTargets(branches = false)) return false
    val early = code.indices.filter { code.branchTarget(it) == end }
    if (early.isEmpty()) return true
    val last = early.max()
    if (jumpTargets().any { it <= last }) return false
    return early.all { at ->
        val write = (at - 1 downTo 0).firstOrNull { code[it].writesReg(answer) } ?: return@all false
        code[write].opcode == Opcode.CONST_4 && (code[write] as NarrowLiteralInstruction).narrowLiteral == 0
    }
}

private fun List<Instruction>.slideFunctionCheck(at: Int): Int? {
    val field = (getOrNull(at) as? ReferenceInstruction)?.reference as? FieldReference ?: return null
    val held = this[at].regA() ?: return null
    if (this[at].opcode != Opcode.IGET_OBJECT || field.type != FUNCTION0) return null
    val unbox = getOrNull(at + 1)?.methodRef() ?: return null
    if (this[at + 1].readRegs() != listOf(held)) return null
    val result = if (this[at + 1].opcode == Opcode.INVOKE_STATIC) {
        if (unbox.returnType != "Z" || unbox.parameterTypes.map { it.toString() } != listOf(FUNCTION0)) return null
        at + 2
    } else {
        if (this[at + 1].opcode != Opcode.INVOKE_INTERFACE ||
            unbox.toString() != "$FUNCTION0->invoke()Ljava/lang/Object;"
        ) {
            return null
        }
        val box = getOrNull(at + 2)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }?.regA() ?: return null
        val cast = getOrNull(at + 3)?.takeIf { it.opcode == Opcode.CHECK_CAST && it.regA() == box } ?: return null
        if ((cast as ReferenceInstruction).reference.toString() != "Ljava/lang/Boolean;" ||
            getOrNull(at + 4)?.opcode != Opcode.INVOKE_VIRTUAL ||
            this[at + 4].methodRef()?.toString() != "Ljava/lang/Boolean;->booleanValue()Z" ||
            this[at + 4].readRegs() != listOf(box)
        ) {
            return null
        }
        at + 5
    }
    val answer = getOrNull(result)?.takeIf { it.opcode == Opcode.MOVE_RESULT }?.regA() ?: return null
    val gate = result + 1
    return gate.takeIf {
        getOrNull(gate)?.opcode == Opcode.IF_EQZ && this[gate].regA() == answer && branchTarget(gate) > gate
    }
}

private fun Method.tabBarSlideCheck(asksPage: (MethodReference) -> Boolean): TabBarGate? {
    if (returnType != "Z") return null
    val code = insns()
    val gates = code.indices.filter { at ->
        val call = code[at].methodRef()
        code[at].opcode == Opcode.INVOKE_INTERFACE &&
            call != null &&
            call.returnType == "Z" &&
            call.parameterTypes.isEmpty() &&
            asksPage(call)
    }.mapNotNull { at ->
        val check = (at + 1..at + 4).firstOrNull { code.slideFunctionCheck(it) != null } ?: return@mapNotNull null
        val between = setOf(Opcode.MOVE_RESULT, Opcode.CONST_4, Opcode.IF_NE, Opcode.IF_EQZ)
        if ((at + 1 until check).all { code[it].opcode in between }) code.slideFunctionCheck(check) else null
    }
    val gate = gates.singleOrNull() ?: return null
    val answer = code[gate].regA() ?: return null
    if (answer > 15 || gate in jumpTargets()) return null
    return TabBarGate(gate, answer)
}

private fun Instruction.paintsPill(paint: String): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val called = methodRef() ?: return false
    val id = "${called.definingClass}->${called.name}(${called.parameterTypes.joinToString("")})${called.returnType}"
    return if (paint.startsWith("->")) id.endsWith(paint) else id == paint
}

private fun MethodReference.methodKey() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun Method.methodKey() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun Method.pillReads(): List<Int>? {
    val code = insns()
    if (code.isEmpty()) return null
    val targets = jumpTargets()
    val reads = sortedSetOf<Int>()
    for ((paint, argument) in PILL_PAINTS) {
        val call = code.indexOfFirst { it.paintsPill(paint) }
        if (call < 0) return null
        val register = code[call].argReg(argument)
        if (register !in 0..255) return null
        val read = (call - 1 downTo 0).firstOrNull { code[it].writesReg(register) } ?: return null
        val load = code[read]
        if (load.opcode != Opcode.IGET ||
            ((load as ReferenceInstruction).reference as FieldReference).type != "I"
        ) {
            return null
        }
        if ((read + 1..call).any { it in targets }) return null
        reads += read
    }
    return reads.toList()
}

private fun MutableMethod.injectFloatingPill(reads: List<Int>) {
    val code = insns()
    for (read in reads.sortedDescending()) {
        val register = (code[read] as OneRegisterInstruction).registerA
        addInstructions(
            read + 1,
            """
                invoke-static/range {v$register .. v$register}, $MESSENGER_LIQUID_GLASS->pillColor(I)I
                move-result v$register
            """.trimIndent(),
        )
    }
    val now = insns()
    val shadow = now.indexOfFirst { it.paintsPill(PILL_SHADOW) }
    check(shadow >= 0) { "Floating pill shadow call disappeared after color injection in ${methodKey()}" }
    val viewReg = now[shadow].argReg(0)
    addInstructions(
        shadow,
        "invoke-static/range {v$viewReg .. v$viewReg}, $MESSENGER_LIQUID_GLASS->pillView(Landroid/view/View;)V",
    )
}

@Suppress("unused")
val messengerLiquidGlassNavBarPatch = patch(
    name = "Liquid Glass navigation bar",
    description = "Enables Messenger's native floating pill bottom tab bar with real-time GPU frosted blur over chats (Android 12+) and automatic hide-on-scroll. Configurable in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        attachMessengerSettings("attachLiquidGlass")

        // 1 & 2. Locate Messenger's tab bar builder (floating pill gate + overlay container gate).
        val builders = mutableListOf<Triple<ClassDef, Method, Pair<TabBarGate, TabBarGate>>>()
        val chatsAnswers = mutableListOf<Triple<ClassDef, Method, Pair<Long, TabBarGate>>>()

        classDefForEach { cls ->
            if (cls.type.startsWith(AQUA_EXT_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.isTabBarBuilder()) {
                    val floatGate = m.floatingTabBarGate()
                    if (floatGate != null) {
                        val overlayGate = m.tabBarOverlayGate()
                        if (overlayGate != null) {
                            builders += Triple(cls, m, floatGate to overlayGate)
                        }
                    }
                }
                if (m.returnType == "Z" && m.parameterTypes.isEmpty()) {
                    m.chatsPageAnswer()?.let { ans ->
                        chatsAnswers += Triple(cls, m, ans)
                    }
                }
            }
        }

        val (builderCls, builderMethod, builderGates) = builders.singleOrNull()
            ?: throw PatchException(
                "Messenger tab bar: expected 1 floating/overlay builder, found ${builders.size}"
            )
        val (floatGate, overlayGate) = builderGates
        val mutableBuilder = mutableClassDefBy(builderCls).methods.single { it.methodKey() == builderMethod.methodKey() }

        // Inject the later gate first so the earlier instruction index remains valid.
        val orderedGates = listOf(
            overlayGate to "tabBarOverlay(Z)Z",
            floatGate to "floatingTabBar(Z)Z",
        ).sortedByDescending { it.first.index }

        for ((gate, helper) in orderedGates) {
            mutableBuilder.addInstructions(
                gate.index,
                """
                    invoke-static {v${gate.answer}}, $MESSENGER_LIQUID_GLASS->$helper
                    move-result v${gate.answer}
                """.trimIndent(),
            )
        }

        // 3. Hook Chats page scroll-away + slide answers and tab frame slide checks.
        val scrollAnswer = chatsAnswers.filter { it.third.first in CHATS_SCROLL_AWAY_FLAGS }.singleOrNull()
            ?: throw PatchException("Messenger tab bar: Chats scroll-away answer not uniquely found")
        val slideAnswer = chatsAnswers.filter { it.third.first in CHATS_SLIDE_FLAGS }.singleOrNull()
            ?: throw PatchException("Messenger tab bar: Chats slide answer not uniquely found")
        if (scrollAnswer.first.type != slideAnswer.first.type) {
            throw PatchException("Messenger tab bar: Chats scroll-away and slide answers belong to different classes")
        }

        val pageInterfaces = slideAnswer.first.interfaces.map { it.toString() }.toSet()
        val asksPage = { call: MethodReference ->
            call.name == slideAnswer.second.name && call.definingClass in pageInterfaces
        }
        val slideChecks = mutableListOf<Triple<ClassDef, Method, TabBarGate>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(AQUA_EXT_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType == "Z") {
                    m.tabBarSlideCheck(asksPage)?.let { gate ->
                        slideChecks += Triple(cls, m, gate)
                    }
                }
            }
        }
        if (slideChecks.isEmpty()) {
            throw PatchException("Messenger tab bar: no tab frame slide checks found")
        }

        val scrollTargets = listOf(
            Triple(scrollAnswer.first, scrollAnswer.second, scrollAnswer.third.second),
            Triple(slideAnswer.first, slideAnswer.second, slideAnswer.third.second),
        ) + slideChecks

        for ((cls, method, gate) in scrollTargets) {
            val target = mutableClassDefBy(cls).methods.single { it.methodKey() == method.methodKey() }
            target.addInstructions(
                gate.index,
                """
                    invoke-static {v${gate.answer}}, $MESSENGER_LIQUID_GLASS->tabBarScrollAway(Z)Z
                    move-result v${gate.answer}
                """.trimIndent(),
            )
        }

        // 4. Hook the floating pill paint for see-through colors + GPU frosted RenderNode blur.
        val logClasses = classDefByStrings(FLOATING_PILL_LOG, StringComparisonType.EQUALS)
            .filterNot { it.type.startsWith(AQUA_EXT_PREFIX) }
        val logMethods = logClasses.flatMap { cls ->
            cls.methods.filter { m -> m.insns().any { it.stringLit() == FLOATING_PILL_LOG } }
        }
        val calledKeys = logMethods.flatMap { log ->
            log.insns().mapNotNull { it.methodRef()?.methodKey() }
        }.toSet()
        val calleeOwners = calledKeys.map { it.substringBefore("->") }.toSet()
        val calleeMethods = calleeOwners.mapNotNull { owner -> classDefByOrNull(owner) }
            .flatMap { cls -> cls.methods.filter { it.methodKey() in calledKeys } }

        val pillCandidate = (logMethods + calleeMethods)
            .distinctBy { it.methodKey() }
            .mapNotNull { m -> m.pillReads()?.let { reads -> m to reads } }
            .singleOrNull()
            ?: throw PatchException("Messenger tab bar: floating pill paint method not uniquely found")

        val (pillMethod, pillReads) = pillCandidate
        val mutablePill = mutableClassDefBy(pillMethod.definingClass).methods.single {
            it.methodKey() == pillMethod.methodKey()
        }
        mutablePill.injectFloatingPill(pillReads)
    }
}
