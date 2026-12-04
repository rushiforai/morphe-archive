/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5609
 * https://github.com/MorpheApp/morphe-patches/pull/5671
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-02.
 */

package app.morphe.patches.music.interaction.discordrpc

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.sharedExtensionPatch
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.ResourceUtils
import app.morphe.patches.music.utils.settings.ResourceUtils.addPreferenceCategory
import app.morphe.patches.music.utils.settings.ResourceUtils.editPreferenceCategory
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.patches.music.video.information.videoInformationPatch
import app.morphe.patches.shared.misc.media.MediaSessionSetMetadataFingerprint
import app.morphe.patches.shared.misc.media.MediaSessionSetPlaybackStateFingerprint
import app.morphe.patches.shared.misc.media.hookMediaSessionArgument
import app.morphe.patches.shared.misc.settings.preference.InputType
import app.morphe.util.adoptChild
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val EXTENSION_PACKAGE = "app.morphe.extension.music.patches.discordrpc"
private const val EXTENSION_CLASS = "Lapp/morphe/extension/music/patches/discordrpc/DiscordRpcPatch;"
private const val LOGIN_ACTIVITY_CLASS_NAME = "$EXTENSION_PACKAGE.DiscordLoginActivity"
private const val LOGIN_REDIRECT_ACTIVITY_CLASS_NAME = "$EXTENSION_PACKAGE.DiscordLoginRedirectActivity"
private const val ACCOUNT_PREFERENCE =
    "app.morphe.extension.music.settings.preference.DiscordAccountPreference"

/**
 * The redirect of the Discord login page. These must match the redirect URI that the Discord application
 * allows, which DiscordApplication.java in the extension holds as well.
 */
private const val REDIRECT_SCHEME = "morphediscord"
private const val REDIRECT_HOST = "oauth2"
private const val REDIRECT_PATH = "/callback"

private const val DISCORD_PACKAGE = "com.discord"

private const val ENABLED = "morphe_music_discord_rpc_enabled"

/**
 * Adds the manifest entries of the Discord login, and the Discord Rich Presence screen.
 *
 * The screen has an own top level entry like Scrobbling. Its settings depend on the enable switch, but the
 * account row does not, so the user can log in before turning the presence on.
 */
private val discordRpcResourcePatch = resourcePatch {
    dependsOn(settingsPatch)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            addDiscordAppQuery(manifest)
            addLoginActivities(manifest)
        }

        fun Element.addSwitch(key: String, defaultValue: String, summary: Boolean = true) =
            adoptChild(ResourceUtils.SWITCH_PREFERENCE_TAG_NAME) {
                setAttribute("android:key", key)
                setAttribute("android:title", "@string/${key}_title")
                if (summary) setAttribute("android:summary", "@string/${key}_summary")
                setAttribute("android:defaultValue", defaultValue)
                setAttribute("android:dependency", ENABLED)
            }

        fun Element.addText(key: String) =
            adoptChild(ResourceUtils.TEXT_PREFERENCE_TAG_NAME) {
                setAttribute("android:key", key)
                setAttribute("android:title", "@string/${key}_title")
                setAttribute("android:summary", "@string/${key}_summary")
                setAttribute("android:inputType", InputType.TEXT.type)
                setAttribute("android:dependency", ENABLED)
            }

        fun Element.addCategory(key: String, titleKey: String, block: Element.() -> Unit) =
            adoptChild(ResourceUtils.PREFERENCE_CATEGORY_TAG_NAME) {
                setAttribute("android:key", key)
                setAttribute("android:title", "@string/$titleKey")
                block()
            }

        addPreferenceCategory(CategoryType.DISCORD_RPC.value)
        editPreferenceCategory(CategoryType.DISCORD_RPC.value) {
            adoptChild(ResourceUtils.SWITCH_PREFERENCE_TAG_NAME) {
                setAttribute("android:key", ENABLED)
                setAttribute("android:title", "@string/${ENABLED}_title")
                setAttribute("android:summary", "@string/${ENABLED}_summary")
                setAttribute("android:defaultValue", "false")
            }

            // The account preference owns its dialog and summary. Its key differs from the token settings,
            // otherwise the settings fragment tries to sync it like a plain preference.
            adoptChild(ACCOUNT_PREFERENCE) {
                setAttribute("android:key", "morphe_music_discord_rpc_account")
                setAttribute("android:title", "@string/morphe_music_discord_rpc_account_title")
                setAttribute("android:selectable", "true")
            }

            addCategory(
                "morphe_music_discord_rpc_display_category",
                "morphe_music_discord_rpc_display_category_title",
            ) {
                addSwitch("morphe_music_discord_rpc_show_timestamps", "true")
                addSwitch("morphe_music_discord_rpc_show_album", "false")
                addSwitch("morphe_music_discord_rpc_show_buttons", "true")
                addSwitch("morphe_music_discord_rpc_hide_when_paused", "true")
                addSwitch("morphe_music_discord_rpc_metadata_cleanup", "true")
            }

            addCategory(
                "morphe_music_discord_rpc_templates_category",
                "morphe_music_discord_rpc_templates_category_title",
            ) {
                adoptChild(ResourceUtils.LIST_PREFERENCE_TAG_NAME) {
                    setAttribute("android:key", "morphe_music_discord_rpc_activity_name")
                    setAttribute("android:title", "@string/morphe_music_discord_rpc_activity_name_title")
                    setAttribute("android:entries", "@array/morphe_music_discord_rpc_activity_name_entries")
                    setAttribute("android:entryValues", "@array/morphe_music_discord_rpc_activity_name_entry_values")
                    setAttribute("android:dependency", ENABLED)
                }
                addText("morphe_music_discord_rpc_details_template")
                addText("morphe_music_discord_rpc_state_template")
                addText("morphe_music_discord_rpc_button_label")
            }

            // RVX Music categories carry a title, so the existing "About" string is reused like the
            // Scrobbling screen does.
            addCategory("morphe_music_discord_rpc_about_category", "morphe_music_crossfade_about_title") {
                adoptChild("Preference") {
                    setAttribute("android:key", "morphe_music_discord_rpc_about")
                    setAttribute("android:summary", "@string/morphe_music_discord_rpc_about_summary")
                    setAttribute("android:selectable", "false")
                }
            }
        }
    }
}

/**
 * Since Android 11, the Discord app and its RPC service are only visible if declared.
 */
private fun addDiscordAppQuery(manifest: Document) {
    val queries = manifest.getElementsByTagName("queries").item(0)
        ?: manifest.createElement("queries").also { manifest.documentElement.appendChild(it) }
    val packages = manifest.getElementsByTagName("package")
    val declared = (0 until packages.length).any {
        (packages.item(it) as Element).getAttribute("android:name") == DISCORD_PACKAGE
    }
    if (declared) return

    queries.appendChild(
        manifest.createElement("package").apply {
            setAttribute("android:name", DISCORD_PACKAGE)
        }
    )
}

private fun addLoginActivities(manifest: Document) {
    val application = manifest.getElementsByTagName("application").item(0)

    // Opens the Discord login page in the browser, and stays below it.
    application.appendChild(
        manifest.createElement("activity").apply {
            setAttribute("android:name", LOGIN_ACTIVITY_CLASS_NAME)
            setAttribute("android:exported", "false")
            setAttribute("android:excludeFromRecents", "true")
            setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
        }
    )

    // Receives the redirect of the Discord login page.
    application.appendChild(
        manifest.createElement("activity").apply {
            setAttribute("android:name", LOGIN_REDIRECT_ACTIVITY_CLASS_NAME)
            setAttribute("android:exported", "true")
            setAttribute("android:excludeFromRecents", "true")
            setAttribute("android:noHistory", "true")
            // The activity finishes before it is shown.
            setAttribute("android:theme", "@android:style/Theme.NoDisplay")
            appendChild(
                manifest.createElement("intent-filter").apply {
                    appendChild(manifest.createElement("action").apply {
                        setAttribute("android:name", "android.intent.action.VIEW")
                    })
                    appendChild(manifest.createElement("category").apply {
                        setAttribute("android:name", "android.intent.category.DEFAULT")
                    })
                    appendChild(manifest.createElement("category").apply {
                        setAttribute("android:name", "android.intent.category.BROWSABLE")
                    })
                    appendChild(manifest.createElement("data").apply {
                        setAttribute("android:scheme", REDIRECT_SCHEME)
                        setAttribute("android:host", REDIRECT_HOST)
                        setAttribute("android:path", REDIRECT_PATH)
                    })
                }
            )
        }
    )
}

@Suppress("unused")
val discordRpcPatch = bytecodePatch(
    name = "Discord Rich Presence",
    description = "Adds an option to show the playing track on your Discord profile."
) {
    dependsOn(
        discordRpcResourcePatch,
        sharedExtensionPatch,
        settingsPatch,
        videoInformationPatch,
    )

    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    execute {
        MediaSessionSetPlaybackStateFingerprint.hookMediaSessionArgument(
            "$EXTENSION_CLASS->onSetPlaybackState(Landroid/media/session/PlaybackState;)V"
        )

        MediaSessionSetMetadataFingerprint.hookMediaSessionArgument(
            "$EXTENSION_CLASS->onSetMetadata(Landroid/media/MediaMetadata;)V"
        )
    }
}
