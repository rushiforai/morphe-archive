/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/privacy/SanitizeShareLinksPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Strip tracking parameters from shared Netflix links

package app.zaxor.patches.netflix.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PRIVACY
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val sanitizeShareLinksPatch = bytecodePatch(
    name = "Sanitize sharing links",
    description = "Strips tracking query parameters (trkid, shareUuid, shareType, trg, unifiedEntityIdEncoded, vlang) and optionally the 2-letter locale prefix from shared Netflix URLs while preserving clip timestamps. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val stripLocalePrefix by booleanOption(
        key = "stripLocalePrefix",
        default = true,
        title = "Strip 2-letter locale path prefix",
        description = "Shorten /vn/title/ID or /us/title/ID to /title/ID.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.SANITIZE_SHARE_LINKS)
        applyNetflixDefault("nf_strip_share_locale", (stripLocalePrefix == true).toString())

        var hooked = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags)) continue
                if (m.returnType != "Ljava/lang/String;" || m.implementation == null) continue
                val strings = m.stringConstants()
                if ("NetflixComShareUrlBuilder" !in strings || "unifiedEntityIdEncoded" !in strings) continue

                val mutMethod = mutableClassDefBy(cls.type).methods.first {
                    it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType
                }
                val insns = mutMethod.implementation!!.instructions.toList()
                for (i in insns.indices.reversed()) {
                    if (insns[i].opcode != Opcode.RETURN_OBJECT) continue
                    val reg = (insns[i] as OneRegisterInstruction).registerA
                    mutMethod.addInstructions(
                        i,
                        """
                            invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->sanitizeShareUrl(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$reg
                        """.trimIndent(),
                    )
                    hooked++
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Netflix share URL builder (NetflixComShareUrlBuilder) not found")
        }
    }
}
