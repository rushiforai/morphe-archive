package io.github.ayushtnm.microg.entry

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import io.github.ayushtnm.microg.core.MANIFEST
import io.github.ayushtnm.microg.core.Release
import io.github.ayushtnm.microg.core.Version
import io.github.ayushtnm.microg.core.addHuaweiDefaults
import io.github.ayushtnm.microg.core.addServiceAliases
import io.github.ayushtnm.microg.core.validateInput
import io.github.ayushtnm.microg.dex.allowAccounts
import io.github.ayushtnm.microg.dex.isolateCode
import io.github.ayushtnm.microg.dex.reportDisabledCastApi
import io.github.ayushtnm.microg.login.askGoogle
import io.github.ayushtnm.microg.login.styleLogin
import io.github.ayushtnm.microg.sdk34.updateTargetSdk
import java.util.logging.Logger

private const val ACCOUNTS = "Accounts in YouTube and YouTube Music"
internal const val DARK_PAGE = "googleDarkPage"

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

/** With a root mount Android keeps the manifest of the installed app, and every patch here changes the manifest or needs one that does. */
private fun unlessMounted(installer: InstallerType) = if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.ENABLED

/** Everything except the target SDK. The checks compare the finished app with this stage. */
internal val companion =
    patch {
        dependsOn(isolateCode)
        execute {
            document(MANIFEST).use { addServiceAliases(it) }
            reportDisabledCastApi()
        }
    }

val microgCompanion =
    patch(
        name = "microG companion",
        description = "Makes microG Services work next to Google Play services as the companion of Morphe YouTube and YouTube Music, " +
            "with push notifications and support for recent Android versions. Turn this off only to use microG without Morphe: " +
            "the result then replaces the official microG, which you have to uninstall first.",
    ) {
        compatibleWith(standard)
        availability { installer, _ -> unlessMounted(installer) }
        dependsOn(companion)
        execute { updateTargetSdk() }
    }

// The patches below edit in finalize, so after all exact checks of the companion. Without it the accounts patch has nothing to
// do, and the other two work on microG as it is.

@Suppress("unused")
val accounts =
    patch(
        name = ACCOUNTS,
        description = "Lets Morphe YouTube and YouTube Music sign in with the accounts in microG. " +
            "Patch all three apps with the same signing key. Does nothing without microG companion.",
    ) {
        compatibleWith(standard)
        availability { installer, _ -> unlessMounted(installer) }
        dependsOn(validateInput)
        finalize {
            if (!allowAccounts()) Logger.getLogger("microG Patches").warning("Skipped \"$ACCOUNTS\": microG companion is off")
        }
    }

@Suppress("unused")
val signInTheme =
    patch(
        name = "Sign-in page theme",
        description = "Gives the sign-in screen the look of the rest of microG, with dark mode, and lets the bars around Google's page " +
            "match it.",
    ) {
        compatibleWith(standard)
        availability { installer, _ -> unlessMounted(installer) }
        dependsOn(validateInput)
        val darkPage by booleanOption(
            key = DARK_PAGE,
            default = false,
            title = "Ask Google for its dark page",
            description = "Only for phones on which dark mode doesn't work well on the sign-in page. Google then sends its own dark page, " +
                "instead of the phone darkening the light one.",
            required = true,
        )
        finalize {
            styleLogin()
            if (darkPage == true) askGoogle()
        }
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
        availability { installer, _ -> if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.DISABLED }
        dependsOn(validateInput)
        finalize { document(MANIFEST).use { addHuaweiDefaults(it) } }
    }
