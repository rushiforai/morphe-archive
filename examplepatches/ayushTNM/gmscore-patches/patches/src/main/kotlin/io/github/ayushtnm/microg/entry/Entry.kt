package io.github.ayushtnm.microg.entry

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import io.github.ayushtnm.microg.core.MANIFEST
import io.github.ayushtnm.microg.core.Release
import io.github.ayushtnm.microg.core.Version
import io.github.ayushtnm.microg.core.addHuaweiDefaults
import io.github.ayushtnm.microg.core.addServiceAliases
import io.github.ayushtnm.microg.dex.allowAccounts
import io.github.ayushtnm.microg.dex.isolateCode
import io.github.ayushtnm.microg.dex.reportDisabledCastApi
import io.github.ayushtnm.microg.sdk34.updateTargetSdk

private val standard =
    Compatibility(
        packageName = Release.PACKAGE_NAME,
        name = "microG Services",
        apkFileType = ApkFileType.APK_REQUIRED,
        signatures = setOf(Release.SIGNER_SHA256),
        targets =
        listOf(
            AppTarget(Version.V0_3_19.versionName, Version.V0_3_19.code),
            AppTarget(
                Version.V0_3_18.versionName,
                Version.V0_3_18.code,
                description = "Misses the security fixes of 0.3.19. Use 0.3.19 unless it does not work for you.",
            ),
        ),
        formFactor = FormFactor.MOBILE,
    )

/** Everything except the target SDK. The checks compare the finished app with this stage. */
internal val companion =
    patch {
        dependsOn(isolateCode)
        execute {
            document(MANIFEST).use { addServiceAliases(it) }
            reportDisabledCastApi()
        }
    }

/** One added method decides about accounts, so this can run before or after the target SDK. */
internal val shareAccounts =
    patch {
        dependsOn(companion)
        execute { allowAccounts() }
    }

val microgCompanion =
    patch(
        name = "microG companion",
        description = "Makes microG Services work next to Google Play services as the companion of Morphe YouTube and " +
            "YouTube Music, with push notifications and support for recent Android versions.",
    ) {
        compatibleWith(standard)
        // A root mount keeps the original package name, which this patch replaces.
        availability { installer, _ -> if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.REQUIRED }
        dependsOn(companion)
        execute { updateTargetSdk() }
    }

@Suppress("unused")
val accounts =
    patch(
        name = "Accounts in YouTube and YouTube Music",
        description = "Lets Morphe YouTube and YouTube Music sign in with the accounts in microG. " +
            "Patch all three apps with the same signing key.",
    ) {
        compatibleWith(standard)
        dependsOn(microgCompanion, shareAccounts)
    }

@Suppress("unused")
val huaweiSignIn =
    patch(
        name = "Huawei sign-in",
        description = "For Huawei phones on which Google refuses the sign-in. Uses the sign-in settings of microG's own " +
            "Huawei version, which leave the device registration and the device name out of sign-in requests.",
        default = false,
    ) {
        compatibleWith(standard)
        dependsOn(microgCompanion)
        execute { document(MANIFEST).use { addHuaweiDefaults(it) } }
    }
