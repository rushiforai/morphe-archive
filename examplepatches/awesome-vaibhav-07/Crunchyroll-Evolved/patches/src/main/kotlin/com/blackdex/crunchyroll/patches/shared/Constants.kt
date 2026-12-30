package com.blackdex.crunchyroll.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.removeClasses
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

object Constants {
    const val LG_HELPERS_PATH = "extensions/lg_helpers_dec20.mpe"
    const val COMPOSE_EXTRAS_PATH = "extensions/compose_extras.mpe"

    const val HELPER_MAIN = "Lcom/crunchyroll/player/presentation/controls/LiquidGlassHelper;"
    const val HELPER_FEATURES = "Lcom/crunchyroll/player/presentation/controls/LiquidGlassFeatures;"

    const val CATEGORY_PLAYER = "Video Player"
    const val CATEGORY_WATCH = "Watch Screen"
    const val CATEGORY_SHOW = "Show Page & Episodes"
    const val CATEGORY_NAV = "Navigation"
    const val CATEGORY_ACCOUNT = "Account & Settings"
    const val CATEGORY_HOME = "Home & Browse"

    val COMPATIBILITY_CRUNCHYROLL = Compatibility(
        name = "Crunchyroll",
        packageName = "com.crunchyroll.crunchyroid",
        description = "Crunchyroll Android app with modular Liquid Glass UI redesign and custom player features.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF47521,
        targets = listOf(
            AppTarget(
                version = "3.132.2",
                description = "Exact verified target for all Crunchyroll 3.132.2 Liquid Glass hooks, Compose redesigns, gestures, Downloads tab, and fixes."
            )
        )
    )
}

/**
 * Creates a hidden pre-dependency patch that removes target classes from the
 * input APK BEFORE Morphe's `mergeExtension` runs on the dependent patch.
 *
 * This guarantees Morphe calls `patchClasses.addClass(newClassDef)` directly
 * instead of `ClassMerger.merge` (avoiding stale Dec 16 method bodies / inner
 * classes and avoiding any `MutableClass` lazy-view desync!).
 */
internal fun removeBeforeExtend(vararg classTypes: String): Patch = patch {
    execute {
        removeClasses(classTypes.toList())
    }
}

/**
 * Flips a single static boolean method in [Constants.HELPER_FEATURES] from
 * `return false` (`const/4 vR, 0x0`) to `return true` (`const/4 vR, 0x1`).
 */
internal fun enableLiquidGlassFeature(methodName: String) {
    var targetDef: ClassDef? = null
    classDefForEach { cls ->
        if (cls.type == Constants.HELPER_FEATURES) {
            targetDef = cls
        }
    }
    val clsDef = targetDef
        ?: error("LiquidGlassFeatures class not found: ${Constants.HELPER_FEATURES}")
    val mutableCls = mutableClassDefBy(clsDef)
    val method = mutableCls.methods.firstOrNull {
        it.name == methodName && it.returnType == "Z" && it.parameterTypes.isEmpty()
    } ?: error("Feature flag method not found: ${Constants.HELPER_FEATURES}->$methodName()Z")
    val impl = method.implementation
        ?: error("Feature flag method has no implementation: $methodName")

    for (i in impl.instructions.indices) {
        val insn = impl.instructions[i]
        if (insn.opcode == Opcode.CONST_4 && insn is OneRegisterInstruction) {
            impl.replaceInstruction(i, BuilderInstruction11n(Opcode.CONST_4, insn.registerA, 1))
            return
        }
    }
    error("Failed to patch CONST_4 in ${Constants.HELPER_FEATURES}->$methodName()Z")
}

/**
 * Declares a user-visible single-feature patch backed by a patch-time flag
 * method in [Constants.HELPER_FEATURES].
 */
internal fun featurePatch(
    name: String,
    description: String,
    category: String,
    flagMethod: String,
    vararg extraDeps: Patch,
): Patch = patch(
    name = name,
    description = description,
    default = true,
) {
    category(category)
    compatibleWith(Constants.COMPATIBILITY_CRUNCHYROLL)
    dependsOn(liquidGlassExtensionPatch, *extraDeps)
    execute {
        enableLiquidGlassFeature(flagMethod)
    }
}
