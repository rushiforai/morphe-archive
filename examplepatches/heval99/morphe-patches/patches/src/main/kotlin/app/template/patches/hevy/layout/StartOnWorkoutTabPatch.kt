package app.template.patches.hevy.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_HEVY
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val INTENT_MODULE = "Lcom/facebook/react/modules/intent/IntentModule;"
internal const val START_INTENT_HELPER = "hevalStartIntent"
internal const val WORKOUT_TAB_LINK = "hevy://tab/workout"
private const val INTENT = "Landroid/content/Intent;"

/** React Native's Linking.getInitialURL(): resolves the link the activity was started with. */
internal object InitialUrlFingerprint : Fingerprint(
    definingClass = INTENT_MODULE,
    name = "getInitialURL",
    returnType = "V",
    parameters = listOf("Lcom/facebook/react/bridge/Promise;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/app/Activity;", name = "getIntent", parameters = listOf(), returnType = INTENT),
    ),
)

/**
 * Issue #303. Hevy has no start-tab setting, but it opens links to its own tabs: the script asks
 * React Native once per process for the link it was started with, and its route function answers
 * `hevy://tab/workout`, `/profile` and `/coach` by going to that tab (the home-screen widgets
 * cold-start the app with `hevy://tab/profile` the same way). A start from the launcher icon has no
 * link, so here it is given the Workout one.
 *
 * Only a plain launcher start is changed: a start with a link of its own, from a widget or shortcut
 * (VIEW), or from a push message (FCM keeps `google.message_id` in the extras) stays as it is, and
 * so does coming back to a running app. Bytecode only: a resource patch would re-encode Hevy's
 * resource table (see BlockTelemetryPatch).
 */
@Suppress("unused")
val startOnWorkoutTabPatch = bytecodePatch(
    name = "Start on the Workout tab",
    description = "Opens the Workout tab instead of Home when you start the app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HEVY)

    execute {
        val module = InitialUrlFingerprint.classDef
        val helper = ImmutableMethod(
            module.type,
            START_INTENT_HELPER,
            listOf(ImmutableMethodParameter(INTENT, null, null)),
            INTENT,
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(4),
        ).toMutable().apply {
            addInstructionsChecked(
                0,
                """
                    if-eqz p0, :stock
                    invoke-virtual {p0}, $INTENT->getData()Landroid/net/Uri;
                    move-result-object v0
                    if-nez v0, :stock
                    const-string v0, "android.intent.action.MAIN"
                    invoke-virtual {p0}, $INTENT->getAction()Ljava/lang/String;
                    move-result-object v1
                    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :stock
                    const-string v0, "android.intent.category.LAUNCHER"
                    invoke-virtual {p0, v0}, $INTENT->hasCategory(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :stock
                    const-string v0, "google.message_id"
                    invoke-virtual {p0, v0}, $INTENT->hasExtra(Ljava/lang/String;)Z
                    move-result v0
                    if-nez v0, :stock
                    const-string v0, "$WORKOUT_TAB_LINK"
                    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
                    move-result-object v0
                    new-instance v1, $INTENT
                    const-string v2, "android.intent.action.VIEW"
                    invoke-direct {v1, v2, v0}, $INTENT-><init>(Ljava/lang/String;Landroid/net/Uri;)V
                    return-object v1
                    :stock
                    return-object p0
                """,
            )
        }
        module.methods.add(helper)

        // The intent is only read below (getAction, getData), so the answer replaces it in place.
        InitialUrlFingerprint.method.apply {
            val result = InitialUrlFingerprint.instructionMatches.first().index + 1
            val move = instructions[result]
            if (move.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("$INTENT_MODULE.getInitialURL: getIntent() is not followed by move-result-object")
            }
            val register = (move as OneRegisterInstruction).registerA
            addInstructionsChecked(
                result + 1,
                """
                    invoke-static/range {v$register .. v$register}, $helper
                    move-result-object v$register
                """,
            )
        }
    }
}
