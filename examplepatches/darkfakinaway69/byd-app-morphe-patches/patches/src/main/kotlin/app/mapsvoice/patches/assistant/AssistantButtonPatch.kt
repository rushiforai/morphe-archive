package app.mapsvoice.patches.assistant

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

// "Assistant button": Maps' own assistant (mic) button opens the BYD Destroyer Assistant
// (com.overlay.byd.destroyer.assistant) on its assistant screen.
// - Maps has an assistant button (the mic, with Gemini's look on newer Maps) that opens Google's car assistant
//   (com.google.android.carassistant: Gemini's RobinActivity, or the older VoicePlateActivity). Maps shows the button
//   only when it finds one of those screens (26.10: gsv.j() = gsv.o() != null), so on a BYD head unit it is hidden.
// - The lookup (gsv.o(), the method naming VoicePlateActivity) first asks AssistantButton.assistantScreen(): while
//   the assistant app is installed it returns that app's assistant screen (its ACTION_ASSIST activity), so Maps shows
//   its button and opens that app. Otherwise Maps looks for Google's assistant as before.
// - Maps opens the screen with an intent that only names it (and the extra "gmm_mic_button"): right before
//   startActivity, AssistantButton.prepareOpen() gives it ACTION_ASSIST, as the car's assistant key does.
// - Maps draws that button in Gemini's look (its own Gemini logo and listening animation) when its Gemini check
//   finds Gemini's car screen (26.10: gzi.e(), naming RobinActivity and Robin2025Activity). The check first asks
//   AssistantButton.geminiButton(): true while the assistant app is installed, so Maps shows its real Gemini button.
// - The button's place: Maps' round buttons are one column (assistant, settings, mute, compass...), shown in the order
//   of its children. Maps' map buttons controller looks each place up when it builds them (26.10: iif's constructor);
//   right after it finds the assistant's ("one_bar_mic_view"), AssistantButton.belowCompass() moves it to the end of
//   the column (below the compass and the report incident button), and back there if Maps adds a button later. If a Maps version has no such column, the button stays where Maps puts it and patching goes on.

private const val EXTENSION_CLASS = "Lapp/mapsvoice/extension/assistant/AssistantButton;"
private const val ASSISTANT_APP = "com.overlay.byd.destroyer.assistant"
private const val COMPONENT_NAME = "Landroid/content/ComponentName;"
private val assistantLogger = Logger.getLogger("app.mapsvoice.patches.assistant.AssistantButtonPatch")

/** Maps' lookup of the screen its assistant button opens: () -> ComponentName, names Google's VoicePlateActivity. */
internal object AssistantScreenFingerprint : Fingerprint(
    returnType = COMPONENT_NAME,
    parameters = listOf(),
    filters = listOf(
        string("com.google.android.apps.gsa.binaries.auto.app.voiceplate.VoicePlateActivity"),
    ),
)

/** Maps' check for Gemini's car screen (its assistant button's Gemini look): (state) -> boolean. */
internal object GeminiCheckFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        string("com.google.android.libraries.assistant.auto.tng.assistant.ui.activity.Robin2025Activity"),
    ),
)

/** Maps' assistant button action: () -> void, opens that screen with the extra "gmm_mic_button". */
internal object AssistantOpenFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("gmm_mic_button"),
    ),
)

private fun Method.literals() = implementation?.instructions?.mapNotNullTo(HashSet()) {
    (it as? NarrowLiteralInstruction)?.narrowLiteral
}.orEmpty()

/** Moves the assistant button to the end of Maps' button column, below the compass (see above). */
private fun moveBelowCompass() {
    val slot = runCatching { resourceId(ResourceType.ID, "one_bar_mic_view").toInt() }.getOrNull()
    val compass = runCatching { resourceId(ResourceType.ID, "map_buttons_view_compass_container").toInt() }.getOrNull()
    if (slot == null || compass == null) {
        assistantLogger.warning("Assistant button: no button column in this Maps version, its place is unchanged")
        return
    }
    // The map buttons controller: the constructor that looks up both places.
    val found = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.name != "<init>") return@forEach
            val literals = method.literals()
            if (slot in literals && compass in literals) found += classDef.type to method
        }
    }
    val (type, constructor) = found.singleOrNull() ?: run {
        assistantLogger.warning("Assistant button: ${found.size} map button controllers, its place is unchanged")
        return
    }
    mutableClassDefBy(type).methods.first {
        it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) ==
            constructor.parameterTypes.map(CharSequence::toString)
    }.apply {
        // const vX, one_bar_mic_view; findViewById(vX); move-result-object vY
        val code = instructions.toList()
        val idAt = code.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == slot }
        val isLookup = code.getOrNull(idAt + 1)?.getReference<MethodReference>()?.name == "findViewById"
        val result = code.getOrNull(idAt + 2)
        if (!isLookup || result?.opcode != Opcode.MOVE_RESULT_OBJECT) {
            assistantLogger.warning("Assistant button: unexpected button lookup in $this, its place is unchanged")
            return
        }
        val view = (result as OneRegisterInstruction).registerA
        addInstruction(
            idAt + 3,
            "invoke-static/range { v$view .. v$view }, $EXTENSION_CLASS->belowCompass(Landroid/view/View;)V",
        )
        assistantLogger.info("Assistant button: moved to the end of the button column in $this")
    }
}

@Suppress("unused")
val assistantButtonPatch = patch(
    name = "Assistant button",
    description = "Maps' own Gemini button opens the BYD Destroyer Assistant. Maps shows that button, in its Gemini look, " +
        "while the assistant app is installed. It is the last of Maps' round buttons, below the compass.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/extension.mpe")

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            // Android 11+ shows an app only the packages it declares: Maps must see the assistant app.
            val queries = manifest.elements("queries").firstOrNull() ?: manifest.root.appendChild("queries")
            val declared = queries.elements("package").any { it.attribute("android:name") == ASSISTANT_APP }
            if (!declared) {
                queries.appendChild("package") { setAttribute("android:name", ASSISTANT_APP) }
            }
        }

        // The lookup: the assistant app's screen first. p0 is Maps' activity (it calls its own getPackageManager()).
        AssistantScreenFingerprint.method.apply {
            val isActivity = !AccessFlags.STATIC.isSet(accessFlags) && instructions.any {
                val call = it.getReference<MethodReference>()
                call?.name == "getPackageManager" && call.definingClass == definingClass
            }
            if (!isActivity) throw PatchException("Assistant button: unexpected assistant screen lookup $this")
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0 }, $EXTENSION_CLASS->assistantScreen(Landroid/content/Context;)$COMPONENT_NAME
                    move-result-object v0
                    if-eqz v0, :maps
                    return-object v0
                """,
                ExternalLabel("maps", getInstruction(0)),
            )
            assistantLogger.info("Assistant button: assistant screen lookup patched in $this")
        }

        // The Gemini look: Maps' Gemini check says yes while the assistant app is installed.
        GeminiCheckFingerprint.method.apply {
            val locals = (implementation?.registerCount ?: 0) - parameters.size - 1
            if (AccessFlags.STATIC.isSet(accessFlags) || locals < 1) {
                throw PatchException("Assistant button: unexpected Gemini check $this")
            }
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS->geminiButton()Z
                    move-result v0
                    if-eqz v0, :maps
                    return v0
                """,
                ExternalLabel("maps", getInstruction(0)),
            )
            assistantLogger.info("Assistant button: Gemini check patched in $this")
        }

        // Opening it: ACTION_ASSIST for the assistant app's screen.
        AssistantOpenFingerprint.method.apply {
            val starts = instructions.withIndex().filter { (_, ins) ->
                val call = ins.getReference<MethodReference>()
                call?.name == "startActivity" && call.parameterTypes.firstOrNull()?.toString() == "Landroid/content/Intent;"
            }.map { it.index }
            if (starts.isEmpty()) throw PatchException("Assistant button: Maps' assistant button opens nothing in $this")
            // From the last up, so earlier indexes stay valid.
            for (at in starts.reversed()) {
                val call = instructions[at] as? FiveRegisterInstruction
                    ?: throw PatchException("Assistant button: unexpected startActivity call in $this")
                val intent = call.registerD   // { activity, intent, ... }
                addInstructionsAtControlFlowLabel(
                    at,
                    "invoke-static { v$intent }, $EXTENSION_CLASS->prepareOpen(Landroid/content/Intent;)V",
                )
            }
            assistantLogger.info("Assistant button: assistant button action patched in $this")
        }

        moveBelowCompass()
    }
}
