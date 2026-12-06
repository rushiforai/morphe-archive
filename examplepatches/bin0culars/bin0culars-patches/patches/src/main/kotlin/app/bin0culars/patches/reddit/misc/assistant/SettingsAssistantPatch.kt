package app.bin0culars.patches.reddit.misc.assistant

import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsString
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val PERMISSION_AICORE_BIND_SERVICE =
    "com.google.android.apps.aicore.service.BIND_SERVICE"

private val ASSISTANT_STRINGS = listOf(
    "bin0culars_assistant_enabled" to "1",
    "bin0culars_assistant_title" to "Describe what you want to do",
    "bin0culars_assistant_summary_gemini" to "Gemini finds the right settings for you",
    "bin0culars_assistant_summary_search" to "Find the right settings by describing them",
    "bin0culars_assistant_hint" to "e.g. make the bottom bar see-through, stop videos autoplaying",
    "bin0culars_assistant_send" to "Send",
    "bin0culars_assistant_downloading" to "Getting Gemini ready… %d%%",
    "bin0culars_assistant_downloading_starting" to "Getting Gemini ready…",
    "bin0culars_assistant_looking" to "Looking in %1\$s…",
    "bin0culars_assistant_unavailable" to "Smart answers need a phone with Gemini Nano. Using search instead.",
    "bin0culars_assistant_request_other" to "Not what you meant? Request a feature on GitHub",
    "bin0culars_assistant_no_match" to "bin0culars mods can't do that yet",
    "bin0culars_assistant_request_cta" to "Request it on GitHub",
    "bin0culars_assistant_github_help" to "Opens GitHub with your text filled in. You can edit it before posting.",
    "bin0culars_assistant_reason_match" to "Matches “%s”",
    "bin0culars_assistant_linked_reason" to "Mentioned by %1\$s above",
    "bin0culars_assistant_more" to "Other settings that might help",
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
        name = "Settings assistant",
        description = "Adds \"Describe what you want to do\" to the top of bin0culars mods: type what you want and on-device Gemini Nano (or search on other phones) finds the settings. Can open a pre-filled GitHub feature request.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        dependsOn(binocularsModsSettingsPatch, settingsAssistantManifestPatch)
        extendWith("extensions/extension.mpe")

        execute {
            for ((name, value) in ASSISTANT_STRINGS) {
                addBinocularsModsString(name, value)
            }
        }
    }
