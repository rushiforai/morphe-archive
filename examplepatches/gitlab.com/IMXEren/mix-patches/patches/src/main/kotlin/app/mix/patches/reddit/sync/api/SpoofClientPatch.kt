/*
 * Copyright 2026 wchill, IMXEren.
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.api

import app.mix.patches.reddit.sync.settings.OAUTH_CLIENT_SETTINGS
import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.settings.references
import app.mix.patches.reddit.sync.settings.settingsPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val REDREADER_CLIENT_ID = "gv4B538nGgUq6tEJnTa0Hy".reversed()
private const val REDREADER_REDIRECT_URI = "redreader://rr_oauth_redir"
private const val REDREADER_USER_AGENT = "org.quantumbadger.redreader/1.25.1"

@Suppress("unused")
val spoofClientPatch = patch(
    name = "Spoof client",
    description = "Restores functionality of the app by using custom client ID. Configure the client in Morphe Settings.",
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(settingsPatch)

    val clientId by stringOption(key = "clientId", default = "Default", title = "Default client ID", required = false)
    val redirectUri by stringOption(key = "redirectUri", default = REDREADER_REDIRECT_URI, title = "Default redirect URI", required = false)
    val userAgent by stringOption(key = "userAgent", default = REDREADER_USER_AGENT, title = "Default User-Agent", required = false)

    execute {
        listOf(
            "defaultClientId" to (clientId?.takeUnless { it == "Default" } ?: REDREADER_CLIENT_ID),
            "defaultUserAgent" to (userAgent ?: REDREADER_USER_AGENT),
            "defaultRedirectUri" to (redirectUri ?: REDREADER_REDIRECT_URI),
        ).forEach { (name, value) ->
            val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
            mutableClassDefBy(OAUTH_CLIENT_SETTINGS).define(
                name, emptyList(), "Ljava/lang/String;",
                """
                    const-string v0, "$escaped"
                    return-object v0
                """.trimIndent(),
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            )
        }

        installOAuthLogin()
        installAccountBridge()
        disablePiracyCheck()
        installTokenRequests()
        installLoginLifecycle()
    }
}

/** Delegates login URL, redirect and UA decisions to the saved client settings. */
private fun installOAuthLogin() {
    val loginHelper = classDefBy(BearerTokenFingerprint.method.definingClass)
    mutableClassDefBy(loginHelper).define(
        BearerTokenFingerprint.method.name, emptyList(), "Ljava/lang/String;",
        """
            invoke-static {}, $OAUTH_CLIENT_SETTINGS->basicAuthorization()Ljava/lang/String;
            move-result-object v0
            return-object v0
        """.trimIndent(),
        BearerTokenFingerprint.method.accessFlags,
    )

    val authorize = AuthorizationUrlFingerprint.method
    val state = authorize.references().first {
        it.definingClass == loginHelper.type && it.parameterTypes == listOf("Landroid/content/Context;")
    }
    val scopes = authorize.implementation!!.instructions.mapNotNull {
        it.getReference<StringReference>()?.string
    }.single { it.contains("&scope=") }.substringAfter("&scope=")
    mutableClassDefBy(loginHelper).define(
        authorize.name, listOf("Landroid/content/Context;"), "Ljava/lang/String;",
        """
            invoke-static {p0}, $state
            move-result-object v0
            const-string v1, "$scopes"
            invoke-static {v0, v1}, $OAUTH_CLIENT_SETTINGS->authorizeUrl(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            return-object v0
        """.trimIndent(),
        authorize.accessFlags,
    )
    val redirect = RedirectUriFingerprint.method
    mutableClassDefBy(redirect.definingClass).define(
        redirect.name, emptyList(), "Ljava/lang/String;",
        """
            invoke-static {}, $OAUTH_CLIENT_SETTINGS->redirectUri()Ljava/lang/String;
            move-result-object v0
            return-object v0
        """.trimIndent(),
        redirect.accessFlags,
    )
    val check = loginHelper.methods.single {
        it.parameterTypes == listOf("Ljava/lang/String;") && it.returnType == "Z"
    }
    mutableClassDefBy(loginHelper).define(
        check.name, listOf("Ljava/lang/String;"), "Z",
        """
            invoke-static {p0}, $OAUTH_CLIENT_SETTINGS->isRedirect(Ljava/lang/String;)Z
            move-result v0
            return v0
        """.trimIndent(),
        check.accessFlags,
    )
    val agent = UserAgentFingerprint.method
    mutableClassDefBy(agent.definingClass).define(
        agent.name, emptyList(), "Ljava/lang/String;",
        """
            invoke-static {}, $OAUTH_CLIENT_SETTINGS->userAgent()Ljava/lang/String;
            move-result-object v0
            return-object v0
        """.trimIndent(),
        agent.accessFlags,
    )
}

/** Resolves Sync's current-account methods and account-picker URI without obfuscated names. */
private fun installAccountBridge() {
    val account = classDefBy { it.sourceFile == "AccountSingleton.java" }
    val instance = account.methods.single {
        it.parameterTypes.isEmpty() && it.returnType == account.type &&
            it.accessFlags and AccessFlags.STATIC.value != 0
    }
    val update = account.methods.single {
        it.parameterTypes == listOf("Ljava/lang/String;", "Ljava/lang/String;", "Z") && it.returnType == "V"
    }
    val username = update.references().first {
        it.definingClass == account.type && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
    }
    mutableClassDefBy(OAUTH_CLIENT_SETTINGS).define(
        "updateCachedRefreshToken", listOf("Ljava/lang/String;"), "V",
        """
            invoke-static {}, ${account.type}->${instance.name}()${account.type}
            move-result-object v0
            invoke-virtual {v0}, $username
            move-result-object v1
            const/4 v2, 0x1
            invoke-virtual {v0, v1, p0, v2}, ${account.type}->${update.name}(Ljava/lang/String;Ljava/lang/String;Z)V
            return-void
        """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
    )
    val provider = classDefBy {
        it.sourceFile == "RedditProvider.java" && it.type.endsWith("/RedditProvider;")
    }
    val picker = classDefBy {
        it.sourceFile == "AccountPickerFragment.java" && it.type.endsWith("/AccountPickerFragment;")
    }
    val accountList = picker.methods.single { method ->
        method.implementation?.instructions?.any {
            it.getReference<StringReference>()?.string == "account_refresh_token"
        } == true
    }
    val accountsUri = accountList.implementation!!.instructions
        .mapNotNull { it.getReference<FieldReference>() }
        .single { it.definingClass == provider.type && it.type == "Landroid/net/Uri;" }
    mutableClassDefBy(OAUTH_CLIENT_SETTINGS).define(
        "accountsUri", emptyList(), "Landroid/net/Uri;",
        """
            sget-object v0, $accountsUri
            return-object v0
        """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
    )
}

private fun disablePiracyCheck() {
    PiracyDetectionFingerprint.methodOrNull?.returnEarly()
}

/** Separates token-request caching and records responses for the client settings bridge. */
private fun installTokenRequests() {
    listOf(
        "OAuthAccessTokenRequest.java", "OAuthLoggedOutTokenExchangeRequest.java",
        "OAuthTempTokenExchangeRequest.java", "OAuthTokenExchangeRequest.java",
    ).forEach { source ->
        val tokenRequest = mutableClassDefBy { it.sourceFile == source }
        tokenRequest.methods.filter { it.name == "<init>" }.forEach { constructor ->
            constructor.implementation!!.instructions.toList().forEachIndexed { index, instruction ->
                if (instruction.getReference<StringReference>()?.string == "https://ssl.reddit.com/api/v1/access_token") {
                    val register = (instruction as OneRegisterInstruction).registerA
                    constructor.replaceInstruction(
                        index,
                        "const-string v$register, \"https://oauth.reddit.com/api/v1/access_token\""
                    )
                }
            }
        }
        tokenRequest.define(
            "getCacheKey", emptyList(), "Ljava/lang/String;",
            """
                invoke-static {p0}, $OAUTH_CLIENT_SETTINGS->tokenCacheKey(Lcom/android/volley/Request;)Ljava/lang/String;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )
    }
    listOf("OAuthAccessTokenRequest.java", "OAuthTempTokenExchangeRequest.java").forEach { source ->
        val token = mutableClassDefBy { it.sourceFile == source }
        token.methods.single { it.name == "parseNetworkResponse" }.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $OAUTH_CLIENT_SETTINGS->recordTokenResponse(Lcom/android/volley/Request;Lcom/android/volley/NetworkResponse;)V",
        )
    }
    mutableClassDefBy(OAUTH_CLIENT_SETTINGS).define(
        "enabled", emptyList(), "Z",
        """
            const/4 v0, 0x1
            return v0
        """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
    )
}

/** Clears pending OAuth state when Sync destroys the login fragment. */
private fun installLoginLifecycle() {
    val loginHelper = classDefBy(BearerTokenFingerprint.method.definingClass)
    val authorize = AuthorizationUrlFingerprint.method
    val login = classDefBy { candidate ->
        candidate.sourceFile == "OAuthLoginFragment.java" && candidate.methods.any { method ->
            method.implementation != null && method.references().any { reference ->
                reference.definingClass == loginHelper.type && reference.name == authorize.name
            }
        }
    }
    mutableClassDefBy(OAUTH_CLIENT_SETTINGS).define(
        "loginFragmentClass", emptyList(), "Ljava/lang/Class;",
        """
            const-class v0, ${login.type}
            return-object v0
        """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
    )
    val fragment = mutableClassDefBy("Landroidx/fragment/app/Fragment;")
    val destroyDispatcher = fragment.methods.single {
        it.implementation?.instructions?.any { instruction ->
            instruction.getReference<StringReference>()?.string?.contains("did not call through to super.onDestroyView()") == true
        } == true
    }
    val destroyReference = destroyDispatcher.references().single {
        it.definingClass == fragment.type && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
    fragment.methods.single { it.name == destroyReference.name }.addInstructions(
        0, "invoke-static/range {p0 .. p0}, $OAUTH_CLIENT_SETTINGS->endLoginFor(Ljava/lang/Object;)V",
    )
}
