package semicoloncolonel.mobilestream.extension.tubi.ads;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebView;

import java.lang.ref.WeakReference;

/**
 * Tubi Android TV: the web-player half of Mask live ad breaks.
 *
 * Tubi's TV interface is a web app (ott-androidtv.tubitv.com) in TubiWebView.
 * Third-party live channels, such as Dateline 24/7, play inside it, in the
 * web app's own hls.js player ("tubi-web-live"). Their ads are stitched in by
 * Tubi's SSAI services, Apollo or Yospace, and the web app's ad clients read
 * the markers and raise the player events tb_adStart, tb_adTime (on every
 * time update during an ad), tb_adComplete, and tb_adPodComplete (Apollo
 * only). The live player re-emits each one through PlayerEventEmitter.emit,
 * which every Tubi web player inherits.
 *
 * The script below reaches that class through the page's webpack runtime: it
 * pushes an empty chunk, whose runtime callback receives __webpack_require__,
 * finds the PlayerEventEmitter module by its source text, and wraps emit. Only
 * events emitted by the live player itself are forwarded, so previews,
 * trailers, and background ads on the home screen are left alone. The script
 * is evaluated every few seconds and does nothing once installed in the
 * current page, so it survives reloads and late loading.
 */
@SuppressWarnings("unused")
public final class TubiLiveWeb {
    private static final String TAG = "MSP-TUBI-LIVE";
    private static final String BRIDGE = "MSPTubiLive";
    private static final long INJECT_INTERVAL_MS = 4_000L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WeakReference<WebView> webViewRef = new WeakReference<>(null);
    private static String lastStatus;

    private static final String SCRIPT = ""
            + "(function(){"
            + "var w=window;"
            + "if(w.__mspTubiLive)return 'installed';"
            + "if(typeof w." + BRIDGE + "==='undefined')return 'waiting: no bridge';"
            + "var chunks=w.webpackChunk;"
            + "if(!chunks||typeof chunks.push!=='function')return 'waiting: no webpack';"
            + "var req=null;"
            + "try{chunks.push([['msp-tubi-live-'+Date.now()],{},function(r){req=r;}]);}"
            + "catch(e){return 'error: '+e;}"
            + "if(!req||!req.m)return 'error: no webpack require';"
            + "var id=null;"
            + "for(var k in req.m){"
            + "if(!Object.prototype.hasOwnProperty.call(req.m,k))continue;"
            + "var src='';"
            + "try{src=Function.prototype.toString.call(req.m[k]);}catch(e){continue;}"
            + "if(src.indexOf('PlayerEventEmitter=')!==-1&&src.indexOf('setupProxyAdPlayerEvents')!==-1){id=k;break;}"
            + "}"
            + "if(id===null)return 'waiting: no PlayerEventEmitter';"
            + "var mod=req(id);"
            + "var E=mod&&mod.PlayerEventEmitter;"
            + "if(!E||!E.prototype||typeof E.prototype.emit!=='function')return 'error: no emit';"
            + "var emit=E.prototype.emit;"
            + "var WANTED={tb_adStart:1,tb_adTime:1,tb_adComplete:1,tb_adPodComplete:1};"
            + "var lastTime=0;"
            + "E.prototype.emit=function(type){"
            + "try{"
            + "if(WANTED[type]===1&&this&&(this.playerName==='tubi-web-live'||this.previousAdPosition!==undefined)){"
            + "var now=Date.now();"
            + "if(type!=='tb_adTime'||now-lastTime>=1000){"
            + "if(type==='tb_adTime')lastTime=now;"
            + "w." + BRIDGE + ".onAdEvent(type);"
            + "}"
            + "}"
            + "}catch(e){}"
            + "return emit.apply(this,arguments);"
            + "};"
            + "w.__mspTubiLiveMute=function(mute){"
            + "var v=document.getElementsByTagName('video'),n=0;"
            + "for(var i=0;i<v.length;i++){"
            + "if(mute){if(!v[i].muted){v[i].muted=true;v[i].setAttribute('data-msp-muted','1');n++;}}"
            + "else if(v[i].getAttribute('data-msp-muted')==='1'){v[i].muted=false;v[i].removeAttribute('data-msp-muted');n++;}"
            + "}"
            + "return n;"
            + "};"
            + "w.__mspTubiLive=true;"
            + "return 'installed now';"
            + "})()";

    // Named classes, not lambdas: see the -repackageclasses note in
    // proguard-rules.pro.
    private static final class Injector implements Runnable {
        @Override
        public void run() {
            WebView view = webViewRef.get();
            if (view == null) return; // the web view is gone; stop
            try {
                if (view.isAttachedToWindow()) view.evaluateJavascript(SCRIPT, new StatusLogger());
            } catch (Throwable t) {
                Log.w(TAG, "web script failed: " + t);
            }
            MAIN.postDelayed(this, INJECT_INTERVAL_MS);
        }
    }

    private static final class StatusLogger implements ValueCallback<String> {
        @Override
        public void onReceiveValue(String value) {
            if (value == null || value.equals(lastStatus)) return;
            lastStatus = value;
            Log.i(TAG, "web player hook: " + value);
        }
    }

    private static final Injector INJECTOR = new Injector();

    /** The bridge the script calls. @JavascriptInterface methods run on a WebView thread. */
    public static final class Bridge {
        @JavascriptInterface
        public void onAdEvent(String type) {
            if (type == null) return;
            switch (type) {
                case "tb_adStart":
                case "tb_adTime":
                    TubiLiveMask.onWebAdTick();
                    break;
                case "tb_adComplete":
                    TubiLiveMask.onWebAdComplete();
                    break;
                case "tb_adPodComplete":
                    TubiLiveMask.onWebAdPodComplete();
                    break;
                default:
                    break;
            }
        }
    }

    private TubiLiveWeb() {
    }

    /**
     * Called at the end of each TubiWebView constructor, before the web app is
     * loaded, so the bridge is present on the first page.
     */
    public static void attach(WebView view) {
        if (view == null) return;
        try {
            view.addJavascriptInterface(new Bridge(), BRIDGE);
        } catch (Throwable t) {
            Log.w(TAG, "could not add the web bridge: " + t);
            return;
        }
        webViewRef = new WeakReference<>(view);
        lastStatus = null;
        MAIN.removeCallbacks(INJECTOR);
        MAIN.postDelayed(INJECTOR, INJECT_INTERVAL_MS);
    }

    /** Mutes or restores the web app's video elements. Returns true if the call was made. */
    static boolean setVideoMuted(boolean mute) {
        WebView view = webViewRef.get();
        if (view == null) return false;
        try {
            view.evaluateJavascript(
                    "(window.__mspTubiLiveMute&&window.__mspTubiLiveMute(" + mute + "))", null);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "web mute(" + mute + ") failed: " + t);
            return false;
        }
    }
}
