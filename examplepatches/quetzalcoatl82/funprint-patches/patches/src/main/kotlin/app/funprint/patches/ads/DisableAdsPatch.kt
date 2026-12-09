package app.funprint.patches.ads

import app.funprint.patches.shared.FUNPRINT_COMPATIBILITY
import app.funprint.patches.shared.patchWwwFiles
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch

private val POPUP_FLAG = Regex("""([,{])show_popup_ad:[A-Za-z_$][\w$]*""")
private val OPEN_FLAG = Regex("""([,{])show_open_ad:[A-Za-z_$][\w$]*""")
private val AD_MODULE = Regex("""getApp\(\)\.globalData\.ad=([A-Za-z_$][\w$]*);""")

private const val AD_STUB =
    """{sdk:"none",name:"none",init:function(){try{plus.navigator.closeSplashscreen()}catch(e){}},""" +
        """open_ad:function(){},open_ads:function(){},get_init_status:function(){return!1},upload_record:function(){}}"""

/**
 * The splash waits on a remote flag. The minified names change; the shape does not:
 * a boolean is set true when show_popup_ad or show_open_ad is on, otherwise the splash closes.
 * Force the flag off and close the splash.
 */
private fun skipAdGate(text: String): Pair<String, Int> {
    val needle = "plus.navigator.closeSplashscreen()"
    val out = StringBuilder()
    var cursor = 0
    var replaced = 0
    var from = 0
    while (true) {
        val call = text.indexOf(needle, from)
        if (call < 0) break
        val backStart = maxOf(0, call - 900)
        val back = text.substring(backStart, call)
        val gate = GATE.find(back)
        if (gate == null) {
            from = call + needle.length
            continue
        }
        val flag = gate.groupValues[1]
        val tail = text.substring(call + needle.length, minOf(text.length, call + needle.length + 48))
        val after = Regex("""\}\),\d+\)([;,])${Regex.escape(flag)}&&""").find(tail)
        if (after == null) {
            from = call + needle.length
            continue
        }
        val gateStart = backStart + gate.range.first
        val prefix = text.substring(maxOf(0, gateStart - 900), gateStart)
        val declared = Regex("""${Regex.escape(flag)}=!1;null!?==[\s\S]*$""").find(prefix)
        val replaceFrom = if (declared != null && after.groupValues[1] == ";") {
            maxOf(0, gateStart - 900) + declared.range.first
        } else {
            gateStart
        }
        val replacement = if (declared != null && after.groupValues[1] == ";") {
            "$flag=!1;setTimeout((function(e){try{plus.navigator.closeSplashscreen()}catch(x){}}),50),$flag=!1;$flag&&!1&&"
        } else {
            "setTimeout((function(e){try{plus.navigator.closeSplashscreen()}catch(x){}}),50),$flag=!1,$flag&&!1&&"
        }
        out.append(text, cursor, replaceFrom)
        out.append(replacement)
        cursor = call + needle.length + after.range.last + 1
        from = cursor
        replaced++
    }
    out.append(text, cursor, text.length)
    return out.toString() to replaced
}

private val GATE = Regex(
    """show_open_ad\?([A-Za-z_$][\w$]*)=!0:setTimeout\(\(function\([^)]*\)\{$"""
)

private fun closeSplash(text: String): String {
    val key = "\"splashscreen\""
    val at = text.indexOf(key)
    if (at < 0) return text
    val open = text.indexOf('{', at + key.length)
    if (open < 0) return text
    var depth = 0
    var i = open
    while (i < text.length) {
        when (text[i]) {
            '{' -> depth++
            '}' -> {
                depth--
                if (depth == 0) {
                    val body = text.substring(open, i + 1)
                        .replace(Regex(""""autoclose"\s*:\s*false"""), "\"autoclose\":true")
                        .replace(Regex(""""waiting"\s*:\s*true"""), "\"waiting\":false")
                        .let { current ->
                            if (current.contains("\"delay\"")) current
                            else current.dropLast(1) + ",\"delay\":0}"
                        }
                    return text.substring(0, open) + body + text.substring(i + 1)
                }
            }
        }
        i++
    }
    return text
}

@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disattiva pubblicità",
    description = "Non carica il modulo ads, non aspetta l'annuncio all'avvio e chiude lo splash. Le librerie native restano nel pacchetto, ma non vengono usate.",
    default = true,
) {
    compatibleWith(FUNPRINT_COMPATIBILITY)

    execute {
        var flags = 0
        var gates = 0
        var stubs = 0
        patchWwwFiles(setOf(".js", ".json")) { path, text ->
            var updated = POPUP_FLAG.replace(text) {
                flags++
                it.groupValues[1] + "show_popup_ad:!1"
            }
            updated = OPEN_FLAG.replace(updated) {
                flags++
                it.groupValues[1] + "show_open_ad:!1"
            }
            val gated = skipAdGate(updated)
            updated = gated.first
            gates += gated.second
            val module = AD_MODULE.find(updated)
            if (module != null) {
                val flag = module.groupValues[1]
                updated = updated.substring(0, module.range.first) +
                    "getApp().globalData.ad=$flag=$AD_STUB;try{plus.navigator.closeSplashscreen()}catch(e){};" +
                    updated.substring(module.range.last + 1)
                stubs++
            }
            if (path.endsWith("manifest.json")) {
                updated = closeSplash(updated)
            }
            updated
        }
        if (flags == 0 && gates == 0 && stubs == 0) {
            throw PatchException(
                "Pubblicità non trovata. show_open_ad, il gate dello splash o globalData.ad non ci sono più in questa versione."
            )
        }
    }
}
