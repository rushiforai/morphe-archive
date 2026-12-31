package app.hushmessenger.extension;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Set;

/**
 * Send every message with an effect (#438). The chat box sends typed text through Messenger's SDK text binder, which
 * fills Mailbox's SendTextMessageOptionalParams and writes the effect Messenger's own effect row picked into its
 * powerUpStyle, null when none was. The hook hands the params over right before the send, and while the switch is on a
 * message with no effect of its own gets the one picked here, by the number Messenger's effect list keeps for it.
 *
 * Only chats with people and groups get one, encrypted ones included: the kinds of chat Messenger's own effect row
 * shows in. Channels, Meta AI, Marketplace, chats with other apps and chats not created yet go as they are. Off, Pause
 * and safe mode send Messenger's own value.
 */
public final class MessageEffect {
    static final String KEY = "message_effect";
    /** The effect picked, one of [EFFECTS]. Nothing saved means [STANDARD]. */
    static final String PICK = "message_effect_pick";
    /**
     * Messenger's effect numbers for None, Love, Celebration, Fire and Gift: the four its effect row offers, in the order
     * the row shows them, after None. Its seasonal and avatar effects are left out, since they need a season or an avatar.
     */
    static final String[] EFFECTS = {"0", "1", "3", "4", "2"};
    static final String NONE = "0";
    static final String STANDARD = "1";
    /** The settings text id of each effect's name, in [EFFECTS]' order. */
    static final String[] NAMES = {"message_effect_none", "message_effect_love", "message_effect_celebration",
        "message_effect_fire", "message_effect_gift"};
    /** The chats an effect goes to, as ThreadKey's type names them in the params. */
    static final Set<String> CHATS = Set.of("ONE_TO_ONE", "GROUP", "ADVANCED_CRYPTO_ONE_TO_ONE", "ADVANCED_CRYPTO_GROUP",
        "OCCAMADILLO_ONE_TO_ONE", "OCCAMADILLO_GROUP");

    private MessageEffect() {}

    /** The effect picked in settings, or [STANDARD] when nothing valid is saved. */
    static String picked() {
        String saved = Settings.preferences == null ? null : Settings.preferences.getString(PICK, null);
        return saved != null && Arrays.asList(EFFECTS).contains(saved) ? saved : STANDARD;
    }

    /** From the SDK text binder, right before it sends [params]. */
    public static void dress(Object params) {
        try {
            if (params == null || !Settings.enabled(KEY)) return;
            String effect = picked();
            if (NONE.equals(effect)) return;
            Class<?> type = params.getClass();
            Field style = type.getField("powerUpStyle");
            Object own = style.get(params);
            if (own instanceof Number && ((Number) own).intValue() != 0) return;
            Object chat = type.getField("threadType").get(params);
            if (chat == null || !CHATS.contains(chat.toString())) return;
            style.set(params, Integer.valueOf(effect));
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't add the effect to a message", error);
        }
    }
}
