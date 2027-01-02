package app.morphe.patches.lawnchair.discover

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val HIDE_APP_HELPER_TYPE = "Lapp/morphe/extension/lawnchair/HideAppHelper;"
private const val APPEND_HIDE_APP_SIG =
    "$HIDE_APP_HELPER_TYPE->maybeAppendShortcut(Landroid/app/Activity;Lcom/android/launcher3/model/data/ItemInfo;Landroid/view/View;Ljava/util/List;)Ljava/util/List;"
private const val INSTALL_SEARCH_BAR_LONG_PRESS_SIG =
    "$HIDE_APP_HELPER_TYPE->installSearchBarLongPress(Landroid/view/View;Landroid/widget/EditText;)V"

private const val ALL_APPS_SEARCH_INPUT_TYPE = "Lapp/lawnchair/allapps/AllAppsSearchInput;"
private const val FALLBACK_SEARCH_INPUT_TYPE = "Lapp/lawnchair/allapps/FallbackSearchInputView;"

private const val HIDDEN_APPS_KEY = "hidden_apps"
private const val DATASTORE_MARKER = "preferencesDataStore"
private const val COROUTINE_RESUME_ERROR = "call to 'resume' before 'invoke' with coroutine"
private const val EMPTY_COROUTINE_CTX_STR = "EmptyCoroutineContext"

/**
 * Adds a 1-tap "Hide app" shortcut in Lawnchair 16's app drawer long-press popup that writes
 * directly to Lawnchair's Jetpack DataStore `hidden_apps` preference, and wires long-pressing
 * the empty app drawer search bar to open Lawnchair's Hidden apps screen.
 */
@Suppress("unused")
val lawnchairHideAppShortcutPatch = patch(
    name = "Hide app from app drawer",
    description = "Adds a quick 'Hide app' option when long-pressing an app in the Lawnchair 16 app drawer, and lets you long-press the empty drawer search bar to open Hidden apps.",
    default = false,
) {
    compatibleWith(
        Compatibility(packageName = "app.lawnchair", name = "Lawnchair"),
        Compatibility(packageName = "app.lawnchair.nightly", name = "Lawnchair Nightly"),
        Compatibility(packageName = "app.lawnchair.play", name = "Lawnchair"),
        Compatibility(packageName = "app.lawnchair.debug", name = "Lawnchair Debug"),
    )

    extendWith("extensions/lawnchair.mpe")

    execute {
        val bridge = resolveHiddenAppsBridge()
        wireHideAppBridges(bridge)
        hookPopupShowForIconShortcut(APPEND_HIDE_APP_SIG)
        hookSearchBarLongPress()
    }
}

private fun hookSearchBarLongPress() {
    val searchInputClassDef = classDefByOrNull(ALL_APPS_SEARCH_INPUT_TYPE)
        ?: throw PatchException("Could not find $ALL_APPS_SEARCH_INPUT_TYPE")
    val inputField = searchInputClassDef.instanceFields.firstOrNull {
        it.type == FALLBACK_SEARCH_INPUT_TYPE
    } ?: throw PatchException("Could not find FallbackSearchInputView field on $ALL_APPS_SEARCH_INPUT_TYPE")

    val mutableSearchInput = mutableClassDefBy(searchInputClassDef)
    val onFinishInflate = mutableSearchInput.methods.firstOrNull {
        it.name == "onFinishInflate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("Could not find onFinishInflate() on $ALL_APPS_SEARCH_INPUT_TYPE")

    // Insert right after `input` is assigned — same safe point used by LawnchairMicAssistantPatch,
    // before R8 reuses `p0` and before `hideSearchBar` branches.
    val insns = onFinishInflate.instructions
    val inputPutIdx = insns.indexOfFirst { insn ->
        insn.opcode == Opcode.IPUT_OBJECT &&
            ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                it.definingClass == inputField.definingClass && it.name == inputField.name
            } == true
    }
    if (inputPutIdx < 0 || inputPutIdx + 1 >= insns.size) {
        throw PatchException("Could not find input field assignment in $ALL_APPS_SEARCH_INPUT_TYPE.onFinishInflate()")
    }

    onFinishInflate.addInstructions(
        inputPutIdx + 1,
        """
            iget-object t0, p0, ${inputField.definingClass}->${inputField.name}:${inputField.type}
            invoke-static {p0, t0}, $INSTALL_SEARCH_BAR_LONG_PRESS_SIG
        """.trimIndent(),
    )
}

private data class HiddenAppsBridge(
    val prefMgrType: String,
    val getInstanceMethod: MethodReference,
    val hiddenAppsField: FieldReference,
    val prefType: String,
    val firstCachedMethod: MethodReference,
    val prefSetMethod: MethodReference,
    val continuationType: String,
    val emptyCtxType: String,
    val emptyCtxField: FieldReference,
    val suspendedField: FieldReference,
)

private fun resolveHiddenAppsBridge(): HiddenAppsBridge {
    // 1. Find PreferenceManager2.<init> -> hiddenApps field via "hidden_apps" key string.
    var prefMgrClass: ClassDef? = null
    var hiddenAppsField: FieldReference? = null
    for (cls in classDefByStrings(HIDDEN_APPS_KEY)) {
        val init = cls.methods.firstOrNull { it.name == "<init>" && it.hasStringLiteral(HIDDEN_APPS_KEY) }
            ?: continue
        val insns = init.implementation?.instructions?.toList() ?: continue
        val keyIdx = insns.indexOfFirst { it.stringLiteralOrNull() == HIDDEN_APPS_KEY }
        if (keyIdx < 0) continue
        // The `iput-object` saving the Preference<Set<String>> right after "hidden_apps" is hiddenApps.
        val putRef = (keyIdx + 1 until minOf(keyIdx + 12, insns.size)).firstNotNullOfOrNull { idx ->
            val insn = insns[idx]
            if (insn.opcode == Opcode.IPUT_OBJECT) {
                val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                if (ref != null && ref.definingClass == cls.type) ref else null
            } else {
                null
            }
        } ?: continue
        prefMgrClass = cls
        hiddenAppsField = putRef
        break
    }
    if (prefMgrClass == null || hiddenAppsField == null) {
        throw PatchException("Could not find PreferenceManager2.hiddenApps field")
    }

    // 2. Find PreferenceManager2.INSTANCE.get(Context) on companion class containing "preferencesDataStore".
    val getInstanceMethod = classDefByStrings(DATASTORE_MARKER)
        .asSequence()
        .flatMap { it.methods.asSequence() }
        .firstOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.parameterTypes == listOf("Landroid/content/Context;") &&
                m.returnType == prefMgrClass.type
        } ?: throw PatchException("Could not find PreferenceManager2.getInstance(Context)")

    // 3. Find Preference.set(Continuation, Object) and COROUTINE_SUSPENDED enum singleton.
    val prefType = hiddenAppsField.type
    val prefClass = classDefByOrNull(prefType)
        ?: throw PatchException("Could not find Preference class $prefType")
    val prefSetMethod = prefClass.methods.firstOrNull { m ->
        m.parameterTypes.size == 2 &&
            m.parameterTypes[1] == "Ljava/lang/Object;" &&
            m.returnType == "Ljava/lang/Object;" &&
            m.hasStringLiteral(COROUTINE_RESUME_ERROR)
    } ?: throw PatchException("Could not find Preference.set(Continuation, Object) on $prefType")
    val continuationType = prefSetMethod.parameterTypes[0].toString()

    val suspendedField = prefSetMethod.implementation?.instructions?.firstNotNullOfOrNull { insn ->
        if (insn.opcode != Opcode.SGET_OBJECT) return@firstNotNullOfOrNull null
        val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstNotNullOfOrNull null
        val targetClass = classDefByOrNull(ref.definingClass) ?: return@firstNotNullOfOrNull null
        val isEnum = (targetClass.accessFlags and AccessFlags.ENUM.value) != 0
        if (isEnum && ref.type == targetClass.type) ref else null
    } ?: throw PatchException("Could not find COROUTINE_SUSPENDED field in ${prefSetMethod.definingClass}.${prefSetMethod.name}")

    // 4. Find firstCached(Preference) static helper that invokes PreferenceManager2.getInstance(Context).
    val getInstanceSig = getInstanceMethod.toString()
    var firstCachedMethod: MethodReference? = null
    classDefForEach { cls ->
        if (firstCachedMethod != null) return@classDefForEach
        for (m in cls.methods) {
            if ((m.accessFlags and AccessFlags.STATIC.value) == 0) continue
            if (m.parameterTypes != listOf(prefType) || m.returnType != "Ljava/lang/Object;") continue
            val insns = m.implementation?.instructions?.toList() ?: continue
            if (insns.size > 30) continue
            val callsGetInstance = insns.any { insn ->
                insn.invokeRefOrNull() == getInstanceSig
            }
            if (callsGetInstance) {
                firstCachedMethod = m
                break
            }
        }
    }
    if (firstCachedMethod == null) {
        throw PatchException("Could not find Preference.firstCached($prefType)")
    }

    // 5. Find EmptyCoroutineContext singleton.
    var emptyCtxType: String? = null
    var emptyCtxField: FieldReference? = null
    for (cls in classDefByStrings(EMPTY_COROUTINE_CTX_STR)) {
        val hasToString = cls.methods.any { m ->
            m.name == "toString" &&
                m.parameterTypes.isEmpty() &&
                m.returnType == "Ljava/lang/String;" &&
                m.hasStringLiteral(EMPTY_COROUTINE_CTX_STR)
        }
        if (!hasToString) continue
        val instanceField = cls.staticFields.firstOrNull { it.type == cls.type } ?: continue
        emptyCtxType = cls.type
        emptyCtxField = object : FieldReference {
            override fun getDefiningClass() = cls.type
            override fun getName() = instanceField.name
            override fun getType() = instanceField.type
            override fun validateReference() {}
            override fun hashCode() = definingClass.hashCode() * 31 + name.hashCode()
            override fun equals(other: Any?) = other is FieldReference &&
                other.definingClass == definingClass && other.name == name && other.type == type
            override fun compareTo(other: FieldReference) = toString().compareTo(other.toString())
            override fun toString() = "$definingClass->$name:$type"
        }
        break
    }
    if (emptyCtxType == null || emptyCtxField == null) {
        throw PatchException("Could not find EmptyCoroutineContext singleton")
    }

    return HiddenAppsBridge(
        prefMgrType = prefMgrClass.type,
        getInstanceMethod = getInstanceMethod,
        hiddenAppsField = hiddenAppsField,
        prefType = prefType,
        firstCachedMethod = firstCachedMethod,
        prefSetMethod = prefSetMethod,
        continuationType = continuationType,
        emptyCtxType = emptyCtxType,
        emptyCtxField = emptyCtxField,
        suspendedField = suspendedField,
    )
}

private fun wireHideAppBridges(bridge: HiddenAppsBridge) {
    val helperClass = mutableClassDefBy(HIDE_APP_HELPER_TYPE)

    val getHidden = helperClass.methods.first {
        it.name == "getHiddenApps" &&
            it.parameterTypes == listOf("Landroid/content/Context;") &&
            it.returnType == "Ljava/util/Set;"
    }
    replaceMethodBody(
        helperClass,
        getHidden,
        registerCount = 2,
        smali = """
            invoke-static {p0}, ${bridge.getInstanceMethod}
            move-result-object v0
            iget-object v0, v0, ${bridge.hiddenAppsField}
            invoke-static {v0}, ${bridge.firstCachedMethod}
            move-result-object v0
            check-cast v0, Ljava/util/Set;
            return-object v0
        """.trimIndent(),
    )

    val getContClass = helperClass.methods.first {
        it.name == "getContinuationClass" && it.parameterTypes.isEmpty()
    }
    replaceMethodBody(
        helperClass,
        getContClass,
        registerCount = 1,
        smali = """
            const-class v0, ${bridge.continuationType}
            return-object v0
        """.trimIndent(),
    )

    val getEmptyCtx = helperClass.methods.first {
        it.name == "getEmptyCoroutineContext" && it.parameterTypes.isEmpty()
    }
    replaceMethodBody(
        helperClass,
        getEmptyCtx,
        registerCount = 1,
        smali = """
            sget-object v0, ${bridge.emptyCtxField}
            return-object v0
        """.trimIndent(),
    )

    val getSuspended = helperClass.methods.first {
        it.name == "getCoroutineSuspended" && it.parameterTypes.isEmpty()
    }
    replaceMethodBody(
        helperClass,
        getSuspended,
        registerCount = 1,
        smali = """
            sget-object v0, ${bridge.suspendedField}
            return-object v0
        """.trimIndent(),
    )

    val setHidden = helperClass.methods.first {
        it.name == "setHiddenApps" &&
            it.parameterTypes == listOf("Landroid/content/Context;", "Ljava/util/Set;", "Ljava/lang/Object;")
    }
    replaceMethodBody(
        helperClass,
        setHidden,
        registerCount = 5,
        smali = """
            invoke-static {p0}, ${bridge.getInstanceMethod}
            move-result-object v0
            iget-object v0, v0, ${bridge.hiddenAppsField}
            check-cast p2, ${bridge.continuationType}
            invoke-virtual {v0, p2, p1}, ${bridge.prefSetMethod}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.stringLiteralOrNull(): String? {
    if (opcode != Opcode.CONST_STRING && opcode != Opcode.CONST_STRING_JUMBO) return null
    return ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
}
