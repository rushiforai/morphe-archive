/*
 * Adapted from bearinmind patches (https://github.com/bearinmindcat/morphe-patches), GPL-3.0.
 * Changes for Loki Patches (29 December 2026): Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.gphotos.patches.declutter

import app.gphotos.patches.shared.Constants.COMPATIBILITY_GPHOTOS
import app.gphotos.patches.shared.serverStorageCardPatch
import app.loki.patches.universal.menuPatch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val photosHidePromosPatch = bytecodePatch(
    name = "Hide promos (Google Photos)",
    description = "Hides Google One storage offers, backup nags, print offers and \"try this\" promos.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GPHOTOS)
    category("Interface")
    dependsOn(menuPatch, app.loki.patches.universal.menuFlagPatch("app.loki.menu.photospromos"), serverStorageCardPatch)

    execute {
        // 1. Feature promos by category: paid offers (Google One storage, winback), launches ("try" cards, Create
        //    tab stamps), "turn on" asks for free features (notifications, prints, crowdsourcing), backup nags and
        //    Google's in-app messages are not shown. Privacy and legal notices, broken states (storage full, payment
        //    failed), tips and memories are.
        skipPromosWhen("promo category") { promo ->
            """
                iget-object v0, v0, ${promo.categoryField}
                invoke-static { v0 }, Lapp/loki/extension/PhotosPromos;->upsell(Ljava/lang/Object;)Z
                move-result v0
            """
        }

        // 2. The account menu's storage card ("x GB of 15 GB used", "Get storage"): its model is never built,
        //    which Photos already does while it has nothing to show. Settings > Backup's storage stays.
        val cardTitle = resourceId(ResourceType.STRING, "og_bento_storage_card_title").toInt()
        val cards = mutableListOf<Pair<String, String>>()
        classDefForEach { c ->
            if (c.type.startsWith("Lapp/loki/")) return@classDefForEach
            for (m in c.methods) {
                if (m.parameterTypes.isNotEmpty() || !m.returnType.startsWith("L")) continue
                if (m.implementation?.instructions?.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == cardTitle } == true) cards += c.type to m.name
            }
        }
        val (cardClass, cardMethod) = cards.singleOrNull() ?: throw PatchException("account menu storage card: expected one model builder, found ${cards.size}")
        mutableClassDefBy(cardClass).methods.single { it.name == cardMethod && it.parameterTypes.isEmpty() }.apply {
            val type = returnType
            val returns = implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
            if (returns.isEmpty()) throw PatchException("storage card builder no longer returns its model")
            for (index in returns.reversed()) {
                val model = (implementation!!.instructions[index] as OneRegisterInstruction).registerA
                replaceInstruction(index, "invoke-static/range { v$model .. v$model }, Lapp/loki/extension/LokiSwitches;->storageCard(Ljava/lang/Object;)Ljava/lang/Object;")
                addInstructions(index + 1, "move-result-object v$model\ncheck-cast v$model, $type\nreturn-object v$model")
            }
        }
    }
}
