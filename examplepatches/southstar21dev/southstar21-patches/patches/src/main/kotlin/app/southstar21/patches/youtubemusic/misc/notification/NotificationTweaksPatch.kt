package app.southstar21.patches.youtubemusic.misc.notification

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicPatch
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicSharedExtensionPatch
import app.southstar21.patches.youtubemusic.misc.playback.playingSongPatch
import app.southstar21.util.extensionMethod
import app.southstar21.util.markExtensionIncluded
import app.southstar21.util.optionalHook
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/youtubemusic/notification/NotificationTweaksPatch;"

private const val QUALITY_CLASS = "Lapp/southstar21/extension/youtubemusic/player/AudioQuality;"

private const val PATCH_NAME = "Notification tweaks"

private const val EXTENSION_PACKAGE = "app.southstar21.extension.youtubemusic.notification"
private const val WALLPAPER_XML = "southstar21_album_art_wallpaper"

/**
 * The album art live wallpaper (a service the system binds, only with BIND_WALLPAPER) and the
 * activity that opens the photo picker for its picture when nothing plays.
 */
private val lockScreenArtManifestPatch = resourcePatch {
    execute {
        get("res/xml").mkdirs()
        get("res/xml/$WALLPAPER_XML.xml").writeText(
            """<?xml version="1.0" encoding="utf-8"?>
            |<wallpaper xmlns:android="http://schemas.android.com/apk/res/android" />
            |
            """.trimMargin(),
        )
        document("AndroidManifest.xml").use { document ->
            val application = document.documentElement.getElementsByTagName("application").item(0) as Element
            val service = document.createElement("service").apply {
                setAttribute("android:name", "$EXTENSION_PACKAGE.AlbumArtWallpaper")
                setAttribute("android:label", "YouTube Music album art")
                setAttribute("android:exported", "true")
                setAttribute("android:permission", "android.permission.BIND_WALLPAPER")
            }
            val filter = document.createElement("intent-filter")
            filter.appendChild(
                document.createElement("action").apply {
                    setAttribute("android:name", "android.service.wallpaper.WallpaperService")
                },
            )
            service.appendChild(filter)
            service.appendChild(
                document.createElement("meta-data").apply {
                    setAttribute("android:name", "android.service.wallpaper")
                    setAttribute("android:resource", "@xml/$WALLPAPER_XML")
                },
            )
            application.appendChild(service)
            application.appendChild(
                document.createElement("activity").apply {
                    setAttribute("android:name", "$EXTENSION_PACKAGE.LockScreenPicturePicker")
                    setAttribute("android:exported", "false")
                    setAttribute("android:excludeFromRecents", "true")
                    setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                },
            )
        }
    }
}

@Suppress("unused")
val youTubeMusicNotificationTweaksPatch = youTubeMusicPatch(
    name = PATCH_NAME,
    description = "Puts the repeat button in the playback notification where the like button was (Android 13 " +
        "and up), can leave the album art out of the notification and the lock screen, with a plain color " +
        "in its place, and adds a live wallpaper that shows the album art on the lock screen. Pick them in " +
        "the southstar21 Patches menu in the top bar.",
    default = false,
) {
    dependsOn(youTubeMusicSharedExtensionPatch, lockScreenArtManifestPatch, playingSongPatch)

    execute {
        // The custom buttons: the list is read once, then walked. Pass it through the extension
        // right after it's read, and tell the extension how to ask each button for its name.
        CustomActionsFingerprint.method.apply {
            val listIndex = instructions.indexOfFirst { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                instruction.opcode == Opcode.INVOKE_INTERFACE && ref != null &&
                    ref.returnType == "Ljava/util/List;" && ref.parameterTypes.isEmpty()
            }
            val moveResult = instructions.getOrNull(listIndex + 1)
            if (listIndex < 0 || moveResult?.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Couldn't find the list of notification buttons")
            }
            // A button's action name is what the CustomAction it becomes is built with (its first
            // argument): the last ()String interface call before it that gives that register.
            val customAction = instructions.withIndex().firstOrNull { (index, instruction) ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                index > listIndex && instruction.opcode == Opcode.INVOKE_DIRECT && ref != null &&
                    ref.name == "<init>" && ref.definingClass.endsWith("PlaybackStateCompat\$CustomAction;")
            } ?: throw PatchException("Couldn't find where the notification buttons are built")
            val actionRegister = (customAction.value as? FiveRegisterInstruction)?.registerD
                ?: throw PatchException("Couldn't find the notification buttons' names")
            val nameCall = (customAction.index - 1 downTo listIndex).firstNotNullOfOrNull { index ->
                val result = instructions[index + 1]
                val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                ref?.takeIf {
                    instructions[index].opcode == Opcode.INVOKE_INTERFACE &&
                        it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty() &&
                        result.opcode == Opcode.MOVE_RESULT_OBJECT &&
                        (result as OneRegisterInstruction).registerA == actionRegister
                }
            } ?: throw PatchException("Couldn't find the notification buttons' names")
            val list = (moveResult as OneRegisterInstruction).registerA
            addInstructions(
                listIndex + 2,
                """
                    invoke-static/range { v$list .. v$list }, $EXTENSION_CLASS->customActions(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$list
                """,
            )
            Fingerprint(
                definingClass = EXTENSION_CLASS,
                name = "actionNameMethod",
                returnType = "Ljava/lang/String;",
                parameters = listOf(),
            ).method.addInstructions(
                0,
                """
                    const-string v0, "${nameCall.name}"
                    return-object v0
                """,
            )
        }

        // The session's metadata, right before it's handed to the system, and the session itself
        // (the album art wallpaper follows its playback state).
        SessionMetadataFingerprint.method.apply {
            val index = instructions.indexOfFirst { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass == "Landroid/media/session/MediaSession;" && ref.name == "setMetadata"
            }
            val call = instructions.getOrNull(index) as? FiveRegisterInstruction
                ?: throw PatchException("Couldn't find where the session's metadata is set")
            val session = call.registerC
            val metadata = call.registerD
            addInstructions(
                index,
                """
                    invoke-static/range { v$session .. v$session }, $EXTENSION_CLASS->session(Landroid/media/session/MediaSession;)V
                    invoke-static/range { v$metadata .. v$metadata }, $EXTENSION_CLASS->metadata(Landroid/media/MediaMetadata;)Landroid/media/MediaMetadata;
                    move-result-object v$metadata
                """,
            )
        }

        // The notification's large icon: the art is read from the player and set only if not null.
        PlaybackNotificationFingerprint.method.apply {
            val index = instructions.indexOfFirst { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.returnType == "Landroid/graphics/Bitmap;" && ref.parameterTypes.isEmpty()
            }
            val moveResult = instructions.getOrNull(index + 1)
            if (moveResult?.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Couldn't find the notification's album art")
            }
            val art = (moveResult as OneRegisterInstruction).registerA
            addInstructions(
                index + 2,
                """
                    invoke-static/range { v$art .. v$art }, $EXTENSION_CLASS->largeIcon(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
                    move-result-object v$art
                """,
            )
        }

        // The formats the player turns to, as it tells Stats for nerds, for the audio quality on the
        // lock screen art: the audio's goes to the extension, with bridges to its song and its message.
        optionalHook(PATCH_NAME, "audio quality") {
            val event = mutableClassDefBy(FormatChangeFingerprint.originalClassDef.type)
            // The constructor the others end in: every event is made through it.
            val constructor = event.methods.filter { it.name == "<init>" }.maxBy { it.parameterTypes.size }
            val format = constructor.parameterTypes[1].toString()
            if (constructor.parameterTypes[0].toString() != format || constructor.parameterTypes[2].toString() != format) {
                throw PatchException("Couldn't find the player's formats")
            }
            val formatClass = classDefBy(format)
            // A format is made from the server's message and its video's id, which it keeps.
            val made = formatClass.methods.singleOrNull { method ->
                method.name == "<init>" && method.parameterTypes.size > 2 &&
                    method.parameterTypes[0].startsWith("L") && method.parameterTypes[1].toString() == "Ljava/lang/String;"
            } ?: throw PatchException("Couldn't find where a format is made")
            val message = made.parameterTypes[0].toString()
            val messageField = formatClass.instanceFields.singleOrNull { it.type == message }
                ?: throw PatchException("Couldn't find a format's message")
            val idRegister = made.implementation!!.registerCount -
                made.parameterTypes.size - made.parameterTypes.count { it.toString() == "J" || it.toString() == "D" } + 1
            val idField = made.implementation!!.instructions.firstNotNullOfOrNull { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                    instruction.opcode == Opcode.IPUT_OBJECT && it.type == "Ljava/lang/String;" &&
                        (instruction as TwoRegisterInstruction).registerA == idRegister
                }
            } ?: throw PatchException("Couldn't find a format's video id")

            constructor.addInstructions(
                0,
                "invoke-static/range { p2 .. p2 }, $QUALITY_CLASS->playing(Ljava/lang/Object;)V",
            )
            extensionMethod(QUALITY_CLASS, "song", "Ljava/lang/String;", listOf("Ljava/lang/Object;")).method.addInstructions(
                0,
                """
                    check-cast p0, $format
                    iget-object p0, p0, $idField
                    return-object p0
                """,
            )
            extensionMethod(QUALITY_CLASS, "message", "[B", listOf("Ljava/lang/Object;")).method.addInstructions(
                0,
                """
                    check-cast p0, $format
                    iget-object p0, p0, $messageField
                    invoke-interface { p0 }, Lcom/google/protobuf/MessageLite;->toByteArray()[B
                    move-result-object p0
                    return-object p0
                """,
            )
        }

        markExtensionIncluded(EXTENSION_CLASS)
    }
}
