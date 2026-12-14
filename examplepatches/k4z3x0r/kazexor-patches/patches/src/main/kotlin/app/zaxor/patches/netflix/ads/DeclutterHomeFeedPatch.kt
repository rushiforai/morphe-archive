/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/ads/DeclutterHomeFeedPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Filter Billboard, Coming Soon, Top 10 & Clips from Home

package app.zaxor.patches.netflix.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_ADS
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.ensureHomeRowsFiltered
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.stringConstantOrNull
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val declutterHomeFeedPatch = patch(
    name = "Declutter Home Feed & Anti-Spoiler Blur",
    description = "Filters noisy Home feed rows (Podcasts, Vertical Clips, Top 10/Coming Soon), deduplicates rows, applies local keyword blacklists, and adds Anti-Spoiler episode blur.",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val hideBillboard by booleanOption(
        key = "hideBillboard",
        default = false,
        title = "Hide top Billboard hero banner",
        description = "Hide the large top promo Billboard row on Home.",
        required = true,
    )
    val hideComingSoon by booleanOption(
        key = "hideComingSoon",
        default = true,
        title = "Hide Coming Soon / Reminders / Trailers",
        description = "Hide upcoming promo rows, reminders, and trailer carousels.",
        required = true,
    )
    val hideTopTen by booleanOption(
        key = "hideTopTen",
        default = false,
        title = "Hide Top 10 rows",
        description = "Hide Top 10 (mostWatched) ranking rows.",
        required = true,
    )
    val hideTrendingClips by booleanOption(
        key = "hideTrendingClips",
        default = true,
        title = "Hide Clips / Trending / Behind-the-Scenes",
        description = "Hide verticalClipSingleModule, verticalClipGallery, fastLaughs, trendingNow, and behind-the-scenes promo rows.",
        required = true,
    )
    val hidePodcasts by booleanOption(
        key = "hidePodcasts",
        default = true,
        title = "Hide 2026 Podcasts rows",
        description = "Hide Netflix Podcasts / PinotCuratedPodcast / PinotTimelyPodcast rows from Home.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.DECLUTTER_HOME_FEED)
        markNetflixFeatureApplied(NetflixFeatureId.PIN_MY_LIST_TOP)
        applyNetflixDefault("nf_hide_billboard", (hideBillboard == true).toString())
        applyNetflixDefault("nf_hide_coming_soon", (hideComingSoon == true).toString())
        applyNetflixDefault("nf_hide_top_ten", (hideTopTen == true).toString())
        applyNetflixDefault("nf_hide_trending_clips", (hideTrendingClips == true).toString())
        applyNetflixDefault("nf_hide_podcasts", (hidePodcasts == true).toString())

        ensureHomeRowsFiltered()

        // Structurally hook DpEpisodeRowModel bind for 2026 Anti-Spoiler Episode Blur & Synopsis Guard
        var epBaseType: String? = null
        var synField = ""
        var progField = ""
        var curEpField = ""
        var epNumField = ""
        classDefForEach { cls ->
            if (epBaseType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val toStr = cls.methods.firstOrNull { m ->
                m.name == "toString" &&
                    m.parameterTypes.isEmpty() &&
                    m.implementation != null &&
                    m.stringConstants().let { s ->
                        "DpEpisodeRowModel_{title=" in s && ", synopsis=" in s && ", progress=" in s && ", currentEpisode=" in s
                    }
            } ?: return@classDefForEach
            val superType = cls.superclass ?: return@classDefForEach
            val insns = toStr.implementation!!.instructions.toList()
            fun findFieldAfterMarker(marker: String, expectedType: String): String {
                val idx = insns.indexOfFirst { it.stringConstantOrNull() == marker }
                if (idx < 0) return ""
                for (j in (idx + 1) until minOf(insns.size, idx + 8)) {
                    val op = insns[j].opcode
                    if (op == Opcode.IGET_OBJECT || op == Opcode.IGET || op == Opcode.IGET_BOOLEAN) {
                        val ref = (insns[j] as? ReferenceInstruction)?.reference as? FieldReference
                        if (ref != null && ref.definingClass == superType && ref.type == expectedType) {
                            return ref.name
                        }
                    }
                }
                return ""
            }
            synField = findFieldAfterMarker(", synopsis=", "Ljava/lang/CharSequence;")
            progField = findFieldAfterMarker(", progress=", "I")
            curEpField = findFieldAfterMarker(", currentEpisode=", "Z")
            epNumField = findFieldAfterMarker(", episodeNumber=", "I")
            if (synField.isNotEmpty() && progField.isNotEmpty() && curEpField.isNotEmpty()) {
                epBaseType = superType
            }
        }

        val resolvedBase = epBaseType
        if (resolvedBase != null) {
            val baseCls = classDefByOrNull(resolvedBase)
            val bindTarget = baseCls?.methods?.firstOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes.size == 1 &&
                    m.implementation != null &&
                    m.implementation!!.instructions.any { ins ->
                        ins.opcode == Opcode.IGET_OBJECT &&
                            ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                                it.definingClass == resolvedBase && it.name == synField
                            } == true
                    } &&
                    m.implementation!!.instructions.any { ins ->
                        (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                                it.definingClass == "Landroid/widget/TextView;" && it.name == "setText"
                            } == true
                    }
            }
            if (bindTarget != null) {
                val mutBind = mutableClassDefBy(resolvedBase).methods.first {
                    it.name == bindTarget.name && it.parameterTypes == bindTarget.parameterTypes && it.returnType == "V"
                }
                if (!app.zaxor.patches.shared.isParamRegisterClobbered(mutBind, 0) &&
                    !app.zaxor.patches.shared.isParamRegisterClobbered(mutBind, 1)
                ) {
                    val insns = mutBind.implementation!!.instructions.toList()
                    for (i in insns.indices.reversed()) {
                        if (insns[i].opcode != Opcode.RETURN_VOID) continue
                        mutBind.addInstructions(
                            i,
                            """
                                invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onEpisodeRowBound(Ljava/lang/Object;Ljava/lang/Object;)V
                            """.trimIndent(),
                        )
                    }
                    applyNetflixDefault("nf_episode_fields_packed", "$synField|$progField|$curEpField|$epNumField")
                }
            }
        }
    }
}
