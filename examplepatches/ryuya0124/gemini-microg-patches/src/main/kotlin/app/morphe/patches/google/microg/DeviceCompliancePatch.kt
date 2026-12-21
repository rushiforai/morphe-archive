package app.morphe.patches.google.microg

import app.morphe.patches.google.common.patchLogger
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t

/** Opt out of the bundled GMS warning redirect, not device/server certification. */
val deviceComplianceRedirectPatch = bytecodePatch(
    name = "MicroG Device Compliance Redirect",
    description = "microG利用時にGoogleアプリ内の未認定警告へ転送するローカル分岐を抑止します。端末認定は変更しません。",
    default = true
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.googlequicksearchbox"))
    execute {
        val feature = VersionHookRegistry.target(HookId.DEVICE_COMPLIANCE_FEATURE, packageMetadata)
        val featureClass = classDefBy(requireNotNull(feature.className))
        val featureMethod = mutableClassDefBy(featureClass).methods.single { feature.matches(it) }
        val featureIns = featureMethod.instructions.toList()
        val gateDistance = feature.integers["branchDistance"] ?: 1
        val featureReferences = featureIns.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
        check(feature.anchorStrings.all { it in featureReferences })
        val gates = featureIns.indices.filter { i ->
            i > 0 && i + gateDistance < featureIns.size && featureIns[i].opcode == Opcode.MOVE_RESULT &&
                (featureIns[i-1] as? ReferenceInstruction)?.reference.toString() == "Ljava/lang/Boolean;->booleanValue()Z" &&
                featureIns[i + gateDistance].opcode == Opcode.IF_NEZ &&
                (featureIns[i] as OneRegisterInstruction).registerA ==
                    (featureIns[i + gateDistance] as OneRegisterInstruction).registerA
        }
        check(gates.size == feature.expectedMatches)
        val gate = gates.single()
        val gateRegister = (featureIns[gate] as OneRegisterInstruction).registerA
        if (gateDistance == 2) {
            val negation = featureIns[gate + 1]
            check(negation.opcode == Opcode.XOR_INT_LIT8 &&
                (negation as TwoRegisterInstruction).registerB == gateRegister &&
                (negation as NarrowLiteralInstruction).narrowLiteral == 1)
        }
        check(gateRegister < 16)
        featureMethod.replaceInstruction(gate, "const/4 v$gateRegister, 0x0")
        // The original feature-disabled path performs native restoration when reset is pending.
        // Do not fake service binding success: that would only hide a broken endpoint.
        val spec = VersionHookRegistry.target(HookId.DEVICE_COMPLIANCE_REDIRECT, packageMetadata)
        val clazz = classDefByStrings(spec.anchorStrings.single()).single()
        check(clazz.type == spec.className)
        val method = mutableClassDefBy(clazz).methods.single { spec.matches(it) }
        val ins = method.instructions.toList()
        val candidates = ins.indices.filter { i ->
            i > 0 && ins[i].opcode == Opcode.IF_NEZ && ins[i-1].opcode == Opcode.INSTANCE_OF &&
                (ins[i-1] as? ReferenceInstruction)?.reference.toString() ==
                "Lcom/google/android/gms/gmscompliance/ui/UncertifiedDeviceActivity;" &&
                (ins[i] as OneRegisterInstruction).registerA == (ins[i-1] as OneRegisterInstruction).registerA
        }
        check(candidates.size == spec.expectedMatches)
        val index = candidates.single()
        val offset = (ins[index] as OffsetInstruction).codeOffset
        val addresses = mutableListOf<Int>(); var address = 0
        ins.forEach { addresses.add(address); address += it.codeUnits }
        val targetIndex = addresses.indexOf(addresses[index] + offset)
        check(targetIndex > index)
        check(ins[targetIndex].opcode == Opcode.SGET_OBJECT && ins[targetIndex+1].opcode == Opcode.RETURN_OBJECT)
        val skipped = ins.subList(index+1, targetIndex)
        check(skipped.any { (it as? ReferenceInstruction)?.reference.toString() == "Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V" })
        check(skipped.any { (it as? ReferenceInstruction)?.reference.toString() == "Landroid/app/Activity;->finish()V" })
        // Both instructions occupy two code units: no relocation of branches/try ranges.
        method.replaceInstruction(index, BuilderInstruction20t(Opcode.GOTO_16, method.implementation!!.newLabelForIndex(targetIndex)))
        patchLogger.info("[DeviceCompliance] Skipped local warning launch; certification state unchanged")
    }
}
