/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.Window;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.SettingsStatus;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Paints the bottom bar black in dark mode. Pinterest fills it with the same warm gray theme color
 * its menus, popovers and floating buttons use, so the color is changed on the bar's own views
 * rather than in the theme. Only opaque solid colors change: the bar's background, the plain row
 * that holds its tabs, each tab's rounded background where the bar shows its tabs apart, and the
 * search pill where a tab is one. Where those
 * tabs are frosted glass they have no fill, and the color Pinterest washes the glass with is
 * answered black instead. The search pill is the one see-through fill that changes: on a phone
 * that doesn't blur it carries that wash as its own fill. Gradients stay, so the shadow strip above
 * the bar and the scrim behind a floating bar keep their look (Transparent gesture bar clears that
 * scrim, below), and so do the icons, each tab's
 * outline and the selected-tab marker. The strip Pinterest draws behind the gesture handle keeps
 * its color under the bar, as it does stock, so only the tray of tabs turns black (#56). Pinterest
 * restyles a tab or the pill on its own, after a pin's menu closes or as search results come in,
 * and only that view redraws, so a bar on show is looked at again before each frame (#48).
 *
 * <p>The strip and the window's navigation bar band over it have a switch of their own, Black
 * gesture strip. With it on in dark mode both are black from the main screen's first frame (#48),
 * and the bar's draws find a strip Pinterest adds late. Transparent gesture bar wins over it.
 * Under Pinterest's launch logo the bands take the color of the logo's frame, so no line crosses
 * the launch screen. With Black bottom bar on in dark mode the main screen looks for its bar
 * before each frame as it starts, so the tabs are black on their first frame, and a bar under the
 * launch logo stays out of sight until the logo leaves (#48).
 *
 * <p>Transparent gesture bar and Transparent status bar let the page show through behind the
 * system bars. Pinterest answers its own see-through experiment for the gesture bar, yet on
 * Android 14 and older still gives the window opaque bar colors, so with either switch on each
 * window's bars are looked after before every frame: the window's band clear, Android's contrast
 * scrim off and Pinterest's own band there see-through, with the clock and icons kept readable.
 * With the switches off or paused nothing of the bars changes (#56, #59, #64). With Transparent
 * gesture bar on, the scrim Pinterest's see-through bar lays behind the gesture handle is cleared
 * too, so no dark band stays under the tabs (#70). A pin page with
 * Transparent status bar on also scrolls up under the clock: Pinterest's top inset moves from the
 * page to its list, and the floating back button bar moves down to where it was (#56). On Home, the
 * Search page and search results the pins scroll up behind the header and under the clock, with the
 * header and the first row where Pinterest puts them. A profile and the page a search is typed on
 * keep Pinterest's layout.
 *
 * <p>The comments sheet, a pin's menu and the Save to sheet carry the same gray, each behind its own switch. They are
 * painted as Pinterest finishes building them and again after their layout passes, on the views
 * that hold the fill and nothing else, so their text, icons and dividers stay as they are. A pin's
 * menu also shows See more and See less on rounded cards of their own, built before the sheet holds
 * them, so each card is painted as it's built and follows the pin menu's switch. Where Pinterest's
 * theme makes their gray see-through, they still turn black. The Save to sheet's board tiles and
 * its Profile tile are looked at before each of its frames, since Pinterest fills a tile's empty
 * slots as it binds the tile with no layout pass to catch it (#31). The Save to sheet Pinterest
 * opens as a list, and the sheet for picking a board's section, follow the Save to sheet's switch
 * too, with the reds in their search field kept (#48). The
 * strip behind the gesture handle draws over a sheet's last rows, so it is black while a black
 * sheet is open and gets its page's color back when the sheet leaves. The window's own navigation
 * bar band, drawn over the strip, goes with it. Pinterest colors both again whenever it likes, so
 * while a black sheet still wants them, their next frame turns them back. The comments screen
 * fills the window and leaves the band under the status bar to the window's own dark gray, so a
 * black screen also covers that band in black, drawn over the screen itself and gone with it.
 *
 * <p>The other sheets and menus that slide up carry the gray too, behind a switch of their own
 * (14.44.0, #39): Pinterest's Gestalt sheets (Create, a board's Board view and sort sheets, Add
 * collaborators) as each is set up, and its older lego menus (a board's Options, a profile's sort
 * menu) as each is built. A sheet with a switch of its own keeps it, so the Save to sheet, also a
 * Gestalt sheet, follows Black Save to sheet. The drawer a pin's chevron slides up follows the same
 * switch (14.45.0, #21). Their buttons and Create's tiles keep their gray. A last switch takes the gray bar that floats over a board, the filter buttons on a profile and the
 * empty header card on Edit board. The bar is a card whose tint changes. The filter buttons are
 * drawn by Compose with no fill on a view, so they're drawn through a layer that maps Pinterest's
 * dark grays to black and keeps white white.
 *
 * <p>This class is what the patches call, and each call is handed to the part that does the work:
 * {@link AmoledBottomBar}, {@link AmoledStrip} with {@link AmoledLaunch}, {@link AmoledSystemBars},
 * {@link AmoledPinPage}, {@link AmoledListPages}, {@link AmoledSheets} with {@link AmoledSaveTiles}, {@link AmoledBoards},
 * {@link AmoledButtons} and {@link AmoledToasts}. They paint through {@link AmoledPaint} and
 * {@link AmoledGrays}, and watch frames through {@link AmoledFrames}.
 */
public final class AmoledBlack {
    private AmoledBlack() {}

    /**
     * How long after Pinterest's main screen starts its window bands are watched while no bottom
     * bar has drawn. The bar's first frame takes about a second on a Galaxy S25 (#48); a screen
     * that never shows one, like signing in, is left to the bands' own keepers after this.
     */
    static final long START_HOLD_MS = 5000;
    private static boolean startWatched;

    /**
     * Called as Pinterest starts. On a cold start the window's navigation bar band and the strip
     * behind the gesture handle show Pinterest's gray until the bottom bar's first frame, so with
     * Black gesture strip on the main screen is watched from its start (#48). Each screen's window
     * is handed over as it starts too, for the bottom bar's first frame and the see-through bars.
     */
    public static void install(Context context) {
        try {
            if (startWatched || !(context instanceof Application) || !SettingsStatus.amoledBlack()) return;
            ((Application) context).registerActivityLifecycleCallbacks(new StartWatcher());
            startWatched = true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "main screen start", failure);
        }
    }

    /**
     * Pinterest's main screen is starting. In dark mode with Black gesture strip on and no bar in
     * its window yet, its bands turn black before each frame until the bar draws or the hold runs out.
     */
    static void mainScreenStarting(Activity activity) {
        try {
            if (activity == null || !"MainActivity".equals(activity.getClass().getSimpleName())) return;
            View root = activity.getWindow() == null ? null : activity.getWindow().peekDecorView();
            if (root == null) return;
            AmoledStrip.bandsStarting(root);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "main screen start", failure);
        }
    }

    /**
     * Called as each of Pinterest's screens starts. With Transparent gesture bar or Transparent
     * status bar on, its window's system bars are looked after from then on (#56, #59). With Black
     * bottom bar on in dark mode, the main screen looks for its bar before each frame, so the bar is
     * black on its first (#48).
     */
    static void windowStarting(Activity activity) {
        try {
            Window window = activity == null ? null : activity.getWindow();
            View root = window == null ? null : window.peekDecorView();
            if (root == null) return;
            AmoledSystemBars.windowStarting(window, root);
            AmoledListPages.wake();
            AmoledBottomBar.barStarting(activity, root);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "window start", failure);
        }
    }

    /** Hands each of Pinterest's screens to [mainScreenStarting] and [windowStarting] as it starts. */
    private static final class StartWatcher implements Application.ActivityLifecycleCallbacks {
        @Override public void onActivityStarted(Activity activity) {
            mainScreenStarting(activity);
            windowStarting(activity);
        }

        @Override public void onActivityCreated(Activity activity, Bundle saved) {}
        @Override public void onActivityResumed(Activity activity) {}
        @Override public void onActivityPaused(Activity activity) {}
        @Override public void onActivityStopped(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
        @Override public void onActivityDestroyed(Activity activity) {}
    }

    /**
     * Called as the bar starts drawing its children. A ViewGroup with no background of its own skips
     * draw() but never dispatchDraw(). The tab row draws after this, so its fill changes in the same
     * frame. The bar's own background was drawn already, and setColor asks for the next frame.
     */
    public static void bottomBar(View bar) {
        AmoledBottomBar.bottomBar(bar);
    }

    /**
     * Pinterest's frosted-glass view is about to wash its blurred backdrop with a color, the last
     * thing it draws on every frame. Where the bar's tabs and search pill are glass, that wash is
     * their gray. Glass under a bottom bar is washed black in dark mode with the switch on. Any
     * other glass, and the bar's own with the switch off or paused, keeps Pinterest's color.
     */
    public static int blurFill(View glass, int color) {
        return AmoledBottomBar.blurFill(glass, color);
    }

    /**
     * Called with the comments screen as Pinterest finishes building it. The sheet that slides up,
     * the bar that holds the reply box and the comment floating over the list each carry the gray.
     * So do the two reactions headers, the one above the list and the one laid over its top, which
     * Pinterest shows while the comments load and hides once they're in, in a gray of their own
     * (#222226 on a video pin, #12). The quick replies above the reply box (the emoji and "Love it!"
     * buttons) are small buttons in that same gray, a rounded shape under a ripple (14.43.0, #21).
     * Pinterest adds them to their row after the screen is built and swaps them out as it likes,
     * so each one is painted on the screen's layout passes.
     */
    public static void comments(View sheet) {
        AmoledSheets.comments(sheet);
    }

    /**
     * Called with a pin's menu as Pinterest finishes building it, before it is shown. Its rounded
     * header and the scrolling list under it carry the gray.
     */
    public static void pinMenu(View sheet) {
        AmoledSheets.pinMenu(sheet);
    }

    /**
     * Called with the Save to sheet as its fragment starts laying it out, before the sheet has its
     * background. The sheet that slides up carries the gray as a two-layer drawable, a rounded card
     * while it's part way up and a square one all the way up (14.44.0), and its header can take a
     * gray of its own. Both arrive after this call, so they turn black on the sheet's layout passes.
     * The footer row holding the red Create new board button has a gray of its own (#222226 on a
     * Galaxy S25, 14.44.0), set as a plain color when the footer is built. Its board tiles and its
     * Profile tile follow before each of its frames.
     */
    public static void saveSheet(View sheet) {
        AmoledSheets.saveSheet(sheet);
    }

    /**
     * Called with the Save to sheet Pinterest opens as a list, and with the sheet for picking one of
     * a board's sections, as each one's view is built (#48, Android 15). Their background, header,
     * list, empty-state footer and loading frame carry the gray, as plain colors or a rounded card.
     * The search field at the top carries it as a shape and as the tints of its parts, and only its
     * grays turn black: a part Pinterest tints light red keeps its red, and the red Create board
     * button sits outside every view painted here. The Create board row Pinterest pins under the
     * list once its boards load (create_board_cell_id, a plain color) comes after this call, and
     * turns black on the sheet's next layout pass (#67).
     */
    public static void listSaveSheet(View sheet) {
        AmoledSheets.listSaveSheet(sheet);
    }

    /**
     * Called with a pin page's whole view first thing in its onViewCreated, before Pinterest pads it
     * for the status bar. With Transparent status bar on, the pin scrolls up under the clock (#56):
     * Pinterest's top inset moves off the page onto the top padding of the list inside it, which the
     * list draws past, and the floating bar with the back button, the gradient behind it and the
     * "..." button move down by as much. The page looks as Pinterest lays it out until it scrolls.
     */
    public static void pinPage(View page) {
        AmoledPinPage.pinPage(page);
    }

    /**
     * Called with the whole view of Home, the Search page and each kind of search results first
     * thing in its onViewCreated (14.47.0). With Transparent status bar on, the page's list of pins
     * goes up behind the header to the top of the screen, padded by as much, so its first row rests
     * where Pinterest puts it and its pins scroll under the clock (#56). The header stays in place
     * with a see-through fill, and its tabs and buttons take every touch on them. A page is kept in
     * mind with the switch off too, since Home is built once, but its frames are only watched with it on.
     */
    public static void listPage(View page) {
        AmoledListPages.listPage(page);
    }

    /**
     * Called with each of Pinterest's Gestalt sheets as it's set up, the whole sheet already built:
     * Create, a board's Board view and sort sheets, Add collaborators and the others that slide up
     * (14.44.0, #39). The sheet is a rounded card in the gray, and the footer holding its buttons
     * carries it too (#222226 on a Galaxy S22). Add collaborators shows the board as a card in the
     * see-through secondary gray, which reads as the sheet's gray over the sheet and as #222226 over
     * black (Galaxy S25), so it turns black with the sheet. The buttons and Create's tiles keep their
     * own gray. The Save to sheet and the comments sheet hand themselves over first, and a sheet
     * handed over by its own switch, or one inside or around it, keeps that switch.
     */
    public static void gestaltSheet(View sheet) {
        AmoledSheets.gestaltSheet(sheet);
    }

    /**
     * Called with each of Pinterest's lego menus right after it becomes a menu: a board's Options,
     * the sort menus on a profile and the others built the older way (14.44.0, #39). The menu is
     * itself a rounded card in the gray, around a scrolling list and the row that holds Close. Its
     * own fills arrive later in the build, so they turn black on its layout passes. The Close button
     * keeps its gray.
     */
    public static void legoModal(View menu) {
        AmoledSheets.legoModal(menu);
    }

    /**
     * Called with the drawer a pin's chevron slides up, as soon as its layout is inflated (14.45.0,
     * #21). The sheet and the strip with its drag handle are rounded shapes in the sheet's gray, the
     * footer holds Visit site and Save, and a fade runs from the gray to clear above the footer. The
     * buttons keep their gray.
     */
    public static void pinDetails(View drawer) {
        AmoledSheets.pinDetails(drawer);
    }

    /**
     * Called with the bar that floats over a board (Organize, Add and the others) right after it
     * becomes a card (14.44.0, #39). A card's rounded fill takes the color of a tint over it, so the
     * tint is what changes, and off, Pause or light mode give back the tint it had, none included.
     */
    public static void boardToolBar(View bar) {
        AmoledBoards.boardToolBar(bar);
    }

    /**
     * Called with each of the filter buttons on a profile (the sort button, Group, Private and the
     * rest) right after it becomes a Compose view (14.44.0, #39). Compose puts Pinterest's button
     * toggles in later, each a rounded fill under a tint, so each button's tint is what changes:
     * Pinterest's dark grays go black and a picked button's white stays white. A row on show
     * checks its buttons before each frame, since Pinterest tints a button again when it's picked.
     * Their labels and icons keep their look.
     */
    public static void profileFilters(View row) {
        AmoledBoards.profileFilters(row);
    }

    /**
     * Called with a board's header image right after it becomes a layout, before its views are in.
     * With no image picked, Edit board shows the header as an empty card in Pinterest's secondary
     * gray (#333339 over the page at night, 14.44.0, #39), the color behind the image and behind its blurred
     * copy. Both turn black on the header's layout passes. A picked image draws over that color, and
     * the wash Pinterest lays over a picked image stays.
     */
    public static void boardHeader(View header) {
        AmoledBoards.boardHeader(header);
    }

    /**
     * Called with every Gestalt button right after Pinterest styles it, at the same spot Hide closeup
     * buttons hands the Save button over, in whichever order the two patches went in (#48). With
     * Black buttons on in dark mode, a button Pinterest fills with
     * one of its dark grays, such as Message, Edit profile and Following on a profile, takes that
     * gray through the levels curve the way the profile filters do, so its fill turns black and its
     * label stays. Red, white and see-through buttons keep their look, and so does a button wearing
     * the Save color. Pinterest puts its colors on only when they change, so off, Pause or light mode
     * give Pinterest's own tint back on the button's next look.
     */
    public static void gestaltButton(View button) {
        AmoledButtons.gestaltButton(button);
    }

    /**
     * Called with each of Pinterest's search guides, the chips over search results such as Filter
     * and the rows of suggested searches, right after Pinterest puts its look on (#48). The chip's
     * fill is a shape of its own in Pinterest's secondary gray, sometimes under an outline in a
     * layer. With Black buttons on in dark mode, a fill in one of Pinterest's dark grays turns pure
     * black ({@link AmoledGrays.BlackFill}) and the chip's text and icons stay. A picked chip's light
     * fill, a colored one and a gradient keep their look. Pinterest builds a new shape each time the
     * chip changes, and off, Pause or light mode give the gray back on its next look.
     */
    public static void searchGuide(View guide) {
        AmoledButtons.searchGuide(guide);
    }

    /**
     * Called with the rounded row a suggested search sits on in a "Refine your search" list, its
     * picture and text inside, right after Pinterest gives the row its background (14.45.0, #48).
     * The row is a shape in Pinterest's opaque scrim gray (#3A3A36 on a Galaxy S22) loaded from a
     * resource, which every row shares until one is made its own. With Black buttons on in dark
     * mode, a fill in one of Pinterest's dark grays turns pure black ({@link AmoledGrays.BlackFill})
     * and the picture and text stay. Pinterest keeps each row and reuses it as the results scroll, so
     * the row is looked at again on its layout passes, where off, Pause or light mode give the gray back.
     */
    public static void searchBubble(View row) {
        AmoledButtons.searchBubble(row);
    }

    /**
     * Called with the account card at the top of Pinterest's own settings (Your account: your photo,
     * name, View profile and Share profile) right after Pinterest builds it (14.45.0, #48). The card
     * is an androidx CardView in Pinterest's subtle gray (#242421 on a Galaxy S22), drawn by
     * CardView's own rounded shape, which takes a tint, so with Black buttons on in dark mode a
     * black tint turns the card black and keeps its corners. Its two buttons are Black buttons' own.
     * The card is looked at again on its layout passes, where off, Pause or light mode give the gray back.
     */
    public static void settingsCard(View card) {
        AmoledButtons.settingsCard(card);
    }

    /**
     * Called with each card a pin's menu shows See more or See less on, as Pinterest builds it. The
     * card is a rounded shape in Pinterest's secondary gray under a ripple. Seen on 14.42.0 (#21),
     * where some of Pinterest's themes make that gray see-through, so the sheet's own color shows
     * through it as a lighter gray. A see-through card turns black too.
     */
    public static void pinMenuCard(View card) {
        AmoledSheets.pinMenuCard(card);
    }

    /**
     * Called with each toast as Pinterest's container builds it, before it's shown. Every toast is
     * a new view, so nothing has to go back when the switch goes off. In dark mode Pinterest's toast
     * is white with dark words, so the words and icons turn white with it. A picture, an avatar and
     * a button keep their own colors.
     */
    public static void toast(View toast) {
        AmoledToasts.toast(toast);
    }
}
