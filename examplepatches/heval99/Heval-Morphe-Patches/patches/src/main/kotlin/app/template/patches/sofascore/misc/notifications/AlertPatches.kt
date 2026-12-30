package app.template.patches.sofascore.misc.notifications

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalFeatureKind
import app.template.patches.shared.hevalcontrols.HevalListFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_ALERTS
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import app.template.patches.sofascore.countries.methodReference
import app.template.patches.sofascore.spoiler.FcmMessageReceivedFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal val QUIET_HOURS = HevalListFeature(
    id = "sofascore.quiet_hours",
    name = "Quiet hours",
    description = "Keeps alerts silent between two times you pick.",
    category = SofascoreControlsCategory.NOTIFICATIONS,
    kind = HevalFeatureKind.HOURS,
    icon = "bell",
)

internal val ALERT_CHANNELS = HevalFeature(
    id = "sofascore.alert_channels",
    name = "Separate red card and penalty alerts",
    description = "Lets you give red card and penalty alerts their own sound in Android settings, once the first one arrived.",
    category = SofascoreControlsCategory.NOTIFICATIONS,
    default = false,
    icon = "bell",
)

// NotificationCompat.Builder.build(), with its implementation inlined by R8 (26.12.07: kmg.b): the only method that
// returns a Notification and names the androidx template extra.
internal object NotificationBuildFingerprint : Fingerprint(
    returnType = "Landroid/app/Notification;",
    parameters = listOf(),
    filters = listOf(string("androidx.core.app.extra.COMPAT_TEMPLATE")),
)

internal const val TTS_SETTING = "PREF_NOTIFICATION_TTS"
internal const val NOTIFICATION_SETTING = "Lcom/sofascore/model/notifications/NotificationSetting;"

internal fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun MutableMethod.result(call: Int, opcode: Opcode): Int {
    val move = instructions[call + 1]
    if (move.opcode != opcode) throw PatchException("$definingClass->$name does not keep the result of the call at $call")
    requireNoBranchTargetAt(call + 2, "alert hook")
    return (move as OneRegisterInstruction).registerA
}

// Every notification of the app is built by one androidx method. While it is a quiet hour that method first sets the
// builder's own silent flag (setSilent; its field is the one androidx reads before it moves a notification to its
// "silent" group), and the push receiver takes "read alerts out loud" for off.
@Suppress("unused")
val quietHoursPatch = sofascoreControls.featurePatch(
    QUIET_HOURS,
    description = "Adds a setting that keeps alerts silent between two times you pick.",
    default = true,
) {
    classDefBy(SOFASCORE_ALERTS)
    val build = NotificationBuildFingerprint.method
    val builder = build.definingClass
    val created = build.instructions.first { it.opcode == Opcode.NEW_INSTANCE }
    val worker = ((created as ReferenceInstruction).reference as TypeReference).type
    val init = classDefBy(worker).methods.single { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(builder) }
    val silent = init.implementation!!.instructions.takeWhile { it.string() != "silent" }.also {
        if (it.size == init.implementation!!.instructions.count()) throw PatchException("$worker has no silent notifications")
    }.last { it.opcode == Opcode.IGET_BOOLEAN && ((it as ReferenceInstruction).reference as FieldReference).definingClass == builder }
        .let { (it as ReferenceInstruction).reference as FieldReference }

    val push = FcmMessageReceivedFingerprint.method
    val key = push.instructions.withIndex().filter { it.value.string() == TTS_SETTING }.map { it.index }.singleOrNull()
        ?: throw PatchException("the push receiver does not read $TTS_SETTING once")
    val read = (key + 1..key + 3).firstOrNull { push.instructions[it].methodReference()?.name == "getBoolean" }
        ?: throw PatchException("the push receiver does not read $TTS_SETTING as a switch")
    val spoken = push.result(read, Opcode.MOVE_RESULT)

    push.addInstructionsChecked(
        read + 2,
        """
            invoke-static/range { v$spoken .. v$spoken }, $SOFASCORE_ALERTS->speaks(Z)Z
            move-result v$spoken
        """.trimIndent(),
    )

    // v0 is free at the start; the flag is written only during a quiet hour, so a silent alert stays silent.
    build.requireNoBranchTargetAt(0, "Quiet hours")
    build.addInstructionsWithLabelsChecked(
        0,
        """
            invoke-static { }, $SOFASCORE_ALERTS->quiet()Z
            move-result v0
            if-eqz v0, :heval_stock
            iput-boolean v0, p0, ${silent.definingClass}->${silent.name}:${silent.type}
        """.trimIndent(),
        ExternalLabel("heval_stock", build.instructions[0]),
    )
}

// The push receiver asks the alert's setting for its channel once, checks that the channel is not blocked and builds the
// notification with it. Alerts.channelFor answers the alert's own channel instead, for these two alerts only.
@Suppress("unused")
val alertChannelsPatch = sofascoreControls.featurePatch(
    ALERT_CHANNELS,
    description = "Adds a switch that gives red card and penalty alerts their own Android channels.",
    default = true,
) {
    classDefBy(SOFASCORE_ALERTS)
    if (classDefBy(NOTIFICATION_SETTING).methods.none { it.name == "getName" && it.parameterTypes.isEmpty() }) {
        throw PatchException("$NOTIFICATION_SETTING has no getName()")
    }
    val push = FcmMessageReceivedFingerprint.method
    val insns = push.instructions
    val asks = insns.indices.filter {
        insns[it].methodReference()?.let { call -> call.definingClass == NOTIFICATION_SETTING && call.name == "getChannelId" } == true
    }
    val ask = asks.singleOrNull() ?: throw PatchException("the push receiver asks for an alert's channel ${asks.size} times, expected once")
    val setting = (insns[ask] as FiveRegisterInstruction).registerC
    val channel = push.result(ask, Opcode.MOVE_RESULT_OBJECT)
    val lookup = (ask + 2..ask + 5).firstOrNull {
        insns[it].methodReference()?.let { call -> call.definingClass == "Landroid/app/NotificationManager;" && call.name == "getNotificationChannel" } == true
    }?.let { insns[it] as FiveRegisterInstruction }
    if (lookup == null || lookup.registerD != channel) throw PatchException("the push receiver does not look the alert's channel up")

    push.addInstructionsChecked(
        ask + 2,
        """
            invoke-static { v$setting, v$channel, v${lookup.registerC} }, $SOFASCORE_ALERTS->channelFor(Ljava/lang/Object;Ljava/lang/String;Landroid/app/NotificationManager;)Ljava/lang/String;
            move-result-object v$channel
        """.trimIndent(),
    )
}
