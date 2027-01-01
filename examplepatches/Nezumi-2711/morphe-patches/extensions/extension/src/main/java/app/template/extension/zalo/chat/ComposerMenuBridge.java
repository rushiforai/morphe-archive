package app.template.extension.zalo.chat;

/** Typed access to Zalo's obfuscated more menu. Every body is a placeholder the composer menu patch replaces with smali. */
final class ComposerMenuBridge {
    private ComposerMenuBridge() { }

    static Object newItem(int id, int icon, String name) {
        return null;
    }

    static int itemId(Object item) {
        return 0;
    }

    /** Conversation uid of the chat whose menu was tapped. */
    static String chatId(Object menu) {
        return null;
    }
}
