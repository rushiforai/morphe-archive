package app.drbushytop.patches.relay.media

import app.drbushytop.patches.relay.Relay
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import org.w3c.dom.Element

internal const val REDDIT_MEDIA_CLASS = "Lapp/drbushytop/extension/relay/RedditMedia;"

// Keep path restrictions separate from Relay's existing filter for Reddit posts.
internal val imageLinkFilterPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val activities = manifest.getElementsByTagName("activity")
            val router = (0 until activities.length).map { activities.item(it) as Element }
                .single { it.getAttribute("android:name") == "reddit.news.IntentFilterActivity" }
            val filter = manifest.createElement("intent-filter")
            fun add(tag: String, attribute: String, value: String) {
                filter.appendChild(manifest.createElement(tag).apply {
                    setAttribute("android:$attribute", value)
                })
            }
            add("action", "name", "android.intent.action.VIEW")
            add("category", "name", "android.intent.category.DEFAULT")
            add("category", "name", "android.intent.category.BROWSABLE")
            add("data", "scheme", "https")
            add("data", "scheme", "http")
            add("data", "host", "preview.redd.it")
            add("data", "host", "i.redd.it")
            for (extension in listOf("jpg", "jpeg", "png", "webp", "gif")) {
                add("data", "pathPattern", "/.*\\.$extension")
            }
            router.appendChild(filter)
        }
    }
}

internal val openRedditImagesInViewerPatch = bytecodePatch {
    compatibleWith(*Relay.compatibility)
    extendWith(Relay.EXTENSION)

    execute {
        IsPlainImageUrlFingerprint.method.returnEarlyIf("isRedditImage")
        IsVideoFileUrlFingerprint.method.returnEarlyIf("isRedditVideo")
    }
}

/**
 * Makes one of Relay's `MediaUrlFetcher#X(HttpUrl)` predicates also answer true when
 * `RedditMedia#[check](url)` does.
 */
private fun MutableMethod.returnEarlyIf(check: String) {
    // p1 is an okhttp3.HttpUrl. Only Object#toString is called on it, so the injected code
    // survives Patcheddit relocating Relay's OkHttp classes to its private copy.
    // v0 is the method's first local, unused before the original code runs.
    addInstructionsWithLabels(
        0,
        """
            invoke-virtual { p1 }, Ljava/lang/Object;->toString()Ljava/lang/String;
            move-result-object v0
            invoke-static { v0 }, $REDDIT_MEDIA_CLASS->$check(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :original
            return v0
        """,
        ExternalLabel("original", getInstruction(0)),
    )
}
