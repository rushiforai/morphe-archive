/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/tracking/SpoofPackageVersionPatch.kt
package app.zaxor.patches.messenger.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_TRACKING
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.SYSTEM_CALLS_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureMessengerLifecycleHooked
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val PKG_INFO = "Landroid/content/pm/PackageInfo;"

@Suppress("unused")
val spoofPackageVersionPatch = patch(
    name = "Anti-expiry version code guard",
    description = "Raises android:versionCode in AndroidManifest.xml (default 2147483647) to stop Play Store auto-updates while preserving Messenger's real versionCode for its own internal self-reads (AppComponentManager/JobScheduler/ACRA).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_TRACKING)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val versionCode by stringOption(
        key = "versionCode",
        default = "2147483647",
        title = "Spoofed versionCode",
        description = "Positive integer versionCode written into AndroidManifest.xml.",
        required = true,
    ) { it?.toIntOrNull()?.let { v -> v > 0 } == true }

    val versionName by stringOption(
        key = "versionName",
        default = "",
        title = "Spoofed versionName (optional)",
        description = "Optional custom android:versionName written into AndroidManifest.xml (leave blank to preserve stock versionName).",
    )

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SPOOF_PACKAGE_VERSION)
        val newCode = versionCode?.trim()?.toIntOrNull()
            ?: throw PatchException("Messenger spoofPackageVersion: Invalid versionCode")
        val customVerName = versionName?.trim().orEmpty()

        var originalCode = 0
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement as? Element
                ?: throw PatchException("Messenger spoofPackageVersion: Missing <manifest> root")
            originalCode = manifest.getAttribute("android:versionCode").trim().toIntOrNull() ?: 0
            manifest.setAttribute("android:versionCode", newCode.toString())
            if (customVerName.isNotEmpty()) {
                manifest.setAttribute("android:versionName", customVerName)
            }
        }

        if (originalCode > 0) {
            val onCreate = ensureMessengerLifecycleHooked()
            onCreate.addInstructions(
                0,
                """
                    const v0, $originalCode
                    invoke-static {v0}, $SYSTEM_CALLS_CLASS->setOriginalVersionCode(I)V
                """.trimIndent(),
            )
        }

        // Redirect Messenger's self PackageInfo.versionCode & getLongVersionCode() reads to OwnVersion helper
        val candidateClasses = LinkedHashSet<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.IGET &&
                        ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                            it.definingClass == PKG_INFO && it.name == "versionCode" && it.type == "I"
                        } == true) ||
                        ((ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                            ((ins as ReferenceInstruction).reference as? MethodReference)?.let {
                                it.definingClass == PKG_INFO && it.name == "getLongVersionCode" && it.returnType == "J"
                            } == true)
                } == true
            }
            if (hits) candidateClasses.add(cls.type)
        }

        var rewrote = 0
        for (clsType in candidateClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                for (idx in code.indices.reversed()) {
                    val ins = code[idx]
                    if (ins.opcode == Opcode.IGET) {
                        val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: continue
                        if (ref.definingClass == PKG_INFO && ref.name == "versionCode" && ref.type == "I") {
                            val two = ins as TwoRegisterInstruction
                            val dst = two.registerA
                            val obj = two.registerB
                            m.replaceInstruction(
                                idx,
                                "invoke-static {v$obj}, $SYSTEM_CALLS_CLASS->readVersionCode($PKG_INFO)I",
                            )
                            m.addInstruction(idx + 1, "move-result v$dst")
                            rewrote++
                        }
                    } else if (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                        val ref = (ins as ReferenceInstruction).reference as? MethodReference ?: continue
                        if (ref.definingClass == PKG_INFO && ref.name == "getLongVersionCode" && ref.returnType == "J") {
                            val regs = ins.invokeRegisters()
                            if (regs.size != 1) continue
                            val r = regs[0]
                            val call = if (ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE || r >= 16) {
                                "invoke-static/range {v$r .. v$r}, $SYSTEM_CALLS_CLASS->readLongVersionCode($PKG_INFO)J"
                            } else {
                                "invoke-static {v$r}, $SYSTEM_CALLS_CLASS->readLongVersionCode($PKG_INFO)J"
                            }
                            m.replaceInstruction(idx, call)
                            rewrote++
                        }
                    }
                }
            }
        }
        if (rewrote == 0) {
            throw PatchException("Messenger spoofPackageVersion: Expected >= 1 self PackageInfo.versionCode read site")
        }
    }
}
