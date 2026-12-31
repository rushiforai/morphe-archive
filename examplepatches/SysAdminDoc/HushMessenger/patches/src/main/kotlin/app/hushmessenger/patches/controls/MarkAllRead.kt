package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * #433: Mark all as read. Pressing and holding Chats in the bar at the bottom marks every unread chat in the list read
 * through the same two calls Mark as read in a chat's menu makes: the menu row's own check of whether the chat can be
 * marked read, and the read manager's static mark, given a manager made for the signed-in account. Those names are
 * Redex's, so the patch finds them and writes them into the extension as a route, with the home screen's account
 * getter and the chat summary's folder field, which keeps the marks to chats filed under Chats.
 *
 * The read manager is the class whose one public constructor takes the account, with exactly one static method that
 * takes a chat summary, its own class and a flag, and logs the mark as "android_messaging_mark_read_m_p". The menu row
 * keeps its name and has one static (account, chat summary) yes or no, which reads the folder and compares it with one
 * of the folder enum's constants (Archived). The home screen is Swipe between tabs' and has one static (home) to account
 * getter. Anything else is no route, and the patch stops before its first edit.
 */
internal const val MARK_ALL_READ = "mark_all_read"
internal const val MARK_ALL_READ_ROUTE = "$HOST_SCREENS->markReadRoute()Ljava/lang/String;"
/** What the read manager's mark logs when it marks a chat read from its newest message, the case a menu tap takes. */
internal const val MARK_READ_EVENT = "android_messaging_mark_read_m_p"
internal const val MARK_READ_ROW = "Lcom/facebook/messaging/threadlist/threaditemmenu/plugins/core/markreadmenuitem/MarkReadMenuItemImplementation;"

private fun Method.markAllReadParameters() = parameterTypes.map { it.toString() }

private fun Method.loadsMarkReadEvent() = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == MARK_READ_EVENT
} == true

/** The read manager's mark: static, (ThreadSummary, its own class, flag) to nothing, logging [MARK_READ_EVENT]. */
internal fun Method.isMarkRead(): Boolean =
    AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" &&
        markAllReadParameters() == listOf(THREAD_SUMMARY, definingClass, "Z") && loadsMarkReadEvent()

/** A public constructor that takes only the signed-in account, so the extension can make the manager itself. */
private fun ClassDef.madeFromTheAccount(): Boolean = methods.any {
    it.name == "<init>" && AccessFlags.PUBLIC.isSet(it.accessFlags) && it.markAllReadParameters() == listOf(FB_USER_SESSION)
}

/** The menu row's check: public static, (account, chat summary) to yes or no. */
internal fun Method.isMarkReadRowCheck(): Boolean =
    definingClass == MARK_READ_ROW && AccessFlags.STATIC.isSet(accessFlags) && AccessFlags.PUBLIC.isSet(accessFlags) &&
        returnType == "Z" && markAllReadParameters() == listOf(FB_USER_SESSION, THREAD_SUMMARY)

/**
 * The chat summary's folder, as "Lowner;->name:Ltype;": the one field of the summary the row check reads whose type is
 * also the type of a constant the check compares with. Null when there's none or more than one.
 */
internal fun Method.markReadFolder(): String? {
    val references = implementation?.instructions?.filterIsInstance<ReferenceInstruction>() ?: return null
    val constants = references.filter { it.opcode == Opcode.SGET_OBJECT }.mapNotNull { (it.reference as? FieldReference)?.type }.toSet()
    return references.filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { it.reference as? FieldReference }
        .filter { it.definingClass == THREAD_SUMMARY && it.type in constants }
        .map { "${it.definingClass}->${it.name}:${it.type}" }.distinct().singleOrNull()
}

/** The home screen's account getter: static, (home) to the account. */
private fun Method.isHomeAccount(home: String): Boolean =
    definingClass == home && AccessFlags.STATIC.isSet(accessFlags) && returnType == FB_USER_SESSION &&
        markAllReadParameters() == listOf(home)

/**
 * "mark|check|account|folder", from [candidates] (the classes that load [MARK_READ_EVENT], or every class), the [home]
 * screen's type and [classOf]. Null when any one of the four is missing or there are two.
 */
internal fun findMarkAllReadRoute(candidates: Iterable<ClassDef>, home: String, classOf: (String) -> ClassDef?): String? {
    val mark = candidates.filter { it.madeFromTheAccount() }.flatMap { owner -> owner.methods.filter { it.isMarkRead() } }
        .distinctBy { it.hookId() }.singleOrNull() ?: return null
    val check = classOf(MARK_READ_ROW)?.methods?.filter { it.isMarkReadRowCheck() }?.singleOrNull() ?: return null
    val folder = check.markReadFolder() ?: return null
    val account = classOf(home)?.methods?.filter { it.isHomeAccount(home) }?.singleOrNull() ?: return null
    return "${mark.hookId()}|${check.hookId()}|${account.hookId()}|$folder"
}

/** The extension stub the route goes into, checked before any edit. */
internal fun markAllReadStub(stub: MutableMethod?): MutableMethod {
    stub ?: throw PatchException("Messenger controls: the extension's Mark all as read route differs from this patch version")
    stub.validateRouteStub(MARK_ALL_READ_ROUTE)
    return stub
}

/** Writes [route] as what HostScreens.markReadRoute returns. */
internal fun MutableMethod.writeMarkAllReadRoute(route: String) {
    validateRouteStub(MARK_ALL_READ_ROUTE)
    val register = (implementation!!.instructions.first() as OneRegisterInstruction).registerA
    replaceInstruction(0, "const-string v$register, \"$route\"")
}
