package app.morphe.patches.maps

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

// C5 head unit patches (ported from ojapp tools/morphe-ojapp-patches, plans 048 and 069).
private val c5Logger = Logger.getLogger("app.morphe.patches.maps.C5Patches")
private const val DENSITY_CLASS = "Lapp/morphe/extension/maps/patches/DensityOverridePatch;"
private const val GUIDE_TAP = "Lapp/morphe/extension/maps/patches/GuideTapPatch;->onUpdate(Ljava/lang/Object;)V"
private const val NAVINFO_ANCHOR =
    "NavigationInfoProviderService.AggregatedNavigationStateMonitorListener.onNavigationStateChanged"
private const val MAPS_ACTIVITY = "Lcom/google/android/maps/MapsActivity;"
private const val ATTACH = "attachBaseContext"
private const val CONTEXT = "Landroid/content/Context;"

private fun Instruction.method() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.regA() = (this as? OneRegisterInstruction)?.registerA
private fun Instruction.invokeRegs(): List<Int> = (this as? FiveRegisterInstruction)?.let {
    listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount)
} ?: emptyList()
private fun c5Require(value: Boolean, reason: String) {
    if (!value) throw PatchException("C5 patch: $reason")
}

@Suppress("unused")
val densityOverridePatch = bytecodePatch(
    name = "Density override",
    description = "Draws Maps at a fixed density (240 dpi on the 160 dpi C5 head unit, like the car's JStore build).",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(googleMapsMicroGPatch)

    val dpi by intOption(
        key = "dpi",
        default = 240,
        title = "Density (dpi)",
        description = "Density Maps is drawn at.",
        required = true,
    ) { it != null && it in 80..640 }

    execute {
        val value = dpi!!
        mutableClassDefBy(DENSITY_CLASS).methods.single { it.name == "getDpi" }
            .addInstructions(0, "const/16 v0, $value\nreturn v0")

        // The first class above MapsActivity that declares attachBaseContext (the shared Maps base Activity).
        var type = classDefBy(MAPS_ACTIVITY).superclass
        while (type != null) {
            val classDef = classDefByOrNull(type) ?: break
            if (classDef.methods.any { it.name == ATTACH && it.parameterTypes == listOf(CONTEXT) && it.returnType == "V" }) break
            type = classDef.superclass
        }
        c5Require(type != null && classDefByOrNull(type) != null, "no attachBaseContext above $MAPS_ACTIVITY")
        val hook = mutableClassDefBy(type!!).methods.single {
            it.name == ATTACH && it.parameterTypes == listOf(CONTEXT) && it.returnType == "V"
        }
        val code = hook.implementation!!.instructions.toList()
        val supers = code.indices.filter {
            code[it].opcode == Opcode.INVOKE_SUPER && code[it].method()?.name == ATTACH &&
                code[it].method()?.parameterTypes == listOf(CONTEXT)
        }
        c5Require(supers.size == 1, "expected one super.attachBaseContext in $type, found ${supers.size}")
        val reg = code[supers[0]].invokeRegs()[1]
        hook.addInstructions(supers[0], """
            invoke-static/range {v$reg .. v$reg}, $DENSITY_CLASS->wrap($CONTEXT)$CONTEXT
            move-result-object v$reg
        """.trimIndent())
        c5Logger.info("Density $value dpi: hook $type.attachBaseContext")
    }
}

@Suppress("unused")
val guideTapPatch = bytecodePatch(
    name = "Navigation info to C5 App",
    description = "Builds Maps' navinfo feed on every navigation and broadcasts it to app.ojapp (steps, maneuvers, lanes).",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(googleMapsMicroGPatch) // GuideTapPatch needs Utils.getContext(), set by injectExtensionContext()

    execute { patchGuideTap() }
}

private fun BytecodePatchContext.patchGuideTap() {
    // Listener: Maps' navinfo feed (built for Fitbit) runs only while a consumer channel is open.
    val listener = uniqueMapsHook(Fingerprint(strings = listOf(NAVINFO_ANCHOR)), "navinfo listener")!!
    val l = listener.implementation!!.instructions.toList()
    val anchor = l.indexOfFirst {
        (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((it as ReferenceInstruction).reference as StringReference).string == NAVINFO_ANCHOR
    }
    c5Require(anchor >= 0, "navinfo anchor const-string")

    // 1) channel gate: check-cast vA, Owner; iget-object vB, vA, Owner->f; iget-object vC, vB, ->x:Object;
    //    invoke-interface {vC} ConcurrentMap.isEmpty(); move-result vD  -> force vD = 0
    val gate = (anchor + 3 until l.size - 1).firstOrNull { i ->
        l[i].opcode == Opcode.INVOKE_INTERFACE && l[i].method()?.toString() == "Ljava/util/concurrent/ConcurrentMap;->isEmpty()Z"
    } ?: throw PatchException("C5 patch: channel gate not found after the anchor")
    val cast = l[gate - 3]
    val ownerType = (cast as? ReferenceInstruction)?.reference?.toString()
    c5Require(cast.opcode == Opcode.CHECK_CAST && l[gate - 2].opcode == Opcode.IGET_OBJECT &&
        l[gate - 2].fieldRef()?.definingClass == ownerType && (l[gate - 2] as TwoRegisterInstruction).registerB == cast.regA() &&
        l[gate - 1].opcode == Opcode.IGET_OBJECT && l[gate - 1].fieldRef()?.type == "Ljava/lang/Object;" &&
        (l[gate - 1] as TwoRegisterInstruction).registerB == l[gate - 2].regA() &&
        l[gate].invokeRegs() == listOf(l[gate - 1].regA()) && l[gate + 1].opcode == Opcode.MOVE_RESULT,
        "channel gate shape")
    val gateReg = l[gate + 1].regA()!!

    // 2) the NavInfo message right before it is serialized for the channels -> GuideTapPatch
    val message = (anchor + 1 until l.size - 1).firstOrNull { j ->
        l[j].opcode == Opcode.CHECK_CAST && l[j + 1].opcode == Opcode.INVOKE_VIRTUAL &&
            l[j + 1].method()?.name == "toByteString" && l[j + 1].invokeRegs() == listOf(l[j].regA())
    } ?: throw PatchException("C5 patch: navinfo message serialization not found")
    val msgReg = l[message].regA()!!

    // 3) owner: register the state listener at the start of the session-start method (normally behind a server flag).
    //    iget-object vR, p0, Owner->ab:AtomicBoolean; ... compareAndSet {vR,..}; move-result; if-eqz;
    //    iget-object hub; iget-object lst; iget-object exe:Executor; invoke-virtual {hub, lst, exe} add(L..;Executor)V
    val owner = mutableClassDefBy(ownerType!!)
    data class Register(val ab: FieldReference, val hub: FieldReference, val lst: FieldReference,
                        val exe: FieldReference, val add: MethodReference)
    fun registerIn(code: List<Instruction>): Register? {
        for (k in code.indices) {
            if (k < 1 || k + 6 >= code.size) continue
            val cas = code[k]
            if (cas.opcode != Opcode.INVOKE_VIRTUAL ||
                cas.method()?.toString() != "Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z") continue
            val ab = (maxOf(0, k - 7) until k).reversed().map { code[it] }.firstOrNull {
                it.opcode == Opcode.IGET_OBJECT && it.regA() == cas.invokeRegs()[0] &&
                    it.fieldRef()?.type == "Ljava/util/concurrent/atomic/AtomicBoolean;"
            }?.fieldRef() ?: continue
            val add = code[k + 6].method()
            if (code[k + 1].opcode != Opcode.MOVE_RESULT || code[k + 2].opcode != Opcode.IF_EQZ ||
                (3..5).any { code[k + it].opcode != Opcode.IGET_OBJECT } ||
                code[k + 5].fieldRef()?.type != "Ljava/util/concurrent/Executor;" ||
                code[k + 6].opcode != Opcode.INVOKE_VIRTUAL || add == null || add.returnType != "V" ||
                add.parameterTypes.size != 2 || add.parameterTypes[1] != "Ljava/util/concurrent/Executor;") continue
            return Register(ab, code[k + 3].fieldRef()!!, code[k + 4].fieldRef()!!, code[k + 5].fieldRef()!!, add)
        }
        return null
    }
    val candidates = owner.methods.filter {
        AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.FINAL.isSet(it.accessFlags) &&
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.parameterTypes.size == 1 &&
            it.implementation?.let { impl -> registerIn(impl.instructions.toList()) } != null
    }
    c5Require(candidates.size == 1, "owner register methods in $ownerType: ${candidates.size}")
    val start = candidates[0]
    val r = registerIn(start.implementation!!.instructions.toList())!!
    c5Require(listOf(r.ab, r.hub, r.lst, r.exe).all { it.definingClass == ownerType }, "owner fields not on $ownerType")
    c5Require(start.implementation!!.registerCount - 2 >= 4, "owner method needs >= 4 locals")

    // Edits, after every check. Listener: higher index first so the lower one does not shift.
    val gateEdit = { listener.addInstruction(gate + 2, "const/16 v$gateReg, 0x0") }
    val tapEdit = { listener.addInstruction(message + 1, "invoke-static/range {v$msgReg .. v$msgReg}, $GUIDE_TAP") }
    if (gate + 2 > message + 1) { gateEdit(); tapEdit() } else { tapEdit(); gateEdit() }
    start.addInstructionsWithLabels(0, """
        move-object/from16 v0, p0
        iget-object v1, v0, ${r.ab}
        const/4 v2, 0x0
        const/4 v3, 0x1
        invoke-virtual {v1, v2, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z
        move-result v1
        if-eqz v1, :guide_subscribed
        iget-object v1, v0, ${r.hub}
        iget-object v2, v0, ${r.lst}
        iget-object v3, v0, ${r.exe}
        invoke-virtual {v1, v2, v3}, ${r.add}
        :guide_subscribed
        nop
    """.trimIndent())
    c5Logger.info("GuideTap: listener $listener, owner $ownerType, subscribe ${r.add} in $start")
}
