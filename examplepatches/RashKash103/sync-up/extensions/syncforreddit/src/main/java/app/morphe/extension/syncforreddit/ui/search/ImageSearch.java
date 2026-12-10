package app.morphe.extension.syncforreddit.ui.search;

import android.content.Context;

import java.net.URLEncoder;

import app.morphe.extension.shared.Logger;

/**
 * Sends the search button in the picture viewer somewhere that still answers.
 *
 * <p>Sync asks <code>images.google.com/searchbyimage?image_url=</code>, which Google retired:
 * it answers <b>404</b> to everything, so the button has simply done nothing useful for years.
 * Measured against the exact address the app builds. The same picture asked of Google Lens
 * answers <b>303</b> and goes on to the results.
 *
 * <p>The address is also <b>encoded</b> on the way, which the app never did. Reddit's own picture
 * links are signed — <code>preview.redd.it/…?width=…&amp;s=…</code> — so handing one over raw
 * ends the query at the first ampersand and searches for a truncated address.
 *
 * <p><b>No address reaches Google's own Lens, so this one is only the fallback.</b> Sending a url
 * was tried and taken out: the host the Google app lists under <i>Open by default</i> is
 * <code>lens.google</code>, with no <code>.com</code>, which looks like the whole answer and is
 * not. That host is auto-verified for the literal paths <code>/aboutlens</code> and
 * <code>/trylens</code> only, so <code>/uploadbyurl</code> matches nothing whatever is done to the
 * intent — and measured on a device, both of those paths reached a browser anyway and redirected
 * to <code>search.google/ways-to-search/lens/</code>, a page describing Lens rather than any
 * result. So <code>lens.google</code> must never be handed to a browser either.
 *
 * <p>{@link NativeLens} is tried first and puts the <em>picture</em> in front of Lens, which is
 * the only thing it accepts. This address is what happens when that cannot be done.
 *
 * @noinspection unused
 */
public final class ImageSearch {
    private static final String SYNCS = "image_url=";

    private static final String LENS = "https://lens.google.com/uploadbyurl?url=";

    private ImageSearch() {}

    /**
     * Called in place of the app opening what it built.
     *
     * @param said The whole address Sync assembled, its retired prefix and the picture together.
     */
    public static void open(Context context, String said) {
        final String opening = lensFor(said);
        NativeLens.searchFor(context, pictureIn(said), () -> {
            Logger.printDebug(() -> "image search: " + opening);
            y7.a.X(context, opening);
        });
    }

    /** @return The picture's own address, out of the whole thing Sync assembled. */
    private static String pictureIn(String said) {
        int at = said == null ? -1 : said.indexOf(SYNCS);
        return at < 0 ? said : said.substring(at + SYNCS.length());
    }

    private static String lensFor(String said) {
        try {
            int at = said.indexOf(SYNCS);
            if (at < 0) {
                return said;
            }
            return LENS + URLEncoder.encode(said.substring(at + SYNCS.length()), "UTF-8");
        } catch (Throwable ex) {
            // Whatever happens, the button must still open something.
            Logger.printInfo(() -> "image search: could not rewrite " + said + ": " + ex);
            return said;
        }
    }
}
