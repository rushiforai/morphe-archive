package io.github.sabopura.violatv.chat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Settings;

/**
 * A few chat lines for the settings' preview (goal S2), each drawn as the chat features draw a real line now:
 * the time in front (E6), badges or none (E11) and a third-party badge (E5), pronouns in front of the message
 * (E5), Twitch's emote as an image or as its code (E11), a third-party emote (E1), a first message (E8), a
 * highlighted one (E3) or one that mentions the viewer (chat.mentions), a deleted one (E7), the sizes of emotes and
 * badges (chat.image_size), the spacing and the stripes (E2), and the streamer's message kept in the bar over the chat
 * (chat.streamer_notes) as the top line, under the strip that counts the cheers of a fast chat (chat.layers), and a
 * message in another language with its translation under it (chat.translate). The colours and sizes are the
 * features' own, so the preview matches the chat.
 */
public final class ChatSample {
    /** What a part of a line is. An image part's text names the image; a badge's colour is its fill. */
    public static final int TEXT = 0, NAME = 1, BADGE = 2, EMOTE = 3, THIRD_PARTY_EMOTE = 4, TRANSLATION = 5;
    /** A translation's size against the message's (chat.translate's). */
    public static final float TRANSLATION_SIZE = Translate.SIZE;

    /** One part of a line. */
    public static final class Part {
        public final int kind;
        public final String text;
        public final int color;
        public final boolean struck;

        Part(int kind, String text, int color, boolean struck) {
            this.kind = kind;
            this.text = text;
            this.color = color;
            this.struck = struck;
        }
    }

    /** One line: its parts, the colour over the chat's background (0 for none), and the colour of a line on its left (0 for none). */
    public static final class Line {
        public final List<Part> parts;
        public final int background;
        public final int mark;

        Line(List<Part> parts, int background, int mark) {
            this.parts = parts;
            this.background = background;
            this.mark = mark;
        }
    }

    /** The width of a mention's line on the left, in dp (RowPaint's). */
    public static final float MARK_DP = RowPaint.LINE_DP;

    static final int BROADCASTER = 0xFFE91916, MODERATOR = 0xFF00AD03, SUBSCRIBER = 0xFF9147FF, BOT = 0xFF2D8CF0;
    private static final String[] NAMES = {"haruka_tv", "kenji_mod", "sora", "mochi_123", "aoi", "nanashi"};
    private static final int[] NAME_COLORS = {0xFFFF7F50, 0xFF00C26F, 0xFF1E90FF, 0xFFDAA520, 0xFFB57BFF, 0xFF8C8C96};

    private ChatSample() {
    }

    /** How much larger than Twitch's 14sp the text is now. */
    public static float scale() {
        return on(Features.CHAT_LOOK) ? ChatLook.scale(Settings.choice(Features.CHOICE_CHAT_LOOK_TEXT_SIZE)) : 1f;
    }

    /**
     * How much larger than Twitch's the emotes are now (Twitch's own 24dp, third-party ones Twitch's text height times
     * 1.6): as chosen while the sizes' switch is on and the patch put them in, as the chat draws them.
     */
    public static float emoteScale() {
        return imagesOn() ? ChatLook.sizeScale(Settings.choice(Features.CHOICE_CHAT_IMAGE_SIZE_EMOTE)) : 1f;
    }

    /** How much larger than Twitch's 18dp the badges are now, likewise. */
    public static float badgeScale() {
        return imagesOn() ? ChatLook.sizeScale(Settings.choice(Features.CHOICE_CHAT_IMAGE_SIZE_BADGE)) : 1f;
    }

    private static boolean imagesOn() {
        return on(Features.CHAT_IMAGE_SIZE) && ChatLook.imagesApplied();
    }

    /** The room above and below a message now, in pixels, for text [textSize] pixels high (ChatLook's). */
    public static int gap(float textSize) {
        return ChatLook.gap(spacing(), textSize);
    }

    /** The line spacing now, as a multiple of the text's height. */
    public static float spacing() {
        return on(Features.CHAT_LOOK) ? ChatLook.spacing(Settings.choice(Features.CHOICE_CHAT_LOOK_SPACING)) : 1f;
    }

    /** The lines as the chat would draw them now, for text of [textColor]. */
    public static List<Line> lines(boolean japanese, int textColor) {
        String[] messages = japanese
                ? new String[] {"みんな来てくれてありがとう！", "ルールは概要欄を見てね", "今のプレイすごい", "はじめまして！", "@あなた こんばんは", "ネタバレすると犯人は…"}
                : new String[] {"Thanks for coming, everyone!", "Rules are in the panels", "That play was insane", "Hi, first time here!",
                        "@you good evening", "Spoiler: the killer is…"};
        boolean[] first = {false, false, false, true, false, false};
        boolean[] highlight = {false, false, false, false, true, false};
        int[][] badges = {{BROADCASTER, SUBSCRIBER}, {MODERATOR}, {SUBSCRIBER}, {}, {SUBSCRIBER}, {}};
        boolean stripes = on(Features.CHAT_LOOK) && "tinted".equals(Settings.choice(Features.CHOICE_CHAT_LOOK_ROWS));
        List<Line> lines = new ArrayList<>();
        if (on(Features.CHAT_LAYERS)) lines.add(strip(japanese, textColor));
        if (on(Features.CHAT_STREAMER_NOTES)) {
            // The bar keeps the streamer's first line: its dot, the name in bold and the text, on the bar's card.
            lines.add(new Line(Arrays.asList(text("● ", StreamerNotes.STREAMER), new Part(NAME, NAMES[0] + ": ", textColor, false),
                    text(messages[0], textColor)), textColor == StreamerNotes.LIGHT_TEXT ? StreamerNotes.DARK_CARD : StreamerNotes.LIGHT_CARD, 0));
        }
        for (int i = 0; i < NAMES.length; i++) {
            List<Part> parts = new ArrayList<>();
            if (on(Features.CHAT_TIMESTAMPS)) parts.add(text(String.format(java.util.Locale.ROOT, "21:%02d ", 4 + i), Timestamps.GREY));
            for (int badge : on(Features.CHAT_HIDE_BADGES) ? new int[0] : badges[i]) parts.add(new Part(BADGE, "", badge, false));
            if (i == 2 && on(Features.CHAT_THIRD_PARTY_BADGES)) parts.add(new Part(BADGE, "", BOT, false));
            parts.add(new Part(NAME, NAMES[i] + ": ", NAME_COLORS[i], false));
            if (i == 1 && on(Features.CHAT_PRONOUNS)) parts.add(text("(He/Him) ", DeletedMessages.DIM));
            parts.addAll(message(i, messages[i], textColor, japanese));
            boolean mention = highlight[i] && on(Features.CHAT_MENTIONS);
            int background = mention ? RowPaint.MENTION : highlight[i] && on(Features.CHAT_FILTERS) ? RowPaint.HIGHLIGHT
                    : first[i] && on(Features.CHAT_FIRST_MESSAGE) ? RowPaint.FIRST
                    : stripes && i % 2 == 1 ? ChatLook.tint(textColor) : 0;
            lines.add(new Line(parts, background, mention ? RowPaint.MENTION_LINE : 0));
            if (i == 2 && on(Features.CHAT_TRANSLATE)) lines.add(translated(japanese, textColor));
        }
        return lines;
    }

    /** The message of line [i]: its text, an emote on the first and third lines, and the deleted one as the chat shows it. */
    private static List<Part> message(int i, String text, int textColor, boolean japanese) {
        if (i == 5) {
            return on(Features.CHAT_DELETED_MESSAGES) ? Arrays.asList(new Part(TEXT, text, DeletedMessages.DIM, true))
                    : Arrays.asList(text(japanese ? "<メッセージが削除されました>" : "<message deleted>", Timestamps.GREY));
        }
        List<Part> parts = new ArrayList<>(Arrays.asList(text(text, textColor)));
        if (i == 0) parts.add(on(Features.CHAT_EMOTES_AS_TEXT) ? text(" Kappa", textColor) : new Part(EMOTE, "Kappa", textColor, false));
        if (i == 2) parts.add(on(Features.EMOTES_THIRD_PARTY) ? new Part(THIRD_PARTY_EMOTE, "KEKW", textColor, false) : text(" KEKW", textColor));
        return parts;
    }

    /** The strip of chat.layers as a fast chat fills it: an emote, a laugh and a third-party emote with their counts, and the others'. */
    private static Line strip(boolean japanese, int textColor) {
        boolean images = !on(Features.CHAT_EMOTES_AS_TEXT);
        List<Part> parts = new ArrayList<>();
        parts.add(images ? new Part(EMOTE, "Kappa", textColor, false) : text("Kappa ", textColor));
        parts.add(text("×148   " + (japanese ? "草" : "LUL") + " ×96   ", textColor));
        parts.add(on(Features.EMOTES_THIRD_PARTY) ? new Part(THIRD_PARTY_EMOTE, "KEKW", textColor, false) : text("KEKW ", textColor));
        parts.add(text("×62   ", textColor));
        parts.add(text("+9", Timestamps.GREY));
        return new Line(parts, textColor == StreamerNotes.LIGHT_TEXT ? StreamerNotes.DARK_CARD : StreamerNotes.LIGHT_CARD, 0);
    }

    /** A message in Spanish with its translation formatted in the chosen chat.translate display style. */
    public static Line translated(boolean japanese, int textColor) {
        String orig = "¡Qué jugada tan buena!";
        String trans = japanese ? "今のは本当にいいプレイ！" : "What a great play!";
        int dim = (textColor & 0x00FFFFFF) | Translate.DIM;
        Part name = new Part(NAME, "lucia_es: ", 0xFFFF69B4, false);
        String style = Translate.style();
        if (Translate.REPLACE.equals(style)) {
            return new Line(Arrays.asList(name, text(trans, textColor)), 0, 0);
        }
        if (Translate.ABOVE.equals(style)) {
            return new Line(Arrays.asList(name, text(trans, textColor),
                    new Part(TRANSLATION, "\n" + Translate.ARROW + orig, dim, false)), 0, 0);
        }
        if (Translate.INLINE.equals(style)) {
            return new Line(Arrays.asList(name, text(orig, textColor),
                    new Part(TRANSLATION, Translate.inlineTail(trans, japanese), dim, false)), 0, 0);
        }
        if (Translate.TAG.equals(style)) {
            return new Line(Arrays.asList(name, new Part(TRANSLATION, "[ES] ", dim, false), text(trans, textColor)), 0, 0);
        }
        return new Line(Arrays.asList(name, text(orig, textColor),
                new Part(TRANSLATION, "\n" + Translate.ARROW + trans, dim, false)), 0, 0);
    }

    private static Part text(String text, int color) {
        return new Part(TEXT, text, color, false);
    }

    private static boolean on(int feature) {
        return Settings.enabled(feature);
    }
}
