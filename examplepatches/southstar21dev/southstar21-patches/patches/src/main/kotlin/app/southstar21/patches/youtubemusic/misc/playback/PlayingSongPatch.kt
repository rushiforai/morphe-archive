package app.southstar21.patches.youtubemusic.misc.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicSharedExtensionPatch
import app.southstar21.util.extensionMethod
import app.southstar21.util.optionalHook
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/southstar21/extension/youtubemusic/player/PlayingSong;"

/**
 * YouTube Music's playback service, handed to the extension as it's made, with a bridge to the
 * video id of the song that's on. For the patches that need to know which song plays.
 */
internal val playingSongPatch = bytecodePatch {
    dependsOn(youTubeMusicSharedExtensionPatch)

    execute {
        optionalHook("Playback", "playing song") {
            val service = PlaybackServiceFingerprint.originalClassDef.type
            val serviceClass = mutableClassDefBy(service)
            val response = PlayerResponseFingerprint.method.parameterTypes[0].toString()
            val videoId = PlayerResponseFingerprint.method.instructions.firstNotNullOf { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                    it.definingClass == response && it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty()
                }
            }

            // The item that's on, then the next one in line: both of the type that has a player response.
            fun responseGetter(type: String) = type.takeIf { it.startsWith("L") && !it.startsWith("Ljava/") }
                ?.let { classDefByOrNull(it) }
                ?.takeIf { AccessFlags.INTERFACE.isSet(it.accessFlags) }
                ?.methods?.singleOrNull { it.parameterTypes.isEmpty() && it.returnType == response }
            val playing = serviceClass.methods.first {
                it.parameterTypes.isEmpty() && AccessFlags.PUBLIC.isSet(it.accessFlags) && responseGetter(it.returnType) != null
            }
            val playerResponse = responseGetter(playing.returnType)!!
            val constructor = serviceClass.methods.single { it.name == "<init>" }
            val superCall = constructor.instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_DIRECT &&
                    ((it as ReferenceInstruction).reference as MethodReference).definingClass == serviceClass.superclass
            }
            if (superCall < 0) throw PatchException("Couldn't find where the playback service is made")

            constructor.addInstructions(
                superCall + 1,
                "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->created(Ljava/lang/Object;)V",
            )
            extensionMethod(EXTENSION_CLASS, "id", "Ljava/lang/String;", listOf("Ljava/lang/Object;")).method.addInstructions(
                0,
                """
                    check-cast p0, $service
                    invoke-virtual { p0 }, $playing
                    move-result-object p0
                    if-eqz p0, :none
                    invoke-interface { p0 }, $playerResponse
                    move-result-object p0
                    if-eqz p0, :none
                    invoke-interface { p0 }, $videoId
                    move-result-object p0
                    return-object p0
                    :none
                    const/4 p0, 0x0
                    return-object p0
                """,
            )
        }
    }
}
