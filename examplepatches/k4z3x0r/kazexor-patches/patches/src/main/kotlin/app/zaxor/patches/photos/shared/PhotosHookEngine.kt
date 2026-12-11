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
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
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
    var cloneTargetPkg = PACKAGE_NAME
    val cloneRenamedMap = linkedMapOf<String, String>()
    var cloneAltPkgClass: String? = null
    var cloneAltPkgMethod: String? = null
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
