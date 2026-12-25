package app.aadhaar.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.aadhaar.patches.shared.Constants.COMPATIBILITY_AADHAAR
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

/**
 * Aadhaar (in.gov.uidai.pehchaan v1.5.8) - bypass the app's anti-tamper stack.
 *
 * The app defends itself in three layers, all of which a re-signed build trips:
 *  - Layer 1 (PairIP, at startup): `Application.attachBaseContext` verifies the APK
 *    signature (`SignatureCheck.verifyIntegrity`, throws on mismatch) and starts the
 *    Play license check (`LicenseClient.checkLicense`, with background re-checks).
 *    The VM-encrypted method bodies only decrypt after these pass, so they must be
 *    neutralised first - but `VMRunner.setContext` has to stay, the encrypted code
 *    paths resolve their context through it.
 *  - Layer 2 (Splash gates): five discoverable checks in `SplashActivity`
 *    (root-tool blacklist + files, Xposed/frida presence, debugger/TracerPid,
 *    /proc/self/maps + /data/local/tmp + stack scan, HTTP proxy). Dev-settings,
 *    emulator and installer checks live inside the PairIP-VM layer; they are not
 *    present as plaintext dex and cannot be fingerprinted - see the README note.
 *  - Layer 3 (merged engine): `fb.a(Context)` shuffles 34 checks (15 native-bitmask
 *    modes, 18 Java re-implementations, and the general.e Xposed-module marker scan)
 *    and returns the first violation. Forcing its entry point to return null retires
 *    the whole engine at once; the individual patches below cover the two checks
 *    that are also reachable outside the engine's shuffle.
 *
 * All patches are idempotent rewrites of method entry points: they insert a return at
 * instruction 0 rather than deleting the original body, so re-applying a patch is a no-op.
 */

@Suppress("unused")
val disablePairIpChecksPatch = bytecodePatch(
    name = "Disable PairIP signature and license checks",
    description = "Stops the PairIP startup layer from rejecting a re-signed build: " +
        "signature verification becomes a no-op and the Play license check never starts. " +
        "VMRunner context setup is kept, which the encrypted code paths need.",
    default = true
) {
    compatibleWith(COMPATIBILITY_AADHAAR)

    execute {
        // Entry-point no-ops: return before the original body runs.
        SignatureCheckFingerprint.method.addInstructions(0, "return-void")
        LicenseCheckFingerprint.method.addInstructions(0, "return-void")

        // Local installer gate + state probe + paywall activity: the installed
        // build still reached LicenseActivity ("Get this app from Play") because
        // performLocalInstallerCheck compares the install source against Play.
        LocalInstallerCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )
        LocalCheckPassedFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )
        LicenseActivityOnStartFingerprint.method.addInstructions(
            0,
            """
                invoke-super {p0}, Landroid/app/Activity;->onStart()V
                return-void
            """
        )
        // Exit doors: even if a NOT_LICENSED verdict arrives, it must never
        // terminate the app or show the paywall.
        ProcessResponseFingerprint.method.addInstructions(0, "return-void")
        HandleErrorFingerprint.method.addInstructions(0, "return-void")
        ScheduleShutdownFingerprint.method.addInstructions(0, "return-void")

        // Key-import redirect: onActionRequired launches the Play intent that
        // exits the process ("Get this app from Play"). Swallow all three
        // callbacks and the close/exit doors so the activity just sits idle.
        KeyImportActionRequiredFingerprint.method.addInstructions(0, "return-void")
        KeyImportSuccessFingerprint.method.addInstructions(0, "return-void")
        KeyImportFailureFingerprint.method.addInstructions(0, "return-void")
        KeyImportCloseFingerprint.method.addInstructions(0, "return-void")
        KeyImportExitFingerprint.method.addInstructions(0, "return-void")
        EncryptionKeyPresentFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )
        StartupLauncherFingerprint.method.addInstructions(0, "return-void")

        // Belt and braces: also strip the two calls from attachBaseContext itself, so
        // nothing re-triggers them even if the entry-point rewrites are ever undone.
        // The verifyIntegrity call throws on mismatch, so it must go; checkLicense only
        // starts the async checker, but leaving it would re-run the repeated checks.
        // instructionMatches are in filter order: [setContext, verifyIntegrity, checkLicense].
        // Keep the setContext call (first match); nop the other two, last first so
        // earlier indices stay valid.
        val attachMethod = PairIpApplicationAttachFingerprint.method
        val matches = PairIpApplicationAttachFingerprint.instructionMatches
        for (match in matches.drop(1).asReversed()) {
            attachMethod.replaceInstruction(match.index, "nop")
        }
    }
}

@Suppress("unused")
val disableSplashGatesPatch = bytecodePatch(
    name = "Disable Splash security gates",
    description = "Forces the five SplashActivity checks (root-tool blacklist, Xposed/frida " +
        "presence, debugger/TracerPid, maps/tmp/stack scan, HTTP proxy) to return false, " +
        "so startup proceeds with debugging/root signals present.",
    default = true
) {
    compatibleWith(COMPATIBILITY_AADHAAR)

    execute {
        listOf(
            SplashGateCFingerprint,
            SplashGateEFingerprint,
            SplashGateFFingerprint,
            SplashGateGFingerprint,
            SplashGateHFingerprint
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """
            )
        }
    }
}

@Suppress("unused")
val disableMergedSecurityEnginePatch = bytecodePatch(
    name = "Disable merged security engine",
    description = "Forces the merged engine (fb.a) to report no violation, retiring all 34 " +
        "shuffled checks (native bitmask, Java re-implementations and the Xposed-module " +
        "marker scan) in one edit.",
    default = true
) {
    compatibleWith(COMPATIBILITY_AADHAAR)

    execute {
        MergedEngineFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )
    }
}

@Suppress("unused")
val disableXposedMarkerScanPatch = bytecodePatch(
    name = "Disable Xposed-module marker scan",
    description = "Forces general.e (the scan of every installed app for Xposed-module " +
        "markers) to return false, so merely having an Xposed-module app installed - " +
        "even disabled - no longer trips the security violation dialog.",
    default = true
) {
    compatibleWith(COMPATIBILITY_AADHAAR)

    execute {
        XposedMarkerScanFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
    }
}

/** Registers of an `invoke` instruction, in order, as absolute register numbers. */
private fun Instruction.invokeRegisters(): List<Int> = when (this) {
    is FiveRegisterInstruction ->
        listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)

    is RegisterRangeInstruction ->
        (startRegister until startRegister + registerCount).toList()

    else -> throw PatchException("Expected an invoke instruction, found ${javaClass.simpleName}")
}

@Suppress("unused")
val allowScreenshotsPatch = bytecodePatch(
    name = "Allow screenshots",
    description = "Removes the FLAG_SECURE restriction Compose dialogs apply " +
        "(androidx.compose.ui.window secure flag), so screenshots and screen recordings " +
        "of the app's dialogs are no longer blocked or captured black.",
    default = true
) {
    compatibleWith(COMPATIBILITY_AADHAAR)

    execute {
        // Window.setFlags(8192, -8193) -> Window.clearFlags(8192). The window register is
        // the receiver in both cases and the flag register is the first argument, so the
        // same registers can be reused. Clearing a flag that was never set is a no-op.
        val match = ComposeDialogSecureFingerprint.instructionMatches.last()
        val method = ComposeDialogSecureFingerprint.method
        val registers = method.getInstruction<Instruction>(match.index).invokeRegisters()
        if (registers.size < 2) {
            throw PatchException("Unexpected FLAG_SECURE call shape at instruction ${match.index}")
        }
        ComposeDialogSecureFingerprint.method.replaceInstruction(
            match.index,
            "invoke-virtual {v${registers[0]}, v${registers[1]}}, Landroid/view/Window;->clearFlags(I)V"
        )
    }
}
