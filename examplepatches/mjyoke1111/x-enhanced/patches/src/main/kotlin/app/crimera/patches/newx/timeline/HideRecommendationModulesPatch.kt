package app.crimera.patches.newx.timeline

import app.crimera.patches.newx.ads.newXTimelineAdModelAdapterPatch
import app.crimera.patches.newx.models.newXTimelineModelAdapterPatch
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXMultiChoice
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.choice
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.patch.patch

@Suppress("unused")
val newXHideRecommendationModulesPatch =
    patch(
        name = "NewX: Hide recommendation modules",
        description = "Hides selected URT recommendation modules (Today's news, communities, subscribe prompts, bookmarked revisits, pinned posts, message promos, and top search people).",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXTimelineModelAdapterPatch, newXTimelineAdModelAdapterPatch, newXTimelineFilterPatch)

        newXMultiChoice(
            id = "newx.content.hidden_recommendation_modules",
            category = Categories.CONTENT,
            strings = settingStrings("piko_newx_hidden_recommendation_modules"),
            order = 230,
            defaultValue = emptySet(),
            options =
                listOf(
                    choice("stories", "piko_newx_rec_module_stories"),
                    choice("community_to_join", "piko_newx_rec_module_community_to_join"),
                    choice("who_to_subscribe", "piko_newx_rec_module_who_to_subscribe"),
                    choice("bookmarked", "piko_newx_rec_module_bookmarked"),
                    choice("pinned_tweets", "piko_newx_rec_module_pinned_tweets"),
                    choice("message_prompt", "piko_newx_rec_module_message_prompt"),
                    choice("top_people_search", "piko_newx_rec_module_top_people_search"),
                ),
        )
    }
