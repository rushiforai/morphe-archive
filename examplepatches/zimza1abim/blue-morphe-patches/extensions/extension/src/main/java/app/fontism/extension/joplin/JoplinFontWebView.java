package app.fontism.extension.joplin;

import android.util.Log;
import android.webkit.WebView;

/**
 * One document-wide font rule for every WebView page (editor, viewer, plugin panels).
 * JoplinFontRequests puts it in the head of Joplin's own pages; inject() covers the rest.
 * Icon, math and SVG text keep their own fonts. Idempotent per font revision.
 */
public final class JoplinFontWebView {
    private static final String STYLE_ID = "morphe-font-global";
    // Elements that render glyphs from dedicated fonts and must not be overridden.
    private static final String PROTECTED = ".katex,.katex *,.MathJax,.MathJax *,mjx-container,mjx-container *,"
            + "svg,svg *,math,math *,.fa,.fas,.far,.fab,.fal,.fad,[class*=\"fa-\"],[class*=\"icon\"],"
            + "[class*=\"Icon\"],.material-icons,.material-symbols-outlined,.codicon,.codicon *,i[class]";
    private static volatile boolean reported;
    private JoplinFontWebView() {}

    public static void inject(WebView view) {
        try {
            JoplinFontInjector.Snapshot font = JoplinFontInjector.current();
            if (view == null || font == null || font.base == null || font.webFile == null) return;
            view.evaluateJavascript(script(font), null);
            if (!reported) { reported = true; Log.i("JoplinFontPatch", "WebView global font rule injected"); }
        } catch (Throwable error) {
            Log.w("JoplinFontPatch", "WebView font injection skipped", error);
        }
    }

    private static String css(JoplinFontInjector.Snapshot font, String display) {
        String face = "\"" + font.family + "\"";
        // Two rules: the :is() rule may be rejected by very old WebViews, the
        // html/body rule still lets ordinary text inherit the custom font.
        return "@font-face{font-family:" + face + ";src:url(\"" + url(font) + "\") format(\"truetype\");"
                + "font-display:" + display + ";}"
                + "html,body{font-family:" + face + ",sans-serif!important;}"
                + "body *:not(:is(" + PROTECTED + ")),input,textarea,select,button,::placeholder"
                + "{font-family:" + face + ",sans-serif!important;}";
    }

    private static String url(JoplinFontInjector.Snapshot font) {
        return "https://morphe-font.invalid/" + font.webFile;
    }

    /** For a page's head: text stays hidden for the moment the local font needs, so nothing flashes. */
    static String headStyle(JoplinFontInjector.Snapshot font) {
        return "<link rel=\"preload\" as=\"font\" type=\"font/ttf\" crossorigin href=\"" + url(font) + "\">"
                + "<style id=\"" + STYLE_ID + "\" data-rev=\"" + font.revision + "\">" + css(font, "block") + "</style>";
    }

    /** For a page that is already showing. Does nothing when this revision's style is there. */
    private static String script(JoplinFontInjector.Snapshot font) {
        return "(function(){try{var d=document;if(!d||!d.documentElement)return;"
                + "var s=d.getElementById('" + STYLE_ID + "');var r='" + font.revision + "';"
                + "if(s&&s.getAttribute('data-rev')===r)return;"
                + "if(!s){s=d.createElement('style');s.id='" + STYLE_ID + "';}"
                + "s.setAttribute('data-rev',r);s.textContent=" + jsString(css(font, "swap")) + ";"
                + "(d.head||d.documentElement).appendChild(s);}catch(e){}})();";
    }

    private static String jsString(String value) {
        StringBuilder out = new StringBuilder("'");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\'' || c == '\\') out.append('\\').append(c);
            else if (c < 0x20 || c == 0x2028 || c == 0x2029 || c == '<') out.append(String.format("\\u%04x", (int) c));
            else out.append(c);
        }
        return out.append('\'').toString();
    }
}
