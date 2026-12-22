package app.morphe.extension.chmate;

import java.net.URI;

/** The board's HTML page can render a browser challenge; its text download cannot always do so. */
final class ReadingAuthRules {
    static final String BOARD_PAGE = "https://bbs.eddibb.cc/liveedge/";

    static boolean isReadingRequest(String url, String method) {
        try {
            URI uri = URI.create(url);
            if (isEdge(uri)) return ViewingUserAgentRules.reading(url, method);
            return secure(uri) && subjectListPath(uri.getRawPath())
                    && ("GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method));
        } catch (IllegalArgumentException | NullPointerException invalid) {
            return false;
        }
    }

    static boolean eligible(String url) {
        return isReadingRequest(url, "GET");
    }

    private static boolean isEdge(URI uri) {
        // ChMate 191 can ask its native Cloudflare dialog to open the original
        // HTTP subject.txt URL. Accept that exact Edge host here, then promote
        // it to BOARD_PAGE (HTTPS) before it reaches the WebView.
        return ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                && "bbs.eddibb.cc".equalsIgnoreCase(uri.getHost())
                && uri.getUserInfo() == null && uri.getPort() == -1 && uri.getRawFragment() == null;
    }

    private static boolean secure(URI uri) {
        return uri != null && "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
                && uri.getUserInfo() == null && (uri.getPort() == -1 || uri.getPort() == 443)
                && uri.getRawFragment() == null;
    }

    /** Siki and several boards keep their list at /subject.txt or a nested board path. */
    private static boolean subjectListPath(String path) {
        return path != null && path.matches("/(?:[^/?#]+/)*subject\\.txt");
    }

    static String page(String url){
        try {
            URI uri = URI.create(url);
            if (isEdge(uri) && ("/liveedge".equals(uri.getPath()) || "/liveedge/".equals(uri.getPath())
                    || ViewingUserAgentRules.reading(url, "GET"))) return BOARD_PAGE;
        } catch (IllegalArgumentException | NullPointerException invalid) { /* Preserve unknown URLs. */ }
        return url;
    }
    static boolean isPage(String url){
        try{
            URI uri=URI.create(url);
            if ("bbs.eddibb.cc".equalsIgnoreCase(uri.getHost()) && secure(uri))
                return "/liveedge/".equals(uri.getPath()) || "/liveedge".equals(uri.getPath());
            return secure(uri) && subjectListPath(uri.getRawPath());
        }catch(IllegalArgumentException|NullPointerException invalid){return false;}
    }
    static boolean challengeTitle(String title){
        String value=title.toLowerCase(java.util.Locale.ROOT);
        return value.contains("just a moment")||value.contains("attention required")
                ||value.contains("確認が必要")||value.contains("しばらくお待ち")||value.contains("access denied");
    }
    private ReadingAuthRules(){}
}
