package dev.filmcraft.patches.neofilm.export

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.filmcraft.patches.neofilm.shared.neofilmExtensionPatch
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigBoolean
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigInt
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigString
import dev.filmcraft.patches.neofilm.shared.featureCompatibility
import dev.filmcraft.patches.neofilm.shared.featureDependencies

private const val EXPORT_HOOK_CLASS = "Ldev/filmcraft/extension/neofilm/ExportFilenameHook;"

@Suppress("unused")
val customExportFilenamesPatch = patch(
    name = "Custom export filenames",
    description = "Customize photo export filenames using 12 placeholders (date, time, preset, sequence and more), choose a Pictures/ or DCIM/ gallery album, and set JPEG quality from 70% to 100%. Includes a live filename preview in NeoFilm Settings → FilmCraft → Photo export. Adjust these settings without repatching; there is no separate master off switch.",
    default = true
) {
    compatibleWith(featureCompatibility)
    dependsOn(*featureDependencies(neofilmExtensionPatch))

    val nameTemplate by stringOption(
        key = "nameTemplate",
        default = "NeoFilm_{date}_{time}_{preset}_{seq}",
        values = mapOf(
            "Date + Time + Preset + Seq (Default)" to "NeoFilm_{date}_{time}_{preset}_{seq}",
            "ISO Date + Preset + Seq" to "{yyyy}-{MM}-{dd}_{HH}{mm}{ss}_{preset}_{seq}",
            "Film Roll Style (Preset + Seq)" to "{preset}_{seq}_{date}",
            "Compact Timestamp + Source" to "NF_{date}_{time}_{source}_{seq}"
        ),
        title = "Export naming template",
        description = "Initial default template for exported photo names. Supported placeholders: {date}, {time}, {yyyy}, {MM}, {dd}, {HH}, {mm}, {ss}, {preset}, {seq}, {source}, {ts}.",
        validator = { it != null && it.trim().isNotEmpty() && !it.contains('/') && !it.contains('\\') }
    )

    val exportAlbum by stringOption(
        key = "exportAlbum",
        default = "Pictures/NeoFilm",
        values = mapOf(
            "Pictures/NeoFilm (Default)" to "Pictures/NeoFilm",
            "DCIM/NeoFilm" to "DCIM/NeoFilm",
            "Pictures/FilmRoll" to "Pictures/FilmRoll"
        ),
        title = "Gallery album directory",
        description = "Initial default MediaStore relative directory on Android 10+. Must begin with Pictures/ or DCIM/.",
        validator = { dir ->
            if (dir == null) return@stringOption false
            val trimmed = dir.trim().trimEnd('/')
            (trimmed.startsWith("Pictures/") || trimmed.startsWith("DCIM/")) &&
                !trimmed.contains("..") && trimmed.length <= 64
        }
    )

    val jpegQuality by intOption(
        key = "jpegQuality",
        default = 95,
        values = mapOf(
            "Maximum (100)" to 100,
            "High — Default (95)" to 95,
            "Balanced (90)" to 90,
            "Compact (85)" to 85
        ),
        title = "JPEG export quality",
        description = "Initial default compression quality (70 to 100) for camera, Darkroom, and Studio JPEG exports.",
        validator = { it != null && it in 70..100 }
    )

    execute {
        val pattern = (nameTemplate ?: "NeoFilm_{date}_{time}_{preset}_{seq}").trim()
        val folder = (exportAlbum ?: "Pictures/NeoFilm").trim().trimEnd('/')
        val quality = (jpegQuality ?: 95).coerceIn(70, 100)

        // 1. Register patch installation & patch-time defaults in FilmCraftConfig
        setFilmCraftConfigBoolean("isExportPatchInstalled", true)
        setFilmCraftConfigString("defaultExportTemplate", pattern)
        setFilmCraftConfigString("defaultExportAlbum", folder)
        setFilmCraftConfigInt("defaultJpegQuality", quality)

        // 2. Track active film preset in FilmToneEngine.applyFilmFilter and SettingsRepositoryImpl.setSelectedFilmId
        FilmToneEngineApplyFilterFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v0, p5
                move-object/from16 v1, p4
                invoke-static { v0, v1 }, $EXPORT_HOOK_CLASS->recordPreset(Ljava/lang/String;Ljava/lang/String;)V
            """
        )

        SetSelectedFilmIdFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $EXPORT_HOOK_CLASS->recordPresetId(Ljava/lang/String;)V"
        )

        // 3. Patch JPEG/RAW/Studio gallery exporter (1.6.5 monolithic pa.a.u vs 1.6.6+ modular pa.a.{E,f,k,l}).
        val legacyMatch = CentralGalleryExportFingerprint.matchOrNull()
        val modularRawExporter: MutableMethod? = if (legacyMatch != null) {
            patchLegacyGalleryExport(legacyMatch)
            null
        } else {
            patchModularGalleryExport()
        }

        // Helper for direct ContentValues.put("_display_name", nameReg) + dynamic album hooks
        fun patchDirectExporter(
            putDisplayNameIndex: Int,
            putDisplayNameRegs: List<Int>,
            folderIndex: Int,
            folderReg: Int,
            method: MutableMethod,
            sourceTag: String
        ) {
            // Bottom-to-top edits preserve instruction indices.
            method.addInstructions(
                folderIndex + 1,
                """
                    invoke-static {}, $EXPORT_HOOK_CLASS->getExportAlbum()Ljava/lang/String;
                    move-result-object v$folderReg
                """
            )
            val valueReg = putDisplayNameRegs[2] // invoke-virtual { contentValues, keyReg, valueReg }
            val helperMethod = when (sourceTag) {
                "RAW" -> "formatDirectRawName"
                "COLLAGE" -> "formatDirectCollageName"
                else -> "formatDirectCameraName"
            }
            method.addInstructions(
                putDisplayNameIndex,
                """
                    invoke-static/range { v$valueReg .. v$valueReg }, $EXPORT_HOOK_CLASS->$helperMethod(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$valueReg
                """
            )
        }

        // 4. Patch RAW DNG saver (direct MediaStore coroutine on 1.6.5/1.6.6; delegated to modular raw exporter on 1.7.1+)
        val directDngMatch = SaveDngToMediaStoreFingerprint.matchOrNull()
        if (directDngMatch != null) {
            val putMatch = directDngMatch.instructionMatches[3]
            val folderMatch = directDngMatch.instructionMatches[5]
            patchDirectExporter(
                putDisplayNameIndex = putMatch.index,
                putDisplayNameRegs = putMatch.instruction.registersUsed,
                folderIndex = folderMatch.index,
                folderReg = folderMatch.getInstruction<OneRegisterInstruction>().registerA,
                method = directDngMatch.method,
                sourceTag = "RAW"
            )
        } else {
            val launchDngClass = classDefByOrNull("Lcom/zerodev/neofilm/data/camera/CameraManagerImpl\$launchDngGalleryExport\$1;")
            val delegatesToModularRaw = modularRawExporter != null && launchDngClass?.methods?.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == modularRawExporter.definingClass &&
                        ref.name == modularRawExporter.name &&
                        ref.parameterTypes == modularRawExporter.parameterTypes
                } == true
            } == true
            if (!delegatesToModularRaw) {
                throw PatchException("Could not locate RAW DNG MediaStore saver or modular DNG export delegation")
            }
        }

        // 5. Patch direct unfiltered JPEG capture path in CameraManagerImpl.takePhoto
        TakePhotoDirectExportFingerprint.let { match ->
            val putMatch = match.instructionMatches[2]
            val folderMatch = match.instructionMatches[3]
            patchDirectExporter(
                putDisplayNameIndex = putMatch.index,
                putDisplayNameRegs = putMatch.instruction.registersUsed,
                folderIndex = folderMatch.index,
                folderReg = folderMatch.getInstruction<OneRegisterInstruction>().registerA,
                method = match.method,
                sourceTag = "CAM"
            )
        }

        // 6. Patch Collage exporter
        CollageExportFingerprint.let { match ->
            val putMatch = match.instructionMatches[2]
            val folderMatch = match.instructionMatches[3]
            patchDirectExporter(
                putDisplayNameIndex = putMatch.index,
                putDisplayNameRegs = putMatch.instruction.registersUsed,
                folderIndex = folderMatch.index,
                folderReg = folderMatch.getInstruction<OneRegisterInstruction>().registerA,
                method = match.method,
                sourceTag = "COLLAGE"
            )
        }
    }
}

private fun patchLegacyGalleryExport(match: Match) {
    val quality = match.instructionMatches[1]
    val folder = match.instructionMatches[4]
    val folderRegister = folder.getInstruction<OneRegisterInstruction>().registerA
    val qualityRegister = quality.getInstruction<OneRegisterInstruction>().registerA
    // Apply bottom-to-top so instruction indexes remain valid.
    match.method.apply {
        addInstructions(
            folder.index + 1,
            """
                invoke-static {}, $EXPORT_HOOK_CLASS->getExportAlbum()Ljava/lang/String;
                move-result-object v$folderRegister
            """
        )
        addInstructions(
            quality.index + 1,
            """
                invoke-static {}, $EXPORT_HOOK_CLASS->getJpegQuality()I
                move-result v$qualityRegister
            """
        )
        addInstructions(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p2
                move-wide/from16 v2, p3
                invoke-static { v0, v1, v2, v3 }, $EXPORT_HOOK_CLASS->formatGalleryName(Landroid/content/Context;Ljava/lang/String;J)Ljava/lang/String;
                move-result-object v0
                move-object/from16 p2, v0
            """
        )
    }
}

private fun patchModularGalleryExport(): MutableMethod {
    val match = ModularGalleryExportFingerprint.matchAll().single()
    val bitmap = match.method
    val (qualitySite, encoderCall) = match.instructionMatches
    val qualityRegister = qualitySite.getInstruction<OneRegisterInstruction>().registerA
    if (encoderCall.instruction.registersUsed.getOrNull(1) != qualityRegister) {
        throw PatchException("Could not verify the modular gallery encoder's JPEG quality register")
    }
    val owner = mutableClassDefBy(bitmap.definingClass)
    fun MutableMethod.stringSites(text: String) = implementation!!.instructions.withIndex().filter {
        ((it.value as? ReferenceInstruction)?.reference as? StringReference)?.string == text
    }
    fun MutableMethod.calls(target: MutableMethod) = implementation!!.instructions.any {
        (it as? ReferenceInstruction)?.reference == target
    }
    val album = owner.methods.single {
        it.returnType == "Landroid/content/ContentValues;" &&
            it.parameterTypes == listOf("I", "J", "Ljava/lang/String;", "Ljava/lang/String;") &&
            listOf("_display_name", "mime_type", "relative_path", "Pictures/NeoFilm", "is_pending").all { key ->
                it.stringSites(key).size == 1
            } &&
            bitmap.calls(it)
    }
    val albumSite = album.stringSites("Pictures/NeoFilm").single()
    val folderReg = (albumSite.value as OneRegisterInstruction).registerA
    album.addInstructions(
        albumSite.index + 1,
        """
            invoke-static {}, $EXPORT_HOOK_CLASS->getExportAlbum()Ljava/lang/String;
            move-result-object v$folderReg
        """
    )
    bitmap.addInstructions(
        qualitySite.index + 1,
        """
            invoke-static {}, $EXPORT_HOOK_CLASS->getJpegQuality()I
            move-result v$qualityRegister
        """
    )
    fun nameAtEntry(method: MutableMethod, helper: String) {
        // p2 is the display stem and p3/p4 the timestamp in all three static exporters.
        method.addInstructions(
            0,
            """
                invoke-static/range {p2 .. p4}, $EXPORT_HOOK_CLASS->$helper(Ljava/lang/String;J)Ljava/lang/String;
                move-result-object p2
            """
        )
    }
    nameAtEntry(bitmap, "galleryStem")
    fun fileExporter(second: String, tags: List<String>, tail: List<String>) = owner.methods.single {
        it.parameterTypes == listOf("Landroid/content/Context;", second, "Ljava/lang/String;", "J") + tail &&
            it.returnType == bitmap.returnType &&
            it.calls(album) &&
            tags.all { tag -> it.stringSites(tag).isNotEmpty() }
    }
    val rawExporter = fileExporter("Ljava/io/File;", listOf(".dng", "image/x-adobe-dng"), listOf("I"))
    nameAtEntry(rawExporter, "rawStem")
    nameAtEntry(fileExporter("Ljava/lang/String;", listOf("sourceUriString", "displayNamePrefix"), emptyList()), "studioStem")
    return rawExporter
}
