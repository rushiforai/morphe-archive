package app.morphe.patches.google.ui

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val NAMESPACE = "com.google.android.apps.search.assistant.mobile.user"

val geminiNativeUiPatch = bytecodePatch(
    name = "Restore Gemini controls and media UI",
    description = "Restores available model controls, drawer sections and generated media controls in Gemini.",
    default = true
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.googlequicksearchbox", hook = HookId.GEMINI_NATIVE_UI))
    extendWith(java.util.function.Supplier {
        checkNotNull(VersionHookRegistry::class.java.classLoader.getResourceAsStream("extensions/video-groups.bin"))
    })
    execute {
        val spec = VersionHookRegistry.target(HookId.GEMINI_NATIVE_UI, packageMetadata)
        val sharedPanel = bindTaskProgress()
        VersionHookRegistry.logHook(HookId.GEMINI_NATIVE_UI, "progress", if (sharedPanel) "shared monitor" else "direct controller")
        val picker = classDefBy(VIDEO_PICKER)
        restoreVideoGroups(picker, mutableClassDefBy(picker).methods, packageMetadata.versionCode,
            { classDefBy(it) }, { mutableClassDefBy(it).methods })
        val avatar = VersionHookRegistry.target(HookId.GEMINI_ACCOUNT_AVATAR, packageMetadata)
        check(classDefBy("Lcom/google/apps/tiktok/account/AccountId;").methods.any {
            it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "I"
        })
        scopeAvatarFragments(mutableClassDefBy(classDefBy(requireNotNull(avatar.className))).methods, avatar)
        val photos = mutableClassDefBy(classDefBy(avatar.value("photoMethod").substringBefore("->")))
        useAccountPhotoBackup(photos.methods, avatar, { classDefBy(it) }, { mutableClassDefBy(it).methods })
        val locale = VersionHookRegistry.target(HookId.GEMINI_PRIMARY_LOCALE, packageMetadata)
        val localeOwner = mutableClassDefBy(classDefBy(requireNotNull(locale.className)))
        useGeminiLocaleStore(localeOwner.methods, locale)
        val refresh = VersionHookRegistry.target(HookId.GEMINI_MODEL_POLICY, packageMetadata)
        val store = mutableClassDefBy(classDefBy(requireNotNull(refresh.className)))
        val original = store.methods.single { refresh.matches(it) }
        val guarded = guardModelPolicyRefresh(original, refresh)
        check(store.methods.remove(original) && store.methods.add(guarded))
        VersionHookRegistry.logHook(HookId.GEMINI_MODEL_POLICY, "ui", "guarded model policy refresh")
        check(spec.values.isNotEmpty() && spec.values.size == spec.expectedMatches)
        for ((id, descriptor) in spec.values) {
            val owner = mutableClassDefBy(classDefBy(descriptor.substringBefore("->")))
            val method = owner.methods.single { it.toString() == descriptor }
            enableGeminiFlag(method, id, spec.integers[id])
        }
        VersionHookRegistry.logHook(HookId.GEMINI_NATIVE_UI, "profile", "${spec.values.size} native UI flags restored")
    }
}

internal fun enableGeminiFlag(method: MutableMethod, id: String, namespaceIndex: Int?) {
    val instructions = method.instructions.toList()
    val flagIndex = instructions.indices.single { index ->
        ((instructions[index] as? ReferenceInstruction)?.reference as? StringReference)?.string == id
    }
    val flag = instructions[flagIndex] as OneRegisterInstruction
    val lookupIndex = (flagIndex + 1..flagIndex + 2).single { index ->
        val lookup = (instructions.getOrNull(index) as? ReferenceInstruction)?.reference as? MethodReference
        val arguments = instructions.getOrNull(index) as? FiveRegisterInstruction
        lookup?.parameterTypes?.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
            arguments?.registerCount == 3 && arguments.registerE == flag.registerA
    }
    val lookup = (instructions[lookupIndex] as ReferenceInstruction).reference as MethodReference
    val namespaceRegister = (instructions[lookupIndex] as FiveRegisterInstruction).registerD
    val namespace = namespaceIndex?.let { instructions[it] }
        ?: instructions.subList(maxOf(0, flagIndex - 26), lookupIndex).lastOrNull {
            it is OneRegisterInstruction && it.registerA == namespaceRegister &&
                it is ReferenceInstruction && it.reference is StringReference
        }
    check(namespace is OneRegisterInstruction && namespace.registerA == namespaceRegister &&
        ((namespace as? ReferenceInstruction)?.reference as? StringReference)?.string == NAMESPACE
    ) { "Unrecognized Gemini UI namespace for $id" }
    val flagValue = instructions[lookupIndex + 1] as OneRegisterInstruction
    val read = instructions[lookupIndex + 2] as FiveRegisterInstruction
    val getter = (read as ReferenceInstruction).reference as MethodReference
    val result = instructions[lookupIndex + 3] as OneRegisterInstruction
    check(instructions[lookupIndex + 1].opcode == Opcode.MOVE_RESULT_OBJECT && read.registerCount == 1 &&
        read.registerC == flagValue.registerA && getter.definingClass == lookup.returnType &&
        getter.parameterTypes.isEmpty() && getter.returnType == "Z" &&
        instructions[lookupIndex + 3].opcode == Opcode.MOVE_RESULT) { "Unrecognized Gemini UI reader for $id" }

    // Leave the lookup and surrounding flow intact. Only the result consumed by this UI reader changes.
    val literalOpcode = if (result.registerA <= 15) "const/4" else "const/16"
    method.replaceInstruction(lookupIndex + 3, "$literalOpcode v${result.registerA}, 0x1")
}
