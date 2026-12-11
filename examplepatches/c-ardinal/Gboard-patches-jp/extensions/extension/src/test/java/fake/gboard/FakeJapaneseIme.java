package fake.gboard;

import android.content.Context;

import java.util.ArrayList;
import java.util.List;

/**
 * Stand-in for Gboard 18.8.3's SimpleJapaneseIme with only the members the Japanese conversion
 * features reach by reflection (d.c.i composing text, G input connection, E context, t(ozm, Z)).
 * Lives outside dev.jason.gboardpatches so its objects are not taken for patch-made data.
 */
public final class FakeJapaneseIme {
    public final Renderer d = new Renderer();
    public final Connection G = new Connection();
    public final Context E;
    public final List<Object> committed = new ArrayList<>();

    public FakeJapaneseIme(Context context) {
        E = context;
    }

    /** SimpleJapaneseIme.t(ozm, boolean): the stock candidate tap. */
    public void t(Candidate candidate, boolean commit) {
        committed.add(candidate);
        d.c.i = "";
    }

    public void setComposing(String text) {
        d.c.i = text;
    }

    public String composing() {
        return d.c.i;
    }

    public static final class Renderer {
        public final Composer c = new Composer();
    }

    /** iko: i = composing text, d(CharSequence, int) = set it. */
    public static final class Composer {
        public String i = "";

        public void d(CharSequence text, int cursor) {
            i = text.toString();
        }
    }

    /** pac: gv(int) = text before the cursor. */
    public static final class Connection {
        public String beforeCursor = "";

        public CharSequence gv(int length) {
            return beforeCursor.length() <= length
                    ? beforeCursor : beforeCursor.substring(beforeCursor.length() - length);
        }
    }

    /** ozm: a = text, m = IME data. */
    public static final class Candidate {
        public final CharSequence a;
        public final Object m;

        public Candidate(String text, Object data) {
            a = text;
            m = data;
        }

        @Override
        public String toString() {
            return String.valueOf(a);
        }
    }

    /** ikt with its CandidateWord mkn (a), whose f is the key. */
    public static final class MozcData {
        public final Word a;

        public MozcData(String key) {
            a = new Word(key);
        }
    }

    public static final class Word {
        public final String f;

        Word(String key) {
            f = key;
        }
    }

    /** ojj: a() = key code. */
    public static final class KeyEvent {
        private final int code;

        public KeyEvent(int code) {
            this.code = code;
        }

        public int a() {
            return code;
        }
    }

    public static Candidate mozc(String text, String key) {
        return new Candidate(text, new MozcData(key));
    }
}
