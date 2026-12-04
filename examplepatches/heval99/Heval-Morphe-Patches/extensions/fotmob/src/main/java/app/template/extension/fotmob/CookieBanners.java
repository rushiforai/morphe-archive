package app.template.extension.fotmob;

/**
 * The page script of "Hide cookie banners" (pure Java, so CookieBannersTest pins it on the JVM).
 *
 * Cosmetic only: the banners of the common consent platforms are hidden and the scroll lock they
 * put on the page is undone. No answer is given to the consent platform and no request is blocked,
 * so the site treats the visit as "no choice made yet" and embeds that wait for consent (videos,
 * social posts) may stay empty.
 */
final class CookieBanners {

    private CookieBanners() {
    }

    /** Id of the injected style element; also guards the script against running twice per page. */
    static final String STYLE_ID = "morphe-cookie-banners";

    /**
     * Consent banner containers and their backdrops. Only ids and class names the consent platforms
     * use for their own UI: none of them can match article content.
     */
    static final String[] CONTAINERS = {
        // OneTrust
        "#onetrust-consent-sdk",
        "#onetrust-banner-sdk",
        ".onetrust-pc-dark-filter",
        // Didomi
        "#didomi-host",
        // Quantcast Choice
        "#qc-cmp2-container",
        ".qc-cmp2-container",
        // Sourcepoint
        "[id^=sp_message_container]",
        ".sp_veil",
        // Usercentrics
        "#usercentrics-root",
        "#usercentrics-cmp-ui",
        // Google Funding Choices
        ".fc-consent-root",
        // Cookiebot
        "#CybotCookiebotDialog",
        "#CybotCookiebotDialogBodyUnderlay",
        // TrustArc
        "#truste-consent-track",
        "#consent_blackbar",
        ".truste_overlay",
        ".truste_box_overlay",
    };

    /**
     * Classes the consent platforms put on html or body to stop the page from scrolling while their
     * banner is shown. These elements are the page itself, so they are never hidden: only their
     * overflow is reset.
     */
    static final String[] SCROLL_LOCKS = {
        "didomi-popup-open",
        "sp-message-open",
        "qc-cmp-ui-showing",
        "CybotCookiebotDialogActive",
    };

    /** The style sheet: hide every container, and let html and body scroll under a lock class. */
    static String css() {
        StringBuilder css = new StringBuilder();
        for (int i = 0; i < CONTAINERS.length; i++) {
            if (i > 0) css.append(',');
            css.append(CONTAINERS[i]);
        }
        css.append("{display:none!important;visibility:hidden!important}");
        StringBuilder locks = new StringBuilder();
        for (String lock : SCROLL_LOCKS) {
            if (locks.length() > 0) locks.append(',');
            locks.append("html.").append(lock).append(',')
                .append("html.").append(lock).append(" body,")
                .append("body.").append(lock);
        }
        css.append(locks).append("{overflow:auto!important}");
        return css.toString();
    }

    /** The containers as one selector list, for querySelectorAll. */
    static String selector() {
        StringBuilder all = new StringBuilder();
        for (String container : CONTAINERS) {
            if (all.length() > 0) all.append(',');
            all.append(container);
        }
        return all.toString();
    }

    /**
     * The script evaluated in the page (after it becomes visible and once it finished loading). It
     * adds the style sheet, also hides every container through an inline !important style (in case
     * the site's content security policy refuses the style element), and resets the overflow of html
     * and body only while they carry one of the {@link #SCROLL_LOCKS} classes, so a site's own menu
     * or gallery lock (or a container kept after consent) is never touched. Consent platforms add their banner late, so
     * MutationObservers repeat this (coalesced to one pass per 150 ms) whenever nodes are added
     * anywhere or html/body change their class or style. A second run on the same page only
     * repeats the pass.
     */
    static String script() {
        StringBuilder locks = new StringBuilder("[");
        for (int i = 0; i < SCROLL_LOCKS.length; i++) {
            if (i > 0) locks.append(',');
            locks.append(jsString(SCROLL_LOCKS[i]));
        }
        locks.append(']');
        return "(function(){try{"
            + "var w=window;"
            + "if(w.__morpheCookieBanners){w.__morpheCookieBanners();return;}"
            + "var CSS=" + jsString(css()) + ";"
            + "var SEL=" + jsString(selector()) + ";"
            + "var LOCKS=" + locks + ";"
            + "var ID=" + jsString(STYLE_ID) + ";"
            + "function unlock(r){if(!r||!r.classList)return;"
            + "var locked=false;"
            + "for(var k=0;k<LOCKS.length;k++){if(r.classList.contains(LOCKS[k]))locked=true;}"
            + "if(!locked)return;"
            + "var s=w.getComputedStyle(r);"
            + "if(s.overflow==='hidden'||s.overflowY==='hidden'){r.style.setProperty('overflow','auto','important');}}"
            + "var queued=false;"
            + "function later(){if(queued)return;queued=true;"
            + "setTimeout(function(){queued=false;try{apply();}catch(e){}},150);}"
            + "var watched=[];"
            + "function watch(el){if(!el||!w.MutationObserver||watched.indexOf(el)>=0)return;watched.push(el);"
            + "new MutationObserver(later).observe(el,{attributes:true,attributeFilter:['class','style']});}"
            + "function apply(){var d=document;var root=d.documentElement;if(!root)return;"
            + "if(!d.getElementById(ID)){var st=d.createElement('style');st.id=ID;st.textContent=CSS;"
            + "(d.head||root).appendChild(st);}"
            + "var n=d.querySelectorAll(SEL);"
            + "for(var i=0;i<n.length;i++){if(n[i].style.getPropertyValue('display')!=='none'){"
            + "n[i].style.setProperty('display','none','important');}}"
            + "unlock(root);unlock(d.body);"
            + "watch(root);watch(d.body);}"
            + "w.__morpheCookieBanners=apply;"
            + "apply();"
            + "if(w.MutationObserver){new MutationObserver(later)"
            + ".observe(document.documentElement,{childList:true,subtree:true});}"
            + "}catch(e){}})();";
    }

    /** [value] as a single-quoted JavaScript string literal. */
    static String jsString(String value) {
        StringBuilder out = new StringBuilder(value.length() + 2).append('\'');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\': out.append("\\\\"); break;
                case '\'': out.append("\\'"); break;
                case '\n': out.append("\\n"); break;
                case '\r': out.append("\\r"); break;
                case '<': out.append("\\x3c"); break;
                default: out.append(c);
            }
        }
        return out.append('\'').toString();
    }
}
