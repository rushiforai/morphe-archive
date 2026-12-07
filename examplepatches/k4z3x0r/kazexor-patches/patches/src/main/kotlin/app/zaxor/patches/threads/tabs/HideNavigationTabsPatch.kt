/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.patches.threads.tabs

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.threads.ads.descriptor
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.zaxor.patches.threads.misc.extension.classesNoted
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.holdsNote
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.extension.writeStub
import app.zaxor.patches.threads.misc.settings.EXTENSION_ROOT
import app.zaxor.patches.threads.misc.settings.settingsPatch
import app.zaxor.patches.threads.util.findMutableMethodOf
import app.zaxor.patches.threads.util.getReference
import app.zaxor.patches.threads.util.namedRegisters
import app.zaxor.patches.threads.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Hide navigation tabs"
private const val HIDDEN_TABS = "$EXTENSION_PACKAGE/tabs/HiddenTabs;"
private const val FILTER_HOOK = "$HIDDEN_TABS->filterTabs(Ljava/util/List;)Ljava/util/List;"

private val OBJECT_MOVE_OPCODES = setOf(
    Opcode.MOVE_OBJECT,
    Opcode.MOVE_OBJECT_FROM16,
    Opcode.MOVE_OBJECT_16,
)

@Suppress("unused")
val hideNavigationTabsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides Search, Create (+), Activity (heart), or Messages tabs from Threads' bottom navigation " +
        "bar individually while always keeping Home and Profile visible. Works with both stock and floating tab bar. " +
        "Starts off in Threads X0R settings > Appearance.",
    default = true,
) {
    category("Interface")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideNavigationTabs")

        val tabs = tabBadges()
        val (loopMethod, insertAt, listReg) = findTabListHookSite()

        writeStub(
            HIDDEN_TABS,
            "tabName",
            2,
            """
                instance-of v0, p0, ${tabs.tab}
                if-eqz v0, :none
                check-cast p0, ${tabs.tab}
                invoke-interface { p0 }, ${tabs.tab}->${tabs.idGetter}()${tabs.id}
                move-result-object v0
                if-eqz v0, :none
                iget-object v0, v0, ${tabs.nameField}
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
        )

        mutableClassDefBy(loopMethod.definingClass).findMutableMethodOf(loopMethod).addInstructions(
            insertAt,
            """
                invoke-static/range { v$listReg .. v$listReg }, $FILTER_HOOK
                move-result-object v$listReg
            """,
        )

        enableStatus("hideNavigationTabs")
    }
}

private data class TabListHookSite(
    val method: Method,
    val insertAt: Int,
    val listRegister: Int,
)

/**
 * Structurally locates the bottom bar's tab loop lambda (via [BOTTOM_BAR_TAG] and
 * [BDS_TAB_BAR_BUTTON]) and finds the register holding the tab list right before `List.size()`
 * and `List.get(I)` iterate over it.
 */
private fun BytecodePatchContext.findTabListHookSite(): TabListHookSite {
    val tagged = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        for (method in classDef.methods) {
            val code = method.implementation?.instructions ?: continue
            val hasTag = code.any { ins ->
                (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) &&
                    ins.getReference<StringReference>()?.string == BOTTOM_BAR_TAG
            }
            if (hasTag) tagged += method
        }
    }
    val bar = tagged.distinctBy { it.descriptor() }
        .singleOrPatchException("$PATCH: the bottom bar method naming \"$BOTTOM_BAR_TAG\"")
    if (!AccessFlags.STATIC.isSet(bar.accessFlags)) {
        throw PatchException("$PATCH: bottom bar ${bar.descriptor()} is not static")
    }

    val button = classesNoted(BDS_TAB_BAR_BUTTON)
        .flatMap { it.methods }
        .filter { it.holdsNote(BDS_TAB_BAR_BUTTON) }
        .distinctBy { it.descriptor() }
        .singleOrPatchException("$PATCH: the tab button holding \"$BDS_TAB_BAR_BUTTON\"")
    val buttonDesc = button.descriptor()

    val lambdaTypes = bar.implementation!!.instructions
        .filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { it.getReference<TypeReference>()?.type }
        .distinct()

    val loopMethods = lambdaTypes.mapNotNull { classDefByOrNull(it) }.flatMap { lambda ->
        lambda.methods.filter { method ->
            val insns = method.implementation?.instructions ?: return@filter false
            insns.any { ins ->
                (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    ins.getReference<MethodReference>()?.descriptor() == buttonDesc
            }
        }
    }
    val loop = loopMethods.distinctBy { it.descriptor() }
        .singleOrPatchException("$PATCH: the bottom bar's tab loop lambda")

    val code = loop.implementation!!.instructions.toList()
    val sizeCalls = code.indices.filter { idx ->
        val ref = code[idx].interfaceCall()
        ref != null && ref.definingClass == "Ljava/util/List;" && ref.name == "size" && ref.parameterTypes.isEmpty()
    }
    val sizeIdx = sizeCalls.singleOrPatchException("$PATCH: List.size() in ${loop.descriptor()}")
    val listReg = code[sizeIdx].namedRegisters().firstOrNull()
        ?: throw PatchException("$PATCH: List.size() has no receiver register")
    if (listReg > 255) {
        throw PatchException("$PATCH: tab list register v$listReg exceeds 8-bit move-result-object bound")
    }

    // Find the write defining listReg before sizeIdx: either direct IGET_OBJECT -> listReg
    // or IGET_OBJECT -> tmp followed by MOVE_OBJECT* listReg, tmp.
    val defIdx = (sizeIdx - 1 downTo 0).firstOrNull { idx ->
        val ins = code[idx]
        (ins.opcode == Opcode.IGET_OBJECT || ins.opcode in OBJECT_MOVE_OPCODES) &&
            (ins as TwoRegisterInstruction).registerA == listReg
    } ?: throw PatchException("$PATCH: could not locate definition of tab list register v$listReg before List.size()")

    // Confirm no later instruction requires listReg to hold a subtype narrower than java.util.List.
    for (idx in defIdx + 1 until code.size) {
        val ins = code[idx]
        if (ins.opcode == Opcode.INVOKE_INTERFACE || ins.opcode == Opcode.INVOKE_INTERFACE_RANGE ||
            ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE
        ) {
            val regs = ins.namedRegisters()
            if (regs.isNotEmpty() && regs[0] == listReg) {
                val ref = ins.getReference<MethodReference>()
                if (ref != null && ref.definingClass != "Ljava/util/List;" && ref.definingClass != "Ljava/util/Collection;") {
                    throw PatchException("$PATCH: tab list register v$listReg is invoked as ${ref.definingClass} at $idx")
                }
            }
        }
    }

    return TabListHookSite(loop, defIdx + 1, listReg)
}

private fun Instruction.interfaceCall(): MethodReference? =
    if (opcode == Opcode.INVOKE_INTERFACE || opcode == Opcode.INVOKE_INTERFACE_RANGE) {
        getReference<MethodReference>()
    } else {
        null
    }
