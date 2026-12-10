// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/DexHookEngine.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Register-safe DEX guard helpers & shared idempotent hooks

package io.github.ryuuseiakira.locket.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val REACT_PROMISE_TYPE = "Lcom/facebook/react/bridge/Promise;"
private const val STRING_TYPE = "Ljava/lang/String;"
private const val MAP_TYPE = "Ljava/util/Map;"
private const val NOTIFICATION_HANDLER_CLASS = "Lcom/locket/Locket/NotificationHandler;"

internal val mainApplicationOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/MainApplication;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

internal val mainActivityOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/MainActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

internal val mainActivityOnResumeFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/MainActivity;",
    name = "onResume",
    parameters = emptyList(),
    returnType = "V",
)

internal val mainActivityOnNewIntentFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/MainActivity;",
    name = "onNewIntent",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "V",
)

internal val rnfbConfigGetConstantsFingerprint = Fingerprint(
    definingClass = "Lio/invertase/firebase/config/ReactNativeFirebaseConfigModule;",
    name = "getConstants",
    parameters = emptyList(),
    returnType = "Ljava/util/Map;",
)

/** Registers [featureId] as applied in `MainApplication.onCreate` using the unified `markApplied(String)` hook. */
internal fun markFeatureAppliedInMainApplication(featureId: String) {
    val method = mainApplicationOnCreateFingerprint.method
    if (method.localRegisterCount() < 1) {
        throw PatchException("MainApplication.onCreate has no spare local register for markApplied(\"$featureId\").")
    }
    method.addInstructions(
        method.indexAfterSettingsInitOrSuper(),
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/**
 * Records a Morphe patch-time option default in `MainApplication.onCreate` via
 * `LocketPatchesSettings.applyPatchDefault("optionId=value")`, reusing `v0`.
 */
internal fun applyPatchDefaultInMainApplication(optionId: String, value: String) {
    val method = mainApplicationOnCreateFingerprint.method
    if (method.localRegisterCount() < 1) {
        throw PatchException("MainApplication.onCreate has no spare local register for applyPatchDefault(\"$optionId\").")
    }
    val escaped = escapeSmaliString("$optionId=$value")
    method.addInstructions(
        method.indexAfterSettingsInitOrSuper(),
        """
            const-string v0, "$escaped"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->applyPatchDefault(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/**
 * Records user-configured Morphe custom caption preset cards in `MainApplication.onCreate` via
 * `LocketPatchesSettings.setPatchCustomPresets(String)`, reusing `v0`.
 * Adapted with GPL-3.0 attribution from k4z3x0r/kazexor-patches.
 */
internal fun setPatchCustomPresetsInMainApplication(spec: String) {
    if (spec.isBlank()) return
    val method = mainApplicationOnCreateFingerprint.method
    if (method.localRegisterCount() < 1) {
        throw PatchException("MainApplication.onCreate has no spare local register for setPatchCustomPresets.")
    }
    val escaped = escapeSmaliString(spec.trim())
    method.addInstructions(
        method.indexAfterSettingsInitOrSuper(),
        """
            const-string v0, "$escaped"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->setPatchCustomPresets(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

private fun escapeSmaliString(raw: String): String = buildString(raw.length + 8) {
    for (ch in raw) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\b' -> append("\\b")
            '\u000C' -> append("\\f")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> if (ch.code < 0x20) {
                append("\\u%04x".format(ch.code))
            } else {
                append(ch)
            }
        }
    }
}

/**
 * Guards a void Dalvik method behind `LocketPatchesSettings.isActive(featureId)`, synthesizing
 * a 1-local wrapper delegating to the original body when the method has `0` local registers.
 */
internal fun MutableMethod.guardVoidEarly(featureId: String) {
    val target = if (localRegisterCount() < 1) {
        delegateOriginalBodyToSyntheticHelper(1)
    } else {
        this
    }
    target.addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_allow
            return-void
            :cond_allow
        """.trimIndent(),
    )
}

/** Guards a boolean-returning Dalvik method behind `LocketPatchesSettings.isActive(featureId)`. */
internal fun MutableMethod.guardBooleanReturnEarly(featureId: String, returnValue: Boolean) {
    val target = if (localRegisterCount() < 1) {
        delegateOriginalBodyToSyntheticHelper(1)
    } else {
        this
    }
    val literal = if (returnValue) "0x1" else "0x0"
    target.addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            const/4 v0, $literal
            return v0
            :cond_stock
        """.trimIndent(),
    )
}

/** Guards an array-returning Dalvik method to return a zero-length [arrayType] when [featureId] is active. */
internal fun MutableMethod.guardEmptyArrayReturnEarly(featureId: String, arrayType: String) {
    val target = if (localRegisterCount() < 1) {
        delegateOriginalBodyToSyntheticHelper(1)
    } else {
        this
    }
    target.addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            const/4 v0, 0x0
            new-array v0, v0, $arrayType
            return-object v0
            :cond_stock
        """.trimIndent(),
    )
}

/**
 * Guards a React Native native-module method ending in a `Promise` parameter behind
 * `LocketPatchesSettings.isActive(featureId)`, resolving the Promise immediately with
 * [resolvedValue] when active and falling through to stock code when OFF/Paused.
 */
internal fun MutableMethod.guardPromiseBooleanEarly(
    featureId: String,
    resolvedValue: Boolean,
) {
    val origImpl = implementation
        ?: throw PatchException("Method $definingClass->$name has no implementation.")
    val inWords = parameterWordCount()
    require(inWords >= 1) { "Method $definingClass->$name has no trailing Promise parameter." }
    val initialLocals = localRegisterCount()
    val initialPromiseRaw = origImpl.registerCount - 1
    val target = if (initialLocals < 1 || (initialLocals == 1 && initialPromiseRaw > 15)) {
        delegateOriginalBodyToSyntheticHelper(2)
    } else {
        this
    }
    val localRegs = target.localRegisterCount()
    val promiseParamIdx = inWords - 1
    val booleanField = if (resolvedValue) "TRUE" else "FALSE"

    val smali = if (localRegs >= 2) {
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            move-object/from16 v0, p$promiseParamIdx
            sget-object v1, Ljava/lang/Boolean;->$booleanField:Ljava/lang/Boolean;
            invoke-interface {v0, v1}, $REACT_PROMISE_TYPE->resolve(Ljava/lang/Object;)V
            return-void
            :cond_stock
        """.trimIndent()
    } else {
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            sget-object v0, Ljava/lang/Boolean;->$booleanField:Ljava/lang/Boolean;
            invoke-interface {p$promiseParamIdx, v0}, $REACT_PROMISE_TYPE->resolve(Ljava/lang/Object;)V
            return-void
            :cond_stock
        """.trimIndent()
    }
    target.addInstructions(0, smali)
}

/** Guards an object-returning Dalvik method to return `null` when [featureId] is active. */
internal fun MutableMethod.guardNullReturnEarly(featureId: String) {
    val target = if (localRegisterCount() < 1) {
        delegateOriginalBodyToSyntheticHelper(1)
    } else {
        this
    }
    target.addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            const/4 v0, 0x0
            return-object v0
            :cond_stock
        """.trimIndent(),
    )
}

/**
 * Guards an object-transforming Dalvik method (such as `EventProcessor.process(event, hint)`) to
 * return its first parameter (`p1` on instance methods, `p0` on static methods) untouched when
 * [featureId] is active.
 */
internal fun MutableMethod.guardReturnFirstObjectArgEarly(featureId: String) {
    val argReg = if (AccessFlags.STATIC.isSet(accessFlags)) "p0" else "p1"
    val target = if (localRegisterCount() < 1) {
        delegateOriginalBodyToSyntheticHelper(1)
    } else {
        this
    }
    target.addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            return-object $argReg
            :cond_stock
        """.trimIndent(),
    )
}

/**
 * Idempotently hooks `HybridPreviewViewManager.createViewInstance(...)View` and
 * `onDropViewInstance(View)V` to attach/detach `LocketGridDrawable` on `PreviewView.getOverlay()`.
 * Safe to invoke from `CameraGridOverlayPatch`, `VolumeZoomAndTimerPatch`,
 * `CameraExposureAndFocusPatch`, `MicrophoneTogglePatch`, and `NoCropGalleryFitPatch`.
 */
internal fun ensurePreviewGridDrawableHooked(managerClass: MutableClass) {
    val androidViewType = "Landroid/view/View;"
    val createMethod = managerClass.methods.firstOrNull { method ->
        method.name == "createViewInstance" &&
            method.returnType == androidViewType &&
            method.parameterTypes.size == 1 &&
            method.implementation != null
    } ?: throw PatchException(
        "Could not locate createViewInstance(...)View on $PREVIEW_VIEW_MANAGER_CLASS.",
    )

    val alreadyAttached = createMethod.instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == LOCKET_GRID_DRAWABLE_CLASS && ref.name == "attach"
    }
    if (!alreadyAttached) {
        createMethod.hookBeforeAllReturns(Opcode.RETURN_OBJECT) { _, retInsn ->
            val reg = (retInsn as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Unable to inspect return register in createViewInstance.")
            val regName = createMethod.smaliRegisterName(reg)
            "invoke-static/range {$regName .. $regName}, $LOCKET_GRID_DRAWABLE_CLASS->attach($androidViewType)V"
        }
    }

    val dropMethod = managerClass.methods.firstOrNull { method ->
        method.name == "onDropViewInstance" &&
            method.returnType == "V" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == androidViewType &&
            method.implementation != null
    } ?: throw PatchException(
        "Could not locate onDropViewInstance(View)V on $PREVIEW_VIEW_MANAGER_CLASS.",
    )
    val alreadyDetached = dropMethod.instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == LOCKET_GRID_DRAWABLE_CLASS && ref.name == "detach"
    }
    if (!alreadyDetached) {
        dropMethod.addInstructions(
            0,
            "invoke-static/range {p1 .. p1}, $LOCKET_GRID_DRAWABLE_CLASS->detach($androidViewType)V",
        )
    }
}

/**
 * Idempotently hooks `MainActivity.dispatchTouchEvent(MotionEvent)Z` so:
 * 1. `LocketBridgeDispatcher.onActivityTouch(Activity, MotionEvent)` passively tracks finger up/move/cancel
 *    for passive avatar `onTouchStart` long-press without ever stealing taps.
 * 2. `LocketGridDrawable.dispatchActivityTouch(Activity, MotionEvent)` intercepts taps/holds on the
 *    viewfinder quick-grid toggle button before `RNGestureHandlerRootView`.
 */
internal fun ensureMainActivityTouchHooked(mainActivity: MutableClass) {
    val motionEventType = "Landroid/view/MotionEvent;"
    val existing = mainActivity.methods.firstOrNull { method ->
        method.name == "dispatchTouchEvent" &&
            method.returnType == "Z" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == motionEventType &&
            method.implementation != null
    }
    if (existing != null) {
        val alreadyHooked = existing.instructions.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.definingClass == LOCKET_BRIDGE_DISPATCHER_CLASS && ref.name == "onActivityTouch"
        }
        if (alreadyHooked) return
        if (existing.localRegisterCount() < 1) {
            throw PatchException("$MAIN_ACTIVITY_CLASS->dispatchTouchEvent needs >= 1 local register.")
        }
        existing.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p1}, $LOCKET_BRIDGE_DISPATCHER_CLASS->onActivityTouch(Landroid/app/Activity;$motionEventType)V
                invoke-static/range {p0 .. p1}, $LOCKET_GRID_DRAWABLE_CLASS->dispatchActivityTouch(Landroid/app/Activity;$motionEventType)Z
                move-result v0
                if-eqz v0, :cond_grid_touch_stock
                const/4 v0, 0x1
                return v0
                :cond_grid_touch_stock
            """.trimIndent(),
        )
        return
    }

    val superClass = mainActivity.superclass ?: "Landroid/app/Activity;"
    val overrideDispatch = ImmutableMethod(
        MAIN_ACTIVITY_CLASS,
        "dispatchTouchEvent",
        listOf(ImmutableMethodParameter(motionEventType, null, null)),
        "Z",
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable()
    overrideDispatch.addInstructions(
        0,
        """
            invoke-static {p0, p1}, $LOCKET_BRIDGE_DISPATCHER_CLASS->onActivityTouch(Landroid/app/Activity;$motionEventType)V
            invoke-static {p0, p1}, $LOCKET_GRID_DRAWABLE_CLASS->dispatchActivityTouch(Landroid/app/Activity;$motionEventType)Z
            move-result v0
            if-eqz v0, :cond_grid_touch_stock
            const/4 v0, 0x1
            return v0
            :cond_grid_touch_stock
            invoke-super {p0, p1}, $superClass->dispatchTouchEvent($motionEventType)Z
            move-result v0
            return v0
        """.trimIndent(),
    )
    mainActivity.methods.add(overrideDispatch)
}

private val nitroImageSaveToFileFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Landroid/graphics/Bitmap;",
        "Ljava/lang/String;",
        "Lcom/margelo/nitro/image/ImageFormat;",
        "I",
    ),
    strings = listOf("Failed to compress "),
)

private val imageManipulatorLoadUriFingerprint = Fingerprint(
    returnType = "Lexpo/modules/imagemanipulator/ImageManipulatorContext;",
    parameters = listOf("Landroid/net/Uri;"),
    filters = listOf(
        opcode(Opcode.NEW_INSTANCE),
        methodCall(
            definingClass = "Lexpo/modules/imagemanipulator/ImageManipulatorContext;",
            name = "<init>",
        ),
    ),
)

private val imageManipulatorCropTransformFingerprint = Fingerprint(
    returnType = "Landroid/graphics/Bitmap;",
    parameters = listOf("Landroid/graphics/Bitmap;"),
    filters = listOf(
        methodCall(
            definingClass = "Lexpo/modules/imagemanipulator/CropRect;",
            name = "getOriginX",
        ),
    ),
)

/**
 * Idempotently hooks Locket's native photo save & gallery crop pipeline
 * (adapted with GPL-3.0 attribution from k4z3x0r/kazexor-patches):
 * 1. Nitro Image `saveToFile(Bitmap, String, ImageFormat, int)` -> records camera snapshot temp
 *    filenames via `processCameraSnapshot` (returning `src` untouched) so downstream
 *    `ImageManipulator` distinguishes camera captures from gallery imports.
 * 2. `ImageManipulatorModule` `(Uri) -> ImageManipulatorContext` -> tracks whether the incoming URI
 *    is a camera snapshot or a gallery import.
 * 3. `ImageManipulator` `CropTransformer.transform(Bitmap)` -> intercepts non-square gallery
 *    square-crops for No-Crop Blur Fit / Polaroid / Cinema Matte (never touching Profile Pics,
 *    Group Photos, or Rollcall).
 */
internal fun ensurePhotoPipelineHooked() {
    // 1. Nitro Image saveToFile
    val saveMethod = nitroImageSaveToFileFingerprint.method
    val saveHooked = saveMethod.instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == LOCKET_PHOTO_PROCESSOR_CLASS && ref.name == "processCameraSnapshot"
    }
    if (!saveHooked) {
        val isStatic = AccessFlags.STATIC.isSet(saveMethod.accessFlags)
        val bmpReg = if (isStatic) "p0" else "p1"
        val pathReg = if (isStatic) "p1" else "p2"
        saveMethod.addInstructions(
            0,
            """
                invoke-static/range {$bmpReg .. $pathReg}, $LOCKET_PHOTO_PROCESSOR_CLASS->processCameraSnapshot(Landroid/graphics/Bitmap;Ljava/lang/String;)Landroid/graphics/Bitmap;
                move-result-object $bmpReg
            """.trimIndent(),
        )
    }

    // 2. ImageManipulator URI loader
    val loadUriMethod = imageManipulatorLoadUriFingerprint.method
    val uriHooked = loadUriMethod.instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == LOCKET_PHOTO_PROCESSOR_CLASS && ref.name == "recordManipulatorSourceUri"
    }
    if (!uriHooked) {
        val uriReg = if (AccessFlags.STATIC.isSet(loadUriMethod.accessFlags)) "p0" else "p1"
        loadUriMethod.addInstructions(
            0,
            "invoke-static/range {$uriReg .. $uriReg}, $LOCKET_PHOTO_PROCESSOR_CLASS->recordManipulatorSourceUri(Landroid/net/Uri;)V",
        )
    }

    // 3. ImageManipulator CropTransformer.transform(Bitmap)
    val cropMethod = imageManipulatorCropTransformFingerprint.method
    val cropHooked = cropMethod.instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == LOCKET_PHOTO_PROCESSOR_CLASS && ref.name == "interceptCropAndProcess"
    }
    if (!cropHooked) {
        val cropClass = mutableClassDefBy(imageManipulatorCropTransformFingerprint.classDef.type)
        val cropRectField = cropClass.fields.firstOrNull {
            it.type == "Lexpo/modules/imagemanipulator/CropRect;"
        } ?: throw PatchException(
            "Could not locate CropRect field on ${cropClass.type}.",
        )
        if (cropMethod.localRegisterCount() < 5) {
            throw PatchException("${cropClass.type}->${cropMethod.name} requires >= 5 local registers.")
        }

        // Entry hook: read CropRect width/height (16-bit register safe) and allow No-Crop Blur Fit / Polaroid to short-circuit.
        cropMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, ${cropClass.type}->${cropRectField.name}:Lexpo/modules/imagemanipulator/CropRect;
                invoke-virtual {v0}, Lexpo/modules/imagemanipulator/CropRect;->getWidth()D
                move-result-wide v1
                invoke-virtual {v0}, Lexpo/modules/imagemanipulator/CropRect;->getHeight()D
                move-result-wide v3
                move-object/from16 v0, p1
                invoke-static/range {v0 .. v4}, $LOCKET_PHOTO_PROCESSOR_CLASS->interceptCropAndProcess(Landroid/graphics/Bitmap;DD)Landroid/graphics/Bitmap;
                move-result-object v0
                if-eqz v0, :cond_stock_crop
                return-object v0
                :cond_stock_crop
            """.trimIndent(),
        )
    }
}

internal data class RNFBGetAllValuesMatch(
    val universalModuleClass: MutableClass,
    val valuesMapMethod: MutableMethod,
    val firebaseRcType: String,
    val getAllMethodName: String,
    val captureInstIndex: Int,
    val captureInstRawReg: Int,
)

/**
 * Dynamically resolves `UniversalFirebaseConfigModule.getAllValuesForApp(String)Map` (`o(String)`)
 * via `ReactNativeFirebaseConfigModule.module` (with zero hardcoded R8 names), along with the
 * underlying `FirebaseRemoteConfig` class, its `getAll()Map` method name, and the instruction site
 * that produces the `FirebaseRemoteConfig` singleton register.
 */
internal fun findRNFBGetAllValuesForAppMethod(): RNFBGetAllValuesMatch {
    val rnfbConfigClass = rnfbConfigGetConstantsFingerprint.classDef
    val universalModuleType = rnfbConfigClass.fields.firstOrNull { field ->
        field.name == "module"
    }?.type ?: throw PatchException(
        "Could not locate 'module' field on ${rnfbConfigClass.type}.",
    )
    val universalModuleClass = mutableClassDefBy(universalModuleType)

    var valuesMapMethod: MutableMethod? = null
    var firebaseRcType: String? = null
    var getAllMethodName: String? = null
    var captureInstIndex = -1
    var captureInstRawReg = -1

    for (method in universalModuleClass.methods) {
        if (method.implementation == null) continue
        if (method.returnType != MAP_TYPE) continue
        if (method.parameterTypes.size != 1 || method.parameterTypes[0].toString() != STRING_TYPE) continue
        val insns = method.instructions
        val hasLastFetchTime = insns.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "lastFetchTime"
        }
        if (hasLastFetchTime) continue

        // Find the `invoke-virtual[/range] {rc}, LFirebaseRC;->getAll()Map` call.
        for (i in insns.indices) {
            val insn = insns[i]
            val op = insn.opcode
            if (op != Opcode.INVOKE_VIRTUAL && op != Opcode.INVOKE_VIRTUAL_RANGE) continue
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.returnType == MAP_TYPE &&
                ref.parameterTypes.isEmpty() &&
                !ref.definingClass.startsWith("Ljava/") &&
                !ref.definingClass.startsWith("Landroid/")
            ) {
                val receiverReg = when (insn) {
                    is FiveRegisterInstruction -> if (insn.registerCount >= 1) insn.registerC else -1
                    is RegisterRangeInstruction -> if (insn.registerCount >= 1) insn.startRegister else -1
                    else -> -1
                }
                valuesMapMethod = method
                firebaseRcType = ref.definingClass
                getAllMethodName = ref.name
                if (receiverReg >= 0) {
                    captureInstIndex = i
                    captureInstRawReg = receiverReg
                }
                break
            }
        }
        if (valuesMapMethod != null) break
    }

    val targetValuesMethod = valuesMapMethod ?: throw PatchException(
        "Could not locate values-map builder (String)Map on $universalModuleType.",
    )
    val rcClassType = firebaseRcType ?: throw PatchException(
        "Could not resolve FirebaseRemoteConfig class from $universalModuleType.",
    )
    val resolvedGetAll = getAllMethodName ?: throw PatchException(
        "Could not resolve FirebaseRemoteConfig.getAll() name from $universalModuleType.",
    )

    return RNFBGetAllValuesMatch(
        universalModuleClass = universalModuleClass,
        valuesMapMethod = targetValuesMethod,
        firebaseRcType = rcClassType,
        getAllMethodName = resolvedGetAll,
        captureInstIndex = captureInstIndex,
        captureInstRawReg = captureInstRawReg,
    )
}

private val storagePutFileFingerprint = Fingerprint(
    definingClass = "Lio/invertase/firebase/storage/ReactNativeFirebaseStorageModule;",
    name = "putFile",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcom/facebook/react/bridge/ReadableMap;",
        "I",
        "Lcom/facebook/react/bridge/Promise;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
)

/**
 * Idempotently hooks `ReactNativeFirebaseStorageModule.putFile(...)` once with deterministic
 * execution order:
 * 1. `LocketAutoSaveSent.onPutFile(appName, storageUrl, localPath)` runs FIRST and synchronously
 *    snapshots the user's original local upload file before dispatching gallery persistence.
 * 2. `LocketExifScrubber.scrubBeforeUpload(localPath)` runs SECOND so in-place EXIF/GPS scrubbing
 *    never races `AutoSaveSent`'s file read while keeping uploaded media stripped of metadata.
 *
 * Both extension entry points check `LocketPatchesSettings.isApplied(...) && isActive(...)` at
 * runtime, so enabling either patch independently or both together is completely safe.
 */
internal fun ensureStoragePutFileHooked() {
    val putFile = storagePutFileFingerprint.method
    val hasAutoSave = putFile.containsCallToMethod(LOCKET_AUTO_SAVE_SENT_CLASS, "onPutFile")
    val hasExifScrub = putFile.containsCallToMethod(LOCKET_EXIF_SCRUBBER_CLASS, "scrubBeforeUpload")
    if (hasAutoSave && hasExifScrub) {
        return
    }
    putFile.addInstructions(
        0,
        """
            invoke-static/range {p1 .. p3}, $LOCKET_AUTO_SAVE_SENT_CLASS->onPutFile(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
            invoke-static/range {p3 .. p3}, $LOCKET_EXIF_SCRUBBER_CLASS->scrubBeforeUpload(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/**
 * Idempotently hooks `UniversalFirebaseConfigModule.getAllValuesForApp(String)Map` to invoke
 * `LocketRemoteConfigStore.applyOverridesToRNFBValuesMap(Map)V` before every `return-object`.
 *
 * When `CaptionOverlaysAndCopyPatch` has already injected `applyCustomCaptionsToRNFBValuesMap(Map)V`
 * immediately before `return-object`, inserts right BEFORE it so runtime execution order is
 * always `applyOverridesToRNFBValuesMap` -> `applyCustomCaptionsToRNFBValuesMap` -> `return-object`.
 */
internal fun hookRNFBGetAllValuesForRemoteConfigOverrides(
    valuesMapMethod: MutableMethod = findRNFBGetAllValuesForAppMethod().valuesMapMethod,
) {
    if (valuesMapMethod.containsCallToMethod(LOCKET_REMOTE_CONFIG_STORE_CLASS, "applyOverridesToRNFBValuesMap")) {
        return
    }
    val returnIndices = valuesMapMethod.instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_OBJECT }
        .map { it.index }
        .reversed()
    if (returnIndices.isEmpty()) {
        throw PatchException("Expected return-object in ${valuesMapMethod.definingClass}->${valuesMapMethod.name}.")
    }
    for (retIdx in returnIndices) {
        val reg = (valuesMapMethod.instructions[retIdx] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Unable to inspect return register in ${valuesMapMethod.name}.")
        val regName = valuesMapMethod.smaliRegisterName(reg)
        var insertIdx = retIdx
        if (insertIdx > 0) {
            val prevRef = (valuesMapMethod.instructions[insertIdx - 1] as? ReferenceInstruction)?.reference as? MethodReference
            if (prevRef != null &&
                prevRef.definingClass == LOCKET_CAPTION_PRESETS_CLASS &&
                prevRef.name == "applyCustomCaptionsToRNFBValuesMap"
            ) {
                insertIdx -= 1
            }
        }
        val displacedSmali = if (insertIdx < retIdx) {
            "invoke-static/range {$regName .. $regName}, $LOCKET_CAPTION_PRESETS_CLASS->applyCustomCaptionsToRNFBValuesMap($MAP_TYPE)V"
        } else {
            "return-object $regName"
        }
        valuesMapMethod.replaceAndShiftPreservingLabels(
            insertIdx,
            "invoke-static/range {$regName .. $regName}, $LOCKET_REMOTE_CONFIG_STORE_CLASS->applyOverridesToRNFBValuesMap($MAP_TYPE)V",
            displacedSmali,
        )
    }
}

/**
 * Idempotently hooks `UniversalFirebaseConfigModule.getAllValuesForApp(String)Map` to invoke
 * `LocketCaptionPresets.applyCustomCaptionsToRNFBValuesMap(Map)V` right before every
 * `return-object`, so custom caption presets always merge on top of live Firebase Remote Config
 * values and any `RemoteConfigExplorerPatch` overrides across cold start and `fetchAndActivate()`.
 */
internal fun hookRNFBGetAllValuesForCustomCaptions(
    valuesMapMethod: MutableMethod = findRNFBGetAllValuesForAppMethod().valuesMapMethod,
) {
    if (valuesMapMethod.containsCallToMethod(LOCKET_CAPTION_PRESETS_CLASS, "applyCustomCaptionsToRNFBValuesMap")) {
        return
    }
    val returnIndices = valuesMapMethod.instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_OBJECT }
        .map { it.index }
        .reversed()
    if (returnIndices.isEmpty()) {
        throw PatchException("Expected return-object in ${valuesMapMethod.definingClass}->${valuesMapMethod.name}.")
    }
    for (retIdx in returnIndices) {
        val reg = (valuesMapMethod.instructions[retIdx] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Unable to inspect return register in ${valuesMapMethod.name}.")
        val regName = valuesMapMethod.smaliRegisterName(reg)
        valuesMapMethod.replaceAndShiftPreservingLabels(
            retIdx,
            "invoke-static/range {$regName .. $regName}, $LOCKET_CAPTION_PRESETS_CLASS->applyCustomCaptionsToRNFBValuesMap($MAP_TYPE)V",
            "return-object $regName",
        )
    }
}

private const val RNFB_FUNCTIONS_MODULE_CLASS =
    "Lio/invertase/firebase/functions/ReactNativeFirebaseFunctionsModule;"

private val RNFB_FUNCTIONS_CALLABLE_PARAMS = listOf(
    "Ljava/lang/String;",
    "Ljava/lang/String;",
    "Ljava/lang/String;",
    "Ljava/lang/Integer;",
    "Ljava/lang/String;",
    "Lcom/facebook/react/bridge/ReadableMap;",
    "Lcom/facebook/react/bridge/ReadableMap;",
    "Lcom/facebook/react/bridge/Promise;",
)

private val rnfbHttpsCallableFingerprint = Fingerprint(
    definingClass = RNFB_FUNCTIONS_MODULE_CLASS,
    name = "httpsCallable",
    parameters = RNFB_FUNCTIONS_CALLABLE_PARAMS,
    returnType = "V",
)

private val rnfbHttpsCallableFromUrlFingerprint = Fingerprint(
    definingClass = RNFB_FUNCTIONS_MODULE_CLASS,
    name = "httpsCallableFromUrl",
    parameters = RNFB_FUNCTIONS_CALLABLE_PARAMS,
    returnType = "V",
)

/**
 * Idempotently hooks `ReactNativeFirebaseFunctionsModule.httpsCallable` and `httpsCallableFromUrl`
 * into `LocketOverlayFallback.tryHandleCallable(String, Object, Object)Z` so Weather, Location,
 * and live Now-Playing Music requests work independently whether either or both patches are enabled.
 */
internal fun installOverlayFallbackCallableHook() {
    val interceptSmali = """
        move-object/from16 v0, p5
        move-object/from16 v1, p6
        move-object/from16 v2, p8
        invoke-static {v0, v1, v2}, $LOCKET_OVERLAY_FALLBACK_CLASS->tryHandleCallable(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :cond_overlay_stock_callable
        return-void
        :cond_overlay_stock_callable
    """.trimIndent()

    for (fp in listOf(rnfbHttpsCallableFingerprint, rnfbHttpsCallableFromUrlFingerprint)) {
        val method = fp.method
        if (method.containsCallToMethod(LOCKET_OVERLAY_FALLBACK_CLASS, "tryHandleCallable")) {
            continue
        }
        if (method.localRegisterCount() < 3) {
            throw PatchException(
                "${method.definingClass}->${method.name} needs >= 3 local registers for LocketOverlayFallback.",
            )
        }
        method.addInstructions(0, interceptSmali)
    }
}

internal data class FcmOnMessageReceivedInfo(
    val method: MutableMethod,
    val remoteMessageType: String,
    val getDataRef: MethodReference,
    val getNotifMethod: MutableMethod?,
)

/**
 * Resolves `NotificationHandler.onMessageReceived(RemoteMessage)V`, its `RemoteMessage.getData()Map`
 * call, and the nullable `RemoteMessage.getNotification()` getter (if retained by R8).
 */
internal fun resolveFcmOnMessageReceived(minLocalRegisters: Int): FcmOnMessageReceivedInfo {
    val notificationHandler = mutableClassDefBy(NOTIFICATION_HANDLER_CLASS)
    val onMessageReceived = notificationHandler.methods.firstOrNull { method ->
        method.name == "onMessageReceived" &&
            method.returnType == "V" &&
            method.parameterTypes.size == 1 &&
            method.implementation != null
    } ?: throw PatchException("Could not locate onMessageReceived(RemoteMessage)V on $NOTIFICATION_HANDLER_CLASS.")

    if (onMessageReceived.localRegisterCount() < minLocalRegisters) {
        val plural = if (minLocalRegisters == 1) "" else "s"
        throw PatchException(
            "$NOTIFICATION_HANDLER_CLASS->onMessageReceived needs >= $minLocalRegisters local register$plural.",
        )
    }

    val remoteMessageType = onMessageReceived.parameterTypes[0].toString()
    val getDataRef = onMessageReceived.instructions.firstNotNullOfOrNull { insn ->
        if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (ref != null &&
                ref.definingClass == remoteMessageType &&
                ref.parameterTypes.isEmpty() &&
                ref.returnType == MAP_TYPE
            ) {
                ref
            } else {
                null
            }
        } else {
            null
        }
    } ?: throw PatchException("Could not locate getData()Map on $remoteMessageType from $NOTIFICATION_HANDLER_CLASS.")

    val remoteMessageClass = runCatching { mutableClassDefBy(remoteMessageType) }.getOrNull()
    val innerPrefix = remoteMessageType.removeSuffix(";") + "$"
    val getNotifMethod = remoteMessageClass?.methods?.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.isEmpty() &&
            method.returnType.startsWith(innerPrefix) &&
            method.returnType.endsWith(";")
    }.orEmpty().singleOrNull()

    return FcmOnMessageReceivedInfo(
        method = onMessageReceived,
        remoteMessageType = remoteMessageType,
        getDataRef = getDataRef,
        getNotifMethod = getNotifMethod,
    )
}
