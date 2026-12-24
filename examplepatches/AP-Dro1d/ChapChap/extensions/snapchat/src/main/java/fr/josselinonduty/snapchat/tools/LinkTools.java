package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.app.Activity;
import android.app.AlertDialog;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;

import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Cleans tracking parameters from links in clipboard text. */
public final class LinkTools {
    private static final Pattern URL = Pattern.compile("https?://[^\\s<>\"']+", Pattern.CASE_INSENSITIVE);

    private static final Set<String> TRACKING_EXACT = new HashSet<>(Arrays.asList(
            "fbclid", "gclid", "gclsrc", "dclid", "msclkid", "igshid", "igsh", "mibextid",
            "si", "feature", "ref", "ref_src", "ref_url", "source", "share_id", "shareid",
            "share", "shares", "trk", "trackingid", "campaign", "scid", "xtor", "at_medium",
            "at_campaign", "mc_cid", "mc_eid", "yclid", "_hsenc", "_hsmi", "vero_id",
            "oly_enc_id", "oly_anon_id", "s_cid", "icid", "ncid", "smid", "partner", "cid",
            "sr_share", "spm", "scm", "__twitter_impression", "guccounter", "guce_referrer",
            "guce_referrer_sig", "_r", "_t", "referrer", "referer", "from", "via", "shareid",
            "utm", "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content",
            "utm_id", "utm_name", "utm_reader", "utm_referrer", "utm_social", "utm_social-type",
            "twclid", "ttclid", "li_fat_id", "wickedid", "epik", "pp_source", "cvid", "form",
            "sk", "gs_lcrp", "ved", "ei", "oq", "aqs", "client", "hsct", "mkt_tok"
    ));

    private static final Set<String> KEEP_ON_YOUTUBE = new HashSet<>(Arrays.asList("v", "t", "list", "index"));

    private LinkTools() {}

    public static String cleanText(String input) {
        if (input == null || input.isEmpty()) return input;
        Matcher matcher = URL.matcher(input);
        StringBuffer out = new StringBuffer();
        while (matcher.find()) {
            String raw = matcher.group();
            String suffix = "";
            while (raw.length() > 0) {
                char c = raw.charAt(raw.length() - 1);
                if (c == '.' || c == ',' || c == ')' || c == ']' || c == ';' || c == '!' || c == '?') {
                    suffix = c + suffix;
                    raw = raw.substring(0, raw.length() - 1);
                } else {
                    break;
                }
            }
            String cleaned;
            try {
                cleaned = cleanUrl(raw) + suffix;
            } catch (Throwable t) {
                cleaned = matcher.group();
            }
            matcher.appendReplacement(out, Matcher.quoteReplacement(cleaned));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    public static String cleanUrl(String raw) {
        URI uri;
        try {
            uri = new URI(raw);
        } catch (Throwable t) {
            return raw;
        }
        String query = uri.getRawQuery();
        String fragment = uri.getRawFragment();
        if (query == null && fragment == null) return raw;
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
        boolean youtube = host.endsWith("youtube.com") || host.endsWith("youtu.be");

        StringBuilder sb = new StringBuilder();
        String scheme = uri.getScheme() == null ? "https" : uri.getScheme();
        sb.append(scheme).append("://").append(uri.getRawAuthority() == null ? "" : uri.getRawAuthority());
        if (uri.getRawPath() != null) sb.append(uri.getRawPath());

        if (query != null && !query.isEmpty()) {
            List<String> kept = new ArrayList<>();
            for (String pair : query.split("&")) {
                if (pair.isEmpty()) continue;
                int eq = pair.indexOf('=');
                String key = eq < 0 ? pair : pair.substring(0, eq);
                String lower = urlDecode(key).toLowerCase(Locale.ROOT);
                boolean tracking = lower.startsWith("utm_") || TRACKING_EXACT.contains(lower);
                if (youtube && KEEP_ON_YOUTUBE.contains(lower)) tracking = false;
                if (!tracking) kept.add(pair);
            }
            if (!kept.isEmpty()) {
                sb.append('?');
                for (int i = 0; i < kept.size(); i++) {
                    if (i > 0) sb.append('&');
                    sb.append(kept.get(i));
                }
            }
        }
        if (fragment != null && !fragment.isEmpty()) {
            String lower = fragment.toLowerCase(Locale.ROOT);
            if (!lower.startsWith("utm_") && !lower.contains("fbclid")
                    && !lower.contains("gclid") && !lower.contains("echobox")) {
                sb.append('#').append(fragment);
            }
        }
        return sb.toString();
    }

    private static String urlDecode(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8.name());
        } catch (Throwable t) {
            return value;
        }
    }

    /** Returns cleaned text, or null when there is nothing to clean. */
    public static String cleanClipboard(Context context) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) return null;
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) return null;
            CharSequence text = clip.getItemAt(0).coerceToText(context);
            if (text == null) return null;
            String raw = text.toString();
            if (!raw.contains("http")) return null;
            String cleaned = cleanText(raw);
            if (cleaned.equals(raw)) return null;
            cm.setPrimaryClip(ClipData.newPlainText("SnapTweaks cleaned link", cleaned));
            return cleaned;
        } catch (Throwable t) {
            return null;
        }
    }

    public static String readClipboard(Context context) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) return "";
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) return "";
            CharSequence text = clip.getItemAt(0).coerceToText(context);
            return text == null ? "" : text.toString();
        } catch (Throwable t) {
            return "";
        }
    }

    public static void writeClipboard(Context context, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("SnapTweaks", text));
        } catch (Throwable ignored) {
        }
    }

    public static String urlEncode(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
        } catch (Throwable t) {
            return value;
        }
    }

    // ------------------------------------------------------------------ BC49/BC50 link controls

    public static java.util.List<String> extractUrls(String text) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (text == null) return out;
        Matcher m = URL.matcher(text);
        while (m.find()) {
            String u = m.group();
            while (u.length() > 0) {
                char c = u.charAt(u.length() - 1);
                if (c == '.' || c == ',' || c == ')' || c == ']' || c == ';' || c == '!' || c == '?') u = u.substring(0, u.length() - 1);
                else break;
            }
            if (!u.isEmpty() && !out.contains(u)) out.add(u);
        }
        return out;
    }

    public static String hostOf(String url) {
        try {
            URI u = new URI(url);
            String h = u.getHost();
            if (h == null) return "";
            h = h.toLowerCase(Locale.ROOT);
            if (h.startsWith("www.")) h = h.substring(4);
            return h;
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** BC50: markdown-style visible label differing from the target host yields "label -> host". */
    public static java.util.List<String> extractLinkLabels(String text) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (text == null) return out;
        Pattern md = Pattern.compile("\\[([^\\]]{1,80})\\]\\((https?://[^\\s)]+)\\)", Pattern.CASE_INSENSITIVE);
        Matcher m = md.matcher(text);
        while (m.find()) {
            String label = m.group(1).trim();
            String url = m.group(2).trim();
            String host = hostOf(url);
            if (!host.isEmpty() && !label.toLowerCase(Locale.ROOT).contains(host)) {
                out.add(label + " -> " + host);
            }
        }
        return out;
    }

    public static final class PreviewState {
        public final String url;
        public boolean previewVisible;
        public boolean removed;
        public PreviewState(String url) { this.url = url; this.previewVisible = !url.startsWith("about:"); }
        public boolean retry() { if (removed) return false; previewVisible = true; return true; }
        public boolean remove() { removed = true; previewVisible = false; return true; }
    }

    public static PreviewState previewState(String url) { return new PreviewState(url); }

    public static void showLinkConfig(final Activity a) {
        if (a == null) return;
        LinearLayout box = BC.vertical(a);
        box.setPadding(28, 16, 28, 8);
        final CheckBox labels = new CheckBox(a);
        labels.setText(Loc.t("Show destination hostname when label differs (BC50)"));
        labels.setChecked(Prefs.getBool(Prefs.BC_LINK_LABELS, true));
        box.addView(labels);
        final CheckBox previews = new CheckBox(a);
        previews.setText(Loc.t("Allow local link preview controls (BC49)"));
        previews.setChecked(Prefs.getBool(Prefs.BC_LINK_PREVIEWS, true));
        box.addView(previews);
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Link controls"))
                .setView(box)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Prefs.setBool(Prefs.BC_LINK_LABELS, labels.isChecked());
                    Prefs.setBool(Prefs.BC_LINK_PREVIEWS, previews.isChecked());
                    Toast.makeText(a, Loc.t("Link controls saved"), Toast.LENGTH_SHORT).show();
                    try { MessageTools.refreshLiveChat(); } catch (Throwable ignored) {}
                })
                .setNegativeButton(Loc.t("Cancel"), null).show();
    }

    public static void showLinkPreview(final Activity a, final String url) {
        if (a == null || url == null || url.trim().isEmpty()) return;
        final PreviewState st = previewState(url.trim());
        final String host = hostOf(url);
        final String[] stateText = {st.previewVisible ? ("Local preview: " + (host.isEmpty() ? "link" : host)) : "Preview removed (original URL retained)"};
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Link preview"))
                .setMessage(Loc.t("Destination: ") + (host.isEmpty() ? "unavailable" : host) + Loc.t("\n") + url + Loc.t("\n\n") + stateText[0] + Loc.t("\nNothing is sent or opened from here."))
                .setPositiveButton(Loc.t("Retry preview"), (d, w) -> {
                    if (st.retry()) Toast.makeText(a, Loc.t("Local preview retried"), Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton(Loc.t("Remove preview"), (d, w) -> {
                    st.remove();
                    Toast.makeText(a, Loc.t("Preview removed; original URL retained"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(Loc.t("Cancel"), null).show();
    }

    public static String runSelfTest(Context c) {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        String txt = "see [click here](https://tracker.example/x?id=1) and https://youtube.com/watch?v=1";
        java.util.List<String> urls = extractUrls(txt);
        boolean ex = urls.size() == 2 && "tracker.example".equals(hostOf(urls.get(0)));
        sb.append((ex ? "PASS " : "FAIL ") + "link_extract_host\n"); if (ex) pass++; else fail++;
        java.util.List<String> labels = extractLinkLabels(txt);
        boolean lbl = labels.size() == 1 && labels.get(0).equals("click here -> tracker.example");
        sb.append((lbl ? "PASS " : "FAIL ") + "link_destination_when_label_differs\n"); if (lbl) pass++; else fail++;
        boolean plain = extractLinkLabels("https://youtube.com/watch?v=1").isEmpty();
        sb.append((plain ? "PASS " : "FAIL ") + "link_same_visible_no_extra_label\n"); if (plain) pass++; else fail++;
        PreviewState st = previewState("https://example.test/a?id=1");
        boolean removed = st.remove() && !st.previewVisible && !st.retry() && st.removed && st.url.equals("https://example.test/a?id=1");
        PreviewState st2 = previewState("https://example.test/b");
        boolean retry = st2.remove() && !st2.previewVisible;
        sb.append((removed && retry ? "PASS " : "FAIL ") + "link_preview_remove_retains_url\n"); if (removed && retry) pass++; else fail++;
        PreviewState st3 = previewState("https://example.test/c");
        boolean cancel = st3.previewVisible;
        sb.append((cancel ? "PASS " : "FAIL ") + "link_preview_cancel_unchanged\n"); if (cancel) pass++; else fail++;
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
