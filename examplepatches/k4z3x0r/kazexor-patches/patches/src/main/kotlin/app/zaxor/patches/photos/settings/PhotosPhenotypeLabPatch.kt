/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/settings/PhotosPhenotypeLabPatch.kt
// Kotlin / Morphe Patcher / Google Photos Dynamic Phenotype & Hidden Experiments Lab

package app.zaxor.patches.photos.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_SETTINGS
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosMethodRef
import app.zaxor.patches.photos.shared.photosMethodsUsing
import app.zaxor.patches.photos.shared.photosSingleMatch
import app.zaxor.patches.photos.shared.photosStringRef
import app.zaxor.patches.shared.StructuralFlagHookEngine
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val photosPhenotypeLabPatch = bytecodePatch(
    name = "Photos Phenotype & Dynamic Flag Lab",
    description = "Adds a live privacy-guarded Phenotype / GServices / Mendel in-memory hook bridge, flag scanner, override studio, presets for named Photos flags, flag snapshots with compare and restore, and structural internal Activity launcher inside Photos X0R Hub. [Off by default, toggle live in Aurora X0R]",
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
        hookNamedFlagBuilder("${EXTENSION_PREFIX}PhotosNamedFlags;")
    }
}

/**
 * Photos declares on/off flags with a two-step builder: step one takes "debug.photos.<name>" and returns a
 * holder, step two takes the BooleanSupplier on that holder. Both steps are found from one known flag, so no
 * shortened class name is needed and every declared flag is covered.
 */
private fun hookNamedFlagBuilder(flagsClass: String) {
    val anchor = "debug.photos.disable_udon"
    val site = photosSingleMatch(photosMethodsUsing(setOf(anchor))[anchor].orEmpty(), "named flag declaration")
    val code = site.method.implementation!!.instructions.toList()
    val key = code.indexOfFirst { it.photosStringRef() == anchor }
    val calls = code.subList(key + 1, minOf(code.size, key + 13)).mapNotNull { it.photosMethodRef() }
    val begin = calls.firstOrNull { it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") }
    // Other patches may already have added their own supplier calls here, so the holder type decides.
    val bind = calls.firstOrNull {
        it.definingClass == begin?.returnType && it.parameterTypes.map(CharSequence::toString) == listOf(SUPPLIER)
    }
    if (begin == null || bind == null) {
        throw PatchException("Photos: named flag builder changed.")
    }
    fun stepOf(ref: MethodReference) = mutableClassDefBy(ref.definingClass).methods.single {
        it.name == ref.name && it.returnType == ref.returnType && it.parameterTypes == ref.parameterTypes
    }
    fun firstParameter(method: Method) = if (AccessFlags.STATIC.isSet(method.accessFlags)) "p0" else "p1"
    val beginStep = stepOf(begin)
    val name = firstParameter(beginStep)
    beginStep.addInstruction(0, "invoke-static/range { $name .. $name }, $flagsClass->beginFlag(Ljava/lang/String;)V")
    val bindStep = stepOf(bind)
    val supplier = firstParameter(bindStep)
    bindStep.addInstructions(
        0,
        """
            invoke-static/range { $supplier .. $supplier }, $flagsClass->bindFlag($SUPPLIER)$SUPPLIER
            move-result-object $supplier
        """.trimIndent(),
    )
}

private const val SUPPLIER = "Ljava/util/function/BooleanSupplier;"
