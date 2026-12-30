package app.southstar21.extension.youtubemusic.settings;

import app.southstar21.extension.shared.liquidglass.Jelly;
import app.southstar21.extension.shared.settings.Icons;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.southstar21.extension.youtubemusic.askmusic.HideAskMusicPatch;
import app.southstar21.extension.youtubemusic.home.HomeBackgroundPatch;
import app.southstar21.extension.youtubemusic.home.HomeShelvesPatch;
import app.southstar21.extension.youtubemusic.library.LibraryTweaksPatch;
import app.southstar21.extension.youtubemusic.lists.ListCoverSizePatch;
import app.southstar21.extension.youtubemusic.liquidglass.GlassLook;
import app.southstar21.extension.youtubemusic.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.youtubemusic.logo.CustomLogoPatch;
import app.southstar21.extension.youtubemusic.notification.NotificationTweaksPatch;
import app.southstar21.extension.youtubemusic.player.AutoPlay;
import app.southstar21.extension.youtubemusic.player.PlaybackSpeed;
import app.southstar21.extension.youtubemusic.player.PlayerFade;
import app.southstar21.extension.youtubemusic.player.PlayerTweaksPatch;
import app.southstar21.extension.youtubemusic.player.SquareArt;
import app.southstar21.extension.youtubemusic.player.SeekBarColor;
import app.southstar21.extension.youtubemusic.playercolor.PlayerColorPatch;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Every YouTube Music patch with settings, as the menu shows it: its name, icon, what it does and
 * its settings, each backed by the value in {@link Settings} the patch reads. The home
 * page lists the included ones in this order, search looks through their settings, and a patch's
 * page is built from its groups. A setting no plain row fits has its row in {@link CustomRows}.
 */
public final class Patches {
    private Patches() {
    }

    /** The key prefix of a Home shelf's switch, followed by the shelf's title. */
    static final String SHELF_KEY = "home_hidden_shelves:";

    // region Colors, one per patch

    private static final int INDIGO = SystemColors.INDIGO;
    private static final int GRAPHITE = 0xFF48484A;
    private static final int ORANGE = SystemColors.ORANGE_LIGHT;
    private static final int BLUE = SystemColors.INSTAGRAM_BLUE;
    private static final int RED = SystemColors.RED_LIGHT;
    private static final int GREEN = SystemColors.GREEN_LIGHT;
    private static final int TEAL = SystemColors.TEAL_LIGHT;
    private static final int PINK = SystemColors.PINK_LIGHT;
    private static final int PURPLE = SystemColors.PURPLE_LIGHT;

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
    private static final Setting.Apply SEARCH_START = a -> LibraryTweaksPatch.refresh();
    private static final Setting.Apply LOGO = a -> CustomLogoPatch.refresh();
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
            + "Below Android 14 Lightweight is a solid pill without blur, and refraction needs Android 13 or "
            + "newer. Changes apply right away.";

    static final ChoiceSetting GLASS_STYLE = new ChoiceSetting(Settings.LIGHTWEIGHT_GLASS.key, "Glass style",
            "Lightweight runs smoothly on any phone.", new String[]{"Lightweight", "Full Liquid Glass"},
            Settings.LIGHTWEIGHT_GLASS.defaultValue ? 0 : 1,
            () -> Settings.lightweightGlass() ? 0 : 1, v -> Settings.setLightweightGlass(v == 0))
            .help(GLASS_STYLE_HELP).then(GLASS_MODE).notCounted().row(CustomRows::glassStyle);

    static final String BOTTOM_BLUR_HELP = "Blurs and darkens what's behind the tab bar, more and more towards the "
            + "bottom of the screen, so the glass floats over a soft band. Off, the page runs on sharp to the edge. "
            + "Full Liquid Glass only: Lightweight leaves it out to stay fast.";
    static final String EDGE_ONLY_HELP = "The blur is only a thin lip at the very edge of the screen, and the page "
            + "stays sharp behind the tab bar.";

    /** Lightweight glass draws no blur along the bottom. */
    private static final Setting.Condition FULL_GLASS = () -> !Settings.lightweightGlass();

    static final BooleanSetting BOTTOM_BLUR = new BooleanSetting("glass_look_bottom_blur", "Blur along the bottom",
            "A soft band behind the tab bar.", true, GlassLook::bottomBlur, GlassLook::setBottomBlur)
            .help(BOTTOM_BLUR_HELP).usableIf(FULL_GLASS).then(LiquidGlassNavBarPatch::onLookChanged).notCounted();

    static final BooleanSetting EDGE_ONLY = new BooleanSetting("glass_look_edge_only", "Edge only",
            "The blur shrinks to a thin lip.", false, GlassLook::edgeOnly, GlassLook::setEdgeOnly)
            .help(EDGE_ONLY_HELP).shownWhen(BOTTOM_BLUR).usableIf(FULL_GLASS)
            .then(LiquidGlassNavBarPatch::onLookChanged).notCounted();

    static final String JELLY_HELP = "Glass moves like a soft jelly, calmly. The docked player melts out of the tab "
            + "bar and back, and the player's previous and next buttons out of play. Tap play and both lean in a "
            + "little, tap previous or next and only that one does. The song bar gives as you "
            + "swipe it or press its buttons. It works with both glass styles. Off, everything moves as it did before. "
            + "It also rests while Android's animations are off or battery saver is on.";

    /** Whether Jelly mode can do anything right now. */
    private static final Setting.Condition JELLY_WORKS = () -> Jelly.allowed(Settings.context(), true);

    static final BooleanSetting JELLY = new BooleanSetting(Settings.JELLY_MODE, "Jelly mode",
            "Glass melts together and apart as it moves and as you touch it.")
            .help(JELLY_HELP).badge("EXPERIMENTAL").usableIf(JELLY_WORKS).notCounted();

    /** Under Jelly mode while it's greyed out: why. Null while it works. */
    private static String jellyFooter() {
        if (JELLY_WORKS.test()) return null;
        if (!Jelly.supported()) return "Jelly mode needs Android 10 or newer.";
        if (Jelly.failed()) return "Jelly mode ran into a problem and is off until YouTube Music restarts.";
        return Jelly.saving(Settings.context()) ? "Jelly mode rests while battery saver is on."
                : "Jelly mode rests while Android's animations are off.";
    }

    /** The stored look ({@link GlassLook}) as one value, so the reset and its Undo cover it. */
    static final CustomSetting GLASS_LOOK = new CustomSetting("glass_look", "Glass garage", null, "",
            GlassLook::state, v -> GlassLook.restore((String) v))
            .words(() -> GlassLook.state().isEmpty() ? "Standard" : "Yours")
            .then(LiquidGlassNavBarPatch::onLookChanged).notCounted().row(CustomRows::glassLook);

    // endregion

    // region Hide Ask Music

    static final String ASK_TITLE = "Hide Ask Music";
    static final String ASK_DESCRIPTION = "Removes the Ask Music AI button from the top bar, the player, "
            + "the search bar, the mini player and the video's full screen.";
    static final String ASK_WHAT = "Ask Music is YouTube Music's AI assistant, the sparkle button next to "
            + "the notifications bell, in the full player and in the search bar. With this on, those buttons "
            + "and the Ask Music banner are gone, and the rest of the bar closes the gap.";
    static final String ASK_WHY = "Fewer buttons, and no AI assistant one tap away if you don't use it.";
    static final String ASK_ENABLED_HELP = "On, the Ask Music buttons are hidden everywhere. Off, they "
            + "come back. Changes apply right away.";

    static final BooleanSetting HIDE_ASK_MUSIC = new BooleanSetting(Settings.HIDE_ASK_MUSIC, ASK_TITLE,
            "The sparkle buttons and the banner.")
            .help(ASK_ENABLED_HELP).then(ASK_MUSIC);

    // endregion

    // region Neutral player color

    static final String COLOR_TITLE = "Neutral player color";
    static final String COLOR_DESCRIPTION = "The full player's background stays one neutral color "
            + "instead of changing with each song's album art.";
    static final String COLOR_WHAT = "YouTube Music colors the full player's background from each song's "
            + "album art, so it changes with every song. With this on, it stays one neutral color instead: the "
            + "one YouTube Music shows between songs, black, dark gray, or a color of your own.";
    static final String COLOR_WHY = "A calmer player that looks the same for every song, without bright "
            + "or clashing colors behind the cover.";
    static final String COLOR_ENABLED_HELP = "On, the full player keeps one neutral color for every song. Off, "
            + "it takes on each song's album colors, as YouTube Music normally does. Changes apply right away, "
            + "even with the player open.";
    static final String BACKGROUND_HELP = "The color the full player keeps. YouTube Music is the color it "
            + "shows between songs, which comes from the app's theme: a dark gray, or the color a theme patch "
            + "gives it. Black is pure black, which looks best on OLED screens. Dark gray is a little lighter. "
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

    static final BooleanSetting PLAYER_COLOR_ENABLED = new BooleanSetting(Settings.PLAYER_COLOR_ENABLED, "Player background",
            "The full player behind the cover and the buttons.")
            .help(COLOR_ENABLED_HELP).then(PLAYER_COLOR);
    static final BooleanSetting QUEUE_COLOR_SETTING = new BooleanSetting(Settings.QUEUE_COLOR, "Up next sheet",
            "The queue you pull up over the player.")
            .help(QUEUE_HELP).then(QUEUE_COLOR);
    static final BooleanSetting LYRICS_COLOR_SETTING = new BooleanSetting(Settings.LYRICS_COLOR, "Lyrics",
            "No song color or blurred art behind them.")
            .help(LYRICS_HELP).then(LYRICS_COLOR);
    /** The neutral colors are in use for at least one of the three. */
    private static final Setting.Condition ANY_NEUTRAL = () -> Settings.playerColorEnabled()
            || Settings.queueColor() || Settings.lyricsColor();
    static final ChoiceSetting PLAYER_BACKGROUND = new ChoiceSetting(Settings.PLAYER_COLOR_CHOICE, "Background",
            "The one color the player keeps.", PlayerColorPatch.COLOR_NAMES)
            .colors(i -> i == 0 ? PlayerColorPatch.youTubeMusicDefault() : i == 1 ? 0xFF000000 : i == 2 ? SystemColors.GREY_DARK_CARD
                    : PlayerColorPatch.custom(Settings.playerCustomHue(), Settings.playerCustomShade()))
            .help(BACKGROUND_HELP).usableIf(ANY_NEUTRAL).then(PLAYER_COLOR).notCounted();
    /** Custom is chosen: its hue and shade show. */
    private static final Setting.Condition CUSTOM_COLOR = () -> Settings.playerColorChoice() == 3;
    static final IntSetting CUSTOM_HUE = new IntSetting(Settings.PLAYER_CUSTOM_HUE, "Hue", null, 0, 359, "°",
            v -> Settings.setPlayerCustomColor(v, Settings.playerCustomShade())).live()
            .help(HUE_HELP).onlyWith(PLAYER_BACKGROUND, CUSTOM_COLOR, "Custom is chosen as the background")
            .usableIf(ANY_NEUTRAL).then(ALL_COLORS);
    static final IntSetting CUSTOM_SHADE = new IntSetting(Settings.PLAYER_CUSTOM_SHADE, "Shade", null, 0, 100, "%",
            v -> Settings.setPlayerCustomColor(Settings.playerCustomHue(), v)).live()
            .help(SHADE_HELP).onlyWith(PLAYER_BACKGROUND, CUSTOM_COLOR, "Custom is chosen as the background")
            .usableIf(ANY_NEUTRAL).then(ALL_COLORS);

    // endregion

    // region Player tweaks

    static final String PLAYER_TITLE = "Player tweaks";
    static final String PLAYER_DESCRIPTION = "Icon-only buttons in your own order, no dislike, album art hidden or resized, a thicker or colored seek bar, "
            + "bigger or bold times, fades, playback speed, auto play, the player kept open on Mix, and seeking from the mini player.";
    static final String PLAYER_WHAT = "Small changes to the player and the mini player. The buttons under "
            + "the song (like, lyrics, comments, save, share, download, mix) can show only their icons, closer "
            + "together, dislike can go, and they can be put in your own order. The album art can be hidden or "
            + "resized, in the player and the mini player on their own. The seek bar can be made thicker or take another color, and the elapsed and total time under "
            + "it can be bigger or bold. A button at the top of the player can change the playback speed, and the last "
            + "song can play by itself when headphones connect or YouTube Music opens. Songs can fade in and out. Starting a mix from its button keeps the player "
            + "open instead of minimizing it. And the mini player can seek: a long press on its previous or next "
            + "button skips back or forward, and a drag along its progress line moves through the song.";
    static final String PLAYER_WHY = "A tidier player, set up the way you like it.";
    static final String ICONS_HELP = "On, the buttons under the song show only their icons, without "
            + "labels or counts, and move closer together. Off, they look as YouTube Music draws them. The "
            + "buttons change the next time they're built, for example on the next song.";
    static final String COVER_HELP = "On, the album art is hidden in the full player while a song plays. "
            + "Videos still show.";
    static final String MINI_COVER_HELP = "On, the mini player has no album art, and its title moves over "
            + "to close the gap. With Liquid Glass, the docked art is hidden instead.";
    static final String COVER_SIZE_HELP = "The size of the album art in the full player, for songs. Videos "
            + "keep their size, and so does album art shown across the whole top of the screen.";
    static final String MINI_COVER_SIZE_HELP = "The size of the album art in the mini player. YouTube Music's "
            + "is Default.";
    static final String SEEK_HELP = "How far a long press on the mini player's previous or next button "
            + "skips back or forward in the song. A tap still changes the song. The buttons come from the Liquid "
            + "Glass mini player, or from Morphe Patches' Miniplayer previous and next buttons.";
    static final String HOLD_SEEK_HELP = "On, holding the button keeps skipping, a little over twice a second, until "
            + "you let go. Off, one long press skips once.";
    static final String SEEK_NOTICE_HELP = "On, the small \"+10 s\" isn't shown over the player as a long press "
            + "skips. Dragging to seek still shows where the song is going.";
    static final String FULL_SEEK_HELP = "On, a long press on the previous and next buttons of the full player skips "
            + "too, by the same step. A tap still changes the song.";
    static final String BAR_COLOR_HELP = "The color of the part of the song that has played: on the seek bar in the "
            + "player, on the mini player's line, and on the ring around the Liquid Glass mini player's album art. "
            + "Custom is a color of your own, picked with its hue. YouTube Music is the app's own color.";
    static final String BAR_HUE_HELP = "Where the color sits around the color wheel: 0 is red, 120 green, 240 blue, "
            + "and back to red at 359.";
    static final String BUTTON_SIZE_HELP = "The size of play, previous, next, shuffle and repeat in the full player. "
            + "The row keeps its place, and Liquid Glass's discs grow and shrink with them.";
    static final String QUEUE_COVER_HELP = "How big the covers next to the songs in Up next are, with the list half "
            + "open or full. Large, Larger and Largest are a sixth, a third and a half bigger.";
    static final String SQUARE_ART_HELP = "YouTube Music shows some accounts the album art across the whole top of the "
            + "screen, behind the status bar and the buttons. On, the full player keeps the square, framed cover instead, "
            + "for songs and albums alike. Off, it's as YouTube Music has it, where a tap on the art also switches between the "
            + "two. If your player already has the square cover, nothing changes. It applies after a restart.";
    static final String DOUBLE_TAP_HELP = "On, a double tap on the middle of the album art switches to the song's video, "
            + "and back. It presses YouTube Music's own Song and Video switch above the art, so it only works where "
            + "that switch shows, and needs Premium where the switch does. YouTube Music likes a song on a double tap there: with this on "
            + "it never does, also for songs without a video. A double tap near the art's sides still skips 10 seconds.";
    static final String TITLE_ALBUM_HELP = "On, a tap on the song's title in the full player opens the album, single or "
            + "EP it's from, like Go to album in the song's menu. Songs without one, such as videos and your uploads, "
            + "keep YouTube Music's own tap. The artist's name works as before.";
    static final String MINI_SPIN_HELP = "On, the mini player's album art is a round record that turns while a song "
            + "plays and slows to a stop when you pause, with the song's progress as a ring around it. Videos stay as "
            + "they are. With battery saver on, or your phone's animations off, the ring shows but nothing turns.";
    static final String MINI_SAVE_HELP = "On, the mini player has a Save button where the cast button was. It opens "
            + "YouTube Music's Save to playlist list for the song that's on; nothing is saved until you pick a playlist. "
            + "You can still cast from the full player. The Liquid Glass mini player has no cast button, so this is for "
            + "YouTube Music's own mini player.";
    static final String SPEED_HELP = "On, the player has a button at the top left with the playback speed: tap it to "
            + "pick from 0.5× to 2×. The pitch stays the same. Podcasts keep YouTube Music's own speed button and "
            + "speed. Off, songs play at normal speed. Morphe Patches' Playback speed does the same: while it's on, this one "
            + "stays off.";
    static final String SPEED_MEMORY_HELP = "Every song plays all songs at the speed you last picked. Each song keeps "
            + "the speed you picked for that song, and plays the others at normal speed.";
    static final String AUTO_BLUETOOTH_HELP = "On, the last song plays when Bluetooth headphones, a speaker or a car "
            + "connect, even with YouTube Music closed. Never during a call, while something else plays, or on the "
            + "phone's speaker. Android 12 and up asks for the Nearby devices permission, which it needs to tell "
            + "YouTube Music about the connection.";
    static final String AUTO_WIRED_HELP = "On, the last song plays when you plug in a wired or USB headset while YouTube "
            + "Music is open, or in the background with its player in your notifications. Android doesn't tell a closed app "
            + "about a headset. Never during a call or while something else plays.";
    static final String AUTO_OPEN_HELP = "On, the last song plays when you open YouTube Music from its icon, on "
            + "whatever is connected, the phone's speaker included. Never during a call or while something else plays.";
    static final String AUTO_FOOTER = "Never during a call or while something else plays.";
    static final String DRAG_SEEK_HELP = "On, dragging sideways along the bottom edge of the mini player, "
            + "where its progress line is, moves through the song. A drag anywhere else still changes the song. The "
            + "Liquid Glass mini player has no line: hold the song's title, then drag sideways. A quick swipe on it "
            + "still changes the song.";
    static final String MIX_HELP = "On, tapping Mix (or any button under the song) never minimizes the "
            + "player: YouTube Music can drop to the mini player right after starting a mix. Swiping down or the "
            + "collapse button still close it as usual. For 2 seconds after a tap under the song, the system Back "
            + "button or gesture is refused too, so a stray Back doesn't close the player.";
    static final String TIMES_HELP = "The size of the elapsed and total time under the seek bar.";
    static final String TIME_BOLD_HELP = "The elapsed and total time in bold, like the song's title.";
    static final String PROGRESS_BAR_HELP = "How thick the seek bar is in the full player. While you drag "
            + "it, it grows a little more, as it does in YouTube Music. The round handle keeps its size.";
    static final String FADE_IN_HELP = "How long the volume takes to rise at the start of each song. Off, "
            + "songs start at full volume as usual.";
    static final String FADE_OUT_HELP = "How long the volume takes to fall at the end of each song, before "
            + "the next one starts.";
    static final String FADE_DEPTH_HELP = "How low the fades go: Soft to half the volume, Medium to a "
            + "quarter, Full to silence.";
    static final String FADE_OUTPUT_HELP = "What the fades are for. Always fades whatever the song plays on. "
            + "Bluetooth fades on Bluetooth headphones, speakers and cars, Headset on a wired headset, Both on "
            + "either. On anything else, like the phone's speaker, songs play at full volume.";
    static final String BUTTON_ORDER_FOOTER = "The order you like the buttons under the song in. Each song's "
            + "buttons follow it: one a song doesn't have is skipped, and one not listed here goes after these. It "
            + "changes the next time YouTube Music builds the buttons, usually on the next song.";
    static final String BUTTON_ORDER_HELP = "Hold a button by the handle on its right and drag it up or down the "
            + "list. Reset puts back YouTube Music's own order.";
    static final String DISLIKE_HELP = "On, the dislike button is left out of the like and dislike "
            + "button under the song, with no gap: like stays as a button of its own. It changes the next time "
            + "YouTube Music builds the buttons, usually on the next song.";

    private static final Setting.Condition NO_GLASS_MINI = () -> !LiquidGlassNavBarPatch.active();

    static final BooleanSetting ICON_ONLY = new BooleanSetting(Settings.ICON_ONLY_BUTTONS, "Icon-only buttons",
            "Under the song: like, lyrics, save, mix…").help(ICONS_HELP).then(PLAYER);
    static final BooleanSetting HIDE_DISLIKE = new BooleanSetting(Settings.HIDE_DISLIKE, "Hide dislike",
            "Like stays, on its own.").help(DISLIKE_HELP);
    static final BooleanSetting HIDE_PLAYER_COVER = new BooleanSetting(Settings.HIDE_PLAYER_COVER, "Hide album art",
            "Songs in the full player.")
            .help(COVER_HELP).then(PLAYER);
    static final ChoiceSetting COVER_SIZE = new ChoiceSetting(Settings.COVER_SIZE, "Album art size", "Songs in the full player.",
            PlayerTweaksPatch.COVER_SIZE_NAMES)
            .help(COVER_SIZE_HELP).usableIf(() -> !Settings.hidePlayerCover()).then(PLAYER);
    static final BooleanSetting SQUARE_ART = new BooleanSetting(Settings.SQUARE_ART, "Square album art",
            SquareArt.isHooked() ? "Instead of the full-screen one." : "Not available in this version of YouTube Music.")
            .help(SQUARE_ART_HELP).usableIf(SquareArt::isHooked).restart();
    static final ChoiceSetting QUEUE_COVER_SIZE = new ChoiceSetting(Settings.QUEUE_COVER_SIZE, "Covers in Up next", null,
            PlayerTweaksPatch.QUEUE_COVER_NAMES).help(QUEUE_COVER_HELP).then(PLAYER);
    static final ChoiceSetting BUTTON_SIZE = new ChoiceSetting(Settings.PLAYER_BUTTON_SIZE, "Button size",
            "Play, previous, next, shuffle and repeat.", PlayerTweaksPatch.BUTTON_SIZE_NAMES).help(BUTTON_SIZE_HELP).then(PLAYER);
    static final BooleanSetting COVER_DOUBLE_TAP = new BooleanSetting(Settings.COVER_DOUBLE_TAP,
            "Double tap for the video", "On the middle of the album art, and back.").help(DOUBLE_TAP_HELP);
    static final BooleanSetting TITLE_ALBUM = new BooleanSetting(Settings.TITLE_ALBUM, "Album from the title",
            "Tap the song's title to open it.").help(TITLE_ALBUM_HELP);
    private static final Setting.Condition OUR_SPEED = () -> !PlaybackSpeed.morpheOn();
    static final BooleanSetting SPEED_BUTTON = new BooleanSetting(Settings.SPEED_BUTTON, "Playback speed button",
            "At the top of the player.").help(SPEED_HELP).usableIf(OUR_SPEED).then(PLAYER);
    static final ChoiceSetting SPEED_MEMORY = new ChoiceSetting(Settings.SPEED_MEMORY, "Remember the speed for", null,
            PlaybackSpeed.MEMORY_NAMES).help(SPEED_MEMORY_HELP).usableIf(() -> OUR_SPEED.test() && Settings.speedButton())
            .then(PLAYER).notCounted();
    static final BooleanSetting AUTO_PLAY_BLUETOOTH = new BooleanSetting(Settings.AUTO_PLAY_BLUETOOTH,
            "When Bluetooth connects", "Headphones, a speaker or a car.").help(AUTO_BLUETOOTH_HELP)
            .then(AutoPlay::refreshBluetooth);
    static final BooleanSetting AUTO_PLAY_WIRED = new BooleanSetting(Settings.AUTO_PLAY_WIRED,
            "When a headset is plugged in", "While YouTube Music is open or in the background.").help(AUTO_WIRED_HELP)
            .then(AutoPlay::refresh);
    static final BooleanSetting AUTO_PLAY_OPEN = new BooleanSetting(Settings.AUTO_PLAY_OPEN,
            "When YouTube Music opens", "On the phone's speaker too.").help(AUTO_OPEN_HELP);
    static final BooleanSetting KEEP_ON_MIX = new BooleanSetting(Settings.KEEP_PLAYER_ON_MIX,
            "Keep the player open on Mix", "Mix and the buttons under the song.")
            .help(MIX_HELP);
    static final CustomSetting BUTTON_ORDER = new CustomSetting(Settings.KEY_BUTTON_ORDER, "Button order",
            "The buttons under the song, in your order.", Collections.<String>emptyList(),
            Settings::buttonOrder, v -> {
                @SuppressWarnings("unchecked") List<String> keys = (List<String>) v;
                Settings.setButtonOrder(keys);
            })
            .onWhen(() -> !Settings.buttonOrder().isEmpty())
            .words(() -> Settings.buttonOrder().isEmpty() ? "YouTube Music's" : "Yours")
            .help(BUTTON_ORDER_HELP).row(CustomRows::buttonOrder);
    static final BooleanSetting HIDE_MINI_COVER = new BooleanSetting(Settings.HIDE_MINI_COVER, "Hide album art",
            "In the mini player.")
            .help(MINI_COVER_HELP).then(MINI_PLAYER);
    static final ChoiceSetting MINI_COVER_SIZE = new ChoiceSetting(Settings.MINI_COVER_SIZE, "Album art size",
            "In the mini player.", PlayerTweaksPatch.MINI_COVER_SIZE_NAMES).help(MINI_COVER_SIZE_HELP).onlyIf(NO_GLASS_MINI)
            .usableIf(() -> !Settings.hideMiniCover()).then(PLAYER);
    static final ChoiceSetting MINI_SEEK = new ChoiceSetting(Settings.MINI_SEEK, "Long press previous or next",
            "Seeks back or forward in the song.", PlayerTweaksPatch.SEEK_NAMES).offAt(0)
            .help(SEEK_HELP).then(PLAYER);
    private static final Setting.Condition SEEKS = () -> Settings.miniSeek() != 0;
    static final BooleanSetting HOLD_TO_SEEK = new BooleanSetting(Settings.HOLD_TO_SEEK, "Keep seeking while held", null)
            .help(HOLD_SEEK_HELP).usableIf(SEEKS);
    static final BooleanSetting FULL_PLAYER_SEEK = new BooleanSetting(Settings.FULL_PLAYER_SEEK, "In the full player too",
            "A long press on its previous or next.").help(FULL_SEEK_HELP).usableIf(SEEKS).then(PLAYER);
    static final BooleanSetting HIDE_SEEK_NOTICE = new BooleanSetting(Settings.HIDE_SEEK_NOTICE, "Hide the seek notice",
            "The \"+10 s\" a long press shows.").help(SEEK_NOTICE_HELP).usableIf(SEEKS);
    static final BooleanSetting MINI_SPIN = new BooleanSetting(Settings.MINI_SPIN, "Spinning album art",
            "In the mini player.").help(MINI_SPIN_HELP).usableIf(() -> !Settings.hideMiniCover()).then(PLAYER);
    static final BooleanSetting MINI_SAVE = new BooleanSetting(Settings.MINI_SAVE, "Save instead of cast",
            "Opens YouTube Music's playlist list.").help(MINI_SAVE_HELP).onlyIf(NO_GLASS_MINI).then(PLAYER);
    static final BooleanSetting MINI_DRAG_SEEK = new BooleanSetting(Settings.MINI_DRAG_SEEK,
            "Drag the progress line to seek", "With Liquid Glass: hold the title, then drag.")
            .help(DRAG_SEEK_HELP);
    static final ChoiceSetting TIME_SIZE = new ChoiceSetting(Settings.TIME_SIZE, "Time size", null,
            PlayerTweaksPatch.TIME_SIZE_NAMES)
            .help(TIMES_HELP).then(PLAYER);
    static final BooleanSetting TIME_BOLD = new BooleanSetting(Settings.TIME_BOLD, "Bold text", null).help(TIME_BOLD_HELP).then(PLAYER);
    static final ChoiceSetting PROGRESS_BAR = new ChoiceSetting(Settings.PROGRESS_BAR, "Seek bar", null,
            PlayerTweaksPatch.PROGRESS_BAR_NAMES)
            .help(PROGRESS_BAR_HELP).then(PLAYER);
    static final ChoiceSetting SEEK_BAR_COLOR = new ChoiceSetting(Settings.SEEK_BAR_COLOR, "Seek bar color",
            "In the player and the mini player.", SeekBarColor.NAMES)
            .colors(i -> SeekBarColor.color(i, 0xFFFFFFFF)).help(BAR_COLOR_HELP).then(MINI_PLAYER);
    static final IntSetting SEEK_BAR_HUE = new IntSetting(Settings.SEEK_BAR_HUE, "Hue", null, 0, 359, "°",
            Settings.SEEK_BAR_HUE::set).live().help(BAR_HUE_HELP)
            .onlyWith(SEEK_BAR_COLOR, () -> Settings.seekBarColor() == SeekBarColor.CUSTOM, "Custom is chosen as the seek bar's color")
            .then(MINI_PLAYER);
    static final ChoiceSetting FADE_IN = new ChoiceSetting(Settings.FADE_IN, "Fade in", null,
            PlayerFade.FADE_IN_NAMES).help(FADE_IN_HELP).then(FADE);
    static final ChoiceSetting FADE_OUT = new ChoiceSetting(Settings.FADE_OUT, "Fade out", null,
            PlayerFade.FADE_OUT_NAMES).help(FADE_OUT_HELP).then(FADE);
    static final ChoiceSetting FADE_DEPTH = new ChoiceSetting(Settings.FADE_DEPTH, "Intensity", null,
            PlayerFade.DEPTH_NAMES).help(FADE_DEPTH_HELP)
            .usableIf(() -> Settings.fadeIn() != 0 || Settings.fadeOut() != 0).notCounted();
    static final ChoiceSetting FADE_OUTPUT = new ChoiceSetting(Settings.FADE_OUTPUT, "Fade on", null,
            PlayerFade.OUTPUT_NAMES).help(FADE_OUTPUT_HELP)
            .usableIf(() -> Settings.fadeIn() != 0 || Settings.fadeOut() != 0).then(FADE).notCounted();

    // endregion

    // region Notification tweaks

    static final String NOTIFICATION_TITLE = "Notification tweaks";
    static final String NOTIFICATION_DESCRIPTION = "Repeat instead of like in the playback notification, "
            + "and the album art can go.";
    static final String NOTIFICATION_WHAT = "Changes the playback notification, which is also the media "
            + "player on the lock screen and in quick settings. The repeat button takes the like button's place, "
            + "and works like the one in the app: off, repeat all, repeat one. The album art can be left out too, "
            + "with a plain color in its place: the song's own, black, dark gray or the system's.";
    static final String NOTIFICATION_WHY = "Repeat one tap away without opening the app, and a plainer "
            + "notification if you'd rather not have the cover there.";
    static final String REPEAT_HELP = "On, the repeat button shows where the like button was. Off, the "
            + "like button is back. The notification changes the next time it updates, for example on the next "
            + "song. Android 13 and up only: older versions build the notification's buttons "
            + "another way, and keep YouTube Music's own.";
    static final String NOTIFICATION_ART_HELP = "On, the album art is left out of the notification and "
            + "the lock screen's player. It changes the next time the notification updates, for example on the next "
            + "song. Both show the same picture (the system "
            + "takes it from one place), so it goes from both.";
    static final String ART_COLOR_HELP = "What the notification shows instead of the album art. Album color "
            + "is a plain background in the song's own color, picked from its art. Black and Dark gray are "
            + "fixed colors. System leaves it to your phone, which picks a color of its own (on some phones a bright "
            + "green).";

    static final BooleanSetting NOTIFICATION_REPEAT = new BooleanSetting(Settings.NOTIFICATION_REPEAT,
            "Repeat instead of like", "Android 13 and up.")
            .help(REPEAT_HELP);
    static final BooleanSetting NOTIFICATION_HIDE_ART = new BooleanSetting(Settings.NOTIFICATION_HIDE_ART, "Hide album art",
            "In the notification and on the lock screen.").help(NOTIFICATION_ART_HELP);
    static final ChoiceSetting NOTIFICATION_ART_COLOR;

    static {
        // Shown in their own order; the stored values stay as they were.
        int[] order = NotificationTweaksPatch.ART_COLOR_ORDER;
        String[] names = new String[order.length];
        for (int i = 0; i < order.length; i++) names[i] = NotificationTweaksPatch.ART_COLOR_NAMES[order[i]];
        NOTIFICATION_ART_COLOR = new ChoiceSetting(Settings.NOTIFICATION_ART_COLOR, "Instead of the album art", null, names).order(order)
                .help(ART_COLOR_HELP).usableIf(Settings::notificationHideArt).notCounted();
    }

    // endregion

    // region Lock screen art

    static final String LOCK_TITLE = "Lock screen art";
    static final String LOCK_DESCRIPTION = "The playing song's album art as your lock screen wallpaper, with rain, "
            + "snow or fireflies over it if you like.";
    static final String LOCK_WHAT = "Adds a live wallpaper to YouTube Music. While your phone is locked it shows the "
            + "album art of the song that's on, greyed while it's paused, and the rest of the time a picture you "
            + "pick. It can rain, snow or glow with fireflies over the album art.";
    static final String LOCK_WHY = "Your lock screen follows your music, without an app changing your wallpaper "
            + "behind your back: you set it once, and stop it by setting another.";

    static final String LOCK_WALLPAPER_HELP = "The patch adds a live wallpaper to YouTube Music: YouTube Music "
            + "album art. Tap Set and pick the lock screen in your phone's preview, or both screens if it doesn't "
            + "offer the lock screen alone. While your phone is locked it shows the album art of the song that's on, "
            + "greyed while it's paused. The rest of the time (the home screen, nothing on, YouTube Music closed) it "
            + "shows the picture below. Your own wallpaper is never changed, so to stop, set another wallpaper "
            + "in your phone's settings. While it's your wallpaper, YouTube Music keeps running in the background to "
            + "draw it.";
    static final String LOCK_PICTURE_HELP = "What the album art wallpaper shows on the home screen, and when "
            + "nothing is on: a picture you pick, or black. Apps can't read your wallpaper, so pick the same picture to keep your lock screen "
            + "as it was. YouTube Music keeps its own copy, so deleting the photo later doesn't change it.";
    static final String LOCK_ART_STYLE_HELP = "Blurred backdrop shows the album art in the middle, sharp, over a "
            + "blurred and darkened copy of it filling the screen. Fill the screen stretches the album art over the "
            + "whole screen, cutting off its sides.";

    static final String LOCK_ART_SIZE_HELP = "How wide the album art is, compared to your screen. Make it smaller if "
            + "notifications or the media player cover it.";
    static final String LOCK_ART_PLACE_HELP = "How far down your screen the middle of the album art is. Move it up or "
            + "down if notifications or the media player cover it.";
    static final String LOCK_ART_QUALITY_HELP = "Shows how the song that's on is played, for example Opus, 141 kbps, "
            + "48 kHz: the codec, the average bitrate and the sample rate YouTube Music's player reports. Nothing "
            + "shows when it doesn't report them, for example while casting.";

    static final CustomSetting LOCK_PREVIEW = new CustomSetting("notification_lock_wallpaper_preview", "Preview",
            null, false, () -> false, v -> {
            })
            .words(() -> NotificationTweaksPatch.lockWallpaperActive(Settings.context()) ? "On your lock screen"
                    : "Not set up yet")
            .row(CustomRows::lockPreview);
    static final CustomSetting LOCK_WALLPAPER = new CustomSetting("notification_lock_wallpaper", "Set as your lock screen wallpaper",
            null, false, () -> NotificationTweaksPatch.lockWallpaperActive(Settings.context()), v -> {
            })
            .onWhen(() -> NotificationTweaksPatch.lockWallpaperActive(Settings.context()))
            .words(() -> NotificationTweaksPatch.lockWallpaperActive(Settings.context()) ? "On: it's your wallpaper" : "Off")
            .notResettable().help(LOCK_WALLPAPER_HELP).icon("lock").row(CustomRows::lockWallpaper);
    static final CustomSetting LOCK_PICTURE = new CustomSetting("notification_lock_wallpaper_picture",
            "Pick your picture", null, false, () -> NotificationTweaksPatch.hasLockPicture(Settings.context()),
            v -> {
                if (v instanceof byte[]) NotificationTweaksPatch.restoreLockPicture(Settings.context(), (byte[]) v);
                else if (Boolean.FALSE.equals(v)) NotificationTweaksPatch.clearLockPicture(Settings.context());
            })
            .undoWith(() -> {
                byte[] picture = NotificationTweaksPatch.lockPictureBytes(Settings.context());
                return picture != null ? picture : (Object) false;
            })
            .words(() -> NotificationTweaksPatch.hasLockPicture(Settings.context()) ? "Picked" : "None: black")
            .help(LOCK_PICTURE_HELP).icon("image").row(CustomRows::lockPicture);
    static final ChoiceSetting LOCK_SCREEN_ART_STYLE = new ChoiceSetting(Settings.LOCK_SCREEN_ART_STYLE, "Style", null,
            NotificationTweaksPatch.LOCK_ART_STYLE_NAMES).help(LOCK_ART_STYLE_HELP).icon("blur").notCounted()
            .row(CustomRows::lockStyle)
            .then(activity -> NotificationTweaksPatch.lockWallpaperStyleChanged());
    private static final Setting.Condition LOCK_ART_SQUARE = () -> Settings.lockScreenArtStyle() == 0;
    static final IntSetting LOCK_ART_SIZE = new IntSetting(Settings.LOCK_ART_SIZE, "Album art size", null, 40, 100, "%",
            v -> {
                Settings.LOCK_ART_SIZE.set(v);
                NotificationTweaksPatch.lockWallpaperStyleChanged();
            })
            .live().help(LOCK_ART_SIZE_HELP).onlyWith(LOCK_SCREEN_ART_STYLE, LOCK_ART_SQUARE, "Blurred backdrop is chosen");
    static final IntSetting LOCK_ART_PLACE = new IntSetting(Settings.LOCK_ART_PLACE, "Album art position", null, 15, 85,
            "%", v -> {
                Settings.LOCK_ART_PLACE.set(v);
                NotificationTweaksPatch.lockWallpaperStyleChanged();
            })
            .live().help(LOCK_ART_PLACE_HELP).onlyWith(LOCK_SCREEN_ART_STYLE, LOCK_ART_SQUARE, "Blurred backdrop is chosen");
    static final BooleanSetting LOCK_ART_QUALITY = new BooleanSetting(Settings.LOCK_ART_QUALITY, "Show audio quality",
            "On the album art.")
            .help(LOCK_ART_QUALITY_HELP)
            .then(activity -> NotificationTweaksPatch.lockWallpaperStyleChanged());
    static final String LOCK_EFFECT_HELP = "An effect over the album art: rain falling, snow drifting, or fireflies "
            + "glowing. It shows only with the album art, never over your picture, and moves only while it's in "
            + "sight, so it costs nothing with the screen off.";
    static final ChoiceSetting LOCK_EFFECT = new ChoiceSetting(Settings.LOCK_WALLPAPER_EFFECT, "Effect", null,
            NotificationTweaksPatch.LOCK_EFFECT_NAMES).offAt(0).help(LOCK_EFFECT_HELP).icon("snow")
            .row(CustomRows::lockEffect)
            .then(activity -> NotificationTweaksPatch.lockWallpaperStyleChanged());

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

    static final BooleanSetting HIDE_HOME_BACKGROUND = new BooleanSetting(Settings.HIDE_HOME_BACKGROUND, HOME_TITLE,
            "The colored picture at the top of Home.").help(HOME_HELP).then(HOME_BACKGROUND);

    // endregion

    // region Hide Home shelves

    static final String SHELVES_TITLE = "Hide Home shelves";
    static final String SHELVES_DESCRIPTION = "Hides the shelves you pick from Home, and its speed dial "
            + "and Smart downloads prompts.";
    static final String SHELVES_WHAT = "Home is a stack of shelves YouTube Music picks for you, like Forgotten "
            + "favorites, Podcasts for you or Music videos for you. Each shelf you've seen is listed here by its title: switch "
            + "one on and it's gone from Home. The speed dial, the grid of tiles at the top, can go too.";
    static final String SHELVES_WHY = "A shorter Home with only the shelves you actually play from.";
    static final String SPEED_DIAL_HELP = "On, the speed dial (the grid of tiles at the top of Home, with your "
            + "pinned and recent music) is hidden. YouTube Music lays it out as a fixed grid, so it can only go as a "
            + "whole. Changes apply after YouTube Music restarts, or the next time Home loads: pull it down to refresh.";
    static final String SMART_DOWNLOADS_HELP = "On, Premium's prompts to turn on Smart downloads are "
            + "hidden: the banner in Your downloads on Home (when that's all the shelf has, the shelf goes too) and "
            + "the card with its song count slider in your downloads. Smart downloads can still be turned on in "
            + "YouTube Music's settings. The card changes right away, the banner on Home after YouTube Music "
            + "restarts, or the next time Home loads.";
    static final String YOUR_DOWNLOADS_HELP = "On, Home has no Your downloads shelf, with the playlists, "
            + "albums and songs on your phone. They stay downloaded, and in the Library. Changes apply after YouTube "
            + "Music restarts, or the next time Home loads: pull it down to refresh.";
    static final String SHELVES_FOOTER = "Shelves show up here once Home has shown them, by the title they "
            + "had. A shelf with a hidden title is hidden on Home only. Changes apply after YouTube "
            + "Music restarts, or the next time Home loads: pull it down to refresh.";

    static final BooleanSetting HIDE_SPEED_DIAL = new BooleanSetting(Settings.HIDE_SPEED_DIAL, "Hide speed dial",
            "The grid of tiles at the top.")
            .help(SPEED_DIAL_HELP).restart();
    static final BooleanSetting HIDE_YOUR_DOWNLOADS = new BooleanSetting(Settings.HIDE_YOUR_DOWNLOADS,
            "Hide Your downloads", "The shelf with your downloaded playlists.").help(YOUR_DOWNLOADS_HELP).restart();
    static final BooleanSetting HIDE_SMART_DOWNLOADS = new BooleanSetting(Settings.HIDE_SMART_DOWNLOADS,
            "Hide Smart downloads prompts", "Premium's banner and card.").help(SMART_DOWNLOADS_HELP).then(SHELVES)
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
    static final String LIBRARY_DESCRIPTION = "Search your downloads, keep your filter, and hide past searches and Liked songs.";
    static final String LIBRARY_WHAT = "YouTube Music can search your downloads itself, from a list of them it "
            + "keeps on your phone, but its servers leave that off for most people. This turns it on: search gets a "
            + "Downloads tab with the songs, albums and playlists you've downloaded that match. And the Library "
            + "keeps the filter you picked at its top (Playlists, Songs, Albums...) when you come back to it. Search can "
            + "also open without your past searches, and the Library can go without Liked songs.";
    static final String LIBRARY_WHY = "Find a downloaded song without scrolling through all of them, even "
            + "with no connection, and get back to your songs or albums in one tap.";
    static final String SEARCH_DOWNLOADS_HELP = "On, search has a Downloads tab, after YouTube Music restarts. Offline, search opens on it. "
            + "It takes a signed in account that has downloaded something. "
            + "Right after the restart, YouTube Music may need a moment to list your downloads "
            + "for it. Off, it's back to what YouTube Music's servers decide.";
    static final String REMEMBER_FILTER_HELP = "On, opening the Library from its tab after YouTube Music "
            + "restarts brings back the filter you last picked at its top. What's under the filters stays empty for the "
            + "moment that takes. Clear the filter to open it on everything again.";

    static final String SEARCH_START_HELP = "On, search opens empty: no past searches, and none of YouTube Music's "
            + "suggestions under them, like new music videos. As you type, its suggestions show as usual, past "
            + "searches that match among them. Your search history itself isn't changed.";
    static final String LIKED_SONGS_HELP = "On, Liked songs isn't among the playlists in the Library. The playlist and "
            + "your likes stay as they are. Changes show the next time the Library loads: pull it down to refresh, or "
            + "restart YouTube Music.";

    static final BooleanSetting HIDE_SEARCH_START = new BooleanSetting(Settings.HIDE_SEARCH_START,
            "Hide past searches", "And the suggestions as search opens.").help(SEARCH_START_HELP).then(SEARCH_START);
    static final BooleanSetting HIDE_LIKED_SONGS = new BooleanSetting(Settings.HIDE_LIKED_SONGS,
            "Hide Liked songs", "In the Library.").help(LIKED_SONGS_HELP).restart();
    static final BooleanSetting SEARCH_DOWNLOADS = new BooleanSetting(Settings.SEARCH_DOWNLOADS,
            "Search in downloads", "A Downloads tab in search.").help(SEARCH_DOWNLOADS_HELP).restart();
    static final BooleanSetting REMEMBER_FILTER = new BooleanSetting(Settings.REMEMBER_LIBRARY_FILTER,
            "Remember the filter", "The Library opens with your last chip.").help(REMEMBER_FILTER_HELP);

    // endregion

    // region List cover size

    static final String LIST_COVERS_TITLE = "List cover size";
    static final String LIST_COVERS_DESCRIPTION = "Bigger covers next to the songs in your playlists.";
    static final String LIST_COVERS_WHAT = "Songs in a playlist, and the rows of other lists built the same "
            + "way like the library's, have a small cover on their left. This makes it bigger, and each row grows to "
            + "fit it. Rows in carousels, in search results and in the Up next queue keep their size.";
    static final String LIST_COVERS_WHY = "Covers you can actually make out while scrolling.";
    static final String LIST_COVERS_HELP = "How big the covers on the left of songs in lists are. Off "
            + "keeps YouTube Music's own size; Large, Larger and Largest are a sixth, a third and a half bigger.";

    static final ChoiceSetting LIST_COVER_SIZE = new ChoiceSetting(Settings.LIST_COVER_SIZE, "Cover size",
            "Next to the songs in lists.", ListCoverSizePatch.SIZE_NAMES).offAt(0).help(LIST_COVERS_HELP);

    // endregion

    // region Custom logo

    static final String LOGO_TITLE = "Custom logo";
    static final String LOGO_DESCRIPTION = "Another color, name or size for the logo on Home, or none at all.";
    static final String LOGO_WHAT = "Changes the YouTube Music logo in the top left of Home: its color, the name next to "
            + "it (in the same font), and its size. It can also show without the name, without the round mark, or not "
            + "at all. A long press on its spot opens this menu either way.";
    static final String LOGO_WHY = "Your own name and color at the top of Home, or a cleaner bar.";
    static final String LOGO_SHOW_HELP = "Logo and name is how YouTube Music has it. Nothing leaves the spot empty: a long "
            + "press there still opens this menu.";
    static final String LOGO_COLOR_HELP = "The color of the round mark. Custom is a color of your own, picked with its hue.";
    static final String LOGO_HUE_HELP = "Where the color sits around the color wheel: 0 is red, 120 green, 240 blue, and "
            + "back to red at 359.";
    static final String LOGO_NAME_HELP = "What the logo says, up to 16 letters. Leave it empty for YouTube Music's own.";
    static final String LOGO_FOOTER = "While Morphe Patches' Custom header logo is chosen, theirs shows.";

    static final ChoiceSetting LOGO_SHOW = new ChoiceSetting(Settings.LOGO_SHOW, "Show", null, CustomLogoPatch.SHOW_NAMES)
            .help(LOGO_SHOW_HELP).then(LOGO);
    static final CustomSetting LOGO_NAME = new CustomSetting(Settings.KEY_LOGO_NAME, "Name", null, "",
            Settings::logoName, v -> Settings.setLogoName((String) v))
            .onWhen(() -> !Settings.logoName().isEmpty())
            .words(() -> Settings.logoName().isEmpty() ? CustomLogoPatch.OWN_NAME : Settings.logoName())
            .help(LOGO_NAME_HELP).usableIf(() -> Settings.logoShow() == 0 || Settings.logoShow() == 2)
            .row(CustomRows::logoName).then(LOGO);
    static final ChoiceSetting LOGO_COLOR = new ChoiceSetting(Settings.LOGO_COLOR, "Color", null, CustomLogoPatch.COLOR_NAMES)
            .colors(CustomLogoPatch::color).help(LOGO_COLOR_HELP).usableIf(() -> Settings.logoShow() != 3).then(LOGO);
    static final IntSetting LOGO_HUE = new IntSetting(Settings.LOGO_HUE, "Hue", null, 0, 359, "°",
            Settings.LOGO_HUE::set).live().help(LOGO_HUE_HELP)
            .onlyWith(LOGO_COLOR, () -> Settings.logoColor() == CustomLogoPatch.CUSTOM, "Custom is chosen as the logo's color")
            .then(LOGO);
    static final BooleanSetting LOGO_NAME_COLORED = new BooleanSetting(Settings.LOGO_NAME_COLORED, "Color the name too", null)
            .usableIf(() -> Settings.logoShow() == 0 || Settings.logoShow() == 2).then(LOGO);
    static final ChoiceSetting LOGO_SIZE = new ChoiceSetting(Settings.LOGO_SIZE, "Size", null, CustomLogoPatch.SIZE_NAMES)
            .usableIf(() -> Settings.logoShow() != 3).then(LOGO);

    // endregion

    // region The menu's own

    static final String MENU_BUTTON_HELP = "Long-press the YouTube Music logo in the top left of Home to open this "
            + "menu. Switch this off to drop the button from the top bar and save room.";

    /** The menu's button in Home's top bar. */
    static final BooleanSetting MENU_BUTTON_SETTING = new BooleanSetting(Settings.MENU_BUTTON, "Button in the top bar",
            "Long-press the logo on Home either way.")
            .help(MENU_BUTTON_HELP).then(MENU_BUTTON);

    // endregion

    private static List<PatchSettings> all;

    /** Every patch with settings, in the menu's order, included or not. */
    public static synchronized List<PatchSettings> all() {
        if (all != null) return all;
        List<PatchSettings> list = new ArrayList<>();

        list.add(new PatchSettings(GLASS_TITLE, GLASS_DESCRIPTION, Icons.Glyph.GLASS, INDIGO,
                LiquidGlassNavBarPatch::isIncluded)
                .managerName("Liquid Glass navigation bar")
                .about(GLASS_WHAT, GLASS_WHY)
                .groups(() -> Arrays.asList(new SettingsGroup(null, null, GLASS_LOOK, GLASS_STYLE),
                        new SettingsGroup(null, Settings.lightweightGlass() ? "The blur needs Full Liquid Glass." : null,
                                BOTTOM_BLUR, EDGE_ONLY),
                        new SettingsGroup(null, jellyFooter(), JELLY)))
                .status(() -> LiquidGlassNavBarPatch.standingDown() ? "Off"
                        : Settings.lightweightGlass() ? "Lightweight" : "Full")
                .resetNote("The glass goes back to Lightweight and its standard look, with Jelly mode on."));

        list.add(new PatchSettings(ASK_TITLE, ASK_DESCRIPTION, Icons.Glyph.NO_ASK_MUSIC, GRAPHITE,
                HideAskMusicPatch::isIncluded)
                .managerName("Hide Ask Music button")
                .about(ASK_WHAT, ASK_WHY)
                .master(HIDE_ASK_MUSIC));

        list.add(new PatchSettings(COLOR_TITLE, COLOR_DESCRIPTION, Icons.Glyph.DROP, ORANGE,
                PlayerColorPatch::isIncluded)
                .managerName("Disable dynamic player color")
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
                .groups(new SettingsGroup("Player", null, ICON_ONLY, HIDE_DISLIKE, HIDE_PLAYER_COVER, SQUARE_ART, COVER_SIZE,
                                COVER_DOUBLE_TAP, TITLE_ALBUM, BUTTON_SIZE, QUEUE_COVER_SIZE, KEEP_ON_MIX),
                        new SettingsGroup(null, BUTTON_ORDER_FOOTER, BUTTON_ORDER),
                        new SettingsGroup("Mini player", null, HIDE_MINI_COVER, MINI_COVER_SIZE, MINI_SPIN,
                                MINI_SAVE, MINI_DRAG_SEEK),
                        new SettingsGroup("Long press to seek", null, MINI_SEEK, HOLD_TO_SEEK, FULL_PLAYER_SEEK, HIDE_SEEK_NOTICE),
                        new SettingsGroup("Seek bar and times", "The seek bar and the elapsed and total time under it.",
                                PROGRESS_BAR, SEEK_BAR_COLOR, SEEK_BAR_HUE, TIME_SIZE, TIME_BOLD),
                        new SettingsGroup("Speed", null, SPEED_BUTTON, SPEED_MEMORY),
                        new SettingsGroup("Play the last song", AUTO_FOOTER, AUTO_PLAY_BLUETOOTH, AUTO_PLAY_WIRED, AUTO_PLAY_OPEN),
                        new SettingsGroup("Fade", "The volume rises at the start of each song and falls at its end. A fade in can be up to 5 seconds, a fade out up to 8.",
                                FADE_IN, FADE_OUT, FADE_DEPTH, FADE_OUTPUT))
                .alsoReset(Settings::forgetSpeeds)
                .afterReset(PLAYER)
                .resetNote("The album art shows again at its own size and as YouTube Music shows it, the buttons get their labels back and go "
                        + "back to their own order, dislike shows again, the seek bar and the times go back to their default size, weight and color, "
                        + "songs don't fade, play at normal speed and don't start by themselves, the player stays open on Mix, and the mini player seeks 10 s on a long "
                        + "press, and with a drag along its progress line."));

        list.add(new PatchSettings(NOTIFICATION_TITLE, NOTIFICATION_DESCRIPTION, Icons.Glyph.BELL, RED,
                NotificationTweaksPatch::isIncluded)
                .about(NOTIFICATION_WHAT, NOTIFICATION_WHY)
                .groups(new SettingsGroup(null, "The notification picks up changes the next time it updates, for "
                        + "example on the next song.", NOTIFICATION_REPEAT, NOTIFICATION_HIDE_ART,
                        NOTIFICATION_ART_COLOR))
                .resetNote("Repeat goes back to on, the album art shows again, and the notification's color goes back to Album color."));

        list.add(new PatchSettings(LOCK_TITLE, LOCK_DESCRIPTION, Icons.Glyph.PICTURE, SystemColors.PURPLE,
                NotificationTweaksPatch::isIncluded)
                .managerName("Notification tweaks")
                .about(LOCK_WHAT, LOCK_WHY)
                // The size and the position right under the preview, which follows them as they're dragged.
                .groups(new SettingsGroup(null, null, LOCK_PREVIEW, LOCK_ART_SIZE, LOCK_ART_PLACE),
                        new SettingsGroup("Set up", "The album art shows while your phone is locked and a song "
                                + "plays, greyed while it's paused. Your picture shows the rest of the time.",
                                LOCK_PICTURE, LOCK_WALLPAPER),
                        new SettingsGroup("Album art", null, LOCK_SCREEN_ART_STYLE, LOCK_ART_QUALITY),
                        new SettingsGroup("Effect", "Over the album art, while it shows. Your picture stays still.", LOCK_EFFECT))
                .status(() -> NotificationTweaksPatch.lockWallpaperActive(Settings.context()) ? "On" : "Off")
                .resetNote("Your picture is removed (black when nothing plays), the album art goes back to Blurred "
                        + "backdrop at its own size and position, and the audio quality and the effect go off. The wallpaper stays: to stop it, set another wallpaper in "
                        + "your phone's settings."));

        list.add(new PatchSettings(HOME_TITLE, HOME_DESCRIPTION, Icons.Glyph.HOME, GREEN,
                HomeBackgroundPatch::isIncluded)
                .about(HOME_WHAT, HOME_WHY)
                .master(HIDE_HOME_BACKGROUND));

        list.add(new PatchSettings(SHELVES_TITLE, SHELVES_DESCRIPTION, Icons.Glyph.SHELVES, TEAL,
                HomeShelvesPatch::isIncluded)
                .about(SHELVES_WHAT, SHELVES_WHY)
                .groups(() -> Arrays.asList(
                        new SettingsGroup(null, null, HIDE_SPEED_DIAL, HIDE_YOUR_DOWNLOADS, HIDE_SMART_DOWNLOADS),
                        new SettingsGroup("Hide shelves", SHELVES_FOOTER, shelfSwitches())
                                .whenEmpty("None seen yet. Open Home and scroll through it, then come back.")))
                .status(() -> {
                    // Shelves, the speed dial and the Smart downloads prompts (hidden by default).
                    int hidden = Settings.hiddenShelves().size() + (Settings.hideSpeedDial() ? 1 : 0)
                            + (Settings.hideYourDownloads() ? 1 : 0) + (Settings.hideSmartDownloads() ? 1 : 0);
                    return hidden == 0 ? "Off" : Tr.f("%s hidden", hidden);
                })
                .alsoReset(Settings::showAllShelves)
                .afterReset(SHELVES)
                .resetNote("Every shelf, Your downloads and the speed dial show again, and the Smart downloads prompts stay hidden."));

        list.add(new PatchSettings(LIBRARY_TITLE, LIBRARY_DESCRIPTION, Icons.Glyph.LIBRARY, PINK,
                LibraryTweaksPatch::isIncluded)
                .about(LIBRARY_WHAT, LIBRARY_WHY)
                .groups(new SettingsGroup(null, "Search in downloads applies the next time YouTube Music starts.",
                        SEARCH_DOWNLOADS, REMEMBER_FILTER, HIDE_SEARCH_START, HIDE_LIKED_SONGS))
                // The filter noted goes too: the Library opens on everything again.
                .alsoReset(() -> Settings.setLibraryChip(-1, null))
                .resetNote("Search in downloads and Remember the filter go back to on, the filter noted is forgotten, and past "
                        + "searches and Liked songs show again."));

        list.add(new PatchSettings(LIST_COVERS_TITLE, LIST_COVERS_DESCRIPTION, Icons.Glyph.LIST_COVERS, PURPLE,
                ListCoverSizePatch::isIncluded)
                .about(LIST_COVERS_WHAT, LIST_COVERS_WHY)
                .groups(new SettingsGroup(null, "Lists pick up a new size as they're filled in again: scroll, or "
                        + "open them again.", LIST_COVER_SIZE))
                .status(() -> ListCoverSizePatch.SIZE_NAMES[Math.max(0, Math.min(ListCoverSizePatch.SIZE_NAMES.length - 1,
                        Settings.listCoverSize()))])
                .resetNote("The covers go back to Large."));

        list.add(new PatchSettings(LOGO_TITLE, LOGO_DESCRIPTION, Icons.Glyph.LOGO, SystemColors.PURPLE,
                CustomLogoPatch::isIncluded)
                .about(LOGO_WHAT, LOGO_WHY)
                .groups(new SettingsGroup(null, LOGO_FOOTER, LOGO_SHOW, LOGO_NAME, LOGO_COLOR, LOGO_HUE, LOGO_NAME_COLORED, LOGO_SIZE))
                .resetNote("YouTube Music's own logo is back."));

        all = Collections.unmodifiableList(list);
        return all;
    }

    /** The patches included in this build, in the menu's order. */
    public static List<PatchSettings> included() {
        List<PatchSettings> list = new ArrayList<>();
        for (PatchSettings patch : all()) if (patch.isIncluded()) list.add(patch);
        return list;
    }
}
