package app.bin0culars.patches.reddit.misc.chatbubbles

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsString
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/ChatBubblesPatch;"
private const val QUICK_ACTION_TYPE = "Lcom/reddit/matrix/feature/chats/actions/QuickActionType;"
private const val QUICK_ACTION_PIN_TYPE = "Lcom/reddit/matrix/feature/chats/actions/QuickActionType\$Pin;"

private val EXTENSION_STRINGS = listOf(
    "bin0culars_chat_bubble_action" to "Open as bubble",
    "bin0culars_chat_bubble_allow" to "Choose All conversations can bubble, then tap Open as bubble again",
    "bin0culars_chat_bubble_notifications" to "Turn on Reddit notifications to use chat bubbles",
    "bin0culars_chat_bubble_failed" to "Couldn't open this chat as a bubble",
    "bin0culars_chat_bubble_title" to "Reddit chat",
    "bin0culars_chat_bubble_channel" to "Chat bubbles",
)

private fun addPinConstructor() {
    val pinClassDef = classDefByOrNull(QUICK_ACTION_PIN_TYPE)
        ?: throw PatchException("Could not find $QUICK_ACTION_PIN_TYPE")
    val hasNoArgCtor = pinClassDef.methods.any { method ->
        method.name == "<init>" &&
            method.returnType == "V" &&
            method.parameterTypes.isEmpty()
    }
    if (hasNoArgCtor) {
        return
    }

    val mutablePinClass = mutableClassDefBy(pinClassDef)
    ImmutableMethod(
        mutablePinClass.type,
        "<init>",
        emptyList(),
        "V",
        AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
        null,
        null,
        MutableMethodImplementation(1),
    ).toMutable().apply {
        addInstructions(
            0,
            """
                invoke-direct { p0 }, Ljava/lang/Object;-><init>()V
                return-void
            """.trimIndent(),
        )
    }.also(mutablePinClass.methods::add)
}

private fun hookSheetInit() {
    val sheetInit = ChatQuickActionsSheetInitFingerprint.method
    val actionsField = sheetInit.instructions
        .lastOrNull { inst ->
            inst.opcode == Opcode.IPUT_OBJECT &&
                ((inst as? ReferenceInstruction)?.reference as? FieldReference)?.type ==
                "Ljava/util/ArrayList;"
        }
        ?.let { (it as ReferenceInstruction).reference as FieldReference }
        ?: throw PatchException("Could not find ArrayList field in ${sheetInit.definingClass}.<init>")

    val returnIndex = sheetInit.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (returnIndex == -1) {
        throw PatchException("Could not find RETURN_VOID in ${sheetInit.definingClass}.<init>")
    }

    val fieldSmali = "${actionsField.definingClass}->${actionsField.name}:${actionsField.type}"
    sheetInit.addInstructions(
        returnIndex,
        """
            iget-object v0, p0, $fieldSmali
            invoke-static { v0 }, $EXTENSION_CLASS->addBubbleAction(Ljava/util/ArrayList;)Ljava/util/ArrayList;
            move-result-object v0
            iput-object v0, p0, $fieldSmali
        """.trimIndent(),
    )
}

private fun hookLabel() {
    val labelMethod = ChatQuickActionLabelFingerprint.method
    labelMethod.addInstructionsWithLabels(
        0,
        """
            invoke-static { p0 }, $EXTENSION_CLASS->getActionLabel(Ljava/lang/Object;)Ljava/lang/String;
            move-result-object v0
            if-eqz v0, :bin0_label_original
            return-object v0
        """.trimIndent(),
        ExternalLabel("bin0_label_original", labelMethod.getInstruction(0)),
    )
}

private fun requireIconConstructor(iconType: String) {
    val iconClassDef = classDefByOrNull(iconType)
        ?: throw PatchException("Could not find icon class $iconType")
    val hasIconCtor = iconClassDef.methods.any { method ->
        method.name == "<init>" &&
            method.returnType == "V" &&
            method.parameterTypes.map { it.toString() } == listOf("J", "I", "Z")
    }
    if (!hasIconCtor) {
        throw PatchException("Could not find <init>(JIZ)V constructor on $iconType")
    }
}

private fun hookIcon() {
    val helperClass = mutableClassDefBy(ChatQuickActionLabelFingerprint.classDef)
    val iconMethod = helperClass.methods.singleOrNull { method ->
        val params = method.parameterTypes.map { it.toString() }
        (method.accessFlags and AccessFlags.STATIC.value) != 0 &&
            method.returnType.startsWith("L") &&
            method.returnType != "Ljava/lang/String;" &&
            params.size == 3 &&
            params[0] == QUICK_ACTION_TYPE &&
            params[1].startsWith("L") &&
            params[2] == "I"
    } ?: throw PatchException("Could not find unique action icon method on ${helperClass.type}")

    val iconType = iconMethod.returnType
    requireIconConstructor(iconType)

    val iconExternalId = resourceId(ResourceType.DRAWABLE, "icon_external").toInt()
    iconMethod.addInstructionsWithLabels(
        0,
        """
            invoke-static { p0 }, $EXTENSION_CLASS->isBubbleAction(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :bin0_icon_original
            new-instance v0, $iconType
            const-wide v1, 0x1400000014L
            const v3, 0x${Integer.toHexString(iconExternalId)}
            const/4 p2, 0x1
            invoke-direct { v0, v1, v2, v3, p2 }, $iconType-><init>(JIZ)V
            return-object v0
        """.trimIndent(),
        ExternalLabel("bin0_icon_original", iconMethod.getInstruction(0)),
    )
}

private fun hookQuickActionTap(method: MutableMethod) {
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static { p1, p2 }, $EXTENSION_CLASS->onQuickAction(Ljava/lang/String;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :bin0_tap_original
            return-void
        """.trimIndent(),
        ExternalLabel("bin0_tap_original", method.getInstruction(0)),
    )
}

@Suppress("unused")
val chatBubblesPatch =
    patch(
        name = "Chat bubbles",
        description = "Adds Open as bubble to the long-press menu of a chat, so the chat opens in a floating window over other apps. Needs bubbles allowed for Reddit in Android settings.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "chat_bubbles",
                    section = BinocularsModsSection.INBOX,
                    title = "Open chats as bubbles",
                    summary = "Long-press a chat in Inbox → Chats and tap Open as bubble to keep it in a floating window over other apps. The first time, choose All conversations can bubble in the Android page that opens.",
                    aiHint = "Floating chat heads, chat over other apps, pop out a chat",
                    default = true,
                ),
            )
            for ((name, value) in EXTENSION_STRINGS) {
                addBinocularsModsString(name, value)
            }

            addPinConstructor()
            hookSheetInit()
            hookLabel()
            hookIcon()
            hookQuickActionTap(ChatsScreenQuickActionFingerprint.method)
            hookQuickActionTap(UnreadChatsScreenQuickActionFingerprint.method)
            retargetBubbleActivity()
            hookChatScreenClose()
            addBubbleActivity()
            verifyDeepLinkModule()
        }
    }
