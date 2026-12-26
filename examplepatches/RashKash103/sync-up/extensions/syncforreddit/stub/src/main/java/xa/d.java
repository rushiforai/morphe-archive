package xa;

/**
 * The base of Sync's post and comment model. A class rather than an interface, so its methods
 * take invoke-virtual.
 *
 * <p>Compile only, and named as the app names it. Only what is read is declared.
 */
public abstract class d {
    /** @return What a row of a cursor over Sync's own store is about. */
    public static d z(android.database.Cursor from, int row) {
        throw new UnsupportedOperationException("Stub");
    }

    /** The id of the post this comment belongs to, with its type prefix. */
    public String j0() {
        throw new UnsupportedOperationException("Stub");
    }

    /** The id of the comment this one is a reply to, with its type prefix. */
    public String t0() {
        throw new UnsupportedOperationException("Stub");
    }

    /**
     * @return Where this comment or post lives under <code>reddit.com</code>, with its leading
     *         slash. Sync builds the address a comment is shared by out of exactly this, as
     *         <code>"https://www.reddit.com"</code> and then this.
     */
    public String u0() {
        throw new UnsupportedOperationException("Stub");
    }

    /** The Reddit id of this comment or post, without its type prefix. */
    public String U() {
        throw new UnsupportedOperationException("Stub");
    }

    /** What kind of thing this is. A comment answers {@code 11}. */
    public int Y0() {
        throw new UnsupportedOperationException("Stub");
    }

    /**
     * A comment's text as it was written. What the app composes back into the written text
     * when it translates is built from this, so it is the markdown and not the rendering.
     */
    public String o() {
        throw new UnsupportedOperationException("Stub");
    }

    /** A post's text as it was written, for the same reason. */
    public String P0() {
        throw new UnsupportedOperationException("Stub");
    }

    /**
     * The address a post points at, where it was overridden -- the first of the three
     * `LinkHelper.a` tries.
     */
    public String H0() {
        throw new UnsupportedOperationException("Stub");
    }

    /** The second of the three: the address as the post itself carries it. */
    public String Z0() {
        throw new UnsupportedOperationException("Stub");
    }

    /** Where the post's media is, which Sync classifies by host rather than by extension. */
    public String e1() {
        throw new UnsupportedOperationException("Stub");
    }

    /**
     * Whether the score of this comment is being kept back, which Sync draws as a literal
     * <code>[score hidden]</code> and decides the delimiter in front of it from.
     */
    public boolean M0() {
        throw new UnsupportedOperationException("Stub");
    }

    /** Whether Reddit has archived this post, which Sync badges beside the title. */
    public boolean d() {
        throw new UnsupportedOperationException("Stub");
    }

    /** Whether this post is locked, badged in the same place. */
    public boolean m0() {
        throw new UnsupportedOperationException("Stub");
    }

    /** This post's score, which on a mirror is a count of likes. */
    public int L0() {
        throw new UnsupportedOperationException("Stub");
    }

    /** How many comments this post has. */
    public int q0() {
        throw new UnsupportedOperationException("Stub");
    }

    /** A post's title, which is text a reader has to read whether or not there is a body. */
    public String b1() {
        throw new UnsupportedOperationException("Stub");
    }

    /**
     * @return The subreddit the post is in, by name and without the <code>r/</code>.
     *
     *         <p>Not <code>W0</code>, which is next to it on the model and returns the
     *         subreddit's <code>t5_</code> id — measured, after a report went out addressed to
     *         r/t5_2qh65.
     */
    public String V0() {
        throw new UnsupportedOperationException("Stub");
    }

    /** Whether the reader has upvoted it. */
    public boolean Z() {
        throw new UnsupportedOperationException("stub");
    }

    /** Whether the reader has saved it. */
    public boolean K0() {
        throw new UnsupportedOperationException("stub");
    }

    /** Whether the reader has downvoted it. */
    public boolean W() {
        throw new UnsupportedOperationException("stub");
    }

    /** Whether its preview is to be hidden: NSFW, where the settings hide NSFW previews. */
    public boolean Y() {
        throw new UnsupportedOperationException("stub");
    }

    /** Whether it is marked a spoiler. */
    /** How long a post's video runs, in seconds, where Reddit said; 0 otherwise. */
    public int E0() {
        throw new UnsupportedOperationException("Stub");
    }

    public boolean T0() {
        throw new UnsupportedOperationException("stub");
    }
}
