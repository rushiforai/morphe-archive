package dev.jason.gboardpatches.patches.gboard.features.customtheme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.*
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.*
import com.android.tools.smali.dexlib2.iface.*
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val TYPE_CONTEXT = "Landroid/content/Context;"
private const val TYPE_EDITOR_INFO = "Landroid/view/inputmethod/EditorInfo;"

internal val gboardCustomThemeDayNightPatch = bytecodePatch(description = "Supports automatic Day/Night and per-app custom themes plus key-border overrides.") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        val classes = collectClasses(this); val lookup: (String) -> MutableClass = ::mutableClassDefBy
        val specTargets = resolveThemeSpecTargetsFromClasses(classes, lookup)
        hookThemeSpecForEditor(specTargets); hookThemeSpecForContext(specTargets)
        hookThemeUtilSupportsDarkMode(resolveThemeUtilSupportsDarkModeMethodFromClasses(classes, lookup))
        hookThemeRequestedByApp(resolveAppResetTargetsFromClasses(classes, lookup))
        hookKeyBorderReader(resolveKeyBorderReaderMethodFromClasses(classes, specTargets.specClass.type, lookup))
        hookThemeListingCurrentSpec(resolveThemeItemSpecCurrentMethodFromClasses(classes, lookup))
    }
}

private fun collectClasses(context: BytecodePatchContext) = buildList { context.classDefForEach { add(it) } }

internal data class ThemeSpecTargets(
    val specClass: ClassDef, val resolveForEditorMethod: MutableMethod, val resolveForContextMethod: MutableMethod,
    val dynamicColorMethod: Method, val systemAutoMethod: Method, val stringCtor: Method,
)

internal data class AppResetTargets(
    val onEditorChangedMethod: MutableMethod, val contextCallResultReg: Int, val insertIndex: Int, val resetNotificationMethod: Method,
)

internal fun resolveThemeSpecTargets(context: BytecodePatchContext) = resolveThemeSpecTargetsFromClasses(collectClasses(context), context::mutableClassDefBy)

internal fun resolveThemeSpecTargetsFromClasses(classes: Iterable<ClassDef>, mutableClassLookup: (String) -> MutableClass): ThemeSpecTargets {
    val candidates = classes.flatMap { cls ->
        cls.methods.filter { m -> m.isPublicStatic() && m.returnType == cls.type && m.params() == listOf(TYPE_CONTEXT, TYPE_EDITOR_INFO) && m.containsAllStrings("darkMode", "lightMode") }.map { cls to it }
    }
    val (specDef, editorDef) = candidates.singleOrNull() ?: fail("Expected exactly 1 ThemeSpec resolve(Context, EditorInfo) method, found ${candidates.size}")
    val mSpec = mutableClassLookup(specDef.type)
    fun Method.asMutable(label: String) = mSpec.methods.singleOrNull { it.name == name && it.returnType == returnType && it.parameterTypes == parameterTypes }
        ?: fail("Missing mutable $label on ${specDef.type}")
    val dynamicColor = specDef.methods.singleOrNull { it.isPublicStatic() && it.returnType == specDef.type && it.params() == listOf(TYPE_CONTEXT, "Z") }
        ?: fail("Expected exactly 1 public static dynamicColor(Context, Z) on ${specDef.type}")
    val systemAuto = specDef.methods.singleOrNull { it.isPrivateStatic() && it.returnType == specDef.type && it.params() == listOf(TYPE_CONTEXT, "Z") && isSystemAutoDelegate(it, specDef.type) }
        ?: fail("Expected exactly 1 private static systemAuto(Context, Z) on ${specDef.type}")
    val ctxDef = specDef.methods.singleOrNull { it.isPublicStatic() && it.returnType == specDef.type && it.params() == listOf(TYPE_CONTEXT) && invokesUserThemeResolver(it, specDef) }
        ?: fail("Expected exactly 1 ThemeSpec resolve(Context) method on ${specDef.type}")
    val stringCtor = specDef.methods.singleOrNull { it.name == "<init>" && it.returnType == "V" && it.params() == listOf("Ljava/lang/String;") }
        ?: fail("Missing <init>(String)V on ${specDef.type}")
    return ThemeSpecTargets(specDef, editorDef.asMutable("resolveForEditor"), ctxDef.asMutable("resolveForContext"), dynamicColor, systemAuto, stringCtor)
}

private fun isSystemAutoDelegate(method: Method, specType: String): Boolean {
    val insns = method.implementation?.instructions?.toList() ?: return false
    val staticCalls = insns.filter { it.opcode == Opcode.INVOKE_STATIC }
    return staticCalls.size == 2 && insns.none { it.methodRef()?.name == "getString" } && staticCalls.all { insn ->
        insn.methodRef()?.let { it.definingClass == specType && it.returnType == specType && it.parameterTypes.map { p -> p.toString() } == listOf(TYPE_CONTEXT) } == true
    }
}

private fun invokesUserThemeResolver(method: Method, specDef: ClassDef): Boolean = (method.implementation?.instructions ?: emptyList()).any { insn ->
    val r = insn.takeIf { it.opcode == Opcode.INVOKE_STATIC }?.methodRef() ?: return@any false
    if (r.definingClass != specDef.type || r.returnType != specDef.type || r.parameterTypes.map { it.toString() } != listOf(TYPE_CONTEXT, "Z")) return@any false
    val target = specDef.methods.firstOrNull { it.name == r.name && it.returnType == r.returnType && it.parameterTypes == r.parameterTypes } ?: return@any false
    target.isPrivateStatic() && (target.implementation?.instructions ?: emptyList()).any { it.methodRef()?.let { m -> m.definingClass == TYPE_CONTEXT && m.name == "getString" } == true }
}

internal fun resolveThemeUtilSupportsDarkModeMethod(context: BytecodePatchContext) =
    resolveThemeUtilSupportsDarkModeMethodFromClasses(collectClasses(context), context::mutableClassDefBy)

internal fun resolveThemeUtilSupportsDarkModeMethodFromClasses(classes: Iterable<ClassDef>, mutableClassLookup: (String) -> MutableClass): MutableMethod {
    val matches = classes.filter { cls -> cls.methods.any { it.containsAllStrings("com/google/android/libraries/inputmethod/theme/core/ThemeUtil") } }.flatMap { cls ->
        cls.methods.filter { m -> m.isPublicStatic() && m.returnType == "Z" && m.params() == listOf(TYPE_CONTEXT) && m.containsAllStrings("system_auto:", "silk:") }.map { cls to it }
    }
    val (cls, mDef) = matches.singleOrNull() ?: fail("Expected exactly 1 ThemeUtil dark-mode support method, found ${matches.size}")
    return mutableClassLookup(cls.type).methods.single { it.name == mDef.name && it.returnType == mDef.returnType && it.parameterTypes == mDef.parameterTypes }
}

internal fun resolveAppResetTargets(context: BytecodePatchContext) = resolveAppResetTargetsFromClasses(collectClasses(context), context::mutableClassDefBy)

internal fun resolveAppResetTargetsFromClasses(classes: Iterable<ClassDef>, mutableClassLookup: (String) -> MutableClass): AppResetTargets {
    val listeners = mutableListOf<Pair<ClassDef, Method>>(); val notifies = mutableListOf<Method>()
    classes.forEach { cls ->
        cls.methods.forEach { m ->
            if ((m.accessFlags and AccessFlags.STATIC.value) == 0 && m.returnType == "V" && m.params() == listOf(TYPE_EDITOR_INFO, "Z", "Z") &&
                m.containsAllStrings("shouldSwitchDarkMode", "shouldSwitchLightMode")) listeners += cls to m
            if (m.isPublicStatic() && m.returnType == "V" && m.parameterTypes.isEmpty() &&
                m.containsAllStrings("ResetInputViewNotification.requestResetInputView->NotificationCenter.notify")) notifies += m
        }
    }
    val (lCls, lDef) = listeners.singleOrNull() ?: fail("Expected exactly 1 ThemeRequestedByApp listener method, found ${listeners.size}")
    val notify = notifies.singleOrNull() ?: fail("Expected exactly 1 ResetInputViewNotification helper, found ${notifies.size}")
    val mMethod = mutableClassLookup(lCls.type).methods.single { it.name == lDef.name && it.returnType == lDef.returnType && it.parameterTypes == lDef.parameterTypes }
    val insns = mMethod.implementation?.instructions?.toList() ?: fail("Missing implementation on ${mMethod.definingClass}->${mMethod.name}")
    val hits = (0 until insns.size - 1).mapNotNull { i ->
        val r = insns[i].methodRef() ?: return@mapNotNull null
        if (insns[i].isOpcode("INVOKE_VIRTUAL") && r.returnType == TYPE_CONTEXT && r.parameterTypes.isEmpty() && insns[i + 1].isOpcode("MOVE_RESULT_OBJECT")) {
            (i + 2) to (insns[i + 1] as OneRegisterInstruction).registerA
        } else null
    }
    val (insertIdx, ctxReg) = hits.singleOrNull() ?: fail("Expected exactly 1 Context acquisition in ${mMethod.definingClass}->${mMethod.name}, found ${hits.size}")
    return AppResetTargets(mMethod, ctxReg, insertIdx, notify)
}

internal fun resolveKeyBorderReaderMethod(context: BytecodePatchContext, themeSpecType: String) =
    resolveKeyBorderReaderMethodFromClasses(collectClasses(context), themeSpecType, context::mutableClassDefBy)

internal fun resolveThemeItemSpecCurrentMethodFromClasses(classes: Iterable<ClassDef>, mutableClassLookup: (String) -> MutableClass): MutableMethod {
    val holders = classes.filter { cls -> cls.methods.any { it.containsAllStrings("files:user_theme_", "files:downloaded_theme_") } }
    val matches = holders.flatMap { cls ->
        cls.methods.filter { m ->
            m.isPublicStatic() && m.returnType == cls.type && m.params() == listOf(TYPE_CONTEXT) &&
                (m.implementation?.instructions ?: emptyList()).any { insn ->
                    insn.methodRef()?.let { r -> r.definingClass == "Landroid/text/TextUtils;" && r.name == "isEmpty" } == true
                }
        }.map { cls to it }
    }
    val (specClass, method) = matches.singleOrNull() ?: fail("Expected exactly 1 ThemeItemSpec current-theme resolver, found ${matches.size}")
    return mutableClassLookup(specClass.type).methods.single { it.name == method.name && it.returnType == method.returnType && it.parameterTypes == method.parameterTypes }
}

internal fun hookThemeListingCurrentSpec(method: MutableMethod) =
    method.injectGuarded(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_PICKER_ITEM, 2, "day_night_picker_stock", labelErr = "ThemeItemSpec.current") {
        "${RuntimeCallEmitter.invoke(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_PICKER_ITEM, "p0")}\nmove-result-object v0\nif-eqz v0, :day_night_picker_stock\ncheck-cast v0, ${method.returnType}\nreturn-object v0"
    }

internal fun resolveKeyBorderReaderMethodFromClasses(classes: Iterable<ClassDef>, themeSpecType: String, mutableClassLookup: (String) -> MutableClass): MutableMethod {
    val builderCls = classes.filter { c -> c.methods.any { it.containsAllStrings("com/google/android/apps/inputmethod/libs/keyboard/StyledKeyboardThemeBuilder") } }
        .let { it.singleOrNull() ?: fail("Expected exactly 1 StyledKeyboardThemeBuilder class, found ${it.size}") }
    val ctor = builderCls.methods.singleOrNull { m ->
        m.name == "<init>" && m.parameterTypes.size == 4 && m.parameterTypes[0].toString() == TYPE_CONTEXT &&
            m.parameterTypes[1].toString() == themeSpecType && m.parameterTypes[2].toString() == "I"
    } ?: fail("Expected 4-arg <init>(Context, $themeSpecType, I, ...) on ${builderCls.type}")
    val insns = ctor.implementation?.instructions?.toList() ?: fail("Missing <init> instructions on ${builderCls.type}")
    val matches = (0 until insns.size - 2).mapNotNull { i ->
        if (!insns[i].isOpcode("INVOKE_STATIC") || !insns[i + 1].isOpcode("MOVE_RESULT") || !insns[i + 2].isOpcode("INVOKE_STATIC")) return@mapNotNull null
        val r1 = insns[i].methodRef() ?: return@mapNotNull null; val r2 = insns[i + 2].methodRef() ?: return@mapNotNull null
        r1.takeIf { r1.returnType == "Z" && r1.parameterTypes.map { it.toString() } == listOf(TYPE_CONTEXT) && r2.returnType == "Z" && r2.parameterTypes.size == 2 && r2.parameterTypes[1].toString() == "Z" }
    }
    val ref = matches.singleOrNull() ?: fail("Expected exactly 1 key-border reader call in ${builderCls.type}.<init>, found ${matches.size}")
    return mutableClassLookup(ref.definingClass).methods.singleOrNull {
        it.name == ref.name && it.returnType == ref.returnType && it.params() == ref.parameterTypes.map { p -> p.toString() }
    } ?: fail("Missing mutable key-border method $ref")
}

private inline fun MutableMethod.injectGuarded(call: RuntimeCallId, minRegs: Int, labelName: String, index: Int = 0, labelErr: String = name, body: () -> String) {
    val impl = implementation ?: fail("Missing impl on $definingClass->$name")
    if (impl.instructions.any { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }) return
    if (impl.registerCount < minRegs) fail("Expected >=$minRegs registers in $labelErr, got ${impl.registerCount}")
    addInstructions(index, "nop")
    addInstructionsWithLabels(index, body(), ExternalLabel(labelName, impl.instructions[index]))
}

internal fun hookThemeSpecForEditor(targets: ThemeSpecTargets) =
    targets.resolveForEditorMethod.injectGuarded(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_RESOLVE_SPEC, 4, "day_night_stock", labelErr = "resolveForEditor") {
        fun caseBranch(spec: String, nextLabel: String, flag: String, m: Method) =
            "const-string v1, \"$spec\"\ninvoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z\nmove-result v1\nif-eqz v1, :$nextLabel\nconst/4 v1, $flag\ninvoke-static {p0, v1}, ${m.toSmaliRef()}\nmove-result-object v0\nreturn-object v0\n:$nextLabel"
        """
            ${RuntimeCallEmitter.invoke(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_RESOLVE_SPEC, "p0, p1")}
            move-result-object v0
            if-eqz v0, :day_night_stock
            ${caseBranch("__stock_dynamic_light__", "dn_not_dyn_light", "0x0", targets.dynamicColorMethod)}
            ${caseBranch("__stock_dynamic_dark__", "dn_not_dyn_dark", "0x1", targets.dynamicColorMethod)}
            ${caseBranch("__stock_system_light__", "dn_not_sys_light", "0x0", targets.systemAutoMethod)}
            ${caseBranch("__stock_system_dark__", "dn_custom_spec", "0x1", targets.systemAutoMethod)}
            new-instance v1, ${targets.specClass.type}
            invoke-direct {v1, v0}, ${targets.stringCtor.toSmaliRef()}
            return-object v1
        """.trimIndent()
    }

internal fun hookThemeSpecForContext(targets: ThemeSpecTargets) =
    targets.resolveForContextMethod.injectGuarded(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_IS_ACTIVE, 2, "day_night_ctx_stock", labelErr = "resolveForContext") {
        "${RuntimeCallEmitter.invoke(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_IS_ACTIVE, "p0")}\nmove-result v0\nif-eqz v0, :day_night_ctx_stock\nconst/4 v0, 0x0\ninvoke-static {p0, v0}, ${targets.resolveForEditorMethod.toSmaliRef()}\nmove-result-object v0\nreturn-object v0"
    }

internal fun hookThemeUtilSupportsDarkMode(method: MutableMethod) =
    method.injectGuarded(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_IS_ACTIVE, 2, "day_night_util_stock", labelErr = "ThemeUtil") {
        "${RuntimeCallEmitter.invoke(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_IS_ACTIVE, "p0")}\nmove-result v0\nif-eqz v0, :day_night_util_stock\nconst/4 v0, 0x1\nreturn v0"
    }

internal fun hookThemeRequestedByApp(targets: AppResetTargets) {
    val m = targets.onEditorChangedMethod; val impl = m.implementation ?: fail("Missing impl on ${m.definingClass}->${m.name}")
    if (impl.instructions.any { it.isMethodReference(RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_SHOULD_RESET).reference) }) return
    val locals = impl.registerCount - 4; val p1Reg = locals + 1
    if (locals < 2 || targets.contextCallResultReg >= 16 || p1Reg >= 16) fail("Register bounds mismatch in ${m.definingClass}->${m.name}: locals=$locals ctxReg=${targets.contextCallResultReg} p1Reg=$p1Reg")
    val vCtx = "v${targets.contextCallResultReg}"; val vScratch = "v${if (targets.contextCallResultReg == 0) 1 else 0}"
    m.injectGuarded(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_SHOULD_RESET, 0, "day_night_pit_stock", targets.insertIndex) {
        "${RuntimeCallEmitter.invoke(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_SHOULD_RESET, "$vCtx, p1")}\nmove-result $vScratch\nif-ltz $vScratch, :day_night_pit_stock\nif-eqz $vScratch, :day_night_pit_noop\ninvoke-static {}, ${targets.resetNotificationMethod.toSmaliRef()}\n:day_night_pit_noop\nreturn-void"
    }
}

internal fun hookKeyBorderReader(method: MutableMethod) =
    method.injectGuarded(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_RESOLVE_KEY_BORDER, 2, "day_night_border_stock", labelErr = "keyBorderReader") {
        "${RuntimeCallEmitter.invoke(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_RESOLVE_KEY_BORDER, "p0")}\nmove-result v0\nif-ltz v0, :day_night_border_stock\nif-eqz v0, :day_night_border_false\nconst/4 v0, 0x1\nreturn v0\n:day_night_border_false\nconst/4 v0, 0x0\nreturn v0"
    }

private fun Method.params() = parameterTypes.map { it.toString() }
private fun Method.isPublicStatic() = (accessFlags and (AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)) == (AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
private fun Method.isPrivateStatic() = (accessFlags and (AccessFlags.PRIVATE.value or AccessFlags.STATIC.value)) == (AccessFlags.PRIVATE.value or AccessFlags.STATIC.value)
private fun Method.containsAllStrings(vararg tokens: String) = (implementation?.instructions ?: emptyList()).mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.toSet().let { s -> tokens.all { it in s } }
private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Method.toSmaliRef() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
private fun fail(message: String): Nothing = throw PatchException("FAIL-CLOSED: $message")
