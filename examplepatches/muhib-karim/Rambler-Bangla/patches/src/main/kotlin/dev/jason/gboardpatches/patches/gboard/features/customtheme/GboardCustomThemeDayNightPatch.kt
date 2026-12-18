package dev.jason.gboardpatches.patches.gboard.features.customtheme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.isOpcode
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val TYPE_CONTEXT = "Landroid/content/Context;"
private const val TYPE_EDITOR_INFO = "Landroid/view/inputmethod/EditorInfo;"
private const val TYPE_STRING = "Ljava/lang/String;"

private const val SPEC_DYNAMIC_LIGHT = "__stock_dynamic_light__"
private const val SPEC_DYNAMIC_DARK = "__stock_dynamic_dark__"
private const val SPEC_SYSTEM_LIGHT = "__stock_system_light__"
private const val SPEC_SYSTEM_DARK = "__stock_system_dark__"

internal val gboardCustomThemeDayNightPatch = bytecodePatch(
    description = "Supports automatic Day/Night and per-app custom themes plus key-border overrides.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val classes = collectClasses(this)
        val mutableLookup: (String) -> MutableClass = { type -> mutableClassDefBy(type) }
        val themeSpecTargets = resolveThemeSpecTargetsFromClasses(classes, mutableLookup)
        val themeUtilMethod = resolveThemeUtilSupportsDarkModeMethodFromClasses(classes, mutableLookup)
        val appResetTargets = resolveAppResetTargetsFromClasses(classes, mutableLookup)
        val keyBorderMethod = resolveKeyBorderReaderMethodFromClasses(
            classes,
            themeSpecTargets.specClass.type,
            mutableLookup,
        )

        hookThemeSpecForEditor(themeSpecTargets)
        hookThemeSpecForContext(themeSpecTargets)
        hookThemeUtilSupportsDarkMode(themeUtilMethod)
        hookThemeRequestedByApp(appResetTargets)
        hookKeyBorderReader(keyBorderMethod)
    }
}

private fun collectClasses(context: BytecodePatchContext): List<ClassDef> = buildList {
    context.classDefForEach { add(it) }
}

internal data class ThemeSpecTargets(
    val specClass: ClassDef,
    val resolveForEditorMethod: MutableMethod,
    val resolveForContextMethod: MutableMethod,
    val dynamicColorMethod: Method,
    val systemAutoMethod: Method,
    val stringCtor: Method,
)

internal data class AppResetTargets(
    val onEditorChangedMethod: MutableMethod,
    val contextCallResultReg: Int,
    val insertIndex: Int,
    val resetNotificationMethod: Method,
)

internal fun resolveThemeSpecTargets(context: BytecodePatchContext): ThemeSpecTargets =
    resolveThemeSpecTargetsFromClasses(collectClasses(context)) { context.mutableClassDefBy(it) }

internal fun resolveThemeSpecTargetsFromClasses(
    classes: Iterable<ClassDef>,
    mutableClassLookup: (String) -> MutableClass,
): ThemeSpecTargets {
    val candidates = mutableListOf<Pair<ClassDef, Method>>()
    classes.forEach { cls ->
        cls.methods.forEach { method ->
            if (method.isPublicStatic() &&
                method.returnType == cls.type &&
                method.parameterTypes.map { it.toString() } == listOf(TYPE_CONTEXT, TYPE_EDITOR_INFO) &&
                method.containsAllStrings("darkMode", "lightMode")
            ) {
                candidates += cls to method
            }
        }
    }
    val (specDef, editorMethodDef) = candidates.singleOrNull()
        ?: throw PatchException(
            "FAIL-CLOSED: Expected exactly 1 ThemeSpec resolve(Context, EditorInfo) method, " +
                "found ${candidates.size}",
        )

    val mutableSpec = mutableClassLookup(specDef.type)
    val resolveForEditor = mutableSpec.methods.singleOrNull {
        it.name == editorMethodDef.name &&
            it.returnType == editorMethodDef.returnType &&
            it.parameterTypes == editorMethodDef.parameterTypes
    } ?: throw PatchException("FAIL-CLOSED: Missing mutable resolveForEditor on ${specDef.type}")

    val dynamicColorMethod = specDef.methods.singleOrNull { m ->
        m.isPublicStatic() &&
            m.returnType == specDef.type &&
            m.parameterTypes.map { it.toString() } == listOf(TYPE_CONTEXT, "Z")
    } ?: throw PatchException(
        "FAIL-CLOSED: Expected exactly 1 public static dynamicColor(Context, Z) on ${specDef.type}",
    )

    val systemAutoMethod = specDef.methods.singleOrNull { m ->
        m.isPrivateStatic() &&
            m.returnType == specDef.type &&
            m.parameterTypes.map { it.toString() } == listOf(TYPE_CONTEXT, "Z") &&
            isSystemAutoDelegate(m, specDef.type)
    } ?: throw PatchException(
        "FAIL-CLOSED: Expected exactly 1 private static systemAuto(Context, Z) on ${specDef.type}",
    )

    val contextResolverDef = specDef.methods.singleOrNull { m ->
        m.isPublicStatic() &&
            m.returnType == specDef.type &&
            m.parameterTypes.map { it.toString() } == listOf(TYPE_CONTEXT) &&
            invokesUserThemeResolver(m, specDef)
    } ?: throw PatchException(
        "FAIL-CLOSED: Expected exactly 1 ThemeSpec resolve(Context) method on ${specDef.type}",
    )

    val resolveForContext = mutableSpec.methods.singleOrNull {
        it.name == contextResolverDef.name &&
            it.returnType == contextResolverDef.returnType &&
            it.parameterTypes == contextResolverDef.parameterTypes
    } ?: throw PatchException("FAIL-CLOSED: Missing mutable resolveForContext on ${specDef.type}")

    val stringCtor = specDef.methods.singleOrNull { m ->
        m.name == "<init>" &&
            m.returnType == "V" &&
            m.parameterTypes.map { it.toString() } == listOf(TYPE_STRING)
    } ?: throw PatchException("FAIL-CLOSED: Missing <init>(String)V on ${specDef.type}")

    return ThemeSpecTargets(
        specClass = specDef,
        resolveForEditorMethod = resolveForEditor,
        resolveForContextMethod = resolveForContext,
        dynamicColorMethod = dynamicColorMethod,
        systemAutoMethod = systemAutoMethod,
        stringCtor = stringCtor,
    )
}

private fun isSystemAutoDelegate(method: Method, specType: String): Boolean {
    val insns = method.implementation?.instructions?.toList() ?: return false
    val staticCalls = insns.filter { it.opcode == Opcode.INVOKE_STATIC }
    if (staticCalls.size != 2) return false
    val hasGetString = insns.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.name == "getString"
    }
    if (hasGetString) return false
    return staticCalls.all { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null &&
            ref.definingClass == specType &&
            ref.returnType == specType &&
            ref.parameterTypes.map { it.toString() } == listOf(TYPE_CONTEXT)
    }
}

private fun invokesUserThemeResolver(method: Method, specDef: ClassDef): Boolean {
    val insns = method.implementation?.instructions?.toList() ?: return false
    return insns.any { insn ->
        if (insn.opcode != Opcode.INVOKE_STATIC) return@any false
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
        if (ref.definingClass != specDef.type ||
            ref.returnType != specDef.type ||
            ref.parameterTypes.map { it.toString() } != listOf(TYPE_CONTEXT, "Z")
        ) {
            return@any false
        }
        val target = specDef.methods.firstOrNull {
            it.name == ref.name && it.returnType == ref.returnType && it.parameterTypes == ref.parameterTypes
        } ?: return@any false
        target.isPrivateStatic() && (target.implementation?.instructions?.any { inner ->
            val innerRef = (inner as? ReferenceInstruction)?.reference as? MethodReference
            innerRef != null && innerRef.definingClass == TYPE_CONTEXT && innerRef.name == "getString"
        } == true)
    }
}

internal fun resolveThemeUtilSupportsDarkModeMethod(context: BytecodePatchContext): MutableMethod =
    resolveThemeUtilSupportsDarkModeMethodFromClasses(collectClasses(context)) {
        context.mutableClassDefBy(it)
    }

internal fun resolveThemeUtilSupportsDarkModeMethodFromClasses(
    classes: Iterable<ClassDef>,
    mutableClassLookup: (String) -> MutableClass,
): MutableMethod {
    val matches = mutableListOf<Pair<ClassDef, Method>>()
    classes.forEach { cls ->
        val hasThemeUtilTag = cls.methods.any {
            it.containsAllStrings("com/google/android/libraries/inputmethod/theme/core/ThemeUtil")
        }
        if (!hasThemeUtilTag) return@forEach
        cls.methods.forEach { m ->
            if (m.isPublicStatic() &&
                m.returnType == "Z" &&
                m.parameterTypes.map { it.toString() } == listOf(TYPE_CONTEXT) &&
                m.containsAllStrings("system_auto:", "silk:")
            ) {
                matches += cls to m
            }
        }
    }
    val (utilClass, methodDef) = matches.singleOrNull()
        ?: throw PatchException(
            "FAIL-CLOSED: Expected exactly 1 ThemeUtil dark-mode support method, " +
                "found ${matches.size}",
        )
    return mutableClassLookup(utilClass.type).methods.single {
        it.name == methodDef.name && it.returnType == methodDef.returnType && it.parameterTypes == methodDef.parameterTypes
    }
}

internal fun resolveAppResetTargets(context: BytecodePatchContext): AppResetTargets =
    resolveAppResetTargetsFromClasses(collectClasses(context)) { context.mutableClassDefBy(it) }

internal fun resolveAppResetTargetsFromClasses(
    classes: Iterable<ClassDef>,
    mutableClassLookup: (String) -> MutableClass,
): AppResetTargets {
    val listenerMatches = mutableListOf<Pair<ClassDef, Method>>()
    val resetNotifyMatches = mutableListOf<Method>()
    classes.forEach { cls ->
        cls.methods.forEach { method ->
            if (!method.isStatic() &&
                method.returnType == "V" &&
                method.parameterTypes.map { it.toString() } == listOf(TYPE_EDITOR_INFO, "Z", "Z") &&
                method.containsAllStrings("shouldSwitchDarkMode", "shouldSwitchLightMode")
            ) {
                listenerMatches += cls to method
            }
            if (method.isPublicStatic() &&
                method.returnType == "V" &&
                method.parameterTypes.isEmpty() &&
                method.containsAllStrings(
                    "ResetInputViewNotification.requestResetInputView->NotificationCenter.notify",
                )
            ) {
                resetNotifyMatches += method
            }
        }
    }
    val (listenerClass, listenerMethodDef) = listenerMatches.singleOrNull()
        ?: throw PatchException(
            "FAIL-CLOSED: Expected exactly 1 ThemeRequestedByApp listener method, " +
                "found ${listenerMatches.size}",
        )
    val resetNotificationMethod = resetNotifyMatches.singleOrNull()
        ?: throw PatchException(
            "FAIL-CLOSED: Expected exactly 1 ResetInputViewNotification helper, " +
                "found ${resetNotifyMatches.size}",
        )

    val mutableMethod = mutableClassLookup(listenerClass.type).methods.single {
        it.name == listenerMethodDef.name &&
            it.returnType == listenerMethodDef.returnType &&
            it.parameterTypes == listenerMethodDef.parameterTypes
    }
    val insns = mutableMethod.implementation?.instructions?.toList()
        ?: throw PatchException("FAIL-CLOSED: Missing implementation on ${mutableMethod.definingClass}->${mutableMethod.name}")

    val ctxHits = mutableListOf<Pair<Int, Int>>()
    for (idx in 0 until insns.size - 1) {
        val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (insns[idx].isOpcode("INVOKE_VIRTUAL") &&
            ref.returnType == TYPE_CONTEXT &&
            ref.parameterTypes.isEmpty() &&
            insns[idx + 1].isOpcode("MOVE_RESULT_OBJECT")
        ) {
            val reg = (insns[idx + 1] as OneRegisterInstruction).registerA
            ctxHits += idx + 2 to reg
        }
    }
    val (insertIndex, ctxReg) = ctxHits.singleOrNull()
        ?: throw PatchException(
            "FAIL-CLOSED: Expected exactly 1 Context acquisition in " +
                "${mutableMethod.definingClass}->${mutableMethod.name}, found ${ctxHits.size}",
        )

    return AppResetTargets(
        onEditorChangedMethod = mutableMethod,
        contextCallResultReg = ctxReg,
        insertIndex = insertIndex,
        resetNotificationMethod = resetNotificationMethod,
    )
}

internal fun resolveKeyBorderReaderMethod(
    context: BytecodePatchContext,
    themeSpecType: String,
): MutableMethod = resolveKeyBorderReaderMethodFromClasses(
    collectClasses(context),
    themeSpecType,
) { context.mutableClassDefBy(it) }

internal fun resolveKeyBorderReaderMethodFromClasses(
    classes: Iterable<ClassDef>,
    themeSpecType: String,
    mutableClassLookup: (String) -> MutableClass,
): MutableMethod {
    val builderClasses = mutableListOf<ClassDef>()
    classes.forEach { cls ->
        if (cls.methods.any {
                it.containsAllStrings(
                    "com/google/android/apps/inputmethod/libs/keyboard/StyledKeyboardThemeBuilder",
                )
            }
        ) {
            builderClasses += cls
        }
    }
    val builderClass = builderClasses.singleOrNull()
        ?: throw PatchException(
            "FAIL-CLOSED: Expected exactly 1 StyledKeyboardThemeBuilder class, found ${builderClasses.size}",
        )
    val ctor = builderClass.methods.singleOrNull { m ->
        m.name == "<init>" &&
            m.parameterTypes.size == 4 &&
            m.parameterTypes[0].toString() == TYPE_CONTEXT &&
            m.parameterTypes[1].toString() == themeSpecType &&
            m.parameterTypes[2].toString() == "I"
    } ?: throw PatchException(
        "FAIL-CLOSED: Expected 4-arg <init>(Context, $themeSpecType, I, ...) on ${builderClass.type}",
    )

    val insns = ctor.implementation?.instructions?.toList()
        ?: throw PatchException("FAIL-CLOSED: Missing <init> instructions on ${builderClass.type}")
    val matches = mutableListOf<MethodReference>()
    for (idx in 0 until insns.size - 2) {
        val first = insns[idx]
        val second = insns[idx + 1]
        val third = insns[idx + 2]
        if (!first.isOpcode("INVOKE_STATIC") ||
            !second.isOpcode("MOVE_RESULT") ||
            !third.isOpcode("INVOKE_STATIC")
        ) {
            continue
        }
        val ref1 = (first as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        val ref2 = (third as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (ref1.returnType == "Z" &&
            ref1.parameterTypes.map { it.toString() } == listOf(TYPE_CONTEXT) &&
            ref2.returnType == "Z" &&
            ref2.parameterTypes.size == 2 &&
            ref2.parameterTypes[1].toString() == "Z"
        ) {
            matches += ref1
        }
    }
    val targetRef = matches.singleOrNull()
        ?: throw PatchException(
            "FAIL-CLOSED: Expected exactly 1 key-border reader call in ${builderClass.type}.<init>, " +
                "found ${matches.size}",
        )

    val mutableOwner = mutableClassLookup(targetRef.definingClass)
    return mutableOwner.methods.singleOrNull {
        it.name == targetRef.name &&
            it.returnType == targetRef.returnType &&
            it.parameterTypes.map { p -> p.toString() } == targetRef.parameterTypes.map { p -> p.toString() }
    } ?: throw PatchException("FAIL-CLOSED: Missing mutable key-border method $targetRef")
}

internal fun hookThemeSpecForEditor(targets: ThemeSpecTargets) {
    val method = targets.resolveForEditorMethod
    val impl = method.implementation
        ?: throw PatchException("FAIL-CLOSED: Missing impl on ${method.definingClass}->${method.name}")
    val abi = RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_RESOLVE_SPEC)
    if (impl.instructions.any { it.isMethodReference(abi.reference) }) return
    if (impl.registerCount < 4) {
        throw PatchException("FAIL-CLOSED: Expected >=4 registers in resolveForEditor, got ${impl.registerCount}")
    }
    method.addInstructions(0, "nop")
    val continuation = impl.instructions[0]
    method.addInstructionsWithLabels(
        0,
        """
            ${RuntimeCallEmitter.invoke(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_RESOLVE_SPEC, "p0, p1")}
            move-result-object v0
            if-eqz v0, :day_night_stock
            const-string v1, "$SPEC_DYNAMIC_LIGHT"
            invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :dn_not_dyn_light
            const/4 v1, 0x0
            invoke-static {p0, v1}, ${targets.dynamicColorMethod.toSmaliRef()}
            move-result-object v0
            return-object v0
            :dn_not_dyn_light
            const-string v1, "$SPEC_DYNAMIC_DARK"
            invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :dn_not_dyn_dark
            const/4 v1, 0x1
            invoke-static {p0, v1}, ${targets.dynamicColorMethod.toSmaliRef()}
            move-result-object v0
            return-object v0
            :dn_not_dyn_dark
            const-string v1, "$SPEC_SYSTEM_LIGHT"
            invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :dn_not_sys_light
            const/4 v1, 0x0
            invoke-static {p0, v1}, ${targets.systemAutoMethod.toSmaliRef()}
            move-result-object v0
            return-object v0
            :dn_not_sys_light
            const-string v1, "$SPEC_SYSTEM_DARK"
            invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :dn_custom_spec
            const/4 v1, 0x1
            invoke-static {p0, v1}, ${targets.systemAutoMethod.toSmaliRef()}
            move-result-object v0
            return-object v0
            :dn_custom_spec
            new-instance v1, ${targets.specClass.type}
            invoke-direct {v1, v0}, ${targets.stringCtor.toSmaliRef()}
            return-object v1
        """.trimIndent(),
        ExternalLabel("day_night_stock", continuation),
    )
}

internal fun hookThemeSpecForContext(targets: ThemeSpecTargets) {
    val method = targets.resolveForContextMethod
    val impl = method.implementation
        ?: throw PatchException("FAIL-CLOSED: Missing impl on ${method.definingClass}->${method.name}")
    val abi = RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_IS_ACTIVE)
    if (impl.instructions.any { it.isMethodReference(abi.reference) }) return
    if (impl.registerCount < 2) {
        throw PatchException("FAIL-CLOSED: Expected >=2 registers in resolveForContext, got ${impl.registerCount}")
    }
    method.addInstructions(0, "nop")
    val continuation = impl.instructions[0]
    method.addInstructionsWithLabels(
        0,
        """
            ${RuntimeCallEmitter.invoke(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_IS_ACTIVE, "p0")}
            move-result v0
            if-eqz v0, :day_night_ctx_stock
            const/4 v0, 0x0
            invoke-static {p0, v0}, ${targets.resolveForEditorMethod.toSmaliRef()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
        ExternalLabel("day_night_ctx_stock", continuation),
    )
}

internal fun hookThemeUtilSupportsDarkMode(method: MutableMethod) {
    val impl = method.implementation
        ?: throw PatchException("FAIL-CLOSED: Missing impl on ${method.definingClass}->${method.name}")
    val abi = RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_IS_ACTIVE)
    if (impl.instructions.any { it.isMethodReference(abi.reference) }) return
    if (impl.registerCount < 2) {
        throw PatchException("FAIL-CLOSED: Expected >=2 registers in ThemeUtil, got ${impl.registerCount}")
    }
    method.addInstructions(0, "nop")
    val continuation = impl.instructions[0]
    method.addInstructionsWithLabels(
        0,
        """
            ${RuntimeCallEmitter.invoke(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_IS_ACTIVE, "p0")}
            move-result v0
            if-eqz v0, :day_night_util_stock
            const/4 v0, 0x1
            return v0
        """.trimIndent(),
        ExternalLabel("day_night_util_stock", continuation),
    )
}

internal fun hookThemeRequestedByApp(targets: AppResetTargets) {
    val method = targets.onEditorChangedMethod
    val impl = method.implementation
        ?: throw PatchException("FAIL-CLOSED: Missing impl on ${method.definingClass}->${method.name}")
    val abi = RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_SHOULD_RESET)
    if (impl.instructions.any { it.isMethodReference(abi.reference) }) return

    val localCount = impl.registerCount - 4 // receiver + (EditorInfo, Z, Z)
    val p1Reg = localCount + 1
    if (localCount < 2 || targets.contextCallResultReg >= 16 || p1Reg >= 16) {
        throw PatchException(
            "FAIL-CLOSED: Register bounds mismatch in ${method.definingClass}->${method.name}: " +
                "locals=$localCount ctxReg=${targets.contextCallResultReg} p1Reg=$p1Reg",
        )
    }
    val vCtx = "v${targets.contextCallResultReg}"
    val vScratch = "v${if (targets.contextCallResultReg == 0) 1 else 0}"

    method.addInstructions(targets.insertIndex, "nop")
    val continuation = impl.instructions[targets.insertIndex]
    method.addInstructionsWithLabels(
        targets.insertIndex,
        """
            ${RuntimeCallEmitter.invoke(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_SHOULD_RESET, "$vCtx, p1")}
            move-result $vScratch
            if-ltz $vScratch, :day_night_pit_stock
            if-eqz $vScratch, :day_night_pit_noop
            invoke-static {}, ${targets.resetNotificationMethod.toSmaliRef()}
            :day_night_pit_noop
            return-void
        """.trimIndent(),
        ExternalLabel("day_night_pit_stock", continuation),
    )
}

internal fun hookKeyBorderReader(method: MutableMethod) {
    val impl = method.implementation
        ?: throw PatchException("FAIL-CLOSED: Missing impl on ${method.definingClass}->${method.name}")
    val abi = RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_RESOLVE_KEY_BORDER)
    if (impl.instructions.any { it.isMethodReference(abi.reference) }) return
    if (impl.registerCount < 2) {
        throw PatchException("FAIL-CLOSED: Expected >=2 registers in keyBorderReader, got ${impl.registerCount}")
    }
    method.addInstructions(0, "nop")
    val continuation = impl.instructions[0]
    method.addInstructionsWithLabels(
        0,
        """
            ${RuntimeCallEmitter.invoke(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_RESOLVE_KEY_BORDER, "p0")}
            move-result v0
            if-ltz v0, :day_night_border_stock
            if-eqz v0, :day_night_border_false
            const/4 v0, 0x1
            return v0
            :day_night_border_false
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
        ExternalLabel("day_night_border_stock", continuation),
    )
}

private fun Method.isStatic(): Boolean = (accessFlags and AccessFlags.STATIC.value) != 0

private fun Method.isPublicStatic(): Boolean =
    (accessFlags and (AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)) ==
        (AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

private fun Method.isPrivateStatic(): Boolean =
    (accessFlags and (AccessFlags.PRIVATE.value or AccessFlags.STATIC.value)) ==
        (AccessFlags.PRIVATE.value or AccessFlags.STATIC.value)

private fun Method.containsAllStrings(vararg tokens: String): Boolean {
    val insns = implementation?.instructions ?: return false
    val strings = insns.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        .toSet()
    return tokens.all { it in strings }
}

private fun Method.toSmaliRef(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
