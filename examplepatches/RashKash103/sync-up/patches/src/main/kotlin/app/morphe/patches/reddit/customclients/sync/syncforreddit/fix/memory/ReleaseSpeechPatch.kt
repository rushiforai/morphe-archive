package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.memory

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/fix/memory/ReleaseSpeech;"

/** The read-aloud bar in a thread, which makes a text-to-speech engine as it is built. */
private val speechBarIsBuiltFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/TTSView;",
    name = "<init>",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
    returnType = "V",
)

@Suppress("unused")
val releaseSpeechPatch = bytecodePatch(
    name = "Fix running out of memory",
    description = "Lets a thread's screen go once it is closed. Each one used to stay in memory, " +
            "so a long session filled it and the app crashed.",
    default = true,
) {
    category("1. Essentials")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->made(Landroid/view/View;)V",
            "$EXTENSION_CLASS_DESCRIPTOR->context(Landroid/content/Context;)Landroid/content/Context;",
            "$EXTENSION_CLASS_DESCRIPTOR->listener(Landroid/speech/tts/TextToSpeech\$OnInitListener;)" +
                "Landroid/speech/tts/TextToSpeech\$OnInitListener;",
        )
        classDefByOrNull(EXTENSION_CLASS_DESCRIPTOR)?.takeIf {
            AccessFlags.PUBLIC.isSet(it.accessFlags)
        } ?: throw PatchException("$EXTENSION_CLASS_DESCRIPTOR is not public")

        speechBarIsBuiltFingerprint.method.apply {
            // The engine is made and stored at the very end, so the call goes in front of the
            // constructor's one return, which nothing branches to.
            val returns = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            if (returns.size != 1) {
                throw PatchException("The read-aloud bar is built with ${returns.size} returns")
            }
            addInstruction(
                returns.single().index,
                "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->made(Landroid/view/View;)V",
            )
            // The engine's constructor is handed the screen and a listener that holds the view.
            // Each is swapped, in its own register, for one that holds nothing of the screen's.
            val made = instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_DIRECT &&
                    (it as ReferenceInstruction).reference.toString() ==
                    "Landroid/speech/tts/TextToSpeech;-><init>(Landroid/content/Context;" +
                    "Landroid/speech/tts/TextToSpeech\$OnInitListener;)V"
            }
            if (made < 0) throw PatchException("The read-aloud bar no longer makes a speech engine")
            val call = instructions[made] as FiveRegisterInstruction
            val context = call.registerD
            val listener = call.registerE
            addInstructions(
                made,
                """
                    invoke-static { v$context }, $EXTENSION_CLASS_DESCRIPTOR->context(Landroid/content/Context;)Landroid/content/Context;
                    move-result-object v$context
                    invoke-static { v$listener }, $EXTENSION_CLASS_DESCRIPTOR->listener(Landroid/speech/tts/TextToSpeech${'$'}OnInitListener;)Landroid/speech/tts/TextToSpeech${'$'}OnInitListener;
                    move-result-object v$listener
                """,
            )
        }
    }
}
