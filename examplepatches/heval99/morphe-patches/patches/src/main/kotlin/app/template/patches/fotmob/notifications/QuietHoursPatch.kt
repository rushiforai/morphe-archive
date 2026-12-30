package app.template.patches.fotmob.notifications

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.fotmob.spoiler.fieldRef
import app.template.patches.fotmob.spoiler.methodRef
import app.template.patches.fotmob.spoiler.stringRef
import app.template.patches.fotmob.spoiler.writesRegister
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeatureKind
import app.template.patches.shared.hevalcontrols.HevalListFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val QUIET_ALERTS = "Lapp/template/extension/fotmob/QuietAlerts;"

/** FotMob's own "mute all alerts" setting. */
internal const val ALERTS_MUTED = "DB_ALERTS_MUTED"

internal val QUIET_HOURS = HevalListFeature(
    id = "fotmob.quiet_hours",
    name = "Quiet hours",
    description = "Between two times you pick, alerts are dropped and the live match notification pauses.",
    category = FotMobControlsCategory.NOTIFICATIONS,
    keywords = "night sleep mute do not disturb schedule",
    kind = HevalFeatureKind.HOURS,
)

/** The dispatcher of every push message (245: zqb.h, 246: pvb.h): it reads the setting once and hands it to the handler of each kind. */
internal object PushDispatcherFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("Got exception while processing push notification with bundle ", "newsAlert", "syncRequest"),
)

/** The live match notification's worker keeps its name; one method (j) reads the setting twice. */
internal const val LIVE_UPDATE_WORKER = "Lcom/fotmob/android/feature/liveupdate/worker/LiveUpdateWorker;"

/** Only from 246 on: the constructor that lists FotMob's old preferences next to their new key objects. */
internal object MutedKeyFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf(ALERTS_MUTED),
)

/** Schedules the live update worker (245: az7.i): static (Context, seconds, match to restore or null)V; a new request replaces the last. */
internal object LiveUpdateWakeUpFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "J", "Ljava/lang/String;"),
    strings = listOf("live-update-wake-up", "Scheduling Live Update wake-up in %s seconds"),
)

/** The key object of the setting: the last static field that [table] loads before the setting's old name. */
internal fun mutedKey(table: Method): FieldReference {
    val code = table.implementation!!.instructions.toList()
    val name = code.indexOfFirst { it.stringRef() == ALERTS_MUTED }
    return code.take(name.coerceAtLeast(0)).lastOrNull { it.opcode == Opcode.SGET_OBJECT }?.fieldRef()
        ?: throw PatchException("${table.definingClass}: no key object before \"$ALERTS_MUTED\"")
}

/** The one ()Z of [settings] that asks for [key]. */
internal fun mutedGetter(settings: ClassDef, key: FieldReference): Method = settings.methods.filter { method ->
    method.returnType == "Z" && method.parameterTypes.isEmpty() && method.implementation?.instructions?.any {
        it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.let { field -> field.definingClass == key.definingClass && field.name == key.name } == true
    } == true
}.singleOrNull() ?: throw PatchException("${settings.type}: expected one getter of ${key.name}")

/**
 * The `move-result` of every read of the setting in [method]: a call of [getter] (246), or without one (245) a
 * `getBoolean("DB_ALERTS_MUTED", ..)`, where the key's register must still hold the string at the read.
 */
internal fun mutedReads(method: Method, getter: Method?): List<Int> {
    val code = method.implementation?.instructions?.toList() ?: return emptyList()
    val calls = if (getter != null) {
        code.indices.filter { index ->
            code[index].methodRef()?.let { it.definingClass == getter.definingClass && it.name == getter.name && it.returnType == "Z" && it.parameterTypes.isEmpty() } == true
        }
    } else {
        val key = code.indices.singleOrNull { code[it].stringRef() == ALERTS_MUTED } ?: return emptyList()
        val register = (code[key] as OneRegisterInstruction).registerA
        val end = (key + 1 until code.size).firstOrNull { code[it].writesRegister(register) } ?: code.size
        (key + 1 until end).filter { index ->
            val call = code[index] as? FiveRegisterInstruction ?: return@filter false
            call.opcode == Opcode.INVOKE_VIRTUAL && call.registerD == register && call.methodRef()?.let {
                it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z")
            } == true
        }
    }
    return calls.map { it + 1 }.filter { code.getOrNull(it)?.opcode == Opcode.MOVE_RESULT }
}

private fun MutableMethod.checkedReads(getter: Method?, expected: Int): List<Int> {
    val reads = mutedReads(this, getter)
    if (reads.size != expected) throw PatchException("$definingClass->$name reads \"$ALERTS_MUTED\" ${reads.size} times, expected $expected")
    reads.forEach { requireNoBranchTargetAt(it + 1, "quiet hours") }
    return reads
}

/** Sends the answer at each of [reads] through QuietAlerts.[helper], in its own register. */
private fun MutableMethod.addQuietHours(reads: List<Int>, helper: String) = reads.sortedDescending().forEach { read ->
    val v = "v${(instructions.toList()[read] as OneRegisterInstruction).registerA}"
    addInstructionsChecked(read + 1, "invoke-static/range { $v .. $v }, $QUIET_ALERTS->$helper(Z)Z\nmove-result $v")
}

// 2026-12-24. Quiet hours answer for FotMob's own "mute all alerts" setting, so FotMob itself drops the alert the way it
// does when its user mutes them (sync messages still work), and stops the live match notification. Muted alerts end that
// notification's worker until the user unmutes them, so QuietAlerts.mutedLive also books FotMob's own wake-up for the end
// of the quiet hours. Only the two places that decide about an alert ask; the setting's row, the quick tile and its
// dialogs keep showing the user's own choice.
@Suppress("unused")
val quietHoursPatch = fotMobControls.featurePatch(QUIET_HOURS, default = true) {
    val wakeUp = mutableClassDefBy(QUIET_ALERTS).methods.single { it.name == "wakeUp" }
    val schedule = LiveUpdateWakeUpFingerprint.method
    if (!AccessFlags.STATIC.isSet(schedule.accessFlags)) throw PatchException("$schedule is not static")
    val dispatcher = PushDispatcherFingerprint.method
    val getter = MutedKeyFingerprint.methodOrNull?.let { table -> mutedKey(table).let { mutedGetter(classDefBy(it.definingClass), it) } }
    val worker = mutableClassDefBy(LIVE_UPDATE_WORKER).methods.singleOrNull { mutedReads(it, getter).isNotEmpty() }
        ?: throw PatchException("$LIVE_UPDATE_WORKER: expected one method that reads \"$ALERTS_MUTED\"")
    val pushReads = dispatcher.checkedReads(getter, 1)
    val liveReads = worker.checkedReads(getter, 2)
    dispatcher.addQuietHours(pushReads, "muted")
    worker.addQuietHours(liveReads, "mutedLive")
    // The same parameters, the long in p1 and p2.
    wakeUp.addInstructionsChecked(
        0,
        "invoke-static/range { p0 .. p3 }, ${schedule.definingClass}->${schedule.name}(Landroid/content/Context;JLjava/lang/String;)V",
    )
}
