package app.tweakbox.patches.reddit.chat

import app.morphe.patcher.Fingerprint
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PEOPLE = "Lapp/tweakbox/extension/reddit/ChatPeople;"
private const val MEMBER = "Lapp/tweakbox/extension/reddit/ChatPeople\$Member;"

internal data class NavigatorBinding(
    val navigatorType: String,
    val route: MethodReference,
)

internal fun installChatPeople(fields: Iterable<Field>, session: String): NavigatorBinding {
    val observer = JoinedMembersFingerprint.match().instructionMatches
    val joined = observer[1].fieldReference
    val pinned = PinnedMessagesObserverFingerprint.match().instructionMatches[1].fieldReference
    val repo = Fingerprint(definingClass = joined.definingClass, name = "<init>").classDef
    val repository = fields.single { it.type in repo.interfaces }
    val level = PowerLevelFingerprint.originalMethod
    val state = Fingerprint(
        definingClass = CHAT_VIEW_MODEL,
        strings = listOf("m.relates_to", "m.thread"),
        returnType = "Ljava/lang/Object;",
    ).originalMethod
    // The room state reads a flow through Compose, then casts its value to the power-level wrapper.
    val refs = state.body.instructions.filterIsInstance<ReferenceInstruction>().map { it.reference }
    val levels = refs.windowed(4).filter { window ->
        (window.first() as? FieldReference)?.type == joined.type &&
            (window.last() as? TypeReference)?.type == level.definingClass
    }.map { it.first() as FieldReference }.distinct().single()
    for ((name, flow) in listOf("joined" to joined, "pinned" to pinned, "levels" to levels)) {
        val cast = if (name == "joined" || name == "pinned") "check-cast v0, Ljava/util/List;" else ""
        replaceBridge(PEOPLE, name, 1) {
            """
                check-cast p0, $CHAT_VIEW_MODEL
                iget-object v0, p0, $repository
                check-cast v0, ${flow.definingClass}
                iget-object v0, v0, $flow
                invoke-virtual {v0}, ${flow.type}->getValue()Ljava/lang/Object;
                move-result-object v0
                $cast
                return-object v0
            """
        }
    }
    val member = MemberFingerprint.match().instructionMatches
    val membership = member[1].fieldReference
    replaceBridge(PEOPLE, "member", 5) {
        """
            check-cast p0, ${membership.definingClass}
            iget-object v1, p0, $membership
            sget-object v0, $MEMBERSHIP->JOIN:$MEMBERSHIP
            if-ne v0, v1, :skip
            iget-object v1, p0, ${member[3].fieldReference}
            if-eqz v1, :skip
            iget-object v2, p0, ${member[5].fieldReference}
            iget-object v3, p0, ${member[7].fieldReference}
            const/4 v4, 0x0
            if-eqz p1, :create
            check-cast p1, ${level.definingClass}
            invoke-virtual {p1, v1}, $level
            move-result v4
            :create
            new-instance v0, $MEMBER
            invoke-direct {v0, v1, v2, v3, v4}, $MEMBER-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V
            return-object v0
            :skip
            const/4 v0, 0x0
            return-object v0
        """
    }
    val open = ProfileFingerprint.originalMethod
    val navigator = fields.single { it.type == open.definingClass }
    replaceBridge(PEOPLE, "profile", 1) {
        """
            check-cast p0, $CHAT_VIEW_MODEL
            iget-object v0, p0, $navigator
            invoke-virtual {v0, p1, p2}, $open
            return-void
        """
    }
    val route = Fingerprint(
        definingClass = navigator.type,
        parameters = listOf(
            "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Z", "Z",
            "Lcom/reddit/matrix/analytics/MatrixAnalytics\$ChatViewSource;",
        ),
        returnType = "V",
    ).originalMethod
    installCacheReader()
    check(AvatarUrlFingerprint.originalMethod.parameterTypes.first().toString() == session)
    return NavigatorBinding(navigator.type, route)
}
