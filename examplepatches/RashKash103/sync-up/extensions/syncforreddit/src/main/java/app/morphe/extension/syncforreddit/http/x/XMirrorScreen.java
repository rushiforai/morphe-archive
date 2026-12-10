package app.morphe.extension.syncforreddit.http.x;

import app.morphe.extension.syncforreddit.mirror.MirrorScreen;
import app.morphe.extension.syncforreddit.mirror.MirrorSite;

/**
 * X's own setting-up screen.
 *
 * <p>A class of its own with nothing in it, because androidx rebuilds a fragment from its class
 * name when the screen rotates or the activity comes back.
 *
 * @noinspection unused
 */
public final class XMirrorScreen extends MirrorScreen {
    @Override
    protected MirrorSite site() {
        return XSite.IT;
    }
}
