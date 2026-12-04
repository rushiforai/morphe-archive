@file:JvmName("TempUserPatch")

package app.morphe.extension.iscreen.patches

import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import com.rockstreamer.iscreen.util.PreferenceUtil
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import com.rockstreamer.iscreentv.utils.PreferenceUtil as PreferenceUtilTv

private val authToken by lazy {
    val body =
        JSONObject()
            .put("platform", "iscreen")
            .toString()
            .toRequestBody("application/json".toMediaType())

    val request =
        Request
            .Builder()
            .url("https://api.rockstreamer.com/auth/token/temp")
            .post(body)
            .build()

    OkHttpClient().newCall(request).execute().use { response ->
        require(response.isSuccessful)
        JSONObject(response.body.string())
    }
}

private fun getRefreshToken(
    getRefreshToken: () -> String,
    setRefreshToken: (String) -> Unit,
): String {
    var refreshToken = getRefreshToken()
    if (refreshToken.isEmpty()) {
        @Suppress("TooGenericExceptionCaught")
        try {
            refreshToken = authToken.getString("refreshToken")
            Utils.showToastShort("refreshToken: $refreshToken")

            setRefreshToken(refreshToken)
        } catch (e: Throwable) {
            Logger.printException({ "authToken failure" }, e)
        }
    }
    return refreshToken
}

@Suppress("unused")
fun getRefreshToken(self: PreferenceUtil): String = getRefreshToken(self::getRefreshToken, self::setRefreshToken)

@Suppress("unused")
fun getRefreshToken(self: PreferenceUtilTv): String = getRefreshToken(self::getRefreshToken, self::setRefreshToken)
