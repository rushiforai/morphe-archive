package app.southstar21.extension.youtubemusic.settings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.southstar21.extension.youtubemusic.askmusic.HideAskMusicPatch;
import app.southstar21.extension.youtubemusic.home.HomeBackgroundPatch;
import app.southstar21.extension.youtubemusic.home.HomeShelvesPatch;
import app.southstar21.extension.youtubemusic.library.LibraryTweaksPatch;
import app.southstar21.extension.youtubemusic.lists.ListCoverSizePatch;
import app.southstar21.extension.youtubemusic.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.youtubemusic.notification.NotificationTweaksPatch;
import app.southstar21.extension.youtubemusic.player.PlayerFade;
import app.southstar21.extension.youtubemusic.player.PlayerTweaksPatch;
import app.southstar21.extension.youtubemusic.playercolor.PlayerColorPatch;

/**
 * Every YouTube Music patch with settings, as the menu shows it: its name, icon, what it does and
 * its settings, each backed by the getter and setter in {@link Settings} the patch reads. The home
 * page lists the included ones in this order, search looks through their settings, and a patch's
 * page is built from its groups. A setting no plain row fits has its row in {@link CustomRows}.
 */
public final class Patches {
    private Patches() {
    }

    /** The key prefix of a Home shelf's switch, followed by the shelf's title. */
    static final String SHELF_KEY = "home_hidden_shelves:";

    // region Colors, one per patch

    private static final int PURPLE = 0xFF5E5CE6;
    private static final int GRAPHITE = 0xFF48484A;
    private static final int ORANGE = 0xFFFF9500;
    private static final int BLUE = 0xFF0095F6;
    private static final int RED = 0xFFFF3B30;
    private static final int GREEN = 0xFF34C759;
    private static final int TEAL = 0xFF30B0C7;
    private static final int PINK = 0xFFFF2D55;
    private static final int INDIGO = 0xFF5856D6;

    // endregion

    // region Putting changes into effect

    private static final Setting.Apply GLASS_MODE = LiquidGlassNavBarPatch::onGlassModeChanged;
    private static final Setting.Apply ASK_MUSIC = a -> HideAskMusicPatch.refresh();
    private static final Setting.Apply PLAYER_COLOR = a -> PlayerColorPatch.reapply();
    private static final Setting.Apply QUEUE_COLOR = a -> PlayerColorPatch.reapplyQueue();
    private static final Setting.Apply LYRICS_COLOR = a -> PlayerColorPatch.reapplyLyrics();
    private static final Setting.Apply ALL_COLORS = a -> {
        PlayerColorPatch.reapply();
        PlayerColorPatch.reapplyQueue();
        PlayerColorPatch.reapplyLyrics();
    };
    private static final Setting.Apply PLAYER = a -> PlayerTweaksPatch.refresh();
    /** The mini player's art: the Liquid Glass mini player has art of its own to redo too. */
    private static final Setting.Apply MINI_PLAYER = a -> {
        PlayerTweaksPatch.refresh();
        if (LiquidGlassNavBarPatch.isIncluded()) LiquidGlassNavBarPatch.onGlassModeChanged(a);
    };
    private static final Setting.Apply FADE = a -> PlayerFade.refresh();
    private static final Setting.Apply HOME_BACKGROUND = a -> HomeBackgroundPatch.refresh();
    private static final Setting.Apply SHELVES = a -> HomeShelvesPatch.refresh();
    private static final Setting.Apply MENU_BUTTON = SettingsButton::refresh;

    // endregion

    // region Liquid Glass

    static final String GLASS_TITLE = "Liquid Glass";
    static final String GLASS_DESCRIPTION = "iOS 26 style glass tab bar, mini player and player. "
            + "The mini player docks beside the tabs as round album art.";
    static final String GLASS_WHAT = "Turns YouTube Music's tab bar into a floating pill of glass, docks "
            + "the mini player beside it as round album art with a progress ring and a glass playback bar above, "
            + "and puts glass on the full player's buttons. Lightweight glass draws it all with one blur and "
            + "simple shading, so it runs smoothly on older or slower phones. Full Liquid Glass adds refraction "
            + "along every edge, a blurred band along the bottom of the screen and liquid buttons in the player "
            + "that swell and melt together under your finger.";
    static final String GLASS_WHY = "It's a look. It brings the iOS 26 Liquid Glass design to YouTube "
            + "Music on Android, and doesn't change how anything works.";
    static final String GLASS_STYLE_HELP = "Lightweight draws the glass with one blur and simple shading, so it "
            + "runs smoothly on any phone. Full Liquid Glass adds refraction along every edge, a blurred band "
            + "along the bottom of the screen and liquid buttons in the player, for newer, faster phones. "
            + "Changes apply right away.";

    static final ChoiceSetting GLASS_STYLE = new ChoiceSetting("liquid_glass_lightweight", "Glass style",
            "Lightweight runs smoothly on any phone.", new String[]{"Lightweight", "Full Liquid Glass"}, 0,
            () -> Settings.lightweightGlass() ? 0 : 1, v -> Settings.setLightweightGlass(v == 0))
            .help(GLASS_STYLE_HELP).then(GLASS_MODE).notCounted().row(CustomRows::glassStyle);

    // endregion

    // region Hide Ask Music

    static final String ASK_TITLE = "Hide Ask Music";
    static final String ASK_DESCRIPTION = "Removes the Ask Music AI button from the top bar, the player "
            + "and the search bar.";
    static final String ASK_WHAT = "Ask Music is YouTube Music's AI assistant, the sparkle button next to "
            + "the notifications bell, in the full player and in the search bar. With this on, those buttons "
            + "and the Ask Music banner are gone, and the rest of the bar closes the gap.";
    static final String ASK_WHY = "Fewer buttons, and no AI assistant one tap away if you don't use it.";
    static final String ASK_ENABLED_HELP = "On, the Ask Music buttons are hidden everywhere. Off, they "
            + "come back. Changes apply right away.";

    static final BooleanSetting HIDE_ASK_MUSIC = new BooleanSetting("hide_ask_music", ASK_TITLE,
            "The sparkle buttons and the banner.", true, Settings::hideAskMusic, Settings::setHideAskMusic)
            .help(ASK_ENABLED_HELP).then(ASK_MUSIC);

    // endregion

    // region Neutral player color

    static final String COLOR_TITLE = "Neutral player color";
    static final String COLOR_DESCRIPTION = "The full player's background stays one neutral color "
            + "instead of changing with each song's album art.";
    static final String COLOR_WHAT = "YouTube Music colors the full player's background from each song's "
            + "album art, so it changes with every song. With this on, it stays one neutral color instead: the "
            + "one YouTube Music shows between songs, black, dark grey, or a color of your own.";
    static final String COLOR_WHY = "A calmer player that looks the same for every song, without bright "
            + "or clashing colors behind the cover.";
    static final String COLOR_ENABLED_HELP = "On, the full player keeps one neutral color for every song. Off, "
            + "it takes on each song's album colors, as YouTube Music normally does. Changes apply right away, "
            + "even with the player open.";
    static final String BACKGROUND_HELP = "The color the full player keeps. YouTube Music is the color it "
            + "shows between songs, which comes from the app's theme: a dark grey, or the color a theme patch "
            + "gives it. Black is pure black, which looks best on OLED screens. Dark grey is a little lighter. "
            + "Custom is a color of your own, picked with its hue and shade.";
    static final String HUE_HELP = "Where the color sits around the color wheel: 0 is red, 120 green, 240 "
            + "blue, and back to red at 359. Every hue stays muted, so the player's white text and buttons stay "
            + "readable. The player changes as you let go of the slider.";
    static final String SHADE_HELP = "How light the color is, from almost black at 0 to a deep, still dark "
            + "tone at 100. It never gets bright, so the player's white text and buttons stay readable. The player "
            + "changes as you let go of the slider.";
    static final String QUEUE_HELP = "On, the Up next sheet (the queue you pull up over the player) keeps "
            + "the same neutral color. Off, it takes on each song's colors, as YouTube Music normally does. It "
            + "works on its own, even with the player's background left as it is.";
    static final String LYRICS_HELP = "On, the lyrics show on the same neutral color, without the song's "
            + "color and its blurred album art behind them. Off, they look as YouTube Music draws them. It works "
            + "on its own, even with the player's background left as it is.";

    static final BooleanSetting PLAYER_COLOR_ENABLED = new BooleanSetting("player_color_enabled", "Player background",
            "The full player behind the cover and the buttons.", false, Settings::playerColorEnabled, Settings::setPlayerColorEnabled)
            .help(COLOR_ENABLED_HELP).then(PLAYER_COLOR);
    static final BooleanSetting QUEUE_COLOR_SETTING = new BooleanSetting("player_color_queue", "Up next sheet",
            "The queue you pull up over the player.", false, Settings::queueColor, Settings::setQueueColor)
            .help(QUEUE_HELP).then(QUEUE_COLOR);
    static final BooleanSetting LYRICS_COLOR_SETTING = new BooleanSetting("player_color_lyrics_neutral", "Lyrics",
            "No song color or blurred art behind them.", false, Settings::lyricsColor, Settings::setLyricsColor)
            .help(LYRICS_HELP).then(LYRICS_COLOR);
    /** The neutral colors are in use for at least one of the three. */
    private static final Setting.Condition ANY_NEUTRAL = () -> Settings.playerColorEnabled()
            || Settings.queueColor() || Settings.lyricsColor();
    static final ChoiceSetting PLAYER_BACKGROUND = new ChoiceSetting("player_color_choice", "Background",
            "The one color the player keeps.", PlayerColorPatch.COLOR_NAMES, 0,
            Settings::playerColorChoice, Settings::setPlayerColorChoice)
            .colors(i -> i == 0 ? PlayerColorPatch.youTubeMusicDefault() : i == 1 ? 0xFF000000 : i == 2 ? 0xFF1C1C1E
                    : PlayerColorPatch.custom(Settings.playerCustomHue(), Settings.playerCustomShade()))
            .help(BACKGROUND_HELP).usableIf(ANY_NEUTRAL).then(PLAYER_COLOR).notCounted();
    /** Custom is chosen: its hue and shade show. */
    private static final Setting.Condition CUSTOM_COLOR = () -> Settings.playerColorChoice() == 3;
    static final IntSetting CUSTOM_HUE = new IntSetting("player_color_custom_hue", "Hue", null, 0, 359, "°",
            220, Settings::playerCustomHue, v -> Settings.setPlayerCustomColor(v, Settings.playerCustomShade())).live()
            .help(HUE_HELP).onlyWith(PLAYER_BACKGROUND, CUSTOM_COLOR, "Custom is chosen as the background")
            .usableIf(ANY_NEUTRAL).then(ALL_COLORS);
    static final IntSetting CUSTOM_SHADE = new IntSetting("player_color_custom_shade", "Shade", null, 0, 100, "%",
            40, Settings::playerCustomShade, v -> Settings.setPlayerCustomColor(Settings.playerCustomHue(), v)).live()
            .help(SHADE_HELP).onlyWith(PLAYER_BACKGROUND, CUSTOM_COLOR, "Custom is chosen as the background")
            .usableIf(ANY_NEUTRAL).then(ALL_COLORS);

    // endregion

    // region Player tweaks

    static final String PLAYER_TITLE = "Player tweaks";
    static final String PLAYER_DESCRIPTION = "Icon-only buttons, album art hidden or resized, a thicker seek bar, bigger or bold times, "
            + "fades, and seeking from the mini player.";
    static final String PLAYER_WHAT = "Small changes to the player and the mini player. The buttons under "
            + "the song (like, lyrics, comments, save, share, download, mix) can show only their icons, closer "
            + "together, dislike can go, and they can be put in your own order. The album art can be hidden or "
            + "resized, in the player and the mini player on their own. The elapsed and total time under the seek "
            + "bar can be made bigger. Songs can fade in and out. Starting a mix from its button keeps the player "
            + "open instead of minimizing it. And the mini player can seek: a long press on its previous or next "
            + "button skips back or forward, and a drag along its progress line moves through the song.";
    static final String PLAYER_WHY = "A tidier player, set up the way you like it.";
    static final String ICONS_HELP = "On, the buttons under the song show only their icons, without "
            + "labels or counts, and move closer together. Off, they look as YouTube Music draws them. The "
            + "buttons change the next time they're built, for example on the next song.";
    static final String COVER_HELP = "On, the album art is hidden in the full player while a song plays. "
            + "Videos still show.";
    static final String MINI_COVER_HELP = "On, the mini player has no album art, and its title moves over "
            + "to close the gap.";
    static final String COVER_SIZE_HELP = "The size of the album art in the full player, for songs. Videos "
            + "keep their size.";
    static final String MINI_COVER_SIZE_HELP = "The size of the album art in the mini player. YouTube Music's "
            + "is Default.";
    static final String SEEK_HELP = "How far a long press on the mini player's previous or next button "
            + "skips back or forward in the song. A tap still changes the song. The buttons come from the Liquid "
            + "Glass mini player, or from Morphe's Miniplayer previous and next buttons.";
    static final String DRAG_SEEK_HELP = "On, dragging sideways along the bottom edge of the mini player, "
            + "where its progress line is, moves through the song. A drag anywhere else still changes the song.";
    static final String MIX_HELP = "On, tapping Mix (or any button under the song) never minimizes the "
            + "player: YouTube Music can drop to the mini player right after starting a mix. Swiping down or the "
            + "collapse button still close it as usual.";
    static final String TIMES_HELP = "The size of the elapsed and total time under the seek bar.";
    static final String TIME_BOLD_HELP = "The elapsed and total time in bold, like the song's title.";
    static final String PROGRESS_BAR_HELP = "How thick the seek bar is in the full player. While you drag "
            + "it, it grows a little more, as it does in YouTube Music. The round handle keeps its size.";
    static final String FADE_IN_HELP = "How long the volume takes to rise at the start of each song. Off, "
            + "songs start at full volume as usual.";
    static final String FADE_OUT_HELP = "How long the volume takes to fall at the end of each song, before "
            + "the next one starts.";
    static final String FADE_DEPTH_HELP = "How low the fades go: Light to half the volume, Medium to a "
            + "quarter, Full to silence.";
    static final String BUTTON_ORDER_FOOTER = "The order you like the buttons under the song in. Each song's "
            + "buttons follow it: one a song doesn't have is skipped, and one not listed here goes after these. It "
            + "changes the next time YouTube Music builds the buttons, usually on the next song.";
    static final String BUTTON_ORDER_HELP = "Hold a button by the handle on its right and drag it up or down the "
            + "list. Reset puts back YouTube Music's own order.";
    static final String DISLIKE_HELP = "On, the dislike button is left out of the like and dislike "
            + "button under the song, with no gap: like stays as a button of its own. It changes the next time "
            + "YouTube Music builds the buttons, usually on the next song.";

    private static final Setting.Condition NO_GLASS_MINI = () -> !LiquidGlassNavBarPatch.isIncluded();

    static final BooleanSetting ICON_ONLY = new BooleanSetting("player_icon_only_buttons", "Icon-only buttons",
            "Under the song: like, lyrics, save, mix...", false, Settings::iconOnlyButtons,
            Settings::setIconOnlyButtons).help(ICONS_HELP).then(PLAYER);
    static final BooleanSetting HIDE_DISLIKE = new BooleanSetting("player_hide_dislike", "Hide dislike",
            "Like stays, on its own.", false, Settings::hideDislike, Settings::setHideDislike).help(DISLIKE_HELP);
    static final BooleanSetting HIDE_PLAYER_COVER = new BooleanSetting("player_hide_cover_player", "Hide album art",
            "Songs in the full player.", false, Settings::hidePlayerCover, Settings::setHidePlayerCover)
            .help(COVER_HELP).then(PLAYER);
    static final ChoiceSetting COVER_SIZE = new ChoiceSetting("player_cover_size", "Album art size", null,
            PlayerTweaksPatch.COVER_SIZE_NAMES, 0, Settings::coverSize, Settings::setCoverSize)
            .help(COVER_SIZE_HELP).usableIf(() -> !Settings.hidePlayerCover()).then(PLAYER);
    static final BooleanSetting KEEP_ON_MIX = new BooleanSetting("player_keep_open_on_mix",
            "Keep the player open on Mix", null, true, Settings::keepPlayerOnMix, Settings::setKeepPlayerOnMix)
            .help(MIX_HELP);
    static final CustomSetting BUTTON_ORDER = new CustomSetting("player_button_order", "Button order",
            "The buttons under the song, in your order.", Collections.<String>emptyList(),
            Settings::buttonOrder, v -> {
                @SuppressWarnings("unchecked") List<String> keys = (List<String>) v;
                Settings.setButtonOrder(keys);
            })
            .onWhen(() -> !Settings.buttonOrder().isEmpty())
            .words(() -> Settings.buttonOrder().isEmpty() ? "YouTube Music's" : "Yours")
            .help(BUTTON_ORDER_HELP).row(CustomRows::buttonOrder);
    static final BooleanSetting HIDE_MINI_COVER = new BooleanSetting("player_hide_cover_mini", "Hide album art",
            "In the mini player.", false, Settings::hideMiniCover, Settings::setHideMiniCover)
            .help(MINI_COVER_HELP).then(MINI_PLAYER);
    static final ChoiceSetting MINI_COVER_SIZE = new ChoiceSetting("player_mini_cover_size", "Album art size",
            "In the mini player.", PlayerTweaksPatch.MINI_COVER_SIZE_NAMES, 1, Settings::miniCoverSize,
            Settings::setMiniCoverSize).help(MINI_COVER_SIZE_HELP).onlyIf(NO_GLASS_MINI)
            .usableIf(() -> !Settings.hideMiniCover()).then(PLAYER);
    static final ChoiceSetting MINI_SEEK = new ChoiceSetting("player_mini_seek_seconds", "Long press previous or next",
            "Seeks back or forward in the song.", PlayerTweaksPatch.SEEK_NAMES, 2, Settings::miniSeek, Settings::setMiniSeek).offAt(0)
            .help(SEEK_HELP).then(PLAYER);
    static final BooleanSetting MINI_DRAG_SEEK = new BooleanSetting("player_mini_drag_seek",
            "Drag the progress line to seek", null, true, Settings::miniDragSeek, Settings::setMiniDragSeek)
            .help(DRAG_SEEK_HELP).onlyIf(NO_GLASS_MINI);
    static final ChoiceSetting TIME_SIZE = new ChoiceSetting("player_time_size", "Size", null,
            PlayerTweaksPatch.TIME_SIZE_NAMES, 0, Settings::timeSize, Settings::setTimeSize)
            .help(TIMES_HELP).then(PLAYER);
    static final BooleanSetting TIME_BOLD = new BooleanSetting("player_time_bold", "Bold", null, false,
            Settings::timeBold, Settings::setTimeBold).help(TIME_BOLD_HELP).then(PLAYER);
    static final ChoiceSetting PROGRESS_BAR = new ChoiceSetting("player_progress_bar", "Seek bar", null,
            PlayerTweaksPatch.PROGRESS_BAR_NAMES, 0, Settings::progressBar, Settings::setProgressBar)
            .help(PROGRESS_BAR_HELP).then(PLAYER);
    static final ChoiceSetting FADE_IN = new ChoiceSetting("player_fade_in", "Fade in", null,
            PlayerFade.FADE_IN_NAMES, 0, Settings::fadeIn, Settings::setFadeIn).help(FADE_IN_HELP).then(FADE);
    static final ChoiceSetting FADE_OUT = new ChoiceSetting("player_fade_out", "Fade out", null,
            PlayerFade.FADE_OUT_NAMES, 0, Settings::fadeOut, Settings::setFadeOut).help(FADE_OUT_HELP).then(FADE);
    static final ChoiceSetting FADE_DEPTH = new ChoiceSetting("player_fade_depth", "Intensity", null,
            PlayerFade.DEPTH_NAMES, 2, Settings::fadeDepth, Settings::setFadeDepth).help(FADE_DEPTH_HELP)
            .usableIf(() -> Settings.fadeIn() != 0 || Settings.fadeOut() != 0).notCounted();

    // endregion

    // region Notification tweaks

    static final String NOTIFICATION_TITLE = "Notification tweaks";
    static final String NOTIFICATION_DESCRIPTION = "Repeat instead of like in the playback notification, "
            + "and the album art can go.";
    static final String NOTIFICATION_WHAT = "Changes the playback notification, which is also the media "
            + "player on the lock screen and in quick settings. The repeat button takes the like button's place, "
            + "and works like the one in the app: off, repeat all, repeat one. The album art can be left out too, "
            + "with a plain color in its place: the song's own, black or dark grey.";
    static final String NOTIFICATION_WHY = "Repeat one tap away without opening the app, and a plainer "
            + "notification if you'd rather not have the cover there.";
    static final String REPEAT_HELP = "On, the repeat button shows where the like button was. Off, the "
            + "like button is back. The notification changes the next time it updates, for example on the next "
            + "song or when you pause.";
    static final String NOTIFICATION_ART_HELP = "On, the album art is left out of the notification and "
            + "the lock screen's player. It changes with the next song. Both show the same picture (the system "
            + "takes it from one place), so it goes from both.";
    static final String ART_COLOR_HELP = "What the notification shows instead of the album art. Album color "
            + "is a plain background in the song's own color, picked from its art. Black and Dark grey are always "
            + "the same. System leaves it to your phone, which picks a color of its own (on some phones a bright "
            + "green).";

    static final BooleanSetting NOTIFICATION_REPEAT = new BooleanSetting("notification_repeat",
            "Repeat instead of like", null, true, Settings::notificationRepeat, Settings::setNotificationRepeat)
            .help(REPEAT_HELP);
    static final BooleanSetting NOTIFICATION_HIDE_ART = new BooleanSetting("notification_hide_art", "Hide album art",
            "In the notification and on the lock screen.", false, Settings::notificationHideArt,
            Settings::setNotificationHideArt).help(NOTIFICATION_ART_HELP);
    static final ChoiceSetting NOTIFICATION_ART_COLOR;

    static {
        // Shown in their own order; the stored values stay as they were.
        int[] order = NotificationTweaksPatch.ART_COLOR_ORDER;
        String[] names = new String[order.length];
        for (int i = 0; i < order.length; i++) names[i] = NotificationTweaksPatch.ART_COLOR_NAMES[order[i]];
        NOTIFICATION_ART_COLOR = new ChoiceSetting("notification_art_color", "Instead of the album art", null, names,
                1, Settings::notificationArtColor, Settings::setNotificationArtColor).order(order)
                .help(ART_COLOR_HELP).usableIf(Settings::notificationHideArt).notCounted();
    }

    // endregion

    // region Hide Home background

    static final String HOME_TITLE = "Hide Home background";
    static final String HOME_DESCRIPTION = "Home's top is plain black instead of a colored picture.";
    static final String HOME_WHAT = "YouTube Music puts a colored picture, picked from your recommendations, "
            + "behind the top bar and the chips on Home. With this on it's gone, and Home is plain black like the "
            + "rest of the app.";
    static final String HOME_WHY = "A calmer Home page, without a splash of color at the top.";
    static final String HOME_HELP = "On, Home's colored picture is hidden. Off, it's back. Changes apply "
            + "right away.";

    static final BooleanSetting HIDE_HOME_BACKGROUND = new BooleanSetting("hide_home_background", HOME_TITLE,
            "The colored picture at the top of Home.", true, Settings::hideHomeBackground,
            Settings::setHideHomeBackground).help(HOME_HELP).then(HOME_BACKGROUND);

    // endregion

    // region Hide Home shelves

    static final String SHELVES_TITLE = "Hide Home shelves";
    static final String SHELVES_DESCRIPTION = "Drop the shelves you don't use from Home, the speed dial "
            + "and the smart downloads prompts.";
    static final String SHELVES_WHAT = "Home is a stack of shelves YouTube Music picks for you, like Forgotten "
            + "favorites, Podcasts for you or Music videos. Each shelf you've seen is listed here by its title: switch "
            + "one on and it's gone from Home. The speed dial, the grid of tiles at the top, can go too.";
    static final String SHELVES_WHY = "A shorter Home with only the shelves you actually play from.";
    static final String SPEED_DIAL_HELP = "On, the speed dial (the grid of tiles at the top of Home, with your "
            + "pinned and recent music) is hidden. YouTube Music lays it out as a fixed grid, so it can only go as a "
            + "whole. Changes apply after YouTube Music restarts, or the next time Home loads: pull it down to refresh.";
    static final String SMART_DOWNLOADS_HELP = "On, Premium's prompts to turn on smart downloads are "
            + "hidden: the banner in Your downloads on Home (when that's all the shelf has, the shelf goes too) and "
            + "the card with its song count slider in your downloads. Smart downloads can still be turned on in "
            + "YouTube Music's settings. The card changes right away, the banner on Home after YouTube Music "
            + "restarts, or the next time Home loads.";
    static final String SHELVES_FOOTER = "Shelves show up here once Home has shown them, by the title they "
            + "had. A shelf with a hidden title is hidden wherever YouTube Music shows it. Changes apply after YouTube "
            + "Music restarts, or the next time Home loads: pull it down to refresh.";

    static final BooleanSetting HIDE_SPEED_DIAL = new BooleanSetting("home_hide_speed_dial", "Hide speed dial",
            "The grid of tiles at the top.", false, Settings::hideSpeedDial, Settings::setHideSpeedDial)
            .help(SPEED_DIAL_HELP).restart();
    static final BooleanSetting HIDE_SMART_DOWNLOADS = new BooleanSetting("home_hide_smart_downloads",
            "Hide smart downloads prompts", "Premium's \"Turn on Smart downloads\".", true,
            Settings::hideSmartDownloads, Settings::setHideSmartDownloads).help(SMART_DOWNLOADS_HELP).then(SHELVES)
            .notCounted().restart();

    /**
     * A switch per shelf Home has shown, by its title. Home keeps the shelves it built, so a change
     * shows once Home loads again: after a restart, or a pull to refresh.
     */
    private static List<Setting> shelfSwitches() {
        List<Setting> list = new ArrayList<>();
        for (String title : HomeShelvesPatch.knownShelves()) {
            list.add(new BooleanSetting(SHELF_KEY + title, title, null, false,
                    () -> Settings.hiddenShelves().contains(title), on -> Settings.setShelfHidden(title, on)).restart());
        }
        return list;
    }

    // endregion

    // region Library tweaks

    static final String LIBRARY_TITLE = "Library tweaks";
    static final String LIBRARY_DESCRIPTION = "Search your downloads, and keep your filter.";
    static final String LIBRARY_WHAT = "YouTube Music can search your downloads itself, from a list of them it "
            + "keeps on your phone, but its servers leave that off for most people. This turns it on: search gets a "
            + "Downloads tab with the songs, albums and playlists you've downloaded that match. And the Library "
            + "keeps the filter you picked at its top (Playlists, Songs, Albums...) when you come back to it.";
    static final String LIBRARY_WHY = "Find a downloaded song without scrolling through all of them, even "
            + "with no connection, and get back to your songs or albums in one tap.";
    static final String SEARCH_DOWNLOADS_HELP = "On, search has a Downloads tab. Offline, search opens on it. "
            + "Right after it's switched on, YouTube Music may need a moment, or a restart, to list your downloads "
            + "for it. Off, it's back to what YouTube Music's servers decide.";
    static final String REMEMBER_FILTER_HELP = "On, opening the Library from its tab after YouTube Music "
            + "restarts brings back the filter you last picked at its top, a moment after the Library loads. Clear "
            + "the filter to open it on everything again.";

    static final BooleanSetting SEARCH_DOWNLOADS = new BooleanSetting("library_search_downloads",
            "Search in downloads", "A Downloads tab in search.", true, Settings::searchDownloads,
            Settings::setSearchDownloads).help(SEARCH_DOWNLOADS_HELP).restart();
    static final BooleanSetting REMEMBER_FILTER = new BooleanSetting("library_remember_filter",
            "Remember the filter", "The Library opens with your last chip.", true, Settings::rememberLibraryFilter,
            Settings::setRememberLibraryFilter).help(REMEMBER_FILTER_HELP);

    // endregion

    // region List cover size

    static final String LIST_COVERS_TITLE = "List cover size";
    static final String LIST_COVERS_DESCRIPTION = "Bigger covers next to the songs in your playlists.";
    static final String LIST_COVERS_WHAT = "Songs in a playlist, and the rows of other lists built the same "
            + "way like the library's, have a small cover on their left. This makes it bigger, and each row grows to "
            + "fit it. Rows in carousels and in search results keep their size.";
    static final String LIST_COVERS_WHY = "Covers you can actually make out while scrolling.";
    static final String LIST_COVERS_HELP = "How big the covers on the left of songs in lists are. Default "
            + "is YouTube Music's own size; Large, Larger and Largest are a sixth, a third and a half bigger.";

    static final ChoiceSetting LIST_COVER_SIZE = new ChoiceSetting("list_cover_size", "Cover size",
            "Next to the songs in lists.", ListCoverSizePatch.SIZE_NAMES, 1, Settings::listCoverSize,
            Settings::setListCoverSize).offAt(0).help(LIST_COVERS_HELP);

    // endregion

    // region The menu's own

    static final String MENU_BUTTON_HELP = "Long-press the YouTube Music logo in the top left to open this "
            + "menu, any time. Switch this off to drop the button from the top bar and save room.";

    /** The menu's button in Home's top bar. */
    static final BooleanSetting MENU_BUTTON_SETTING = new BooleanSetting("menu_button_shown", "Button in the top bar",
            "Long-press the YouTube Music logo either way.", true, Settings::menuButton, Settings::setMenuButton)
            .help(MENU_BUTTON_HELP).then(MENU_BUTTON);

    // endregion

    private static List<PatchSettings> all;

    /** Every patch with settings, in the menu's order, included or not. */
    public static synchronized List<PatchSettings> all() {
        if (all != null) return all;
        List<PatchSettings> list = new ArrayList<>();

        list.add(new PatchSettings(GLASS_TITLE, GLASS_DESCRIPTION, Icons.Glyph.GLASS, PURPLE,
                LiquidGlassNavBarPatch::isIncluded)
                .about(GLASS_WHAT, GLASS_WHY)
                .groups(new SettingsGroup(null, null, GLASS_STYLE))
                .status(() -> Settings.lightweightGlass() ? "Lightweight" : "Full")
                .resetNote("The glass goes back to Lightweight."));

        list.add(new PatchSettings(ASK_TITLE, ASK_DESCRIPTION, Icons.Glyph.NO_ASK_MUSIC, GRAPHITE,
                HideAskMusicPatch::isIncluded)
                .about(ASK_WHAT, ASK_WHY)
                .master(HIDE_ASK_MUSIC));

        list.add(new PatchSettings(COLOR_TITLE, COLOR_DESCRIPTION, Icons.Glyph.DROP, ORANGE,
                PlayerColorPatch::isIncluded)
                .about(COLOR_WHAT, COLOR_WHY)
                // Each of the three works on its own, so there's no switch for the whole patch.
                .groups(new SettingsGroup(null, null, PLAYER_COLOR_ENABLED, QUEUE_COLOR_SETTING, LYRICS_COLOR_SETTING),
                        new SettingsGroup("Color", "YouTube Music is the color it shows between songs, from "
                                + "the app's theme.",
                                PLAYER_BACKGROUND, CUSTOM_HUE, CUSTOM_SHADE))
                .resetNote("Everything goes back to off, with "
                        + "YouTube Music's own color chosen."));

        list.add(new PatchSettings(PLAYER_TITLE, PLAYER_DESCRIPTION, Icons.Glyph.PLAYER, BLUE,
                PlayerTweaksPatch::isIncluded)
                .about(PLAYER_WHAT, PLAYER_WHY)
                .groups(new SettingsGroup("Player", null, ICON_ONLY, HIDE_DISLIKE, HIDE_PLAYER_COVER, COVER_SIZE,
                                KEEP_ON_MIX),
                        new SettingsGroup(null, BUTTON_ORDER_FOOTER, BUTTON_ORDER),
                        new SettingsGroup("Mini player", null, HIDE_MINI_COVER, MINI_COVER_SIZE, MINI_SEEK,
                                MINI_DRAG_SEEK),
                        new SettingsGroup("Seek bar and times", "The seek bar and the elapsed and total time under it.",
                                PROGRESS_BAR, TIME_SIZE, TIME_BOLD),
                        new SettingsGroup("Fade", "The volume rises at the start of each song and falls at its end.",
                                FADE_IN, FADE_OUT, FADE_DEPTH))
                .resetNote("The album art shows again at its own size, the buttons get their labels back and go "
                        + "back to their own order, dislike shows again, the seek bar and the times go back to their default size and weight, "
                        + "songs don't fade, the player stays open on Mix, and the mini player seeks 10 s on a long "
                        + "press" + (LiquidGlassNavBarPatch.isIncluded() ? "." : " and with a drag.")));

        list.add(new PatchSettings(NOTIFICATION_TITLE, NOTIFICATION_DESCRIPTION, Icons.Glyph.BELL, RED,
                NotificationTweaksPatch::isIncluded)
                .about(NOTIFICATION_WHAT, NOTIFICATION_WHY)
                .groups(new SettingsGroup(null, "The notification picks up changes the next time it updates, for "
                        + "example on the next song.", NOTIFICATION_REPEAT, NOTIFICATION_HIDE_ART,
                        NOTIFICATION_ART_COLOR))
                .resetNote("Repeat goes back to on, and the album art shows again."));

        list.add(new PatchSettings(HOME_TITLE, HOME_DESCRIPTION, Icons.Glyph.HOME, GREEN,
                HomeBackgroundPatch::isIncluded)
                .about(HOME_WHAT, HOME_WHY)
                .master(HIDE_HOME_BACKGROUND));

        list.add(new PatchSettings(SHELVES_TITLE, SHELVES_DESCRIPTION, Icons.Glyph.SHELVES, TEAL,
                HomeShelvesPatch::isIncluded)
                .about(SHELVES_WHAT, SHELVES_WHY)
                .groups(() -> Arrays.asList(
                        new SettingsGroup(null, null, HIDE_SPEED_DIAL, HIDE_SMART_DOWNLOADS),
                        new SettingsGroup("Hide shelves", SHELVES_FOOTER, shelfSwitches())
                                .whenEmpty("None seen yet. Open Home and scroll through it, then come back.")))
                .status(() -> {
                    // Shelves and the speed dial: the smart downloads prompts aren't shelves (and go by default).
                    int hidden = Settings.hiddenShelves().size() + (Settings.hideSpeedDial() ? 1 : 0);
                    return hidden == 0 ? "Off" : hidden + " hidden";
                })
                .alsoReset(Settings::showAllShelves)
                .afterReset(SHELVES)
                .resetNote("Every shelf and the speed dial show again, and the smart downloads prompts stay hidden."));

        list.add(new PatchSettings(LIBRARY_TITLE, LIBRARY_DESCRIPTION, Icons.Glyph.LIBRARY, PINK,
                LibraryTweaksPatch::isIncluded)
                .about(LIBRARY_WHAT, LIBRARY_WHY)
                .groups(new SettingsGroup(null, "Search in downloads applies the next time YouTube Music starts.",
                        SEARCH_DOWNLOADS, REMEMBER_FILTER))
                // The filter noted goes too: the Library opens on everything again.
                .alsoReset(() -> Settings.setLibraryChip(-1, null))
                .resetNote("Both go back to on, and the filter noted is forgotten."));

        list.add(new PatchSettings(LIST_COVERS_TITLE, LIST_COVERS_DESCRIPTION, Icons.Glyph.LIST_COVERS, INDIGO,
                ListCoverSizePatch::isIncluded)
                .about(LIST_COVERS_WHAT, LIST_COVERS_WHY)
                .groups(new SettingsGroup(null, "Lists pick up a new size as they're filled in again: scroll, or "
                        + "open them again.", LIST_COVER_SIZE))
                .status(() -> ListCoverSizePatch.SIZE_NAMES[Math.max(0, Math.min(ListCoverSizePatch.SIZE_NAMES.length - 1,
                        Settings.listCoverSize()))])
                .resetNote("The covers go back to Large."));

        all = Collections.unmodifiableList(list);
        return all;
    }

    /** The patches included in this build, in the menu's order. */
    public static List<PatchSettings> included() {
        List<PatchSettings> list = new ArrayList<>();
        for (PatchSettings patch : all()) if (patch.isIncluded()) list.add(patch);
        return list;
    }

    /** The patch {@code setting} belongs to, or null for the menu's own. */
    static PatchSettings of(Setting setting) {
        for (PatchSettings patch : all()) if (patch.settings().contains(setting)) return patch;
        return null;
    }
}
