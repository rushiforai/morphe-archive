package app.morphe.extension.syncforreddit.ui.missing;

import android.net.Uri;

import androidx.annotation.Nullable;

import java.io.IOException;

/**
 * One service that can say why its media is missing. See {@link MissingMedia}.
 */
interface Cause {
    /** Whether an address belongs to this service. Asked on the drawing thread, so no network. */
    boolean claims(Uri uri);

    /**
     * What identifies the media, so that the address a post links to and the address that was
     * actually fetched share what is known about it. {@code null} where none can be read.
     */
    @Nullable
    String key(Uri uri);

    /**
     * Asks the service, off the drawing thread, why the media failed.
     *
     * @return The words to show, or {@code null} where the media is there after all, or the
     *         answer says nothing more than Sync already does.
     */
    @Nullable
    String find(Uri uri) throws IOException;
}
