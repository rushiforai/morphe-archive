/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/HideCreateStoryTilePatch.kt
package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_NAV_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.IMMUTABLE_LIST
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags

@Suppress("unused")
val hideCreateStoryTilePatch = bytecodePatch(
    name = "Hide Create story tile",
    description = "Removes the Create story tile at the start of the stories and notes row (588/589 dynamic parameter discovery). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_CREATE_STORY_TILE)

        var target: Triple<String, String, Pair<Int, String>>? = null
        classDefForEach { cls ->
            if (target != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != IMMUTABLE_LIST ||
                    m.implementation == null
                ) continue
                val pts = m.parameterTypes.map { it.toString() }
                if (pts.size < 6 || pts.takeLast(5).any { it != IMMUTABLE_LIST }) continue
                if ("invalid_facebook_user_presence" !in m.stringConstants()) continue
                // Dynamically identify which leading parameter is the own-story tile wrapper (0 in 589, 1 in 588)
                val leadingCount = pts.size - 5
                for (k in 0 until leadingCount) {
                    val pCls = classDefByOrNull(pts[k]) ?: continue
                    val isOwnTile = pCls.methods.any { ctor ->
                        ctor.name == "<init>" && ctor.parameterTypes.size == 4 &&
                            ctor.parameterTypes[0].toString() == FB_USER_SESSION &&
                            ctor.parameterTypes[2].toString().endsWith("MontageBucketPreview;")
                    }
                    if (isOwnTile) {
                        target = Triple(cls.type, m.hookId(), (k + 1) to pts[k])
                        break
                    }
                }
                if (target != null) break
            }
        }
        val (clsType, methodId, paramSpec) = target
            ?: throw PatchException("Messenger hideCreateStoryTile: Could not locate Create story own-tile parameter")

        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val (oneBasedIdx, tileType) = paramSpec
        val tileReg = m.parameterRegister(oneBasedIdx)
        m.addInstructions(
            0,
            """
                invoke-static/range {v$tileReg .. v$tileReg}, $APPEARANCE_NAV_CLASS->filterCreateStoryTile(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$tileReg
                check-cast v$tileReg, $tileType
            """.trimIndent(),
        )
    }
}
