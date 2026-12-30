package app.template.patches.sofascore.misc.notifications

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_DELAYED_ALERTS
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import app.template.patches.sofascore.countries.methodReference
import app.template.patches.sofascore.misc.animations.ReleaseAppOnCreateFingerprint
import app.template.patches.sofascore.spoiler.FcmMessageReceivedFingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

/** The "Delay alerts" choice (stock is "Normal"): one option per time; DelayedAlerts reads the ids. */
internal val DELAY_ALERTS_FEATURES: List<HevalFeature> = listOf(
    "30s" to "30 seconds",
    "1m" to "1 minute",
    "2m" to "2 minutes",
    "3m" to "3 minutes",
    "5m" to "5 minutes",
).map { (id, title) ->
    HevalFeature(
        id = "sofascore.delay_alerts_$id",
        name = title,
        description = "Shows match alerts this much later, or a bit after that while the phone sleeps.",
        category = SofascoreControlsCategory.NOTIFICATIONS,
        default = false,
        icon = "clock",
        choice = "Delay alerts",
    )
}

private const val REMOTE_MESSAGE = "Lcom/google/firebase/messaging/RemoteMessage;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val SPOKEN_TEXT = "TALK_STRING"

private val START_SPEECH = ImmutableMethodReference(
    SOFASCORE_DELAYED_ALERTS,
    "startSpeech",
    listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    "V",
)

/**
 * A match push waits as a whole and comes back through the same onMessageReceived, so everything the app and the
 * other alert patches decide (spoilers, quiet hours, channel, reading aloud, replacing an earlier alert) is decided
 * when it is shown. The rules are in DelayedAlerts and AlertQueue.
 */
@Suppress("unused")
val delayAlertsPatch = bytecodePatch(
    name = "Delay alerts",
    description = "Adds a setting that shows match alerts later, so a goal alert does not beat your TV stream.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        classDefBy(SOFASCORE_DELAYED_ALERTS)

        // Validate every site before the first edit.
        val push = FcmMessageReceivedFingerprint.method
        val remoteMessage = classDefBy(REMOTE_MESSAGE)
        val bundle = remoteMessage.fields.filter { it.type == BUNDLE && !AccessFlags.STATIC.isSet(it.accessFlags) }.singleOrNull()
            ?: throw PatchException("$REMOTE_MESSAGE has no single Bundle field (the message)")
        // DelayedAlerts builds the message again with this constructor.
        if (remoteMessage.methods.none { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(BUNDLE) && AccessFlags.PUBLIC.isSet(it.accessFlags) }) {
            throw PatchException("$REMOTE_MESSAGE cannot be made from a Bundle")
        }
        val starts = push.instructions.withIndex().filter { (_, insn) ->
            insn.methodReference()?.let { it.name == "startForegroundService" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Intent;") } == true
        }.map { it.index }
        val start = starts.singleOrNull() ?: throw PatchException("the push receiver starts ${starts.size} services, expected the read-aloud one")
        val call = push.instructions[start]
        if (call.opcode != Opcode.INVOKE_VIRTUAL || push.instructions[start + 1].opcode == Opcode.MOVE_RESULT_OBJECT ||
            push.instructions.subList(maxOf(start - 5, 0), start).none { it.string() == SPOKEN_TEXT }
        ) throw PatchException("the push receiver does not start the read-aloud service as expected")
        val onCreate = ReleaseAppOnCreateFingerprint.method
        onCreate.requireNoBranchTargetAt(0, "Delay alerts")
        push.requireNoBranchTargetAt(0, "Delay alerts")

        // 1. The read-aloud service: Android may refuse to start it for a held alert, then the extension speaks.
        val registers = call as FiveRegisterInstruction
        push.implementation!!.replaceInstruction(
            start,
            BuilderInstruction35c(Opcode.INVOKE_STATIC, 2, registers.registerC, registers.registerD, 0, 0, 0, START_SPEECH),
        )

        // 2. A held push ends the method at its start, where no local register holds anything yet.
        push.addInstructionsWithLabelsChecked(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p1
                iget-object v1, v1, $REMOTE_MESSAGE->${bundle.name}:$BUNDLE
                invoke-static { v0, v1 }, $SOFASCORE_DELAYED_ALERTS->holds(Landroid/app/Service;$BUNDLE)Z
                move-result v0
                if-eqz v0, :heval_stock
                return-void
            """.trimIndent(),
            ExternalLabel("heval_stock", push.instructions[0]),
        )

        // 3. Alarms are gone after a reboot: the app's start asks again for alerts still held.
        onCreate.addInstructionsChecked(
            0,
            "invoke-static/range {p0 .. p0}, $SOFASCORE_DELAYED_ALERTS->init(Landroid/app/Application;)V",
        )

        DELAY_ALERTS_FEATURES.forEach { sofascoreControls.register(it) }
    }
}
