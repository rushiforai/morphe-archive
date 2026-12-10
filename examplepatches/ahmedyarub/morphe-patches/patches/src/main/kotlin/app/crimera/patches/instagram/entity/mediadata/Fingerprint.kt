/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.entity.mediadata

import app.crimera.patches.instagram.utils.Constants
import app.morphe.patcher.Fingerprint

internal const val AUDIO_SRC_KEY = "audio_src"
internal const val EXTENSION_CLASS_DESCRIPTOR = "${Constants.ENTITY_CLASS}/MediaData;"

internal object GetMentionSetExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS_DESCRIPTOR,
    name = "getMentionSet",
)

internal object GetImageVariantsExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS_DESCRIPTOR,
    name = "getImageVariants",
)

internal object GetDescriptionTextExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS_DESCRIPTOR,
    name = "getDescriptionText",
)

internal object GetOriginalSoundDataIntfExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS_DESCRIPTOR,
    name = "getOriginalSoundDataIntf",
)

internal object GetTrackDataIntfExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS_DESCRIPTOR,
    name = "getTrackDataIntf",
)

internal const val TRACK_DATA_EXTENSION_CLASS_DESCRIPTOR = "${Constants.ENTITY_CLASS}/TrackDataIntf;"

internal object GetTrackDataExtensionFingerprint : Fingerprint(
    definingClass = TRACK_DATA_EXTENSION_CLASS_DESCRIPTOR,
    name = "getTrackData",
)

internal object GetTrackMappingsExtensionFingerprint : Fingerprint(
    definingClass = TRACK_DATA_EXTENSION_CLASS_DESCRIPTOR,
    name = "getMappings",
)

internal object GetMessageAudioUrlExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS_DESCRIPTOR,
    name = "getMessageAudioUrl",
)

/** The json parser of a story mention ("reel_mentions" holds a list of them). */
internal object ReelMentionParserFingerprint : Fingerprint(
    name = "unsafeParseFromJson",
    strings = listOf("is_fb_sticker", "is_pinned", "is_hidden", "user", "display_type"),
)

/**
 * The mapper that turns an image info object back into its json form, and so names every getter
 * on it next to the key it belongs to.
 *
 * XDTImageCandidate is deliberately not required: R8 keeps that literal in the mapper on some
 * builds and hoists it into ExtendedImageUrl on others, so requiring it matched the APKMirror
 * bundle but not the build Play delivers. The remaining three keys plus the Map return type
 * identify the mapper uniquely on both.
 */
internal object ImageInfoMapperFingerprint : Fingerprint(
    returnType = "Ljava/util/Map;",
    strings = listOf("additional_candidates", "candidates", "scrubber_spritesheet_info_candidates"),
)

internal object AudioIntfMapperFingerprint : Fingerprint(
    returnType = "Ljava/util/Map;",
    strings = listOf(AUDIO_SRC_KEY, "audio_src_expiration_timestamp_us", "codec", "duration", "fallback", "file_format"),
)
