package io.github.jibrilfr.truequeue.patches.queue

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.cloneParameters
import app.morphe.patcher.util.findInstructionIndicesReversedOrThrow
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import io.github.jibrilfr.truequeue.patches.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import io.github.jibrilfr.truequeue.patches.shared.EXTENSION
import io.github.jibrilfr.truequeue.patches.shared.invoke
import io.github.jibrilfr.truequeue.patches.shared.parseCommand
import io.github.jibrilfr.truequeue.patches.shared.settingsPatch
import io.github.jibrilfr.truequeue.patches.shared.showSetting
import io.github.jibrilfr.truequeue.patches.shared.wrap

internal const val KEEPER = "$EXTENSION/queue/QueueKeeper;"
private const val ABSENCE = "$EXTENSION/queue/Absence;"
private const val QUEUE_SAVING = "$EXTENSION/queue/QueueSaving;"
private const val QUEUE_ACCESS = "$EXTENSION/queue/QueueAccess;"
private const val QUEUE_SAVER = "$EXTENSION/queue/QueueSaver;"
private const val VERSIONED_ITEM = "$EXTENSION/queue/VersionedItem;"
private const val QUEUE_LISTENER = "$EXTENSION/queue/QueueListener;"
private const val PLAYING_LISTENER = "$EXTENSION/queue/PlayingListener;"

@Suppress("unused")
val personalQueuePatch = patch(
    name = "Personal queue",
    description = "Plays the songs you add to the queue right after the current one and in the order you added them, " +
        "before the rest of the playlist. They stay when you start another playlist or turn on shuffle.",
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(settingsPatch)

    execute {
        showSetting("hasPersonalQueue")
        addQueueAccess()
        addListeners()
        addVersions()
        hookUserActions()
        hookSaving()
        hookRestoration()
        followPlayback()
        addQueueSections()
        QueueEditorConstructorFingerprint.method.callAtEnd("$KEEPER->created($QUEUE_ACCESS)V")
    }
}

/** Lets the extension read and change the queue. */
private fun addQueueAccess() {
    val editor = mutableClassDefBy(EnqueueFingerprint.originalClassDef)
    val store = editor.fields.single { it.type == QueueStoreFingerprint.originalClassDef.type }

    val items = QueueItemsFingerprint.originalMethod
    editor.addPatchInterface(
        QUEUE_ACCESS,
        "truequeue_items",
        """
            iget-object v0, p0, $store
            ${items.invoke} { v0, p1 }, $items
            move-result-object v0
            invoke-interface { v0 }, Ljava/util/List;->toArray()[Ljava/lang/Object;
            move-result-object v0
            return-object v0
        """,
    )

    val playingIndex = PlayingIndexFingerprint.originalMethod
    editor.addPatchInterface(
        QUEUE_ACCESS,
        "truequeue_current",
        """
            iget-object v0, p0, $store
            ${playingIndex.invoke} { v0 }, $playingIndex
            move-result v0
            return v0
        """,
    )

    val mode = QueueModeFingerprint.originalMethod
    val localMode = LocalModeFingerprint.instructionMatches.last().fieldReference
    editor.addPatchInterface(
        QUEUE_ACCESS,
        "truequeue_isLocal",
        """
            iget-object v0, p0, $store
            ${mode.invoke} { v0 }, $mode
            move-result-object v0
            sget-object v1, $localMode
            if-ne v0, v1, :other_device
            const/4 v0, 0x1
            return v0
            :other_device
            const/4 v0, 0x0
            return v0
        """,
    )

    val id = ItemIdFingerprint.originalMethod
    editor.addPatchInterface(
        QUEUE_ACCESS,
        "truequeue_id",
        """
            check-cast p1, ${id.definingClass}
            invoke-interface { p1 }, $id
            move-result-wide v0
            return-wide v0
        """,
    )

    val videoIds = ItemVideoIdsFingerprint.originalMethod
    editor.addPatchInterface(
        QUEUE_ACCESS,
        "truequeue_videoIds",
        """
            check-cast p1, ${videoIds.definingClass}
            invoke-interface { p1 }, $videoIds
            move-result-object v0
            return-object v0
        """,
    )

    val (song, isDeviceFile) = PlaysDeviceFileFingerprint.instructionMatches.take(2).map { it.methodReference }
    editor.addPatchInterface(
        QUEUE_ACCESS,
        "truequeue_isDeviceFile",
        """
            check-cast p1, ${song.definingClass}
            invoke-interface { p1 }, $song
            move-result-object v0
            invoke-static { v0 }, $isDeviceFile
            move-result v0
            return v0
        """,
    )

    editor.addPatchInterface(
        QUEUE_ACCESS,
        "truequeue_enqueue",
        """
            ${parseCommand()}
            invoke-virtual { p0, v0 }, ${EnqueueFingerprint.originalMethod}
            return-void
        """,
    )

    val list = QueueListFingerprint.originalMethod
    val getQueue = """
        iget-object v0, p0, $store
        const/4 v1, 0x0
        ${list.invoke} { v0, v1 }, $list
        move-result-object v0
    """
    editor.addPatchInterface(
        QUEUE_ACCESS,
        "truequeue_move",
        """
            $getQueue
            invoke-interface { v0, p1, p2 }, ${QueueListMoveFingerprint.originalMethod}
            return-void
        """,
    )
    editor.addPatchInterface(
        QUEUE_ACCESS,
        "truequeue_insert",
        """
            $getQueue
            invoke-interface { v0, p1, p2 }, ${QueueListAddAllFingerprint.originalMethod}
            return-void
        """,
    )

    editor.addPatchInterface(
        QUEUE_ACCESS,
        "truequeue_remove",
        """
            iget-object v0, p0, $store
            ${list.invoke} { v0, p1 }, $list
            move-result-object v0
            invoke-interface { v0, p2 }, ${QueueListRemoveFingerprint.originalMethod}
            return-void
        """,
    )

    // The list that is shown has the same method as the one it shows, and is the one that can be recognized.
    val addQueueListener = ShownListAddListenerFingerprint.originalMethod
    val queueListener = addQueueListener.parameterTypes.single()
    val addPlayingListener = AddPlayingListenerFingerprint.originalMethod
    editor.addPatchInterface(
        QUEUE_ACCESS,
        "truequeue_listen",
        """
            $getQueue
            check-cast p1, $queueListener
            invoke-interface { v0, p1 }, ${list.returnType}->${addQueueListener.name}($queueListener)V
            iget-object v0, p0, $store
            check-cast p2, ${addPlayingListener.parameterTypes.single()}
            ${addPlayingListener.invoke} { v0, p2 }, $addPlayingListener
            return-void
        """,
    )
}

/** Lets the extension choose between the song and the video of an entry. */
private fun addVersions() {
    val (player, playedVersion) = PlayedVersionFingerprint.instructionMatches
    val chooseVersion = ChooseVersionFingerprint.originalMethod
    VersionedItemFingerprint.classDef.addPatchInterface(
        VERSIONED_ITEM,
        "truequeue_followPlayer",
        """
            iget-object v0, p0, ${player.fieldReference}
            ${playedVersion.methodReference.invoke} { v0 }, ${playedVersion.methodReference}
            move-result-object v0
            invoke-virtual { p0, v0 }, $chooseVersion
            return-void
        """,
    )
}

/** Makes the listeners of the extension implement the interfaces of the app. */
private fun addListeners() {
    mapOf(
        QUEUE_LISTENER to ShownListAddListenerFingerprint.originalMethod,
        PLAYING_LISTENER to AddPlayingListenerFingerprint.originalMethod,
    ).forEach { (listener, addListener) ->
        val type = addListener.parameterTypes.single().toString()
        classDefBy(type).methods.filter { AccessFlags.ABSTRACT.isSet(it.accessFlags) }.forEach { method ->
            mutableClassDefBy(listener).addPatchInterface(
                type,
                method.name,
                """
                    invoke-static { }, $KEEPER->changed()V
                    return-void
                """,
                method.parameterTypes.map { it.toString() },
            )
        }
    }
}

/** Tells the extension what the user adds, removes and drags. */
private fun hookUserActions() {
    EnqueueCallbackConstructorFingerprint.method.callAtEnd("$KEEPER->asked(Ljava/lang/Object;)V")

    hideSongsFromServer()

    val position = positionField()
    EnqueueSuccessFingerprint.originalMethod.wrap("truequeue_enqueueSuccess") { callOriginal ->
        """
            invoke-static { }, $KEEPER->beforeAdding()V
            $callOriginal
            iget-object v0, p0, $position
            invoke-static { p0, v0 }, $KEEPER->afterAdding(Ljava/lang/Object;Ljava/lang/Enum;)V
            return-void
        """
    }

    MoveInsteadOfEnqueueFingerprint.originalMethod.wrap("truequeue_moveInsteadOfEnqueue") { callOriginal ->
        """
            $callOriginal
            move-result v0
            invoke-static { v0, p2 }, $KEEPER->afterMovingInstead(ZLjava/lang/Enum;)V
            return v0
        """
    }

    RemoveFingerprint.originalMethod.wrap("truequeue_remove") { callOriginal ->
        """
            invoke-static { p1 }, $KEEPER->removed(Ljava/lang/Object;)V
            $callOriginal
            return-void
        """
    }

    DismissFingerprint.method.addInstructions(0, "invoke-static { }, $KEEPER->dismissed()V")

    DropFingerprint.originalMethod.wrap("truequeue_drop") { callOriginal ->
        """
            $callOriginal
            iget v0, p0, ${shownListField()}
            invoke-static { v0, p2 }, $KEEPER->dragged(II)V
            return-void
        """
    }
}

/**
 * The server remembers the queue, to shuffle it or to find what comes next. It would mix the songs of the user with the
 * playlist, so it is not told which queue they are added to.
 */
private fun hideSongsFromServer() {
    val request = EnqueueRequestFingerprint.method
    // The first optional parameter is the context of the queue.
    val context = request.parameterTypes.indexOfFirst { it.endsWith("/Optional;") }
    val optional = request.parameterTypes[context]
    request.addInstructions(
        0,
        """
            invoke-static { }, $KEEPER->isHiddenFromServer()Z
            move-result t0
            if-eqz t0, :not_hidden
            invoke-static { }, $optional->empty()$optional
            move-result-object p${context + 1}
            :not_hidden
            nop
        """,
    )

    val hasContext = KeepQueueContextFingerprint.instructionMatches.last()
    val flag = hasContext.getInstruction<TwoRegisterInstruction>().registerA
    KeepQueueContextFingerprint.method.addInstructions(
        hasContext.index + 1,
        """
            invoke-static { v$flag }, $KEEPER->keepQueueContext(I)I
            move-result v$flag
        """,
    )
}

/** Which of the two lists is shown: the queue, or the suggestions of autoplay. */
internal fun shownListField() = ShownListFingerprint.originalClassDef.fields.single { it.type == "I" }

/** Lets the extension save the queue as soon as the songs of the user change. */
private fun hookSaving() {
    val save = SaveQueueFingerprint.originalMethod
    val constructor = SaveQueueConstructorFingerprint.originalMethod
    QueueSaverConstructorFingerprint.classDef.addPatchInterface(
        QUEUE_SAVER,
        "truequeue_save",
        """
            new-instance v0, ${save.definingClass}
            invoke-direct { v0, p0 }, $constructor
            const/4 v1, 0x0
            ${save.invoke} { v0, v1 }, $save
            return-void
        """,
    )
    QueueSaverConstructorFingerprint.method.callAtEnd("$QUEUE_SAVING->saverCreated($QUEUE_SAVER)V")
}

/** The queue of the server does not have the songs of the user in their order. */
private fun hookRestoration() {
    val savedAt = RestoreQueueFingerprint.instructionMatches.first()
    val register = savedAt.getInstruction<TwoRegisterInstruction>().registerA
    RestoreQueueFingerprint.method.addInstructions(
        savedAt.index + 1,
        """
            invoke-static { v$register, v${register + 1} }, $QUEUE_SAVING->savedQueueTime(J)J
            move-result-wide v$register
        """,
    )
}

/** Tells the extension when music plays, to know for how long the user was away. */
private fun followPlayback() {
    val setState = PlaybackStateFingerprint.instructionMatches.single()
    val state = setState.getInstruction<FiveRegisterInstruction>().registerD
    PlaybackStateFingerprint.method.addInstructions(
        setState.index,
        "invoke-static { v$state }, $ABSENCE->playbackState(Landroid/media/session/PlaybackState;)V",
    )
}

/** Calls a static method with the created object at the end of this constructor. */
private fun MutableMethod.callAtEnd(method: String) {
    // The parameters are cloned, so p0 is still the created object at the end.
    val constructor = cloneParameters()
    constructor.findInstructionIndicesReversedOrThrow(opcode(Opcode.RETURN_VOID)).forEach { index ->
        constructor.addInstructions(index, "invoke-static { p0 }, $method")
    }
}
