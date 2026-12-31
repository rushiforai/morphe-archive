package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Open Facebook links in the Facebook app (#450). Messenger's cross-app launcher tries its strategies in turn for a
 * tapped Facebook link. The matching-account one hands the link to the Facebook app only when Facebook's single sign-on
 * says that app is signed in to the same account, which a re-signed Messenger never hears from a Meta-signed Facebook,
 * so the in-app browser strategy after it opens every Facebook link in Messenger's own browser. [FACEBOOK_LINKS_APP]
 * asks the extension first, at the top of that strategy: when it starts the Facebook app, the strategy answers with the
 * launcher's own "launched" result and Messenger's browser stays shut. Otherwise the strategy runs as it always did.
 *
 * The strategy class keeps its name. Its method is the one taking the Context first and three more objects, answering
 * an Object and checking for "target is not a web URL"; the launch target is its third parameter, whose one Intent field
 * the method reads. The launched result is the singleton the method returns whose type's String getter answers
 * "LAUNCHED", next to its CANCELLED and LAUNCH_FAILED.
 */
internal const val FACEBOOK_LINKS_APP = "facebook_links_app"
internal const val IAB_STRATEGY = "Lcom/facebook/messaging/appswitch/msgrtofb/platform/strategy/iab/IabStrategy;"
internal const val IAB_WEB_CHECK = "target is not a web URL"
internal const val APP_LAUNCHED = "LAUNCHED"
internal const val FACEBOOK_LINKS_APP_CALL =
    "Lapp/hushmessenger/extension/FacebookLinksApp;->openInApp(Landroid/content/Context;Landroid/content/Intent;)Z"

/** The launcher's launched result on this build, as the field the strategy returns it from; set by [findFacebookLinksApp]. */
internal var iabLaunchedResult: String? = null

/** What the hook reads: the launch target's Intent field and the launched result's field. */
internal class IabLaunchSite(val intent: String, val launched: String)

private fun ReferenceInstruction.field() = reference as? FieldReference

/** The singletons the method returns straight from a static field of their own type, in order. */
private fun Method.singletonReturns(): List<FieldReference> {
    val code = implementation?.instructions?.toList() ?: return emptyList()
    return code.indices.mapNotNull { i ->
        val load = code[i] as? ReferenceInstruction ?: return@mapNotNull null
        val field = load.field() ?: return@mapNotNull null
        val back = code.getOrNull(i + 1) as? OneRegisterInstruction ?: return@mapNotNull null
        if (code[i].opcode != Opcode.SGET_OBJECT || code[i + 1].opcode != Opcode.RETURN_OBJECT || field.type != field.definingClass ||
            back.registerA != (load as OneRegisterInstruction).registerA) null else field
    }
}

/** Whether one of the class's String getters with no parameter answers [value] and nothing else. */
private fun ClassDef.answers(value: String): Boolean = methods.any { getter ->
    val code = getter.implementation?.instructions?.toList() ?: return@any false
    getter.returnType == "Ljava/lang/String;" && getter.parameterTypes.isEmpty() && code.size == 2 &&
        (code[0].opcode == Opcode.CONST_STRING || code[0].opcode == Opcode.CONST_STRING_JUMBO) &&
        ((code[0] as ReferenceInstruction).reference as? StringReference)?.string == value && code[1].opcode == Opcode.RETURN_OBJECT
}

/**
 * The in-app browser strategy's method, when it has the shape the hook needs: an instance method of the kept class
 * taking a Context and three more objects, answering an Object, checking for a web link, reading one Intent field of
 * its third parameter, returning [iabLaunchedResult]'s field, with nothing jumping back to its first instruction. The
 * hook writes v0 and v1 before anything else runs, so both have to be its own registers, not parameters.
 */
internal fun Method.iabLaunchSite(): IabLaunchSite? {
    val params = parameterTypes.map { it.toString() }
    if (definingClass != IAB_STRATEGY || AccessFlags.STATIC.isSet(accessFlags) || returnType != "Ljava/lang/Object;" ||
        params.size != 4 || params[0] != "Landroid/content/Context;" || params.drop(1).any { !it.startsWith("L") }) return null
    if ((implementation?.registerCount ?: 0) < params.size + 1 + 2) return null
    val code = implementation?.instructions?.toList() ?: return null
    if (code.none { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == IAB_WEB_CHECK }) return null
    val intent = code.filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { (it as ReferenceInstruction).field() }
        .filter { it.definingClass == params[2] && it.type == "Landroid/content/Intent;" }.map { it.toString() }.distinct().singleOrNull()
        ?: return null
    val launched = iabLaunchedResult ?: return null
    if (singletonReturns().none { it.toString() == launched } || 0 in jumpTargets()) return null
    return IabLaunchSite(intent, launched)
}

/**
 * The strategy's method, taken only while the class has exactly one with the shape and exactly one of the singletons it
 * returns is the launched result. Sets [iabLaunchedResult] to that result's field, or null when nothing is taken.
 */
internal fun findFacebookLinksApp(classes: Iterable<ClassDef>): List<Method> {
    iabLaunchedResult = null
    val byType = classes.classesByType()
    val strategy = byType[IAB_STRATEGY] ?: return emptyList()
    val candidates = strategy.methods.filter { method ->
        val params = method.parameterTypes.map { it.toString() }
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Ljava/lang/Object;" && params.size == 4 &&
            params[0] == "Landroid/content/Context;" && method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == IAB_WEB_CHECK
            } == true
    }
    val method = candidates.singleOrNull() ?: return emptyList()
    val launched = method.singletonReturns().filter { byType[it.type]?.answers(APP_LAUNCHED) == true }
        .map { it.toString() }.distinct().singleOrNull() ?: return emptyList()
    iabLaunchedResult = launched
    if (method.iabLaunchSite() == null) {
        iabLaunchedResult = null
        return emptyList()
    }
    return listOf(method)
}

internal fun Method.validateFacebookLinksApp(): IabLaunchSite =
    iabLaunchSite() ?: throw PatchException("Messenger controls: the in-app browser strategy changed in ${hookId()}")

/**
 * At the strategy's first instruction: a launch target (none when Messenger resumes the strategy after a pause) goes to
 * the extension with the screen, and the launched result comes back when it opened the Facebook app. A second control or
 * a second run adds nothing. The parameters sit above v15, so they're copied down first.
 */
internal fun MutableMethod.injectFacebookLinksApp() {
    val site = validateFacebookLinksApp()
    if (implementation!!.instructions.any { ((it as? ReferenceInstruction)?.reference)?.toString() == FACEBOOK_LINKS_APP_CALL }) return
    addInstructionsWithLabels(0, """
        move-object/from16 v0, p3
        if-eqz v0, :iab_stock
        iget-object v0, v0, ${site.intent}
        move-object/from16 v1, p1
        invoke-static {v1, v0}, $FACEBOOK_LINKS_APP_CALL
        move-result v0
        if-eqz v0, :iab_stock
        sget-object v0, ${site.launched}
        return-object v0
    """.trimIndent(), ExternalLabel("iab_stock", getInstruction(0)))
}
