package app.hagiahaya.patches.slack.logger

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_SLACK
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.hagiahaya.patches.slack.settings.addPatchedFeature
import app.hagiahaya.patches.slack.settings.settingsPatch
import app.hagiahaya.patches.slack.shared.SINGLE_CLASS
import app.hagiahaya.patches.slack.shared.mapReturnedObjects
import app.hagiahaya.patches.slack.shared.singleMethod
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.p0Register

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/slack/MessageLoggerPatch;"

private const val JSON_INFLATER_CLASS = "Lslack/commons/json/JsonInflater;"

private const val LOGGED_HISTORY_INTERFACE = "Lapp/hagiahaya/extension/slack/MessageLoggerPatch\$LoggedHistory;"

private const val LOGGED_REPLIES_INTERFACE = "Lapp/hagiahaya/extension/slack/MessageLoggerPatch\$LoggedReplies;"

@Suppress("unused")
val messageLoggerPatch = patch(
    name = "Message logger",
    description = "Adds options to keep the messages others delete, marked as deleted, and to show " +
        "the earlier versions of the messages others edit below them. Patch settings list them in a message log.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SLACK)

    dependsOn(settingsPatch)

    execute {
        requireExtensionMethods(
            EXTENSION_CLASS,
            "onJsonInflaterCreated",
            "newSyncedState",
            "keepDeletedMessage",
            "onMessageUpdate",
            "getHistoryMapper",
            "addLoggedReplies",
        )
        addPatchedFeature("messageLogger")

        // Keep the JSON parser, to turn messages into JSON and back.
        JsonInflaterConstructorFingerprint.let {
            // After the constructor of Object, once the parser can be used.
            it.method.addInstruction(
                it.instructionMatches.first().index + 1,
                "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onJsonInflaterCreated($JSON_INFLATER_CLASS)V"
            )
        }

        // R8 removed the constructor of the state, which Java code cannot do without, so create it
        // like Slack does, in the placeholder method of the extension.
        NewSyncedStateFingerprint.method.apply {
            val register = findFreeRegister(0)
            addInstructions(
                0,
                """
                    new-instance v$register, Lslack/model/Synced;
                    invoke-direct { v$register }, Ljava/lang/Object;-><init>()V
                    return-object v$register
                """
            )
        }

        // Decorate a message with its earlier versions and its deletion before it replaces the
        // cached copy, so the rest of updateMessage() writes and shows the decorated message.
        // This also runs when keepDeletedMessage() below calls updateMessage() to show a message
        // as deleted.
        UpdateMessageFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p2 }, $EXTENSION_CLASS->onMessageUpdate($MESSAGE_PERSISTENCE_HELPER_CLASS${"Ljava/lang/String;"}Lslack/model/Message;)Lslack/model/Message;
                move-result-object p2
            """
        )

        // Keep deleted messages instead of removing them. keepDeletedMessage() must run and
        // decide before the removal below (and before the other patch's own hook on this
        // method, if present) runs at all, so it can save the deletion before onMessageDeleted()
        // of the other patch checks it, and skip the removal entirely when the message is kept.
        RemoveMessageFingerprint.method.apply {
            val jsonDataType = constructorAssignedFieldType(SOCKET_EVENT_WRAPPER_CLASS, "jsonData")
            // The added code reads p0 (this) and p1 (event), which can be higher registers than
            // the field instructions accept, so they are copied to free registers first.
            val provider = getFreeRegisterProvider(0, 5, p0Register, p0Register + 1)
            val handler = provider.getFreeRegister4Bit()
            val event = provider.getFreeRegister4Bit()
            val x = provider.getFreeRegister4Bit()
            val y = provider.getFreeRegister4Bit()
            val z = provider.getFreeRegister4Bit()

            // The event is parsed like Slack does. The extension reads the channel and the time of
            // the message from it, so the calls of their getters that the fingerprint of Keep
            // message history finds stay the ones of Slack, whichever patch runs first.
            addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v$handler, p0
                    move-object/from16 v$event, p1
                    iget-object v$x, v$handler, $MESSAGE_EVENT_HANDLER_CLASS->jsonInflater:$JSON_INFLATER_CLASS
                    iget-object v$y, v$event, $SOCKET_EVENT_WRAPPER_CLASS->jsonData:$jsonDataType
                    const-class v$z, $MESSAGE_DELETED_EVENT_CLASS
                    invoke-interface { v$x, v$y, v$z }, $JSON_INFLATER_CLASS->inflate($jsonDataType${"Ljava/lang/Class;"})Ljava/lang/Object;
                    move-result-object v$x
                    check-cast v$x, $MESSAGE_DELETED_EVENT_CLASS
                    iget-object v$y, v$handler, $MESSAGE_EVENT_HANDLER_CLASS->messagePersistenceHelper:$MESSAGE_PERSISTENCE_HELPER_CLASS
                    invoke-static { v$y, v$x }, $EXTENSION_CLASS->keepDeletedMessage($MESSAGE_PERSISTENCE_HELPER_CLASS$MESSAGE_DELETED_EVENT_CLASS)Z
                    move-result v$x
                    if-eqz v$x, :notKept
                    return-void
                    :notKept
                    nop
                """
            )
        }

        // Add the logged messages to the pages of history, as Slack replaces its cache with them.
        // Every page history() returns is mapped, which also maps the pages that the patch keeping
        // the message history may return from the archive instead.
        HistoryFingerprint.let { fingerprint ->
            fingerprint.classDef.addPatchInterface(
                LOGGED_HISTORY_INTERFACE,
                "patch_addLoggedMessages",
                """
                    if-eqz p1, :none
                    check-cast p2, $CONVERSATION_REQUEST_CLASS
                    invoke-static { p2 }, $EXTENSION_CLASS->getHistoryMapper($CONVERSATION_REQUEST_CLASS)Lio/reactivex/rxjava3/functions/Function;
                    move-result-object v0
                    # Null while the settings of the patch are off.
                    if-eqz v0, :none
                    check-cast p1, $SINGLE_CLASS
                    invoke-virtual { p1, v0 }, ${singleMethod("map", "Lio/reactivex/rxjava3/functions/Function;")}
                    move-result-object p1
                    :none
                    return-object p1
                """
            )
            // p1 is the request.
            fingerprint.method.mapReturnedObjects(LOGGED_HISTORY_INTERFACE, "patch_addLoggedMessages", listOf(1))
        }

        // Add the logged replies to the replies of a thread. invokeSuspend() is a coroutine
        // state machine with several returns, and each of them is mapped.
        GetThreadFingerprint.let { fingerprint ->
            fingerprint.classDef.addPatchInterface(
                LOGGED_REPLIES_INTERFACE,
                "patch_addLoggedReplies",
                """
                    move-object v0, p1
                    iget-object v1, p0, $GET_THREAD_COROUTINE_CLASS->${'$'}channelId:Ljava/lang/String;
                    iget-object v2, p0, $GET_THREAD_COROUTINE_CLASS->${'$'}threadTs:Ljava/lang/String;
                    iget-object v3, p0, $GET_THREAD_COROUTINE_CLASS->${'$'}oldestTs:Ljava/lang/String;
                    iget-object v4, p0, $GET_THREAD_COROUTINE_CLASS->${'$'}latestTs:Ljava/lang/String;
                    iget-boolean v5, p0, $GET_THREAD_COROUTINE_CLASS->${'$'}inclusive:Z
                    invoke-static/range { v0 .. v5 }, $EXTENSION_CLASS->addLoggedReplies(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Ljava/lang/Object;
                    move-result-object v0
                    return-object v0
                """
            )
            fingerprint.method.mapReturnedObjects(LOGGED_REPLIES_INTERFACE, "patch_addLoggedReplies")
        }
    }
}
