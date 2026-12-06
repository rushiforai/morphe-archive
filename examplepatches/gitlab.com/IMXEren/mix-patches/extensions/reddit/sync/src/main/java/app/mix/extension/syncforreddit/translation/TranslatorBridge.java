/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.translation;

/** Calls into Sync's bundled translator. Each method is written during patching. */
@SuppressWarnings("unused")
final class TranslatorBridge {
    private TranslatorBridge() {
    }

    /** A task detecting the language of [text], answering its code or "und". */
    public static Object identify(String text) {
        throw new UnsupportedOperationException();
    }

    /** A translator from [source] into [target]. */
    public static Object client(String source, String target) {
        throw new UnsupportedOperationException();
    }

    /** Has the download conditions [builder] wait for Wi-Fi. */
    public static Object requireWifi(Object builder) {
        throw new UnsupportedOperationException();
    }

    /** A task downloading the [client]'s language models over the chosen network. */
    public static Object download(Object client) {
        throw new UnsupportedOperationException();
    }

    /** A task translating [text] with [client]. */
    public static Object translate(Object client, String text) {
        throw new UnsupportedOperationException();
    }

    /** Adds [waiter] as the success and failure listener of [task]. */
    public static void listen(Object task, Object waiter) {
        throw new UnsupportedOperationException();
    }
}
