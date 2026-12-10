/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/ads/HidePlayerButtonsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Hide player overlay buttons (Moments, Cast, Lock, Report, Next, Key Plays)

package app.zaxor.patches.netflix.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_ADS
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.ensureApplicationOnCreateHooked
import app.zaxor.patches.netflix.shared.escapeSmali
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hidePlayerButtonsPatch = bytecodePatch(
    name = "Hide player overlay buttons",
    description = "Cleanly hides unwanted Compose player bar buttons (Moments, Cast/Altcast, Lock, Report a Problem, Next Episode, Key Plays) with zero empty gaps. Individually toggleable in Settings. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val hideMoments by booleanOption(
        key = "hideMomentsButton",
        default = true,
        title = "Hide Moments button",
        description = "Remove the Moments clip button from the player bottom bar.",
        required = true,
    )
    val hideCast by booleanOption(
        key = "hideCastButton",
        default = false,
        title = "Hide Cast / Altcast button",
        description = "Remove the Cast icon from the top bar and Altcast from the bottom bar.",
        required = true,
    )
    val hideLock by booleanOption(
        key = "hideLockButton",
        default = false,
        title = "Hide Lock button",
        description = "Remove the screen Lock button from the player top bar.",
        required = true,
    )
    val hideReport by booleanOption(
        key = "hideReportButton",
        default = false,
        title = "Hide Report a Problem button",
        description = "Remove the Report a Problem button from the player top bar.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.HIDE_PLAYER_BUTTONS)
        applyNetflixDefault("nf_hide_btn_moments", (hideMoments == true).toString())
        applyNetflixDefault("nf_hide_btn_cast", (hideCast == true).toString())
        applyNetflixDefault("nf_hide_btn_lock", (hideLock == true).toString())
        applyNetflixDefault("nf_hide_btn_report", (hideReport == true).toString())

        var bottomBarType: String? = null
        var topBarType: String? = null

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.name != "toString" || m.parameterTypes.isNotEmpty()) continue
                val strings = m.stringConstants()
                if ("PlayerBottomBarState(visibility=" in strings) {
                    bottomBarType = cls.type
                }
                if ("PlayerTopBarState(isVisible=" in strings) {
                    topBarType = cls.type
                }
            }
        }

        val resolvedBottom = bottomBarType ?: throw PatchException("Netflix PlayerBottomBarState class not found")
        val resolvedTop = topBarType ?: throw PatchException("Netflix PlayerTopBarState class not found")

        // Discover the kotlinx ImmutableList/PersistentList factory (`C38264qxb.a(Object[])`) from companion defaults
        val bottomPrefix = resolvedBottom.removeSuffix(";") + "$"
        val topPrefix = resolvedTop.removeSuffix(";") + "$"
        var factoryRef: MethodReference? = null

        classDefForEach { cls ->
            if (factoryRef != null) return@classDefForEach
            if (!cls.type.startsWith(bottomPrefix) && !cls.type.startsWith(topPrefix)) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                for (ins in impl.instructions) {
                    if (ins.opcode != Opcode.INVOKE_STATIC && ins.opcode != Opcode.INVOKE_STATIC_RANGE) continue
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.parameterTypes.map { it.toString() } == listOf("[Ljava/lang/Object;") &&
                        ref.returnType.startsWith("L") &&
                        ref.returnType != "Ljava/lang/Object;" &&
                        ref.returnType != "Ljava/lang/String;"
                    ) {
                        factoryRef = ref
                        break
                    }
                }
                if (factoryRef != null) break
            }
        }

        val resolvedFactory = factoryRef
            ?: throw PatchException("Netflix player ImmutableList factory method not found")

        val factoryClassName = resolvedFactory.definingClass
            .removePrefix("L")
            .removeSuffix(";")
            .replace('/', '.')
        val factoryReturnCls = classDefByOrNull(resolvedFactory.returnType)
        val candidateListTypes = buildSet {
            add(resolvedFactory.returnType)
            factoryReturnCls?.interfaces?.forEach { add(it) }
            factoryReturnCls?.superclass?.let { if (it != "Ljava/lang/Object;") add(it) }
        }

        fun hookBarConstructor(barType: String, runtimeMethod: String): Int {
            val mutCls = mutableClassDefBy(barType)
            var count = 0
            for (ctor in mutCls.methods) {
                if (ctor.name != "<init>" || ctor.implementation == null) continue
                val params = ctor.paramTypeStrings()
                val paramIndex = params.indexOfFirst { it in candidateListTypes }
                if (paramIndex < 0) continue

                val listType = params[paramIndex]
                var pReg = 1 // p0 is `this`
                for (k in 0 until paramIndex) {
                    pReg += if (params[k] == "J" || params[k] == "D") 2 else 1
                }
                val insns = ctor.implementation!!.instructions.toList()
                val superInitIdx = insns.indexOfFirst { ins ->
                    ins.opcode == Opcode.INVOKE_DIRECT &&
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.name == "<init>"
                }
                if (superInitIdx < 0) continue

                ctor.addInstructions(
                    superInitIdx + 1,
                    """
                        invoke-static/range { p$pReg .. p$pReg }, $RUNTIME_CLASS->$runtimeMethod(Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object p$pReg
                        check-cast p$pReg, $listType
                    """.trimIndent(),
                )
                count++
            }
            return count
        }

        val bottomHooked = hookBarConstructor(resolvedBottom, "filterPlayerBottomBar")
        val topHooked = hookBarConstructor(resolvedTop, "filterPlayerTopBar")
        if (bottomHooked == 0 || topHooked == 0) {
            throw PatchException("Netflix player bar constructors not hooked (bottom=$bottomHooked, top=$topHooked)")
        }

        val onCreate = ensureApplicationOnCreateHooked()
        val insertAt = onCreate.implementation!!.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_STATIC_RANGE &&
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onApplicationCreate"
        }.let { if (it >= 0) it + 1 else 0 }

        onCreate.addInstructions(
            insertAt,
            """
                const-string v0, "${escapeSmali(factoryClassName)}"
                const-string v1, "${escapeSmali(resolvedFactory.name)}"
                invoke-static {v0, v1}, $RUNTIME_CLASS->configurePlayerListFactory(Ljava/lang/String;Ljava/lang/String;)V
            """.trimIndent(),
        )
    }
}
