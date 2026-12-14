package app.morphe.extension.chmate;

import java.net.URI;

/** The board's HTML page can render a browser challenge; its text download cannot always do so. */
final class ReadingAuthRules {
    static final String BOARD_PAGE = "https://bbs.eddibb.cc/liveedge/";

    static boolean isReadingRequest(String url, String method) {
        try {
            URI uri = URI.create(url);
            return isEdge(uri) && ViewingUserAgentRules.reading(url, method);
        } catch (IllegalArgumentException | NullPointerException invalid) {
            return false;
        }
    }

    private static boolean isEdge(URI uri) {
        return "https".equals(uri.getScheme()) && "bbs.eddibb.cc".equals(uri.getHost())
                && uri.getUserInfo() == null && uri.getPort() == -1;
    }

    static String page(String url){
        return isPage(url) || isReadingRequest(url, "GET") ? BOARD_PAGE : url;
    }
    static boolean isPage(String url){
        try{
            URI uri=URI.create(url);
            return isEdge(uri) && ("/liveedge/".equals(uri.getPath()) || "/liveedge".equals(uri.getPath()));
        }catch(IllegalArgumentException|NullPointerException invalid){return false;}
    }
    static boolean challengeTitle(String title){
        String value=title.toLowerCase(java.util.Locale.ROOT);
        return value.contains("just a moment")||value.contains("attention required")
                ||value.contains("確認が必要")||value.contains("しばらくお待ち")||value.contains("access denied");
    }
    private ReadingAuthRules(){}
}
