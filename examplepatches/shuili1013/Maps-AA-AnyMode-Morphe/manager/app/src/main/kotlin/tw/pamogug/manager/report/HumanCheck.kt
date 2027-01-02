package tw.pamogug.manager.report

import android.annotation.SuppressLint
import android.graphics.Color
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.io.ByteArrayInputStream
import java.net.URL
import kotlinx.coroutines.delay

private const val CLOUDFLARE = "challenges.cloudflare.com"

/** Whether the page of the check at [address] may load something from [host]. */
fun allowed(host: String?, address: String) = host != null && (host == URL(address).host || host == CLOUDFLARE || host.endsWith(".$CLOUDFLARE"))

/**
 * Cloudflare Turnstile, which only runs in a browser: the page check.html of the server. It takes no room unless there is
 * something to press. [done] gets a token that is good for one report, or null.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HumanCheck(address: String, done: (String?) -> Unit) {
    var looks by remember { mutableStateOf(false) }
    var over by remember { mutableStateOf(false) }
    val then by rememberUpdatedState(done)
    val english = LocalConfiguration.current.locales[0].language == "en"
    fun end(token: String?) {
        if (over) return
        over = true
        then(token)
    }
    // The page gives up by itself. This is for when it does not get that far.
    LaunchedEffect(looks) {
        delay(if (looks) 190_000 else 40_000)
        end(null)
    }
    AndroidView({ context ->
        WebView(context).apply {
            setBackgroundColor(Color.TRANSPARENT)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.setGeolocationEnabled(false)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            // Also within reach of Cloudflare's part of the page, so there is nothing here but the answer.
            addJavascriptInterface(object {
                @JavascriptInterface fun look() { post { looks = true } }
                @JavascriptInterface fun done(token: String) { post { end(token) } }
                @JavascriptInterface fun failed() { post { end(null) } }
            }, "Pamogug")
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = !allowed(request.url.host, address)
                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest) =
                    if (request.url.scheme !in setOf("http", "https") || allowed(request.url.host, address)) null
                    else WebResourceResponse("text/plain", "utf-8", 403, "Not allowed", emptyMap(), ByteArrayInputStream(ByteArray(0)))
                override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) { if (request.isForMainFrame) end(null) }
                override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, response: WebResourceResponse) { if (request.isForMainFrame) end(null) }
                override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                    end(null)
                    return true
                }
            }
            loadUrl(URL(URL(address), "check?lang=${if (english) "en" else "zh"}").toString())
        }
    }, Modifier.fillMaxWidth().height(if (looks) 88.dp else 1.dp), onRelease = { it.destroy() })
}
