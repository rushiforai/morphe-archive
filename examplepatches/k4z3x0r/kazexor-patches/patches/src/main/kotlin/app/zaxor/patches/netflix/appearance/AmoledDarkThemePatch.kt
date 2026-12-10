/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/AmoledDarkThemePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Dynamic AMOLED black theme remap

package app.zaxor.patches.netflix.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.indexAfterSuperCall
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.replaceVirtualWithStatic
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

@Suppress("unused")
val amoledDarkThemePatch = bytecodePatch(
    name = "AMOLED dark theme",
    description = "Remaps dark gray backgrounds and Activity windows to pure #000000 AMOLED black dynamically. [Toggle in Settings: Live (recreate screen)]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val elevatedSurfaces by booleanOption(
        key = "elevatedSurfaces",
        default = true,
        title = "Keep subtle elevated card contrast",
        description = "Use #0E0E0E on elevated cards/sheets instead of flattening everything to #000000.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.AMOLED_DARK_THEME)
        applyNetflixDefault("nf_amoled_elevated", (elevatedSurfaces == true).toString())

        val setBgStatic = ImmutableMethodReference(
            RUNTIME_CLASS,
            "setViewBackgroundColor",
            listOf("Landroid/view/View;", "I"),
            "V",
        )

        // 0) Resolve Netflix's base Activity hierarchy from PlayerActivity so ALL R8-relocated Lo/* activities
        // (HomeActivity o.mMW, MyNetflix o.ocN, AppSettings o.piu, ProfileDetails o.oTT, etc.) get AMOLED black!
        val baseActivityTypes = mutableSetOf<String>()
        var cursor: String? = "Lcom/netflix/mediaclient/ui/player/PlayerActivity;"
        while (cursor != null && !cursor.startsWith("Landroid/") && !cursor.startsWith("Landroidx/") && !cursor.startsWith("Ljava/")) {
            val def = classDefByOrNull(cursor) ?: break
            val hasOnCreateOrResume = def.methods.any { m ->
                (m.name == "onCreate" && m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == "Landroid/os/Bundle;" && m.returnType == "V" && m.implementation != null) ||
                    (m.name == "onResume" && m.parameterTypes.isEmpty() && m.returnType == "V" && m.implementation != null)
            }
            if (hasOnCreateOrResume && !cursor.startsWith("Lcom/netflix/")) {
                baseActivityTypes += cursor
            }
            cursor = def.superclass
        }

        classDefForEach { classDef ->
            if (classDef.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach

            val isNetflixActivity = classDef.type in baseActivityTypes ||
                (classDef.type.startsWith("Lcom/netflix/") &&
                    classDef.methods.any { m ->
                        m.name == "onCreate" &&
                            m.parameterTypes.size == 1 &&
                            m.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                            m.returnType == "V" &&
                            m.implementation?.instructions?.any { ins ->
                                ins.opcode == Opcode.INVOKE_SUPER &&
                                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onCreate"
                            } == true
                    })

            var hasSetBg = false
            for (m in classDef.methods) {
                val impl = m.implementation ?: continue
                if (impl.instructions.any { ins ->
                        (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                                ref.definingClass == "Landroid/view/View;" &&
                                    ref.name == "setBackgroundColor" &&
                                    ref.parameterTypes.size == 1 &&
                                    ref.parameterTypes[0].toString() == "I"
                            } == true
                    }
                ) {
                    hasSetBg = true
                    break
                }
            }

            if (!isNetflixActivity && !hasSetBg) return@classDefForEach

            val mutableCls = mutableClassDefBy(classDef)
            if (isNetflixActivity) {
                mutableCls.methods.firstOrNull {
                    it.name == "onCreate" &&
                        it.parameterTypes.size == 1 &&
                        it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                        it.returnType == "V" &&
                        it.implementation != null
                }?.let { onCreate ->
                    val insertAt = onCreate.indexAfterSuperCall("onCreate")
                    onCreate.addInstruction(
                        insertAt,
                        "invoke-static/range {p0 .. p0}, $RUNTIME_CLASS->applyActivityAmoled(Landroid/app/Activity;)V",
                    )
                }
                if (classDef.type in baseActivityTypes) {
                    mutableCls.methods.firstOrNull {
                        it.name == "onResume" &&
                            it.parameterTypes.isEmpty() &&
                            it.returnType == "V" &&
                            it.implementation != null
                    }?.let { onResume ->
                        val insertAt = onResume.indexAfterSuperCall("onResume")
                        onResume.addInstruction(
                            insertAt,
                            "invoke-static/range {p0 .. p0}, $RUNTIME_CLASS->applyActivityAmoled(Landroid/app/Activity;)V",
                        )
                    }
                }
            }

            if (hasSetBg) {
                for (method in mutableCls.methods) {
                    val impl = method.implementation ?: continue
                    val insns = impl.instructions.toList()
                    for (i in insns.indices.reversed()) {
                        val ins = insns[i]
                        if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        if (ref.definingClass == "Landroid/view/View;" &&
                            ref.name == "setBackgroundColor" &&
                            ref.parameterTypes.size == 1 &&
                            ref.parameterTypes[0].toString() == "I"
                        ) {
                            method.replaceVirtualWithStatic(i, ins, setBgStatic)
                        }
                    }
                }
            }
        }
    }
}
