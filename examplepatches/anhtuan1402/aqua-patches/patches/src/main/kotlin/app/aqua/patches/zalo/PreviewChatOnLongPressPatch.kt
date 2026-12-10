package app.aqua.patches.zalo

import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val CONTEXT_MENU_VIEW =
    "Lcom/zing/zalo/ui/chat/contextmenu/ConversationContextMenuView;"
private const val POPOVER_VIEW =
    "Lcom/zing/zalo/zdesign/component/popover/PopoverView;"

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

        // Resolve item model field (e.g. E1: Lxeq;) & its ownerId getter method (e.g. e()String).
        val bindAbstract = menuClass.methods.first {
            (it.accessFlags and AccessFlags.ABSTRACT.value) != 0 &&
                it.returnType == "V" &&
                it.parameterTypes.size == 2 &&
                it.parameterTypes[0].toString() == "Landroid/view/View;"
        }
        val itemType = bindAbstract.parameterTypes[1].toString()
        val itemField = menuClass.instanceFields.single { it.type == itemType }.name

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

        // Resolve optional read-only message repository + ChatContent fields (best-effort; falls back cleanly).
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
        ChatContentToStringFingerprint.matchOrNull()?.let { msgMatch ->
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

            // Display-text getter b2(Z)String: wraps type-specific text selection in a single try/catch
            // and starts with TextUtils.isEmpty(...) on the caption. Returns the human-readable text
            // for text messages (null for stickers/photos/files whose msg field is raw JSON).
            msgDisplayMethod = msgMatch.classDef.methods.firstOrNull { m ->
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
            }?.name.orEmpty()
        }

        // Bake resolved obfuscated symbol names into ChatPreview.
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

        // Hook enter animation: if ChatPreview renders the Peek & Pop preview, skip default enter.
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

        // Hook exit animation: clear backdrop blur and fade out preview card alongside PopoverView.
        exitMethod.addInstructions(
            0,
            """
                invoke-static {p0}, $CHAT_PREVIEW->onDismissPreview(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        // Hook CommonZaloview destroy method on ConversationContextMenuView (e.g. E5()V) for guaranteed blur cleanup.
        val mutableMenuClass = mutableClassDefBy(CONTEXT_MENU_VIEW)
        val destroyMethod = mutableMenuClass.methods.firstOrNull { m ->
            m.returnType == "V" &&
                m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.firstOrNull()?.let { first ->
                    first.opcode == Opcode.INVOKE_SUPER &&
                        ((first as ReferenceInstruction).reference as MethodReference).definingClass ==
                        "Lcom/zing/zalo/ui/zviews/CommonZaloview;" &&
                        ((first as ReferenceInstruction).reference as MethodReference).name == m.name
                } == true
        }
        destroyMethod?.addInstructions(
            0,
            """
                invoke-static {p0}, $CHAT_PREVIEW->onDestroyPreview(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        attachAquaSettings("attachChatPreview")
    }
}
