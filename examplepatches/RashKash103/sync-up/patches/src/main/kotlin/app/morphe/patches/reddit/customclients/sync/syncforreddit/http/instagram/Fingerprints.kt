package app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram

import app.morphe.patcher.Fingerprint

internal const val SELECTION_OPTION_CLASS =
    "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/material_dialogs/base/" +
            "AbstractSelectionDialogBottomSheet${'$'}h;"

internal const val LINK_HELPER_CLASS = "Ly7/b;"

/**
 * Where Sync is handed an address to open, before it decides what to do with it.
 *
 * <p>Not the method that decides — that one is `Ly7/b;->c`, and it **cannot carry an injected
 * call at all**: it takes a `[Lr0/d;`, and what assembles inline smali builds a method around
 * the instruction out of the target's own parameters and does not read an array among them. It
 * fails as `NoSuchElementException: Collection is empty` from `InlineSmaliCompiler.compile`,
 * naming neither arrays nor the line at fault. Its callers take no array, which is the same way
 * round as `RedditProvider.bulkInsert`.
 *
 * <p>This is the caller worth having. `IntentActivity.onCreate` reaches it for a link arriving
 * from outside the app, and `Ly7/a;->y` for one tapped inside it, so both doors are covered by
 * the one hook. It holds the address in `p1` and copies it into the call afterwards, so the
 * parameter can be rewritten in place at the top.
 */
internal val openLinkFingerprint = Fingerprint(
    definingClass = LINK_HELPER_CLASS,
    name = "b",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    returnType = "Z",
)

/**
 * Where the link-post path gets the address it is about to open.
 *
 * <p>**A link post does not go through the method above.** `Ly7/b;->d(Context, [Lr0/d;, Lxa/d;)`
 * is what opens a post whose link is the post, and it calls `->c` directly rather than through
 * `->b` — so hooking `b` covers a link tapped in a comment or a selftext and misses a link post
 * entirely, which opened in a browser. Both `c` and `d` take a `[Lr0/d;` and so can carry no
 * injected call at all.
 *
 * <p>This is the way in: `d` asks it for the address, it takes a post and answers a string, and
 * nothing else in the app calls it. Rewriting what it answers reaches the one path `b` cannot.
 */
internal val postLinkFingerprint = Fingerprint(
    definingClass = LINK_HELPER_CLASS,
    name = "a",
    parameters = listOf("Lxa/d;"),
    returnType = "Ljava/lang/String;",
)

/**
 * Where Sync lets an address out of the app altogether.
 *
 * <p>A bare `ACTION_VIEW` with no package, which logs *Opening link externally* — so whatever
 * claims the address takes it, and for an Instagram one that is Instagram's own app. That is
 * what *Open in browser* on a post reaches, and for a mirrored post the address it would have
 * been given is the picture as served by the reader's own instance: a third way of handing out
 * where their server is, beside copying and sharing.
 */
internal val openExternallyFingerprint = Fingerprint(
    definingClass = "Ly7/a;",
    name = "X",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    returnType = "V",
    strings = listOf("Opening link externally: "),
)

internal const val REDDIT_HELPER_CLASS = "Ld7/f;"

/**
 * Every way Sync hands an address out: three to the clipboard and three to another app.
 *
 * <p>Sync offers a post's permalink, its comments and its link from several different menus, and
 * they are built in several different places — but all of them arrive at one of these, so the
 * swap is made once on each rather than chased around the menus. They are told apart by what
 * they say while doing it (<i>URL copied to clipboard</i> against <i>Text copied to
 * clipboard</i>) and by whether they build a `SEND`, since every name here is the minifier's.
 *
 * <p>Each text parameter is rewritten, the subject included. That is deliberate rather than
 * careless: an id of ours cannot occur by accident, so asking about a string that will never
 * hold one costs a comparison and removes the need to know which parameter is the address in
 * methods whose parameters have no names left.
 */
internal val handedOutFingerprints = listOf(
    // Copied, as text. Both say "Text copied to clipboard".
    Triple("a", listOf("Landroid/content/Context;", "Ljava/lang/CharSequence;", "Z"), listOf(1)),
    Triple("b", listOf("Ljava/lang/CharSequence;", "Landroid/content/Context;"), listOf(0)),
    // Copied, as an address. Says "URL copied to clipboard".
    Triple("c", listOf("Landroid/content/Context;", "Ljava/lang/String;"), listOf(1)),
    // Shared. `u` is the one that rebuilds a v.redd.it address, which is how it is told from `t`.
    Triple("s", listOf("Landroid/content/Context;", "Ljava/lang/String;"), listOf(1)),
    Triple(
        "t",
        listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;"),
        listOf(1, 2),
    ),
    Triple(
        "u",
        listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;"),
        listOf(1, 2),
    ),
).map { (named, parameters, texts) ->
    Fingerprint(
        definingClass = REDDIT_HELPER_CLASS,
        name = named,
        parameters = parameters,
        returnType = "V",
    ) to texts
}

/**
 * Where Sync says a thread is archived, locked, read-only or in contest mode.
 *
 * <p>A mirrored post is marked archived so that Sync withholds voting and replying by itself,
 * and the side effect is this strip saying so in words that are true about the consequence and
 * wrong about the cause: nothing archived it, and it is not on Reddit at all.
 *
 * <p>Found by the words themselves, since the class has no name of its own left. The archived
 * branch still holds the thread in the register it tests, so the words can be answered with the
 * post in hand and every genuinely archived post left saying what it always said.
 */
internal val threadNoticeFingerprint = Fingerprint(
    parameters = listOf("Lya/c;"),
    returnType = "V",
    strings = listOf("This is an archived post.\nYou will not be able to vote or comment"),
)

/**
 * Where Sync writes a comment's score, as a number and then the word "point".
 *
 * <p>An Instagram comment is liked rather than upvoted, and leaving the app's own word on
 * somebody else's measure is how a reader is left unsure what they are reading. Found by that
 * word, which this method is the only thing in the app to write.
 *
 * <p>Note that the model whose score is being written is taken from the instruction that reads
 * it rather than from the parameter list: the method takes two posts — the comment and its
 * parent — and which is which is not stated anywhere, while the register handed to `L0()` is
 * demonstrably the one being drawn.
 */
internal val commentScoreFingerprint = Fingerprint(
    definingClass = "Lq8/e;",
    name = "d",
    parameters = listOf("Loc/c;", "Landroid/widget/TextView;", "Lxa/d;", "Lxa/d;", "Z"),
    returnType = "V",
    strings = listOf(" point"),
)

/** The comment's own menu, found by an entry it is the only method in the app to declare. */
internal val commentMenuFingerprint = Fingerprint(
    parameters = emptyList(),
    returnType = "V",
    strings = listOf("View filtered comment"),
)

/**
 * Where a selection sheet is told which of its entries was tapped.
 *
 * <p>One per sheet, since each declares its own. These are the ones a mirrored post can be
 * reached through: the comment's menu, the post's report reasons, and the sheet the subreddit
 * menu is.
 */
internal val sheetTapFingerprints = listOf("Lt9/s;", "Lt9/z1;", "Lt9/e1;").map { sheet ->
    Fingerprint(
        definingClass = sheet,
        name = "r0",
        parameters = listOf(SELECTION_OPTION_CLASS),
        returnType = "V",
    )
}

/**
 * The post's own overflow menu, once its rows exist.
 *
 * <p>A layout rather than a sheet, so rows that cannot work are hidden rather than declined.
 * Anchored where the rows have been bound: `p1` is reused as a scratch local two instructions
 * in, so a call placed at the end is handed a different view and finds nothing.
 */
internal val postMenuFingerprint = Fingerprint(
    definingClass =
        "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/PostMoreBottomSheetFragment;",
    name = "o2",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    returnType = "V",
)

/**
 * Where a post's header writes the name of the feed it is in, prefixed with `r/`.
 *
 * <p>A mirrored post's feed is an Instagram account, named with an `@` so that it can never be
 * taken for a subreddit — which is right underneath and wrong on the screen. Found by the
 * prefix itself, which this method is the only thing in the app to write.
 */
internal val postHeaderFeedFingerprint = Fingerprint(
    definingClass = "Lq8/e;",
    name = "g",
    parameters = listOf(
        "Loc/c;", "Landroid/widget/TextView;", "Lxa/d;", "I", "Z", "Z", "Z", "Z",
    ),
    returnType = "V",
    strings = listOf("r/"),
)

/**
 * Where the sheet that orders a thread's comments answers a tap.
 *
 * <p>Found by its heading, which it is the only thing in the app to write. Its entries are the
 * orders themselves — Best, Top, New — so nothing can be told from the words: a mirrored post
 * refuses all of them, since Instagram answers in one order and the instance cannot ask for
 * another.
 */
internal val commentSortFingerprint = Fingerprint(
    definingClass = "Lt9/u;",
    name = "r0",
    parameters = listOf(SELECTION_OPTION_CLASS),
    returnType = "V",
)

/** Its heading, which is how the class above is confirmed to be the right one. */
internal val commentSortTitleFingerprint = Fingerprint(
    definingClass = "Lt9/u;",
    strings = listOf("Comment sort"),
)

/**
 * The sheet behind the toolbar of a thread, which offers what can be done to the whole thread.
 *
 * <p>A layout rather than a selection sheet — its entries come out of a numbered table in
 * `Lt7/h;->h` — so a row that cannot work is hidden rather than declined. Most of what it offers
 * reads perfectly well on a mirror: refreshing, collapsing, searching, translating. *Reply* does
 * not.
 */
internal val commentActionsFingerprint = Fingerprint(
    definingClass =
        "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/" +
                "CommentActionsBottomSheetFragment;",
    name = "o2",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    returnType = "V",
)

/**
 * Where a profile's header writes the number under the name, as `karma`.
 *
 * <p>An Instagram account has followers rather than karma, and the view is handed nothing but
 * the number — so which profile it is cannot be asked of it and is taken from the `about`
 * request that always comes immediately before.
 */
internal val profileKarmaFingerprint = Fingerprint(
    definingClass =
        "Lcom/laurencedawson/reddit_sync/ui/views/text/spannable/children/other/" +
                "LargeToolbarDescription;",
    name = "H",
    parameters = listOf("I"),
    returnType = "V",
    strings = listOf(" karma"),
)

/**
 * Where the chip under a post is filled in with its score.
 *
 * <p>This looked like layout work and is not. The arrows either side of the number are the
 * chip's own compound drawables rather than views in each holder, and `VotingChip` is one class
 * which *is* the text view — so a mirrored post's chip is corrected in one place instead of in
 * `holder_simple`, `holder_card_*` and the four others.
 *
 * <p>It holds a single return, and the text is set well before it, so the number can be read
 * back and said again in Instagram's words rather than formatted afresh.
 */
internal val votingChipFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/posts/simple/VotingChip;",
    name = "p",
    parameters = listOf("Lxa/d;"),
    returnType = "V",
)

/**
 * Where the save button beside the chip is filled in.
 *
 * <p>The same shape as the chip above, and the same trap: the post arrives in a register that is
 * put to other use before the method ends, so the call goes in at the top.
 */
internal val saveButtonFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/posts/simple/SaveButton;",
    name = "l",
    parameters = listOf("Lxa/d;"),
    returnType = "V",
)

/**
 * Where the comments' views are bound to their fields.
 *
 * <p>The floating reply button is bound here, which is the one moment both it and the thread are
 * known: the thread is set while the fragment is being created, well before its views exist, so
 * nothing earlier could have found a button to take away.
 */
internal val commentsBindingFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/fragments/CommentsFragment_ViewBinding;",
    name = "<init>",
    parameters = listOf(
        "Lcom/laurencedawson/reddit_sync/ui/fragments/CommentsFragment;",
        "Landroid/view/View;",
    ),
    returnType = "V",
)

/**
 * Where the comments are asked to reply.
 *
 * <p>The button raises an event rather than acting, and the navigation bar along the bottom
 * raises the same one, so answering here covers both without finding either view.
 */
internal val replyAskedFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/fragments/CommentsFragment;",
    name = "onReplyClickedEvent",
    parameters = listOf("Li7/b;"),
    returnType = "V",
)

/**
 * Where the badges that follow a post's title are drawn.
 *
 * <p>The flair, the author's tick, and the pinned, archived and locked markers, all appended in
 * one method from the post's own flags.
 */
internal val postBadgesFingerprint = Fingerprint(
    definingClass = "Lq8/e;",
    name = "h",
    parameters = listOf("Loc/c;", "Landroid/widget/TextView;", "Lxa/d;"),
    returnType = "V",
)

/**
 * Where the badge drawn over a post's picture is chosen.
 *
 * <p>A chain of tests on the kind of post and the host of its media, which is how Sync tells a
 * Reddit video from a Redgifs one — and why a mirrored video, handed over under Reddit's own
 * video host so that Sync will play it, is badged as Reddit's.
 */
internal val mediaBadgeFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/posts/simple/IndicatorView;",
    name = "b",
    parameters = listOf("Lxa/d;", "I"),
    returnType = "V",
)

/**
 * Where a comment's row is filled in.
 *
 * <p>The holder keeps the strip of buttons under the comment in fields the minifier left named,
 * so they are reached from here by name rather than by hunting through the layout.
 */
internal val commentRowFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/viewholders/comments/CommentHolder;",
    name = "S",
    parameters = listOf("Lxa/d;"),
    returnType = "V",
)

/**
 * Where the toolbar writes the order the list below it is in.
 *
 * <p>The small toolbar is shared by the feeds and by a thread, so this is also the line that
 * says `Top` above a mirrored post's comments.
 */
internal val toolbarSortFingerprint = Fingerprint(
    definingClass =
        "Lcom/laurencedawson/reddit_sync/sections/posts/toolbar/PostsSmallSubredditToolbarView;",
    name = "o",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
)

/**
 * Where the toolbar is filled in with what it is above.
 *
 * <p>Both of these write the name and the order together, and both run while a thread is still
 * being fetched, so the account's own handle is not in place until afterwards.
 */
internal val toolbarFilledFingerprint = Fingerprint(
    definingClass =
        "Lcom/laurencedawson/reddit_sync/sections/posts/toolbar/PostsSmallSubredditToolbarView;",
    name = "n",
    parameters = listOf("I", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
)

/**
 * Where the toolbar's name is written on its own.
 *
 * <p>The late one: a thread's toolbar says the feed it was opened from while the post is being
 * fetched, and is given the real name here once it has arrived.
 */
internal val toolbarNamedFingerprint = Fingerprint(
    definingClass =
        "Lcom/laurencedawson/reddit_sync/sections/posts/toolbar/PostsSmallSubredditToolbarView;",
    name = "s",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
)

/** The description under a post's title, which every shape of feed row binds. */
internal val postDescriptionFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/text/spannable/children/posts/" +
            "PostDescriptionTextView;",
    name = "H",
    parameters = listOf("Lxa/d;", "I", "Z", "Z", "Z"),
    returnType = "V",
)

/** The view a card or a slide writes its score and comment count into. */
internal val postStatsFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/text/spannable/children/posts/" +
            "PostStatsTextView;",
    name = "G",
    parameters = listOf("Lya/a;", "Lxa/d;", "Z"),
    returnType = "V",
)

/** The class of the sheet that chooses which part of a profile to show. */
internal const val PROFILE_SECTION_CLASS = "Lt9/l1;"

/**
 * That sheet, confirmed by the entries it is the only thing in the app to build together.
 *
 * <p>Its own name is the minifier's, so the class is checked rather than trusted: `Overview`,
 * `Downvoted` and `Submitted` in one method is the profile's section sheet and nothing else.
 */
internal val profileSectionTitleFingerprint = Fingerprint(
    strings = listOf("Overview", "Downvoted", "Submitted"),
)

/** Where that sheet is told which entry was tapped. */
internal val profileSectionFingerprint = Fingerprint(
    definingClass = PROFILE_SECTION_CLASS,
    name = "r0",
    parameters = listOf(SELECTION_OPTION_CLASS),
    returnType = "V",
)

/**
 * Everywhere a video's address is read as Reddit's before it is played.
 *
 * <p>Two of them, and both matter. `ImageViewerFragment.X3` rebuilds the address outright —
 * `"https://v.redd.it/" + … + "/HLSPlaylist.m3u8"` — so by the time the player sees it the
 * proxied address is gone; `CustomExoPlayerView.initPlayer` then chooses a streaming source
 * from what it was handed. Answering only the second leaves the first still rewriting.
 *
 * <p>The classes and the methods keep their names, since neither is minified.
 */
internal val videoSourceFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/video/CustomExoPlayerView;",
    name = "initPlayer",
    parameters = listOf("Z"),
    returnType = "V",
)

/** Where the viewer decides, by host, what to do with what it has been asked to show. */
internal val viewerDispatchFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/fragments/ImageViewerFragment;",
    name = "X3",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
)

/** The viewer's own way of playing a plain file, which is what a mirrored video is. */
/**
 * Where a post's media is read out of the answer and a video's address is settled.
 *
 * <p>**This is where a mirrored video was lost, long before any player saw it.** The address is
 * rebuilt here, at parse time, into `https://v.redd.it/<id>/HLSPlaylist.m3u8` -- so everything
 * downstream, the player and *Copy link* alike, was handed an address that points at Reddit and
 * resolves nowhere. Measured by logging what the player was asked about: it never once saw the
 * instance.
 *
 * <p>Found by the shape rather than by the name: it is the only method taking a `JSONObject` and
 * three ints and answering Sync's own media model.
 */
internal val mediaAddressFingerprint = Fingerprint(
    definingClass = "Lc8/b;",
    name = "a",
    parameters = listOf("Lorg/json/JSONObject;", "I", "I", "I"),
    returnType = "Lwa/a;",
)

internal const val PLAYS_IT_PLAINLY = "J4"

/** The viewer itself, so an injected call to that method names the class it lives on. */
internal const val THE_VIEWER =
    "Lcom/laurencedawson/reddit_sync/ui/fragments/ImageViewerFragment;"
