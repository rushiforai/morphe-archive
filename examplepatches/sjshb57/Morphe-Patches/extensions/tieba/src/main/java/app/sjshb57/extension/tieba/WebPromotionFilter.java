package app.sjshb57.extension.tieba;

import android.webkit.WebView;

import java.util.regex.Pattern;

public final class WebPromotionFilter {
    private static final String PREFIX = "https://tieba[.]baidu[.]com/mo/q/";
    private static final Pattern SEARCH_PAGE = Pattern.compile(
            PREFIX + "hybrid-usergrow-search/searchGlobal(/(history|sug|result|forum))?(/hybrid)?/?([?#].*)?");
    private static final Pattern FORUM_PAGE = Pattern.compile(
            PREFIX + "hybrid-main-forumtab/mainPage([?#].*)?");

    private WebPromotionFilter() {}

    private static boolean hideSearchPromotions() {
        return false;
    }

    private static boolean hideForumPromotions() {
        return false;
    }

    public static void filter(WebView view, String url) {
        if (view == null || url == null) return;
        String css;
        if (hideSearchPromotions() && SEARCH_PAGE.matcher(url).matches()) {
            css = "#colligate-yscroller .index-feed-cards:is(.banner-card,.offical-subscribe-card){display:none!important}";
        } else if (hideForumPromotions() && FORUM_PAGE.matcher(url).matches()) {
            css = ".forum-album-wrapper>.item-forum:has(>.operational-card-wrapper)"
                    + "{height:0!important;min-height:0!important;margin:0!important;overflow:hidden;visibility:hidden}";
        } else {
            return;
        }
        view.evaluateJavascript("(function(){if(document.getElementById('morphe-tieba-style'))return;"
                + "var s=document.createElement('style');s.id='morphe-tieba-style';"
                + "s.textContent='" + css + "';document.head.appendChild(s)})()", null);
    }
}
