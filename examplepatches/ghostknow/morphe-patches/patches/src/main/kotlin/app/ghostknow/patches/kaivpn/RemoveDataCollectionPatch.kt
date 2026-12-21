package app.ghostknow.patches.kaivpn

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_KAIVPN
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** The four ad-unit config keys written by the remote-config parser. */
private val AD_UNIT_KEYS = listOf(
    "AD_UNIT_BEFORE_CONNECT",
    "AD_UNIT_SPLASH",
    "AD_UINT_BANNER",
    "AD_UNIT_REWARDED",
)

/** Prefix of the built-in AdMob test-unit defaults baked into the app. */
private const val TEST_AD_UNIT_PREFIX = "ca-app-pub-3940256099942544"

/** String constant inside the UMP form-loading step (unique to its method). */
private const val UMP_FORM_RESOURCE_STRING =
    "Failed to load and cache a form due to null consent form resources."

/**
 * Remove the app's data collection.
 *
 * Kai VPN (a v2rayNG-based client) collects data through four independent
 * channels; this patch disables all of them:
 *
 * 1. **Firebase + FCM** — `MainApp.onCreate` initializes FirebaseApp (which
 *    discovers and registers Analytics, Crashlytics, Installations, Sessions,
 *    In-App Messaging, Remote Config, Abt and the datatransport layer) and then
 *    registers the FCM token listeners. A `goto` is inserted after the
 *    `w = this` store so the whole block is skipped; MMKV and the v2rayNG
 *    settings init below it are kept. Nothingphones home to Google anymore.
 *
 * 2. **AdMob ad requests** — the remote-config parser stores the four ad-unit
 *    IDs (`AD_UNIT_BEFORE_CONNECT`, `AD_UNIT_SPLASH`, `AD_UINT_BANNER`,
 *    `AD_UNIT_REWARDED`) and the ad-unit getter maps each placement to its key
 *    with built-in test-unit defaults. The stored values are forced to `"nil"`
 *    and the getter is made to always return `"nil"`, so every ad manager
 *    treats all placements as "no unit" and never issues a request. (The
 *    pre-connect interstitial then fails fast through its normal error path
 *    and the connect flow continues without an ad.)
 *
 * 3. **Google UMP consent form** — the app asks the User Messaging Platform
 *    for consent info and shows a GDPR consent form before continuing. Both
 *    display paths are neutralized: the consent-decision method is forced onto
 *    its "no form needed" branch, and the inline form step is forced onto its
 *    skip branch.
 *
 * All targets are located by stable string constants and instruction shapes
 * (the app is R8-obfuscated), so the patch survives re-obfuscation between
 * releases. It fails fast with a clear error if a shape changes.
 */
@Suppress("unused")
val removeDataCollectionPatch = patch(
    name = "Remove data collection",
    description = "Skips the Firebase/FCM initialization (Analytics, Crashlytics, Installations, Sessions, In-App Messaging, Remote Config), disables all AdMob ad requests, and skips the Google UMP consent form.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_KAIVPN)
    execute {
        skipFirebaseAndFcmInit()
        nilOutAdUnitConfig()
        nilOutAdUnitReader()
        skipUmpConsentForm()
    }
}

/**
 * 1. Skip the FirebaseApp.initializeApp + FirebaseMessaging block in
 * `MainApp.onCreate` by jumping over it to the MMKV init that follows.
 */
private fun skipFirebaseAndFcmInit() {
    val mainApp = classDefBy("Larrow/spaces/app/MainApp;")
    val mutableMainApp = mutableClassDefBy(mainApp)
    val onCreate = mutableMainApp.methods.firstOrNull { it.name == "onCreate" }
        ?: throw PatchException("MainApp.onCreate not found.")
    val instructions = onCreate.instructions

    // `w = this` — the only sput-object into a MainApp-typed static field.
    val storeIndex = instructions.indexOfFirst { instruction ->
        instruction is ReferenceInstruction &&
            instruction.opcode == Opcode.SPUT_OBJECT &&
            (instruction.reference as? FieldReference)?.definingClass == "Larrow/spaces/app/MainApp;"
    }
    // The MMKV.q(MainApp) call right after the Firebase + FCM block.
    val mmkvIndex = instructions.indexOfFirst { instruction ->
        instruction is ReferenceInstruction &&
            instruction.opcode == Opcode.INVOKE_STATIC &&
            (instruction.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Lcom/tencent/mmkv/MMKV;" &&
                    reference.parameterTypes.singleOrNull() == "Larrow/spaces/app/MainApp;"
            } == true
    }
    if (storeIndex < 0 || mmkvIndex <= storeIndex) {
        throw PatchException("Could not locate the MainApp.onCreate Firebase/FCM block.")
    }
    onCreate.addInstructionsWithLabels(
        storeIndex + 1,
        "goto :kaivpn_no_telemetry",
        ExternalLabel("kaivpn_no_telemetry", instructions[mmkvIndex]),
    )
}

/**
 * 2a. Force the four ad-unit values stored by the remote-config parser to
 * `"nil"`: the iget that loads each config-bean field is replaced with a
 * `const-string "nil"` into the same register.
 */
private fun nilOutAdUnitConfig() {
    val (classDef, method) = findMethodByStrings(
        requiredStrings = AD_UNIT_KEYS,
        excludedContains = listOf(TEST_AD_UNIT_PREFIX),
    ) ?: throw PatchException("Could not locate the ad-unit config writer method.")
    val mutableMethod = findMutableMethod(mutableClassDefBy(classDef).methods, method)
    val instructions = mutableMethod.instructions
    for (key in AD_UNIT_KEYS) {
        val keyIndex = instructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                instruction.opcode == Opcode.CONST_STRING &&
                (instruction.reference as? StringReference)?.getString() == key
        }
        if (keyIndex < 0) {
            throw PatchException("Ad-unit key $key not found in the config writer method.")
        }
        // The value stored under the key is the next iget-object (the config
        // bean field) within a few instructions.
        val igetIndex = ((keyIndex + 1)..minOf(keyIndex + 8, instructions.lastIndex)).firstOrNull { index ->
            instructions[index] is ReferenceInstruction && instructions[index].opcode == Opcode.IGET_OBJECT
        } ?: throw PatchException("Could not locate the ad-unit value load for $key.")
        val destinationRegister = (instructions[igetIndex] as TwoRegisterInstruction).registerA
        mutableMethod.replaceInstruction(
            igetIndex,
            constStringInstruction(destinationRegister, "nil"),
        )
    }
}

/**
 * 2b. Force the ad-unit getter to always return `"nil"`: every placement
 * (splash, before-connect, banner, rewarded) resolves to "no unit", so the ad
 * managers skip all loads even when the config keys are missing.
 */
private fun nilOutAdUnitReader() {
    val (classDef, method) = findMethodByStrings(
        requiredStrings = AD_UNIT_KEYS,
        requiredAnyContains = listOf(TEST_AD_UNIT_PREFIX),
    ) ?: throw PatchException("Could not locate the ad-unit reader method.")
    val mutableMethod = findMutableMethod(mutableClassDefBy(classDef).methods, method)
    mutableMethod.addInstructions(
        0,
        """
        const-string v0, "nil"
        return-object v0
        """.trimIndent(),
    )
}

/**
 * 3. Skip the Google UMP consent form on both of its display paths.
 *
 * Path A (the consent-decision method): it reads the stored consent status and
 * decides whether to show the form. The synchronized read of the "config
 * ready" boolean is forced to true so the only live path reaches the decision,
 * and the status register is forced to 1 (a "no form needed" value) right
 * before the comparison, making the first check always take the proceed path.
 *
 * Path B (the inline form step): it loads the privacy-options requirement and
 * shows the form unless it equals 2 (NOT_REQUIRED). The `const/4 vY, 0x2`
 * comparison setup is replaced with a copy of the requirement register into
 * itself's comparison pair, so the equality check is always true and the step
 * always skips.
 */
private fun skipUmpConsentForm() {
    skipUmpDecisionForm()
    skipUmpInlineFormStep()
}

private fun skipUmpDecisionForm() {
    val (classDef, method) = findMethodByStrings(
        requiredStrings = listOf("is_pub_misconfigured", "consent_status"),
    ) ?: throw PatchException("Could not locate the UMP consent decision method.")
    val mutableMethod = findMutableMethod(mutableClassDefBy(classDef).methods, method)
    val instructions = mutableMethod.instructions

    // Force the "config ready" boolean read to true so the decision always
    // goes through the consent-status path (the alternative path skips the
    // status load entirely). The read sits inside a synchronized block, so
    // validate it by the monitor-exit that immediately follows.
    val readyReadIndex = instructions.indices.firstOrNull { index ->
        val instruction = instructions[index]
        instruction is ReferenceInstruction &&
            instruction.opcode == Opcode.IGET_BOOLEAN &&
            (instruction.reference as? FieldReference)?.type == "Z" &&
            instructions.getOrNull(index + 1)?.opcode == Opcode.MONITOR_EXIT
    }
    if (readyReadIndex == null) {
        throw PatchException("Could not locate the UMP config-ready boolean read.")
    }
    val readyRegister = (instructions[readyReadIndex] as TwoRegisterInstruction).registerA
    mutableMethod.replaceInstruction(readyReadIndex, constantInstruction(readyRegister, 0x1))

    // Force the consent-status register to 1 right before the first comparison.
    // Shape: const-string "consent_status" -> getInt -> move-result vX -> const/4 vY, 0x1
    val consentStatusIndex = instructions.indexOfFirst { instruction ->
        instruction is ReferenceInstruction &&
            instruction.opcode == Opcode.CONST_STRING &&
            (instruction.reference as? StringReference)?.getString() == "consent_status"
    }
    if (consentStatusIndex < 0) {
        throw PatchException("Could not locate the consent_status lookup.")
    }
    val moveResultIndex = consentStatusIndex + 2
    val moveResult = instructions[moveResultIndex]
    if (moveResult !is OneRegisterInstruction ||
        instructions.getOrNull(moveResultIndex + 1)?.opcode != Opcode.CONST_4
    ) {
        throw PatchException("Unexpected shape after the consent_status lookup.")
    }
    val statusRegister = moveResult.registerA
    mutableMethod.addInstructions(moveResultIndex + 1, constantInstruction(statusRegister, 0x1))
}

private fun skipUmpInlineFormStep() {
    val (classDef, method) = findMethodByStrings(
        requiredStrings = listOf(UMP_FORM_RESOURCE_STRING),
    ) ?: throw PatchException("Could not locate the UMP form step method.")
    val mutableMethod = findMutableMethod(mutableClassDefBy(classDef).methods, method)
    val instructions = mutableMethod.instructions

    val resourceIndex = instructions.indexOfFirst { instruction ->
        instruction is ReferenceInstruction &&
            instruction.opcode == Opcode.CONST_STRING &&
            (instruction.reference as? StringReference)?.getString() == UMP_FORM_RESOURCE_STRING
    }
    if (resourceIndex < 0) {
        throw PatchException("Could not locate the UMP form resource check.")
    }

    // Scan backwards for the shape: [iget int field] [const/4 vY, ?]
    // [if-eq regX, vY] — the privacy-requirement check that gates the form.
    // (An int field read uses the plain IGET opcode, not IGET_OBJECT.)
    for (index in (resourceIndex - 1) downTo 1) {
        val candidate = instructions[index]
        if (candidate.opcode != Opcode.CONST_4) continue
        val previous = instructions[index - 1]
        val next = instructions[index + 1]
        if (previous !is ReferenceInstruction) continue
        if (previous.opcode != Opcode.IGET && previous.opcode != Opcode.IGET_OBJECT) continue
        if ((previous.reference as? FieldReference)?.type != "I") continue
        if (next.opcode != Opcode.IF_EQ) continue
        val requirementRegister = (previous as TwoRegisterInstruction).registerA
        val comparedRegister = (candidate as OneRegisterInstruction).registerA
        val nextTwoReg = next as TwoRegisterInstruction
        if (nextTwoReg.registerA != requirementRegister ||
            nextTwoReg.registerB != comparedRegister
        ) {
            continue
        }
        // Copy the requirement value into the compared register so the
        // equality check is always true and the form step always skips.
        mutableMethod.replaceInstruction(index, "move/from16 v$comparedRegister, v$requirementRegister")
        return
    }
    throw PatchException("Could not locate the UMP privacy-requirement check.")
}

/**
 * Find the method whose `const-string` constants contain every [requiredStrings]
 * value, at least one string containing any [requiredAnyContains] value, and no
 * string containing any [excludedContains] value.
 */
private fun findMethodByStrings(
    requiredStrings: List<String> = emptyList(),
    requiredAnyContains: List<String> = emptyList(),
    excludedContains: List<String> = emptyList(),
): Pair<ClassDef, Method>? {
    val seed = requiredStrings.firstOrNull() ?: requiredAnyContains.firstOrNull() ?: return null
    for (classDef in classDefByStrings(seed)) {
        for (method in classDef.methods) {
            val strings = method.instructionsOrNull
                ?.mapNotNull { instruction ->
                    (instruction as? ReferenceInstruction)?.reference as? StringReference
                }
                ?.map { it.getString() }
                ?: continue
            if (requiredStrings.all { it in strings } &&
                requiredAnyContains.all { contains -> strings.any { it.contains(contains) } } &&
                excludedContains.none { contains -> strings.any { it.contains(contains) } }
            ) {
                return classDef to method
            }
        }
    }
    return null
}

private fun findMutableMethod(methods: Iterable<MutableMethod>, source: Method): MutableMethod =
    methods.firstOrNull {
        it.name == source.name &&
            it.parameterTypes == source.parameterTypes &&
            it.returnType == source.returnType
    } ?: throw PatchException("Could not re-find the matched method for patching.")

private fun constantInstruction(register: Int, value: Int): String {
    val registerName = "v$register"
    return if (register <= 15) "const/4 $registerName, $value" else "const $registerName, $value"
}

private fun constStringInstruction(register: Int, value: String): String =
    "const-string v$register, \"$value\""
