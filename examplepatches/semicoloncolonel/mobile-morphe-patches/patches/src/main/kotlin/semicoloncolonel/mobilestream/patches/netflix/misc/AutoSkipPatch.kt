package semicoloncolonel.mobilestream.patches.netflix.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.netflix.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// Netflix phone, Compose player (9.9x). The Skip button is a Jetpack Compose
// button rendered by one obfuscated class method. That method builds the
// button's onClick lambda as `new <lambda>(dispatcher, state, flag)` and hands
// it to the Hawkins button; the lambda, when invoked, dispatches the skip to
// the player. Pressing Skip is therefore just invoking that lambda.
//
// This patch calls the extension at the moment the lambda is built, passing
// the live lambda. The extension reads the state the lambda carries and, if it
// is an intro or a recap the user chose, invokes the lambda on the main thread
// — the same thing a tap does. No seek method is reconstructed; the app's own
// onClick is replayed.
//
// Anchors, all resolved per build so obfuscated names need no hand-editing:
//   - the method, by the stable string "skipCreditsButtonTestTag";
//   - the lambda, by its constructor shape (_, Ljava/lang/Object;, B);
//   - the intro and recap state classes, by the singleton loaded right before
//     each label resource (SKIP INTRO, SKIP RECAP);
//   - the lambda's state field, as its only Object field.
//
// The SKIP INTRO / SKIP RECAP string-resource IDs shift when Netflix adds or
// removes resources (0x7f140902 / 0x7f140903 on 9.92.0 and 9.93.0, 0x7f140905 /
// 0x7f140906 on 9.94.0, 0x7f140904 / 0x7f140905 on 9.95.0, 0x7f1408fc /
// 0x7f1408fe on 9.96.0, where a short "SKIP" label 0x7f1408fd sits between
// them), and Netflix strips resource names, so there is no name to resolve them
// by. The pairs overlap
// (0x7f140905 is SKIP INTRO on 9.94.0 and SKIP RECAP on 9.95.0), so a build's
// pair is the one whose two IDs both appear in the skip button method. Add the
// new pair here when a build shifts them again.
private const val SKIPPER =
    "Lsemicoloncolonel/mobilestream/extension/netflix/misc/NetflixAutoSkipper;"

/** SKIP INTRO and SKIP RECAP label IDs, one pair per build. */
private val SKIP_LABEL_PAIRS = listOf(
    0x7f140902L to 0x7f140903L,
    0x7f140905L to 0x7f140906L,
    0x7f140904L to 0x7f140905L,
    0x7f1408fcL to 0x7f1408feL,
)

internal object SkipButtonFingerprint : Fingerprint(
    strings = listOf("skipCreditsButtonTestTag"),
)

private fun stub(name: String, returnType: String) =
    Fingerprint(definingClass = SKIPPER, name = name, returnType = returnType)

@Suppress("unused")
val autoSkipPatch = bytecodePatch(
    name = "Auto-skip (experimental)",
    description = "Automatically presses Skip Intro and Skip Recap. Each can be turned off on its " +
        "own. Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    val intros by booleanOption(
        key = "skipIntros",
        default = true,
        title = "Skip intros",
        description = "Automatically presses Skip Intro.",
        required = true,
    )
    val recaps by booleanOption(
        key = "skipRecaps",
        default = true,
        title = "Skip recaps",
        description = "Automatically presses Skip Recap.",
        required = true,
    )

    execute {
        val method = SkipButtonFingerprint.methodOrNull
            ?: throw PatchException("Netflix skip button method not found")
        val instructions = method.implementation!!.instructions.toList()

        // The onClick lambda: new-instance + <init>(interface, Object, byte).
        val initIndex = instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_DIRECT &&
                ((instruction as ReferenceInstruction).reference as? MethodReference)?.let { reference ->
                    reference.name == "<init>" &&
                        reference.parameterTypes.map { it.toString() }.let { parameters ->
                            parameters.size == 3 &&
                                parameters[1] == "Ljava/lang/Object;" &&
                                parameters[2] == "B"
                        }
                } == true
        }
        if (initIndex < 0) throw PatchException("Netflix skip onClick lambda not found")
        val init = instructions[initIndex] as FiveRegisterInstruction
        val onClickRegister = init.registerC
        val lambdaType = ((instructions[initIndex] as ReferenceInstruction).reference as MethodReference)
            .definingClass

        // Hand the live onClick lambda to the extension, right after it is built.
        method.addInstruction(
            initIndex + 1,
            "invoke-static/range { v$onClickRegister .. v$onClickRegister }, " +
                "$SKIPPER->onSkipCta(Ljava/lang/Object;)V",
        )

        // The intro/recap state classes: the Kotlin-object singleton loaded
        // right before each skip label, found by its self-typed static field
        // (named INSTANCE on 9.92/9.93, R8-renamed to a letter on 9.94). The
        // nearest such field before the label is the state object. Converted to
        // a dotted runtime class name.
        val literals = instructions.mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }.toSet()
        val (introLabel, recapLabel) = SKIP_LABEL_PAIRS
            .filter { (intro, recap) -> intro in literals && recap in literals }
            .singleOrNull()
            ?: throw PatchException("Netflix skip labels: expected one known pair in the skip button method")

        fun stateClassFor(label: Long): String {
            val labelIndex = instructions.indexOfFirst {
                it is WideLiteralInstruction && it.wideLiteral == label
            }
            for (i in labelIndex downTo 0) {
                val instruction = instructions[i]
                if (instruction.opcode == Opcode.SGET_OBJECT) {
                    val field = (instruction as ReferenceInstruction).reference as FieldReference
                    if (field.type == field.definingClass) {
                        return field.definingClass.removePrefix("L").removeSuffix(";").replace('/', '.')
                    }
                }
            }
            throw PatchException("Netflix skip state class not found near label")
        }

        // The lambda's state field: its only Object-typed field.
        val stateFieldName = classDefBy(lambdaType).fields
            .singleOrNull { it.type == "Ljava/lang/Object;" }
            ?.name
            ?: throw PatchException("Netflix skip lambda state field not found")

        fun bool(name: String, on: Boolean?) =
            stub(name, "Z").method.returnEarly(
                "const/4 v0, ${if (on == true) "0x1" else "0x0"}\nreturn v0",
            )
        fun text(name: String, value: String) =
            stub(name, "Ljava/lang/String;").method.returnEarly(
                "const-string v0, \"$value\"\nreturn-object v0",
            )

        bool("skipIntros", intros)
        bool("skipRecaps", recaps)
        text("introClass", stateClassFor(introLabel))
        text("recapClass", stateClassFor(recapLabel))
        text("stateField", stateFieldName)
    }
}
