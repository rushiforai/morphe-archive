package me.toidicakhia.patches.vtvgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.shared.Constants.VTVGO_COMPATIBILITY
import me.toidicakhia.patches.shared.disablePlayStoreUpdatesPatch

// ---------------------------------------------------------------------------
// Bypass forced updates
// ---------------------------------------------------------------------------

/**
 * The Dart side compares PackageInfo.version / buildNumber (from the
 * package_info_plus plugin) against the server-supplied minVersion and shows
 * a blocking ForceUpdateDialog when this build is too old. Overwriting the
 * "version" and "buildNumber" entries of the plugin result map right before
 * Result.success(map) makes the check pass for any future minimum.
 */
@Suppress("unused")
val vtvgoBypassForcedUpdatesPatch = bytecodePatch(
    name = "Bypass forced updates",
    description = "Spoofs the app version reported to VTVGo's force-update check " +
            "(shows as 99.99.99) so the mandatory-update screen never blocks this build.",
    default = false
) {
    compatibleWith(VTVGO_COMPATIBILITY)

    execute {
        val method = PackageInfoPluginOnMethodCallFingerprint.matchSingle().method
        val successIndex = method.indexOfFirstInstructionOrThrow {
            opcode == Opcode.INVOKE_VIRTUAL &&
                    getReference<MethodReference>()?.let { reference ->
                        reference.name == "success" &&
                                reference.parameterTypes.size == 1 &&
                                reference.parameterTypes[0].toString() == "Ljava/lang/Object;"
                    } == true
        }

        // At the success() call, v3 holds the result HashMap and v9/v10 are
        // dead (last used to stringify the buildNumber), so they are safe
        // scratch registers for the key/value strings.
        method.addInstructions(
            successIndex,
            """
                const-string v9, "version"
                const-string v10, "99.99.99"
                invoke-virtual {v3, v9, v10}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string v9, "buildNumber"
                const-string v10, "2147483647"
                invoke-virtual {v3, v9, v10}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            """.trimIndent()
        )
    }
}

// ---------------------------------------------------------------------------
// Disable Play Store auto-updates
// ---------------------------------------------------------------------------

/**
 * Sets the manifest `android:versionCode` to `Int.MAX_VALUE` so Google Play
 * never overwrites the patched VTVGo with a stock update, while spoofing
 * every in-app `PackageInfo` version-code lookup back to the genuine code.
 * Build-time only (not toggleable at runtime), opt-in.
 *
 * Adapted from the Locket/W3Schools variants of this patch in this repository.
 * When combined with "Bypass forced updates", that patch overwrites the
 * package_info_plus result map afterwards, so the two compose correctly.
 */
@Suppress("unused")
val vtvgoDisablePlayStoreAutoUpdatesPatch = disablePlayStoreUpdatesPatch(
    name = "Disable Play Store auto-updates",
    description = "Sets manifest android:versionCode to Int.MAX_VALUE so Google Play " +
            "never overwrites patched VTVGo, while returning the genuine versionCode " +
            "inside the app. Applied at APK build time (not runtime-toggleable).",
    default = false,
    compatibilities = listOf(VTVGO_COMPATIBILITY),
    packageName = "vn.vtv.vtvgo",
    mainActivityType = "Lvn/vtv/vtvgo/MainFlutterActivity;",
    helperMethodPrefix = "vtvgo",
)
