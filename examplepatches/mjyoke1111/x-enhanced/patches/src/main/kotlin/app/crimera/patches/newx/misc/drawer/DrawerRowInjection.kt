package app.crimera.patches.newx.misc.drawer

import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.ApkScoped
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.newx.misc.inlineactions.controlFlowEdges
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22x
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

import java.util.BitSet

private const val FUNCTION0_DESCRIPTOR = "Lkotlin/jvm/functions/Function0;"
private const val OBJECT_DESCRIPTOR = "Ljava/lang/Object;"
private const val STRING_DESCRIPTOR = "Ljava/lang/String;"

/** Where an injected drawer row reads its icon: an app icon field or a static icon accessor. */
internal sealed interface DrawerRowIcon {
    val type: String

    data class Field(val reference: FieldReference) : DrawerRowIcon {
        override val type: String get() = reference.type
    }

    data class Accessor(val getter: MethodReference) : DrawerRowIcon {
        override val type: String get() = getter.returnType
    }
}

/** Title provider, icon and click of one row emitted by a patch. */
internal data class DrawerRowContent(
    val icon: DrawerRowIcon,
    val titleDescriptor: String,
    val clickDescriptor: String,
)

/** One icon-gated row block: its rows emit only when the anchor call's icon is [gateIcon]. */
internal data class IconGatedRowBlock(
    val gateIcon: FieldReference,
    val rows: List<DrawerRowContent>,
    val labelPrefix: String,
)

private class DrawerRowInjectionState {
    private var model: DrawerItemModel? = null
    private val blocks = mutableListOf<IconGatedRowBlock>()

    fun reset() = synchronized(this) {
        // DrawerItemModel is read-only metadata per APK (`ApkScoped`), so retain a cached model.
        blocks.clear()
    }

    fun drawerItemModel(): DrawerItemModel = synchronized(this) {
        model ?: requireDrawerItemModel().also { model = it }
    }

    fun register(block: IconGatedRowBlock) = synchronized(this) {
        blocks += block
    }

    fun snapshot(): Pair<DrawerItemModel?, List<IconGatedRowBlock>> = synchronized(this) {
        model to blocks.toList()
    }
}

private val drawerRowInjectionStates = ApkScoped(::DrawerRowInjectionState)

internal fun resolvedDrawerItemModel(): DrawerItemModel =
    drawerRowInjectionStates.get().drawerItemModel()

internal fun resolveDrawerAnchorIconType(model: DrawerItemModel): String {
    val iconTypes =
        model.anchorRowCalls.map { call ->
            requireExactlyOne(
                "NewX drawer anchor icon parameter in ${call.renderer}",
                call.renderer.parameterTypes.map(CharSequence::toString)
                    .filter { it.startsWith("Lcom/x/icons/") },
            )
        }.distinct()
    return requireExactlyOne("NewX drawer anchor icon type", iconTypes)
}

internal fun registerDrawerRowBlock(block: IconGatedRowBlock) {
    drawerRowInjectionStates.get().register(block)
}

/**
 * Shared coordinator for icon-gated drawer rows injected after native drawer items.
 * Multiple patches (e.g. Customize drawer items, Bookmark folders) register their row blocks
 * independently; this patch resolves [DrawerItemModel] once and emits all blocks in a single
 * non-conflicting hook per anchor call during finalize.
 */
internal val newXDrawerRowInjectionPatch =
    patch(default = false) {
        execute {
            val state = drawerRowInjectionStates.get()
            state.reset()
            state.drawerItemModel()
        }

        finalize {
            val (model, blocks) = drawerRowInjectionStates.get().snapshot()
            if (model == null || blocks.isEmpty()) return@finalize

            // Merge blocks that share the same gateIcon so their rows emit sequentially under one gate.
            val mergedBlocks =
                blocks.groupBy { it.gateIcon.toString() }.values.map { group ->
                    IconGatedRowBlock(
                        gateIcon = group.first().gateIcon,
                        rows = group.flatMap { it.rows },
                        labelPrefix = group.first().labelPrefix,
                    )
                }

            model.anchorRowCalls.groupBy { it.method.toSmaliDescriptor() }.values.forEachIndexed { methodIndex, calls ->
                val method = requireExactlyOne("NewX drawer anchor method", calls.map { it.method }.distinct()).mutableMethod()
                calls.sortedByDescending { it.rendererCallOrdinal }.forEach { call ->
                    val suffix = "${methodIndex}_${call.rendererCallOrdinal}"
                    method.injectIconGatedDrawerRows(
                        call,
                        mergedBlocks.map { block ->
                            block.copy(labelPrefix = "${block.labelPrefix}_$suffix")
                        },
                    )
                }
            }
        }
    }

private fun MethodReference.toSmaliDescriptor(): String =
    "${definingClass}->${name}(${parameterTypes.joinToString("")})${returnType}"

/**
 * ITEM-MODEL ROWS: the anchor call renders every item of a list, so the emitted rows must be
 * gated to one item. Each block compares the anchor call's icon argument with its item's static
 * icon (identity: icons are singletons in the icon class), which the model proved to belong to
 * exactly one item.
 *
 * All blocks share one hook, and each block's gate is evaluated on the untouched icon register.
 * A block that emits its rows jumps past the remaining gates to the original call, so a later
 * block never runs after an earlier block has overwritten the icon register. Each row skips on a
 * null title, like the title-row path, and exits to the original call on the block's final row.
 */
internal fun MutableMethod.injectIconGatedDrawerRows(call: DrawerItemRowCall, blocks: List<IconGatedRowBlock>) {
    if (blocks.isEmpty() || blocks.any { it.rows.isEmpty() }) {
        throw PatchException("NewX drawer gated row block has no rows")
    }
    val renderer = call.renderer
    val callIndex = currentIndexOf(call)
    val anchor =
        instructions[callIndex] as? Instruction3rc
            ?: throw PatchException("NewX drawer anchor row call is not a range invoke: $this @ $callIndex")
    val parameters = renderer.parameterTypes.map(CharSequence::toString)
    val titleIndex = parameters.indexOf(STRING_DESCRIPTOR)
    val clickIndex = parameters.indexOf(FUNCTION0_DESCRIPTOR)
    val iconIndex = parameters.indexOfFirst { it.startsWith("Lcom/x/icons/") }
    if (!renderer.isSnapshotRowRenderer() || anchor.registerCount != parameters.size) {
        throw PatchException("NewX drawer anchor row renderer has an unexpected shape: $renderer")
    }
    val startRegister = anchor.startRegister
    val endRegister = startRegister + anchor.registerCount - 1
    if (endRegister > 255) {
        throw PatchException("NewX drawer anchor row registers are outside v0..v255: v$startRegister..v$endRegister")
    }
    val iconType = parameters[iconIndex]
    blocks.forEach { block ->
        if (block.gateIcon.type != iconType) {
            throw PatchException("NewX drawer gate icon type changed: renderer=$iconType, gate=${block.gateIcon}")
        }
        block.rows.forEach { row ->
            if (row.icon.type != iconType) {
                throw PatchException("NewX drawer icon type changed: renderer=$iconType, icon=${row.icon}")
            }
        }
    }
    if (callIndex + 1 >= instructions.size) {
        throw PatchException("NewX drawer anchor row has no continuation: $this")
    }

    val window = (startRegister..endRegister).toList()
    val titleRegister = startRegister + titleIndex
    val iconRegister = startRegister + iconIndex
    val clickRegister = startRegister + clickIndex
    // The gated rows overwrite the anchor's title, icon and click slots, and every block exits to the
    // original call. Fail closed if the original code reads any of those slots after the anchor.
    requireRegistersDeadAt(
        index = callIndex + 1,
        registers = listOf(titleRegister, iconRegister, clickRegister),
        label = "NewX drawer gated rows",
    )
    val lastBlock = blocks.lastIndex
    fun gateLabel(blockIndex: Int) = "${blocks[blockIndex].labelPrefix}_gate"
    insertHook(
        index = callIndex + 1,
        // The rows reuse the anchor's register window, so scratch registers must avoid it.
        excludedRegisters = window,
        // A branch that skipped the anchor call has no valid window; keep it on the original code.
        relocateBranchTargets = false,
    ) {
        // if-ne is format 22t: both operands must be four-bit registers.
        val gateRegister = scratchRegister(RegisterLimit.FOUR_BIT)
        val comparedIcon =
            if (iconRegister <= 15) {
                iconRegister
            } else {
                scratchRegister(RegisterLimit.FOUR_BIT).also { move(it, iconRegister, OBJECT_DESCRIPTOR) }
            }
        blocks.forEachIndexed { blockIndex, block ->
            if (blockIndex > 0) label(gateLabel(blockIndex))
            // A failed gate advances to the next block's gate; once a block matches, skipping its
            // final row exits directly to Target.Original so no later gate sees mutated registers.
            val nextGate = if (blockIndex == lastBlock) Target.Original else Target.Local(gateLabel(blockIndex + 1))
            sget(gateRegister, block.gateIcon)
            ifNe(comparedIcon, gateRegister, nextGate)
            block.rows.forEachIndexed { rowIndex, row ->
                if (rowIndex > 0) label("${block.labelPrefix}_${rowIndex - 1}")
                val skip =
                    if (rowIndex == block.rows.lastIndex) Target.Original else Target.Local("${block.labelPrefix}_$rowIndex")
                invokeStatic(methodReference(row.titleDescriptor))
                moveResult(titleRegister, STRING_DESCRIPTOR)
                ifEqz(titleRegister, skip)
                when (val icon = row.icon) {
                    is DrawerRowIcon.Field -> sget(iconRegister, icon.reference)
                    is DrawerRowIcon.Accessor -> {
                        invokeStatic(icon.getter)
                        moveResult(iconRegister, icon.type)
                    }
                }
                invokeStatic(methodReference(row.clickDescriptor))
                moveResult(clickRegister, FUNCTION0_DESCRIPTOR)
                invokeStatic(renderer, *window.toIntArray())
            }
            // The icon register now holds this block's item icon, so later gates must not run.
            if (blockIndex < lastBlock) goto(Target.Original)
        }
    }
}

/**
 * Fails closed unless none of [registers] can be read at [index] before being rewritten on any path.
 * Backward liveness over the method's CFG; exception edges carry pre-instruction state (leaving
 * before any destination write), so a throwing write cannot kill a register read in its handler.
 * A pure write (const, move-result, sget, new-instance, move, iget) kills its destination without
 * reading it.
 */
internal fun MutableMethod.requireRegistersDeadAt(index: Int, registers: List<Int>, label: String) {
    val code = instructions.toList()
    val edges = code.controlFlowEdges(implementation?.tryBlocks.orEmpty())
        ?: throw PatchException("$label: control flow of $this is not analyzable")
    if (code.isEmpty()) return

    var maxReg = (implementation?.registerCount ?: 0) - 1
    for (r in registers) {
        if (r > maxReg) maxReg = r
    }

    if (maxReg < 64) {
        val readMasks = LongArray(code.size)
        val killMasks = LongArray(code.size)
        for (i in code.indices) {
            val insn = code[i]
            val pureDest = insn.pureWriteDestination()
            val isWide = insn.opcode.setsWideRegister()
            if (pureDest == null) {
                var rMask = 0L
                for (r in insn.registersUsed) {
                    if (r < 64) rMask = rMask or (1L shl r)
                }
                readMasks[i] = rMask
            } else {
                var kMask = 1L shl pureDest
                if (isWide && pureDest + 1 < 64) kMask = kMask or (1L shl (pureDest + 1))
                killMasks[i] = kMask
                val source = (insn as? TwoRegisterInstruction)?.registerB
                if (source != null && source < 64) {
                    var rMask = 1L shl source
                    if (isWide && source + 1 < 64 && insn.opcode in WIDE_MOVE_OPCODES) {
                        rMask = rMask or (1L shl (source + 1))
                    }
                    readMasks[i] = rMask
                }
            }
        }

        val liveIn = LongArray(code.size)
        var changed = true
        while (changed) {
            changed = false
            for (current in code.indices.reversed()) {
                var normalOut = 0L
                var exceptionalOut = 0L
                for (edge in edges[current]) {
                    if (edge.exceptional) exceptionalOut = exceptionalOut or liveIn[edge.target]
                    else normalOut = normalOut or liveIn[edge.target]
                }
                val next = readMasks[current] or (normalOut and killMasks[current].inv()) or exceptionalOut
                if (next != liveIn[current]) {
                    liveIn[current] = next
                    changed = true
                }
            }
        }

        val liveAtIndex = if (index in liveIn.indices) liveIn[index] else 0L
        var targetMask = 0L
        for (r in registers) targetMask = targetMask or (1L shl r)
        val liveBits = liveAtIndex and targetMask
        if (liveBits != 0L) {
            val live = registers.filter { (liveBits and (1L shl it)) != 0L }.distinct().sorted()
            throw PatchException(
                "$label overwrites ${live.joinToString { "v$it" }} still read after index $index in $this",
            )
        }
        return
    }

    val bitCount = maxReg + 1
    val readSets = Array(code.size) { BitSet(bitCount) }
    val killSets = Array(code.size) { BitSet(bitCount) }
    for (i in code.indices) {
        val insn = code[i]
        val pureDest = insn.pureWriteDestination()
        val isWide = insn.opcode.setsWideRegister()
        if (pureDest == null) {
            for (r in insn.registersUsed) readSets[i].set(r)
        } else {
            killSets[i].set(pureDest)
            if (isWide) killSets[i].set(pureDest + 1)
            val source = (insn as? TwoRegisterInstruction)?.registerB
            if (source != null) {
                readSets[i].set(source)
                if (isWide && insn.opcode in WIDE_MOVE_OPCODES) readSets[i].set(source + 1)
            }
        }
    }

    val liveIn = Array(code.size) { BitSet(bitCount) }
    val normalOut = BitSet(bitCount)
    val exceptionalOut = BitSet(bitCount)
    val next = BitSet(bitCount)
    var changed = true
    while (changed) {
        changed = false
        for (current in code.indices.reversed()) {
            normalOut.clear()
            exceptionalOut.clear()
            for (edge in edges[current]) {
                if (edge.exceptional) exceptionalOut.or(liveIn[edge.target])
                else normalOut.or(liveIn[edge.target])
            }
            next.clear()
            next.or(normalOut)
            next.andNot(killSets[current])
            next.or(readSets[current])
            next.or(exceptionalOut)
            if (next != liveIn[current]) {
                liveIn[current].clear()
                liveIn[current].or(next)
                changed = true
            }
        }
    }
    val liveAtIndex = if (index in liveIn.indices) liveIn[index] else null
    if (liveAtIndex != null) {
        val live = registers.filter { liveAtIndex.get(it) }.distinct().sorted()
        if (live.isNotEmpty()) {
            throw PatchException(
                "$label overwrites ${live.joinToString { "v$it" }} still read after index $index in $this",
            )
        }
    }
}

private val WIDE_MOVE_OPCODES = setOf(Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16)

private val PURE_WRITE_OPCODES: Set<Opcode> by lazy {
    Opcode.values().filter { op ->
        val name = op.name.uppercase().replace('-', '_').replace('/', '_')
        name.startsWith("CONST") || name.startsWith("SGET") || name.startsWith("IGET") ||
            name == "NEW_INSTANCE" || name.startsWith("MOVE")
    }.toHashSet()
}

/** Destination of an instruction that only writes it: constants, static/instance reads, moves, results. */
private fun Instruction.pureWriteDestination(): Int? {
    if (opcode !in PURE_WRITE_OPCODES) return null
    return when (this) {
        is Instruction22x -> registerA
        is TwoRegisterInstruction -> registerA
        is OneRegisterInstruction -> registerA
        else -> null
    }
}
