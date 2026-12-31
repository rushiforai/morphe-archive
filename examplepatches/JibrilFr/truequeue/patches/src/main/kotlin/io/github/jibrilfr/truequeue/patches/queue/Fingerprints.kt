/*
 * The fingerprints of the queue are based on the "Jam queue sharing" patch of Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3014
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package io.github.jibrilfr.truequeue.patches.queue

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.InstructionLocation.MatchBeforeWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import io.github.jibrilfr.truequeue.patches.shared.supertypes

private const val OBJECT = "Ljava/lang/Object;"
private const val LIST = "Ljava/util/List;"

/** Sends the request that adds songs to the queue, in the class that edits the queue. */
internal object EnqueueFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf(
        "com/google/android/apps/youtube/music/player/queue/MusicPlaybackQueueOperationsManager",
        "enqueue",
        "enqueue item, QueueTarget: %s, position: %s",
    ),
    filters = listOf(
        methodCall(
            parameters = listOf("L", "Ljava/util/concurrent/Executor;"),
            returnType = "Lcom/google/common/util/concurrent/ListenableFuture;",
        ),
        fieldAccess(definingClass = "this", opcode = Opcode.IGET_OBJECT, location = MatchBeforeWithin(4)),
        // The callback that receives the songs.
        methodCall(name = "<init>", location = MatchAfterWithin(8)),
    ),
)

internal object QueueEditorConstructorFingerprint : Fingerprint(
    classFingerprint = EnqueueFingerprint,
    name = "<init>",
)

/** Adds the songs the server answered with to the queue. */
internal object EnqueueSuccessFingerprint : Fingerprint(
    definingClass = { EnqueueFingerprint.instructionMatches[2].methodReference.definingClass },
    returnType = "V",
    parameters = listOf(OBJECT),
    strings = listOf("MusicQueueCallback onSuccess, numItems: %d, insertIndex: %d"),
    filters = listOf(
        opcode(Opcode.CHECK_CAST),
        // The answer of the server.
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(1)),
    ),
)

/** Prepares the request that adds songs to the queue. */
internal object EnqueueRequestFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("music/get_queue"),
    custom = { method, _ -> method.parameterTypes.any { it.toString() == positionType() } },
)

private object EnqueueAnswerListenerFingerprint : Fingerprint(
    strings = listOf("Failed to fetch queue items via MusicQueue response"),
)

/** Keeps the context of the queue that comes with the added songs, if a flag of the answer says that there is one. */
internal object KeepQueueContextFingerprint : Fingerprint(
    classFingerprint = EnqueueAnswerListenerFingerprint,
    parameters = listOf(OBJECT),
    returnType = "V",
    filters = listOf(
        fieldAccess(
            definingClass = { EnqueueSuccessFingerprint.instructionMatches[1].fieldReference.type },
            type = "I",
            opcode = Opcode.IGET,
        ),
        opcode(Opcode.AND_INT_LIT16, location = MatchAfterImmediately()),
    ),
)

internal object EnqueueCallbackConstructorFingerprint : Fingerprint(
    classFingerprint = EnqueueSuccessFingerprint,
    name = "<init>",
)

/** Adds a song the app already has, by moving it. Its parameters are the song and the position. */
internal object MoveInsteadOfEnqueueFingerprint : Fingerprint(
    classFingerprint = EnqueueFingerprint,
    parameters = { listOf(queueItemType(), positionType()) },
    returnType = { "Z" },
)

/** Removes an entry the user swiped away, or removed from its menu. */
internal object RemoveFingerprint : Fingerprint(
    classFingerprint = EnqueueFingerprint,
    parameters = listOf("L"),
    returnType = "V",
    filters = listOf(
        methodCall(parameters = listOf(OBJECT), returnType = "Z"),
        methodCall(parameters = listOf("L", "Z"), returnType = "V"),
        methodCall(parameters = listOf("I"), returnType = "L"),
    ),
)

/** If the playing entry is a file of this device. The app also has the opposite method. */
internal object PlaysDeviceFileFingerprint : Fingerprint(
    classFingerprint = EnqueueFingerprint,
    parameters = emptyList(),
    returnType = "Z",
    filters = listOf(
        // The song of the entry.
        methodCall(
            parameters = emptyList(),
            returnType = "L",
            opcodes = listOf(Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE),
        ),
        methodCall(
            parameters = listOf("L"),
            returnType = "Z",
            opcodes = listOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE),
            location = MatchAfterWithin(1),
        ),
        opcode(Opcode.IF_EQZ, location = MatchAfterWithin(1)),
    ),
)

internal fun queueItemType() = RemoveFingerprint.originalMethod.parameterTypes.single().toString()

/** The enum of the positions a song can be added at. The callback keeps the one the user chose. */
internal fun positionType() = positionField().type

internal fun positionField() = EnqueueSuccessFingerprint.originalClassDef.fields.single { field ->
    classDefByOrNull(field.type)?.let { AccessFlags.ENUM.isSet(it.accessFlags) } == true
}

/** Empties the queue when the user closes the player. */
internal object DismissFingerprint : Fingerprint(
    parameters = emptyList(),
    returnType = "V",
    filters = listOf(string("destroyQueuePlayback")),
)

/** Chooses the most recent queue when the app opens: the one of this device or the one of the server. */
internal object RestoreQueueFingerprint : Fingerprint(
    name = "call",
    parameters = emptyList(),
    returnType = OBJECT,
    filters = listOf(
        // When the queue of this device was saved.
        fieldAccess(type = "J", opcode = Opcode.IGET_WIDE),
        methodCall(name = "ofMillis", parameters = listOf("J"), location = MatchAfterWithin(5)),
        string("isLocalQueueNewerThanServerQueue"),
    ),
)

/** Saves the queue. The class that decides when to do it creates this one with itself as the only parameter. */
internal object SaveQueueFingerprint : Fingerprint(
    parameters = listOf(OBJECT),
    returnType = "V",
    strings = listOf("saveQueueSnapshot"),
)

internal object SaveQueueConstructorFingerprint : Fingerprint(
    classFingerprint = SaveQueueFingerprint,
    name = "<init>",
    parameters = listOf("L"),
)

internal object QueueSaverConstructorFingerprint : Fingerprint(
    definingClass = { SaveQueueConstructorFingerprint.originalMethod.parameterTypes.single().toString() },
    name = "<init>",
)

/** Tells Android what the player does. Other patches can do it too, without this class of the support library. */
internal object PlaybackStateFingerprint : Fingerprint(
    parameters = listOf("Landroid/support/v4/media/session/PlaybackStateCompat;"),
    returnType = "V",
    filters = listOf(
        methodCall("Landroid/media/session/MediaSession;->setPlaybackState(Landroid/media/session/PlaybackState;)V"),
    ),
)

/** Stores the queue, which is made of the list the user sees and of the suggestions of autoplay. */
internal object QueueStoreFingerprint : Fingerprint(
    strings = listOf("Trying to call replaceQueueContents with an empty queue."),
)

/** Copies the entries of one of the lists. */
internal object QueueItemsFingerprint : Fingerprint(
    classFingerprint = QueueStoreFingerprint,
    parameters = listOf("I"),
    returnType = LIST,
)

/** Gets one of the lists, which can be changed. */
internal object QueueListFingerprint : Fingerprint(
    classFingerprint = QueueStoreFingerprint,
    parameters = listOf("I"),
    returnType = "L",
    custom = { method, _ -> method.returnType != LIST },
)

private fun listType() = QueueListFingerprint.originalMethod.returnType

internal object QueueListMoveFingerprint : Fingerprint(
    definingClass = { listType() },
    parameters = { listOf("I", "I") },
    returnType = { "V" },
)

internal object QueueListAddAllFingerprint : Fingerprint(
    definingClass = { listType() },
    name = "addAll",
    parameters = { listOf("I", "Ljava/util/Collection;") },
)

internal object QueueListRemoveFingerprint : Fingerprint(
    definingClass = { listType() },
    name = "remove",
    parameters = { listOf("I") },
)

/** The index of the playing entry, read from the queue itself. */
internal object PlayingIndexFingerprint : Fingerprint(
    classFingerprint = QueueStoreFingerprint,
    parameters = emptyList(),
    returnType = "I",
    filters = listOf(
        fieldAccess(definingClass = "this", opcode = Opcode.IGET_OBJECT),
        methodCall(
            parameters = emptyList(),
            returnType = "I",
            opcodes = listOf(Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE),
            location = MatchAfterImmediately(),
        ),
    ),
)

private fun queueField() = PlayingIndexFingerprint.instructionMatches[0].fieldReference

/** If the queue plays on this device or on another one. */
internal object QueueModeFingerprint : Fingerprint(
    classFingerprint = QueueStoreFingerprint,
    parameters = emptyList(),
    returnType = "L",
    filters = listOf(
        fieldAccess(reference = { queueField() }, opcode = Opcode.IGET_OBJECT),
        methodCall(
            definingClass = { queueField().type },
            parameters = emptyList(),
            returnType = "L",
            location = MatchAfterImmediately(),
        ),
    ),
)

/** Registers a listener of the playing index. The other listeners are told about the playing entry. */
internal object AddPlayingListenerFingerprint : Fingerprint(
    classFingerprint = QueueStoreFingerprint,
    parameters = listOf("L"),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Ljava/util/Set;", name = "add", parameters = listOf(OBJECT), returnType = "Z"),
    ),
    custom = { method, _ ->
        // The listener has a single method, that receives the previous and the new index.
        classDefByOrNull(method.parameterTypes.single().toString())
            ?.methods?.singleOrNull()?.parameterTypes?.map { it.toString() } == listOf("I", "I")
    },
)

/** The list the user sees and drags. It reports the removal of entries it does not know. */
internal object ShownListFingerprint : Fingerprint(
    strings = listOf("Index to be removed is missing. Position: %d"),
)

/** Tells the app about a drag once the user dropped the entry. Its parameters are both indexes. */
internal object DropFingerprint : Fingerprint(
    classFingerprint = ShownListFingerprint,
    parameters = listOf("I", "I"),
    returnType = "V",
    filters = listOf(
        methodCall(reference = { QueueListMoveFingerprint.originalMethod }),
        methodCall(parameters = listOf("L", "L"), returnType = "V"),
        fieldAccess(definingClass = "this", opcode = Opcode.IPUT_OBJECT),
    ),
)

/** Registers a listener of the changes of a list. The list the user sees implements it with a set. */
internal object ShownListAddListenerFingerprint : Fingerprint(
    classFingerprint = ShownListFingerprint,
    parameters = listOf("L"),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Ljava/util/Set;", name = "add", parameters = listOf(OBJECT), returnType = "Z"),
    ),
)

/** The id of an entry, declared by the contract of the entries that also gives a command. */
internal object ItemIdFingerprint : Fingerprint(
    parameters = emptyList(),
    returnType = "J",
    custom = { _, owner ->
        AccessFlags.INTERFACE.isSet(owner.accessFlags) &&
            owner.methods.any {
                it.parameterTypes.isEmpty() &&
                    it.returnType == EnqueueFingerprint.originalMethod.parameterTypes.single().toString()
            } &&
            owner.type in supertypes(queueItemType())
    },
)

/** The ids of the song and of the music video of an entry. */
internal object ItemVideoIdsFingerprint : Fingerprint(
    definingClass = { queueItemType() },
    parameters = { emptyList() },
    returnType = { LIST },
)

/** An entry that exists both as a song and as a music video. */
internal object VersionedItemFingerprint : Fingerprint(
    name = "<init>",
    interfaces = { listOf(queueItemType()) },
    parameters = { listOf("J", "L", "L") },
)

/** Chooses the version of an entry. Its parameter tells what the player plays: songs or videos. */
internal object ChooseVersionFingerprint : Fingerprint(
    classFingerprint = VersionedItemFingerprint,
    parameters = listOf("L"),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "this", parameters = listOf("L"), returnType = "L"),
        fieldAccess(definingClass = "this", opcode = Opcode.IPUT_OBJECT, location = MatchAfterWithin(3)),
    ),
)

/** Reads what the player plays now, to choose a picture. */
internal object PlayedVersionFingerprint : Fingerprint(
    classFingerprint = VersionedItemFingerprint,
    parameters = { emptyList() },
    filters = listOf(
        fieldAccess(definingClass = "this", opcode = Opcode.IGET_OBJECT),
        methodCall(
            parameters = emptyList(),
            returnType = { ChooseVersionFingerprint.originalMethod.parameterTypes.single().toString() },
            location = MatchAfterImmediately(),
        ),
    ),
)

/** Keeps the constant of the queue that plays on this device. */
internal object LocalModeFingerprint : Fingerprint(
    definingClass = { QueueModeFingerprint.originalMethod.returnType },
    name = "<clinit>",
    filters = listOf(
        string("LOCAL"),
        methodCall("Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V"),
        fieldAccess(type = { QueueModeFingerprint.originalMethod.returnType }, opcode = Opcode.SPUT_OBJECT),
    ),
)
