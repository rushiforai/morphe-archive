package app.bin0culars.patches.reddit.misc.assistant

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.ABOUT
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsString
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val PERMISSION_AICORE_BIND_SERVICE =
    "com.google.android.apps.aicore.service.BIND_SERVICE"

private val ASSISTANT_STRINGS = listOf(
    "bin0culars_assistant_enabled" to "1",
    "bin0culars_ai_search" to "AI search",
    "bin0culars_search_more_results" to "More results",
    "bin0culars_ai_search_guide_title" to "Search by describing what you want",
    "bin0culars_ai_search_guide_gemini" to "Describe what you want, like \"stop videos autoplaying\", and Gemini finds the right settings, including Reddit's own.",
    "bin0culars_ai_search_guide_search" to "Describe what you want, like \"stop videos autoplaying\", and AI search finds the settings, including Reddit's own.",
    "bin0culars_ai_search_guide_close" to "Close",
    "bin0culars_assistant_downloading" to "Getting Gemini ready… %d%%",
    "bin0culars_assistant_downloading_starting" to "Getting Gemini ready…",
    "bin0culars_ai_model_downloading" to "Downloading smart search… %d%%",
    "bin0culars_ai_model_verifying" to "Checking download…",
    "bin0culars_ai_model_preparing" to "Preparing smart search… %d%%",
    "bin0culars_ai_model_failed" to "Smart search download failed. It will try again on Wi-Fi.",
    "bin0culars_ai_model_no_space" to "Not enough space for smart search. It needs %s free.",
    "bin0culars_ai_model_download_button" to "Download (%s)",
    "bin0culars_ai_model_download_title" to "Download smart search?",
    "bin0culars_ai_model_download_message" to "AI search needs a one-time %s download from Hugging Face and Google. You're not on Wi-Fi, so this may use mobile data.",
    "bin0culars_ai_model_download" to "Download",
    "bin0culars_ai_model_cancel" to "Cancel",
    "bin0culars_ai_model_remove_title" to "Remove the AI search download?",
    "bin0culars_ai_model_remove_message" to "Frees %s. You can download it again by turning AI search back on.",
    "bin0culars_ai_model_remove" to "Remove",
    "bin0culars_ai_model_keep" to "Keep",
    "bin0culars_assistant_looking" to "Looking in %1\$s…",
    "bin0culars_assistant_request_other" to "Not what you meant? Request a feature on GitHub",
    "bin0culars_assistant_no_match" to "bin0culars mods can't do that yet",
    "bin0culars_assistant_request_cta" to "Request it on GitHub",
    "bin0culars_assistant_github_help" to "Opens GitHub with your text filled in. You can edit it before posting.",
    "bin0culars_assistant_reason_match" to "Matches “%s”",
    "bin0culars_assistant_linked_reason" to "Mentioned by %1\$s above",
    "bin0culars_assistant_more" to "Other settings that might help",
    "bin0culars_assistant_builtin_header" to "In Reddit's own settings",
    "bin0culars_assistant_builtin_help" to "Tap to open Reddit's settings, then follow the path.",
    "bin0culars_assistant_builtin_open_cd" to "%1\$s, open Reddit settings",
    "bin0culars_open_setting_cd" to "%1\$s, open",
    "bin0culars_assistant_offtopic_note" to "I only find settings to customise and mod the Reddit app. Try something like \"hide promoted posts\" or \"make the bar see-through\".",
    "bin0culars_assistant_offtopic_github" to "Actually about Reddit? Request it on GitHub",
    "bin0culars_assistant_quip_1" to "I can tweak your feed, not your dinner plans.",
    "bin0culars_assistant_quip_2" to "Tempting, but my talents end at the edge of the Reddit app.",
    "bin0culars_assistant_quip_3" to "Nice try. I'm a settings page, not a genie.",
    "bin0culars_assistant_quip_4" to "That's above my pay grade. My pay grade is Reddit settings.",
    "bin0culars_assistant_quip_5" to "I'd help, but I've only ever seen the inside of Reddit.",
    "bin0culars_nav_bar_tabs_how" to "Opens an editor: drag buttons to reorder, tap Remove to hide one, use Add to bring back Search, Chat, Create or Inbox, or add a community shortcut. Restart Reddit after saving.",
    "bin0culars_text_size_how" to "Opens Reddit's text size slider with finer steps from 85% to 200%.",
)

private data class BuiltInSettingStrings(
    val id: String,
    val title: String,
    val path: String,
    val does: String,
)

private val BUILTIN_SETTINGS = listOf(
    BuiltInSettingStrings(
        "dark_mode",
        "Dark mode",
        "Settings › Dark mode › Dark mode",
        "Switches Reddit between light and dark.",
    ),
    BuiltInSettingStrings(
        "auto_dark_mode",
        "Auto Dark Mode",
        "Settings › Dark mode › Auto Dark Mode",
        "Follows your phone's dark mode or switches at sunrise and sunset.",
    ),
    BuiltInSettingStrings(
        "themes",
        "Light theme and Dark theme",
        "Settings › Dark mode › Light theme / Dark theme",
        "Picks Reddit's colour theme, such as Night or Midnight (AMOLED).",
    ),
    BuiltInSettingStrings(
        "default_view",
        "Default view",
        "Settings › View options › Default view",
        "Shows feeds as large cards or compact rows.",
    ),
    BuiltInSettingStrings(
        "thumbnails",
        "Thumbnails",
        "Settings › View options › Thumbnails",
        "Always shows, never shows or follows the community for post thumbnails.",
    ),
    BuiltInSettingStrings(
        "show_mature",
        "Show mature content",
        "Settings › View options › Show mature content",
        "Shows or hides mature (NSFW) posts. You need to confirm you're over 18.",
    ),
    BuiltInSettingStrings(
        "blur_mature",
        "Blur mature media",
        "Settings › View options › Blur mature media until you tap to view it",
        "Blurs mature images and videos until you tap them.",
    ),
    BuiltInSettingStrings(
        "low_data",
        "Low data mode",
        "Settings › Data usage › Low data mode",
        "Uses less data for videos, images and animations.",
    ),
    BuiltInSettingStrings(
        "text_size",
        "Increase text size",
        "Settings › Accessibility › Increase text size",
        "Makes Reddit's text bigger or smaller.",
    ),
    BuiltInSettingStrings(
        "autoplay_videos",
        "Autoplay video previews",
        "Settings › Accessibility › Media and animations › Autoplay video previews",
        "Plays videos automatically always, only on Wi-Fi or never.",
    ),
    BuiltInSettingStrings(
        "autoplay_gifs",
        "Autoplay animated images",
        "Settings › Accessibility › Media and animations › Autoplay animated images",
        "Plays GIFs automatically.",
    ),
    BuiltInSettingStrings(
        "reduce_motion",
        "Reduce motion",
        "Settings › Accessibility › Media and animations › Reduce motion",
        "Cuts non-essential animations and screen transitions.",
    ),
    BuiltInSettingStrings(
        "language",
        "Language and translations",
        "Settings › Language settings › Language and translations",
        "Sets the app language, the languages you read and translations.",
    ),
    BuiltInSettingStrings(
        "open_links",
        "Open links",
        "Settings › Advanced › Open links",
        "Opens web links inside Reddit or in your default browser.",
    ),
    BuiltInSettingStrings(
        "comment_sort",
        "Default comment sort",
        "Settings › Advanced › Default comment sort",
        "Sorts comments by Best, Top, New, Old and more by default.",
    ),
    BuiltInSettingStrings(
        "comment_jump",
        "Comment jump button",
        "Settings › Advanced › Comment jump button",
        "Shows the button that jumps to the next top-level comment.",
    ),
    BuiltInSettingStrings(
        "keyword_highlights",
        "Comment keyword highlights",
        "Settings › Advanced › Comment keyword highlights",
        "Highlights keywords in comments that you can tap to search.",
    ),
    BuiltInSettingStrings(
        "image_attribution",
        "Saved image attribution",
        "Settings › Advanced › Saved image attribution",
        "Adds Reddit attribution to images you save or share.",
    ),
    BuiltInSettingStrings(
        "notifications",
        "Notifications",
        "Settings › Account settings › Manage notifications",
        "Picks which messages and activity send you push or inbox notifications.",
    ),
    BuiltInSettingStrings(
        "chat_permissions",
        "Chat permissions",
        "Settings › Account settings › Chat permissions",
        "Controls who can send you chats and chat requests.",
    ),
    BuiltInSettingStrings(
        "muted_communities",
        "Muted communities",
        "Settings › Account settings › Manage muted communities",
        "Lists communities you've muted so they stay out of your feeds.",
    ),
    BuiltInSettingStrings(
        "blocked_accounts",
        "Blocked accounts",
        "Settings › Account settings › Manage blocked accounts",
        "Lists and unblocks accounts you've blocked.",
    ),
    BuiltInSettingStrings(
        "account",
        "Account settings",
        "Settings › Account settings",
        "Email, password, connected accounts and location.",
    ),
)

private val settingsAssistantManifestPatch =
    patch {
        execute {
            resourceXml("AndroidManifest.xml").use { manifest ->
                val hasPermission = manifest.root.children.any {
                    it.tag == "uses-permission" &&
                        it.attribute("android:name") == PERMISSION_AICORE_BIND_SERVICE
                }
                if (!hasPermission) {
                    manifest.root.appendChild("uses-permission") {
                        setAttribute("android:name", PERMISSION_AICORE_BIND_SERVICE)
                    }
                }
            }
        }
    }

@Suppress("unused")
val settingsAssistantPatch =
    patch(
        name = "Mods AI search",
        description = "AI search in the bin0culars mods search bar: describe what you want and on-device Gemini Nano, or a downloaded AI model on other phones, finds the settings, including Reddit's own. Can open a pre-filled GitHub feature request.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        dependsOn(binocularsModsSettingsPatch, settingsAssistantManifestPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "settings_assistant",
                    section = ABOUT,
                    title = "AI search",
                    summary = "Adds AI results to the bin0culars mods search. Gemini Nano on phones that have it; on other 64-bit phones a one-time 186 MB download from Hugging Face and Google (Wi-Fi only) finds settings by meaning.",
                    default = true,
                    restartRequired = false,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "github_link",
                    section = ABOUT,
                    title = "bin0culars-patches on GitHub",
                    summary = "Source code, release notes and feature requests",
                    customRow = "app.bin0culars.extension.reddit.settings.GitHubLinkRow",
                ),
            )
            for ((name, value) in ASSISTANT_STRINGS) {
                addBinocularsModsString(name, value)
            }
            for (entry in BUILTIN_SETTINGS) {
                addBinocularsModsString("bin0culars_builtin_${entry.id}_title", entry.title)
                addBinocularsModsString("bin0culars_builtin_${entry.id}_path", entry.path)
                addBinocularsModsString("bin0culars_builtin_${entry.id}_does", entry.does)
            }
        }
    }
