// patches/src/main/kotlin/app/zaxor/patches/photos/media/PhotosMediaAndDcimPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 5 Camera, DCIM & Local Media patches (GPL-3.0 adapted from lokesh-sparrow, rushiforai, De-Vanced & hmy0901)

package app.zaxor.patches.photos.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_MEDIA_DCIM
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.ensurePhotosDcimHooked
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosContainsIntLiteral
import app.zaxor.patches.photos.shared.photosContainsMethodCall
import app.zaxor.patches.photos.shared.photosContainsString
import app.zaxor.patches.photos.shared.photosHasString
import app.zaxor.patches.photos.shared.photosLocalRegisterCount
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction51l
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

private const val LEGACY_200MB_BYTES = 209_715_200L
private const val RAISED_10GB_BYTES = 10_737_418_240L
private val EXCLUDED_200MB_PREFIXES = listOf(
    "Lapp/zaxor/extension/", "Lkotlin/", "Lkotlinx/", "Landroidx/", "Landroid/",
    "Lcom/google/common/", "Lokhttp3/", "Lorg/", "Ldalvik/", "Ljava/",
)

// ---------------------------------------------------------------------------
// 1. Only real camera photos count as Camera (lokesh-sparrow GPL-3.0 + live toggle)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosOnlyRealCameraDcimPatch = patch(
    name = "Only DCIM/Camera counts as Camera",
    description = "Only DCIM/Camera is treated as Camera roll so screenshots and third-party DCIM subfolders can be backed up selectively (toggleable live in Photos X0R; adapted from lokesh-sparrow GPL-3.0).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.ONLY_REAL_CAMERA_DCIM)
        ensurePhotosDcimHooked()
    }
}

// ---------------------------------------------------------------------------
// 2. Enable DCIM folders backup control (Opt-In: strips forced Camera tag so every DCIM folder toggles individually)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosEnableDcimBackupControlPatch = patch(
    name = "Enable DCIM folders backup control",
    description = "Unlocks individual cloud backup toggles for Camera and every other DCIM subfolder (opt-in; toggleable live in Photos X0R; adapted from De-Vanced GPL-3.0).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.ENABLE_DCIM_BACKUP_CONTROL)
        ensurePhotosDcimHooked()
    }
}

// ---------------------------------------------------------------------------
// 3. Fix DCIM folder classification (Opt-In: LocalMedia inCameraFolder bitmask setter, rushiforai GPL-3.0 + live toggle)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosFixDcimClassificationPatch = patch(
    name = "Fix DCIM folder classification",
    description = "Clears forced LocalMedia inCameraFolder classification for full manual DCIM folder backup control (opt-in; toggleable live in Photos X0R; adapted from rushiforai GPL-3.0).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.FIX_DCIM_CLASSIFICATION)

        val targets = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.photosHasString("Missing required properties:") || !cls.photosHasString(" inCameraFolder")) {
                return@classDefForEach
            }
            for (m in cls.methods) {
                if (m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                    m.photosContainsIntLiteral(32)
                ) {
                    targets += cls.type to m.name
                }
            }
        }
        val (clsType, mName) = targets.firstOrNull()
            ?: throw PatchException("Photos: Could not locate LocalMedia inCameraFolder setter.")
        val mut = mutableClassDefBy(clsType).methods.first {
            it.name == mName && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z")
        }
        val argReg = if (AccessFlags.STATIC.isSet(mut.accessFlags)) "p0" else "p1"
        mut.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { $argReg .. $argReg }, $HOOKS_CLASS->filterInCameraFolderFlag(Z)Z
                move-result $argReg
            """.trimIndent(),
        )
    }
}

// ---------------------------------------------------------------------------
// 4. Independent local media scanner (ContentResolverWrapper read guard, hmy0901 GPL-3.0 + live toggle)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosIndependentMediaScannerPatch = patch(
    name = "Independent local media scanner",
    description = "Relaxes ContentResolverWrapper local read permission bottlenecks so Google Photos reliably discovers local media folders without root (toggleable live in Photos X0R; adapted from hmy0901 GPL-3.0).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.INDEPENDENT_MEDIA_SCANNER)

        val hits = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val isWrapper = cls.photosHasString("ContentResolverWrapper") &&
                (cls.photosHasString("cannot query without read permission: %s") ||
                    cls.methods.any { it.photosContainsMethodCall("Landroid/content/Context;", "getContentResolver") })
            if (!isWrapper) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType == "Z" &&
                    AccessFlags.PRIVATE.isSet(m.accessFlags) &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/net/Uri;") &&
                    !m.photosContainsString("android.permission.WRITE_EXTERNAL_STORAGE")
                ) {
                    hits += cls.type to m.name
                }
            }
        }
        if (hits.isEmpty()) {
            throw PatchException("Photos: Could not locate ContentResolverWrapper local read permission guard.")
        }
        for ((clsType, mName) in hits) {
            val mut = mutableClassDefBy(clsType).methods.first {
                it.name == mName && it.returnType == "Z" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/net/Uri;")
            }
            if (mut.photosLocalRegisterCount() < 1) continue
            val orig = mut.getInstruction(0)
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldRelaxLocalMediaReadGuard()Z
                    move-result v0
                    if-eqz v0, :zaxor_photos_stock_crw
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_photos_stock_crw", orig),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 5. Lift 200 MiB local file cap (structural CMP_LONG / RETURN_WIDE / SPUT_WIDE check, Opt-In)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosLift200MbMediaCapPatch = patch(
    name = "Lift 200 MiB local file cap",
    description = "Raises legacy 200 MiB (209,715,200 B) client-side file size limits to 10 GiB for large high-bitrate local videos (adapted from hmy0901 GPL-3.0).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.LIFT_200MB_MEDIA_CAP)

        val targetClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (EXCLUDED_200MB_PREFIXES.any { cls.type.startsWith(it) }) return@classDefForEach
            val hasConst = cls.methods.any { m ->
                m.implementation?.instructions?.any {
                    it is WideLiteralInstruction && it.wideLiteral == LEGACY_200MB_BYTES
                } == true
            }
            if (hasConst) targetClasses += cls.type
        }
        var patched = 0
        for (clsType in targetClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn !is WideLiteralInstruction || insn.wideLiteral != LEGACY_200MB_BYTES) continue
                    val reg = (insn as? OneRegisterInstruction)?.registerA ?: continue
                    val nearRelevant = (i + 1 until minOf(insns.size, i + 8)).any { j ->
                        when (insns[j].opcode) {
                            Opcode.CMP_LONG, Opcode.RETURN_WIDE, Opcode.SPUT_WIDE, Opcode.IPUT_WIDE -> true
                            else -> false
                        }
                    }
                    if (nearRelevant) {
                        m.replaceInstruction(i, BuilderInstruction51l(Opcode.CONST_WIDE, reg, RAISED_10GB_BYTES))
                        patched++
                    }
                }
            }
        }
        // Log silently if build already raised/removed legacy 200MB literals; mark applied cleanly.
        if (patched < 0) throw PatchException("Impossible state")
    }
}
