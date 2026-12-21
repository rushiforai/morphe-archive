/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic.misc.discord

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.nyandex.patches.yandexmusic.misc.settings.nyandexSettingsPatch
import app.nyandex.patches.yandexmusic.shared.Constants.COMPATIBILITY_YANDEX_MUSIC
import app.nyandex.patches.yandexmusic.util.instructionsList
import app.nyandex.patches.yandexmusic.util.methodReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexMusicDiscordRpc")

internal const val DISCORD_EXTENSION = "extensions/discord-rpc.mpe"
internal const val DISCORD_HOOK = "Lapp/nyandex/extension/yandexmusic/discord/DiscordRpc;"
internal const val MEDIA_SESSION = "Landroid/media/session/MediaSession;"

/** The Discord app, whose RPC service shows the status without a login. */
private const val DISCORD_PACKAGE = "com.discord"

/** The platform MediaSession calls that are redirected, with the argument type of each. */
internal val MEDIA_SESSION_CALLS = mapOf(
    "setMetadata" to "Landroid/media/MediaMetadata;",
    "setPlaybackState" to "Landroid/media/session/PlaybackState;",
)

val discordRpcPatch = patch(
    name = "Статус в Discord",
    description = "Показывает играющий трек в вашем статусе Discord. Включается в «Настройках Nyandex».",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YANDEX_MUSIC)
    category("Главные")

    dependsOn(nyandexSettingsPatch)

    extendWith(DISCORD_EXTENSION)

    execute {
        hookMediaSession()
        allowDiscordAppQuery()
    }
}

/**
 * The app publishes what it plays through the platform `MediaSession` (Media3 and the support
 * library both end there): `setMetadata` for the track and `setPlaybackState` for play, pause
 * and position. Each such call in the app becomes a call to the extension with the same
 * registers; the extension makes the original call first. These are framework names, so they
 * survive app updates, and nothing of the player itself is touched.
 */
private fun hookMediaSession() {
    val callers = mutableSetOf<String>()
    classDefForEach { classDef ->
        if (!isExtensionClass(classDef) && classDef.methods.any { method ->
                method.implementation != null && method.instructionsList().any { it.isMediaSessionCall() }
            }
        ) {
            callers += classDef.type
        }
    }

    val hooked = MEDIA_SESSION_CALLS.keys.associateWith { 0 }.toMutableMap()
    callers.forEach { type ->
        mutableClassDefBy(type).methods.forEach { method ->
            val instructions = method.instructionsList()
            instructions.indices.filter { instructions[it].isMediaSessionCall() }.forEach { index ->
                val instruction = instructions[index]
                val name = instruction.methodReference()!!.name
                val signature = "(${MEDIA_SESSION}${MEDIA_SESSION_CALLS.getValue(name)})V"
                val smali = when (instruction) {
                    is FiveRegisterInstruction ->
                        "invoke-static {v${instruction.registerC}, v${instruction.registerD}}, $DISCORD_HOOK->$name$signature"
                    is RegisterRangeInstruction -> {
                        val first = instruction.startRegister
                        "invoke-static/range {v$first .. v${first + 1}}, $DISCORD_HOOK->$name$signature"
                    }
                    else -> throw PatchException("Unexpected MediaSession.$name call in $type")
                }
                method.replaceInstruction(index, smali)
                hooked[name] = hooked.getValue(name) + 1
            }
        }
    }

    hooked.forEach { (name, count) ->
        if (count == 0) throw PatchException("No MediaSession.$name call was found")
    }
    logger.info("Discord status: MediaSession calls redirected $hooked in ${callers.size} classes")
}

/**
 * Since Android 11 another app's service is invisible without a `<queries>` entry. This is the only
 * manifest change: no component, nothing that opens a window. Where the stock manifest stays (root
 * mounts) the Discord app is simply not found and the OAuth login is used.
 */
private fun allowDiscordAppQuery() {
    resourceXml("AndroidManifest.xml").use { manifest ->
        val queries = manifest.root.children("queries").firstOrNull() ?: manifest.root.appendChild("queries")
        if (queries.children("package").none { it.attribute("android:name") == DISCORD_PACKAGE }) {
            queries.appendChild("package") {
                setAttribute("android:name", DISCORD_PACKAGE)
            }
        }
    }
}

private fun isExtensionClass(classDef: ClassDef) = classDef.type.startsWith("Lapp/nyandex/")

/** `invoke-virtual MediaSession.setMetadata/setPlaybackState` with the platform signature. */
private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.isMediaSessionCall(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val reference = methodReference() ?: return false
    val argument = MEDIA_SESSION_CALLS[reference.name] ?: return false
    return reference.definingClass == MEDIA_SESSION && reference.returnType == "V" &&
        reference.parameterTypes.map { it.toString() } == listOf(argument)
}
