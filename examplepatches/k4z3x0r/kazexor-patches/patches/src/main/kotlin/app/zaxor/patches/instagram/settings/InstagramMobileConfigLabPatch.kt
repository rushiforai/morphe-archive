/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/settings/InstagramMobileConfigLabPatch.kt
// Kotlin / Morphe Patcher / Instagram MobileConfig, Quick Experiments & Internal Developer Lab

package app.zaxor.patches.instagram.settings

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_SETTINGS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import app.zaxor.patches.shared.StructuralFlagHookEngine
import com.android.tools.smali.dexlib2.AccessFlags

@Suppress("unused")
val instagramMobileConfigLabPatch = bytecodePatch(
    name = "Instagram MobileConfig & Internal Developer Lab",
    description = "Adds a live privacy-guarded MobileConfig / Quick Experiments (QE) in-memory hook bridge, flag scanner, override studio, curated hidden feature presets, and structural Internal Developer Activity launcher inside Instagram X0R Hub. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETTINGS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.MOBILECONFIG_DEV_LAB)
        val labClass = "${EXTENSION_PREFIX}InstagramMobileConfigLab;"
        var hooked = 0
        val maxHooks = 128
        val metaConfigTokens = listOf("mobileconfig", "quickexperiment")

        classDefForEach { cls ->
            if (hooked >= maxHooks) return@classDefForEach
            val type = cls.type
            if (StructuralFlagHookEngine.isFrameworkOrExtensionClass(type)) return@classDefForEach
            if (AccessFlags.INTERFACE.isSet(cls.accessFlags) || AccessFlags.ABSTRACT.isSet(cls.accessFlags)) return@classDefForEach
            val lower = type.lowercase()
            // Match both un-obfuscated classes AND Redex-obfuscated LX/xxx; classes implementing MobileConfigUnsafeContext
            val isMobileConfig = metaConfigTokens.any { lower.contains(it) } ||
                StructuralFlagHookEngine.matchesInterfaceOrSuper(cls, metaConfigTokens)
            if (!isMobileConfig) return@classDefForEach

            val mutCls = mutableClassDefBy(type)
            for (m in mutCls.methods) {
                if (hooked >= maxHooks) break
                if (m.implementation == null || AccessFlags.ABSTRACT.isSet(m.accessFlags) || AccessFlags.NATIVE.isSet(m.accessFlags)) continue
                val isStatic = AccessFlags.STATIC.isSet(m.accessFlags)
                val firstSlot = if (isStatic) 0 else 1
                val params = m.parameterTypes.map { it.toString() }
                val applied = when {
                    m.returnType == "Z" && (params == listOf("J") || params == listOf("J", "Z")) ->
                        StructuralFlagHookEngine.hookLongIdBooleanReturn(m, firstSlot, labClass)
                    m.returnType == "J" && (params == listOf("J") || params == listOf("J", "J")) ->
                        StructuralFlagHookEngine.hookLongIdLongReturn(m, firstSlot, labClass)
                    m.returnType == "Ljava/lang/String;" && (params == listOf("J") || params == listOf("J", "Ljava/lang/String;")) ->
                        StructuralFlagHookEngine.hookLongIdStringReturn(m, firstSlot, labClass)
                    m.returnType == "Z" && params == listOf("Ljava/lang/String;", "Z") ->
                        StructuralFlagHookEngine.hookNamedBooleanReturn(m, firstSlot, labClass)
                    m.returnType == "I" && params == listOf("Ljava/lang/String;", "I") ->
                        StructuralFlagHookEngine.hookNamedIntReturn(m, firstSlot, labClass)
                    m.returnType == "J" && params == listOf("Ljava/lang/String;", "J") ->
                        StructuralFlagHookEngine.hookNamedLongReturn(m, firstSlot, labClass)
                    m.returnType == "Ljava/lang/String;" && params == listOf("Ljava/lang/String;", "Ljava/lang/String;") ->
                        StructuralFlagHookEngine.hookNamedStringReturn(m, firstSlot, labClass)
                    else -> false
                }
                if (applied) hooked++
            }
        }
    }
}
