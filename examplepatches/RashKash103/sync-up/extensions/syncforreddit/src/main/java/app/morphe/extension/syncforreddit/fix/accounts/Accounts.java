package app.morphe.extension.syncforreddit.fix.accounts;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.net.Uri;

import androidx.annotation.Nullable;

import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;

/**
 * Keeps one row per account where Sync would leave several.
 *
 * <p>Sync's account table is {@code tbl_accounts(account_id integer primary key, account_name
 * text, …, account_refresh_token text)}. Nothing about the name is unique, and the login flow
 * only ever <em>inserts</em>, so signing in to an account that is already there adds a second
 * row rather than refreshing the first. What the reader then sees is their own name twice in the
 * account switcher, and one of the two carries the credentials the newer sign-in superseded —
 * measured on a device, two rows with different tokens under one name.
 *
 * <p>That matters beyond untidiness, because signing in again is the <em>only</em> way to change
 * what an account has permitted: a scope reaches an account when it is authorised and never
 * afterwards. So a reader who signs in again to pick up a new permission, and later happens to
 * choose the older of the two rows, is quietly put back on the credentials that do not carry it.
 *
 * <p>Taking the old row out first turns that insert into a replacement. It is done here rather
 * than by making the provider's insert replace, because the login flow is the only thing that
 * writes an account and this keeps the change where the behaviour belongs.
 */
public final class Accounts {
    /**
     * The provider builds its delete by writing the name straight into SQL —
     * {@code DELETE FROM tbl_accounts WHERE UPPER(account_name)=UPPER('…')} — so a name carrying
     * a quote would not do what it says. Reddit's own names cannot, but what arrives here came
     * off the wire, and a name this does not recognise is left alone rather than sent.
     */
    private static final Pattern A_REDDIT_NAME = Pattern.compile("[A-Za-z0-9_-]{1,32}");

    /** The column the provider matches a deletion on. */
    private static final String NAME = "account_name";

    private Accounts() {}

    /**
     * Called with what the login flow is about to insert, in front of the insert itself.
     *
     * <p>Anything unexpected is passed over rather than guessed at: the insert then happens as it
     * always did, which is the behaviour this is replacing and so is safe to fall back to. The
     * one thing that must not happen is taking a row out without one going back in.
     */
    public static void replace(@Nullable ContentResolver resolver, @Nullable Uri where,
                               @Nullable ContentValues values) {
        if (resolver == null || where == null || values == null) {
            return;
        }
        String name = values.getAsString(NAME);
        if (name == null || !A_REDDIT_NAME.matcher(name).matches()) {
            Logger.printDebug(() -> "accounts: nothing to replace");
            return;
        }
        try {
            // The provider matches the name without regard to case and takes out every row
            // holding it, so one call covers however many have accumulated already. What it
            // answers is not a count — it runs the statement with execSQL and returns a fixed
            // value — so nothing here reports one, since a nought would read as a failure.
            resolver.delete(where, name, null);
            Logger.printDebug(() -> "accounts: made room for " + name);
        } catch (Throwable ex) {
            // The insert still runs, so the account is signed in either way; the worst of this
            // is the duplicate row that would have been there regardless.
            Logger.printInfo(() -> "accounts: could not take the old row out: " + ex);
        }
    }
}
