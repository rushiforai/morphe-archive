/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/media/FixChatHeadVideoPatch.kt
// Kotlin / Morphe Patcher 2.7 / Fix black video frames in chat heads (null-safe TextureView fix)

package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val HERO_PLAYER_SETTING = "Lcom/facebook/video/heroplayer/setting/HeroPlayerSetting;"
private const val VIDEO_PLAYER_PARAMS = "Lcom/facebook/video/engine/api/VideoPlayerParams;"
private const val TEXTURE_VIEW = "Landroid/view/TextureView;"

@Suppress("unused")
val fixChatHeadVideoPatch = bytecodePatch(
    name = "Repair chat-head inline video playback",
    description = "Uses TextureView over SurfaceView for videos in chat heads and Groot players to prevent black or stuck video frames (null-safe). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.FIX_CHAT_HEAD_VIDEO)
        var hooked = 0

        // 1) Legacy HeroPlayerSetting constructor TextureView boolean (with explicit null-check on p3!)
        val legacyTargets = mutableListOf<Triple<String, String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.name != "<init>" || m.returnType != "V" || AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) {
                    continue
                }
                val params = m.parameterTypes.map { it.toString() }
                if (params.size != 3 || params[0] != "Landroid/content/Context;" ||
                    params[1] == "J" || params[1] == "D" ||
                    !params[2].startsWith("L") || params[2].startsWith("Ljava/") || m.localRegisterCount() < 3
                ) continue
                val code = m.implementation!!.instructions.toList()
                val readsHeroSetting = code.any { ins ->
                    ins.opcode == Opcode.SGET_OBJECT &&
                        ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                            it.definingClass == HERO_PLAYER_SETTING && it.type == HERO_PLAYER_SETTING
                        } == true
                }
                if (!readsHeroSetting) continue
                val flagRead = code.indices.filter { at ->
                    code[at].opcode == Opcode.IGET_BOOLEAN &&
                        ((code[at] as ReferenceInstruction).reference as? FieldReference)?.definingClass == params[2]
                }.singleOrNull() ?: continue
                val test = code.getOrNull(flagRead + 1)
                if (test?.opcode == Opcode.IF_EQZ &&
                    (test as OneRegisterInstruction).registerA == (code[flagRead] as TwoRegisterInstruction).registerA
                ) {
                    val fRef = (code[flagRead] as ReferenceInstruction).reference as FieldReference
                    val cfgCls = classDefByOrNull(fRef.definingClass) ?: continue
                    val field = cfgCls.fields.singleOrNull { it.name == fRef.name && it.type == "Z" } ?: continue
                    val locked = AccessFlags.STATIC.value or AccessFlags.FINAL.value or AccessFlags.PRIVATE.value
                    if (field.accessFlags and locked == 0) {
                        legacyTargets.add(Triple(cls.type, m.hookId(), "${fRef.definingClass}->${fRef.name}:Z"))
                    }
                }
            }
        }
        legacyTargets.singleOrNull()?.let { (clsType, methodId, fieldSpec) ->
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            m.addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, p1
                    move-object/from16 v1, p3
                    if-eqz v1, :skip_chathead_flag
                    iget-boolean v2, v1, $fieldSpec
                    invoke-static {v0, v2}, $MEDIA_CLASS->useTextureView(Landroid/content/Context;Z)Z
                    move-result v2
                    iput-boolean v2, v1, $fieldSpec
                """.trimIndent(),
                ExternalLabel("skip_chathead_flag", m.getInstruction(0)),
            )
            hooked++
        }

        // 2) Groot SurfaceView -> TextureView sibling redirect
        val grootTargets = mutableListOf<Triple<String, String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val makers = cls.methods.filter { m ->
                val p = m.parameterTypes.map { it.toString() }
                AccessFlags.STATIC.isSet(m.accessFlags) && m.implementation != null &&
                    p.size == 3 && p[0] == VIDEO_PLAYER_PARAMS && p[1] == cls.type &&
                    p[2].startsWith("L") && !p[2].startsWith("Ljava/") && m.localRegisterCount() >= 1
            }
            if (makers.size < 2) return@classDefForEach
            for (surface in makers) {
                val sibling = makers.singleOrNull { other ->
                    other.name != surface.name &&
                        other.parameterTypes.map { it.toString() } == surface.parameterTypes.map { it.toString() } &&
                        other.returnType != surface.returnType
                } ?: continue
                val iface = classDefByOrNull(surface.returnType) ?: continue
                val concrete = classDefByOrNull(sibling.returnType) ?: continue
                if (AccessFlags.INTERFACE.isSet(iface.accessFlags) &&
                    surface.returnType in concrete.interfaces &&
                    concrete.fields.any { it.type == TEXTURE_VIEW }
                ) {
                    grootTargets.add(Triple(cls.type, surface.hookId(), sibling.hookId()))
                }
            }
        }
        grootTargets.singleOrNull()?.let { (clsType, surfaceId, textureId) ->
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == surfaceId }
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $MEDIA_CLASS->useGrootTextureView()Z
                    move-result v0
                    if-eqz v0, :stock_groot_surface
                    invoke-static/range {p0 .. p2}, $textureId
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
                ExternalLabel("stock_groot_surface", m.getInstruction(0)),
            )
            hooked++
        }

        if (hooked == 0) {
            throw PatchException("Messenger fixChatHeadVideo: Neither HeroPlayer nor Groot TextureView sites matched")
        }
    }
}
