/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported via crimera/piko#2476 (PrathxmOp) and adapted for Melo.
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.crimera.patches.instagram.misc.reels.origin

import app.crimera.patches.instagram.entity.decoder.decoderEntity
import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.Method

internal const val REEL_ORIGIN_PATCH = "Find the reel you came from"

@Suppress("unused")
val findReelOriginPatch = bytecodePatch(
    name = REEL_ORIGIN_PATCH,
    description = "Open a creator's profile from a reel, then their Reels tab (or posts grid for photo reels), " +
        "and it scrolls to that reel and highlights it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    dependsOn(settingsPatch, decoderEntity)

    execute {
        hookReelOrigin()
        for (tap in findFeedHeaderTapsOrWarn()) hookFeedHeaderTap(tap)
        for (open in findFeedProfileOpensOrWarn()) hookFeedProfileOpen(open)
        enableSettings("findReelOrigin")
    }
}

internal fun BytecodePatchContext.hookReelOrigin() {
    val targets = findReelOriginTargets()
    mediaIdBridge(REEL_ORIGIN_PATCH).invoke()
    val opener = mutable(targets.openProfile)
    when (val media = targets.media) {
        is DestinationMedia.Direct -> {
            val field = media.field
            opener.addInstructions(
                0,
                """
                    move-object/from16 v0, p1
                    iget-object v0, v0, ${field.definingClass}->${field.name}:${field.type}
                    invoke-static/range { v0 .. v0 }, $OPENING
                """,
            )
        }
        is DestinationMedia.Wrapped -> {
            val holder = media.holderField
            val readMedia = media.field?.let { direct ->
                "iget-object v0, v0, ${direct.definingClass}->${direct.name}:${direct.type}"
            } ?: media.getter!!.let { getter ->
                """
                    invoke-virtual {v0}, ${getter.definingClass}->${getter.name}()${getter.returnType}
                    move-result-object v0
                """.trimIndent()
            }
            opener.addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, p1
                    if-eqz v0, :reel_origin_done
                    iget-object v0, v0, ${holder.definingClass}->${holder.name}:${holder.type}
                    if-eqz v0, :reel_origin_done
                    $readMedia
                    invoke-static/range { v0 .. v0 }, $OPENING
                    :reel_origin_done
                """,
            )
        }
    }
    mutable(targets.tabResume).addInstructions(0, "invoke-static/range { p0 .. p0 }, $TAB_RESUMED")
    targets.writeTrial?.invoke()
    targets.photoReels?.let { photos ->
        photos.writeMediaType()
        val grid = mutable(photos.gridResume)
        grid.addInstructions(grid.afterSuperResume(), "invoke-static/range { p0 .. p0 }, $GRID_RESUMED")
        val tile = photos.tileBind
        mutable(tile.method).addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p${tile.item}
                if-eqz v1, :bound
                iget-object v1, v1, ${tile.media}
                :bound
                invoke-static { v0, v1 }, $TILE_BOUND
            """,
        )
    }
}

private fun BytecodePatchContext.mutable(method: Method): MutableMethod =
    mutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name && it.parameterTypes.map(Any::toString) == method.parameterTypes.map(Any::toString) &&
            it.returnType == method.returnType
    }
