package app.aqua.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val REQUEST_PACKET_CLASS = "Lcom/zing/zalocore/connection/socket/RequestPacket;"
private const val ACTION_BAR_BUTTON_CLASS = "Lcom/zing/zalo/ui/chat/actionbar/ChatViewActionBarButton;"
private const val CHAT_VIEW_CLASS = "Lcom/zing/zalo/ui/chat/ChatView;"
private const val CONVERSATION_CLASS = "Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;"
private const val MY_CLOUD_UID = "204278670"

private object SeenAckFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        string("seen"),
        string("data"),
        fieldAccess(opcode = Opcode.IPUT_SHORT, definingClass = REQUEST_PACKET_CLASS, name = "g"),
        fieldAccess(opcode = Opcode.IPUT_BYTE, definingClass = REQUEST_PACKET_CLASS, name = "h"),
    ),
)

private object ChatDrawerButtonFingerprint : Fingerprint(
    definingClass = CHAT_VIEW_CLASS,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "zds_ic_list_1_line_24"),
        methodCall(definingClass = "Landroid/view/View;", name = "bringToFront"),
    ),
)

private fun String.toJavaClassName() = removePrefix("L").removeSuffix(";").replace('/', '.')

@Suppress("unused")
val hideReadReceiptsPatch = patch(
    name = "Hide read receipts",
    description = "Keep outgoing read receipts private while retaining delivery ACKs when enabled in Aqua Settings. " +
        "Adds a Mark as read button to the chat toolbar for sending a read receipt on demand; " +
        "the button can be hidden in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        check(SeenAckFingerprint.matchAll(1..1).size == 1)

        val seenAck = SeenAckFingerprint.method
        check(
            seenAck.parameters.size == 5 && seenAck.parameters.map { it.type }.take(4) ==
                listOf("Ljava/util/List;", "Z", "I", "I"),
        )
        val callbackType = seenAck.parameters.last().type
        val callback = mutableClassDefBy(callbackType).methods.single {
            it.parameterTypes == listOf("Ljava/lang/Object;") && it.returnType == "V" &&
                it.accessFlags and AccessFlags.PUBLIC.value != 0
        }
        check(seenAck.implementation!!.registerCount >= 8)
        val ackStart = seenAck.implementation!!.instructions.first()
        seenAck.addInstructions(
            0,
            """
                if-eqz p2, :aqua_original_ack
                invoke-static {}, $MARK_AS_READ->isSeenBypass()Z
                move-result v0
                if-nez v0, :aqua_original_ack
                invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
                move-result-object v0
                invoke-static {v0}, $CHAT_OPTIONS->isReadReceiptsHidden(Landroid/content/Context;)Z
                move-result v0
                if-eqz v0, :aqua_original_ack
                const/16 v0, 0x6b
                if-eq p3, v0, :aqua_finish_seen
                const/16 v0, 0xcb
                if-ne p3, v0, :aqua_delivery_ack
                :aqua_finish_seen
                if-eqz p5, :aqua_seen_done
                new-instance v0, Lorg/json/JSONObject;
                invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V
                invoke-virtual {p5, v0}, $callbackType->${callback.name}(Ljava/lang/Object;)V
                :aqua_seen_done
                return-void
                :aqua_delivery_ack
                const/16 p2, 0x0
            """.trimIndent(),
            ExternalLabel("aqua_original_ack", ackStart),
        )

        attachAquaSettings("attachReadReceipts")

        check(ChatDrawerButtonFingerprint.matchAll(1..1).size == 1)
        val drawerRefresh = ChatDrawerButtonFingerprint.method
        check(drawerRefresh.implementation!!.registerCount >= 1)
        val returns = drawerRefresh.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        check(returns.isNotEmpty())
        returns.asReversed().forEach { index ->
            drawerRefresh.addInstructions(index, "invoke-static {p0}, $MARK_AS_READ->attach(Ljava/lang/Object;)V")
        }

        // Resolve obfuscated reflection symbols for MarkAsRead dynamically.
        val chatViewReads = drawerRefresh.implementation!!.instructions
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .filter { it.definingClass == CHAT_VIEW_CLASS }
        val drawerField = chatViewReads
            .filter { it.type == ACTION_BAR_BUTTON_CLASS }
            .map { it.name }.distinct().single()
        val presenterField = chatViewReads
            .filter {
                it.type != ACTION_BAR_BUTTON_CLASS &&
                    !it.type.startsWith("Landroid/") && !it.type.startsWith("Ljava/")
            }
            .distinctBy { it.name }.single()

        val presenterClass = classDefBy(presenterField.type)
        val convIdMethod = presenterClass.methods.single { method ->
            method.parameterTypes.isEmpty() && method.returnType == "Ljava/lang/String;" &&
                method.implementation?.instructions?.let { insns ->
                    val list = insns.toList()
                    list.size <= 10 &&
                        list.any {
                            it.opcode == Opcode.IGET_OBJECT &&
                                (it as ReferenceInstruction).reference.toString() == "$CONVERSATION_CLASS->b:Ljava/lang/String;"
                        } && list.none {
                            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == CONVERSATION_CLASS
                        }
                } == true
        }
        val chatFieldType = convIdMethod.implementation!!.instructions
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .first { it.definingClass == presenterClass.type }.type
        val chatMethod = presenterClass.methods.single {
            it.parameterTypes.isEmpty() && it.returnType == chatFieldType
        }
        val messagesMethod = classDefBy(chatFieldType).methods.single { method ->
            method.parameterTypes.isEmpty() && method.returnType == "Ljava/util/List;" &&
                method.implementation?.instructions?.any { it.opcode == Opcode.MONITOR_ENTER } == true
        }
        val isGroupMethod = presenterClass.methods.single { method ->
            method.parameterTypes.isEmpty() && method.returnType == "Z" &&
                method.implementation?.instructions?.any {
                    it.opcode == Opcode.SGET_OBJECT &&
                        ((it as ReferenceInstruction).reference as FieldReference).name == "GROUP"
                } == true
        }

        val cloudCheckerRefs = mutableSetOf<String>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.returnType == "Z" &&
                    method.parameterTypes == listOf("Ljava/lang/String;") &&
                    method.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == MY_CLOUD_UID
                    } == true
                ) {
                    cloudCheckerRefs += "${classDef.type}->${method.name}(Ljava/lang/String;)Z"
                }
            }
        }
        val isCloudMethod = presenterClass.methods.single { method ->
            method.parameterTypes.isEmpty() && method.returnType == "Z" &&
                method.implementation?.instructions?.any {
                    it.opcode == Opcode.INVOKE_STATIC &&
                        (it as ReferenceInstruction).reference.toString() in cloudCheckerRefs
                } == true
        }

        val seenAckRef = "${seenAck.definingClass}->${seenAck.name}(${seenAck.parameterTypes.joinToString("")})${seenAck.returnType}"
        val ackManagerMatches = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (method.returnType == "V" &&
                    method.parameterTypes == listOf("Ljava/util/ArrayList;", "Z") &&
                    method.implementation?.instructions?.any {
                        (it as? ReferenceInstruction)?.reference?.toString() == seenAckRef
                    } == true
                ) {
                    ackManagerMatches += classDef to method
                }
            }
        }
        val (ackManagerClass, ackManagerSend) = ackManagerMatches.single()
        val ackManagerSingleton = ackManagerClass.methods.single {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.isEmpty() &&
                it.returnType == ackManagerClass.type
        }
        val ackItemType = ackManagerSend.implementation!!.instructions
            .filter { it.opcode == Opcode.CHECK_CAST }
            .map { (it as ReferenceInstruction).reference.toString() }
            .distinct()
            .filter { !it.startsWith("Ljava/") && !it.startsWith("Landroid/") && !it.startsWith("[") }
            .single { candidate ->
                val cls = classDefBy(candidate)
                val fields = cls.instanceFields.associate { it.name to it.type }
                fields["a"] == "I" && fields["b"] == "J" && fields["c"] == "J"
            }
        val ackManagerQueue = ackManagerClass.methods.single { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes == listOf("Ljava/util/ArrayList;") &&
                method.returnType == "V" &&
                method.implementation?.instructions?.any {
                    it.opcode == Opcode.CHECK_CAST &&
                        (it as ReferenceInstruction).reference.toString() == ackItemType
                } == true &&
                method.implementation?.instructions?.any {
                    it.opcode == Opcode.IPUT &&
                        (it as ReferenceInstruction).reference.toString() == "$ackItemType->a:I"
                } == true
        }
        val ackItemClass = classDefBy(ackItemType)
        val messageType = ackItemClass.methods
            .filter { it.name == "<init>" && it.parameterTypes.size == 1 }
            .map { it.parameterTypes.single().toString() }
            .single { !it.startsWith("Ljava/") && !it.startsWith("Landroid/") }
        val isOutgoingMethod = classDefBy(messageType).methods.single { method ->
            method.parameterTypes.isEmpty() && method.returnType == "Z" &&
                method.implementation?.instructions?.let { insns ->
                    val list = insns.toList()
                    list.size <= 12 &&
                        list.any {
                            it.opcode == Opcode.SGET_OBJECT &&
                                (it as ReferenceInstruction).reference.toString() == "Lcom/zing/zalocore/CoreUtility;->i:Ljava/lang/String;"
                        } && list.any {
                            (it as? ReferenceInstruction)?.reference?.toString() == "Ljava/lang/String;->equals(Ljava/lang/Object;)Z"
                        }
                } == true
        }

        val ackStoreType = ackManagerClass.methods
            .single { it.name == "<init>" && it.parameterTypes.size == 1 }
            .parameterTypes.single().toString()
        val ackStoreClass = classDefBy(ackStoreType)
        val ackStoreLookup = ackStoreClass.methods.single {
            it.parameterTypes == listOf("Ljava/lang/String;") && it.returnType == ackItemType
        }
        val directStoreSingleton = ackStoreClass.methods.singleOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.isEmpty() &&
                it.returnType == ackStoreType
        }
        val (ackStoreFactoryType, ackStoreFactoryMethod) = if (directStoreSingleton != null) {
            ackStoreType to directStoreSingleton.name
        } else {
            val companionType = ackStoreClass.staticFields.single { it.name == "Companion" }.type
            val factory = classDefBy(companionType).methods.single {
                AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == ackStoreType
            }
            companionType to factory.name
        }

        val markReadExecMatches = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (method.parameterTypes == listOf("Ljava/lang/Object;") &&
                    method.returnType == "V" &&
                    method.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "MarkAsReadConversation"
                    } == true
                ) {
                    markReadExecMatches += classDef to method
                }
            }
        }
        val (markReadUseCaseClass, markReadExecMethod) = markReadExecMatches.single()
        val markReadRequestType = markReadExecMethod.implementation!!.instructions
            .filter { it.opcode == Opcode.CHECK_CAST }
            .map { (it as ReferenceInstruction).reference.toString() }
            .distinct()
            .filter { !it.startsWith("Ljava/") && !it.startsWith("Landroid/") && !it.startsWith("[") }
            .single { candidate ->
                classDefBy(candidate).methods.any {
                    it.name == "<init>" && it.parameterTypes == listOf("Ljava/util/List;")
                }
            }
        val markReadFactoryMatches = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == markReadUseCaseClass.type
                ) {
                    markReadFactoryMatches += classDef to method
                }
            }
        }
        val (markReadFactoryClass, markReadFactoryMethod) = markReadFactoryMatches.single()

        val markAsRead = mutableClassDefBy(MARK_AS_READ)
        fun bakeString(stub: String, value: String) {
            val method = markAsRead.methods.single { it.name == stub && it.parameterTypes.isEmpty() }
            repeat(method.implementation!!.instructions.size) { method.implementation!!.removeInstruction(0) }
            method.addInstructions(0, "const-string v0, \"$value\"\nreturn-object v0")
        }
        bakeString("drawerField", drawerField)
        bakeString("presenterField", presenterField.name)
        bakeString("presenterIsCloudMethod", isCloudMethod.name)
        bakeString("presenterConvIdMethod", convIdMethod.name)
        bakeString("presenterIsGroupMethod", isGroupMethod.name)
        bakeString("presenterChatMethod", chatMethod.name)
        bakeString("chatMessagesMethod", messagesMethod.name)
        bakeString("ackManagerClass", ackManagerClass.type.toJavaClassName())
        bakeString("ackManagerSingletonMethod", ackManagerSingleton.name)
        bakeString("ackManagerQueueMethod", ackManagerQueue.name)
        bakeString("ackManagerSendMethod", ackManagerSend.name)
        bakeString("ackStoreFactoryClass", ackStoreFactoryType.toJavaClassName())
        bakeString("ackStoreFactoryMethod", ackStoreFactoryMethod)
        bakeString("ackStoreLookupMethod", ackStoreLookup.name)
        bakeString("messageClass", messageType.toJavaClassName())
        bakeString("messageIsOutgoingMethod", isOutgoingMethod.name)
        bakeString("ackItemClass", ackItemType.toJavaClassName())
        bakeString("markReadFactoryClass", markReadFactoryClass.type.toJavaClassName())
        bakeString("markReadFactoryMethod", markReadFactoryMethod.name)
        bakeString("markReadRequestClass", markReadRequestType.toJavaClassName())
        bakeString("markReadExecuteMethod", markReadExecMethod.name)
    }
}
