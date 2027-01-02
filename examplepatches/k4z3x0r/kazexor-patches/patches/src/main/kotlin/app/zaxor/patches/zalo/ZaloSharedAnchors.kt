/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/ZaloSharedAnchors.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Unified DEX anchors for Zalo

package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val ZALO_CHAT_VIEW = "Lcom/zing/zalo/ui/chat/ChatView;"
internal const val ZALO_CHAT_INPUT_BAR = "Lcom/zing/zalo/ui/chat/widget/inputbar/ChatInputBar;"
internal const val ZALO_CHAT_ROW = "Lcom/zing/zalo/ui/chat/chatrow/ChatRow;"
internal const val ZALO_CONVERSATION_MENU_VIEW = "Lcom/zing/zalo/ui/chat/contextmenu/ConversationContextMenuView;"
internal const val ZALO_REACTION_PICKER_VIEW = "Lcom/zing/zalo/ui/widget/reaction/ReactionPickerView;"
internal const val ZALO_MESSAGES_VIEW = "Lcom/zing/zalo/ui/maintab/msg/MessagesView;"
internal const val ZALO_BASE_IMAGE_VIEWER = "Lcom/zing/zalo/ui/imageviewer/BaseImageViewer;"
internal const val ZALO_BASE_CHAT_IMAGE_VIEWER = "Lcom/zing/zalo/ui/imageviewer/BaseChatImageViewer;"
internal const val ZALO_ITEM_ALBUM_MOBILE = "Lcom/zing/zalo/control/ItemAlbumMobile;"
internal const val ZALO_MEDIA_STORE_ITEM = "Lcom/zing/zalo/control/MediaStoreItem;"
internal const val ZALO_MESSAGE_ID = "Lcom/zing/zalo/data/entity/chat/message/MessageId;"
internal const val ZALO_CONVERSATION_MODEL = "Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;"
internal const val ZALO_POPOVER_VIEW = "Lcom/zing/zalo/zdesign/component/popover/PopoverView;"
internal const val ZALO_PEER_JNI = "Lcom/vng/zing/vn/zrtc/PeerJNI;"

/**
 * Shared DEX anchors and structural resolvers for `ChatView`.
 * Eliminates duplicate `ChatView.onViewCreated(View, Bundle)` fingerprints and repeated
 * presenter/conversation-ID reflection discovery across 7 Zalo patches.
 */
internal object ZaloChatViewAnchor {

    object OnViewCreatedFingerprint : Fingerprint(
        definingClass = ZALO_CHAT_VIEW,
        returnType = "V",
        parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    )

    data class PresenterConvIdBinding(
        val presenterField: Field,
        val convIdGetter: Method,
    )

    /**
     * Hooks `ChatView.onViewCreated(View, Bundle)` immediately after `invoke-super`, where both
     * `p0` (`ChatView`) and `p1` (root `View`) are guaranteed intact before R8 register reuse.
     */
    fun hookAfterSuper(
        invokeSmali: String,
        verifyP1Untouched: Boolean = false,
        matchSameMethodSuper: Boolean = false,
    ): MutableMethod {
        check(OnViewCreatedFingerprint.matchAll(1..1).size == 1)
        val chatView = OnViewCreatedFingerprint.method
        val insns = chatView.implementation!!.instructions.toList()
        val superIdx = insns.indexOfFirst { ins ->
            val isSuper = ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE
            if (!isSuper) return@indexOfFirst false
            if (!matchSameMethodSuper) return@indexOfFirst true
            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.name == chatView.name
        }
        check(superIdx >= 0) { "ChatView.onViewCreated missing invoke-super" }
        if (verifyP1Untouched) {
            val p1Regs = app.zaxor.patches.shared.parameterRegistersFor(chatView, 1)
            val p1Clobbered = insns.take(superIdx + 1).any { ins ->
                ins is OneRegisterInstruction && ins.opcode.setsRegister() && ins.registerA in p1Regs
            }
            check(!p1Clobbered) { "ChatView.onViewCreated clobbers p1 before invoke-super" }
        }
        chatView.addInstruction(superIdx + 1, invokeSmali)
        return chatView
    }

    /**
     * Structurally resolves `ChatView`'s obfuscated presenter field and its 0-arg `String`
     * conversation-ID getter referencing `Conversation.b` (excluding `substring` formatters).
     */
    fun resolvePresenterConvIdGetter(callerTag: String): PresenterConvIdBinding {
        val chatViewCls = classDefBy(ZALO_CHAT_VIEW)
        val resolved = chatViewCls.fields.mapNotNull { field ->
            if (!field.type.startsWith("L") ||
                field.type.startsWith("Lcom/zing/zalo/") ||
                field.type.startsWith("Landroid/") ||
                field.type.startsWith("Ljava/")
            ) {
                return@mapNotNull null
            }
            val cls = classDefByOrNull(field.type) ?: return@mapNotNull null
            val getter = cls.methods.singleOrNull { m ->
                m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/String;" &&
                    m.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.IGET_OBJECT &&
                            ((ins as ReferenceInstruction).reference as? FieldReference)?.let { ref ->
                                ref.definingClass == ZALO_CONVERSATION_MODEL && ref.name == "b"
                            } == true
                    } == true &&
                    m.implementation?.instructions?.none { ins ->
                        (ins as? ReferenceInstruction)?.reference?.toString()?.contains("substring") == true
                    } == true
            } ?: return@mapNotNull null
            PresenterConvIdBinding(field, getter)
        }
        check(resolved.size == 1) {
            "$callerTag: expected 1 ChatView presenter field with Conversation.b getter, found ${resolved.size}"
        }
        return resolved.single()
    }
}

/**
 * Shared DEX anchors for `MessagesView` and the Messages conversation list pipeline.
 */
internal object ZaloMessagesViewAnchor {

    object CreateViewFingerprint : Fingerprint(
        definingClass = ZALO_MESSAGES_VIEW,
        returnType = "Landroid/view/View;",
        parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
        filters = listOf(
            fieldAccess(opcode = Opcode.SGET, name = "messageslist"),
            fieldAccess(opcode = Opcode.SGET, name = "recycler_view_msgList"),
        ),
    )

    object MessagesListFilterFingerprint : Fingerprint(
        returnType = "Ljava/util/List;",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        parameters = listOf("Ljava/util/ArrayList;"),
        filters = listOf(
            string("LatestMention"),
            methodCall(definingClass = "Ljava/util/ArrayList;", name = "add"),
            literal(45),
        ),
    )

    /** Hooks every `return-object` in `MessagesView.onCreateView` with a high-register-safe observer. */
    fun hookCreateViewReturns(helperClass: String, helperMethod: String): MutableMethod {
        check(CreateViewFingerprint.matchAll(1..1).size == 1)
        val method = CreateViewFingerprint.method
        val insns = method.implementation!!.instructions.toList()
        val returns = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }
        check(returns.isNotEmpty()) { "MessagesView.onCreateView has no return-object instructions" }
        returns.asReversed().forEach { idx ->
            val reg = (insns[idx] as OneRegisterInstruction).registerA
            // Keep any incoming label on the observer so all return paths run it.
            method.replaceInstruction(
                idx,
                "invoke-static/range {v$reg .. v$reg}, $helperClass->$helperMethod(Landroid/view/View;)V",
            )
            method.addInstruction(idx + 1, "return-object v$reg")
        }
        return method
    }

    /** Wraps every `return-object` in the Messages list builder with a high-register-safe `List -> List` filter. */
    fun wrapMessagesListReturns(helperClass: String, helperMethod: String): MutableMethod {
        check(MessagesListFilterFingerprint.matchAll(1..1).size == 1)
        val method = MessagesListFilterFingerprint.method
        val insns = method.implementation!!.instructions.toList()
        val returns = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }
        check(returns.size in 2..3) { "Unexpected Messages list return count: ${returns.size}" }
        val filterRef = "$helperClass->$helperMethod(Ljava/util/List;)Ljava/util/List;"
        // Other selected filters can run between this call and the return.
        val existing = insns.count {
            it.opcode == Opcode.INVOKE_STATIC_RANGE &&
                (it as? ReferenceInstruction)?.reference?.toString() == filterRef
        }
        if (existing == returns.size) return method
        check(existing == 0) { "Messages list filter is only partially installed" }
        returns.asReversed().forEach { idx ->
            val reg = (insns[idx] as OneRegisterInstruction).registerA
            method.replaceInstruction(
                idx,
                "invoke-static/range {v$reg .. v$reg}, $filterRef",
            )
            method.addInstructions(idx + 1, "move-result-object v$reg\nreturn-object v$reg")
        }
        return method
    }
}

/**
 * Shared structural DEX resolver and lifecycle hook for `BaseImageViewer` / `ItemAlbumMobile` /
 * `MediaStoreItem` / `BaseChatImageViewer` (used by both `On-device image OCR` and `Media info`).
 */
internal object ZaloImageViewerAnchor {

    object CreatedFingerprint : Fingerprint(
        definingClass = ZALO_BASE_IMAGE_VIEWER,
        returnType = "V",
        parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    )

    object PageSelectedFingerprint : Fingerprint(
        definingClass = ZALO_BASE_IMAGE_VIEWER,
        name = "onPageSelected",
        returnType = "V",
        parameters = listOf("I"),
    )

    data class ResolvedViewerMetadata(
        val viewerCreated: MutableMethod,
        val refreshMethod: MutableMethod,
        val viewerItemField: String,
        val itemSizeField: String,
        val itemLocalPathField: String,
        val itemMediaStoreField: String,
        val mediaStorePathField: String,
        val messageAttachField: String,
    )

    fun resolveMetadata(callerTag: String): ResolvedViewerMetadata {
        check(CreatedFingerprint.matchAll(1..1).size == 1)
        check(PageSelectedFingerprint.matchAll(1..1).size == 1)

        val viewerCls = mutableClassDefBy(ZALO_BASE_IMAGE_VIEWER)
        val itemField = viewerCls.fields.single { it.type == ZALO_ITEM_ALBUM_MOBILE }
        val pageSelectedInsns = PageSelectedFingerprint.method.implementation!!.instructions.toList()
        val itemWriteIdx = pageSelectedInsns.indexOfFirst { ins ->
            ins.opcode == Opcode.IPUT_OBJECT &&
                ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                    it.definingClass == ZALO_BASE_IMAGE_VIEWER &&
                        it.name == itemField.name &&
                        it.type == ZALO_ITEM_ALBUM_MOBILE
                } == true
        }
        check(itemWriteIdx >= 0) { "$callerTag: BaseImageViewer.onPageSelected missing ItemAlbumMobile write" }
        val refreshCallRef = pageSelectedInsns.drop(itemWriteIdx + 1).firstNotNullOfOrNull { ins ->
            if (ins.opcode != Opcode.INVOKE_VIRTUAL) return@firstNotNullOfOrNull null
            ((ins as ReferenceInstruction).reference as? MethodReference)?.takeIf {
                it.definingClass == ZALO_BASE_IMAGE_VIEWER && it.parameterTypes.isEmpty() && it.returnType == "V"
            }
        }
        checkNotNull(refreshCallRef) { "$callerTag: BaseImageViewer.onPageSelected missing refresh call" }
        val refreshMethod = viewerCls.methods.single {
            it.name == refreshCallRef.name && it.parameterTypes.isEmpty() && it.returnType == "V"
        }

        val itemCls = classDefBy(ZALO_ITEM_ALBUM_MOBILE)
        val sizeField = itemCls.fields.single { it.type == "Landroid/util/Size;" }
        val mediaStoreField = itemCls.fields.single { it.type == ZALO_MEDIA_STORE_ITEM }

        val toStringInsns = itemCls.methods.single {
            it.name == "toString" && it.parameterTypes.isEmpty()
        }.implementation!!.instructions.toList()
        val urlStrIdx = toStringInsns.indexOfFirst { ins ->
            ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string?.contains("url='") == true
        }
        check(urlStrIdx >= 0) { "$callerTag: ItemAlbumMobile.toString missing url=' marker" }
        val urlFieldName = toStringInsns.drop(urlStrIdx + 1).firstNotNullOf { ins ->
            if (ins.opcode != Opcode.IGET_OBJECT) return@firstNotNullOf null
            ((ins as ReferenceInstruction).reference as? FieldReference)?.takeIf {
                it.definingClass == ZALO_ITEM_ALBUM_MOBILE && it.type == "Ljava/lang/String;"
            }?.name
        }
        val parcelInsns = itemCls.methods.single {
            it.name == "writeToParcel" && it.parameterTypes.size == 2
        }.implementation!!.instructions.toList()
        val urlParcelIdx = parcelInsns.indexOfFirst { ins ->
            ins.opcode == Opcode.IGET_OBJECT &&
                ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                    it.definingClass == ZALO_ITEM_ALBUM_MOBILE &&
                        it.name == urlFieldName &&
                        it.type == "Ljava/lang/String;"
                } == true
        }
        check(urlParcelIdx >= 0) { "$callerTag: ItemAlbumMobile.writeToParcel missing url field $urlFieldName" }
        val itemLocalPathField = parcelInsns.drop(urlParcelIdx + 1).firstNotNullOf { ins ->
            if (ins.opcode != Opcode.IGET_OBJECT) return@firstNotNullOf null
            ((ins as ReferenceInstruction).reference as? FieldReference)?.takeIf {
                it.definingClass == ZALO_ITEM_ALBUM_MOBILE &&
                    it.type == "Ljava/lang/String;" &&
                    it.name != urlFieldName
            }?.name
        }

        val mediaStoreCls = classDefBy(ZALO_MEDIA_STORE_ITEM)
        val mediaStorePathField = mediaStoreCls.methods.firstNotNullOfOrNull { m ->
            val insns = m.implementation?.instructions?.toList() ?: return@firstNotNullOfOrNull null
            val keyIdx = insns.indexOfFirst { ins ->
                ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "local_sharable_path"
            }
            if (keyIdx < 0) return@firstNotNullOfOrNull null
            insns.subList(keyIdx + 1, minOf(insns.size, keyIdx + 16)).firstNotNullOfOrNull { ins ->
                if (ins.opcode != Opcode.IPUT_OBJECT) return@firstNotNullOfOrNull null
                ((ins as ReferenceInstruction).reference as? FieldReference)?.takeIf {
                    it.definingClass == ZALO_MEDIA_STORE_ITEM && it.type == "Ljava/lang/String;"
                }?.name
            }
        } ?: error("$callerTag: MediaStoreItem local_sharable_path field not found")

        val chatViewerCls = classDefBy(ZALO_BASE_CHAT_IMAGE_VIEWER)
        val msgAttachField = chatViewerCls.methods.firstNotNullOfOrNull { m ->
            val insns = m.implementation?.instructions?.toList() ?: return@firstNotNullOfOrNull null
            if (m.parameterTypes.size < 4 || m.returnType != "V") return@firstNotNullOfOrNull null
            val firstParam = m.parameterTypes[0].toString()
            if (!firstParam.startsWith("L") ||
                firstParam.startsWith("Ljava/") ||
                firstParam.startsWith("Landroid/") ||
                firstParam.startsWith("Lcom/zing/")
            ) {
                return@firstNotNullOfOrNull null
            }
            for (i in 0 until insns.size - 1) {
                if (insns[i].opcode == Opcode.IGET_OBJECT && insns[i + 1].opcode == Opcode.INSTANCE_OF) {
                    val fref = (insns[i] as ReferenceInstruction).reference as? FieldReference ?: continue
                    if (fref.definingClass == firstParam &&
                        fref.type.startsWith("L") &&
                        !fref.type.startsWith("Ljava/") &&
                        !fref.type.startsWith("Landroid/")
                    ) {
                        return@firstNotNullOfOrNull fref.name
                    }
                }
            }
            null
        } ?: error("$callerTag: Message attachment field not found in BaseChatImageViewer")

        return ResolvedViewerMetadata(
            viewerCreated = CreatedFingerprint.method,
            refreshMethod = refreshMethod,
            viewerItemField = itemField.name,
            itemSizeField = sizeField.name,
            itemLocalPathField = itemLocalPathField,
            itemMediaStoreField = mediaStoreField.name,
            mediaStorePathField = mediaStorePathField,
            messageAttachField = msgAttachField,
        )
    }

    fun hookViewerLifecycle(
        meta: ResolvedViewerMetadata,
        helperClass: String,
        callerTag: String,
    ) {
        val createdInsns = meta.viewerCreated.implementation!!.instructions.toList()
        val superIdx = createdInsns.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_SUPER &&
                ((ins as ReferenceInstruction).reference as? MethodReference)?.name == meta.viewerCreated.name
        }
        check(superIdx >= 0) { "$callerTag: BaseImageViewer.onViewCreated missing invoke-super" }
        meta.viewerCreated.addInstructions(
            superIdx + 1,
            "invoke-static/range {p0 .. p1}, $helperClass->attachImageViewer(Ljava/lang/Object;Landroid/view/View;)V",
        )
        meta.refreshMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $helperClass->onImageViewerPageChanged(Ljava/lang/Object;)V",
        )
    }
}

/**
 * Shared structural DEX anchor for `ConversationContextMenuView` (zero hardcoded obfuscated row
 * descriptor or menu-builder method name).
 */
internal object ZaloConversationMenuAnchor {

    object MenuCreateFingerprint : Fingerprint(
        definingClass = ZALO_CONVERSATION_MENU_VIEW,
        parameters = listOf("L"),
        returnType = ZALO_POPOVER_VIEW,
        filters = listOf(
            methodCall(definingClass = ZALO_CONVERSATION_MENU_VIEW, returnType = "Ljava/util/List;"),
        ),
    )

    object MenuClickFingerprint : Fingerprint(
        definingClass = ZALO_CONVERSATION_MENU_VIEW,
        parameters = emptyList(),
        returnType = "V",
        filters = listOf(
            methodCall(
                definingClass = ZALO_CONVERSATION_MENU_VIEW,
                parameters = listOf("Ljava/lang/String;"),
                returnType = "V",
            ),
        ),
    )

    fun resolveMenuCreateMethod(): MutableMethod {
        check(MenuCreateFingerprint.matchAll(1..1).size == 1)
        return MenuCreateFingerprint.method
    }

    /** Dynamically resolves the obfuscated conversation-row model type descriptor (e.g. `Lxeq;` in 26.12.01). */
    fun resolveConversationRowType(): String =
        resolveMenuCreateMethod().parameterTypes.single().toString()

    /** Finds the unique `ConversationContextMenuView->*(convRowType)Ljava/util/List;` call inside [createMethod]. */
    fun findBuildListCallIndex(createMethod: MutableMethod): Int {
        val convRowType = createMethod.parameterTypes.single().toString()
        val code = checkNotNull(createMethod.implementation).instructions.toList()
        return code.indices.single { idx ->
            val ref = (code[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: return@single false
            ref.definingClass == ZALO_CONVERSATION_MENU_VIEW &&
                ref.returnType == "Ljava/util/List;" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf(convRowType)
        }
    }
}

/**
 * Shared structural DEX anchors for `ChatInputBar`, `ReactionPickerView`, and `ChatRow` quick-heart
 * (eliminating hardcoded obfuscated parameter types across `RichTextFormatting`, `ReactionControls`,
 * and `ReadOnlyChats`).
 */
internal object ZaloReactionAndComposerAnchor {

    object ChatInputBarInitFingerprint : Fingerprint(
        definingClass = ZALO_CHAT_INPUT_BAR,
        name = "<init>",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
        parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "L", "L", "L"),
        filters = listOf(
            methodCall(definingClass = "Landroid/view/ViewGroup;", name = "setMotionEventSplittingEnabled"),
        ),
    )

    object ReactionPickerInitFingerprint : Fingerprint(
        definingClass = ZALO_REACTION_PICKER_VIEW,
        name = "<init>",
        parameters = listOf("Landroid/content/Context;", "Z", "Ljava/lang/String;", "L", "Ljava/lang/String;"),
        returnType = "V",
    )

    /**
     * Structurally resolves `ChatRow`'s quick-heart eligibility predicate `(BubbleState, Message)Z`
     * by checking that parameter 1's class declares a `MessageId` field (zero hardcoded R8 names).
     */
    fun resolveChatRowQuickHeartMethod(): MutableMethod {
        val chatRow = mutableClassDefBy(ZALO_CHAT_ROW)
        val candidates = chatRow.methods.filter { m ->
            if (m.returnType != "Z" || m.parameterTypes.size != 2) return@filter false
            val msgParam = m.parameterTypes[1].toString()
            if (!msgParam.startsWith("L")) return@filter false
            classDefByOrNull(msgParam)?.fields?.any { it.type == ZALO_MESSAGE_ID } == true
        }
        return candidates.singleOrNull()
            ?: candidates.singleOrNull { it.name == "I" }
            ?: error("Could not uniquely resolve ChatRow quick-heart method (candidates=${candidates.map { it.name }})")
    }
}

/**
 * Shared structural DEX anchors for VoIP call lifecycle & message-entity discovery.
 */
internal object ZaloVoipAndMessageAnchor {

    object CallServiceDestroyFingerprint : Fingerprint(
        definingClass = "Lzm/voip/service/CallService;",
        name = "onDestroy",
        returnType = "V",
        parameters = emptyList(),
    )

    object EstablishCallFingerprint : Fingerprint(
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = "V",
        parameters = listOf("Z"),
        filters = listOf(
            string("Change to CONFIRMED to establish call"),
            methodCall(definingClass = ZALO_PEER_JNI, name = "zrtc_peer_set_call_state"),
        ),
    )

    /**
     * Unobfuscated structural anchor for Zalo's core chat message entity (`Message.isRichText()`),
     * resolving the obfuscated message class descriptor without hardcoding R8 class names.
     */
    object RichTextMessageGateFingerprint : Fingerprint(
        returnType = "Z",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        parameters = emptyList(),
        filters = listOf(
            string("rtf"),
            methodCall(definingClass = "Landroid/text/TextUtils;", name = "equals"),
            opcode(Opcode.INSTANCE_OF),
            opcode(Opcode.CHECK_CAST),
            methodCall(name = "isEmpty", parameters = emptyList(), returnType = "Z"),
        ),
    )

    data class PeerHolderChain(
        val holderGetter: MethodReference,
        val peerField: FieldReference,
        val pointerField: FieldReference,
    )

    /**
     * Structurally resolves the 1:1 VoIP native peer pointer chain (`holderGetter -> peerField -> pointerField`)
     * directly from `EstablishCallFingerprint` right before `PeerJNI.zrtc_peer_set_call_state`.
     */
    fun resolvePeerHolderChain(): PeerHolderChain {
        check(EstablishCallFingerprint.matchAll(1..1).size == 1)
        val establish = EstablishCallFingerprint.method
        val setCallStateIndex = EstablishCallFingerprint.instructionMatches[1].index
        val code = establish.implementation!!.instructions.toList()

        fun fieldBefore(opcode: Opcode, end: Int, predicate: (FieldReference) -> Boolean): Pair<Int, FieldReference> {
            val index = (end - 1 downTo 0).first { idx ->
                val ins = code[idx]
                ins.opcode == opcode && predicate((ins as ReferenceInstruction).reference as FieldReference)
            }
            return index to (code[index] as ReferenceInstruction).reference as FieldReference
        }

        val (pointerIndex, pointerField) = fieldBefore(Opcode.IGET_WIDE, setCallStateIndex) { it.type == "J" }
        val (peerIndex, peerField) = fieldBefore(Opcode.IGET_OBJECT, pointerIndex) {
            it.type == pointerField.definingClass
        }
        val holderGetter = (peerIndex - 1 downTo 0).firstNotNullOf { idx ->
            val ins = code[idx]
            if (ins.opcode != Opcode.INVOKE_STATIC) return@firstNotNullOf null
            ((ins as ReferenceInstruction).reference as MethodReference).takeIf {
                it.returnType == peerField.definingClass && it.parameterTypes.isEmpty()
            }
        }
        check(setCallStateIndex - pointerIndex <= 3) { "VoIP peer pointer read shifted before set_call_state" }
        return PeerHolderChain(holderGetter, peerField, pointerField)
    }

    /** Resolves Zalo's obfuscated chat message class descriptor (`MessageId`-bearing entity). */
    fun resolveMessageEntityClass(): String {
        check(RichTextMessageGateFingerprint.matchAll(1..1).size == 1)
        val msgClass = RichTextMessageGateFingerprint.originalMethod.definingClass
        check(classDefBy(msgClass).fields.any { it.type == ZALO_MESSAGE_ID }) {
            "Resolved message entity $msgClass does not declare a MessageId field"
        }
        return msgClass
    }
}

/**
 * Shared DEX anchor for Zalo's outgoing read/delivery ACK packet sender (`RequestPacket` fields
 * `g`/`h` with `"seen"` and `"data"` markers). Unifies `HideReadReceiptsPatch` and
 * `HideDeliveryReceiptsPatch` onto one verified structural target and callback resolver.
 */
internal object ZaloAckPacketAnchor {

    private const val REQUEST_PACKET_CLASS = "Lcom/zing/zalocore/connection/socket/RequestPacket;"

    object AckPacketSenderFingerprint : Fingerprint(
        returnType = "V",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        filters = listOf(
            string("seen"),
            string("data"),
            fieldAccess(opcode = Opcode.IPUT_SHORT, definingClass = REQUEST_PACKET_CLASS, name = "g"),
            fieldAccess(opcode = Opcode.IPUT_BYTE, definingClass = REQUEST_PACKET_CLASS, name = "h"),
        ),
    )

    data class AckSenderBinding(
        val method: MutableMethod,
        val callbackType: String,
        val callbackMethodName: String,
    )

    fun resolveAckSender(): AckSenderBinding {
        check(AckPacketSenderFingerprint.matchAll(1..1).size == 1)
        val method = AckPacketSenderFingerprint.method
        check(
            method.parameters.size == 5 &&
                method.parameters.map { it.type }.take(4) == listOf("Ljava/util/List;", "Z", "I", "I"),
        ) { "Unexpected Zalo ACK sender signature: ${method.parameters.map { it.type }}" }
        check((method.implementation?.registerCount ?: 0) >= 8) {
            "Zalo ACK sender has fewer than 8 registers"
        }
        val callbackType = method.parameters.last().type
        val callback = mutableClassDefBy(callbackType).methods.single {
            it.parameterTypes == listOf("Ljava/lang/Object;") &&
                it.returnType == "V" &&
                (it.accessFlags and AccessFlags.PUBLIC.value) != 0
        }
        return AckSenderBinding(method, callbackType, callback.name)
    }

    object AckItemJsonFingerprint : Fingerprint(
        returnType = "Lorg/json/JSONObject;",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        parameters = emptyList(),
        filters = listOf(
            string("cmi"),
            string("gmi"),
            string("rGmi"),
            string("mt"),
        ),
    )

    fun resolveAckMsgTypeFieldName(): String {
        check(AckItemJsonFingerprint.matchAll(1..1).size == 1)
        val method = AckItemJsonFingerprint.method
        val insns = method.implementation!!.instructions.toList()
        val mtIndex = insns.indices.single { idx ->
            val ins = insns[idx]
            (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) &&
                ((ins as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)
                    ?.string == "mt"
        }
        val iget = insns[mtIndex + 1]
        check(iget.opcode == Opcode.IGET) { "Expected IGET after \"mt\" in ${method.definingClass}->${method.name}" }
        val ref = (iget as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            .reference as com.android.tools.smali.dexlib2.iface.reference.FieldReference
        check(ref.definingClass == method.definingClass && ref.type == "I") {
            "Unexpected mt field reference: ${ref.definingClass}->${ref.name}:${ref.type}"
        }
        return ref.name
    }
}

/**
 * Shared DEX anchor for Zalo's Messages-tab special box row builder (`BizBox` / `MediaBox`).
 * Eliminates duplicated 6-param builder fingerprints and signature checks across `HideBusinessBoxPatch`
 * and `HideMediaBoxPatch`.
 */
internal object ZaloMessagesBoxAnchor {

    object BoxRowBuilderFingerprint : Fingerprint(
        returnType = "V",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        parameters = listOf(
            ZALO_CONVERSATION_MODEL,
            "Ljava/util/ArrayList;",
            "I",
            "Z",
            "I",
            "L",
        ),
        filters = listOf(
            literal(3),
            literal(4),
            methodCall(definingClass = "Ljava/util/ArrayList;", name = "add"),
        ),
        custom = { method, _ ->
            val insns = method.implementation?.instructions
            if (insns == null) {
                false
            } else {
                var hasBiz = false
                var hasMedia = false
                for (ins in insns) {
                    if (ins.opcode != Opcode.SGET_OBJECT) continue
                    val ref = ((ins as ReferenceInstruction).reference as? FieldReference)?.name ?: continue
                    if (ref == "BizBox") hasBiz = true
                    if (ref == "MediaBox") hasMedia = true
                }
                hasBiz && hasMedia
            }
        },
    )

    fun resolveBuilderMethod(callerTag: String): MutableMethod {
        check(BoxRowBuilderFingerprint.matchAll(1..1).size == 1)
        val method = BoxRowBuilderFingerprint.method
        check(method.implementation!!.registerCount == 16) { "$callerTag: unexpected register count" }
        check(method.parameters.size == 6) { "$callerTag: unexpected parameter count" }
        check(
            method.parameters.map { it.type }.take(5) == listOf(
                ZALO_CONVERSATION_MODEL,
                "Ljava/util/ArrayList;",
                "I",
                "Z",
                "I",
            ),
        ) { "$callerTag: unexpected parameter types" }
        check(!app.zaxor.patches.shared.isParamRegisterClobbered(method, 6)) {
            "$callerTag: p6 clobbered before guard insertion"
        }
        return method
    }
}
