/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/maps/settings/MapsPhenotypeLabPatch.kt
// Kotlin / Morphe Patcher / Google Maps Dynamic Phenotype & Hidden Features Lab

package app.zaxor.patches.maps.settings

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_SETTINGS
import app.zaxor.patches.maps.shared.MapsConstants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.MapsConstants.EXTENSION_FILE
import app.zaxor.patches.maps.shared.MapsPatchKernel.markMapsPatched
import app.zaxor.patches.shared.StructuralFlagHookEngine
import com.android.tools.smali.dexlib2.AccessFlags

@Suppress("unused")
val mapsPhenotypeLabPatch = bytecodePatch(
    name = "Maps Phenotype & Hidden Features Lab",
    description = "Adds a live privacy-guarded Phenotype / GServices in-memory hook bridge, flag scanner, override studio, curated 3D/Immersive/Lane/EV hidden feature presets, and structural internal Activity launcher inside Maps X0R Hub. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_SETTINGS)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMapsPatched("phenotypeLabPatched")
        val labClass = "Lapp/zaxor/extension/maps/MapsPhenotypeLab;"
        var hooked = 0
        val maxHooks = 128
        val phenotypeTokens = listOf("phenotype", "gservices", "mendel")
        val phenotypeStrings = listOf(
            "com.google.android.gms.phenotype",
            "content://com.google.android.gsf.gservices",
            "phenotype_flags",
        )

        classDefForEach { cls ->
            if (hooked >= maxHooks) return@classDefForEach
            val type = cls.type
            if (StructuralFlagHookEngine.isFrameworkOrExtensionClass(type)) return@classDefForEach
            if (AccessFlags.INTERFACE.isSet(cls.accessFlags) || AccessFlags.ABSTRACT.isSet(cls.accessFlags)) return@classDefForEach
            val lower = type.lowercase()
            val isPhenotype = phenotypeTokens.any { lower.contains(it) } ||
                StructuralFlagHookEngine.matchesInterfaceOrSuper(cls, phenotypeTokens) ||
                StructuralFlagHookEngine.hasAnyStringConstant(cls, phenotypeStrings)
            if (!isPhenotype) return@classDefForEach

            val mutCls = mutableClassDefBy(type)
            for (m in mutCls.methods) {
                if (hooked >= maxHooks) break
                if (m.implementation == null || AccessFlags.ABSTRACT.isSet(m.accessFlags) || AccessFlags.NATIVE.isSet(m.accessFlags)) continue
                val isStatic = AccessFlags.STATIC.isSet(m.accessFlags)
                val baseSlot = if (isStatic) 0 else 1
                val params = m.parameterTypes.map { it.toString() }
                val applied = when {
                    m.returnType == "Z" && params == listOf("Landroid/content/ContentResolver;", "Ljava/lang/String;", "Z") ->
                        StructuralFlagHookEngine.hookNamedBooleanReturn(m, baseSlot + 1, labClass)
                    m.returnType == "I" && params == listOf("Landroid/content/ContentResolver;", "Ljava/lang/String;", "I") ->
                        StructuralFlagHookEngine.hookNamedIntReturn(m, baseSlot + 1, labClass)
                    m.returnType == "J" && params == listOf("Landroid/content/ContentResolver;", "Ljava/lang/String;", "J") ->
                        StructuralFlagHookEngine.hookNamedLongReturn(m, baseSlot + 1, labClass)
                    m.returnType == "Ljava/lang/String;" && params == listOf("Landroid/content/ContentResolver;", "Ljava/lang/String;", "Ljava/lang/String;") ->
                        StructuralFlagHookEngine.hookNamedStringReturn(m, baseSlot + 1, labClass)
                    m.returnType == "Z" && params == listOf("Ljava/lang/String;", "Z") ->
                        StructuralFlagHookEngine.hookNamedBooleanReturn(m, baseSlot, labClass)
                    m.returnType == "I" && params == listOf("Ljava/lang/String;", "I") ->
                        StructuralFlagHookEngine.hookNamedIntReturn(m, baseSlot, labClass)
                    m.returnType == "J" && params == listOf("Ljava/lang/String;", "J") ->
                        StructuralFlagHookEngine.hookNamedLongReturn(m, baseSlot, labClass)
                    m.returnType == "Ljava/lang/String;" && params == listOf("Ljava/lang/String;", "Ljava/lang/String;") ->
                        StructuralFlagHookEngine.hookNamedStringReturn(m, baseSlot, labClass)
                    else -> false
                }
                if (applied) hooked++
            }
        }
    }
}
