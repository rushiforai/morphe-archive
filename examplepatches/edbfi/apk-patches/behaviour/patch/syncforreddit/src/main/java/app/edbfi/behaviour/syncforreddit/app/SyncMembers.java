// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.app;

import app.edbfi.behaviour.app.AppField;
import app.edbfi.behaviour.app.AppMethod;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * What the patches change, call or read in Sync for Reddit v23.06.30-13:39, its last version. R8 kept each class's
 * source file name. Enable Sync Ultra's are in {@link UltraMembers}.
 */
public final class SyncMembers {
    private SyncMembers() {}

    // Network

    /** Volley, which Sync bundles with its class names kept, sends every API, Redgifs and Imgur request from here. */
    public static final AppMethod PERFORM_REQUEST = AppMethod.kept(
            "Lcom/android/volley/toolbox/BasicNetwork;->performRequest(Lcom/android/volley/Request;)Lcom/android/volley/NetworkResponse;");

    /** The client Volley sends Sync's requests with, which follows the DNS over HTTPS setting. */
    public static final AppMethod API_CLIENT = AppMethod.from("OkHttpHelper.java", "La8/a;->e()Lokhttp3/OkHttpClient;");

    /**
     * Builds the client Glide loads every image with, once, with DNS over HTTPS when that setting is on. Its other
     * client getters only return clients built elsewhere.
     */
    public static final AppMethod IMAGE_CLIENT = AppMethod.from("OkHttpHelper.java", "La8/a;->a()Lokhttp3/OkHttpClient;");

    /** The User-Agent every Reddit request sends. */
    public static final AppMethod USER_AGENT = AppMethod.from(
            "AccountSingleton.java", "Lcom/laurencedawson/reddit_sync/singleton/a;->g()Ljava/lang/String;");

    /**
     * Builds every post listing's URL from its key, given twice (second and third parameters). "Other discussions" is
     * the key {@code seen###<URL-encoded link>}, which becomes {@code submit.json?url=}; a search key, {@code
     * search###<subreddit>###<query>}, becomes {@code search.json?q=}.
     */
    public static final AppMethod POSTS_URL = AppMethod.from("OAuthPostsRequest.java",
            "Ly8/k0;->b(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Lo8/g;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;",
            "submit.json?url=", "search.json?q=");

    /** Asks for a random subreddit, or for an NSFW one, which Reddit retired, with the boolean. */
    public static final AppMethod RANDOM_REQUEST = AppMethod.from("RandomRequest.java",
            "Lr8/d;-><init>(Landroid/content/Context;ZLcom/android/volley/Response$Listener;Lcom/android/volley/Response$ErrorListener;)V");

    /** Sends a request to Reddit as the current account, once it has a token. The listeners run on the main thread. */
    public static final AppMethod SEND_REQUEST =
            AppMethod.from("OAuthRequestManager.java", "Lm8/a;->c(Landroid/content/Context;Lx8/a;)V");

    /** The user's filters. */
    public static final AppMethod FILTERS = AppMethod.from("FilterHelper.java", "Lt7/m;->e()Lt7/m;");

    /** One list of {@link #FILTERS}: {@link #SUBREDDIT_FILTER} for the subreddits. */
    public static final AppMethod FILTER_LIST =
            AppMethod.from("FilterHelper.java", "Lt7/m;->c(I)Ljava/util/ArrayList;", "Invalid mode");

    /** The list the Random sheet checks a pick against. */
    public static final int SUBREDDIT_FILTER = 2;

    // Login

    /** The redirect URI, for the authorize URL, the WebView's catch and the token exchange. */
    public static final AppMethod REDIRECT_URI =
            AppMethod.from("OAuthLoginHelper.java", "Lw8/b;->f()Ljava/lang/String;", "http://redditsync/auth");

    /** Whether a URL the login WebView loads starts with the redirect URI. Only {@link #LOGIN_CALLBACK} asks. */
    public static final AppMethod IS_REDIRECT = AppMethod.from("OAuthLoginHelper.java", "Lw8/b;->g(Ljava/lang/String;)Z");

    /** Whether a callback's state is the login's. */
    public static final AppMethod IS_LOGIN_STATE =
            AppMethod.from("OAuthLoginHelper.java", "Lw8/b;->a(Landroid/content/Context;Ljava/lang/String;)Z");

    /**
     * The Basic authorization every token request sends, of Sync's client ID and secret: apart from OkHttp, nothing
     * else in Sync makes one.
     */
    public static final AppMethod BASIC_AUTHORIZATION =
            AppMethod.from("OAuthLoginHelper.java", "Lw8/b;->c()Ljava/lang/String;", "Basic ");

    /**
     * The login WebView's callback, which takes Reddit's answer to the login: it checks the URL, then the state, then
     * reads the code and the error.
     */
    public static final AppMethod LOGIN_CALLBACK = AppMethod.from("OAuthLoginFragment.java",
            "Lw8/a$b;->shouldOverrideUrlLoading(Landroid/webkit/WebView;Ljava/lang/String;)Z", "state", "code", "error");

    /** The form that exchanges the login code for tokens. */
    public static final AppMethod CODE_EXCHANGE = AppMethod.from("OAuthAccessTokenRequest.java", "Lb9/a;->getBody()[B",
            "grant_type=authorization_code&code=", "&redirect_uri=");

    /** The login code, which Sync read decoded from the callback. */
    public static final AppField LOGIN_CODE = new AppField("Lb9/a;->t:Ljava/lang/String;");

    /**
     * Every method that holds a URL of {@code LoginUrls.STOCK}, one each: the authorize URL, the login page's check for
     * it, and the four token requests.
     */
    public static final List<AppMethod> LOGIN_URLS = Collections.unmodifiableList(Arrays.asList(
            AppMethod.from("OAuthLoginHelper.java", "Lw8/b;->d(Landroid/content/Context;)Ljava/lang/String;"),
            AppMethod.from("OAuthLoginFragment.java", "Lw8/a$a;->onProgressChanged(Landroid/webkit/WebView;I)V"),
            AppMethod.from("OAuthAccessTokenRequest.java",
                    "Lb9/a;-><init>(Landroid/content/Context;Ljava/lang/String;Lcom/android/volley/Response$Listener;Lcom/android/volley/Response$ErrorListener;)V"),
            AppMethod.from("OAuthLoggedOutTokenExchangeRequest.java", "Lb9/b;-><init>(Landroid/content/Context;Lx8/a;)V"),
            AppMethod.from("OAuthTempTokenExchangeRequest.java", "Lb9/c;-><init>(Landroid/content/Context;Lx8/a;Ljava/lang/String;)V"),
            AppMethod.from("OAuthTokenExchangeRequest.java", "Lb9/d;-><init>(Landroid/content/Context;Lx8/a;)V")));

    // Links

    /**
     * Routes every link Sync opens, in-app taps and links from other apps alike ({@code IntentActivity} hands them
     * over). Its fourth parameter is the link.
     */
    public static final AppMethod ROUTE_LINK = AppMethod.from("LinkHelper.java",
            "Ly7/b;->c(Landroid/content/Context;[Lr0/d;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZZ)Z",
            "Opening link: ", "Link title: ");

    /** Hands a link alone to {@link #ROUTE_LINK}. */
    public static final AppMethod OPEN_LINK =
            AppMethod.from("LinkHelper.java", "Ly7/b;->b(Landroid/content/Context;Ljava/lang/String;)Z");

    /**
     * Opens every subreddit link, given a URL, a path or the name alone. For r/random it shows the sheet of the Random
     * button, whose pick only a feed opens, or, outside Sync's own screens, a feed named "random".
     */
    public static final AppMethod OPEN_SUBREDDIT = AppMethod.from("LinkHandler.java",
            "Ly7/a;->T(Landroid/content/Context;Ljava/lang/String;)V", "Opening subreddit link: ");

    /** The subreddit's name of such a link. */
    public static final AppMethod SUBREDDIT_NAME =
            AppMethod.from("LinkHandler.java", "Ly7/a;->o(Ljava/lang/String;)Ljava/lang/String;", "reddit.com/r/", "/r/");

    /**
     * Whether a link is to a subreddit. {@link #START} asks it of the link that started Sync: it opens a subreddit as its
     * own feed, and hands any other link to {@link #OPEN_LINK}.
     */
    public static final AppMethod IS_SUBREDDIT =
            AppMethod.from("LinkTypeHelper.java", "Ly7/c;->B(Ljava/lang/String;)Z", "about/rules");

    /**
     * The checks for a link to a subreddit, a user and a multireddit, then what reads each one's name out of the link.
     * All take the link as their only parameter. The readers also get names alone, of Sync's own feeds too, such as
     * {@code subs-search######cats}.
     */
    public static final List<AppMethod> NAMED_LINKS = Collections.unmodifiableList(Arrays.asList(
            IS_SUBREDDIT,
            AppMethod.from("LinkTypeHelper.java", "Ly7/c;->F(Ljava/lang/String;)Z", "comments", "/u/"),
            AppMethod.from("LinkTypeHelper.java", "Ly7/c;->n(Ljava/lang/String;)Z"),
            SUBREDDIT_NAME,
            AppMethod.from("LinkHandler.java", "Ly7/a;->s(Ljava/lang/String;)Ljava/lang/String;", "reddit.com/user/", "/u/"),
            AppMethod.from("LinkHandler.java", "Ly7/a;->i(Ljava/lang/String;)Ljava/lang/String;", "/user/", "/u/")));

    /**
     * Sync's own test for a Gfycat link: a host ending in gfycat.com, other than the site's homepage. It is what sends
     * a link to Gfycat's dead hosts and the developer's dead image server.
     */
    public static final AppMethod IS_GFYCAT =
            AppMethod.from("LinkTypeHelper.java", "Ly7/c;->h(Ljava/lang/String;)Z", "gfycat.com", "https://gfycat.com/");

    /** Turns the HTML of comments and posts into text, adds a preview after some links and draws translation badges. */
    public static final AppMethod RENDER_HTML =
            AppMethod.from("SyncHtmlToSpannedConverter.java", "Lnc/d;->e(Loc/c;Lnc/a;Lnc/b;)V", "tenor.com");

    /** Hands {@link #RENDER_HTML}'s class all HTML Sync shows, with options that may be null. */
    public static final AppMethod SHOW_HTML = AppMethod.from("SyncHtmlParser.java",
            "Lnc/c;->a(Loc/c;Lnc/a;Ljava/lang/String;)V", "Sync failed to parse this content\n");

    /** Redraws the text an image is in, once it has loaded, if the text is on the screen. */
    public static final AppMethod REDRAW_IMAGE = AppMethod.from("EmoteImageSpan.java", "Lnb/c;->l()V", "Skipped Invalidating: Shown: ");

    /** The options' width for images uploaded to Reddit, 0 where they show as links. */
    public static final AppField IMAGE_WIDTH = new AppField("Lnc/a;->e:I");

    // Posts and media

    /**
     * Parses a post or comment from its JSON, the third parameter, into a row of Sync's database. It saves a comment's
     * text twice: as Markdown, {@code body_raw}, to quote and edit, and as HTML, {@code body_processed}, to show and search.
     */
    public static final AppMethod PARSE_POST = AppMethod.from("PostParserHelper.java",
            "Lc9/c;->a(Landroid/content/Context;ILorg/json/JSONObject;Ljava/util/ArrayList;IZZLjava/lang/String;)V", "body_raw", "body_processed");

    /**
     * Parses a post's media, given the post's JSON, its link type and the preview's size. It shows a Gfycat link, type
     * 4, as a video: with a thumbs.gfycat.com poster for a mixed-case link, else with Reddit's preview or the link
     * itself.
     */
    public static final AppMethod POST_MEDIA = AppMethod.from("PostPreviewHelper.java",
            "Lc8/b;->a(Lorg/json/JSONObject;III)Lwa/a;", "https://thumbs.gfycat.com/", "-poster.jpg");

    /** Picks a post's thumbnail URL from its listing JSON. */
    public static final AppMethod POST_THUMBNAIL =
            AppMethod.from("PostThumbnailHelper.java", "Lc8/c;->a(Lorg/json/JSONObject;)Ljava/lang/String;", "thumbnail");

    /** Builds the gallery request's URL, which is also its cache key. */
    public static final AppMethod GALLERY_URL = AppMethod.from("OAuthGalleryRequest.java",
            "Ly8/q;->b(Ljava/lang/String;)Ljava/lang/String;", "https://oauth.reddit.com/api/info.json?id=t3_");

    /** Reads a gallery and makes its cache entry, from the response of the request or of the cache. */
    public static final AppMethod PARSE_GALLERY = AppMethod.from("OAuthGalleryRequest.java",
            "Ly8/q;->parseNetworkResponse(Lcom/android/volley/NetworkResponse;)Lcom/android/volley/Response;", "Could not load gallery");

    /**
     * Turns one path segment of an Imgur link into the ID: it cuts at {@code #}, {@code ?}, {@code &}, {@code .} and
     * {@code -}, and logs "Error: " if that fails.
     */
    public static final AppMethod IMGUR_ID =
            AppMethod.from("ImgurImageHelper.java", "Lf8/a;->d(Ljava/lang/String;)Ljava/lang/String;", "Error: ");

    /** Builds the video sources every player in the app reads from. */
    public static final AppMethod VIDEO_SOURCES =
            AppMethod.from("ExoplayerFactorySingleton.java", "Lcom/laurencedawson/reddit_sync/singleton/b;-><init>()V");

    /** Reads a v.redd.it DASH manifest into the video and audio URLs a download muxes. */
    public static final AppMethod PARSE_MANIFEST = AppMethod.from("RedditVideoRequest.java",
            "Lr8/g;->parseNetworkResponse(Lcom/android/volley/NetworkResponse;)Lcom/android/volley/Response;", "AdaptationSet", "DASH_audio");

    // Settings

    private static final String SETTINGS = "Lcom/laurencedawson/reddit_sync/singleton/SettingsSingleton$Settings;";

    /** The account's settings. */
    public static final AppMethod SETTINGS_NOW = AppMethod.from(
            "SettingsSingleton.java", "Lcom/laurencedawson/reddit_sync/singleton/SettingsSingleton;->x()" + SETTINGS);

    /** "Inline image previews": small previews in comments and text posts. */
    public static final AppField INLINE_PREVIEWS = new AppField(SETTINGS + "->inlineImagePreviews:Z");

    /** "Hide NSFW posts". */
    public static final AppField HIDES_NSFW = new AppField(SETTINGS + "->nsfw:Z");

    // Screens

    /**
     * Whether to show ads: true unless the "remove ads" purchase is stored. Every ad path asks this: SDK setup,
     * banners, feed and gallery ads, the consent form and the "Remove ads" offers. So do Purchases and bug reports,
     * which then say ads are removed.
     */
    public static final AppMethod SHOWS_ADS =
            AppMethod.from("SyncIapHelper.java", "Ll9/a;->b(Landroid/content/Context;)Z", "ADS ENABLED ID: ");

    /**
     * What shows the Random NSFW action: the check whether the actions sheet has an action, given its number, and the
     * sheet's menu, whose "Action visibility" turns each on and off. Both leave it out while {@link #HIDES_NSFW} is on,
     * which they read once, for this alone.
     */
    public static final List<AppMethod> RANDOM_NSFW_ACTION = Collections.unmodifiableList(Arrays.asList(
            AppMethod.from("ActionsManager.java", "Lt7/b;->f(I)Z", "Unknown action"),
            AppMethod.from("ActionsBottomSheetFragment.java",
                    "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/ActionsBottomSheetFragment;->showMore(Landroid/view/View;)V",
                    "Action visibility", "Random nsfw")));

    /** Opens the link that started Sync, or the home feed, and shows the Sync for Lemmy sheet on a fresh start. */
    public static final AppMethod START =
            AppMethod.kept("Lcom/laurencedawson/reddit_sync/ui/activities/MainActivity;->onCreate(Landroid/os/Bundle;)V");

    /** The Sync for Lemmy sheet, {@code ClosingBottomSheetFragment}. */
    public static final String LEMMY_SHEET = "Laa/c;";

    /** Shows a bottom sheet given its class. */
    public static final AppMethod SHOW_SHEET =
            AppMethod.from("FragmentUtils.java", "Ls9/g;->f(Ljava/lang/Class;Landroidx/fragment/app/FragmentManager;)V");
}
