package app.morphe.extension.syncforreddit.http.instagram;

import app.morphe.extension.syncforreddit.mirror.MirrorScreen;
import app.morphe.extension.syncforreddit.mirror.MirrorSite;

/**
 * Instagram's own setting-up screen.
 *
 * <p>A class of its own with nothing in it, because androidx rebuilds a fragment from its class
 * name when the screen rotates or the activity comes back: one class told which site it was
 * would come back not knowing, and load the wrong screen.
 *
 * @noinspection unused
 */
public final class InstagramMirrorScreen extends MirrorScreen {
    @Override
    protected MirrorSite site() {
        return InstagramSite.IT;
    }
}
