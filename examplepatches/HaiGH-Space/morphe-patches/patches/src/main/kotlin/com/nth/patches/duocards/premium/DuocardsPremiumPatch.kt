package com.nth.patches.duocards.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.nth.patches.duocards.shared.DuocardsConstants.COMPATIBILITY_DUOCARDS

private const val FETCH_HOOK_SCRIPT = """<script type="text/javascript">
(function () {
  var origFetch = window.fetch;
  if (typeof origFetch !== "function") return;
  window.fetch = async function (input, init) {
    var url = typeof input === "string" ? input : (input && input.url) || "";
    var res = await origFetch.apply(this, arguments);
    if (url.indexOf("/graphql") === -1) return res;
    try {
      var data = await res.clone().json();
      var viewer = data && data.data && data.data.viewer;
      if (viewer && (!Array.isArray(viewer.subscriptions) || !viewer.subscriptions.some(function (s) { return s && s.timeToExpire > 0; }))) {
        viewer.subscriptions = (Array.isArray(viewer.subscriptions) ? viewer.subscriptions : []).concat([{
          transactionId: "patched_tx_001",
          familyInviteToken: null,
          timeToExpire: 315360000,
          isTrial: false,
          platform: "android",
          storeId: "year@p1y",
          family: false,
          cancelled: null,
          manageUrl: null
        }]);
        return new Response(JSON.stringify(data), {
          status: res.status,
          statusText: res.statusText,
          headers: res.headers
        });
      }
    } catch (e) {}
    return res;
  };
})();
</script>"""

@Suppress("unused")
val duocardsPremiumPatch = patch(
    name = "DuoCards Premium",
    description = "Unlocks client-side Premium features by injecting an active subscription into GraphQL viewer responses.",
) {
    compatibleWith(COMPATIBILITY_DUOCARDS)

    execute {
        val indexFile = resourceFile("assets/www/index.html")
        if (!indexFile.exists()) {
            throw PatchException("assets/www/index.html not found in APK.")
        }

        val html = indexFile.readText(Charsets.UTF_8)
        val anchor = "<head>"
        if (!html.contains(anchor)) {
            throw PatchException("Could not find <head> tag in assets/www/index.html.")
        }

        indexFile.writeText(
            html.replaceFirst(anchor, "$anchor\n$FETCH_HOOK_SCRIPT"),
            Charsets.UTF_8
        )
    }
}
