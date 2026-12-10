/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val customDisappearingTtlPatch = patch(
    name = "Custom disappearing TTL",
    description = "Opt-in picker in Zaxor Settings to override the outgoing self-destruct timer for disappearing-message chats (10s, 30s, 1m, 5m, 15m, 1h, 6h, 12h, 24h, or 7d). Leaves normal chats untouched.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.CUSTOM_DISAPPEARING_TTL)

        val candidates = mutableListOf<ClassDef>()
        classDefForEach { cls ->
            val hasLoadStr = cls.methods.any { m ->
                (m.accessFlags and AccessFlags.STATIC.value) != 0 && m.parameterTypes.isEmpty() && m.returnType == "V" &&
                    m.implementation?.instructions?.any { ins ->
                        ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                            "LAST_TIME_LOAD_TTL_CONFIG_"
                    } == true
            }
            if (!hasLoadStr) return@classDefForEach
            val hasFormatter = cls.methods.any { m ->
                (m.accessFlags and AccessFlags.STATIC.value) != 0 && m.returnType == "Ljava/lang/String;" &&
                    m.implementation?.instructions?.let { insns ->
                        val lits = insns.mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }.toSet()
                        86400000L in lits && 3600000L in lits && 60000L in lits && 1000L in lits
                    } == true
            }
            if (hasFormatter) candidates += cls
        }
        check(candidates.size == 1) { "Expected 1 disappearing-message TTL manager class, found ${candidates.size}" }

        // The primary outgoing TTL getter is the static (String)J method reading field `a:J` of the TTL pair object.
        val ttlClass = mutableClassDefBy(candidates.single().type)
        val ttlGetter = ttlClass.methods.single { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.returnType == "J" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.IGET_WIDE &&
                        ((ins as ReferenceInstruction).reference as? FieldReference)?.name == "a"
                } == true
        }
        check(ttlGetter.implementation!!.registerCount >= 3)

        // Hook ONLY the return-wide of the non-null disappearing-chat branch (right after iget-wide a:J).
        // Normal conversations return 0L untouched and are never converted into disappearing chats.
        val insns = ttlGetter.implementation!!.instructions.toList()
        val igetIdx = insns.indexOfFirst { ins ->
            ins.opcode == Opcode.IGET_WIDE &&
                ((ins as ReferenceInstruction).reference as? FieldReference)?.name == "a"
        }
        check(igetIdx >= 0 && igetIdx + 1 < insns.size && insns[igetIdx + 1].opcode == Opcode.RETURN_WIDE) {
            "Expected return-wide immediately after iget-wide a:J in ${ttlGetter.name}"
        }
        val retReg = (insns[igetIdx + 1] as OneRegisterInstruction).registerA
        check(retReg + 1 < 16)
        ttlGetter.replaceInstruction(
            igetIdx + 1,
            "invoke-static {v$retReg, v${retReg + 1}}, $ZAXOR_EXTRAS->overrideDisappearingTtlMs(J)J",
        )
        ttlGetter.addInstructions(
            igetIdx + 2,
            """
                move-result-wide v$retReg
                return-wide v$retReg
            """.trimIndent(),
        )

        registerHooks(PatchId.CUSTOM_DISAPPEARING_TTL, ttlGetter)
        attachZaxorSettings("attachCustomDisappearingTtl")
    }
}
