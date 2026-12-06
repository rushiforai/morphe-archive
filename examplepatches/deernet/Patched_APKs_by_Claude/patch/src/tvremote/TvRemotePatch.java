package tvremote;

import app.morphe.patcher.extensions.InstructionExtensions;
import app.morphe.patcher.patch.BytecodePatch;
import app.morphe.patcher.patch.BytecodePatchContext;
import app.morphe.patcher.patch.Compatibility;
import app.morphe.patcher.patch.PatchKt;
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import kotlin.Unit;

import java.io.InputStream;
import java.util.List;

/**
 * Makes YouTube Music usable with a TV remote. The work is done by the extension
 * (app.morphe.extension.tvremote.TvRemote); this patch adds it to the app and calls it
 * from the main activity's onCreate.
 */
public final class TvRemotePatch {
    private TvRemotePatch() {
    }

    private static final String MUSIC_PACKAGE = "com.google.android.apps.youtube.music";
    private static final String MAIN_ACTIVITY =
            "Lcom/google/android/apps/youtube/music/activities/MusicActivity;";
    private static final String HOOK =
            // Range form: p0 may be above v15 in large methods.
            "invoke-static/range {p0 .. p0}, Lapp/morphe/extension/tvremote/TvRemote;->onActivityCreated(Landroid/app/Activity;)V";

    public static final BytecodePatch tvRemoteNavigationPatch = PatchKt.bytecodePatch(
            "TV remote navigation",
            "Makes the app usable with a TV remote: everything you can tap can be selected with the D-pad, "
                    + "the selection is outlined, and the selection starts in the content instead of the mini-player. "
                    + "Only active on Android TV devices.",
            // On by default: it does nothing on phones, so it's safe to include in every build.
            true,
            builder -> {
                builder.compatibleWith(new Compatibility(MUSIC_PACKAGE, "YouTube Music", "",
                        null, (Integer) null, null,
                        // A null version means any version of the app.
                        java.util.Collections.singletonList(new app.morphe.patcher.patch.AppTarget(
                                null, java.util.Collections.emptyMap(), false, null, null)),
                        null));
                builder.extendWith(() -> {
                    InputStream in = TvRemotePatch.class.getResourceAsStream("/extensions/tvremote/tvremote.mpe");
                    if (in == null) throw new IllegalStateException("tvremote.mpe is missing from the patch bundle");
                    return in;
                });
                builder.execute(context -> {
                    hookOnCreate(context, HOOK);
                    return Unit.INSTANCE;
                });
                return Unit.INSTANCE;
            });

    /** Any version of YouTube Music. */
    static Compatibility anyYouTubeMusic() {
        return new Compatibility(MUSIC_PACKAGE, "YouTube Music", "",
                null, (Integer) null, null,
                java.util.Collections.singletonList(new app.morphe.patcher.patch.AppTarget(
                        null, java.util.Collections.emptyMap(), false, null, null)),
                null);
    }

    /** Inserts {@code hook} at the start of MusicActivity's onCreate (or the first superclass that has one). */
    static void hookOnCreate(BytecodePatchContext context, String hook) {
        String type = MAIN_ACTIVITY;
        // Walk up from MusicActivity to the first app class that declares onCreate(Bundle).
        while (type != null && !type.startsWith("Landroid/") && !type.startsWith("Landroidx/")) {
            MutableClass clazz = context.mutableClassDefByOrNull(type);
            if (clazz == null) break;
            for (MutableMethod method : clazz.getMethods()) {
                if (!method.getName().equals("onCreate")) continue;
                List<? extends CharSequence> params = method.getParameterTypes();
                if (params.size() == 1 && params.get(0).toString().equals("Landroid/os/Bundle;")
                        && method.getImplementation() != null) {
                    InstructionExtensions.INSTANCE.addInstruction(method, 0, hook);
                    return;
                }
            }
            type = clazz.getSuperclass();
        }
        throw new IllegalStateException("Could not find onCreate(Bundle) for " + MAIN_ACTIVITY);
    }
}
