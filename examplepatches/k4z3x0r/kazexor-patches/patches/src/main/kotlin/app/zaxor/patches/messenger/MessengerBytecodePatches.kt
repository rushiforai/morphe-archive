// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.messenger

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val TYPING_WATCHER =
    "Lcom/facebook/messaging/presence/plugins/typingindicator/composertextwatcher/TypingIndicatorComposerTextWatcherImplementation;"
private const val THREAD_KEY = "Lcom/facebook/messaging/model/threadkey/ThreadKey;"
private const val TYPING_STATE =
    "Lcom/facebook/xapp/messaging/modularsync/mutation/threadcontrols/data/TypingIndicatorState;"
private const val SESSION = "Lcom/facebook/auth/usersession/FbUserSession;"
private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"
private const val SELF_PRESENCE_OWNER = "Lcom/facebook/presence/DefaultPresenceManager;"
private const val UPI = "Lcom/facebook/presence/model/upi/"
private const val STATUS_ENUM = "${UPI}PresenceStatus;"
private const val STATUS_REQUEST = "${UPI}PresenceWriteRequest;"
private val STATUS_CTOR_ARGS = listOf(
    "${UPI}AppState;", "${UPI}PresencePollingMode;", STATUS_ENUM,
    "${UPI}PresenceWriteRequestType;", "Ljava/lang/Long;", "Ljava/lang/String;",
)
private const val AUTO_MARK_READ =
    "Lcom/facebook/messaging/msys/thread/componentcreator/threadview/initparams/ThreadViewDisableAutoMarkReadParamsMetadata;"

private fun Instruction.isSetOrientationCall(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE &&
        opcode != Opcode.INVOKE_SUPER && opcode != Opcode.INVOKE_SUPER_RANGE
    ) return false
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.name == "setRequestedOrientation" && ref.returnType == "V" && ref.parameterTypes.map { it.toString() } == listOf("I")
}

/** Smali that rewrites the orientation argument of this call in place: the extension returns UNSPECIFIED while landscape is on. */
private fun Instruction.orientationArgHook(): String {
    val target = "$SETTINGS->orientation(I)I"
    val register = when (this) {
        is FiveRegisterInstruction -> registerD
        is RegisterRangeInstruction -> startRegister + 1
        else -> throw PatchException("Messenger 348119500: unexpected orientation call form")
    }
    return "invoke-static/range {v$register .. v$register}, $target\nmove-result v$register"
}

private fun Instruction.isAutoMarkReadFlagRead(): Boolean {
    if (opcode != Opcode.IGET_BOOLEAN) return false
    val ref = (this as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    return ref.definingClass == AUTO_MARK_READ && ref.type == "Z"
}

private const val EXT_DIR = "Lapp/zaxor/extension/messenger/"
private const val SETTINGS = "${EXT_DIR}MessengerSettings;"
private const val EXTENSION_FILE = "extensions/messenger.mpe"

/** Runs [body] instead of the original method while the extension switch [hook] is on. Needs one free local register. */
private fun MutableMethod.guard(hook: String, body: String) {
    val impl = implementation ?: throw PatchException("Messenger 348119500: $name has no body")
    val params = parameterTypes.size + if (com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    if (impl.registerCount - params < 1) throw PatchException("Messenger 348119500: no free register in $definingClass->$name")
    addInstructionsWithLabels(
        0,
        "invoke-static {}, $SETTINGS->$hook()Z\nmove-result v0\nif-eqz v0, :kzx_continue\n$body",
        ExternalLabel("kzx_continue", instructions.first()),
    )
}

private fun Method.loadedStrings(): Set<String> =
    implementation?.instructions?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }?.toSet()
        ?: emptySet()

private fun Method.parameters() = parameterTypes.map { it.toString() }

private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)

/** Every method that loads all of [anchors] and has this shape. Fails unless there are exactly [expected]. */
private fun findMethods(what: String, expected: Int, anchors: List<String>, shape: (Method) -> Boolean): List<MutableMethod> {
    val hits = mutableListOf<Method>()
    classDefForEach { cls ->
        cls.methods.forEach { if (shape(it) && it.loadedStrings().containsAll(anchors)) hits.add(it) }
    }
    if (hits.size != expected) throw PatchException("Messenger 348119500: expected $expected $what, found ${hits.size}")
    return hits.map { hit ->
        mutableClassDefBy(hit.definingClass).methods.single {
            it.name == hit.name && it.returnType == hit.returnType && it.parameters() == hit.parameters()
        }
    }
}

internal fun findMethod(what: String, vararg anchors: String, shape: (Method) -> Boolean) =
    findMethods(what, 1, anchors.toList(), shape).single()

val messengerSettingsPatch = patch(
    name = "Messenger Settings Screen",
    description = "Adds a second launcher icon, Messenger Patches, with switches for the hide and privacy tweaks so they can be turned on and off without re-patching.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Settings")
    extendWith(EXTENSION_FILE)
    execute {
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as org.w3c.dom.Element
            val ns = "http://schemas.android.com/apk/res/android"
            val activity = doc.createElement("activity")
            activity.setAttributeNS(ns, "android:name", "app.zaxor.extension.messenger.MessengerSettingsActivity")
            activity.setAttributeNS(ns, "android:exported", "true")
            activity.setAttributeNS(ns, "android:label", "Messenger Patches")
            activity.setAttributeNS(ns, "android:theme", "@android:style/Theme.DeviceDefault")
            app.getAttributeNS(ns, "icon").takeIf { it.isNotEmpty() }?.let { activity.setAttributeNS(ns, "android:icon", it) }
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action").also { it.setAttributeNS(ns, "android:name", "android.intent.action.MAIN") }
            val category = doc.createElement("category").also { it.setAttributeNS(ns, "android:name", "android.intent.category.LAUNCHER") }
            filter.appendChild(action); filter.appendChild(category); activity.appendChild(filter)
            app.appendChild(activity)
        }
        val app = mutableClassDefByOrNull("Lcom/facebook/messenger/app/MessengerApplication;")
            ?: throw PatchException("MessengerApplication not found")
        val onCreate = app.methods.singleOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
            ?: throw PatchException("MessengerApplication.onCreate()V not found exactly once")
        onCreate.addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
    }
}

val messengerLandscapePatch = patch(
    name = "Messenger Allow Landscape",
    description = "Remove the portrait lock in the manifest and ignore the app's own orientation requests so screens rotate with the device. Layouts may look stretched, and full-screen video no longer forces landscape.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Display")
    dependsOn(messengerSettingsPatch)
    execute {
        document("AndroidManifest.xml").use { doc -> edit(doc.documentElement) { MessengerManifest.allowLandscape(it) } }
        var removed = 0
        classDefForEach { cls ->
            val hit = cls.methods.any { m ->
                m.name != "setRequestedOrientation" && m.implementation?.instructions?.any { it.isSetOrientationCall() } == true
            }
            if (!hit) return@classDefForEach
            for (method in mutableClassDefBy(cls.type).methods) {
                if (method.name == "setRequestedOrientation") continue
                val body = method.implementation?.instructions?.toList() ?: continue
                // Descending, so inserting before a call does not shift the indices still to visit.
                body.indices.reversed().forEach { index ->
                    val instruction = body[index]
                    if (instruction.isSetOrientationCall()) {
                        method.addInstructions(index, instruction.orientationArgHook())
                        removed++
                    }
                }
            }
        }
        if (removed == 0) throw PatchException("Messenger 348119500: no orientation requests found")
    }
}

val messengerTypingPatch = patch(
    name = "Messenger Disable Typing Indicator",
    description = "Stop sending the typing indicator while you write, in regular and end-to-end encrypted chats.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Privacy")
    dependsOn(messengerSettingsPatch)
    execute {
        val cls = mutableClassDefByOrNull(TYPING_WATCHER)
            ?: throw PatchException("Messenger 348119500: typing watcher class not found")
        val hits = cls.methods.filter {
            it.returnType == "V" && it.implementation != null &&
                it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/CharSequence;", "I", "I", "I")
        }
        if (hits.size != 1) throw PatchException("Messenger 348119500: expected one text-changed handler, found ${hits.size}")
        hits[0].guard("blockTyping", "return-void")

        // Mailbox call: send "not typing" instead, so the caller still gets its result object.
        findMethod("mailbox typing call", "setTypingIndicatorForThreadWithThreadIdentifier") {
            it.returnType != "V" && it.parameters() == listOf("Ljava/lang/String;", "Z")
        }.guard("blockTyping", "const/4 p2, 0x0")

        findMethod("typing mutation", "change_typing_indicator") {
            it.returnType == "V" && it.parameters() == listOf(THREAD_KEY, TYPING_STATE, "Ljava/lang/String;")
        }.guard("blockTyping", "return-void")
    }
}

val messengerReadReceiptPatch = patch(
    name = "Messenger Hide Read Receipts",
    description = "Stop reporting Seen to senders. Unread badges may stay, and marking a chat read by hand may not reach the sender or your other devices.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Privacy")
    dependsOn(messengerSettingsPatch)
    execute {
        var patched = 0
        classDefForEach { cls ->
            if (cls.type == AUTO_MARK_READ) return@classDefForEach
            if (cls.methods.none { m -> m.implementation?.instructions?.any { it.isAutoMarkReadFlagRead() } == true }) return@classDefForEach
            for (method in mutableClassDefBy(cls.type).methods) {
                val body = method.implementation?.instructions?.toList() ?: continue
                val index = body.indexOfFirst { it.isAutoMarkReadFlagRead() }
                if (index < 0) continue
                val read = body[index] as TwoRegisterInstruction
                val guard = body.getOrNull(index - 1)
                val compare = body.getOrNull(index + 1)
                if (guard?.opcode != Opcode.IF_EQZ || (guard as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA != read.registerB ||
                    compare?.opcode != Opcode.IF_NE || (compare as? TwoRegisterInstruction)?.registerA != read.registerA
                ) {
                    throw PatchException("Messenger 348119500: unexpected auto mark-read check layout")
                }
                // Keep the null check and the comparison; while the switch is on, the flag handed to the comparison is
                // replaced by the value it is compared with, so the app always takes the "disable auto mark read" path.
                val flag = read.registerA
                val target = (compare as TwoRegisterInstruction).registerB
                if (flag > 15 || target > 15) throw PatchException("Messenger 348119500: auto mark-read registers out of range")
                method.addInstructions(
                    index + 1,
                    "invoke-static {v$flag, v$target}, $SETTINGS->readFlag(II)I\nmove-result v$flag",
                )
                patched++
            }
        }
        if (patched != 1) throw PatchException("Messenger 348119500: expected one auto mark-read check, found $patched")

        findMethod("seen broadcast", "MARK_THREAD_AS_SEEN_JOB", "broadcast_message_seen_internal") {
            it.isStatic() && it.returnType == "V" &&
                it.parameters() == listOf(SESSION, it.definingClass, "Ljava/lang/String;")
        }.guard("hideReadReceipts", "return-void")

        // Thread id 0 names no chat, so the call completes as usual and marks nothing.
        findMethod("mailbox mark-read call", "markAsReadThread") {
            it.returnType != "V" && it.parameters() == listOf("J")
        }.guard("hideReadReceipts", "const-wide/16 p1, 0x0")

        // p4 is the success callback; run it so the pending change does not wait or retry.
        findMethod("mailbox mark-read by identifier", "markAsReadThreadWithThreadIdentifier") {
            !it.isStatic() && it.returnType == "V" &&
                it.parameters() == listOf("Ljava/lang/Long;", "Ljava/lang/String;", "Ljava/lang/String;", FUNCTION0, FUNCTION0)
        }.guard("hideReadReceipts", "invoke-interface/range {p4 .. p4}, $FUNCTION0->invoke()Ljava/lang/Object;\nreturn-void")
    }
}

private const val INBOX = "Lcom/facebook/messaging/"
private const val IMMUTABLE_LIST = "Lcom/google/common/collect/ImmutableList;"

/** Makes the one zero-argument list-returning method of each inbox item supplier return an empty list. */
private fun emptyInboxSuppliers(hook: String, vararg suppliers: String) = suppliers.forEach { supplier ->
    val type = "$INBOX$supplier;"
    val cls = mutableClassDefByOrNull(type) ?: throw PatchException("Messenger 348119500: inbox supplier not found: $supplier")
    val hits = cls.methods.filter {
        it.parameterTypes.isEmpty() && it.returnType == IMMUTABLE_LIST && it.implementation != null &&
            !com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(it.accessFlags)
    }
    if (hits.size != 1) throw PatchException("Messenger 348119500: expected one item list method in $supplier, found ${hits.size}")
    hits[0].guard(hook, "invoke-static {}, $IMMUTABLE_LIST->of()$IMMUTABLE_LIST\nmove-result-object v0\nreturn-object v0")
}

val messengerInboxSubtabsPatch = patch(
    name = "Messenger Hide Inbox Subtabs",
    description = "Remove the row of inbox sub-tabs above the chat list.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Inbox")
    dependsOn(messengerSettingsPatch)
    execute { emptyInboxSuppliers("hideInboxSubtabs", "inboxsubtabs/plugins/subtabs/itemsupplier/InboxSubtabsItemSupplierImplementation") }
}

val messengerInboxPromotionsPatch = patch(
    name = "Messenger Hide Inbox Promotions",
    description = "Remove growth prompts and quick-promotion cards from the chat list.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Inbox")
    dependsOn(messengerSettingsPatch)
    execute {
        emptyInboxSuppliers(
            "hideInboxPromotions",
            "friending/plugins/growthpromotioninboxunit/itemsupplier/GrowthPromotionUnitInboxItemSupplierImplementation",
            "marketplace/plugins/marketplacefolder/threadlistqp/MarketplaceThreadlistQuickPromotionItemSupplierImplementation",
        )
    }
}

val messengerStoriesTrayPatch = patch(
    name = "Messenger Hide Stories Tray",
    description = "Remove the stories and notes row at the top of the chat list.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Inbox")
    dependsOn(messengerSettingsPatch)
    execute {
        val cls = mutableClassDefByOrNull(
            "${INBOX}friendsinboxunit/plugins/inboxunit/itemsupplier/FriendsInboxUnitItemSupplierImplementation;",
        ) ?: throw PatchException("Messenger 348119500: friends inbox unit supplier not found")
        val hits = cls.methods.filter {
            it.returnType == "Z" && it.implementation != null && it.parameterTypes.size == 2 &&
                it.parameterTypes[0].toString() == "Lcom/facebook/auth/usersession/FbUserSession;"
        }
        if (hits.size != 1) throw PatchException("Messenger 348119500: expected one unit visibility check, found ${hits.size}")
        hits[0].guard("hideStories", "const/4 v0, 0x0\nreturn v0")
    }
}

val messengerFacebookButtonPatch = patch(
    name = "Messenger Hide Facebook Button",
    description = "Remove the Facebook shortcut button from the top bar of the chat list.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Inbox")
    dependsOn(messengerSettingsPatch)
    execute {
        val cls = mutableClassDefByOrNull(
            "${INBOX}inbox/tab/plugins/core/tabtoolbarbutton/facebookbutton/facebooktoolbarbutton/FacebookButtonTabButtonImplementation;",
        ) ?: throw PatchException("Messenger 348119500: Facebook button plugin not found")
        val hits = cls.methods.filter {
            it.returnType == "Z" && it.implementation != null && it.parameterTypes.size == 3 &&
                it.parameterTypes[0].toString() == "Lcom/facebook/auth/usersession/FbUserSession;" &&
                it.parameterTypes[2].toString().endsWith("BulkActionsConfig;")
        }
        if (hits.size != 1) throw PatchException("Messenger 348119500: expected one Facebook button visibility check, found ${hits.size}")
        hits[0].guard("hideFacebookButton", "const/4 v0, 0x0\nreturn v0")
    }
}

private const val TAB_BAR_EXTENSION = "Lapp/zaxor/extension/messenger/MessengerTabBar;"

val messengerHideTabBarPatch = patch(
    name = "Messenger Hide Tab Bar",
    description = "Hides the whole bottom tab bar (Chats, People, Meta AI, Notifications, Menu). Individual tabs cannot be hidden: they are drawn as one container whose children are not separately addressable.",
    default = false,
) {
    compatibleWith(messenger)
    dependsOn(messengerSettingsPatch)
    extendWith(EXTENSION_FILE)

    execute {
        val app = mutableClassDefByOrNull("Lcom/facebook/messenger/app/MessengerApplication;")
            ?: throw PatchException("MessengerApplication not found")
        val onCreate = app.methods.singleOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
            ?: throw PatchException("MessengerApplication.onCreate()V not found exactly once")
        onCreate.addInstruction(0, "invoke-static {p0}, $TAB_BAR_EXTENSION->install(Landroid/app/Application;)V")
    }
}

private const val AVAILABILITY_KEY = "make_user_available_when_in_foreground"

/** The static field an enum's class initializer stores the constant called [constant] in. */
private fun enumField(type: String, constant: String): String {
    val body = mutableClassDefByOrNull(type)?.methods?.singleOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList()
        ?: throw PatchException("Messenger 348119500: enum not found: $type")
    val named = body.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == constant }
    val store = if (named < 0) null else body.drop(named).firstOrNull { it.opcode == Opcode.SPUT_OBJECT }
    val field = (store as? ReferenceInstruction)?.reference as? FieldReference
        ?: throw PatchException("Messenger 348119500: $type has no constant $constant")
    return "$type->${field.name}:$type"
}

val messengerAppearOfflinePatch = patch(
    name = "Messenger Appear Offline",
    description = "Report yourself as not active, so your Active Now status is not shown. Other people's active dots keep working. Applies from the next time Messenger restarts.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Privacy")
    dependsOn(messengerSettingsPatch)
    execute {
        findMethod("presence self-report", "UnifiedPresenceMailboxImpl.reportUserStatus") {
            it.definingClass == SELF_PRESENCE_OWNER && !it.isStatic() && it.returnType == "V" && it.parameters() == listOf("Z")
        }.guard("appearOffline", "const/4 p1, 0x0")

        findMethod(
            "app state report",
            "updateAppState",
            "messaging.presence.msyswritepath.msyspresenceupdate.MsysPresenceUpdateImplementation",
        ) { !it.isStatic() && it.returnType == "V" && it.parameters() == listOf("Z") }
            .guard("appearOffline", "const/4 p1, 0x0")

        val active = enumField(STATUS_ENUM, "ACTIVE")
        val idle = enumField(STATUS_ENUM, "IDLE")
        findMethod("presence write constructor") {
            it.definingClass == STATUS_REQUEST && it.name == "<init>" && it.parameters() == STATUS_CTOR_ARGS
        }.guard("appearOffline", "sget-object v0, $active\nif-ne p3, v0, :kzx_continue\nsget-object p3, $idle")

        // One publisher per MQTT client: both put the availability flag into the settings they send.
        findMethods("availability setting publishers", 2, listOf(AVAILABILITY_KEY, "/set_client_settings")) {
            it.name == "onSharedPreferenceChanged"
        }.forEach { method ->
            val body = method.implementation!!.instructions.toList()
            val index = body.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == AVAILABILITY_KEY
            } + 1
            val put = body.getOrNull(index)
            val ref = (put as? ReferenceInstruction)?.reference as? MethodReference
            if (put !is FiveRegisterInstruction || ref?.definingClass != "Lorg/json/JSONObject;" || ref.name != "put" ||
                ref.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Z")
            ) {
                throw PatchException("Messenger 348119500: availability flag is not put into JSON directly")
            }
            val flag = put.registerE
            method.addInstructions(index, "invoke-static {v$flag}, $SETTINGS->publishedAvailability(Z)Z\nmove-result v$flag")
        }

        // The connect payload carries the same flag.
        var connects = 0
        classDefForEach { cls ->
            val names = cls.fields.map { it.name }
            if ("makeUserAvailableInForeground" !in names || "isInitiallyForeground" !in names) return@classDefForEach
            val writers = cls.methods.filter { m ->
                m.returnType == "V" && m.parameterTypes.size == 1 && m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == "makeUserAvailableInForeground"
                } == true
            }
            if (writers.size != 1) throw PatchException("Messenger 348119500: expected one connect payload writer, found ${writers.size}")
            val writer = mutableClassDefBy(cls.type).methods.single {
                it.name == writers[0].name && it.parameters() == writers[0].parameters()
            }
            writer.guard(
                "appearOffline",
                "sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\n" +
                    "iput-object v0, p0, ${cls.type}->makeUserAvailableInForeground:Ljava/lang/Boolean;",
            )
            connects++
        }
        if (connects != 1) throw PatchException("Messenger 348119500: expected one connect payload struct, found $connects")
    }
}

val messengerPlainSearchPatch = patch(
    name = "Messenger Plain Search Bar",
    description = "Replace the chat list search bar hint \"Ask Meta AI or search\" with the app's default search hint. The bar still opens search, and Meta AI answers inside search results are not removed.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Meta AI")
    dependsOn(messengerSettingsPatch)
    execute {
        var patched = 0
        classDefForEach { cls ->
            val render = cls.methods.firstOrNull { m ->
                m.name == "render" && m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "search_bar_tag"
                } == true
            } ?: return@classDefForEach
            val strings = cls.fields.filter { it.type == "Ljava/lang/String;" && !com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(it.accessFlags) }
            // Other components also render a "search_bar_tag"; only the Meta AI bar has exactly one hint string field.
            if (strings.size != 1) return@classDefForEach
            val method = mutableClassDefBy(cls.type).methods.first { it.name == render.name && it.parameterTypes == render.parameterTypes }
            val body = method.implementation!!.instructions.toList()
            val reads = body.indices.filter { i ->
                val ins = body[i]
                ins.opcode == Opcode.IGET_OBJECT &&
                    ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.let { it.definingClass == cls.type && it.name == strings[0].name } == true
            }
            if (reads.size != 2) return@classDefForEach
            // Descending so the inserted pairs do not shift the reads still to visit.
            reads.reversed().forEach { index ->
                val register = (body[index] as TwoRegisterInstruction).registerA
                method.addInstructions(
                    index + 1,
                    "invoke-static/range {v$register .. v$register}, $SETTINGS->searchHint(Ljava/lang/String;)Ljava/lang/String;\nmove-result-object v$register",
                )
            }
            patched++
        }
        if (patched != 1) throw PatchException("Messenger 348119500: expected one search bar component, found $patched")
    }
}
