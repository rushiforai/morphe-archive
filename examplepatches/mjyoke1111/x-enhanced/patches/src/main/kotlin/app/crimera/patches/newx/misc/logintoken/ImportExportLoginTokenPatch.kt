package app.crimera.patches.newx.misc.logintoken

import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAll
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXAction
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string

private const val COMMON_API_SCOPE = "Lcom/x/common/api/"
private const val STRING_DESCRIPTOR = "Ljava/lang/String;"
private const val LOGIN_TOKEN_MANAGER_DESCRIPTOR = "$EXTENSION_PACKAGE/misc/LoginTokenManager;"

/**
 * Verifies that NewX still stores account credentials in Android's `AccountManager` under the
 * expected `AccountStorageKeys` schema (`account_user_id`, `com.twitter.android.username`,
 * `com.twitter.android.name`, `com.twitter.android.oauth.token`, and
 * `com.twitter.android.oauth.token.secret`). Fails closed if a future release migrates away from
 * standard `AccountManager` OAuth storage.
 */
private object AccountStorageKeysToStringFingerprint : Fingerprint(
    definingClass = COMMON_API_SCOPE,
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters =
        listOf(
            string(
                "AccountStorageKeys(currentUserIdKey=current_user_id, " +
                    "userIdKey=account_user_id, " +
                    "userNameKey=com.twitter.android.username, " +
                    "nameKey=com.twitter.android.name, " +
                    "oAuthTokenKey=com.twitter.android.oauth.token, " +
                    "oAuthTokenSecretKey=com.twitter.android.oauth.token.secret, " +
                    "knownDeviceTokenKey=",
            ),
        ),
)

@Suppress("unused")
val importExportNewXLoginTokenPatch =
    patch(
        name = "NewX: Import & export login token",
        description = "Adds an Advanced settings action to export or import your NewX OAuth login token as JSON.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXExtensionPatch)

        newXAction(
            id = "newx.advanced.login_token",
            category = Categories.ADVANCED,
            strings = settingStrings("piko_newx_login_token"),
            order = 230,
            handlerClassDescriptor = LOGIN_TOKEN_MANAGER_DESCRIPTOR,
        )

        execute {
            requireExactlyOne(
                "NewX AccountStorageKeys AccountManager schema",
                AccountStorageKeysToStringFingerprint.scopedMatchAll(),
            )
        }
    }
