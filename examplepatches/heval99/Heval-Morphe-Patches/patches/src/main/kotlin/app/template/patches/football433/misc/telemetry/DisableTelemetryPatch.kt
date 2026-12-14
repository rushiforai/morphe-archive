package app.template.patches.football433.misc.telemetry

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FOOTBALL433_EXPERIMENTAL
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

// Sentry Android's documented manifest kill switch. sentry_flutter starts the Android SDK from
// Dart (through JNI, SentryAndroid.init with an options callback); the SDK reads the manifest
// before that callback runs, Dart never calls setEnabled, and Sentry.init stops when isEnabled()
// is false. Dart's Sentry hub sends its envelopes through the native SDK, so they are dropped too.
// The app ships no SentryInitProvider. SentryPerformanceProvider and SentryNdkPreloadProvider
// stay in the manifest: they only record app-start timing and preload the NDK library, and send
// nothing on their own once the SDK is disabled.
internal const val SENTRY_ENABLED_KEY = "io.sentry.enabled"

// Dart's value for "no Branch data collection": only deterministic deep linking is left, the
// SDK's own replacement for disableTracking(true).
internal const val BRANCH_ATTRIBUTION_NONE = "NONE"

private const val BRANCH_ATTRIBUTION_ARGUMENT = "branchAttributionLevel"

private const val COPY_ON_WRITE_LIST = "Ljava/util/concurrent/CopyOnWriteArrayList;"

/** Sets io.sentry.enabled=false under `<application>`. */
private val disableSentryManifestPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_FOOTBALL433_EXPERIMENTAL)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val applications = doc.getElementsByTagName("application")
            if (applications.length == 0) throw PatchException("AndroidManifest.xml has no <application>")
            val application = applications.item(0) as Element

            // Overwrite in place should a later build ship the key; only direct children count.
            val metas = application.getElementsByTagName("meta-data")
            val meta = (0 until metas.length)
                .mapNotNull { metas.item(it) as? Element }
                .firstOrNull { it.parentNode == application && it.getAttribute("android:name") == SENTRY_ENABLED_KEY }
                ?: doc.createElement("meta-data").also {
                    it.setAttribute("android:name", SENTRY_ENABLED_KEY)
                    application.appendChild(it)
                }
            meta.setAttribute("android:value", "false")
        }
    }
}

private fun Instruction.methodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.stringRef(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.fieldRef(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.typeRef(): String? =
    ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

/** What step 2 needs to repeat UXCam's "verification failed" dispatch inside addVerificationListener. */
private class UxcamFailedDispatch(
    val addListener: MutableMethod,
    val listener: String,
    val resultField: String,
    val result: String,
    val answer: String,
    val answerOpcode: String,
)

/**
 * UXCam.addVerificationListener(listener) adds the listener to a CopyOnWriteArrayList field. The
 * SDK's failure dispatch is the one method that iterates that field and, per listener, runs
 * check-cast <interface>; check-cast <impl>; iget-object <impl>-><field>:<Result>;
 * sget-object Boolean.FALSE; invoke <Result>->success(Object) (the success dispatch answers TRUE).
 */
private fun BytecodePatchContext.uxcamVerificationFailedDispatch(): UxcamFailedDispatch {
    val addListener = mutableClassDefBy(UXCAM).methods.singleOrNull {
        it.name == "addVerificationListener" && it.returnType == "V" && it.parameterTypes.size == 1 &&
            AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
    } ?: throw PatchException("Disable telemetry: no concrete static void $UXCAM->addVerificationListener(listener)")
    val listenerInterface = addListener.parameterTypes[0].toString()

    val addInsns = addListener.implementation!!.instructions.toList()
    val add = addInsns.indexOfFirst {
        it.methodRef()?.let { ref -> ref.definingClass == COPY_ON_WRITE_LIST && ref.name == "add" } == true
    }
    val listField = addInsns.take(add.coerceAtLeast(0)).lastOrNull { it.opcode == Opcode.IGET_OBJECT }?.fieldRef()
    if (add < 0 || listField == null || listField.type != COPY_ON_WRITE_LIST) {
        throw PatchException("Disable telemetry: $UXCAM->addVerificationListener does not add to a CopyOnWriteArrayList field")
    }

    val found = mutableListOf<Pair<String, UxcamFailedDispatch>>()
    classDefForEach { classDef ->
        classDef.methods.forEach methods@{ method ->
            val insns = method.implementation?.instructions?.toList() ?: return@methods
            if (insns.none { it.opcode == Opcode.IGET_OBJECT && it.fieldRef() == listField }) return@methods
            for (i in 0 until insns.size - 4) {
                val implType = insns[i + 1].typeRef()
                val resultField = insns[i + 2].fieldRef()
                val answer = insns[i + 4].methodRef()
                if (insns[i].opcode != Opcode.CHECK_CAST || insns[i].typeRef() != listenerInterface ||
                    insns[i + 1].opcode != Opcode.CHECK_CAST || implType == null ||
                    insns[i + 2].opcode != Opcode.IGET_OBJECT || resultField?.definingClass != implType ||
                    insns[i + 3].opcode != Opcode.SGET_OBJECT ||
                    insns[i + 3].fieldRef()?.let { it.definingClass == "Ljava/lang/Boolean;" && it.name == "FALSE" } != true ||
                    insns[i + 4].opcode !in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_INTERFACE) || answer == null ||
                    answer.definingClass != resultField.type || answer.returnType != "V" ||
                    answer.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/Object;")
                ) continue
                found += "${classDef.type}->${method.name}" to UxcamFailedDispatch(
                    addListener,
                    implType,
                    resultField.name,
                    resultField.type,
                    answer.name,
                    if (insns[i + 4].opcode == Opcode.INVOKE_VIRTUAL) "invoke-virtual" else "invoke-interface",
                )
            }
        }
    }
    return found.singleOrNull()?.second ?: throw PatchException(
        "Disable telemetry: expected one UXCam verification-failed dispatch over $listField, found ${found.map { it.first }}",
    )
}

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables analytics, session recording and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_FOOTBALL433_EXPERIMENTAL)

    // 1. Sentry, through its manifest switch.
    dependsOn(disableSentryManifestPatch)

    execute {
        // 2. UXCam: addVerificationListener answers "verification failed" to the listener at once
        // and does not register it. The flutter_uxcam plugin registers its listener on every
        // start (startWithConfiguration, startWithKey) and the listener completes the Dart future,
        // so Dart gets its failure answer (false) while step 3 keeps the SDK from starting.
        // Since 2.3.674 R8 inlines the listener's callbacks into the SDK's dispatch (the
        // OnVerificationListener interface has no methods left), so the hook repeats the SDK's
        // own failure dispatch: cast the listener to its only implementation, read its Result,
        // answer Boolean.FALSE.
        val dispatch = uxcamVerificationFailedDispatch()
        val addListener = dispatch.addListener
        val locals = addListener.implementation!!.registerCount - 1
        if (locals < 2) {
            throw PatchException("Disable telemetry: $UXCAM->addVerificationListener has only $locals locals")
        }
        addListener.addInstructionsWithLabelsChecked(
            0,
            """
                instance-of v0, p0, ${dispatch.listener}
                if-eqz v0, :done
                move-object v0, p0
                check-cast v0, ${dispatch.listener}
                iget-object v0, v0, ${dispatch.listener}->${dispatch.resultField}:${dispatch.result}
                sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                ${dispatch.answerOpcode} {v0, v1}, ${dispatch.result}->${dispatch.answer}(Ljava/lang/Object;)V
                :done
                return-void
            """.trimIndent(),
        )

        // 3. UXCam's own static start API (every startWithKey / startWithConfiguration /
        // startNewSession overload, including the plugin's startWithKey path) returns at once.
        val uxcamStatics = mutableClassDefBy(UXCAM).methods.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                method.name.startsWith("start") && method.implementation != null
        }
        for (required in listOf("startWithConfigurationCrossPlatform", "startApplicationWithKeyForCordova", "startWithKey")) {
            if (uxcamStatics.none { it.name == required }) {
                throw PatchException("Disable telemetry: no concrete static void $UXCAM->$required")
            }
        }
        uxcamStatics.forEach { it.returnEarly() }

        // 4. Airship: the config builder's analyticsEnabled getter answers false, the SDK's
        // documented analyticsEnabled = false. Events are no longer stored or uploaded and the
        // event feed for in-app automation triggers stays empty; channel registration and push
        // are separate and keep working.
        val analyticsGetter = mutableClassDefBy(AIRSHIP_CONFIG_BUILDER).methods.singleOrNull {
            it.name == "getAnalyticsEnabled" && it.parameterTypes.isEmpty() && it.returnType == "Z" &&
                it.implementation != null
        } ?: throw PatchException("Disable telemetry: no $AIRSHIP_CONFIG_BUILDER->getAnalyticsEnabled()Z")
        analyticsGetter.returnEarly(false)

        // 5. Branch: both reads of the Dart "branchAttributionLevel" argument (init and
        // setConsumerProtectionAttributionLevel) get "NONE", so Branch disables tracking before
        // the plugin lets the session start (notifyNativeToInit) and a later Dart call cannot
        // raise the level again. Since 2.3.674 R8 inlines both readers into the plugin's
        // onMethodCall, hoists the argument's key string and unboxes the BranchAttributionLevel
        // enum, so a read is found as MethodCall.argument(String) -> move-result-object vR whose
        // vR (after an optional check-cast to String) reaches the unboxed
        // BranchAttributionLevel.valueOf(String)I in a straight line. "NONE" goes into vR right
        // after the read, so an empty argument (init skips the level then) becomes NONE too.
        val levelValueOf = BranchAttributionLevelValueOfFingerprint.method
        val valueOfSignature = levelValueOf.definingClass to levelValueOf.name
        val branchHandlers = BranchAttributionLevelFingerprint.matchAllOrNull().orEmpty()
        val branchSites = branchHandlers.flatMap { match ->
            val method = match.method
            val insns = method.implementation!!.instructions.toList()
            insns.indices.filter { index ->
                val ref = insns[index].methodRef()
                insns[index].opcode == Opcode.INVOKE_STATIC && ref != null &&
                    (ref.definingClass to ref.name) == valueOfSignature &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") && ref.returnType == "I"
            }.map { valueOf ->
                val describe = "${match.classDef.type}->${method.name} at $valueOf"
                val argument = (insns[valueOf] as FiveRegisterInstruction).registerC
                // Walk back to the instruction that last wrote the argument register (a
                // check-cast to String keeps the value); the instructions walked past must be
                // plain fall-through, checked below.
                var read = valueOf - 1
                while (read >= 0) {
                    val insn = insns[read]
                    val writes = insn is OneRegisterInstruction && insn.opcode.setsRegister() &&
                        (insn.registerA == argument || (insn.opcode.setsWideRegister() && insn.registerA + 1 == argument))
                    if (writes && !(insn.opcode == Opcode.CHECK_CAST && insn.typeRef() == "Ljava/lang/String;")) break
                    read--
                }
                val result = insns.getOrNull(read)
                val call = insns.getOrNull(read - 1)
                val ref = call?.methodRef()
                if (result?.opcode != Opcode.MOVE_RESULT_OBJECT || call?.opcode != Opcode.INVOKE_VIRTUAL || ref == null ||
                    ref.definingClass != METHOD_CALL || ref.returnType != "Ljava/lang/Object;" ||
                    ref.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;")
                ) {
                    throw PatchException(
                        "Disable telemetry: $describe: the BranchAttributionLevel.valueOf argument v$argument does not come " +
                            "from MethodCall.argument(String); found ${call?.opcode} $ref, ${result?.opcode}",
                    )
                }
                val labelled = (read + 1..valueOf).filter { insns[it].location.labels.isNotEmpty() }
                if (labelled.isNotEmpty()) {
                    throw PatchException("Disable telemetry: $describe: branch targets $labelled lie between the read at $read and valueOf")
                }
                Triple(method, read + 1, argument)
            }
        }
        if (branchSites.size != 2) {
            throw PatchException(
                "Disable telemetry: expected 2 Branch \"$BRANCH_ATTRIBUTION_ARGUMENT\" reads (init and " +
                    "setConsumerProtectionAttributionLevel), found ${branchSites.size} in " +
                    "${branchHandlers.map { "${it.classDef.type}->${it.method.name}" }}",
            )
        }
        // Insert from the back, so the earlier indices stay valid.
        branchSites.sortedByDescending { it.second }.forEach { (method, index, register) ->
            method.addInstructionChecked(index, "const-string v$register, \"$BRANCH_ATTRIBUTION_NONE\"")
        }
    }
}
