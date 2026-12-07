/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5645
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 * Modified by lavinhoque33, 2026-12-04
 */

package app.morphe.patches.youtube.shorts.incognito

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.youtube.general.spoofappversion.Endpoint
import app.morphe.patches.youtube.general.spoofappversion.addUserIncognitoHook
import app.morphe.patches.youtube.general.spoofappversion.canHookRequestBodies
import app.morphe.patches.youtube.general.spoofappversion.clientContextHookPatch
import app.morphe.patches.youtube.general.spoofappversion.resolveUserIncognitoFields
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.ENABLE_SHORTS_INCOGNITO_SCROLLING
import app.morphe.patches.youtube.utils.playservice.is_21_13_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.Utils.printWarn

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/EnableShortsIncognitoScrollingPatch;"

/**
 * Returns from the soft refresh before it runs, while the extension asks to skip it.
 * `v0` is free at the start of the method, because only the parameter registers hold values there.
 */
private fun MutableMethod.skipSoftRefreshWhileIncognito() {
    addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $EXTENSION_CLASS->disableSoftRefresh()Z
            move-result v0
            if-eqz v0, :soft_refresh
            return-void
        """,
        ExternalLabel("soft_refresh", getInstruction(0)),
    )
}

private fun skipPatch(missing: String) =
    printWarn("Enable Shorts scrolling in incognito: $missing not found, the patch is skipped.")

/**
 * Clears the incognito flag of the Shorts feed requests, so the server recommends Shorts while incognito
 * instead of answering with a page that says recommendations are off.
 *
 * Every hook point is resolved before anything is changed. When one is missing, the patch changes nothing
 * and leaves out its setting, because a setting without its hooks would do nothing.
 */
@Suppress("unused")
val enableShortsIncognitoScrollingPatch = bytecodePatch(
    name = ENABLE_SHORTS_INCOGNITO_SCROLLING.title,
    description = ENABLE_SHORTS_INCOGNITO_SCROLLING.summary,
) {
    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        versionCheckPatch,
        clientContextHookPatch,
    )

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        val userIncognitoFields = resolveUserIncognitoFields()
            ?: return@execute skipPatch("the user info incognito flag")

        if (!canHookRequestBodies(Endpoint.REEL_FEED)) {
            return@execute skipPatch("the Shorts feed request bodies")
        }

        // YouTube 21.13 is the oldest version with a soft refresh that was checked. YouTube 20.05 has none,
        // so only the incognito flag is cleared there. Newer versions must have the soft refresh to hook.
        val softRefreshMethod = ReelSoftRefreshFingerprint.methodOrNull
        if (softRefreshMethod == null && is_21_13_or_greater) {
            return@execute skipPatch("the Shorts soft refresh")
        }

        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: SHORTS",
                "SETTINGS: ENABLE_SHORTS_INCOGNITO_SCROLLING",
            ),
            ENABLE_SHORTS_INCOGNITO_SCROLLING,
        )

        addUserIncognitoHook(
            Endpoint.REEL_FEED,
            userIncognitoFields,
            "$EXTENSION_CLASS->overrideIncognito(Z)Z",
            "$EXTENSION_CLASS->restoreDeviceOSName(Ljava/lang/String;)Ljava/lang/String;",
        )

        softRefreshMethod?.skipSoftRefreshWhileIncognito()
    }
}
