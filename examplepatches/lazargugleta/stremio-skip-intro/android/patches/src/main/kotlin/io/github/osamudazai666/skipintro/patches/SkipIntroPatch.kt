package io.github.osamudazai666.skipintro.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import io.github.osamudazai666.skipintro.patches.Constants.COMPATIBILITY_STREMIO
import io.github.osamudazai666.skipintro.patches.Constants.EXTENSION_CLASS

@Suppress("unused")
val skipIntroPatch = bytecodePatch(
    name = "Skip Intro",
    description = "Skip openings, recaps and credits using chapters, online times or local audio. For Auto and Undo skip, use Stremio Mobile 2.3.2 and open this patch’s settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STREMIO)

    extendWith("extensions/extension.mpe")

    val compare = booleanOption(
        key = "compareAudio",
        title = "Compare episode audio",
        default = true,
        description = "Find repeated openings and endings on the phone. Audio scans read up to 48 MiB per scan on unmetered networks.",
    )
    val quiet = booleanOption(
        key = "quietEnd",
        title = "Land on a quiet pause",
        default = true,
        description = "Check nearby audio on unmetered networks. Land up to two seconds earlier to preserve speech.",
    )

    val actions = listOf("Intro", "Recap", "Credits", "Preview").map { type ->
        stringOption(
            key = "action$type",
            title = "$type action (2.3.2)",
            default = "Button",
            values = listOf("Button", "Auto", "Off").associateWith { it },
            description = "Button waits for a tap. Auto skips once during playback, including the first audio match if five seconds remain to undo. Off hides this segment.",
            required = true,
        )
    }

    execute {
        val scan = "Lio/github/osamudazai666/skipintro/AudioScan;"
        val settings = buildString {
            if (compare.value == false) appendLine("invoke-static {}, $scan->disableComparison()V")
            if (quiet.value == false) appendLine("invoke-static {}, $scan->disableQuiet()V")
        }
        if (PhoneStateFingerprint.matchOrNull() != null) {
            val bridge = "Lio/github/osamudazai666/skipintro/Media3;"
            PhoneStateFingerprint.method.addInstructions(
                0, settings + "invoke-static/range { p1 .. p1 }, $bridge->onPlayer(Ljava/lang/Object;)V",
            )
            PhoneUnloadFingerprint.method.addInstructions(0, "invoke-static {}, $bridge->clear()V")
            val choices = actions.map { it.value }
            val configure = if (choices.all { it == "Button" }) "" else {
                require(choices.all { it == "Button" || it == "Auto" || it == "Off" })
                // setPlayer has two parameter registers. Never overwrite either of them.
                require(PlayerViewFingerprint.method.implementation!!.registerCount > 2)
                val owner = "Lio/github/osamudazai666/skipintro/SegmentActions;"
                """
                    const-string v0, "${choices.joinToString(",")}"
                    invoke-static {v0}, $owner->configure(Ljava/lang/String;)V
                """.trimIndent() + "\n"
            }
            PlayerViewFingerprint.method.addInstructions(
                0, configure + "invoke-static/range { p0 .. p1 }, $bridge->attach(Landroid/widget/FrameLayout;Ljava/lang/Object;)V",
            )
            return@execute
        }

        // 1. Every player state: remember it, and swap in our timestamps when we have them.
        PlayerStateFingerprint.let {
            val moveResult = it.instructionMatches[1]
            val register = moveResult.getInstruction<OneRegisterInstruction>().registerA

            // Later index first, so the earlier index stays valid.
            it.method.addInstructions(
                moveResult.index + 1,
                """
                    invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->introOutro(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                    check-cast v$register, Lcom/stremio/core/models/Player${'$'}IntroOutro;
                """,
            )
            it.method.addInstructions(
                0,
                settings + "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->onPlayer(Ljava/lang/Object;)V",
            )
        }

        // 2. Draw the skip overlay when we have timestamps (premium accounts unchanged).
        SkipOverlayFingerprint.let {
            val moveResult = it.instructionMatches[3]
            val register = moveResult.getInstruction<OneRegisterInstruction>().registerA

            it.method.addInstructions(
                moveResult.index + 1,
                """
                    invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->allowOverlay(Z)Z
                    move-result v$register
                """,
            )
        }

        // 3. Draw our own Netflix-style buttons from the overlay's inputs, and keep Stremio's hidden.
        SkipOverlayComposableFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p12 }, $EXTENSION_CLASS->onOverlay(Ljava/lang/Object;JJLjava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;ZLjava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
            """,
        )
        SkipOverlayVisibleFingerprint.method.addInstructions(
            0,
            """
                const/4 p1, 0x0
            """,
        )

        // 4. Let the segments through when they come from our sources (premium users unchanged).
        SkipSegmentsFingerprint.let {
            val moveResult = it.instructionMatches[2]
            val register = moveResult.getInstruction<OneRegisterInstruction>().registerA

            it.method.addInstructions(
                moveResult.index + 1,
                """
                    invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->allow(Z)Z
                    move-result v$register
                """,
            )
        }
    }
}
