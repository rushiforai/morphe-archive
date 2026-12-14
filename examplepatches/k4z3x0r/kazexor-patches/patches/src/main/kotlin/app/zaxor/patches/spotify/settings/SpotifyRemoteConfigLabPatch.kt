/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/settings/SpotifyRemoteConfigLabPatch.kt
// Kotlin / Morphe Patcher / Spotify Dynamic Remote Config & Hidden Flags Explorer

package app.zaxor.patches.spotify.settings

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.shared.StructuralFlagHookEngine
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SETTINGS
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_PREFIX
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags

@Suppress("unused")
val spotifyRemoteConfigLabPatch = bytecodePatch(
    name = "Spotify Remote Config & Flag Explorer",
    description = "Adds a live privacy-guarded Remote Config / Properties in-memory hook bridge, flag scanner, override studio, curated client experiment presets, and internal Activity launcher inside Spotify X0R Hub. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_SETTINGS)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.REMOTE_CONFIG_FLAG_LAB)
        val labClass = "${EXTENSION_PREFIX}SpotifyRemoteConfigLab;"
        var hooked = 0
        val maxHooks = 128
        val rcTokens = listOf("remoteconfig", "featureflag", "configproperties", "productstate")
        val rcStrings = listOf("com.spotify.remoteconfig", "product-state", "remote_config")

        classDefForEach { cls ->
            if (hooked >= maxHooks) return@classDefForEach
            val type = cls.type
            if (StructuralFlagHookEngine.isFrameworkOrExtensionClass(type)) return@classDefForEach
            if (AccessFlags.INTERFACE.isSet(cls.accessFlags) || AccessFlags.ABSTRACT.isSet(cls.accessFlags)) return@classDefForEach
            val lower = type.lowercase()
            val isRemoteConfig = rcTokens.any { lower.contains(it) } ||
                StructuralFlagHookEngine.matchesInterfaceOrSuper(cls, rcTokens) ||
                StructuralFlagHookEngine.hasAnyStringConstant(cls, rcStrings)
            if (!isRemoteConfig) return@classDefForEach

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
                    !isStatic && m.returnType == "Z" && params.isEmpty() && lower.contains("properties") ->
                        StructuralFlagHookEngine.hookInstanceBooleanProperty(m, labClass)
                    !isStatic && m.returnType == "I" && params.isEmpty() && lower.contains("properties") ->
                        StructuralFlagHookEngine.hookInstanceIntProperty(m, labClass)
                    else -> false
                }
                if (applied) hooked++
            }
        }
    }
}
