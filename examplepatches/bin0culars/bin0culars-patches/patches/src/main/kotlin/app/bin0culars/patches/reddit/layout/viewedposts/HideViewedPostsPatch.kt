package app.bin0culars.patches.reddit.layout.viewedposts

import app.bin0culars.patches.reddit.layout.contenttypefilter.feedPageFilterPatch
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsChoice
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.FEED_FILTERS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsString
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/ViewedPosts;"
private const val VIEWED_POST_INTERFACE = "Lapp/bin0culars/extension/reddit/ViewedPosts\$LinkInfo;"
private const val PAGE_CLASS = "app.bin0culars.extension.reddit.ViewedPostsPage"

private val VIEWED_POSTS_STRINGS = listOf(
    "bin0culars_viewed_posts_clear_all" to "Clear all",
    "bin0culars_viewed_posts_clear_title" to "Clear viewed posts?",
    "bin0culars_viewed_posts_clear_message" to "This clears the list on your device. The posts can show up in your feeds again.",
    "bin0culars_viewed_posts_search_hint" to "Search title or community",
    "bin0culars_viewed_posts_clear_search" to "Clear",
    "bin0culars_viewed_posts_filter_all" to "All",
    "bin0culars_viewed_posts_opened" to "Opened",
    "bin0culars_viewed_posts_scrolled_past" to "Scrolled past",
    "bin0culars_viewed_posts_remove" to "Remove from list",
    "bin0culars_viewed_posts_nothing_found" to "Nothing found",
    "bin0culars_viewed_posts_empty_active" to "Posts you view show up here.",
    "bin0culars_viewed_posts_empty_inactive" to "Turn on Hide viewed posts to start a list.",
    "bin0culars_viewed_posts_just_now" to "Just now",
)

@Suppress("unused")
val hideViewedPostsPatch =
    patch(
        name = "Hide viewed posts",
        description = "Hides posts you've already viewed on Home, Following and Popular. Turn it on in Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.FEED)
        dependsOn(binocularsModsSettingsPatch, feedPageFilterPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "hide_viewed_posts",
                    section = BinocularsModsSection.FEED,
                    title = "Hide viewed posts",
                    summary = "Leaves out posts you've already viewed on Home, Following and Popular the next time the feed loads. Only posts viewed while this is on count. The list stays on your device; choosing Off clears it, including the Viewed posts page.",
                    aiHint = "Stop seeing the same posts again after reading or scrolling past them",
                    choices = listOf(
                        BinocularsModsChoice("off", "Off"),
                        BinocularsModsChoice("opened", "Posts I opened"),
                        BinocularsModsChoice("seen", "Posts I opened or scrolled past"),
                    ),
                    defaultChoice = "off",
                    group = FEED_FILTERS,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "viewed_posts_page",
                    section = BinocularsModsSection.FEED,
                    title = "Viewed posts",
                    summary = "Search and reopen posts you've viewed while Hide viewed posts is on",
                    aiHint = "List, search, filter and reopen viewed posts",
                    customRow = PAGE_CLASS,
                    group = FEED_FILTERS,
                    restartRequired = false,
                ),
            )
            for ((name, value) in VIEWED_POSTS_STRINGS) {
                addBinocularsModsString(name, value)
            }

            MarkLinkAsReadFingerprint.method.addInstructions(
                0,
                "invoke-static { p1 }, $EXTENSION_CLASS->onOpened(Ljava/lang/String;)V",
            )
            MarkLinksAsSeenFingerprint.method.addInstructions(
                0,
                "invoke-static { p1 }, $EXTENSION_CLASS->onSeen(Ljava/util/List;)V",
            )

            val linkClass = LinkConstructorFingerprint.classDef
            if (VIEWED_POST_INTERFACE !in linkClass.interfaces) {
                linkClass.interfaces.add(VIEWED_POST_INTERFACE)
            }
            val insertIndex = LinkConstructorFingerprint.instructionMatches.first().index + 1
            LinkConstructorFingerprint.method.addInstructions(
                insertIndex,
                "invoke-static { p0 }, $EXTENSION_CLASS->onLinkCreated(Ljava/lang/Object;)V",
            )
            SwitchSessionFingerprint.method.addInstructions(
                0,
                """
                move-object/from16 v0, p1
                invoke-interface { v0 }, Lcom/reddit/session/Session;->isIncognito()Z
                move-result v0
                invoke-static { v0 }, $EXTENSION_CLASS->onSessionChanged(Z)V
                """.trimIndent(),
            )
        }
    }
