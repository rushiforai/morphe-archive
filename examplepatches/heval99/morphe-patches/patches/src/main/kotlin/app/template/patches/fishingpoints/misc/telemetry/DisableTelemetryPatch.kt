package app.template.patches.fishingpoints.misc.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FISHINGPOINTS
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val ADJUST = "Lcom/adjust/sdk/Adjust;"

/**
 * Turns off Firebase Analytics, Crashlytics, Sessions and Performance, keeps Adjust from starting,
 * opts Amplitude out and stops Facebook App Events, the install ping and advertiser ID collection.
 * CleverTap stays: it delivers the app's push notifications and in-app messages. RevenueCat and
 * Superwall (purchases, paywalls) are not touched.
 */
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_FISHINGPOINTS)

    execute {
        // 1. Firebase Analytics (and the ad ID), Crashlytics, Sessions and Performance read as off, as
        // the manifest switches would set them but in the bytecode (no resource re-encode, rule 12).
        // AppClass.onCreate turns Crashlytics collection on at runtime; the arbiter getter forced
        // false still wins over that override.
        forceFirebaseManifestSwitches(
            app = "Fishing Points",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = true,
        )

        // 2. Adjust: AppClass.onCreate's initSdk is the only start, so the SDK never runs. Without
        // it every Adjust static returns at once (no activity handler); trackEvent, the app's
        // other call, returns early too so it does not log an error per event. The getAdid
        // callback is only queued; the app uses it for attribution and never waits on it.
        val adjust = mutableClassDefBy(ADJUST)
        for ((name, parameter) in listOf("initSdk" to "Lcom/adjust/sdk/AdjustConfig;", "trackEvent" to "Lcom/adjust/sdk/AdjustEvent;")) {
            adjust.methods.singleOrNull {
                it.name == name && AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null &&
                    it.parameterTypes.map(CharSequence::toString) == listOf(parameter)
            }?.returnEarly() ?: throw PatchException("Disable telemetry: no static $ADJUST->$name($parameter)")
        }

        // 3. Amplitude: every read of the client's opt-out flag in its instance methods answers
        // true, the SDK's own setOptOut(true) path: logEvent returns -1 before an event is built or
        // stored, and the upload (updateServer) returns before sending. The flag is found in the
        // logEvent as the boolean field of its own class read right after the log line and guarding
        // the -1 return. The static accessor and the init that loads the stored value keep their
        // real reads, so the stored opt-out is not rewritten.
        val logEvent = AmplitudeLogEventFingerprint.method
        val logCode = logEvent.implementation!!.instructions.toList()
        val logLine = logCode.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string?.startsWith("Logged event to Amplitude") == true
        }
        val optOutRead = (logLine + 1 until logCode.size).firstOrNull { logCode[it].opcode == Opcode.IGET_BOOLEAN }
            ?: throw PatchException("Disable telemetry: no opt-out read after the log line in ${logEvent.definingClass}->${logEvent.name}")
        val optOut = (logCode[optOutRead] as ReferenceInstruction).reference as FieldReference
        val guard = logCode.subList(optOutRead + 1, minOf(optOutRead + 5, logCode.size))
        if (optOut.definingClass != logEvent.definingClass || optOut.type != "Z" ||
            guard.none { it.opcode == Opcode.CONST_WIDE_16 && (it as NarrowLiteralInstruction).narrowLiteral == -1 } ||
            guard.none { it.opcode == Opcode.RETURN_WIDE }
        ) {
            throw PatchException("Disable telemetry: Amplitude opt-out guard not found in ${logEvent.definingClass}->${logEvent.name} ($optOut)")
        }
        val optOutReaders = mutableClassDefBy(logEvent.definingClass).methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.name != "<init>" && method.implementation != null &&
                method.implementation!!.instructions.any { it.readsField(optOut) }
        }
        val logEventParameters = logEvent.parameterTypes.map(CharSequence::toString)
        if (optOutReaders.none { it.name == logEvent.name && it.parameterTypes.map(CharSequence::toString) == logEventParameters } ||
            optOutReaders.size < 2
        ) {
            throw PatchException("Disable telemetry: expected the Amplitude logEvent and upload to read $optOut, found ${optOutReaders.map { it.name }}")
        }
        for (method in optOutReaders) {
            val implementation = method.implementation!!
            implementation.instructions.withIndex()
                .filter { (_, insn) -> insn.readsField(optOut) }
                .map { (index, insn) -> index to (insn as TwoRegisterInstruction).registerA }
                .forEach { (index, register) ->
                    // const/16 keeps the 2-unit width of the iget; registerA of an iget is 4-bit.
                    implementation.replaceInstruction(index, BuilderInstruction21s(Opcode.CONST_16, register, 1))
                }
        }

        // 4. Facebook: the SDK stays initialized (App Links deferred deep links), but the automatic
        // App Events decision and the advertiser-ID getter answer false (the manifest values; the
        // app switches both on at runtime), every App Event is dropped in the core logEvent and the
        // activateApp install ping returns at once.
        FacebookAutoLogDecisionFingerprint.method.returnEarly(false)

        val settingsInit = FacebookUserSettingsInitFingerprint.method
        val settingsCode = settingsInit.implementation!!.instructions.toList()
        val advertiserKey = settingsCode.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "com.facebook.sdk.AdvertiserIDCollectionEnabled"
        }
        val advertiserField = settingsCode.drop(advertiserKey + 1).firstOrNull { it.opcode == Opcode.SPUT_OBJECT }
            ?.let { (it as ReferenceInstruction).reference as FieldReference }
            ?.takeIf { it.definingClass == settingsInit.definingClass }
            ?: throw PatchException("Disable telemetry: no advertiser-ID setting field in ${settingsInit.definingClass}")
        val advertiserGetters = mutableClassDefBy(settingsInit.definingClass).methods.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.any {
                    it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference.sameField(advertiserField)
                } == true
        }
        (advertiserGetters.singleOrNull()
            ?: throw PatchException("Disable telemetry: expected one advertiser-ID getter in ${settingsInit.definingClass}, found ${advertiserGetters.map { it.name }}"))
            .returnEarly(false)

        FacebookLogEventFingerprint.method.returnEarly()
        FacebookPublishInstallFingerprint.method.returnEarly()
    }
}

private fun Reference.sameField(field: FieldReference) =
    this is FieldReference && definingClass == field.definingClass && name == field.name && type == field.type

private fun Instruction.readsField(field: FieldReference) =
    opcode == Opcode.IGET_BOOLEAN && (this as ReferenceInstruction).reference.sameField(field)
