package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Element

// Schedule messages (issue 117). Text and files: an item in the composer's more menu opens the extension's own
// page. Photos and videos: a long press on Zalo's Send buttons chooses a time, then the normal send runs up to
// nr4.u, which the extension takes over. Sending is done by the extension without any chat screen, from a foreground
// service that an alarm starts, so it works with the app closed.
private const val MEDIA_PICKER = "Lcom/zing/zalo/ui/picker/mediapicker/MediaPickerView;"
private const val LANDING_PAGE = "Lcom/zing/zalo/ui/picker/landingpage/LandingPageView;"
private const val INPUT_BAR = "Lcom/zing/zalo/ui/chat/widget/inputbar/ChatInputBar;"
private const val MEDIA_ITEM = "Lcom/zing/zalo/data/mediapicker/model/MediaItem;"
private const val VIDEO_ITEM = "Lcom/zing/zalo/data/mediapicker/model/VideoItem;"
private const val BLENDING = "Lcom/zing/zalo/media/pojo/VideoBlendingParam;"
private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"
private const val JSON = "Lorg/json/JSONObject;"
private const val SCHEDULE_PACKAGE = "app.template.extension.zalo.schedule"

/** The sending service, the receiver that sets the alarm again, and the permissions for both. */
private val scheduleManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val declared = document.getElementsByTagName("uses-permission").let { list ->
                (0 until list.length).map { (list.item(it) as Element).getAttribute("android:name") }
            }
            // USE_EXACT_ALARM is granted at install, so Android 14 does not ask for exact alarms.
            listOf("USE_EXACT_ALARM", "REQUEST_IGNORE_BATTERY_OPTIMIZATIONS", "RECEIVE_BOOT_COMPLETED", "WAKE_LOCK",
                "FOREGROUND_SERVICE", "FOREGROUND_SERVICE_DATA_SYNC").map { "android.permission.$it" }
                .filter { it !in declared }.forEach { name ->
                    manifest.appendChild(document.createElement("uses-permission").apply { setAttribute("android:name", name) })
                }
            val application = document.getElementsByTagName("application").item(0)
            application.appendChild(document.createElement("service").apply {
                setAttribute("android:name", "$SCHEDULE_PACKAGE.ScheduleService")
                setAttribute("android:exported", "false")
                setAttribute("android:foregroundServiceType", "dataSync")
            })
            application.appendChild(document.createElement("receiver").apply {
                setAttribute("android:name", "$SCHEDULE_PACKAGE.ScheduleReceiver")
                setAttribute("android:exported", "false")
                appendChild(document.createElement("intent-filter").apply {
                    listOf("BOOT_COMPLETED", "MY_PACKAGE_REPLACED", "TIME_SET", "TIMEZONE_CHANGED").forEach { action ->
                        appendChild(document.createElement("action").apply {
                            setAttribute("android:name", "android.intent.action.$action")
                        })
                    }
                })
            })
        }
    }
}

private fun scheduleMethod(type: String, name: String, vararg parameters: String): MutableMethod =
    mutableClassDefBy(type).methods.single { it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters.toList() }

private fun checkMember(present: Boolean, what: String) = check(present) { "Schedule messages: $what not found" }

private fun requireMethod(type: String, name: String, parameters: List<String>, returns: String, static: Boolean = false) =
    checkMember(mutableClassDefBy(type).methods.any { method ->
        method.name == name && method.returnType == returns && AccessFlags.PUBLIC.isSet(method.accessFlags) &&
            AccessFlags.STATIC.isSet(method.accessFlags) == static &&
            method.parameterTypes.map(CharSequence::toString) == parameters
    }, "$type->$name")

private fun requireInit(type: String, vararg parameters: String) =
    requireMethod(type, "<init>", parameters.toList(), "V")

private fun requireFields(type: String, vararg fields: Pair<String, String>) = fields.forEach { (name, fieldType) ->
    checkMember(mutableClassDefBy(type).fields.any { it.name == name && it.type == fieldType }, "$type->$name")
}

/** Every Zalo member ScheduleSender and ScheduleHooks reach by reflection. */
private fun checkScheduleReflection() {
    // Text, photo and video messages.
    requireMethod("Lh8o;", "O", listOf(STRING, STRING, "Lrf4;", "Lp7o;", STRING, "Z"), "Lh04;", static = true)
    requireMethod("Lh8o;", "T", listOf("Llmn;", STRING, "Lppo;", "I"), "Lh04;", static = true)
    requireInit("Llmn;", STRING, STRING, "I", "Lrf4;", "Lp7o;")
    requireInit("Lp7o;")
    requireInit("Lzg4;", JSON)
    requireInit("Llng;")
    requireFields("Lppo;", "UNDEFINE" to "Lppo;")
    requireFields("Lp7o;", "a" to "Llng;")
    requireFields("Llng;", "c" to "I")
    requireInit("Ljbc;", "J", "I", "I")
    // Photo.
    requireMethod("Lpaj;", "a", listOf(STRING, "Z"), "Lnaj;", static = true)
    requireFields("Lnaj;", "a" to "I", "b" to "I")
    requireInit("Lqg4;", "I", "I", STRING, STRING, STRING, STRING)
    requireFields("Lqg4;", "Q" to "Z", "n" to STRING)
    requireMethod("Lqg4;", "i", listOf("Ljbc;"), "V")
    requireMethod("Lqg4;", "o", emptyList(), "V")
    // Video.
    requireMethod("Lee3;", "a", listOf("J"), STRING, static = true)
    requireInit("Lhrs;")
    requireFields("Lhrs;", "a" to STRING, "c" to STRING, "g" to "J", "F" to BLENDING, "G" to "I", "H" to "Z")
    requireFields(BLENDING, "b" to STRING, "d" to STRING)
    requireMethod("Lhrs;", "d", emptyList(), "J")
    requireMethod("Lu330;", "i", listOf("Lhrs;"), "V", static = true)
    requireMethod("Lu330;", "f", listOf("Lhrs;"), "V", static = true)
    requireMethod("Le430;", "i", listOf(STRING), "J", static = true)
    requireMethod("Loh4;", "a", listOf("Lhrs;", "Ljbc;"), STRING, static = true)
    requireInit("Lph4;", STRING, STRING, STRING, STRING, STRING, "Lhrs;")
    requireMethod("Lph4;", "i", listOf("Ljbc;"), "V")
    requireMethod("Lph4;", "q", listOf("Z"), "V")
    // File.
    requireMethod("Lugl;", "a", listOf("Ljava/lang/Class;"), "Lkz4;", static = true)
    requireMethod("Lcom/zing/zalo/MainApplication;", "a", listOf("Lkz4;"), OBJECT)
    requireFields("Lmkn;", "s" to "Lcm6;", "t" to "Lwln;")
    requireMethod("Lcm6;", "C", listOf(OBJECT, "Lkotlin/coroutines/Continuation;"), OBJECT)
    requireInit("Ljca;", STRING, STRING, STRING, "J", "J", "J", STRING)
    requireInit("Lbm6;", STRING, "Ljca;", "I")
    requireInit("Luln;", "Lh04;", STRING)
    requireFields("Lh04;", "b" to "Lcom/zing/zalo/data/entity/chat/message/MessageId;")
    // Chosen items.
    requireFields(MEDIA_ITEM, "l" to STRING, "m" to STRING, "n" to STRING, "p" to "Z", "q" to "Z")
    requireMethod(MEDIA_ITEM, "e0", emptyList(), STRING)
    requireMethod(MEDIA_ITEM, "C1", emptyList(), "Z")
    requireFields(VIDEO_ITEM, "q1" to "Ljava/io/Serializable;")
    requireInit("Ln34;", "I", "I", STRING, STRING)
    requireMethod("Lnr4;", "h", emptyList(), "Ln84;")
    requireMethod(MEDIA_PICKER, "i7", emptyList(), "Lv0g;")
    requireMethod("Lv0g;", "t", emptyList(), "Lwzf;")
    requireFields(LANDING_PAGE, "z2" to "Lwzf;")
    checkMember(mutableClassDefBy("Lwzf;").fields.any { it.name == "CHAT" }, "wzf.CHAT")
}

private val Instruction.field get() = (this as? ReferenceInstruction)?.reference as? FieldReference

/** Runs [before] and [hook] (with the returned object's register) at the only return of the method. */
private fun MutableMethod.hookReturnedObject(before: String?, hook: (Int) -> String) {
    val code = implementation!!.instructions.toList()
    val index = code.indices.single { code[it].opcode == Opcode.RETURN_OBJECT }
    val register = getInstruction<OneRegisterInstruction>(index).registerA
    check(register < 16)
    val lines = listOfNotNull(before, hook(register), "return-object v$register")
    // Replacing the return keeps the jumps to it on the first added instruction.
    replaceInstruction(index, lines.first())
    lines.drop(1).forEachIndexed { offset, line -> addInstruction(index + 1 + offset, line) }
}

@Suppress("unused")
val scheduleMessagesPatch = patch(
    name = "Schedule messages",
    description = "Sends text, files, photos and videos at a chosen time, once or repeating, also with Zalo closed. Text and " +
        "files are in the composer's more menu; for photos and videos, hold the Send button. The phone must be on and online.",
    default = true,
) {
    category("Chat")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch, scheduleManifestPatch, chatInfoRowsPatch, richTextFormattingPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.SCHEDULE_MESSAGES)
        checkScheduleReflection()

        // ---------- composer's more menu ----------
        val items = scheduleMethod("Lm64;", "e", "Li64;", "Z", "Z", "Z", "I", "Lgb4;", "Z")
        items.hookReturnedObject("move-object/from16 v0, p1") {
            check(it != 0) { "m64.e returns v0" }
            "invoke-static {v$it, v0}, $SCHEDULE_HOOKS->addItem(Ljava/util/ArrayList;Ljava/lang/Object;)V"
        }
        val click = scheduleMethod("Lg82;", "k", "I", "Ln34;")
        check(click.implementation!!.registerCount >= 5)
        click.addInstructionsWithLabels(0, """
            move-object/from16 v0, p0
            move/from16 v1, p1
            invoke-static {v0, v1}, $SCHEDULE_HOOKS->onItem(Ljava/lang/Object;I)Z
            move-result v0
            if-eqz v0, :nezumi_original
            return-void
        """.trimIndent(), ExternalLabel("nezumi_original", click.getInstruction(0)))

        // ---------- long press on the photo and video Send buttons ----------
        // The chat's own bar, with the inline gallery open.
        val barButton = scheduleMethod(INPUT_BAR, "e", "I")
        barButton.hookReturnedObject(null) { "invoke-static {v$it}, $SCHEDULE_HOOKS->onBarButton(Landroid/view/View;)V" }

        // The full-screen preview: `this.r2 = (RecyclingImageView) findViewById(landing_page_btn_send)`.
        val landing = mutableClassDefBy(LANDING_PAGE).methods.mapNotNull { method ->
            val code = method.implementation?.instructions?.toList() ?: return@mapNotNull null
            val id = code.indexOfFirst { it.field?.name == "landing_page_btn_send" }
            if (id < 0 || code[id + 3].opcode != Opcode.CHECK_CAST || code[id + 4].opcode != Opcode.IPUT_OBJECT) null
            else method to id + 4
        }.single()
        val landingStore = landing.first.getInstruction<TwoRegisterInstruction>(landing.second)
        landing.first.addInstructions(landing.second + 1, "invoke-static {v${landingStore.registerB}, v${landingStore.registerA}}, " +
            "$SCHEDULE_HOOKS->onSendButton(Ljava/lang/Object;Landroid/view/View;)V")

        // The full-screen grid: `this.W1.s.setImageDrawable(fab_sendphoto_disable)` while the view is made.
        val grid = mutableClassDefBy(MEDIA_PICKER).methods.mapNotNull { method ->
            val code = method.implementation?.instructions?.toList() ?: return@mapNotNull null
            val button = code.indices.singleOrNull { index ->
                code[index].opcode == Opcode.IGET_OBJECT && code[index].field?.let { it.definingClass == "Lm0g;" && it.name == "s" } == true &&
                    code.subList(index, minOf(index + 8, code.size)).any { it.field?.name == "fab_sendphoto_disable" }
            } ?: return@mapNotNull null
            method to button
        }.single()
        val gridCode = grid.first.implementation!!.instructions.toList()
        val gridButton = (gridCode[grid.second] as TwoRegisterInstruction).registerA
        val gridScreen = (gridCode.subList(0, grid.second).last {
            it.opcode == Opcode.IGET_OBJECT && it.field?.let { field -> field.definingClass == MEDIA_PICKER && field.name == "W1" } == true
        } as TwoRegisterInstruction).registerB
        val gridCall = gridCode.withIndex().first { (index, it) ->
            index > grid.second && it.opcode == Opcode.INVOKE_VIRTUAL && it is FiveRegisterInstruction && it.registerC == gridButton
        }.index
        grid.first.addInstructions(gridCall + 1,
            "invoke-static {v$gridScreen, v$gridButton}, $SCHEDULE_HOOKS->onSendButton(Ljava/lang/Object;Landroid/view/View;)V")

        // ---------- every in-chat photo and video send ----------
        val send = scheduleMethod("Lnr4;", "u", "Ljava/util/List;", "I", "I")
        check(send.implementation!!.registerCount in 5..16)
        send.addInstructionsWithLabels(0, """
            invoke-static {p0, p1}, $SCHEDULE_HOOKS->captureMedia(Ljava/lang/Object;Ljava/util/List;)Z
            move-result v0
            if-eqz v0, :nezumi_original
            return-void
        """.trimIndent(), ExternalLabel("nezumi_original", send.getInstruction(0)))

        // ---------- send state of every message ----------
        val state = MessageSendStateFingerprint.method
        state.addInstructions(0, "invoke-static {p0, p1}, $SCHEDULE_SENDER->onMessageState(Ljava/lang/Object;I)V")

        // ---------- Zalo's clean-up of notification channels ----------
        val deleteChannel = scheduleMethod("Lxyu;", "g", "Landroid/app/NotificationManager;", STRING)
        val deleteCall = deleteChannel.implementation!!.instructions.toList().indices.single {
            (deleteChannel.getInstruction(it) as? ReferenceInstruction)?.reference.toString()
                .endsWith("->deleteNotificationChannel(Ljava/lang/String;)V")
        }
        deleteChannel.replaceInstruction(deleteCall,
            "invoke-static {p0, p1}, $SCHEDULE_NOTIFIER->deleteChannel(Landroid/app/NotificationManager;Ljava/lang/String;)V")

        // ---------- app start: overdue messages and the next alarm ----------
        val attach = mainApplicationAttachBaseContext()
        val attachReturn = attach.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        check(attachReturn > attachBaseContextSuperIndex(attach))
        attach.addInstructions(attachReturn, "invoke-static {p0}, $SCHEDULE_MESSAGES->install(Landroid/content/Context;)V")

        registerHooks(PatchId.SCHEDULE_MESSAGES, click)
        listOf(items, barButton, landing.first, grid.first, send, state, deleteChannel, attach).forEach { registerTouched(PatchId.SCHEDULE_MESSAGES, it) }
        registerChatInfoRowFeature(PatchId.SCHEDULE_MESSAGES, SCHEDULE_CHAT_ROW)
        attachNezumiSettings("attachScheduleMessages")
    }
}
