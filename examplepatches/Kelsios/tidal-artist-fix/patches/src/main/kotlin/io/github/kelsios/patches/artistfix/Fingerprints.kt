package io.github.kelsios.patches.artistfix

import app.morphe.patcher.Fingerprint

internal const val OFFLINE_MODE_ITEM = "Lcom/aspiro/wamp/settings/items/profile/SettingsItemOfflineMode;"
internal const val HTTP_CLIENT_BUILDER = "Lokhttp3/OkHttpClient\$Builder;"

internal object AppOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/App;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

/** Every network client of the app is made here, after all others have added what they want to it. */
internal object HttpClientBuildFingerprint : Fingerprint(
    definingClass = HTTP_CLIENT_BUILDER,
    name = "build",
    parameters = emptyList(),
    returnType = "Lokhttp3/OkHttpClient;",
)

/** Puts the list of TIDAL's settings together. */
internal object SettingsItemsFingerprint : Fingerprint(
    parameters = emptyList(),
    returnType = "Ljava/util/List;",
    custom = { _, classDef ->
        classDef.fields.any { it.type == OFFLINE_MODE_ITEM } && classDef.methods.any {
            it.returnType == "Lio/reactivex/Observable;" && it.parameterTypes.isEmpty()
        }
    },
)
