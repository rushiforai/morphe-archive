package semicoloncolonel.mobilestream.patches.tubi.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element
import semicoloncolonel.mobilestream.patches.tubi.shared.Constants

// Tubi 10.48.0 already plays its own subtitles as separate SRT files. Its
// media item factory (a static method that logs "VideoApiMediaItemFactory.
// createMediaItem failed") turns each entry of VideoApi.getSubtitles() into a
// Media3 subtitle configuration, and Media3 merges them with the video. The
// captions menu lists the same entries, and choosing one selects the text
// track whose label or language matches the entry's language.
//
// The patch adds one entry for a file the user picks:
// 1. VideoApi.getSubtitles() also returns the picked file, for the title it
//    was picked for (LocalSubtitles.subtitles).
// 2. The captions menu, in the player settings view model (the class whose
//    speed labels include "Slowest(0.5x)"), gets a "Load subtitle file" row.
//    Its list method remembers the title and adds the row; its select method
//    opens the system file picker when that row is chosen.
// 3. Tubi's PlayerView.setPlayer() hands the player to the extension, and the
//    extension's buildMediaItem calls the media item factory, so the title
//    reloads at the same position with the new track.
//
// Tubi's player reads subtitles through an OkHttp-only data source, which
// cannot open file:// or content:// addresses, so LocalSubtitleServer serves
// the file on 127.0.0.1. Tubi's network security config allows cleartext.

private const val EXTENSION = "Lsemicoloncolonel/mobilestream/extension/tubi/LocalSubtitles;"
private const val PICKER = "semicoloncolonel.mobilestream.extension.tubi.LocalSubtitlePickerActivity"
private const val VIDEO_API = "Lcom/tubitv/core/api/models/VideoApi;"
private const val SUBTITLE = "Lcom/tubitv/core/api/models/Subtitle;"
private const val MEDIA_ITEM = "Landroidx/media3/common/MediaItem;"

internal object GetSubtitlesFingerprint : Fingerprint(
    definingClass = VIDEO_API,
    name = "getSubtitles",
    returnType = "Ljava/util/List;",
    parameters = listOf(),
)

// A second getter for the same field. The captions menu reads it to decide
// which row to check.
internal object GetSubtitleFingerprint : Fingerprint(
    definingClass = VIDEO_API,
    name = "getSubtitle",
    returnType = "Ljava/util/List;",
    parameters = listOf(),
)

internal object CreateMediaItemFingerprint : Fingerprint(
    returnType = MEDIA_ITEM,
    parameters = listOf(VIDEO_API),
    strings = listOf("VideoApiMediaItemFactory.createMediaItem failed"),
)

internal object TubiPlayerViewSetPlayerFingerprint : Fingerprint(
    definingClass = "Lcom/tubi/android/player/core/layout/PlayerView;",
    name = "setPlayer",
    returnType = "V",
    parameters = listOf("Landroidx/media3/common/Player;"),
)

internal object BuildMediaItemStubFingerprint : Fingerprint(
    definingClass = EXTENSION,
    name = "buildMediaItem",
    returnType = "Ljava/lang/Object;",
)

internal object PlaybackSpeedLabelsFingerprint : Fingerprint(
    returnType = "Ljava/util/Map;",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Slowest(0.5x)"),
)

private val localSubtitlePickerPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val activity = document.createElement("activity")
            activity.setAttribute("android:name", PICKER)
            activity.setAttribute("android:exported", "false")
            activity.setAttribute("android:excludeFromRecents", "true")
            activity.setAttribute("android:screenOrientation", "behind")
            activity.setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            application.appendChild(activity)
        }
    }
}

@Suppress("unused")
val loadLocalSubtitlesPatch = bytecodePatch(
    name = "Load local subtitles",
    description = "Adds \"Load subtitle file\" to the player's captions menu, " +
        "to play a title with an SRT or WebVTT file from the phone.",
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(localSubtitlePickerPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Every subtitle list Tubi reads for a title.
        listOf(GetSubtitlesFingerprint.method, GetSubtitleFingerprint.method).forEach { method ->
            val instructions = method.implementation!!.instructions.toList()
            instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }.asReversed().forEach { index ->
                    val register = (instructions[index] as OneRegisterInstruction).registerA
                    method.addInstructions(
                        index,
                        """
                            invoke-static { v$register }, $EXTENSION->subtitles(Ljava/util/List;)Ljava/util/List;
                            move-result-object v$register
                        """,
                    )
                }
            // The getter writes its result over p0, so the title is taken first.
            method.addInstructions(0, "invoke-static { p0 }, $EXTENSION->enterSubtitles(Ljava/lang/Object;)V")
        }

        // 2. The captions menu, in the player settings view model.
        val settings = mutableClassDefBy(PlaybackSpeedLabelsFingerprint.classDef.type)

        val list = settings.methods.singleOrNull { method ->
            method.returnType == "Ljava/util/ArrayList;" && method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.any { it.callsGetSubtitles() } == true
        } ?: throw PatchException("Load local subtitles: captions menu list not found")
        list.implementation!!.instructions.toList().let { instructions ->
            instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }.asReversed().forEach { index ->
                    val register = (instructions[index] as OneRegisterInstruction).registerA
                    list.addInstructions(
                        index,
                        "invoke-static { v$register }, $EXTENSION->addMenuEntry(Ljava/util/ArrayList;)V",
                    )
                }
            val call = instructions.indexOfFirst { it.callsGetSubtitles() }
            val video = (instructions[call] as FiveRegisterInstruction).registerC
            list.addInstructions(
                call,
                "invoke-static { v$video }, $EXTENSION->rememberMenuVideo(Ljava/lang/Object;)V",
            )
        }

        val select = settings.methods.singleOrNull { method ->
            method.returnType == "V" && method.parameterTypes.map { it.toString() } == listOf(SUBTITLE)
        } ?: throw PatchException("Load local subtitles: captions menu selection not found")
        // v0 is a local the method sets before it reads it.
        select.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p1 }, $EXTENSION->onSelected(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :msp_keep
                return-void
            """,
            ExternalLabel("msp_keep", select.getInstruction(0)),
        )

        // 3. The player to reload, and the factory to reload it with.
        TubiPlayerViewSetPlayerFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, $EXTENSION->onPlayer(Ljava/lang/Object;)V",
        )

        val factory = CreateMediaItemFingerprint.method
        BuildMediaItemStubFingerprint.method.addInstructions(
            0,
            """
                check-cast p0, $VIDEO_API
                invoke-static { p0 }, ${factory.definingClass}->${factory.name}($VIDEO_API)$MEDIA_ITEM
                move-result-object p0
                return-object p0
            """,
        )
    }
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.callsGetSubtitles(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL) return false
    val reference = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return reference.definingClass == VIDEO_API && reference.name == "getSubtitles"
}
