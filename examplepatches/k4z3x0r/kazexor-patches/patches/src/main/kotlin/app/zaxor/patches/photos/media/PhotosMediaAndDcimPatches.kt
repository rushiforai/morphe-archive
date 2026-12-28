/*
 * Portions derived from https://github.com/lokesh-sparrow/loki-patches, https://github.com/rushiforai/morphe-patches, https://github.com/RookieEnough/De-Vanced, https://github.com/hmy0901/GPhotos-MediaScanner (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * Loki Patches by Lokesh Sparrow
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/media/PhotosMediaAndDcimPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / KazeXor Camera, DCIM, 4K Cap, Smart Backup & Timeline v2 patches

package app.zaxor.patches.photos.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.GuardOutcome
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_MEDIA_DCIM
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.PhotosPatchKernel
import app.zaxor.patches.photos.shared.applyPhotosDefault
import app.zaxor.patches.photos.shared.ensurePhotosBackupQueueHooked
import app.zaxor.patches.photos.shared.ensurePhotosDcimHooked
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosContainsIntLiteral
import app.zaxor.patches.photos.shared.photosContainsMethodCall
import app.zaxor.patches.photos.shared.photosContainsString
import app.zaxor.patches.photos.shared.photosHasString
import app.zaxor.patches.photos.shared.photosLocalRegisterCount
import app.zaxor.patches.photos.shared.photosMethodRef
import app.zaxor.patches.photos.shared.photosMethodsUsing
import app.zaxor.patches.photos.shared.photosMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction51l
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val LEGACY_200_MIB_BYTES = 200L * 1024L * 1024L
private const val EXTENDED_10_GIB_BYTES = 10L * 1024L * 1024L * 1024L
private val SKIP_SIZE_CAP_PREFIXES = listOf(
    "Lapp/zaxor/extension/", "Lkotlin/", "Lkotlinx/", "Landroidx/", "Landroid/",
    "Lcom/google/common/", "Lokhttp3/", "Lorg/", "Ldalvik/", "Ljava/",
)

private val SQLITE_RAW_QUERY_OVERLOADS = setOf(
    "Landroid/database/sqlite/SQLiteDatabase;->rawQuery(Ljava/lang/String;[Ljava/lang/String;)Landroid/database/Cursor;",
    "Landroid/database/sqlite/SQLiteDatabase;->rawQuery(Ljava/lang/String;[Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/database/Cursor;",
    "Landroid/database/sqlite/SQLiteDatabase;->rawQueryWithFactory(Landroid/database/sqlite/SQLiteDatabase\$CursorFactory;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;",
    "Landroid/database/sqlite/SQLiteDatabase;->rawQueryWithFactory(Landroid/database/sqlite/SQLiteDatabase\$CursorFactory;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/database/Cursor;",
)

// ---------------------------------------------------------------------------
// 1a. Only DCIM/Camera counts as Camera roll
// ---------------------------------------------------------------------------
// 1. DCIM Camera roll & per-folder backup control
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosDcimBackupControlPatch = patch(
    name = "DCIM Camera roll & per-folder backup control",
    description = "Keeps Screenshots and third-party DCIM subfolders out of mandatory Camera backup, unlocks individual cloud backup toggles for every subfolder inside DCIM, and fixes LocalMedia inCameraFolder classification.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.ONLY_REAL_CAMERA_DCIM)
        markPhotosFeatureApplied(PhotosFeatureId.ENABLE_DCIM_BACKUP_CONTROL)
        markPhotosFeatureApplied(PhotosFeatureId.FIX_DCIM_CLASSIFICATION)

        ensurePhotosDcimHooked()

    }
}

// ---------------------------------------------------------------------------
// 2. Independent local media scanner
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosIndependentMediaScannerPatch = patch(
    name = "Local, SD card & USB OTG media scanner",
    description = "[2 Features] • Relaxes ContentResolverWrapper local read bottlenecks • Unlocks removable SD card & USB OTG StorageVolume checks + read-only MediaStore scan of removable drives",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.INDEPENDENT_MEDIA_SCANNER)
        markPhotosFeatureApplied(PhotosFeatureId.EXTERNAL_USB_OTG_BRIDGE)
        app.zaxor.patches.photos.feed.applyPhotosExternalUsbOtgHooks()

        val guardMethods = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val isResolverWrapper = cls.photosHasString("ContentResolverWrapper") &&
                (cls.photosHasString("cannot query without read permission: %s") ||
                    cls.methods.any { it.photosContainsMethodCall("Landroid/content/Context;", "getContentResolver") })
            if (!isResolverWrapper) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType == "Z" &&
                    AccessFlags.PRIVATE.isSet(m.accessFlags) &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/net/Uri;") &&
                    !m.photosContainsString("android.permission.WRITE_EXTERNAL_STORAGE")
                ) {
                    guardMethods += cls.type to m.name
                }
            }
        }
        if (guardMethods.isEmpty()) {
            throw PatchException("Photos: ContentResolverWrapper local read permission guard not found.")
        }
        for ((ownerType, methodName) in guardMethods) {
            val mutGuard = mutableClassDefBy(ownerType).methods.first {
                it.name == methodName && it.returnType == "Z" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/net/Uri;")
            }
            PhotosPatchKernel.prependFeatureGuard(
                mutGuard,
                "shouldRelaxLocalMediaReadGuard",
                GuardOutcome.RETURN_TRUE,
                "kazexor_photos_stock_crw",
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 3. 4K Video Upload Cap (10 GiB) & Smart Video Backup Cap / Photos-Only Filter
// ---------------------------------------------------------------------------
private val photosVideoBackupCapOption = stringOption(
    key = "videoBackupCapMb",
    default = "-1",
    values = mapOf(
        "Unlimited (Up to 10 GiB 4K — Default)" to "-1",
        "Skip videos > 50 MB" to "50",
        "Skip videos > 200 MB" to "200",
        "Skip videos > 500 MB" to "500",
        "Photos Only (Skip all videos)" to "0",
    ),
    title = "Default video backup size cap",
    description = "Initial smart video backup limit (adjustable live in Photos Aurora without restarting).",
    required = true,
) { it in setOf("-1", "0", "50", "200", "500") }

// ---------------------------------------------------------------------------
// 3a. Lift 200 MiB media cap to 10 GiB (4K)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosLift200MbCapPatch = patch(
    name = "Lift 200 MiB media cap to 10 GiB (4K)",
    description = "Raises the 200 MiB client-side media size limit of older Photos versions to 10 GiB. Changes nothing in versions without that limit, such as 8.4.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        var lifted = false
        val ownerTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (SKIP_SIZE_CAP_PREFIXES.any { cls.type.startsWith(it) }) return@classDefForEach
            val containsCap = cls.methods.any { m ->
                m.implementation?.instructions?.any {
                    it is WideLiteralInstruction && it.wideLiteral == LEGACY_200_MIB_BYTES
                } == true
            }
            if (containsCap) ownerTypes += cls.type
        }
        for (ownerType in ownerTypes) {
            val mutCls = mutableClassDefBy(ownerType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn !is WideLiteralInstruction || insn.wideLiteral != LEGACY_200_MIB_BYTES) continue
                    val reg = (insn as? OneRegisterInstruction)?.registerA ?: continue
                    val feedsSizeCompare = (i + 1 until minOf(insns.size, i + 8)).any { j ->
                        insns[j].opcode in setOf(
                            Opcode.CMP_LONG,
                            Opcode.RETURN_WIDE,
                            Opcode.SPUT_WIDE,
                            Opcode.IPUT_WIDE,
                        )
                    }
                    if (feedsSizeCompare) {
                        m.replaceInstruction(i, BuilderInstruction51l(Opcode.CONST_WIDE, reg, EXTENDED_10_GIB_BYTES))
                        lifted = true
                    }
                }
            }
        }
        // Photos 8.4 no longer has this limit. The switch is shown only where it changes something.
        if (lifted) markPhotosFeatureApplied(PhotosFeatureId.LIFT_200MB_MEDIA_CAP)
    }
}

// ---------------------------------------------------------------------------
// 3b. 4K Video Upload Cap & Smart Backup Filter (Photos-Only / MB Cap)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosVideoUploadCapAndFilterPatch = patch(
    name = "Smart 4K upload cap, grace window & power guard",
    description = "Live Smart Video Backup Cap (Unlimited, <50/200/500 MB, Photos-Only), Backup Grace Window (15m/1h/6h/24h hold for culling new shots), plus Charging-Only, Battery & Anti-Roaming backup guard. Optional priority background backup on Android 13+.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosVideoBackupCapOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.SMART_VIDEO_BACKUP_CAP)
        markPhotosFeatureApplied(PhotosFeatureId.SMART_POWER_NETWORK_BACKUP)
        markPhotosFeatureApplied(PhotosFeatureId.SMART_BACKUP_GRACE_WINDOW)
        val chosenCap = photosVideoBackupCapOption.value ?: "-1"
        if (chosenCap != "-1") {
            applyPhotosDefault("photos_video_backup_cap_mb", chosenCap)
        }
        ensurePhotosBackupQueueHooked()
        if (hookBackupJobPriority()) markPhotosFeatureApplied(PhotosFeatureId.PRIORITY_BACKUP_JOB)
    }
}

/**
 * The backup job is the one built by a method that names AutobackupJobService and stores its creation time.
 * The hook runs right before build(), after Photos has set its own network, charging and priority values.
 */
private fun hookBackupJobPriority(): Boolean {
    val anchor = "job_creation_timestamp_millis"
    val hit = photosMethodsUsing(setOf(anchor))[anchor].orEmpty().singleOrNull { candidate ->
        candidate.method.returnType == JOB_INFO && candidate.method.implementation!!.instructions.any {
            ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type?.endsWith("/AutobackupJobService;") == true
        }
    } ?: return false
    val method = photosMutable(hit)
    val code = method.implementation!!.instructions.toList()
    val builds = code.indices.filter {
        val ref = code[it].photosMethodRef()
        ref?.definingClass == JOB_BUILDER && ref.name == "build"
    }
    for (index in builds.reversed()) {
        val builder = (code[index] as? FiveRegisterInstruction)?.registerC ?: return false
        method.addInstruction(index, "invoke-static { v$builder }, $HOOKS_CLASS->raiseBackupJobPriority($JOB_BUILDER)V")
    }
    return builds.isNotEmpty()
}

private const val JOB_INFO = "Landroid/app/job/JobInfo;"
private const val JOB_BUILDER = "Landroid/app/job/JobInfo\$Builder;"

// ---------------------------------------------------------------------------
// 4. Timeline folder filter v2 & filename EXIF date restorer
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosTimelineFolderFilterPatch = patch(
    name = "Timeline folder filter & filename EXIF date restorer",
    description = "[4 Features] • Live MediaStore Folder Auto-Discovery • Blocklist & Allowlist SQLite Tokenizer Rewriter • Restores EXIF dates from Zalo/Messenger/FB/Pixel/Screenshot filenames",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.TIMELINE_FOLDER_FILTER)
        markPhotosFeatureApplied(PhotosFeatureId.FILENAME_EXIF_DATE_GPS_RESTORER)

        val index = photosMethodsUsing(setOf("bucket_display_name"))
        val folderPredicates = index["bucket_display_name"].orEmpty()
            .filter {
                it.method.returnType == "Z" &&
                    it.method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
            }
            .distinctBy { it.type to it.method.name }
        for (hit in folderPredicates.take(4)) {
            val mut = photosMutable(hit)
            if (mut.photosLocalRegisterCount() < 1) continue
            val argReg = if (AccessFlags.STATIC.isSet(mut.accessFlags)) "p0" else "p1"
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { $argReg .. $argReg }, $HOOKS_CLASS->shouldShowFolderInTimeline(Ljava/lang/String;)Z
                    move-result v0
                    if-nez v0, :kazexor_photos_allow_timeline_folder
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("kazexor_photos_allow_timeline_folder", mut.getInstruction(0)),
            )
        }

        // Intercept assembled SQL queries at SQLiteDatabase.rawQuery/rawQueryWithFactory boundaries
        val queryOwners = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type.startsWith("Landroidx/")) return@classDefForEach
            val invokesRawQuery = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.toString() in SQLITE_RAW_QUERY_OVERLOADS
                } == true
            }
            if (invokesRawQuery) queryOwners += cls.type
        }
        var rewrittenCallSites = 0
        for (ownerType in queryOwners) {
            val mutCls = mutableClassDefBy(ownerType)
            for (mut in mutCls.methods) {
                val insns = mut.implementation?.instructions?.toList() ?: continue
                for (idx in insns.indices.reversed()) {
                    val insn = insns[idx]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val descriptor = ref.toString()
                    if (descriptor !in SQLITE_RAW_QUERY_OVERLOADS) continue

                    val sqlParamIdx = if (ref.name == "rawQueryWithFactory") 2 else 1
                    val argRegs: List<Int>
                    val restoredInvoke: String
                    if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction) {
                        argRegs = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                            .take(insn.registerCount)
                        restoredInvoke = "invoke-virtual { ${argRegs.joinToString(", ") { "v$it" }} }, $descriptor"
                    } else if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction) {
                        argRegs = (insn.startRegister until insn.startRegister + insn.registerCount).toList()
                        restoredInvoke = "invoke-virtual/range { v${insn.startRegister} .. v${insn.startRegister + insn.registerCount - 1} }, $descriptor"
                    } else {
                        continue
                    }
                    if (sqlParamIdx >= argRegs.size) continue
                    val sqlReg = argRegs[sqlParamIdx]
                    if (sqlReg > 255) continue
                    if (argRegs.withIndex().any { (pos, reg) -> pos != sqlParamIdx && reg == sqlReg }) continue

                    mut.replaceInstruction(
                        idx,
                        "invoke-static/range { v$sqlReg .. v$sqlReg }, $HOOKS_CLASS->rewriteTimelineSql(Ljava/lang/String;)Ljava/lang/String;",
                    )
                    mut.addInstructions(idx + 1, "move-result-object v$sqlReg\n$restoredInvoke")
                    rewrittenCallSites++
                }
            }
        }
        if (rewrittenCallSites == 0) {
            throw PatchException("Photos: Zero SQLiteDatabase rawQuery/rawQueryWithFactory call sites matched.")
        }
    }
}
