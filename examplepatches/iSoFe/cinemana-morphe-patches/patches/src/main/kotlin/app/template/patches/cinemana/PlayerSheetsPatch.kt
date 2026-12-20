package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val EXTENSION_CLASS = "Lapp/template/extension/PlayerSheets;"

private const val CONTROLS_LAYOUT = "res/layout/cinemana_playback_control_view.xml"

private object PlayerSheetsOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/player/VideoPlayerActivity;",
    name = "onResume",
)

private const val PLAYER92 = "Lcom/shabakaty/cinemana/player/CinemanaPlayerView;"
private const val CONTROLLER92 = "Lcom/shabakaty/cinemana/player/CinemanaPlayerControllerView;"
private const val VISUAL92 = "Lapp/template/extension/PlayerVisuals92;"
private object SeekVisual92 : Fingerprint(definingClass = PLAYER92, name = "A", parameters = listOf("I"))
private object EpisodeClose94 : Fingerprint(definingClass = CONTROLLER92, name = "B", parameters = emptyList())
private object EpisodeAttach94 : Fingerprint(definingClass = CONTROLLER92, name = "onAttachedToWindow", parameters = emptyList())
private const val EPISODES94 = "Lapp/template/extension/PlayerEpisodeControls94;"
private object EpisodeToggle92 : Fingerprint(definingClass = CONTROLLER92, name = "j", parameters = emptyList())

/** Subtitles: first slot of the left group. Quality: last slot of the right group. */
private val sheetButtonsResourcePatch = patch {
    dependsOn(speedPanelPatch)

    execute {
        resourceXml(CONTROLS_LAYOUT).use { layout ->
            // Retain native view IDs/types/binding tags. GONE is never overridden by
            // the native FastForwardRewindButton (it only animates alpha/enabled).
            fun find(name: String) = layout.elements().firstOrNull {
                it.attribute("android:id")?.endsWith("/$name") == true
            } ?: throw PatchException("Stage94 missing control $name")
            for (name in listOf("fast_forward", "rewind")) {
                find(name).apply {
                    setAttribute("android:visibility", "gone")
                    setAttribute("android:clickable", "false")
                    setAttribute("android:focusable", "false")
                    setAttribute("android:importantForAccessibility", "noHideDescendants")
                }
            }
            find("previous_episode").apply {
                setAttribute("app:layout_constraintEnd_toStartOf", "@id/play_pause")
                setAttribute("app:layout_constraintTop_toTopOf", "@id/play_pause")
                setAttribute("app:layout_constraintBottom_toBottomOf", "@id/play_pause")
                setAttribute("app:layout_constraintHorizontal_bias", "0.75")
            }
            find("next_episode").apply {
                setAttribute("app:layout_constraintStart_toEndOf", "@id/play_pause")
                setAttribute("app:layout_constraintTop_toTopOf", "@id/play_pause")
                setAttribute("app:layout_constraintBottom_toBottomOf", "@id/play_pause")
                setAttribute("app:layout_constraintHorizontal_bias", "0.25")
            }

            layout.root.appendChild("ImageView") {
                setAttribute("android:id", "@+id/player_quality")
                setAttribute("android:layout_width", "38dp")
                setAttribute("android:layout_height", "38dp")
                setAttribute("android:layout_marginEnd", "8dp")
                setAttribute("android:padding", "8dp")
                setAttribute("android:background", "@drawable/ripple")
                setAttribute("android:scaleType", "fitCenter")
                setAttribute("android:contentDescription", "Quality")
                setAttribute("app:layout_constraintEnd_toEndOf", "parent")
                setAttribute("app:layout_constraintTop_toTopOf", "@id/player_buttons_guideline")
                setAttribute("app:layout_constraintBottom_toTopOf", "@id/player_buttons_guideline")
            }

            layout.root.appendChild("ImageView") {
                setAttribute("android:id", "@+id/player_subtitles")
                setAttribute("android:layout_width", "38dp")
                setAttribute("android:layout_height", "38dp")
                setAttribute("android:layout_marginStart", "8dp")
                setAttribute("android:padding", "8dp")
                setAttribute("android:background", "@drawable/ripple")
                setAttribute("android:scaleType", "fitCenter")
                setAttribute("android:contentDescription", "Subtitles")
                setAttribute("app:layout_constraintStart_toStartOf", "parent")
                setAttribute("app:layout_constraintTop_toTopOf", "@id/player_buttons_guideline")
                setAttribute("app:layout_constraintBottom_toTopOf", "@id/player_buttons_guideline")
            }
        }
    }
}

@Suppress("unused")
val playerSheetsPatch = patch(
    name = "Player quality and subtitles buttons",
    description = "Adds quality and subtitles buttons to the bottom row of the player. " +
        "They open the same pages as the player settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)

    dependsOn(sheetButtonsResourcePatch)

    extendWith("extensions/extension.mpe")

    execute {
        // Preserve native seek animation and its actual playback callback, including Stage91's
        // configured interval. The extension only paints a separate feedback view.
        val seek = SeekVisual92.method
        val code = seek.implementation!!.instructions.toList()
        val matches = code.indices.filter { index ->
            val ref = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.definingClass == PLAYER92 && ref.name == "setSeekString" && ref.returnType == "V" &&
                ref.parameterTypes.map { it.toString() } == listOf("I")
        }
        val seekCall = matches.singleOrNull() ?: throw PatchException("Native seek visual changed")
        val args = code[seekCall] as? FiveRegisterInstruction
        if (seek.implementation!!.registerCount != 5 || code[seekCall].opcode != Opcode.INVOKE_DIRECT ||
            args == null || args.registerCount != 2 || args.registerC != 3 || args.registerD != 4 ||
            code.last().opcode != Opcode.RETURN_VOID)
            throw PatchException("Native seek registers changed")
        seek.addInstruction(seekCall + 1,
            "invoke-static/range { p0 .. p1 }, $VISUAL92->seek(Landroid/view/View;I)V")

        // Native B CLOSES the episode list (D=true/hidden); j toggles it.
        // Sync on the actual native open/close branches, including nested B on close.
        val close = EpisodeClose94.method
        val closeCode = close.implementation!!.instructions.toList()
        val toggle = EpisodeToggle92.method
        val toggleCode = toggle.implementation!!.instructions.toList()
        val attach = EpisodeAttach94.method
        val attachCode = attach.implementation!!.instructions.toList()
        fun containsCall(code: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>, owner: String, name: String): Boolean =
            code.any { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass == owner && ref.name == name
            }
        fun containsField(code: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>, owner: String, name: String): Boolean =
            code.any { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                ref != null && ref.definingClass == owner && ref.name == name
            }
        fun singleReturn(code: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>) =
            code.lastOrNull()?.opcode == Opcode.RETURN_VOID && code.count { it.opcode == Opcode.RETURN_VOID } == 1
        if (close.implementation!!.registerCount != 9 || !singleReturn(closeCode) ||
            !containsField(closeCode, "Ljava/lang/Boolean;", "TRUE") ||
            !containsField(closeCode, "Lcom/shabakaty/downloader/q10;", "D") ||
            !containsCall(closeCode, "Lcom/shabakaty/downloader/xv2;", "setValue") ||
            toggle.implementation!!.registerCount != 9 || !singleReturn(toggleCode) ||
            !containsField(toggleCode, "Ljava/lang/Boolean;", "FALSE") ||
            !containsField(toggleCode, "Lcom/shabakaty/downloader/q10;", "D") ||
            !containsCall(toggleCode, CONTROLLER92, "B") ||
            !containsCall(toggleCode, "Lcom/shabakaty/downloader/xv2;", "setValue") ||
            !singleReturn(attachCode) || !containsCall(attachCode, CONTROLLER92, "C") ||
            !containsCall(attachCode, CONTROLLER92, "E"))
            throw PatchException("Stage94 native episode visibility methods changed")
        // Inject immediately after the native overlay visibility calls, not at a
        // shared return label: j's opening branch jumps directly to that label.
        fun uniqueCall(code: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>, owner: String, name: String): Int =
            code.indices.filter { index ->
                val ref = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass == owner && ref.name == name
            }.singleOrNull() ?: throw PatchException("Stage94 expected one $owner->$name")
        val closeAt = uniqueCall(closeCode, "Lcom/shabakaty/downloader/s45;", "j")
        val openAt = uniqueCall(toggleCode, "Lcom/shabakaty/downloader/s45;", "l")
        val attachAt = uniqueCall(attachCode, CONTROLLER92, "E")
        val sync = "invoke-static/range { p0 .. p0 }, $EPISODES94->sync(Landroid/view/View;)V"
        close.addInstruction(closeAt + 1, sync)
        toggle.addInstruction(openAt + 1, sync)
        attach.addInstruction(attachAt + 1, sync)

        PlayerSheetsOnResumeFingerprint.method.addInstruction(
            0,
            "invoke-static {p0}, $EXTENSION_CLASS->attach(Landroid/app/Activity;)V"
        )
    }
}
