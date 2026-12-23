package io.github.jordanwoodson.patches.kick.player

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.kick.shared.HermesFunction
import io.github.jordanwoodson.patches.kick.shared.HermesOp.CALL1
import io.github.jordanwoodson.patches.kick.shared.HermesOp.CALL2
import io.github.jordanwoodson.patches.kick.shared.HermesOp.CREATE_CLOSURE
import io.github.jordanwoodson.patches.kick.shared.HermesOp.GET_PARENT_ENVIRONMENT
import io.github.jordanwoodson.patches.kick.shared.HermesOp.JMP_TRUE
import io.github.jordanwoodson.patches.kick.shared.HermesOp.LOAD_CONST_UINT8
import io.github.jordanwoodson.patches.kick.shared.HermesOp.LOAD_CONST_UNDEFINED
import io.github.jordanwoodson.patches.kick.shared.HermesOp.LOAD_FROM_ENVIRONMENT
import io.github.jordanwoodson.patches.kick.shared.HermesOp.PUT_BY_ID_STRICT
import io.github.jordanwoodson.patches.kick.shared.HermesOp.RET
import io.github.jordanwoodson.patches.kick.shared.HermesOp.STORE_TO_ENVIRONMENT
import io.github.jordanwoodson.patches.kick.shared.OTA_UPDATES_OFF
import io.github.jordanwoodson.patches.kick.shared.kickHermes
import io.github.jordanwoodson.patches.kick.shared.kickHermesPatch
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

private const val KEY = "force_landscape"

@Suppress("unused")
val forceLandscapePatch = bytecodePatch(
    name = "Force landscape",
    description = "Opens streams and videos in landscape and turns back when you leave." + OTA_UPDATES_OFF,
) {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickHermesPatch)

    execute {
        forceLandscape()
        kickSettings.add(
            SwitchSetting(
                KEY,
                "Force landscape",
                "Turn to landscape when a live stream, video or clip opens, and back when it closes. Kick's rotate " +
                    "button still turns it. Tablets are unchanged.",
                Section.PLAYBACK,
                default = false,
                restart = true,
            ),
        )
    }
}

/**
 * `OrientationLockHandlerContent` is part of the stream, video and clip screens (Kick leaves it out on tablets). It
 * keeps five values: `chatOnly`, then lockOrientation, unlockOrientation and onFullscreenButtonPress of Kick's orientation
 * store, then its focus callback. When the screen opens, or comes back to the front, the callback locks it upright in
 * chat-only mode; otherwise it unlocks it, unless the player's rotate button locked it. When the screen closes, a cleanup
 * locks the app upright again.
 *
 * The callback now presses the rotate button instead of unlocking: onFullscreenButtonPress(LANDSCAPE_LEFT) is what
 * Kick calls for it, so its controls follow and the phone's sensor takes over once it is held that way. The store keeps
 * that lock beyond the screen, and the next one would then stay as it is, so the cleanup unlocks before it locks
 * upright. Both functions keep their length: the constants of expo-screen-orientation are written as numbers there.
 */
private fun forceLandscape() {
    val screen = kickHermes.function("OrientationLockHandlerContent")
    if (listOf("chatOnly", "lockOrientation", "unlockOrientation", "onFullscreenButtonPress") != (0..3).map(screen::selected)) {
        throw PatchException("Kick: the player screen's orientation values changed")
    }
    val undefined = code(LOAD_CONST_UNDEFINED, 0)
    val ret = code(RET, 0)
    fun read(result: Int, from: Int, cache: Int, property: String) = kickHermes.getById(result, from, cache, property)

    val focus = kickHermes.closureUsing(screen, "focus callback", reads = listOf("isLockedFromControlsButton", "PORTRAIT_UP"))
    val lockedByButton = code(LOAD_FROM_ENVIRONMENT, 3, 1, 5) + read(4, 3, 0, "useOrientationStore") +
        read(3, 4, 1, "getState") + code(CALL1, 3, 3, 4) + read(3, 3, 2, "isLockedFromControlsButton")
    val upright = code(LOAD_FROM_ENVIRONMENT, 2, 2, 1) + code(LOAD_FROM_ENVIRONMENT, 1, 1, 3) +
        read(1, 1, 3, "OrientationLock") + read(1, 1, 4, "PORTRAIT_UP")
    val lock = code(CALL2, 1, 2, 0, 1) + ret
    val values = code(GET_PARENT_ENVIRONMENT, 2, 0) + code(LOAD_FROM_ENVIRONMENT, 3, 2, 0) + code(GET_PARENT_ENVIRONMENT, 1, 1)
    kickHermes.replace(
        focus, KEY,
        // if (chatOnly) lockOrientation(PORTRAIT_UP); else if (!isLockedFromControlsButton) unlockOrientation();
        values + code(JMP_TRUE, 0x2e, 3) + lockedByButton + undefined + code(JMP_TRUE, 0x0d, 3) +
            code(LOAD_FROM_ENVIRONMENT, 3, 2, 2) + code(CALL1, 3, 3, 0) + ret + ret + upright + undefined + lock,
        // The same with onFullscreenButtonPress(LANDSCAPE_LEFT); undefined is loaded once, first.
        values + undefined + code(JMP_TRUE, 0x2e, 3) + lockedByButton + code(JMP_TRUE, 0x0f, 3) +
            code(LOAD_FROM_ENVIRONMENT, 3, 2, 3) + code(LOAD_CONST_UINT8, 4, orientationLock("LANDSCAPE_LEFT")) +
            code(CALL2, 3, 3, 0, 4) + ret + upright + lock,
        defaultEnabled = false,
    )

    val effect = kickHermes.closureUsing(screen, "app state effect", reads = listOf("AppState"))
    val cleanup = kickHermes.closureUsing(effect, "cleanup", reads = listOf("remove", "PORTRAIT_UP"))
    val screenValues = code(GET_PARENT_ENVIRONMENT, 1, 1)
    val before = screenValues + code(LOAD_FROM_ENVIRONMENT, 2, 1, 1) + code(GET_PARENT_ENVIRONMENT, 1, 2) +
        code(LOAD_FROM_ENVIRONMENT, 1, 1, 3) + read(1, 1, 1, "OrientationLock") + read(1, 1, 2, "PORTRAIT_UP") +
        undefined + lock
    val after = screenValues + undefined + code(LOAD_FROM_ENVIRONMENT, 2, 1, 2) + code(CALL1, 2, 2, 0) +
        code(LOAD_FROM_ENVIRONMENT, 2, 1, 1) + code(LOAD_CONST_UINT8, 1, orientationLock("PORTRAIT_UP")) + lock
    // What is left over comes after the return.
    kickHermes.replace(cleanup, KEY, before, after.copyOf(before.size), defaultEnabled = false)
}

private fun code(vararg bytes: Int) = ByteArray(bytes.size) { bytes[it].toByte() }

/** The property that the selector behind value [slot] of this component's environment reads. */
private fun HermesFunction.selected(slot: Int): String? {
    val code = kickHermes.instructions(this)
    val store = code.singleOrNull { it.op == STORE_TO_ENVIRONMENT && it.u8(2) == slot } ?: return null
    val selector = code.lastOrNull { it.offset < store.offset && it.op == CREATE_CLOSURE } ?: return null
    val read = kickHermes.instructions(kickHermes.closures(this).first { it.id == selector.u16(3) })
        .mapNotNull { it.propertyId() }.singleOrNull() ?: return null
    return kickHermes.string(read)
}

/** The number of [name] in expo-screen-orientation's OrientationLock, the one of its enums that has ALL. */
private fun orientationLock(name: String): Int {
    val enums = kickHermes.instructions(
        kickHermes.functionUsing("expo-screen-orientation enums", loads = listOf("OrientationLock", "WebOrientation", name)),
    )
    fun writes(property: String, from: Int) = enums.firstOrNull {
        it.offset > from && it.op == PUT_BY_ID_STRICT && it.u16(4) == kickHermes.stringId(property)
    } ?: throw PatchException("Kick: OrientationLock has no $property")
    val write = writes(name, writes("ALL", 0).offset)
    return enums.lastOrNull { it.offset < write.offset && it.op == LOAD_CONST_UINT8 && it.u8(1) == write.u8(2) }?.u8(2)
        ?: throw PatchException("Kick: OrientationLock.$name isn't a number")
}
