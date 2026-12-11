package local.wazemaps.music;

import java.util.*;

public class ValidateYouTubeMusic {
    static final String YTM = PatchedYouTubeMusic.ORIGINAL;
    static final String MORPHE = "app.morphe.android.apps.youtube.music";

    static void require(boolean condition, String message) { if (!condition) throw new AssertionError(message); }

    /** Waze 4.100 to 5.26: parallel arrays with readable names. */
    static class Arrays {
        String[] PackageNames = {"com.spotify.music", YTM};
        String[] AppNames = {"Spotify", "YouTube Music"};
        int[] Scopes = {0x200000, 0x200001};
        String[] InstallationUrls = {"market://details?id=com.spotify.music", "https://play.google.com/ytm"};
    }

    /** Waze 5.29: obfuscated entry whose constructor order differs from its field order. */
    static final class Entry {
        final String a, b, d;
        final int c;
        Entry(String url, int scope, String name, String packageName) { d = url; c = scope; b = name; a = packageName; }
    }

    static class Partners {
        String a = "https://icons/";
        transient List<Entry> h = List.of(new Entry("market://x", 1, "Spotify", "com.spotify.music"),
            new Entry("https://play.google.com/ytm", 0x200001, "YouTube Music", YTM));
    }

    /** Waze 5.28.5: arrays plus a cached list derived from them. */
    static class Both extends Arrays {
        List<Entry> partners = new ArrayList<>(new Partners().h);
    }

    static final class Ambiguous {
        final String a, b; final int c;
        Ambiguous(String a, String b, int c) { this.a = a; this.b = b; this.c = c; }
        Ambiguous(String b, int c, String a) { this.a = a; this.b = b; this.c = c; }
    }

    static Entry entry(List<Entry> entries, String packageName) {
        return entries.stream().filter(e -> e.a.equals(packageName)).findFirst().orElse(null);
    }

    public static void main(String[] args) throws Exception {
        Map<String, String> installed = new LinkedHashMap<>();
        installed.put(MORPHE, "YouTube Music (Morphe)");

        Arrays arrays = new Arrays();
        require(PatchedYouTubeMusic.addPartners(arrays, installed) == 1, "Array partner not added");
        require(java.util.Arrays.asList(arrays.PackageNames).equals(List.of("com.spotify.music", YTM, MORPHE)), "Package array");
        require(arrays.AppNames[2].equals("YouTube Music (Morphe)") && arrays.Scopes[2] == 0x200001 &&
            arrays.InstallationUrls[2].equals("https://play.google.com/ytm") && arrays.AppNames.length == 3, "Array clone");
        require(PatchedYouTubeMusic.addPartners(arrays, installed) == 0 && arrays.PackageNames.length == 3, "Array not idempotent");

        Partners partners = new Partners();
        List<Entry> before = partners.h;
        require(PatchedYouTubeMusic.addPartners(partners, installed) == 1, "List partner not added");
        Entry clone = entry(partners.h, MORPHE);
        require(clone != null && clone.b.equals("YouTube Music (Morphe)") && clone.c == 0x200001 &&
            clone.d.equals("https://play.google.com/ytm") && partners.h.size() == 3 && before.size() == 2, "List clone");
        require(PatchedYouTubeMusic.addPartners(partners, installed) == 0 && partners.h.size() == 3, "List not idempotent");

        Map<String, String> unlabeled = new LinkedHashMap<>();
        unlabeled.put("app.revanced.android.apps.youtube.music", null);
        require(PatchedYouTubeMusic.addPartners(new Partners(), unlabeled) == 1, "Unlabelled partner");

        Both both = new Both();
        require(PatchedYouTubeMusic.addPartners(both, installed) == 1 && both.PackageNames.length == 3 &&
            entry(both.partners, MORPHE) != null, "Arrays and cached list must both gain the partner");

        Partners missing = new Partners();
        missing.h = List.of(new Entry("market://x", 1, "Spotify", "com.spotify.music"));
        android.util.Log.expectedError = null;
        require(PatchedYouTubeMusic.addPartners(missing, installed) == 0 && missing.h.size() == 1, "Missing YouTube Music must not invent a partner");

        class AmbiguousPartners { List<Ambiguous> h = List.of(new Ambiguous(YTM, "YouTube Music", 1)); }
        AmbiguousPartners ambiguous = new AmbiguousPartners();
        try {
            PatchedYouTubeMusic.addPartners(ambiguous, installed);
            throw new AssertionError("Ambiguous constructor accepted");
        } catch (IllegalStateException expected) {
            require(ambiguous.h.size() == 1, "Ambiguous constructor changed the list");
        }

        require(PatchedYouTubeMusic.iconPackage(MORPHE).equals(YTM) && PatchedYouTubeMusic.iconPackage("com.spotify.music").equals("com.spotify.music") &&
            PatchedYouTubeMusic.iconPackage(null) == null, "Icon aliases");
        System.out.println("PASS: patched YouTube Music partners for array, list and cached-list configurations, labels, scopes, idempotence, missing and ambiguous rejection, icon aliases (JVM fixtures)");
    }
}
