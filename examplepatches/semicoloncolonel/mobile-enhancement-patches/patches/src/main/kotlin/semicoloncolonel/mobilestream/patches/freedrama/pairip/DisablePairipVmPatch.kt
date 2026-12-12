package semicoloncolonel.mobilestream.patches.freedrama.pairip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.freedrama.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Disable Pairip VM protection (FreeDrama 6.2.0).
//
// Google Play PairIP (libpairipcore.so, com.pairip.VMRunner / StartupLauncher)
// does three things to this build:
//   1. decrypts the app's string constants into holder classes at startup,
//   2. generates, at runtime, the real bodies of key lifecycle methods — incl.
//      com.vlv.aravali.login.presentation.EntryActivity.onCreate — into
//      "$c2020060317" classes that are NOT present in the static DEX, reached
//      through reflection Method holders, and
//   3. self-destructs (SIGSEGV in libpairipcore) on any re-signed build.
//
// Skipping the VM (so it cannot self-destruct) loses (1) and (2), which crashes
// the app. This patch restores both statically:
//   • extendWith merges `freedrama-restore.mpe` — a dex containing the 20
//     recovered "$c" classes (dumped from the live original's memory) plus a
//     generated `pairipseed.Seed` that seeds every string holder with its
//     decrypted value and rebuilds the 20 reflection Method holders to point at
//     the recovered classes.
//   • StartupLauncher.launch()'s VM call is replaced with Seed.seedAll(), so
//     the seeding happens exactly where the VM used to, before any holder is
//     read.
//   • SignatureCheck.verifyIntegrity() and every VMRunner.invoke() call site
//     are neutralised so the native VM never runs (no self-destruct).
//
// This only removes the protection layer so the re-signed app runs. It unlocks
// no paid content: premium episodes, coins, and billing are untouched.
//
// Approach: the general Pairip bytecode-removal idea follows the community work
// (sjshb57/Pairip-Patches, and hoo-dles/kondratjev for the license check). The
// novel part here is recovering the VM-generated "$c" method bodies — which are
// never in the static DEX — by dumping them from the live original's memory with
// frida-dexdump (hluwa), then baking them back in. See PAIRIP-BYPASS-PLAYBOOK.
// ─────────────────────────────────────────────────────────────────────────────

private const val VMRUNNER = "Lcom/pairip/VMRunner;"
private const val SEED = "Lpairipseed/Seed;"

internal object StartupLauncherLaunchFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.type == "Lcom/pairip/StartupLauncher;" && method.name == "launch"
    },
)

internal object VerifyIntegrityFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.type == "Lcom/pairip/SignatureCheck;" && method.name == "verifyIntegrity"
    },
)

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.callsVmRunnerInvoke(): Boolean {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return false
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return reference.definingClass == VMRUNNER && reference.name == "invoke"
}

private fun minimalReturnFor(returnType: String) = when (returnType) {
    "V" -> "return-void"
    "Z", "B", "C", "S", "I", "F" -> "const/4 v0, 0x0\nreturn v0"
    "J", "D" -> "const-wide/16 v0, 0x0\nreturn-wide v0"
    else -> "const/4 v0, 0x0\nreturn-object v0"
}

@Suppress("unused")
val disablePairipVmPatch = bytecodePatch(
    name = "Disable Pairip VM protection",
    description = "Lets the re-signed app start by restoring the strings and methods the native Pairip VM hid, then skipping the VM.",
) {
    category("Setup")
    compatibleWith(Constants.COMPATIBILITY)

    // A root mount keeps the stock package name and Google's signature, so it
    // has no use for this patch. Every re-signed install needs it to start.
    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.REQUIRED
        }
    }

    // The recovered "$c" classes + the string/method seeder.
    extendWith("extensions/freedrama-restore.mpe")

    dependsOn(disablePairipLicensePatch)

    execute {
        // 1. StartupLauncher.launch(): replace the VMRunner.invoke(startupProgram)
        //    call with Seed.seedAll(), so the holders are populated exactly where
        //    the VM used to run, before any library <clinit> reads one.
        StartupLauncherLaunchFingerprint.method.apply {
            val index = instructions.indexOfFirst { it.callsVmRunnerInvoke() }
            check(index >= 0) { "StartupLauncher.launch has no VMRunner.invoke" }
            replaceInstruction(index, "invoke-static {}, $SEED->seedAll()V")
        }

        // 2. SignatureCheck.verifyIntegrity(): skip the Java cert check.
        VerifyIntegrityFingerprint.method.addInstructions(0, "return-void")

        // 3. Every other VMRunner.invoke() call site (lazy receivers/workers whose
        //    bodies were virtualised) → minimal return, so the native VM is never
        //    invoked on the re-signed build and cannot self-destruct.
        val targets = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type == "Lcom/pairip/StartupLauncher;") return@classDefForEach
            if (classDef.methods.any { m ->
                    m.implementation?.instructions?.any { it.callsVmRunnerInvoke() } == true
                }
            ) {
                targets += classDef.type
            }
        }
        targets.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                if (method.implementation?.instructions?.any { it.callsVmRunnerInvoke() } != true) return@forEach
                val count = method.instructions.size
                method.removeInstructions(0, count)
                method.addInstructions(0, minimalReturnFor(method.returnType))
            }
        }
    }
}
