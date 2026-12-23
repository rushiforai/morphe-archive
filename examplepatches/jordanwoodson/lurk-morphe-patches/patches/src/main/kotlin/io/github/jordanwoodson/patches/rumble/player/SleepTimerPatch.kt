package io.github.jordanwoodson.patches.rumble.player

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import io.github.jordanwoodson.patches.rumble.playback.QualitySwitchFingerprint
import io.github.jordanwoodson.patches.rumble.settings.rumbleSettings
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.EXO_PLAYER
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE_PLAYBACK
import io.github.jordanwoodson.patches.rumble.shared.media3Player
import io.github.jordanwoodson.patches.rumble.shared.playWhenReadyGetter
import io.github.jordanwoodson.patches.rumble.shared.playerServiceListener
import io.github.jordanwoodson.patches.rumble.shared.single
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstruction
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.argumentRegister
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.settings.ChoiceSetting
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.thisRegister

private const val PAUSE = "lurkPause"
private const val PLAY_WHEN_READY = "lurkPlayWhenReady"

@Suppress("unused")
val sleepTimerPatch = bytecodePatch(
    name = "Sleep timer",
    description = "Pauses playback after a set time, counted from when playback starts or resumes.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch)

    execute {
        // "Not playing" is also what a stream that buffers reports, so the extension asks the player's
        // playWhenReady (addListenerPause) to tell a stall from a pause: a stall must not restart the timer.
        val listener = playerServiceListener()
        mutableClassDefBy(listener).methods.single {
            it.parameterTypes.map(CharSequence::toString) == listOf("Z") && it.returnType == "V"
        }.apply {
            // The listener and its one argument, which follow each other.
            addInstruction(
                0,
                "invoke-static/range { v${thisRegister()} .. v${argumentRegister(0, "Z")} }, " +
                    "$RUMBLE_PLAYBACK->onPlayingChanged(Ljava/lang/Object;Z)V",
            )
        }
        mutableClassDefBy(listener).methods.single {
            it.parameterTypes.map(CharSequence::toString) == listOf("I") && it.returnType == "V"
        }.apply {
            addInstruction(
                0,
                "invoke-static/range { v${thisRegister()} .. v${argumentRegister(0, "I")} }, " +
                    "$RUMBLE_PLAYBACK->onPlaybackState(Ljava/lang/Object;I)V",
            )
        }

        val pause = addListenerPause(listener)
        followCast(listener, pause)

        // The same choices as Twitch's Sleep timer.
        rumbleSettings.add(
            ChoiceSetting(
                "sleep_timer",
                "Sleep timer",
                "Pauses playback this long after it last started or resumed, including background play.",
                Section.PLAYBACK,
                "0",
                listOf(
                    "Off" to "0", "15 minutes" to "15", "30 minutes" to "30", "45 minutes" to "45",
                    "1 hour" to "60", "1.5 hours" to "90", "2 hours" to "120",
                ),
            ),
        )
    }
}

/**
 * Lets the extension pause Rumble's player through the listener SleepTimer was handed: a public static
 * lurkPause(listener) on the listener class reads its service, the service's player, and calls the pause that
 * Rumble's media session uses (its player's override of Media3's Player.pause()). The listener's service field
 * is package-private, so the extension can't read it itself. Returns the name of Media3's pause().
 */
private fun BytecodePatchContext.addListenerPause(listener: ClassDef): String {
    // Media3's Player interface and its pause(): BasePlayer's final ()V method that is setPlayWhenReady(false).
    val player = media3Player()
    val pauses = mutableSetOf<String>()
    classDefForEach { classDef ->
        if (player !in classDef.interfaces) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            if (method.parameterTypes.isNotEmpty() || method.returnType != "V" || code.size != 3) return@forEach
            val call = (code[1] as? ReferenceInstruction)?.reference as? MethodReference
            if (code[0].opcode == Opcode.CONST_4 && (code[0] as NarrowLiteralInstruction).narrowLiteral == 0 &&
                code[1].opcode == Opcode.INVOKE_INTERFACE && call?.definingClass == player &&
                call.parameterTypes.map(CharSequence::toString) == listOf("Z") && code[2].opcode == Opcode.RETURN_VOID
            ) {
                pauses += method.name
            }
        }
    }
    val pause = pauses.singleOrNull() ?: throw PatchException("Rumble: expected one Media3 pause(), found $pauses")

    // Rumble's player (RumblePlayer) and the media session's player, an inner class of the service overriding
    // pause() with a call to Rumble's own pause.
    val rumblePlayer = QualitySwitchFingerprint.single("player quality switch").classDef.type
    val rumblePauses = mutableSetOf<String>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith(PLAYER_SERVICE.removeSuffix(";") + "$")) return@classDefForEach
        classDef.methods.filter { it.name == pause && it.parameterTypes.isEmpty() && it.returnType == "V" }.forEach { method ->
            method.implementation?.instructions?.forEach { instruction ->
                val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEach
                if (instruction.opcode == Opcode.INVOKE_VIRTUAL && call.definingClass == rumblePlayer &&
                    call.parameterTypes.isEmpty() && call.returnType == "V"
                ) {
                    rumblePauses += call.name
                }
            }
        }
    }
    val rumblePause = rumblePauses.singleOrNull()
        ?: throw PatchException("Rumble: expected the media session's pause to call one player method, found $rumblePauses")
    Locators.record("rumble.sleep_timer.listener", listener.type)
    Locators.record("rumble.sleep_timer.player_pause", "$rumblePlayer->$rumblePause()V")

    val serviceField = listener.fields.singleOrNull { it.type == PLAYER_SERVICE && !AccessFlags.STATIC.isSet(it.accessFlags) }
        ?: throw PatchException("Rumble: the player service listener has no service field")
    val accessor = classDefBy(PLAYER_SERVICE).methods.singleOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) && AccessFlags.PUBLIC.isSet(it.accessFlags) &&
            it.parameterTypes.map(CharSequence::toString) == listOf(PLAYER_SERVICE) && it.returnType == rumblePlayer
    } ?: throw PatchException("Rumble: no public accessor for the player service's player")

    mutableClassDefBy(listener).methods.add(
        ImmutableMethod(
            listener.type,
            PAUSE,
            listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, null)),
            "Z",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    instance-of v0, p0, ${listener.type}
                    if-eqz v0, :none
                    check-cast p0, ${listener.type}
                    iget-object v0, p0, ${listener.type}->${serviceField.name}:$PLAYER_SERVICE
                    if-eqz v0, :none
                    invoke-static { v0 }, $PLAYER_SERVICE->${accessor.name}($PLAYER_SERVICE)$rumblePlayer
                    move-result-object v0
                    if-eqz v0, :none
                    invoke-virtual { v0 }, $rumblePlayer->$rumblePause()V
                    const/4 v0, 0x1
                    return v0
                    :none
                    const/4 v0, 0x0
                    return v0
                """,
            )
        },
    )
    bridge(
        RUMBLE_PLAYBACK,
        "pausePlayer",
        """
            invoke-static { p0 }, ${listener.type}->$PAUSE(Ljava/lang/Object;)Z
            move-result p0
            return p0
        """,
    )

    val playWhenReady = playWhenReadyGetter(player)

    // The ExoPlayer the service puts this listener on: in the service method that makes the listener, the one
    // call of a no-argument method of Rumble's player that returns an ExoPlayer. (Rumble's player has a second
    // ExoPlayer, which the listener isn't on.)
    val exoPlayers = mutableSetOf<String>()
    classDefBy(PLAYER_SERVICE).methods.forEach { method ->
        val code = method.implementation?.instructions?.toList() ?: return@forEach
        if (code.none { it.opcode == Opcode.NEW_INSTANCE &&
                ((it as ReferenceInstruction).reference as? TypeReference)?.type == listener.type }) return@forEach
        code.forEach { instruction ->
            val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEach
            if (instruction.opcode == Opcode.INVOKE_VIRTUAL && call.definingClass == rumblePlayer &&
                call.parameterTypes.isEmpty() && call.returnType == EXO_PLAYER
            ) {
                exoPlayers += call.name
            }
        }
    }
    val exoPlayer = exoPlayers.singleOrNull()
        ?: throw PatchException("Rumble: expected the service to put its listener on one ExoPlayer, found $exoPlayers")
    Locators.record("rumble.sleep_timer.play_when_ready", "$player->$playWhenReady()Z")
    Locators.record("rumble.sleep_timer.listened_player", "$rumblePlayer->$exoPlayer()$EXO_PLAYER")

    // lurkPlayWhenReady(listener): the listener's service, its player, that ExoPlayer, playWhenReady. False
    // when any of them is gone, which the extension takes as stopped.
    mutableClassDefBy(listener).methods.add(
        ImmutableMethod(
            listener.type,
            PLAY_WHEN_READY,
            listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, null)),
            "Z",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    instance-of v0, p0, ${listener.type}
                    if-eqz v0, :none
                    check-cast p0, ${listener.type}
                    iget-object v0, p0, ${listener.type}->${serviceField.name}:$PLAYER_SERVICE
                    if-eqz v0, :none
                    invoke-static { v0 }, $PLAYER_SERVICE->${accessor.name}($PLAYER_SERVICE)$rumblePlayer
                    move-result-object v0
                    if-eqz v0, :none
                    invoke-virtual { v0 }, $rumblePlayer->$exoPlayer()$EXO_PLAYER
                    move-result-object v0
                    if-eqz v0, :none
                    invoke-interface { v0 }, $player->$playWhenReady()Z
                    move-result v0
                    return v0
                    :none
                    const/4 v0, 0x0
                    return v0
                """,
            )
        },
    )
    bridge(
        RUMBLE_PLAYBACK,
        "playWhenReady",
        """
            invoke-static { p0 }, ${listener.type}->$PLAY_WHEN_READY(Ljava/lang/Object;)Z
            move-result p0
            return p0
        """,
    )
    return pause
}

/**
 * Casting: Rumble's player hears whether the TV plays from the listeners it puts on the cast players (Google Cast,
 * Roku and Fire TV), through one method that takes a boolean; it also gets false when casting ends. The timer
 * follows that method, and pauses the TV through the cast manager's Media3 player.
 */
private fun BytecodePatchContext.followCast(listener: ClassDef, pause: String) {
    val player = media3Player()
    val rumblePlayer = QualitySwitchFingerprint.single("player quality switch").classDef.type
    val listenerInterface = listener.interfaces.single()
    val playingChanged = listener.methods.single {
        it.parameterTypes.map(CharSequence::toString) == listOf("Z") && it.returnType == "V"
    }.name

    // The cast players' listeners: outside Rumble's player and its service, telling Rumble's player.
    val hears = mutableSetOf<String>()
    classDefForEach { classDef ->
        if (listenerInterface !in classDef.interfaces) return@classDefForEach
        if (classDef.type.startsWith(rumblePlayer.removeSuffix(";")) || classDef.type.startsWith(PLAYER_SERVICE.removeSuffix(";"))) {
            return@classDefForEach
        }
        classDef.methods.filter {
            it.name == playingChanged && it.parameterTypes.map(CharSequence::toString) == listOf("Z") && it.returnType == "V"
        }.forEach { method ->
            method.implementation?.instructions?.forEach { instruction ->
                val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEach
                if (call.definingClass == rumblePlayer && call.returnType == "V" &&
                    call.parameterTypes.map(CharSequence::toString) == listOf("Z")
                ) {
                    hears += call.name
                }
            }
        }
    }
    val castPlaying = hears.singleOrNull()
        ?: throw PatchException("Rumble: expected the cast listeners to call one method of the player, found $hears")
    mutableClassDefBy(rumblePlayer).methods.single {
        it.name == castPlaying && it.parameterTypes.map(CharSequence::toString) == listOf("Z") && it.returnType == "V"
    }.apply {
        val playing = argumentRegister(0, "Z")
        addInstruction(0, "invoke-static/range { v$playing .. v$playing }, $RUMBLE_PLAYBACK->onCastPlaying(Z)V")
    }

    // The cast manager: a Kotlin object with a method that gives the Media3 player of the device in use, and one
    // that says whether there is a device, which asks the Google Cast player among others.
    val managers = mutableListOf<Triple<String, String, String>>()
    classDefForEach { classDef ->
        val instance = classDef.fields.singleOrNull { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == classDef.type }
            ?: return@classDefForEach
        val current = classDef.methods.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == player
        } ?: return@classDefForEach
        val castPlayers = current.calls().map { it.returnType }.toSet()
        val connected = classDef.methods.filter { method ->
            method.parameterTypes.isEmpty() && method.returnType == "Z" &&
                method.calls().any { it.definingClass in castPlayers && it.returnType == "Z" && it.parameterTypes.isEmpty() }
        }.singleOrNull() ?: return@classDefForEach
        managers += Triple("${classDef.type}->${instance.name}:${classDef.type}", current.name, connected.name)
    }
    val (instance, current, connected) = managers.singleOrNull()
        ?: throw PatchException("Rumble: expected one cast manager, found $managers")
    val manager = instance.substringBefore("->")
    val playWhenReady = playWhenReadyGetter(player)
    Locators.record("rumble.sleep_timer.cast_playing", "$rumblePlayer->$castPlaying(Z)V")
    Locators.record("rumble.sleep_timer.cast_player", "$manager->$current()$player")
    Locators.record("rumble.sleep_timer.cast_connected", "$manager->$connected()Z")

    bridge(
        RUMBLE_PLAYBACK,
        "castSetToPlay",
        """
            sget-object v0, $instance
            invoke-virtual { v0 }, $manager->$connected()Z
            move-result v1
            if-eqz v1, :none
            invoke-virtual { v0 }, $manager->$current()$player
            move-result-object v0
            if-eqz v0, :none
            invoke-interface { v0 }, $player->$playWhenReady()Z
            move-result v0
            return v0
            :none
            const/4 v0, 0x0
            return v0
        """,
        2,
    )
    bridge(
        RUMBLE_PLAYBACK,
        "pauseCast",
        """
            sget-object v0, $instance
            invoke-virtual { v0 }, $manager->$current()$player
            move-result-object v0
            if-eqz v0, :none
            invoke-interface { v0 }, $player->$pause()V
            const/4 v0, 0x1
            return v0
            :none
            const/4 v0, 0x0
            return v0
        """,
        1,
    )
}

private fun Method.calls(): List<MethodReference> =
    implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.orEmpty()
