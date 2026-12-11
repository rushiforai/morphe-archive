/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.lemonde.ad

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.smtgpm.patches.lemonde.shared.Configuration
import app.smtgpm.patches.lemonde.shared.Constants.COMPATIBILITY_LEMONDE
import app.smtgpm.patches.lemonde.shared.POLYMORPHIC_ADAPTER
import app.smtgpm.patches.lemonde.shared.forceInactive
import app.smtgpm.patches.shared.enableWebBlocking
import app.smtgpm.patches.shared.webBlockerPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val FEED_FILTER = "Lapp/smtgpm/extension/lemonde/FeedFilter;"

/**
 * Le Monde's ads come from three places:
 *
 * - The configuration: Google Ad Manager (the full screen ad at launch and the in-app ads) and
 *   Outbrain ("recommended" sponsored links) have their section turned off.
 * - The home page and the sections: Le Monde's server sends them as lists of elements, among them
 *   google_ad, outbrain, teads and sponsored_content ("Publicité") elements. FeedFilter drops them
 *   while they are parsed, in PolymorphicWithTypeJsonAdapter.fromJson, which then returns null as
 *   it does for element types the app does not know: they leave no gap.
 * - The articles, which are web pages: their requests to ad servers get an empty answer.
 */
@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes the ads and sponsored content from the home page, the sections " +
        "and the articles, and the full screen ad at launch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LEMONDE)

    dependsOn(webBlockerPatch)

    extendWith("extensions/extension.mpe")

    execute {
        forceInactive(Configuration.GOOGLE_ADS)
        forceInactive(Configuration.OUTBRAIN)

        val fromJson = mutableClassDefBy(POLYMORPHIC_ADAPTER).methods
            .firstOrNull { it.name == "fromJson" && it.parameterTypes.size == 1 }
            ?: throw PatchException("PolymorphicWithTypeJsonAdapter.fromJson not found")

        // The element is read as an Object (JsonReader.readJsonValue) and cast to Map; the code
        // right after the cast returns null when it is null. FeedFilter turns an ad into null.
        val castIndex = fromJson.instructions.indexOfFirst {
            it.opcode == Opcode.CHECK_CAST &&
                ((it as ReferenceInstruction).reference as TypeReference).type == "Ljava/util/Map;"
        }
        if (castIndex < 0) throw PatchException("fromJson: cast of the element to Map not found")
        val element = (fromJson.getInstruction(castIndex) as OneRegisterInstruction).registerA

        fromJson.addInstructions(
            castIndex + 1,
            """
                invoke-static { v$element }, $FEED_FILTER->removeAd(Ljava/util/Map;)Ljava/util/Map;
                move-result-object v$element
            """,
        )

        enableWebBlocking("blockAds")
    }
}
