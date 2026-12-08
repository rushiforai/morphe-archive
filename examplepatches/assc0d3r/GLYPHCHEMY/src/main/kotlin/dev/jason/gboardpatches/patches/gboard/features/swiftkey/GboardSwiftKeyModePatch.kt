package dev.jason.gboardpatches.patches.gboard.features.swiftkey

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.ClassDef
import dev.abotmaker.ramblerenhancements.patches.RamblerFeature
import dev.abotmaker.ramblerenhancements.patches.RamblerPatchStateStore
import dev.abotmaker.ramblerenhancements.patches.ramblerSharedExtensionPatch
import dev.abotmaker.ramblerenhancements.patches.ramblerSharedSettingsResourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import dev.jason.gboardpatches.patches.shared.isPatchOwned
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId

/**
 * Installs the soft-key observer SwiftKey Mode needs: one entry hook on the keyboard's own
 * `handleEvent(Event)` and one on the keyboard view's touch dispatch.
 *
 * <p>Nothing here is named per build. The service is the InputMethodService that owns Gboard's
 * `InputView`; its event entry is the single boolean method that takes the event type whose class
 * carries an entry array. Both lookups fail closed, so a build where the shape moved aborts the
 * patch instead of installing a hook that cannot observe a key.</p>
 *
 * Ported from Rambler Bangla (MIT) `GboardShiftDeleteBytecodePatch`, whose targets were hardcoded
 * to 18.5.4 (`phr.dG(Lohe;)V`). The runtime behind the hook is
 * `GboardShiftDeleteRuntime.remapInput`, which forwards every soft-key event to
 * `GboardSwiftKeyRuntime.onSoftKeyEvent`.
 */

private const val INPUT_VIEW_TYPE = "Lcom/google/android/libraries/inputmethod/inputview/InputView;"
private const val MOTION_EVENT_TYPE = "Landroid/view/MotionEvent;"
private const val EDITOR_INFO_TYPE = "Landroid/view/inputmethod/EditorInfo;"
private const val DISPATCH_TOUCH_EVENT_NAME = "dispatchTouchEvent"
private const val MIN_HANDLE_EVENT_INSTRUCTIONS = 100

private fun RuntimeCallId.reference(): String = RuntimeAbiCatalog.abi(this).reference

internal const val SWIFTKEY_MODE_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.shift_forward_delete"

internal val gboardSwiftKeyModeFeatureMarkerPatch = resourcePatch(
    description = "Mark the independently selected SwiftKey Mode feature.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize { applyFeatureMarker(SWIFTKEY_MODE_FEATURE_MARKER) }
}

internal data class SwiftKeyTargets(
    val imeType: String,
    val handleEventName: String,
    val handleEventParameterTypes: List<String>,
    val inputViewType: String,
)

internal fun BytecodePatchContext.resolveSwiftKeyTargets(): SwiftKeyTargets {
    val classByType = hashMapOf<String, ClassDef>()
    var imeType: String? = null

    classDefForEach { classDef ->
        if (isPatchOwned(classDef.type)) return@classDefForEach
        classByType[classDef.type] = classDef
        if (classDef.instanceFields.any { it.type == INPUT_VIEW_TYPE } &&
            classDef.isInputMethodHost()
        ) {
            val previous = imeType
            if (previous != null && previous != classDef.type) {
                throw PatchException(
                    "FAIL-CLOSED: Multiple InputMethodService classes own $INPUT_VIEW_TYPE: " +
                        "$previous and ${classDef.type}",
                )
            }
            imeType = classDef.type
        }
    }

    val resolvedImeType = imeType
        ?: throw PatchException(
            "FAIL-CLOSED: Could not find the InputMethodService class owning $INPUT_VIEW_TYPE",
        )
    val ime = classByType.getValue(resolvedImeType)

    val handleEvent = ime.methods.singleOrNull { method ->
        method.returnType == "Z" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString().startsWith("L") &&
            (method.implementation?.instructions?.count() ?: 0) > MIN_HANDLE_EVENT_INSTRUCTIONS &&
            classByType[method.parameterTypes[0].toString()]?.instanceFields?.any { field ->
                field.name == "b" && field.type.startsWith("[L")
            } == true
    } ?: throw PatchException(
        "FAIL-CLOSED: Could not find handleEvent(Event)Z on $resolvedImeType",
    )

    val inputView = classByType[INPUT_VIEW_TYPE]
        ?: throw PatchException("FAIL-CLOSED: Missing Gboard keyboard view $INPUT_VIEW_TYPE")
    val dispatchTouch = inputView.methods.singleOrNull { method ->
        method.name == DISPATCH_TOUCH_EVENT_NAME &&
            method.parameterTypes.map { it.toString() } == listOf(MOTION_EVENT_TYPE) &&
            method.returnType == "Z"
    } ?: throw PatchException(
        "FAIL-CLOSED: Could not find $DISPATCH_TOUCH_EVENT_NAME($MOTION_EVENT_TYPE)Z on " +
            INPUT_VIEW_TYPE,
    )

    return SwiftKeyTargets(
        imeType = resolvedImeType,
        handleEventName = handleEvent.name,
        handleEventParameterTypes = handleEvent.parameterTypes.map { it.toString() },
        inputViewType = inputView.type,
    )
}

internal fun BytecodePatchContext.installSwiftKeyHooks(targets: SwiftKeyTargets) {
    val eventType = targets.handleEventParameterTypes.single()
    mutableClass(targets.imeType).methods.single { method ->
        method.name == targets.handleEventName &&
            method.parameterTypes.map { it.toString() } == targets.handleEventParameterTypes &&
            method.returnType == "Z"
    }.installSwiftKeyInputHook(eventType)

    mutableClass(targets.inputViewType).methods.single { method ->
        method.name == DISPATCH_TOUCH_EVENT_NAME &&
            method.parameterTypes.map { it.toString() } == listOf(MOTION_EVENT_TYPE) &&
            method.returnType == "Z"
    }.installSwiftKeyTouchHook()
}

/** Hands every soft-key event to the runtime before Gboard handles it, keeping the same object. */
private fun MutableMethod.installSwiftKeyInputHook(eventType: String) {
    val call = RuntimeCallId.SHIFT_DELETE_RUNTIME_REMAP_INPUT
    val instructions = implementation?.instructions?.toList()
        ?: throw PatchException("FAIL-CLOSED: No instructions in $definingClass->$name")
    val existing = instructions.count { it.isMethodReference(call.reference()) }
    if (existing > 0) {
        check(existing == 1) {
            "Malformed SwiftKey Mode input hook in $definingClass->$name"
        }
        return
    }
    addInstructions(
        0,
        """
            ${RuntimeCallEmitter.invoke(call, "p0 .. p1")}

            move-result-object p1

            check-cast p1, $eventType
        """.trimIndent(),
    )
}

/** Clears a half-finished Shift hold when the touch stream is cancelled. */
private fun MutableMethod.installSwiftKeyTouchHook() {
    val call = RuntimeCallId.SHIFT_DELETE_RUNTIME_ON_TOUCH_EVENT
    val instructions = implementation?.instructions?.toList()
        ?: throw PatchException("FAIL-CLOSED: No instructions in $definingClass->$name")
    val existing = instructions.count { it.isMethodReference(call.reference()) }
    if (existing > 0) {
        check(existing == 1) {
            "Malformed SwiftKey Mode touch hook in $definingClass->$name"
        }
        return
    }
    addInstructions(0, RuntimeCallEmitter.invoke(call, "p1"))
}

/**
 * The keyboard service, recognised by the lifecycle methods every InputMethodService implementation
 * carries, the same shape the at-mention patch uses. The superclass is not enough on this build:
 * Gboard's service sits behind its own framework base class.
 */
private fun ClassDef.isInputMethodHost(): Boolean =
    methods.any { method ->
        method.name == "onStartInputView" &&
            method.parameterTypes.map { it.toString() } == listOf(EDITOR_INFO_TYPE, "Z") &&
            method.returnType == "V"
    } && methods.any { method ->
        method.name == "onWindowHidden" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V"
    }

internal val gboardSwiftKeyModeBytecodePatch = bytecodePatch(
    description = "Observe Gboard's soft-key events and touch stream for SwiftKey Mode.",
) {
    compatibleWith(gboardCompatibility18_8Release())

    execute {
        val targets = resolveSwiftKeyTargets()
        installSwiftKeyHooks(targets)
    }
}

@Suppress("unused")
val gboardSwiftKeyModePatch = bytecodePatch(
    name = "SwiftKey Mode",
    description = "Mirror Gboard's Shift key into the suggestion strip: each tap cycles the " +
        "predictions for the word at the cursor lower → Title → UPPER, and the text changes only " +
        "when a suggestion is tapped. Gboard's own Shift and Caps Lock keep their stock behaviour. " +
        "Also trims the space before punctuation and counts typing stats on the device. Select the " +
        "At-Mention & Email Strip Suggestions patch with it: this one turns the strip's Shift " +
        "re-casing on, but the hooks that draw the strip come from that patch, which is not " +
        "selected for you. Ported from Rambler Bangla (MIT).",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())
    // The strip pipeline lives in the Rambler Enhancements runtime, and its at-mention feature is
    // what supplies (and later applies) the re-cased candidates. Depend on the unnamed carriers so
    // selecting SwiftKey Mode alone still ships a strip it can drive.
    dependsOn(
        gboardPatchesExtensionCarrierPatch,
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        gboardSwiftKeyModeFeatureMarkerPatch,
        gboardSwiftKeyModeBytecodePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.AT_MENTION_SUGGESTIONS)
    }
}


