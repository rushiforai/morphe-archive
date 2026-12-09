package app.jofslash.extension.steam;

import android.net.Uri;
import android.webkit.WebView;

/** Called by the app's WebView client with each page. Each patch calls only its own method. */
@SuppressWarnings("unused")
public final class PagePatches {
    private PagePatches() {
    }

    public static void blackTheme(WebView view, String url) {
        try {
            if (Pages.allowed(url) == null) return;
            Pages.style(view, "black",
                    "html,body,body.v6,body.v7,.responsive_page_frame,.responsive_page_content,"
                            + ".responsive_page_template_content,.page_content_ctn,.game_page_background,"
                            + ".game_background_glow,.home_page_body_ctn,.home_page_content,.home_ctn,"
                            + ".home_tabs_row_ctn,.pagecontent,#main_content,.apphub_background,"
                            + ".apphub_HomeHeaderContent,.profile_page,.no_header.profile_page,"
                            + ".search_results,.blockbg,.review_ctn,.flat_page{"
                            + "background-color:#000!important;background-image:none!important}"
                            + "#store_header,#global_header,.responsive_header,#footer,#footer_spacer{"
                            + "background:#000!important}"
                            + ".game_area_purchase_game,.search_result_row,.tab_item,.apphub_Card,"
                            + ".block_content_inner,.user_reviews{background:#0d0d0d!important}");
        } catch (Throwable t) {
            Pages.error("Black theme", t);
        }
    }

    public static void directLinks(WebView view, String url) {
        try {
            if (Pages.allowed(url) == null) return;
            Pages.run(view, "if(window.jofslashLinks)return;window.jofslashLinks=1;"
                    + "document.addEventListener('click',function(e){"
                    + "var a=e.target&&e.target.closest&&e.target.closest('a[href*=\"/linkfilter/\"]');if(!a)return;"
                    + "var u=new URL(a.href);if(u.host!=='steamcommunity.com')return;"
                    + "var t=u.searchParams.get('u')||u.searchParams.get('url');"
                    + "if(t&&/^https?:\\/\\//i.test(t))a.href=t},true);");
        } catch (Throwable t) {
            Pages.error("Direct links", t);
        }
    }

    // The Custom CSS and JavaScript patch replaces these strings.
    // Methods and not constants, which the compiler would merge into other strings.
    private static String customCss() {
        return "JOFSLASH_STEAM_CUSTOM_CSS";
    }

    private static String customJs() {
        return "JOFSLASH_STEAM_CUSTOM_JS";
    }

    public static void customCode(WebView view, String url) {
        try {
            if (Pages.allowed(url) == null) return;
            if (!customCss().isEmpty()) Pages.style(view, "custom", customCss());
            if (!customJs().isEmpty()) {
                Pages.run(view, "if(window.jofslashCustom)return;window.jofslashCustom=1;\n" + customJs() + "\n");
            }
        } catch (Throwable t) {
            Pages.error("Custom code", t);
        }
    }

    /** Answers the birth date page the way the page itself remembers an answer, then goes on to the game. */
    public static void skipAgeCheck(WebView view, String url) {
        try {
            Uri uri = Pages.store(url);
            if (uri == null || !"agecheck".equals(Pages.first(uri))) return;
            // Once per page, so a page that can't be skipped (a setting, a region) doesn't load forever.
            Pages.run(view, "var k='jofslash-age'+location.pathname;if(sessionStorage.getItem(k))return;"
                    + "sessionStorage.setItem(k,'1');"
                    + "['birthtime=568022401','lastagecheckage=1-0-1988','wants_mature_content=1']"
                    + ".forEach(function(c){document.cookie=c+';path=/;max-age=31536000;secure'});"
                    + "location.replace(location.pathname.replace('/agecheck',''));");
        } catch (Throwable t) {
            Pages.error("Skip age check", t);
        }
    }

    public static void hideOwned(WebView view, String url) {
        try {
            Uri uri = Pages.store(url);
            if (uri == null) return;
            switch (Pages.first(uri)) {
                case "": case "search": case "tags": case "category": case "genre": case "specials":
                case "explore": case "recommended": case "developer": case "publisher": case "franchise":
                    Pages.style(view, "owned", ".ds_owned,.ds_ignored{display:none!important}");
            }
        } catch (Throwable t) {
            Pages.error("Hide owned games", t);
        }
    }

    public static void hideRecommendations(WebView view, String url) {
        try {
            Uri uri = Pages.store(url);
            if (uri == null) return;
            if (Pages.first(uri).isEmpty()) {
                Pages.style(view, "recommendations",
                        ".static_takeover_ctn,.home_page_takeover_link,.menu_takeover_background,"
                                + "#gift_card_banner_mobile,.home_gift_card_link,#module_recommender,"
                                + "#module_deep_dive,#module_community_recommendations,.recommended_creators_ctn,"
                                + ".recently_updated_block{display:none!important}");
            } else if (Pages.gameId(url) != null) {
                Pages.style(view, "recommendations",
                        ".steam_curators_block,#recommended_block,#franchise_block,#broadcast,"
                                + "[data-featuretarget*=morelike],[data-featuretarget*=more-like]"
                                + "{display:none!important}");
            }
        } catch (Throwable t) {
            Pages.error("Hide recommendations", t);
        }
    }

    /**
     * Pauses videos that start without a tap just before. The WebView's own setting isn't enough: it lets
     * muted videos play, and the store's are.
     */
    public static void stopAutoplay(WebView view, String url) {
        try {
            if (Pages.store(url) == null) return;
            Pages.run(view, "if(window.jofslashAutoplay)return;window.jofslashAutoplay=1;var tap=-1e9;"
                    + "function stop(v){if(performance.now()-tap>3000){v.autoplay=false;v.pause();"
                    + "v.jofslashStopped=1}else v.jofslashStopped=0}"
                    // The player starts before the click event. A scroll ends in pointercancel instead.
                    + "['pointerup','click'].forEach(function(n){"
                    + "window.addEventListener(n,function(){tap=performance.now()},true)});"
                    // The player still takes a stopped video for a playing one, and pauses it at the first tap.
                    + "window.addEventListener('click',function(e){setTimeout(function(){"
                    + "document.querySelectorAll('video').forEach(function(v){var r=v.getBoundingClientRect();"
                    + "if(v.jofslashStopped&&v.paused&&e.clientX>=r.left&&e.clientX<=r.right"
                    + "&&e.clientY>=r.top&&e.clientY<=r.bottom)v.play()})},300)},true);"
                    + "document.addEventListener('play',function(e){stop(e.target)},true);"
                    + "document.querySelectorAll('video').forEach(stop);");
        } catch (Throwable t) {
            Pages.error("Stop autoplay", t);
        }
    }

    /**
     * Hides short reviews and those found funny rather than helpful. The class names in the reviews are
     * generated, so this goes by structure: the text is right before the line, and the counts after it.
     */
    public static void filterReviews(WebView view, String url) {
        try {
            String id = Pages.gameId(url);
            if (id == null) return;
            Pages.run(view, "var root=document.getElementById('app_reviews_hash');"
                    + "if(!root||window.jofslashReviews)return;window.jofslashReviews=1;"
                    + "var sel='a[href$=\"/recommended/" + id + "\"],a[href*=\"/recommended/" + id + "/\"]',t=0;"
                    + "function num(e){return parseInt((e.textContent||'').replace(/[^0-9]/g,''),10)||0}"
                    + "function scan(){t=0;root.querySelectorAll('hr').forEach(function(hr){"
                    + "var text=hr.previousElementSibling,card=hr.parentElement,p;if(!text)return;"
                    + "while(card&&card!==root&&!card.querySelector(sel))card=card.parentElement;"
                    + "if(!card||card===root||card.querySelectorAll('hr').length!==1)return;"
                    + "while((p=card.parentElement)&&p!==root&&p.getAttribute('role')!=='list'"
                    + "&&p.querySelectorAll('hr').length===1)card=p;"
                    + "var funny=0,helpful=0;card.querySelectorAll(sel).forEach(function(a){"
                    + "var c=a.parentElement&&a.parentElement.previousElementSibling;"
                    + "if(c&&c.children.length===2&&(hr.compareDocumentPosition(c)&4)){"
                    + "helpful=num(c.children[0]);funny=num(c.children[1])}});"
                    + "var hide=text.textContent.trim().length<40||funny>2&&funny*2>helpful;"
                    + "var d=hide?'none':'';if(card.style.display!==d)card.style.display=d})}"
                    + "new MutationObserver(function(){if(!t)t=setTimeout(scan,300)})"
                    + ".observe(root,{childList:true,subtree:true});scan();");
        } catch (Throwable t) {
            Pages.error("Filter reviews", t);
        }
    }

    public static void gameLinks(WebView view, String url) {
        try {
            String id = Pages.gameId(url);
            if (id == null) return;
            Uri uri = Uri.parse(url);
            String name = uri.getPathSegments().size() > 2
                    ? uri.getPathSegments().get(2).replace('_', ' ').trim() : "";
            Pages.row(view, id, "links", "Links", new String[][]{
                    {"SteamDB", "https://steamdb.info/app/" + id + "/"},
                    {"PCGamingWiki", "https://www.pcgamingwiki.com/api/appid.php?appid=" + id},
                    {"HowLongToBeat", "https://howlongtobeat.com/"
                            + (name.isEmpty() ? "" : "?q=" + Uri.encode(name))},
            });
        } catch (Throwable t) {
            Pages.error("Game links", t);
        }
    }
}
