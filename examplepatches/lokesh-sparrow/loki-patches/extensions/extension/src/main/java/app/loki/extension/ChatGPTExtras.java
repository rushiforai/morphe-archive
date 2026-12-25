/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.lang.reflect.InvocationHandler;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Hooks for the ChatGPT extras: Loki row in Settings, temporary chats by default,
 * plain-text copy and opening links in the user's own browser.
 *
 * ChatGPT renames its classes in every build, so none are named here: the patch finds each one by shape and
 * writes the names into ChatGPTNames. A build where one is missing fails at patch time, not on the phone.
 */
@SuppressWarnings("unused")
public final class ChatGPTExtras {
    private static final String ROW_KEY = "loki_patches";
    private static final String ROW_URL = "loki://patches";
    private static volatile Object rowAction;

    // ---------------------------------------------------------------- Settings row

    /**
     * Adds a separate "Loki Patches" card to ChatGPT's Settings, right below the Account card.
     *
     * This is the layout the public build ships and that is hardware-proven: the row carries ChatGPT's own link
     * action, so the screen's click handler receives it and [settingsAction] opens the Loki screen.
     */
    public static void settingsSection(List<Object> sections) {
        try {
            ClassLoader loader = sections.getClass().getClassLoader();
            Class<?> sectionClass = ChatGPTNames.cls("section", false, loader);
            int at = 0;
            for (int i = 0; i < sections.size(); i++) {
                Object card = sections.get(i);
                if (card == null || card.getClass() != sectionClass) continue;
                String key = keyOf(card);
                if (SECTION_KEY.equals(key)) return;
                if ("account_section".equals(key)) at = i + 1; // own card right below Account
            }
            Object row = row(loader);
            if (row == null) return;
            Class<?> listType = ChatGPTNames.cls("list", false, loader);
            Object list = ChatGPTNames.cls("emptyList", true, loader)
                    .getMethod(ChatGPTNames.get("emptyListMethod")).invoke(null);
            ((List<Object>) list).add(row);
            Object card = sectionClass.getConstructor(String.class, Integer.class, Integer.class, listType)
                    .newInstance(SECTION_KEY, null, null, list);
            sections.add(at, card);
            LokiLog.debug("chatgpt settings card added at " + at);
        } catch (Throwable t) {
            LokiLog.note("ChatGPT settings section: " + t);
        }
    }

    private static final String SECTION_KEY = "loki_patches_section";

    /** A card's key: its only String field, whatever this build names it. */
    private static String keyOf(Object card) {
        if (card == null) return null;
        for (Class<?> type = card.getClass(); type != null; type = type.getSuperclass()) {
            for (Field f : type.getDeclaredFields()) {
                if (f.getType() != String.class) continue;
                try {
                    f.setAccessible(true);
                    Object value = f.get(card);
                    if (value instanceof String) return (String) value;
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static final String PUZZLE_FILE =
            "composeResources/com.openai.kmp.platform.design.resources/drawable/loki_puzzle_24.xml";

    /** Loki's puzzle-piece icon, wrapped as a ChatGPT Settings row icon. */
    private static Object puzzleIcon(ClassLoader loader) throws Exception {
        return icon(loader, "drawable:loki_puzzle_24", PUZZLE_FILE);
    }

    /** One of ChatGPT's own icon files (or one the patch added) as a ChatGPT icon, for rows and menus. */
    static Object icon(ClassLoader loader, String drawableName, String drawableFile) throws Exception {
        Class<?> iconHolder = ChatGPTNames.cls("iconHolder", true, loader);
        try {
            // Loki's own puzzle piece, shipped by the patch as a ChatGPT icon file, in ChatGPT's icon format.
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            java.lang.reflect.Method allocate = unsafeClass.getMethod("allocateInstance", Class.class);

            // No qualifiers: an empty set (ChatGPT compares these sets by content).
            Object file = ChatGPTNames.cls("resource", true, loader)
                    .getConstructor(java.util.Set.class, String.class, long.class, long.class)
                    .newInstance(java.util.Collections.emptySet(), drawableFile, -1L, -1L);
            Class<?> drawableClass = ChatGPTNames.cls("drawable", true, loader);
            Object drawable = allocate.invoke(unsafe, drawableClass);
            Field name = drawableClass.getSuperclass().getDeclaredField("a");
            name.setAccessible(true);
            name.set(drawable, drawableName);
            Field files = drawableClass.getSuperclass().getDeclaredField("b");
            files.setAccessible(true);
            files.set(drawable, java.util.Collections.singleton(file));
            Class<?> size = ChatGPTNames.cls("sized", true, loader);
            Object sized = size.getConstructor(drawable.getClass(), float.class, drawable.getClass(), int.class)
                    .newInstance(drawable, 24.0f, null, 12);
            List<Object> sizes = java.util.Collections.singletonList(sized);
            // oke0 has no constructor of its own (the app builds it with k7e0's), so make an empty one and fill
            // in k7e0's fields: a and b = the sizes, c = false (no filled variant).
            Object icon = allocate.invoke(unsafe, iconHolder);
            Class<?> base = iconHolder.getSuperclass();
            for (String field : new String[] {"a", "b"}) {
                Field f = base.getDeclaredField(field);
                f.setAccessible(true);
                f.set(icon, sizes);
            }
            Field filled = base.getDeclaredField("c");
            filled.setAccessible(true);
            filled.setBoolean(icon, false);
            return icon;
        } catch (Throwable t) {
            LokiLog.note("ChatGPT icon " + drawableName + ": " + t);
            for (Field fallback : iconHolder.getDeclaredFields()) {
                if (fallback.getType() != iconHolder || !java.lang.reflect.Modifier.isStatic(fallback.getModifiers())) continue;
                fallback.setAccessible(true);
                return fallback.get(null);
            }
            throw t;
        }
    }

    private static Object row(ClassLoader loader) throws Exception {
        Class<?> rowClass = ChatGPTNames.cls("row", false, loader);
        Class<?> iconType = ChatGPTNames.cls("icon", false, loader);
        Class<?> actionType = ChatGPTNames.cls("action", false, loader);
        Object icon = puzzleIcon(loader);
        // The row's action is a stand-in of ChatGPT's own action interface, not one of its action classes. The Settings
        // screen rewrites some actions on the way to its handler (1.2026.335 replaces the text of every "open search"
        // action with a session id), and only an action type it does not know passes through untouched.
        Object action = rowAction;
        if (action == null || action.getClass().getClassLoader() != loader) {
            // One instance, so the rebuilt Settings list keeps an equal row and Compose does not redraw it.
            action = actionType.isInterface()
                    ? Proxy.newProxyInstance(loader, new Class<?>[]{actionType}, new RowAction())
                    : ChatGPTNames.cls("urlAction", true, loader).getConstructor(String.class).newInstance(ROW_URL);
            rowAction = action;
        }
        Context context = appContext();
        int title = context == null ? 0
                : context.getResources().getIdentifier("loki_patches_row", "string", context.getPackageName());
        if (title == 0) return null;
        // The sixth argument is optional and changed type in 1.2026.349, so it is not part of the match.
        for (java.lang.reflect.Constructor<?> c : rowClass.getConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 8 && p[0] == String.class && p[1] == iconType && p[2] == int.class && p[3] == actionType
                    && p[4] == int.class && !p[5].isPrimitive() && p[6] == Integer.class && p[7] == int.class) {
                return c.newInstance(ROW_KEY, icon, title, action, 0, null, null, 192);
            }
        }
        throw new NoSuchMethodException("Settings row constructor");
    }

    /**
     * Called first by ChatGPT's settings click handler. True means "ours, handled".
     *
     * The action object is read by shape, not by field name: the URL is the action's only String field, and if a
     * build moves it behind a getter the no-argument String method is used instead. Anything that is not our URL is
     * left to ChatGPT untouched.
     */
    public static boolean settingsAction(Object action) {
        if (action == null) return false;
        boolean ours = Proxy.isProxyClass(action.getClass()) && Proxy.getInvocationHandler(action) instanceof RowAction;
        String url = ours ? ROW_URL : urlOf(action);
        if (url == null || !url.startsWith("loki://")) {
            if (url != null) LokiLog.debug("chatgpt settings click " + action.getClass().getName() + " -> " + url);
            return false;
        }
        // Our row: the click is consumed here whatever happens next. In 1.2026.335 the String action the row borrows
        // is ChatGPT's "open search", so handing it back would open the search box instead of the Loki screen.
        LokiLog.debug("chatgpt settings row tapped (" + action.getClass().getName() + ")");
        // Started from the visible activity first: a launch from the application context needs NEW_TASK, which some
        // OEM builds refuse or route into a separate task.
        Activity activity = ChatGPTExport.currentActivity();
        if (activity != null && !activity.isFinishing()) {
            try {
                activity.startActivity(new Intent(activity, MenuActivity.class));
                LokiLog.debug("chatgpt settings row: Loki screen opened from " + activity.getClass().getSimpleName());
                return true;
            } catch (Throwable t) {
                LokiLog.note("chatgpt settings row: activity launch failed: " + t);
            }
        }
        Context context = appContext();
        if (context == null) {
            LokiLog.note("chatgpt settings row: no context to open the Loki screen");
            return true;
        }
        try {
            Intent intent = new Intent(context, MenuActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            LokiLog.debug("chatgpt settings row: Loki screen opened from the application");
        } catch (Throwable t) {
            LokiLog.note("chatgpt settings row: launch failed: " + t);
            try {
                android.widget.Toast.makeText(context, "Loki Patches could not open: " + t.getClass().getSimpleName(),
                        android.widget.Toast.LENGTH_LONG).show();
            } catch (Throwable ignored) {
                // Nothing more to try.
            }
        }
        return true;
    }

    /** The URL an action carries, whatever field or getter this build keeps it in. */
    private static String urlOf(Object action) {
        try {
            Class<?> type = action.getClass();
            for (Field f : type.getDeclaredFields()) {
                if (f.getType() != String.class) continue;
                f.setAccessible(true);
                Object value = f.get(action);
                if (value != null) return (String) value;
            }
            for (java.lang.reflect.Method m : type.getDeclaredMethods()) {
                if (m.getParameterCount() != 0 || m.getReturnType() != String.class) continue;
                m.setAccessible(true);
                Object value = m.invoke(action);
                if (value != null) return (String) value;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    // ---------------------------------------------------------------- Temporary chats

    /** A patched ChatGPT behaviour, on until the user turns it off in Loki Patches. */
    public static boolean on(String key) {
        return LokiSwitches.imo(key, true);
    }

    /** New-chat builder: temporary unless the switch is off. */
    public static boolean temporary(boolean asked) {
        return asked || on("chatgpt_tempchat");
    }

    /** New-chat builder: clear the "use default (not temporary)" bit so our flag is used. */
    public static int temporaryMask(int mask) {
        return on("chatgpt_tempchat") ? mask & ~1024 : mask;
    }

    // ---------------------------------------------------------------- Telemetry

    private static final String[][] TELEMETRY = {
            {"ingest.sentry.io", "loki.invalid"},
            {"browser-intake-datadoghq.com", "loki.invalid"},
            {"datadoghq.com", "loki.invalid"},
            {"datadoghq.eu", "loki.invalid"},
            {"api.segment.io", "loki.invalid"},
            {"cdn-settings.segment.com", "loki.invalid"},
            {"bzr.openai.com", "loki.invalid"},
            {"android.chat.openai.com/ces/", "loki.invalid/ces/"},
    };

    /** A tracking address as ChatGPT loads it: sent nowhere while the switch is on. */
    public static String tele(String address) {
        if (address == null || !on("chatgpt_telemetry")) return address;
        String out = address;
        for (String[] pair : TELEMETRY) out = out.replace(pair[0], pair[1]);
        return out;
    }

    // ---------------------------------------------------------------- Ads, prompts, follow-ups

    public static boolean hide(String key) {
        return on(key);
    }

    // ---------------------------------------------------------------- Plain-text copy

    public static void setClip(ClipboardManager clipboard, ClipData clip) {
        try {
            if (on("chatgpt_plaincopy") && clip != null && clip.getItemCount() == 1) {
                ClipData.Item item = clip.getItemAt(0);
                String plain = null;
                // ChatGPT copies an answer twice: as formatted HTML (what Word or Docs paste) and as a text
                // fallback full of its own marks. Clean text is built from the HTML; the fallback is only cleaned up.
                if (item.getHtmlText() != null) plain = fromHtml(item.getHtmlText());
                else if (item.getText() != null && item.getUri() == null && item.getIntent() == null) plain = plain(item.getText().toString());
                if (plain != null) {
                    CharSequence label = clip.getDescription() == null ? null : clip.getDescription().getLabel();
                    clip = ClipData.newPlainText(label, plain);
                }
            }
        } catch (Throwable t) {
            LokiLog.note("ChatGPT plain copy: " + t);
        }
        clipboard.setPrimaryClip(clip);
    }

    private static final Pattern TAG = Pattern.compile("<(/?)([a-zA-Z0-9]+)([^>]*)>|([^<]+)");

    /** The formatted copy as clean text: no marks, bullets as •, tasks as ☐/☑, links as "name (link)", tables in tabs. */
    static String fromHtml(String html) {
        StringBuilder out = new StringBuilder();
        java.util.ArrayDeque<int[]> lists = new java.util.ArrayDeque<>(); // {ordered, next number}
        int pre = 0;
        String href = null;
        StringBuilder linkText = null;
        boolean firstCell = true;
        boolean marker = false; // just wrote a bullet, number or box: the item's own paragraph goes on the same line
        Matcher m = TAG.matcher(html);
        while (m.find()) {
            if (m.group(4) != null) {
                String text = unescape(m.group(4));
                if (pre == 0) text = text.replaceAll("[ \\t\\r\\n]+", " ");
                if (pre == 0 && (out.length() == 0 || out.charAt(out.length() - 1) == '\n' || out.charAt(out.length() - 1) == ' ')) text = text.replaceAll("^ +", "");
                if (text.isEmpty()) continue;
                marker = false;
                if (linkText != null) linkText.append(text);
                else out.append(text);
                continue;
            }
            boolean close = !m.group(1).isEmpty();
            String tag = m.group(2).toLowerCase(java.util.Locale.ROOT);
            String attrs = m.group(3);
            switch (tag) {
                case "br":
                    out.append('\n');
                    break;
                case "p": case "div": case "blockquote": case "h1": case "h2": case "h3": case "h4": case "h5": case "h6":
                    if (marker) break;
                    line(out);
                    if (close && lists.isEmpty()) out.append('\n');
                    break;
                case "pre":
                    line(out);
                    pre += close ? -1 : 1;
                    if (close) out.append('\n');
                    break;
                case "ul": case "ol":
                    if (close) {
                        if (!lists.isEmpty()) lists.pop();
                        if (lists.isEmpty()) { line(out); out.append('\n'); }
                    } else {
                        line(out);
                        int start = 1;
                        Matcher s = Pattern.compile("start=\"?(\\d+)").matcher(attrs);
                        if (s.find()) start = Integer.parseInt(s.group(1));
                        lists.push(new int[] {tag.equals("ol") ? 1 : 0, start});
                    }
                    break;
                case "li":
                    if (close) { line(out); break; }
                    line(out);
                    for (int i = 1; i < lists.size(); i++) out.append("    ");
                    int[] list = lists.peek();
                    if (list != null && list[0] == 1) out.append(list[1]++).append(". ");
                    else out.append("• ");
                    marker = true;
                    break;
                case "input":
                    if (attrs.contains("checkbox")) {
                        int at = out.lastIndexOf("• ");
                        String box = attrs.contains("checked") ? "☑ " : "☐ ";
                        if (at >= 0 && at == out.length() - 2) out.replace(at, at + 2, box);
                        else out.append(box);
                        marker = true;
                    }
                    break;
                case "tr":
                    if (close) out.append('\n');
                    else { line(out); firstCell = true; }
                    break;
                case "td": case "th":
                    if (!close) { if (!firstCell) out.append('\t'); firstCell = false; }
                    break;
                case "table":
                    line(out);
                    if (close) out.append('\n');
                    break;
                case "hr":
                    line(out);
                    break;
                case "a":
                    if (!close) {
                        Matcher h = Pattern.compile("href=\"([^\"]*)\"").matcher(attrs);
                        href = h.find() ? unescape(h.group(1)) : null;
                        linkText = new StringBuilder();
                    } else if (linkText != null) {
                        String name = linkText.toString().trim();
                        out.append(name);
                        if (href != null && !href.isEmpty() && !href.equals(name) && !href.startsWith("#")) {
                            out.append(" (").append(href).append(')');
                        }
                        linkText = null;
                        href = null;
                    }
                    break;
                default:
                    break; // b, strong, i, em, u, s, del, code, span: the words stay, the formatting goes
            }
        }
        return out.toString().replaceAll("[ \\t]+\n", "\n").replaceAll("\n{3,}", "\n\n").trim();
    }

    private static void line(StringBuilder out) {
        if (out.length() > 0 && out.charAt(out.length() - 1) != '\n') out.append('\n');
    }

    private static String unescape(String s) {
        if (s.indexOf('&') < 0) return s;
        Matcher m = Pattern.compile("&(#x?[0-9a-fA-F]+|[a-zA-Z]+);").matcher(s);
        StringBuffer b = new StringBuffer();
        while (m.find()) {
            String e = m.group(1);
            String r;
            if (e.startsWith("#x") || e.startsWith("#X")) r = new String(Character.toChars(Integer.parseInt(e.substring(2), 16)));
            else if (e.startsWith("#")) r = new String(Character.toChars(Integer.parseInt(e.substring(1))));
            else switch (e) {
                case "amp": r = "&"; break;
                case "lt": r = "<"; break;
                case "gt": r = ">"; break;
                case "quot": r = "\""; break;
                case "apos": r = "'"; break;
                case "nbsp": r = " "; break;
                default: r = m.group(0);
            }
            m.appendReplacement(b, Matcher.quoteReplacement(r));
        }
        m.appendTail(b);
        return b.toString();
    }

    private static final Pattern MARKDOWN = Pattern.compile(
            "(?m)^#{1,6} |\\*\\*|__|^```|\\]\\(|^\\s*[-*+] |`[^`\\n]+`");
    private static final Pattern HEADING = Pattern.compile("^#{1,6}\\s+");
    private static final Pattern BULLET = Pattern.compile("^(\\s*)[-*+]\\s+");
    private static final Pattern LINK = Pattern.compile("!?\\[([^\\]\\n]*)\\]\\(([^)\\s]+)\\)");
    private static final Pattern BOLD = Pattern.compile("(\\*\\*|__)(.+?)\\1");
    private static final Pattern ITALIC = Pattern.compile("(?<![\\w*])\\*(?!\\s)([^*\\n]+?)(?<!\\s)\\*(?![\\w*])");
    private static final Pattern CODE = Pattern.compile("`([^`\\n]+)`");
    private static final Pattern RULE = Pattern.compile("^\\s*([-*_])(\\s*\\1){2,}\\s*$");

    /** Markdown to plain text. Text without markdown comes back unchanged; code inside ``` fences is kept as is. */
    // Marks ChatGPT itself puts in its text copy.
    private static final Pattern UNDERLINE = Pattern.compile("</?u>");
    private static final Pattern STRIKE = Pattern.compile("(^|[\\s(])/([^/\\s][^/\\n]*?[^/\\s]|[^/\\s])/(?=$|[\\s.,;:!?)])");
    private static final Pattern QUOTED_LINK = Pattern.compile("\"([^\"\\n]+)\" \\((https?://[^)\\s]+)\\)");
    private static final Pattern GUILLEMETS = Pattern.compile("«([^»]*)»");
    private static final Pattern TASK = Pattern.compile("^(\\s*)(?:[-*+•] )?\\[( |x|X)\\] ");
    private static final Pattern TABLE_ROW = Pattern.compile("^[^|\\n]+(\\|[^|\\n]*)+$");

    static String plain(String text) {
        text = UNDERLINE.matcher(text).replaceAll("");
        text = GUILLEMETS.matcher(text).replaceAll("$1");
        text = QUOTED_LINK.matcher(text).replaceAll("$1 ($2)");
        StringBuilder tidy = new StringBuilder();
        boolean fence = false;
        for (String line : text.split("\n", -1)) {
            if (line.trim().startsWith("```")) fence = !fence;
            if (!fence) {
                if (RULE.matcher(line).matches()) continue;
                line = STRIKE.matcher(line).replaceAll("$1$2");
                Matcher task = TASK.matcher(line);
                if (task.find()) line = task.replaceFirst(Matcher.quoteReplacement(task.group(1)) + (task.group(2).equals(" ") ? "☐ " : "☑ "));
                if (TABLE_ROW.matcher(line).matches() && !line.contains("://")) {
                    line = line.replaceAll("\\s*\\|\\s*", "\t").replaceAll("^\t|\t$", "");
                }
            }
            tidy.append(line).append('\n');
        }
        text = tidy.substring(0, tidy.length() - 1);
        if (!MARKDOWN.matcher(text).find()) return text.replaceAll("\n{3,}", "\n\n").trim();
        StringBuilder out = new StringBuilder();
        boolean inCode = false;
        String[] lines = text.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.trim().startsWith("```")) {
                inCode = !inCode;
                continue;
            }
            if (!inCode) {
                if (RULE.matcher(line).matches()) continue;
                line = HEADING.matcher(line).replaceFirst("");
                if (line.startsWith("> ")) line = line.substring(2);
                Matcher bullet = BULLET.matcher(line);
                if (bullet.find()) line = bullet.replaceFirst(Matcher.quoteReplacement(bullet.group(1)) + "• ");
                line = LINK.matcher(line).replaceAll("$1 ($2)");
                line = BOLD.matcher(line).replaceAll("$2");
                line = ITALIC.matcher(line).replaceAll("$1");
                line = CODE.matcher(line).replaceAll("$1");
            }
            out.append(line);
            if (i < lines.length - 1) out.append('\n');
        }
        return out.toString().replaceAll("\n{3,}", "\n\n").trim();
    }

    // ---------------------------------------------------------------- Own browser

    /** Turns ChatGPT's in-app browser tab into a plain "open this link" for the default browser. */
    public static void browser(Object launcher) {
        try {
            if (launcher == null || !on("chatgpt_browser")) return;
            for (Field field : launcher.getClass().getDeclaredFields()) {
                if (field.getType() != Intent.class) continue;
                field.setAccessible(true);
                Intent intent = (Intent) field.get(launcher);
                if (intent == null) continue;
                intent.removeExtra("android.support.customtabs.extra.SESSION");
                intent.removeExtra("android.support.customtabs.extra.EXTRA_ENABLE_INSTANT_APPS");
                intent.removeExtra("androidx.browser.customtabs.extra.SHARE_STATE");
                intent.setPackage(null);
                intent.addCategory(Intent.CATEGORY_BROWSABLE);
            }
        } catch (Throwable t) {
            LokiLog.note("ChatGPT browser: " + t);
        }
    }

    /** The Loki row's action: identity equality, a readable name, and neutral answers to anything ChatGPT asks it. */
    private static final class RowAction implements InvocationHandler {
        @Override
        public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args) {
            switch (method.getName()) {
                case "equals":
                    return args != null && args.length == 1 && proxy == args[0];
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "toString":
                    return "LokiPatchesRow";
                default:
                    break;
            }
            Class<?> type = method.getReturnType();
            if (type == boolean.class) return false;
            if (type == int.class) return 0;
            if (type == long.class) return 0L;
            if (type == float.class) return 0f;
            if (type == double.class) return 0d;
            if (type == short.class) return (short) 0;
            if (type == byte.class) return (byte) 0;
            if (type == char.class) return (char) 0;
            return null;
        }
    }

    private static Context appContext() {
        try {
            return (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    /** Play services (MicroG-RE) as installed, or an empty entry with version 0 when it is not. */
    public static android.content.pm.PackageInfo gmsInfo(android.content.pm.PackageManager manager, String name, int flags) {
        try {
            return manager.getPackageInfo(name, flags);
        } catch (android.content.pm.PackageManager.NameNotFoundException e) {
            android.content.pm.PackageInfo missing = new android.content.pm.PackageInfo();
            missing.packageName = name;
            return missing;
        }
    }
}
