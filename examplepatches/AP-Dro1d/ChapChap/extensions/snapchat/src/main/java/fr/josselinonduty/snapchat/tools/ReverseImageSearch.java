package fr.josselinonduty.snapchat.tools;

import java.net.URLEncoder;

/** Bettercord-inspired reverse image search URL builder for public image links. */
public final class ReverseImageSearch {
    public static final String[] PROVIDERS = {"Google Lens", "TinEye", "SauceNAO", "Yandex"};

    private ReverseImageSearch() {}

    public static boolean validImageUrl(String raw) {
        if (raw == null) return false;
        String s = raw.trim();
        if (s.isEmpty() || s.length() > 2048 || s.contains("\n") || s.contains("\r")) return false;
        return s.startsWith("https://") || s.startsWith("http://");
    }

    public static String searchUrl(int provider, String rawUrl) {
        String url = rawUrl == null ? "" : rawUrl.trim();
        String enc;
        try {
            enc = URLEncoder.encode(url, "UTF-8");
        } catch (Throwable t) {
            enc = url;
        }
        switch (provider) {
            case 1: return "https://tineye.com/search?url=" + enc;
            case 2: return "https://saucenao.com/search.php?url=" + enc;
            case 3: return "https://yandex.com/images/search?rpt=imageview&url=" + enc;
            case 0:
            default: return "https://lens.google.com/uploadbyurl?url=" + enc;
        }
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        String img = "https://example.com/pic one.png?x=1";
        boolean urls = PROVIDERS.length == 4
                && searchUrl(0, img).startsWith("https://lens.google.com/uploadbyurl?url=")
                && searchUrl(1, img).startsWith("https://tineye.com/search?url=")
                && searchUrl(2, img).startsWith("https://saucenao.com/search.php?url=")
                && searchUrl(3, img).startsWith("https://yandex.com/images/search?rpt=imageview&url=")
                && searchUrl(0, img).contains("pic+one.png%3Fx%3D1");
        sb.append((urls ? "PASS " : "FAIL ") + "reverse_image_search_provider_urls\n");
        if (urls) pass++; else fail++;
        boolean valid = validImageUrl(" https://example.com/x.jpg ") && validImageUrl("http://example.com/x")
                && !validImageUrl("ftp://example.com/x") && !validImageUrl("javascript:alert(1)") && !validImageUrl("");
        sb.append((valid ? "PASS " : "FAIL ") + "reverse_image_search_url_gate\n");
        if (valid) pass++; else fail++;
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
