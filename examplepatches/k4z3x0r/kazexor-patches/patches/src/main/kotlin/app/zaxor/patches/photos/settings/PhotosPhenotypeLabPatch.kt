/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/settings/PhotosPhenotypeLabPatch.kt
// Kotlin / Morphe Patcher / Google Photos Dynamic Phenotype & Hidden Experiments Lab

package app.zaxor.patches.photos.settings

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_SETTINGS
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.shared.StructuralFlagHookEngine
import com.android.tools.smali.dexlib2.AccessFlags

@Suppress("unused")
val photosPhenotypeLabPatch = bytecodePatch(
    name = "Photos Phenotype & Dynamic Flag Lab",
    description = "Adds a live privacy-guarded Phenotype / GServices / Mendel in-memory hook bridge, flag scanner, override studio, curated Pixel experiment presets, and structural internal Activity launcher inside Photos X0R Hub. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SETTINGS)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.PHENOTYPE_FLAG_LAB)
        val labClass = "${EXTENSION_PREFIX}PhotosPhenotypeLab;"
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
            // Match both un-obfuscated classes AND R8-obfuscated GServices/Phenotype readers via interfaces & URI anchors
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
