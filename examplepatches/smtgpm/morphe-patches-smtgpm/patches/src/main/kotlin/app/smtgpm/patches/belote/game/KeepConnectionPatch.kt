/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.belote.game

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.smtgpm.patches.belote.shared.Constants.COMPATIBILITY_BELOTE
import app.smtgpm.patches.belote.shared.resignFixPatch
import org.w3c.dom.Element

private const val UNITY_PLAYER = "Lcom/unity3d/player/UnityPlayer;"
private const val EXTENSION = "Lapp/smtgpm/extension/belote/KeepConnectionPatch;"
private const val SERVICE = "app.smtgpm.extension.belote.KeepConnectionService"

/** Declares the extension's foreground service (Android 14+ needs a service type). */
private val keepConnectionManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val existing = (0 until manifest.childNodes.length).map { manifest.childNodes.item(it) }
                .filterIsInstance<Element>().filter { it.tagName == "uses-permission" }
                .map { it.getAttribute("android:name") }.toSet()
            listOf(
                "android.permission.FOREGROUND_SERVICE",
                "android.permission.FOREGROUND_SERVICE_SPECIAL_USE",
            ).filter { it !in existing }.forEach { permission ->
                manifest.appendChild(
                    document.createElement("uses-permission").apply { setAttribute("android:name", permission) },
                )
            }

            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(
                document.createElement("service").apply {
                    setAttribute("android:name", SERVICE)
                    setAttribute("android:exported", "false")
                    // Stops with the game when it is swiped away from the recent apps.
                    setAttribute("android:stopWithTask", "true")
                    setAttribute("android:foregroundServiceType", "specialUse")
                    appendChild(
                        document.createElement("property").apply {
                            setAttribute("android:name", "android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE")
                            setAttribute("android:value", "Keeps an online card game table connected while the player briefly uses another app")
                        },
                    )
                },
            )
        }
    }
}

/**
 * A few seconds after another app comes to the front, Android freezes the cached game process
 * (app freezer), network threads included. The server then drops the table connection
 * (GameServer over WebSocket); back in the game the reconnection fails and the player is kicked
 * from the table. While the game is in the background (UnityPlayer.onPause to onResume), the
 * extension runs a foreground service for up to 5 minutes, so the process is not frozen. It
 * stops when the game comes back, when the game is closed (UnityPlayer.destroy, swiped away), or
 * on its own once the game has no task left.
 * Unity's own pause and resume are unchanged: skipping them left the game frozen on return.
 */
@Suppress("unused")
val keepConnectionPatch = keepConnection(COMPATIBILITY_BELOTE)

internal fun keepConnection(target: Compatibility) = bytecodePatch(
    name = "Keep the game connection in the background",
    description = "Switching to another app for a few minutes, e.g. to read a message, no longer drops you from the table.",
    default = true,
) {
    compatibleWith(target)

    dependsOn(keepConnectionManifestPatch)
    if (target == COMPATIBILITY_BELOTE) dependsOn(resignFixPatch)

    extendWith("extensions/extension.mpe")

    execute {
        val player = mutableClassDefBy(UNITY_PLAYER)
        if (player.fields.none { it.name == "mActivity" && it.type == "Landroid/app/Activity;" }) {
            throw PatchException("UnityPlayer.mActivity not found")
        }
        fun method(name: String) = player.methods.firstOrNull { it.name == name && it.parameterTypes.isEmpty() }
            ?: throw PatchException("UnityPlayer.$name() not found")

        method("onPause").addInstructions(
            0,
            """
                iget-object v0, p0, $UNITY_PLAYER->mActivity:Landroid/app/Activity;
                invoke-static { v0 }, $EXTENSION->onPause(Landroid/app/Activity;)V
            """,
        )
        method("onResume").addInstructions(
            0,
            """
                invoke-static { }, $EXTENSION->onResume()V
            """,
        )
        // UnityPlayerActivity.onDestroy: the game was closed.
        method("destroy").addInstructions(
            0,
            """
                invoke-static { }, $EXTENSION->onDestroy()V
            """,
        )
    }
}
