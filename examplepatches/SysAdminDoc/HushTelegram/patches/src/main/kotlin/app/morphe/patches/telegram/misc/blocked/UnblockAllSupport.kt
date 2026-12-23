/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.blocked

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.localcontrols.requireCallable
import app.morphe.patches.telegram.misc.mymessages.requireServerCalls
import app.morphe.patches.telegram.misc.mymessages.screenBase
import app.morphe.util.ControlFlow
import app.morphe.util.branchTarget
import app.morphe.util.names.addInstruction
import app.morphe.util.names.origName
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val UNBLOCK_ALL = "$EXTENSION_PACKAGE/misc/UnblockAll;"
internal const val UNBLOCK_ALL_RESUMED = "$UNBLOCK_ALL->resumed(Ljava/lang/Object;)V"
internal const val BLOCKED_TITLE = "Lorg/telegram/messenger/R\$string;->BlockedUsers:I"
internal const val NOBODY_BLOCKED = "Lorg/telegram/messenger/R\$string;->NoBlocked:I"
private const val SCREEN_OBJECT = "Ljava/lang/Object;"
private const val SCREEN_VIEW = "Landroid/view/View;"
private const val SCREEN_TLRPC = "Lorg/telegram/tgnet/TLRPC\$"
private const val SCREEN_LIST = "Ljava/util/ArrayList;"
private const val SCREEN_CONTROLLER = "Lorg/telegram/messenger/MessagesController;"
private const val SCREEN_TL_OBJECT = "Lorg/telegram/tgnet/TLObject;"

/** How far before the title Telegram tests which of its lists the screen shows. */
private const val TITLE_TEST = 6

/**
 * Telegram's list of blocked users: its [resume] hands the screen to the extension first, [base] is
 * the class every screen comes from, and [shows] is the screen's own answer to whether this is the
 * list of blocked users, since one class shows other lists too.
 */
internal class UnblockAllPlan(val screen: String, val base: String, val resume: MutableMethod, val shows: FieldReference) {
    fun apply(context: BytecodePatchContext) {
        context.writeUnblockAllStubs(this, install = true)
        resume.addInstruction(0, "invoke-static {p0}, $UNBLOCK_ALL_RESUMED")
    }
}

/** Whether [this] makes the view of Telegram's list of blocked users: it says both that name and that nobody is on it. */
internal fun Method.makesBlockedList() = origName == "createView" &&
    controlBody().mapNotNull { it.controlRef() }.let { BLOCKED_TITLE in it && NOBODY_BLOCKED in it }

internal fun ClassDef.isBlockedList() = methods.any { it.makesBlockedList() }

/**
 * The one screen whose view says both Blocked Users and that there's nobody blocked. It picks its
 * title by a flag its constructor sets, which is how the extension tells the list of blocked users
 * from the others the same class can show. Every stub is built and checked here, so a refusal comes
 * before anything changes.
 */
internal fun BytecodePatchContext.resolveUnblockAll(): UnblockAllPlan {
    requireStatusMethod("unblockAll")
    controlHook(UNBLOCK_ALL, "resumed", listOf(SCREEN_OBJECT), "V")
    controlHook(UNBLOCK_ALL, "screenView", listOf(SCREEN_OBJECT), SCREEN_VIEW)
    controlHook(UNBLOCK_ALL, "account", listOf(SCREEN_OBJECT), "I")
    controlHook(UNBLOCK_ALL, "blockedList", listOf(SCREEN_OBJECT), "Z")

    val screens = mutableListOf<String>()
    forEachClassMentioning(Mention.allOf(listOf(Mention.reference(BLOCKED_TITLE), Mention.reference(NOBODY_BLOCKED)))) { cls ->
        if (!cls.origType.startsWith("Lapp/hushtelegram/") && cls.isBlockedList()) screens += cls.type
    }
    val screen = screens.distinct().controlSingle("Telegram's list of blocked users")
    val list = tgMutableClassDefBy(screen)
    controlShape(AccessFlags.PUBLIC.isSet(list.accessFlags), "Telegram's list of blocked users is inaccessible")
    val base = screenBase(screen)
    controlShape(base != null, "the list of blocked users isn't a screen")
    controlMembers(base!!, "getFragmentView()$SCREEN_VIEW", "getCurrentAccount()I")

    // The test right before the title: the flag goes against a one, and any other list jumps past the title.
    val body = list.methods.single { it.makesBlockedList() }.controlBody()
    val title = body.indices.filter { body[it].controlRef() == BLOCKED_TITLE }.controlSingle("the list's title")
    val test = (title - 1 downTo maxOf(1, title - TITLE_TEST)).firstOrNull { body[it].opcode in FLAG_TESTS }
    controlShape(test != null && body[test!!].opcode.let { it == Opcode.IF_NE || it == Opcode.IF_EQZ } &&
        body.branchTarget(test) { throw PatchException("the list's title test: $it") } > title, "the list's title no longer follows its own flag")
    val shows = body[test!! - 1].takeIf { it.opcode == Opcode.IGET_BOOLEAN }?.controlField()
    controlShape(shows != null && shows.definingClass == screen && list.fields.any {
        it.name == shows.name && it.type == "Z" && AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags)
    }, "the flag behind the list's title isn't the screen's own")

    val resume = list.methods.filter { it.origName == "onResume" && it.returnType == "V" && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags) }
        .controlSingle("the list's onResume")
    controlShape(resume.controlBody().isNotEmpty(), "the list's onResume has no body")
    val flow = ControlFlow.of(resume)
    controlShape(resume.controlBody().indices.none { 0 in flow.normal[it] }, "something in the list's onResume branches to its start")

    requireServerCalls()
    controlMembers("${SCREEN_TLRPC}TL_contacts_getBlocked;", "<init>()V", "offset:I", "limit:I", "my_stories_from:Z")
    controlMembers("${SCREEN_TLRPC}TL_contacts_unblock;", "<init>()V", "id:${SCREEN_TLRPC}InputPeer;", "my_stories_from:Z")
    controlMembers("${SCREEN_TLRPC}contacts_Blocked;", "blocked:$SCREEN_LIST", "chats:$SCREEN_LIST", "users:$SCREEN_LIST", "count:I")
    controlMembers("${SCREEN_TLRPC}TL_peerBlocked;", "peer_id:${SCREEN_TLRPC}Peer;")
    controlMembers("${SCREEN_TLRPC}User;", "id:J")
    controlMembers("${SCREEN_TLRPC}Chat;", "id:J")
    controlMembers(SCREEN_CONTROLLER, "totalBlockedCount:I", "getBlockedPeers(Z)V")
    // R8 made this one static, since it never reads its own controller.
    requireCallable(SCREEN_CONTROLLER, "getInputPeer($SCREEN_TL_OBJECT)${SCREEN_TLRPC}InputPeer;")
    val plan = UnblockAllPlan(screen, base, resume, shows!!)
    writeUnblockAllStubs(plan, install = false)
    return plan
}

private val FLAG_TESTS = setOf(Opcode.IF_NE, Opcode.IF_EQ, Opcode.IF_EQZ, Opcode.IF_NEZ)

private fun BytecodePatchContext.writeUnblockAllStubs(plan: UnblockAllPlan, install: Boolean) {
    writeStub(UNBLOCK_ALL, "screenView", 2, """
        check-cast p0, ${plan.screen}
        invoke-virtual {p0}, ${plan.base}->getFragmentView()$SCREEN_VIEW
        move-result-object v0
        return-object v0
    """, install)
    writeStub(UNBLOCK_ALL, "account", 2, """
        check-cast p0, ${plan.screen}
        invoke-virtual {p0}, ${plan.base}->getCurrentAccount()I
        move-result v0
        return v0
    """, install)
    writeStub(UNBLOCK_ALL, "blockedList", 2, """
        check-cast p0, ${plan.screen}
        iget-boolean v0, p0, ${plan.shows}
        return v0
    """, install)
}
