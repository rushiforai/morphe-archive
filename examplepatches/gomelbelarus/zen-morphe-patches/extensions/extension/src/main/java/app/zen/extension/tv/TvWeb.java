package app.zen.extension.tv;

import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Статьи и сюжеты новостей открываются веб-страницей. На телевизоре (широкий экран) обложка статьи
 * растягивается на весь экран, и текста не видно. Сюда добавляется стиль: картинки, видео и обложки
 * не выше 60% экрана, без обрезки, и текст сразу виден под ними.
 */
final class TvWeb {
    private static final String CSS =
            "img,picture,video,svg image{max-height:60vh!important;object-fit:contain!important;}"
            + "picture img,figure img{height:auto!important;max-width:100%!important;margin:0 auto!important;}"
            + "figure,picture{max-height:62vh!important;}"
            + "[class*='cover' i],[class*='hero' i],[class*='headerImage' i],[class*='header-image' i],"
            + "[class*='full-screen' i],[class*='fullscreen' i]{max-height:65vh!important;min-height:0!important;}"
            + "[style*='100vh']{min-height:0!important;max-height:65vh!important;}";

    private static final String JS = "(function(){try{if(document.getElementById('zen-tv-css'))return;"
            + "var s=document.createElement('style');s.id='zen-tv-css';s.textContent=" + quote(CSS) + ";"
            + "(document.head||document.documentElement).appendChild(s);}catch(e){}})();";

    private static final Map<WebView, Long> INJECTED_AT = new WeakHashMap<>();
    private static final Map<WebView, String> URLS = new WeakHashMap<>();
    private static long scannedAt;

    private TvWeb() {}

    /** Из обработчика разметки окна (не чаще раза в 700 мс). */
    static void sync(View decor) {
        long now = SystemClock.uptimeMillis();
        if (now - scannedAt < 700) return;
        scannedAt = now;
        find(decor, now);
    }

    private static void find(View v, long now) {
        if (!v.isShown()) return;
        if (v instanceof WebView) {
            inject((WebView) v, now);
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) find(g.getChildAt(i), now);
        }
    }

    private static void inject(final WebView web, long now) {
        try {
            String url = web.getUrl();
            if (url == null || !url.startsWith("http")) return;
            Long at = INJECTED_AT.get(web);
            boolean changed = !url.equals(URLS.get(web));
            // Новая страница — сразу; та же — повторно раз в 3 с (страница могла перезагрузиться внутри).
            if (!changed && at != null && now - at < 3000) return;
            INJECTED_AT.put(web, now);
            URLS.put(web, url);
            web.evaluateJavascript(JS, null);
            if (changed) {
                TvLog.add("Веб-страница: стиль для телевизора — " + (url.length() > 60 ? url.substring(0, 60) + "…" : url));
                // Страница ещё грузится: повтор через 1,5 и 4 с.
                web.postDelayed(new Runnable() {
                    @Override public void run() { safeEval(web); }
                }, 1500);
                web.postDelayed(new Runnable() {
                    @Override public void run() { safeEval(web); }
                }, 4000);
            }
        } catch (Throwable t) {
            Log.w(TvMode.TAG, "web css", t);
        }
    }

    private static void safeEval(WebView web) {
        try {
            if (web.isAttachedToWindow()) web.evaluateJavascript(JS, null);
        } catch (Throwable ignored) {
        }
    }

    private static String quote(String s) {
        return "'" + s.replace("\\", "\\\\").replace("'", "\\'") + "'";
    }
}
