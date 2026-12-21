package me.toidicakhia.patches.gnav.watch

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.gnav.integrity.computeLiveness
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.gnav.integrity.instructionReadRegisters
import me.toidicakhia.patches.gnav.referencesDescriptorSubstring
import me.toidicakhia.patches.gnav.referencesString
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY

internal object MiFitnessHostVerifyFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf(
        "com.xiaomi.wearable",
        "SHA-256",
    ),
    custom = { method, _ ->
        val params = method.parameterTypes
        val matchesSignature = (params.size == 1 && params[0].toString() == "I") ||
            (params.size == 2 && params[0].toString() == "Landroid/content/Context;" && params[1].toString() == "I")
        matchesSignature &&
            method.referencesDescriptorSubstring(
                "Landroid/content/pm/PackageManager;->getPackagesForUid(I)[Ljava/lang/String;",
            )
    },
)

internal object XiaomiModelUnsupportedFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/String;"),
    returnType = "Z",
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            (
                method.referencesString("^REDMI ?WATCH ?5 ?(?:ACTIVE|LITE)") ||
                    method.referencesString("^(?:REDMI ?)?(?:WATCH|BAND|COLOR) ?(?:.*[ \\d])?(?:ACTIVE|LITE)\\b")
                )
    },
)

internal object SettingsLoadFingerprint : Fingerprint(
    parameters = emptyList(),
    strings = listOf(
        "unpaved_roads",
        "AVOID_LONG",
        "mifitness_tools_unlocked",
    ),
)

@Suppress("unused")
val gnavUnlockMiFitnessPatch = bytecodePatch(
    name = "Unlock Mi Fitness host & watch models",
    description = "Allows modded or alternate-signed Mi Fitness hosts, removes the Xiaomi/Redmi watch model blocklist, and optionally defaults hidden Mi Fitness tools to enabled.",
    default = true,
) {
    compatibleWith(GNAV_COMPATIBILITY)

    dependsOn(gnavBypassIntegrityPatch)

    val enableHiddenToolsOption by booleanOption(
        key = "enableHiddenTools",
        default = true,
        title = "Enable hidden Mi Fitness tools",
        description = "Defaults the hidden Mi Fitness tools preference to ON when unset while keeping it user-toggleable.",
    )

    execute {
        MiFitnessHostVerifyFingerprint.method.returnEarly(true)
        XiaomiModelUnsupportedFingerprint.method.returnEarly(false)

        if (enableHiddenToolsOption == true) {
            patchMiFitnessHiddenToolsDefault(SettingsLoadFingerprint.method)
        }
    }
}

/**
 * Sets the default argument of `SharedPreferences.getBoolean("mifitness_tools_unlocked", false)` to `true`.
 *
 * - When `defaultValReg` is exclusively used by this call, updates its `const/4` initializer in place.
 * - When `defaultValReg` is also read between the initializer and `getBoolean` (but dead after `getBoolean`),
 *   inserts a dedicated `const/4 vR, 0x1` right before `getBoolean` so earlier defaults stay intact.
 * - When `defaultValReg` is still live after `getBoolean`, throws [PatchException] rather than mutating shared state.
 */
internal fun patchMiFitnessHiddenToolsDefault(settingsLoadMethod: MutableMethod): Boolean {
    val impl = settingsLoadMethod.implementation
        ?: throw PatchException(
            "Missing implementation in settings loader ${settingsLoadMethod.definingClass}->${settingsLoadMethod.name}",
        )
    val insns = impl.instructions.toList()

    val keyIdx = insns.indexOfFirst { insn ->
        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "mifitness_tools_unlocked"
    }
    if (keyIdx < 0) {
        throw PatchException(
            "Missing 'mifitness_tools_unlocked' string in ${settingsLoadMethod.definingClass}->${settingsLoadMethod.name}",
        )
    }

    val getBooleanIdx = ((keyIdx + 1)..minOf(keyIdx + 6, insns.lastIndex)).firstOrNull { idx ->
        val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
        ref != null &&
            ref.definingClass == "Landroid/content/SharedPreferences;" &&
            ref.name == "getBoolean" &&
            ref.parameterTypes.size == 2 &&
            ref.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            ref.parameterTypes[1].toString() == "Z" &&
            ref.returnType == "Z"
    } ?: throw PatchException(
        "Missing SharedPreferences.getBoolean(String, Z)Z after 'mifitness_tools_unlocked' in ${settingsLoadMethod.definingClass}->${settingsLoadMethod.name}",
    )

    val getBooleanInsn = insns[getBooleanIdx]
    val defaultValReg = when (getBooleanInsn) {
        is FiveRegisterInstruction -> {
            if (getBooleanInsn.registerCount != 3) {
                throw PatchException(
                    "Unexpected register count ${getBooleanInsn.registerCount} for getBoolean at index $getBooleanIdx",
                )
            }
            getBooleanInsn.registerE
        }
        is RegisterRangeInstruction -> {
            if (getBooleanInsn.registerCount != 3) {
                throw PatchException(
                    "Unexpected range register count ${getBooleanInsn.registerCount} for getBoolean at index $getBooleanIdx",
                )
            }
            getBooleanInsn.startRegister + 2
        }
        else -> throw PatchException(
            "Unsupported invoke instruction ${getBooleanInsn.opcode} for getBoolean at index $getBooleanIdx",
        )
    }

    val defaultInitIdx = ((getBooleanIdx - 1) downTo maxOf(0, getBooleanIdx - 6)).firstOrNull { idx ->
        val candidate = insns[idx]
        candidate.opcode == Opcode.CONST_4 && (candidate as OneRegisterInstruction).registerA == defaultValReg
    } ?: throw PatchException(
        "Missing CONST_4 default-value initializer for v$defaultValReg before getBoolean in ${settingsLoadMethod.definingClass}->${settingsLoadMethod.name}",
    )

    if (defaultValReg >= 16) {
        throw PatchException(
            "Expected default-value register < 16 before const/4 replacement, found v$defaultValReg",
        )
    }

    val readBetween = ((defaultInitIdx + 1) until getBooleanIdx).any { idx ->
        defaultValReg in instructionReadRegisters(insns[idx])
    }
    val liveness = computeLiveness(insns, impl.tryBlocks)
    val liveAfter = defaultValReg in liveness.liveOut[getBooleanIdx]

    if (liveAfter) {
        throw PatchException(
            "Default-value register v$defaultValReg is reused after getBoolean in ${settingsLoadMethod.definingClass}->${settingsLoadMethod.name}",
        )
    }

    if (readBetween) {
        settingsLoadMethod.addInstruction(getBooleanIdx, "const/4 v$defaultValReg, 0x1")
    } else {
        settingsLoadMethod.replaceInstruction(defaultInitIdx, "const/4 v$defaultValReg, 0x1")
    }
    return true
}
