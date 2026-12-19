package app.template.patches.lequipe.telemetry

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_LEQUIPE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PIANO_TAG = "PianoAnalyticsSender"
private val PIANO_ENTITIES = setOf(
    "Lfr/amaury/entitycore/stats/StatEntity;",
    "Lfr/amaury/entitycore/PublisherEntity;",
)

/** `sget-object <Unit INSTANCE>` for this build's (R8-renamed) kotlin.Unit. */
private fun BytecodePatchContext.unitInstance(): String {
    val unit = KotlinUnitToStringFingerprint.classDef
    val instance = unit.fields.filter { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == unit.type }
    if (instance.size != 1) {
        throw PatchException("Disable telemetry (L'Équipe): expected one Unit INSTANCE field in ${unit.type}, found ${instance.map { it.name }}")
    }
    return "${unit.type}->${instance.single().name}:${unit.type}"
}

/** A suspend function returns Unit at once (never COROUTINE_SUSPENDED, so the caller just goes on). */
private fun MutableMethod.returnUnit(unit: String) {
    addInstructionsChecked(
        0,
        """
            sget-object v0, $unit
            return-object v0
        """,
    )
}

private fun MutableMethod.holdsString(value: String) = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == value
} == true

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics, crash reporting and tracking."
) {
    compatibleWith(COMPATIBILITY_LEQUIPE)

    execute {
        // 1. Firebase Analytics, Crashlytics, Sessions and Performance, as the values the SDKs read
        // from the manifest. The deactivated flag also wins over the consent listener that turns
        // collection on later. Push (Messaging) and Remote Config are left alone.
        forceFirebaseManifestSwitches(app = "L'Équipe", analytics = true, crashlytics = true, sessions = true, performance = true)

        val unit = unitInstance()

        // 2. Chartbeat: the SDK is never set up, and the app's wrapper (user status, page view, left
        // view) returns Unit at once.
        ChartbeatSetupFingerprint.method.returnEarly()
        listOf(ChartbeatUserStatusFingerprint, ChartbeatTrackViewFingerprint, ChartbeatLeftViewFingerprint)
            .forEach { it.method.returnUnit(unit) }

        // 3. Piano Analytics: every suspend send method of the app's sender (page, click, publisher
        // and media events) returns Unit at once. Each must take a stat or publisher entity, except
        // the media-event anchor, so an unknown method that shares the tag fails the patch.
        val anchor = PianoMediaEventFingerprint.method
        val sender = mutableClassDefBy(PianoMediaEventFingerprint.classDef.type)
        val senders = sender.methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Ljava/lang/Object;" &&
                method.implementation != null && method.holdsString(PIANO_TAG)
        }
        val unknown = senders.filter { method ->
            !(method.name == anchor.name && method.parameterTypes.map(CharSequence::toString) == anchor.parameterTypes.map(CharSequence::toString)) &&
                method.parameterTypes.none { it.toString() in PIANO_ENTITIES }
        }
        if (senders.size < 2 || unknown.isNotEmpty()) {
            throw PatchException(
                "Disable telemetry (L'Équipe): unexpected Piano sender methods in ${sender.type}: " +
                    "${senders.map { it.name }} (without an entity: ${unknown.map { it.name }})",
            )
        }
        senders.forEach { it.returnUnit(unit) }

        // 4. Facebook app events (explicit, purchase and automatic). The consent flow is untouched.
        FacebookLogEventFingerprint.method.returnEarly()
        FacebookAutoLogFingerprint.method.returnEarly(false)
    }
}
