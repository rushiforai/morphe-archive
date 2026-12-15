/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.entity.mediadata

import app.crimera.patches.instagram.entity.decoder.MEDIA_CLASS_NAME
import app.crimera.patches.instagram.entity.decoder.USER_MODEL_CLASS_NAME
import app.crimera.patches.instagram.entity.decoder.checkModelAnswersKey
import app.crimera.patches.instagram.entity.decoder.decoderEntity
import app.crimera.patches.instagram.entity.decoder.mediaValueType
import app.crimera.patches.instagram.utils.Constants.MUSIC_INFO_CLASS
import app.crimera.patches.instagram.utils.Constants.ORIGINAL_SOUND_DATA_INTF
import app.crimera.patches.instagram.utils.Constants.TRACK_DATA_CLASS
import app.crimera.utils.changeFirstString
import app.crimera.utils.changeString
import app.crimera.utils.classNameToExtension
import app.crimera.utils.liveTreeGetter
import app.crimera.utils.methodExtractor
import app.morphe.library.instagram.patches.instagramExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

val mediaDataEntity =
    bytecodePatch(
        description = "This patch is used for decoding obfuscated code of the media data",
    ) {
        dependsOn(instagramExtensionPatch)
        dependsOn(decoderEntity)
        execute {
            // The extension reads the media's own values by json key (Entity.byKey): 458 inlined
            // the media getters into their callers. Every key it reads must still be a media
            // field, so a renamed key fails here rather than in the middle of a download.
            // "pk" and "id" have no setter: the accessor answers them from the media's own fields.
            listOf("pk", "id").forEach { checkModelAnswersKey(MEDIA_CLASS_NAME, it) }
            listOf("user", "reel_mentions", "carousel_media", "video_versions", "image_versions2", "product_type")
                .forEach { mediaValueType(it) }

            // The image candidates getter. The mapper that writes image info back to json names
            // each getter beside its own key, so it is the last list-returning call before the
            // "candidates" key is put.
            ImageInfoMapperFingerprint.method.apply {
                val candidatesStringIndex =
                    instructions.indexOfFirst { instruction ->
                        (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
                            instruction.getReference<StringReference>()?.string == "candidates"
                    }
                if (candidatesStringIndex < 0) throw PatchException("The image info mapper has no candidates key")

                val candidatesGetter =
                    instructions
                        .take(candidatesStringIndex)
                        .lastOrNull { instruction ->
                            instruction.opcode == Opcode.INVOKE_INTERFACE &&
                                instruction.getReference<MethodReference>()?.returnType == "Ljava/util/List;"
                        } ?: throw PatchException("Could not identify the image candidates getter")
                GetImageVariantsExtensionFingerprint.changeString("candidatesGetter", candidatesGetter.methodExtractor().name)
            }

            // A story mention's user getter: the one User getter of the interface the mention model
            // the parser builds implements.
            val mentionModel = ReelMentionParserFingerprint.method.instructions.last { it.opcode == Opcode.NEW_INSTANCE }
                .getReference<TypeReference>()!!.type
            val mentionUserGetter = classDefBy(mentionModel).interfaces.mapNotNull { classDefByOrNull(it) }
                .flatMap { it.methods }
                .singleOrNull { it.parameterTypes.isEmpty() && it.returnType == USER_MODEL_CLASS_NAME }
                ?: throw PatchException("The story mention model $mentionModel has no single user getter")
            GetMentionSetExtensionFingerprint.changeString("mentionUserGetter", mentionUserGetter.name)

            // Whether the media is a video. 458 turned the media's boolean getters into GraphQL
            // fragment reads, so the extension compares "media_type" with VIDEO's id instead. Check
            // that the key still holds the id and that VIDEO's id is still 2.
            if (mediaValueType("media_type") != "Ljava/lang/Integer;") {
                throw PatchException("The media's media_type is no longer an Integer")
            }
            val mediaTypes = classDefBy(MEDIA_TYPE_CLASS).methods.first { it.name == "<clinit>" }
                .implementation!!.instructions.toList()
            val videoName = mediaTypes.indexOfFirst { it.getReference<StringReference>()?.string == "VIDEO" }
            val videoConstructor = (videoName until mediaTypes.size).first { mediaTypes[it].opcode == Opcode.INVOKE_DIRECT }
            val videoId = (mediaTypes[videoConstructor] as FiveRegisterInstruction).registerF.let { idRegister ->
                mediaTypes.subList(0, videoConstructor).lastOrNull { instruction ->
                    instruction is NarrowLiteralInstruction && (instruction as OneRegisterInstruction).registerA == idRegister
                } as? NarrowLiteralInstruction
            }?.narrowLiteral
            if (videoId != VIDEO_MEDIA_TYPE) throw PatchException("MediaType.VIDEO's id is now $videoId")

            // The caption's text getter. The caption type is an interface; the getters reading its
            // json keys are on the classes implementing it, under the interface's method names.
            val captionType = mediaValueType("caption")
            val captionTypes = mutableListOf(captionType)
            classDefForEach { classDef -> if (captionType in classDef.interfaces) captionTypes += classDef.type }
            val captionTextGetter =
                captionTypes.firstNotNullOfOrNull { type -> liveTreeGetter(type, "text") { it == "Ljava/lang/String;" } }
                    ?: throw PatchException("Could not identify the caption text getter")
            GetDescriptionTextExtensionFingerprint.changeString("captionTextGetter", captionTextGetter.name)

            // A reel's original sound and the media's music: the clips and music metadata models
            // each have a MusicInfo getter, and the clips one an original sound getter.
            fun getterOn(type: String, returnType: String) =
                classDefBy(type).methods.singleOrNull { it.parameterTypes.isEmpty() && it.returnType == returnType }?.name
                    ?: throw PatchException("$type has no $returnType getter")
            val clipsMetadataType = mediaValueType("clips_metadata")
            val musicMetadataType = mediaValueType("music_metadata")
            GetOriginalSoundDataIntfExtensionFingerprint.changeString("originalSoundGetter", getterOn(clipsMetadataType, ORIGINAL_SOUND_DATA_INTF))
            GetTrackDataIntfExtensionFingerprint.changeString("clipsMusicInfoGetter", getterOn(clipsMetadataType, MUSIC_INFO_CLASS))
            GetTrackDataIntfExtensionFingerprint.changeString("musicMusicInfoGetter", getterOn(musicMetadataType, MUSIC_INFO_CLASS))

            val trackDataGetter = classDefBy(MUSIC_INFO_CLASS).methods
                .singleOrNull { it.parameterTypes.isEmpty() && it.returnType == TRACK_DATA_CLASS }
                ?: throw PatchException("Could not identify the music info's track data getter")
            GetTrackDataExtensionFingerprint.changeFirstString(trackDataGetter.name)

            val trackMapGetter = classDefBy(TRACK_DATA_CLASS).interfaces.mapNotNull { classDefByOrNull(it) }
                .flatMap { it.methods }
                .singleOrNull { it.parameterTypes.isEmpty() && it.returnType == "Ljava/util/Map;" }
                ?: throw PatchException("Could not identify the track data's map getter")
            GetTrackMappingsExtensionFingerprint.changeFirstString(trackMapGetter.name)

            // Message audio (voice notes): the media's "audio", then its url getter, taken from the
            // "audio_src" getter of the audio's json mapper.
            AudioIntfMapperFingerprint.run {
                val strIndex = stringMatches.first { it.string == AUDIO_SRC_KEY }.index
                val urlGetter =
                    method
                        .getInstruction(method.indexOfFirstInstruction(strIndex, Opcode.INVOKE_INTERFACE))
                        .methodExtractor()
                val audioType = classNameToExtension(mediaValueType("audio"))
                if (urlGetter.definingClass != audioType) {
                    throw PatchException("The media's audio is $audioType, but the audio_src getter is on ${urlGetter.definingClass}")
                }
                GetMessageAudioUrlExtensionFingerprint.changeString("audioUrlGetter", urlGetter.name)
            }
        }
    }

private const val MEDIA_TYPE_CLASS = "Lcom/instagram/model/mediatype/MediaType;"

/** The extension's MediaData.VIDEO_MEDIA_TYPE. */
private const val VIDEO_MEDIA_TYPE = 2
