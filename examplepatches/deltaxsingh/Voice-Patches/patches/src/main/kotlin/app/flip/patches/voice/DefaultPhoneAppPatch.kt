package app.flip.patches.voice

import app.flip.patches.voice.Constants.COMPATIBILITY_GOOGLE_VOICE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.xml.XmlElement
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXT = "app.flip.voicedialer.extension"
private const val VOICEDIALER_CRASH_LOG = "Lapp/flip/voicedialer/extension/CrashLog;"
private const val EMERGENCY_PKG = "app.flip.emergency"
private const val EMERGENCY_HANDLER = "Lapp/flip/emergency/EmergencyCallHandler;"

/**
 * Google Voice's EMERGENCY_CARRIER_CALL callback: builds an ACTION_DIAL tel: Intent and launches it.
 * Uniquely identified by (Z)V + "android.intent.action.DIAL" + "tel".
 */
internal object VoiceEmergencyDialFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf(
        "tel",
        "android.intent.action.DIAL",
    ),
)

/**
 * Google Voice's E911 test-number check ("+1933" in US/CA), invoked at the start of Voice's
 * emergency number classification. Hooking this lets Android's TelephonyManager.isEmergencyNumber()
 * (including adb emergency-number-test-mode) and the optional custom testEmergencyNumber setting
 * flow through Voice's real emergency call path.
 */
internal object VoiceEmergencyNumberCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf(
        "+1933",
        "US",
        "CA",
    ),
)

/**
 * Internal sub-patch bundling extensions/emergency.mpe and hooking Google Voice's emergency call
 * detection & handoff in bytecode, while leaving the prebuilt voicedialer.mpe untouched.
 */
private val emergencyCallOverridePatch = patch {
    dependsOn(gmsCoreSupportPatch, shizukuSupportPatch)

    execute {
        // region Hook 1: Intercept Voice's own emergency carrier-call ACTION_DIAL handoff.
        VoiceEmergencyDialFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val dialActionIndex = instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "android.intent.action.DIAL"
            }
            if (dialActionIndex < 0) {
                throw IllegalStateException("ACTION_DIAL string not found in emergency handoff method")
            }

            // Replace the static helper call (Context, Intent) -> void that launches ACTION_DIAL.
            val launchIndex = (dialActionIndex + 1 until instructions.size).firstOrNull { i ->
                val insn = instructions[i]
                if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) {
                    return@firstOrNull false
                }
                val ref = (insn as ReferenceInstruction).reference as? MethodReference ?: return@firstOrNull false
                ref.returnType == "V" &&
                    ref.parameterTypes.size == 2 &&
                    ref.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                    ref.parameterTypes[1].toString() == "Landroid/content/Intent;"
            } ?: throw IllegalStateException("Emergency ACTION_DIAL launcher call not found")

            val launchInsn = instructions[launchIndex]
            val replacement = when (launchInsn) {
                is FiveRegisterInstruction ->
                    "invoke-static { v${launchInsn.registerC}, v${launchInsn.registerD} }, " +
                        "$EMERGENCY_HANDLER->onVoiceEmergencyDial(Landroid/content/Context;Landroid/content/Intent;)V"
                is RegisterRangeInstruction ->
                    "invoke-static/range { v${launchInsn.startRegister} .. v${launchInsn.startRegister + 1} }, " +
                        "$EMERGENCY_HANDLER->onVoiceEmergencyDial(Landroid/content/Context;Landroid/content/Intent;)V"
                else -> throw IllegalStateException("Unexpected invoke instruction format: ${launchInsn.opcode}")
            }
            replaceInstruction(launchIndex, replacement)

            // Do not abort an emergency call if the boolean permission-granted parameter (p1) is false
            // (e.g. when PROCESS_OUTGOING_CALLS or READ_PHONE_STATE is denied); our handler still tries
            // TelecomManager.placeCall -> Shizuku -> stock dialer without requiring those permissions.
            val grantedParamReg = implementation!!.registerCount - 1
            for (i in 0 until dialActionIndex) {
                val insn = instructions[i]
                if (insn.opcode == Opcode.IF_EQZ && (insn as OneRegisterInstruction).registerA == grantedParamReg) {
                    replaceInstruction(i, "nop")
                    break
                }
                // Stop if another instruction reassigns the register holding p1.
                if (insn is OneRegisterInstruction && insn.registerA == grantedParamReg &&
                    insn.opcode != Opcode.IF_NEZ
                ) {
                    break
                }
            }
        }
        // endregion

        // region Hook 2: Route platform emergency numbers & optional test number through Voice's emergency path.
        VoiceEmergencyNumberCheckFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val testStrIndex = instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "+1933"
            }
            if (testStrIndex < 0) {
                throw IllegalStateException("+1933 string not found in emergency check method")
            }
            val strReg = (instructions[testStrIndex] as OneRegisterInstruction).registerA

            val equalsIndex = (testStrIndex + 1 until minOf(instructions.size, testStrIndex + 6)).firstOrNull { i ->
                val insn = instructions[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@firstOrNull false
                val ref = (insn as ReferenceInstruction).reference as? MethodReference ?: return@firstOrNull false
                ref.definingClass == "Ljava/lang/String;" && ref.name == "equals"
            } ?: throw IllegalStateException("String.equals not found after +1933")

            val equalsInsn = instructions[equalsIndex] as FiveRegisterInstruction
            val numReg = if (equalsInsn.registerC == strReg) equalsInsn.registerD else equalsInsn.registerC

            // strReg is immediately overwritten by `const-string v$strReg, "+1933"` when not taken,
            // so reusing it as our scratch register preserves all live registers.
            addInstructions(
                testStrIndex,
                """
                invoke-static/range { v$numReg .. v$numReg }, $EMERGENCY_HANDLER->isEmergencyOrTest(Ljava/lang/String;)Z
                move-result v$strReg
                if-eqz v$strReg, :morphe_not_emergency
                const/16 v$strReg, 0x1
                return v$strReg
                :morphe_not_emergency
                nop
                """.trimIndent(),
            )
        }
        // endregion
    }
}

/**
 * Makes Voice eligible for Android's "Phone app" role (RoleManager.ROLE_DIALER), which needs:
 * an activity handling ACTION_DIAL (with and without a tel: number) and an InCallService
 * that provides the in-call UI.
 *
 * The dialer & in-call UI classes come from the prebuilt voicedialer extension, while emergency
 * call interception (TelecomManager.placeCall -> Shizuku CALL_PRIVILEGED -> guarded 5x power SOS
 * -> stock system dialer) comes from the extensions/emergency module.
 */
@Suppress("unused")
val defaultPhoneAppPatch = patch(
    name = "Default phone app",
    description = "Lets Google Voice be chosen as the default phone app (Settings > Apps > Default apps > " +
        "Phone app). Tapping a phone number opens Voice, carrier calls get a basic in-call screen, and " +
        "911 / emergency calls are placed directly over the cellular network (with Shizuku and stock-dialer fallbacks).",
) {
    compatibleWith(COMPATIBILITY_GOOGLE_VOICE)

    // Renames the package first, registers shared Shizuku support once, and hooks Voice's emergency flow.
    dependsOn(gmsCoreSupportPatch, shizukuSupportPatch, emergencyCallOverridePatch)

    extendWith("extensions/voicedialer.mpe")

    val testEmergencyNumberOption = stringOption(
        key = "testEmergencyNumber",
        default = "",
        title = "Test emergency number (optional)",
        description = "Optional non-emergency phone number to treat as an emergency call for safely testing " +
            "the override without ADB (never triggers 5x-power Emergency SOS). Can also be set or cleared " +
            "live anytime inside Patch settings. Leave blank for normal use.",
        required = false,
    ) { it == null || it.isBlank() || it.any(Char::isDigit) }

    execute {
        // Disable legacy voicedialer CrashLog file output (flip-voice-patch-log.txt).
        // Leave CrashLog$$ExternalSyntheticApiModelOutline0 untouched (used by VoiceInCallService).
        if (classDefByOrNull(VOICEDIALER_CRASH_LOG) != null) {
            val disabledMethods = setOf("install", "log", "error", "write", "appendToDownloads")
            mutableClassDefByOrNull(VOICEDIALER_CRASH_LOG)?.methods
                ?.filter { it.returnType == "V" && it.name in disabledMethods }
                ?.forEach { it.returnEarly() }
        }

        val rawTestNumber = testEmergencyNumberOption.value?.trim().orEmpty()
        val cleanedTestNumber = buildString {
            rawTestNumber.removePrefix("tel:").trim().forEach { c ->
                if (c in '0'..'9' || c == '*' || c == '#' || (c == '+' && isEmpty())) {
                    append(c)
                }
            }
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            val application = manifest.elements("application").first()

            fun XmlElement.add(tag: String, vararg attrs: Pair<String, String>, init: XmlElement.() -> Unit = {}) =
                appendChild(tag) {
                    attrs.forEach { (k, v) -> setAttribute(k, v) }
                    init()
                }

            fun XmlElement.filter(actions: List<String>, categories: List<String> = emptyList(), scheme: String? = null) =
                add("intent-filter") {
                    actions.forEach { add("action", "android:name" to it) }
                    (listOf("android.intent.category.DEFAULT") + categories).forEach {
                        add("category", "android:name" to it)
                    }
                    if (scheme != null) add("data", "android:scheme" to scheme)
                }

            // Permissions needed for the in-call screen and direct emergency placement.
            val existing = manifest.elements("uses-permission").mapNotNull { it.attribute("android:name") }.toSet()
            listOf(
                "android.permission.USE_FULL_SCREEN_INTENT",
                "android.permission.POST_NOTIFICATIONS",
                "android.permission.VIBRATE",
                "android.permission.CALL_PHONE",
            ).filterNot { it in existing }.forEach { permission ->
                root.insertChild(application.index, "uses-permission") {
                    setAttribute("android:name", permission)
                }
            }

            // Package visibility (Android 11+) for discovering the preloaded stock Phone/Emergency dialer.
            val queries = root.children("queries").firstOrNull()
                ?: root.insertChild(application.index, "queries")
            queries.add("intent") {
                add("action", "android:name" to "android.intent.action.DIAL")
                add("data", "android:scheme" to "tel")
            }
            queries.add("intent") {
                add("action", "android:name" to "android.intent.action.DIAL_EMERGENCY")
            }

            application.add(
                "meta-data",
                "android:name" to "$EMERGENCY_PKG.ENABLED",
                "android:value" to "true",
            )

            // Optional test emergency number metadata (prefixed with "tel:" so AAPT2 keeps it as a String).
            if (cleanedTestNumber.isNotEmpty()) {
                application.add(
                    "meta-data",
                    "android:name" to "$EMERGENCY_PKG.TEST_NUMBER",
                    "android:value" to "tel:$cleanedTestNumber",
                )
            }

            // Handles ACTION_DIAL / ACTION_VIEW (tel:): overrides emergency numbers and forwards everything else
            // to voicedialer's DialActivity.
            application.add(
                "activity",
                "android:name" to "$EMERGENCY_PKG.EmergencyDialActivity",
                "android:exported" to "true",
                "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                "android:excludeFromRecents" to "true",
            ) {
                filter(listOf("android.intent.action.DIAL"))
                filter(listOf("android.intent.action.DIAL"), scheme = "tel")
                filter(
                    listOf("android.intent.action.VIEW", "android.intent.action.DIAL"),
                    listOf("android.intent.category.BROWSABLE"),
                    "tel",
                )
            }

            // Kept from voicedialer.mpe for non-emergency tel: forwarding.
            application.add(
                "activity",
                "android:name" to "$EXT.DialActivity",
                "android:exported" to "false",
                "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                "android:excludeFromRecents" to "true",
            )

            application.add(
                "activity",
                "android:name" to "$EXT.InCallActivity",
                "android:exported" to "false",
                "android:launchMode" to "singleTask",
                "android:showWhenLocked" to "true",
                "android:turnScreenOn" to "true",
                "android:excludeFromRecents" to "true",
            )

            application.add(
                "service",
                "android:name" to "$EXT.VoiceInCallService",
                "android:exported" to "true",
                "android:permission" to "android.permission.BIND_INCALL_SERVICE",
            ) {
                add("meta-data", "android:name" to "android.telecom.IN_CALL_SERVICE_UI", "android:value" to "true")
                add("meta-data", "android:name" to "android.telecom.IN_CALL_SERVICE_RINGING", "android:value" to "true")
                add("intent-filter") { add("action", "android:name" to "android.telecom.InCallService") }
            }
        }
    }
}
