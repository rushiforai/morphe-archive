package app.aqua.patches.zalo

import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val BASE_ZALO_ACTIVITY =
    "Lcom/zing/zalo/ui/BaseZaloActivity;"
private const val ZALO_ACTIVITY =
    "Lcom/zing/zalo/activity/ZaloActivity;"
private const val TAB_MSG_COMMON_ITEM =
    "Lcom/zing/zalo/ui/moduleview/message/TabMsgCommonItemModuleView;"
private const val NORMAL_MSG_MODULE_VIEW =
    "Lcom/zing/zalo/ui/moduleview/message/NormalMsgModuleView;"
private const val CONTEXT_MENU_VIEW =
    "Lcom/zing/zalo/ui/chat/contextmenu/ConversationContextMenuView;"
private const val POPOVER_VIEW =
    "Lcom/zing/zalo/zdesign/component/popover/PopoverView;"
private const val CHAT_VIEW =
    "Lcom/zing/zalo/ui/chat/ChatView;"
private const val ZALO_VIEW_NEW_ACTION_BAR =
    "Lcom/zing/zalo/ui/zviews/ZaloViewNewActionBar;"
private const val COMMON_ZALOVIEW =
    "Lcom/zing/zalo/ui/zviews/CommonZaloview;"
private const val SLIDABLE_ZALO_VIEW =
    "Lcom/zing/zalo/ui/zviews/SlidableZaloView;"
private const val ZALO_VIEW_MANAGER =
    "Lcom/zing/zalo/zview/b;"
private const val ZDS_ACTION_BAR =
    "Lcom/zing/zalo/zdesign/component/header/ZdsActionBar;"
private const val CHAT_INPUT_BAR =
    "Lcom/zing/zalo/ui/chat/widget/inputbar/ChatInputBar;"
private const val CHAT_COMPOSE_PANEL =
    "Lcom/zing/zalo/ui/widget/ChatComposePanelNew;"
private const val ACTION_EDIT_TEXT =
    "Lcom/zing/zalo/uicontrol/ActionEditText;"
private const val ZALO_DRAWER_LAYOUT =
    "Lcom/zing/zalo/uicontrol/drawer/ZaloDrawerLayout;"
private const val CHAT_FRAME_LAYOUT =
    "Lcom/zing/zalo/ui/chat/ChatFrameLayout;"
private const val SWIPE_ITEM_LIST_VIEW =
    "Lcom/zing/zalo/ui/widget/recyclerview/SwipeItemListView;"
private const val TOUCH_LIST_VIEW =
    "Lcom/zing/zalo/ui/widget/recyclerview/TouchListView;"
private const val REQUEST_PACKET_CLASS =
    "Lcom/zing/zalocore/connection/socket/RequestPacket;"
private const val CONTACT_PROFILE =
    "Lcom/zing/zalo/control/ContactProfile;"
private const val CONVERSATION_CLASS =
    "Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;"

// Static enter animation helper on ConversationContextMenuView (e.g. P6(ConversationContextMenuView, boolean)V).
private object ContextMenuEnterFingerprint : Fingerprint(
    definingClass = CONTEXT_MENU_VIEW,
    returnType = "V",
    parameters = listOf(CONTEXT_MENU_VIEW, "Z"),
    filters = listOf(
        string("translationY"),
        string("viewBinding"),
        string("highLightView"),
        string("popOverView"),
    ),
)

// Instance exit animation method on ConversationContextMenuView (e.g. b7(String)V).
private object ContextMenuExitFingerprint : Fingerprint(
    definingClass = CONTEXT_MENU_VIEW,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("translationY"),
        string("viewBinding"),
        string("highLightView"),
        string("popOverView"),
    ),
)

// ChatView Launch Bundle builder (e.g. Lqr4;->a()Landroid/os/Bundle;).
private object ChatBundleBuilderFingerprint : Fingerprint(
    returnType = "Landroid/os/Bundle;",
    parameters = emptyList(),
    filters = listOf(
        string("extra_chat_profile_uid"),
        string("extra_chat_profile_dpn"),
        string("extra_chat_profile_avt"),
    ),
)

// Seen ACK network sender (e.g. Lj4w;->e(Ljava/util/List;ZIILmjn;)V).
private object PreviewSeenAckFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        string("seen"),
        string("data"),
        fieldAccess(opcode = Opcode.IPUT_SHORT, definingClass = REQUEST_PACKET_CLASS, name = "g"),
        fieldAccess(opcode = Opcode.IPUT_BYTE, definingClass = REQUEST_PACKET_CLASS, name = "h"),
    ),
)

// Message repository anchor method (local deleted-messages query on the singleton chat cache repo).
private object MessageRepoAnchorFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("select * from %s where %s = ?"),
        string("deletemessages_v1"),
        string("cUid"),
    ),
)

// ChatContent.toString() exposes obfuscated msg, timestamp, and senderUid field names.
private object ChatContentToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("ChatContent{"),
        string("msg='"),
        string(", timestamp="),
        string(", ownerId='"),
    ),
)

private fun descriptorToBinaryName(descriptor: String): String =
    descriptor.removePrefix("L").removeSuffix(";").replace('/', '.')

@Suppress("unused")
val previewChatOnLongPressPatch = patch(
    name = "Preview chat on long press",
    description = "Show an iPhone-style Peek & Pop read-only chat preview when long-pressing a conversation " +
        "in Zalo without triggering read receipts, controlled via Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        check(ContextMenuEnterFingerprint.matchAll(1..1).size == 1) {
            "Expected exactly 1 match for ContextMenuEnterFingerprint"
        }
        check(ContextMenuExitFingerprint.matchAll(1..1).size == 1) {
            "Expected exactly 1 match for ContextMenuExitFingerprint"
        }

        val enterMethod = ContextMenuEnterFingerprint.method
        val exitMethod = ContextMenuExitFingerprint.method
        val menuClass = ContextMenuEnterFingerprint.classDef

        // Resolve ConversationContextMenuView fields dynamically from bytecode.
        val popoverField = menuClass.instanceFields.single { it.type == POPOVER_VIEW }.name

        val enterInsns = enterMethod.implementation!!.instructions.toList()
        val highlightField = enterInsns
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .first { it.definingClass == CONTEXT_MENU_VIEW && it.type == "Landroid/view/View;" }
            .name

        val rootField = menuClass.instanceFields
            .single { it.type == "Landroid/view/View;" && it.name != highlightField }
            .name

        var bindingField = ""
        var scrimField = ""
        outer@ for (i in enterInsns.indices) {
            val insn = enterInsns[i]
            if (insn.opcode != Opcode.IGET_OBJECT) continue
            val f1 = (insn as ReferenceInstruction).reference as FieldReference
            if (f1.definingClass != CONTEXT_MENU_VIEW || f1.type == "Landroid/view/View;") continue
            // Look ahead past null-checks (e.g. if-eqz) for the View field on the viewBinding class.
            for (j in (i + 1)..minOf(i + 4, enterInsns.lastIndex)) {
                val next = enterInsns[j]
                if (next.opcode != Opcode.IGET_OBJECT) continue
                val f2 = (next as ReferenceInstruction).reference as FieldReference
                if (f2.definingClass == f1.type && f2.type == "Landroid/view/View;") {
                    bindingField = f1.name
                    scrimField = f2.name
                    break@outer
                }
            }
        }
        check(bindingField.isNotEmpty() && scrimField.isNotEmpty()) {
            "Could not resolve viewBinding/scrim fields on $CONTEXT_MENU_VIEW"
        }

        // Resolve item model field (e.g. E1: Lxeq;) & its ownerId / ContactProfile fields.
        val bindAbstract = menuClass.methods.first {
            (it.accessFlags and AccessFlags.ABSTRACT.value) != 0 &&
                it.returnType == "V" &&
                it.parameterTypes.size == 2 &&
                it.parameterTypes[0].toString() == "Landroid/view/View;"
        }
        val itemType = bindAbstract.parameterTypes[1].toString()
        val itemField = menuClass.instanceFields.single { it.type == itemType }.name
        val itemClass = classDefBy(itemType)
        val itemProfileField = itemClass.instanceFields
            .firstOrNull { it.type == CONTACT_PROFILE }
            ?.name.orEmpty()

        var itemIdMethod = ""
        for (m in menuClass.methods) {
            val impl = m.implementation ?: continue
            for (insn in impl.instructions) {
                if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
                    val ref = (insn as ReferenceInstruction).reference as MethodReference
                    if (ref.definingClass == itemType &&
                        ref.parameterTypes.isEmpty() &&
                        ref.returnType == "Ljava/lang/String;"
                    ) {
                        itemIdMethod = ref.name
                        break
                    }
                }
            }
            if (itemIdMethod.isNotEmpty()) break
        }

        // ---- Resolve Native ChatView Hosting Symbols & Child ViewManager ----
        val zaloViewBaseDesc = classDefBy(ZALO_VIEW_NEW_ACTION_BAR).superclass!!
        val zaloViewBaseClass = classDefBy(zaloViewBaseDesc)
        val childManagerMethod = zaloViewBaseClass.methods.single { m ->
            m.returnType == ZALO_VIEW_MANAGER &&
                m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.NEW_INSTANCE &&
                        ((it as ReferenceInstruction).reference as TypeReference).type == ZALO_VIEW_MANAGER
                } == true
        }
        val childManagerField = childManagerMethod.implementation!!.instructions
            .filter { it.opcode == Opcode.IPUT_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .single { it.definingClass == zaloViewBaseDesc && it.type == ZALO_VIEW_MANAGER }
            .name

        val viewManagerClass = mutableClassDefBy(ZALO_VIEW_MANAGER)
        val viewManagerShowMethod = viewManagerClass.methods.single { m ->
            m.returnType == zaloViewBaseDesc &&
                m.parameterTypes.map { it.toString() } == listOf(
                    "I",
                    zaloViewBaseDesc,
                    "Landroid/os/Bundle;",
                    "I",
                    "Ljava/lang/String;",
                    "I",
                    "Z",
                )
        }
        val viewManagerDestroyChildrenMethod = viewManagerClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("I", "Z")
        }

        // ---- Resolve Activity ViewManager & Avatar Symbols ----
        val baseZaloActivityClass = mutableClassDefBy(BASE_ZALO_ACTIVITY)
        val onExpandedMethod = baseZaloActivityClass.methods.single { m ->
            m.name == "onExpanded" &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("I")
        }
        val onExpandedInsns = onExpandedMethod.implementation!!.instructions.toList()
        val activityViewManagerField = onExpandedInsns
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .first { it.definingClass == ZALO_ACTIVITY && it.type == ZALO_VIEW_MANAGER }
            .name
        val viewManagerTagField = onExpandedInsns
            .filter { it.opcode == Opcode.IPUT_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .first { it.definingClass == ZALO_VIEW_MANAGER && it.type == "Ljava/lang/String;" }
            .name
        val viewManagerShowClassRef = onExpandedInsns
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
            .map { (it as ReferenceInstruction).reference as MethodReference }
            .first {
                it.definingClass == ZALO_VIEW_MANAGER &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(
                        "Ljava/lang/Class;",
                        "Landroid/os/Bundle;",
                        "I",
                        "Ljava/lang/String;",
                        "I",
                        "Z",
                    )
            }
        val viewManagerShowClassSimpleRef = onExpandedInsns
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
            .map { (it as ReferenceInstruction).reference as MethodReference }
            .first {
                it.definingClass == ZALO_VIEW_MANAGER &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(
                        "Ljava/lang/Class;",
                        "Landroid/os/Bundle;",
                        "I",
                        "Z",
                    )
            }
        val viewManagerShowClassMethod = viewManagerClass.methods.single {
            it.name == viewManagerShowClassRef.name &&
                it.returnType == "V" &&
                it.parameterTypes.size == 6
        }
        val viewManagerShowClassSimpleMethod = viewManagerClass.methods.single {
            it.name == viewManagerShowClassSimpleRef.name &&
                it.returnType == "V" &&
                it.parameterTypes.size == 4
        }

        val tabMsgItemClass = classDefBy(TAB_MSG_COMMON_ITEM)
        val hx0Desc = tabMsgItemClass.methods
            .single { it.name == "getMAvatar" && it.parameterTypes.isEmpty() }
            .returnType
        val hx0Class = classDefBy(hx0Desc)
        val avatarSlotsField = hx0Class.instanceFields.single { f ->
            f.type.startsWith("[L") &&
                classDefBy(f.type.removePrefix("[")).superclass != "Ljava/lang/Object;"
        }.name
        val z2dDesc = classDefBy(
            hx0Class.instanceFields.single { it.name == avatarSlotsField }.type.removePrefix("[")
        ).superclass!!
        val z2dClass = classDefBy(z2dDesc)
        val z2dBitmapField = z2dClass.instanceFields
            .single { it.type == "Landroid/graphics/Bitmap;" }
            .name
        val z2dDrawableField = z2dClass.instanceFields
            .single { it.type == "Landroid/graphics/drawable/Drawable;" }
            .name
        val avatarDefaultDrawableField = hx0Class.instanceFields
            .single { it.type == "Landroid/graphics/drawable/Drawable;" }
            .name
        val avatarSetSingleUrlMethod = hx0Class.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((insn as ReferenceInstruction).reference as MethodReference).let { mr ->
                            mr.definingClass == "Ljava/util/ArrayList;" && mr.name == "clear"
                        }
                } == true
        }
        val avatarSlotCountField = avatarSetSingleUrlMethod.implementation!!.instructions
            .filter { it.opcode == Opcode.IPUT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .single { it.definingClass == hx0Desc && it.type == "I" }
            .name

        val convClass = classDefBy(CONVERSATION_CLASS)
        val convProfileCtorInsns = convClass.methods
            .single { m ->
                m.name == "<init>" && m.parameterTypes.map { it.toString() } == listOf(CONTACT_PROFILE)
            }
            .implementation!!.instructions.toList()
        val convStringPuts = convProfileCtorInsns
            .filter { it.opcode == Opcode.IPUT_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .filter { it.definingClass == CONVERSATION_CLASS && it.type == "Ljava/lang/String;" }
        val convTitleField = convStringPuts[1].name
        val convAvatarField = convStringPuts[2].name
        val profileAvatarField = convProfileCtorInsns
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .filter { it.definingClass == CONTACT_PROFILE && it.type == "Ljava/lang/String;" }[2]
            .name

        val convFieldTypes = convClass.instanceFields.map { it.type }.toSet()
        val convGroupMethod = convClass.methods.single { m ->
            m.parameterTypes.isEmpty() &&
                m.returnType.startsWith("L") &&
                m.returnType !in convFieldTypes &&
                !m.returnType.startsWith("Ljava/") &&
                !m.returnType.startsWith("Landroid/") &&
                !m.returnType.startsWith("Lcom/zing/")
        }
        val a1cDesc = convGroupMethod.returnType

        var groupAvatarField = ""
        val normalMsgClass = classDefBy(NORMAL_MSG_MODULE_VIEW)
        val avatarBindRef = normalMsgClass.methods
            .flatMap { it.implementation?.instructions?.toList().orEmpty() }
            .filter { it.opcode == Opcode.INVOKE_STATIC }
            .map { (it as ReferenceInstruction).reference as MethodReference }
            .firstOrNull {
                it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(hx0Desc, CONVERSATION_CLASS)
            }
        if (avatarBindRef != null) {
            val helperClass = classDefBy(avatarBindRef.definingClass)
            val bindConvMethod = helperClass.methods.single {
                it.name == avatarBindRef.name &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(hx0Desc, CONVERSATION_CLASS)
            }
            val bindGroupRef = bindConvMethod.implementation?.instructions
                ?.filter { it.opcode == Opcode.INVOKE_STATIC }
                ?.map { (it as ReferenceInstruction).reference as MethodReference }
                ?.firstOrNull {
                    it.definingClass == avatarBindRef.definingClass &&
                        it.returnType == "V" &&
                        it.parameterTypes.map { p -> p.toString() } == listOf(hx0Desc, a1cDesc)
                }
            if (bindGroupRef != null) {
                val bindGroupInsns = helperClass.methods.single {
                    it.name == bindGroupRef.name &&
                        it.returnType == "V" &&
                        it.parameterTypes.map { p -> p.toString() } == listOf(hx0Desc, a1cDesc)
                }.implementation?.instructions?.toList().orEmpty()
                for (i in 0 until bindGroupInsns.lastIndex) {
                    val insn = bindGroupInsns[i]
                    val next = bindGroupInsns[i + 1]
                    if (insn.opcode == Opcode.IGET_OBJECT && next.opcode == Opcode.INVOKE_VIRTUAL) {
                        val fr = (insn as ReferenceInstruction).reference as FieldReference
                        val mr = (next as ReferenceInstruction).reference as MethodReference
                        if (fr.definingClass == a1cDesc &&
                            fr.type == "Ljava/lang/String;" &&
                            mr.definingClass == hx0Desc &&
                            mr.name == avatarSetSingleUrlMethod.name
                        ) {
                            groupAvatarField = fr.name
                            break
                        }
                    }
                }
            }
        }

        var chatBundleClass = ""
        var chatBundleBuildMethod = ""
        var chatBundleSetProfileMethod = ""
        ChatBundleBuilderFingerprint.matchAll(1..1).single().let { bundleMatch ->
            val bundleClass = bundleMatch.classDef
            chatBundleClass = descriptorToBinaryName(bundleClass.type)
            chatBundleBuildMethod = bundleMatch.method.name
            chatBundleSetProfileMethod = bundleClass.methods.single { m ->
                m.returnType == "V" &&
                    m.parameterTypes.map { it.toString() } == listOf(CONTACT_PROFILE)
            }.name
        }

        // ---- Resolve ChatView Methods, Chrome Fields, and Child View Hierarchy ----
        val chatViewClass = mutableClassDefBy(CHAT_VIEW)
        val chatViewPresenterField = chatViewClass.instanceFields.single { f ->
            f.type.startsWith("L") &&
                !f.type.startsWith("Landroid/") &&
                !f.type.startsWith("Landroidx/") &&
                !f.type.startsWith("Ljava/") &&
                !f.type.startsWith("Lcom/zing/") &&
                !f.type.startsWith("Lkotlin/") &&
                !f.type.startsWith("Lkotlinx/") &&
                !f.type.startsWith("Lorg/") &&
                classDefBy(f.type).methods.any { m ->
                    m.returnType == "V" &&
                        m.parameterTypes.isEmpty() &&
                        m.implementation?.instructions?.any { insn ->
                            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                                ((insn as ReferenceInstruction).reference as MethodReference).let { mr ->
                                    mr.definingClass == COMMON_ZALOVIEW &&
                                        mr.parameterTypes.isEmpty() &&
                                        mr.returnType == "Z"
                                }
                        } == true
                }
        }
        val presenterDesc = chatViewPresenterField.type
        val presenterClass = mutableClassDefBy(presenterDesc)
        val presenterBaseDesc = presenterClass.superclass!!
        val presenterViewField = classDefBy(presenterBaseDesc).instanceFields
            .first { it.type.startsWith("L") && !it.type.startsWith("Ljava/") && !it.type.startsWith("Landroid/") }
            .name

        val chatActionBarField = classDefBy(ZALO_VIEW_NEW_ACTION_BAR).instanceFields
            .single { it.type == ZDS_ACTION_BAR }.name
        val chatInputBarField = chatViewClass.instanceFields
            .single { it.type == CHAT_INPUT_BAR }.name
        val chatComposePanelField = chatViewClass.instanceFields
            .single { it.type == CHAT_COMPOSE_PANEL }.name
        val chatEditTextField = chatViewClass.instanceFields
            .single { it.type == ACTION_EDIT_TEXT }.name

        val chatCreateViewMethod = chatViewClass.methods.single { m ->
            m.returnType == "Landroid/view/View;" &&
                m.parameterTypes.map { it.toString() } == listOf(
                    "Landroid/view/LayoutInflater;",
                    "Landroid/view/ViewGroup;",
                    "Landroid/os/Bundle;",
                )
        }
        val chatViewCreatedMethod = chatViewClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf(
                    "Landroid/view/View;",
                    "Landroid/os/Bundle;",
                )
        }
        val chatResumeMethod = chatViewClass.methods.single { m ->
            if (m.returnType != "V" || m.parameterTypes.isNotEmpty()) return@single false
            val insns = m.implementation?.instructions?.toList() ?: return@single false
            var hasSuper = false
            var hasTag = false
            var hasId = false
            for (insn in insns) {
                if (insn.opcode == Opcode.INVOKE_SUPER) {
                    val mr = (insn as ReferenceInstruction).reference as MethodReference
                    if (mr.definingClass == COMMON_ZALOVIEW && mr.name == m.name) hasSuper = true
                } else if (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) {
                    val s = ((insn as ReferenceInstruction).reference as StringReference).string
                    if (s == "ChatPresenter") hasTag = true
                    if (s == "10000008") hasId = true
                }
            }
            hasSuper && hasTag && hasId
        }
        val chatScrollReadyMethod = chatViewClass.methods.single { m ->
            if (m.returnType != "V" || m.parameterTypes.isNotEmpty()) return@single false
            val insns = m.implementation?.instructions?.toList() ?: return@single false
            if (insns.size > 25) return@single false
            val hasStr = insns.any {
                (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                    ((it as ReferenceInstruction).reference as StringReference).string == "ChatView"
            }
            val hasPostDelayed = insns.any {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((it as ReferenceInstruction).reference as MethodReference).let { mr ->
                        mr.definingClass == "Landroid/os/Handler;" && mr.name == "postDelayed"
                    }
            }
            hasStr && hasPostDelayed
        }
        val chatDestroyMethod = chatViewClass.methods.single { m ->
            if (m.returnType != "V" || m.parameterTypes.isNotEmpty()) return@single false
            val insns = m.implementation?.instructions?.toList() ?: return@single false
            val callsSuper = insns.any {
                it.opcode == Opcode.INVOKE_SUPER &&
                    ((it as ReferenceInstruction).reference as MethodReference).let { mr ->
                        mr.definingClass == SLIDABLE_ZALO_VIEW && mr.name == m.name
                    }
            }
            val callsX1 = insns.any {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((it as ReferenceInstruction).reference as MethodReference).let { mr ->
                        mr.definingClass == presenterDesc &&
                            mr.parameterTypes.isEmpty() &&
                            mr.returnType == "V" &&
                            classDefBy(presenterDesc).methods.any { pm ->
                                pm.name == mr.name &&
                                    pm.returnType == "V" &&
                                    pm.parameterTypes.isEmpty() &&
                                    (pm.implementation?.instructions?.count() ?: 99) <= 15 &&
                                    pm.implementation?.instructions?.any { pins ->
                                        pins.opcode == Opcode.SGET_OBJECT &&
                                            ((pins as ReferenceInstruction).reference as FieldReference).type == "Ljava/lang/Object;"
                                    } == true
                            }
                    }
            }
            callsSuper && callsX1
        }
        val chatNavigateBackMethod = chatViewClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.any {
                    (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                        ((it as ReferenceInstruction).reference as StringReference).string ==
                        "EXTRA_SHOW_SNACKBAR_UNDO_DELETING_CONVERSATION_FROM_RM"
                } == true
        }
        val chatWindowResetMethod = chatViewClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Z", "Z") &&
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((it as ReferenceInstruction).reference as MethodReference).let { mr ->
                            mr.definingClass == "Landroid/view/Window;" &&
                                mr.name == "setBackgroundDrawable"
                        }
                } == true
        }
        val chatComposeSwitchFullMethod = chatViewClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("I", "Z", "Z", "Z")
        }
        val chatComposeSwitchMethod = chatViewClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("I", "Z") &&
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((it as ReferenceInstruction).reference as MethodReference).let { mr ->
                            mr.definingClass == CHAT_VIEW && mr.name == chatComposeSwitchFullMethod.name
                        }
                } == true
        }
        val chatFocusInputMethod = chatViewClass.methods.single { m ->
            if (m.returnType != "V" || m.parameterTypes.isNotEmpty()) return@single false
            val insns = m.implementation?.instructions?.toList() ?: return@single false
            insns.size <= 8 && insns.any {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((it as ReferenceInstruction).reference as MethodReference).let { mr ->
                        mr.definingClass == "Landroid/view/View;" && mr.name == "requestFocus"
                    }
            }
        }
        val chatShowKeyboardMethod = chatViewClass.methods.single { m ->
            if (m.returnType != "V" || m.parameterTypes.isNotEmpty()) return@single false
            val insns = m.implementation?.instructions?.toList() ?: return@single false
            insns.size <= 8 &&
                insns.any {
                    it.opcode == Opcode.IGET_OBJECT &&
                        ((it as ReferenceInstruction).reference as FieldReference).let { fr ->
                            fr.definingClass == CHAT_VIEW && fr.name == chatEditTextField
                        }
                } &&
                insns.any { it.opcode == Opcode.INVOKE_STATIC }
        }
        val slidableBackMethodName = classDefBy(SLIDABLE_ZALO_VIEW).methods.single { m ->
            m.returnType == "Z" && m.parameterTypes.isEmpty()
        }.name
        val chatBackInterceptorMethod = chatViewClass.methods.single { m ->
            m.name == slidableBackMethodName && m.returnType == "Z" && m.parameterTypes.isEmpty()
        }
        val chatPushViewMethod = chatViewClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf(
                    "I",
                    "I",
                    "Landroid/os/Bundle;",
                    "Ljava/lang/Class;",
                )
        }

        // Resolve Lls4 holder (R2), drawer (b), right drawer (c), frame (d), list (e), ChatFrameLayout (f, g)
        val createInsns = chatCreateViewMethod.implementation!!.instructions.toList()
        val holderDesc = createInsns
            .filter { it.opcode == Opcode.IPUT_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .first { it.type == CHAT_FRAME_LAYOUT }
            .definingClass
        val chatHolderField = chatViewClass.instanceFields.single { it.type == holderDesc }.name
        val holderClass = classDefBy(holderDesc)
        val holderDrawerField = holderClass.instanceFields.single { it.type == ZALO_DRAWER_LAYOUT }.name
        val holderFrameField = holderClass.instanceFields.single { it.type == CHAT_FRAME_LAYOUT }.name
        val holderListField = holderClass.instanceFields.single { it.type == SWIPE_ITEM_LIST_VIEW }.name
        val holderRightDrawerField = createInsns
            .filter { it.opcode == Opcode.IPUT_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .first { it.definingClass == holderDesc && it.type == "Landroid/widget/FrameLayout;" }
            .name

        val frameClass = classDefBy(CHAT_FRAME_LAYOUT)
        val frameActionBarField = frameClass.instanceFields.single { it.type == ZDS_ACTION_BAR }.name
        val frameInputBarField = frameClass.methods
            .single { m ->
                m.returnType == "Z" &&
                    m.parameterTypes.isEmpty() &&
                    m.implementation?.instructions?.any {
                        it.opcode == Opcode.IGET_OBJECT &&
                            ((it as ReferenceInstruction).reference as FieldReference).type == "Landroid/view/View;"
                    } == true
            }.implementation!!.instructions
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .first { it.definingClass == CHAT_FRAME_LAYOUT && it.type == "Landroid/view/View;" }
            .name

        // Resolve SwipeItemListView touch-mode disabler methods
        val swipeListClass = classDefBy(SWIPE_ITEM_LIST_VIEW)
        val swipeItemField = createInsns
            .filter { it.opcode == Opcode.IPUT_BOOLEAN }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .first { it.definingClass == SWIPE_ITEM_LIST_VIEW }
            .name
        val setEnableSwipeMethod = swipeListClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Z") &&
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.IPUT_BOOLEAN &&
                        ((it as ReferenceInstruction).reference as FieldReference).name == swipeItemField
                } == true
        }.name
        val setMultiSelectMethod = swipeListClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Z") &&
                m.name != setEnableSwipeMethod &&
                (m.implementation?.instructions?.count() ?: 99) <= 15 &&
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.INVOKE_STATIC &&
                        ((it as ReferenceInstruction).reference as MethodReference).let { mr ->
                            mr.definingClass == "Ljava/lang/System;" && mr.name == "currentTimeMillis"
                        }
                } == true
        }.name

        // ---- Resolve Privacy Guards: TouchListView.dispatchDraw, Lrd4.c1/X1/D8, Lqmn.a, SeenAck, Llcq.h ----
        val touchListClass = mutableClassDefBy(TOUCH_LIST_VIEW)
        val dispatchDrawMethod = touchListClass.methods.single { m ->
            m.name == "dispatchDraw" &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Landroid/graphics/Canvas;")
        }
        val dispatchInsns = dispatchDrawMethod.implementation!!.instructions.toList()
        val touchListenerField = dispatchInsns
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .first { it.definingClass == TOUCH_LIST_VIEW }
        val swipeListenerImplDesc = dispatchInsns
            .filter { it.opcode == Opcode.CHECK_CAST }
            .map { ((it as ReferenceInstruction).reference as TypeReference).type }
            .first { !it.startsWith("Ljava/") && !it.startsWith("Landroid/") }
        val swipeListenerChatField = classDefBy(swipeListenerImplDesc).instanceFields
            .single { it.type == CHAT_VIEW }
            .name
        val dispatchDrawSuperRef = dispatchInsns
            .last { it.opcode == Opcode.INVOKE_SUPER_RANGE || it.opcode == Opcode.INVOKE_SUPER }
            .let { ((it as ReferenceInstruction).reference as MethodReference).toString() }

        val presenterClearUnreadMethod = presenterClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.any {
                    (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                        ((it as ReferenceInstruction).reference as StringReference).string
                            .contains("checkShowBtnJumpToFirstUnread")
                } == true
        }
        val presenterFlushUnreadMethod = presenterClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.isEmpty() &&
                (m.implementation?.instructions?.count() ?: 99) <= 15 &&
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.SGET_OBJECT &&
                        ((it as ReferenceInstruction).reference as FieldReference).type == "Ljava/lang/Object;"
                } == true
        }
        val e2eeInitMethodName = presenterClass.methods.firstOrNull { m ->
            m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                (m.implementation?.instructions?.count() ?: 99) <= 35 &&
                chatResumeMethod.implementation!!.instructions.any { rInsn ->
                    rInsn.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((rInsn as ReferenceInstruction).reference as MethodReference).let { mr ->
                            mr.definingClass == presenterDesc &&
                                mr.name == m.name &&
                                mr.returnType == "V" &&
                                mr.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;")
                        }
                } &&
                m.implementation!!.instructions.any { insn ->
                    insn.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((insn as ReferenceInstruction).reference as MethodReference).let { mr ->
                            mr.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;") &&
                                mr.returnType == "Z"
                        }
                }
        }?.name.orEmpty()

        // Resolve Ldy3 holder + active boolean field `m` from ChatView.k5 (onCreate)
        val chatOnCreateMethod = chatViewClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Landroid/os/Bundle;") &&
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.INVOKE_SUPER_RANGE &&
                        ((it as ReferenceInstruction).reference as MethodReference).let { mr ->
                            mr.definingClass == COMMON_ZALOVIEW && mr.name == m.name
                        }
                } == true
        }
        var presenterConvHolderField = ""
        var convHolderActiveField = ""
        val onCreateInsns = chatOnCreateMethod.implementation!!.instructions.toList()
        for (i in onCreateInsns.indices) {
            val insn = onCreateInsns[i]
            if (insn.opcode != Opcode.IGET_OBJECT) continue
            val fr = (insn as ReferenceInstruction).reference as FieldReference
            if (fr.definingClass != presenterDesc ||
                !fr.type.startsWith("L") ||
                fr.type.startsWith("Ljava/") ||
                fr.type.startsWith("Ljavax/") ||
                fr.type.startsWith("Landroid/") ||
                fr.type.startsWith("Landroidx/") ||
                fr.type.startsWith("Lkotlin/") ||
                fr.type.startsWith("Lkotlinx/")
            ) {
                continue
            }
            val candidateHolder = classDefBy(fr.type)
            if (candidateHolder.instanceFields.none { it.type == CONVERSATION_CLASS }) continue
            for (j in (i + 1)..minOf(i + 5, onCreateInsns.lastIndex)) {
                val next = onCreateInsns[j]
                if (next.opcode == Opcode.IPUT_BOOLEAN) {
                    val bfr = (next as ReferenceInstruction).reference as FieldReference
                    if (bfr.definingClass == fr.type) {
                        presenterConvHolderField = fr.name
                        convHolderActiveField = bfr.name
                        break
                    }
                }
            }
            if (presenterConvHolderField.isNotEmpty()) break
        }

        // Resolve Lqmn.a(Ljava/lang/String;)V directly from ChatView.A5 after presenter.c1()
        val resumeInsns = chatResumeMethod.implementation!!.instructions.toList()
        val c1Index = resumeInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ((insn as ReferenceInstruction).reference as MethodReference).let { mr ->
                    mr.definingClass == presenterDesc && mr.name == presenterClearUnreadMethod.name
                }
        }
        check(c1Index >= 0) { "Could not locate presenter.c1() in ChatView.A5()" }
        var seenQueueClassDesc = ""
        var seenQueueFlushMethodName = ""
        for (i in (c1Index + 1)..minOf(c1Index + 20, resumeInsns.lastIndex)) {
            val insn = resumeInsns[i]
            if (insn.opcode != Opcode.INVOKE_VIRTUAL) continue
            val mr = (insn as ReferenceInstruction).reference as MethodReference
            if (mr.returnType == "V" &&
                mr.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                mr.definingClass != presenterDesc &&
                mr.definingClass.startsWith("L") &&
                !mr.definingClass.startsWith("Ljava/") &&
                !mr.definingClass.startsWith("Ljavax/") &&
                !mr.definingClass.startsWith("Landroid/") &&
                !mr.definingClass.startsWith("Landroidx/") &&
                !mr.definingClass.startsWith("Lkotlin/") &&
                !mr.definingClass.startsWith("Lkotlinx/") &&
                classDefBy(mr.definingClass).instanceFields.any { it.type == "Ljava/util/SortedMap;" }
            ) {
                seenQueueClassDesc = mr.definingClass
                seenQueueFlushMethodName = mr.name
                break
            }
        }
        check(seenQueueClassDesc.isNotEmpty() && seenQueueFlushMethodName.isNotEmpty()) {
            "Could not resolve seen queue flusher from ChatView.A5()"
        }
        val seenQueueFlushMethod = mutableClassDefBy(seenQueueClassDesc).methods.single {
            it.name == seenQueueFlushMethodName &&
                it.returnType == "V" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;")
        }

        // Resolve Llcq.h()V & view field from ChatView.I5 so preview ChatView never touches Activity system bars
        val viewCreatedInsns = chatViewCreatedMethod.implementation!!.instructions.toList()
        val sysUiSetColorRef = viewCreatedInsns
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
            .map { (it as ReferenceInstruction).reference as MethodReference }
            .first {
                it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/Integer;") &&
                    !it.definingClass.startsWith("Landroid/")
            }
        val sysUiHelperDesc = sysUiSetColorRef.definingClass
        val sysUiHelperClass = mutableClassDefBy(sysUiHelperDesc)
        val sysUiViewField = sysUiHelperClass.instanceFields
            .single { it.type == "Landroid/view/View;" }
            .name
        val sysUiSetColorMethod = sysUiHelperClass.methods.single {
            it.name == sysUiSetColorRef.name &&
                it.returnType == "V" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/Integer;")
        }
        val sysUiApplyRef = sysUiSetColorMethod.implementation!!.instructions
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
            .map { (it as ReferenceInstruction).reference as MethodReference }
            .last { it.definingClass == sysUiHelperDesc && it.parameterTypes.isEmpty() && it.returnType == "V" }
        val sysUiApplyMethod = sysUiHelperClass.methods.single {
            it.name == sysUiApplyRef.name && it.parameterTypes.isEmpty() && it.returnType == "V"
        }

        // ---- Resolve optional read-only message repository + ChatContent fields (for fallback) ----
        var repoClassName = ""
        var repoCompanionField = ""
        var repoGetterMethod = ""
        var cacheLookupMethod = ""
        var repoLoadRecentMethod = ""
        var cacheListField = ""

        MessageRepoAnchorFingerprint.matchOrNull()?.let { repoMatch ->
            val repoClass = repoMatch.classDef
            val repoDesc = repoClass.type
            val companionFieldDef = repoClass.staticFields.firstOrNull { it.name == "Companion" }
            if (companionFieldDef != null) {
                val companionDesc = companionFieldDef.type
                val companionClass = mutableClassDefBy(companionDesc)
                val getter = companionClass.methods.firstOrNull {
                    it.parameterTypes.isEmpty() && it.returnType == repoDesc
                }
                val recentMethod = repoClass.methods.firstOrNull {
                    it.returnType == "Ljava/util/List;" &&
                        it.parameterTypes.size == 2 &&
                        it.parameterTypes[0].toString() == "I" &&
                        it.parameterTypes[1].toString() == "Ljava/lang/String;"
                }
                if (getter != null && recentMethod != null) {
                    val recentInsns = recentMethod.implementation?.instructions?.toList().orEmpty()
                    val lookupRef = recentInsns
                        .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
                        .map { (it as ReferenceInstruction).reference as MethodReference }
                        .firstOrNull {
                            it.definingClass == repoDesc &&
                                it.parameterTypes.size == 1 &&
                                it.parameterTypes[0].toString() == "Ljava/lang/String;"
                        }
                    val listRef = recentInsns
                        .filter { it.opcode == Opcode.IGET_OBJECT }
                        .map { (it as ReferenceInstruction).reference as FieldReference }
                        .firstOrNull { it.type == "Ljava/util/List;" }

                    repoClassName = descriptorToBinaryName(repoDesc)
                    repoCompanionField = companionFieldDef.name
                    repoGetterMethod = getter.name
                    repoLoadRecentMethod = recentMethod.name
                    cacheLookupMethod = lookupRef?.name.orEmpty()
                    cacheListField = listRef?.name.orEmpty()
                }
            }
        }

        var msgTextField = ""
        var msgSenderField = ""
        var msgTimeField = ""
        var msgDisplayMethod = ""
        var msgTypeField = ""
        var msgAttachField = ""
        var msgAttachTitleField = ""
        var msgLocalPathField = ""
        var msgThumbField = ""
        var msgHrefField = ""
        var msgAttachThumbField = ""
        var msgAttachHrefField = ""
        var msgAttachDescField = ""
        var msgAttachActionField = ""
        var msgAttachParamsField = ""
        var msgThumbPathMethod = ""
        var msgAltThumbMethod = ""
        var msgRichThumbMethod = ""
        var msgRichHrefMethod = ""
        var msgMediaSizeMethod = ""
        ChatContentToStringFingerprint.matchOrNull()?.let { msgMatch ->
            val msgClass = msgMatch.classDef
            val toStrMethod = msgMatch.method
            val msgDesc = toStrMethod.definingClass
            val insns = toStrMethod.implementation?.instructions?.toList().orEmpty()

            fun findFieldAfterString(
                predicate: (String) -> Boolean,
                opcode: Opcode,
                expectedType: String,
            ): String {
                var seen = false
                for (insn in insns) {
                    if (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) {
                        val s = ((insn as ReferenceInstruction).reference as StringReference).string
                        if (predicate(s)) {
                            seen = true
                            continue
                        }
                    }
                    if (seen && insn.opcode == opcode) {
                        val f = (insn as ReferenceInstruction).reference as FieldReference
                        if (f.definingClass == msgDesc && f.type == expectedType) {
                            return f.name
                        }
                    }
                }
                return ""
            }

            msgTextField = findFieldAfterString({ it == "msg='" }, Opcode.IGET_OBJECT, "Ljava/lang/String;")
            msgTimeField = findFieldAfterString({ it == ", timestamp=" }, Opcode.IGET_WIDE, "J")
            msgSenderField = findFieldAfterString(
                { it.contains("sender", ignoreCase = true) },
                Opcode.IGET_OBJECT,
                "Ljava/lang/String;",
            )

            val displayMethodDef = msgClass.methods.firstOrNull { m ->
                if (m.returnType != "Ljava/lang/String;" || m.parameterTypes.size != 1 ||
                    m.parameterTypes[0].toString() != "Z"
                ) {
                    return@firstOrNull false
                }
                val impl = m.implementation ?: return@firstOrNull false
                impl.tryBlocks.size == 1 && impl.instructions.any { insn ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        ((insn as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                            ref.definingClass == "Landroid/text/TextUtils;" && ref.name == "isEmpty"
                        } == true
                }
            }
            msgDisplayMethod = displayMethodDef?.name.orEmpty()

            var attachDesc = ""
            displayMethodDef?.implementation?.instructions?.toList()?.let { b2Insns ->
                msgTypeField = b2Insns
                    .filter { it.opcode == Opcode.IGET }
                    .map { (it as ReferenceInstruction).reference as FieldReference }
                    .firstOrNull { it.definingClass == msgDesc && it.type == "I" }
                    ?.name.orEmpty()

                val attachRef = b2Insns
                    .filter { it.opcode == Opcode.IGET_OBJECT }
                    .map { (it as ReferenceInstruction).reference as FieldReference }
                    .firstOrNull { it.definingClass == msgDesc && it.type != "Ljava/lang/String;" }
                if (attachRef != null) {
                    msgAttachField = attachRef.name
                    attachDesc = attachRef.type
                    msgAttachTitleField = b2Insns
                        .filter { it.opcode == Opcode.IGET_OBJECT }
                        .map { (it as ReferenceInstruction).reference as FieldReference }
                        .firstOrNull { it.definingClass == attachDesc && it.type == "Ljava/lang/String;" }
                        ?.name.orEmpty()
                }
            }

            val y0Method = msgClass.methods.firstOrNull { m ->
                m.returnType == "Ljava/lang/String;" &&
                    m.parameterTypes.isEmpty() &&
                    m.implementation?.instructions?.any { insn ->
                        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                            ((insn as ReferenceInstruction).reference as StringReference).string ==
                            "/zalo/img_manager/temporary/"
                    } == true
            }
            if (y0Method != null) {
                msgThumbPathMethod = y0Method.name
                val y0Insns = y0Method.implementation!!.instructions.toList()
                msgLocalPathField = y0Insns
                    .filter { it.opcode == Opcode.IGET_OBJECT }
                    .map { (it as ReferenceInstruction).reference as FieldReference }
                    .firstOrNull { it.definingClass == msgDesc && it.type == "Ljava/lang/String;" }
                    ?.name.orEmpty()

                if (attachDesc.isNotEmpty() && msgAttachField.isNotEmpty()) {
                    for (insn in y0Insns) {
                        if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
                            val ref = (insn as ReferenceInstruction).reference as MethodReference
                            if (ref.definingClass == msgDesc && ref.parameterTypes.isEmpty() &&
                                ref.returnType == "Ljava/lang/String;"
                            ) {
                                val target = msgClass.methods.firstOrNull {
                                    it.name == ref.name && it.parameterTypes.isEmpty() &&
                                        it.returnType == "Ljava/lang/String;"
                                }
                                val tInsns = target?.implementation?.instructions?.toList().orEmpty()
                                val readsAttach = tInsns.any {
                                    it.opcode == Opcode.IGET_OBJECT &&
                                        ((it as ReferenceInstruction).reference as FieldReference).let { fr ->
                                            fr.definingClass == msgDesc && fr.name == msgAttachField
                                        }
                                }
                                if (readsAttach) {
                                    msgRichThumbMethod = target!!.name
                                    msgAttachThumbField = tInsns
                                        .filter { it.opcode == Opcode.IGET_OBJECT }
                                        .map { (it as ReferenceInstruction).reference as FieldReference }
                                        .firstOrNull { it.definingClass == attachDesc && it.type == "Ljava/lang/String;" }
                                        ?.name.orEmpty()
                                    msgThumbField = tInsns
                                        .filter { it.opcode == Opcode.IGET_OBJECT }
                                        .map { (it as ReferenceInstruction).reference as FieldReference }
                                        .firstOrNull { it.definingClass == msgDesc && it.type == "Ljava/lang/String;" }
                                        ?.name.orEmpty()
                                    break
                                }
                            }
                        }
                    }
                }
            }

            if (attachDesc.isNotEmpty() && msgAttachField.isNotEmpty()) {
                msgClass.methods.firstOrNull { m ->
                    if (m.returnType != "Ljava/lang/String;" || m.parameterTypes.isNotEmpty()) return@firstOrNull false
                    if (m.name == msgRichThumbMethod) return@firstOrNull false
                    val mInsns = m.implementation?.instructions?.toList() ?: return@firstOrNull false
                    if (mInsns.size > 14) return@firstOrNull false
                    val igets = mInsns
                        .filter { it.opcode == Opcode.IGET_OBJECT }
                        .map { (it as ReferenceInstruction).reference as FieldReference }
                    val attachStr = igets.firstOrNull { it.definingClass == attachDesc && it.type == "Ljava/lang/String;" }
                    val msgStr = igets.firstOrNull { it.definingClass == msgDesc && it.type == "Ljava/lang/String;" }
                    val readsAttach = igets.any { it.definingClass == msgDesc && it.name == msgAttachField }
                    readsAttach && attachStr != null && msgStr != null &&
                        attachStr.name != msgAttachTitleField && attachStr.name != msgAttachThumbField
                }?.let { q2Method ->
                    msgRichHrefMethod = q2Method.name
                    val q2Insns = q2Method.implementation!!.instructions.toList()
                    msgAttachHrefField = q2Insns
                        .filter { it.opcode == Opcode.IGET_OBJECT }
                        .map { (it as ReferenceInstruction).reference as FieldReference }
                        .firstOrNull { it.definingClass == attachDesc && it.type == "Ljava/lang/String;" }
                        ?.name.orEmpty()
                    msgHrefField = q2Insns
                        .filter { it.opcode == Opcode.IGET_OBJECT }
                        .map { (it as ReferenceInstruction).reference as FieldReference }
                        .firstOrNull { it.definingClass == msgDesc && it.type == "Ljava/lang/String;" }
                        ?.name.orEmpty()
                }

                msgAltThumbMethod = msgClass.methods.firstOrNull { m ->
                    if (m.returnType != "Ljava/lang/String;" || m.parameterTypes.isNotEmpty()) return@firstOrNull false
                    val mInsns = m.implementation?.instructions?.toList() ?: return@firstOrNull false
                    val readsAttach = mInsns.any {
                        it.opcode == Opcode.IGET_OBJECT &&
                            ((it as ReferenceInstruction).reference as FieldReference).let { fr ->
                                fr.definingClass == msgDesc && fr.name == msgAttachField
                            }
                    }
                    val hasInstanceOf = mInsns.any { it.opcode == Opcode.INSTANCE_OF }
                    val hasTag = mInsns.any {
                        (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                            ((it as ReferenceInstruction).reference as StringReference).string == "h04"
                    }
                    readsAttach && hasInstanceOf && hasTag
                }?.name.orEmpty()

                msgMediaSizeMethod = msgClass.methods.firstOrNull { m ->
                    if (m.returnType != "J" || m.parameterTypes.isNotEmpty()) return@firstOrNull false
                    val impl = m.implementation ?: return@firstOrNull false
                    if (impl.tryBlocks.isEmpty()) return@firstOrNull false
                    val mInsns = impl.instructions.toList()
                    val readsAttach = mInsns.any {
                        it.opcode == Opcode.IGET_OBJECT &&
                            ((it as ReferenceInstruction).reference as FieldReference).let { fr ->
                                fr.definingClass == msgDesc && fr.name == msgAttachField
                            }
                    }
                    val instanceOfCount = mInsns.count { it.opcode == Opcode.INSTANCE_OF }
                    readsAttach && instanceOfCount >= 2
                }?.name.orEmpty()

                msgClass.methods.firstOrNull { m ->
                    if (m.returnType != "Z" || m.parameterTypes.isNotEmpty()) return@firstOrNull false
                    val mInsns = m.implementation?.instructions?.toList() ?: return@firstOrNull false
                    mInsns.size <= 16 && mInsns.any { insn ->
                        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                            ((insn as ReferenceInstruction).reference as StringReference).string == "recommened.link"
                    }
                }?.implementation?.instructions?.let { v4Insns ->
                    msgAttachActionField = v4Insns
                        .filter { it.opcode == Opcode.IGET_OBJECT }
                        .map { (it as ReferenceInstruction).reference as FieldReference }
                        .firstOrNull { it.definingClass == attachDesc && it.type == "Ljava/lang/String;" }
                        ?.name.orEmpty()
                }

                val attachClass = mutableClassDefBy(attachDesc)
                attachClass.methods.firstOrNull { m ->
                    m.returnType == "Ljava/lang/String;" && m.parameterTypes.isEmpty() &&
                        m.implementation?.instructions?.any { insn ->
                            (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                                ((insn as ReferenceInstruction).reference as StringReference).string == "hd"
                        } == true
                }?.implementation?.instructions?.let { fInsns ->
                    msgAttachParamsField = fInsns
                        .filter { it.opcode == Opcode.IGET_OBJECT }
                        .map { (it as ReferenceInstruction).reference as FieldReference }
                        .firstOrNull { it.definingClass == attachDesc && it.type == "Ljava/lang/String;" }
                        ?.name.orEmpty()
                }

                val knownAttachStrFields = setOf(
                    msgAttachTitleField,
                    msgAttachHrefField,
                    msgAttachThumbField,
                    msgAttachActionField,
                    msgAttachParamsField,
                )
                msgAttachDescField = attachClass.instanceFields
                    .firstOrNull { it.type == "Ljava/lang/String;" && it.name !in knownAttachStrFields }
                    ?.name.orEmpty()
            }
        }

        // ---- Bake resolved obfuscated symbol names into ChatPreview ----
        val helper = mutableClassDefBy(CHAT_PREVIEW)
        fun bake(methodName: String, value: String) {
            helper.methods.single { it.name == methodName }.replaceInstructions(
                0,
                """
                    const-string v0, "$value"
                    return-object v0
                """.trimIndent(),
            )
        }

        bake("popoverFieldName", popoverField)
        bake("highlightFieldName", highlightField)
        bake("rootFieldName", rootField)
        bake("bindingFieldName", bindingField)
        bake("scrimFieldName", scrimField)
        bake("itemFieldName", itemField)
        bake("itemIdMethodName", itemIdMethod)
        bake("itemProfileFieldName", itemProfileField)
        bake("childManagerMethodName", childManagerMethod.name)
        bake("childManagerFieldName", childManagerField)
        bake("viewManagerShowMethodName", viewManagerShowMethod.name)
        bake("viewManagerDestroyChildrenMethodName", viewManagerDestroyChildrenMethod.name)
        bake("activityViewManagerFieldName", activityViewManagerField)
        bake("viewManagerTagFieldName", viewManagerTagField)
        bake("viewManagerShowClassMethodName", viewManagerShowClassRef.name)
        bake("avatarSlotsFieldName", avatarSlotsField)
        bake("z2dBitmapFieldName", z2dBitmapField)
        bake("z2dDrawableFieldName", z2dDrawableField)
        bake("avatarDefaultDrawableFieldName", avatarDefaultDrawableField)
        bake("avatarSlotCountFieldName", avatarSlotCountField)
        bake("convTitleFieldName", convTitleField)
        bake("convAvatarFieldName", convAvatarField)
        bake("profileAvatarFieldName", profileAvatarField)
        bake("convGroupMethodName", convGroupMethod.name)
        bake("groupAvatarFieldName", groupAvatarField)
        bake("chatViewClassName", descriptorToBinaryName(CHAT_VIEW))
        bake("chatBundleClassName", chatBundleClass)
        bake("chatBundleBuildMethodName", chatBundleBuildMethod)
        bake("chatBundleSetProfileMethodName", chatBundleSetProfileMethod)
        bake("chatActionBarFieldName", chatActionBarField)
        bake("chatInputBarFieldName", chatInputBarField)
        bake("chatComposePanelFieldName", chatComposePanelField)
        bake("chatEditTextFieldName", chatEditTextField)
        bake("chatViewPresenterFieldName", chatViewPresenterField.name)
        bake("chatHolderFieldName", chatHolderField)
        bake("holderDrawerFieldName", holderDrawerField)
        bake("holderRightDrawerFieldName", holderRightDrawerField)
        bake("holderFrameFieldName", holderFrameField)
        bake("holderListFieldName", holderListField)
        bake("frameActionBarFieldName", frameActionBarField)
        bake("frameInputBarFieldName", frameInputBarField)
        bake("setEnableSwipeMethodName", setEnableSwipeMethod)
        bake("setMultiSelectMethodName", setMultiSelectMethod)
        bake("swipeListenerChatFieldName", swipeListenerChatField)
        bake("presenterViewFieldName", presenterViewField)
        bake("presenterConvHolderFieldName", presenterConvHolderField)
        bake("convHolderActiveFieldName", convHolderActiveField)
        bake("presenterDecryptE2eeMethodName", e2eeInitMethodName)
        bake("repoClassName", repoClassName)
        bake("repoCompanionFieldName", repoCompanionField)
        bake("repoGetterMethodName", repoGetterMethod)
        bake("cacheLookupMethodName", cacheLookupMethod)
        bake("repoLoadRecentMethodName", repoLoadRecentMethod)
        bake("cacheListFieldName", cacheListField)
        bake("msgTextFieldName", msgTextField)
        bake("msgSenderFieldName", msgSenderField)
        bake("msgTimeFieldName", msgTimeField)
        bake("msgDisplayMethodName", msgDisplayMethod)
        bake("msgTypeFieldName", msgTypeField)
        bake("msgAttachFieldName", msgAttachField)
        bake("msgAttachTitleFieldName", msgAttachTitleField)
        bake("msgLocalPathFieldName", msgLocalPathField)
        bake("msgThumbFieldName", msgThumbField)
        bake("msgHrefFieldName", msgHrefField)
        bake("msgAttachThumbFieldName", msgAttachThumbField)
        bake("msgAttachHrefFieldName", msgAttachHrefField)
        bake("msgAttachDescFieldName", msgAttachDescField)
        bake("msgAttachActionFieldName", msgAttachActionField)
        bake("msgAttachParamsFieldName", msgAttachParamsField)
        bake("msgThumbPathMethodName", msgThumbPathMethod)
        bake("msgAltThumbMethodName", msgAltThumbMethod)
        bake("msgRichThumbMethodName", msgRichThumbMethod)
        bake("msgRichHrefMethodName", msgRichHrefMethod)
        bake("msgMediaSizeMethodName", msgMediaSizeMethod)

        // ---- Apply Hooks ----

        // 1. ConversationContextMenuView enter / exit / destroy hooks
        enterMethod.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $CHAT_PREVIEW->onShowPreview(Ljava/lang/Object;Z)Z
                move-result v0
                if-eqz v0, :default_enter
                return-void
                :default_enter
                nop
            """.trimIndent(),
        )

        exitMethod.addInstructions(
            0,
            """
                invoke-static {p0}, $CHAT_PREVIEW->onDismissPreview(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        val mutableMenuClass = mutableClassDefBy(CONTEXT_MENU_VIEW)
        val destroyMethod = mutableMenuClass.methods.firstOrNull { m ->
            m.returnType == "V" &&
                m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.firstOrNull()?.let { first ->
                    first.opcode == Opcode.INVOKE_SUPER &&
                        ((first as ReferenceInstruction).reference as MethodReference).definingClass ==
                        COMMON_ZALOVIEW &&
                        ((first as ReferenceInstruction).reference as MethodReference).name == m.name
                } == true
        }
        destroyMethod?.addInstructions(
            0,
            """
                invoke-static {p0}, $CHAT_PREVIEW->onDestroyPreview(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        // 2. ChatView onViewCreated (hide action bar, input bar, compose panel; lock drawer).
        // Inject immediately after super.onViewCreated because D8/R8 reuses p0/p1 registers
        // for local Flow variables before return-void, which triggers ART VerifyError.
        val afterSuperIndex = viewCreatedInsns.indexOfFirst {
            it.opcode == Opcode.INVOKE_SUPER || it.opcode == Opcode.INVOKE_SUPER_RANGE
        }.let { idx -> if (idx >= 0) idx + 1 else 0 }
        chatViewCreatedMethod.addInstructions(
            afterSuperIndex,
            "invoke-static {p0, p1}, $CHAT_PREVIEW->onPreviewChatViewCreated(Ljava/lang/Object;Landroid/view/View;)V",
        )

        // 3. ChatView onResume (skip seen flush, friend-req seen, window/system bar/camera/focus/permission side-effects)
        check(chatResumeMethod.implementation!!.registerCount >= 3)
        chatResumeMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                invoke-static {v0}, $CHAT_PREVIEW->isPreviewChat(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :aqua_preview_normal_resume
                invoke-super {v0}, $COMMON_ZALOVIEW->${chatResumeMethod.name}()V
                invoke-virtual {v0}, $CHAT_VIEW->${chatScrollReadyMethod.name}()V
                invoke-static {v0}, $CHAT_PREVIEW->onPreviewChatResumed(Ljava/lang/Object;)V
                return-void
                :aqua_preview_normal_resume
                nop
            """.trimIndent(),
        )

        // 4. ChatView onDestroy (clear preview state & restore active conversation flag)
        val chatDestroyReturns = chatDestroyMethod.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
        check(chatDestroyReturns.isNotEmpty())
        chatDestroyReturns.asReversed().forEach { index ->
            chatDestroyMethod.addInstructions(
                index,
                """
                    move-object/from16 v0, p0
                    invoke-static {v0}, $CHAT_PREVIEW->onPreviewChatDestroyed(Ljava/lang/Object;)V
                """.trimIndent(),
            )
        }

        // 5. Guard ChatView UI/window/focus/keyboard/back/finish side effects when in preview mode
        fun ensureFreeV0(method: MutableMethod) {
            val impl = method.implementation!!
            val paramRegs = method.parameters.sumOf { p ->
                val t = p.type
                if (t == "J" || t == "D") 2 else 1
            } + if ((method.accessFlags and AccessFlags.STATIC.value) != 0) 0 else 1
            if (impl.registerCount <= paramRegs) {
                MutableMethod::class.java
                    .getMethod("addRegistersBeforeParameters\$morphe_patcher", Int::class.javaPrimitiveType)
                    .invoke(method, 1)
            }
        }

        fun guardVoidIfPreviewChat(method: MutableMethod) {
            ensureFreeV0(method)
            method.addInstructions(
                0,
                """
                    move-object/from16 v0, p0
                    invoke-static {v0}, $CHAT_PREVIEW->isPreviewChat(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :aqua_not_preview
                    return-void
                    :aqua_not_preview
                    nop
                """.trimIndent(),
            )
        }
        guardVoidIfPreviewChat(chatNavigateBackMethod)
        guardVoidIfPreviewChat(chatWindowResetMethod)
        guardVoidIfPreviewChat(chatComposeSwitchFullMethod)
        guardVoidIfPreviewChat(chatComposeSwitchMethod)
        guardVoidIfPreviewChat(chatFocusInputMethod)
        guardVoidIfPreviewChat(chatShowKeyboardMethod)

        ensureFreeV0(chatBackInterceptorMethod)
        chatBackInterceptorMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                invoke-static {v0}, $CHAT_PREVIEW->isPreviewChat(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :aqua_normal_back_intercept
                const/4 v0, 0x0
                return v0
                :aqua_normal_back_intercept
                nop
            """.trimIndent(),
        )

        // 6. Strict Read-Only Privacy Guards
        // 6a. TouchListView.dispatchDraw(Canvas): skip seen/unread side effects & delegate directly to super.dispatchDraw
        dispatchDrawMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                iget-object v1, v0, $TOUCH_LIST_VIEW->${touchListenerField.name}:${touchListenerField.type}
                invoke-static {v1}, $CHAT_PREVIEW->isPreviewSwipeListener(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :aqua_normal_dispatch_draw
                move-object/from16 v1, p1
                invoke-super {v0, v1}, $dispatchDrawSuperRef
                return-void
                :aqua_normal_dispatch_draw
                nop
            """.trimIndent(),
        )

        // 6b. ChatPresenter unread clearing & jump-to-unread reset (c1() & X1())
        fun guardVoidIfPreviewPresenter(method: MutableMethod) {
            ensureFreeV0(method)
            method.addInstructions(
                0,
                """
                    move-object/from16 v0, p0
                    invoke-static {v0}, $CHAT_PREVIEW->isPreviewPresenter(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :aqua_not_preview_presenter
                    return-void
                    :aqua_not_preview_presenter
                    nop
                """.trimIndent(),
            )
        }
        guardVoidIfPreviewPresenter(presenterClearUnreadMethod)
        guardVoidIfPreviewPresenter(presenterFlushUnreadMethod)

        // 6c. Seen queue flusher Lqmn.a(String)
        seenQueueFlushMethod.addInstructions(
            0,
            """
                invoke-static {}, $CHAT_PREVIEW->hasActivePreview()Z
                move-result v0
                if-eqz v0, :aqua_normal_seen_queue
                return-void
                :aqua_normal_seen_queue
                nop
            """.trimIndent(),
        )

        // 6d. Network seen ACK packet sender (Lj4w;->e) — always block seen ACKs during preview
        check(PreviewSeenAckFingerprint.matchAll(1..1).size == 1)
        val seenAck = PreviewSeenAckFingerprint.method
        val callbackType = seenAck.parameters.last().type
        val callback = mutableClassDefBy(callbackType).methods.single {
            it.parameterTypes == listOf("Ljava/lang/Object;") && it.returnType == "V" &&
                (it.accessFlags and AccessFlags.PUBLIC.value) != 0
        }
        check(seenAck.implementation!!.registerCount >= 8)
        val ackStart = seenAck.implementation!!.instructions.first()
        seenAck.addInstructions(
            0,
            """
                if-eqz p2, :aqua_preview_ack_done
                invoke-static {}, $CHAT_PREVIEW->hasActivePreview()Z
                move-result v0
                if-eqz v0, :aqua_preview_ack_done
                const/16 v0, 0x6b
                if-eq p3, v0, :aqua_preview_seen_drop
                const/16 v0, 0xcb
                if-ne p3, v0, :aqua_preview_delivery
                :aqua_preview_seen_drop
                if-eqz p5, :aqua_preview_seen_ret
                new-instance v0, Lorg/json/JSONObject;
                invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V
                invoke-virtual {p5, v0}, $callbackType->${callback.name}(Ljava/lang/Object;)V
                :aqua_preview_seen_ret
                return-void
                :aqua_preview_delivery
                const/16 p2, 0x0
            """.trimIndent(),
            ExternalLabel("aqua_preview_ack_done", ackStart),
        )

        // 6e. Block Llcq.h() system-bar / Activity window mutations from inside PreviewChatHostLayout
        ensureFreeV0(sysUiApplyMethod)
        sysUiApplyMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, $sysUiHelperDesc->$sysUiViewField:Landroid/view/View;
                invoke-static {v0}, $CHAT_PREVIEW->isInsidePreviewHost(Landroid/view/View;)Z
                move-result v0
                if-eqz v0, :aqua_normal_sysui
                return-void
                :aqua_normal_sysui
                nop
            """.trimIndent(),
        )

        // 7. Interactive Viewer & Navigation Routing from Preview ChatView
        // 7a. BaseZaloActivity.onExpanded(I)V: unwrap preview ChatView so ImageViewer pushes onto ZaloActivity.A
        val expandedLookupIdx = onExpandedInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ((insn as ReferenceInstruction).reference as MethodReference).let { mr ->
                    mr.returnType == zaloViewBaseDesc && mr.parameterTypes.isEmpty()
                }
        }
        check(expandedLookupIdx >= 0 && expandedLookupIdx + 1 < onExpandedInsns.size) {
            "Could not locate Lq4d.g() in BaseZaloActivity.onExpanded(I)V"
        }
        val expandedMove = onExpandedInsns[expandedLookupIdx + 1]
        check(expandedMove.opcode == Opcode.MOVE_RESULT_OBJECT)
        val expandedReg = (expandedMove as OneRegisterInstruction).registerA
        val expandedUnwrapCall = if (expandedReg <= 15) {
            "invoke-static {v$expandedReg}, $CHAT_PREVIEW->unwrapNonPreviewChat(Ljava/lang/Object;)Ljava/lang/Object;"
        } else {
            "invoke-static/range {v$expandedReg .. v$expandedReg}, $CHAT_PREVIEW->unwrapNonPreviewChat(Ljava/lang/Object;)Ljava/lang/Object;"
        }
        onExpandedMethod.addInstructions(
            expandedLookupIdx + 2,
            """
                $expandedUnwrapCall
                move-result-object v$expandedReg
                check-cast v$expandedReg, $zaloViewBaseDesc
            """.trimIndent(),
        )

        // 7b. ChatView.ye(I, I, Bundle, Class)V: push files/links/profiles/galleries onto ZaloActivity.A
        ensureFreeV0(chatPushViewMethod)
        chatPushViewMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                invoke-static {v0}, $CHAT_PREVIEW->isPreviewChat(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :aqua_normal_chat_push
                invoke-static/range {p0 .. p4}, $CHAT_PREVIEW->pushOnActivityViewManager(Ljava/lang/Object;IILandroid/os/Bundle;Ljava/lang/Class;)V
                return-void
                :aqua_normal_chat_push
                nop
            """.trimIndent(),
        )

        // 7c. ZaloViewManager R0 & S0: catch any other T5()/W4() class-pushes from inside the preview card
        ensureFreeV0(viewManagerShowClassMethod)
        viewManagerShowClassMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                invoke-static {v0}, $CHAT_PREVIEW->isPreviewHostViewManager(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :aqua_normal_vm_r0
                invoke-static/range {p0 .. p6}, $CHAT_PREVIEW->redirectViewManagerPush(Ljava/lang/Object;Ljava/lang/Class;Landroid/os/Bundle;ILjava/lang/String;IZ)V
                return-void
                :aqua_normal_vm_r0
                nop
            """.trimIndent(),
        )

        ensureFreeV0(viewManagerShowClassSimpleMethod)
        viewManagerShowClassSimpleMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                invoke-static {v0}, $CHAT_PREVIEW->isPreviewHostViewManager(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :aqua_normal_vm_s0
                invoke-static/range {p0 .. p4}, $CHAT_PREVIEW->redirectViewManagerPushSimple(Ljava/lang/Object;Ljava/lang/Class;Landroid/os/Bundle;IZ)V
                return-void
                :aqua_normal_vm_s0
                nop
            """.trimIndent(),
        )

        attachAquaSettings("attachChatPreview")
    }
}
