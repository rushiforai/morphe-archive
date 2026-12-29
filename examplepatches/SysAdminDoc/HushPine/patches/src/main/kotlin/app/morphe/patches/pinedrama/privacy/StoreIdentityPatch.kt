/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.privacy

import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.pinedrama.shared.requireLocals
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels

private const val EXTENSION = "Lapp/morphe/extension/pinedrama/privacy/StoreIdentity;"
private const val INSTALL_SOURCE_EXTENSION = "Lapp/morphe/extension/pinedrama/privacy/StoreInstallSource;"
private const val SIGNING_INFO_EXTENSION = "Lapp/morphe/extension/pinedrama/privacy/StoreSigningInfo;"
private const val PACKAGE_MANAGER = "Landroid/content/pm/PackageManager;"
private const val INSTALL_SOURCE_INFO = "Landroid/content/pm/InstallSourceInfo;"
private const val SIGNING_INFO = "Landroid/content/pm/SigningInfo;"
private const val SIGNATURES = "[Landroid/content/pm/Signature;"
private const val GET_INSTALLER =
    "$PACKAGE_MANAGER->getInstallerPackageName(Ljava/lang/String;)Ljava/lang/String;"

/**
 * The Android 11 install source reads, each to the extension method that stands in for it. PineDrama
 * asks for the install source first and reads these three off it; nothing else on it is read.
 */
internal val INSTALL_SOURCE_READS = mapOf(
    "$PACKAGE_MANAGER->getInstallSourceInfo(Ljava/lang/String;)$INSTALL_SOURCE_INFO" to
        "$INSTALL_SOURCE_EXTENSION->sourceFor(${PACKAGE_MANAGER}Ljava/lang/String;)$INSTALL_SOURCE_INFO",
    "$INSTALL_SOURCE_INFO->getInstallingPackageName()Ljava/lang/String;" to
        "$INSTALL_SOURCE_EXTENSION->installingOf($INSTALL_SOURCE_INFO)Ljava/lang/String;",
    "$INSTALL_SOURCE_INFO->getInitiatingPackageName()Ljava/lang/String;" to
        "$INSTALL_SOURCE_EXTENSION->initiatingOf($INSTALL_SOURCE_INFO)Ljava/lang/String;",
    "$INSTALL_SOURCE_INFO->getOriginatingPackageName()Ljava/lang/String;" to
        "$INSTALL_SOURCE_EXTENSION->originatingOf($INSTALL_SOURCE_INFO)Ljava/lang/String;",
)

/**
 * The Android 9 signing certificate reads, each to the extension method that stands in for it.
 * From Android 9 PineDrama asks the self-package wrapper for GET_SIGNING_CERTIFICATES in one place
 * (the passkey sign-in check hashes its own certificate that way) and reads these three off the
 * SigningInfo it gets; nothing else on it is read. Google Play services' signature check reads
 * two of them off Google's packages, which the stand-ins hand through as they are.
 * `StoreIdentityAnchorsTest` holds both.
 */
internal val SIGNING_INFO_READS = mapOf(
    "$SIGNING_INFO->hasMultipleSigners()Z" to
        "$SIGNING_INFO_EXTENSION->hasMultipleSignersOf($SIGNING_INFO)Z",
    "$SIGNING_INFO->getApkContentsSigners()$SIGNATURES" to
        "$SIGNING_INFO_EXTENSION->apkContentsSignersOf($SIGNING_INFO)$SIGNATURES",
    "$SIGNING_INFO->getSigningCertificateHistory()$SIGNATURES" to
        "$SIGNING_INFO_EXTENSION->signingCertificateHistoryOf($SIGNING_INFO)$SIGNATURES",
)

@Suppress("unused")
val storeIdentityPatch = bytecodePatch(
    name = "Look like the store app",
    description = "Makes the patched app answer PineDrama's checks as if it came from the Play " +
        "Store, which can help when follows or likes undo themselves or reward coins won't " +
        "collect. PineDrama has other checks, so it may not be enough. On once picked. Turn it " +
        "off in HushPine settings > App.",
    default = false,
) {
    category("Privacy")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        // The second call gives the diagnostic report's hook status its store identity line from
        // the moment settings open, so a report made before PineDrama asked anything says so.
        SettingsStatusLoadFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableStoreIdentity()V
                invoke-static {}, $EXTENSION->registerStatus()V
            """,
        )

        // PineDrama's own cached self-package lookup. When the extension answers with a package that
        // carries PineDrama's certificate, return it; otherwise the wrapper runs as it always did.
        // The result lands in v0, a local the wrapper already has (it caches into v0 itself).
        val wrapper = SelfPackageInfoCacheFingerprint.method
        wrapper.requireLocals("Look like the store app", 1)
        wrapper.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p1, p2 }, $EXTENSION->packageInfo(Landroid/content/pm/PackageManager;Ljava/lang/String;I)Landroid/content/pm/PackageInfo;
                move-result-object v0
                if-eqz v0, :run_wrapper
                return-object v0
                :run_wrapper
                nop
            """,
        )

        // Every getInstallerPackageName call: the extension answers the Play Store for PineDrama's own
        // package and the real installer for anything else. Both invoke forms, any build with none.
        val sites = invokeSitesOf(setOf(GET_INSTALLER))
        replaceSites(
            sites,
            sites.associate {
                it.target to "$EXTENSION->installerFor(${PACKAGE_MANAGER}Ljava/lang/String;)Ljava/lang/String;"
            },
        )

        // From Android 11 PineDrama reads the install source instead, and only falls back to the call
        // above. The install source itself comes back real and the three reads off it answer.
        val sourceSites = invokeSitesOf(INSTALL_SOURCE_READS.keys)
        replaceSites(sourceSites, sourceSites.associate { it.target to INSTALL_SOURCE_READS.getValue(it.target) })

        // From Android 9 a read can ask for the signing certificates instead of the signatures. The
        // wrapper's answer carries the real SigningInfo, which an app can't build, and the three
        // reads off it answer with PineDrama's certificate when it describes PineDrama.
        val signingSites = invokeSitesOf(SIGNING_INFO_READS.keys)
        replaceSites(signingSites, signingSites.associate { it.target to SIGNING_INFO_READS.getValue(it.target) })
    }
}
