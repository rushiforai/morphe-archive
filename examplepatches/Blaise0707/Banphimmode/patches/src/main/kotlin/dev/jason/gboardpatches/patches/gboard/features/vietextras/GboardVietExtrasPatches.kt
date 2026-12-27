package dev.jason.gboardpatches.patches.gboard.features.vietextras

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import dev.jason.gboardpatches.patches.gboard.features.calculator.GboardCalculatorTargets
import dev.jason.gboardpatches.patches.gboard.features.editingaccesspoints.GboardEditingAccessPointsTargets
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget
import dev.jason.gboardpatches.patches.gboard.shared.GboardSoftKeyFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.addHelperMethodIfMissing
import dev.jason.gboardpatches.patches.gboard.shared.childElements
import dev.jason.gboardpatches.patches.gboard.shared.ensureManifestComponent
import dev.jason.gboardpatches.patches.gboard.shared.ensureManifestIntentFilter
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardSoftKeyFamilyFeaturePatch
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.instructionIndices
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.gboard.shared.manifestAndroidAttribute
import dev.jason.gboardpatches.patches.gboard.shared.setManifestAndroidAttribute
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val RUNTIME_PACKAGE = "dev.jason.gboardpatches.extension.vietextras"
internal const val STICKER_PROVIDER_CLASS = "$RUNTIME_PACKAGE.GboardStickerProvider"
internal const val STICKER_PROVIDER_AUTHORITY_SUFFIX = ".vietextras.stickers"
private const val SOFT_KEYBOARD_VIEW_CLASS =
    "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;"

private const val SOFT_KEY_VIEW_CLASS =
    "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;"
private const val ORIGINAL_HEIGHT_METHOD = "vietExtrasOriginalHeight"
private const val ACCESS_POINT_CLASS = "Lmvd;"
private const val MOTION_EVENT_HANDLER_CLASS =
    "Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;"
private const val GESTURE_HANDLER_CLASS =
    "Lcom/google/android/apps/inputmethod/libs/gestureui/AbstractGestureMotionEventHandler;"

internal fun gboardVietExtrasFeatureMarkerPatch(marker: String) = resourcePatch(
    description = "Marks a Vietnamese extras feature as available.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize { applyFeatureMarker(marker) }
}

/** Lets the runtime follow the visible key area. */
internal val gboardVietExtrasKeyboardPatch = bytecodePatch(
    description = "Hooks SoftKeyboardView.onFinishInflate.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        mutableClass(SOFT_KEYBOARD_VIEW_CLASS)
            .methodOrThrow("onFinishInflate", emptyList(), "V")
            .applyInflateDelegate()
        GboardEditingAccessPointsTargets.startView.resolve(this).applyInputViewStartedDelegate()
        GboardEditingAccessPointsTargets.resetMethods.single { it.name == "onWindowHidden" }
            .resolve(this).applyWindowHiddenDelegate()
    }
}

/** Without it the panels are only resized from outside, so a missing method is no failure. */
internal val gboardPanelHeightPatch = bytecodePatch(
    description = "Lets the runtime limit the height SoftKeyboardView calculates.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardVietExtrasKeyboardPatch)

    execute { mutableClass(SOFT_KEYBOARD_VIEW_CLASS).applyHeightLimit() }
}

/** Also for the cursor, which has to follow the finger while the space bar is held. */
internal val gboardTouchFilterPatch = bytecodePatch(
    description = "Lets the runtime filter SoftKeyboardView touches.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardVietExtrasKeyboardPatch)

    execute {
        mutableClass(SOFT_KEYBOARD_VIEW_CLASS)
            .methodOrThrow("dispatchTouchEvent", listOf("Landroid/view/MotionEvent;"), "Z")
            .applyTouchFilter()
    }
}

internal val gboardVietnameseTelexSwipePatch = bytecodePatch(
    description = "Lets the runtime begin swipes and take them from Gboard's decoder.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardTouchFilterPatch)

    execute {
        // The bridge to the rest of the keyboard is the handler's only field that is no Context.
        val bridge = mutableClass(MOTION_EVENT_HANDLER_CLASS).fields.firstOrNull {
            it.accessFlags and AccessFlags.STATIC.value == 0 &&
                it.type.startsWith("L") && it.type != "Landroid/content/Context;"
        }?.type ?: throw PatchException("No bridge field in $MOTION_EVENT_HANDLER_CLASS")
        mutableClass(GESTURE_HANDLER_CLASS)
            .methodOrThrow("g", listOf("Landroid/view/MotionEvent;"), "V")
            .apply {
                applySwipeDispatchGuard(bridge)
                applySwipeStart()
            }
    }
}

/** Every tap ends up in this method, so the runtime can add or take one. */
internal val gboardKeyEventPatch = bytecodePatch(
    description = "Lets the runtime handle key events before Gboard.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        findMutableMethodOrThrow(GboardVersionBindings.longPressQuickActionsInputEvent)
            .applyKeyFilter()
    }
}

internal val gboardLanguageKeySoftKeyPatch = gboardSoftKeyFamilyFeaturePatch(
    description = "Lets the runtime change what holding the comma key offers.",
    feature = GboardSoftKeyFamilyFeature.LANGUAGE_KEY,
)

internal val gboardStickerButtonPatch = bytecodePatch(
    description = "Lets the runtime swap toolbar buttons as they are registered.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        GboardMethodTarget("Lmyf;", "g", listOf(ACCESS_POINT_CLASS, "Z"), "V").resolve(this)
            .applyAccessPointSwap()
    }
}

internal val gboardTextShortcutsPatch = bytecodePatch(
    description = "Tells the runtime about cursor changes.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        findMutableMethodOrThrow(GboardCalculatorTargets.onUpdateSelection)
            .applySelectionDelegate()
    }
}

private fun MutableClass.methodOrThrow(name: String, parameters: List<String>, result: String) =
    methods.firstOrNull {
        it.name == name && it.returnType == result &&
            it.parameterTypes.map(CharSequence::toString) == parameters
    } ?: throw PatchException("Could not find $name in $type")

private fun MutableMethod.calls(call: RuntimeCallId): Boolean {
    val reference = RuntimeAbiCatalog.abi(call).reference
    return implementation?.instructions?.any { it.isMethodReference(reference) } ?: false
}

internal fun MutableMethod.applyInflateDelegate() {
    val call = RuntimeCallId.VIET_EXTRAS_RUNTIME_ON_KEYBOARD_VIEW_INFLATED
    if (calls(call)) return
    val returns = instructionIndices("RETURN_VOID")
    if (returns.isEmpty()) throw PatchException("No return-void in $definingClass->$name")
    returns.asReversed().forEach { index ->
        addInstructions(index, RuntimeCallEmitter.invoke(call, "p0"))
    }
}

internal fun MutableMethod.applyInputViewStartedDelegate() {
    val call = RuntimeCallId.VIET_EXTRAS_RUNTIME_ON_INPUT_VIEW_STARTED
    if (calls(call)) return
    addInstructions(0, RuntimeCallEmitter.invoke(call, "p0 .. p2"))
}

internal fun MutableMethod.applyWindowHiddenDelegate() {
    val call = RuntimeCallId.VIET_EXTRAS_RUNTIME_ON_WINDOW_HIDDEN
    if (calls(call)) return
    addInstructions(0, RuntimeCallEmitter.invoke(call, "p0 .. p0"))
}

/**
 * Wraps the method that calculates the height, recognized by its call to Math.ceil. Both the way to
 * find it and to wrap it follow GinType's top bar patch (github.com/srwi/GinType, GPLv3).
 */
internal fun MutableClass.applyHeightLimit() {
    if (methods.any { it.name == ORIGINAL_HEIGHT_METHOD }) return
    val target = methods.filter { method ->
        method.accessFlags and AccessFlags.STATIC.value == 0 && method.returnType == "I" &&
            method.parameterTypes.isEmpty() &&
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { called ->
                    called.definingClass == "Ljava/lang/Math;" && called.name == "ceil"
                } == true
            } == true
    }.singleOrNull() ?: return
    val name = target.name
    val flags = target.accessFlags
    val original = MutableMethod(
        ImmutableMethod(
            type, ORIGINAL_HEIGHT_METHOD, emptyList(), "I",
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            target.annotations, null, ImmutableMethodImplementation.of(target.implementation),
        ),
    )
    methods.remove(target)
    methods.add(original)
    addHelperMethodIfMissing(
        name = name,
        parameterTypes = emptyList(),
        returnType = "I",
        accessFlags = flags,
        registerCount = 2,
        body = """
            invoke-direct {p0}, $type->$ORIGINAL_HEIGHT_METHOD()I
            move-result v0
            ${RuntimeCallEmitter.invoke(RuntimeCallId.VIET_EXTRAS_RUNTIME_LIMIT_KEYBOARD_HEIGHT, "p0, v0")}
            move-result v0
            return v0
        """.trimIndent(),
    )
}

internal fun MutableMethod.applyTouchFilter() {
    val call = RuntimeCallId.VIET_EXTRAS_RUNTIME_FILTER_TOUCH
    if (calls(call)) return
    // this and the event take the last two registers; v0 must be a free local.
    val registers = implementation?.registerCount ?: 0
    if (registers !in 3..16) {
        throw PatchException("Unexpected register count $registers in $definingClass->$name")
    }
    addInstructionsWithLabels(
        0,
        """
            ${RuntimeCallEmitter.invoke(call, "p0, p1")}
            move-result-object p1
            if-nez p1, :viet_extras_dispatch
            const/4 v0, 0x1
            return v0
            :viet_extras_dispatch
            nop
        """.trimIndent(),
    )
}

internal fun MutableMethod.applyKeyFilter() {
    val call = RuntimeCallId.VIET_EXTRAS_RUNTIME_FILTER_KEY
    if (calls(call)) return
    // Behind this and the event there has to be a local for the answer.
    if ((implementation?.registerCount ?: 0) < 3) {
        throw PatchException("No free register in $definingClass->$name")
    }
    addInstructionsWithLabels(
        0,
        """
            ${RuntimeCallEmitter.invoke(call, "p0 .. p1")}
            move-result v0
            if-eqz v0, :viet_extras_key
            return v0
            :viet_extras_key
            nop
        """.trimIndent(),
    )
}

/**
 * Skips the call that sends a finished swipe to Gboard's decoder when the runtime says so. How the
 * call is recognized follows GinType's MultiGlide patch (github.com/srwi/GinType, GPLv3).
 */
internal fun MutableMethod.applySwipeDispatchGuard(bridge: String) {
    val call = RuntimeCallId.VIET_EXTRAS_RUNTIME_BLOCK_SWIPE_DISPATCH
    if (calls(call)) return
    val code = implementation?.instructions?.toList().orEmpty()
    val index = code.indexOfLast { instruction ->
        val target = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        instruction.opcode == Opcode.INVOKE_INTERFACE && target != null &&
            target.definingClass == bridge && target.returnType == "V" &&
            target.parameterTypes.singleOrNull()?.toString()
                ?.let { !it.startsWith("Ljava/") && !it.startsWith("Landroid/") } == true
    }
    if (index < 0) throw PatchException("No swipe dispatch in $definingClass->$name")
    val dispatch = code[index] as FiveRegisterInstruction
    // The next instruction overwrites its first register, which makes that one free here.
    val next = code.getOrNull(index + 1) as? TwoRegisterInstruction
    val free = next?.registerA
    if (next?.opcode != Opcode.IGET_OBJECT || free == null || free > 15 ||
        free == next.registerB || free == dispatch.registerC || free == dispatch.registerD
    ) {
        throw PatchException("No free register after the swipe dispatch in $definingClass->$name")
    }
    val original = "invoke-interface {v${dispatch.registerC}, v${dispatch.registerD}}, " +
        (code[index] as ReferenceInstruction).reference
    // Replacing in place keeps branches to the call pointing at the guard.
    addInstructionsWithLabels(
        index + 1,
        """
            move-result v$free
            if-nez v$free, :viet_extras_skip_dispatch
            $original
            :viet_extras_skip_dispatch
            nop
        """.trimIndent(),
    )
    replaceInstruction(index, RuntimeCallEmitter.invoke(call, ""))
}

/**
 * Lets the runtime have the last word on whether a swipe begins. Without it the runtime takes the
 * touch away from Gboard at the end instead, so an unexpected shape is no failure. How the call is
 * recognized follows GinType's MultiGlide patch (github.com/srwi/GinType, GPLv3).
 */
internal fun MutableMethod.applySwipeStart() {
    val call = RuntimeCallId.VIET_EXTRAS_RUNTIME_START_SWIPE
    if (calls(call)) return
    val code = implementation?.instructions?.toList().orEmpty()
    fun handlerCall(index: Int, vararg parameters: String): Boolean {
        val target = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
        return code[index].opcode == Opcode.INVOKE_VIRTUAL && target != null &&
            target.definingClass == definingClass && target.returnType == "Z" &&
            target.parameterTypes.map(CharSequence::toString) == parameters.toList()
    }
    // "Did it begin on a letter" is stored, checked, and then comes the question to answer here.
    val check = code.indices.firstOrNull { handlerCall(it, SOFT_KEY_VIEW_CLASS) } ?: return
    val stored = code.getOrNull(check + 2)
    if (stored?.opcode != Opcode.IPUT_BOOLEAN) return
    val field = (stored as ReferenceInstruction).reference as? FieldReference ?: return
    val guard = code.indices.firstOrNull { index ->
        val read = (code[index] as? ReferenceInstruction)?.reference as? FieldReference
        code[index].opcode == Opcode.IGET_BOOLEAN && read != null && read.name == field.name &&
            read.definingClass == field.definingClass &&
            code.getOrNull(index + 1)?.opcode == Opcode.IF_EQZ
    } ?: return
    val question = (guard + 2 until code.size).firstOrNull { handlerCall(it) } ?: return
    val answer = code.getOrNull(question + 1)
    if (answer?.opcode != Opcode.MOVE_RESULT) return
    val register = (answer as OneRegisterInstruction).registerA
    if (register > 15) return
    addInstructions(
        question + 2,
        """
            ${RuntimeCallEmitter.invoke(call, "v$register")}
            move-result v$register
        """.trimIndent(),
    )
}

internal fun MutableMethod.applyAccessPointSwap() {
    val call = RuntimeCallId.VIET_EXTRAS_RUNTIME_REPLACE_ACCESS_POINT
    if (calls(call)) return
    addInstructions(
        0,
        """
            ${RuntimeCallEmitter.invoke(call, "p0 .. p1")}
            move-result-object p1
            check-cast p1, $ACCESS_POINT_CLASS
        """.trimIndent(),
    )
}

internal fun MutableMethod.applySelectionDelegate() {
    val call = RuntimeCallId.VIET_EXTRAS_RUNTIME_ON_SELECTION_UPDATED
    if (calls(call)) return
    addInstructions(0, RuntimeCallEmitter.invoke(call, "p0 .. p4"))
}

internal val gboardVietExtrasSettingsPatch = resourcePatch(
    description = "Registers the Vietnamese extras settings screen.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize { document("AndroidManifest.xml").use(::applyVietExtrasSettings) }
}

internal val gboardImageStickersManifestPatch = resourcePatch(
    description = "Registers the sticker provider and the sticker import screen.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize { document("AndroidManifest.xml").use(::applyStickerComponents) }
}

internal fun applyVietExtrasSettings(document: Document) {
    val activity = ensureManifestComponent(
        document, document.application(), "activity",
        "$RUNTIME_PACKAGE.GboardVietExtrasSettingsActivity",
    )
    // Opened from Gboard's settings and the sticker panel; an own launcher icon looks like a second app.
    activity.setManifestAndroidAttribute("exported", "false")
    activity.setManifestAndroidAttribute("label", "Gboard Việt+")
    activity.setManifestAndroidAttribute("theme", "@android:style/Theme.DeviceDefault.DayNight")
}

internal fun applyStickerComponents(document: Document) {
    val application = document.application()

    // Package Rename rewrites this authority when it runs later; the runtime derives it from the
    // installed package name, so both orders work.
    ensureManifestComponent(
        document, application, "provider", STICKER_PROVIDER_CLASS,
    ).apply {
        setManifestAndroidAttribute(
            "authorities",
            document.documentElement.getAttribute("package") + STICKER_PROVIDER_AUTHORITY_SUFFIX,
        )
        setManifestAndroidAttribute("exported", "false")
        setManifestAndroidAttribute("grantUriPermissions", "true")
    }

    ensureManifestComponent(
        document, application, "activity", "$RUNTIME_PACKAGE.GboardStickerManagerActivity",
    ).apply {
        setManifestAndroidAttribute("exported", "false")
        setManifestAndroidAttribute("label", "Quản lý sticker")
        setManifestAndroidAttribute("theme", "@android:style/Theme.DeviceDefault.DayNight")
    }

    val activity = ensureManifestComponent(
        document, application, "activity", "$RUNTIME_PACKAGE.GboardStickerImportActivity",
    )
    activity.setManifestAndroidAttribute("exported", "true")
    activity.setManifestAndroidAttribute("label", "Thêm sticker")
    activity.setManifestAndroidAttribute("theme", "@android:style/Theme.Translucent.NoTitleBar")
    activity.setManifestAndroidAttribute("excludeFromRecents", "true")
    // Turning the phone while pictures are added must not start this screen anew.
    activity.setManifestAndroidAttribute(
        "configChanges",
        "orientation|screenSize|smallestScreenSize|screenLayout|keyboard|keyboardHidden|uiMode",
    )
    listOf("android.intent.action.SEND", "android.intent.action.SEND_MULTIPLE").forEach { action ->
        ensureManifestIntentFilter(document, activity, action, "android.intent.category.DEFAULT")
    }
    // Packs of stickers are ZIP files, opened from a chat or shared from one.
    ensureManifestIntentFilter(
        document, activity, "android.intent.action.VIEW", "android.intent.category.DEFAULT",
    )
    activity.childElements("intent-filter").toList().forEach { filter ->
        if (filter.childElements("data").any()) return@forEach
        val actions = filter.childElements("action")
            .map { it.manifestAndroidAttribute("name") }.toSet()
        val types = when {
            "android.intent.action.VIEW" in actions -> listOf("application/zip")
            "android.intent.action.SEND" in actions -> listOf("image/*", "application/zip")
            else -> listOf("image/*")
        }
        types.forEach { type ->
            val data = document.createElement("data")
            data.setManifestAndroidAttribute("mimeType", type)
            filter.appendChild(data)
        }
    }
}

private fun Document.application(): Element =
    documentElement.childElements("application").firstOrNull()
        ?: error("Could not find application element in AndroidManifest.xml")
