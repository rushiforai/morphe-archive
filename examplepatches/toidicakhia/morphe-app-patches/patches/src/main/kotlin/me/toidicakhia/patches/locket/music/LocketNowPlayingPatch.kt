/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Now Playing music caption from any music app's media session.

package me.toidicakhia.patches.locket.music

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.captions.locketCaptionTagsPatch
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import org.w3c.dom.Element

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val NOW_PLAYING = "Lme/toidicakhia/extension/locket/music/LocketNowPlaying;"
private const val LISTENER_SERVICE = "me.toidicakhia.extension.locket.music.LocketMediaListenerService"

/** Locket's music caption state getter: Laca.g()Lzhc;. */
private object MusicCaptionStateGetterFingerprint : Fingerprint(
    definingClass = "Laca;",
    name = "g",
    parameters = emptyList(),
    returnType = "Lzhc;",
)

private fun addNotificationListenerService(manifest: org.w3c.dom.Document) {
    val application = manifest.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("AndroidManifest.xml has no <application> element.")
    val existing = manifest.getElementsByTagName("service")
    for (i in 0 until existing.length) {
        if ((existing.item(i) as? Element)?.getAttribute("android:name") == LISTENER_SERVICE) {
            return
        }
    }
    val service = manifest.createElement("service")
    service.setAttribute("android:name", LISTENER_SERVICE)
    service.setAttribute("android:exported", "true")
    service.setAttribute("android:label", "Locket Now Playing")
    service.setAttribute("android:permission", "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE")
    val intentFilter = manifest.createElement("intent-filter")
    val action = manifest.createElement("action")
    action.setAttribute("android:name", "android.service.notification.NotificationListenerService")
    intentFilter.appendChild(action)
    service.appendChild(intentFilter)
    application.appendChild(service)
}

@Suppress("unused")
val locketNowPlayingPatch = patch(
    name = "Now Playing from any app",
    description = "Reads the active media session (YouTube Music, NCT, Zing MP3, Spotify…) for the " +
        "Now Playing music caption and {song}/{artist}/{album} caption tags. Requires notification access.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAPTIONS)
    dependsOn(locketExtraMenuPatch, locketCaptionTagsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use(::addNotificationListenerService)

        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(
            1, "invoke-static {}, $SETTINGS->markNowPlayingPatchApplied()V",
        )
        LocketMainActivityOnResumeFingerprint.matchSingle().method.addInstruction(
            1, "invoke-static {}, $NOW_PLAYING->onResume()V",
        )
        MusicCaptionStateGetterFingerprint.matchSingle().method.apply {
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (returnIndex < 0) {
                throw PatchException("Laca.g() has no return-object.")
            }
            val resultRegister =
                (instructions[returnIndex] as? OneRegisterInstruction)?.registerA
                    ?: throw PatchException("Laca.g() return-object has no register.")
            addInstructions(returnIndex,
                """
                    invoke-static/range {v$resultRegister .. v$resultRegister}, $NOW_PLAYING->overrideWrapper(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$resultRegister
                    check-cast v$resultRegister, Lzhc;
                """.trimIndent())
        }
        // Music caption state is read both through Laca.g() and direct Laca.g field reads
        // (Compose UI and the send/caption builder), so route every read through the helper.
        var patchedSites = 0
        classDefForEach { classDef ->
            val hits = classDef.methods.mapNotNull { method ->
                val implementation = method.implementation ?: return@mapNotNull null
                val instructions = implementation.instructions.toList()
                val indices = instructions.withIndex().mapNotNull { (index, instruction) ->
                    if (instruction.opcode == Opcode.IGET_OBJECT &&
                        (instruction as? ReferenceInstruction)?.reference?.toString() == "Laca;->g:Lzhc;"
                    ) index else null
                }
                if (indices.isEmpty()) null else Triple(method, instructions, indices)
            }
            if (hits.isEmpty()) return@classDefForEach
            val mutableClass = mutableClassDefBy(classDef)
            for ((originalMethod, originalInstructions, indices) in hits) {
                val method = mutableClass.methods.firstOrNull {
                    it.name == originalMethod.name &&
                        it.parameterTypes == originalMethod.parameterTypes &&
                        it.returnType == originalMethod.returnType
                } ?: continue
                for (index in indices.sortedDescending()) {
                    val register = (originalInstructions[index] as? OneRegisterInstruction)?.registerA
                        ?: continue
                    method.addInstructions(
                        index + 1,
                        """
                            invoke-static/range {v$register .. v$register}, $NOW_PLAYING->overrideWrapper(Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object v$register
                            check-cast v$register, Lzhc;
                        """.trimIndent(),
                    )
                    patchedSites++
                }
            }
        }
        if (patchedSites == 0) {
            throw PatchException("No Laca.g music caption state reads found to hook.")
        }
    }
}
