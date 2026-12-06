package tvremote;

import app.morphe.patcher.patch.BytecodePatch;
import app.morphe.patcher.patch.PatchKt;
import kotlin.Unit;

import java.io.InputStream;

/**
 * Stops the "Video paused. Continue watching?" auto-pause. The extension
 * (app.morphe.extension.noautopause.NoAutoPause) reports a user interaction every few minutes.
 */
public final class NoAutoPausePatch {
    private NoAutoPausePatch() {
    }

    private static final String HOOK =
            "invoke-static/range {p0 .. p0}, Lapp/morphe/extension/noautopause/NoAutoPause;->onActivityCreated(Landroid/app/Activity;)V";

    public static final BytecodePatch noAutoPausePatch = PatchKt.bytecodePatch(
            "Disable Continue watching pause",
            "Stops playback from pausing with the \"Video paused. Continue watching?\" prompt "
                    + "when you haven't touched the app for a while. Works on TV boxes and phones.",
            true,
            builder -> {
                builder.compatibleWith(TvRemotePatch.anyYouTubeMusic());
                builder.extendWith(() -> {
                    InputStream in = NoAutoPausePatch.class.getResourceAsStream("/extensions/noautopause/noautopause.mpe");
                    if (in == null) throw new IllegalStateException("noautopause.mpe is missing from the patch bundle");
                    return in;
                });
                builder.execute(context -> {
                    TvRemotePatch.hookOnCreate(context, HOOK);
                    return Unit.INSTANCE;
                });
                return Unit.INSTANCE;
            });
}
