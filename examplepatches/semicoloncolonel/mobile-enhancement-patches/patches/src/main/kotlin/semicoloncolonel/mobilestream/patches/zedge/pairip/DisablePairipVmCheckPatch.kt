package semicoloncolonel.mobilestream.patches.zedge.pairip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.zedge.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Disable Pairip VM protection (Zedge 9.46.1).
//
// Google Play PairIP (libpairipcore.so, com.pairip.VMRunner / StartupLauncher)
// does two things to this build:
//   1. decrypts 1,682 string constants into holder fields at startup, and
//   2. relocates the real bodies of 19 lifecycle methods — MainApplication.onCreate,
//      MainActivity.onCreate/onStart/onResume/onPause/onStop/onDestroy,
//      FileAttacherActivity, ParallaxWpSettingsProvider CRUD,
//      WatchPermissionEventListenerService.onCreate, CustomTabActivity, and the
//      GMS RevocationBoundService — into runtime-generated "$c2020060*" classes
//      that are NOT in the static DEX, reached through reflection Method holders.
// The native VM self-destructs (SIGSEGV in libpairipcore) on any re-signed build.
//
// Skipping the VM loses (1) and (2), so this restores both statically:
//   • extendWith merges `zedge-restore.mpe` — a dex with the 19 recovered "$c"
//     classes (dumped from the live original's memory with frida-dexdump) plus a
//     generated `pairipseed.Seed` that seeds every string holder with its
//     decrypted value and rebuilds the 19 reflection Method holders.
//   • StartupLauncher.launch()'s VMRunner.invoke(startupProgram) call is replaced
//     in place with Seed.seedAll(), so seeding happens exactly where the VM used
//     to run, before any holder is read (and the synchronized monitor structure
//     stays intact — wiping the method would leave a dangling catchall and a
//     VerifyError).
//   • SignatureCheck.verifyIntegrity() and every other VMRunner.invoke() call
//     site are neutralised so the native VM never runs and cannot self-destruct.
//
// This only removes the protection layer so the re-signed app runs. It unlocks no
// paid content: Zedge+, premium items, credits, and billing are untouched.
//
// Approach: the general Pairip bytecode-removal idea follows the community work
// (sjshb57/Pairip-Patches, hoo-dles for the license check); the "$c" method-body
// recovery via frida-dexdump follows the repo's PAIRIP-BYPASS-PLAYBOOK.
// ─────────────────────────────────────────────────────────────────────────────

private const val VMRUNNER = "Lcom/pairip/VMRunner;"
private const val STARTUP_LAUNCHER = "Lcom/pairip/StartupLauncher;"
private const val SEED = "Lpairipseed/Seed;"

internal object PairipStartupLauncherFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.type == STARTUP_LAUNCHER && method.name == "launch"
    },
)

internal object PairipVerifyIntegrityFingerprint : Fingerprint(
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
val disablePairipVmCheckPatch = bytecodePatch(
    name = "Disable Pairip VM protection",
    description = "Lets the re-signed app start by restoring the strings and methods the native Pairip VM hid, then skipping the VM.",
) {
    category("Setup")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(disablePairipLicensePatch)

    // The recovered "$c" classes + the string/method seeder.
    extendWith("extensions/zedge-restore.mpe")

    // A root mount keeps the stock package name and Google's signature, so it
    // has no use for this patch. Every re-signed install needs it to start.
    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.REQUIRED
        }
    }

    execute {
        // 0. The recovered classes and the Seed are tied to one build. On any
        //    other version the Seed writes to holder classes that no longer
        //    exist, and the app dies at launch with NoClassDefFoundError in
        //    pairipseed.Seed. Fail here instead, so the Manager reports the
        //    problem rather than producing an app that cannot open.
        val versionCode = packageMetadata.versionCode
        if (versionCode != Constants.RESTORE_VERSION_CODE) {
            throw PatchException(
                "Zedge ${packageMetadata.versionName} ($versionCode) is not supported. " +
                    "This patch only works on Zedge ${Constants.RESTORE_VERSION_NAME} " +
                    "(${Constants.RESTORE_VERSION_CODE}), because every Zedge update changes the Pairip data it restores.",
            )
        }

        // 1. StartupLauncher.launch(): replace the VMRunner.invoke(startupProgram)
        //    call with Seed.seedAll(), so the holders are populated exactly where
        //    the VM used to run, before any library <clinit> reads one. Replacing
        //    only the call (not wiping the method) keeps the synchronized
        //    monitor-enter/exit + catchall structure valid.
        PairipStartupLauncherFingerprint.method.apply {
            val index = instructions.indexOfFirst { it.callsVmRunnerInvoke() }
            check(index >= 0) { "StartupLauncher.launch has no VMRunner.invoke" }
            replaceInstruction(index, "invoke-static {}, $SEED->seedAll()V")
        }

        // 2. SignatureCheck.verifyIntegrity(): skip the Java cert check.
        PairipVerifyIntegrityFingerprint.methodOrNull?.addInstructions(0, "return-void")

        // 3. Every OTHER VMRunner.invoke() call site (lazy receivers/workers whose
        //    bodies were virtualised) → minimal return, so the native VM is never
        //    invoked on the re-signed build and cannot self-destruct.
        val targets = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type == STARTUP_LAUNCHER) return@classDefForEach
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
