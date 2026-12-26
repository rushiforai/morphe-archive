/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.netflix.playback

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.stringConstantOrNull
import app.zaxor.patches.netflix.shared.wrapBooleanReturn
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Profile JSON key to the runtime filter that owns the value. */
private val AUTOPLAY_FILTERS = mapOf(
    "disableVideoMerchAutoPlay" to "shouldDisablePreviews",
    "autoPlayOn" to "shouldAllowNextEpisode",
)

private fun Method.isFlag() = returnType == "Z" && parameterTypes.isEmpty()

/** The flag getter a serializer calls right before writing [index]'s key. */
private fun Method.getterBefore(index: Int): MethodReference? {
    val insns = implementation!!.instructions.toList()
    return (index - 1 downTo maxOf(0, index - 3))
        .mapNotNull { (insns[it] as? ReferenceInstruction)?.reference as? MethodReference }
        .firstOrNull { it.returnType == "Z" && it.parameterTypes.isEmpty() }
}

/**
 * For each JSON key, every concrete getter that feeds it: the serializer's getter plus the
 * same method on all implementations of the interface declaring it. Unfound keys are absent.
 */
internal fun locateSerializedGetters(
    classes: List<ClassDef>,
    keys: Set<String>,
): Map<String, Set<Pair<String, String>>> {
    val byType = classes.associateBy { it.type }
    val seeds = mutableMapOf<String, MutableSet<Pair<String, String>>>()
    for (cls in classes) {
        for (method in cls.methods) {
            val insns = method.implementation?.instructions ?: continue
            insns.forEachIndexed { index, instruction ->
                val key = instruction.stringConstantOrNull()
                if (key == null || key !in keys) return@forEachIndexed
                val getter = method.getterBefore(index) ?: return@forEachIndexed
                seeds.getOrPut(key) { mutableSetOf() } += getter.definingClass to getter.name
            }
        }
    }
    return seeds.mapValues { (_, getters) ->
        getters.flatMap { (owner, name) ->
            val declaring = (listOf(owner) + byType[owner]?.interfaces.orEmpty()).filter { type ->
                byType[type]?.methods?.any { it.name == name && it.isFlag() } == true
            }.toSet()
            classes.filter { it.type in declaring || it.interfaces.any(declaring::contains) }
                .filter { cls -> cls.methods.any { it.name == name && it.isFlag() && it.implementation != null } }
                .map { it.type to name }
        }.toSet()
    }.filterValues { it.isNotEmpty() }
}

@Suppress("unused")
val disableAutoplayPatch = patch(
    name = "Disable Trailer & Episode Autoplay",
    description = "Keeps trailers and the next episode from starting by themselves.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val disablePreviews by booleanOption(
        key = "disablePreviews",
        default = true,
        title = "Trailers",
        description = "Stop trailers playing while you browse.",
        required = true,
    )
    val disableNextEpisode by booleanOption(
        key = "disableNextEpisode",
        default = true,
        title = "Next episode",
        description = "Stop the next episode starting on its own.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.DISABLE_AUTOPLAY)
        applyNetflixDefault("nf_disable_previews", (disablePreviews == true).toString())
        applyNetflixDefault("nf_disable_next_episode", (disableNextEpisode == true).toString())

        val classes = mutableListOf<ClassDef>()
        classDefForEach { if (!it.type.startsWith(EXTENSION_PREFIX)) classes += it }
        val getters = locateSerializedGetters(classes, AUTOPLAY_FILTERS.keys)
        for ((key, filter) in AUTOPLAY_FILTERS) {
            val targets = getters[key] ?: throw PatchException("Netflix profile flag '$key' not found")
            for ((type, name) in targets) {
                mutableClassDefBy(type).methods
                    .first { it.name == name && it.isFlag() }
                    .wrapBooleanReturn(filter)
            }
        }
    }
}
