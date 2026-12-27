package app.nogoogle.gboard.gif;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import app.nogoogle.gboard.ModMenuActivity;
import app.nogoogle.gboard.NoGoogleSettings;

/**
 * Emoji Kitchen: the row above Gboard's emojis with stickers that mix the ones typed last. Gboard asks Tenor for
 * them; here a list inside the keyboard (made by gboard/emojikitchen/make.py, which describes it) says which
 * emojis mix, and only the pictures come from Google, through the network helper app. The page behind the row's
 * button, for picking two emojis or searching, works with a list of Google's that it downloads the same way.
 */
@SuppressWarnings("unused")
public final class EmojiKitchen {
    static final String ID = "kitchen";
    private static final String LIST = "nogoogle/emoji-kitchen.bin";
    private static final String PICTURES = "https://www.gstatic.com/android/keyboard/emojikitchen/";
    private static final String PAGE_LIST = "https://www.gstatic.com/android/keyboard/modelpack/emoji_kitchen/"; // 4 MB
    private static final int SIZE = 534; // of every picture
    private static final int COUNT = 8; // stickers for a single emoji
    /** What a single emoji is shown mixed with: the ones Gboard starts Emoji Kitchen with. */
    private static final String[] PARTNERS = "👻 😔 🥺 ♥ 😍 😂 😘 💘 🪄 💖 🐢 ⭐ 🌧 🌟 💕 🥰 ❣ 🎁 😎 🎊".split(" ");

    private static EmojiKitchen list;

    private final String[] names; // of the emojis in the pictures' addresses: "u2764-ufe0f"
    private final String[] dates;
    private final byte[] mixes;
    private final Map<String, Integer> numbers = new HashMap<>();

    private EmojiKitchen(byte[] file) {
        int first = end(file, 0), second = end(file, first + 1);
        names = new String(file, 0, first, StandardCharsets.US_ASCII).split(" ");
        dates = new String(file, first + 1, second - first - 1, StandardCharsets.US_ASCII).split(" ");
        mixes = Arrays.copyOfRange(file, second + 1, file.length);
        for (int i = 0; i < names.length; i++) numbers.put(names[i].replace("-ufe0f", ""), i);
    }

    private static int end(byte[] file, int from) {
        while (file[from] != '\n') from++;
        return from;
    }

    private static synchronized EmojiKitchen list() throws IOException {
        if (list == null) {
            try (InputStream in = NoGoogleSettings.context().getAssets().open(LIST)) {
                list = new EmojiKitchen(GifBridge.readAll(in));
            }
        }
        return list;
    }

    /** Patched in at the start of Gboard's check of its own Emoji Kitchen setting: true hides the row. */
    public static boolean off() {
        return !NoGoogleSettings.bool(NoGoogleSettings.EMOJI_KITCHEN);
    }

    /**
     * Patched into the start of the downloader that gets the page's list, among other things.
     * @return its future, or null for what Gboard has to get itself
     */
    public static Object download(Object downloader, Object request) {
        try {
            String url = null;
            for (Field f : request.getClass().getDeclaredFields()) {
                if (f.getType() != String.class) continue;
                f.setAccessible(true);
                url = (String) f.get(request);
            }
            if (url == null || !url.startsWith(PAGE_LIST)) return null;
            Context c = NoGoogleSettings.context();
            // android://<package>/files/<where in the app's files>
            Path to = c.getFilesDir().toPath().resolve(GifBridge.uriOf(request).getPath().substring("/files/".length()));
            String from = url;
            return GifBridge.later(downloader, request, () -> {
                if (off() || HelperApk.state(c) != HelperApk.READY || HelperApk.older(c, 5)) throw new IOException("not now");
                GifBridge.Result list = GifBridge.fetch(from);
                if (!list.ok()) throw new IOException("HTTP " + list.code);
                Files.createDirectories(to.getParent());
                Files.write(to, list.body);
                return null;
            });
        } catch (Exception e) {
            Log.w("NoGoogleGif", "Emoji Kitchen's list not downloaded", e);
            return null;
        }
    }

    /** This Tenor request is for Emoji Kitchen stickers. */
    static boolean asked(Uri tenor) {
        String collection = tenor.getQueryParameter("collection");
        return collection != null && collection.startsWith("emoji_kitchen");
    }

    /** This is a sticker's picture: Gboard asks for them itself once it has the page's list. */
    static boolean picture(String url) {
        return url.startsWith(PICTURES);
    }

    /** The helper app is there to get the pictures; a note on the keyboard says so if it isn't. */
    static boolean ready() {
        Context c = NoGoogleSettings.context();
        int helper = HelperApk.state(c);
        if (helper == HelperApk.READY && !HelperApk.older(c, 4)) return true;
        GifBridge.notice(helper == HelperApk.READY ? "Emoji Kitchen needs a newer network helper app"
                : "Emoji Kitchen needs the network helper app", ModMenuActivity.SECTION_GIF);
        return false;
    }

    /** The mix of "a_b", mixes of a single emoji, or for "curated_ek" some to start with: Gboard shows a few of them. */
    static GifBridge.Result answer(Uri tenor) throws Exception {
        if (!ready()) return new GifBridge.Result(503, null);
        String q = String.valueOf(tenor.getQueryParameter("q"));
        String[] emojis = q.split("_");
        EmojiKitchen list = list();
        JSONArray results = new JSONArray();
        if (q.equals("curated_ek")) {
            for (int i = 0; i < PARTNERS.length; i++) {
                for (int next = 1; next < 4; next++) list.add(results, PARTNERS[i], PARTNERS[(i + next) % PARTNERS.length]);
            }
        } else if (emojis.length > 1) {
            list.add(results, emojis[0], emojis[1]);
        } else {
            list.add(results, emojis[0], emojis[0]);
            List<String> partners = Arrays.asList(PARTNERS.clone());
            Collections.shuffle(partners, new Random(emojis[0].hashCode())); // others for every emoji, always the same
            for (String partner : partners) if (results.length() < COUNT) list.add(results, emojis[0], partner);
        }
        return GifBridge.Result.ok(new JSONObject().put("results", results).put("next", "").toString());
    }

    private void add(JSONArray results, String a, String b) throws JSONException {
        Integer i = numbers.get(name(a)), j = numbers.get(name(b));
        if (i == null || j == null) return;
        int early = Math.min(i, j), late = Math.max(i, j);
        int mix = mixes[late * (late + 1) / 2 + early];
        if (mix == 0) return;
        String left = names[mix < 0 ? late : early], right = names[mix < 0 ? early : late];
        String mixed = left + "_" + right;
        JSONObject picture = new JSONObject()
                .put("url", GifBridge.proxied(PICTURES + dates[(mix & 127) - 1] + "/" + left + "/" + mixed + ".png"))
                .put("dims", new JSONArray().put(SIZE).put(SIZE));
        results.put(new JSONObject().put("id", ID + "~" + mixed).put("title", "").put("url", "")
                .put("content_description", a + " " + b)
                .put("flags", new JSONArray().put("sticker").put("static"))
                .put("media_formats", new JSONObject().put("png_transparent", picture)));
    }

    /** "u1f44d" for 👍: skin tones and the mark for "draw it as an emoji" left out. */
    private static String name(String emoji) {
        StringBuilder name = new StringBuilder();
        emoji.codePoints().filter(c -> c != 0xfe0f && (c < 0x1f3fb || c > 0x1f3ff))
                .forEach(c -> name.append(name.length() == 0 ? "u" : "-u").append(Integer.toHexString(c)));
        return name.toString();
    }
}
