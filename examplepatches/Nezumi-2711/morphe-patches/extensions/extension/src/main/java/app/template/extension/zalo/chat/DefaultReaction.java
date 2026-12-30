package app.template.extension.zalo.chat;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.TextPaint;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * "Default reaction": the emoji the react button sends on a tap, for every chat. Unset keeps Zalo's own.
 *
 * <p>Obfuscated names pinned to 26.12.01: {@code m9l} is a reaction ({@code b} its emoji code), {@code cal} the
 * reaction manager ({@code h()} the favorites the picker shows), {@code ff4} the reaction control of a chat row and
 * {@code j8l} the drawable of one emoji. Every hook falls back to stock behaviour on failure.
 */
public final class DefaultReaction {
    private DefaultReaction() { }

    private static final String TAG = "DefaultReaction";
    public static final String HEART = "/-heart";
    /** A reaction type {@code m9l} resolves from its emoji code, as Zalo passes it for a picked emoji. */
    private static final int TYPE_FROM_EMOJI = 100;
    /** Zalo loads its emoji pictures late, so the drawn emoji is not kept for longer than this. */
    private static final long ICON_MS = 1000;

    /** The chosen emoji code, or an empty string for Zalo's own default. */
    public static String chosen(Context context) {
        if (context == null) return "";
        try {
            return NezumiPrefs.of(context).getString(NezumiPrefs.DEFAULT_REACTION, "");
        } catch (ClassCastException wrongType) {
            return "";
        }
    }

    private static String chosen() {
        return chosen(ZaloEnv.appContext(Patch.CHAT_REACTION_PICKER));
    }

    /** Right after each read of {@code cal.o}, the default reaction Zalo sends: the chosen one, else {@code stock}. */
    public static Object reaction(Object stock) {
        try {
            String emoji = chosen();
            return emoji.isEmpty() ? stock : create(emoji);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_REACTION_PICKER, TAG, "default reaction failed", failure);
            return stock;
        }
    }

    private static Object create(String emoji) throws ReflectiveOperationException {
        return Class.forName("m9l").getMethod("a", int.class, String.class).invoke(null, TYPE_FROM_EMOJI, emoji);
    }

    private static String iconEmoji = "";
    private static float iconSize;
    private static long iconTime;
    private static Drawable icon;

    /**
     * Right after each read of {@code ff4.j} while the button is drawn: the emoji I reacted with, or null for the
     * outlined heart. Null becomes the chosen emoji, drawn the way Zalo draws mine. {@code bar} is the control.
     */
    public static Object icon(Object bar, Object mine) {
        if (mine != null) return mine;
        try {
            String emoji = chosen();
            if (emoji.isEmpty()) return null;
            float size = ((TextPaint) bar.getClass().getField("t").get(bar)).getTextSize();
            long now = SystemClock.uptimeMillis();
            if (icon == null || !emoji.equals(iconEmoji) || size != iconSize || now - iconTime > ICON_MS) {
                icon = (Drawable) Class.forName("j8l").getConstructor(String.class, int.class).newInstance(emoji, (int) size);
                iconEmoji = emoji;
                iconSize = size;
                iconTime = now;
            }
            return icon;
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_REACTION_PICKER, TAG, "button icon failed", failure);
            return null;
        }
    }

    /** The result of {@code nsb.c()}, the three one-tap reactions of the photo viewer: the chosen emoji replaces the first (the heart). */
    public static List<?> viewerReactions(List<?> stock) {
        try {
            String emoji = chosen();
            if (emoji.isEmpty() || stock == null || stock.isEmpty() || codes(stock).contains(emoji)) return stock;
            List<Object> reactions = new ArrayList<>(stock);
            reactions.set(0, create(emoji));
            return reactions;
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_REACTION_PICKER, TAG, "photo viewer reactions failed", failure);
            return stock;
        }
    }

    /**
     * Right after {@code d2g.x0()} looks up the picture of a photo viewer reaction. Zalo only looks among its own
     * emoticons, so a system emoji gets null and an empty button; that one is drawn from the font here.
     */
    public static Drawable viewerIcon(Drawable stock, String emoji) {
        if (stock != null || emoji == null || emoji.isEmpty()) return stock;
        try {
            Resources resources = ZaloEnv.appContext(Patch.CHAT_REACTION_PICKER).getResources();
            int size = Math.round(28 * resources.getDisplayMetrics().density);
            TextPaint paint = new TextPaint(TextPaint.ANTI_ALIAS_FLAG);
            paint.setTextSize(size);
            paint.setTextSize(size * size / Math.max(size, paint.measureText(emoji)));
            paint.setTextAlign(TextPaint.Align.CENTER);
            Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            new Canvas(bitmap).drawText(emoji, size / 2f, (size - paint.ascent() - paint.descent()) / 2f, paint);
            return new BitmapDrawable(resources, bitmap);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_REACTION_PICKER, TAG, "photo viewer icon failed", failure);
            return null;
        }
    }

    private static List<String> codes(List<?> reactions) throws ReflectiveOperationException {
        List<String> codes = new ArrayList<>();
        for (Object reaction : reactions) codes.add((String) reaction.getClass().getField("b").get(reaction));
        return codes;
    }

    // ==================== settings ====================

    /** Codes Zalo's own reaction picker leaves out. */
    private static final List<String> HIDDEN = Arrays.asList(":-|", ":+", ";8", "/-jj");

    /**
     * What Zalo's full reaction picker offers ({@code cal.j}), as rows for a grid: a {@code String} is a group's
     * heading, a {@code List<String>} up to {@code columns} emoji codes.
     */
    static List<Object> rows(Context context, boolean vietnamese, int columns) {
        List<Object> rows = new ArrayList<>();
        List<String> favorites = new ArrayList<>();
        Object manager = null;
        try {
            manager = Class.forName("cal").getMethod("l").invoke(null);
            favorites = codes((List<?>) manager.getClass().getMethod("h").invoke(manager));
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_REACTION_PICKER, TAG, "favorites unavailable", failure);
        }
        addGroup(rows, vietnamese ? "Yêu thích" : "Favorites", choices(favorites, chosen(context)), columns);
        try {
            Object emoticons = Class.forName("rn8").getMethod("b").invoke(null);
            Class<?> type = Class.forName("tn8");
            addGroup(rows, "Zalo", (List<?>) type.getField("a").get(emoticons), columns);
            // cal.i().c(): the account may react with system emoji.
            Object config = manager.getClass().getMethod("i").invoke(manager);
            if ((Boolean) config.getClass().getMethod("c").invoke(config)) {
                for (Object group : (List<?>) type.getMethod("p", boolean.class).invoke(emoticons, true)) {
                    addGroup(rows, String.valueOf(group.getClass().getField("a").get(group)),
                        (List<?>) group.getClass().getField("b").get(group), columns);
                }
            }
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_REACTION_PICKER, TAG, "emoji list unavailable", failure);
        }
        return rows;
    }

    static void addGroup(List<Object> rows, String title, List<?> emojis, int columns) {
        List<String> row = null;
        for (Object emoji : emojis) {
            if (!(emoji instanceof String) || ((String) emoji).isEmpty() || HIDDEN.contains(emoji)) continue;
            if (row == null) rows.add(title);
            if (row == null || row.size() == columns) rows.add(row = new ArrayList<>());
            row.add((String) emoji);
        }
    }

    /** The first group: the heart, then Zalo's favorites, and the chosen one when it is not among them. */
    static List<String> choices(List<String> favorites, String chosen) {
        List<String> choices = new ArrayList<>();
        choices.add(HEART);
        for (String emoji : favorites) {
            if (emoji != null && !emoji.isEmpty() && !choices.contains(emoji)) choices.add(emoji);
        }
        if (!chosen.isEmpty() && !choices.contains(chosen)) choices.add(chosen);
        return choices;
    }

    /** Stores the choice; the heart is Zalo's own default, outlined button included. */
    public static void choose(Context context, String emoji) {
        NezumiPrefs.of(context).edit().putString(NezumiPrefs.DEFAULT_REACTION, HEART.equals(emoji) ? "" : emoji).apply();
    }

    /** The emoji code as Zalo's picture, or the bare code when Zalo cannot draw it. */
    public static CharSequence picture(String emoji, float textSize) {
        try {
            Object emoticons = Class.forName("rn8").getMethod("b").invoke(null);
            return (CharSequence) Class.forName("tn8").getMethod("y", SpannableString.class, float.class)
                .invoke(emoticons, new SpannableString(emoji), textSize);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_REACTION_PICKER, TAG, "emoji picture failed", failure);
            return emoji;
        }
    }
}
