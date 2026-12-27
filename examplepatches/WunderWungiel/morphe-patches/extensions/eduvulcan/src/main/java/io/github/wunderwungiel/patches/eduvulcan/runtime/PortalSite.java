package io.github.wunderwungiel.patches.eduvulcan.runtime;

import androidx.annotation.Nullable;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

/** Addresses and pages that belong to one city's web session. No I/O. */
public final class PortalSite {
    private static final String PORTAL = "eduvulcan.pl";
    private static final String MESSAGES = "wiadomosci." + PORTAL;
    private static final String DIARY = "uczen." + PORTAL;
    private static final String STS = "dziennik-logowanie.vulcan.net.pl";
    private static final Pattern VPARAM = Pattern.compile("\\bvar\\s+VParam\\s*=\\s*\\{(.*?)\\}\\s*;", Pattern.DOTALL);
    private static final Set<String> SSO_FIELDS = new HashSet<>(Arrays.asList("wa", "wresult", "wctx"));
    private final String cityPath;

    public PortalSite(String city) {
        if (!city.matches("[a-z0-9_-]{1,64}")) throw new IllegalArgumentException("Invalid site identity");
        cityPath = "/" + city + "/";
    }

    public URI appUri() {
        return URI.create("https://" + MESSAGES + cityPath + "App");
    }

    public boolean allowed(URI uri) {
        if (uri == null || !"https".equalsIgnoreCase(uri.getScheme()) || uri.getRawUserInfo() != null ||
            uri.getRawFragment() != null || (uri.getPort() != -1 && uri.getPort() != 443) || uri.getHost() == null) {
            return false;
        }
        String path = uri.getRawPath();
        if (path == null || path.contains("%") || path.contains("\\") || !path.equals(uri.normalize().getRawPath())) {
            return false;
        }
        String host = uri.getHost();
        return PORTAL.equalsIgnoreCase(host) || STS.equalsIgnoreCase(host) ||
            ((MESSAGES.equalsIgnoreCase(host) || DIARY.equalsIgnoreCase(host)) && path.startsWith(cityPath));
    }

    public boolean loginPage(String html) {
        Document doc = Jsoup.parse(html);
        return doc.selectFirst("input[name=UserName], input[name=Password], form#formTwoFactor, form#formConsents, form#formChangePassword") != null;
    }

    /** @return the anti-forgery token and the application GUID that the portal wants with every write, or null */
    @Nullable
    public String[] verification(URI uri, String html) {
        if (!allowed(uri) || !MESSAGES.equalsIgnoreCase(uri.getHost()) || !appUri().getPath().equals(uri.getPath()) || loginPage(html)) {
            return null;
        }
        for (Element script : Jsoup.parse(html).select("script")) {
            Matcher block = VPARAM.matcher(script.data());
            if (!block.find()) continue;
            String token = value(block.group(1), "antiForgeryToken");
            String guid = value(block.group(1), "appGuid");
            if (token != null && guid != null) return new String[]{token, guid};
        }
        return null;
    }

    @Nullable
    private static String value(String block, String name) {
        Matcher value = Pattern.compile("(?:^|[\\s,{])" + name + "\\s*:\\s*'([^']*)'").matcher(block);
        return value.find() && !value.group(1).trim().isEmpty() ? value.group(1) : null;
    }

    @Nullable
    public SsoForm ssoForm(URI origin, String html) {
        if (!allowed(origin) || loginPage(html)) return null;
        Elements forms = Jsoup.parse(html).select("form[name=hiddenform]");
        if (forms.size() != 1) return null;
        Element form = forms.first();
        if (!"post".equalsIgnoreCase(form.attr("method")) || !form.hasAttr("action")) return null;
        URI destination;
        try {
            destination = origin.resolve(form.attr("action"));
        } catch (IllegalArgumentException ex) {
            return null;
        }
        if (!allowed(destination)) return null;
        Set<String> fields = new HashSet<>();
        StringBuilder body = new StringBuilder();
        for (Element input : form.select("input, select, textarea, button")) {
            String name = input.attr("name");
            if (name.isEmpty() && "input".equals(input.tagName()) && "submit".equalsIgnoreCase(input.attr("type"))) continue;
            if (!"input".equals(input.tagName()) || !"hidden".equalsIgnoreCase(input.attr("type")) ||
                !SSO_FIELDS.contains(name) || !fields.add(name) || input.attr("value").isEmpty()) return null;
            if (body.length() != 0) body.append('&');
            body.append(encode(name)).append('=').append(encode(input.attr("value")));
        }
        return fields.equals(SSO_FIELDS) ? new SsoForm(destination, body.toString()) : null;
    }

    static String encode(String text) {
        try {
            return URLEncoder.encode(text, "UTF-8");
        } catch (UnsupportedEncodingException impossible) {
            throw new AssertionError(impossible);
        }
    }

    public static final class SsoForm {
        public final URI action;
        public final String body;

        private SsoForm(URI action, String body) {
            this.action = action;
            this.body = body;
        }
    }
}
