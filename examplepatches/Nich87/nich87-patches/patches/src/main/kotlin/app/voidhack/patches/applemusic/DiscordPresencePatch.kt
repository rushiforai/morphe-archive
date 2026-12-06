package app.voidhack.patches.applemusic

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val SESSION = "Landroid/media/session/MediaSession;"
private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val PRESENCE = "Lapp/voidhack/extension/applemusic/discord/DiscordPresence;"
private const val SETTINGS = "Lapp/voidhack/extension/applemusic/library/DiscordSettings;"
private const val ARTWORK = "Lapp/voidhack/extension/applemusic/discord/DiscordArtwork;"

// Media3 has separate platform session factories for the two Android constructor signatures.
private class PlaybackSessionFactory(constructorParameters: List<String>) : Fingerprint(
    parameters = listOf(CONTEXT_TYPE, "Ljava/lang/String;", "Landroid/os/Bundle;"),
    returnType = SESSION,
    filters = listOf(methodCall(definingClass = SESSION, name = "<init>", parameters = constructorParameters)),
)

private val discordPresenceHooks = bytecodePatch {
    dependsOn(appleMusicLibraryBindings)
    execute {
        val provider = mutableClassDefBy("Lcom/apple/android/music/provider/ArtworkContentProvider;")
        val artwork = mutableClassDefBy(ARTWORK)
        for ((name, lastRegister) in mapOf("resolveLibraryArtwork" to 5, "cachedArtwork" to 2)) {
            val hook = artwork.methods.single { it.name == name }
            val lookup = provider.methods.single { it.parameterTypes == hook.parameterTypes && it.returnType == hook.returnType }
            hook.addInstructions(0, """
                invoke-static/range {p0 .. p$lastRegister}, $lookup
                move-result-object p0
                return-object p0
            """)
        }
        val (factory, methodName) = when (packageMetadata.versionName) {
            "7.0.0" -> "LFi/N;" to "n"
            "7.0.1" -> "LBh/b;" to "j"
            else -> "LC4/f;" to "h"
        }
        val mutableStateOf = mutableClassDefBy(factory).methods.single {
            it.name == methodName && it.parameterTypes == listOf("Ljava/lang/Object;")
        }
        mutableClassDefBy(SETTINGS).methods.single { it.name == "mutableState" }.addInstructions(0, """
            invoke-static {p0}, $mutableStateOf
            move-result-object p0
            return-object p0
        """)
        val parameters = listOf(CONTEXT_TYPE, "Ljava/lang/String;")
        for (signature in listOf(parameters, parameters + "Landroid/os/Bundle;")) {
            val factory = PlaybackSessionFactory(signature)
            val method = factory.method
            val index = factory.instructionMatches.first().index
            val call = method.instructions[index] as FiveRegisterInstruction
            method.addInstruction(index + 1,
                "invoke-static {v${call.registerD}, v${call.registerC}}, $PRESENCE->observe(${CONTEXT_TYPE}$SESSION)V")
        }
        LibrarySettingsCreated.method.addInstruction(0,
            "invoke-static/range {p0 .. p0}, Lapp/voidhack/extension/applemusic/library/LibrarySettings;->attach(Ljava/lang/Object;)V")
        LibrarySettingsItems.method.apply {
            instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.reversed().forEach { (i, insn) ->
                val register = (insn as OneRegisterInstruction).registerA
                addInstructions(i, """
                    invoke-static/range {v$register .. v$register}, $SETTINGS->withPreferences(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$register
                """)
            }
        }
    }
}

@Suppress("unused")
val discordPresencePatch = resourcePatch(
    name = "Discord Rich Presence",
    description = "Shares playback on Discord using local IPC or OAuth, with optional song and project buttons.",
    default = false,
) {
    compatibleWith(appleMusicCompatibility)
    dependsOn(discordPresenceHooks)
    val applicationId by stringOption(
        key = "applicationId",
        default = "1578746577605103749",
        title = "Discord Application ID",
        description = "Default application for Rich Presence. You can override this ID in Apple Music settings.",
        required = true,
        validator = { it != null && it.matches(Regex("[1-9][0-9]{0,19}")) && it.toULongOrNull() != null },
    )
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val queries = root.getElementsByTagName("queries").item(0)
                ?: root.appendChild(manifest.createElement("queries"))
            queries.appendChild(manifest.createElement("package").apply {
                setAttribute("android:name", "com.discord")
            })
            queries.appendChild(manifest.createElement("intent").apply {
                appendChild(manifest.createElement("action").apply {
                    setAttribute("android:name", "android.support.customtabs.action.CustomTabsService")
                })
            })
            val app = root.getElementsByTagName("application").item(0)
            val login = "app.voidhack.extension.applemusic.discord.DiscordLoginActivity"
            app.appendChild(manifest.createElement("activity").apply {
                setAttribute("android:name", login)
                setAttribute("android:exported", "false")
                setAttribute("android:excludeFromRecents", "true")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            })
            app.appendChild(manifest.createElement("activity-alias").apply {
                setAttribute("android:name", "app.voidhack.extension.applemusic.discord.DiscordCallback")
                setAttribute("android:targetActivity", login)
                setAttribute("android:exported", "true")
                appendChild(manifest.createElement("intent-filter").apply {
                    appendChild(manifest.createElement("action").apply { setAttribute("android:name", "android.intent.action.VIEW") })
                    listOf("DEFAULT", "BROWSABLE").forEach { category ->
                        appendChild(manifest.createElement("category").apply { setAttribute("android:name", "android.intent.category.$category") })
                    }
                    appendChild(manifest.createElement("data").apply { setAttribute("android:scheme", "discord-${checkNotNull(applicationId)}") })
                })
            })
        }
        for (directory in listOf("values", "values-ja")) {
            val japanese = directory == "values-ja"
            document("res/$directory/strings.xml").use { strings ->
                fun appendString(name: String, value: String) {
                    strings.documentElement.appendChild(strings.createElement("string").apply {
                        setAttribute("name", name)
                        textContent = value
                    })
                }
                appendString("voidhack_discord_share", if (japanese) "Discord に再生状況を共有" else "Share playback on Discord")
                appendString("voidhack_discord_id_title", if (japanese) "アプリケーション ID" else "Application ID")
                appendString("voidhack_discord_id_hint", if (japanese) "空欄で保存すると既定の ID に戻ります。" else "Leave blank to use the default ID.")
                appendString("voidhack_discord_invalid_id", if (japanese) "有効な Discord アプリケーション ID を入力してください。" else "Enter a valid Discord application ID.")
                val labels = mapOf(
                    "hide_paused" to ("一時停止中は非表示" to "Hide when paused"),
                    "display_text" to ("再生状況の表示テキスト" to "Playback text"),
                    "playback_label" to ("見出し（〜を再生中）" to "Heading (Listening to …)"),
                    "details_format" to ("1行目（曲名）" to "First line (song title)"),
                    "state_format" to ("2行目（アーティスト名）" to "Second line (artist)"),
                    "large_text_format" to ("ジャケットの説明（アルバム名）" to "Artwork text (album)"),
                    "small_text_format" to ("小アイコンの説明（再生状態）" to "Icon text (playback status)"),
                    "insert_fields" to ("タップして挿入" to "Tap to insert"),
                    "token_title" to ("曲名" to "Song title"),
                    "token_artist" to ("アーティスト名" to "Artist"),
                    "token_album" to ("アルバム名" to "Album"),
                    "token_applemusic" to ("曲のリンク" to "Song link"),
                    "token_duration" to ("曲の長さ" to "Track length"),
                    "token_status" to ("再生状態" to "Playback status"),
                    "reset_line" to ("この項目を初期値に戻す" to "Reset this field"),
                    "hidden" to ("非表示" to "Hidden"),
                    "format_hint" to ("見出しを空にすると Apple Music に戻ります。ほかの項目は空欄で非表示になります。" to "An empty heading uses Apple Music. Leave other fields empty to hide their text."),
                    "format_too_long" to ("128文字以内で入力してください。" to "Enter up to 128 characters."),
                    "listen" to ("Apple Musicで聴く" to "Listen on Apple Music"),
                    "listen_toggle" to ("「Apple Musicで聴く」ボタンを表示" to "Show Listen on Apple Music button"),
                    "project_toggle" to ("「Morphe-patches」ボタンを表示" to "Show Morphe-patches button"),
                    "use_oauth" to ("OAuth を使用" to "Use OAuth"),
                    "link" to ("Discord アカウントを連携" to "Link Discord account"),
                    "unlink" to ("Discord アカウントの連携を解除" to "Unlink Discord account"),
                    "connected" to ("連携済み" to "Account linked"),
                    "access_denied" to ("Discord でアクセスが許可されませんでした（access_denied）。" to "Discord did not grant access (access_denied)."),
                    "invalid_scope" to ("Discord が再生状況の権限を認めませんでした（invalid_scope）。Developer Portal で Discord Social SDK の設定を確認してください。" to "Discord rejected the requested permissions (invalid_scope). Check Discord Social SDK in the Developer Portal."),
                    "invalid_request" to ("Discord が認可リクエストを受け付けませんでした（invalid_request）。" to "Discord rejected the authorization request (invalid_request)."),
                    "unauthorized_client" to ("このアプリは Discord の認可を利用できません（unauthorized_client）。" to "Discord has not authorized this application to use this flow (unauthorized_client)."),
                    "invalid_client" to ("Discord がアプリを認識できませんでした（invalid_client）。アプリケーション ID を確認してください。" to "Discord did not recognize the application (invalid_client). Check the application ID."),
                    "authorization_unavailable" to ("Discord で認可を処理できませんでした。時間をおいて再試行してください。" to "Discord could not process authorization. Try again later."),
                    "missing_code" to ("Discord から認可コードが返りませんでした。もう一度連携してください。" to "Discord returned no authorization code. Link your account again."),
                    "not_authorized" to ("Discord の認可が完了しませんでした。" to "Discord authorization did not complete."),
                    "link_failed" to ("連携できませんでした。Discord アプリのリダイレクト URI と Public Client 設定を確認してください。" to "Could not link. Check the redirect URI and Public Client settings in the Discord Developer Portal."),
                    "relink" to ("認可の期限が切れました。再度連携してください。" to "Authorization expired. Link your account again."),
                    "scope_error" to ("Discord が共有を許可しませんでした。アプリの Social SDK の設定を確認してください。" to "Discord denied presence access. Check the Social SDK settings for this application."),
                    "publish_failed" to ("Discord の再生状況を更新できませんでした。" to "Could not update playback on Discord."),
                    "publish_invalid_data" to ("Discord の再生状況のデータを処理できませんでした。" to "Could not process Discord playback data."),
                    "unlink_failed" to ("共有を解除できませんでした。接続を確認して再試行してください。" to "Could not end the session. Check your connection and try again."),
                    "browser_needed" to ("変更した ID で連携するには認証タブ対応のブラウザーが必要です。" to "Linking a custom ID requires a browser that supports Android Auth Tab."),
                )
                for ((key, label) in labels) appendString("voidhack_discord_$key", if (japanese) label.first else label.second)
                if (directory == "values") appendString("voidhack_discord_application_id", checkNotNull(applicationId))
            }
        }
    }
}
