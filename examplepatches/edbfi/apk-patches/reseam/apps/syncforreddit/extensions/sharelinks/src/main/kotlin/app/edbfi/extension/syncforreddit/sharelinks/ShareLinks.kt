// SPDX-License-Identifier: AGPL-3.0-or-later
@file:JvmName("ShareLinks")

package app.edbfi.extension.syncforreddit.sharelinks

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import app.edbfi.behaviour.reddit.links.ShareLinks
import app.reseam.runtime.Export
import java.lang.ref.WeakReference
import java.net.HttpURLConnection
import java.net.URL

private const val TAG = "edbfi"

// A link from another app reopens from the background, which Android allows only for a few seconds after Sync's
// last activity, so the redirect gets less time than other requests.
private const val TIMEOUT_MS = 4_000

@Export
external fun openResolved(context: Context, url: String)

/**
 * Called first by Sync's link router with the link and the User-Agent Sync sends Reddit. Returns true when it takes
 * the link over: it then resolves the redirect off the main thread and opens the result through Sync's router. Sync
 * reads the share code as a post ID, so on failure it only reports the failure.
 */
@Export
fun resolve(context: Context?, link: String?, userAgent: String?): Boolean {
    if (context == null || !ShareLinks.isShareLink(link)) return false
    val activity = WeakReference(context as? Activity)
    val application = context.applicationContext
    Thread({
        val target = try {
            ShareLinks.resolve(link) { request -> get(request, userAgent) }
        } catch (error: Exception) {
            Log.w(TAG, "Could not resolve $link", error)
            null
        }
        Handler(Looper.getMainLooper()).post { open(activity.get(), application, target) }
    }, "edbfi-share-link").start()
    return true
}

private fun open(original: Activity?, application: Context, target: String?) {
    if (target == null) {
        Toast.makeText(application, "Could not open the share link", Toast.LENGTH_SHORT).show()
    } else if (original != null && !original.isFinishing && !original.isDestroyed) {
        openResolved(original, target)
    } else {
        // The stock IntentActivity finishes after dispatch; its profile launcher needs an Activity.
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(target))
            .setClassName(application, "${application.packageName}.ui.activities.IntentActivity")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        application.startActivity(intent)
    }
}

/**
 * One GET of the share link with Sync's Reddit User-Agent, through the system's proxy, without following the redirect
 * or reading the body.
 */
private fun get(url: String, userAgent: String?): ShareLinks.Reply {
    val connection = URL(url).openConnection() as HttpURLConnection
    try {
        connection.instanceFollowRedirects = false
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        connection.useCaches = false
        if (userAgent != null) connection.setRequestProperty("User-Agent", userAgent)
        val status = connection.responseCode
        val locations = ArrayList<String>()
        for ((name, values) in connection.headerFields) {
            if ("Location".equals(name, ignoreCase = true)) locations.addAll(values)
        }
        return ShareLinks.Reply(status, locations)
    } finally {
        connection.disconnect()
    }
}
