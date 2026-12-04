package app.z0xca.extension;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;

/**
 * Runtime side of the dark theme. The patch adds this class as an extension DEX and calls
 * {@link #inject(WebView)} from the vendor's own {@code onPageFinished} for every page load.
 *
 * The colours are decided in the page, not here: dark.css sets the base and dark.js repaints the
 * documents. tweaks.css carries the UI options; the patch always writes it, empty when both
 * options are off.
 *
 * Nothing throws out of this class. A missing asset, a dead WebView or a bad document must leave
 * the app working and light, not crash it.
 */
public final class Dark {

    private static final String TAG = "OMNIVOX-DARK";
    private static final String DIR = "omnivox/";

    /**
     * The palette the page paints with. The system exposes the tonal palettes it derives from the
     * wallpaper palette (Settings > Wallpaper & style > Colors) as {@code android.R.color
     * .system_neutral1/neutral2/accent1/2/3_*} from Android 12; dark.js turns them into Material 3
     * roles. These are the same ramps as resolved here, as the Material 3 baseline values, used on
     * older builds and kept in sync with BASELINE in dark.js.
     *
     * A ramp is indexed by the platform's tone index, white first (see RAMP_INDEX).
     */
    private static final int[] RAMP_INDEX = {0, 10, 50, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000};
    private static final int[] BASELINE_NEUTRAL1 = {
            0xFFFFFFFF, 0xFFFEFBFF, 0xFFF1F0F7, 0xFFE2E2E9, 0xFFC6C6CD, 0xFFABABB1, 0xFF909097,
            0xFF76777D, 0xFF5D5E64, 0xFF45464C, 0xFF2F3036, 0xFF1A1B20, 0xFF000000};

    /** Background role tone in the Material 3 dark scheme. */
    private static final int TONE_BACKGROUND = 6;

    /** Asset text by name. A missing asset is cached as null, so it is not reopened per load. */
    private static final Map<String, String> ASSETS = new HashMap<>();

    /** Palette JSON and canvas colour; the wallpaper palette does not change while the app runs. */
    private static String paletteJson;
    private static int canvasColor = tone(BASELINE_NEUTRAL1, TONE_BACKGROUND);

    private Dark() {
    }

    /** Called from the patched onPageFinished, after the vendor has loaded the page. */
    public static void inject(WebView web) {
        try {
            // The vendor also runs this method for a bare WebView it creates only to print a
            // page (OVXWebViewActivity.l). That one is not attached to a window when it prints,
            // so it is skipped here; otherwise printed documents would come out dark.
            if (!web.isAttachedToWindow()) {
                Log.d(TAG, "not attached to a window, skipping (print WebView)");
                return;
            }

            // Dark behind the page from this load on; the first load of an activity shows the
            // vendor window (AppCompat.Light) until this runs.
            Context context = web.getContext();
            palette(context);
            web.setBackgroundColor(canvasColor);
            paintWindow(context);

            String cssSource = asset(context, DIR + "dark.css");
            String jsSource = asset(context, DIR + "dark.js");
            if (cssSource == null || jsSource == null) {
                Log.w(TAG, "payload missing (css=" + (cssSource == null ? "no" : "yes")
                        + ", js=" + (jsSource == null ? "no" : "yes") + ")");
                return;
            }

            String source = script(cssSource, paletteJson, jsSource, asset(context, DIR + "tweaks.css"));
            web.evaluateJavascript(source, result -> {
                // The page script runs when the inline element is appended; an exception in it
                // does not reach this thread. dark.js sets __omnivoxReady last, so the result
                // tells a finished pass from one that threw.
                if (result != null
                        && (result.contains("error:") || result.contains("incomplete:"))) {
                    Log.w(TAG, "page script failed: " + result);
                }
            });
        } catch (RuntimeException e) {
            Log.w(TAG, "inject failed", e);
        }
    }

    /**
     * The window around the WebView is not the page, and the page script cannot reach it. The
     * vendor's activity layout frames the WebView with two {@code InsetFiller} views — the status
     * bar area and the navigation bar area — painted {@code #000000}, so a themed page ends up
     * pinned between two pure black bands. The window background itself is AppCompat.Light, which
     * is the white frame visible until the first paint.
     *
     * Both are painted with the palette's background role: the bars are a continuation of the
     * page, not a separate surface.
     */
    private static void paintWindow(Context context) {
        Activity activity = activity(context);
        if (activity == null) return;
        try {
            activity.getWindow().setBackgroundDrawable(new ColorDrawable(canvasColor));
            paintInsetFillers(activity.findViewById(android.R.id.content), 0);
        } catch (RuntimeException e) {
            Log.d(TAG, "cannot paint the window: " + e);
        }
    }

    private static Activity activity(Context context) {
        for (int i = 0; context != null && i < 6; i++) {
            if (context instanceof Activity) return (Activity) context;
            if (!(context instanceof ContextWrapper)) return null;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /**
     * The insets are filled by the vendor's own {@code InsetFiller} view class, which sets its
     * own height from the window insets; only its background is ours to change. Matched by class
     * name so the vendor's id names are not required.
     */
    private static void paintInsetFillers(View view, int depth) {
        if (view == null || depth > 8) return;
        Class<?> type = view.getClass();
        if (type != null && type.getName().endsWith("InsetFiller")) {
            view.setBackgroundColor(canvasColor);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                paintInsetFillers(group.getChildAt(i), depth + 1);
            }
        }
    }

    private static String asset(Context context, String name) {
        if (!ASSETS.containsKey(name)) {
            ASSETS.put(name, read(context, name));
        }
        return ASSETS.get(name);
    }

    private static String read(Context context, String name) {
        try (InputStream in = context.getAssets().open(name)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int read;
            while ((read = in.read(buf)) != -1) {
                out.write(buf, 0, read);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            Log.w(TAG, "cannot read " + name, e);
            return null;
        }
    }

    /**
     * Resolve the device palette once, into {@link #paletteJson} and {@link #canvasColor}. On any
     * failure the Material 3 baseline canvas is left in place and the page uses its own baseline
     * ramps, so a device without the system palettes simply gets the baseline scheme.
     */
    private static void palette(Context context) {
        if (paletteJson != null) return;
        try {
            int[] n1 = resolve(context, new int[]{
                    android.R.color.system_neutral1_0, android.R.color.system_neutral1_10,
                    android.R.color.system_neutral1_50, android.R.color.system_neutral1_100,
                    android.R.color.system_neutral1_200, android.R.color.system_neutral1_300,
                    android.R.color.system_neutral1_400, android.R.color.system_neutral1_500,
                    android.R.color.system_neutral1_600, android.R.color.system_neutral1_700,
                    android.R.color.system_neutral1_800, android.R.color.system_neutral1_900,
                    android.R.color.system_neutral1_1000});
            int[] n2 = resolve(context, new int[]{
                    android.R.color.system_neutral2_0, android.R.color.system_neutral2_10,
                    android.R.color.system_neutral2_50, android.R.color.system_neutral2_100,
                    android.R.color.system_neutral2_200, android.R.color.system_neutral2_300,
                    android.R.color.system_neutral2_400, android.R.color.system_neutral2_500,
                    android.R.color.system_neutral2_600, android.R.color.system_neutral2_700,
                    android.R.color.system_neutral2_800, android.R.color.system_neutral2_900,
                    android.R.color.system_neutral2_1000});
            int[] a1 = resolve(context, new int[]{
                    android.R.color.system_accent1_0, android.R.color.system_accent1_10,
                    android.R.color.system_accent1_50, android.R.color.system_accent1_100,
                    android.R.color.system_accent1_200, android.R.color.system_accent1_300,
                    android.R.color.system_accent1_400, android.R.color.system_accent1_500,
                    android.R.color.system_accent1_600, android.R.color.system_accent1_700,
                    android.R.color.system_accent1_800, android.R.color.system_accent1_900,
                    android.R.color.system_accent1_1000});
            int[] a2 = resolve(context, new int[]{
                    android.R.color.system_accent2_0, android.R.color.system_accent2_10,
                    android.R.color.system_accent2_50, android.R.color.system_accent2_100,
                    android.R.color.system_accent2_200, android.R.color.system_accent2_300,
                    android.R.color.system_accent2_400, android.R.color.system_accent2_500,
                    android.R.color.system_accent2_600, android.R.color.system_accent2_700,
                    android.R.color.system_accent2_800, android.R.color.system_accent2_900,
                    android.R.color.system_accent2_1000});
            int[] a3 = resolve(context, new int[]{
                    android.R.color.system_accent3_0, android.R.color.system_accent3_10,
                    android.R.color.system_accent3_50, android.R.color.system_accent3_100,
                    android.R.color.system_accent3_200, android.R.color.system_accent3_300,
                    android.R.color.system_accent3_400, android.R.color.system_accent3_500,
                    android.R.color.system_accent3_600, android.R.color.system_accent3_700,
                    android.R.color.system_accent3_800, android.R.color.system_accent3_900,
                    android.R.color.system_accent3_1000});

            canvasColor = tone(n1, TONE_BACKGROUND);
            paletteJson = "{\"n1\":" + rampJson(n1) + ",\"n2\":" + rampJson(n2)
                    + ",\"a1\":" + rampJson(a1) + ",\"a2\":" + rampJson(a2)
                    + ",\"a3\":" + rampJson(a3) + "}";
        } catch (Throwable e) {
            // Android 11 and older have no system palettes: keep the baseline canvas and let
            // dark.js use its own baseline ramps.
            Log.d(TAG, "no system palette, using the Material baseline: " + e);
            paletteJson = "";
        }
    }

    private static int[] resolve(Context context, int[] ids) {
        int[] out = new int[ids.length];
        for (int i = 0; i < ids.length; i++) {
            out[i] = context.getColor(ids[i]);
        }
        return out;
    }

    private static String rampJson(int[] ramp) {
        StringBuilder out = new StringBuilder("[");
        for (int i = 0; i < ramp.length; i++) {
            if (i > 0) out.append(',');
            out.append('"').append(String.format("#%06X", ramp[i] & 0xFFFFFF)).append('"');
        }
        return out.append(']').toString();
    }

    /** The colour at an MD3 tone (0 black .. 100 white), interpolated between ramp stops. */
    private static int tone(int[] ramp, int tone) {
        int idx = (100 - tone) * 10;
        int hi = 0;
        while (hi < RAMP_INDEX.length - 1 && RAMP_INDEX[hi] < idx) hi++;
        int b = ramp[hi];
        if (hi == 0 || RAMP_INDEX[hi] == idx) return b;
        int a = ramp[hi - 1];
        float f = (idx - RAMP_INDEX[hi - 1]) / (float) (RAMP_INDEX[hi] - RAMP_INDEX[hi - 1]);
        int r = Math.round(((a >> 16) & 0xFF) + (((b >> 16) & 0xFF) - ((a >> 16) & 0xFF)) * f);
        int g = Math.round(((a >> 8) & 0xFF) + (((b >> 8) & 0xFF) - ((a >> 8) & 0xFF)) * f);
        int bl = Math.round((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * f);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    /**
     * One evaluateJavascript call for the document and every same-origin frame.
     *
     * The document is hidden before the stylesheet is added and revealed by dark.js at the end of
     * its first pass. This runs after the page was painted, so the load that fired onPageFinished
     * was already light on screen; every repaint after it is dark.
     */
    private static String script(String cssSource, String palette, String jsSource,
                                 String tweaksSource) {
        String canvas = String.format("#%06X", canvasColor & 0xFFFFFF);
        // The palette travels inside the injected script, not in the enclosing evaluation, so a
        // frame the loop below paints gets it too.
        String js = palette == null || palette.isEmpty()
                ? jsSource
                : "window.OVX_PALETTE=" + palette + ";" + jsSource;
        return "(function(){try{"
                + "var CSS=" + JSONObject.quote(cssSource)
                + ",JS=" + JSONObject.quote(js)
                + ",TRIM=" + JSONObject.quote(tweaksSource == null ? "" : tweaksSource) + ";"
                + "var n=0;"
                + "function apply(d){"
                + "if(!d||!d.documentElement){return;}"
                + "try{d.documentElement.style.setProperty('background-color','" + canvas + "','important');}catch(e){}"
                + "try{d.documentElement.style.setProperty('visibility','hidden','important');}catch(e){}"
                // The reveal is scheduled here, in the same evaluation that hides, so a page
                // cannot stay invisible if dark.js never runs (a content policy, a broken
                // asset). dark.js reveals earlier when it does run.
                + "try{setTimeout(function(){try{d.documentElement.style.removeProperty('visibility');}catch(e){}},1200);}catch(e){}"
                + "var s=d.getElementById('omnivox-dark-style');"
                + "if(!s){s=d.createElement('style');s.id='omnivox-dark-style';"
                + "(d.head||d.documentElement).appendChild(s);}"
                + "if(s.textContent!==CSS){s.textContent=CSS;}"
                + "if(TRIM){var q=d.getElementById('omnivox-tweak-style');"
                + "if(!q){q=d.createElement('style');q.id='omnivox-tweak-style';"
                + "(d.head||d.documentElement).appendChild(q);}"
                + "if(q.textContent!==TRIM){q.textContent=TRIM;}}"
                + "if(!d.getElementById('omnivox-dark-script')){"
                + "var t=d.createElement('script');t.id='omnivox-dark-script';t.textContent=JS;"
                + "(d.head||d.documentElement).appendChild(t);"
                + "}else{"
                + "try{d.documentElement.style.removeProperty('visibility');}catch(e){}"
                + "}"
                + "n++;}"
                + "apply(document);"
                + "for(var i=0;i<window.frames.length;i++){"
                + "try{apply(window.frames[i].document);}catch(e){}}"
                + "return (window.__omnivoxReady ? 'ok:' : 'incomplete:')+n;"
                + "}catch(e){return 'error:'+e;}})()";
    }
}
