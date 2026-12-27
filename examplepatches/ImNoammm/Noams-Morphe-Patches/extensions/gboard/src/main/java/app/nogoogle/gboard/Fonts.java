package app.nogoogle.gboard;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.fonts.Font;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The fonts Gboard gets from Google Play services: Google Sans for its keys and pages, where the phone doesn't have it, and
 * the pictures of the newest emojis. Here both come with the keyboard (assets/nogoogle, made by keyfont and emojifont).
 * No-Google settings, Keyboard, can put a file of the user's in place of Google Sans.
 */
@SuppressWarnings("unused")
public final class Fonts {
    /** Gboard's own setting "Font": on, its keys are in the phone's font. */
    static final String PHONES = "use_system_font";
    private static final String LETTERS = "letters.ttf";
    private static final String EMOJIS = "new-emojis.ttf";
    /** What Gboard calls the font with the emojis. */
    private static final String EMOJI_FONT = "Noto Color Emoji Compat";
    /** What a request says it asks for: a font, maybe with a weight, the phone's own name for it, a variable font's settings. */
    private static final Pattern REQUEST = Pattern.compile(
            "mQuery: ([^:,]+)(?::(\\d+))?.*?, mSystemFont: (.*?), mVariationSettings: (?:[^:]*'wght' (\\d+))?");

    private static final Map<Integer, Typeface> OURS = new ConcurrentHashMap<>();

    private Fonts() {
    }

    /** The same letters on our own pages, dialogs and panels, each text in the weight it already has. */
    public static void apply(View v) {
        if (v instanceof ViewGroup) {
            ViewGroup all = (ViewGroup) v;
            for (int i = 0; i < all.getChildCount(); i++) apply(all.getChildAt(i));
        } else if (v instanceof TextView) {
            TextView text = (TextView) v;
            int weight = text.getTypeface() == null ? 400 : text.getTypeface().getWeight();
            Typeface font = OURS.computeIfAbsent(weight, w -> ours(v.getContext(), w));
            if (font != null) text.setTypeface(font);
        }
    }

    /** The same for what we show above the keys. */
    public static void applyLikeKeys(View v) {
        if (!KeyboardExtras.gboardSetting(PHONES)) apply(v);
    }

    private static Typeface ours(Context c, int weight) {
        String family = family("google-sans-text");
        try {
            if (!onPhone(family)) {
                return new Typeface.Builder(letters(c)).setWeight(weight).setFontVariationSettings("'wght' " + weight).build();
            }
        } catch (IOException e) { // the patch wasn't applied: they keep the phone's font, as Gboard's do
            return null;
        }
        return Typeface.create(Typeface.create(family, Typeface.NORMAL), weight, false);
    }

    /** Whether the patch with the letters was applied. */
    static boolean patched(Context c) {
        try (InputStream in = c.getAssets().open("nogoogle/" + LETTERS)) {
            return in != null;
        } catch (IOException e) {
            return false;
        }
    }

    /** Copies the user's font. False: it isn't one that Android can use. */
    static boolean take(Context c, Uri picked) {
        File font = own(c), part = new File(font.getPath() + ".part");
        try (InputStream in = c.getContentResolver().openInputStream(picked)) {
            Files.copy(in, part.toPath(), StandardCopyOption.REPLACE_EXISTING);
            new Font.Builder(part).build();
            ModelDownloads.rename(part, font);
            return true;
        } catch (IOException | RuntimeException e) {
            Log.w("NoGoogleFonts", "can't use " + picked, e);
            //noinspection ResultOfMethodCallIgnored
            part.delete();
            return false;
        }
    }

    static File own(Context c) {
        return new File(c.createDeviceProtectedStorageContext().getFilesDir(), "own-font.ttf");
    }

    private static File letters(Context c) throws IOException {
        return NoGoogleSettings.bool(NoGoogleSettings.OWN_FONT) && own(c).exists() ? own(c) : file(c, LETTERS);
    }

    /** Called before Gboard looks for a font on the phone, with its name. Null: it isn't there, as the user has an own font. */
    public static String family(String name) {
        return name != null && name.startsWith("google-sans") && NoGoogleSettings.bool(NoGoogleSettings.OWN_FONT) ? null : name;
    }

    /**
     * Called before Gboard asks Google's font service, with its requests (the first one and what may replace it), the class of
     * the answer and the class of a font in it. Null: Gboard goes on, to a font the phone has or to the service.
     */
    public static Object answer(Context c, List<?> requests, Class<?> answer, Class<?> font) {
        Matcher asked = REQUEST.matcher(text(requests.get(0)));
        if (!asked.find()) return null;
        boolean letters = asked.group(1).startsWith("Google Sans");
        if (letters ? onPhone(family(asked.group(3))) : !asked.group(1).equals(EMOJI_FONT)) return null;
        String weight = asked.group(4) != null ? asked.group(4) : asked.group(2) != null ? asked.group(2) : "400";
        try {
            Uri file = Uri.fromFile(letters ? letters(c) : file(c, EMOJIS));
            Constructor<?> newFont = font.getDeclaredConstructor(Uri.class, int.class, int.class, boolean.class, String.class, int.class);
            Object fonts = Array.newInstance(font, 1);
            Array.set(fonts, 0, newFont.newInstance(file, 0, Integer.parseInt(weight), false, letters ? "'wght' " + weight : null, 0));
            return answer.getDeclaredConstructor(List.class).newInstance(Collections.singletonList(fonts));
        } catch (FileNotFoundException e) { // its patch wasn't applied
            return null;
        } catch (ReflectiveOperationException | IOException e) {
            Log.w("NoGoogleFonts", "no answer to " + asked.group(1), e);
            return null;
        }
    }

    /** What a request says of itself. In 18.5.4 the one for the emojis can't: it has no list of certificates, all others have. */
    private static String text(Object request) {
        try {
            return request.toString();
        } catch (NullPointerException e) {
            return "mQuery: " + EMOJI_FONT + ", mSystemFont: , mVariationSettings: ";
        }
    }

    private static boolean onPhone(String family) {
        return !Typeface.create(family, Typeface.NORMAL).equals(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
    }

    /** A font has to be a file of its own, so it is copied out of the app once. */
    private static synchronized File file(Context c, String name) throws IOException {
        File cache = c.createDeviceProtectedStorageContext().getCacheDir(), font = new File(cache, name); // before the first unlock too
        try (InputStream in = c.getAssets().open("nogoogle/" + name)) {
            if (font.length() != in.available()) {
                if (font.exists() && name.equals(EMOJIS)) Backup.delete(new File(cache, "auto_clean")); // where Gboard keeps which emojis it can show
                File part = new File(font.getPath() + ".part");
                Files.copy(in, part.toPath(), StandardCopyOption.REPLACE_EXISTING);
                ModelDownloads.rename(part, font);
            }
        }
        return font;
    }
}
