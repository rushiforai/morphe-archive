package slick.android

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val OBJ = "(Ljava/lang/Object;)Ljava/lang/Object;"
private const val RESULT = "move-result-object v0"

// Slack renamed the public payload field and removed the four-argument factory in 26.12.30.
private val persistedModels =
    bytecodePatch {
        dependsOn(modMenu)
        execute {
            val type = "Lslack/model/PersistedModelObj;"
            val payload =
                classDefBy(type).fields.single {
                    it.name in setOf("obj", "modelObj") && it.type == "Ljava/lang/Object;" && it.accessFlags and 1 != 0
                }
            method("Lslick/android/Host;", "persisted").run {
                removeInstructions(0, code.size)
                addInstructions(
                    0,
                    """
                    if-eqz p0, :empty
                    check-cast p0, $type
                    iget-object p0, p0, $type->${payload.name}:Ljava/lang/Object;
                    :empty
                    return-object p0
                """,
                )
            }
        }
    }

internal val archiveHooks =
    bytecodePatch {
        dependsOn(persistedModels)
        execute {
            val handler = mutableClassDefBy("Lslack/services/messages/eventhandlers/MessageEventHandler;")
            val transactions = mutableListOf<Pair<String, String>>()
            classDefForEach { c ->
                for (m in c.methods) {
                    if (m.name != "invoke" && !m.name.startsWith("invoke\$")) continue
                    if (m.parameterTypes != listOf("Ljava/lang/Object;")) continue
                    val instructions = m.implementation?.instructions ?: continue
                    if (instructions.any { it.opcode == Opcode.CHECK_CAST && it.cast == "Lslack/persistence/messages/MessageHistoryChunk;" }) {
                        transactions += c.type to m.name
                    }
                }
            }
            val (owner, transaction) = transactions.single()
            method(owner, transaction).run {
                val (i, read) =
                    indexed {
                        it.opcode == Opcode.IGET_OBJECT &&
                            it.field?.definingClass == "Lslack/persistence/messages/MessageHistoryChunk;" &&
                            it.field?.name == "messages"
                    }.one()

                // The transaction loop is shared across builds, but R8 assigns different registers.
                val casts = code.subList(i - 18, i).filter { it.opcode == Opcode.CHECK_CAST }

                fun castRegister(type: String) = casts.single { it.cast == type }.reg
                val fetcher = castRegister("Lslack/lists/fetching/Fetcher;")
                val trace = castRegister("Lslack/telemetry/tracing/TraceContext;")
                val chunk = castRegister("Lslack/persistence/messages/MessageHistoryChunk;")
                check((code[i - 10].ref as? MethodReference)?.name == "getThreadTs")
                check(code[i - 9].opcode == Opcode.MOVE_RESULT_OBJECT)
                val thread = code[i - 9].reg
                // The messages read overwrites its destination. Borrow it to pass high trace registers.
                val scratch = read.reg
                check((read as TwoRegisterInstruction).registerB == chunk)
                check(scratch !in listOf(fetcher, chunk, thread))
                val args = "v$fetcher, v$chunk, v$thread, v$scratch"
                addInstructions(
                    i,
                    "move-object/from16 v$scratch, v$trace\n" +
                        "invoke-static {$args}, Lslick/android/Archive;->history(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)V",
                )
            }
            for ((name, type, callback) in listOf(
                Triple("onNewMessage", "Lslack/model/Message;", "newMessage"),
                Triple("updateMessage", "Lslack/corelib/rtm/msevents/MessageChangedEvent;", "changed"),
                Triple("removeMessage", "Lslack/corelib/rtm/msevents/MessageDeletedEvent;", "deleted"),
            )) {
                handler.methods.single { it.name == name }.run {
                    val i = code.indexOfFirst { it.opcode == Opcode.CHECK_CAST && it.cast == type }
                    check(i >= 0)
                    addInstructions(i + 1, call("v${code[i].reg}", "Archive;->$callback(Ljava/lang/Object;)V"))
                    addInstructions(0, call("p0", "Archive;->begin(Ljava/lang/Object;)V"))
                }
            }
        }
    }

val customFont =
    slackPatch("Custom font", "Use Lexend or your own TTF/OTF.", "font") {
        execute {
            val compat = "Landroidx/core/content/res/ResourcesCompat;"
            method("Landroidx/compose/ui/text/font/FontFamilyResolverImpl;", "resolve") {
                it.parameterTypes == listOf("Landroidx/compose/ui/text/font/TypefaceRequest;")
            }.run {
                check(registers == 6)
                intercept(
                    "invoke-static {p1}, Lslick/android/Fonts;->compose$OBJ\n$RESULT",
                    "check-cast v0, Landroidx/compose/ui/text/font/TypefaceResult;\nreturn-object v0",
                )
            }
            method(compat, "getFont") { it.parameterTypes == listOf("I", "Landroid/content/Context;") }.run {
                check(registers == 9)
                intercept(
                    "invoke-static/range {p0 .. p1}, Lslick/android/Fonts;->resource(ILandroid/content/Context;)Landroid/graphics/Typeface;\n$RESULT",
                    "return-object v0",
                )
            }
            method(compat, "loadFont").run {
                val callback = parameterTypes.getOrNull(4)?.toString()
                check(
                    parameterTypes.take(4) ==
                        listOf(
                            "Landroid/content/Context;",
                            "I",
                            "Landroid/util/TypedValue;",
                            "I",
                        ) &&
                        parameterTypes.drop(5) == listOf("Z", "Z") &&
                        callback?.startsWith("L") == true && returnType == "Landroid/graphics/Typeface;",
                ) { "Unexpected font loader signature: $parameterTypes -> $returnType" }
                check(
                    classDefBy(callback!!).methods.any {
                        it.name == "onFontRetrieved" && it.parameterTypes == listOf("Landroid/graphics/Typeface;") && it.returnType == "V"
                    },
                ) { "Font callback contract changed: $callback" }
                check(registers == 19) { "Font loader register layout changed: $registers" }
                intercept(
                    "invoke-static/range {p0 .. p6}, Lslick/android/Fonts;->load(Landroid/content/Context;ILandroid/util/TypedValue;ILjava/lang/Object;ZZ)Landroid/graphics/Typeface;\n$RESULT",
                    "return-object v0",
                )
            }
        }
    }

val appearance =
    slackPatch("Appearance", "AMOLED theme, black sheets and workspace title.", "amoled", "workspace_title") {
        execute {
            method("Lslack/theming/darkmode/DarkModeHelperImpl;", "isTrueDarkMode") { it.parameterTypes.isEmpty() }.run {
                check(registers > 1)
                intercept("invoke-static {}, Lslick/android/Features;->amoled()Z\nmove-result v0", "return v0")
            }

            method("Lslack/theming/ThemeOverlays;", "<init>").run {
                check(parameterTypes == List(10) { "Ljava/lang/Integer;" } + "I")
                addInstructions(0, wrap("p9", "Appearance;->overlay(Ljava/lang/Integer;)Ljava/lang/Integer;"))
            }
            method("Lcom/google/android/material/bottomsheet/BottomSheetDialog;", "<init>").run {
                check(parameterTypes == listOf("Landroid/content/Context;", "I"))
                addInstructions(
                    code.indexOfLast { it.opcode == Opcode.RETURN_VOID },
                    call("p0", "Appearance;->sheet(Landroid/app/Dialog;)V"),
                )
            }

            method("Lslack/uikit/components/bottomsheet/compose/SKBottomSheetKt;", "getSKBottomSheetDefaultContainerColor").run {
                check(registers == 3)
                intercept(
                    """
                invoke-static {p0}, Lslack/kit/usertheme/SlackTheme;->isDarkTheme(Landroidx/compose/runtime/Composer;)Z
                move-result v0
                invoke-static {v0}, Lslick/android/Appearance;->blackSheet(Z)Z
                move-result v0
            """,
                    "const-wide/high16 v0, -0x100000000000000L\nreturn-wide v0",
                )
            }

            method("Lslack/home/header/components/WorkspaceItemKt;", "WorkspaceItem").run {
                val (i, x) =
                    indexed { x ->
                        val f = x.field
                        x.opcode == Opcode.IGET_OBJECT &&
                            f?.definingClass == "Lslack/home/header/components/WorkspaceItemState\$WorkspaceData;" && f.name == "title"
                    }.one()
                addInstructions(i + 1, wrap("v${x.reg}", "Appearance;->headerTitle(Ljava/lang/String;)Ljava/lang/String;"))
            }
            val palettes = setOf("SKColorSetDark", "SKColorSetTrueDark", "SKColorSetHighContrastDark")

            fun isPalette(x: Instruction): Boolean {
                val f = x.field
                return x.opcode == Opcode.SGET_OBJECT && f?.definingClass == "Lslack/kit/usertheme/SKColorSetKt;" && f.name in palettes
            }
            findMethod("invoke") { m ->
                m.implementation
                    ?.instructions
                    ?.filter(::isPalette)
                    ?.map { it.field!!.name }
                    ?.toSet() == palettes
            }.run {
                indexed(::isPalette).also { check(it.size == 3) }.reversed().forEach { (i, x) ->
                    addInstructions(i + 1, wrap("v${x.reg}", "Appearance;->core$OBJ", "Lslack/kit/usertheme/SKColorSet;"))
                }
            }
            method("Lslack/theming/ThemeValuesColorSetsKt;", "colorSetForDark").run {
                // Keep branch targets on the hook, including Slack's shared return label.
                indexed(Opcode.RETURN_OBJECT).reversed().forEach { (i, x) ->
                    wrapReturn(i, x.reg, "Appearance;->compose", "Lslack/kit/usertheme/SKThemeColorSet;")
                }
            }
        }
    }

private val messageHeader =
    bytecodePatch {
        dependsOn(modMenu)
        execute {
            for ((type, fields) in mapOf(
                "Lslack/model/User;" to setOf("tz", "id", "isBotOrSlackBot"),
                "Lslack/model/account/Team;" to setOf("id"),
                "Lslack/messagerendering/model/MessageMetadata;" to setOf("channelId", "userId", "messageText", "threadTs", "ts"),
                "Lslack/messagerendering/impl/binders/HeaderBindingMetadata;" to setOf("loggedInTeam", "user"),
            )) {
                val exposed = classDefBy(type).fields.filter { it.accessFlags and 1 != 0 }.map { it.name }
                check(exposed.containsAll(fields)) { "Missing message header fields on $type: ${fields - exposed.toSet()}" }
            }

            // R8 merged the user-header renderer into this coroutine. Hook only its header branch.
            fun isBadge(x: Instruction) =
                x.opcode == Opcode.IGET_OBJECT &&
                    x.field?.definingClass == "Lslack/messagerendering/impl/binders/HeaderBindingMetadata;" &&
                    x.field?.name == "guestBadgeVerified"
            findMethod("invokeSuspend") { m ->
                m.implementation?.instructions?.any(::isBadge) == true
            }.run {
                check(parameterTypes == listOf("Ljava/lang/Object;") && returnType == "Ljava/lang/Object;")
                val (end, badge) = indexed(::isBadge).one()
                val start = code.take(end).indexOfLast { it.opcode == Opcode.CHECK_CAST && it.cast == "Lslack/messagerendering/impl/binders/HeaderBindingMetadata;" }
                check(start >= 0)
                val binding = code[start].reg
                check((badge as TwoRegisterInstruction).registerB == binding)
                val views =
                    (start until end)
                        .map { code[it] }
                        .single {
                            it.opcode == Opcode.CHECK_CAST && it.cast == "Lslack/messagerendering/api/binders/MessageHeaderBinder\$HeaderViews;"
                        }.reg
                val metadata =
                    (start until end).single {
                        code[it].opcode == Opcode.CHECK_CAST && code[it].cast == "Lslack/messagerendering/model/MessageMetadata;"
                    }
                addInstructions(
                    metadata + 1,
                    "invoke-static {v$views, v${code[metadata].reg}, v$binding}, Lslick/android/Features;->header(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
                )
            }
        }
    }

val pronouns = slackPatch("Show pronouns", "Show pronouns beside message timestamps.", "pronouns") { dependsOn(messageHeader) }
val localTime = slackPatch("Local time", "Show the sender's local time beside timestamps.", "local_time") { dependsOn(messageHeader) }
val nicknames =
    slackPatch("Nicknames", "Set private workspace nicknames from profile menus.", "nicknames") {
        dependsOn(messageHeader)
        execute {
            method("Lslack/features/userprofile/ui/UserProfileFragment;", "initializeToolbar").run {
                val (inflate, call) = indexed { (it.ref as? MethodReference)?.name == "inflateMenu" }.one()
                val toolbar = (call as FiveRegisterInstruction).registerC
                val (index, account) = indexed { it.opcode == Opcode.IGET_OBJECT && it.field?.name == "loggedInUser" }.one()
                val user = code.subList(inflate, index).single { it.opcode == Opcode.IGET_OBJECT && it.field?.name == "userId" }
                check(indexed { (it.ref as? MethodReference)?.name == "setNavigationOnClickListener" }.any { (i, x) -> i > index && (x as FiveRegisterInstruction).registerC == toolbar })
                addInstructions(index + 1, "invoke-static {v$toolbar, v${user.reg}, v${account.reg}}, Lslick/android/MessageActions;->profile(Landroid/view/View;Ljava/lang/String;Ljava/lang/Object;)V")
            }
        }
    }
val copyMessage = slackPatch("Copy message details", "Copy raw text and Slack IDs from timestamps.", "copy_message") { dependsOn(messageHeader) }

private val composer =
    bytecodePatch {
        dependsOn(modMenu)
        execute {
            val bar = "Lslack/services/composer/messagesendbar/widget/MessageSendBarLegacy;"
            val input = "Lslack/services/slacktextview/SlackTextView;"
            val hook = "Composer;->install(Landroid/widget/EditText;)V"
            method(bar, "<init>").run {
                val (i, field) =
                    indexed {
                        it.opcode == Opcode.IPUT_OBJECT && it.field?.definingClass == bar && it.field?.name == "inputField" && it.field?.type == input
                    }.one()
                addInstructions(i + 1, call("v${field.reg}", hook))
            }
            method("Lslack/services/composer/widgets/v2/ComposerUiKt;", "applyStyle") {
                it.accessFlags and 8 != 0 && it.parameterTypes.firstOrNull() == input
            }.addInstructions(0, call("p0", hook))
        }
    }

val characterCounter = slackPatch("Character counter", "Show the character count in the composer.", "counter") { dependsOn(composer) }
val clearUrls =
    slackPatch("Clear URLs", "Strip tracking parameters from pasted links.", "clear_urls") {
        dependsOn(composer)
        execute {
            method("Lslack/services/slacktextview/SlackTextView;", "onTextContextMenuItem").run {
                check(registers > 2 && parameterTypes == listOf("I") && returnType == "Z")
                intercept("invoke-static/range {p0 .. p1}, Lslick/android/Composer;->paste(Ljava/lang/Object;I)Z\nmove-result v0", "return v0")
            }
        }
    }

val messageLogger =
    slackPatch("Message logger", "Keep deleted messages and edit history visible.", "message_logger", "log") {
        dependsOn(archiveHooks)
        execute {
            // InlineHistory calls these optimized Kotlin helpers reflectively.
            fun copyParameters(type: String) =
                classDefBy(type)
                    .methods
                    .single {
                        it.name == "copy\$default" && it.returnType == type && it.accessFlags and 0x9 == 0x9
                    }.parameterTypes
                    .map { it.toString() }

            val base = "Lslack/model/PersistedModelObj;"
            val persisted = "Lslack/model/PersistedMessageObj;"
            val args = listOf("Lslack/model/Message;", "Ljava/lang/String;", "Lslack/model/MessageState;", "Ljava/lang/String;")
            check(
                classDefBy(base).methods.any { it.name == "from" && it.parameterTypes == args && it.returnType == persisted } ||
                    classDefBy(persisted).methods.any { it.name == "<init>" && it.parameterTypes == args + listOf("Z", "Ljava/lang/Long;", "Ljava/lang/String;") },
            ) {
                "Deleted message construction changed"
            }
            val message = copyParameters("Lslack/model/Message;")
            check(
                message[1] == "Ljava/lang/String;" &&
                    message.indexOfLast { it != "I" } in listOf(26, 29) &&
                    message.takeLastWhile { it == "I" }.size in 3..4,
            ) { "Message timestamp copy layout changed" }
            val row = copyParameters("Lslack/messagerendering/model/MessageViewModel;")
            check(row.size == 12 && row[5] == "Z" && row.takeLast(3) == listOf("Z", "Z", "I")) {
                "Message grouping copy layout changed"
            }
            check(classDefBy("Lkotlin/Lazy;").methods.any { it.name == "getValue" && it.parameterTypes.isEmpty() }) {
                "History lazy accessor changed"
            }

            val stateMethod =
                findMethod("stateFromTs") {
                    it.parameterTypes == listOf("Lslack/model/Message;") &&
                        it.returnType == "Lslack/model/MessageState;" && it.accessFlags and 0x8 != 0
                }
            method("Lslick/android/Host;", "messageState").run {
                removeInstructions(0, code.size)
                addInstructions(
                    0,
                    """
                    check-cast p0, Lslack/model/Message;
                    invoke-static {p0}, $stateMethod
                    move-result-object p0
                    return-object p0
                    """,
                )
            }
            val messages = "Lslack/services/messages/delegate/MessagesDelegateImpl;"
            method(messages, "updateChannel").run {
                check(parameterTypes.first() == "Lslack/messagerendering/model/ChannelMetadata;")
                addInstructions(
                    0,
                    "invoke-static/range {p0 .. p1}, Lslick/android/InlineHistory;->channel(Ljava/lang/Object;Ljava/lang/Object;)V",
                )
            }
            method(messages, "updateData").run {
                check(parameterTypes == listOf("Ljava/lang/String;", "Ljava/util/List;"))
                addInstructions(
                    0,
                    "invoke-static/range {p0 .. p2}, Lslick/android/InlineHistory;->messages(Ljava/lang/Object;Ljava/lang/String;Ljava/util/List;)Ljava/util/List;\nmove-result-object p2",
                )
            }
            method("Lslack/services/messages/delegate/adapters/BaseMessagesAdapter;", "setMessages").run {
                check(parameterTypes == listOf("Ljava/util/List;", "Z"))
                addInstructions(
                    0,
                    "invoke-static/range {p0 .. p2}, Lslick/android/InlineHistory;->thread(Ljava/lang/Object;Ljava/util/List;Z)Ljava/util/List;\nmove-result-object p1",
                )
            }

            for ((name, count, hook) in listOf(
                Triple(
                    "loadedMessageRows",
                    13,
                    "invoke-static/range {p0 .. p5}, Lslick/android/InlineHistory;->threadLoaded(Ljava/lang/Object;IIILjava/util/List;Z)Z",
                ),
                Triple(
                    "removeMessageRows",
                    8,
                    "invoke-static {p0, p1}, Lslick/android/InlineHistory;->threadUpdate(Ljava/lang/Object;Ljava/util/List;)Z",
                ),
            )) {
                method("Lslack/features/messagepane/MessagesFragment\$onResume\$3;", name).run {
                    check(registers == count)
                    check(
                        parameterTypes ==
                            if (count == 13) listOf("I", "I", "I", "Ljava/util/List;", "Z") else listOf("Ljava/util/List;", "I", "I"),
                    )
                    intercept("$hook\nmove-result v0", "return-void")
                }
            }

            for ((type, holder) in listOf(
                "Lslack/messagerendering/impl/viewbinders/MessageViewBinderImpl;" to
                    "Lslack/messagerendering/api/viewholders/BaseViewHolder;",
                "Lslack/features/messagedetails/messages/viewbinders/MessageDetailsViewBinder;" to
                    "Lslack/features/messagedetails/messages/viewholders/MessageDetailsViewHolder;",
            )) {
                for (name in listOf("bind", "bindSplit")) {
                    method(type, name) { it.parameterTypes.first() == holder }
                        .addInstructions(
                            0,
                            "invoke-static/range {p0 .. p2}, Lslick/android/InlineEdits;->bind(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
                        )
                }
            }
        }
    }

private val reactionBinding =
    bytecodePatch {
        dependsOn(modMenu)
        execute {
            val reactionView = "Lslack/widgets/messages/reactions/ReactionView;"
            method(reactionView, "updateReaction").run {
                val (i) =
                    indexed { x ->
                        val f = x.field
                        x.opcode == Opcode.IPUT_OBJECT && f?.definingClass == reactionView && f.name == "viewModel"
                    }.one()
                check(code[i + 1].opcode == Opcode.RETURN_VOID)
                addInstructions(i + 1, call("p0", "Reactors;->bind(Ljava/lang/Object;)V"))
            }
        }
    }

val copyReacted = slackPatch("Copy reacted", "Long-press a reaction count to copy user IDs.", "copy_reacted") { dependsOn(reactionBinding) }

val whoReacted =
    slackPatch("Who reacted", "Show reaction participants beside reaction counts.", "who_reacted") {
        dependsOn(reactionBinding, persistedModels)
        execute {
            val dao = "Lslack/persistence/users/UserDao;"
            check(
                classDefBy(dao).methods.any {
                    it.name == "blockingGetUser\$default" &&
                        it.parameterTypes == listOf(dao, "Ljava/lang/String;", "Ljava/lang/String;") &&
                        it.returnType == "Lslack/model/PersistedUserObj;"
                },
            ) { "Local reaction user lookup changed" }
            method("Lslack/persistence/users/UserDaoImpl;", "<init>").run {
                addInstructions(code.indexOfLast { it.opcode == Opcode.RETURN_VOID }, call("p0", "Reactors;->store(Ljava/lang/Object;)V"))
            }
        }
    }

val anonymousUploads =
    slackPatch("Anonymize file names", "Randomize file names in upload metadata.", "anonymous_uploads") {
        execute {
            // Rewrite upload metadata, never the local path or bytes read from it.
            val anonymous = { p: String -> wrap(p, "Features;->anonymousName(Ljava/lang/String;)Ljava/lang/String;") }
            for ((type, parameters) in listOf(
                "Lslack/services/fileupload/commons/model/FileMeta;" to listOf(1),
                "Lslack/api/files/request/PartialFileUpload;" to listOf(5),
                "Lslack/http/api/request/FileUpload;" to listOf(5),
                "Lslack/api/methods/files/CompleteUploadRequest\$Files;" to listOf(2),
                "Lslack/api/methods/files/GetUploadURLForFileStoreRequest\$Files;" to listOf(1),
                "Lslack/api/methods/files/CompleteUploadForFileStoreRequest\$Files;" to listOf(2, 3),
            )) {
                method(type, "<init>").let { m -> parameters.forEach { m.addInstructions(0, anonymous("p$it")) } }
            }
            method("Lslack/fileupload/uploader/ConsolidatedFilesApiImpl;", "getUploadURL").run {
                check(parameterTypes.take(2) == listOf("J", "Ljava/lang/String;"))
                addInstructions(0, anonymous("p3"))
            }
        }
    }

val lastSeen =
    slackPatch("Last seen", "Track the latest message activity observed for each person.", "last_seen", "activity") {
        dependsOn(archiveHooks)
    }
