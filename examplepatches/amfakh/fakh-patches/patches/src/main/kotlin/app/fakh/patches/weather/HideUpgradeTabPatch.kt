/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.weather

import app.fakh.patches.weather.shared.Constants.COMPATIBILITY_WEATHER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private val navigationCatalogFingerprint = Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf(
        "Ljava/util/List;",
        "Lcom/weather/corgikit/features/config/NavigationContext;",
    ),
    custom = { method, owner ->
        owner.type == "Lcom/weather/corgikit/ui/impl/navigation/NavigationCatalogKt;" &&
            method.name == "forContext"
    },
)

@Suppress("unused")
val hideUpgradeTabPatch = patch(
    name = "Hide Upgrade tab",
    description = "Removes the Upgrade tab from the navigation bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHER)
    category("Navigation bar")

    execute {
        // Filter the catalog before remote configuration builds the final tab list and selection.
        navigationCatalogFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Ljava/util/ArrayList;
                invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                invoke-interface/range {p0 .. p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object v1

                :next_tab
                invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z
                move-result v2
                if-eqz v2, :filtered
                invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v2
                check-cast v2, Lcom/weather/corgikit/ui/impl/navigation/LandingTabSpec;
                invoke-virtual {v2}, Lcom/weather/corgikit/ui/impl/navigation/LandingTabSpec;->getId()Lcom/weather/corgikit/ui/impl/landing/LandingTabId;
                move-result-object v3
                sget-object v4, Lcom/weather/corgikit/ui/impl/landing/LandingTabId;->Subscriptions:Lcom/weather/corgikit/ui/impl/landing/LandingTabId;
                if-eq v3, v4, :next_tab
                invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                goto :next_tab

                :filtered
                move-object/16 p0, v0
            """,
        )
    }
}
