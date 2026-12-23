import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import java.io.FileOutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/**
 * The favorites row in Twitch's emote card (issue 112), on ART with Twitch's own layout, theme, view delegate and emote
 * models (the card opens for signed-in viewers only). Twitch's draw method runs on each state, so the injected hook and
 * every bridge do too; without the card's other models it stops right after them.
 * Usage: EmoteCardArtProbe &lt;patched.apk&gt; [picture.png]
 */
public final class EmoteCardArtProbe {
    private static final String FAVORITES = "io.github.jordanwoodson.extension.shared.twitch.TwitchEmoteFavorites";
    private static final Map<String, Object> settings = new HashMap<>();
    private static final Map<String, Object> stored = new HashMap<>();
    private static Resources resources;
    private static String packageName;
    private static Object delegate;
    private static Method draw;
    private static View content;
    private static ViewGroup card;

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }

    private static int id(String name, String type) {
        int id = resources.getIdentifier(name, type, packageName);
        check(id != 0, "No " + type + " " + name);
        return id;
    }

    private static Object construct(Class<?> type, Object... arguments) throws Exception {
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            if (constructor.getParameterTypes().length != arguments.length) continue;
            constructor.setAccessible(true);
            return constructor.newInstance(arguments);
        }
        throw new AssertionError("No constructor of " + type + " with " + arguments.length + " arguments");
    }

    private static Object asset(Class<?> model, String name) {
        for (Constructor<?> constructor : model.getDeclaredConstructors()) {
            for (Class<?> type : constructor.getParameterTypes()) {
                if (!type.isEnum()) continue;
                for (Object constant : type.getEnumConstants()) if (((Enum<?>) constant).name().equals(name)) return constant;
            }
        }
        throw new AssertionError("No asset type " + name + " in " + model);
    }

    private static Object generic(String id, String code, String asset) throws Exception {
        Class<?> model = ProbeLocators.typeClass("twitch.match.generic_emote_card_model");
        return construct(model, id, code, asset(model, asset), null);
    }

    private static Object channel(String id, String code, Object kind) throws Exception {
        Class<?> model = ProbeLocators.typeClass("twitch.match.channel_emote_card_model");
        return construct(model, id, code, asset(model, "STATIC"), kind,
            ProbeLocators.allocate(Class.forName("tv.twitch.android.models.channel.ChannelModel")), false);
    }

    private static Object loaded(Object emote, Object subscription) throws Exception {
        return construct(ProbeLocators.typeClass("twitch.match.emote_card_loaded"), null, emote, null, null, subscription);
    }

    /** Twitch's draw of [state]; the hook is its first call, and what follows needs models the probe doesn't make. */
    private static void show(Object state) throws Exception {
        try {
            draw.invoke(delegate, state);
        } catch (InvocationTargetException stopped) {
            check(stopped.getCause() instanceof NullPointerException, "Twitch's draw: " + stopped.getCause());
        }
        content.setVisibility(View.VISIBLE);
        int width = Math.round(360 * resources.getDisplayMetrics().density);
        card.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.UNSPECIFIED);
        card.layout(0, 0, width, card.getMeasuredHeight());
    }

    private static TextView row() {
        return card.findViewWithTag("lurk_emote_card_favorite");
    }

    private static Rect place(View view) {
        Rect place = new Rect(0, 0, view.getWidth(), view.getHeight());
        card.offsetDescendantRectToMyCoords(view, place);
        return place;
    }

    public static void main(String[] args) throws Exception {
        ProbeFonts.install();
        ProbeLocators.load(args[0]);
        if (Looper.getMainLooper() == null) Looper.prepareMainLooper();
        Object thread = Class.forName("android.app.ActivityThread").getMethod("systemMain").invoke(null);
        Context system = (Context) thread.getClass().getMethod("getSystemContext").invoke(thread);
        Object[] editor = new Object[1];
        editor[0] = Proxy.newProxyInstance(SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.Editor.class},
            (proxy, method, values) -> {
                if (method.getName().equals("putString")) stored.put((String) values[0], values[1]);
                return method.getReturnType() == void.class ? null : method.getReturnType() == boolean.class ? (Object) true : editor[0];
            });
        SharedPreferences preferences = (SharedPreferences) Proxy.newProxyInstance(SharedPreferences.class.getClassLoader(),
            new Class<?>[]{SharedPreferences.class}, (proxy, method, values) -> {
                if (method.getName().equals("edit")) return editor[0];
                Map<String, Object> source = values[0].equals("favorites") ? stored : settings;
                return source.getOrDefault((String) values[0], values[1]);
            });
        Context shell = system.createPackageContext("com.android.shell", 0);
        PackageInfo app = shell.getPackageManager().getPackageArchiveInfo(args[0], 0);
        check(app != null && app.applicationInfo != null, "Unreadable APK " + args[0]);
        app.applicationInfo.sourceDir = app.applicationInfo.publicSourceDir = args[0];
        resources = shell.getPackageManager().getResourcesForApplication(app.applicationInfo);
        packageName = app.packageName;
        Context base = new ContextWrapper(shell) {
            @Override public Context getApplicationContext() { return this; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) { return preferences; }
            @Override public Resources getResources() { return resources; }
            @Override public android.content.res.AssetManager getAssets() { return resources.getAssets(); }
            @Override public String getPackageName() { return packageName; }
            @Override public ClassLoader getClassLoader() { return EmoteCardArtProbe.class.getClassLoader(); }
        };
        Field settingsContext = Class.forName("io.github.jordanwoodson.extension.shared.settings.Settings").getDeclaredField("context");
        settingsContext.setAccessible(true);
        settingsContext.set(null, base);
        Field store = Class.forName(FAVORITES).getDeclaredField("preferences");
        store.setAccessible(true);
        store.set(null, preferences);

        Context themed = new ContextThemeWrapper(base, id("Theme.Twitch", "style"));
        LayoutInflater inflater = LayoutInflater.from(themed).cloneInContext(themed);
        // The emote's image view wants the app's image loader; AppCompat's inflater, which the app has, reads app:srcCompat.
        inflater.setFactory2(new LayoutInflater.Factory2() {
            @Override public View onCreateView(View parent, String name, Context context, AttributeSet attributes) {
                if (name.endsWith(".SquareNetworkImageWidget")) return new ImageView(context, attributes);
                if (name.equals("TextView") && attributes.getAttributeResourceValue("http://schemas.android.com/apk/res/android", "id", 0) == id("emote_name", "id")) {
                    // Selectable text asks a system provider that a shell process can't reach.
                    TextView text = new TextView(context, null, 0, id("TitleText", "style"));
                    text.setId(id("emote_name", "id"));
                    return text;
                }
                if (!name.equals("ImageView")) return null;
                ImageView image = new ImageView(context, attributes);
                int source = attributes.getAttributeResourceValue("http://schemas.android.com/apk/res-auto", "srcCompat", 0);
                if (source != 0) image.setImageDrawable(context.getDrawable(source));
                return image;
            }
            @Override public View onCreateView(String name, Context context, AttributeSet attributes) {
                return onCreateView(null, name, context, attributes);
            }
        });
        View root = inflater.inflate(id("emote_card_dialog", "layout"), null, false);
        content = root.findViewById(id("emote_card_loaded_content", "id"));
        card = (ViewGroup) content.getParent();
        ((TextView) root.findViewById(id("emote_name", "id"))).setText("peepoTwitch");
        ((TextView) root.findViewById(id("emote_desc", "id"))).setText("Global emote");
        for (String gone : new String[]{"error_container", "loading_indicator", "related_emotes", "live_indicator"}) {
            root.findViewById(id(gone, "id")).setVisibility(View.GONE);
        }

        Class<?> delegateType = ProbeLocators.typeClass("twitch.match.emote_card_view");
        delegate = ProbeLocators.allocate(delegateType);
        for (Field field : ProbeLocators.fieldsOfType(delegateType, content.getClass())) field.set(delegate, content);
        draw = delegateType.getDeclaredMethod(ProbeLocators.method("twitch.match.emote_card_view"),
            ProbeLocators.parameterClass("twitch.match.emote_card_view", 0));
        draw.setAccessible(true);

        Object twitch = loaded(generic("1001", "peepoTwitch", "ANIMATED"), null);
        settings.put("emotes_favorites", false);
        show(twitch);
        int stock = card.getHeight();
        check(row() == null, "Off: Twitch's card");
        settings.put("emotes_favorites", true);
        show(twitch);
        TextView row = row();
        check(row != null && row.getText().toString().equals("Add to favorites"), "The row: " + (row == null ? null : row.getText()));
        View report = content.findViewById(id("report_button", "id"));
        check(place(row).top == place(report).bottom && card.getHeight() == stock + row.getHeight() && place(row).bottom == card.getHeight(),
            "The row is under Twitch's last one: " + place(row) + " after " + place(report) + " in " + card.getHeight());
        check(Math.abs(row.getHeight() - report.getHeight()) <= 8, "As tall as Twitch's rows: " + row.getHeight() + " and " + report.getHeight());
        View text = content.findViewById(id("report_text", "id"));
        check(row.getTextSize() == ((TextView) text).getTextSize(), "Text size");
        int start = row.getCompoundPaddingStart();
        check(Math.abs(start - place(text).left) <= 2, "The text lines up with Twitch's: " + start + " and " + place(text).left);

        row.performClick();
        check("1001\tpeepoTwitch\tANIMATED\tOTHER".equals(stored.get("favorites")), "Stored: " + stored.get("favorites"));
        check(row.getText().toString().equals("Remove from favorites"), "And the row changes: " + row.getText());
        if (args.length > 1) {
            Bitmap picture = Bitmap.createBitmap(card.getWidth(), card.getHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(picture);
            root.setBackground(root.getBackground());
            if (root.getBackground() != null) { root.getBackground().setBounds(0, 0, card.getWidth(), card.getHeight()); root.getBackground().draw(canvas); }
            card.draw(canvas);
            try (FileOutputStream out = new FileOutputStream(args[1])) { picture.compress(Bitmap.CompressFormat.PNG, 100, out); }
        }
        show(twitch);
        check(row() == row && card.getHeight() == stock + row.getHeight(), "Drawn again: still one row");
        row.performClick();
        check("".equals(stored.get("favorites")) && row.getText().toString().equals("Add to favorites"), "Removed again");

        // A subscriber emote only with the subscription, or when it is a favorite from before.
        Object subscriber = ProbeLocators.allocate(ProbeLocators.typeClass("twitch.match.subscriber_emote"));
        Class<?> subscribedType = ProbeLocators.typeClass("twitch.match.subscribed");
        Object subscribed = ProbeLocators.allocate(subscribedType);
        Class<?> notType = ProbeLocators.subtype("not subscribed", subscribedType.getSuperclass(), type ->
            ProbeLocators.constructs(type, subscribedType.getDeclaredConstructors()[0].getParameterTypes()[0], boolean.class));
        Object notSubscribed = ProbeLocators.allocate(notType);
        Object locked = loaded(channel("2002", "subHype", subscriber), notSubscribed);
        show(locked);
        check(row() == null && card.getHeight() == stock, "Not subscribed: no row, Twitch's height");
        show(loaded(channel("2002", "subHype", subscriber), subscribed));
        check(row() != null, "Subscribed: the row");
        row().performClick();
        check("2002\tsubHype\tSTATIC\tOTHER".equals(stored.get("favorites")), "Stored: " + stored.get("favorites"));
        show(locked);
        check(row() != null && row().getText().toString().equals("Remove from favorites"), "A favorite can always go");
        row().performClick();
        Class<?> follower = ProbeLocators.subtype("another channel emote", subscriber.getClass().getSuperclass(), type ->
            type != subscriber.getClass() && ProbeLocators.constructs(type, subscriber.getClass().getDeclaredConstructors()[0].getParameterTypes()));
        show(loaded(channel("3003", "followHi", ProbeLocators.allocate(follower)), notSubscribed));
        check(row() != null, "A channel emote that needs no subscription: the row");

        // A card that loads or failed has no row, nor has one without the switch.
        show(null);
        check(row() == null && card.getHeight() == stock, "No emote, no row");
        settings.put("emotes_favorites", false);
        show(twitch);
        check(row() == null, "Off again");
        System.out.println("PASS: Twitch's emote card has a favorites row that stores what the picker stores, under its own rows and "
            + "in their size; none for an emote that needs a missing subscription, and none while the switch is off");
    }
}
