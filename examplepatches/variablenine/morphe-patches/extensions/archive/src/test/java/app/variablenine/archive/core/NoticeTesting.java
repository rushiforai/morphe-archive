package app.variablenine.archive.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Lets tests in other packages hear the messages a person would be shown. */
public final class NoticeTesting {

    private static final List<String> SAID = Collections.synchronizedList(new ArrayList<String>());

    private NoticeTesting() {
    }

    /** From now on every message is kept, and the ones kept so far are forgotten. */
    public static void listen() {
        SAID.clear();
        Notice.forget();
        Notice.listener = new Notice.Listener() {
            @Override
            public void said(String message) {
                SAID.add(message);
            }
        };
    }

    /** The messages since {@link #listen}, in order. On a phone not all of them are shown: the same one not twice in a while. */
    public static List<String> said() {
        synchronized (SAID) {
            return new ArrayList<>(SAID);
        }
    }

    public static void restore() {
        Notice.listener = null;
        SAID.clear();
    }
}
