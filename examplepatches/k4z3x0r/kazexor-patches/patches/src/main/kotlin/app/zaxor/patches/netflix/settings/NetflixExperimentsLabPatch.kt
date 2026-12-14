/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/settings/NetflixExperimentsLabPatch.kt
// Kotlin / Morphe Patcher / Netflix Widevine-L1-Safe A/B Experiments & Hidden Flags Lab

package app.zaxor.patches.netflix.settings

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_SETTINGS
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.shared.StructuralFlagHookEngine
import com.android.tools.smali.dexlib2.AccessFlags

@Suppress("unused")
val netflixExperimentsLabPatch = bytecodePatch(
    name = "Netflix A/B Experiments & Flag Lab",
    description = "Adds a Widevine-L1-safe, privacy-guarded FastProperty / A/B test in-memory hook bridge, flag scanner, override studio, curated playback/UI experiment presets, and internal Activity launcher inside Netflix X0R Hub. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NETFLIX)
    category(CATEGORY_SETTINGS)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.EXPERIMENTS_FLAG_LAB)
        val labClass = "${EXTENSION_PREFIX}NetflixExperimentsLab;"
        var hooked = 0
        val maxHooks = 128
        val nfTokens = listOf("fastproperty", "/ab/config_", "abconfig", "featureconfig")

        classDefForEach { cls ->
            if (hooked >= maxHooks) return@classDefForEach
            val type = cls.type
            if (StructuralFlagHookEngine.isFrameworkOrExtensionClass(type)) return@classDefForEach
            if (!type.startsWith("Lcom/netflix/")) return@classDefForEach
            if (StructuralFlagHookEngine.isNetflixDrmSensitiveClass(type)) return@classDefForEach
            if (AccessFlags.INTERFACE.isSet(cls.accessFlags) || AccessFlags.ABSTRACT.isSet(cls.accessFlags)) return@classDefForEach
            val lower = type.lowercase()
            val isFastPropOrAb = nfTokens.any { lower.contains(it) } ||
                StructuralFlagHookEngine.matchesInterfaceOrSuper(cls, nfTokens)
            if (!isFastPropOrAb) return@classDefForEach

            val mutCls = mutableClassDefBy(type)
            for (m in mutCls.methods) {
                if (hooked >= maxHooks) break
                if (m.implementation == null || AccessFlags.ABSTRACT.isSet(m.accessFlags) || AccessFlags.NATIVE.isSet(m.accessFlags)) continue
                val isStatic = AccessFlags.STATIC.isSet(m.accessFlags)
                val baseSlot = if (isStatic) 0 else 1
                val params = m.parameterTypes.map { it.toString() }
                val applied = when {
                    m.returnType == "Z" && params == listOf("Ljava/lang/String;", "Z") ->
                        StructuralFlagHookEngine.hookNamedBooleanReturn(m, baseSlot, labClass)
                    m.returnType == "I" && params == listOf("Ljava/lang/String;", "I") ->
                        StructuralFlagHookEngine.hookNamedIntReturn(m, baseSlot, labClass)
                    m.returnType == "J" && params == listOf("Ljava/lang/String;", "J") ->
                        StructuralFlagHookEngine.hookNamedLongReturn(m, baseSlot, labClass)
                    m.returnType == "Ljava/lang/String;" && params == listOf("Ljava/lang/String;", "Ljava/lang/String;") ->
                        StructuralFlagHookEngine.hookNamedStringReturn(m, baseSlot, labClass)
                    !isStatic && m.returnType == "Z" && params.isEmpty() ->
                        StructuralFlagHookEngine.hookInstanceBooleanProperty(m, labClass)
                    !isStatic && m.returnType == "I" && params.isEmpty() ->
                        StructuralFlagHookEngine.hookInstanceIntProperty(m, labClass)
                    else -> false
                }
                if (applied) hooked++
            }
        }
    }
}
