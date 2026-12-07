package app.zaxor.patches.maps.microg

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.zaxor.patches.maps.ui.sharedExtensionPatch

private const val MICROG = "Lorg/ungoogled/ui/MicroG;"
private const val STATUS = "Lcom/google/android/gms/common/api/Status;"
private const val LOCATION_SETTINGS_REQUEST = "Lcom/google/android/gms/location/LocationSettingsRequest;"

/**
 * "Turn on location" (issue #27): with Android's location off, my location has Play services
 * resolve its location check, and MicroG-RE's dialog is under Google's action in its own
 * package, which it does not answer: the ActivityNotFoundException crashed Maps. Every call to
 * Status.startResolutionForResult(Activity, int) goes through MicroG.resolve, which opens
 * Android's location settings instead. The location check itself -- the one class that builds a
 * LocationSettingsRequest -- goes through MicroG.resolveLocation, which also answers it while
 * location is on (issue #30). Both pass everything to Play services as before whenever its
 * screen exists, so Google's own Play services is unaffected.
 *
 * Shared: microG Maps talks to microG for everything, and Ungoogled Maps does for location when
 * its Location source is microg Services (issue #34).
 */
internal val microgLocationDialogPatch = bytecodePatch(
    description = "Keeps MicroG-RE's missing location dialog from crashing Maps or stopping my location.",
) {
    dependsOn(sharedExtensionPatch)

    execute {
        fun startsResolution(insn: Instruction) =
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
                r.definingClass == STATUS && r.returnType == "V" &&
                    r.parameterTypes.map(CharSequence::toString) == listOf("Landroid/app/Activity;", "I")
            } == true
        val resolutionCallers = mutableListOf<Pair<String, Method>>()
        val locationChecks = mutableSetOf<String>()
        classDefForEach { c ->
            if (c.type.startsWith("Lorg/ungoogled/")) return@classDefForEach
            for (m in c.methods) {
                val instructions = m.implementation?.instructions ?: continue
                if (instructions.any(::startsResolution)) resolutionCallers += c.type to m
                if (instructions.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
                        r.definingClass == LOCATION_SETTINGS_REQUEST && r.name == "<init>" } == true }
                ) locationChecks += c.type
            }
        }
        if (resolutionCallers.isEmpty()) throw PatchException("Status.startResolutionForResult is no longer called")
        if (resolutionCallers.count { it.first in locationChecks } != 1) {
            throw PatchException("expected one location settings check to resolve, found ${resolutionCallers.filter { it.first in locationChecks }}")
        }
        val resolutionNames = mutableSetOf<String>()
        for ((type, found) in resolutionCallers) {
            val method = mutableClassDefBy(type).methods.single {
                it.name == found.name && it.parameterTypes == found.parameterTypes && it.returnType == found.returnType
            }
            val ins = method.implementation!!.instructions.toList()
            for (i in ins.indices.reversed()) {
                val insn = ins[i]
                if (!startsResolution(insn)) continue
                resolutionNames += ((insn as ReferenceInstruction).reference as MethodReference).name
                val handler = if (type in locationChecks) "resolveLocation" else "resolve"
                val resolve = "$MICROG->$handler(Ljava/lang/Object;Landroid/app/Activity;I)V"
                when {
                    insn.opcode == Opcode.INVOKE_VIRTUAL && insn is Instruction35c ->
                        method.replaceInstruction(i, "invoke-static { v${insn.registerC}, v${insn.registerD}, v${insn.registerE} }, $resolve")
                    insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is Instruction3rc ->
                        method.replaceInstruction(i, "invoke-static/range { v${insn.startRegister} .. v${insn.startRegister + 2} }, $resolve")
                    else -> throw PatchException("unexpected call to Status.startResolutionForResult in $type: ${insn.opcode}")
                }
            }
        }
        val resolutionName = resolutionNames.singleOrNull()
            ?: throw PatchException("Status.startResolutionForResult has more than one name: $resolutionNames")
        mutableClassDefBy(MICROG).methods.single {
            it.name == "resolveMethod" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
        }.apply {
            val first = implementation!!.instructions.first()
            if (first.opcode != Opcode.CONST_STRING) throw PatchException("MicroG.resolveMethod() no longer starts with const-string")
            replaceInstruction(0, "const-string v${(first as OneRegisterInstruction).registerA}, \"$resolutionName\"")
        }

        // Also guard AndroidX ActivityResultRegistry.onLaunch (Fragment.startIntentSenderForResult,
        // e.g. Location Sharing under MicroG-RE 7.2.1-7.3.0) so ActivityNotFoundException converts
        // cleanly to SendIntentException (caught by the registry -> RESULT_CANCELED) instead of crashing.
        val intentSenderAction = "androidx.activity.result.contract.action.INTENT_SENDER_REQUEST"
        val intentSenderExtra = "androidx.activity.result.contract.extra.INTENT_SENDER_REQUEST"
        val startIntentSenderParams = listOf(
            "Landroid/content/IntentSender;", "I", "Landroid/content/Intent;", "I", "I", "I", "Landroid/os/Bundle;",
        )
        val registryMatches = mutableListOf<Pair<String, Method>>()
        classDefForEach { c ->
            if (c.type.startsWith("Lorg/ungoogled/") || c.type.startsWith("Lapp/zaxor/extension/")) return@classDefForEach
            for (m in c.methods) {
                if (m.returnType != "V" || m.parameterTypes.size != 3) continue
                val p = m.parameterTypes.map(CharSequence::toString)
                if (p[0] != "I" || p[2] != "Ljava/lang/Object;") continue
                val code = m.implementation?.instructions ?: continue
                var hasAction = false
                var hasExtra = false
                var hasLaunch = false
                for (insn in code) {
                    val ref = (insn as? ReferenceInstruction)?.reference
                    if (ref is com.android.tools.smali.dexlib2.iface.reference.StringReference) {
                        if (ref.string == intentSenderAction) hasAction = true
                        if (ref.string == intentSenderExtra) hasExtra = true
                    } else if (ref is MethodReference &&
                        ref.definingClass == "Landroid/app/Activity;" &&
                        ref.name == "startIntentSenderForResult" &&
                        ref.returnType == "V" &&
                        ref.parameterTypes.map(CharSequence::toString) == startIntentSenderParams
                    ) {
                        hasLaunch = true
                    }
                }
                if (hasAction && hasExtra && hasLaunch) registryMatches += c.type to m
            }
        }
        val (regType, regFound) = registryMatches.singleOrNull()
            ?: throw PatchException("expected one ActivityResultRegistry IntentSender launcher, found ${registryMatches.size}")
        val regMethod = mutableClassDefBy(regType).methods.single {
            it.name == regFound.name && it.parameterTypes == regFound.parameterTypes && it.returnType == "V"
        }
        val regCode = regMethod.implementation!!.instructions.toList()
        val launchIndices = regCode.indices.filter { idx ->
            val ref = (regCode[idx] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.name == "startIntentSenderForResult"
        }
        val launchIdx = launchIndices.singleOrNull()
            ?: throw PatchException("expected one startIntentSenderForResult in $regType->${regFound.name}, found ${launchIndices.size}")
        val launchInsn = regCode[launchIdx] as? Instruction3rc
            ?: throw PatchException("startIntentSenderForResult in $regType->${regFound.name} is not invoke-virtual/range")
        if (launchInsn.opcode != Opcode.INVOKE_VIRTUAL_RANGE || launchInsn.registerCount != 8) {
            throw PatchException("unexpected startIntentSenderForResult register count ${launchInsn.registerCount}")
        }
        val launchAddr = regCode.take(launchIdx).sumOf { it.codeUnits }
        val sendIntentExc = "Landroid/content/IntentSender\$SendIntentException;"
        val handlers = regMethod.implementation!!.tryBlocks.filter {
            launchAddr >= it.startCodeAddress && launchAddr < it.startCodeAddress + it.codeUnitCount
        }.flatMap { tb -> tb.exceptionHandlers.map { it.exceptionType } }
        val firstCatch = handlers.firstOrNull {
            it == null || it == sendIntentExc || it == "Landroid/util/AndroidException;" ||
                it == "Ljava/lang/Exception;" || it == "Ljava/lang/Throwable;"
        }
        if (firstCatch != sendIntentExc) {
            throw PatchException("ActivityResultRegistry startIntentSenderForResult not caught as SendIntentException: $handlers")
        }
        regMethod.replaceInstruction(
            launchIdx,
            "invoke-static/range { v${launchInsn.startRegister} .. v${launchInsn.startRegister + 7} }, " +
                "$MICROG->startIntentSenderForResult(Landroid/app/Activity;Landroid/content/IntentSender;" +
                "ILandroid/content/Intent;IIILandroid/os/Bundle;)V",
        )
    }
}
