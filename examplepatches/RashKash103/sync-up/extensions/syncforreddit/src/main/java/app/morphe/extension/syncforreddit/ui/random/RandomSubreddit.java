package app.morphe.extension.syncforreddit.ui.random;

import android.app.Activity;
import android.widget.Toast;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

/**
 * Says why a random subreddit never arrives.
 *
 * <p>Reddit has retired the endpoint. Measured on a signed-in device: the app asks
 * <code>oauth.reddit.com/r/random.json</code> and Reddit answers <b>404</b>, which Sync does not
 * show — the sheet simply closes and the reader is put back where they were, every time, with
 * nothing said.
 *
 * <p>Everything random goes through the one sheet that makes that request, so this is the only
 * place it has to be answered: the chip above a feed, the entry under <i>More actions</i> and a
 * random link all arrive here.
 *
 * @noinspection unused
 */
public final class RandomSubreddit {
    private RandomSubreddit() {}

    /** Called in place of asking Reddit for a subreddit it no longer picks. */
    public static void unavailable(@Nullable Activity where) {
        Logger.printInfo(() -> "random: Reddit no longer answers for a random subreddit");
        if (where == null || where.isFinishing()) {
            return;
        }
        Toast.makeText(where, "Reddit no longer offers a random subreddit",
                Toast.LENGTH_SHORT).show();
    }
}
