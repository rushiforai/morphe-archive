package app.morphe.patches.music.layout.miniplayer.m3navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchFirst
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.addPatchInterface
import app.morphe.util.cloneMutable
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val PLAYLIST_LIKE_CLASS =
    "Lapp/morphe/extension/music/patches/miniplayer/PlaylistLikeButtonFilter;"
private const val COMMAND_EXECUTOR_INTERFACE =
    "Lapp/morphe/extension/music/patches/miniplayer/PlaylistLikeButtonFilter\$CommandExecutor;"
private const val COMPONENT_HOST_CLASS = "Lcom/facebook/litho/ComponentHost;"
private const val TEXT_CONTENT_CLASS = "Lcom/facebook/litho/TextContent;"
private const val EXTENSION_REGISTRY_CLASS = "Lcom/google/protobuf/ExtensionRegistryLite;"

/**
 * Reflection helper in ProtoStuff used by Litho's element proto parser.
 */
private object PlaylistProtoStuffReflectionFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    parameters = listOf(),
    returnType = "Ljava/lang/reflect/Field;",
    filters = listOf(
        string("buf"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, name = "getDeclaredField"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, name = "setAccessible")
    )
)

/**
 * Extracts raw Element protobuf bytes before Litho converts them into UI components.
 */
private object PlaylistNewElementProtoParserFingerprint : Fingerprint(
    classFingerprint = PlaylistProtoStuffReflectionFingerprint,
    isStatic = true,
    parameters = listOf("L"),
    returnType = "[B",
    filters = listOf(
        checkCast("[B")
    )
)

/**
 * Reads the single payload bytes of an EntityMutationPayload sent by the server.
 */
private object PlaylistEntityMutationPayloadFingerprint : Fingerprint(
    returnType = "[B",
    strings = listOf("There can be only one field in EntityMutationPayload")
)

/**
 * Service endpoint name field on InnerTube request base class.
 */
private object PlaylistEndpointServiceNameFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PROTECTED, AccessFlags.FINAL),
    parameters = listOf(),
    returnType = "L",
    filters = listOf(
        string("serviceName"),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "Ljava/lang/String;"
        )
    )
)

/**
 * Dislike request constructor used to identify the shared like/dislike/removelike base class.
 */
private object PlaylistDislikeRequestFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    filters = listOf(
        string("like/dislike")
    )
)

/**
 * Parameter check reading playlistId and videoId fields on the LikeTarget proto.
 */
private object PlaylistLikeRequestParameterCheckFingerprint : Fingerprint(
    definingClass = { PlaylistDislikeRequestFingerprint.originalClassDef.superclass!! },
    accessFlags = listOf(AccessFlags.PROTECTED, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/String;"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, smali = "Ljava/lang/String;->isEmpty()Z"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/String;")
    )
)

/**
 * Parses the LikeTarget into a like/dislike/removelike InnerTube request.
 */
private object PlaylistLikeEndpointParserFingerprint : Fingerprint(
    definingClass = { PlaylistDislikeRequestFingerprint.originalClassDef.superclass!! },
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchFirst()),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, definingClass = "this"),
        string("")
    )
)

/**
 * Builds a Command holding a WatchEndpoint; exposes GeneratedMessageLite and Command.DEFAULT_INSTANCE.
 */
private object PlaylistWatchEndpointCommandBuilderFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "I",
        "F",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z"
    ),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        methodCall(name = "createBuilder", opcode = Opcode.INVOKE_VIRTUAL),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, type = "Ljava/lang/String;"),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, type = "Ljava/lang/String;"),
        fieldAccess(opcode = Opcode.IPUT_BOOLEAN),
        fieldAccess(opcode = Opcode.IPUT, type = "I"),
        fieldAccess(opcode = Opcode.IPUT, type = "I"),
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, returnType = "V", parameters = listOf("L", "Ljava/lang/Object;"))
    )
)

/**
 * Central CommandResolver dispatching every tap/navigation/service Command in YouTube Music.
 */
private object PlaylistCommandResolverFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "Ljava/util/Map;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/concurrent/Executor;", name = "execute"),
        string("Unknown command not resolved", StringComparisonType.CONTAINS)
    )
)

/**
 * Litho ComponentHost.onLayout override (not obfuscated).
 */
private object PlaylistComponentHostLayoutFingerprint : Fingerprint(
    definingClass = COMPONENT_HOST_CLASS,
    name = "onLayout",
    returnType = "V",
    parameters = listOf("Z", "I", "I", "I", "I")
)

/**
 * Litho ComponentHost.dispatchTouchEvent override (not obfuscated).
 */
private object PlaylistComponentHostTouchFingerprint : Fingerprint(
    definingClass = COMPONENT_HOST_CLASS,
    name = "dispatchTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;")
)

@Suppress("unused")
val playlistLikeButtonPatch = patch(
    name = "Playlist song like button",
    description = "Adds a native like/unlike button alongside the menu button for every song in YouTube Music playlists.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC_ANY)
    extendWith("extensions/m3navigation.mpe")

    execute {
        // Verify compile-time Litho stubs are not obfuscated in the target APK.
        classDefBy(COMPONENT_HOST_CLASS)
        classDefBy(TEXT_CONTENT_CLASS)

        // 1. Inspect Litho Element protobufs to catalog playlist song rows (videoId, title, subtitle)
        //    and detect playlist page headers without touching Cronet or network sockets.
        PlaylistNewElementProtoParserFingerprint.clearMatch()
        PlaylistNewElementProtoParserFingerprint.let { match ->
            match.method.apply {
                val helperMethod = cloneMutable(name = "patch_parsePlaylistElement")
                match.classDef.methods.add(helperMethod)
                addInstructions(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, $helperMethod
                        move-result-object p0
                        invoke-static/range { p0 .. p0 }, $PLAYLIST_LIKE_CLASS->onElementParsed([B)V
                        return-object p0
                    """
                )
            }
        }

        // 2. Observe server EntityMutationPayload updates for authoritative LikeStatusEntity state.
        PlaylistEntityMutationPayloadFingerprint.clearMatch()
        PlaylistEntityMutationPayloadFingerprint.method.apply {
            findInstructionIndicesReversedOrThrow(Opcode.RETURN_OBJECT).forEach { index ->
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                addInstructionsAtControlFlowLabel(
                    index,
                    "invoke-static/range { v$register .. v$register }, " +
                        "$PLAYLIST_LIKE_CLASS->onEntityMutationPayload([B)V"
                )
            }
        }

        // 3. Synchronize live like/dislike/removelike actions triggered anywhere in YouTube Music.
        PlaylistEndpointServiceNameFingerprint.clearMatch()
        PlaylistDislikeRequestFingerprint.clearMatch()
        PlaylistLikeRequestParameterCheckFingerprint.clearMatch()
        PlaylistLikeEndpointParserFingerprint.clearMatch()

        val serviceNameField = PlaylistEndpointServiceNameFingerprint.instructionMatches.last().fieldReference
        val videoIdField = PlaylistLikeRequestParameterCheckFingerprint.instructionMatches.last().fieldReference

        PlaylistLikeEndpointParserFingerprint.let { match ->
            match.method.apply {
                val insertIndex = match.instructionMatches[1].index + 1
                val targetRegister = getInstruction<TwoRegisterInstruction>(insertIndex - 1).registerA
                addInstructions(
                    insertIndex,
                    """
                        iget-object t0, p0, $serviceNameField
                        iget-object t1, v$targetRegister, $videoIdField
                        invoke-static { t0, t1 }, $PLAYLIST_LIKE_CLASS->onLikeEndpointSent(Ljava/lang/String;Ljava/lang/String;)V
                    """
                )
            }
        }

        // 4. Bridge YouTube Music's own CommandResolver via a patch interface so toggling a song
        //    dispatches a native LikeEndpoint Command through the app's own auth & EntityStore.
        PlaylistWatchEndpointCommandBuilderFingerprint.clearMatch()
        PlaylistCommandResolverFingerprint.clearMatch()

        val builderMatches = PlaylistWatchEndpointCommandBuilderFingerprint.instructionMatches
        val messageClass = builderMatches[1].getMethodCalled().definingClass
        val commandDefaultInstanceField = builderMatches[7].fieldReference
        val commandClass = commandDefaultInstanceField.definingClass

        val resolverMatch = PlaylistCommandResolverFingerprint
        val resolveMethod = resolverMatch.originalMethod

        resolverMatch.classDef.apply {
            addPatchInterface(
                COMMAND_EXECUTOR_INTERFACE,
                "patch_playlistLikeExecuteCommand",
                """
                    sget-object v0, $commandDefaultInstanceField
                    invoke-static { }, $EXTENSION_REGISTRY_CLASS->getGeneratedRegistry()$EXTENSION_REGISTRY_CLASS
                    move-result-object v1
                    invoke-static { v0, p1, v1 }, $messageClass->parseFrom($messageClass[B$EXTENSION_REGISTRY_CLASS)$messageClass
                    move-result-object v0
                    check-cast v0, $commandClass
                    invoke-static { }, Ljava/util/Collections;->emptyMap()Ljava/util/Map;
                    move-result-object v1
                    invoke-virtual { p0, v0, v1 }, $resolveMethod
                    return-void
                """
            )
            addPatchInterface(
                COMMAND_EXECUTOR_INTERFACE,
                "patch_playlistLikeSerializeCommand",
                """
                    check-cast p1, $messageClass
                    invoke-virtual { p1 }, $messageClass->toByteArray()[B
                    move-result-object v0
                    return-object v0
                """
            )
        }

        resolverMatch.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, " +
                "$PLAYLIST_LIKE_CLASS->onCommandResolved(${COMMAND_EXECUTOR_INTERFACE}Ljava/lang/Object;)V"
        )

        // 5. Attach the like button drawable directly to each playlist row's ComponentHost overlay
        //    and handle taps in ComponentHost.dispatchTouchEvent so scrolling, clipping, and
        //    animations stay 100% native.
        PlaylistComponentHostLayoutFingerprint.clearMatch()
        PlaylistComponentHostLayoutFingerprint.method.apply {
            findInstructionIndicesReversedOrThrow(Opcode.RETURN_VOID).forEach { index ->
                addInstructionsAtControlFlowLabel(
                    index,
                    "invoke-static/range { p0 .. p0 }, $PLAYLIST_LIKE_CLASS->onComponentHostLayout($COMPONENT_HOST_CLASS)V"
                )
            }
        }

        PlaylistComponentHostTouchFingerprint.clearMatch()
        PlaylistComponentHostTouchFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $PLAYLIST_LIKE_CLASS->onComponentHostTouch(${COMPONENT_HOST_CLASS}Landroid/view/MotionEvent;)Z
                move-result t0
                if-eqz t0, :original
                return t0
                :original
                nop
            """
        )
    }
}
