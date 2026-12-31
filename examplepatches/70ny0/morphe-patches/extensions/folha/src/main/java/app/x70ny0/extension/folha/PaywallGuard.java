package app.x70ny0.extension.folha;

import android.webkit.WebView;

/** Removes the client-side paywall overlay in Folha WebViews. */
@SuppressWarnings("unused")
public final class PaywallGuard {
    private static final String SCRIPT =
        "(function(){" +
        "if(window.__x70ny0PaywallGuard)return;" +
        "window.__x70ny0PaywallGuard=true;" +
        "var css='#paywall-screen,#paywall-fill,#paywall-flutuante{display:none!important;}'" +
        "+'html,body{overflow:auto!important;height:auto!important;position:static!important;}'" +
        "+'#paywall-content{position:static!important;height:auto!important;" +
        "overflow:visible!important;width:auto!important;}'" +
        "+'#c-top-signup-inner,.c-top-signup-inner,[data-top-signup-theme]," +
        "[data-subscribe-advertising]{display:none!important;}'" +
        "+'[data-share-button=\"gift\"],.c-tools-share__button--gift,.gift-item," +
        ".c-modal-drop--gift{display:none!important;}'" +
        "+'.j-paywall{visibility:visible!important;}';" +
        "function ensure(){" +
        "try{" +
        "if(!document.getElementById('x70ny0-paywall-style')){" +
        "var s=document.createElement('style');" +
        "s.id='x70ny0-paywall-style';" +
        "s.textContent=css;" +
        "var root=document.head||document.documentElement;" +
        "if(root)root.appendChild(s);" +
        "}" +
        "}catch(e){}" +
        "restore();" +
        "}" +
        "function restore(){" +
        "try{" +
        "var w=document.getElementById('paywall-content');" +
        "if(w&&w.parentNode){" +
        "var p=w.parentNode;" +
        "while(w.firstChild)p.insertBefore(w.firstChild,w);" +
        "p.removeChild(w);" +
        "}" +
        "var jp=document.querySelector('.j-paywall');" +
        "if(jp)jp.style.visibility='visible';" +
        "var ids=['paywall-screen','paywall-fill','paywall-flutuante'];" +
        "for(var i=0;i<ids.length;i++){" +
        "var e=document.getElementById(ids[i]);" +
        "if(e&&e.parentNode)e.parentNode.removeChild(e);" +
        "}" +
        "if(document.documentElement){" +
        "document.documentElement.style.overflow='auto';" +
        "document.documentElement.style.height='auto';" +
        "}" +
        "if(document.body){" +
        "document.body.style.overflow='auto';" +
        "document.body.style.height='auto';" +
        "}" +
        "}catch(e){}" +
        "}" +
        "if(document.readyState==='loading'){" +
        "document.addEventListener('DOMContentLoaded',ensure,{once:true});" +
        "}" +
        "ensure();" +
        "var n=0;" +
        "var t=setInterval(function(){ensure();if(++n>120)clearInterval(t);},250);" +
        "})();";

    private PaywallGuard() {}

    private static boolean isFolhaPage(String url) {
        if (url == null) return false;
        try {
            android.net.Uri uri = android.net.Uri.parse(url);
            String host = uri.getHost();
            if (host == null) return false;
            host = host.toLowerCase(java.util.Locale.ROOT);
            if (host.startsWith("paywall.") || host.startsWith("login.")
                || host.startsWith("assinaturas.")) return false;
            return host.endsWith("folha.uol.com.br") || host.endsWith("folha.com.br");
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void inject(WebView view, String url) {
        if (view == null || !isFolhaPage(url)) return;
        try {
            view.evaluateJavascript(SCRIPT, null);
        } catch (Throwable ignored) {}
    }

    public static void onPageStarted(WebView view, String url) {
        inject(view, url);
    }

    public static void onPageFinished(WebView view, String url) {
        inject(view, url);
    }
}
