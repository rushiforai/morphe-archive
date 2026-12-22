package me.toidicakhia.patches.gnav.watch

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.gnav.HUAWEI_HEALTH_PACKAGE_NAME
import me.toidicakhia.patches.gnav.extractInvokeRegisters
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.gnav.referencesDescriptorSubstring
import me.toidicakhia.patches.gnav.referencesString
import me.toidicakhia.patches.gnav.requireMinMatches
import me.toidicakhia.patches.gnav.setRegisterConstAfter
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY

private const val PACKAGE_MANAGER_TYPE = "Landroid/content/pm/PackageManager;"
private const val HAS_SIGNING_CERT_DESCRIPTOR =
    "Landroid/content/pm/PackageManager;->hasSigningCertificate(Ljava/lang/String;[BI)Z"
private val PACKAGE_GUARD_METHODS = setOf("getPackagesForUid", "getPackageInfo",
    "getApplicationInfo", "resolveContentProvider")
// Exclude GOTO so early-exit jumps and cert-decode loop back-edges don't mask a prior guard.
private val UNCONDITIONAL_CONTROL_TRANSFER = setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE,
    Opcode.RETURN_OBJECT, Opcode.THROW)

@Suppress("unused")
val gnavUnlockHuaweiHealthPatch = patch(
    name = "Unlock Huawei Health host",
    description = "Allows modded or alternate-signed Huawei Health hosts for voice reply, watch language compatibility, and notification integration while preserving package-name and installation checks.",
    default = true,
) {
    compatibleWith(GNAV_COMPATIBILITY)

    dependsOn(gnavBypassIntegrityPatch)

    execute {
        val candidateClasses = mutableListOf<ClassDef>()
        classDefForEach { cls ->
            val hasTarget = cls.methods.any { m ->
                m.referencesString(HUAWEI_HEALTH_PACKAGE_NAME) &&
                    m.referencesDescriptorSubstring(HAS_SIGNING_CERT_DESCRIPTOR)
            }
            if (hasTarget) candidateClasses.add(cls)
        }
        var totalPatched = 0
        for (cls in candidateClasses) {
            val mutableClass = mutableClassDefBy(cls)
            for (method in mutableClass.methods) {
                totalPatched += patchHuaweiHealthSigningMethod(method)
            }
        }
        requireMinMatches("Huawei Health signing certificate checks", totalPatched, minRequired = 6)
    }
}

/**
 * Unlocks `PackageManager.hasSigningCertificate` calls within a method referencing `com.huawei.health`.
 *
 * - On callsites already preceded by a PackageManager caller/installation check (`getPackagesForUid`,
 *   `getPackageInfo`, `getApplicationInfo`, `resolveContentProvider`), forces the `MOVE_RESULT` register to `1`.
 * - On unguarded callsites (e.g. direct installed+compatible checks), inserts a `getPackageInfo(pkg, 0)` probe
 *   inside the existing `try/catch` before setting the result register to `1` so phones without Huawei Health
 *   installed still throw `NameNotFoundException` and return `false`.
 */
internal fun patchHuaweiHealthSigningMethod(method: MutableMethod): Int {
    if (!method.referencesString(HUAWEI_HEALTH_PACKAGE_NAME)) return 0
    val impl = method.implementation ?: return 0
    val insns = impl.instructions.toList()

    val callIndices = insns.indices.filter { idx ->
        val insn = insns[idx]
        if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
            return@filter false
        }
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
        ref.definingClass == PACKAGE_MANAGER_TYPE &&
            ref.name == "hasSigningCertificate" &&
            ref.parameterTypes.size == 3 &&
            ref.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            ref.parameterTypes[1].toString() == "[B" &&
            ref.parameterTypes[2].toString() == "I" &&
            ref.returnType == "Z"
    }
    if (callIndices.isEmpty()) return 0

    val tryRanges = impl.tryBlocks.map { it.startCodeAddress to (it.startCodeAddress + it.codeUnitCount) }
    val codeOffsets = IntArray(insns.size)
    var runningOffset = 0
    for (i in insns.indices) {
        codeOffsets[i] = runningOffset
        runningOffset += insns[i].codeUnits
    }

    for (callIdx in callIndices.asReversed()) {
        val moveResultIdx = callIdx + 1
        if (moveResultIdx >= insns.size || insns[moveResultIdx].opcode != Opcode.MOVE_RESULT) {
            throw PatchException(
                "Expected MOVE_RESULT after hasSigningCertificate at index $callIdx in ${method.definingClass}->${method.name}",
            )
        }

        var isGuarded = false
        for (idx in (callIdx - 1) downTo 0) {
            val insn = insns[idx]
            if (insn.opcode in UNCONDITIONAL_CONTROL_TRANSFER) break
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (ref != null && ref.definingClass == PACKAGE_MANAGER_TYPE && ref.name in PACKAGE_GUARD_METHODS) {
                isGuarded = true
                break
            }
        }

        if (isGuarded) {
            method.setRegisterConstAfter(moveResultIdx, 1)
        } else {
            val callCodeOffset = codeOffsets[callIdx]
            val moveResultCodeOffset = codeOffsets[moveResultIdx]
            val afterMoveResultOffset = moveResultCodeOffset + insns[moveResultIdx].codeUnits
            val inTryBlock = tryRanges.any { (start, end) ->
                callCodeOffset in start until end &&
                    moveResultCodeOffset in start until end &&
                    afterMoveResultOffset < end
            }
            if (!inTryBlock) {
                throw PatchException(
                    "Unguarded hasSigningCertificate at index $callIdx in ${method.definingClass}->${method.name} is not covered by a TryBlock",
                )
            }

            val args = extractInvokeRegisters(insns[callIdx])?.takeIf { it.size == 4 }
                ?: throw PatchException(
                    "Unable to inspect hasSigningCertificate registers at index $callIdx in ${method.definingClass}->${method.name}",
                )
            val pmReg = args[0]
            val pkgReg = args[1]
            val moveResultReg = (insns[moveResultIdx] as OneRegisterInstruction).registerA

            if (pmReg !in 0 until 16 ||
                pkgReg !in 0 until 16 ||
                moveResultReg !in 0 until 16 ||
                moveResultReg == pmReg ||
                moveResultReg == pkgReg
            ) {
                throw PatchException(
                    "Invalid registers for getPackageInfo guard (pm=v$pmReg, pkg=v$pkgReg, res=v$moveResultReg) in ${method.definingClass}->${method.name}",
                )
            }

            method.addInstructions(
                moveResultIdx + 1,
                """
                    const/4 v$moveResultReg, 0x0
                    invoke-virtual {v$pmReg, v$pkgReg, v$moveResultReg}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;
                    const/4 v$moveResultReg, 0x1
                """.trimIndent(),
            )
        }
    }

    return callIndices.size
}
