import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.util.DisplayMetrics;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Integration test for Chat filters, Chat appearance, Emote and badge info and Overlay emotes: Twitch's real chat
 * line builder and chat image box (with the emitted hooks) and live message models, run on ART with a fake settings
 * store and a fake signed-in account. Each setting is checked on and off; off must give Twitch's own line. The line builder, the
 * chat image box and the badge key come from the APK's locators (the first argument); the models the builder takes
 * are its parameter types, and what those don't say (the text token, the badge view model, the two message styles)
 * is found by constructor and by what Twitch's own toString prints.
 */
public final class ChatStyleArtProbe {
    private static final Map<String, Object> settings = new HashMap<>();
    private static final String KEYWORDS = "io.github.jordanwoodson.extension.shared.twitch.TwitchChatKeywords";
    private static final String LINE_BUILDER = "twitch.match.chat_line_builder";
    private static final String STYLE = "io.github.jordanwoodson.extension.shared.twitch.TwitchChatStyle";
    private static Object unsafe;
    private static Context context;

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void install() throws Exception {
        SharedPreferences preferences = (SharedPreferences) Proxy.newProxyInstance(
            SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
            (proxy, method, values) -> {
                Object value = settings.getOrDefault((String) values[0], values[1]);
                if (method.getName().equals("getBoolean") || method.getName().equals("getString")) return value;
                throw new UnsupportedOperationException(method.getName());
            });
        Resources system = Resources.getSystem();
        Resources resources = new Resources(system.getAssets(), new DisplayMetrics(), new Configuration());
        context = new ContextWrapper(null) {
            @Override public Context getApplicationContext() { return this; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) { return preferences; }
            @Override public Resources getResources() { return resources; }
        };
        for (String type : new String[]{"io.github.jordanwoodson.extension.shared.settings.Settings",
                "io.github.jordanwoodson.extension.shared.twitch.TwitchContext"}) {
            Field field = Class.forName(type).getDeclaredField(type.endsWith("Settings") ? "context" : "application");
            field.setAccessible(true);
            field.set(null, context);
        }
        Field theUnsafe = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        unsafe = theUnsafe.get(null);
    }

    private static Object field(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static Object staticField(String type, String name) throws Exception {
        Field field = Class.forName(type).getDeclaredField(name);
        field.setAccessible(true);
        return field.get(null);
    }

    private static Method build;

    /**
     * Twitch's line builder, the located static method: (builder, context, badges, sender, color, tokens, three
     * flags, message ID, reply, style, flag, link options, ...) to the line's parts.
     */
    private static Method build() throws Exception {
        if (build != null) return build;
        int parameters = ProbeLocators.parameters(LINE_BUILDER).size();
        for (Method method : ProbeLocators.typeClass(LINE_BUILDER).getDeclaredMethods()) {
            if (method.getName().equals(ProbeLocators.method(LINE_BUILDER)) && method.getParameterCount() == parameters) build = method;
        }
        check(build != null && java.lang.reflect.Modifier.isStatic(build.getModifiers()) && parameters == 21, "No line builder");
        Class<?>[] types = build.getParameterTypes();
        check(types[0] == build.getDeclaringClass() && types[1] == Context.class && types[2] == List.class && types[5] == List.class
            && types[9] == String.class, "The line builder takes other parameters: " + java.util.Arrays.toString(types));
        return build;
    }

    /** The link options (click configuration) for channel chat or a whisper thread: (clickable, source, listener). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object config(String source) throws Exception {
        java.lang.reflect.Constructor<?> create = build().getParameterTypes()[13].getConstructors()[0];
        Class<?>[] types = create.getParameterTypes();
        check(types.length == 3 && types[0] == boolean.class && types[1].isEnum(), "Unexpected link options constructor");
        return create.newInstance(true, Enum.valueOf((Class) types[1], source), null);
    }

    private static Object sender(String login) throws Exception {
        Class<?> tuid = Class.forName("tv.twitch.android.models.Tuid");
        return build().getParameterTypes()[3].getConstructor(tuid, String.class, String.class)
            .newInstance(null, login, Character.toUpperCase(login.charAt(0)) + login.substring(1));
    }

    private static Class<?> textToken;

    /**
     * A message of one text token. The token types share a base class, which one of the builder's parameters (the
     * reply's parent) is a subtype of; the text token is the one of them made from a String.
     */
    private static List<Object> tokens(String text) throws Exception {
        if (textToken == null) {
            List<Class<?>> found = new ArrayList<>();
            for (Class<?> parameter : build().getParameterTypes()) {
                Class<?> base = parameter.getSuperclass();
                if (parameter.getName().contains(".") || base == null || base == Object.class || !java.lang.reflect.Modifier.isAbstract(base.getModifiers())) continue;
                for (Class<?> type : ProbeLocators.all(type -> type != base && base.isAssignableFrom(type) && ProbeLocators.constructs(type, String.class))) {
                    if (!found.contains(type)) found.add(type);
                }
            }
            check(found.size() == 1, "Expected one text token type, found " + found);
            textToken = found.get(0);
        }
        return Collections.singletonList(textToken.getConstructor(String.class).newInstance(text));
    }

    /** Twitch's message style that prints as [name]: Action for /me, ChatMessage otherwise. */
    private static Object style(String name) throws Exception {
        Object found = null;
        for (Object style : ProbeLocators.singletons(build().getParameterTypes()[11])) {
            if (!style.toString().equals(name)) continue;
            check(found == null, "Two " + name + " message styles");
            found = style;
        }
        check(found != null, "No " + name + " message style");
        return found;
    }

    /** Twitch's line builder for one message; returns the line's parts. */
    private static Object line(String login, String text, String id, boolean action, String source) throws Exception {
        return lineFrom(login, Collections.emptyList(), text, id, action, source);
    }

    /**
     * Twitch's line builder for [login]'s message with these badge view models. The builder is an empty instance;
     * what its code needs of it (the readable-colour lookup) is filled in as it asks.
     */
    private static Object lineFrom(String login, List<Object> badges, String text, String id, boolean action, String source) throws Exception {
        Method build = build();
        Object sender = sender(login), tokens = tokens(text), style = style(action ? "Action" : "ChatMessage"), config = config(source);
        if (builder == null) {
            // Filled in once, on a whisper line (which the patches leave alone): filling builds the line several times.
            Object empty = ProbeLocators.allocate(build.getDeclaringClass());
            Object whisper = config("Whisper");
            ProbeLocators.fillDependencies(empty, () -> build.invoke(null, empty, context, Collections.emptyList(), sender, 0xFFFEFEFE, tokens,
                false, false, false, null, null, style, false, whisper, null, null, null, null, null, true, 0));
            builder = empty;
        }
        // Overlay mode (second to last): no reply header. A near-white sender colour: readable on the overlay's black.
        return build.invoke(null, builder, context, badges, sender, 0xFFFEFEFE, tokens,
            false, false, action, id, null, style, false, config, null, null, null, null, null, true, 0);
    }

    private static Object builder;

    /** The parts of a line, in the order of the class's fields: the CharSequences the builder made. */
    private static List<CharSequence> parts(Object spans) throws Exception {
        List<CharSequence> parts = new ArrayList<>();
        for (Field field : ProbeLocators.fieldsOfType(spans.getClass(), CharSequence.class)) parts.add((CharSequence) field.get(spans));
        check(parts.size() >= 3, "A line has " + parts.size() + " parts");
        return parts;
    }

    /** The one part of the line that has [text]. */
    private static Spanned part(Object spans, String text) throws Exception {
        Spanned found = null;
        for (CharSequence part : parts(spans)) {
            if (part == null || !part.toString().contains(text)) continue;
            check(found == null, "Two parts of the line have \"" + text + "\"");
            found = (Spanned) part;
        }
        check(found != null, "No part of the line has \"" + text + "\"");
        return found;
    }

    /**
     * The whole line. The parts have more than one method without parameters that gives a Spanned (one leaves a part
     * out); the whole line is the one that has every part, so the longest.
     */
    private static Spanned joined(Object spans) throws Exception {
        Spanned whole = null;
        for (Method method : spans.getClass().getDeclaredMethods()) {
            if (method.getParameterCount() != 0 || !Spanned.class.isAssignableFrom(method.getReturnType())) continue;
            Spanned joined = (Spanned) method.invoke(spans);
            if (whole == null || joined.length() > whole.length()) whole = joined;
        }
        check(whole != null, "No way to join a line");
        for (CharSequence part : parts(spans)) {
            check(part == null || whole.toString().contains(part.toString()), "The joined line lacks a part: " + part);
        }
        return whole;
    }

    private static int verdict(Object spans) throws Exception {
        Method verdict = Class.forName(KEYWORDS).getDeclaredMethod("verdict", CharSequence.class);
        verdict.setAccessible(true);
        return (int) verdict.invoke(null, joined(spans));
    }

    /** Whether the message part of the line, the one with [text], is italic. */
    private static boolean italic(Object spans, String text) throws Exception {
        Spanned message = part(spans, text);
        for (StyleSpan span : message.getSpans(0, message.length(), StyleSpan.class)) {
            if (span.getStyle() == Typeface.ITALIC) return true;
        }
        return false;
    }

    private static void reset() {
        settings.clear();
        settings.put("name", "lurker");
        settings.put("DisplayName", "Lurker");
    }

    private static void keywords() throws Exception {
        reset();
        check(verdict(line("viewer", "hello there", "k1", false, "Chat")) == 0, "Defaults must leave a plain line alone");
        check(verdict(line("viewer", "hi @Lurker how are you", "k2", false, "Chat")) == 1, "A mention must be highlighted");
        check(verdict(line("viewer", "lurker2 is someone else", "k3", false, "Chat")) == 0, "Only whole words mention");
        check(verdict(line("lurker", "hi @lurker", "k4", false, "Chat")) == 0, "Your own messages aren't mentions");
        settings.put("chat_highlight_mentions", false);
        check(verdict(line("viewer", "hi @Lurker", "k5", false, "Chat")) == 0, "Mentions off");
        settings.put("chat_highlight_words", "kekw, good game");
        check(verdict(line("viewer", "that was a GOOD game KEKW", "k6", false, "Chat")) == 1, "Highlight words, any case");
        check(verdict(line("viewer", "kekwait", "k7", false, "Chat")) == 0, "Highlight words are whole words");
        settings.put("chat_blocked_words", "spam");
        check(verdict(line("viewer", "buy SPAM now KEKW", "k8", true, "Chat")) == 2, "Blocked word must hide, over a highlight");
        settings.put("chat_blocked_users", "@Viewer, other");
        check(verdict(line("viewer", "hello there", "k9", false, "Other")) == 2, "Blocked user must hide (VOD replay too)");
        check(verdict(line("viewer", "hello there", "k10", false, "Whisper")) == 0, "Whispers stay unchanged");
        settings.put("chat_keywords", false);
        check(verdict(line("viewer", "buy spam now", "k11", false, "Chat")) == 0, "Off must leave every line alone");

        Method live = Class.forName(KEYWORDS).getMethod("onLiveMessage", String.class, Object.class, List.class, List.class);
        settings.put("chat_keywords", true);
        check((boolean) live.invoke(null, "l1", sender("viewer"), tokens("hello"), null), "Blocked user must be dropped live");
        check((boolean) live.invoke(null, "l2", sender("someone"), tokens("so much spam"), null), "Blocked word must be dropped live");
        check(!(boolean) live.invoke(null, "l3", sender("someone"), tokens("hello"), null), "Others must reach the chat list");
        settings.put("chat_keywords", false);
        check(!(boolean) live.invoke(null, "l4", sender("viewer"), tokens("spam"), null), "Off must drop nothing");
    }

    /** The row color the line's mark asks for (0: the default highlight). */
    private static int color(Object spans) throws Exception {
        Method color = Class.forName(KEYWORDS).getDeclaredMethod("color", CharSequence.class);
        color.setAccessible(true);
        return (int) color.invoke(null, joined(spans));
    }

    private static Class<?> badgeModel;

    /**
     * Twitch's badge view model for the line builder, (name, URL): the one class made from two Strings that prints
     * as MessageBadgeViewModel(name=..., which is also how the extension reads a badge's set.
     */
    private static Object badge(String name, String url) throws Exception {
        if (badgeModel == null) {
            badgeModel = ProbeLocators.find("badge view model", type -> {
                if (!java.lang.reflect.Modifier.isFinal(type.getModifiers()) || type.getDeclaredConstructors().length != 1
                    || !ProbeLocators.constructs(type, String.class, String.class) || !ProbeLocators.declares(type, "toString")
                    || ProbeLocators.fieldsOfType(type, String.class).size() != 2 || type.getDeclaredFields().length != 2) return false;
                try {
                    return type.getConstructor(String.class, String.class).newInstance("n", "u").toString().equals("MessageBadgeViewModel(name=n, badgeUrl=u)");
                } catch (ReflectiveOperationException e) {
                    return false;
                }
            });
        }
        return badgeModel.getConstructor(String.class, String.class).newInstance(name, url);
    }

    private static Object badge(String name) throws Exception {
        return badge(name, "https://static-cdn.jtvnw.net/badges/v1/00000000-0000-0000-0000-000000000000/2");
    }

    private static void highlightUsers() throws Exception {
        reset();
        settings.put("chat_highlight_mentions", false);
        Object plain = lineFrom("someone", Collections.singletonList(badge("moderator")), "hello", "Chat");
        check(verdict(plain) == 0, "Empty list: a moderator's line stays plain");
        settings.put("chat_highlight_users", "@Friend, pal=#FF8800, @mod=#00ff00, @vip, carol=#80112233, bad=#zz");
        check(verdict(lineFrom("friend", Collections.emptyList(), "hello", "Chat")) == 1, "A listed user is highlighted");
        Object friend = lineFrom("Friend", Collections.emptyList(), "hello", "Other");
        check(verdict(friend) == 1 && color(friend) == 0, "Any case, VOD replay too, in the default tint");
        Object pal = lineFrom("pal", Collections.emptyList(), "hello", "Chat");
        check(verdict(pal) == 1 && color(pal) == 0x4DFF8800, "Own color at 30%: " + Integer.toHexString(color(pal)));
        check(color(lineFrom("carol", Collections.emptyList(), "hi", "Chat")) == 0x80112233, "Eight digits as written");
        Object bad = lineFrom("bad", Collections.emptyList(), "hi", "Chat");
        check(verdict(bad) == 1 && color(bad) == 0, "An unreadable color is the default tint");
        Object mod = lineFrom("someone", Collections.singletonList(badge("moderator")), "hello", "Chat");
        check(verdict(mod) == 1 && color(mod) == 0x4D00FF00, "@mod matches the moderator badge, with its color");
        Object vip = lineFrom("someone", java.util.Arrays.asList(badge("subscriber"), badge("vip")), "hello", "Chat");
        check(verdict(vip) == 1 && color(vip) == 0, "@vip in the default tint");
        check(verdict(lineFrom("someone", Collections.singletonList(badge("subscriber")), "hello", "Chat")) == 0,
            "Unlisted roles stay plain");
        Object both = lineFrom("pal", Collections.singletonList(badge("moderator")), "hello", "Chat");
        check(color(both) == 0x4DFF8800, "The user's own color wins over a role's");
        check(verdict(lineFrom("pal", Collections.emptyList(), "hello", "Whisper")) == 0, "Whispers stay unchanged");
        settings.put("chat_blocked_words", "spam");
        check(verdict(lineFrom("pal", Collections.emptyList(), "spam", "Chat")) == 2, "Blocked words still hide");
        Method live = Class.forName(KEYWORDS).getMethod("onLiveMessage", String.class, Object.class, List.class, List.class);
        check(!(boolean) live.invoke(null, "h1", sender("someone"), tokens("hello"), Collections.singletonList(badge("moderator"))),
            "Highlighted live lines reach the chat list");
        settings.put("chat_keywords", false);
        check(verdict(lineFrom("pal", Collections.emptyList(), "hello", "Chat")) == 0, "Off must leave every line alone");
    }

    private static void appearance() throws Exception {
        reset();
        settings.put("chat_keywords", false);
        check(italic(line("viewer", "waves", "m1", true, "Chat"), "waves"), "Twitch's /me is italic");
        settings.put("chat_me_style", "1");
        Object plain = line("viewer", "waves", "m2", true, "Chat");
        check(!italic(plain, "waves") && joined(plain).toString().contains("Viewer waves"), "Plain /me: upright, still 'name text'");
        check(!italic(line("viewer", "hello", "m3", false, "Chat"), "hello"), "Normal messages stay upright");
        settings.put("chat_appearance", false);
        check(italic(line("viewer", "waves", "m4", true, "Chat"), "waves"), "Off must keep Twitch's /me");

        Method arrived = Class.forName(STYLE).getMethod("onMessage", String.class, Object.class, List.class);
        Object odd = staticField(STYLE, "ODD_ROW");
        reset();
        settings.put("chat_blocked_words", "spam");
        settings.put("chat_alternate_rows", true);
        String[] ids = {"r1", "r2", "r3", "r4"};
        for (String id : ids) {
            arrived.invoke(null, id, sender("viewer"), tokens("hi"));
            // A message Chat filters hides takes no place.
            arrived.invoke(null, id + "-blocked", sender("viewer"), tokens("spam"));
        }
        // Built in another order (as rows are bound), each line keeps the parity of its arrival.
        boolean[] marked = new boolean[ids.length];
        for (int i : new int[]{3, 1, 0, 2}) marked[i] = joined(line("viewer", "hi", ids[i], false, "Chat")).getSpanStart(odd) >= 0;
        check(marked[0] != marked[1] && marked[1] != marked[2] && marked[2] != marked[3], "Rows must alternate by arrival");
        // VOD chat replay lines have no ID and are built once each, in order.
        boolean[] replay = new boolean[4];
        for (int i = 0; i < replay.length; i++) {
            replay[i] = joined(line("viewer", "hi", null, false, "Other")).getSpanStart(odd) >= 0;
            check(joined(line("viewer", "spam", null, false, "Other")).getSpanStart(odd) < 0, "Hidden replay rows take no place");
        }
        check(replay[0] != replay[1] && replay[1] != replay[2] && replay[2] != replay[3], "Replay rows must alternate");
        check(joined(line("viewer", "hi", null, false, "Whisper")).getSpanStart(odd) < 0, "Lines without an ID elsewhere stay unmarked");
        settings.put("chat_alternate_rows", false);
        check(joined(line("viewer", "hi", "r2", false, "Chat")).getSpanStart(odd) < 0
            && joined(line("viewer", "hi", "r1", false, "Chat")).getSpanStart(odd) < 0, "Off must mark no row");

        Method guide = Class.forName(STYLE).getMethod("landscapeChatGuide", android.view.View.class, float.class);
        reset();
        check((float) guide.invoke(null, null, 0.7f) == 0.7f, "Default landscape width is Twitch's");
        settings.put("chat_landscape_width", "40");
        check(Math.abs((float) guide.invoke(null, null, 0.7f) - 0.6f) < 1e-6, "40% chat column starts at 60%");
        settings.put("chat_appearance", false);
        check((float) guide.invoke(null, null, 0.8f) == 0.8f, "Off keeps Twitch's width");
    }

    // ---------------------------------------------------------------------------------------------
    // Chat appearance sizes and Emote and badge info. These look Twitch's classes up in the APK's locators.

    private static final String INFO = "io.github.jordanwoodson.extension.shared.twitch.TwitchChatInfo";

    /** Twitch's chat image box (the size in pixels of an image span's box) and its placeholder drawable. */
    private static Method box() throws Exception {
        String type = ProbeLocators.type("twitch.match.chat_image_box");
        String name = ProbeLocators.method("twitch.match.chat_image_box");
        for (Method method : Class.forName(type).getDeclaredMethods()) {
            if (method.getName().equals(name) && method.getReturnType() == int.class && method.getParameterTypes().length == 2) {
                method.setAccessible(true);
                return method;
            }
        }
        throw new AssertionError("No chat image box " + type + "." + name);
    }

    /** A real chat image placeholder for {@code url} of size class {@code kind} (Emote, Badge, Gif, ...). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static android.graphics.drawable.Drawable placeholder(String url, String kind) throws Exception {
        Class<?> type = box().getParameterTypes()[1];
        Class kinds = null;
        for (Field field : type.getDeclaredFields()) if (field.getType().isEnum()) kinds = field.getType();
        check(kinds != null, "The chat image placeholder has no size class");
        java.lang.reflect.Constructor<?> make = type.getDeclaredConstructor(String.class, kinds, boolean.class);
        make.setAccessible(true);
        return (android.graphics.drawable.Drawable) make.newInstance(url, Enum.valueOf(kinds, kind), false);
    }

    private static int boxSize(String kind) throws Exception {
        return (int) box().invoke(null, context, placeholder("https://example.invalid/" + kind, kind));
    }

    private static void sizes() throws Exception {
        reset();
        int emote = boxSize("Emote"), badge = boxSize("Badge"), gif = boxSize("Gif"), giant = boxSize("GigantifiedEmote");
        check(emote > 0 && badge > 0 && gif > 0, "Twitch sizes its chat images");
        settings.put("chat_emote_size", "200");
        settings.put("chat_badge_size", "50");
        check(boxSize("Emote") == emote * 2 && boxSize("GigantifiedEmote") == giant * 2, "Emotes at 200%");
        check(boxSize("Badge") == Math.round(badge * 0.5f), "Badges at 50%");
        check(boxSize("Gif") == gif, "Other chat images keep Twitch's size");
        settings.put("chat_appearance", false);
        check(boxSize("Emote") == emote && boxSize("Badge") == badge, "Off keeps Twitch's sizes");

        // Larger emotes ask Twitch's emote URL builder for its larger image.
        Method scale = Class.forName(STYLE).getMethod("emoteScale", float.class);
        reset();
        check(scale.invoke(null, 2f).equals(2f), "Default keeps the scale");
        settings.put("chat_emote_size", "150");
        check(scale.invoke(null, 2f).equals(3f) && scale.invoke(null, 3f).equals(3f), "150% asks for Twitch's 3x");
        settings.put("chat_emote_size", "75");
        check(scale.invoke(null, 2f).equals(2f), "Smaller emotes keep the scale");

        // Text size, minimum height and spacing on real views, as the row binders leave them.
        android.content.Context views = viewContext();
        android.widget.LinearLayout row = new android.widget.LinearLayout(views);
        android.widget.TextView text = new android.widget.TextView(views);
        row.addView(text, new android.widget.LinearLayout.LayoutParams(-1, -2));
        android.widget.LinearLayout.LayoutParams params = (android.widget.LinearLayout.LayoutParams) text.getLayoutParams();
        params.topMargin = 8;
        text.setLayoutParams(params);
        text.setPadding(0, 8, 0, 8);
        text.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, 40);
        text.setMinHeight(60);
        Method bind = Class.forName(STYLE).getMethod("bindRow", android.view.View.class, android.widget.TextView.class);
        reset();
        settings.put("chat_text_size", "90");
        settings.put("chat_message_spacing", "50");
        for (int bound = 0; bound < 2; bound++) {
            // Twitch sets a live row's padding on every bind; a replay row keeps what it was given.
            row.setPadding(0, 6, 0, 6);
            bind.invoke(null, row, text);
            check(row.getPaddingTop() == 3 && row.getPaddingBottom() == 3, "Row padding at 50%, bind " + bound);
            check(text.getPaddingTop() == 4 && ((android.widget.LinearLayout.LayoutParams) text.getLayoutParams()).topMargin == 4,
                "Text padding and margin at 50% once, bind " + bound);
            check(text.getTextSize() == 36f && text.getMinHeight() == 54, "Text and minimum height at 90% once, bind " + bound);
        }
        settings.put("chat_appearance", false);
        row.setPadding(0, 6, 0, 6);
        bind.invoke(null, row, text);
        check(row.getPaddingTop() == 6 && text.getPaddingTop() == 8 && text.getTextSize() == 40f && text.getMinHeight() == 60
            && ((android.widget.LinearLayout.LayoutParams) text.getLayoutParams()).topMargin == 8, "Off gives Twitch's own back");
    }

    private static Object infoSpan(Spanned spanned, int at) throws Exception {
        Class<?> type = Class.forName(INFO + "$InfoSpan");
        Object[] spans = spanned.getSpans(at, at + 1, type);
        return spans.length == 0 ? null : spans[0];
    }

    private static Spanned image(String text, String url, String kind, boolean clickable) throws Exception {
        android.text.SpannableString spanned = new android.text.SpannableString(text);
        spanned.setSpan(new android.text.style.ImageSpan(placeholder(url, kind)), 0, text.length(), 17);
        if (clickable) spanned.setSpan(new android.text.style.ClickableSpan() {
            @Override public void onClick(android.view.View view) { }
        }, 0, text.length(), 33);
        return spanned;
    }

    private static Spanned message(Spanned text) throws Exception {
        return (Spanned) Class.forName(INFO).getMethod("message", CharSequence.class).invoke(null, text);
    }

    private static void info() throws Exception {
        reset();
        String twitch = "https://static-cdn.jtvnw.net/emoticons/v2/425618/default/dark/2.0";
        String seventv = "https://cdn.7tv.app/emote/01FGH8NE3800064MEQW00DNBNG/2x.gif";
        check(infoSpan(message(image("LUL", twitch, "Emote", false)), 0) == null, "Off adds no tap");
        settings.put("chat_emote_info", true);
        check(infoSpan(message(image("LUL", twitch, "Emote", false)), 0) != null, "A Twitch emote without a tap gets one");
        check(infoSpan(message(image("reckH", seventv, "Emote", false)), 0) != null, "A 7TV emote gets one");
        check(infoSpan(message(image("Cheer100", "https://d3aqoihi2n8ty8.cloudfront.net/x.gif", "Emote", false)), 0) == null,
            "Cheermotes keep Twitch's handling");
        // Signed in ("name" in Twitch's user preferences), Twitch's emote card span stays the only tap.
        check(infoSpan(message(image("LUL", twitch, "Emote", true)), 0) == null, "Signed in, Twitch's emote card stays");
        settings.remove("name");
        Spanned signedOut = message(image("LUL", twitch, "Emote", true));
        Object[] taps = signedOut.getSpans(0, 1, android.text.style.ClickableSpan.class);
        check(taps.length == 2 && taps[0] == infoSpan(signedOut, 0), "Signed out, Lurk's tap goes first");
        check(infoSpan(message(image("Gif", "https://media.giphy.com/x.gif", "Gif", true)), 0) == null, "GIFs keep their tap");

        // Badges through the real line builder: Twitch's (name, URL) view models become badge spans.
        reset();
        settings.put("chat_emote_info", true);
        String url = "https://static-cdn.jtvnw.net/badges/v1/5d9f2208-5dd8-11e7-8513-2ff4adfae661/2";
        Object model = badge("subscriber", url);
        Spanned badges = badgesPart(Collections.singletonList(model));
        Object badge = infoSpan(badges, 0);
        check(badge != null, "A badge gets a tap");
        settings.put("chat_emote_info", false);
        check(infoSpan(badgesPart(Collections.singletonList(model)), 0) == null, "Off: no badge tap");

        // Twitch's badge registry reports set and version; the sheet names the badge from them.
        settings.put("chat_emote_info", true);
        Object key = ProbeLocators.typeClass("twitch.emote_badge_info.badge_key").getConstructor(String.class, String.class).newInstance("subscriber", "12");
        check(key.toString().equals("BadgeKey(setId=subscriber, version=12)"), "Not Twitch's badge key: " + key);
        Class.forName(INFO).getMethod("twitchChannelBadge", String.class, Object.class).invoke(null, url, key);
        Method describe = Class.forName(INFO).getDeclaredMethod("describe", boolean.class, String.class, String.class);
        describe.setAccessible(true);
        Object described = describe.invoke(null, true, "subscriber", url);
        check("1-Year Subscriber".equals(field(described, "name")) && "Twitch channel badge".equals(field(described, "kind")),
            "Twitch badge named by set and version: " + field(described, "name") + ", " + field(described, "kind"));
        described = describe.invoke(null, false, "reckH", seventv);
        check("reckH".equals(field(described, "name")) && String.valueOf(field(described, "kind")).startsWith("7TV"),
            "7TV emote described: " + field(described, "kind"));
        Method title = Class.forName(INFO).getDeclaredMethod("badgeTitle", String.class, String.class);
        title.setAccessible(true);
        String[][] titles = {{"subscriber", "0", "Subscriber"}, {"subscriber", "3006", "Tier 3 6-Month Subscriber"},
            {"subscriber", "2024", "Tier 2 2-Year Subscriber"}, {"bits", "1000", "cheer 1000"},
            {"sub-gifter", "50", "50 Gift Subs"}, {"premium", "1", "Prime Gaming"}, {"twitch-recap-2025", "1", "Twitch Recap 2025"}};
        for (String[] row : titles) {
            check(row[2].equals(title.invoke(null, row[0], row[1])), "Badge title of " + row[0] + "/" + row[1]);
        }

        // The sheet loads a larger copy of the image from the same host.
        Method larger = Class.forName(INFO).getDeclaredMethod("larger", String.class);
        larger.setAccessible(true);
        String[][] urls = {
            {twitch, "https://static-cdn.jtvnw.net/emoticons/v2/425618/default/dark/3.0"},
            {seventv, "https://cdn.7tv.app/emote/01FGH8NE3800064MEQW00DNBNG/4x.gif"},
            {"https://cdn.7tv.app/emote/abc/2x_static.png", "https://cdn.7tv.app/emote/abc/4x_static.png"},
            {"https://cdn.betterttv.net/emote/abc/2x.png", "https://cdn.betterttv.net/emote/abc/3x.png"},
            {"https://cdn.frankerfacez.com/emote/123/2", "https://cdn.frankerfacez.com/emote/123/4"},
            {"https://cdn.frankerfacez.com/emote/123/animated/2.gif", "https://cdn.frankerfacez.com/emote/123/animated/4.gif"},
            // FrankerFaceZ emotes from BetterTTV's copy of its lists (issue 97).
            {"https://cdn.betterttv.net/frankerfacez_emote/123/2", "https://cdn.betterttv.net/frankerfacez_emote/123/4"},
            {"https://cdn.betterttv.net/frankerfacez_emote/123/animated/1.gif", "https://cdn.betterttv.net/frankerfacez_emote/123/animated/4.gif"},
            {url, url.substring(0, url.length() - 1) + "3"},
            {"data:image/png;base64,AA==", "data:image/png;base64,AA=="},
            {"https://fourtf.com/chatterino/badges/topd3x.png", "https://fourtf.com/chatterino/badges/topd3x.png"}};
        for (String[] row : urls) check(row[1].equals(larger.invoke(null, row[0])), "Larger copy of " + row[0]);
    }

    // ---------------------------------------------------------------------------------------------
    // Overlay emotes: zero-width emotes over the emote before them, on Twitch's real chat image placeholders.

    private static final String OVERLAYS = "io.github.jordanwoodson.extension.shared.twitch.TwitchOverlayEmotes";
    private static final String KAPPA = "https://static-cdn.jtvnw.net/emoticons/v2/25/default/dark/2.0";
    private static final String HAZMAT = "https://cdn.betterttv.net/emote/5e76d338d6581c3724c0f0b2/2x.webp";
    private static final String MASK = "https://cdn.betterttv.net/emote/5e76d399d6581c3724c0f0b8/2x.webp";
    private static final String HAT = "https://cdn.betterttv.net/emote/5e76d34dd6581c3724c0f0b4/2x.webp";
    private static final String RAIN = "https://cdn.7tv.app/emote/01F6MD6KWR0004D7NYGWEDJF3X/2x.webp";

    /** BetterTTV's global list and a 7TV set with a zero-width emote, as the providers send them. */
    private static void overlayLists() throws Exception {
        Class<?> emotes = Class.forName("io.github.jordanwoodson.extension.shared.twitch.TwitchEmotes");
        Method bttv = emotes.getDeclaredMethod("parseBttvList", android.util.JsonReader.class);
        Method seventv = emotes.getDeclaredMethod("parse7tvSet", android.util.JsonReader.class);
        bttv.setAccessible(true);
        seventv.setAccessible(true);
        bttv.invoke(null, new android.util.JsonReader(new java.io.StringReader("["
            + "{\"id\":\"5e76d338d6581c3724c0f0b2\",\"code\":\"cvHazmat\",\"animated\":false},"
            + "{\"id\":\"5e76d399d6581c3724c0f0b8\",\"code\":\"cvMask\",\"animated\":false},"
            + "{\"id\":\"5e76d34dd6581c3724c0f0b4\",\"code\":\"FeelsBirthdayMan\",\"animated\":false}]")));
        seventv.invoke(null, new android.util.JsonReader(new java.io.StringReader("{\"emotes\":["
            + "{\"id\":\"01F6MD6KWR0004D7NYGWEDJF3X\",\"name\":\"RainTime\",\"flags\":1,\"data\":{\"animated\":true}}]}")));
    }

    /** A message of words and emotes, as Twitch's line builder makes it: each emote's text holds an image span. */
    private static Spanned emotes(Object... words) throws Exception {
        StringBuilder text = new StringBuilder();
        List<int[]> ranges = new ArrayList<>();
        List<String> urls = new ArrayList<>();
        for (int index = 0; index < words.length; index += 2) {
            if (text.length() > 0) text.append(' ');
            int start = text.length();
            text.append((String) words[index]);
            if (words[index + 1] != null) {
                ranges.add(new int[]{start, text.length()});
                urls.add((String) words[index + 1]);
            }
        }
        android.text.SpannableString spanned = new android.text.SpannableString(text);
        for (int index = 0; index < ranges.size(); index++) {
            spanned.setSpan(new android.text.style.ImageSpan(placeholder(urls.get(index), "Emote")), ranges.get(index)[0],
                ranges.get(index)[1], 33);
        }
        return spanned;
    }

    private static CharSequence stacked(Spanned message) throws Exception {
        return (CharSequence) Class.forName(OVERLAYS).getMethod("message", CharSequence.class).invoke(null, message);
    }

    /** The overlay spans of a message, in text order: the start of each one's text. */
    private static List<Integer> overlaysAt(CharSequence message) throws Exception {
        List<Integer> starts = new ArrayList<>();
        if (!(message instanceof Spanned)) return starts;
        Spanned spanned = (Spanned) message;
        for (Object span : spanned.getSpans(0, spanned.length(), Class.forName(OVERLAYS + "$Overlay"))) {
            starts.add(spanned.getSpanStart(span));
        }
        Collections.sort(starts);
        return starts;
    }

    private static void overlays() throws Exception {
        reset();
        overlayLists();
        Spanned two = emotes("Kappa", KAPPA, "cvHazmat", HAZMAT, "cvMask", MASK);
        check(stacked(two) == two, "Off (the default) leaves the message alone");

        settings.put("emotes_overlay", true);
        // Two consecutive overlays: both go over Kappa, and the spaces before them take no room.
        CharSequence both = stacked(two);
        check(overlaysAt(both).equals(java.util.Arrays.asList(6, 15)), "Two overlays over Kappa: " + overlaysAt(both));
        Spanned out = (Spanned) both;
        Object[] gaps = out.getSpans(0, out.length(), Class.forName(OVERLAYS + "$Gap"));
        check(gaps.length == 2, "The two spaces before the overlays take no room: " + gaps.length);
        check(out.getSpans(6, 14, android.text.style.ImageSpan.class).length == 1, "Twitch's own span stays on the overlay");
        android.graphics.Paint paint = new android.graphics.Paint();
        for (Object span : out.getSpans(0, out.length(), android.text.style.ReplacementSpan.class)) {
            if (!span.getClass().getName().startsWith(OVERLAYS)) continue;
            int start = out.getSpanStart(span), end = out.getSpanEnd(span);
            check(((android.text.style.ReplacementSpan) span).getSize(paint, out, start, end, null) == 0,
                "Overlays and gaps have no width");
        }

        // The overlay is drawn by Twitch's span, centred on the emote under it.
        Object overlay = out.getSpans(6, 14, Class.forName(OVERLAYS + "$Overlay"))[0];
        android.text.style.ImageSpan kappa = out.getSpans(0, 5, android.text.style.ImageSpan.class)[0];
        android.text.style.ImageSpan hazmat = out.getSpans(6, 14, android.text.style.ImageSpan.class)[0];
        int under = kappa.getSize(paint, out, 0, 5, null), over = hazmat.getSize(paint, out, 6, 14, null);
        float[] drawnAt = {Float.NaN};
        android.graphics.Canvas canvas = new android.graphics.Canvas(android.graphics.Bitmap.createBitmap(400, 100,
                android.graphics.Bitmap.Config.ARGB_8888)) {
            @Override public void translate(float dx, float dy) {
                if (Float.isNaN(drawnAt[0])) drawnAt[0] = dx;
                super.translate(dx, dy);
            }
        };
        ((android.text.style.ReplacementSpan) overlay).draw(canvas, out, 6, 14, 100f, 0, 50, 100, paint);
        check(Math.abs(drawnAt[0] - (100f - (under + over) / 2f)) < 0.01f, "Centred on Kappa: drawn at " + drawnAt[0]
            + " for widths " + under + " and " + over);

        // A standalone overlay, one after a word, and one after a non-overlay emote.
        Spanned alone = emotes("cvHazmat", HAZMAT);
        check(overlaysAt(stacked(alone)).isEmpty(), "An overlay with no emote before it stays an ordinary emote");
        check(overlaysAt(stacked(emotes("hi", null, "cvHazmat", HAZMAT))).isEmpty(), "An overlay after a word stays put");
        check(overlaysAt(stacked(emotes("Kappa", KAPPA, "hi", null, "cvHazmat", HAZMAT))).isEmpty(),
            "Text between the emotes keeps the overlay beside it");
        check(overlaysAt(stacked(emotes("Kappa", KAPPA, "FeelsBirthdayMan", HAT))).isEmpty(),
            "A BetterTTV emote that isn't an overlay stays beside the one before it");
        // A 7TV zero-width emote (its set entry flag) goes over a BetterTTV one.
        check(overlaysAt(stacked(emotes("cvMask", MASK, "RainTime", RAIN))).equals(Collections.singletonList(7)),
            "A 7TV zero-width emote stacks");

        // A disabled provider: the line builder leaves its emotes as words, so there is nothing to stack.
        Spanned plain = emotes("Kappa", KAPPA, "cvHazmat", null);
        check(stacked(plain) == plain, "A provider that is off leaves the word beside Kappa");
        check(stacked(emotes("Kappa", KAPPA)) instanceof Spanned, "A single emote passes through");

        settings.put("emotes_overlay", false);
        check(stacked(two) == two, "Off leaves the message alone");
    }

    /** The real line builder with these badge view models. */
    private static Object lineWithBadges(List<Object> badges) throws Exception {
        return lineFrom("viewer", badges, "hi", "Chat");
    }

    /** The part of a line that holds its badges: the one that a line without badges doesn't have. */
    private static Spanned badgesPart(List<Object> badges) throws Exception {
        List<CharSequence> with = parts(lineWithBadges(badges)), without = parts(lineWithBadges(Collections.emptyList()));
        Spanned found = null;
        for (int index = 0; index < with.size(); index++) {
            boolean empty = without.get(index) == null || without.get(index).length() == 0;
            if (with.get(index) == null || with.get(index).length() == 0 || !empty) continue;
            check(found == null, "Two parts of the line change with its badges");
            found = (Spanned) with.get(index);
        }
        check(found != null, "No part of the line holds its badges");
        return found;
    }

    /** The real line builder for {@code login}'s message with these badge view models. */
    private static Object lineFrom(String login, List<Object> badges, String text, String source) throws Exception {
        return lineFrom(login, badges, text, "b1", false, source);
    }

    private static android.content.Context viewContext() throws Exception {
        if (android.os.Looper.getMainLooper() == null) android.os.Looper.prepareMainLooper();
        ProbeFonts.install();
        Object thread = Class.forName("android.app.ActivityThread").getMethod("systemMain").invoke(null);
        return (android.content.Context) thread.getClass().getMethod("getSystemContext").invoke(thread);
    }

    private interface Section {
        void run() throws Exception;
    }

    private static int failures;

    private static void section(String name, Section section) {
        try {
            section.run();
            System.out.println("ok   " + name);
        } catch (Throwable failure) {
            Throwable cause = failure instanceof InvocationTargetException ? failure.getCause() : failure;
            System.out.println("FAIL " + name + ": " + cause);
            failures++;
        }
        System.out.flush();
    }

    public static void main(String[] args) throws Exception {
        ProbeLocators.load(args[0]);
        install();
        section("chat keywords: mentions, highlight and blocked words, blocked users, live drops", ChatStyleArtProbe::keywords);
        section("chat keywords: highlighted users and roles, with their colors", ChatStyleArtProbe::highlightUsers);
        section("chat appearance: /me style, alternating rows, landscape width", ChatStyleArtProbe::appearance);
        section("chat appearance: emote and badge size, emote image scale, text size and spacing on views", ChatStyleArtProbe::sizes);
        section("emote and badge info: tap spans, Twitch's emote card signed in, badge names", ChatStyleArtProbe::info);
        section("overlay emotes: two in a row, standalone, after text, disabled provider, centred drawing", ChatStyleArtProbe::overlays);
        if (failures > 0) {
            System.out.println("FAILED: " + failures + " section(s)");
            System.exit(1);
        }
        System.out.println("PASS: real Twitch chat line builder with each setting on and off");
    }
}
