package me.rukh.ytm

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.rukh.ytm.YtMusicConstants.COMPATIBILITY_YOUTUBE_MUSIC
import org.w3c.dom.Element

private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val LIST = "Ljava/util/List;"
private const val OPTIONAL = "Lj\$/util/Optional;"
private const val EXECUTOR_TYPE = "Ljava/util/concurrent/Executor;"
private const val EXTENSION_REGISTRY_TYPE = "Lcom/google/protobuf/ExtensionRegistryLite;"

private const val BRIDGE_CLASS = "Lme/rukh/ytm/cardj/CarDjBridge;"
private const val QUEUE_ACCESS_INTERFACE = "Lme/rukh/ytm/cardj/CarDjBridge\$QueueAccess;"
private const val QUEUE_RESOLVER_INTERFACE = "Lme/rukh/ytm/cardj/CarDjBridge\$QueueResolver;"
private const val RECEIVER_CLASS_NAME = "me.rukh.ytm.cardj.CarDjQueueReceiver"
private const val RUKHOS_PACKAGE = "me.rukh.corollalink"

private val INVOKE_INTERFACE = listOf(Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE)

/** Matches YouTube Music's MusicPlaybackQueueOperationsManager.enqueue(Command). */
internal object YtmQueueEnqueueFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf(
        "com/google/android/apps/youtube/music/player/queue/MusicPlaybackQueueOperationsManager",
        "enqueue",
        "enqueue item, QueueTarget: %s, position: %s",
    ),
)

/** Matches YouTube Music's Dagger SwitchingProvider method that constructs MusicPlaybackQueueOperationsManager. */
internal object YtmQueueManagerProviderFingerprint : Fingerprint(
    parameters = emptyList(),
    returnType = OBJECT,
    filters = listOf(
        methodCall(
            definingClass = { YtmQueueEnqueueFingerprint.originalMethod.definingClass },
            name = "<init>",
            opcodes = listOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE),
        ),
    ),
)

/** Matches YouTube Music's playback queue storage holding lane 0 (queue) and lane 1 (autoplay). */
internal object YtmQueueStorageFingerprint : Fingerprint(
    strings = listOf("Trying to call replaceQueueContents with an empty queue."),
)

internal object YtmQueueSnapshotFingerprint : Fingerprint(
    classFingerprint = YtmQueueStorageFingerprint,
    parameters = listOf("I"),
    returnType = LIST,
)

/** Observable lane object returned by QueueStorage for a lane index (non-List). */
internal object YtmQueueLaneFingerprint : Fingerprint(
    classFingerprint = YtmQueueStorageFingerprint,
    parameters = listOf("I"),
    returnType = "L",
    custom = { method, _ -> method.returnType != LIST },
)

private fun ytmLaneType(): String = YtmQueueLaneFingerprint.originalMethod.returnType

internal object YtmQueueLaneMoveFingerprint : Fingerprint(
    definingClass = { ytmLaneType() },
    returnType = "V",
    parameters = listOf("I", "I"),
)

internal object YtmQueueCurrentIndexFingerprint : Fingerprint(
    classFingerprint = YtmQueueStorageFingerprint,
    parameters = emptyList(),
    returnType = "I",
    filters = listOf(
        fieldAccess(definingClass = "this", opcode = Opcode.IGET_OBJECT),
        methodCall(
            parameters = emptyList(),
            returnType = "I",
            opcodes = INVOKE_INTERFACE,
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object YtmQueueDisplayFingerprint : Fingerprint(
    strings = listOf("Index to be removed is missing. Position: %d"),
)

private fun ytmDisplayType(): String = YtmQueueDisplayFingerprint.originalClassDef.type

private fun ytmDisplayLaneFilters(lane: Int) = listOf(
    literal(lane),
    methodCall(
        parameters = listOf("I"),
        returnType = { ytmDisplayType() },
        location = MatchAfterWithin(2),
    ),
    opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    fieldAccess(
        definingClass = "this",
        type = { ytmDisplayType() },
        opcode = Opcode.IPUT_OBJECT,
        location = MatchAfterImmediately(),
    ),
)

internal object YtmQueueDisplayLaneFingerprint : Fingerprint(
    classFingerprint = YtmQueueEnqueueFingerprint,
    name = "<init>",
    filters = ytmDisplayLaneFilters(0),
)

internal object YtmAutoplayDisplayLaneFingerprint : Fingerprint(
    classFingerprint = YtmQueueEnqueueFingerprint,
    name = "<init>",
    filters = ytmDisplayLaneFilters(1),
)

internal object YtmDisplayedQueueMoveFingerprint : Fingerprint(
    classFingerprint = YtmQueueDisplayFingerprint,
    parameters = listOf("I", "I"),
    returnType = "V",
    filters = listOf(
        methodCall(reference = { YtmQueueLaneMoveFingerprint.originalMethod }),
        methodCall(parameters = listOf("L", "L"), returnType = "V"),
        fieldAccess(definingClass = "this", opcode = Opcode.IPUT_OBJECT),
    ),
)

internal object YtmQueueRemovalFingerprint : Fingerprint(
    classFingerprint = YtmQueueEnqueueFingerprint,
    parameters = listOf("L"),
    returnType = "V",
    filters = listOf(
        fieldAccess(
            reference = { YtmQueueDisplayLaneFingerprint.instructionMatches[3].fieldReference },
            opcode = Opcode.IGET_OBJECT,
        ),
        fieldAccess(
            definingClass = "this",
            opcode = Opcode.IGET_OBJECT,
            location = MatchAfterWithin(5),
        ),
        methodCall(
            parameters = emptyList(),
            returnType = OBJECT,
            location = MatchAfterImmediately(),
        ),
        checkCast("L", location = MatchAfterWithin(2)),
        methodCall(
            parameters = listOf("L", "Z"),
            returnType = "V",
            location = MatchAfterWithin(4),
        ),
        fieldAccess(
            reference = { YtmAutoplayDisplayLaneFingerprint.instructionMatches[3].fieldReference },
            opcode = Opcode.IGET_OBJECT,
        ),
    ),
)

internal object YtmWatchPageStateFingerprint : Fingerprint(
    name = "onSaveInstanceState",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    strings = listOf("background_failed", "background_start_time"),
)

internal object YtmNowPlayingMetadataBindingFingerprint : Fingerprint(
    classFingerprint = YtmWatchPageStateFingerprint,
    parameters = listOf(OPTIONAL),
    returnType = "V",
    filters = listOf(
        checkCast("L"),
        methodCall(
            parameters = emptyList(),
            returnType = STRING,
            opcodes = INVOKE_INTERFACE,
            location = MatchAfterImmediately(),
        ),
        checkCast("L"),
        methodCall(
            parameters = emptyList(),
            returnType = STRING,
            opcodes = INVOKE_INTERFACE,
            location = MatchAfterImmediately(),
        ),
        checkCast("L"),
        methodCall(
            parameters = emptyList(),
            returnType = STRING,
            opcodes = INVOKE_INTERFACE,
            location = MatchAfterImmediately(),
        ),
    ),
)

private fun ytmMetadataType(): String =
    (YtmNowPlayingMetadataBindingFingerprint.instructionMatches[0].getInstruction<ReferenceInstruction>().reference as TypeReference).type

private fun ytmCommandType(): String =
    YtmQueueEnqueueFingerprint.originalMethod.parameterTypes.single().toString()

internal object YtmQueueItemImplFingerprint : Fingerprint(
    name = "<init>",
    interfaces = { listOf(ytmMetadataType()) },
    custom = { _, cls ->
        !AccessFlags.INTERFACE.isSet(cls.accessFlags) &&
            !AccessFlags.ABSTRACT.isSet(cls.accessFlags) &&
            cls.methods.any { it.parameterTypes.isEmpty() && it.returnType == ytmCommandType() }
    },
)

internal object YtmQueueArtworkFingerprint : Fingerprint(
    parameters = { listOf(ytmMetadataType()) },
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = { ytmMetadataType() },
            parameters = emptyList(),
            returnType = "L",
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(12)),
        methodCall(
            name = "size",
            parameters = emptyList(),
            returnType = "I",
            location = MatchAfterImmediately(),
        ),
        checkCast("L", location = MatchAfterWithin(16)),
        fieldAccess(
            type = STRING,
            opcode = Opcode.IGET_OBJECT,
            location = MatchAfterImmediately(),
        ),
    ),
)

/**
 * Resource half: declares [CarDjQueueReceiver] in AndroidManifest.xml and adds a <queries>
 * entry for RukhOS (`me.rukh.corollalink`) so callback broadcasts succeed on Android 11+.
 */
internal val carDjManifestPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    execute {
        document("AndroidManifest.xml").use { dom ->
            val application = dom.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("carDjManifestPatch: missing <application> in AndroidManifest.xml")

            var receiverEl: Element? = null
            val receivers = dom.getElementsByTagName("receiver")
            for (i in 0 until receivers.length) {
                val el = receivers.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == RECEIVER_CLASS_NAME) {
                    receiverEl = el
                    break
                }
            }

            if (receiverEl == null) {
                val receiver = dom.createElement("receiver").apply {
                    setAttribute("android:name", RECEIVER_CLASS_NAME)
                    setAttribute("android:exported", "true")
                }
                val intentFilter = dom.createElement("intent-filter")
                for (actionName in listOf(
                    "me.rukh.ytm.ACTION_QUEUE_ADD",
                    "me.rukh.ytm.ACTION_QUEUE_REMOVE",
                    "me.rukh.ytm.ACTION_PING",
                    "me.rukh.ytm.ACTION_SNAPSHOT",
                )) {
                    val action = dom.createElement("action").apply {
                        setAttribute("android:name", actionName)
                    }
                    intentFilter.appendChild(action)
                }
                receiver.appendChild(intentFilter)
                application.appendChild(receiver)
            }

            val manifestRoot = dom.documentElement
            val queriesEl = (dom.getElementsByTagName("queries").item(0) as? Element)
                ?: dom.createElement("queries").also { manifestRoot.appendChild(it) }

            var queryExists = false
            val pkgNodes = queriesEl.getElementsByTagName("package")
            for (i in 0 until pkgNodes.length) {
                val el = pkgNodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == RUKHOS_PACKAGE) {
                    queryExists = true
                    break
                }
            }
            if (!queryExists) {
                val pkg = dom.createElement("package").apply {
                    setAttribute("android:name", RUKHOS_PACKAGE)
                }
                queriesEl.appendChild(pkg)
            }
        }
        println("carDjManifestPatch: registered $RECEIVER_CLASS_NAME and <queries> for $RUKHOS_PACKAGE")
    }
}

/**
 * RukhOS Car DJ Queue Bridge for YouTube Music.
 *
 * Exposes caller-authenticated IPC (`me.rukh.ytm.ACTION_QUEUE_ADD`, `ACTION_PING`, `ACTION_SNAPSHOT`)
 * for FIFO front-of-queue passenger track insertion + live 20-track Now Playing/Up Next snapshots.
 */
@Suppress("unused")
val carDjQueuePatch = bytecodePatch(
    name = "rukhOS Car DJ queue bridge",
    description = "Allows rukhOS to insert passenger tracks at the front of YouTube Music's live queue in FIFO order, remove passenger tracks, and read live Now Playing + Up Next snapshots via local IPC.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)
    dependsOn(carDjManifestPatch)
    extendWith("extensions/ytm-cardj.mpe")

    val allowedPackage by stringOption(
        key = "allowedPackage",
        default = RUKHOS_PACKAGE,
        title = "Allowed companion package",
        description = "Package name authorized via Android 14+ sender identity verification.",
    )

    val bridgeToken by stringOption(
        key = "bridgeToken",
        default = "",
        title = "Optional bridge token",
        description = "Optional shared secret accepted in the Intent 'token' extra.",
    )

    execute {
        val pkgOverride = (allowedPackage ?: RUKHOS_PACKAGE).trim().ifEmpty { RUKHOS_PACKAGE }
        val tokenOverride = (bridgeToken ?: "").trim()

        val receiverClass = mutableClassDefBy("Lme/rukh/ytm/cardj/CarDjQueueReceiver;")
        if (pkgOverride != RUKHOS_PACKAGE) {
            receiverClass.methods.firstOrNull { it.name == "allowedPackage" }?.addInstructions(
                0,
                """
                    const-string v0, "${escapeSmaliString(pkgOverride)}"
                    return-object v0
                """.trimIndent(),
            )
        }
        if (tokenOverride.isNotEmpty()) {
            receiverClass.methods.firstOrNull { it.name == "bridgeToken" }?.addInstructions(
                0,
                """
                    const-string v0, "${escapeSmaliString(tokenOverride)}"
                    return-object v0
                """.trimIndent(),
            )
        }

        val enqueueMethod = YtmQueueEnqueueFingerprint.originalMethod
        val managerType = enqueueMethod.definingClass
        val managerClass = mutableClassDefBy(managerType)
        val commandType = enqueueMethod.parameterTypes.single().toString()

        // 1. Resolve Executor field.
        val executorField = managerClass.fields.singleOrNull { it.type == EXECUTOR_TYPE }
            ?: throw PatchException("carDjQueuePatch: expected single $EXECUTOR_TYPE field on $managerType")

        // 2. Resolve Command DEFAULT_INSTANCE & parser.
        val commandClass = mutableClassDefBy(commandType)
        val commandDefaultInstance = commandClass.fields.firstOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.type == commandType
        } ?: throw PatchException("carDjQueuePatch: missing static default instance on $commandType")
        makePublic(commandDefaultInstance)

        val (parserDefiningClass, parserMethodName, parserBaseType) = resolveProtoParser(commandType)
        val parserOwner = mutableClassDefBy(parserDefiningClass)
        val parserMutable = parserOwner.methods.first {
            it.name == parserMethodName &&
                AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.size == 3 &&
                it.parameterTypes[0].toString() == parserBaseType &&
                it.parameterTypes[1].toString() == "[B" &&
                it.parameterTypes[2].toString() == EXTENSION_REGISTRY_TYPE
        }
        makePublic(parserMutable)

        // 3. Resolve QueueStorage (lane items, currentIndex, lane move, mutation notifier).
        val storageType = YtmQueueStorageFingerprint.originalClassDef.type
        val storageField = managerClass.fields.singleOrNull { it.type == storageType }
            ?: throw PatchException("carDjQueuePatch: missing QueueStorage ($storageType) field on $managerType")
        val itemsMethod = YtmQueueSnapshotFingerprint.originalMethod
        val currentIdxMethod = YtmQueueCurrentIndexFingerprint.originalMethod
        val laneMethod = YtmQueueLaneFingerprint.originalMethod
        val laneMoveMethod = YtmQueueLaneMoveFingerprint.originalMethod

        val displayMoveMatches = YtmDisplayedQueueMoveFingerprint.instructionMatches
        val notifyMoveMethod = displayMoveMatches[1].getInstruction<ReferenceInstruction>().reference as MethodReference
        val removalMatches = YtmQueueRemovalFingerprint.instructionMatches
        val mutationProviderField = removalMatches[1].fieldReference
        val mutationProviderMethod = removalMatches[2].getInstruction<ReferenceInstruction>().reference as MethodReference
        val mutationNotifierType = (removalMatches[3].getInstruction<ReferenceInstruction>().reference as TypeReference).type

        // 4. Resolve QueueItem metadata (title, artist, artwork -> thumbnailUrl) & videoId.
        val bindingMatches = YtmNowPlayingMetadataBindingFingerprint.instructionMatches
        val metadataType = ytmMetadataType()
        val titleMethod = bindingMatches[1].getInstruction<ReferenceInstruction>().reference as MethodReference
        val artistMethod = bindingMatches[5].getInstruction<ReferenceInstruction>().reference as MethodReference

        val artworkMatches = YtmQueueArtworkFingerprint.instructionMatches
        val artworkMethod = artworkMatches[0].getInstruction<ReferenceInstruction>().reference as MethodReference
        val artworkListFieldRef = artworkMatches[2].getInstruction<ReferenceInstruction>().reference as FieldReference
        val thumbnailType = (artworkMatches[4].getInstruction<ReferenceInstruction>().reference as TypeReference).type
        val thumbnailUrlFieldRef = artworkMatches[5].getInstruction<ReferenceInstruction>().reference as FieldReference

        mutableClassDefBy(artworkListFieldRef.definingClass).fields
            .first { it.name == artworkListFieldRef.name && it.type == artworkListFieldRef.type }
            .let(::makePublic)
        mutableClassDefBy(thumbnailUrlFieldRef.definingClass).fields
            .first { it.name == thumbnailUrlFieldRef.name && it.type == thumbnailUrlFieldRef.type }
            .let(::makePublic)

        val videoIdMethod = resolveQueueItemVideoIdMethod(metadataType, commandType)

        // 5. Implement CarDjBridge$QueueAccess on MusicPlaybackQueueOperationsManager.
        if (QUEUE_ACCESS_INTERFACE !in managerClass.interfaces) {
            managerClass.interfaces.add(QUEUE_ACCESS_INTERFACE)
        }

        // 6a. patch_carDjExecutor()
        addHelperMethod(
            managerClass,
            name = "patch_carDjExecutor",
            params = emptyList(),
            returnType = EXECUTOR_TYPE,
            registers = 2,
            smali = """
                iget-object v0, p0, $managerType->${executorField.name}:$EXECUTOR_TYPE
                return-object v0
            """.trimIndent(),
        )

        // 6b. patch_carDjEnqueue([B)V
        val enqueueInvoke = invokeOpcode(enqueueMethod)
        addHelperMethod(
            managerClass,
            name = "patch_carDjEnqueue",
            params = listOf(ImmutableMethodParameter("[B", emptySet(), "commandBytes")),
            returnType = "V",
            registers = 5,
            smali = """
                sget-object v0, $commandType->${commandDefaultInstance.name}:$commandType
                invoke-static {}, $EXTENSION_REGISTRY_TYPE->getGeneratedRegistry()$EXTENSION_REGISTRY_TYPE
                move-result-object v1
                invoke-static {v0, p1, v1}, $parserDefiningClass->$parserMethodName($parserBaseType[B$EXTENSION_REGISTRY_TYPE)$parserBaseType
                move-result-object v0
                check-cast v0, $commandType
                $enqueueInvoke {p0, v0}, $managerType->${enqueueMethod.name}($commandType)V
                return-void
            """.trimIndent(),
        )

        // 6c. patch_carDjLaneItems(I)[Ljava/lang/Object;
        val itemsInvoke = invokeOpcode(itemsMethod)
        addHelperMethod(
            managerClass,
            name = "patch_carDjLaneItems",
            params = listOf(ImmutableMethodParameter("I", emptySet(), "lane")),
            returnType = "[$OBJECT",
            registers = 4,
            smali = """
                iget-object v0, p0, $managerType->${storageField.name}:$storageType
                $itemsInvoke {v0, p1}, ${itemsMethod.definingClass}->${itemsMethod.name}(I)$LIST
                move-result-object v0
                if-nez v0, :non_null
                const/4 v1, 0x0
                new-array v0, v1, [$OBJECT
                return-object v0
                :non_null
                invoke-interface {v0}, $LIST->toArray()[$OBJECT
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        // 6d. patch_carDjCurrentIndex()I
        val curIdxInvoke = invokeOpcode(currentIdxMethod)
        addHelperMethod(
            managerClass,
            name = "patch_carDjCurrentIndex",
            params = emptyList(),
            returnType = "I",
            registers = 3,
            smali = """
                iget-object v0, p0, $managerType->${storageField.name}:$storageType
                $curIdxInvoke {v0}, ${currentIdxMethod.definingClass}->${currentIdxMethod.name}()I
                move-result v0
                return v0
            """.trimIndent(),
        )

        // 6e. patch_carDjVideoId(Ljava/lang/Object;)Ljava/lang/String;
        val videoIdOwner = videoIdMethod.definingClass
        val videoIdInvoke = invokeOpcode(videoIdMethod)
        addHelperMethod(
            managerClass,
            name = "patch_carDjVideoId",
            params = listOf(ImmutableMethodParameter(OBJECT, emptySet(), "item")),
            returnType = STRING,
            registers = 4,
            smali = """
                instance-of v0, p1, $videoIdOwner
                if-nez v0, :ok
                const-string v0, ""
                return-object v0
                :ok
                check-cast p1, $videoIdOwner
                $videoIdInvoke {p1}, $videoIdOwner->${videoIdMethod.name}()$STRING
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        // 6f. patch_carDjTitle(Ljava/lang/Object;)Ljava/lang/String;
        val titleInvoke = invokeOpcode(titleMethod)
        addHelperMethod(
            managerClass,
            name = "patch_carDjTitle",
            params = listOf(ImmutableMethodParameter(OBJECT, emptySet(), "item")),
            returnType = STRING,
            registers = 4,
            smali = """
                instance-of v0, p1, $metadataType
                if-nez v0, :ok
                const-string v0, ""
                return-object v0
                :ok
                check-cast p1, $metadataType
                $titleInvoke {p1}, ${titleMethod.definingClass}->${titleMethod.name}()$STRING
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        // 6g. patch_carDjArtist(Ljava/lang/Object;)Ljava/lang/String;
        val artistInvoke = invokeOpcode(artistMethod)
        addHelperMethod(
            managerClass,
            name = "patch_carDjArtist",
            params = listOf(ImmutableMethodParameter(OBJECT, emptySet(), "item")),
            returnType = STRING,
            registers = 4,
            smali = """
                instance-of v0, p1, $metadataType
                if-nez v0, :ok
                const-string v0, ""
                return-object v0
                :ok
                check-cast p1, $metadataType
                $artistInvoke {p1}, ${artistMethod.definingClass}->${artistMethod.name}()$STRING
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        // 6h. patch_carDjThumbnailUrl(Ljava/lang/Object;)Ljava/lang/String;
        val artworkInvoke = invokeOpcode(artworkMethod)
        addHelperMethod(
            managerClass,
            name = "patch_carDjThumbnailUrl",
            params = listOf(ImmutableMethodParameter(OBJECT, emptySet(), "item")),
            returnType = STRING,
            registers = 5,
            smali = """
                instance-of v0, p1, $metadataType
                if-nez v0, :has_meta
                const-string v0, ""
                return-object v0
                :has_meta
                check-cast p1, $metadataType
                $artworkInvoke {p1}, ${artworkMethod.definingClass}->${artworkMethod.name}()${artworkMethod.returnType}
                move-result-object v0
                if-nez v0, :has_art
                const-string v0, ""
                return-object v0
                :has_art
                iget-object v0, v0, ${artworkListFieldRef.definingClass}->${artworkListFieldRef.name}:${artworkListFieldRef.type}
                if-nez v0, :has_list
                const-string v0, ""
                return-object v0
                :has_list
                invoke-interface {v0}, $LIST->size()I
                move-result v1
                if-gtz v1, :has_entry
                const-string v0, ""
                return-object v0
                :has_entry
                add-int/lit8 v1, v1, -0x1
                invoke-interface {v0, v1}, $LIST->get(I)$OBJECT
                move-result-object v0
                instance-of v2, v0, $thumbnailType
                if-nez v2, :has_thumb
                const-string v0, ""
                return-object v0
                :has_thumb
                check-cast v0, $thumbnailType
                iget-object v0, v0, ${thumbnailUrlFieldRef.definingClass}->${thumbnailUrlFieldRef.name}:$STRING
                return-object v0
            """.trimIndent(),
        )

        // 6i. patch_carDjMoveLane(III)V
        val laneInvoke = invokeOpcode(laneMethod)
        val laneMoveInvoke = invokeOpcode(laneMoveMethod)
        addHelperMethod(
            managerClass,
            name = "patch_carDjMoveLane",
            params = listOf(
                ImmutableMethodParameter("I", emptySet(), "lane"),
                ImmutableMethodParameter("I", emptySet(), "from"),
                ImmutableMethodParameter("I", emptySet(), "to"),
            ),
            returnType = "V",
            registers = 5,
            smali = """
                iget-object v0, p0, $managerType->${storageField.name}:$storageType
                $laneInvoke {v0, p1}, ${laneMethod.definingClass}->${laneMethod.name}(I)${laneMethod.returnType}
                move-result-object v0
                $laneMoveInvoke {v0, p2, p3}, ${laneMoveMethod.definingClass}->${laneMoveMethod.name}(II)V
                return-void
            """.trimIndent(),
        )

        // 6j. patch_carDjNotifyMove(Ljava/lang/Object;Ljava/lang/Object;)V
        val comparableType = notifyMoveMethod.parameterTypes.first().toString()
        val providerInvoke = invokeOpcode(mutationProviderMethod)
        val notifyInvoke = invokeOpcode(notifyMoveMethod)
        addHelperMethod(
            managerClass,
            name = "patch_carDjNotifyMove",
            params = listOf(
                ImmutableMethodParameter(OBJECT, emptySet(), "item"),
                ImmutableMethodParameter(OBJECT, emptySet(), "predecessor"),
            ),
            returnType = "V",
            registers = 4,
            smali = """
                check-cast p1, $comparableType
                check-cast p2, $comparableType
                iget-object v0, p0, ${mutationProviderField.definingClass}->${mutationProviderField.name}:${mutationProviderField.type}
                $providerInvoke {v0}, ${mutationProviderMethod.definingClass}->${mutationProviderMethod.name}()${mutationProviderMethod.returnType}
                move-result-object v0
                check-cast v0, $mutationNotifierType
                $notifyInvoke {v0, p1, p2}, ${notifyMoveMethod.definingClass}->${notifyMoveMethod.name}($comparableType$comparableType)V
                return-void
            """.trimIndent(),
        )

        val removalMethod = YtmQueueRemovalFingerprint.originalMethod
        val removalItemType = removalMethod.parameterTypes.single().toString()
        val removalInvoke = invokeOpcode(removalMethod)
        addHelperMethod(
            managerClass,
            name = "patch_carDjRemoveItem",
            params = listOf(ImmutableMethodParameter(OBJECT, emptySet(), "item")),
            returnType = "V",
            registers = 3,
            smali = """
                check-cast p1, $removalItemType
                $removalInvoke {p0, p1}, $managerType->${removalMethod.name}($removalItemType)V
                return-void
            """.trimIndent(),
        )

        // 7. Capture every constructed MusicPlaybackQueueOperationsManager instance before RETURN_VOID.
        val constructors = managerClass.methods.filter { it.name == "<init>" }
        if (constructors.isEmpty()) {
            throw PatchException("carDjQueuePatch: no constructors found on $managerType")
        }
        var hookSites = 0
        for (ctor in constructors) {
            val impl = ctor.implementation ?: continue
            val returnIndices = impl.instructions
                .withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
                .asReversed()
            for (idx in returnIndices) {
                ctor.addInstructions(
                    idx,
                    "invoke-static/range {p0 .. p0}, $BRIDGE_CLASS->capture($QUEUE_ACCESS_INTERFACE)V",
                )
                hookSites++
            }
        }
        if (hookSites == 0) {
            throw PatchException("carDjQueuePatch: no RETURN_VOID found in $managerType.<init>")
        }

        // 8. Wire Dagger SingletonComponent lazy resolver so headless Android Auto playback
        //    (MusicBrowserService + BackgroundPlayerService without opening YTM UI) can resolve
        //    MusicPlaybackQueueOperationsManager on demand.
        val resolverSummary = wireSingletonQueueResolver(managerType)

        println(
            "carDjQueuePatch: wired $managerType (cmd=$commandType, storage=$storageType, meta=$metadataType, " +
                "videoId=${videoIdMethod.definingClass}->${videoIdMethod.name}, move=${laneMoveMethod.definingClass}->${laneMoveMethod.name}, " +
                "ctorHooks=$hookSites, $resolverSummary)",
        )
    }
}

private fun BytecodePatchContext.wireSingletonQueueResolver(managerType: String): String {
    val providerClassDef = YtmQueueManagerProviderFingerprint.originalClassDef
    val providerMethod = YtmQueueManagerProviderFingerprint.originalMethod
    val ctorCallIdx = YtmQueueManagerProviderFingerprint.instructionMatches[0].index
    val impl = providerMethod.implementation
        ?: throw PatchException("carDjQueuePatch: SwitchingProvider method has no body")

    val insns = impl.instructions.toList()
    val offsets = IntArray(insns.size)
    var pos = 0
    for (i in insns.indices) {
        offsets[i] = pos
        pos += insns[i].codeUnits
    }
    val offsetToIndex = HashMap<Int, Int>(insns.size * 2)
    for (i in insns.indices) {
        offsetToIndex[offsets[i]] = i
    }

    val ctorOffset = offsets[ctorCallIdx]
    var matchedKey: Int? = null
    var bestTarget = -1
    for (i in insns.indices) {
        val insn = insns[i]
        if (insn.opcode != Opcode.PACKED_SWITCH && insn.opcode != Opcode.SPARSE_SWITCH) continue
        val switchOffset = offsets[i]
        val payloadOffset = switchOffset + (insn as OffsetInstruction).codeOffset
        val payloadIdx = offsetToIndex[payloadOffset] ?: continue
        val payload = insns[payloadIdx] as? SwitchPayload ?: continue
        for (elem in payload.switchElements) {
            val targetOffset = switchOffset + elem.offset
            if (targetOffset <= ctorOffset && targetOffset > bestTarget) {
                val targetIdx = offsetToIndex[targetOffset] ?: continue
                val hasTerminatorBetween = (targetIdx until ctorCallIdx).any { j ->
                    val op = insns[j].opcode
                    op == Opcode.RETURN_OBJECT || op == Opcode.THROW
                }
                if (!hasTerminatorBetween) {
                    bestTarget = targetOffset
                    matchedKey = elem.key
                }
            }
        }
    }

    val switchKey = matchedKey ?: throw PatchException(
        "carDjQueuePatch: could not resolve Dagger switch key for $managerType in ${providerClassDef.type}->${providerMethod.name}",
    )

    val providerInterface = providerClassDef.interfaces.singleOrNull()
        ?: throw PatchException("carDjQueuePatch: expected single Provider interface on ${providerClassDef.type}")
    val providerGetMethod = interfaceClosure(providerInterface)
        .mapNotNull { classDefByOrNull(it) }
        .flatMap { it.methods }
        .firstOrNull { it.parameterTypes.isEmpty() && it.returnType == OBJECT }
        ?: throw PatchException("carDjQueuePatch: expected ()Object get() method in $providerInterface hierarchy")

    val singletonComponentType = providerClassDef.instanceFields.singleOrNull { it.type != "I" }?.type
        ?: throw PatchException("carDjQueuePatch: expected single SingletonComponent field on ${providerClassDef.type}")

    val singletonClass = mutableClassDefBy(singletonComponentType)
    val providerCtorSig = "${providerClassDef.type}-><init>(${singletonComponentType}I)V"

    var providerField: FieldReference? = null
    outer@ for (m in singletonClass.methods) {
        val mInsns = m.implementation?.instructions?.toList() ?: continue
        for (i in mInsns.indices) {
            val insn = mInsns[i]
            if (insn.opcode != Opcode.NEW_INSTANCE) continue
            val typeRef = (insn as? ReferenceInstruction)?.reference?.toString()
            if (typeRef != providerClassDef.type) continue

            val endKey = minOf(i + 5, mInsns.size - 1)
            val hasKey = (i + 1..endKey).any { j ->
                (mInsns[j] as? NarrowLiteralInstruction)?.narrowLiteral == switchKey
            }
            if (!hasKey) continue

            val endCtor = minOf(i + 6, mInsns.size - 1)
            val hasCtor = (i + 1..endCtor).any { j ->
                mInsns[j].opcode == Opcode.INVOKE_DIRECT &&
                    (mInsns[j] as? ReferenceInstruction)?.reference?.toString() == providerCtorSig
            }
            if (!hasCtor) continue

            val endPut = minOf(i + 10, mInsns.size - 1)
            for (j in (i + 2)..endPut) {
                if (mInsns[j].opcode == Opcode.IPUT_OBJECT) {
                    val fRef = (mInsns[j] as? ReferenceInstruction)?.reference as? FieldReference
                    if (fRef != null && fRef.definingClass == singletonComponentType && fRef.type == providerInterface) {
                        providerField = fRef
                        break@outer
                    }
                }
            }
        }
    }

    val resolvedField = providerField ?: throw PatchException(
        "carDjQueuePatch: could not locate Provider field for key=$switchKey on $singletonComponentType",
    )

    if (QUEUE_RESOLVER_INTERFACE !in singletonClass.interfaces) {
        singletonClass.interfaces.add(QUEUE_RESOLVER_INTERFACE)
    }

    addHelperMethod(
        singletonClass,
        name = "patch_carDjResolveQueue",
        params = emptyList(),
        returnType = OBJECT,
        registers = 2,
        smali = """
            iget-object v0, p0, $singletonComponentType->${resolvedField.name}:$providerInterface
            invoke-interface {v0}, $providerInterface->${providerGetMethod.name}()$OBJECT
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    val singletonCtors = singletonClass.methods.filter { it.name == "<init>" }
    var compHooks = 0
    for (ctor in singletonCtors) {
        val ctorImpl = ctor.implementation ?: continue
        val retIndices = ctorImpl.instructions
            .withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
            .asReversed()
        for (idx in retIndices) {
            ctor.addInstructions(
                idx,
                "invoke-static/range {p0 .. p0}, $BRIDGE_CLASS->captureResolver($QUEUE_RESOLVER_INTERFACE)V",
            )
            compHooks++
        }
    }
    if (compHooks == 0) {
        throw PatchException("carDjQueuePatch: no RETURN_VOID found in $singletonComponentType.<init>")
    }

    return "resolver=$singletonComponentType->${resolvedField.name} (key=$switchKey, compHooks=$compHooks)"
}

private data class ProtoParserRef(
    val definingClass: String,
    val methodName: String,
    val baseType: String,
)

private fun BytecodePatchContext.resolveQueueItemVideoIdMethod(
    metadataType: String,
    commandType: String,
): Method {
    val itemClass = YtmQueueItemImplFingerprint.originalClassDef
    val closure = interfaceClosure(itemClass.type)

    for (ifaceType in closure) {
        if (ifaceType == metadataType) continue
        val iface = classDefByOrNull(ifaceType) ?: continue
        if (!AccessFlags.INTERFACE.isSet(iface.accessFlags)) continue
        val stringGetters = iface.methods.filter { it.parameterTypes.isEmpty() && it.returnType == STRING }
        if (stringGetters.size == 1) {
            return stringGetters.single()
        }
    }
    throw PatchException(
        "carDjQueuePatch: could not resolve QueueItem videoId accessor on ${itemClass.type} (meta=$metadataType cmd=$commandType)",
    )
}

private fun BytecodePatchContext.interfaceClosure(type: String): Set<String> {
    val visited = mutableSetOf<String>()
    fun visit(candidate: String) {
        if (!visited.add(candidate)) return
        val def = classDefByOrNull(candidate) ?: return
        def.interfaces.forEach(::visit)
        def.superclass?.let(::visit)
    }
    visit(type)
    return visited
}

private fun BytecodePatchContext.invokeOpcode(method: MethodReference): String {
    if (method.name == "<init>") return "invoke-direct"
    if (method is Method && AccessFlags.PRIVATE.isSet(method.accessFlags)) return "invoke-direct"
    val owner = classDefByOrNull(method.definingClass)
    return if (owner != null && AccessFlags.INTERFACE.isSet(owner.accessFlags)) {
        "invoke-interface"
    } else {
        "invoke-virtual"
    }
}

private fun addHelperMethod(
    owner: app.morphe.patcher.util.proxy.mutableTypes.MutableClass,
    name: String,
    params: List<ImmutableMethodParameter>,
    returnType: String,
    registers: Int,
    smali: String,
) {
    val helper = MutableMethod(
        ImmutableMethod(
            owner.type,
            name,
            params,
            returnType,
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
        ),
    )
    helper.addInstructions(0, smali)
    owner.methods.add(helper)
}

private fun BytecodePatchContext.resolveProtoParser(
    commandType: String,
): ProtoParserRef {
    var current: ClassDef? = classDefBy(commandType)
    while (current != null) {
        val superType = current.superclass ?: break
        val superDef = classDefByOrNull(superType) ?: break
        val match = superDef.methods.firstOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.size == 3 &&
                m.parameterTypes[0].toString() == superType &&
                m.parameterTypes[1].toString() == "[B" &&
                m.parameterTypes[2].toString() == EXTENSION_REGISTRY_TYPE &&
                m.returnType == superType
        }
        if (match != null) {
            return ProtoParserRef(superDef.type, match.name, superType)
        }
        current = superDef
    }
    throw PatchException(
        "carDjQueuePatch: could not resolve parseFrom(T, byte[], ExtensionRegistryLite) in superclass chain of $commandType",
    )
}

private fun makePublic(field: MutableField) {
    val cleaned = field.accessFlags and
        AccessFlags.PRIVATE.value.inv() and
        AccessFlags.PROTECTED.value.inv()
    field.accessFlags = cleaned or AccessFlags.PUBLIC.value
}

private fun makePublic(method: MutableMethod) {
    val cleaned = method.accessFlags and
        AccessFlags.PRIVATE.value.inv() and
        AccessFlags.PROTECTED.value.inv()
    method.accessFlags = cleaned or AccessFlags.PUBLIC.value
}

private fun escapeSmaliString(value: String): String =
    value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "")
