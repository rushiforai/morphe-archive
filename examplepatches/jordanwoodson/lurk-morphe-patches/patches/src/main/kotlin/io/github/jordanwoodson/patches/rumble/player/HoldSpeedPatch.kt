package io.github.jordanwoodson.patches.rumble.player

import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.rumble.settings.rumbleSettings
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.EXO_PLAYER
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE_HOLD_SPEED
import io.github.jordanwoodson.patches.rumble.shared.enumConstant
import io.github.jordanwoodson.patches.rumble.shared.enumWith
import io.github.jordanwoodson.patches.rumble.shared.singleMethod
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.compose.parameters
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

private const val KEY = "hold_speed"

/**
 * Rumble's Shorts already play at 2x while a finger is held on them, through the player's own speed setter, which
 * takes the speed and how it was set (Hold or Lock, or nothing for a pick in the menu). It doesn't touch the store
 * that keeps the picked speed, so the video page can use it the same way: RumbleHoldSpeed reads the hold where
 * touches enter the app and calls the setter through its bridged stubs.
 */
@Suppress("unused")
val holdSpeedPatch = bytecodePatch(
    name = "Hold for 2x speed",
    description = "Plays a video at twice the speed while a finger is held on it.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch, activityTouchPatch, pagePlayerPatch)

    execute {
        val page = pagePlayer ?: throw RUMBLE.error("the video page's player wasn't matched")
        val player = page.type
        val speed = enumWith("SPEED_0_25", "NORMAL", "SPEED_2")
        val mode = enumWith("Hold", "Lock")

        fun Method.fields(opcode: Opcode) = implementation?.instructions?.toList().orEmpty()
            .filter { it.opcode == opcode }
            .map { (it as ReferenceInstruction).reference as FieldReference }
        fun isPublic(method: Method) = AccessFlags.PUBLIC.isSet(method.accessFlags) && !AccessFlags.STATIC.isSet(method.accessFlags)
        /** The public method that only returns this field. */
        fun plainGetter(field: FieldReference, what: String) = player.singleMethod(what) { method ->
            isPublic(method) && method.parameterTypes.isEmpty() && method.returnType == field.type &&
                method.implementation?.instructions?.map { it.opcode } == listOf(Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT) &&
                method.fields(Opcode.IGET_OBJECT).single().name == field.name
        }

        val setter = player.singleMethod("player speed setter") {
            isPublic(it) && it.parameters() == listOf(speed.type, mode.type) && it.returnType == "V"
        }
        val speedField = setter.fields(Opcode.IPUT_OBJECT).singleOrNull { it.type == speed.type }
            ?: throw RUMBLE.error("the player's speed setter doesn't keep the speed in one field")
        val getter = plainGetter(speedField, "player speed getter")
        // The setter changes the content's player; an ad plays in the other one.
        val contentField = setter.fields(Opcode.IGET_OBJECT).singleOrNull { it.type == EXO_PLAYER }
            ?: throw RUMBLE.error("the player's speed setter doesn't use one ExoPlayer")
        val content = plainGetter(contentField, "player content ExoPlayer getter")

        // "Can seek" is: the video's kind is a recording, or it is a live stream with rewind that is behind live.
        // The kinds are the singletons of a sealed class.
        val canSeek = player.singleMethod("player can seek") { it.name == page.canSeek.name && it.parameters().isEmpty() && it.returnType == "Z" }
        val kinds = canSeek.fields(Opcode.SGET_OBJECT)
        val kindGetters = canSeek.implementation!!.instructions
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
            .map { (it as ReferenceInstruction).reference as MethodReference }
            .filter { it.returnType != "Z" }
            .distinct()
        val kindGetter = kindGetters.singleOrNull() ?: throw RUMBLE.error("can seek asks for ${kindGetters.size} video kinds")
        if (kinds.size != 2 || kinds[0] == kinds[1] || kinds.any { classDefByOrNull(it.type)?.superclass != kindGetter.returnType }) {
            throw RUMBLE.error("can seek no longer compares the video's kind with recording, then live with rewind")
        }
        val recording = kinds.first()

        val cast = "check-cast p0, ${player.type}\n"
        bridge(RUMBLE_HOLD_SPEED, "speed", "${cast}invoke-virtual { p0 }, ${page.ref(getter)}\nmove-result-object p0\nreturn-object p0")
        bridge(RUMBLE_HOLD_SPEED, "content", "${cast}invoke-virtual { p0 }, ${page.ref(content)}\nmove-result-object p0\nreturn-object p0")
        bridge(
            RUMBLE_HOLD_SPEED,
            "setSpeed",
            "${cast}check-cast p1, ${speed.type}\ncheck-cast p2, ${mode.type}\ninvoke-virtual { p0, p1, p2 }, ${page.ref(setter)}\nreturn-void",
        )
        bridge(RUMBLE_HOLD_SPEED, "twice", "sget-object v0, ${speed.enumConstant("SPEED_2")}\nreturn-object v0", locals = 1)
        bridge(RUMBLE_HOLD_SPEED, "hold", "sget-object v0, ${mode.enumConstant("Hold")}\nreturn-object v0", locals = 1)
        bridge(
            RUMBLE_HOLD_SPEED,
            "recording",
            """
                check-cast p0, ${player.type}
                invoke-virtual { p0 }, ${page.ref(kindGetter)}
                move-result-object p0
                sget-object v0, ${recording.definingClass}->${recording.name}:${recording.type}
                if-eq p0, v0, :recording
                const/4 v0, 0x0
                return v0
                :recording
                const/4 v0, 0x1
                return v0
            """,
            locals = 1,
        )
        Locators.record("rumble.hold_speed.setter", setter)
        Locators.record("rumble.hold_speed.getter", getter)
        Locators.record("rumble.hold_speed.content", content)
        Locators.record("rumble.hold_speed.kind", kindGetter)

        rumbleSettings.add(
            SwitchSetting(
                KEY,
                "Hold for 2x speed",
                "Hold a finger on a video to play it at 2x until you let go. Live streams are unchanged, and Shorts " +
                    "have Rumble's own.",
                Section.PLAYBACK,
                default = false,
            ),
        )
    }
}
