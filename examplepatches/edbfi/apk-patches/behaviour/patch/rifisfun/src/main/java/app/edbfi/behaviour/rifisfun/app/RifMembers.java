// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.app;

import app.edbfi.behaviour.app.AppField;
import app.edbfi.behaviour.app.AppMethod;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * What the patches change, call or read in rif is fun 5.6.22, its last version. R8 kept the names of activities, views,
 * JSON models and the ads package, and renamed nearly everything else.
 */
public final class RifMembers {
    private RifMembers() {}

    private static final String RIF = "Lcom/andrewshu/android/reddit/";
    private static final String STRING = "Ljava/lang/String;";
    private static final String URI = "Landroid/net/Uri;";
    private static final String INPUT_STREAM = "Ljava/io/InputStream;";
    private static final String ALBUM_ADS = RIF + "ads/ImageAlbumAdViewHelper;";
    private static final String LOGIN = RIF + "login/oauth2/OAuth2Activity";
    private static final String OAUTH = RIF + "login/oauth2/c;";
    private static final String REDGIFS = RIF + "browser/gfycat/redgifs/a;";
    private static final String REDGIFS_ITEM = RIF + "browser/gfycat/redgifs/RedgifsItem;";
    private static final String HISTORY_SETTINGS = RIF + "settings/HistorySettingsFragment;";
    private static final String THEME_SHOP = RIF + "theme/shop/ThemeShopActivity;";
    private static final String MORE_COMMENTS = "Lp2/b;";

    /** The paid build's package. A feature is "pro" where rif compares its own package name to it. */
    public static final String PAID_PACKAGE = "com.andrewshu.android.redditdonation";

    /** rif's Reddit video metadata, which it reads from the API's {@code reddit_video}. */
    public static final String REDDIT_VIDEO = RIF + "things/objects/ThreadMediaRedditVideo;";

    // Every request.

    /**
     * rif's User-Agent for API requests, {@code reddit is fun (Android) <version>}, from the class that builds its
     * OkHttp clients. Spoof client makes it return its option.
     */
    public static final AppMethod USER_AGENT = AppMethod.beside("Lh3/d;->g()" + STRING, "okhttp_cache");

    /**
     * The background method of rif's Reddit request engine: it sends a task's request, moved to oauth.reddit.com when
     * it adds a token, and hands the reply to the task's parser.
     */
    public static final AppMethod TASK_BACKGROUND =
            AppMethod.beside("Lh3/c;->H([Ljava/lang/Void;)Ljava/lang/Object;", "oauth.reddit.com", "com.reddit");

    /** The request engine's getter of the URL a task was made with. */
    public static final AppMethod TASK_URI = AppMethod.beside("Lh3/c;->Q()" + URI, "oauth.reddit.com", "com.reddit");

    /** The constructor of rif's other kind of request, an AsyncTaskLoader: its endpoint and its form. */
    public static final AppMethod LOADER_INIT =
            AppMethod.unproven("Lh3/a;-><init>(Landroid/content/Context;" + URI + "Ljava/util/List;)V");

    /** The URL a request loader was made with. */
    public static final AppField LOADER_URI = new AppField("Lh3/a;->o:" + URI);

    /**
     * The request loader's hook that adds the token to each request its engine builds, retries included. It takes the
     * OkHttp request, the token and the URI after the engine moved it to oauth.reddit.com. A loader may override it.
     */
    public static final AppMethod LOADER_HEADERS =
            AppMethod.unproven("Lh3/a;->M(Lk4/v;Lokhttp3/c0$a;" + STRING + URI + ")V");

    /** AndroidX's {@code AsyncTaskLoader.isLoadInBackgroundCanceled()}: rif cancels a load without interrupting it. */
    public static final AppMethod LOAD_CANCELED = AppMethod.beside("Lo0/a;->H()Z", "mCancellingTask=");

    // Disable ads.

    /**
     * MainActivity's static initializer. It only sets three static fields, in a {@code try} that ignores a failure: the
     * classes of the feed and album ad helpers, which each activity makes its own from, and a banner helper, which it
     * only uses to remove a banner. Every reader checks for null, except where the thread list makes and fills a feed
     * ad row's view.
     */
    public static final AppMethod AD_HELPERS = AppMethod.kept(RIF + "MainActivity;-><clinit>()V");

    /**
     * Starts the AppLovin SDK, then hands its configuration to a listener: the consent form's, or the one that revokes
     * consent from the settings. Feed and album ads load only once the consent form's listener has run.
     */
    public static final AppMethod INIT_ADS_SDK = AppMethod.kept(RIF
            + "ads/AdsGdprHelper;->initAdsSdkWithListener(Landroid/content/Context;Lcom/applovin/sdk/AppLovinSdk$SdkInitializationListener;)V");

    /**
     * Whether the thread list loader adds a placeholder row for a feed ad: ads on, unless hidden for a Reddit Premium
     * account or placed at the bottom by the theme.
     */
    public static final AppMethod SHOWS_FEED_AD = AppMethod.unproven("Le5/e0;->d0()Z");

    /**
     * The banner's check, in the enum of MainActivity's pane transitions: ads on, and a pane layout with room for it.
     */
    public static final AppMethod SHOWS_BANNER =
            AppMethod.beside("Lu1/b;->b(" + RIF + "MainActivity;)Z", "FROM_THREADS_GO_HOME", "FROM_BROWSER_GO_FULLSCREEN");

    /**
     * Reads a feed ad row back from the thread list rif saved to files, whose rows it makes again by their class's name
     * after its process ended.
     */
    public static final AppMethod READ_SAVED_AD =
            AppMethod.beside(RIF + "things/objects/NativeAdThreadThing;->b(Lb4/a;)V", "NativeAdT3");

    // Fix Random.

    /** OkHttp's {@code Request.Builder.url(String)}. */
    public static final AppMethod SET_URL =
            AppMethod.holding("Lokhttp3/c0$a;->x(" + STRING + ")Lokhttp3/c0$a;", "url");

    // Fix load more comments.

    /** Makes the loader of a "load more comments" row, whose form holds the row's comments. */
    public static final AppMethod MORE_COMMENTS_INIT = AppMethod.beside(MORE_COMMENTS + "-><init>(Landroid/app/Activity;" + RIF
            + "things/objects/CommentThing;" + RIF + "things/objects/ThreadThing;Ln2/q;)V", "link_id", "api_type", "children");

    /** The loader's parser, which reads the reply as {@code MoreCommentsResponse}. */
    public static final AppMethod PARSE_MORE_COMMENTS = AppMethod.holding(
            MORE_COMMENTS + "->b0(" + INPUT_STREAM + ")Ljava/util/List;", "unexpected \"more\" as first result of more children");

    /** The two public fields of AndroidX's Pair, which CommentRequest reads through a compile-only stub. */
    public static final List<AppField> PAIR = Collections.unmodifiableList(Arrays.asList(
            new AppField("Landroidx/core/util/c;->a:Ljava/lang/Object;"), new AppField("Landroidx/core/util/c;->b:Ljava/lang/Object;")));

    // Spoof client.

    /** Builds the login's authorize URL. The client ID in it is scrambled and decoded at runtime. */
    public static final AppMethod AUTHORIZE_URL = AppMethod.holding(OAUTH + "->j()" + URI, "client_id", "redirect_uri", "scope");

    /** The login WebView's callback, which takes Reddit's answer to the login: a navigation to the redirect URI. */
    public static final AppMethod LOGIN_CALLBACK = AppMethod.holding(
            LOGIN + "$a;->shouldOverrideUrlLoading(Landroid/webkit/WebView;" + STRING + ")Z", "state", "code", "error");

    /** The form that exchanges the login's code for a token. */
    public static final AppMethod CODE_EXCHANGE =
            AppMethod.holding(LOGIN + "$b;->d0()[Landroidx/core/util/c;", "authorization_code", "redirect_uri");

    /** Sets up the login page's WebView. */
    public static final AppMethod LOGIN_SETTINGS =
            AppMethod.beside(LOGIN + ";->M0()V", "https://www.redditinc.com/policies/user-agreement");

    /** The one OAuth helper, which holds the login's state. */
    public static final AppMethod LOGIN_SESSION = AppMethod.beside(OAUTH + "->l()" + OAUTH, "client_id", "redirect_uri");

    /** The OAuth helper's check of a callback's state. */
    public static final AppMethod IS_LOGIN_STATE = AppMethod.beside(OAUTH + "->F(" + STRING + ")Z", "client_id", "redirect_uri");

    /**
     * Sets the Basic authorization of every token request (code exchange, refresh, app-only), of the scrambled client
     * ID and secret: apart from OkHttp, nothing else in rif makes one.
     */
    public static final AppMethod TOKEN_HEADER = AppMethod.holding(
            RIF + "login/oauth2/a;->B(Lk4/v;Lokhttp3/c0$a;" + STRING + URI + ")V", "Basic ", "Authorization");

    /** OkHttp's {@code Request.Builder.header(name, value)}. */
    public static final AppMethod SET_HEADER =
            AppMethod.holding("Lokhttp3/c0$a;->n(" + STRING + STRING + ")Lokhttp3/c0$a;", "name", "value");

    /** Whether a request takes the app-only token, which rif gave only to oauth.reddit.com/api/v1/. */
    public static final AppMethod TAKES_APP_TOKEN = AppMethod.holding(OAUTH + "->p(" + URI + ")Z", "oauth.reddit.com", "/api/v1/");

    /**
     * Load and save the app-only token and its expiry, each under a key of {@code AppTokenKeys}, its method's only literal.
     * Nothing else in rif holds the keys. rif gets a new token when there is none or it has expired.
     */
    public static final List<AppMethod> STORED_APP_TOKEN = Collections.unmodifiableList(Arrays.asList(
            AppMethod.holding("Lk4/v;->z2(Landroid/content/SharedPreferences;)V", AppTokenKeys.TOKEN),
            AppMethod.holding("Lk4/v;->A2(Landroid/content/SharedPreferences;)V", AppTokenKeys.EXPIRY),
            AppMethod.holding("Lk4/v;->z4(Landroid/content/SharedPreferences$Editor;)V", AppTokenKeys.TOKEN),
            AppMethod.holding("Lk4/v;->B4(Landroid/content/SharedPreferences$Editor;)V", AppTokenKeys.EXPIRY)));

    // Enable golden platinum.

    /**
     * Every pro check, one in each method: it compares the package name to {@link #PAID_PACKAGE} and reads the "Ads &
     * pro features" setting. The checks are of tablet layout, cards, the native gallery and album viewers, custom themes
     * and their scripts, moderator tools, Reddit's visited-links sync, synccit and new post notifications. With the
     * comparison made to pass, the setting only switches ads, as the paid build has none. The package name itself stays,
     * as the account type, providers and push messages are keyed on it. The other methods that hold that name use it for
     * something else: rif's own packages left out of "Open with", app link verification, and importing the free app's
     * settings into the paid one.
     */
    public static final List<AppMethod> PRO_METHODS = Collections.unmodifiableList(Arrays.asList(
            pro("Lc4/q$b;->onMenuItemClick(Landroid/view/MenuItem;)Z"),
            pro(RIF + "history/sync/SynccitPostTask;->s()V"),
            pro(RIF + "mail/x;->I0()V"),
            pro(RIF + "notifynew/b;->p(Lz3/e;Landroid/content/Context;)V"),
            pro(RIF + "notifynew/b;->q()V"),
            pro(THEME_SHOP + "->E1(" + RIF + "theme/listing/ThemeInfo;)V"),
            pro(THEME_SHOP + "->onCheckedChanged(Landroid/widget/CompoundButton;Z)V"),
            pro(THEME_SHOP + "->p1()V"),
            pro(THEME_SHOP + "->q1()V"),
            pro("Le5/e;->X0()V"),
            pro("Le5/f;->P0()V"),
            pro("Le5/n;->I9()V"),
            pro("Le5/n;->Ua()V"),
            pro("Le5/n;->Y5(Landroid/os/Bundle;Landroid/os/Bundle;)V"),
            pro("Lg3/a;->s()V"),
            pro("Lk5/a;->G0()V"),
            pro("Ln2/g0;->Y0()V"),
            pro("Ln3/f;->d(" + URI + ")Z"),
            pro("Lo5/d0;->d()Z"),
            pro("Lo5/o0;->b(Landroid/content/Context;)" + RIF + "theme/manifest/ThemeManifest;"),
            pro("Lo5/o0;->g(" + RIF + "theme/manifest/ThemeManifest;Landroid/app/Activity;Lz4/a;)V"),
            pro("Lo5/t;->b()Z"),
            pro("Lv1/k;->Z4(" + URI + ")Z"),
            pro("Lv1/k;->d5(" + URI + ")Z")));

    /**
     * The settings screens' checks of the "Ads & pro features" setting, which grey out the pro settings while it is
     * off. Each runs only when {@code R.bool.built_with_ads}, false in the paid build, is true.
     */
    public static final List<AppMethod> GREYS_OUT_PRO = Collections.unmodifiableList(Arrays.asList(
            settings("AppearanceSettingsFragment;->a5(Landroidx/preference/Preference;Ljava/lang/Object;)Z"),
            settings("AppearanceSettingsFragment;->d5(Z" + STRING + ")V"),
            settings("NotificationSettingsFragment;->d5(Landroidx/preference/Preference;Ljava/lang/Object;)Z"),
            settings("RifBaseSettingsFragment;->N4()V")));

    /** Whether synccit is on, from rif's in-memory copy of its settings. */
    public static final AppMethod SYNCCIT_ENABLED = AppMethod.beside("Lk4/v;->z1()Z", "SYNCCIT_ENABLED");

    /** Whether new post notifications are on, from the same copy. */
    public static final AppMethod NEW_POSTS_ENABLED = AppMethod.beside("Lk4/v;->O0()Z", "ENABLE_NEW_POST_NOTIFICATIONS");

    /** Whether the new post push backend, Firebase or Amazon, is available. */
    public static final AppMethod NEW_POST_PUSH_AVAILABLE =
            AppMethod.beside("Lz3/b;->c()Z", "com.andrewshu.android.reddit.notifynew.adm.NewPostAmazonTokens");

    /** Wraps an album's adapter in one that slots ads between the images. */
    public static final AppMethod ALBUM_ADAPTER = AppMethod.kept(ALBUM_ADS
            + "->newRecyclerAdapter(Landroid/app/Activity;Landroidx/recyclerview/widget/RecyclerView$h;)Landroidx/recyclerview/widget/RecyclerView$h;");

    /** Whether the album ad helper may show ads: ads on, and not hidden for a Reddit Premium account. */
    public static final AppMethod SHOWS_ALBUM_ADS = AppMethod.kept(ALBUM_ADS + "->isAdsEnabledAndUnblocked()Z");

    /**
     * The history screen's {@code onResume()} and {@code onViewCreated()}, which after {@code super}'s only look up
     * Synccit's rows, for their summary and listener. They crash without them.
     */
    public static final List<AppMethod> SET_UP_SYNCCIT = Collections.unmodifiableList(Arrays.asList(
            AppMethod.holding(HISTORY_SETTINGS + "->f3()V", "SYNCCIT_ENABLED"),
            AppMethod.holding(HISTORY_SETTINGS + "->j3(Landroid/view/View;Landroid/os/Bundle;)V", "SYNCCIT_ENABLED")));

    /**
     * The notification screen's setup, which first looks up the new post switch to grey it out unless
     * {@link #NEW_POST_PUSH_AVAILABLE}, and crashes without it. Its only other lookup of that row is for a listener, while
     * push is available.
     */
    public static final AppMethod SET_UP_NOTIFICATIONS = AppMethod.holding(RIF + "settings/NotificationSettingsFragment;->b5()V",
            "ENABLE_NEW_POST_NOTIFICATIONS", "MAIL_NOTIFICATION_STYLE");

    /**
     * The theme screen's request to redditthemes.com, for its list of downloadable themes or for a theme picked from
     * it, with rif's fixed account there.
     */
    public static final AppMethod ASK_THEME_SHOP = AppMethod.holding(THEME_SHOP + "->o1()V", "rif4134@redditthemes.com");

    // Fix markdown links.

    /**
     * Turns the HTML of a body rif shows as text into that text: comments, self posts, inbox and modmail messages,
     * sidebars and submission rules. Wiki pages and table popouts are shown in a WebView and never reach it.
     */
    public static final AppMethod PARSE_HTML =
            AppMethod.holding("Lo5/z;->f(" + STRING + "Lb5/i;)" + STRING, "org.ccil.cowan.tagsoup.Parser", "Error parsing HTML");

    // Fix media links and Fix share links.

    /**
     * rif's in-app link opener, which every link tapped in a post or comment goes through: it classifies a Reddit URL
     * and opens it in the activity for its type, or opens anything else in its browser. The URL is its first parameter
     * and the context its ninth.
     */
    public static final AppMethod OPEN_LINK = AppMethod.beside("Ll3/g;->q(" + STRING + STRING + "Ln3/d;" + STRING + STRING + "Z" + RIF
            + "ads/WhitelistStatus;Landroidx/fragment/app/FragmentManager;Landroid/content/Context;Lu1/b;)V", "com.andrewshu.android.reddit.ACTION_COPY_URL");

    /**
     * The parser of rif's lookup of a v.redd.it video, a task of the request engine like that of a {@code /link/…/video/…}
     * link ({@link #PARSE_VIDEO}). A player whose video isn't in rif's cache starts one, on a pool of four threads. Its
     * result goes to the cache and the player, or nowhere once the player is gone. Its {@link #TASK_URI} is no longer the
     * link, but {@code https://www.reddit.com/video/<id>/.json}, which still names the video.
     */
    public static final AppMethod PARSE_HOSTED_VIDEO =
            AppMethod.beside("Lj2/e;->e0(" + INPUT_STREAM + ")" + REDDIT_VIDEO, "Bad Reddit video ID for Uri %s");

    /** The {@code /link/…/video/…} link its task looks up, whose {@link #TASK_URI} names only the post. */
    public static final AppField VIDEO_LINK = new AppField("Lj2/a$b;->t:" + URI);

    /** Opens the link of the intent MainActivity was started with. */
    public static final AppMethod OPEN_INTENT = AppMethod.holding(RIF + "MainActivity;->l1()V", "reddit url type %s");

    /** Creates the activity that takes {@code /u/} and {@code /user/} links from other apps. */
    public static final AppMethod USER_LINK_CREATED =
            AppMethod.kept(RIF + "intentfilter/UserPathDummyActivity;->onCreate(Landroid/os/Bundle;)V");

    /** Creates the invisible activity that routes a Reddit URL to the activity for its type. */
    public static final AppMethod ROUTER_CREATED =
            AppMethod.kept(RIF + "intentfilter/RedditMailClickDummyActivity;->onCreate(Landroid/os/Bundle;)V");

    // Fix galleries: three requests to /api/info.json, each with the parser of its reply.

    /** The gallery viewer's request for its post. */
    public static final AppMethod GALLERY_URL = AppMethod.beside("Lh2/c;->u(" + STRING + ")" + URI, "Missing gallery ID", "info.json");

    public static final AppMethod PARSE_GALLERY = AppMethod.beside(
            "Lh2/c$a;->d0(" + INPUT_STREAM + ")" + RIF + "browser/redditgallery/GalleryThreadThing;", "Could not parse gallery ThreadThing");

    /** The inline Reddit video player's request for the post in a {@code /link/<id>/video/} link. */
    public static final AppMethod VIDEO_URL = AppMethod.holding("Lj2/a$b;->e0(" + URI + ")" + URI, "link", "video", "info.json");

    /** Its parser, which looks for the video in the post's {@code media_metadata}. */
    public static final AppMethod PARSE_VIDEO = AppMethod.holding("Lj2/a$b;->g0(" + INPUT_STREAM + ")" + REDDIT_VIDEO, "media_metadata");

    /**
     * The request for things by name: for a post opened from a link, a post you edited and the reply screen's lock
     * check. Reddit refuses it (403), and rif then also drops the account's token, asks for a new one and sends the
     * request again. Replying to a comment asks for the comment and its post together, which the post's page can't
     * answer, so the extension leaves that request alone.
     */
    public static final AppMethod THINGS_URL = AppMethod.holding("Lb5/j;->V([" + STRING + ")" + URI, ",", "id");

    public static final AppMethod PARSE_THINGS = AppMethod.beside("Lb5/j;->W(" + INPUT_STREAM + ")Ljava/util/List;", "info.json", "id");

    // Fix Imgur.

    /**
     * The album viewer's parser, in its request task: it reads an {@code ImgurV3AlbumResponse} and links each image as
     * {@code https://i.imgur.com/<id>.jpg}, or {@code .gifv} when animated.
     */
    public static final AppMethod PARSE_ALBUM =
            AppMethod.holding("Lg2/c$a;->e0(" + INPUT_STREAM + ")Lg2/d;", "https://i.imgur.com/", ".gifv");

    /**
     * The album thumbnail loader's two lookups of an album's cover on the proxy, for {@code /a/} links and for gallery
     * links: each takes the link and returns the cover's thumbnail URL, or null.
     */
    public static final List<AppMethod> ALBUM_COVERS = Collections.unmodifiableList(Arrays.asList(
            AppMethod.holding("Lj3/h;->f(" + URI + ")" + STRING, "Could not parse Imgur album JSON", "cover"),
            AppMethod.holding("Lj3/h;->g(" + URI + ")" + STRING, "Could not parse Imgur album JSON", "gallery")));

    // Fix Redgifs: rif's own lookup, which sends GET https://api.redgifs.com/v2/gifs/<id>.

    /**
     * The lookup's token getter: the cached token unless it expired, else a new one, got with rif's client credentials.
     * The lookup tries again once with a new token when Redgifs rejects one (400, 401, 403).
     */
    public static final AppMethod REDGIFS_TOKEN =
            AppMethod.beside(REDGIFS + "->H()" + STRING, "https://api.redgifs.com/v2/oauth/client");

    /** The last status the lookup got. */
    public static final AppField REDGIFS_STATUS = new AppField(REDGIFS + "->k:I");

    /** Whether the lookup's token is new, which rif's token request sets: the lookup then doesn't try again. */
    public static final AppField REDGIFS_NEW_TOKEN = new AppField(REDGIFS + "->l:Z");

    /** Adds the User-Agent header to the lookup's request. */
    public static final AppMethod REDGIFS_HEADERS = AppMethod.holding(REDGIFS + "->B(Lokhttp3/c0$a;)V", "User-Agent");

    /** The gif's API path from its ID. */
    public static final AppMethod REDGIFS_PATH = AppMethod.holding("La2/a;->R(" + STRING + ")" + STRING, "/v2/gifs/");

    /** The parser of the lookup's reply, which reads only the gif's ID and URLs. */
    public static final AppMethod PARSE_REDGIFS =
            AppMethod.beside("La2/a;->S(" + INPUT_STREAM + ")" + REDGIFS_ITEM, "/v2/gifs/", "api.redgifs.com");

    /**
     * Whether the video has sound, as the player asks each of its video hosts: always false for Redgifs. The player also
     * finds out from the video's tracks, but by then its default setting, which plays only silent videos by themselves,
     * has started it muted.
     */
    public static final AppMethod REDGIFS_HAS_SOUND = AppMethod.beside(
            "La2/d;->a()Z", "https://redgifs.com/watch/", "com.andrewshu.android.reddit.KEY_GIF_ITEM");

    /** That host's gif, or null before its lookup is done. */
    public static final AppField REDGIFS_GIF = new AppField("La2/d;->b:" + REDGIFS_ITEM);

    /** The gif's ID, which RedgifsLookup reads through a compile-only stub. */
    public static final AppMethod REDGIFS_GIF_ID = AppMethod.kept(REDGIFS_ITEM + "->getId()" + STRING);

    /**
     * OkHttp's {@code CertificatePinner.Builder.add(pattern, vararg pins)}, which only the class that builds rif's
     * clients calls. The host names it pins are scrambled and decoded at runtime.
     */
    public static final AppMethod ADD_PINS =
            AppMethod.holding("Lokhttp3/g$a;->a(" + STRING + "[" + STRING + ")Lokhttp3/g$a;", "pattern", "pins");

    // Fix YouTube player.

    /**
     * The constructor of android-youtube-player's {@code IFramePlayerOptions.Builder}, which puts the default player
     * vars. The WebView that plays loads its page with the {@code origin} among them as its base URL.
     */
    public static final AppMethod YOUTUBE_OPTIONS = AppMethod.holding("Lqe/a$a;-><init>()V", "origin", "enablejsapi", "iv_load_policy");

    // Show images in comments.

    private static final String COMMENT = RIF + "things/objects/CommentThing;";
    private static final String BIND_COMMENT = "(Ln2/m;" + COMMENT + "Landroidx/fragment/app/Fragment;)V";
    private static final String GLIDE_TARGET = "Lcom/bumptech/glide/request/target/i;";

    /**
     * Fill a comment's row in a list (a thread, or a profile's comments) and its card in a list of cards. Each sets the
     * body last: the text rif made of its HTML or, until that is ready, {@link #COMMENT_BODY}. The literals beside them
     * are the marks of an edited comment and of an award given more than once.
     */
    public static final List<AppMethod> BIND_COMMENTS = Collections.unmodifiableList(Arrays.asList(
            AppMethod.beside("Ln2/o;->h" + BIND_COMMENT, "*", "x"), AppMethod.beside("Ln2/c;->e" + BIND_COMMENT, "*", "x")));

    /** A comment's body as markdown. Both methods above read it right before they set the row's text. */
    public static final AppMethod COMMENT_BODY = AppMethod.kept(COMMENT + "->getBody()" + STRING);

    /** Whether "Show thumbnails" allows images now: always, on Wi-Fi or never. */
    public static final AppMethod SHOWS_THUMBNAILS =
            AppMethod.beside("Lo5/l;->c(Landroid/content/Context;)Z", "connectivity");

    /**
     * What CommentImage calls of Glide through compile-only stubs: {@code Glide.with}, {@code RequestManager.load} and
     * {@code clear}, {@code BaseRequestOptions.optionalCenterInside}, {@code RequestBuilder.into} and
     * {@code SizeReadyCallback.onSizeReady}.
     */
    public static final List<AppMethod> GLIDE = Collections.unmodifiableList(Arrays.asList(
            AppMethod.beside("Lcom/bumptech/glide/c;->t(Landroid/content/Context;)Lcom/bumptech/glide/n;", "Cannot register already registered manager"),
            AppMethod.beside("Lcom/bumptech/glide/n;->k(" + STRING + ")Lcom/bumptech/glide/m;", "{tracker=", ", treeNode="),
            AppMethod.beside("Lcom/bumptech/glide/n;->e(" + GLIDE_TARGET + ")V", "{tracker=", ", treeNode="),
            AppMethod.beside("Lr6/a;->Q()Lr6/a;", "You cannot modify locked T, consider clone()"),
            AppMethod.beside("Lcom/bumptech/glide/m;->r0(" + GLIDE_TARGET + ")" + GLIDE_TARGET, "You must call #load() before calling #into()"),
            AppMethod.unproven("Lcom/bumptech/glide/request/target/h;->d(II)V")));

    private static AppMethod pro(String smali) {
        return AppMethod.holding(smali, PAID_PACKAGE);
    }

    private static AppMethod settings(String smali) {
        return AppMethod.holding(RIF + "settings/" + smali, "ADS_ENABLED");
    }
}
