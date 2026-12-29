package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import java.util.logging.Logger

// Maps is compiled for minSdk 32 (Android 12L). R8 dropped the SDK_INT checks up to 32, so Maps' own code uses
// members of API 30 to 32 in place. Each use of a member below is redirected where it stands to ApiCompat or, for
// API 31 and 32, to Android12Compat, which use the member where it exists and an Android 10 fallback below.
// A use is matched by the framework member, never by an obfuscated name. Members with types that do not exist on
// API 29 are fixed at their call sites (end of this file), as are android.car's Car.createCar calls (DiLink 3 is
// not Android Automotive OS), its power manager (Android 12) and Maps' exit as the system user on Android Automotive
// builds that run apps as user 0 (DiLink 5).

private const val API_COMPAT_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/ApiCompat;"
private const val ANDROID12_COMPAT_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/Android12Compat;"
private const val OUTLINE_CLASS_MARKER = "\$\$ExternalSyntheticApiModelOutline"
private const val EXTENSION_PACKAGE = "Lapp/morphe/extension/"
private val apiCompatLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.ApiCompatPatch")

// member: "Lowner;->name(params)return" or "Lowner;->name:type".
private class ApiShim(val member: String, val compatName: String)

// Members of API 30, in ApiCompat.
private val apiShims = listOf(
    ApiShim("Landroid/content/Context;->getAttributionTag()Ljava/lang/String;", "getAttributionTag"),
    ApiShim("Landroid/content/Context;->getDisplay()Landroid/view/Display;", "getDisplay"),
    ApiShim(
        "Landroid/content/Context;->bindServiceAsUser(Landroid/content/Intent;Landroid/content/ServiceConnection;" +
            "ILandroid/os/UserHandle;)Z",
        "bindServiceAsUser",
    ),
    ApiShim("Landroid/os/ext/SdkExtensions;->getExtensionVersion(I)I", "getExtensionVersion"),
    ApiShim(
        "Landroid/app/ActivityManager;->getHistoricalProcessExitReasons(Ljava/lang/String;II)Ljava/util/List;",
        "getHistoricalProcessExitReasons",
    ),
    ApiShim("Landroid/app/ActivityManager;->setProcessStateSummary([B)V", "setProcessStateSummary"),
    ApiShim("Landroid/app/ActivityManager;->isLowMemoryKillReportSupported()Z", "isLowMemoryKillReportSupported"),
    ApiShim("Landroid/view/WindowInsets\$Type;->statusBars()I", "statusBars"),
    ApiShim("Landroid/view/WindowInsets\$Type;->navigationBars()I", "navigationBars"),
    ApiShim("Landroid/view/WindowInsets\$Type;->captionBar()I", "captionBar"),
    ApiShim("Landroid/view/WindowInsets\$Type;->ime()I", "ime"),
    ApiShim("Landroid/view/WindowInsets\$Type;->systemGestures()I", "systemGestures"),
    ApiShim("Landroid/view/WindowInsets\$Type;->mandatorySystemGestures()I", "mandatorySystemGestures"),
    ApiShim("Landroid/view/WindowInsets\$Type;->tappableElement()I", "tappableElement"),
    ApiShim("Landroid/view/WindowInsets\$Type;->displayCutout()I", "displayCutout"),
    ApiShim("Landroid/view/WindowInsets\$Type;->systemBars()I", "systemBars"),
    ApiShim("Landroid/view/WindowInsets;->getInsets(I)Landroid/graphics/Insets;", "getInsets"),
    ApiShim(
        "Landroid/view/WindowInsets;->getInsetsIgnoringVisibility(I)Landroid/graphics/Insets;",
        "getInsetsIgnoringVisibility",
    ),
    ApiShim("Landroid/view/WindowInsets;->isVisible(I)Z", "isVisible"),
    ApiShim("Landroid/view/WindowInsets;->CONSUMED:Landroid/view/WindowInsets;", "getConsumedWindowInsets"),
    ApiShim("Landroid/view/DisplayCutout;->getWaterfallInsets()Landroid/graphics/Insets;", "getWaterfallInsets"),
    ApiShim("Landroid/view/Window;->setDecorFitsSystemWindows(Z)V", "setDecorFitsSystemWindows"),
    ApiShim("Landroid/view/View;->isShowingLayoutBounds()Z", "isShowingLayoutBounds"),
    ApiShim("Landroid/view/View;->setImportantForContentCapture(I)V", "setImportantForContentCapture"),
    ApiShim("Landroid/view/View;->getStateDescription()Ljava/lang/CharSequence;", "getStateDescription"),
    ApiShim("Landroid/view/View;->setStateDescription(Ljava/lang/CharSequence;)V", "setStateDescription"),
    ApiShim(
        "Landroid/view/accessibility/AccessibilityNodeInfo;->getStateDescription()Ljava/lang/CharSequence;",
        "getStateDescription",
    ),
    ApiShim(
        "Landroid/view/accessibility/AccessibilityNodeInfo;->setStateDescription(Ljava/lang/CharSequence;)V",
        "setStateDescription",
    ),
    ApiShim(
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;->ACTION_PRESS_AND_HOLD:" +
            "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
        "getActionPressAndHold",
    ),
    ApiShim(
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;->ACTION_IME_ENTER:" +
            "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
        "getActionImeEnter",
    ),
    ApiShim("Landroid/graphics/Canvas;->quickReject(FFFF)Z", "quickReject"),
    ApiShim("Landroid/graphics/Canvas;->quickReject(Landroid/graphics/Path;)Z", "quickReject"),
    ApiShim("Landroid/graphics/Canvas;->quickReject(Landroid/graphics/RectF;)Z", "quickReject"),
    ApiShim("Landroid/graphics/Outline;->setPath(Landroid/graphics/Path;)V", "setPath"),
    ApiShim(
        "Landroid/graphics/drawable/Icon;->createWithAdaptiveBitmapContentUri(Landroid/net/Uri;)" +
            "Landroid/graphics/drawable/Icon;",
        "createWithAdaptiveBitmapContentUri",
    ),
    ApiShim(
        "Landroid/content/pm/ShortcutManager;->pushDynamicShortcut(Landroid/content/pm/ShortcutInfo;)V",
        "pushDynamicShortcut",
    ),
    ApiShim("Landroid/net/NetworkRequest;->getNetworkSpecifier()Landroid/net/NetworkSpecifier;", "getNetworkSpecifier"),
    ApiShim(
        "Landroid/net/NetworkRequest;->canBeSatisfiedBy(Landroid/net/NetworkCapabilities;)Z",
        "canBeSatisfiedBy",
    ),
)

// Members of API 31 and 32, in Android12Compat.
private val android12Shims = listOf(
    ApiShim("Landroid/app/Notification\$Action\$Builder;->setAuthenticationRequired(Z)Landroid/app/Notification\$Action\$Builder;", "setAuthenticationRequired"),
    ApiShim(
        "Landroid/app/Notification\$BigPictureStyle;->bigPicture(Landroid/graphics/drawable/Icon;)" +
            "Landroid/app/Notification\$BigPictureStyle;",
        "bigPicture",
    ),
    ApiShim(
        "Landroid/app/Notification\$BigPictureStyle;->setContentDescription(Ljava/lang/CharSequence;)" +
            "Landroid/app/Notification\$BigPictureStyle;",
        "setContentDescription",
    ),
    ApiShim(
        "Landroid/app/Notification\$BigPictureStyle;->showBigPictureWhenCollapsed(Z)Landroid/app/Notification\$BigPictureStyle;",
        "showBigPictureWhenCollapsed",
    ),
    ApiShim("Landroid/app/job/JobInfo\$Builder;->setExpedited(Z)Landroid/app/job/JobInfo\$Builder;", "setExpedited"),
    ApiShim("Landroid/app/job/JobParameters;->getStopReason()I", "getStopReason"),
    ApiShim("Landroid/content/Context;->getAttributionSource()Landroid/content/AttributionSource;", "getAttributionSource"),
    ApiShim("Landroid/content/res/Configuration;->fontWeightAdjustment:I", "getFontWeightAdjustment"),
    ApiShim("Landroid/graphics/Bitmap;->asShared()Landroid/graphics/Bitmap;", "asShared"),
    ApiShim(
        "Landroid/graphics/RenderEffect;->createBlurEffect(FFLandroid/graphics/Shader\$TileMode;)Landroid/graphics/RenderEffect;",
        "createBlurEffect",
    ),
    ApiShim("Landroid/graphics/RenderEffect;->createOffsetEffect(FF)Landroid/graphics/RenderEffect;", "createOffsetEffect"),
    ApiShim("Landroid/graphics/RenderNode;->setRenderEffect(Landroid/graphics/RenderEffect;)Z", "setRenderEffect"),
    ApiShim("Landroid/location/Location;->isMock()Z", "isMock"),
    ApiShim("Landroid/location/Location;->setMock(Z)V", "setMock"),
    ApiShim("Landroid/net/NetworkRequest;->getCapabilities()[I", "getCapabilities"),
    ApiShim("Landroid/net/NetworkRequest;->getTransportTypes()[I", "getTransportTypes"),
    // An old member that Maps calls with a capability of API 31.
    ApiShim(
        "Landroid/net/NetworkRequest\$Builder;->removeCapability(I)Landroid/net/NetworkRequest\$Builder;",
        "removeCapability",
    ),
    ApiShim(
        "Landroid/os/StrictMode\$VmPolicy\$Builder;->permitUnsafeIntentLaunch()Landroid/os/StrictMode\$VmPolicy\$Builder;",
        "permitUnsafeIntentLaunch",
    ),
    ApiShim("Landroid/os/UserManager;->isUserForeground()Z", "isUserForeground"),
    ApiShim("Landroid/view/Display;->getRoundedCorner(I)Landroid/view/RoundedCorner;", "getRoundedCorner"),
    ApiShim("Landroid/view/DisplayCutout;->getCutoutPath()Landroid/graphics/Path;", "getCutoutPath"),
    ApiShim("Landroid/view/SoundEffectConstants;->getConstantForFocusDirection(IZ)I", "getConstantForFocusDirection"),
    ApiShim("Landroid/view/View;->clearViewTranslationCallback()V", "clearViewTranslationCallback"),
    ApiShim("Landroid/view/WindowInsets;->getPrivacyIndicatorBounds()Landroid/graphics/Rect;", "getPrivacyIndicatorBounds"),
    ApiShim("Landroid/view/WindowInsets;->getRoundedCorner(I)Landroid/view/RoundedCorner;", "getRoundedCorner"),
    ApiShim(
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;->ACTION_DRAG_START:" +
            "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
        "getActionDragStart",
    ),
    ApiShim(
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;->ACTION_DRAG_DROP:" +
            "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
        "getActionDragDrop",
    ),
    ApiShim(
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;->ACTION_DRAG_CANCEL:" +
            "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
        "getActionDragCancel",
    ),
    ApiShim("Landroid/widget/EdgeEffect;->getDistance()F", "getDistance"),
    ApiShim("Landroid/widget/EdgeEffect;->onPullDistance(FF)F", "onPullDistance"),
)

private val invokeOpcodes = setOf(
    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_STATIC,
    Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_INTERFACE_RANGE, Opcode.INVOKE_STATIC_RANGE,
)
private val staticInvokeOpcodes = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
private val staticReadOpcodes = mapOf(
    Opcode.SGET to Opcode.MOVE_RESULT,
    Opcode.SGET_OBJECT to Opcode.MOVE_RESULT_OBJECT,
)
private val instanceReadOpcodes = mapOf(
    Opcode.IGET to Opcode.MOVE_RESULT,
    Opcode.IGET_OBJECT to Opcode.MOVE_RESULT_OBJECT,
)

private fun MethodReference.key() =
    definingClass + "->" + name + parameterTypes.joinToString("", "(", ")") + returnType

internal fun memberKey(instruction: Instruction): String? =
    when (val reference = (instruction as? ReferenceInstruction)?.reference) {
        is MethodReference -> reference.key()
        is FieldReference -> reference.definingClass + "->" + reference.name + ":" + reference.type
        else -> null
    }

// R8 moved calls of APIs above 32 into outline classes, whose callers still check SDK_INT.
private fun isMapsCode(type: String) = OUTLINE_CLASS_MARKER !in type && !type.startsWith(EXTENSION_PACKAGE)

internal fun BytecodePatchContext.mutableMethodOf(method: Method) =
    mutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name && it.returnType == method.returnType && it.parameterTypes == method.parameterTypes
    }

private fun BytecodePatchContext.requireApiCompatMethods(references: Collection<MethodReference>) {
    val missing = references.distinct().filter { reference ->
        val compatClass = classDefByOrNull(reference.definingClass)
            ?: throw PatchException("Missing extension class ${reference.definingClass}")
        compatClass.methods.none {
            it.name == reference.name && it.returnType == reference.returnType &&
                it.parameterTypes.map { type -> type.toString() } == reference.parameterTypes.map { type -> type.toString() } &&
                AccessFlags.STATIC.isSet(it.accessFlags) && AccessFlags.PUBLIC.isSet(it.accessFlags)
        }
    }
    if (missing.isNotEmpty()) throw PatchException("The extension lacks ${missing.joinToString()}")
}

// [reference] invoked statically with the registers of [call].
private fun staticCall(call: Instruction, reference: MethodReference): BuilderInstruction = when (call) {
    is FiveRegisterInstruction -> BuilderInstruction35c(
        Opcode.INVOKE_STATIC, call.registerCount, call.registerC, call.registerD,
        call.registerE, call.registerF, call.registerG, reference,
    )
    is RegisterRangeInstruction -> BuilderInstruction3rc(
        Opcode.INVOKE_STATIC_RANGE, call.startRegister, call.registerCount, reference,
    )
    else -> throw PatchException("Unexpected call instruction ${call.opcode}")
}

// Planned rewrite of one use in Maps' own code.
private class MemberRedirect(val method: Method, val index: Int, val member: String, val compatReference: MethodReference)

// Only one Maps build is accepted: each member must be in use, and only by calls and field reads.
internal fun BytecodePatchContext.redirectNewApiMembers() {
    val compatNames = apiShims.associate { it.member to (API_COMPAT_CLASS to it.compatName) } +
        android12Shims.associate { it.member to (ANDROID12_COMPAT_CLASS to it.compatName) }
    val owners = compatNames.keys.mapTo(HashSet()) { it.substringBefore("->") }
    val redirects = mutableListOf<MemberRedirect>()

    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            method.implementation?.instructions?.forEachIndexed { index, instruction ->
                if (instruction.memberOwner() !in owners) return@forEachIndexed
                val member = memberKey(instruction)!!
                val (compatClass, compatName) = compatNames[member] ?: return@forEachIndexed
                val compatReference = inPlaceReferenceFor(instruction, compatClass, compatName)
                    ?: throw PatchException("Unexpected use of $member in $method at $index: ${instruction.opcode.name}")
                redirects += MemberRedirect(method, index, member, compatReference)
            }
        }
    }
    val unused = compatNames.keys - redirects.mapTo(HashSet()) { it.member }
    if (unused.isNotEmpty()) throw PatchException("Maps' code does not use ${unused.joinToString()}")
    requireApiCompatMethods(redirects.map { it.compatReference })

    redirects.groupBy { it.method }.forEach { (original, uses) ->
        val method = mutableMethodOf(original)
        uses.sortedByDescending { it.index }.forEach { method.redirectInPlace(it.index, it.compatReference) }
    }
    redirects.groupBy { it.member }.toSortedMap().forEach { (member, uses) ->
        apiCompatLogger.info("Redirected $member in ${uses.joinToString { "${it.method.definingClass}->${it.method.name}" }}")
    }
    apiCompatLogger.info("Redirected ${redirects.size} uses of ${compatNames.size} API 30 to 32 members")
}

private fun Instruction.memberOwner(): String? = when (val reference = (this as? ReferenceInstruction)?.reference) {
    is MethodReference -> reference.definingClass
    is FieldReference -> reference.definingClass
    else -> null
}

// The compat method for one use: the receiver first, unless the member is static. Null: not a call or a field read.
private fun inPlaceReferenceFor(instruction: Instruction, compatClass: String, compatName: String): MethodReference? =
    when (val reference = (instruction as ReferenceInstruction).reference) {
        is MethodReference -> {
            val receiver = if (instruction.opcode in staticInvokeOpcodes) emptyList() else listOf(reference.definingClass)
            ImmutableMethodReference(
                compatClass, compatName, receiver + reference.parameterTypes.map { it.toString() }, reference.returnType,
            ).takeIf { instruction.opcode in invokeOpcodes }
        }

        is FieldReference -> {
            val receiver = if (instruction.opcode in staticReadOpcodes) emptyList() else listOf(reference.definingClass)
            ImmutableMethodReference(compatClass, compatName, receiver, reference.type)
                .takeIf { instruction.opcode in staticReadOpcodes || instruction.opcode in instanceReadOpcodes }
        }

        else -> null
    }

// A call keeps its registers and the move-result after it. A field read becomes the getter's call and a
// move-result into the register it wrote.
private fun MutableMethod.redirectInPlace(index: Int, compatReference: MethodReference) {
    val use = implementation!!.instructions[index]
    if (use.opcode in invokeOpcodes) {
        replaceInstruction(index, staticCall(use, compatReference))
        return
    }
    val value = (use as OneRegisterInstruction).registerA
    val receiver = (use as? TwoRegisterInstruction)?.registerB
    val moveResult = instanceReadOpcodes[use.opcode] ?: staticReadOpcodes.getValue(use.opcode)
    replaceInstruction(
        index,
        BuilderInstruction35c(Opcode.INVOKE_STATIC, if (receiver == null) 0 else 1, receiver ?: 0, 0, 0, 0, 0, compatReference),
    )
    addInstruction(index + 1, BuilderInstruction11x(moveResult, value))
}

// Call sites of members whose types do not exist on API 29. They cannot be redirected one by one,
// because an ApiCompat method could neither return nor receive such a type.

private const val WINDOW_METRICS_MEMBER =
    "Landroid/view/WindowManager;->getCurrentWindowMetrics()Landroid/view/WindowMetrics;"
private const val WINDOW_BOUNDS_MEMBER = "Landroid/view/WindowMetrics;->getBounds()Landroid/graphics/Rect;"
private const val INSTALL_SOURCE_MEMBER = "Landroid/content/pm/PackageManager;->getInstallSourceInfo(" +
    "Ljava/lang/String;)Landroid/content/pm/InstallSourceInfo;"
private const val INSTALLING_PACKAGE_MEMBER =
    "Landroid/content/pm/InstallSourceInfo;->getInstallingPackageName()Ljava/lang/String;"
private const val INSETS_ANIMATION_CALLBACK = "Landroid/view/WindowInsetsAnimation\$Callback;"
private const val INSETS_ANIMATION_SETTER_MEMBER =
    "Landroid/view/View;->setWindowInsetsAnimationCallback($INSETS_ANIMATION_CALLBACK)V"
private const val CLOSE_GUARD = "Landroid/util/CloseGuard;"
private const val CLOSE_GUARD_INIT = "Landroid/util/CloseGuard;-><init>()V"
private const val CLOSE_GUARD_OPEN = "Landroid/util/CloseGuard;->open(Ljava/lang/String;)V"
private const val CLOSE_GUARD_WARN = "Landroid/util/CloseGuard;->warnIfOpen()V"
private const val ICU_FORMATTER = "Landroid/icu/number/LocalizedNumberFormatter;"
private const val ICU_WITH_LOCALE =
    "Landroid/icu/number/NumberFormatter;->withLocale(Landroid/icu/util/ULocale;)$ICU_FORMATTER"
private const val ICU_PERCENT = "Landroid/icu/util/MeasureUnit;->PERCENT:Landroid/icu/util/MeasureUnit;"
private const val ICU_UNIT =
    "$ICU_FORMATTER->unit(Landroid/icu/util/MeasureUnit;)Landroid/icu/number/NumberFormatterSettings;"
private const val ICU_FORMAT = "$ICU_FORMATTER->format(D)Landroid/icu/number/FormattedNumber;"
private const val ICU_TO_STRING = "Landroid/icu/number/FormattedNumber;->toString()Ljava/lang/String;"
private const val CAR_CLASS = "Landroid/car/Car;"
private val currentWindowBoundsReference = ImmutableMethodReference(
    API_COMPAT_CLASS, "getCurrentWindowBounds", listOf("Landroid/view/WindowManager;"), "Landroid/graphics/Rect;",
)
private val installingPackageReference = ImmutableMethodReference(
    API_COMPAT_CLASS, "getInstallingPackageName",
    listOf("Landroid/content/pm/PackageManager;", "Ljava/lang/String;"), "Ljava/lang/String;",
)
private val hasInsetsAnimationsReference =
    ImmutableMethodReference(API_COMPAT_CLASS, "hasWindowInsetsAnimations", emptyList(), "Z")
private val openCloseGuardReference =
    ImmutableMethodReference(API_COMPAT_CLASS, "openCloseGuard", listOf("Ljava/lang/String;"), "Ljava/lang/Object;")
private val warnIfOpenReference =
    ImmutableMethodReference(API_COMPAT_CLASS, "warnIfOpen", listOf("Ljava/lang/Object;"), "V")
private val formatPercentReference = ImmutableMethodReference(
    API_COMPAT_CLASS, "formatPercent", listOf("Landroid/icu/util/ULocale;", "D"), "Ljava/lang/String;",
)
private val canCreateCarReference = ImmutableMethodReference(API_COMPAT_CLASS, "canCreateCar", emptyList(), "Z")
private const val CAR_POWER_SERVICE = "power"
private const val CAR_POWER_MANAGER = "Landroid/car/hardware/power/CarPowerManager;"
private const val CAR_POWER_FILTER = "Landroid/car/hardware/power/CarPowerPolicyFilter\$Builder;"
private val getCarManagerReference =
    ImmutableMethodReference(CAR_CLASS, "getCarManager", listOf("Ljava/lang/String;"), "Ljava/lang/Object;")
private val canAskCarPowerReference = ImmutableMethodReference(API_COMPAT_CLASS, "canAskCarPower", emptyList(), "Z")
private val doubleConversionOpcodes = setOf(Opcode.INT_TO_DOUBLE, Opcode.LONG_TO_DOUBLE, Opcode.FLOAT_TO_DOUBLE)

private fun Instruction.uses(member: String) =
    (opcode in invokeOpcodes || opcode in staticReadOpcodes) && memberKey(this) == member

private fun Instruction.registers(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

private fun Instruction.writes(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val target = (this as OneRegisterInstruction).registerA
    return register == target || opcode.setsWideRegister() && register == target + 1
}

private fun Instruction.reads(register: Int): Boolean {
    val registers = registers()
    if (!opcode.setsRegister()) return register in registers
    return register in registers.drop(1) || opcode.name.endsWith("/2addr") && register == registers.first()
}

private fun Instruction.isBranch() =
    opcode.name.let { it.startsWith("goto") || it.startsWith("if-") || it.endsWith("switch") }

// Whether straight-line code from [from] writes [register] before reading it. A branch or a branch
// target ends the scan as "read" (unknown); a return or throw ends it as "written".
private fun List<BuilderInstruction>.overwrittenBeforeRead(from: Int, register: Int): Boolean {
    for (index in from until size) {
        val instruction = this[index]
        if (instruction.location.labels.isNotEmpty() || instruction.reads(register)) return false
        if (instruction.writes(register)) return true
        if (instruction.opcode.name.startsWith("return") || instruction.opcode == Opcode.THROW) return true
        if (instruction.isBranch()) return false
    }
    return true
}

private fun List<BuilderInstruction>.hasLabelIn(range: IntRange) = range.any { this[it].location.labels.isNotEmpty() }

private fun String.memberName() = substringAfter("->").substringBefore('(')

// first(...) -> x, followed at once by second(x) -> x: the second result overwrites x, so nothing else
// can read the API 30-only object. Each such pair becomes one ApiCompat call with the registers of the
// first call. Other calls of the first member stay and are logged.
private fun BytecodePatchContext.replaceCallPairs(firstMember: String, secondMember: String, compatReference: MethodReference) {
    val (firstName, secondName) = firstMember.memberName() to secondMember.memberName()
    requireApiCompatMethods(listOf(compatReference))

    val sites = mutableListOf<Pair<Method, Int>>()
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.forEachIndexed { index, instruction ->
                if (!instruction.uses(firstMember)) return@forEachIndexed
                if (isCallPair(instructions, index, secondMember)) {
                    sites += method to index
                } else {
                    apiCompatLogger.info("Left $firstName without $secondName unchanged: $method at $index")
                }
            }
        }
    }
    if (sites.isEmpty()) throw PatchException("Failed to find $firstName().$secondName() call sites")

    sites.groupBy({ it.first }, { it.second }).forEach { (original, indices) ->
        val method = mutableMethodOf(original)
        indices.sortedDescending().forEach { index ->
            val instructions = method.implementation!!.instructions
            if (instructions.hasLabelIn(index + 1..index + 3)) {
                throw PatchException("Branch or try boundary inside the $firstName pair of $original at $index")
            }
            method.replaceInstruction(index, staticCall(instructions[index], compatReference))
            method.removeInstructions(index + 2, 2)
        }
        apiCompatLogger.info("Replaced $firstName().$secondName() in $original at $indices")
    }
}

private fun isCallPair(instructions: List<Instruction>, index: Int, secondMember: String): Boolean {
    val firstResult = instructions.getOrNull(index + 1) ?: return false
    val secondCall = instructions.getOrNull(index + 2) as? FiveRegisterInstruction ?: return false
    val secondResult = instructions.getOrNull(index + 3) ?: return false
    if (firstResult.opcode != Opcode.MOVE_RESULT_OBJECT || secondResult.opcode != Opcode.MOVE_RESULT_OBJECT) {
        return false
    }
    val intermediate = (firstResult as OneRegisterInstruction).registerA
    return secondCall.uses(secondMember) &&
        secondCall.registerCount == 1 && secondCall.registerC == intermediate &&
        (secondResult as OneRegisterInstruction).registerA == intermediate
}

// androidx.window reads the current window bounds as getCurrentWindowMetrics() followed at once by
// getBounds() on its result (crashed MapsActivity.onCreate on androidx.window's API 30 path).
internal fun BytecodePatchContext.replaceWindowBoundsCalls() =
    replaceCallPairs(WINDOW_METRICS_MEMBER, WINDOW_BOUNDS_MEMBER, currentWindowBoundsReference)

// Maps reads its own installer through InstallSourceInfo, without an SDK_INT check left.
internal fun BytecodePatchContext.replaceInstallSourceCalls() =
    replaceCallPairs(INSTALL_SOURCE_MEMBER, INSTALLING_PACKAGE_MEMBER, installingPackageReference)

// WindowInsetsAnimationCompat.setCallback: R8 kept only its API 30 path, which instantiates a
// subclass of WindowInsetsAnimation.Callback (an API 30 class, so it cannot load on API 29) and
// passes it to the framework setter. Compose's insets listener calls it when a view attaches.
// Below API 30 the setter returns at once.
internal fun BytecodePatchContext.guardInsetsAnimationCallbackSetter() {
    val callbackClasses = mutableSetOf<String>()
    classDefForEach { classDef ->
        if (isMapsCode(classDef.type) && classDef.superclass == INSETS_ANIMATION_CALLBACK) callbackClasses += classDef.type
    }
    val candidates = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            val instructions = method.implementation?.instructions ?: return@forEach
            if (instructions.any { it.uses(INSETS_ANIMATION_SETTER_MEMBER) } &&
                instructions.any {
                    it.opcode == Opcode.NEW_INSTANCE && (it as ReferenceInstruction).reference.toString() in callbackClasses
                }
            ) {
                candidates += method
            }
        }
    }
    val original = candidates.onlyOne("WindowInsetsAnimation callback setter")
    if (original.returnType != "V") throw PatchException("Unexpected WindowInsetsAnimation callback setter: $original")
    returnAtOnceUnless(hasInsetsAnimationsReference, original)
    apiCompatLogger.info("Resolved WindowInsetsAnimation callback setter: $original (callbacks ${callbackClasses.joinToString()})")
}

// The static method [original] does nothing, and returns null if it returns an object, unless the compat
// method [check] answers true.
private fun BytecodePatchContext.returnAtOnceUnless(check: MethodReference, original: Method) {
    requireApiCompatMethods(listOf(check))
    val parameterRegisters = original.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2L else 1L }
    val returnNothing = when {
        original.returnType == "V" -> "return-void"
        original.returnType.startsWith("L") -> "const/4 v0, 0x0\nreturn-object v0"
        else -> null
    }
    if (!AccessFlags.STATIC.isSet(original.accessFlags) || returnNothing == null ||
        original.implementation!!.registerCount <= parameterRegisters
    ) {
        throw PatchException("Unexpected method to leave at once: $original")
    }

    // v0 is a local register, unset on entry.
    val method = mutableMethodOf(original)
    method.addInstructionsWithLabels(
        0,
        "invoke-static {}, ${check.key()}\nmove-result v0\nif-nez v0, :available\n$returnNothing",
        ExternalLabel("available", method.getInstruction(0)),
    )
}

private fun BytecodePatchContext.mapsMethodsWhere(predicate: (Instruction) -> Boolean): List<Method> {
    val methods = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.implementation?.instructions?.any(predicate) == true) methods += method
        }
    }
    return methods
}

// OkHttp's Android 10 platform keeps an android.util.CloseGuard per call to report unclosed response
// bodies: the call start creates and opens one and stores it in an Object field, and the connection
// pool casts a leaked call's object back and calls warnIfOpen. Maps' file downloader (vehicle icon
// models) runs on OkHttp. Both places become ApiCompat calls on that Object. Any other CloseGuard use
// in Maps code fails the patch.
internal fun BytecodePatchContext.replaceCloseGuardCalls() {
    fun Instruction.usesCloseGuard() = when (val reference = (this as? ReferenceInstruction)?.reference) {
        is MethodReference -> reference.definingClass == CLOSE_GUARD
        is FieldReference -> reference.definingClass == CLOSE_GUARD
        null -> false
        else -> reference.toString() == CLOSE_GUARD
    }

    val users = mapsMethodsWhere { it.usesCloseGuard() }
    if (users.isEmpty()) throw PatchException("No CloseGuard use in Maps code")
    requireApiCompatMethods(listOf(openCloseGuardReference, warnIfOpenReference))

    users.forEach { original ->
        val method = mutableMethodOf(original)
        var opened = 0
        var warned = 0
        while (true) {
            val instructions = method.implementation!!.instructions
            val index = instructions.indexOfFirst { it.usesCloseGuard() }
            if (index < 0) break
            when {
                instructions[index].opcode == Opcode.NEW_INSTANCE -> {
                    method.replaceCloseGuardOpen(index)
                    opened++
                }
                instructions[index].opcode == Opcode.CHECK_CAST -> {
                    method.replaceCloseGuardWarning(index)
                    warned++
                }
                else -> throw PatchException("Unexpected CloseGuard use in $original at $index")
            }
        }
        apiCompatLogger.info("Replaced CloseGuard in $original: $opened opened, $warned warned")
    }
}

// new-instance g, CloseGuard; <init>(g); ...; open(g, closer); ...; put g into an Object field, then
// g is not read again. Becomes: ...; g = ApiCompat.openCloseGuard(closer); ...; the same put.
private fun MutableMethod.replaceCloseGuardOpen(index: Int) {
    val instructions = implementation!!.instructions
    fun unexpected(): Nothing = throw PatchException("Unexpected CloseGuard creation in $this at $index")

    val guard = (instructions[index] as OneRegisterInstruction).registerA
    val init = instructions.getOrNull(index + 1) ?: unexpected()
    if (init.opcode != Opcode.INVOKE_DIRECT || memberKey(init) != CLOSE_GUARD_INIT || init.registers() != listOf(guard)) {
        unexpected()
    }
    val open = (index + 2 until instructions.size).firstOrNull { guard in instructions[it].registers() } ?: unexpected()
    val openCall = instructions[open] as? FiveRegisterInstruction ?: unexpected()
    if (!openCall.uses(CLOSE_GUARD_OPEN) || openCall.registerCount != 2 || openCall.registerC != guard) unexpected()
    val store = (open + 1 until instructions.size).firstOrNull { guard in instructions[it].registers() } ?: unexpected()
    val field = (instructions[store] as? ReferenceInstruction)?.reference as? FieldReference
    if (instructions[store].opcode !in setOf(Opcode.IPUT_OBJECT, Opcode.SPUT_OBJECT) ||
        (instructions[store] as OneRegisterInstruction).registerA != guard || field?.type != "Ljava/lang/Object;" ||
        (index until store).any { instructions[it].isBranch() } || instructions.hasLabelIn(index..store) ||
        !instructions.overwrittenBeforeRead(store + 1, guard)
    ) {
        unexpected()
    }

    replaceInstruction(open, BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, openCall.registerD, 0, 0, 0, 0, openCloseGuardReference))
    addInstruction(open + 1, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, guard))
    removeInstructions(index, 2)
}

// check-cast g, then warnIfOpen(g), with g not read again. Becomes ApiCompat.warnIfOpen(g).
private fun MutableMethod.replaceCloseGuardWarning(index: Int) {
    val instructions = implementation!!.instructions
    fun unexpected(): Nothing = throw PatchException("Unexpected CloseGuard warning in $this at $index")

    val guard = (instructions[index] as OneRegisterInstruction).registerA
    val warning = instructions.getOrNull(index + 1) ?: unexpected()
    if (!warning.uses(CLOSE_GUARD_WARN) || warning.registers() != listOf(guard) ||
        instructions.hasLabelIn(index + 1..index + 1) || !instructions.overwrittenBeforeRead(index + 2, guard)
    ) {
        unexpected()
    }

    replaceInstruction(index, BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, guard, 0, 0, 0, 0, warnIfOpenReference))
    removeInstructions(index + 1, 1)
}

// Maps' low-battery prompt ("%1$s remaining.") formats the battery percentage with NumberFormatter (API 30):
// withLocale(locale) -> unit(PERCENT) -> cast -> format(double) -> toString(), with the double conversion
// before format(). The chain becomes ApiCompat.formatPercent(locale, double). Any other use of these
// members fails the patch.
internal fun BytecodePatchContext.replacePercentFormatChains() {
    val chainMembers = setOf(ICU_WITH_LOCALE, ICU_PERCENT, ICU_UNIT, ICU_FORMAT, ICU_TO_STRING)
    fun Instruction.inChain() = chainMembers.any { uses(it) }

    val users = mapsMethodsWhere { it.inChain() }
    if (users.isEmpty()) throw PatchException("No NumberFormatter percent chain in Maps code")
    requireApiCompatMethods(listOf(formatPercentReference))

    users.forEach { original ->
        val method = mutableMethodOf(original)
        var chains = 0
        while (true) {
            val index = method.implementation!!.instructions.indexOfFirst { it.inChain() }
            if (index < 0) break
            method.replacePercentChain(index)
            chains++
        }
        apiCompatLogger.info("Replaced NumberFormatter percent chain in $original: $chains")
    }
}

private fun MutableMethod.replacePercentChain(start: Int) {
    val instructions = implementation!!.instructions
    fun unexpected(): Nothing = throw PatchException("Unexpected NumberFormatter chain in $this at $start")
    fun call(index: Int, member: String, registers: Int): FiveRegisterInstruction {
        val instruction = instructions.getOrNull(index) as? FiveRegisterInstruction ?: unexpected()
        if (!instruction.uses(member) || instruction.registerCount != registers) unexpected()
        return instruction
    }
    fun result(index: Int): Int {
        val instruction = instructions.getOrNull(index) ?: unexpected()
        if (instruction.opcode != Opcode.MOVE_RESULT_OBJECT) unexpected()
        return (instruction as OneRegisterInstruction).registerA
    }

    val locale = call(start, ICU_WITH_LOCALE, 1).registerC
    val formatter = result(start + 1)
    val percent = instructions.getOrNull(start + 2) ?: unexpected()
    if (percent.opcode != Opcode.SGET_OBJECT || !percent.uses(ICU_PERCENT)) unexpected()
    val unit = (percent as OneRegisterInstruction).registerA
    val withUnit = call(start + 3, ICU_UNIT, 2)
    if (withUnit.registerC != formatter || withUnit.registerD != unit) unexpected()
    val localized = result(start + 4)
    val cast = instructions.getOrNull(start + 5) ?: unexpected()
    if (cast.opcode != Opcode.CHECK_CAST || (cast as ReferenceInstruction).reference.toString() != ICU_FORMATTER ||
        (cast as OneRegisterInstruction).registerA != localized
    ) {
        unexpected()
    }
    val chainValues = setOf(formatter, unit, localized)

    // At most two conversions of the value to double, which leave the locale and the chain alone.
    val firstConversion = start + 6
    var format = firstConversion
    while (instructions.getOrNull(format)?.uses(ICU_FORMAT) == false) {
        val conversion = instructions[format]
        if (conversion.opcode !in doubleConversionOpcodes || format >= firstConversion + 2 || conversion.writes(locale) ||
            chainValues.any { conversion.reads(it) }
        ) {
            unexpected()
        }
        format++
    }
    val formatCall = call(format, ICU_FORMAT, 3)
    if (formatCall.registerC != localized || formatCall.registerE != formatCall.registerD + 1) unexpected()
    val number = result(format + 1)
    if (call(format + 2, ICU_TO_STRING, 1).registerC != number) unexpected()
    val text = result(format + 3)
    if (instructions.hasLabelIn(start + 1..format + 3)) unexpected()
    // The removed API 30 objects must not be read after the chain, unless a kept conversion replaced them.
    val converted = (firstConversion until format).flatMap {
        val target = (instructions[it] as OneRegisterInstruction).registerA
        listOf(target, target + 1)
    }
    (chainValues + number - text - converted.toSet()).forEach {
        if (!instructions.overwrittenBeforeRead(format + 4, it)) unexpected()
    }

    removeInstructions(format + 2, 2)
    replaceInstruction(format + 1, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, text))
    replaceInstruction(
        format,
        BuilderInstruction35c(Opcode.INVOKE_STATIC, 3, locale, formatCall.registerD, formatCall.registerE, 0, 0, formatPercentReference),
    )
    removeInstructions(start, firstConversion - start)
}

private const val VIEW_TRANSLATION_SETTER_MEMBER =
    "Landroid/view/View;->setViewTranslationCallback(Landroid/view/translation/ViewTranslationCallback;)V"
private const val RESOURCES_LOADER = "Landroid/content/res/loader/ResourcesLoader;"
private const val TEXT_RUN_SHAPER = "Landroid/graphics/text/TextRunShaper;"
private const val GLYPH_SOURCE_METHOD = "Lcom/google/ar/imp/core/glyph/GlyphSource\$Method;"
private const val ACCESSIBILITY_EVENT = "Landroid/view/accessibility/AccessibilityEvent;"
private const val ACCESSIBILITY_EVENT_INIT = "$ACCESSIBILITY_EVENT-><init>(I)V"
private val hasResourcesLoaderReference =
    ImmutableMethodReference(API_COMPAT_CLASS, "hasResourcesLoader", emptyList(), "Z")
private val hasViewTranslationReference =
    ImmutableMethodReference(ANDROID12_COMPAT_CLASS, "hasViewTranslation", emptyList(), "Z")
private val hasTextRunShaperReference =
    ImmutableMethodReference(ANDROID12_COMPAT_CLASS, "hasTextRunShaper", emptyList(), "Z")
private val obtainAccessibilityEventReference =
    ImmutableMethodReference(ACCESSIBILITY_EVENT, "obtain", listOf("I"), ACCESSIBILITY_EVENT)

private fun Method.parameters() = parameterTypes.map { it.toString() }

private fun Method.usesShaper() =
    implementation?.instructions?.any { it.memberOwner() == TEXT_RUN_SHAPER } == true

private fun List<Method>.onlyOne(what: String): Method =
    singleOrNull() ?: throw PatchException("Expected one $what, found ${joinToString()}")

// Compose registers a callback for the system's screen translation (API 31), a class that cannot load on older
// Android, when its view attaches.
internal fun BytecodePatchContext.guardViewTranslationSetter() {
    val setter = mapsMethodsWhere { memberKey(it) == VIEW_TRANSLATION_SETTER_MEMBER }.onlyOne("view translation callback setter")
    if (setter.returnType != "V") throw PatchException("Unexpected view translation callback setter: $setter")
    returnAtOnceUnless(hasViewTranslationReference, setter)
    apiCompatLogger.info("Resolved view translation callback setter: $setter")
}

// androidx.core asks TextRunShaper (API 31) for the font file behind a Typeface, and takes null as "not known".
internal fun BytecodePatchContext.guardTypefaceFontLookup() {
    val lookup = mapsMethodsWhere { it.memberOwner() == TEXT_RUN_SHAPER }.filter {
        it.returnType == "Landroid/graphics/fonts/Font;" && it.parameters() == listOf("Landroid/graphics/Typeface;")
    }.onlyOne("typeface font lookup")
    returnAtOnceUnless(hasTextRunShaperReference, lookup)
    apiCompatLogger.info("Resolved typeface font lookup: $lookup")
}

// The account menu's theme can come from the car maker through a ResourcesLoader (API 30), if Google's server
// setting or a system property turns that on.
internal fun BytecodePatchContext.guardResourcesLoaderTheme() {
    val apply = mapsMethodsWhere {
        it.opcode == Opcode.CHECK_CAST && (it as ReferenceInstruction).reference.toString() == RESOURCES_LOADER
    }.filter {
        it.returnType == "V" && it.parameters() == listOf("Landroid/content/Context;", "Ljava/util/Map;")
    }.onlyOne("theme from a ResourcesLoader")
    returnAtOnceUnless(hasResourcesLoaderReference, apply)
    apiCompatLogger.info("Resolved theme from a ResourcesLoader: $apply")
}

// Google's 3D renderer (vehicle icons) draws text with TextRunShaper (API 31), or by the glyphs' outlines, which
// works on Android 10. Its factory picks one by a setting; without TextRunShaper it always makes the second.
internal fun BytecodePatchContext.useGlyphOutlinesWithoutTextShaper() {
    val factories = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        classDef.methods.filterTo(factories) {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.parameters() == listOf(GLYPH_SOURCE_METHOD, "I")
        }
    }
    val original = factories.onlyOne("glyph source factory")
    val sources = original.implementation!!.instructions
        .filter { it.opcode == Opcode.NEW_INSTANCE }
        .map { (it as ReferenceInstruction).reference.toString() }.distinct()
        .mapNotNull { classDefByOrNull(it) }
        .filter { original.returnType in it.interfaces }
    val (shaped, outlined) = sources.partition { source -> source.methods.any { it.usesShaper() } }
    val replacement = outlined.singleOrNull()
    if (shaped.size != 1 || replacement == null || original.implementation!!.registerCount != 3 ||
        replacement.methods.none { it.name == "<init>" && it.parameters() == listOf("I") }
    ) {
        throw PatchException("Unexpected glyph source factory $original: ${sources.joinToString { it.type }}")
    }
    requireApiCompatMethods(listOf(hasTextRunShaperReference))

    // v0 is a local register, unset on entry.
    val method = mutableMethodOf(original)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, ${hasTextRunShaperReference.key()}
            move-result v0
            if-nez v0, :available
            new-instance v0, ${replacement.type}
            invoke-direct { v0, p1 }, ${replacement.type}-><init>(I)V
            return-object v0
        """.trimIndent(),
        ExternalLabel("available", method.getInstruction(0)),
    )
    apiCompatLogger.info("Resolved glyph source factory: $original, ${replacement.type} without TextRunShaper")
}

// new AccessibilityEvent(type) is API 30; AccessibilityEvent.obtain(type) returns the same event on all versions.
internal fun BytecodePatchContext.replaceAccessibilityEventConstructors() {
    val users = mapsMethodsWhere { memberKey(it) == ACCESSIBILITY_EVENT_INIT }
    if (users.isEmpty()) throw PatchException("Failed to find new AccessibilityEvent(type)")
    users.forEach { original ->
        val method = mutableMethodOf(original)
        while (true) {
            val instructions = method.implementation!!.instructions
            val init = instructions.indexOfFirst { memberKey(it) == ACCESSIBILITY_EVENT_INIT }
            if (init < 0) break
            val (event, type) = (instructions[init] as? FiveRegisterInstruction)?.registers()
                ?: throw PatchException("Unexpected AccessibilityEvent creation in $original at $init")
            val create = (init - 1 downTo 0).firstOrNull { event in instructions[it].registers() }
            if (create == null || instructions[create].opcode != Opcode.NEW_INSTANCE ||
                instructions.hasLabelIn(create + 1..init) || (create..init).any { instructions[it].isBranch() }
            ) {
                throw PatchException("Unexpected AccessibilityEvent creation in $original at $init")
            }
            method.replaceInstruction(
                init, BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, type, 0, 0, 0, 0, obtainAccessibilityEventReference),
            )
            method.addInstruction(init + 1, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, event))
            method.removeInstructions(create, 1)
        }
        apiCompatLogger.info("Replaced new AccessibilityEvent(type) in $original")
    }
}

// android.car exists on Android Automotive OS only; DiLink 3 is Android 10 without it. Maps creates its
// Car objects through Car.createCar and checks the automotive feature on most paths, but not all: the car
// account menu builds car-ui's UX restriction helper, which calls Car.createCar directly. Every
// Car.createCar call goes to a generated ApiCompat.createCar with the same parameters, which calls the
// real method when android.car exists and otherwise returns null (no car service) and logs the caller.
internal fun BytecodePatchContext.guardCarCreation() {
    val sites = mutableListOf<Pair<Method, Int>>()
    val overloads = linkedMapOf<String, MethodReference>()
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            method.implementation?.instructions?.forEachIndexed { index, instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                if (reference.definingClass != CAR_CLASS || reference.name != "createCar") return@forEachIndexed
                if (instruction.opcode !in staticInvokeOpcodes || reference.returnType != CAR_CLASS) {
                    throw PatchException("Unexpected Car.createCar call in $method at $index")
                }
                sites += method to index
                overloads.putIfAbsent(reference.key(), reference)
            }
        }
    }
    if (sites.isEmpty()) throw PatchException("No Car.createCar calls in Maps code")
    requireApiCompatMethods(listOf(canCreateCarReference))

    val compatClass = mutableClassDefBy(API_COMPAT_CLASS)
    val bridges = overloads.mapValues { (_, car) ->
        compatClass.addGuardedCall("createCar", canCreateCarReference, "invoke-static", car, car.parameters())
    }
    sites.groupBy({ it.first }, { it.second }).forEach { (original, indices) ->
        val method = mutableMethodOf(original)
        indices.forEach { index ->
            val call = method.implementation!!.instructions[index]
            val car = ((call as ReferenceInstruction).reference as MethodReference).key()
            method.replaceInstruction(index, staticCall(call, bridges.getValue(car)))
        }
        apiCompatLogger.info("Guarded Car.createCar in $original at $indices")
    }
    apiCompatLogger.info("Guarded ${sites.size} Car.createCar calls (${overloads.size} overloads)")
}

private fun MethodReference.parameters() = parameterTypes.map { it.toString() }

// Adds the static ApiCompat method [name], which takes [parameters], the registers of a call of [member] (a receiver
// first), and makes that call when [check] answers true. Otherwise it returns null.
private fun MutableClass.addGuardedCall(
    name: String, check: MethodReference, invoke: String, member: MethodReference, parameters: List<String>,
): MethodReference {
    val parameterRegisters = parameters.sumOf { if (it == "J" || it == "D") 2 else 1 }
    methods.add(
        ImmutableMethod(
            type,
            name,
            parameters.map { ImmutableMethodParameter(it, null, null) },
            member.returnType,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(parameterRegisters + 1),
        ).toMutable().apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, ${check.key()}
                    move-result v0
                    if-eqz v0, :unavailable
                    $invoke/range { p0 .. p${parameterRegisters - 1} }, ${member.key()}
                    move-result-object v0
                    return-object v0
                    :unavailable
                    const/4 v0, 0x0
                    return-object v0
                """.trimIndent(),
            )
        },
    )
    return ImmutableMethodReference(API_COMPAT_CLASS, name, parameters, member.returnType)
}

// The car's power manager and its power policies are for apps from Android 12. Before, the car keeps the manager for
// itself (SecurityException, "requires android.car.permission.CAR_POWER") and has no policies. Maps 26.10 checked the
// version; R8 dropped that, so Maps crashed at each start on DiLink 5 with Android 11 (Sealion 7, issue #43). DiLink 3 has
// no android.car and never gets there.
// - Both Car.getCarManager("power") calls go to a generated ApiCompat.getCarPowerManager, which returns null before
//   Android 12. Maps puts the result in an Optional, and all its users do without.
// - One of them (hai.run in 26.11.300005.E, which listens for the screen too) makes its policy filter before it checks the
//   manager. It now checks first, and without a manager goes where its own check leads.
internal fun BytecodePatchContext.guardCarPower() {
    fun Instruction.makesFilter() =
        opcode == Opcode.NEW_INSTANCE && (this as ReferenceInstruction).reference.toString() == CAR_POWER_FILTER
    val getManager = getCarManagerReference.key()
    val calls = mapsMethodsWhere { memberKey(it) == getManager }.flatMap { method ->
        val code = method.implementation!!.instructions.toList()
        code.indices.filter { index ->
            memberKey(code[index]) == getManager && code.getOrNull(index - 1)?.let { stringReferenceOf(it)?.string } == CAR_POWER_SERVICE
        }.map { method to it }
    }
    if (calls.size != 2 || calls.map { it.first }.distinct().size != 2) {
        throw PatchException("Expected two calls for the car's power manager, found ${calls.joinToString { "${it.first} at ${it.second}" }}")
    }
    val filters = mapsMethodsWhere { it.makesFilter() }
    if (filters.size != 2) throw PatchException("Expected two users of power policies, found ${filters.joinToString()}")
    val listener = filters.filter { method ->
        method.implementation!!.instructions.any { it.fieldReference()?.type == CAR_POWER_MANAGER }
    }.onlyOne("power policy listener with a manager of its own")

    requireApiCompatMethods(listOf(canAskCarPowerReference))
    val bridge = mutableClassDefBy(API_COMPAT_CLASS).addGuardedCall(
        "getCarPowerManager", canAskCarPowerReference, "invoke-virtual", getCarManagerReference,
        listOf(CAR_CLASS) + getCarManagerReference.parameters(),
    )
    calls.forEach { (original, index) ->
        val method = mutableMethodOf(original)
        method.replaceInstruction(index, staticCall(method.implementation!!.instructions[index], bridge))
        apiCompatLogger.info("Guarded the car's power manager in $original at $index")
    }

    val method = mutableMethodOf(listener)
    val code = method.implementation!!.instructions
    val creation = code.indexOfFirst { it.makesFilter() }
    val read = code.indexOfFirst { it.fieldReference()?.type == CAR_POWER_MANAGER }
    val check = code.getOrNull(read + 1)
    val filter = (code[creation] as OneRegisterInstruction).registerA
    if (code[read].opcode != Opcode.IGET_OBJECT || check?.opcode != Opcode.IF_EQZ || read < creation ||
        (check as OneRegisterInstruction).registerA != (code[read] as TwoRegisterInstruction).registerA ||
        (check as BuilderOffsetInstruction).target.location.index <= read || code.hasLabelIn(creation..read + 1)
    ) {
        throw PatchException("Unexpected power policy listener $listener: filter at $creation, manager at $read")
    }
    method.addInstructionsWithLabels(
        creation,
        """
            iget-object v$filter, v${(code[read] as TwoRegisterInstruction).registerB}, ${memberKey(code[read])}
            if-eqz v$filter, :no_manager
        """.trimIndent(),
        ExternalLabel("no_manager", code[check.target.location.index]),
    )
    apiCompatLogger.info("Power policy listener $listener: no filter without the car's power manager")
}

private fun Instruction.fieldReference() = (this as? ReferenceInstruction)?.reference as? FieldReference

// Maps' Application onCreate (EmbeddedBaseGoogleMapsApplication) disables the receivers of its main
// process and calls System.exit(0) when that process runs as user 0 on a device with the automotive
// feature: Android Automotive runs apps in a user of their own and keeps user 0 for the system. DiLink
// runs every app as user 0, and DiLink 5 on the Sealion 7 (Android 11) declares the feature, so Maps
// exited at each start and Android started it again (issue #3). DiLink 3 lacks the feature and never
// gets there. The feature check in front of the exit goes to ApiCompat.exitsAsSystemUser, which answers
// false, so the receivers stay enabled and Maps starts as it does on DiLink 3.
private const val SYSTEM_USER_MESSAGE = "Receivers must only be disabled for the system user."
private const val AAE_MESSAGE = "Receivers must only be disabled on AAE devices."
private const val SYSTEM_EXIT = "Ljava/lang/System;->exit(I)V"
private const val DISABLE_COMPONENT =
    "Landroid/content/pm/PackageManager;->setComponentEnabledSetting(Landroid/content/ComponentName;II)V"
private const val HAS_SYSTEM_FEATURE = "Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z"
private const val AUTOMOTIVE_FEATURE_NAME = "android.hardware.type.automotive"
private val exitsAsSystemUserReference =
    ImmutableMethodReference(API_COMPAT_CLASS, "exitsAsSystemUser", listOf("Landroid/content/Context;"), "Z")

internal fun BytecodePatchContext.skipSystemUserExit() {
    val method = findHierarchyHook(APPLICATION_CLASS, "Maps application onCreate") {
        it.name == "onCreate" && it.returnType == "V" && it.parameterTypes.isEmpty()
    }
    val code = method.implementation!!.instructions
    fun indicesOf(predicate: (Instruction) -> Boolean) = code.indices.filter { predicate(code[it]) }
    val systemUser = indicesOf { stringReferenceOf(it)?.string == SYSTEM_USER_MESSAGE }
    val aae = indicesOf { stringReferenceOf(it)?.string == AAE_MESSAGE }
    val disables = indicesOf { memberKey(it) == DISABLE_COMPONENT }
    val exits = indicesOf { memberKey(it) == SYSTEM_EXIT }
    if (systemUser.size != 1 || aae.size != 1 || disables.size != 1 || exits.size != 1 ||
        systemUser[0] > aae[0] || aae[0] > disables[0] || disables[0] > exits[0]
    ) {
        throw PatchException(
            "Unexpected system-user exit in $method: messages at $systemUser and $aae, " +
                "setComponentEnabledSetting at $disables, System.exit at $exits",
        )
    }
    // Maps calls the feature check twice: as the exit's condition, before the first message, and for
    // the second message, between the two.
    val checks = indicesOf { instruction ->
        instruction.opcode in staticInvokeOpcodes &&
            ((instruction as ReferenceInstruction).reference as? MethodReference)?.let(::isAutomotiveFeatureCheck) == true
    }
    if (checks.size != 2 || checks[0] > systemUser[0] || checks[1] !in systemUser[0]..aae[0]) {
        throw PatchException("Unexpected automotive feature checks in $method at $checks")
    }
    // The condition's result decides at once whether the exit block runs.
    val condition = checks[0]
    val result = code.getOrNull(condition + 1)
    val branch = code.getOrNull(condition + 2)
    if (result !is OneRegisterInstruction || result.opcode != Opcode.MOVE_RESULT ||
        branch !is BuilderOffsetInstruction || branch.opcode != Opcode.IF_EQZ ||
        (branch as OneRegisterInstruction).registerA != result.registerA || branch.target.location.index <= exits[0]
    ) {
        throw PatchException("Unexpected system-user exit condition in $method at $condition")
    }
    requireApiCompatMethods(listOf(exitsAsSystemUserReference))
    method.replaceInstruction(condition, staticCall(code[condition], exitsAsSystemUserReference))
    apiCompatLogger.info("System-user exit in $method: the feature check at $condition goes to ApiCompat.exitsAsSystemUser")
}

// A static Maps method (Context)Z that reads the automotive feature and nothing else of PackageManager.
private fun BytecodePatchContext.isAutomotiveFeatureCheck(reference: MethodReference): Boolean {
    if (!isMapsCode(reference.definingClass) || reference.returnType != "Z" ||
        reference.parameterTypes.map { it.toString() } != listOf("Landroid/content/Context;")
    ) {
        return false
    }
    val callee = classDefByOrNull(reference.definingClass)?.methods?.singleOrNull {
        it.name == reference.name && it.returnType == reference.returnType && it.parameterTypes == reference.parameterTypes
    } ?: return false
    val instructions = callee.implementation?.instructions?.toList() ?: return false
    return AccessFlags.STATIC.isSet(callee.accessFlags) &&
        instructions.count { stringReferenceOf(it)?.string == AUTOMOTIVE_FEATURE_NAME } == 1 &&
        instructions.count { memberKey(it)?.startsWith("Landroid/content/pm/PackageManager;->") == true } == 1 &&
        instructions.count { memberKey(it) == HAS_SYSTEM_FEATURE } == 1
}
