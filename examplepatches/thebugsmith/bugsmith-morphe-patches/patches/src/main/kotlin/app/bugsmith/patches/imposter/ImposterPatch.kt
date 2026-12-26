@file:Suppress("unused")
package app.bugsmith.patches.imposter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/*
 * Imposter (com.sokak.imposter) is an Expo React Native app whose premium state comes from Adapty.
 * The native AdaptyProfile is serialized to JSON for the JS layer with a "paid_access_levels" map;
 * the app reads profile.accessLevels[premiumAccessLevelId]?.isActive to decide whether full access
 * is unlocked. Every AdaptyProfile is built in one constructor (called only from ProfileMapper), so
 * wrapping the access-levels argument there (ProfileHooks.withPremium in the extension dex) makes
 * the profile report an active premium level without touching the app's own JS bundle.
 *
 * The APK also carries Google's PairIP license check; its local installer check fails on a
 * sideloaded/re-signed build, so it is forced to pass (same approach as the Pingo patch).
 */

/** All AdaptyProfile instances are constructed through this constructor from ProfileMapper. */
object AdaptyProfileCtorFingerprint : Fingerprint(
    definingClass = "Lcom/adapty/models/AdaptyProfile;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcom/adapty/utils/ImmutableMap;",
        "Lcom/adapty/utils/ImmutableMap;",
        "Lcom/adapty/utils/ImmutableMap;",
        "Lcom/adapty/utils/ImmutableMap;",
        "Lcom/adapty/utils/ImmutableList;",
        "Z",
    ),
)

object PairipLocalInstallerCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "performLocalInstallerCheck",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PRIVATE),
    parameters = listOf(),
)

private const val PROFILE_EXTENSION_CLASS = "Lapp/bugsmith/extension/imposter/ProfileHooks;"

@Suppress("unused")
val imposterFullAccessPatch = bytecodePatch(
    name = "Imposter full access",
    description = "Unlocks premium/full access by adding an active premium access level to the Adapty " +
        "profile the app reads, and passes the PairIP local installer check so a patched build starts.",
    default = true,
) {
    compatibleWith(
        Compatibility(
            packageName = "com.sokak.imposter",
            name = "Imposter",
            apkFileType = ApkFileType.APKS,
            appIconColor = 0xCBFF3B,
            targets = listOf(AppTarget(version = "1.0.41")),
        ),
    )

    extendWith("extensions/extension.mpe")

    execute {
        AdaptyProfileCtorFingerprint.method.addInstructions(0, """
            invoke-static {p3}, $PROFILE_EXTENSION_CLASS->withPremium(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Lcom/adapty/utils/ImmutableMap;
            move-object p3, v0
        """)
        PairipLocalInstallerCheckFingerprint.method.addInstructions(0, """
            const/4 v0, 0x1
            return v0
        """)
    }
}
