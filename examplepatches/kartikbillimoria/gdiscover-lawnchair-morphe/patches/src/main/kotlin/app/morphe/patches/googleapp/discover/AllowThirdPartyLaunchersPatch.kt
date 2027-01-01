package app.morphe.patches.googleapp.discover

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DRAWER_OVERLAY_SERVICE =
    "Lcom/google/android/apps/gsa/nowoverlayservice/DrawerOverlayService;"

@Suppress("unused")
val allowThirdPartyLaunchersPatch = patch(
    name = "Allow third-party launchers",
    description = "Allows non-system third-party launchers (e.g. Lawnchair, Nova) to bind to Google Discover (DrawerOverlayService) without root or FLAG_DEBUGGABLE.",
) {
    compatibleWith(Compatibility(packageName = "com.google.android.googlequicksearchbox", name = "Google"))

    execute {
        val serviceClass = classDefByOrNull(DRAWER_OVERLAY_SERVICE)
            ?: throw PatchException("Could not find $DRAWER_OVERLAY_SERVICE")

        val mutableClass = mutableClassDefBy(serviceClass)
        val onBind = mutableClass.methods.firstOrNull { method ->
            method.name == "onBind" &&
                method.parameterTypes == listOf("Landroid/content/Intent;") &&
                method.returnType == "Landroid/os/IBinder;"
        } ?: throw PatchException("Could not find DrawerOverlayService.onBind(Intent)")

        val insns = onBind.instructions
        var patched = false

        for (i in insns.indices) {
            val insn = insns[i]
            if (insn.opcode != Opcode.IGET) continue
            val fieldRef = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? FieldReference ?: continue
            if (fieldRef.definingClass != "Landroid/content/pm/ApplicationInfo;" ||
                fieldRef.name != "flags" ||
                fieldRef.type != "I"
            ) continue

            // Confirm getApplicationInfo(String, int) appears shortly before this iget
            val hasGetAppInfo = (maxOf(0, i - 6) until i).any { j ->
                val ref = (insns[j] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference as? MethodReference
                ref?.definingClass == "Landroid/content/pm/PackageManager;" &&
                    ref.name == "getApplicationInfo"
            }
            if (!hasGetAppInfo) continue

            val flagsReg = (insn as TwoRegisterInstruction).registerA
            // Set FLAG_SYSTEM (0x1) on the local flags copy so both 17.32.x (& 1) and 17.83+ (& 129) pass
            // while keeping getPackagesForUid(port) and Binder.getCallingUid() enforcement intact.
            onBind.addInstruction(i + 1, "or-int/lit8 v$flagsReg, v$flagsReg, 0x1")
            patched = true
            break
        }

        if (!patched) {
            throw PatchException("Could not locate ApplicationInfo.flags check in DrawerOverlayService.onBind")
        }
    }
}
