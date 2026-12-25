package app.geminipatch.extension;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Voice settings fixtures in the Google app's protobuf layout. No Android process needed. */
public final class VerifyVoiceLanguages {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Unexpected voice language result");
    }

    private static void text(ByteArrayOutputStream out, int field, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        out.write(field << 3 | 2);
        out.write(bytes.length);
        out.write(bytes, 0, bytes.length);
    }

    public static void main(String[] args) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        text(out, 1, "de-DE");
        text(out, 1, "en-US");
        text(out, 1, "es-419");
        text(out, 1, "cmn-Hans-CN");
        text(out, 2, "fr-FR"); // Another setting that also holds a tag.
        out.write(3 << 3);
        out.write(1);
        byte[] settings = out.toByteArray();
        List<Locale> selected = VoiceLanguages.selected(settings);
        check(selected.equals(Arrays.asList(Locale.forLanguageTag("de-DE"), Locale.US,
                Locale.forLanguageTag("es-419"), Locale.forLanguageTag("cmn-Hans-CN"))));
        check(VoiceLanguages.selected(new byte[0]).isEmpty());
        for (byte[] broken : new byte[][] { Arrays.copyOf(settings, 4), { 10, -1 }, { 11 } }) {
            try {
                VoiceLanguages.selected(broken);
                check(false);
            } catch (IllegalArgumentException expected) {}
        }

        List<Locale> own = Collections.singletonList(Locale.UK);
        check(VoiceLanguages.merge(own, selected).equals(Arrays.asList(Locale.UK, Locale.forLanguageTag("de-DE"),
                Locale.forLanguageTag("es-419"), Locale.forLanguageTag("cmn-Hans-CN"))));
        // Nothing new, or not a language list: keep Gemini's own object.
        check(VoiceLanguages.merge(own, Collections.singletonList(Locale.US)) == own);
        check(VoiceLanguages.merge(own, Collections.<Locale>emptyList()) == own);
        List<String> other = Collections.singletonList("text");
        check(VoiceLanguages.merge(other, selected) == other);
        Object suspended = new Object();
        check(VoiceLanguages.extend(suspended) == suspended && VoiceLanguages.extend(null) == null);
        System.out.println("Voice languages verified");
    }
}
