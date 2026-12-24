package app.crack.patches.hotupdate

import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val HOT_UPDATE_EXTENSION_CLASS = "Lapp/crack/extension/HotUpdateBundle;"

/** The Palace plugin both hot update patches embed; the Pin last-known-good bundle patch gives it options. */
internal const val HOT_UPDATE_PLUGIN = "disable-hot-update"

/** The JavaScript bundle in the APK, which hot-updater falls back to when it has no download. */
private const val APK_BUNDLE = "assets://index.android.bundle"

/**
 * hot-updater's `BundleFileStorageService.prepareLaunch`, which chooses the bundle to load and returns its
 * `LaunchSelection(bundleUrl, launchedBundleId, shouldRollbackOnCrash)`. `getJSBundleFile` of
 * `MainApplication` and hot-updater's reload both ask it. Obfuscated (`com.hotupdater.f` in 2.2.13), so
 * matched by its log line.
 */
internal object PrepareLaunchFingerprint : Fingerprint(
    strings = listOf("prepareLaunch: bundleId="),
)

/** The method an invoke instruction calls, or null for any other instruction. */
private val Instruction.calledMethod
    get() = ((this as? ReferenceInstruction)?.reference as? MethodReference)
        ?.takeIf { opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_DIRECT }

@Suppress("unused")
val disableHotUpdatePatch = patch(
    name = "Disable hot updates",
    description = "Blocks over-the-air JS updates and forced Google Play updates, and runs the APK bundle (or the pinned one).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)
    category("Hot updates")

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin(HOT_UPDATE_PLUGIN)

        // Launch the APK's bundle with no bundle ID, as hot-updater does before its first download, unless
        // the extension says a bundle is pinned. prepareLaunch first deletes the last launch's report
        // (`saveLaunchReport(null)`), which stays: without it Crack would be told at every launch about a
        // crash recovery from before the patch. Crash rollback is off, since there is nothing to roll back to.
        PrepareLaunchFingerprint.method.apply {
            val launchSelection = returnType
            val clearReport = instructions.indexOfFirst { it.calledMethod != null }
            val cleared = instructions.getOrNull(clearReport)?.calledMethod
            if (cleared?.definingClass != definingClass || cleared.returnType != "V" || cleared.parameterTypes.size != 1) {
                throw PatchException("prepareLaunch does not start by clearing its launch report")
            }
            // The register that held the null report. The added code uses it for the extension's answer
            // and sets it back to null before prepareLaunch goes on, so the method's own code sees no change.
            val report = (instructions[clearReport] as FiveRegisterInstruction).registerD
            val reportConstant = instructions.getOrNull(clearReport - 1)
            if (reportConstant?.opcode != Opcode.CONST_4 || (reportConstant as OneRegisterInstruction).registerA != report ||
                (reportConstant as NarrowLiteralInstruction).narrowLiteral != 0
            ) {
                throw PatchException("prepareLaunch does not clear its launch report with a null constant")
            }
            // The branch that launches the APK's bundle returns, so the method's own registers are free there.
            if (implementation!!.registerCount - 2 < 4) throw PatchException("prepareLaunch has fewer than four registers")
            addInstructions(
                clearReport + 1,
                """
                    invoke-static { }, $HOT_UPDATE_EXTENSION_CLASS->launchesApkBundle()Z
                    move-result v$report
                    if-eqz v$report, :original
                    const-string v0, "$APK_BUNDLE"
                    const/4 v1, 0x0
                    new-instance v2, $launchSelection
                    const/4 v3, 0x0
                    invoke-direct { v2, v0, v1, v3 }, $launchSelection-><init>(Ljava/lang/String;Ljava/lang/String;Z)V
                    return-object v2
                    :original
                    const/4 v$report, 0x0
                """,
            )
        }
    }
}
