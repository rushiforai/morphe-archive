package app.template.extension.zalo.chat;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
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
 * "Default reaction": the emoji a double tap on a message sends, chosen per chat. Unset keeps Zalo's own.
 *
 * <p>Obfuscated names pinned to 26.12.01: {@code m9l} is a reaction ({@code b} its emoji code), {@code cal} the
 * reaction manager ({@code h()} the favorites the picker shows), {@code zj4} a chat row, {@code h04} a message
 * ({@code b} its {@code MessageId}) and {@code MessageId.c} the conversation uid. Every hook falls back to stock
 * behaviour on failure.
 */
public final class DefaultReaction {
    private DefaultReaction() { }

    private static final String TAG = "DefaultReaction";
    static final String HEART = "/-heart";
    /** A reaction type {@code m9l} resolves from its emoji code, as Zalo passes it for a picked emoji. */
    private static final int TYPE_FROM_EMOJI = 100;

    private static String key(String chatId) {
        String account = ZaloEnv.currentAccount(Patch.CHAT_REACTION_PICKER);
        return NezumiPrefs.DEFAULT_REACTION + (account == null ? "" : account) + ":" + chatId;
    }

    /** The emoji code chosen for the conversation, or an empty string for Zalo's own default. */
    static String chosen(Context context, String chatId) {
        if (context == null || chatId == null || chatId.isEmpty()) return "";
        try {
            return NezumiPrefs.of(context).getString(key(chatId), "");
        } catch (ClassCastException wrongType) {
            return "";
        }
    }

    private static String chosen(String chatId) {
        return chosen(ZaloEnv.appContext(Patch.CHAT_REACTION_PICKER), chatId);
    }

    /**
     * Right after each read of {@code cal.o}, the default reaction Zalo sends: the one chosen for the chat, else
     * {@code stock}. {@code target} is what is reacted to: a chat row, or the {@code MessageId} in the photo viewer.
     */
    public static Object reaction(Object stock, Object target) {
        try {
            Object id = target;
            Class<?> row = Class.forName("zj4");
            if (row.isInstance(target)) {
                Object message = row.getMethod("getMessage").invoke(target);
                id = message.getClass().getField("b").get(message);
            }
            String emoji = chosen((String) id.getClass().getField("c").get(id));
            return emoji.isEmpty() ? stock : create(emoji);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_REACTION_PICKER, TAG, "default reaction failed", failure);
            return stock;
        }
    }

    private static Object create(String emoji) throws ReflectiveOperationException {
        return Class.forName("m9l").getMethod("a", int.class, String.class).invoke(null, TYPE_FROM_EMOJI, emoji);
    }

    /**
     * The result of {@code nsb.c()} where a photo viewer reads it, the three one-tap reactions: the emoji chosen for
     * the viewer's chat replaces the first (the heart).
     */
    public static List<?> viewerReactions(Object viewer, List<?> stock) {
        try {
            String emoji = chosen(viewerChat(viewer));
            if (emoji.isEmpty() || stock == null || stock.isEmpty() || codes(stock).contains(emoji)) return stock;
            List<Object> reactions = new ArrayList<>(stock);
            reactions.set(0, create(emoji));
            return reactions;
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_REACTION_PICKER, TAG, "photo viewer reactions failed", failure);
            return stock;
        }
    }

    /** The conversation uid a photo viewer was opened with: the older viewer keeps it in a field, the newer in its arguments. */
    private static String viewerChat(Object viewer) throws ReflectiveOperationException {
        Class<?> older = Class.forName("com.zing.zalo.ui.imageviewer.BaseImageViewer");
        if (older.isInstance(viewer)) return (String) older.getField("p2").get(viewer);
        Object arguments = viewer.getClass().getMethod("getParams").invoke(viewer);
        Object chat = arguments.getClass().getField("c").get(arguments);
        return (String) chat.getClass().getField("a").get(chat);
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

    // ==================== choosing ====================

    /** Codes Zalo's own reaction picker leaves out. */
    private static final List<String> HIDDEN = Arrays.asList(":-|", ":+", ";8", "/-jj");

    /**
     * What Zalo's full reaction picker offers ({@code cal.j}), as rows for a grid: a {@code String} is a group's
     * heading, a {@code List<String>} up to {@code columns} emoji codes.
     */
    static List<Object> rows(String chosen, boolean vietnamese, int columns) {
        List<Object> rows = new ArrayList<>();
        List<String> favorites = new ArrayList<>();
        Object manager = null;
        try {
            manager = Class.forName("cal").getMethod("l").invoke(null);
            favorites = codes((List<?>) manager.getClass().getMethod("h").invoke(manager));
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_REACTION_PICKER, TAG, "favorites unavailable", failure);
        }
        addGroup(rows, vietnamese ? "Yêu thích" : "Favorites", choices(favorites, chosen), columns);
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

    /** Stores the choice for the conversation; the heart is Zalo's own default, so it clears the choice. */
    static void choose(Context context, String chatId, String emoji) {
        SharedPreferences.Editor editor = NezumiPrefs.of(context).edit();
        if (HEART.equals(emoji)) editor.remove(key(chatId));
        else editor.putString(key(chatId), emoji);
        editor.apply();
    }

    /** The emoji code as Zalo's picture, or the bare code when Zalo cannot draw it. */
    static CharSequence picture(String emoji, float textSize) {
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
