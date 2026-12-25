package app.geminipatch.extension;

/** Which installed apps count as patched copies. No Android process needed. */
public final class VerifyPatchedApps {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Unexpected patched app result");
    }

    public static void main(String[] args) {
        String music = "com.google.android.apps.youtube.music";
        // GmsCore support names the original. Clone app only appends .morphe.
        check(music.equals(PatchedApps.originalOf("app.morphe.android.apps.youtube.music", music)));
        check(music.equals(PatchedApps.originalOf("any.custom.name", music)));
        check("com.reddit.frontpage".equals(PatchedApps.originalOf("com.reddit.frontpage.morphe", null)));
        // Not a copy, or patched in place under its original name.
        check(PatchedApps.originalOf(music, null) == null);
        check(PatchedApps.originalOf(music, music) == null);
        check(PatchedApps.originalOf(".morphe", null) == null);
        check(PatchedApps.originalOf("app.morphe.manager", null) == null);
        // The clones of this patch set keep their own connections.
        check(PatchedApps.originalOf("com.google.android.googlequicksearchbox.morphe",
                "com.google.android.googlequicksearchbox") == null);
        check(PatchedApps.originalOf("com.google.android.apps.bard.morphe", null) == null);
        check(PatchedApps.originalOf("app.revanced.android.gms", "com.google.android.gms") == null);

        String youtube = "com.google.android.youtube";
        check(PatchedApps.lists("\n\u001a" + youtube + "\u0012", youtube));
        check(!PatchedApps.lists("\n\u0021" + youtube + ".morphe\u0012", youtube));

        check("YouTube (Morphe)".equals(PatchedApps.withPatcher("YouTube", "app.morphe.android.youtube")));
        check("Music Morphe".equals(PatchedApps.withPatcher("Music Morphe", "app.morphe.android.apps.youtube.music")));
        check("Reddit (my.reddit)".equals(PatchedApps.withPatcher("Reddit", "my.reddit")));
        check(!PatchedApps.included());
        System.out.println("Patched app detection verified");
    }
}
