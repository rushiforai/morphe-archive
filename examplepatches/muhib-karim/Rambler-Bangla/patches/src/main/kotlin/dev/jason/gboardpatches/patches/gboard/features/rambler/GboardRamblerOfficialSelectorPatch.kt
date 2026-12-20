package dev.jason.gboardpatches.patches.gboard.features.rambler

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val VOICE = "Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;"
private const val SELECTOR = "Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;"

internal val gboardRambler1803OfficialSelectorPatch = bytecodePatch(description = "1853官方語音選擇與例外安全的Rambler capability scope。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        val cleanupClasses = buildList { classDefForEach { add(it) } }
        GboardMethodTarget("Lflb;", "i", listOf("Z"), "V").resolve(this).preservePendingRamblerResetCleanup(cleanupClasses)
        val targets = listOf(
            GboardMethodTarget(VOICE, "aC", emptyList(), "I"), GboardMethodTarget(VOICE, "ac", emptyList(), "V"),
            GboardMethodTarget(VOICE, "f", listOf("Landroid/os/Bundle;"), "V"), GboardMethodTarget(VOICE, "aE", listOf("Z", "Lqvt;", SELECTOR, SELECTOR), "V"),
            GboardMethodTarget("Lnca;", "a", listOf("Landroid/content/Context;"), "Z"), GboardMethodTarget("Lfhv;", "hU", emptyList(), "V"),
        )
        targets.map { it.resolve(this) }.forEachIndexed { i, m ->
            val owner = mutableClass(m.definingClass); val helper = "morpheRamblerStock${m.name}"
            check(owner.methods.none { it.name == helper }) { "Duplicate Rambler scope wrapper" }
            val static = m.accessFlags and AccessFlags.STATIC.value != 0; check(static == (i == 3 || i == 4))
            val renamed = ImmutableMethod(m.definingClass, helper, m.parameters, m.returnType, AccessFlags.PRIVATE.value or (if (static) AccessFlags.STATIC.value else 0), m.annotations, m.hiddenApiRestrictions, m.implementation).toMutable()
            check(owner.methods.remove(m) && owner.methods.add(renamed))
            val words = m.parameterTypes.size + if (static) 0 else 1
            owner.addHelperMethodIfMissing(m.name, m.parameterTypes.map { it.toString() }, m.returnType, m.accessFlags, words + 2,
                rambler1853WrapperBody("${m.definingClass}->$helper${targets[i].descriptor}", static, words, m.returnType, i))
        }
        GboardMethodTarget("Lkaf;", "h", listOf("Ljava/lang/CharSequence;"), "V").resolve(this)
        GboardMethodTarget("Lflz;", "J", emptyList(), "V").resolve(this).clearRamblerResetHeaderWithoutShowing()
    }
}

internal fun rambler1853WrapperBody(reference: String, static: Boolean, words: Int, returnType: String, role: Int): String {
    val invoke = "invoke-${if (static) "static" else "direct"}/range {p0 .. p${words - 1}}, $reference"
    val result = if (returnType == "V") "" else "move-result v0"
    val ret = if (returnType == "V") "return-void" else "return v0"
    fun scope(enter: String, exit: String) =
        "$enter\n:start\n$invoke\n$result\n:end\n$exit\n$ret\n.catch Ljava/lang/Throwable; {:start .. :end} :failed\n:failed\nmove-exception v1\n$exit\nthrow v1"
    return when (role) {
        0, 1, 2 -> scope(RuntimeCallEmitter.invoke(RuntimeCallId.RAMBLER_RUNTIME_ENTER_VOICE_SETTINGS_SCOPE, ""), RuntimeCallEmitter.invoke(RuntimeCallId.RAMBLER_RUNTIME_EXIT_VOICE_SETTINGS_SCOPE, ""))
        5 -> scope(RuntimeCallEmitter.invoke(RuntimeCallId.RAMBLER_RUNTIME_ENTER_DEFAULT_SELECTION_SUPPRESSION, ""), RuntimeCallEmitter.invoke(RuntimeCallId.RAMBLER_RUNTIME_EXIT_DEFAULT_SELECTION_SUPPRESSION, ""))
        3 -> "$invoke\n$result\n${RuntimeCallEmitter.invoke(RuntimeCallId.RAMBLER_RUNTIME_UPDATE_OFFICIAL_SELECTION, "p0")}\n$ret"
        4 -> "$invoke\n$result\n${RuntimeCallEmitter.invoke(RuntimeCallId.RAMBLER_RUNTIME_UPDATE_OFFICIAL_SELECTION, "v0")}\n$ret"
        else -> "$invoke\n$result\n$ret"
    }
}
