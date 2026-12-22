package app.tweakbox.extension.reddit;

/** Gates outgoing Matrix typing indicators behind a privacy toggle. */
public final class ChatPrivacy {
    private ChatPrivacy() {}

    public static boolean blockTyping() {
        return ExtraFeatures.chatBlockTyping();
    }
}
