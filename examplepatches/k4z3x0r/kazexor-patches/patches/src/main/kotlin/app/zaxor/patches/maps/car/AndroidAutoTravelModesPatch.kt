package app.zaxor.patches.maps.car

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val CAR_MODES = "Lapp/zaxor/extension/maps/MapsCarModes;"
private const val SESSION_TRACKER_LOG = "SessionAwareNavigationModeTracker.Listener.onNewSession"
private const val CAR_CONNECTED_LOG = "CarConnectionHandler.onCarConnected"

private fun Instruction.carMethodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.carStringRef() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

/**
 * Unified, 100% structural Android Auto travel mode + private car connection patch for Maps 26.47+:
 *  1. Allow any travel mode on Android Auto (driving + two-wheeler without "switch to driving directions")
 *  2. Optional "Always two-wheeler on Android Auto" default for motorcycle head units
 *  3. Skip private Google-only CarConnectionHandler.onCarConnected call that throws SecurityException on re-signed builds
 *
 * All three behaviors are live-toggleable independently in Customization Hub and respect Master Pause.
 * Based on shuili1013/Maps-AA-AnyMode-Morphe (GPL-3.0), structurally ported to 26.47+.
 */
@Suppress("unused")
val androidAutoTravelModesPatch = bytecodePatch(
    name = "Android Auto travel modes & crash guard",
    description = "Allows driving and two-wheeler routes on Android Auto without mode-mismatch errors, adds an " +
        "optional motorcycle (two-wheeler) default switch, and guards re-signed builds against the private " +
        "CarConnectionHandler SecurityException crash. All three options are live-toggleable in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, applicationStartHookPatch)

    execute {
        // 1. Structurally locate SessionAwareNavigationModeTracker.Listener.onNewSession (Lxch;->h on 26.47).
        val trackerHits = mutableListOf<Pair<String, Method>>()
        val carConnHits = mutableListOf<Pair<String, Method>>()
        classDefForEach { c ->
            if (ownExtensionClass(c.type)) return@classDefForEach
            for (m in c.methods) {
                val insns = m.implementation?.instructions ?: continue
                var hasSession = false
                var hasCarConn = false
                for (ins in insns) {
                    val s = ins.carStringRef() ?: continue
                    if (s == SESSION_TRACKER_LOG) hasSession = true
                    if (s == CAR_CONNECTED_LOG) hasCarConn = true
                }
                if (hasSession) trackerHits += c.type to m
                if (hasCarConn && m.parameterTypes.isEmpty() && m.returnType == "V") carConnHits += c.type to m
            }
        }

        val (trackerOwner, trackerRaw) = trackerHits.singleOrNull()
            ?: throw PatchException("Android Auto travel modes: expected 1 onNewSession tracker, found ${trackerHits.size}")
        val tracker = mutableClassDefBy(trackerOwner).methods.single {
            it.name == trackerRaw.name && it.returnType == trackerRaw.returnType &&
                it.parameterTypes == trackerRaw.parameterTypes
        }
        val trackerInsns = tracker.implementation!!.instructions.toList()

        // Find the no-arg enum-returning call right before MOVE_RESULT_OBJECT + IF_EQ (Lbuhi;->g()Lckmg; on 26.47).
        val modeCallIdx = (0 until trackerInsns.size - 2).firstOrNull { i ->
            val ref = trackerInsns[i].carMethodRef() ?: return@firstOrNull false
            ref.parameterTypes.isEmpty() &&
                ref.returnType.startsWith("L") &&
                classDefByOrNull(ref.returnType)?.superclass == "Ljava/lang/Enum;" &&
                trackerInsns[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                (trackerInsns[i + 2].opcode == Opcode.IF_EQ || trackerInsns[i + 2].opcode == Opcode.IF_NE)
        } ?: throw PatchException("Android Auto travel modes: supported-mode getter call not found in $trackerOwner")

        val modeGetterRef = trackerInsns[modeCallIdx].carMethodRef()!!
        val travelEnumType = modeGetterRef.returnType
        val supportedReg = (trackerInsns[modeCallIdx + 1] as OneRegisterInstruction).registerA
        val compare = trackerInsns[modeCallIdx + 2] as TwoRegisterInstruction
        if (compare.registerA != supportedReg && compare.registerB != supportedReg) {
            throw PatchException("Android Auto travel modes: branch does not compare supportedReg v$supportedReg")
        }
        val sessionModeReg = if (compare.registerB == supportedReg) compare.registerA else compare.registerB
        if (supportedReg > 15 || sessionModeReg > 15) {
            throw PatchException("Android Auto travel modes: onNewSession registers out of range (v$supportedReg, v$sessionModeReg)")
        }

        // Hook 1a: onNewSession treats sessionMode as supported when AA_ANY_MODE is enabled.
        tracker.addInstructions(
            modeCallIdx + 2,
            """
                invoke-static { v$supportedReg, v$sessionModeReg }, $CAR_MODES->resolveSessionSupportedMode(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$supportedReg
                check-cast v$supportedReg, $travelEnumType
            """,
        )

        // 2. Locate the travel mode mismatch guard (Ltrw;->h(Lckmg;)Z on 26.47):
        //    only method taking (travelEnumType)Z that calls modeGetterRef.
        val guardHits = mutableListOf<Pair<String, Method>>()
        classDefForEach { c ->
            if (ownExtensionClass(c.type)) return@classDefForEach
            for (m in c.methods) {
                if (m.returnType != "Z" || m.parameterTypes.map(CharSequence::toString) != listOf(travelEnumType)) continue
                val callsGetter = m.implementation?.instructions?.any { ins ->
                    val r = ins.carMethodRef()
                    r?.definingClass == modeGetterRef.definingClass && r.name == modeGetterRef.name && r.returnType == travelEnumType
                } == true
                if (callsGetter) guardHits += c.type to m
            }
        }
        val (guardOwner, guardRaw) = guardHits.singleOrNull()
            ?: throw PatchException("Android Auto travel modes: expected 1 mismatch guard ($travelEnumType)Z, found ${guardHits.size}")
        val guard = mutableClassDefBy(guardOwner).methods.single {
            it.name == guardRaw.name && it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(travelEnumType)
        }
        val guardInsns = guard.implementation!!.instructions.toList()
        val guardReturns = guardInsns.withIndex().filter { it.value.opcode == Opcode.RETURN }.map { it.index }
        if (guardReturns.isEmpty()) {
            throw PatchException("Android Auto travel modes: mismatch guard $guardOwner->${guard.name} has no return instruction")
        }
        for (retIdx in guardReturns.asReversed()) {
            val retReg = (guardInsns[retIdx] as OneRegisterInstruction).registerA
            val invoke = if (retReg <= 15) {
                "invoke-static { v$retReg }, $CAR_MODES->filterMismatchGuard(Z)Z"
            } else {
                "invoke-static/range { v$retReg .. v$retReg }, $CAR_MODES->filterMismatchGuard(Z)Z"
            }
            guard.addInstructionsAtLabel(
                retIdx,
                """
                    $invoke
                    move-result v$retReg
                """,
            )
        }

        // 3. Hook the supported-mode getter itself (Lbuhi;->g()Lckmg;) for optional Always Two-Wheeler toggle.
        val enumCls = classDefBy(travelEnumType)
        val clinitInsns = enumCls.methods.single { it.name == "<clinit>" }.implementation!!.instructions.toList()
        if (clinitInsns.none { it.carStringRef() == "TWO_WHEELER" }) {
            throw PatchException("Android Auto travel modes: TWO_WHEELER missing in $travelEnumType")
        }

        val modeGetter = mutableClassDefBy(modeGetterRef.definingClass).methods.single {
            it.name == modeGetterRef.name && it.parameterTypes.isEmpty() && it.returnType == travelEnumType
        }
        val getterInsns = modeGetter.implementation!!.instructions.toList()
        val returns = getterInsns.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
        if (returns.isEmpty()) throw PatchException("Android Auto travel modes: mode getter has no return-object")
        for (retIdx in returns.asReversed()) {
            val retReg = (getterInsns[retIdx] as OneRegisterInstruction).registerA
            val invoke = if (retReg <= 15) {
                "invoke-static { v$retReg }, $CAR_MODES->overrideSupportedMode(Ljava/lang/Object;)Ljava/lang/Object;"
            } else {
                "invoke-static/range { v$retReg .. v$retReg }, $CAR_MODES->overrideSupportedMode(Ljava/lang/Object;)Ljava/lang/Object;"
            }
            modeGetter.addInstructionsAtLabel(
                retIdx,
                """
                    $invoke
                    move-result-object v$retReg
                    check-cast v$retReg, $travelEnumType
                """,
            )
        }

        // 4. Guard CarConnectionHandler.onCarConnected (Lqaa;->b()V) against re-signed SecurityException.
        val (connOwner, connRaw) = carConnHits.singleOrNull()
            ?: throw PatchException("Android Auto travel modes: expected 1 CarConnectionHandler.onCarConnected, found ${carConnHits.size}")
        val carConn = mutableClassDefBy(connOwner).methods.single {
            it.name == connRaw.name && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        if ((carConn.implementation?.registerCount ?: 0) < 2) {
            throw PatchException("Android Auto travel modes: $connOwner->${carConn.name} has no scratch register")
        }
        carConn.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $CAR_MODES->shouldSkipPrivateCarConnection()Z
                move-result v0
                if-eqz v0, :original_car_conn
                return-void
            """,
            ExternalLabel("original_car_conn", carConn.getInstruction(0)),
        )

        markZaxorPatched("aaAnyModePatched")
    }
}
