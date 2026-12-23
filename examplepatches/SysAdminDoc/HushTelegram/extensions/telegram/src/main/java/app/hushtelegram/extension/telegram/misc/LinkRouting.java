/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.text.Editable;
import android.view.View;
import android.widget.EditText;

import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/** Local HTTP(S) routing and optional cleaning at verified browser and Share Link chooser sinks. */
public final class LinkRouting {
    private LinkRouting() {}

    /**
     * Case-sensitive, unencoded keys only. If any other query key appears, the entire URL stays
     * untouched. This intentionally leaves mixed queries alone instead of guessing whether an
     * unknown parameter authenticates or signs a link. No remote lookup or message rewrite occurs.
     */
    private static final Set<String> TRACKING = new HashSet<>(Arrays.asList(
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "gclid", "fbclid"));
    private static final Set<String> PROTECTED_PATHS = new HashSet<>(Arrays.asList(
            "login", "signin", "sign-in", "auth", "oauth", "oauth2", "authorize", "authorization",
            "callback", "payment", "payments", "pay", "checkout", "invoice", "invoices", "account",
            "password", "reset", "verify", "unsubscribe", "logout"));

    /** Stock classification runs first. The caller's immutable URI and original message stay intact. */
    public static Uri cleanOpenedUri(Uri uri, boolean internal, boolean[] nativeFlags) {
        if (!enabled(Settings.STRIP_LINK_TRACKING, FamilyNames.STRIP_LINK_TRACKING)) return uri;
        try {
            if (internal || nativeFlags == null || nativeFlags.length != 1 || nativeFlags[0]) return uri;
            String cleaned = clean(uri);
            if (cleaned == null) return uri;
            Uri result = Uri.parse(cleaned);
            HookStatus.counted(FamilyNames.STRIP_LINK_TRACKING, "opened URLs cleaned");
            return result;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.STRIP_LINK_TRACKING, "opened URL", failure);
            return uri;
        }
    }

    /** Only a plain single URL is changed, on a copied outgoing intent before its external chooser. */
    public static Intent cleanShareIntent(Intent intent) {
        if (!enabled(Settings.STRIP_LINK_TRACKING, FamilyNames.STRIP_LINK_TRACKING)) return intent;
        try {
            if (intent == null || !Intent.ACTION_SEND.equals(intent.getAction()) ||
                    !"text/plain".equals(intent.getType()) || intent.getData() != null ||
                    intent.getClipData() != null || intent.getComponent() != null || intent.getPackage() != null ||
                    intent.hasExtra(Intent.EXTRA_STREAM) || intent.hasExtra(Intent.EXTRA_HTML_TEXT)) return intent;
            CharSequence text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (!(text instanceof String)) return intent;
            String cleaned = clean(Uri.parse((String) text));
            if (cleaned == null) return intent;
            Intent copy = new Intent(intent).putExtra(Intent.EXTRA_TEXT, cleaned);
            HookStatus.counted(FamilyNames.STRIP_LINK_TRACKING, "shared URLs cleaned");
            return copy;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.STRIP_LINK_TRACKING, "shared URL", failure);
            return intent;
        }
    }

    /**
     * The text Telegram is about to put on the clipboard. Only a plain String that is one link and
     * nothing else is rewritten; styled text, a message with words around a link and every other
     * copy come back as the same object.
     */
    public static CharSequence cleanCopiedLink(CharSequence text) {
        if (!enabled(Settings.STRIP_LINK_COPY_PASTE, FamilyNames.STRIP_LINK_TRACKING)) return text;
        try {
            if (!(text instanceof String)) return text;
            String cleaned = cleanLinkText((String) text);
            if (cleaned == null) return text;
            HookStatus.counted(FamilyNames.STRIP_LINK_TRACKING, "copied URLs cleaned");
            return cleaned;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.STRIP_LINK_TRACKING, "copied URL", failure);
            return text;
        }
    }

    /**
     * Asked first by the message box's context menu action. A paste is let through as Telegram does it,
     * and once it has landed (the next pass of the main thread) a pasted piece that is one link and
     * nothing else is swapped for its cleaned form. The clipboard itself is never changed.
     */
    public static void watchPaste(View view, int action) {
        if (action != android.R.id.paste && action != android.R.id.pasteAsPlainText) return;
        if (!(view instanceof EditText) || !enabled(Settings.STRIP_LINK_COPY_PASTE, FamilyNames.STRIP_LINK_TRACKING)) return;
        try {
            EditText editor = (EditText) view;
            int from = Math.max(0, Math.min(editor.getSelectionStart(), editor.getSelectionEnd()));
            int to = Math.max(0, Math.max(editor.getSelectionStart(), editor.getSelectionEnd()));
            int kept = editor.getText().length() - (to - from);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> cleanPasted(editor, from, kept));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.STRIP_LINK_TRACKING, "pasted URL", failure);
        }
    }

    private static void cleanPasted(EditText editor, int from, int kept) {
        try {
            Editable text = editor.getText();
            int length = text.length() - kept;
            if (length <= 0 || from + length > text.length()) return;
            String pasted = text.subSequence(from, from + length).toString();
            String cleaned = cleanLinkText(pasted);
            if (cleaned == null) return;
            boolean atEnd = editor.getSelectionStart() == from + length && editor.getSelectionEnd() == from + length;
            text.replace(from, from + length, cleaned);
            if (atEnd) editor.setSelection(from + cleaned.length());
            HookStatus.counted(FamilyNames.STRIP_LINK_TRACKING, "pasted URLs cleaned");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.STRIP_LINK_TRACKING, "pasted URL", failure);
        }
    }

    /** The cleaned form of a text that is a single link (spaces around it kept), or null when there's nothing to change. */
    static String cleanLinkText(String text) throws Exception {
        String link = text.trim();
        if (link.isEmpty()) return null;
        String cleaned = clean(Uri.parse(link));
        if (cleaned == null) return null;
        int start = text.indexOf(link);
        return text.substring(0, start) + cleaned + text.substring(start + link.length());
    }

    // ---- Sent messages (#142) ---------------------------------------------------------------------

    /** An http or https link in a message's text, up to the first space or quote. */
    private static final Pattern WRITTEN_LINK = Pattern.compile("(?i)\\bhttps?://[^\\s<>\"]+");

    /**
     * Telegram's send of a typed message, before it reads anything from [params]. With Clean links in
     * messages you send on, every link written in the text loses its tracking tags the way an opened
     * link does, a hidden link behind formatted words too, and a picked preview of a cleaned link
     * follows it. Formatting moves with the text it covers. When a format starts or ends inside a
     * link, or anything goes wrong, the message goes as it was typed.
     */
    public static void cleanSent(Object params) {
        if (!enabled(Settings.CLEAN_SENT_LINKS, FamilyNames.STRIP_LINK_TRACKING)) return;
        try {
            String text = sentText(params);
            if (text == null || text.isEmpty()) return;
            List<?> entities = sentEntities(params);
            List<int[]> spans = new ArrayList<>();
            List<String> written = new ArrayList<>();
            List<String> cleaned = new ArrayList<>();
            Matcher matcher = WRITTEN_LINK.matcher(text);
            while (matcher.find()) {
                int end = trimmedEnd(text, matcher.start(), matcher.end());
                String link = text.substring(matcher.start(), end);
                String clean = clean(Uri.parse(link));
                if (clean == null) continue;
                spans.add(new int[]{matcher.start(), end});
                written.add(link);
                cleaned.add(clean);
            }
            int links = spans.size();
            // Everything is read and worked out first, so nothing is written unless all of it can be.
            Map<Object, int[]> places = new LinkedHashMap<>();
            Map<Object, String> hidden = new LinkedHashMap<>();
            if (entities != null) {
                for (Object entity : entities) {
                    if (entity == null) continue;
                    int offset = entityInt(entity, "offset");
                    int length = entityInt(entity, "length");
                    int newOffset = offset;
                    int newLength = length;
                    for (int i = 0; i < links; i++) {
                        int[] span = spans.get(i);
                        int shrink = (span[1] - span[0]) - cleaned.get(i).length();
                        if (span[1] <= offset) newOffset -= shrink;
                        else if (span[0] >= offset && span[1] <= offset + length) newLength -= shrink;
                        else if (span[0] < offset + length) return;
                    }
                    if (newOffset != offset || newLength != length) places.put(entity, new int[]{newOffset, newLength});
                    String url = hiddenUrl(entity);
                    String clean = url == null ? null : clean(Uri.parse(url));
                    if (clean != null) {
                        hidden.put(entity, clean);
                        written.add(url);
                        cleaned.add(clean);
                    }
                }
            }
            if (links == 0 && hidden.isEmpty()) return;
            StringBuilder out = new StringBuilder(text);
            for (int i = links - 1; i >= 0; i--) out.replace(spans.get(i)[0], spans.get(i)[1], cleaned.get(i));
            for (Map.Entry<Object, int[]> entry : places.entrySet()) {
                setEntityInt(entry.getKey(), "offset", entry.getValue()[0]);
                setEntityInt(entry.getKey(), "length", entry.getValue()[1]);
            }
            for (Map.Entry<Object, String> entry : hidden.entrySet()) entry.getKey().getClass().getField("url").set(entry.getKey(), entry.getValue());
            if (links > 0) setSentText(params, out.toString());
            String preview = sentPreview(params);
            int picked = preview == null ? -1 : written.indexOf(preview);
            if (picked >= 0) setSentPreview(params, cleaned.get(picked));
            HookStatus.counted(FamilyNames.STRIP_LINK_TRACKING, "sent URLs cleaned");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.STRIP_LINK_TRACKING, "sent URL", failure);
        }
    }

    /** Where a link written from [start] to [end] really ends: closing punctuation after it isn't part of it. */
    static int trimmedEnd(String text, int start, int end) {
        while (end > start + 8) {
            char last = text.charAt(end - 1);
            if (".,;:!?'".indexOf(last) >= 0) {
                end--;
                continue;
            }
            if (last == ')' || last == ']') {
                char open = last == ')' ? '(' : '[';
                int opens = 0;
                int closes = 0;
                for (int i = start; i < end; i++) {
                    if (text.charAt(i) == open) opens++;
                    else if (text.charAt(i) == last) closes++;
                }
                if (closes > opens) {
                    end--;
                    continue;
                }
            }
            break;
        }
        return end;
    }

    private static int entityInt(Object entity, String name) throws Exception {
        return entity.getClass().getField(name).getInt(entity);
    }

    private static void setEntityInt(Object entity, String name, int value) throws Exception {
        entity.getClass().getField(name).setInt(entity, value);
    }

    /** The address behind formatted words (Telegram's text URL entity), or null for any other format. */
    private static String hiddenUrl(Object entity) {
        if (!entity.getClass().getSimpleName().contains("TextUrl")) return null;
        try {
            Object url = entity.getClass().getField("url").get(entity);
            return url instanceof String ? (String) url : null;
        } catch (Exception none) {
            return null;
        }
    }

    // Stubs: bodies written when you patch, which name Telegram's send parameters. Until then they
    // read a Sent, which is how the tests stand in for a send.

    /** A send as the tests make one. */
    interface Sent {
        String text();
        void text(String value);
        ArrayList<?> entities();
        String preview();
        void preview(String url);
    }

    /** The text of a send that's a plain new message, or null for anything else. */
    static String sentText(Object params) {
        return params instanceof Sent ? ((Sent) params).text() : null;
    }

    static void setSentText(Object params, String text) {
        if (params instanceof Sent) ((Sent) params).text(text);
    }

    /** The text's formatting, Telegram's message entities. */
    static ArrayList<?> sentEntities(Object params) {
        return params instanceof Sent ? ((Sent) params).entities() : null;
    }

    /** The address of the preview picked in the message bar, or null when there is none. */
    static String sentPreview(Object params) {
        return params instanceof Sent ? ((Sent) params).preview() : null;
    }

    static void setSentPreview(Object params, String url) {
        if (params instanceof Sent) ((Sent) params).preview(url);
    }

    /**
     * Telegram adds the account's sign-in token to a link whose site its server lists for automatic
     * sign-in; {@code listed} is that check's answer. With the switch on the token is left off, so the
     * link opens as it is and still goes where Telegram would send it. The token is never read here.
     */
    public static boolean addAutologinToken(boolean listed) {
        if (!enabled(Settings.SKIP_AUTOLOGIN, FamilyNames.STRIP_LINK_TRACKING) || !listed) return listed;
        HookStatus.counted(FamilyNames.STRIP_LINK_TRACKING, "sign-in tokens left off");
        return false;
    }

    /**
     * Returns true only after a browser or browser-only chooser starts. Native routes, login and
     * payment paths, Telegram auth/autologin domains and failures retain the full stock method.
     * The requested browser package is Telegram's own resolved browser choice, never a guessed ID.
     */
    public static boolean tryOpenExternal(Context context, Uri uri, boolean internal,
                                          boolean[] nativeFlags, String requestedPackage) {
        if (!enabled(Settings.OPEN_EXTERNAL_LINKS, FamilyNames.OPEN_EXTERNAL_LINKS)) return false;
        try {
            if (context == null || internal || nativeFlags == null || nativeFlags.length != 1 ||
                    nativeFlags[0] || !ordinaryHttp(uri) || protectedByTelegram(uri)) return false;
            String opened = launchBrowser(context, uri, requestedPackage);
            if (opened == null) return false;
            HookStatus.counted(FamilyNames.OPEN_EXTERNAL_LINKS, opened);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.OPEN_EXTERNAL_LINKS, "external browser", failure);
            return false;
        }
    }

    /**
     * Opens [uri] in a browser whatever Open links in your browser says, for a page this Telegram
     * would only take back (a t.me link). False when no browser could take it.
     */
    static boolean openInBrowser(Context context, Uri uri) {
        return launchBrowser(context, uri, null) != null;
    }

    /**
     * Starts [uri] in [requestedPackage] when that's a browser, else in the default browser, else
     * in a chooser of browsers. Null when none could take it; otherwise which of those it was.
     */
    private static String launchBrowser(Context context, Uri uri, String requestedPackage) {
        PackageManager manager = context.getPackageManager();
        List<String> packages = browserPackages(manager, context.getPackageName());
        if (packages.isEmpty()) return null;
        String chosen = requestedPackage;
        if (chosen != null && !chosen.isEmpty()) {
            if (!packages.contains(chosen)) return null;
        } else {
            ResolveInfo selected = manager.resolveActivity(Intent.makeMainSelectorActivity(
                    Intent.ACTION_MAIN, Intent.CATEGORY_APP_BROWSER), PackageManager.MATCH_DEFAULT_ONLY);
            chosen = selected != null && selected.activityInfo != null ? selected.activityInfo.packageName : null;
            if (!packages.contains(chosen)) chosen = packages.size() == 1 ? packages.get(0) : null;
        }
        Intent launch;
        if (chosen != null) launch = browserIntent(context, uri, chosen);
        else {
            launch = Intent.createChooser(browserIntent(context, uri, packages.get(0)), null);
            Intent[] others = new Intent[packages.size() - 1];
            for (int i = 1; i < packages.size(); i++) others[i - 1] = browserIntent(context, uri, packages.get(i));
            launch.putExtra(Intent.EXTRA_INITIAL_INTENTS, others);
            if (!(context instanceof Activity)) launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        context.startActivity(launch);
        return chosen == null ? "browser chooser launches" : "external browser opens";
    }

    private static Intent browserIntent(Context context, Uri uri, String packageName) {
        Intent intent = new Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE)
                .setPackage(packageName).putExtra("create_new_tab", true);
        if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return intent;
    }

    /** Domain-bound verified apps aren't browsers. Queries inspect local resolution only. */
    private static List<String> browserPackages(PackageManager manager, String ownPackage) {
        Map<String, Integer> support = new LinkedHashMap<>();
        for (int index = 0; index < 2; index++) {
            String scheme = index == 0 ? "http" : "https";
            Intent probe = new Intent(Intent.ACTION_VIEW, Uri.parse(scheme + "://"))
                    .addCategory(Intent.CATEGORY_BROWSABLE);
            List<ResolveInfo> matches = manager.queryIntentActivities(probe,
                    PackageManager.MATCH_DEFAULT_ONLY | PackageManager.GET_RESOLVED_FILTER);
            for (ResolveInfo match : matches) {
                ActivityInfo activity = match.activityInfo;
                IntentFilter filter = match.filter;
                // The query applies runtime enabled state; ActivityInfo.enabled is the manifest default.
                if (activity == null || !activity.exported || filter == null ||
                        !filter.hasDataScheme(scheme) || filter.countDataAuthorities() != 0 ||
                        filter.countDataSchemeSpecificParts() != 0 || activity.packageName == null ||
                        activity.packageName.equals(ownPackage) || activity.packageName.equals("android")) continue;
                support.put(activity.packageName, support.getOrDefault(activity.packageName, 0) | (1 << index));
            }
        }
        List<String> result = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : support.entrySet()) if (entry.getValue() == 3) result.add(entry.getKey());
        return result;
    }

    /**
     * Null means no change. With Skip redirect links on, a link the ClearURLs list says only redirects
     * becomes the link it leads to first; then Use the ClearURLs list picks which tags go, the list's
     * or the short built-in one. A link Telegram or a sign-in, payment or signed address protects is
     * never changed, and neither is the link a redirect leads to when it's one of those.
     */
    private static String clean(Uri uri) throws Exception {
        if (uri == null) return null;
        String original = uri.toString();
        String link = original;
        if (option(Settings.UNWRAP_REDIRECTS)) {
            String target = unwrapped(link);
            if (target != null) link = target;
        }
        String cleaned = option(Settings.CLEARURLS_RULES) ? listed(link) : builtIn(Uri.parse(link));
        if (cleaned != null) link = cleaned;
        return link.equals(original) ? null : link;
    }

    /** Where a redirect link goes, when both it and where it goes may be changed; otherwise null. */
    private static String unwrapped(String link) {
        if (!ClearUrls.web(link) || telegramHost(link) || protectedByTelegram(Uri.parse(link))) return null;
        String target = ClearUrls.target(link);
        if (target == null || telegramHost(target) || protectedByTelegram(Uri.parse(target))) return null;
        return target;
    }

    /** [link] without the tags the ClearURLs list names for its site, or null when it can't or needn't change. */
    private static String listed(String link) {
        Uri uri = Uri.parse(link);
        if (!ordinaryHttp(uri) || protectedByTelegram(uri)) return null;
        return ClearUrls.clean(link);
    }

    /** Telegram's own sites and TON addresses, which no switch here changes. */
    private static boolean telegramHost(String link) {
        try {
            String host = new URI(link).getHost();
            if (host == null) return true;
            host = host.toLowerCase(Locale.ROOT);
            if (host.endsWith(".")) host = host.substring(0, host.length() - 1);
            for (String domain : new String[]{"t.me", "telegram.me", "telegram.dog", "telegram.org", "fragment.com"}) {
                if (host.equals(domain) || host.endsWith("." + domain)) return true;
            }
            return host.endsWith(".ton") || host.endsWith(".adnl");
        } catch (Exception malformed) {
            return true;
        }
    }

    /** A switch that changes how links are cleaned, not whether. Off when settings can't be read or HushTelegram is paused. */
    private static boolean option(BooleanSetting setting) {
        try {
            return Utils.settingsReady() && setting.get();
        } catch (Throwable failure) {
            return false;
        }
    }

    /** The short built-in list: only when every tag is one it names. Null means no change. */
    private static String builtIn(Uri uri) throws Exception {
        if (!ordinaryHttp(uri) || protectedByTelegram(uri)) return null;
        String original = uri.toString();
        String query = new URI(original).getRawQuery();
        if (query == null || query.isEmpty() || query.indexOf(';') >= 0) return null;
        String[] parts = query.split("&", -1);
        boolean removed = false;
        for (String part : parts) {
            if (part.isEmpty()) continue;
            int equals = part.indexOf('=');
            String key = equals < 0 ? part : part.substring(0, equals);
            if (!TRACKING.contains(key)) return null;
            removed = true;
        }
        if (!removed) return null;
        int question = original.indexOf('?');
        int fragment = original.indexOf('#', question);
        // Empty query segments carry no parameters. The path and fragment bytes remain exact.
        return original.substring(0, question) + (fragment < 0 ? "" : original.substring(fragment));
    }

    /** Whether [uri] is a web page like any other: not Telegram's own, and not one it signs in or pays through. */
    static boolean ordinary(Uri uri) {
        return ordinaryHttp(uri) && !protectedByTelegram(uri);
    }

    private static boolean ordinaryHttp(Uri uri) {
        if (uri == null) return false;
        try {
            String original = uri.toString();
            for (int i = 0; i < original.length(); i++) if (Character.isWhitespace(original.charAt(i)) ||
                    Character.isISOControl(original.charAt(i))) return false;
            URI parsed = new URI(original);
            String scheme = parsed.getScheme();
            String host = parsed.getHost();
            if (parsed.isOpaque() || host == null || parsed.getRawUserInfo() != null ||
                    !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) return false;
            host = host.toLowerCase(Locale.ROOT);
            if (host.endsWith(".")) host = host.substring(0, host.length() - 1);
            for (String domain : new String[]{"t.me", "telegram.me", "telegram.dog", "telegram.org", "fragment.com"}) {
                if (host.equals(domain) || host.endsWith("." + domain)) return false;
            }
            if (host.endsWith(".ton") || host.endsWith(".adnl")) return false;
            if (host.startsWith("login.") || host.startsWith("auth.") || host.startsWith("oauth.") ||
                    host.startsWith("pay.") || host.startsWith("payments.")) return false;
            String path = parsed.getPath();
            if (path != null) for (String segment : path.toLowerCase(Locale.ROOT).split("/")) {
                int delimiter = segment.indexOf(';');
                if (delimiter >= 0) segment = segment.substring(0, delimiter);
                delimiter = segment.indexOf('.');
                if (delimiter >= 0) segment = segment.substring(0, delimiter);
                if (PROTECTED_PATHS.contains(segment) || segment.startsWith("oauth") || segment.startsWith("login")) return false;
            }
            // Fragment authentication and hash-router payloads stay stock. Ordinary anchors survive.
            String fragment = parsed.getFragment();
            if (fragment != null && (fragment.contains("=") || fragment.startsWith("/") || fragment.startsWith("!"))) return false;
            String query = parsed.getRawQuery();
            if (query != null) for (String part : query.split("&", -1)) {
                int equals = part.indexOf('=');
                String key = Uri.decode(equals < 0 ? part : part.substring(0, equals)).toLowerCase(Locale.ROOT);
                if (key.matches(".*(auth|token|session|signature|credential|password|secret|oauth|payment|checkout|invoice).*")) return false;
                if (Arrays.asList("sig", "key", "code", "state", "nonce", "hash", "hmac", "policy", "expires",
                        "jwt", "ticket", "proof", "redirect", "redirect_uri", "return", "url", "continue", "email").contains(key)) return false;
            }
            return true;
        } catch (Throwable malformed) {
            return false;
        }
    }

    private static boolean enabled(BooleanSetting setting, String family) {
        HookStatus.invoked(family);
        try {
            return Utils.settingsReady() && setting.get();
        } catch (Throwable failure) {
            HookStatus.threw(family, "switch read", failure);
            return false;
        }
    }

    /** Patched with the discovered native classifier and kept account auth/autologin-domain sets. */
    @SuppressWarnings("SameReturnValue")
    static boolean protectedByTelegram(Uri uri) { return true; }
}
