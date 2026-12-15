/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/shared/PhotosHookEngine.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Version-resilient zero-hardcoded-R8 Google Photos hook engine

package app.zaxor.patches.photos.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosConstants.PACKAGE_NAME
import app.zaxor.patches.photos.shared.PhotosConstants.RUNTIME_CLASS
import app.zaxor.patches.photos.shared.PhotosConstants.SETTINGS_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.WeakHashMap

internal const val PHOTOS_HOME_ACTIVITY_DESC = "Lcom/google/android/apps/photos/home/HomeActivity;"
private const val SERVER_PROMO_WITHOUT_PROTO =
    "Server promo but no loaded server promo proto found in graph callback."
private const val FEATURE_PROMO_TO_STRING = "FeaturePromo{id="

internal class PhotosRunState {
    var applicationOnCreateClass: String? = null
    var lifecycleHooked = false
    var promoRenderHooked = false
    var dcimCameraHooked = false
    var backupQueueHooked = false
    var shareSanitizerHooked = false
    var videoPlaybackHooked = false
    var cloneTargetPkg = PACKAGE_NAME
    val cloneRenamedMap = linkedMapOf<String, String>()
    var cloneAltPkgClass: String? = null
    var cloneAltPkgMethod: String? = null
    var microgRouteTable: PhotosPatchKernel.MicroGRouteTable? = null
    var googleCertsGuarded = false
    var playProtectGuarded = false
    var publicIds: Map<Pair<String, String>, Int>? = null
    val appliedFeatures = mutableSetOf<String>()
    val appliedDefaults = mutableSetOf<String>()
}

private val photosRunStates = WeakHashMap<Any, PhotosRunState>()

internal fun currentPhotosState(): PhotosRunState = synchronized(photosRunStates) {
    photosRunStates.getOrPut(packageMetadata) { PhotosRunState() }
}

internal data class PhotosMethodHit(
    val classDef: ClassDef,
    val method: Method,
) {
    val type: String get() = classDef.type
}

// ---- Dexlib2 Structural Utilities ----

internal fun Instruction.photosMethodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.photosFieldRef(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Instruction.photosStringRef(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun Instruction.photosIntLiteral(): Int? =
    (this as? NarrowLiteralInstruction)?.narrowLiteral

internal fun Method.photosContainsString(needle: String): Boolean =
    implementation?.instructions?.any { it.photosStringRef() == needle } == true

internal fun Method.photosContainsIntLiteral(value: Int): Boolean =
    implementation?.instructions?.any { it.photosIntLiteral() == value } == true

internal fun Method.photosContainsMethodCall(definingClass: String? = null, name: String? = null): Boolean =
    implementation?.instructions?.any { insn ->
        val r = insn.photosMethodRef() ?: return@any false
        (definingClass == null || r.definingClass == definingClass) && (name == null || r.name == name)
    } == true

internal fun ClassDef.photosHasString(needle: String): Boolean =
    methods.any { it.photosContainsString(needle) }

internal fun MutableMethod.photosLocalRegisterCount(): Int {
    val impl = implementation ?: return 0
    val thisSlot = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val paramWords = parameterTypes.sumOf { p -> if (p.toString() == "J" || p.toString() == "D") 2 else 1 }
    return (impl.registerCount - (thisSlot + paramWords)).coerceAtLeast(0)
}

internal fun MutableMethod.photosIndexAfterSuperCall(superName: String): Int {
    val idx = instructions.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_SUPER && insn.photosMethodRef()?.name == superName
    }
    return if (idx >= 0) idx + 1 else 0
}

internal fun Document.photosEl(
    tag: String,
    vararg attrs: Pair<String, String>,
    children: List<Element> = emptyList(),
): Element = createElement(tag).apply {
    for ((k, v) in attrs) setAttribute(k, v)
    for (c in children) appendChild(c)
}

internal fun photosMethodsUsing(needles: Set<String>): Map<String, List<PhotosMethodHit>> {
    val result = HashMap<String, MutableList<PhotosMethodHit>>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            val insns = m.implementation?.instructions ?: continue
            var matchedForMethod: MutableSet<String>? = null
            for (insn in insns) {
                val s = insn.photosStringRef() ?: continue
                if (s in needles) {
                    val set = matchedForMethod ?: HashSet<String>().also { matchedForMethod = it }
                    if (set.add(s)) {
                        result.getOrPut(s) { mutableListOf() }.add(PhotosMethodHit(cls, m))
                    }
                }
            }
        }
    }
    return result
}

internal fun photosMutable(hit: PhotosMethodHit): MutableMethod =
    mutableClassDefBy(hit.type).methods.single {
        it.name == hit.method.name &&
            it.parameterTypes == hit.method.parameterTypes &&
            it.returnType == hit.method.returnType
    }

internal fun photosClinitStrings(type: String): Set<String> =
    classDefByOrNull(type)?.methods?.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions
        ?.mapNotNull { it.photosStringRef() }?.toSet().orEmpty()

internal fun isPhotosSubtypeOf(typeDesc: String, targetBase: String): Boolean {
    if (typeDesc == targetBase) return true
    var cursor: String? = typeDesc
    var hops = 0
    while (cursor != null && cursor != "Ljava/lang/Object;" && hops++ < 16) {
        if (cursor == targetBase) return true
        val def = classDefByOrNull(cursor) ?: break
        cursor = def.superclass
    }
    val stopped = cursor ?: typeDesc
    if (targetBase == "Landroid/view/View;") {
        return stopped == "Landroid/view/View;" ||
            stopped == "Landroid/view/ViewGroup;" ||
            stopped == "Landroid/view/SurfaceView;" ||
            stopped == "Landroid/view/TextureView;" ||
            stopped.startsWith("Landroid/widget/") ||
            stopped.startsWith("Landroid/webkit/WebView")
    }
    if (targetBase == "Landroid/app/Activity;") {
        return stopped.startsWith("Landroid/app/") && stopped.endsWith("Activity;")
    }
    return false
}

internal fun resolvePhotosPublicResourceId(type: String, name: String): Int? {
    val state = currentPhotosState()
    val map = state.publicIds ?: run {
        val loaded = HashMap<Pair<String, String>, Int>()
        try {
            document("res/values/public.xml").use { doc ->
                val nodes = doc.getElementsByTagName("public")
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val t = el.getAttribute("type")
                    val n = el.getAttribute("name")
                    val rawId = el.getAttribute("id")
                    if (t.isNotEmpty() && n.isNotEmpty() && rawId.startsWith("0x")) {
                        rawId.substring(2).toLongOrNull(16)?.toInt()?.let { id ->
                            loaded[t to n] = id
                        }
                    }
                }
            }
        } catch (_: Throwable) {
        }
        state.publicIds = loaded
        loaded
    }
    return map[type to name]
}

// ---- Unified FeaturePromoManagerMixin Hook (shared by Hide AI, Hide Promos, Hide Memories, Hide Print) ----

internal fun ensurePhotosPromoRenderHooked() {
    val state = currentPhotosState()
    if (state.promoRenderHooked) return

    val anchors = photosMethodsUsing(setOf(SERVER_PROMO_WITHOUT_PROTO, FEATURE_PROMO_TO_STRING))
    val render = anchors[SERVER_PROMO_WITHOUT_PROTO]?.singleOrNull()
        ?: throw PatchException("Photos: FeaturePromoManagerMixin render method not found.")
    val method = render.method
    if (method.returnType != "V" || method.parameterTypes.size != 2 || AccessFlags.STATIC.isSet(method.accessFlags)) {
        throw PatchException("Photos: FeaturePromoManagerMixin render signature changed.")
    }
    val chosenType = method.parameterTypes[0].toString()
    val promoType = anchors[FEATURE_PROMO_TO_STRING]?.singleOrNull()?.type
        ?: throw PatchException("Photos: FeaturePromo class not found.")
    val chosenDef = classDefByOrNull(chosenType)
        ?: throw PatchException("Photos: Chosen promo class $chosenType not found.")
    val promoField = chosenDef.fields.singleOrNull { it.type == promoType && !AccessFlags.STATIC.isSet(it.accessFlags) }
        ?: throw PatchException("Photos: Chosen promo no longer holds a single FeaturePromo field.")

    val promoDef = classDefByOrNull(promoType)
        ?: throw PatchException("Photos: FeaturePromo def $promoType not found.")
    val instFields = promoDef.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
    val idField = instFields.singleOrNull { it.type == "Ljava/lang/String;" }
        ?: throw PatchException("Photos: FeaturePromo no longer has a single String id field.")

    fun findEnumField(vararg enumNames: String, label: String): Field =
        instFields.singleOrNull { f ->
            f.type.startsWith("L") && f.type != "Ljava/lang/String;" &&
                photosClinitStrings(f.type).containsAll(enumNames.toList())
        } ?: throw PatchException("Photos: FeaturePromo missing $label enum field.")

    val categoryField = findEnumField("MONETIZATION", "URGENT_PRIVACY_LEGAL", label = "category")
    val surfaceField = findEnumField("ALL_PHOTOS_GRID", "ASK_PHOTOS", label = "surface")

    val mutRender = photosMutable(render)
    val locals = mutRender.photosLocalRegisterCount()
    if (locals < 3) {
        throw PatchException("Photos: FeaturePromoManagerMixin render lacks 3 low scratch registers (locals=$locals).")
    }
    val origFirst = mutRender.getInstruction(0)
    mutRender.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v0, p1
            if-eqz v0, :zaxor_photos_show_promo
            iget-object v0, v0, $chosenType->${promoField.name}:$promoType
            if-eqz v0, :zaxor_photos_show_promo
            iget-object v1, v0, $promoType->${categoryField.name}:${categoryField.type}
            iget-object v2, v0, $promoType->${idField.name}:Ljava/lang/String;
            iget-object v0, v0, $promoType->${surfaceField.name}:${surfaceField.type}
            invoke-static { v1, v2, v0 }, $HOOKS_CLASS->shouldSuppressPromo(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :zaxor_photos_show_promo
            return-void
        """.trimIndent(),
        ExternalLabel("zaxor_photos_show_promo", origFirst),
    )
    state.promoRenderHooked = true
}

/**
 * Shared single deterministic hook for the (String)Z DCIM camera-folder check used by both
 * ONLY_REAL_CAMERA_DCIM and ENABLE_DCIM_BACKUP_CONTROL so they never collide.
 */
internal fun ensurePhotosDcimHooked() {
    val state = currentPhotosState()
    if (state.dcimCameraHooked) return

    val candidates = mutableListOf<Pair<String, String>>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (m.returnType != "Z") continue
            if (m.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;")) continue
            if (m.photosContainsString("/mars_files/") && m.photosContainsString("/dcim/")) {
                candidates += cls.type to m.name
            }
        }
    }
    val (clsType, mName) = candidates.firstOrNull()
        ?: throw PatchException("Photos: Could not locate DCIM camera folder check (/mars_files/, /dcim/).")
    val mut = mutableClassDefBy(clsType).methods.first {
        it.name == mName && it.returnType == "Z" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
    }
    if (mut.photosLocalRegisterCount() < 1) {
        throw PatchException("Photos: Camera folder method $clsType->$mName lacks 1 local register.")
    }
    val pathParam = if (AccessFlags.STATIC.isSet(mut.accessFlags)) "p0" else "p1"
    val orig = mut.getInstruction(0)
    mut.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { $pathParam .. $pathParam }, $HOOKS_CLASS->cameraFolderDecision(Ljava/lang/String;)I
            move-result v0
            if-ltz v0, :zaxor_photos_stock_camera_rule
            return v0
        """.trimIndent(),
        ExternalLabel("zaxor_photos_stock_camera_rule", orig),
    )
    state.dcimCameraHooked = true
}

/**
 * Shared single deterministic hook for Google Photos' real BackupQueue + QueueItem batch loader
 * used by both SMART_VIDEO_BACKUP_CAP and SMART_POWER_NETWORK_BACKUP (zero hardcoded R8 names).
 */
internal fun ensurePhotosBackupQueueHooked() {
    val state = currentPhotosState()
    if (state.backupQueueHooked) return

    // 1. Structurally discover BackupQueue (Luxj-equivalent) via its <clinit> trace names & cursor column keys
    var backupQueueType: String? = null
    classDefForEach { cls ->
        if (backupQueueType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val clinitStrings = photosClinitStrings(cls.type)
        if ("BackupQueue" !in clinitStrings || "BackupQueue.hasItems" !in clinitStrings) return@classDefForEach
        val hasCursorDecoder = cls.methods.any { m ->
            m.photosContainsString("dedup_key") &&
                m.photosContainsString("size_bytes") &&
                m.photosContainsString("upload_attempt_count")
        }
        if (hasCursorDecoder) {
            backupQueueType = cls.type
        }
    }
    val queueClsType = backupQueueType
        ?: throw PatchException("Photos: BackupQueue class not found (expected BackupQueue + BackupQueue.hasItems).")

    // 2. Structurally discover QueueItem (Luxu-equivalent) via its diagnostic toString() labels
    var queueItemDef: ClassDef? = null
    classDefForEach { cls ->
        if (queueItemDef != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val ts = cls.methods.firstOrNull {
            it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
        } ?: return@classDefForEach
        if (ts.photosContainsString("QueueItem{dedupKey: ") &&
            ts.photosContainsString(", contentUri: ") &&
            ts.photosContainsString(", isImage: ")
        ) {
            queueItemDef = cls
        }
    }
    val itemDef = queueItemDef
        ?: throw PatchException("Photos: Backup QueueItem class not found (expected QueueItem{dedupKey: ).")

    val itemInstFields = itemDef.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
    val contentUriField = itemInstFields.singleOrNull { it.type == "Landroid/net/Uri;" }?.name
        ?: throw PatchException("Photos: Backup QueueItem lacks unique Landroid/net/Uri; contentUri field.")

    val itemToStringInsns = itemDef.methods.first {
        it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
    }.implementation?.instructions?.toList().orEmpty()

    // Trace exact isImage boolean field appended right after const-string ", isImage: "
    val isImageLabelIdx = itemToStringInsns.indexOfFirst { it.photosStringRef() == ", isImage: " }
    var isImageBoolReg = -1
    if (isImageLabelIdx >= 0) {
        for (j in isImageLabelIdx + 1 until minOf(itemToStringInsns.size, isImageLabelIdx + 8)) {
            val insn = itemToStringInsns[j]
            val ref = insn.photosMethodRef() ?: continue
            if (ref.definingClass == "Ljava/lang/StringBuilder;" &&
                ref.name == "append" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("Z")
            ) {
                isImageBoolReg = when (insn) {
                    is FiveRegisterInstruction -> insn.registerD
                    is RegisterRangeInstruction -> insn.startRegister + 1
                    else -> -1
                }
                break
            }
        }
    }
    var isImageField: String? = null
    if (isImageBoolReg >= 0) {
        var trackedReg = isImageBoolReg
        for (j in isImageLabelIdx - 1 downTo 0) {
            val insn = itemToStringInsns[j]
            if ((insn.opcode == Opcode.MOVE || insn.opcode == Opcode.MOVE_FROM16 || insn.opcode == Opcode.MOVE_16) &&
                insn is TwoRegisterInstruction && insn.registerA == trackedReg
            ) {
                trackedReg = insn.registerB
                continue
            }
            if (insn.opcode == Opcode.IGET_BOOLEAN && insn is TwoRegisterInstruction && insn.registerA == trackedReg) {
                val fRef = insn.photosFieldRef()
                if (fRef != null && fRef.definingClass == itemDef.type && fRef.type == "Z") {
                    isImageField = fRef.name
                    break
                }
            }
        }
    }
    val resolvedIsImageField = isImageField
        ?: throw PatchException("Photos: Could not resolve QueueItem isImage boolean field from toString().")

    // Identify sizeBytes (the primitive long field on QueueItem not printed by toString(), which prints timestamps)
    val toStringWideFields = itemToStringInsns.mapNotNull { insn ->
        if (insn.opcode != Opcode.IGET_WIDE) return@mapNotNull null
        val fRef = insn.photosFieldRef() ?: return@mapNotNull null
        if (fRef.definingClass == itemDef.type && fRef.type == "J") fRef.name else null
    }.toSet()
    val sizeBytesCandidates = itemInstFields.filter { it.type == "J" && it.name !in toStringWideFields }
    val sizeBytesField = sizeBytesCandidates.singleOrNull()?.name
        ?: throw PatchException(
            "Photos: Backup QueueItem sizeBytes long field ambiguous (${sizeBytesCandidates.map { it.name }}).",
        )

    applyPhotosDefault("photos_backup_queue_item_fields", "$resolvedIsImageField|$sizeBytesField|$contentUriField")

    // 3. Hook BackupQueue batch list loaders (filterBackupQueueList) and hasItems power/network defer guard
    val mutQueueCls = mutableClassDefBy(queueClsType)
    var hookedListMethods = 0
    var hookedHasItems = false

    for (mut in mutQueueCls.methods) {
        if (AccessFlags.STATIC.isSet(mut.accessFlags) || mut.implementation == null) continue

        // 3a. Power/network defer guard on BackupQueue.hasItems(accountId, queryOpts)Z
        if (!hookedHasItems &&
            mut.returnType == "Z" &&
            mut.parameterTypes.size == 2 &&
            mut.parameterTypes[0].toString() == "I" &&
            mut.photosContainsMethodCall("Landroid/database/Cursor;", "getCount")
        ) {
            if (PhotosPatchKernel.prependFeatureGuard(
                    mut,
                    "shouldDeferBackupByPowerOrNetwork",
                    GuardOutcome.RETURN_FALSE,
                    "kazexor_photos_allow_backup_has_items",
                )
            ) {
                hookedHasItems = true
            }
            continue
        }

        // 3b. Item-level video cap + power/network filter on all BackupQueue List<QueueItem> loaders
        if (mut.returnType != "Ljava/util/List;") continue
        val buildsItemList = mut.photosContainsMethodCall("Landroid/database/Cursor;", "moveToNext") ||
            mut.photosContainsMethodCall("Ljava/util/ArrayList;", "<init>")
        if (!buildsItemList) continue

        val code = mut.implementation!!.instructions.toList()
        var wrappedReturn = false
        for (idx in code.indices.reversed()) {
            if (code[idx].opcode != Opcode.RETURN_OBJECT) continue
            val reg = (code[idx] as OneRegisterInstruction).registerA
            mut.addInstructions(idx + 1, "move-result-object v$reg\nreturn-object v$reg")
            mut.replaceInstruction(
                idx,
                "invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->filterBackupQueueList(Ljava/util/List;)Ljava/util/List;",
            )
            wrappedReturn = true
        }
        if (wrappedReturn) hookedListMethods++
    }

    if (hookedListMethods == 0) {
        throw PatchException("Photos: BackupQueue returned zero hookable List<QueueItem> loader methods.")
    }
    state.backupQueueHooked = true
}

/**
 * Shared single deterministic Intent.createChooser share sanitizer hook used by both
 * AUTO_SCRUB_EXIF_ON_SHARE and SANITIZE_SHARED_LINKS.
 */
internal fun ensurePhotosShareSanitizerHooked() {
    val state = currentPhotosState()
    if (state.shareSanitizerHooked) return

    val sites = PhotosPatchKernel.bindStaticCallFirstArgObserver(
        targetClass = "Landroid/content/Intent;",
        targetMethodName = "createChooser",
        firstParamType = "Landroid/content/Intent;",
        observerClass = HOOKS_CLASS,
        observerMethod = "sanitizeOutgoingIntent",
    )
    if (sites == 0) {
        throw PatchException("Photos: Could not locate any Intent.createChooser share sites.")
    }
    state.shareSanitizerHooked = true
}

/**
 * Shared single deterministic MediaPlayer + structural Media3/ExoPlayer bridge used by both
 * VIDEO_PLAYBACK_CONTROLS and DISABLE_GRID_VIDEO_AUTOPLAY.
 */
internal fun ensurePhotosVideoPlaybackHooked() {
    val state = currentPhotosState()
    if (state.videoPlaybackHooked) return

    PhotosPatchKernel.redirectVirtualCallsToStatic(
        listOf(
            PhotosPatchKernel.VirtualCallRedirect(
                superClass = "Landroid/media/MediaPlayer;",
                methodName = "start",
                parameterTypes = emptyList(),
                returnType = "V",
                staticBridge = "$HOOKS_CLASS->onMediaPlayerStart(Landroid/media/MediaPlayer;)V",
            ),
        ),
    )

    var playbackParamsDesc: String? = null
    val exoImplCandidates = mutableListOf<String>()

    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        if (playbackParamsDesc == null &&
            cls.methods.any { it.name == "toString" && it.photosContainsString("PlaybackParameters(speed=%.2f, pitch=%.2f)") } &&
            cls.methods.any { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("F", "F") }
        ) {
            playbackParamsDesc = cls.type
        }
        if (cls.photosHasString("ExoPlayerImpl") && cls.photosHasString("Init ")) {
            exoImplCandidates += cls.type
        }
    }

    val paramsDesc = playbackParamsDesc
        ?: throw PatchException("Photos: Media3 PlaybackParameters class not found.")
    if (exoImplCandidates.isEmpty()) {
        throw PatchException("Photos: Media3 ExoPlayerImpl class not found.")
    }
    val bestParamsClassJava = paramsDesc.removePrefix("L").removeSuffix(";").replace('/', '.')
    var bestSetParamsName = ""
    var bestSetRepeatName = ""
    var bestSetVolumeName = ""
    var bestSetPlayWhenReadyName = ""

    for (exoType in exoImplCandidates) {
        val mutCls = mutableClassDefBy(exoType)
        // Structural discovery of public ExoPlayerImpl.setPlaybackParameters(PlaybackParameters)V (#202):
        // Avoid matching private/internal helpers on R8-minified builds; prefer PUBLIC + EVENT_PLAYBACK_PARAMETERS_CHANGED=12.
        val setParams = mutCls.methods.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                it.name == "setPlaybackParameters" &&
                it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(paramsDesc) &&
                it.implementation != null
        } ?: mutCls.methods.firstOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf(paramsDesc) &&
                (m.implementation?.instructions?.count() ?: 0) >= 12 &&
                m.photosContainsIntLiteral(12)
        } ?: mutCls.methods.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(paramsDesc) &&
                it.implementation != null
        } ?: mutCls.methods.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(paramsDesc) &&
                it.implementation != null
        }
        if (setParams != null && bestSetParamsName.isEmpty()) {
            bestSetParamsName = setParams.name
        }

        // Structural discovery of ExoPlayerImpl.setPlayWhenReady(Z)V (works on both unobfuscated & R8-minified builds):
        // Media3 setPlayWhenReady(boolean) delegates straight to updatePlayWhenReady(playWhenReady, USER_REQUEST=1).
        val setPlayWhenReady = mutCls.methods.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.name == "setPlayWhenReady" &&
                it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                it.implementation != null
        } ?: mutCls.methods.singleOrNull { m ->
            if (AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V") return@singleOrNull false
            if (m.parameterTypes.map(CharSequence::toString) != listOf("Z")) return@singleOrNull false
            val insns = m.implementation?.instructions?.toList() ?: return@singleOrNull false
            if (insns.size !in 4..16) return@singleOrNull false
            val passesUserReasonOne = insns.any { it.photosIntLiteral() == 1 }
            val callsInternalUpdate = insns.any { insn ->
                val r = insn.photosMethodRef() ?: return@any false
                r.definingClass == exoType &&
                    r.returnType == "V" &&
                    r.parameterTypes.map(CharSequence::toString) == listOf("Z", "I")
            }
            passesUserReasonOne && callsInternalUpdate
        }
        if (setPlayWhenReady != null) {
            setPlayWhenReady.addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p1 }, $HOOKS_CLASS->onExoSetPlayWhenReady(Ljava/lang/Object;Z)Z
                    move-result p1
                """.trimIndent(),
            )
            if (bestSetPlayWhenReadyName.isEmpty()) {
                bestSetPlayWhenReadyName = setPlayWhenReady.name
            }
        }

        // Structural discovery of ExoPlayerImpl.setRepeatMode(I)V:
        // Media3 sends internal MSG_SET_REPEAT_MODE=11 and dispatches EVENT_REPEAT_MODE_CHANGED=8.
        if (bestSetRepeatName.isEmpty()) {
            val repeatMethod = mutCls.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == "setRepeatMode" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("I")
            } ?: mutCls.methods.singleOrNull { m ->
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V") return@singleOrNull false
                if (m.parameterTypes.map(CharSequence::toString) != listOf("I")) return@singleOrNull false
                val insns = m.implementation?.instructions?.toList() ?: return@singleOrNull false
                insns.size >= 15 && m.photosContainsIntLiteral(11) && m.photosContainsIntLiteral(8)
            }
            if (repeatMethod != null) bestSetRepeatName = repeatMethod.name
        }

        // Structural discovery of ExoPlayerImpl.setVolume(F)V:
        // Media3 clamps [0f, 1f], sends MSG_SET_VOLUME=32, and dispatches EVENT_VOLUME_CHANGED=22.
        if (bestSetVolumeName.isEmpty()) {
            val volumeMethod = mutCls.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == "setVolume" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("F")
            } ?: mutCls.methods.singleOrNull { m ->
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V") return@singleOrNull false
                if (m.parameterTypes.map(CharSequence::toString) != listOf("F")) return@singleOrNull false
                val insns = m.implementation?.instructions?.toList() ?: return@singleOrNull false
                insns.size >= 15 && m.photosContainsIntLiteral(32) && m.photosContainsIntLiteral(22)
            } ?: mutCls.methods.singleOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("F") &&
                    (m.implementation?.instructions?.count() ?: 0) >= 10
            }
            if (volumeMethod != null) bestSetVolumeName = volumeMethod.name
        }
    }

    if (bestSetParamsName.isEmpty() ||
        bestSetPlayWhenReadyName.isEmpty() ||
        bestSetRepeatName.isEmpty() ||
        bestSetVolumeName.isEmpty()
    ) {
        throw PatchException(
            "Photos: Incomplete Media3 ExoPlayer bridge discovery " +
                "(params=$bestSetParamsName, playWhenReady=$bestSetPlayWhenReadyName, " +
                "repeat=$bestSetRepeatName, volume=$bestSetVolumeName).",
        )
    }

    applyPhotosDefault(
        "photos_exo_bridge",
        "$bestParamsClassJava|$bestSetParamsName|$bestSetRepeatName|$bestSetVolumeName|$bestSetPlayWhenReadyName",
    )
    state.videoPlaybackHooked = true
}

// ---- Application & Lifecycle Bootstrap ----

internal fun resolvePhotosApplicationOnCreate(): MutableMethod {
    val state = currentPhotosState()
    state.applicationOnCreateClass?.let { cached ->
        return mutableClassDefBy(cached).methods.single {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
    }

    var appClassName = "com.google.android.apps.photos.PhotosRoot_Application"
    document("AndroidManifest.xml").use { manifest ->
        val app = manifest.getElementsByTagName("application").item(0) as? Element
        val declared = app?.getAttribute("android:name").orEmpty().trim()
        if (declared.isNotEmpty()) {
            val pkg = (manifest.getElementsByTagName("manifest").item(0) as? Element)?.getAttribute("package")
                ?: PACKAGE_NAME
            appClassName = when {
                declared.startsWith(".") -> pkg + declared
                !declared.contains('.') -> "$pkg.$declared"
                else -> declared
            }
        }
    }

    var cursor: String? = "L${appClassName.replace('.', '/')};"
    while (cursor != null && cursor != "Landroid/app/Application;" && cursor != "Ljava/lang/Object;") {
        val def = classDefByOrNull(cursor) ?: break
        val onCreate = def.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
        if (onCreate != null) {
            state.applicationOnCreateClass = def.type
            return mutableClassDefBy(def.type).methods.single {
                it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }
        }
        cursor = def.superclass
    }
    throw PatchException("Photos: Could not locate Application.onCreate() starting from $appClassName")
}

internal fun ensurePhotosLifecycleHooked() {
    val state = currentPhotosState()
    if (state.lifecycleHooked) return

    val appOnCreate = resolvePhotosApplicationOnCreate()
    // Invoke PhotosRuntime.onApplicationCreate(this) BEFORE super.onCreate() using 0 local registers
    // so registerBuildMetadata(), PhotosSettings, and CrashGuard are live from instruction 0.
    appOnCreate.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
    )

    // Hook HomeActivity.onNewIntent(Intent)V for deep-link hub routing when already running.
    var cursor: String? = PHOTOS_HOME_ACTIVITY_DESC
    while (cursor != null && cursor != "Landroid/app/Activity;" && cursor != "Ljava/lang/Object;") {
        val def = classDefByOrNull(cursor) ?: break
        val hasOnNewIntent = def.methods.any {
            it.name == "onNewIntent" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Intent;") &&
                it.returnType == "V" &&
                it.implementation != null
        }
        if (hasOnNewIntent) {
            val mut = mutableClassDefBy(def.type).methods.single {
                it.name == "onNewIntent" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Intent;") &&
                    it.returnType == "V" &&
                    it.implementation != null
            }
            mut.addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
            )
            break
        }
        cursor = def.superclass
    }

    // Guarantee USE_BIOMETRIC permission in AndroidManifest.xml (Wave G security invariant).
    document("AndroidManifest.xml").use { manifest ->
        val root = manifest.documentElement
        val perms = manifest.getElementsByTagName("uses-permission")
        var hasBio = false
        for (i in 0 until perms.length) {
            val el = perms.item(i) as? Element ?: continue
            if (el.getAttribute("android:name") == "android.permission.USE_BIOMETRIC") {
                hasBio = true
                break
            }
        }
        if (!hasBio) {
            root.insertBefore(
                manifest.photosEl("uses-permission", "android:name" to "android.permission.USE_BIOMETRIC"),
                root.firstChild,
            )
        }
    }

    state.lifecycleHooked = true
}

private fun resolvePhotosMetadataAnchor(): MutableMethod {
    val extClass = mutableClassDefBy(SETTINGS_CLASS)
    return extClass.methods.singleOrNull {
        it.name == "registerBuildMetadata" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("Photos: PhotosSettings.registerBuildMetadata() anchor not found in extension.")
}

internal fun markPhotosFeatureApplied(featureId: String) {
    val state = currentPhotosState()
    if (!state.appliedFeatures.add(featureId)) return
    val anchor = resolvePhotosMetadataAnchor()
    if (anchor.photosLocalRegisterCount() < 1) {
        throw PatchException("Photos: registerBuildMetadata() lacks 1 local register for markApplied($featureId).")
    }
    anchor.addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static { v0 }, $SETTINGS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun applyPhotosDefault(key: String, value: String) {
    val state = currentPhotosState()
    if (!state.appliedDefaults.add(key)) return
    val anchor = resolvePhotosMetadataAnchor()
    if (anchor.photosLocalRegisterCount() < 2) {
        throw PatchException("Photos: registerBuildMetadata() lacks 2 local registers for setBuildDefault($key).")
    }
    val safeVal = value.replace("\\", "\\\\").replace("\"", "\\\"")
    anchor.addInstructions(
        0,
        """
            const-string v0, "$key"
            const-string v1, "$safeVal"
            invoke-static { v0, v1 }, $SETTINGS_CLASS->setBuildDefault(Ljava/lang/String;Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/**
 * 3-Layer Clean-Room Play Protect / GmsDeviceCompliance Guard for Google Photos (Fixes Issue #173):
 * 1. Neutralizes GmsDeviceCompliance status objects (ENFORCE / DO_NOT_ENFORCE) to DO_NOT_ENFORCE.
 * 2. Guards startActivity & follow-up finish* inside methods referencing UncertifiedDeviceActivity.
 * 3. Short-circuits UncertifiedDeviceActivity.onCreate(Bundle) right after super.onCreate.
 */
internal fun ensurePhotosPlayProtectGuardInstalled(): Int {
    val state = currentPhotosState()
    if (state.playProtectGuarded) return 0

    val complianceStatusClasses = mutableListOf<String>()
    val uncertifiedActivityClasses = mutableListOf<String>()
    val uncertifiedLauncherClasses = mutableListOf<String>()

    fun Instruction.photosTypeRef(): String? =
        ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

    fun methodRefsUncertified(m: Method): Boolean {
        val insns = m.implementation?.instructions ?: return false
        return insns.any { insn ->
            (insn.opcode == Opcode.CONST_CLASS && insn.photosTypeRef()?.endsWith("/UncertifiedDeviceActivity;") == true) ||
                ((insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                    insn.photosStringRef()?.endsWith(".UncertifiedDeviceActivity") == true)
        }
    }

    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        if (cls.type.endsWith("/UncertifiedDeviceActivity;") &&
            cls.methods.any {
                it.name == "onCreate" && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;") &&
                    it.implementation != null
            }
        ) {
            uncertifiedActivityClasses += cls.type
        }
        val toStringMethod = cls.methods.firstOrNull {
            it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
        }
        if (toStringMethod != null) {
            val strs = toStringMethod.implementation?.instructions?.mapNotNull { it.photosStringRef() }?.toSet().orEmpty()
            if ("ENFORCE" in strs && "DO_NOT_ENFORCE" in strs && "NOT_SET" in strs && "UNKNOWN" in strs) {
                complianceStatusClasses += cls.type
            }
        }
        if (cls.methods.any { methodRefsUncertified(it) }) {
            uncertifiedLauncherClasses += cls.type
        }
    }

    var patched = 0

    // Layer 1: Neutralize GmsDeviceCompliance status objects
    for (clsType in complianceStatusClasses) {
        val mutCls = mutableClassDefBy(clsType)
        val toStringInsns = mutCls.methods.firstOrNull {
            it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
        }?.implementation?.instructions?.toList().orEmpty()

        val codeOffsetByIdx = IntArray(toStringInsns.size)
        val idxByCodeOffset = HashMap<Int, Int>(toStringInsns.size * 2)
        var off = 0
        for (i in toStringInsns.indices) {
            codeOffsetByIdx[i] = off
            idxByCodeOffset[off] = i
            off += toStringInsns[i].codeUnits
        }
        var enforceVal: Int? = null
        var doNotEnforceVal: Int? = null
        for (i in 1 until toStringInsns.size) {
            val br = toStringInsns[i]
            if (br.opcode != Opcode.IF_EQ && br.opcode != Opcode.IF_NE) continue
            val lit = toStringInsns[i - 1].photosIntLiteral() ?: continue
            val targetOffset = codeOffsetByIdx[i] + (br as OffsetInstruction).codeOffset
            val targetIdx = idxByCodeOffset[targetOffset] ?: continue
            val label = toStringInsns[targetIdx].photosStringRef()
            if (br.opcode == Opcode.IF_EQ) {
                when (label) {
                    "ENFORCE" -> enforceVal = lit
                    "DO_NOT_ENFORCE" -> doNotEnforceVal = lit
                }
            }
        }

        if (doNotEnforceVal != null) {
            for (ctor in mutCls.methods) {
                if (ctor.name == "<init>" && ctor.returnType == "V" &&
                    ctor.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                    ctor.implementation != null
                ) {
                    val p1Reg = ctor.photosLocalRegisterCount() + 1
                    val op = if (p1Reg < 16 && doNotEnforceVal in -8..7) {
                        "const/4 p1, $doNotEnforceVal"
                    } else {
                        "const/16 p1, $doNotEnforceVal"
                    }
                    ctor.addInstructions(0, op)
                    patched++
                }
            }
        }

        for (m in mutCls.methods) {
            if (m.parameterTypes.isEmpty() && m.returnType == "Z" && m.implementation != null) {
                val insns = m.implementation!!.instructions.toList()
                val cmpLit = insns.firstNotNullOfOrNull { it.photosIntLiteral()?.takeIf { lit -> lit != 0 } }
                val safeBool = when {
                    doNotEnforceVal != null && cmpLit == doNotEnforceVal -> 1
                    enforceVal != null && cmpLit == enforceVal -> 0
                    else -> 0
                }
                if (m.photosLocalRegisterCount() >= 1) {
                    m.addInstructions(0, "const/4 v0, $safeBool\nreturn v0")
                    patched++
                }
            }
        }
    }

    // Layer 2: Guard startActivity & finish* inside methods referencing UncertifiedDeviceActivity
    for (clsType in uncertifiedLauncherClasses) {
        val mutCls = mutableClassDefBy(clsType)
        for (mutMethod in mutCls.methods) {
            if (!methodRefsUncertified(mutMethod)) continue
            val insns = mutMethod.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices.reversed()) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = insn.photosMethodRef() ?: continue
                val params = ref.parameterTypes.map(CharSequence::toString)
                val bridge = when {
                    ref.name == "startActivity" && ref.returnType == "V" && params == listOf("Landroid/content/Intent;") ->
                        "$HOOKS_CLASS->guardedStartActivity(Landroid/content/Context;Landroid/content/Intent;)V"
                    ref.name == "startActivity" && ref.returnType == "V" && params == listOf("Landroid/content/Intent;", "Landroid/os/Bundle;") ->
                        "$HOOKS_CLASS->guardedStartActivityWithOptions(Landroid/content/Context;Landroid/content/Intent;Landroid/os/Bundle;)V"
                    ref.name == "finish" && ref.returnType == "V" && params.isEmpty() ->
                        "$HOOKS_CLASS->guardedFinish(Landroid/app/Activity;)V"
                    ref.name == "finishAffinity" && ref.returnType == "V" && params.isEmpty() ->
                        "$HOOKS_CLASS->guardedFinishAffinity(Landroid/app/Activity;)V"
                    ref.name == "finishAndRemoveTask" && ref.returnType == "V" && params.isEmpty() ->
                        "$HOOKS_CLASS->guardedFinishAndRemoveTask(Landroid/app/Activity;)V"
                    else -> null
                } ?: continue
                val replacement = when (insn) {
                    is FiveRegisterInstruction -> {
                        val regs = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                            .take(insn.registerCount)
                            .joinToString(", ") { "v$it" }
                        "invoke-static { $regs }, $bridge"
                    }
                    is RegisterRangeInstruction -> {
                        val end = insn.startRegister + insn.registerCount - 1
                        "invoke-static/range { v${insn.startRegister} .. v$end }, $bridge"
                    }
                    else -> null
                } ?: continue
                mutMethod.replaceInstruction(i, replacement)
                patched++
            }
        }
    }

    // Layer 3: Short-circuit UncertifiedDeviceActivity.onCreate(Bundle)
    for (clsType in uncertifiedActivityClasses) {
        val mutCls = mutableClassDefBy(clsType)
        val onCreate = mutCls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;") &&
                it.implementation != null
        } ?: continue
        val insns = onCreate.implementation!!.instructions.toList()
        val superIdx = insns.indexOfFirst { insn ->
            (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                insn.photosMethodRef()?.name == "onCreate"
        }
        if (superIdx >= 0) {
            onCreate.addInstructions(
                superIdx + 1,
                """
                    invoke-virtual/range { p0 .. p0 }, Landroid/app/Activity;->finish()V
                    return-void
                """.trimIndent(),
            )
            patched++
        }
    }

    state.playProtectGuarded = true
    return patched
}
