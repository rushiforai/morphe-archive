package me.toidicakhia.patches.gnav.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.gnav.referencesDescriptorSubstring
import me.toidicakhia.patches.gnav.setRegisterConstAfter
import me.toidicakhia.patches.gnav.watch.SettingsLoadFingerprint
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY

private const val MAIN_ACTIVITY_DESCRIPTOR = "Lcom/gnavigation/mobile/MainActivity;"

internal object PrivacyConsentToStringFingerprint : Fingerprint(name = "toString", parameters = emptyList(),
    returnType = "Ljava/lang/String;", strings = listOf("PrivacyConsent(policyVersion="))

internal object PrivacyConsentRecordToStringFingerprint : Fingerprint(name = "toString", parameters = emptyList(),
    returnType = "Ljava/lang/String;", strings = listOf("PrivacyConsentRecord(version="))

internal object SignDisplaySwitchFingerprint : Fingerprint(parameters = emptyList(),
    returnType = "V", strings = listOf("maps.sign_display", "gnavi", "route"))

@Suppress("unused")
val gnavNavigationUxTweaksPatch = bytecodePatch(
    name = "Navigation & UX tweaks",
    description = "Optional navigation and UX tweaks: preserve unpaved road routing preference, auto-accept privacy consent checks, and force both road sign display sources.",
    default = false,
) {
    compatibleWith(GNAV_COMPATIBILITY)

    dependsOn(gnavBypassIntegrityPatch)

    val preserveUnpavedRoadSetting by booleanOption(
        key = "preserveUnpavedRoadSetting",
        default = true,
        title = "Preserve unpaved road setting",
        description = "Prevents G Navigation from resetting ALLOW/AVOID_LONG unpaved road routing preferences back to AVOID_ALL on settings load.",
    )

    val autoAcceptPrivacyConsent by booleanOption(
        key = "autoAcceptPrivacyConsent",
        default = false,
        title = "Auto-accept privacy consent",
        description = "Treats privacy consent checks and stored consent generation as accepted so first-run consent prompts and call service guards pass automatically.",
    )

    val forceRoadSignDisplay by booleanOption(
        key = "forceRoadSignDisplay",
        default = false,
        title = "Force road sign display",
        description = "Forces the remote road sign display feature switch to BOTH regardless of server-side configuration.",
    )

    execute {
        if (preserveUnpavedRoadSetting == true) {
            patchPreserveUnpavedRoadSetting()
        }
        if (autoAcceptPrivacyConsent == true) {
            patchAutoAcceptPrivacyConsent()
        }
        if (forceRoadSignDisplay == true) {
            patchForceRoadSignDisplay()
        }
    }
}

private fun BytecodePatchContext.patchPreserveUnpavedRoadSetting() {
    val method = SettingsLoadFingerprint.method
    val instructions = method.implementation?.instructions
        ?: throw PatchException("Missing implementation in settings loader ${method.definingClass}->${method.name}")

    val unpavedStrIdx = instructions.indexOfFirst { insn ->
        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "unpaved_roads"
    }
    if (unpavedStrIdx < 0) {
        throw PatchException("Failed to locate 'unpaved_roads' string in ${method.definingClass}->${method.name}")
    }

    val searchLimit = minOf(instructions.size - 2, unpavedStrIdx + 12)
    var moveResultIndex = -1
    for (idx in (unpavedStrIdx + 1) until searchLimit) {
        if (instructions[idx].opcode == Opcode.INVOKE_STATIC &&
            instructions[idx + 1].opcode == Opcode.MOVE_RESULT &&
            instructions[idx + 2].opcode == Opcode.IF_EQZ
        ) {
            val moveReg = (instructions[idx + 1] as? OneRegisterInstruction)?.registerA
            val branchReg = (instructions[idx + 2] as? OneRegisterInstruction)?.registerA
            if (moveReg != null && moveReg == branchReg) {
                moveResultIndex = idx + 1
                break
            }
        }
    }
    if (moveResultIndex < 0) {
        throw PatchException(
            "Failed to locate unpaved_roads set check (INVOKE_STATIC -> MOVE_RESULT -> IF_EQZ) in ${method.definingClass}->${method.name}",
        )
    }

    method.setRegisterConstAfter(moveResultIndex, 0)
}

internal fun resolveConsentGeneration(method: Method): String = method.implementation?.instructions
    ?.asSequence()
    ?.filterIsInstance<WideLiteralInstruction>()
    ?.map { it.wideLiteral }
    ?.firstOrNull { it > 0L }
    ?.toString()
    ?: throw PatchException(
        "Failed to resolve positive privacy consent generation literal in ${method.definingClass}->${method.name}",
    )

internal fun injectForceRoadSignDisplay(method: MutableMethod, stateFlowDesc: String,
    bothEnumDesc: String, setMethodDesc: String) {
    val registerCount = method.implementation?.registerCount
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    if (registerCount < 2) {
        throw PatchException(
            "Expected at least 2 registers in ${method.definingClass}->${method.name}, found $registerCount",
        )
    }
    method.addInstructions(
        0,
        """
            sget-object v0, $stateFlowDesc
            sget-object v1, $bothEnumDesc
            invoke-virtual {v0, v1}, $setMethodDesc
            return-void
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.patchAutoAcceptPrivacyConsent() {
    // 1. PrivacyConsent validity check ()Z -> true.
    val consentClass = mutableClassDefBy(PrivacyConsentToStringFingerprint.classDef.type)
    val consentType = consentClass.type
    val consentValidMethod = consentClass.methods.singleOrNull { m ->
        m.returnType == "Z" && m.parameterTypes.isEmpty()
    } ?: throw PatchException("Missing privacy consent validity check on $consentType")
    val consentGeneration = resolveConsentGeneration(consentValidMethod)
    consentValidMethod.returnEarly(true)

    // 2. MainActivity privacy consent check ()Z referencing PrivacyConsent -> true.
    val mainActivityClass = mutableClassDefBy(MAIN_ACTIVITY_DESCRIPTOR)
    val mainActivityConsentMethod = mainActivityClass.methods.singleOrNull { m ->
        m.returnType == "Z" && m.parameterTypes.isEmpty() && m.referencesDescriptorSubstring("$consentType->")
    } ?: throw PatchException("Missing privacy consent check on $MAIN_ACTIVITY_DESCRIPTOR referencing $consentType")
    mainActivityConsentMethod.returnEarly(true)

    // 3. PrivacyConsentRecord validity check ()Z -> true.
    val recordClass = mutableClassDefBy(PrivacyConsentRecordToStringFingerprint.classDef.type)
    val recordType = recordClass.type
    val recordValidMethod = recordClass.methods.singleOrNull { m ->
        m.returnType == "Z" && m.parameterTypes.isEmpty()
    } ?: throw PatchException("Missing privacy consent record validity check on $recordType")
    recordValidMethod.returnEarly(true)

    // 4 & 5. Static Context helper class: (Context)Z -> true and (Context)String -> consentGeneration.
    val helperCandidates = ArrayList<ClassDef>()
    classDefForEach { classDef ->
        val matchesConsentCheck = classDef.methods.any { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "Z" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                m.referencesDescriptorSubstring("$recordType->")
        }
        if (matchesConsentCheck) {
            helperCandidates.add(classDef)
        }
    }
    val helperClassDef = helperCandidates.singleOrNull()
        ?: throw PatchException(
            "Expected single privacy consent helper class referencing $recordType, found ${helperCandidates.size}",
        )
    val helperClass = mutableClassDefBy(helperClassDef)

    val hasConsentMethod = helperClass.methods.singleOrNull { m ->
        AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.returnType == "Z" &&
            m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString() == "Landroid/content/Context;" &&
            m.referencesDescriptorSubstring("$recordType->")
    } ?: throw PatchException("Missing static (Context)Z privacy consent check on ${helperClass.type}")
    hasConsentMethod.returnEarly(true)

    val generationMethod = helperClass.methods.singleOrNull { m ->
        AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.returnType == "Ljava/lang/String;" &&
            m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString() == "Landroid/content/Context;" &&
            m.referencesDescriptorSubstring("$recordType->")
    } ?: throw PatchException("Missing static (Context)String privacy consent generation getter on ${helperClass.type}")
    generationMethod.addInstructions(
        0,
        """
            const-string v0, "$consentGeneration"
            return-object v0
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.patchForceRoadSignDisplay() {
    val method = SignDisplaySwitchFingerprint.method
    val instructions = method.implementation?.instructions
        ?: throw PatchException("Missing implementation in sign display switch ${method.definingClass}->${method.name}")

    val stateFlowField = instructions
        .firstOrNull { it.opcode == Opcode.SGET_OBJECT }
        ?.let { (it as? ReferenceInstruction)?.reference as? FieldReference }
        ?: throw PatchException("Failed to resolve StateFlow field in ${method.definingClass}->${method.name}")

    val bothEnumField = instructions
        .asSequence()
        .filter { it.opcode == Opcode.SGET_OBJECT }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        .firstOrNull { it.name == "BOTH" }
        ?: throw PatchException("Failed to resolve BOTH enum field in ${method.definingClass}->${method.name}")

    val setMethod = instructions
        .asSequence()
        .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .firstOrNull { mr ->
            mr.definingClass == stateFlowField.type && mr.parameterTypes.size == 1 && mr.returnType == "V"
        }
        ?: throw PatchException(
            "Failed to resolve StateFlow setter on ${stateFlowField.type} in ${method.definingClass}->${method.name}",
        )

    val stateFlowDesc = "${stateFlowField.definingClass}->${stateFlowField.name}:${stateFlowField.type}"
    val bothEnumDesc = "${bothEnumField.definingClass}->${bothEnumField.name}:${bothEnumField.type}"
    val setParamsDesc = setMethod.parameterTypes.joinToString("") { it.toString() }
    val setMethodDesc = "${setMethod.definingClass}->${setMethod.name}($setParamsDesc)${setMethod.returnType}"

    injectForceRoadSignDisplay(method, stateFlowDesc, bothEnumDesc, setMethodDesc)
}
