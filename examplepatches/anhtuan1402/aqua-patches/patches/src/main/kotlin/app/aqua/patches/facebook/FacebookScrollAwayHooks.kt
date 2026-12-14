package app.aqua.patches.facebook

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.util.MethodUtil
import java.util.BitSet
import java.util.logging.Logger

private const val SCROLL_AWAY_PATCH = "Hide tab bar on scroll"

private const val BOTTOM_TABS_CONTAINER = "bottom_tabs_container"
private const val PAGER_INIT = "TabBarViewPager.init"
private const val CONTROLLER_SCROLL = "BaseScrollAwayNavigationController.onScroll"
private const val SHOW_BARS = "BaseScrollAwayNavigationController.showCurrentScrollAwayViews"
private const val SNAP_SHOWN = "BaseScrollAwayNavigationController.snapToFullyShown"
private const val RELOAD_CONTENT = "ScrollAwayNavigationContentFragmentManager.reloadScrollAwayContent"
private const val COMPOSER_NUDGE = "composerScrollNudge"

private const val ACTIVITY = "Landroid/app/Activity;"
private const val VIEW = "Landroid/view/View;"
private const val RECYCLER_VIEW = "Landroidx/recyclerview/widget/RecyclerView;"
private const val RUNNABLE = "Ljava/lang/Runnable;"
private const val FB_SHARED_PREFERENCES = "Lcom/facebook/prefs/shared/FbSharedPreferences;"
private const val TRI_STATE = "Lcom/facebook/common/util/TriState;"

private const val STAYS_PUT = "$FB_TAB_SCROLL_AWAY->staysPut()Z"
private const val SLIDES_AWAY = "$FB_TAB_SCROLL_AWAY->slidesAway()Z"
private const val PADS_PAGER = "$FB_TAB_SCROLL_AWAY->padsPager(Landroid/view/View;IIII)V"
private const val SHOWN_AT_TOP = "$FB_TAB_SCROLL_AWAY->shownAtTop(Ljava/lang/Object;I)I"
private const val SKIPS_OPENING_NUDGE = "$FB_TAB_SCROLL_AWAY->skipsOpeningNudge()Z"

private const val SET_PADDING = "Landroid/view/View;->setPadding(IIII)V"
private const val GATE_WINDOW = 16

private val logger = Logger.getLogger("AquaFbScrollAway")

/**
 * Ports SysAdminDoc/HushFacebook's native `TabBarScrollAwayPatch` hooks into Aqua's
 * Liquid Glass navigation bar patch so Facebook's `ScrollAwayNavigationController` hides
 * and reveals the bottom tab bar reliably on scroll (bypassing server-side A/B gating).
 */
internal fun applyFacebookScrollAwayHooks() {
    val holders = classDefByStrings(BOTTOM_TABS_CONTAINER, StringComparisonType.EQUALS)
        .filterNot { it.type.startsWith(FB_EXT) }
    val gate = scrollAwayGate(holders)

    val (pagerInit, padding) = keptBarPadding(
        classDefByStrings(PAGER_INIT, StringComparisonType.EQUALS).filterNot { it.type.startsWith(FB_EXT) },
        gate,
    )
    mutableClassDefBy(pagerInit.definingClass)
        .methods.first { MethodUtil.methodSignaturesMatch(it, pagerInit) }
        .padsPagerForKeptBar(padding)

    val gateClass = mutableClassDefBy(gate.definingClass)
    val gateMethod = gateClass.methods.first { MethodUtil.methodSignaturesMatch(it, gate) }
    gateMethod.slideAwayAfterBarCheck(barAtBottomCheck(gateMethod, gateClass))

    try {
        val controllers = classDefByStrings(CONTROLLER_SCROLL, StringComparisonType.EQUALS)
            .filterNot { it.type.startsWith(FB_EXT) }
        val step = barsShowStep(controllers)
        val (manager, content) = scrollContent(controllers.single { it.type == step.definingClass }) {
            classDefByOrNull(it)
        }
        mutableClassDefBy(step.definingClass)
            .methods.first { MethodUtil.methodSignaturesMatch(it, step) }
            .showsBarsAtTop(manager, content)
    } catch (exception: PatchException) {
        logger.warning("${exception.message}; skipping shownAtTop hook")
    }

    try {
        val (nudge, at) = openingNudge(
            classDefByStrings(COMPOSER_NUDGE, StringComparisonType.EQUALS).filterNot { it.type.startsWith(FB_EXT) },
        )
        mutableClassDefBy(nudge.definingClass)
            .methods.first { MethodUtil.methodSignaturesMatch(it, nudge) }
            .skipsNudge(at)
    } catch (exception: PatchException) {
        logger.warning("${exception.message}; skipping composerScrollNudge hook")
    }
}

private fun refuse(detail: String): Nothing = throw PatchException("$SCROLL_AWAY_PATCH: $detail")

private fun MethodReference.takesOnlyActivity() =
    returnType == "Z" && parameterTypes.size == 1 && parameterTypes[0].toString() == ACTIVITY

private fun calledMethod(instruction: Instruction): MethodReference? =
    instruction.takeIf { it.opcode.name.startsWith("invoke") }
        ?.let { (it as ReferenceInstruction).reference as? MethodReference }

private fun loadsString(instruction: Instruction, value: String) =
    instruction.opcode.name.startsWith("const-string") &&
        ((instruction as ReferenceInstruction).reference as StringReference).string == value

private fun parameterSize(type: String) = if (type == "J" || type == "D") 2 else 1

private fun parameterRegisters(method: Method): List<Pair<String, Int>> {
    val types = method.parameterTypes.map(CharSequence::toString)
    var next = method.implementation!!.registerCount - types.sumOf { parameterSize(it) }
    return types.map { type -> (type to next).also { next += parameterSize(type) } }
}

private fun testedResult(code: List<Instruction>, call: Int): Int? {
    val result = code.getOrNull(call + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT } ?: return null
    val register = (result as OneRegisterInstruction).registerA
    val branch = code.getOrNull(call + 2)?.takeIf { it.opcode == Opcode.IF_EQZ } ?: return null
    return register.takeIf { (branch as OneRegisterInstruction).registerA == it }
}

private fun MethodReference.isContainerEntryBuilder(method: Method): Boolean =
    returnType == "V" &&
        parameterTypes.size == 1 &&
        parameterTypes[0].toString() == VIEW &&
        method.implementation?.instructions?.let { insns ->
            insns.any { loadsString(it, BOTTOM_TABS_CONTAINER) } &&
                insns.any { it.opcode == Opcode.NEW_INSTANCE }
        } == true

private fun Method.gateBeforeIndex(targetIndex: Int, code: List<Instruction>): MethodReference? {
    val call = (targetIndex - 1 downTo maxOf(0, targetIndex - GATE_WINDOW))
        .firstOrNull { calledMethod(code[it])?.takesOnlyActivity() == true } ?: return null
    testedResult(code, call) ?: return null
    val flow = MethodControlFlow.of(this)
    val skips = flow.normal[call + 2].any { it > targetIndex } || flow.falseWayAvoids(call, targetIndex)
    return calledMethod(code[call])!!.takeIf { skips }
}

private fun scrollAwayGate(holders: List<ClassDef>): MethodReference {
    val directGates = holders.flatMap { holder ->
        holder.methods.flatMap { method ->
            val code = method.implementation?.instructions?.toList().orEmpty()
            code.indices.filter { loadsString(code[it], BOTTOM_TABS_CONTAINER) }.mapNotNull { load ->
                method.gateBeforeIndex(load, code)
            }
        }
    }.distinctBy { "${it.definingClass}->${it.name}" }
    if (directGates.isNotEmpty()) {
        return directGates.singleOrNull()
            ?: refuse("expected one check before building \"$BOTTOM_TABS_CONTAINER\", found ${directGates.size}")
    }

    // Facebook 590+ outlines building "bottom_tabs_container" into a (View)V helper called right
    // after the scroll-away gate check inside the main activity startup step.
    val builders = holders.flatMap { holder ->
        holder.methods.filter { it.isContainerEntryBuilder(it) }
    }
    val delegatedGates = builders.flatMap { builder ->
        Fingerprint(filters = listOf(methodCall(reference = builder)))
            .matchAll()
            .filterNot { it.classDef.type.startsWith(FB_EXT) }
            .mapNotNull { match ->
                val caller = match.method
                val code = caller.implementation?.instructions?.toList().orEmpty()
                val invokeIndex = match.instructionMatches.firstOrNull()?.index ?: return@mapNotNull null
                caller.gateBeforeIndex(invokeIndex, code)
            }
    }.distinctBy { "${it.definingClass}->${it.name}" }
    return delegatedGates.singleOrNull()
        ?: refuse("expected one check before building \"$BOTTOM_TABS_CONTAINER\", found ${delegatedGates.size}")
}

private fun MethodControlFlow.falseWayAvoids(call: Int, load: Int): Boolean {
    val falseWay = normal[call + 2].filter { it != call + 3 }
    if (falseWay.isEmpty()) return false
    val seen = BooleanArray(instructions.size)
    val queue = ArrayDeque(falseWay)
    while (queue.isNotEmpty()) {
        val at = queue.removeFirst()
        if (at == call || seen[at]) continue
        if (at == load) return false
        seen[at] = true
        queue.addAll(normal[at])
        queue.addAll(exceptional[at])
    }
    return true
}

private fun Method.readsTriState() = implementation?.instructions?.any { instruction ->
    val called = calledMethod(instruction)
    called != null && called.definingClass == FB_SHARED_PREFERENCES && called.returnType == TRI_STATE
} == true

private fun Method.asksTriState(owner: ClassDef): Boolean = readsTriState() || implementation?.instructions?.any { instruction ->
    val called = calledMethod(instruction) ?: return@any false
    called.definingClass == owner.type && owner.methods.any {
        it.name == called.name && MethodUtil.methodSignaturesMatch(it, called) && it.readsTriState()
    }
} == true

private fun barAtBottomCheck(gate: Method, gateClass: ClassDef): Int {
    val code = gate.implementation?.instructions?.toList() ?: refuse("${gate.definingClass}->${gate.name} has no body")
    val checks = code.indices.filter { index ->
        val called = calledMethod(code[index]) ?: return@filter false
        called.definingClass == gate.definingClass && called.takesOnlyActivity() &&
            gateClass.methods.any { it.name == called.name && it.takesOnlyActivity() && it.asksTriState(gateClass) }
    }
    val call = checks.singleOrNull()
        ?: refuse("${gate.definingClass}->${gate.name} asks where the tab bar goes ${checks.size} times, expected once")
    testedResult(code, call)
        ?: refuse("${gate.definingClass}->${gate.name} doesn't leave right after the tab bar's position check answers no")
    return call + 3
}

private fun MutableMethod.slideAwayAfterBarCheck(at: Int) {
    val next = implementation!!.instructions[at] as BuilderInstruction
    if (next.location.labels.isNotEmpty()) refuse("$definingClass->$name has a jump past its tab bar position check")
    val register = freeLocalsAt(at, 1, highest = 255).single()
    addInstructions(
        at,
        """
            invoke-static { }, $STAYS_PUT
            move-result v$register
            if-eqz v$register, :ask
            const/16 v$register, 0x0
            return v$register
            :ask
            invoke-static { }, $SLIDES_AWAY
            move-result v$register
            if-eqz v$register, :facebook
            return v$register
        """.trimIndent(),
        ExternalLabel("facebook", getInstruction(at)),
    )
}

private fun keptBarPadding(holders: List<ClassDef>, gate: MethodReference): Pair<Method, Int> {
    val sites = holders.flatMap { holder ->
        holder.methods.filter { method -> method.implementation?.instructions?.any { loadsString(it, PAGER_INIT) } == true }
            .flatMap { method ->
                val code = method.implementation!!.instructions.toList()
                val asksGate = code.any { instruction ->
                    calledMethod(instruction)?.let {
                        it.definingClass == gate.definingClass && it.name == gate.name && it.takesOnlyActivity()
                    } == true
                }
                code.indices.filter { at ->
                    asksGate && calledMethod(code[at])?.toString() == SET_PADDING && code[at].opcode == Opcode.INVOKE_VIRTUAL &&
                        code.getOrNull(at - 1)?.opcode == Opcode.MOVE_RESULT &&
                        (code[at - 1] as OneRegisterInstruction).registerA == (code[at] as FiveRegisterInstruction).registerG &&
                        calledMethod(code[at - 2])?.let { height ->
                            height.definingClass == gate.definingClass && height.returnType == "I" &&
                                height.parameterTypes.map(CharSequence::toString) == listOf(ACTIVITY)
                        } == true
                }.map { method to it }
            }
    }
    return sites.singleOrNull()
        ?: refuse("expected one setPadding by the tab bar's height in \"$PAGER_INIT\", found ${sites.size}")
}

private fun MutableMethod.padsPagerForKeptBar(at: Int) {
    val call = getInstruction<FiveRegisterInstruction>(at)
    replaceInstruction(
        at,
        "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE}, v${call.registerF}, v${call.registerG} }, $PADS_PAGER",
    )
}

private fun barsShowStep(controllers: List<ClassDef>): Method {
    val steps = controllers.flatMap { controller ->
        val scrolls = controller.methods.filter { method ->
            method.implementation?.instructions?.any { loadsString(it, CONTROLLER_SCROLL) } == true
        }
        val helpers = scrolls.flatMap { scroll -> scroll.implementation!!.instructions.mapNotNull(::calledMethod) }
            .filter { it.definingClass == controller.type }
            .mapNotNull { called ->
                controller.methods.firstOrNull { it.name == called.name && MethodUtil.methodSignaturesMatch(it, called) }
            }
            .filter { it.implementation != null }
        (scrolls + helpers).distinctBy { "${it.name}${it.parameterTypes}${it.returnType}" }
            .flatMap { scroll ->
                val code = scroll.implementation!!.instructions.toList()
                val from = code.indexOfFirst { loadsString(it, SHOW_BARS) }
                if (from < 0) emptyList() else code.drop(from).mapNotNull(::calledMethod).filter { called ->
                    called.definingClass == controller.type && called.returnType == "V" &&
                        called.parameterTypes.map(CharSequence::toString) == listOf("I", "Z", "Ljava/util/List;")
                }.mapNotNull { called ->
                    controller.methods.firstOrNull { it.name == called.name && MethodUtil.methodSignaturesMatch(it, called) }
                }
            }
    }.distinctBy { "${it.definingClass}->${it.name}" }
    return steps.singleOrNull()
        ?: refuse("expected one step bringing bars back after \"$SHOW_BARS\", found ${steps.size}")
}

private fun scrollContent(controller: ClassDef, classOf: (String) -> ClassDef?): Pair<FieldReference, FieldReference> {
    val snaps = controller.methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.implementation?.instructions?.any { loadsString(it, SNAP_SHOWN) } == true
    }
    val pairs = snaps.flatMap { snap ->
        val code = snap.implementation!!.instructions.toList()
        val self = snap.implementation!!.registerCount - snap.parameterTypes.sumOf { parameterSize(it.toString()) } - 1
        code.indices.mapNotNull { at ->
            val holder = code[at].takeIf { it.opcode == Opcode.IGET_OBJECT } as? TwoRegisterInstruction ?: return@mapNotNull null
            if (holder.registerB != self) return@mapNotNull null
            val view = (at + 1..minOf(at + 4, code.lastIndex)).firstOrNull { next ->
                val read = code[next].takeIf { it.opcode == Opcode.IGET_OBJECT } as? TwoRegisterInstruction
                read != null && read.registerB == holder.registerA &&
                    ((read as ReferenceInstruction).reference as FieldReference).type == VIEW
            } ?: return@mapNotNull null
            val viewRegister = (code[view] as TwoRegisterInstruction).registerA
            val tested = code.getOrNull(view + 1)?.takeIf { it.opcode == Opcode.INSTANCE_OF } as? TwoRegisterInstruction
            if (tested == null || tested.registerB != viewRegister ||
                ((tested as ReferenceInstruction).reference as TypeReference).type != RECYCLER_VIEW
            ) return@mapNotNull null
            ((code[at] as ReferenceInstruction).reference as FieldReference) to
                ((code[view] as ReferenceInstruction).reference as FieldReference)
        }
    }.distinctBy { (manager, content) -> "$manager $content" }
    if (pairs.isNotEmpty()) {
        return pairs.singleOrNull()
            ?: refuse("expected one scroll view in ${controller.type}'s \"$SNAP_SHOWN\", found ${pairs.size}")
    }
    val managed = snaps.filter { snap ->
        snap.implementation!!.instructions.any {
            it.opcode == Opcode.INSTANCE_OF && ((it as ReferenceInstruction).reference as TypeReference).type == RECYCLER_VIEW
        }
    }.flatMap { snap ->
        val code = snap.implementation!!.instructions.toList()
        val self = snap.implementation!!.registerCount - snap.parameterTypes.sumOf { parameterSize(it.toString()) } - 1
        code.indices.mapNotNull { at ->
            val holder = code[at].takeIf { it.opcode == Opcode.IGET_OBJECT } as? TwoRegisterInstruction ?: return@mapNotNull null
            val test = code.getOrNull(at + 1)
            if (holder.registerB != self || (test?.opcode != Opcode.IF_NEZ && test?.opcode != Opcode.IF_EQZ) ||
                (test as OneRegisterInstruction).registerA != holder.registerA
            ) return@mapNotNull null
            val manager = (code[at] as ReferenceInstruction).reference as FieldReference
            val owner = classOf(manager.type) ?: return@mapNotNull null
            val views = owner.methods.filter { method ->
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.implementation?.instructions?.any { loadsString(it, RELOAD_CONTENT) } == true
            }.flatMap { reload ->
                val ownSelf = reload.implementation!!.registerCount - reload.parameterTypes.sumOf { parameterSize(it.toString()) } - 1
                reload.implementation!!.instructions.mapNotNull { instruction ->
                    if (instruction.opcode != Opcode.IGET_OBJECT || (instruction as TwoRegisterInstruction).registerB != ownSelf) {
                        return@mapNotNull null
                    }
                    ((instruction as ReferenceInstruction).reference as FieldReference)
                        .takeIf { it.definingClass == owner.type && it.type == VIEW }
                }
            }.distinctBy { it.toString() }
            views.singleOrNull()?.let { manager to it }
        }
    }.distinctBy { (manager, content) -> "$manager $content" }
    return managed.singleOrNull()
        ?: refuse("expected one scroll view in ${controller.type}'s \"$SNAP_SHOWN\" or manager reload, found ${managed.size}")
}

private fun MutableMethod.showsBarsAtTop(manager: FieldReference, content: FieldReference) {
    val self = implementation!!.registerCount - parameterTypes.sumOf { parameterSize(it.toString()) } - 1
    val distance = parameterRegisters(this).single { (type) -> type == "I" }.second
    if (self > 255 || distance > 255) refuse("$definingClass->$name keeps this or distance past v255")
    val first = implementation!!.instructions[0] as BuilderInstruction
    if (first.location.labels.isNotEmpty()) refuse("$definingClass->$name has a jump back to its start")
    val (view, moved) = freeLocalsAt(0, 2, highest = 15)
    addInstructions(
        0,
        """
            move-object/from16 v$view, v$self
            iget-object v$view, v$view, $manager
            if-eqz v$view, :ask
            iget-object v$view, v$view, $content
            :ask
            move/from16 v$moved, v$distance
            invoke-static { v$view, v$moved }, $SHOWN_AT_TOP
            move-result v$moved
            move/from16 v$distance, v$moved
        """.trimIndent(),
    )
}

private fun openingNudge(holders: List<ClassDef>): Pair<Method, Int> {
    val runs = holders.flatMap { holder ->
        holder.methods.filter { method ->
            method.name == "run" && method.returnType == "V" && method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.any { loadsString(it, COMPOSER_NUDGE) } == true
        }
    }
    val run = runs.singleOrNull()
        ?: refuse("expected one run of nudge \"$COMPOSER_NUDGE\", found ${runs.size}")
    val code = run.implementation!!.instructions.toList()
    val cleared = code.indexOfFirst {
        it.opcode == Opcode.IPUT_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).type == RUNNABLE
    }
    val nulled = code.getOrNull(cleared - 1)?.takeIf { it.opcode == Opcode.CONST_4 } as? OneRegisterInstruction
    if (cleared < 0 || nulled == null || nulled.registerA != (code[cleared] as TwoRegisterInstruction).registerA ||
        (code[cleared - 1] as NarrowLiteralInstruction).narrowLiteral != 0
    ) refuse("${run.definingClass}->run doesn't start by clearing its pending task")
    return run to cleared + 1
}

private fun MutableMethod.skipsNudge(at: Int) {
    val next = implementation!!.instructions[at] as BuilderInstruction
    if (next.location.labels.isNotEmpty()) refuse("$definingClass->$name has a jump past clearing its pending task")
    val register = freeLocalsAt(at, 1, highest = 255).single()
    addInstructions(
        at,
        """
            invoke-static { }, $SKIPS_OPENING_NUDGE
            move-result v$register
            if-eqz v$register, :nudge
            return-void
        """.trimIndent(),
        ExternalLabel("nudge", getInstruction(at)),
    )
}

// ------------------------------------------------------------------ CFG & Register Liveness

private fun Instruction.namedRegisters(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

private fun Method.freeLocalsAt(index: Int, count: Int, highest: Int): List<Int> {
    val paramWords = parameterTypes.sumOf { parameterSize(it.toString()) } +
        (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1)
    val localLimit = implementation!!.registerCount - paramWords - 1
    val live = liveRegistersInto(index)
    val free = (0..minOf(highest, localLimit)).filter { it !in live }.take(count)
    if (free.size < count) {
        refuse("$definingClass->$name has fewer than $count free local registers (<= v$highest) at $index")
    }
    return free
}

private fun Method.liveRegistersInto(index: Int): Set<Int> {
    val flow = MethodControlFlow.of(this)
    val instructions = flow.instructions
    val count = instructions.size
    val use = Array(count) { BitSet() }
    val def = Array(count) { BitSet() }
    for (i in 0 until count) {
        val instruction = instructions[i]
        val opcode = instruction.opcode
        val name = opcode.name.lowercase()
        val wide = "wide" in name || "long" in name || "double" in name
        val twoAddress = name.endsWith("/2addr") || name.endsWith("_2addr")
        val plainWrite = opcode.setsRegister() && !twoAddress && opcode != Opcode.CHECK_CAST
        instruction.namedRegisters().forEachIndexed { position, register ->
            if (position == 0 && opcode.setsRegister()) {
                def[i].set(register)
                if (opcode.setsWideRegister()) def[i].set(register + 1)
                if (plainWrite) return@forEachIndexed
            }
            use[i].set(register)
            if (wide) use[i].set(register + 1)
        }
    }
    val liveIn = Array(count) { BitSet() }
    var changed = true
    while (changed) {
        changed = false
        for (i in count - 1 downTo 0) {
            val live = BitSet()
            flow.normal[i].forEach { live.or(liveIn[it]) }
            live.andNot(def[i])
            flow.exceptional[i].forEach { live.or(liveIn[it]) }
            live.or(use[i])
            if (live != liveIn[i]) {
                liveIn[i] = live
                changed = true
            }
        }
    }
    val bits = liveIn[index]
    val result = mutableSetOf<Int>()
    var r = bits.nextSetBit(0)
    while (r >= 0) {
        result += r
        r = bits.nextSetBit(r + 1)
    }
    return result
}

private class MethodControlFlow(
    val instructions: List<Instruction>,
    val normal: Array<List<Int>>,
    val exceptional: Array<List<Int>>,
) {
    companion object {
        private val payloadOpcodes = setOf(
            Opcode.PACKED_SWITCH_PAYLOAD,
            Opcode.SPARSE_SWITCH_PAYLOAD,
            Opcode.ARRAY_PAYLOAD,
        )
        private val switchOpcodes = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH)

        fun of(method: Method): MethodControlFlow {
            val implementation = requireNotNull(method.implementation) { "Method has no implementation: $method" }
            val instructions = implementation.instructions.toList()
            val count = instructions.size
            val address = IntArray(count + 1)
            val indexAt = HashMap<Int, Int>(count * 2)
            for (index in 0 until count) {
                indexAt[address[index]] = index
                address[index + 1] = address[index] + instructions[index].codeUnits
            }
            fun target(from: Int, offset: Int): Int = indexAt[address[from] + offset]
                ?: throw PatchException("A branch at instruction $from of $method lands between instructions.")

            val normal = Array(count) { mutableListOf<Int>() }
            for (index in 0 until count) {
                val instruction = instructions[index]
                val opcode = instruction.opcode
                val out = normal[index]
                when {
                    opcode in payloadOpcodes -> {}
                    opcode in switchOpcodes -> {
                        val payload = instructions[target(index, (instruction as OffsetInstruction).codeOffset)]
                            as SwitchPayload
                        payload.switchElements.forEach { out += target(index, it.offset) }
                        if (index + 1 < count) out += index + 1
                    }
                    opcode == Opcode.FILL_ARRAY_DATA -> if (index + 1 < count) out += index + 1
                    instruction is OffsetInstruction -> {
                        out += target(index, instruction.codeOffset)
                        if (opcode.canContinue() && index + 1 < count) out += index + 1
                    }
                    opcode.canContinue() -> if (index + 1 < count) out += index + 1
                }
            }
            val exceptional = Array(count) { mutableListOf<Int>() }
            implementation.tryBlocks.forEach { tryBlock ->
                val start = tryBlock.startCodeAddress
                val end = start + tryBlock.codeUnitCount
                val handlers = tryBlock.exceptionHandlers.map { handler ->
                    indexAt[handler.handlerCodeAddress]
                        ?: throw PatchException("A handler of $method starts between instructions.")
                }
                for (index in 0 until count) {
                    if (address[index] >= start && address[index] < end) exceptional[index] += handlers
                }
            }
            return MethodControlFlow(instructions, Array(count) { normal[it] }, Array(count) { exceptional[it] })
        }
    }
}
