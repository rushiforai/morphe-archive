package app.hushmessenger.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The window a shared video link plays in, over the chat it was tapped in (#188).
 *
 * <p>Nothing is scraped or downloaded. The frame loads the platform's own embed page, the one those sites publish for
 * anyone to put on a page, and the platform does the playing. A Facebook share link's page is read once first, without
 * cookies, for the address of the video it stands for (#330). YouTube's embed answers to the messages its frame
 * already listens for, so there the play, pause, replay and title come from the video itself and Hush draws the
 * buttons. The other three embeds carry their own buttons inside the frame, with the title line, the full-screen
 * button and the open-in-the-app button around them.
 *
 * <p>Android keeps one cookie jar and one page storage for every web page in Messenger, Messenger's own included, so
 * the window never empties them. The frame refuses third-party cookies, and has files, content and location all
 * turned off. Page storage is on, since TikTok's embed shows only "Server error" without it (#246). When the window
 * closes it ends the cookies the frame added, the ones its sites didn't have before it loaded, and deletes YouTube's
 * and TikTok's page storage. Cookies the sites already had stay, Messenger's sign-ins among them, and so does what
 * Facebook's and Instagram's sites store, which Messenger's own pages use. The privacy host is
 * tried first, and the ordinary one only if that fails to load, which happens on a phone or a router that blocks the
 * privacy host by name. If the second try fails too the window closes and the link goes on to the app it belongs to,
 * so a tap is never swallowed by a frame that stayed blank. Only the page itself failing counts: an embed fetches a
 * lot for itself, and some of that failing is ordinary.
 */
final class LinkPlayerSheet {
    /** How long the buttons stay up after a tap while the video is playing. */
    static final long FADE_MS = 2000;
    /** How often the frame is asked where the video is up to. */
    static final long POLL_MS = 500;
    /** How long a framed embed gets to start before the window reads how its video is doing, for a problem report. */
    static final long CHECK_MS = 8000;
    /** How often a framed embed is asked, until then, whether its page came up with no video in it (#269). */
    static final long WATCH_MS = 1000;
    private static final int MAX_CHECK_CHARS = 80;
    /** The last such reading, "Facebook: 400x225, 3 s in, ready 4, 80 frames, 0 dropped", or empty. */
    private static volatile String lastCheck = "";
    static final int FADE_ANIMATION_MS = 220;

    /** YouTube's own player states. Anything else means it isn't playing and isn't finished. */
    static final int ENDED = 0;
    static final int PLAYING = 1;
    static final int PAUSED = 2;

    /** The window that's up, so a second tap replaces it instead of stacking another one on top. Tests read it. */
    static volatile LinkPlayerSheet showing;

    /**
     * The browser's cookie jar and page storage, which Messenger's own web pages share with the frame. Tests swap it,
     * since Robolectric's jar keeps a cookie that's set already expired, where the browser's deletes it.
     */
    interface Jar {
        /** The names of the cookies a page on [site] would be sent now. */
        java.util.Set<String> cookieNames(String site);
        /** Ends the cookie [name] on [site], whether it was set for that host alone or for its whole domain. */
        void expire(String site, String name);
        /** Deletes what pages on [site] keep in page storage. */
        void deleteStorage(String site);
    }

    static volatile Jar jar = new BrowserJar();
    /**
     * Each site the frame loaded from, with the names of the cookies it had just before the first load there. Closing
     * the window takes back only the others.
     */
    private final java.util.Map<String, java.util.Set<String>> cookiesBefore = new java.util.LinkedHashMap<>();

    /** Makes the frame. Tests hand in one that counts what it's asked. */
    interface Frames {
        WebView make(Context context);
    }

    static volatile Frames frames = WebView::new;

    /** Reads which video a Facebook share link stands for (#330). Tests swap it, since there's no network under them. */
    interface Lookup {
        String address(Uri share, String agent);
    }

    static volatile Lookup lookup = FacebookShare::address;

    /** Where that reading runs, off the main thread since it waits on the network. Tests run it in place. */
    static volatile java.util.concurrent.Executor lookups = work -> new Thread(work, "HushMessenger link lookup").start();

    private final Context context;
    private final Uri link;
    /** What the frame shows, which a Facebook share link swaps for its video's own once that's been read (#330). */
    private LinkPlayer.Embed embed;
    private final SettingsText text;
    private final Handler handler = new Handler(Looper.getMainLooper());

    Dialog dialog;
    WebView frame;
    TextView title;
    View root;
    View buttons;
    ImageView centre;
    FrameLayout stage;
    /** Whether a fade is waiting to run. Tracked here rather than asked of the handler, which only answers from API 29. */
    boolean fadeWaiting;
    /** The window's tree the asking waits on while the frame is out of sight, or null while it asks. */
    private android.view.ViewTreeObserver pollParkedOn;
    private final android.view.ViewTreeObserver.OnPreDrawListener pollAgain = this::pollWhenSeen;

    /** How many times a page has been put in the frame, which stays at one across a full-screen round trip. */
    int loads;
    /** How many times the framed embed has been asked whether it has a video, since the page went in. */
    int watches;
    int state = -1;
    String videoTitle = "";
    boolean fullScreen;
    boolean onFallback;
    boolean closed;

    private LinkPlayerSheet(Context context, Uri link, LinkPlayer.Embed embed) {
        this.context = context;
        this.link = link;
        this.embed = embed;
        this.text = new SettingsText(context);
    }

    /**
     * Puts the player up over [context]. Answers no when it can't, which is the answer that leaves the tap to
     * Messenger: off the main thread, with no screen to hang a window on, or when the window itself refuses to show.
     */
    static boolean show(Context context, Uri link, LinkPlayer.Embed embed) {
        if (context == null || link == null || embed == null) return false;
        if (Looper.myLooper() != Looper.getMainLooper()) return false;
        Activity activity = ChatJump.activity(context);
        if (activity != null && (activity.isFinishing() || activity.isDestroyed())) return false;
        LinkPlayerSheet open = showing;
        if (open != null) open.close();
        LinkPlayerSheet sheet = new LinkPlayerSheet(context, link, embed);
        if (!sheet.open()) return false;
        showing = sheet;
        return true;
    }

    private boolean open() {
        try {
            Dialog built = new Dialog(context, MaterialYouTheme.chatDialogTheme());
            built.setContentView(card());
            built.setOnDismissListener(gone -> release());
            built.setOnKeyListener((shown, code, event) -> {
                if (code != android.view.KeyEvent.KEYCODE_BACK || event.getAction() != android.view.KeyEvent.ACTION_UP) return false;
                if (fullScreen) {
                    setFullScreen(false);
                    return true;
                }
                return false;
            });
            dialog = built;
            Window window = built.getWindow();
            if (window != null) window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
            ChatJump.showOverChat(built, context);
            if (!built.isShowing()) {
                built.dismiss();
                return false;
            }
            if (embed.lookup) lookUp();
            else load(embed.page);
            poll();
            showButtons();
            return true;
        } catch (RuntimeException | LinkageError error) {
            Settings.hookFailed(LinkPlayer.KEY, "Can't open the video link player", error);
            release();
            return false;
        }
    }

    // ---- the window's own views, built in code since the extension adds no Android resources ----

    private float density() {
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        return metrics.density <= 0 ? 1f : metrics.density;
    }

    private int dp(int value) {
        return Math.round(value * density());
    }

    private View card() {
        LinearLayout root = new LinearLayout(context);
        this.root = root;
        // Its buttons sit in a sheet over Messenger, so Invisible buttons lists them with HushMessenger's own (#191).
        InvisibleButtons.ownView(root);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));

        title = new TextView(context);
        title.setMaxLines(1);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setTextSize(15);
        title.setTextColor(MaterialYouTheme.chatIsLight() ? 0xFF1C1E21 : 0xFFE4E6EB);
        title.setText(embed.platform);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        stage = new FrameLayout(context);
        stage.setBackgroundColor(Color.BLACK);
        stage.setOnClickListener(tap -> showButtons());
        LinearLayout.LayoutParams stageParams = new LinearLayout.LayoutParams(-1, -2);
        stageParams.topMargin = dp(10);
        root.addView(stage, stageParams);

        frame = buildFrame();
        stage.addView(frame, new FrameLayout.LayoutParams(-1, -1));
        buttons = buildButtons();
        stage.addView(buttons, new FrameLayout.LayoutParams(-1, -1));
        return root;
    }

    /** The frame is sized to the shape the platform shows a video in, so nothing is letterboxed into a strip. */
    private void sizeStage() {
        if (stage == null) return;
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        ViewGroup.LayoutParams params = stage.getLayoutParams();
        if (fullScreen) {
            params.height = metrics.heightPixels;
        } else {
            int width = metrics.widthPixels - dp(32);
            boolean tall = LinkPlayer.TIKTOK.equals(embed.platform) || LinkPlayer.INSTAGRAM.equals(embed.platform);
            params.height = tall ? Math.min(Math.round(width * 16f / 9f), Math.round(metrics.heightPixels * 0.7f))
                : Math.round(width * 9f / 16f);
        }
        stage.setLayoutParams(params);
    }

    @SuppressWarnings("deprecation")
    private WebView buildFrame() {
        WebView web = frames.make(context);
        web.setBackgroundColor(Color.BLACK);
        // The frame takes every touch once Hush's buttons have faded, so the frame is where a tap brings them back
        // (#246). YouTube plays only through those buttons, so a tap there is only that. The other three embeds keep
        // their own buttons inside the frame, so the touch goes on to them as well.
        web.setOnTouchListener((touched, event) -> {
            if (event.getActionMasked() == android.view.MotionEvent.ACTION_UP) showButtons();
            return embed.ownControls;
        });
        WebSettings settings = web.getSettings();
        // The embeds are scripts, so this one has to be on. Their page storage is on too, since TikTok's won't start
        // without it, and closing deletes it on YouTube's and TikTok's sites. Everything else a script could keep or
        // reach is off.
        settings.setJavaScriptEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setGeolocationEnabled(false);
        settings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setSaveFormData(false);
        if (Build.VERSION.SDK_INT >= 29) settings.setForceDark(WebSettings.FORCE_DARK_ON);
        try {
            CookieManager.getInstance().setAcceptThirdPartyCookies(web, false);
        } catch (RuntimeException | LinkageError noBrowser) {
            // A phone with no usable WebView answers here, and the window closes itself on the load failure below.
            Settings.hookFailedPrivately(LinkPlayer.KEY, "No cookie jar for the video frame", noBrowser);
        }
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                // The player itself is frames within frames, so only a main-frame move away from the platform counts as
                // a tap. Everything the embed loads for itself is left alone, and a tap goes to the app it belongs to.
                if (request == null) return false;
                if (!request.isForMainFrame() || onEmbedHost(request.getUrl())) return false;
                android.util.Log.w("HushMessenger", LinkPlayer.KEY + ": the page moved to " + where(request.getUrl())
                    + ", so the link goes to the app");
                handOff(request.getUrl());
                return true;
            }

            @Override public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                // Called for everything the page fetches, so only the page itself failing closes the window.
                if (request == null || !isThePage(request.getUrl(), request.isForMainFrame())) return;
                android.util.Log.w("HushMessenger", LinkPlayer.KEY + ": " + where(request.getUrl()) + " didn't load ("
                    + (error == null ? "no reason given" : error.getErrorCode() + " " + error.getDescription()) + ")");
                loadFailed();
            }

            @Override public void onPageFinished(WebView view, String url) {
                // Instagram's embed shows the video's first picture and waits for a tap, and a tap there could open the
                // Instagram app instead (#330). Started from here, it plays in place the way the other three do.
                if (closed || url == null || !LinkPlayer.INSTAGRAM.equals(embed.platform)) return;
                if (onEmbedHost(Uri.parse(url))) view.evaluateJavascript(INSTAGRAM_PLAY, null);
            }
        });
        return web;
    }

    /**
     * Starts the Instagram embed's video once the page has built it, trying twice a second for ten seconds. A post
     * that's a photo has none, and this does nothing there. Sound follows the embed's own setting.
     */
    static final String INSTAGRAM_PLAY = "(function(){var n=0;function go(){var v=document.querySelector('video');"
        + "if(v){var p=v.play();if(p&&p.catch)p.catch(function(){});return;}if(++n<20)setTimeout(go,500);}go();})()";

    /** Whether [target] is the platform the window is showing, rather than somewhere a tap is taking the viewer. */
    boolean onEmbedHost(Uri target) {
        String host = LinkPlayer.host(target);
        return !host.isEmpty() && host.equals(LinkPlayer.host(Uri.parse(currentHost())));
    }

    /**
     * Whether a load that failed is the page the window is showing, rather than one of the scripts, pictures, logging
     * calls and stream pieces it fetches for itself (#246). That's the main frame, or for YouTube, Facebook and TikTok,
     * whose page is Hush's own wrapper, the embed frame the wrapper holds.
     */
    boolean isThePage(Uri target, boolean mainFrame) {
        if (mainFrame) return true;
        if (!embed.framed || target == null) return false;
        Uri page = Uri.parse(onFallback && embed.fallbackPage != null ? embed.fallbackPage : embed.page);
        return onEmbedHost(target) && TextUtils.equals(page.getPath(), target.getPath());
    }

    /** Only the kind of link and its site go in the log, since the rest of it is from a chat. */
    private static String where(Uri target) {
        if (target == null) return "a page";
        return target.getScheme() + "://" + LinkPlayer.host(target);
    }

    /** The host the frame is pointed at, which is the ordinary YouTube one once the privacy host has failed. */
    String currentHost() {
        return onFallback && embed.fallbackPage != null ? LinkPlayer.YOUTUBE_FALLBACK_HOST : embed.host;
    }

    private View buildButtons() {
        FrameLayout overlay = new FrameLayout(context);
        // Over YouTube the buttons take a tap anywhere on the video. Over the other three, only the buttons themselves
        // do, and the rest goes through to the embed's own play and sound buttons.
        if (embed.ownControls) overlay.setOnClickListener(tap -> showButtons());

        if (embed.ownControls) {
            centre = new ImageView(context);
            centre.setImageDrawable(new PlayerIcon(PlayerIcon.PLAY));
            centre.setBackground(pill());
            int pad = dp(14);
            centre.setPadding(pad, pad, pad, pad);
            centre.setContentDescription(text.get("link_player_play"));
            centre.setOnClickListener(tap -> toggle());
            FrameLayout.LayoutParams centreParams = new FrameLayout.LayoutParams(dp(64), dp(64), Gravity.CENTER);
            overlay.addView(centre, centreParams);
        }

        TextView open = new TextView(context);
        open.setText(text.get("link_player_open", embed.platform));
        open.setTextColor(Color.WHITE);
        open.setTextSize(13);
        open.setBackground(pill());
        open.setCompoundDrawablePadding(dp(6));
        Drawable opening = SettingsIcons.icon(context, SettingsIcons.OPENING, Color.WHITE);
        opening.setBounds(0, 0, dp(16), dp(16));
        open.setCompoundDrawables(opening, null, null, null);
        open.setPadding(dp(12), dp(8), dp(12), dp(8));
        open.setOnClickListener(tap -> handOff(link));
        FrameLayout.LayoutParams openParams = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
        openParams.leftMargin = dp(10);
        openParams.bottomMargin = dp(10);
        overlay.addView(open, openParams);

        ImageView expand = new ImageView(context);
        expand.setImageDrawable(new PlayerIcon(PlayerIcon.FULL_SCREEN));
        expand.setBackground(pill());
        int pad = dp(9);
        expand.setPadding(pad, pad, pad, pad);
        expand.setContentDescription(text.get("link_player_full_screen"));
        expand.setOnClickListener(tap -> setFullScreen(!fullScreen));
        FrameLayout.LayoutParams expandParams = new FrameLayout.LayoutParams(dp(38), dp(38), Gravity.BOTTOM | Gravity.END);
        expandParams.rightMargin = dp(10);
        expandParams.bottomMargin = dp(10);
        overlay.addView(expand, expandParams);
        return overlay;
    }

    private Drawable pill() {
        GradientDrawable pill = new GradientDrawable();
        pill.setShape(GradientDrawable.RECTANGLE);
        pill.setCornerRadius(dp(20));
        pill.setColor(0x99000000);
        return pill;
    }

    // ---- what the frame is asked to do ----

    private void load(String page) {
        if (frame == null) return;
        noteCookies(currentHost());
        loads++;
        sizeStage();
        if (embed.ownControls) frame.loadDataWithBaseURL(currentHost(), youtubeDocument(page), "text/html", "utf-8", null);
        else if (embed.framed) {
            String document = LinkPlayer.TIKTOK.equals(embed.platform) ? tiktokDocument(page) : frameDocument(page);
            frame.loadDataWithBaseURL(currentHost(), document, "text/html", "utf-8", null);
            watches = 0;
            handler.postDelayed(this::watchFrame, WATCH_MS);
            handler.postDelayed(this::checkVideo, CHECK_MS);
        } else frame.loadUrl(page);
    }

    /**
     * A Facebook share link names its video only on its own page (#330), so that page is read once, off the main
     * thread, with the frame's own browser name and no cookies (FacebookShare). The window is up meanwhile, with its
     * buttons, so Open in Facebook works from the start.
     */
    private void lookUp() {
        sizeStage();
        String agent = null;
        try {
            if (frame != null) agent = frame.getSettings().getUserAgentString();
        } catch (RuntimeException | LinkageError noBrowser) {
            // Read without the browser's name, Facebook answers with its error page and the link goes to the app.
        }
        Uri share = link;
        String browser = agent;
        Lookup reader = lookup;
        lookups.execute(() -> {
            String address = null;
            try {
                address = reader.address(share, browser);
            } catch (RuntimeException | LinkageError failed) {
                android.util.Log.w("HushMessenger", LinkPlayer.KEY + ": couldn't read the Facebook share link ("
                    + failed.getClass().getSimpleName() + ")");
            }
            String found = address;
            handler.post(() -> looked(found));
        });
    }

    /**
     * What the share link's page named. A video goes in the frame. Anything else, a post, a photo or a code Facebook
     * no longer knows, goes on to the Facebook app the way a frame with no video does.
     */
    void looked(String address) {
        if (closed) return;
        LinkPlayer.Embed video = LinkPlayer.facebookVideo(address);
        if (video == null) {
            android.util.Log.w("HushMessenger", LinkPlayer.KEY
                + ": Facebook's share link didn't say which video it is, so the link goes to the app");
            handOff(link);
            return;
        }
        embed = video;
        load(embed.page);
    }

    /**
     * Asks the framed embed whether its page came up with no video in it (#269). Facebook answers a video it won't show
     * in a frame, one shared with friends only, taken down or kept off other sites, with a "Video Unavailable" page and
     * no player at all, so the link goes on to the Facebook app, where the viewer's own account can open it. TikTok's
     * player says so in a message instead (#330), and its link goes on to the TikTok app the same way.
     */
    private void watchFrame() {
        if (closed || frame == null) return;
        watches++;
        frame.evaluateJavascript("hushGone()", this::onFrameAnswer);
    }

    /** The frame's answer: "true" once its page has loaded with no video, "false" once it has one, null before that. */
    void onFrameAnswer(String answer) {
        if (closed) return;
        if ("true".equals(answer)) {
            android.util.Log.w("HushMessenger", LinkPlayer.KEY + ": " + embed.platform
                + "'s frame has no video to play, so the link goes to the app");
            handOff(link);
        } else if (!"false".equals(answer) && watches * WATCH_MS < CHECK_MS) {
            handler.postDelayed(this::watchFrame, WATCH_MS);
        }
    }

    /**
     * Reads how the framed embed's video is doing. Facebook's played with sound over a black box on a phone it showed a
     * picture on here (#246), so the next report says whether its frames were decoded and not drawn, or never decoded.
     */
    private void checkVideo() {
        if (closed || frame == null) return;
        frame.evaluateJavascript("hushVideo()", this::onVideoCheck);
    }

    /** Keeps the reading with only letters, digits, spaces, commas and dots, since the page wrote it. */
    void onVideoCheck(String reading) {
        String seen = reading == null ? "" : reading.replaceAll("[^0-9A-Za-z ,.]", "").trim();
        if (seen.isEmpty() || seen.equals("null")) return;
        String line = embed.platform + ": " + seen;
        lastCheck = line.length() > MAX_CHECK_CHARS ? line.substring(0, MAX_CHECK_CHARS) : line;
    }

    /** The last reading of a framed embed's video for a problem report, or empty when none was read. */
    static String reportLine() {
        return lastCheck;
    }

    static void forgetCheck() {
        lastCheck = "";
    }

    /**
     * A black page of Hush's own holding [page] in a frame the full size of the player. The address carries the shared
     * link, whose quote marks Uri.encode leaves alone, so it goes in escaped. The page shares the embed's site, so its
     * script can reach into the frame.
     *
     * <p>hushFit (#246): Facebook's plugin sizes the box its video sits in from the video's shape (a padding-bottom of
     * width times height over width) and pins it to the top of the frame, so a box shorter than the player left a grey
     * strip under it and the picture sat high, and a taller one was cut off. The video fills that box and letterboxes
     * itself, so making the box exactly as tall as the frame centers the picture in the whole player. It's checked on
     * load and every half second, since the plugin builds its box late and may build it again.
     *
     * <p>hushVideo reads the frame's video: its size, how far in it is, and how many of its frames were drawn or dropped.
     *
     * <p>hushGone (#269) says whether the frame's page loaded with no video in it. Facebook writes its player into the
     * page it serves, so once that page has loaded, no video means it put up "Video Unavailable" instead.
     */
    static String frameDocument(String page) {
        return "<!doctype html><html><head><meta charset='utf-8'>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<style>html,body{margin:0;padding:0;background:#000;height:100%;overflow:hidden}"
            + "iframe{border:0;width:100%;height:100%;display:block}</style></head><body>"
            + "<iframe id='f' allow='autoplay; encrypted-media; picture-in-picture' allowfullscreen src='"
            + TextUtils.htmlEncode(page) + "'></iframe>"
            + "<script>function hushFit(){try{var d=document.getElementById('f').contentDocument,"
            + "v=d&&d.querySelector('video');if(!v)return;var w=d.defaultView,h=d.documentElement.clientHeight;"
            + "for(var e=v.parentElement;e&&e!==d.body;e=e.parentElement){var fit=e.hasAttribute('data-hush-fit');"
            + "if(!fit&&!(parseFloat(w.getComputedStyle(e).paddingBottom)>0))continue;"
            + "if((fit||Math.abs(e.getBoundingClientRect().height-h)>1)&&e.style.getPropertyValue('height')!=='100vh'){"
            + "e.setAttribute('data-hush-fit','');e.style.setProperty('padding-bottom','0','important');"
            + "e.style.setProperty('height','100vh','important');}return;}}catch(x){}}"
            + "document.getElementById('f').addEventListener('load',hushFit);setInterval(hushFit,500);"
            + "var hushLoaded=false;document.getElementById('f').addEventListener('load',function(){hushLoaded=true;});"
            + "function hushGone(){try{if(!hushLoaded)return null;var d=document.getElementById('f').contentDocument;"
            + "return d?!d.querySelector('video'):null;}catch(x){return null;}}"
            + "function hushVideo(){try{var d=document.getElementById('f').contentDocument,"
            + "v=d&&d.querySelector('video');if(!v)return 'no video';"
            + "var q=v.getVideoPlaybackQuality?v.getVideoPlaybackQuality():null;"
            + "return v.videoWidth+'x'+v.videoHeight+', '+Math.round(v.currentTime)+' s in, ready '+v.readyState"
            + "+(q?', '+q.totalVideoFrames+' frames, '+q.droppedVideoFrames+' dropped':'');"
            + "}catch(e){return 'not readable';}}</script></body></html>";
    }

    /**
     * TikTok's player in a frame on a page of Hush's own (#330). The player tells the page around it how it's doing
     * with messages marked x-tiktok-player, and only messages from TikTok's own site are read. One saying it can't play
     * the video (TikTok keeps some videos off other sites, and some are gone) makes hushGone answer yes, so the link
     * goes on to the TikTok app rather than leaving a dark frame or a "Watch on TikTok" card up. hushVideo gives the
     * player's last state and error for a problem report. TikTok builds its video late, so a page with no video in it
     * yet says nothing here.
     */
    static String tiktokDocument(String page) {
        return "<!doctype html><html><head><meta charset='utf-8'>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<style>html,body{margin:0;padding:0;background:#000;height:100%;overflow:hidden}"
            + "iframe{border:0;width:100%;height:100%;display:block}</style></head><body>"
            + "<iframe id='f' allow='autoplay; encrypted-media; fullscreen' allowfullscreen src='"
            + TextUtils.htmlEncode(page) + "'></iframe>"
            + "<script>var hushState='none',hushError=0;"
            + "window.addEventListener('message',function(e){try{if(e.origin!=='https://www.tiktok.com')return;"
            + "var d=typeof e.data==='string'?JSON.parse(e.data):e.data;if(!d||d['x-tiktok-player']!==true)return;"
            + "if(d.type==='onPlayerError'){hushError=(d.value&&d.value.errorCode)||1;}"
            + "else if(d.type==='onStateChange'){hushState=d.value;}}catch(x){}});"
            + "function hushGone(){return hushError?true:null;}"
            + "function hushVideo(){return 'state '+hushState+(hushError?', error '+hushError:'');}"
            + "</script></body></html>";
    }

    /**
     * The YouTube frame, wrapped in a page of Hush's own. The wrapper talks to the frame with the messages YouTube's
     * embed already listens for when enablejsapi is set, so no script of YouTube's is loaded to drive it and no Java
     * object is handed to the page. The player's state and the video's title come back the same way. Messages go only to
     * the YouTube site the frame is on, and only that site's frame is heard. The address goes in escaped, as in
     * frameDocument.
     */
    static String youtubeDocument(String page) {
        return "<!doctype html><html><head><meta charset='utf-8'>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<style>html,body{margin:0;padding:0;background:#000;height:100%;overflow:hidden}"
            + "iframe{border:0;width:100%;height:100%;display:block}</style></head><body>"
            + "<iframe id='f' allow='autoplay; encrypted-media' allowfullscreen src='" + TextUtils.htmlEncode(page) + "'></iframe>"
            + "<script>var f=document.getElementById('f'),o='" + youtubeOrigin(page) + "',st=-1,ttl='';"
            + "function send(n,a){try{f.contentWindow.postMessage(JSON.stringify({event:'command',func:n,args:a||[]}),o);}catch(e){}}"
            + "window.addEventListener('message',function(e){try{if(e.origin!==o||e.source!==f.contentWindow)return;var d=JSON.parse(e.data);"
            + "if(d.event==='onStateChange'){st=d.info;}"
            + "else if(d.event==='infoDelivery'&&d.info){"
            + "if(typeof d.info.playerState==='number'){st=d.info.playerState;}"
            + "if(d.info.videoData&&d.info.videoData.title){ttl=d.info.videoData.title;}}}catch(x){}});"
            + "f.addEventListener('load',function(){try{f.contentWindow.postMessage(JSON.stringify({event:'listening'}),o);}catch(e){}});"
            + "function hushPlay(){send('playVideo');}function hushPause(){send('pauseVideo');}"
            + "function hushReplay(){send('seekTo',[0,true]);send('playVideo');}"
            + "function hushStatus(){return st+'\\u0001'+ttl;}</script></body></html>";
    }

    /** The YouTube site [page] is on: the ordinary one for the second try, the privacy host otherwise. */
    static String youtubeOrigin(String page) {
        return page != null && page.startsWith(LinkPlayer.YOUTUBE_FALLBACK_HOST + "/") ? LinkPlayer.YOUTUBE_FALLBACK_HOST
            : LinkPlayer.YOUTUBE_HOST;
    }

    private void poll() {
        if (closed || frame == null || !embed.ownControls) return;
        if (frame.isAttachedToWindow() && frame.getWindowVisibility() != View.VISIBLE) {
            // The window went out of sight with Messenger behind other apps: no asking until it draws again (#320).
            if (pollParkedOn == null) {
                pollParkedOn = frame.getViewTreeObserver();
                pollParkedOn.addOnPreDrawListener(pollAgain);
            }
            return;
        }
        frame.evaluateJavascript("hushStatus()", this::onStatus);
        handler.postDelayed(this::poll, POLL_MS);
    }

    /** Each frame the window draws while the asking waits: it starts again once the frame can be seen. */
    private boolean pollWhenSeen() {
        android.view.ViewTreeObserver parked = pollParkedOn;
        if (parked == null || closed || frame == null) return true;
        if (frame.getWindowVisibility() == View.VISIBLE) {
            pollParkedOn = null;
            if (parked.isAlive()) parked.removeOnPreDrawListener(pollAgain);
            poll();
        }
        return true;
    }

    /** The frame's answer: the player's state and the video's title, as the wrapper packs them. */
    void onStatus(String answer) {
        if (answer == null) return;
        String unquoted = answer;
        if (unquoted.length() >= 2 && unquoted.startsWith("\"") && unquoted.endsWith("\"")) {
            unquoted = unquoted.substring(1, unquoted.length() - 1).replace("\\\"", "\"").replace("\\\\", "\\");
        }
        if ("null".equals(unquoted)) return;
        // The frame packs the two answers with a character no title holds. It arrives as its JSON escape.
        unquoted = unquoted.replace("\\u0001", "\u0001");
        int split = unquoted.indexOf('\u0001');
        String reported = split < 0 ? unquoted : unquoted.substring(0, split);
        String name = split < 0 ? "" : unquoted.substring(split + 1);
        int was = state;
        try {
            state = Integer.parseInt(reported.trim());
        } catch (NumberFormatException notAState) {
            return;
        }
        if (!name.isEmpty() && !name.equals(videoTitle)) {
            videoTitle = name;
            if (title != null) title.setText(name);
        }
        if (state != was) onStateChanged();
    }

    private void onStateChanged() {
        if (centre != null) {
            centre.setImageDrawable(new PlayerIcon(state == ENDED ? PlayerIcon.REPLAY
                : state == PLAYING ? PlayerIcon.PAUSE : PlayerIcon.PLAY));
            centre.setContentDescription(text.get(state == ENDED ? "link_player_replay"
                : state == PLAYING ? "link_player_pause" : "link_player_play"));
        }
        // Paused or finished, the buttons are what the screen is for, so they stay up until it plays again.
        if (state == PLAYING) showButtons();
        else keepButtons();
    }

    private void toggle() {
        if (frame == null) return;
        if (state == ENDED) frame.evaluateJavascript("hushReplay()", null);
        else if (state == PLAYING) frame.evaluateJavascript("hushPause()", null);
        else frame.evaluateJavascript("hushPlay()", null);
        showButtons();
    }

    // ---- the buttons coming and going ----

    /** Brings the buttons back and starts the fade again, unless the video is paused or finished. */
    void showButtons() {
        if (buttons == null) return;
        handler.removeCallbacks(this.fade);
        // A fade already under way would carry on over the alpha set here and hide the buttons again (#246).
        buttons.animate().cancel();
        fadeWaiting = false;
        buttons.setAlpha(1f);
        buttons.setVisibility(View.VISIBLE);
        if (!embed.ownControls || state == PLAYING) {
            handler.postDelayed(this.fade, FADE_MS);
            fadeWaiting = true;
        }
    }

    /** Leaves the buttons up with no fade waiting, for when the video isn't playing. */
    private void keepButtons() {
        if (buttons == null) return;
        handler.removeCallbacks(this.fade);
        buttons.animate().cancel();
        fadeWaiting = false;
        buttons.setAlpha(1f);
        buttons.setVisibility(View.VISIBLE);
    }

    final Runnable fade = new Runnable() {
        @Override public void run() {
            fadeWaiting = false;
            if (closed || buttons == null) return;
            buttons.animate().alpha(0f).setDuration(FADE_ANIMATION_MS)
                .withEndAction(() -> {
                    if (!closed && buttons != null && buttons.getAlpha() == 0f) buttons.setVisibility(View.INVISIBLE);
                });
        }
    };

    // ---- full screen ----

    /**
     * Full screen fills the window and takes the system bars away. The frame itself is never rebuilt, so the video
     * carries on from where it was rather than starting again.
     */
    void setFullScreen(boolean on) {
        if (fullScreen == on || dialog == null) return;
        fullScreen = on;
        sizeStage();
        if (title != null) title.setVisibility(on ? View.GONE : View.VISIBLE);
        int pad = on ? 0 : dp(16);
        if (root != null) root.setPadding(pad, pad, pad, pad);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                on ? WindowManager.LayoutParams.MATCH_PARENT : WindowManager.LayoutParams.WRAP_CONTENT);
            systemBars(window, on);
        }
        showButtons();
    }

    @SuppressWarnings("deprecation")
    private void systemBars(Window window, boolean hidden) {
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsetsController bars = window.getInsetsController();
                if (bars == null) return;
                if (hidden) bars.hide(android.view.WindowInsets.Type.systemBars());
                else bars.show(android.view.WindowInsets.Type.systemBars());
            } else {
                View decor = window.getDecorView();
                decor.setSystemUiVisibility(hidden
                    ? View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE
                    : 0);
            }
        } catch (RuntimeException | LinkageError error) {
            // A window that won't hide its bars is still a window the video plays in.
            Settings.hookFailedPrivately(LinkPlayer.KEY, "Can't hide the bars for the video", error);
        }
    }

    // ---- leaving ----

    /**
     * The privacy host failed, so the ordinary one gets one try. A second failure means the frame isn't going to show
     * anything, and the link goes on to the app it belongs to rather than leaving an empty window up.
     */
    void loadFailed() {
        if (closed) return;
        if (!onFallback && embed.fallbackPage != null) {
            onFallback = true;
            load(embed.fallbackPage);
            return;
        }
        handOff(link);
    }

    /**
     * Closes the player and opens [target] in its site's app when the phone has it, or the way the chat would have.
     * Only a web address leaves the window, and only to screens that take links from a browser. Anything else a page
     * asks for (intent:, javascript:, file:, content:, data: or an app's own scheme) is refused, and the video plays on.
     */
    void handOff(Uri target) {
        Uri opening = target == null ? link : target;
        if (!LinkPlayer.web(opening)) {
            String scheme = opening == null ? null : opening.getScheme();
            if (scheme != null && scheme.length() > 20) scheme = scheme.substring(0, 20);
            android.util.Log.w("HushMessenger", LinkPlayer.KEY + ": the page asked to open a " + scheme + " address, which stays shut");
            return;
        }
        close();
        Intent open = new Intent(Intent.ACTION_VIEW, opening).addCategory(Intent.CATEGORY_BROWSABLE);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Intent inApp = LinkPlayer.inApp(context.getPackageManager(), open);
        if (inApp != null) {
            try {
                context.startActivity(inApp);
                return;
            } catch (android.content.ActivityNotFoundException | SecurityException refused) {
                android.util.Log.w("HushMessenger", LinkPlayer.KEY + ": " + inApp.getPackage()
                    + " didn't take the link, so it goes to whatever the phone picks");
            }
        }
        try {
            context.startActivity(open);
        } catch (RuntimeException noApp) {
            Settings.hookFailedPrivately(LinkPlayer.KEY, "Nothing on the phone opens that link", noApp);
        }
    }

    void close() {
        // The dialog's own dismiss listener arrives on a posted message, so the teardown runs here rather than waiting
        // for it. release() only ever runs once, so the listener landing afterwards costs nothing.
        if (dialog != null && dialog.isShowing()) dialog.dismiss();
        release();
    }

    /** Everything the window held, let go of once: the frame, its jar, the timers and the record of being up. */
    void release() {
        if (closed) return;
        closed = true;
        fadeWaiting = false;
        handler.removeCallbacksAndMessages(null);
        android.view.ViewTreeObserver parked = pollParkedOn;
        pollParkedOn = null;
        if (parked != null && parked.isAlive()) parked.removeOnPreDrawListener(pollAgain);
        if (frame != null) {
            try {
                frame.stopLoading();
                frame.loadUrl("about:blank");
                frame.clearHistory();
                frame.clearCache(true);
                ViewGroup parent = (ViewGroup) frame.getParent();
                if (parent != null) parent.removeView(frame);
                frame.destroy();
            } catch (RuntimeException | LinkageError error) {
                Settings.hookFailedPrivately(LinkPlayer.KEY, "Can't tear down the video frame", error);
            }
            frame = null;
        }
        takeBackCookies();
        if (showing == this) showing = null;
    }

    /** Facebook's and Instagram's sites, where Messenger's own pages keep what they store, so it stays. */
    static boolean metaSite(String site) {
        String host = site == null ? "" : LinkPlayer.host(Uri.parse(site));
        return host.equals("facebook.com") || host.equals("instagram.com");
    }

    /** Before the frame first loads from [site], the cookies it has, so closing takes back only those the frame adds. */
    private void noteCookies(String site) {
        if (site == null || cookiesBefore.containsKey(site)) return;
        try {
            cookiesBefore.put(site, jar.cookieNames(site));
        } catch (RuntimeException | LinkageError noBrowser) {
            // Unread, the site is left as it is when the window closes.
            Settings.hookFailedPrivately(LinkPlayer.KEY, "Can't read the video frame's cookies", noBrowser);
        }
    }

    /**
     * Ends the cookies the frame added on each noted site, and deletes the page storage of those that aren't Meta's.
     * Nothing else changes.
     */
    private void takeBackCookies() {
        Jar browser = jar;
        for (java.util.Map.Entry<String, java.util.Set<String>> site : cookiesBefore.entrySet()) {
            try {
                for (String name : browser.cookieNames(site.getKey())) {
                    if (!site.getValue().contains(name)) browser.expire(site.getKey(), name);
                }
                if (!metaSite(site.getKey())) browser.deleteStorage(site.getKey());
            } catch (RuntimeException | LinkageError noBrowser) {
                Settings.hookFailedPrivately(LinkPlayer.KEY, "Can't take back the video frame's cookies", noBrowser);
            }
        }
        cookiesBefore.clear();
    }

    /** Android's own jar and page storage, which every web page in Messenger shares. */
    static final class BrowserJar implements Jar {
        /** An already expired cookie, which the browser takes as "delete the one with this name, domain and path". */
        static final String GONE = "=; Expires=Thu, 01 Jan 1970 00:00:00 GMT; Max-Age=0; Path=/; Secure";

        @Override public java.util.Set<String> cookieNames(String site) {
            java.util.Set<String> names = new java.util.LinkedHashSet<>();
            String cookies = CookieManager.getInstance().getCookie(site);
            if (cookies == null) return names;
            for (String pair : cookies.split(";")) {
                int equals = pair.indexOf('=');
                String name = equals < 0 ? "" : pair.substring(0, equals).trim();
                if (!name.isEmpty()) names.add(name);
            }
            return names;
        }

        @Override public void expire(String site, String name) {
            CookieManager browser = CookieManager.getInstance();
            browser.setCookie(site, name + GONE);
            // A cookie the site set for its whole domain is a different cookie to the browser, so it's ended too.
            String domain = LinkPlayer.host(Uri.parse(site));
            if (!domain.isEmpty()) browser.setCookie(site, name + GONE + "; Domain=" + domain);
            browser.flush();
        }

        @Override public void deleteStorage(String site) {
            WebStorage.getInstance().deleteOrigin(site);
        }
    }

    /** The player's own buttons, drawn rather than shipped, so they stay sharp at any size and add nothing to carry. */
    static final class PlayerIcon extends Drawable {
        static final int PLAY = 0;
        static final int PAUSE = 1;
        static final int REPLAY = 2;
        static final int FULL_SCREEN = 3;

        private final int shape;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        PlayerIcon(int shape) {
            this.shape = shape;
            paint.setColor(Color.WHITE);
        }

        @Override public void draw(Canvas canvas) {
            Rect at = getBounds();
            float w = at.width();
            float h = at.height();
            float cx = at.left + w / 2f;
            float cy = at.top + h / 2f;
            float stroke = Math.max(2f, Math.min(w, h) / 10f);
            switch (shape) {
                case PLAY: {
                    Path play = new Path();
                    play.moveTo(at.left + w * 0.3f, at.top + h * 0.2f);
                    play.lineTo(at.left + w * 0.82f, cy);
                    play.lineTo(at.left + w * 0.3f, at.top + h * 0.8f);
                    play.close();
                    paint.setStyle(Paint.Style.FILL);
                    canvas.drawPath(play, paint);
                    break;
                }
                case PAUSE: {
                    paint.setStyle(Paint.Style.FILL);
                    float bar = w * 0.17f;
                    canvas.drawRect(cx - bar * 1.6f, at.top + h * 0.2f, cx - bar * 0.4f, at.top + h * 0.8f, paint);
                    canvas.drawRect(cx + bar * 0.4f, at.top + h * 0.2f, cx + bar * 1.6f, at.top + h * 0.8f, paint);
                    break;
                }
                case REPLAY: {
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(stroke);
                    paint.setStrokeCap(Paint.Cap.ROUND);
                    float radius = Math.min(w, h) * 0.3f;
                    canvas.drawArc(cx - radius, cy - radius, cx + radius, cy + radius, 300f, 300f, false, paint);
                    Path head = new Path();
                    head.moveTo(cx + radius * 0.2f, cy - radius * 1.1f);
                    head.lineTo(cx + radius * 1.1f, cy - radius * 0.9f);
                    head.lineTo(cx + radius * 0.5f, cy - radius * 0.2f);
                    head.close();
                    paint.setStyle(Paint.Style.FILL);
                    canvas.drawPath(head, paint);
                    break;
                }
                default: {
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(stroke);
                    paint.setStrokeCap(Paint.Cap.ROUND);
                    float inset = Math.min(w, h) * 0.22f;
                    float arm = Math.min(w, h) * 0.2f;
                    float l = at.left + inset;
                    float t = at.top + inset;
                    float r = at.right - inset;
                    float b = at.bottom - inset;
                    canvas.drawLine(l, t, l + arm, t, paint);
                    canvas.drawLine(l, t, l, t + arm, paint);
                    canvas.drawLine(r, t, r - arm, t, paint);
                    canvas.drawLine(r, t, r, t + arm, paint);
                    canvas.drawLine(l, b, l + arm, b, paint);
                    canvas.drawLine(l, b, l, b - arm, paint);
                    canvas.drawLine(r, b, r - arm, b, paint);
                    canvas.drawLine(r, b, r, b - arm, paint);
                }
            }
        }

        @Override public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
