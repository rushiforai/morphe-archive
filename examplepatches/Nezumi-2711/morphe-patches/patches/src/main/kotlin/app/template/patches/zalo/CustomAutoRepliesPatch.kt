package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val REQUEST_BASE = "Lcom/zing/zalocore/connection/RequestBase;"
private const val REQUEST_PACKET = "Lcom/zing/zalocore/connection/socket/RequestPacket;"
private const val SETTING_MESSAGE_VIEW = "Lcom/zing/zalo/ui/settings/SettingMessageV2View;"

// Obfuscated 26.12.01 names, matched by class and name like MessageSendStateFingerprint; bridge() below and the
// filters here fail the patch when one of them changes.

/** fno.c(t0m): the queue every request goes through. */
private object RequestDispatchFingerprint : Fingerprint(
    definingClass = "Lfno;",
    name = "c",
    returnType = "V",
    parameters = listOf("Lt0m;"),
    filters = listOf(methodCall(definingClass = "Ljava/lang/Object;", name = "notifyAll")),
)

/** xn2.b(): "package table in use", called right before every read of a per-package limit. */
private object PackageTableFingerprint : Fingerprint(
    definingClass = "Lxn2;",
    name = "b",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(opcode(Opcode.SGET_BOOLEAN), opcode(Opcode.SGET_BOOLEAN), opcode(Opcode.RETURN)),
)

/** zq6.c(): "the list is full", shown before creating a template. */
private object ListFullFingerprint : Fingerprint(
    definingClass = "Lzq6;",
    name = "c",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(string("AUTO_REPLY_MAX_COUNT")),
)

/** lm0.onCheckedChanged: the switch of a template, which reads the active limit twice. */
private object ActiveLimitFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/widget/CompoundButton;", "Z"),
    filters = listOf(
        string("AUTO_REPLY_MAX_ACTIVE"),
        methodCall(returnType = "I", parameters = listOf("I", "Ljava/lang/String;", "Z")),
        opcode(Opcode.MOVE_RESULT),
        string("AUTO_REPLY_MAX_ACTIVE"),
        methodCall(returnType = "I", parameters = listOf("I", "Ljava/lang/String;", "Z")),
        opcode(Opcode.MOVE_RESULT),
    ),
)

private object MessageSettingsInflateFingerprint : Fingerprint(
    definingClass = SETTING_MESSAGE_VIEW,
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/widget/LinearLayout;", "Landroid/os/Bundle;"),
    filters = listOf(
        opcode(Opcode.MOVE_OBJECT_FROM16),
        methodCall(definingClass = "Landroid/view/LayoutInflater;", name = "inflate"),
        opcode(Opcode.SGET),
    ),
)

/** yyr.f: counts the unread messages of a stored batch; one of the account's own messages resets the chat to read. */
private object UnreadCountFingerprint : Fingerprint(
    definingClass = "Lyyr;",
    name = "f",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, definingClass = "Lh04;", name = "v3"),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, definingClass = "Lh04;", name = "r", location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
    ),
)

private val MEMBER = Regex("""(L[\w/$]+;)->([\w<>$]+)(?:\(([^)]*)\)|:)(\S+)""")

private fun bridge(name: String, locals: Int, body: String) = rewriteCheckedBridge(name, locals, body, AUTO_REPLY_BRIDGE)

/** [rewriteBridge], after checking that every Zalo member in [body] exists. */
internal fun rewriteCheckedBridge(name: String, locals: Int, body: String, bridge: String) {
    MEMBER.findAll(body).forEach { match ->
        val (owner, member, _, type) = match.destructured
        if (owner.startsWith("Ljava/") || owner.startsWith("Landroid/") || owner.startsWith("Lapp/template/")) return@forEach
        val classDef = checkNotNull(classDefByOrNull(owner)) { "Missing $owner" }
        val isMethod = match.value.contains('(')
        check(if (isMethod) classDef.methods.any {
            it.name == member && it.returnType == type && it.parameterTypes.joinToString("") == match.groupValues[3]
        } else classDef.fields.any { it.name == member && it.type == type }) { "Missing ${match.value}" }
    }
    rewriteBridge(name, locals, body, bridge)
}

@Suppress("unused")
val customAutoRepliesPatch = patch(
    name = "Custom auto replies",
    description = "Experimental. Create, edit and switch on any number of auto replies on a personal account, each with its " +
        "own text, receivers and hours. Replies are sent by this phone, only while it is online and Zalo is running in " +
        "the background. Zalo may treat frequent automatic messages as spam.",
    default = false,
) {
    category("Chat")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.CUSTOM_AUTO_REPLIES)

        bridge("packageId", 1, """
            invoke-static {}, Lcl20;->e()I
            move-result v0
            return v0
        """)
        bridge("lock", 1, """
            invoke-static {}, Lzq6;->k()Lhn0;
            move-result-object v0
            iget-object v0, v0, Lhn0;->b:Ljava/lang/Object;
            return-object v0
        """)
        bridge("templates", 1, """
            invoke-static {}, Lzq6;->k()Lhn0;
            move-result-object v0
            iget-object v0, v0, Lhn0;->e:Ljava/lang/Object;
            check-cast v0, Ljava/util/List;
            return-object v0
        """)
        bridge("template", 12, """
            check-cast p0, Lym0;
            new-instance v0, Lapp/template/extension/zalo/autoreply/AutoReplyRules${'$'}Template;
            iget-wide v1, p0, Lym0;->a:J
            iget-boolean v3, p0, Lym0;->c:Z
            iget-wide v4, p0, Lym0;->d:J
            iget-wide v6, p0, Lym0;->e:J
            iget-object v8, p0, Lym0;->g:Ljava/lang/String;
            iget-object v11, p0, Lym0;->h:Lxm0;
            iget-byte v9, v11, Lxm0;->a:B
            iget-object v10, v11, Lxm0;->b:Ljava/util/ArrayList;
            invoke-direct/range {v0 .. v10}, Lapp/template/extension/zalo/autoreply/AutoReplyRules${'$'}Template;-><init>(JZJJLjava/lang/String;BLjava/util/List;)V
            return-object v0
        """)
        bridge("version", 2, """
            invoke-static {}, Lzq6;->k()Lhn0;
            move-result-object v0
            iget-wide v0, v0, Lhn0;->a:J
            return-wide v0
        """)
        bridge("applyCreate", 0, """
            invoke-static/range {p0 .. p4}, Lzq6;->m(Lorg/json/JSONObject;JJ)V
            return-void
        """)
        bridge("applyUpdate", 0, """
            invoke-static/range {p0 .. p6}, Lzq6;->B(JLorg/json/JSONObject;JJ)V
            return-void
        """)
        bridge("applyDelete", 0, """
            invoke-static/range {p0 .. p5}, Lzq6;->d(JJJ)V
            return-void
        """)
        bridge("fetchFromServer", 3, """
            invoke-static {}, Lzq6;->k()Lhn0;
            move-result-object v0
            const-wide/16 v1, 0x0
            iput-wide v1, v0, Lhn0;->a:J
            const/4 v1, 0x1
            invoke-virtual {v0, v1}, Lhn0;->l(Z)V
            return-void
        """)
        bridge("succeed", 1, """
            check-cast p0, $REQUEST_BASE
            iget-object v0, p0, $REQUEST_BASE->R:Lg2m;
            invoke-interface {v0, p1}, Lg2m;->i(Lorg/json/JSONObject;)V
            return-void
        """)
        bridge("isFriend", 2, """
            invoke-static {}, Lavj;->O0()Ln2w;
            move-result-object v0
            const/4 v1, 0x1
            invoke-virtual {v0, p0, v1}, Ln2w;->r(Ljava/lang/String;Z)Z
            move-result v0
            return v0
        """)
        bridge("now", 2, """
            invoke-static {}, Lhqq;->a()Ljqq;
            move-result-object v0
            invoke-virtual {v0}, Ljqq;->a()J
            move-result-wide v0
            return-wide v0
        """)
        bridge("source", 1, """
            check-cast p0, Lh04;
            iget-object v0, p0, Lh04;->R2:Ljava/lang/String;
            return-object v0
        """)
        bridge("thread", 1, """
            check-cast p0, Lh04;
            iget-object v0, p0, Lh04;->b:Lcom/zing/zalo/data/entity/chat/message/MessageId;
            iget-object v0, v0, Lcom/zing/zalo/data/entity/chat/message/MessageId;->c:Ljava/lang/String;
            return-object v0
        """)
        bridge("sender", 1, """
            check-cast p0, Lh04;
            iget-object v0, p0, Lh04;->c:Ljava/lang/String;
            return-object v0
        """)
        bridge("isMine", 1, """
            check-cast p0, Lh04;
            iget-boolean v0, p0, Lh04;->r:Z
            return v0
        """)
        bridge("type", 1, """
            check-cast p0, Lh04;
            iget v0, p0, Lh04;->p:I
            return v0
        """)
        bridge("time", 2, """
            check-cast p0, Lh04;
            iget-wide v0, p0, Lh04;->k:J
            return-wide v0
        """)
        // Same options as ek20.e, the quick reply of a notification, without its "clear this chat's notifications".
        bridge("send", 8, """
            new-instance v3, Lp7o;
            invoke-direct {v3}, Lp7o;-><init>()V
            new-instance v6, Llng;
            invoke-direct {v6}, Llng;-><init>()V
            invoke-static {}, Lrn8;->b()Ltn8;
            move-result-object v7
            invoke-virtual {v7, p1}, Ltn8;->f(Ljava/lang/String;)Z
            move-result v7
            if-eqz v7, :no_emoji
            const/16 v7, 0xc8
            iput v7, v6, Llng;->a:I
            :no_emoji
            iput-object v6, v3, Lp7o;->a:Llng;
            new-instance v6, Lame;
            const-string v7, "{\"scv\":2}"
            invoke-direct {v6, v7}, Lame;-><init>(Ljava/lang/String;)V
            iput-object v6, v3, Lp7o;->d:Lame;
            move-object v0, p0
            move-object v1, p1
            const/4 v2, 0x0
            move-object v4, p2
            const/4 v5, 0x0
            invoke-static/range {v0 .. v5}, Lh8o;->O(Ljava/lang/String;Ljava/lang/String;Lrf4;Lp7o;Ljava/lang/String;Z)Lh04;
            move-result-object v0
            if-eqz v0, :refused
            const/4 v0, 0x1
            return v0
            :refused
            const/4 v0, 0x0
            return v0
        """)
        bridge("friends", 2, """
            invoke-static {}, Lavj;->O0()Ln2w;
            move-result-object v0
            const/4 v1, 0x1
            invoke-virtual {v0, v1}, Ln2w;->m(Z)Ly9k;
            move-result-object v0
            return-object v0
        """)
        bridge("contactId", 1, """
            check-cast p0, Lcom/zing/zalo/control/ContactProfile;
            iget-object v0, p0, Lcom/zing/zalo/control/ContactProfile;->c:Ljava/lang/String;
            return-object v0
        """)
        bridge("contactAvatar", 1, """
            check-cast p0, Lcom/zing/zalo/control/ContactProfile;
            iget-object v0, p0, Lcom/zing/zalo/control/ContactProfile;->g:Ljava/lang/String;
            return-object v0
        """)
        bridge("contactName", 1, """
            check-cast p0, Lcom/zing/zalo/control/ContactProfile;
            const/4 v0, 0x1
            invoke-virtual {p0, v0}, Lcom/zing/zalo/control/ContactProfile;->C0(Z)Ljava/lang/String;
            move-result-object v0
            return-object v0
        """)

        // Create, update, delete and sync requests are answered on the phone.
        val dispatch = RequestDispatchFingerprint.method
        check(dispatch.implementation!!.registerCount == 4)
        dispatch.addInstructionsWithLabels(0, """
            iget-object v0, p0, $REQUEST_BASE->p:$REQUEST_PACKET
            if-eqz v0, :nezumi_send
            iget-short v1, v0, $REQUEST_PACKET->g:S
            iget-object v2, v0, $REQUEST_PACKET->params:[B
            invoke-static {v1, p0, v2}, $AUTO_REPLY->onRequest(ILjava/lang/Object;[B)Z
            move-result v0
            if-eqz v0, :nezumi_send
            return-void
        """.trimIndent(), ExternalLabel("nezumi_send", dispatch.getInstruction(0)))

        // Limits of the personal package. After the second sget, which the "table is loaded" branch jumps to.
        val packageTable = PackageTableFingerprint.method
        check(packageTable.implementation!!.registerCount == 2)
        packageTable.addInstructions(PackageTableFingerprint.instructionMatches[1].index + 1, listOf("a", "b", "c").joinToString("\n") {
            """
                sget-object v0, Lxn2;->g:Lswi;
                iget-object v0, v0, Lswi;->b:Lawi;
                iget-object v0, v0, Lawi;->$it:Ljava/util/HashMap;
                invoke-static {v0}, $AUTO_REPLY->liftLimit(Ljava/util/Map;)V
            """.trimIndent()
        })
        val listFull = ListFullFingerprint.method
        listFull.addInstructionsWithLabels(0, """
            invoke-static {}, $AUTO_REPLY->isLocal()Z
            move-result v0
            if-eqz v0, :nezumi_original
            const/4 v0, 0x0
            return v0
        """.trimIndent(), ExternalLabel("nezumi_original", listFull.getInstruction(0)))
        val activeLimit = ActiveLimitFingerprint.method
        listOf(5, 2).forEach { match ->
            val result = ActiveLimitFingerprint.instructionMatches[match]
            val register = (result.instruction as OneRegisterInstruction).registerA
            activeLimit.addInstructions(result.index + 1, """
                invoke-static {v$register}, $AUTO_REPLY->activeLimit(I)I
                move-result v$register
            """.trimIndent())
        }

        val incoming = hookIncomingMessage("$AUTO_REPLY->onIncomingMessage(Ljava/lang/Object;)V")
        val sendState = MessageSendStateFingerprint.method
        sendState.addInstructions(0, "invoke-static {p0, p1}, $AUTO_REPLY->onMessageState(Ljava/lang/Object;I)V")

        // An automatic reply leaves the chat unread and its notification in place: skip the reset like a received message.
        val unreadCount = UnreadCountFingerprint.method
        val (messageRead, _, _, notMine) = UnreadCountFingerprint.instructionMatches
        val read = messageRead.instruction as TwoRegisterInstruction
        check(read.registerA < 16 && read.registerB < 16)
        unreadCount.addInstructionsWithLabels(messageRead.index, """
            invoke-static {v${read.registerB}}, $AUTO_REPLY->isAutoReply(Ljava/lang/Object;)Z
            move-result v${read.registerA}
            if-nez v${read.registerA}, :nezumi_keep_unread
        """.trimIndent(), ExternalLabel(
            "nezumi_keep_unread",
            unreadCount.getInstruction(unreadCount.getInstruction<BuilderOffsetInstruction>(notMine.index).target.location.index),
        ))

        // Entry in Settings, Messages.
        val messageSettings = MessageSettingsInflateFingerprint.method
        val rootRegister = (MessageSettingsInflateFingerprint.instructionMatches[0].instruction as OneRegisterInstruction).registerA
        check(rootRegister < 16)
        messageSettings.addInstructions(MessageSettingsInflateFingerprint.instructionMatches[2].index,
            "invoke-static {v$rootRegister}, $AUTO_REPLY->addSettingsRow(Landroid/widget/LinearLayout;)V")

        registerHooks(PatchId.CUSTOM_AUTO_REPLIES, listFull, activeLimit, messageSettings)
        // Hot paths (every request, message and limit read): crash attribution only, no hit breadcrumb.
        listOf(dispatch, packageTable, incoming, sendState, unreadCount).forEach { registerTouched(PatchId.CUSTOM_AUTO_REPLIES, it) }
        attachNezumiSettings("attachAutoReplies")
    }
}
