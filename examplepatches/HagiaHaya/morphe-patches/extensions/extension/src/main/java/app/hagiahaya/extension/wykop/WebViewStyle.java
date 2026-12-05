package app.hagiahaya.extension.wykop;

import android.webkit.WebView;

import app.hagiahaya.extension.shared.Logger;

final class WebViewStyle {

    private WebViewStyle() {
    }

    /**
     * @param id  Id of the style element, so the stylesheet is added once per page.
     * @param css The stylesheet, which must not contain single quotes or backslashes.
     * @return A script that adds the stylesheet to the page, if it was not added yet.
     */
    static String script(String id, String css) {
        return "(function() {"
                + "  if (document.getElementById('" + id + "')) return;"
                + "  var parent = document.head || document.documentElement;"
                + "  if (!parent) return;"
                + "  var style = document.createElement('style');"
                + "  style.id = '" + id + "';"
                + "  style.textContent = '" + css + "';"
                + "  parent.appendChild(style);"
                + "})();";
    }

    /**
     * Runs a script of {@link #script(String, String)} on the page shown by the WebView.
     */
    static void add(WebView webView, String script) {
        try {
            webView.evaluateJavascript(script, null);
        } catch (Exception ex) {
            Logger.printException(() -> "Could not add the stylesheet", ex);
        }
    }
}
