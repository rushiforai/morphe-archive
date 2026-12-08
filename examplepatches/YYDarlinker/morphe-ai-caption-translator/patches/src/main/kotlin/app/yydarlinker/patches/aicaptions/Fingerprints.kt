package app.yydarlinker.patches.aicaptions

import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val YOUTUBE_MAIN_ACTIVITY =
    "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;"

/** Stable enum identity used by YouTube's regular-player state callback. */
internal object PlayerTypeEnumFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        string("NONE"),
        string("HIDDEN"),
        string("WATCH_WHILE_MINIMIZED"),
        string("WATCH_WHILE_MAXIMIZED"),
        string("WATCH_WHILE_FULLSCREEN"),
        string("WATCH_WHILE_SLIDING_MAXIMIZED_FULLSCREEN"),
        string("WATCH_WHILE_SLIDING_MINIMIZED_MAXIMIZED"),
        string("WATCH_WHILE_SLIDING_MINIMIZED_DISMISSED"),
        string("INLINE_MINIMAL"),
        string("VIRTUAL_REALITY_FULLSCREEN"),
        string("WATCH_WHILE_PICTURE_IN_PICTURE"),
        opcode(Opcode.APUT_OBJECT),
    ),
)

/** Exact Timed Text Cronet fingerprint used by Morphe v1.39.1. */
internal const val CRONET_BUILDER =
    $$"Lorg/chromium/net/CronetEngine;->newUrlRequestBuilder(Ljava/lang/String;Lorg/chromium/net/UrlRequest$Callback;Ljava/util/concurrent/Executor;)Lorg/chromium/net/UrlRequest$Builder;"

internal object TimedTextUrlFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("L"),
    filters = listOf(
        anyInstruction(
            methodCall(opcode = Opcode.INVOKE_VIRTUAL, smali = CRONET_BUILDER),
            methodCall(
                opcode = Opcode.INVOKE_STATIC,
                name = "patch_buildCaptionRequest",
                parameters = listOf(
                    "Lorg/chromium/net/CronetEngine;", STRING,
                    "Lorg/chromium/net/UrlRequest\$Callback;", "Ljava/util/concurrent/Executor;",
                ),
                returnType = "Lorg/chromium/net/UrlRequest\$Builder;",
            ),
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            smali = "Lorg/chromium/net/UploadDataProviders;->create(Ljava/nio/ByteBuffer;)Lorg/chromium/net/UploadDataProvider;",
        )
    )
)

/** YouTube's main player Activity. Used only to attach the resource-free caption overlay. */
internal object YouTubeActivityOnCreateFingerprint : Fingerprint(
    definingClass = YOUTUBE_MAIN_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** Parent and callback used by Morphe's stable current-video ID hook. */
private object CurrentVideoIdParentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "[L",
    parameters = listOf("L"),
    filters = listOf(literal(524288L)),
)

/** Called for the video currently visible in the regular player or Shorts. */
internal object CurrentVideoIdFingerprint : Fingerprint(
    classFingerprint = CurrentVideoIdParentFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_INTERFACE, returnType = "Ljava/lang/String;"),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        anyInstruction(
            // 21.35 and older.
            methodCall(
                smali = "Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
            ),
            // 21.36+: the map moved behind a method taking the video ID and one more object.
            methodCall(
                opcode = Opcode.INVOKE_VIRTUAL,
                returnType = "V",
                parameters = listOf("Ljava/lang/String;", "L"),
            ),
            location = MatchAfterWithin(6),
        ),
        opcode(Opcode.RETURN_VOID, location = MatchAfterImmediately()),
    ),
)

/**
 * Exact Morphe player-CC controller identity, using the target APK resource IDs.
 * This preserves the official fingerprint's two caption-resource literals rather than weakening
 * matching to generic ImageView methods that could hit an unrelated overlay control.
 */
internal object SubtitleButtonControllerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Lcom/google/android/libraries/youtube/common/ui/TouchImageView;"
        ),
        resourceLiteral(
            ResourceType.STRING,
            "accessibility_captions_unavailable"
        ),
        resourceLiteral(
            ResourceType.STRING,
            "accessibility_captions_button_name"
        ),
    )
)
