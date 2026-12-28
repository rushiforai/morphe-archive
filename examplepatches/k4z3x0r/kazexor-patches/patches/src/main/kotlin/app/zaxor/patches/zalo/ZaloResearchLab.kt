/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.shared.insertSafeReturnVoidHook
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

// Shared dependencies are deduplicated by Morphe. Runtime preferences stay off until enabled.
@Suppress("unused")
val floatingCallWindowPatch = patch(
    name = "Confirm Calls in Floating Chats",
    description = "Confirm outgoing calls inside the originating chat window. Closing the window cancels the prompt.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    dependsOn(confirmBeforeCallPatch)
}

@Suppress("unused")
val glassRimPatch = patch(
    name = "Sculpted Glass Chat Controls",
    description = "Add a gradient rim to glass chat controls. Includes the navigation glass renderer.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    dependsOn(chatScreenGlassPatch)
}

@Suppress("unused")
val labAlerts = patch(
    name = "Conversation Notification Groups and Quiet Hours",
    description = "Group ungrouped messages by account and chat, with scheduled redaction.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    dependsOn(notificationPrivacyShieldPatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        bakeStringStub("Lapp/zaxor/extension/zalo/settings/Wave901;", "notificationToolsHooks", "ready")
    }
}

@Suppress("unused")
val labInbox = patch(
    name = "Highlighted Chat Filter",
    description = "Highlight individual conversations and filter the inbox to saved marks.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    dependsOn(compactInboxLayoutPatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.HIGHLIGHTED_CHAT_FILTER)
        bindFilterRowAccess(requireBinding = true)
        bindInboxRefresh()
        installSharedConversationMenuHook(PatchId.HIGHLIGHTED_CHAT_FILTER)
        val filter = ZaloMessagesViewAnchor.wrapMessagesListReturns(
            INBOX_FILTER, "filterList",
        )
        registerHooks(PatchId.HIGHLIGHTED_CHAT_FILTER, filter, installInboxRowCallback(compact = true))
        bakeStringStub("Lapp/zaxor/extension/zalo/settings/Wave901;", "highlightToolsHooks", "ready")
    }
}

@Suppress("unused")
val labDrafts = patch(
    name = "Draft Countdown and Text Attachments",
    description = "Delay text sends, check the recipient and share long drafts as UTF-8 files after confirmation.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(zaloHiddenFeaturesLabPatch, confirmSendGuardPatch, localMessageReminderPatch)
}

@Suppress("unused")
val labArchive = patch(
    name = "Chat Attachment Audit and PDF Export",
    description = "Measure recent attachments, find duplicates and export a local PDF from the chat menu.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(zaloHiddenFeaturesLabPatch, offlineChatExporterPatch)
}

@Suppress("unused")
val labOA = patch(
    name = "Local OA List and Timed Chat Mute",
    description = "Filter blocked IDs in inbox and alerts, and set per-chat mute deadlines.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    dependsOn(notificationPrivacyShieldPatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        registerApplied(PatchId.LOCAL_OA_TIMED_MUTE)
        bindFilterRowAccess(requireBinding = true)
        bindInboxRefresh()
        installSharedConversationMenuHook(PatchId.LOCAL_OA_TIMED_MUTE)
        val filter = ZaloMessagesViewAnchor.wrapMessagesListReturns(
            "Lapp/zaxor/extension/zalo/settings/LocalNotificationRules;", "filterRows",
        )
        registerHooks(PatchId.LOCAL_OA_TIMED_MUTE, filter)
        bakeStringStub("Lapp/zaxor/extension/zalo/settings/LocalNotificationRules;", "bakedBinding", "ready")
    }
}

@Suppress("unused")
val labNetwork = patch(
    name = "Metered Network Photo Rules",
    description = "Prefer original photos on unmetered Wi-Fi and restore app defaults on cellular.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(zaloHiddenFeaturesLabPatch, sendPhotoAsFilePatch)
}

@Suppress("unused")
val labComposer = patch(
    name = "Composer Translation and Checked Copy",
    description = "Choose formatting shortcuts and confirm external translation or sensitive clipboard writes.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(zaloHiddenFeaturesLabPatch, richTextFormattingPatch, inlineMessageTranslatorPatch, offlineChatExporterPatch)
}

@Suppress("unused")
val labColors = patch(
    name = "Conversation Tints and Bubble Contrast",
    description = "Choose chat-specific bubble colors and tune their contrast.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    dependsOn(customChatTextColorPatch, chatRootIdentityPatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        installSharedConversationMenuHook(PatchId.CUSTOM_CHAT_TEXT_COLOR)
        bakeStringStub("Lapp/zaxor/extension/zalo/settings/Wave901;", "conversationStyleHooks", "ready")
        attachZaxorSettings("attachConversationStyle")
    }
}

@Suppress("unused")
val labAudio = patch(
    name = "Wristwatch Video Speaker Routing",
    description = "Prefer the phone speaker when the only external call route is an identified watch.",
    default = false,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    dependsOn(fixVideoCallVolumePatch)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        bakeStringStub("Lapp/zaxor/extension/zalo/settings/DeviceTools;", "watchAudioBinding", "ready")
        attachZaxorSettings("attachWatchAudio")
    }
}

@Suppress("unused")
val labProfile = patch(
    name = "Visible Profile Image Export",
    description = "Confirm a local copy of a displayed avatar or cover. Protected windows are excluded.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        fun attach(suffix: String, parameters: List<String>, action: String) {
            val cls = mutableClassDefBy("Lcom/zing/zalo/social/presentation/profile/$suffix;")
            val ctor = cls.methods.single { it.name == "<init>" && it.parameterTypes.map { t -> t.toString() } == parameters }
            val count = insertSafeReturnVoidHook(ctor,
                "invoke-static/range {p0 .. p0}, Lapp/zaxor/extension/zalo/settings/DeviceTools;->$action(Landroid/view/ViewGroup;)V",
                "Zalo/Profile/$suffix", 0)
            check(count == 1) { "Unexpected profile constructor layout" }
        }
        val context = "Landroid/content/Context;"
        attach("avatar/BaseProfileAvatarView", listOf(context, "Landroid/util/AttributeSet;", "I"), "avatar")
        attach("cover/ProfileBasicBackgroundCoverView", listOf(context), "cover")
        attach("cover/ZBProfileCoverViewV2", listOf(context), "cover")
        bakeStringStub("Lapp/zaxor/extension/zalo/settings/Wave901;", "profileHooks", "ready")
        registerApplied(PatchId.VISIBLE_PROFILE_IMAGE_EXPORT)
        attachZaxorSettings("attachVisibleProfileImageExport")
    }
}

@Suppress("unused")
val labOcr = patch(
    name = "Offline Chat Image Text Search",
    description = "Search recent chat images with the installed recognition engine and optional additional scripts.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(zaloHiddenFeaturesLabPatch, offlineChatExporterPatch)
    execute {
        val str = "Ljava/lang/String;"
        val studio = "Lapp/zaxor/extension/zalo/settings/Studio;"
        val engines=mutableSetOf<String>()
        val stringReaders=mutableSetOf<MethodReference>()
        classDefForEach { cls ->
            if (!cls.type.startsWith("Lapp/zaxor/")) for (m in cls.methods) {
                if (m.parameterTypes.size>1) continue
                val ins=m.implementation?.instructions ?: continue
                var chinese=false; var japanese=false; var korean=false; var extra=false
                for (op in ins) {
                    val ref=(op as? ReferenceInstruction)?.reference ?: continue
                    if(ref is StringReference)when(ref.string){
                        "chinese" -> chinese=true
                        "japanese" -> japanese=true
                        "korean" -> korean=true
                        "ai_vision@ocr_extra_scripts" -> extra=true
                    }
                    if(extra && ref is MethodReference && ref.returnType==str && ref.parameterTypes.map{it.toString()}==listOf(str,str)){
                        stringReaders+=ref;extra=false
                    }
                }
                if(chinese && japanese && korean && m.parameterTypes.singleOrNull()?.toString()==str)engines+=cls.type
            }
        }
        // Resolve both anchors before making any changes. Reject unknown layouts before registering OCR.
        val engine = engines.singleOrNull()?.removePrefix("L")?.removeSuffix(";")?.replace('/', '.') ?: error("OCR: engine missing or ambiguous")
        val reader = stringReaders.singleOrNull() ?: error("OCR: reader missing or ambiguous")
        val stringMethod = mutableClassDefBy(reader.definingClass).methods.singleOrNull {
            it.name == reader.name && it.parameterTypes == reader.parameterTypes && it.returnType == str
        } ?: error("OCR: reader signature changed")
        val body = stringMethod.implementation ?: error("OCR: reader has no implementation")
        check(AccessFlags.STATIC.isSet(stringMethod.accessFlags) && body.registerCount > 2) { "OCR: unsafe reader layout" }
        val firstString = body.instructions.firstOrNull() ?: error("OCR: empty reader")
        stringMethod.addInstructionsWithLabels(0,"""
            invoke-static/range {p0 .. p0}, ${studio}->scripts($str)$str
            move-result-object v0
            if-eqz v0, :originalString
            return-object v0
        """.trimIndent(),ExternalLabel("originalString",firstString))
        bakeStringStub("Lapp/zaxor/extension/zalo/settings/ArchiveTools;", "engine", engine)
    }
}

private val personalMapsKey = stringOption(
    key = "personalMapsKey", default = null, title = "Android-restricted Maps SDK key",
    description = "This key is embedded in the APK. Restrict it to your signed application.", required = false,
)

private const val MAPS_KEY_METADATA = "com.google.android.geo.API_KEY"
private const val LEGACY_MAPS_KEY_METADATA = "com.google.android.maps.v2.API_KEY"
private const val ANDROID_XML = "http://schemas.android.com/apk/res/android"

internal fun setPersonalMapsCredential(manifest: Element, key: String) {
    require(Regex("AIza[A-Za-z0-9_-]{35}").matches(key)) { "Invalid Maps SDK key" }
    fun Element.children(tag: String): List<Element> =
        (0 until childNodes.length).mapNotNull { childNodes.item(it) as? Element }.filter { it.tagName == tag }

    val app = manifest.children("application").single()
    val candidates = app.children("meta-data").filter {
        it.getAttribute("android:name") in setOf(MAPS_KEY_METADATA, LEGACY_MAPS_KEY_METADATA)
    }
    check(candidates.size <= 1) { "Ambiguous application Maps credentials" }
    val entry = candidates.singleOrNull() ?: manifest.ownerDocument.createElement("meta-data").also { app.appendChild(it) }
    for (attr in listOf("name", "resource", "value")) {
        entry.removeAttributeNS(ANDROID_XML, attr)
        entry.removeAttribute("android:$attr")
    }
    entry.setAttributeNS(ANDROID_XML, "android:name", MAPS_KEY_METADATA)
    entry.setAttributeNS(ANDROID_XML, "android:value", key)
}

@Suppress("unused")
val labMaps = patch(
    name = "Personal Maps SDK Credential",
    description = "Set an Android-restricted Maps SDK key in the patched manifest. The key is visible in the APK. (requires option)",
    default = false,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    personalMapsKey()
    execute {
        val key = personalMapsKey.value?.trim().orEmpty()
        // No key is not an error: "select all" includes this patch, and failing would abort the whole run.
        if (key.isEmpty()) {
            java.util.logging.Logger.getLogger("KazeXor").warning("Personal Maps SDK Credential skipped: no key supplied.")
            return@execute
        }
        require(mapsApiKeyOption.value.isNullOrBlank() || mapsApiKeyOption.value?.trim() == key) {
            "Choose one Maps SDK credential. Two different keys were supplied."
        }
        document("AndroidManifest.xml").use { setPersonalMapsCredential(it.documentElement, key) }
        registerApplied(PatchId.PERSONAL_MAPS_SDK_CREDENTIAL)
    }
}
