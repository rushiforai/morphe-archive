package pa;

/**
 * Sync's own Backup screen, which holds the one thing wanted from it: the rule saying which
 * settings may be written into a backup file.
 *
 * <p>The rule is a public static, so it is asked rather than copied — it drops the account's
 * name, the purchase token, the cached subreddit icons, and the device's last known position,
 * and a copy of that list here would be a copy to keep up to date.
 *
 * <p>Compile only, and named as the app names it. Only the member used is declared.
 */
public class q {
    /** @return Whether this settings key is one a backup must not carry. */
    public static boolean j4(String key) {
        throw new UnsupportedOperationException("Stub");
    }
}
