package app.hagiahaya.patches.slack.history

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_SLACK
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.hagiahaya.patches.slack.settings.addPatchedFeature
import app.hagiahaya.patches.slack.settings.settingsPatch
import app.hagiahaya.patches.slack.shared.SINGLE_CLASS
import app.hagiahaya.patches.slack.shared.SlackAppOnCreateFingerprint
import app.hagiahaya.patches.slack.shared.mapReturnedObjects
import app.hagiahaya.patches.slack.shared.singleMethod
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/slack/KeepMessageHistoryPatch;"

private const val ARCHIVE_ACTIVITY = "app.hagiahaya.extension.slack.MessageArchiveActivity"

private const val ARCHIVE_SEARCH_ACTIVITY = "app.hagiahaya.extension.slack.MessageArchiveSearchActivity"

private const val JSON_INFLATER_CLASS = "Lslack/commons/json/JsonInflater;"

private const val REPLY_REPOSITORY_CLASS = "Lslack/reply/impl/ReplyRepositoryImpl;"

private const val ARCHIVED_HISTORY_INTERFACE = "Lapp/hagiahaya/extension/slack/KeepMessageHistoryPatch\$ArchivedHistory;"

private const val ARCHIVED_REPLIES_INTERFACE = "Lapp/hagiahaya/extension/slack/KeepMessageHistoryPatch\$ArchivedReplies;"

private const val SHORTCUT_BACKGROUND_COLOR = "hagiahaya_shortcut_background"

/**
 * How many instructions before loading the SQL of a statement the lambda binding it is looked for.
 */
private const val BINDER_SEARCH_DISTANCE = 10

private val messageArchiveShortcutPatch = patch {
    execute {
        resourceXml("res/values/colors.xml").use { colors ->
            colors.root.appendChild("color") {
                setAttribute("name", SHORTCUT_BACKGROUND_COLOR)
                text = "#4A154B"
            }
        }

        /**
         * Adds a screen of the extension and a shortcut to it to the app icon,
         * with an icon of Slack in white on the aubergine of the app icon.
         */
        fun addScreen(activity: String, id: String, label: String, slackIcon: String) {
            resourceXml("AndroidManifest.xml").use { manifest ->
                manifest.root.children("application").single().appendChild("activity") {
                    setAttribute("android:name", activity)
                    setAttribute("android:label", "@string/$id")
                    setAttribute("android:exported", "false")
                }
            }

            resourceXml("res/values/strings.xml").use { strings ->
                strings.root.appendChild("string") {
                    setAttribute("name", id)
                    text = label
                }
            }

            val icon = "${id}_shortcut"
            resourceFile("res/drawable/$slackIcon.xml").copyTo(resourceFile("res/drawable/${icon}_foreground.xml"), overwrite = true)
            resourceXml("res/drawable/${icon}_foreground.xml").use { foreground ->
                foreground.elements("path").forEach { it.setAttribute("android:fillColor", "#FFFFFF") }
            }
            resourceFile("res/drawable/$icon.xml").writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
                    <background android:drawable="@color/$SHORTCUT_BACKGROUND_COLOR" />
                    <foreground>
                        <inset android:drawable="@drawable/${icon}_foreground" android:inset="34%" />
                    </foreground>
                </adaptive-icon>
                """.trimIndent()
            )

            // Long pressing the app icon offers the screen.
            resourceXml("res/xml/shortcut.xml").use { shortcuts ->
                shortcuts.root.appendChild("shortcut") {
                    setAttribute("android:shortcutId", id)
                    setAttribute("android:enabled", "true")
                    setAttribute("android:icon", "@drawable/$icon")
                    setAttribute("android:shortcutShortLabel", "@string/$id")
                    appendChild("intent") {
                        setAttribute("android:action", "android.intent.action.VIEW")
                        setAttribute("android:targetPackage", packageMetadata.packageName)
                        setAttribute("android:targetClass", activity)
                    }
                }
            }
        }

        addScreen(ARCHIVE_ACTIVITY, "hagiahaya_message_archive", "Message archive", "history")
        addScreen(ARCHIVE_SEARCH_ACTIVITY, "hagiahaya_message_archive_search", "Search archive", "search")
    }
}

/**
 * Calls the extension method [hookName] with the leading arguments of the lambda that binds
 * [statement], everywhere it is created. The lambda is created right before the SQL of the
 * statement is loaded, so it is the closest constructor call before the SQL.
 */
private fun hookCacheStatement(statement: CacheStatement, hookName: String) {
    val parameters = statement.binderParameters
    val registerCount = parameters.sumOf { if (it == "J" || it == "D") 2L else 1L }.toInt()
    // Classes of the app are passed as objects, which the extension cannot name.
    val hookParameters = parameters.joinToString("") {
        if (it.startsWith("L") && !it.startsWith("Ljava/")) "Ljava/lang/Object;" else it
    }

    Fingerprint(
        filters = listOf(
            string(statement.sqlPrefix, StringComparisonType.STARTS_WITH),
            methodCall(
                name = "<init>",
                opcodes = listOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE),
                location = InstructionLocation.MatchBeforeWithin(BINDER_SEARCH_DISTANCE),
            ),
        ),
    ).matchAll().forEach { match ->
        val binder = match.instructionMatches[1]
        // R8 merges lambdas, so the constructor can have more parameters after those of the statement.
        val binderParameters = binder.methodReference.parameterTypes.take(parameters.size).map(CharSequence::toString)
        if (binderParameters != parameters) {
            throw PatchException("Unexpected arguments of \"${statement.sqlPrefix}\" in ${match.method}")
        }

        // The first register is the lambda being created.
        val arguments = binder.instruction.registersUsed.drop(1).take(registerCount)
        val invoke = if (binder.instruction is RegisterRangeInstruction) {
            "invoke-static/range { v${arguments.first()} .. v${arguments.last()} }"
        } else {
            "invoke-static { ${arguments.joinToString { "v$it" }} }"
        }
        match.method.addInstruction(binder.index, "$invoke, $EXTENSION_CLASS->$hookName($hookParameters)V")
    }
}

@Suppress("unused")
val keepMessageHistoryPatch = patch(
    name = "Keep message history",
    description = "Keeps a copy of the messages Slack loads on the device, and shows the copies " +
        "where the server hides older messages, such as after 90 days on the free plan. " +
        "Only the messages loaded while the patched app is used are kept. " +
        "Long press the app icon and choose \"Search archive\" to search the copies, " +
        "or \"Message archive\" to turn it off, export or delete them.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SLACK)

    dependsOn(messageArchiveShortcutPatch, settingsPatch)

    execute {
        requireExtensionMethods(
            EXTENSION_CLASS,
            "initialize",
            "onMessageInserted",
            "onMessageInsertedIfAbsent",
            "onMessageUpdated",
            "onThreadMessageInserted",
            "onThreadMessageUpdated",
            "onMessageDeleted",
            "getArchivedHistory",
            "getHistoryMapper",
            "addArchivedReplies",
        )
        addPatchedFeature("keepMessageHistory")

        SlackAppOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->initialize(Landroid/content/Context;)V"
        )

        // region Archive the messages Slack caches.

        // The arguments are passed on as they are, from local_id to message_json.
        hookCacheStatement(insertMessageStatement, "onMessageInserted")
        hookCacheStatement(insertOrIgnoreMessageStatement, "onMessageInsertedIfAbsent")
        // From ts to message_blob.
        hookCacheStatement(insertThreadMessageStatement, "onThreadMessageInserted")
        // From ts to local_id.
        hookCacheStatement(updateMessageStatement, "onMessageUpdated")
        // From message_blob to local_id.
        hookCacheStatement(updateThreadMessageBlobStatement, "onThreadMessageUpdated")

        RemoveMessageEventFingerprint.let { fingerprint ->
            val channel = fingerprint.instructionMatches[1].getInstruction<OneRegisterInstruction>().registerA
            val deletedTsResult = fingerprint.instructionMatches[3]
            val deletedTs = deletedTsResult.getInstruction<OneRegisterInstruction>().registerA

            fingerprint.method.apply {
                val insertIndex = deletedTsResult.index + 1
                // Non-range calls only take 4-bit registers, so the strings are copied to such registers.
                val provider = getFreeRegisterProvider(insertIndex, 2, channel, deletedTs)
                val channelCopy = provider.getFreeRegister4Bit()
                val deletedTsCopy = provider.getFreeRegister4Bit()

                addInstructions(
                    insertIndex,
                    """
                        move-object/from16 v$channelCopy, v$channel
                        move-object/from16 v$deletedTsCopy, v$deletedTs
                        invoke-static { v$channelCopy, v$deletedTsCopy }, $EXTENSION_CLASS->onMessageDeleted(Ljava/lang/String;Ljava/lang/String;)V
                    """
                )
            }
        }

        // endregion

        // region Show archived messages where the server hides them.

        ConversationHistoryFingerprint.let { fingerprint ->
            val historyApi = fingerprint.originalClassDef.type

            // Add the archived messages to every page of history the server returns.
            fingerprint.classDef.addPatchInterface(
                ARCHIVED_HISTORY_INTERFACE,
                "patch_addArchivedMessages",
                """
                    if-eqz p1, :none
                    iget-object v0, p0, $historyApi->jsonInflater:$JSON_INFLATER_CLASS
                    check-cast p2, $CONVERSATION_REQUEST_CLASS
                    invoke-static { v0, p2 }, $EXTENSION_CLASS->getHistoryMapper($JSON_INFLATER_CLASS$CONVERSATION_REQUEST_CLASS)Lio/reactivex/rxjava3/functions/Function;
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
            val method = fingerprint.method.mapReturnedObjects(
                ARCHIVED_HISTORY_INTERFACE,
                "patch_addArchivedMessages",
                listOf(1),
            )

            // Answer the request for a page of the archive without sending it. Added after the
            // returns are mapped, so this page is not mapped again.
            method.apply {
                val provider = getFreeRegisterProvider(0, 2, p0Register, p0Register + 1)
                val inflater = provider.getFreeRegister4Bit()
                val request = provider.getFreeRegister4Bit()

                addInstructionsWithLabels(
                    0,
                    """
                        move-object/from16 v$inflater, p0
                        iget-object v$inflater, v$inflater, $historyApi->jsonInflater:$JSON_INFLATER_CLASS
                        move-object/from16 v$request, p1
                        invoke-static { v$inflater, v$request }, $EXTENSION_CLASS->getArchivedHistory($JSON_INFLATER_CLASS$CONVERSATION_REQUEST_CLASS)Lslack/services/api/conversations/MsgHistory;
                        move-result-object v$inflater
                        if-eqz v$inflater, :send
                        invoke-static { v$inflater }, ${singleMethod("just", "Ljava/lang/Object;")}
                        move-result-object v$inflater
                        return-object v$inflater
                        :send
                        nop
                    """
                )
            }
        }

        // Add the archived replies to the replies of a thread. invokeSuspend() is a coroutine
        // state machine with several returns, and each of them is mapped.
        GetThreadInvokeSuspendFingerprint.let { fingerprint ->
            fingerprint.classDef.addPatchInterface(
                ARCHIVED_REPLIES_INTERFACE,
                "patch_addArchivedReplies",
                """
                    move-object v0, p1
                    iget-object v1, p0, $GET_THREAD_COROUTINE_CLASS->this${'$'}0:$REPLY_REPOSITORY_CLASS
                    iget-object v1, v1, $REPLY_REPOSITORY_CLASS->jsonInflater:$JSON_INFLATER_CLASS
                    iget-object v2, p0, $GET_THREAD_COROUTINE_CLASS->${'$'}channelId:Ljava/lang/String;
                    iget-object v3, p0, $GET_THREAD_COROUTINE_CLASS->${'$'}threadTs:Ljava/lang/String;
                    iget-object v4, p0, $GET_THREAD_COROUTINE_CLASS->${'$'}oldestTs:Ljava/lang/String;
                    iget-object v5, p0, $GET_THREAD_COROUTINE_CLASS->${'$'}latestTs:Ljava/lang/String;
                    iget-boolean v6, p0, $GET_THREAD_COROUTINE_CLASS->${'$'}inclusive:Z
                    invoke-static/range { v0 .. v6 }, $EXTENSION_CLASS->addArchivedReplies(Ljava/lang/Object;${JSON_INFLATER_CLASS}Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Ljava/lang/Object;
                    move-result-object v0
                    return-object v0
                """
            )
            fingerprint.method.mapReturnedObjects(ARCHIVED_REPLIES_INTERFACE, "patch_addArchivedReplies")
        }

        // endregion
    }
}
