package app.axandel.extension.amazon;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.TextView;

import org.json.JSONTokener;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Diagnostic mode (patch option, off by default): writes to logcat, under the tag
 * {@value #TAG}, how each screen is built, so a screen the theme misses can be understood
 * without guessing.
 *
 * - Native screens: every visible view with its class, size, background drawable and color,
 *   text color, and whether Android's darkening applies to the window.
 * - Web pages: a summary of the elements found at a few points of the screen (iframes, shadow
 *   roots, filters, background images, the attributes this theme set), a few seconds after
 *   each page event.
 * - Web pages can also be inspected from a computer, in Chrome at chrome://inspect.
 */
final class Diagnostics {
    static final String TAG = "AmazonAmoledDiag";

    private static final long NATIVE_INTERVAL_MS = 4000;
    private static final int MAX_VIEWS = 1500;

    private static long lastNativeDump;
    private static int lastNativeHash;
    private static final Map<WebView, Long> lastWebDump = new WeakHashMap<>();

    private static final String WEB_JS = "(function(){try{"
            + "var d=document,w=window,r=d.documentElement,out=[];"
            + "function attrs(e){var a=[];for(var i=0;i<e.attributes.length;i++){var n=e.attributes[i].name;"
            + "if(n.indexOf('data-amoled')===0)a.push((n.slice(12)||'on')+(e.attributes[i].value?'='+e.attributes[i].value:''));}"
            + "return a.join(',');}"
            + "function desc(e){if(!e||e.nodeType!==1)return String(e);var cs=getComputedStyle(e),s=e.tagName.toLowerCase();"
            + "if(e.id)s+='#'+e.id;"
            + "var c=(typeof e.className==='string'?e.className:(e.getAttribute('class')||'')).trim().split(/\\s+/).slice(0,3).join('.');"
            + "if(c)s+='.'+c;var b=e.getBoundingClientRect();"
            + "s+=' ['+Math.round(b.width)+'x'+Math.round(b.height)+'@'+Math.round(b.left)+','+Math.round(b.top)+']';"
            + "if(cs.filter!=='none')s+=' filter='+cs.filter.slice(0,70);"
            + "if(cs.backgroundImage!=='none')s+=' bg='+cs.backgroundImage.slice(0,80);"
            + "if(cs.backgroundColor!=='rgba(0, 0, 0, 0)')s+=' bgc='+cs.backgroundColor;"
            + "if(cs.color)s+=' color='+cs.color;"
            + "if(cs.mixBlendMode!=='normal')s+=' blend='+cs.mixBlendMode;"
            + "if(cs.opacity!=='1')s+=' op='+cs.opacity;"
            + "var at=attrs(e);if(at)s+=' {'+at+'}';"
            + "if(e.shadowRoot)s+=' (shadow open)';"
            + "var rn=e.getRootNode&&e.getRootNode();if(rn&&rn!==d&&rn.host)s+=' (in shadow of '+rn.host.tagName.toLowerCase()+')';"
            + "if(e.tagName==='IMG')s+=' src='+(e.currentSrc||e.src||'').slice(0,100)+' nat='+e.naturalWidth+'x'+e.naturalHeight;"
            + "if(e.tagName==='IFRAME'||e.tagName==='FRAME')s+=' src='+(e.src||'').slice(0,100)+' hello='+!!e.__amoledFrame;"
            + "return s;}"
            + "out.push('url='+location.href.slice(0,160));"
            + "out.push('html {'+attrs(r)+'} script='+!!w.__amoledDark+' firstState='+(w.__amoledDark&&w.__amoledDark.firstReadyState)"
            + "+' inner='+innerWidth+'x'+innerHeight+' screen='+screen.width+'x'+screen.height+' dpr='+devicePixelRatio);"
            + "var f=d.querySelectorAll('iframe,frame');out.push('frames: '+f.length);"
            + "for(var i=0;i<f.length&&i<20;i++)out.push('  '+desc(f[i]));"
            + "var im=d.images,ic=0,fx=0;for(i=0;i<im.length;i++){if(im[i].hasAttribute('data-amoled-icon'))ic++;"
            + "if(im[i].hasAttribute('data-amoled-fix'))fx++;}"
            + "out.push('imgs='+im.length+' icons='+ic+' fixed='+fx+' bg='+d.querySelectorAll('[data-amoled-bg]').length);"
            + "var th=d.querySelectorAll('[class*=theming]');out.push('theming elements: '+th.length);"
            + "for(i=0;i<th.length&&i<25;i++)out.push('  '+desc(th[i]));"
            + "var h=Math.min(innerHeight,screen.height),pts=[[.5,.03],[.5,.1],[.1,.16],[.25,.3],[.5,.3],[.75,.3],[.25,.5],[.5,.5],[.75,.5],[.3,.7],[.7,.7],[.5,.9]];"
            + "for(i=0;i<pts.length;i++){var x=innerWidth*pts[i][0],y=h*pts[i][1],st=d.elementsFromPoint(x,y);"
            + "out.push('point '+Math.round(x)+','+Math.round(y)+':');"
            + "var t=st[0];if(t&&t.shadowRoot&&t.shadowRoot.elementsFromPoint){var s2=t.shadowRoot.elementsFromPoint(x,y);"
            + "for(var k=0;k<s2.length&&k<8;k++)out.push('   S '+desc(s2[k]));}"
            + "for(var j=0;j<st.length&&j<14;j++)out.push('   '+desc(st[j]));}"
            + "return out.join('\\n');}catch(e){return 'diag error '+e;}})()";

    private Diagnostics() {
    }

    static void start() {
        Log.i(TAG, "Diagnostic mode on (Android " + Build.VERSION.SDK_INT + ", "
                + Build.MANUFACTURER + " " + Build.MODEL + ")");
        try {
            WebView.setWebContentsDebuggingEnabled(true);
        } catch (Throwable t) {
            Log.w(TAG, "Could not enable WebView debugging", t);
        }
    }

    /** Logs long text line by line, in pieces logcat does not truncate. */
    static void log(String header, String text) {
        Log.i(TAG, "===== " + header);
        for (String line : text.split("\n")) {
            for (int i = 0; i < line.length(); i += 3000) {
                Log.i(TAG, line.substring(i, Math.min(line.length(), i + 3000)));
            }
        }
        Log.i(TAG, "===== end");
    }

    // region Native screens.

    static void maybeDumpNative(Window window, View decor) {
        long now = SystemClock.uptimeMillis();
        if (now - lastNativeDump < NATIVE_INTERVAL_MS) return;
        lastNativeDump = now;
        try {
            StringBuilder out = new StringBuilder();
            int[] count = {0};
            dumpView(decor, 0, out, count);
            int hash = out.toString().hashCode();
            if (hash == lastNativeHash) return;
            lastNativeHash = hash;
            log("NATIVE " + window.getContext().getClass().getName() + " " + windowState(window), out.toString());
        } catch (Throwable t) {
            Log.w(TAG, "Native dump failed", t);
        }
    }

    private static String windowState(Window window) {
        StringBuilder s = new StringBuilder();
        try {
            Context context = window.getContext();
            int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            s.append("night=").append(night == Configuration.UI_MODE_NIGHT_YES);
            if (Build.VERSION.SDK_INT >= 29) {
                TypedArray a = context.obtainStyledAttributes(
                        new int[]{android.R.attr.forceDarkAllowed, android.R.attr.isLightTheme});
                s.append(" themeForceDarkAllowed=").append(a.getBoolean(0, false));
                s.append(" themeIsLight=").append(a.getBoolean(1, true));
                a.recycle();
                s.append(" forceDarkApplies=").append(NativeDarkener.forceDarkApplies(window));
                s.append(" decorForceDarkAllowed=").append(window.getDecorView().isForceDarkAllowed());
            }
            try {
                Class<?> delegate = Class.forName("androidx.appcompat.app.AppCompatDelegate");
                s.append(" appCompatNightMode=").append(delegate.getMethod("getDefaultNightMode").invoke(null));
            } catch (Throwable ignored) {
                // No AppCompat.
            }
        } catch (Throwable t) {
            s.append(" state error ").append(t);
        }
        return s.toString();
    }

    private static void dumpView(View view, int depth, StringBuilder out, int[] count) {
        if (count[0]++ > MAX_VIEWS) return;
        if (view.getVisibility() != View.VISIBLE) return;
        for (int i = 0; i < Math.min(depth, 40); i++) out.append(' ');
        out.append(view.getClass().getName());
        try {
            if (view.getId() != View.NO_ID) {
                out.append(" #").append(view.getResources().getResourceEntryName(view.getId()));
            }
        } catch (Throwable ignored) {
            // Generated id.
        }
        int[] location = new int[2];
        view.getLocationOnScreen(location);
        out.append(' ').append(view.getWidth()).append('x').append(view.getHeight())
                .append('@').append(location[0]).append(',').append(location[1]);
        if (view.getAlpha() < 1f) out.append(" alpha=").append(view.getAlpha());
        if (Build.VERSION.SDK_INT >= 29 && !view.isForceDarkAllowed()) out.append(" noForceDark");
        if (view.getLayerType() != View.LAYER_TYPE_NONE) out.append(" layer=").append(view.getLayerType());
        Drawable background = view.getBackground();
        if (background != null) out.append(" bg=").append(describe(background, 0));
        if (view instanceof TextView) {
            TextView text = (TextView) view;
            out.append(" textColor=").append(hex(text.getCurrentTextColor()));
            CharSequence content = text.getText();
            if (content instanceof Spanned) {
                ForegroundColorSpan[] spans = ((Spanned) content).getSpans(0, content.length(), ForegroundColorSpan.class);
                if (spans.length > 0) out.append(" spanColor=").append(hex(spans[0].getForegroundColor()))
                        .append('x').append(spans.length);
            }
            String snippet = content == null ? "" : content.toString().replace('\n', ' ');
            out.append(" \"").append(snippet.length() > 30 ? snippet.substring(0, 30) : snippet).append('"');
        } else if (view instanceof ImageView) {
            Drawable d = ((ImageView) view).getDrawable();
            out.append(" img=").append(d == null ? "-" : d.getClass().getSimpleName());
            if (((ImageView) view).getColorFilter() != null) out.append(" filtered");
        }
        out.append('\n');
        if (view instanceof WebView) return;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0, n = group.getChildCount(); i < n; i++) dumpView(group.getChildAt(i), depth + 1, out, count);
        }
    }

    private static String describe(Drawable d, int depth) {
        StringBuilder s = new StringBuilder(d.getClass().getName());
        try {
            if (d instanceof ColorDrawable) {
                s.append('(').append(hex(((ColorDrawable) d).getColor())).append(')');
            } else if (d instanceof GradientDrawable && Build.VERSION.SDK_INT >= 24
                    && ((GradientDrawable) d).getColor() != null) {
                s.append('(').append(hex(((GradientDrawable) d).getColor().getDefaultColor())).append(')');
            } else if (d instanceof LayerDrawable && depth < 2) {
                LayerDrawable layers = (LayerDrawable) d;
                s.append('[');
                for (int i = 0; i < layers.getNumberOfLayers(); i++) {
                    Drawable layer = layers.getDrawable(i);
                    if (i > 0) s.append(", ");
                    s.append(layer == null ? "-" : describe(layer, depth + 1));
                }
                s.append(']');
            } else {
                Method getColor = d.getClass().getMethod("getColor");
                if (getColor.getReturnType() == int.class) {
                    s.append('(').append(hex((Integer) getColor.invoke(d))).append(')');
                }
            }
        } catch (Throwable ignored) {
            // No color to show.
        }
        if (Build.VERSION.SDK_INT >= 21 && d.getColorFilter() != null) s.append(" filtered");
        return s.toString();
    }

    private static String hex(int color) {
        return String.format("#%08X", color);
    }

    // endregion

    // region Web pages.

    static void scheduleWebDump(final WebView webView) {
        Long last = lastWebDump.get(webView);
        long now = SystemClock.uptimeMillis();
        if (last != null && now - last < 3000) return;
        lastWebDump.put(webView, now);
        for (long delay : new long[]{4000, 12000}) {
            webView.postDelayed(new Runnable() {
                @Override
                public void run() {
                    dumpWeb(webView);
                }
            }, delay);
        }
    }

    private static void dumpWeb(final WebView webView) {
        try {
            final String url = String.valueOf(webView.getUrl());
            final String type = webView.getClass().getName();
            webView.evaluateJavascript(WEB_JS, value -> {
                String text = value;
                try {
                    Object decoded = new JSONTokener(value).nextValue();
                    if (decoded instanceof String) text = (String) decoded;
                } catch (Throwable ignored) {
                    // Keep the raw value.
                }
                log("WEB " + type + " " + webView.getWidth() + "x" + webView.getHeight() + " " + url, text);
            });
        } catch (Throwable t) {
            Log.w(TAG, "Web dump failed", t);
        }
    }

    // endregion
}
