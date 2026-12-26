/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.time.Duration;
import java.util.Locale;

import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.shadows.ShadowMediaPlayer;
import org.robolectric.shadows.ShadowToast;
import org.robolectric.shadows.util.DataSource;

import app.hushpinterest.extension.pinterest.settings.Settings;

/**
 * Lets tests in other packages name the class the save toast hook treats as a save toast, and hand
 * over closeup rows wearing ids Pinterest's resources would give them.
 */
public final class UiHooksForTests {
    private UiHooksForTests() {}

    /**
     * Has the app look like one patched with a picked launch logo, which keeps Pinterest's launch
     * theme beside its own. False puts Android's lookup back.
     */
    public static void logoPickedWhenPatching(boolean picked) {
        SplashLogo.splash = !picked ? new SplashLogo.AndroidSplash() : new SplashLogo.Splash() {
            @Override public int theme(Activity activity) { return 1; }

            @Override public int stock(Context context) { return 2; }

            @Override public void use(Activity activity, int theme) { }
        };
    }

    private static Resources naming(Context context, String name) {
        Resources original = context.getResources();
        return new Resources(context.getAssets(), original.getDisplayMetrics(), original.getConfiguration()) {
            @Override public String getResourceEntryName(int id) { return name; }
        };
    }

    /** A view wearing the id Pinterest's layouts give it. */
    public static View named(String name) {
        Context context = RuntimeEnvironment.getApplication();
        Resources resources = naming(context, name);
        View view = new View(context) {
            @Override public Resources getResources() { return resources; }
        };
        view.setId(View.generateViewId());
        return view;
    }

    /** A frame wearing the id Pinterest's layouts give it. */
    public static FrameLayout namedFrame(String name) {
        Context context = RuntimeEnvironment.getApplication();
        Resources resources = naming(context, name);
        FrameLayout frame = new FrameLayout(context) {
            @Override public Resources getResources() { return resources; }
        };
        frame.setId(View.generateViewId());
        return frame;
    }

    /** Screens the bottom bar's navigation can report, by the names the hook goes by. */
    public enum Screen { SEARCH_LANDING, HOME_FEED, SEARCH_TYPEAHEAD_TOP }

    private enum NavigationTab { SEARCH, HOME }

    /**
     * A window with the bottom bar's tabs and the Search page's header holding its search bar, whose
     * text has no click of its own until a test gives it one.
     */
    public static final class SearchWindow {
        public final FrameLayout root = namedFrame("content");
        public final FrameLayout bar = namedFrame("bottom_bar");
        public final View searchTab = named("search_tab");
        public final View homeTab = named("home_tab");
        public final FrameLayout field = namedFrame("header_static_search_bar");
        public final View text = named("static_search_text");
        public final FrameLayout holder = namedFrame("header_content");
        public final FrameLayout header;
        public boolean takesTouches = true;
        public int downs;
        public int ups;
        public float x;
        public float y;

        public SearchWindow() {
            this("header_bar");
        }

        /** The header goes by [headerName]: header_bar on most phones, static_search_bar on a Galaxy S22 (#63). */
        public SearchWindow(String headerName) {
            Context context = RuntimeEnvironment.getApplication();
            Resources resources = naming(context, headerName);
            header = new FrameLayout(context) {
                @Override public Resources getResources() { return resources; }
                @Override public boolean dispatchTouchEvent(MotionEvent event) {
                    x = event.getX();
                    y = event.getY();
                    if (event.getActionMasked() == MotionEvent.ACTION_DOWN) downs++;
                    if (event.getActionMasked() == MotionEvent.ACTION_UP) ups++;
                    return takesTouches;
                }
            };
            header.setId(View.generateViewId());
            field.addView(text);
            holder.addView(field);
            header.addView(holder);
            root.addView(header);
            bar.addView(searchTab);
            bar.addView(homeTab);
            root.addView(bar);
            InterfaceControls.bindNavigation(searchTab, NavigationTab.SEARCH);
            InterfaceControls.bindNavigation(homeTab, NavigationTab.HOME);
            holder.layout(10, 20, 410, 120);
            field.layout(30, 40, 230, 80);
            text.layout(0, 0, 200, 40);
            bar.layout(0, 500, 400, 560);
        }

        /** Presses [tab] while the bottom bar's navigation reports [screen]. */
        public int press(View tab, Object screen) {
            InterfaceControls.searchLocationForTests = screen;
            try {
                return InterfaceControls.searchTabPress(bar, tab);
            } finally {
                InterfaceControls.searchLocationForTests = null;
            }
        }

        /** Lets [millis] pass on the main thread while the bottom bar's navigation reports [screen]. */
        public void later(long millis, Object screen) {
            InterfaceControls.searchLocationForTests = screen;
            try {
                Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(millis));
            } finally {
                InterfaceControls.searchLocationForTests = null;
            }
        }

        /** Gives the bottom bar the search bar the floating bar puts in Search's place. */
        public View pill() {
            View pill = named("menu_search_bar");
            bar.addView(pill);
            pill.layout(100, 0, 300, 60);
            return pill;
        }
    }

    /** Whether a picked Hush row folds out of a pin's menu as the menu measures. */
    public static boolean foldsPinMenuRow() {
        Context context = RuntimeEnvironment.getApplication();
        String before = PinMenuRows.PICKED.get();
        PinMenuRows.PICKED.save("download_pin");
        try {
            LinearLayout menu = new LinearLayout(context);
            LinearLayout row = new LinearLayout(context);
            row.setContentDescription(app.hushpinterest.extension.shared.L10n.t("Download pin"));
            menu.addView(row);
            InterfaceControls.pinMenuRows(menu);
            return row.getVisibility() == View.GONE;
        } finally {
            PinMenuRows.PICKED.save(before);
        }
    }

    private static FrameLayout boardTab(View... children) {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout tab = new FrameLayout(context);
        FrameLayout header = new FrameLayout(context);
        for (View child : children) header.addView(child);
        tab.addView(header);
        return tab;
    }

    /** Whether a board tab's header loses its See board button. */
    public static boolean foldsBoardTabButton() {
        android.widget.Button button = new android.widget.Button(RuntimeEnvironment.getApplication());
        BoardTabs.bind(boardTab(button), null);
        return button.getVisibility() == View.GONE;
    }

    /** Whether a board tab's header loses the text smaller than the board's name. */
    public static boolean foldsBoardTabSubtitle() {
        Context context = RuntimeEnvironment.getApplication();
        android.widget.TextView name = new android.widget.TextView(context);
        name.setText("Calm");
        name.setTextSize(30);
        android.widget.TextView subtitle = new android.widget.TextView(context);
        subtitle.setText("More ideas for");
        subtitle.setTextSize(12);
        BoardTabs.bind(boardTab(name, subtitle), null);
        return subtitle.getVisibility() == View.GONE;
    }

    /** Whether a board tab's header gives way to the black cover stored for its board. */
    public static boolean coversBoardTab() {
        android.widget.ImageView image = new android.widget.ImageView(RuntimeEnvironment.getApplication());
        FrameLayout tab = boardTab(image);
        BoardTabs.remember(tab, "probe");
        BoardTabCovers.store("probe", BoardTabCovers.BLACK, null);
        try {
            return BoardTabCovers.coverUrl(image, "stock") == null;
        } finally {
            BoardTabCovers.COVERS.resetToDefault();
        }
    }

    /** Names the class the save toast hook treats as Pinterest's downloaded toast. */
    public static void downloadToast(Class<?> type) {
        UiHooks.downloadToastForTests = type;
    }

    /** Like, comment, share and more, in the order the row under a pin's picture shows them. */
    public static final int LIKE = 0, COMMENTS = 1, SHARE = 2, MORE = 3;

    /**
     * A sound file picked for Custom save sound, and Pinterest about to play a save sound (its
     * chime, or its sound for a save into a board when {@code board}): true when the picked file
     * played in its place.
     */
    public static boolean playsPickedSaveSound(boolean board) {
        Context context = RuntimeEnvironment.getApplication();
        Uri sound = Uri.parse("content://com.android.providers.media.documents/document/audio%3A7");
        ShadowMediaPlayer.addMediaInfo(DataSource.toDataSource(context, sound), new ShadowMediaPlayer.MediaInfo(500, 0));
        String before = SaveSound.PICKED.get();
        SaveSound.PICKED.save(sound.toString());
        try {
            if (board) return UiHooks.boardSaveSound(1, context) == 0;
            int resource = 0x7f130001;
            ShadowMediaPlayer.addMediaInfo(DataSource.toDataSource("android.resource://" + context.getPackageName() + "/" + resource),
                    new ShadowMediaPlayer.MediaInfo(300, 0));
            MediaPlayer chime = UiHooks.saveSound(context, resource);
            if (chime == null) return true;
            chime.release();
            return false;
        } finally {
            SaveSound.PICKED.save(before);
            SaveSound.stopForTests();
        }
    }

    /** Custom splash logo's answer for the next start: true when Android would be handed the picked logo. */
    public static boolean nextStartShowsPickedLogo() {
        return SplashLogo.wanted(RuntimeEnvironment.getApplication());
    }

    /** Whether Pinterest's yes to its holiday launch animation is turned into a no (#75). */
    public static boolean skipsHolidayAnimation() {
        return SplashLogo.holidayLaunch(1) == 0;
    }

    /** The kinds of pin page section the pause probes stand in for. */
    public enum ProbeSection { PIN_CLOSEUP_SOURCE_DESCRIPTION, PIN_CLOSEUP_LINK }

    /** A pin page section telling what it is the way Pinterest's modules do. */
    public static class ProbeModule extends LinearLayout {
        private final ProbeSection section;

        ProbeModule(Context context, ProbeSection section) {
            super(context);
            this.section = section;
        }

        public ProbeSection getComponentType() {
            return section;
        }
    }

    /** Named like the row that shows who made a pin. */
    public static final class PinCloseupCreatorAttributionView {}

    public static final class CreatorModule extends ProbeModule {
        @SuppressWarnings("unused") PinCloseupCreatorAttributionView row;

        CreatorModule(Context context) {
            super(context, ProbeSection.PIN_CLOSEUP_LINK);
        }
    }

    /** True when a pin's description section is told not to show. */
    public static boolean hidesPinDescription() {
        Context context = RuntimeEnvironment.getApplication();
        return PinPageSections.description(new ProbeModule(context, ProbeSection.PIN_CLOSEUP_SOURCE_DESCRIPTION), 1) == 0;
    }

    /** True when the section holding a pin's creator row is told not to show. */
    public static boolean hidesPinAuthor() {
        return PinPageSections.author(new CreatorModule(RuntimeEnvironment.getApplication()), 1) == 0;
    }

    /** True when a pin page's pager would get its arrows. Nothing is added. */
    public static boolean pinPageArrows() {
        return PinPageArrows.on();
    }

    /** True when a pin page gets its full screen button (#48). */
    public static boolean fullScreenButton() {
        return PinPageArrows.fullScreen();
    }

    /** True when the pin page arrows are drawn without their circle (#48). */
    public static boolean plainArrows() {
        return PinPageArrows.plain();
    }

    /** True when a pin page would keep more pins ready on each side (#67). Nothing loads. */
    public static boolean loadsPinsAhead() {
        return LoadAhead.on();
    }

    /** True when a Save button and a Save to sheet lose the click Android plays for a tap (#67). */
    public static boolean silencesSaveTaps() {
        View button = new View(RuntimeEnvironment.getApplication());
        LinearLayout sheet = new LinearLayout(RuntimeEnvironment.getApplication());
        SilentSaves.saveButton(button);
        SilentSaves.sheet(sheet);
        return !button.isSoundEffectsEnabled() || !sheet.isSoundEffectsEnabled();
    }

    /** True when a pin Pinterest would open alone opens with its neighbors (#67). Nothing opens. */
    public static boolean swipesBetweenPins() {
        return !SwipePins.keep(1);
    }

    /** True when the volume buttons would change pins instead of the volume (#48). Nothing pages. */
    public static boolean volumeKeys() {
        return VolumeKeys.on();
    }

    /** True when the hint on the Save button, as the code that shows a tip asks about it, is turned down (#48). */
    public static boolean declinesTip() {
        EducationTips.Names before = EducationTips.namesForTests;
        EducationTips.namesForTests = new EducationTips.Names() {
            @Override public String experience(Object model) { return "ANDROID_SABR_SAVE_FOR_LATER_TOOLTIP"; }
            @Override public String display(Object model) { return "TOOLTIP"; }
        };
        try {
            return EducationTips.decline(new Object());
        } finally {
            EducationTips.namesForTests = before;
        }
    }

    /** True when a video view's ask to hold the screen on went through as off. */
    public static boolean letsScreenSleep() {
        View video = new View(RuntimeEnvironment.getApplication());
        UiHooks.keepScreenOn(video, true);
        return !video.getKeepScreenOn();
    }

    /** True when Fold related pins counts as on, whatever the arrow was last left at. */
    public static boolean foldSwitchedOn() {
        return RelatedPinsFold.switchedOn();
    }

    public static void saveToast(Class<?> type) {
        UiHooks.saveToastForTests = type;
    }

    /**
     * An English "Saved!" from a screen that saves pins, made through the stand-in for
     * Toast.makeText and shown the way Pinterest shows it: true when it never showed.
     */
    public static boolean quietsSavedToast() {
        int shown = ShadowToast.shownToastCount();
        UiHooks.androidToast(SaveStrings.context(Locale.ENGLISH, SaveStrings.english()), "Saved!", Toast.LENGTH_SHORT).show();
        return ShadowToast.shownToastCount() == shown;
    }

    /**
     * The row under a pin's picture handed over with each button wearing its id: true when the
     * button at [which] was hidden, or with [held], when Pinterest showing it again was kept GONE.
     */
    public static boolean hidesActionButton(int which, boolean held) {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout bar = new FrameLayout(context);
        LinearLayout row = new LinearLayout(context);
        bar.addView(row);
        View[] buttons = new View[4];
        for (int i = 0; i < buttons.length; i++) {
            buttons[i] = new View(context);
            buttons[i].setId(View.generateViewId());
            row.addView(buttons[i]);
        }
        CloseupButtons.likeId = buttons[LIKE].getId();
        CloseupButtons.commentsId = buttons[COMMENTS].getId();
        CloseupButtons.shareId = buttons[SHARE].getId();
        CloseupButtons.moreId = buttons[MORE].getId();
        try {
            CloseupButtons.actionBar(bar);
            return hidden(buttons[which], held);
        } finally {
            CloseupButtons.likeId = CloseupButtons.commentsId = CloseupButtons.shareId = CloseupButtons.moreId = -1;
        }
    }

    /** A row holding the Visit site button, handed over: true when it was hidden, or with [held], kept GONE. */
    public static boolean hidesVisitSite(boolean held) {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout bar = new FrameLayout(context);
        View visit = new View(context);
        visit.setId(View.generateViewId());
        bar.addView(visit);
        CloseupButtons.visitSiteId = visit.getId();
        try {
            CloseupButtons.visitSite(bar);
            return hidden(bar, held);
        } finally {
            CloseupButtons.visitSiteId = -1;
        }
    }

    /** A Save button wearing its id, handed over after Pinterest styles it: true when it was made smaller. */
    public static boolean shrinksSaveButton() {
        View save = new View(RuntimeEnvironment.getApplication());
        save.setId(View.generateViewId());
        CloseupButtons.saveId = save.getId();
        try {
            CloseupButtons.saveButton(save);
            return save.getScaleX() != 1f;
        } finally {
            CloseupButtons.saveId = -1;
        }
    }

    /**
     * A button for a probe that hands it to a styling hook and then lets it go. A stock Button
     * starts its press animator on the hook's refreshDrawableState, and once the button is collected
     * that animator cancels and re-arms on every frame, so the main looper never goes idle.
     */
    private static Button probeButton(Context context) {
        Button button = new Button(context);
        button.setStateListAnimator(null);
        return button;
    }

    /** A red Gestalt button other than Save, with a color saved for Save: true when it took that color. */
    public static boolean paintsRedButton() {
        Button button = probeButton(RuntimeEnvironment.getApplication());
        button.setBackgroundTintList(ColorStateList.valueOf(0xFFE60023));
        app.hushpinterest.extension.pinterest.settings.SaveButtonColorSetting.SAVE_BUTTON_COLOR.save("#3366FF");
        CloseupButtons.saveId = 0;
        try {
            CloseupButtons.saveButton(button);
            return button.getBackgroundTintList().getDefaultColor() != 0xFFE60023;
        } finally {
            CloseupButtons.saveId = -1;
            app.hushpinterest.extension.pinterest.settings.SaveButtonColorSetting.SAVE_BUTTON_COLOR.resetToDefault();
        }
    }

    /** A dark-mode Gestalt button in Pinterest's night gray: true when its fill went black. */
    public static boolean tintsButtonBlack() {
        Context context = RuntimeEnvironment.getApplication();
        Configuration night = new Configuration(context.getResources().getConfiguration());
        night.uiMode = Configuration.UI_MODE_NIGHT_YES | (night.uiMode & ~Configuration.UI_MODE_NIGHT_MASK);
        Button button = probeButton(context.createConfigurationContext(night));
        button.setBackgroundTintList(ColorStateList.valueOf(0x4D72727E));
        AmoledBlack.gestaltButton(button);
        return button.getBackgroundTintList().getDefaultColor() == 0xFF000000;
    }

    /**
     * A dark-mode window holding the bottom bar and the strip behind the gesture handle in a pin
     * page's gray: true when the bar's draw turned the strip black. Transparent gesture bar wins
     * over the strip's switch, so when a test has it on, the probe turns it off for its own run and
     * puts it back.
     */
    public static boolean paintsGestureStripBlack() {
        boolean seeThrough = Settings.TRANSPARENT_GESTURE_BAR.savedValue();
        if (seeThrough) Settings.TRANSPARENT_GESTURE_BAR.save(false);
        try {
            return stripTurnsBlack();
        } finally {
            if (seeThrough) Settings.TRANSPARENT_GESTURE_BAR.save(true);
        }
    }

    private static boolean stripTurnsBlack() {
        Context context = RuntimeEnvironment.getApplication();
        Configuration night = new Configuration(context.getResources().getConfiguration());
        night.uiMode = Configuration.UI_MODE_NIGHT_YES | (night.uiMode & ~Configuration.UI_MODE_NIGHT_MASK);
        Context dark = context.createConfigurationContext(night);
        FrameLayout window = new FrameLayout(dark);
        LinearLayout bar = new LinearLayout(dark);
        window.addView(bar);
        View strip = new View(dark);
        strip.setId(View.generateViewId());
        strip.setBackgroundColor(0xFF18181B);
        window.addView(strip);
        try {
            AmoledStrip.gestureStrip = strip.getId();
            AmoledBlack.bottomBar(bar);
            return ((android.graphics.drawable.ColorDrawable) strip.getBackground()).getColor() == 0xFF000000;
        } finally {
            AmoledStrip.gestureStrip = -1;
        }
    }

    /**
     * A window with Pinterest's gray behind the clock, handed over as it starts: true when the band
     * under the status bar went see-through (#56).
     */
    public static boolean clearsStatusBar() {
        try (org.robolectric.android.controller.ActivityController<android.app.Activity> controller =
                     org.robolectric.Robolectric.buildActivity(android.app.Activity.class).setup()) {
            android.view.Window window = controller.get().getWindow();
            window.setStatusBarColor(0xFF33332E);
            AmoledBlack.windowStarting(controller.get());
            return window.getStatusBarColor() == android.graphics.Color.TRANSPARENT;
        }
    }

    /**
     * A pin page in a window started a moment before, handed over as it's set up and then padded
     * by Pinterest for the status bar: true when its first frame moved that padding to the list
     * inside it, so the pin scrolls under the clock (#56).
     */
    public static boolean pinScrollsUnderTheClock() {
        try (org.robolectric.android.controller.ActivityController<android.app.Activity> controller =
                     org.robolectric.Robolectric.buildActivity(android.app.Activity.class).setup()) {
            android.app.Activity activity = controller.get();
            FrameLayout content = new FrameLayout(activity);
            activity.setContentView(content);
            AmoledBlack.windowStarting(activity);
            FrameLayout page = new FrameLayout(activity), container = new FrameLayout(activity), list = new FrameLayout(activity);
            View scroller = new View(activity);
            for (View view : new View[] {page, container, list, scroller}) view.setId(View.generateViewId());
            list.addView(scroller);
            container.addView(list);
            page.addView(container);
            try {
                AmoledPinPage.pinFrame = page.getId();
                AmoledPinPage.pinContainer = container.getId();
                AmoledPinPage.pinList = list.getId();
                AmoledPinPage.pinScroller = scroller.getId();
                AmoledPinPage.pinTopBar = 0;
                AmoledPinPage.pinGradient = 0;
                AmoledPinPage.pinOverflowStub = 0;
                AmoledPinPage.pinOverflow = 0;
                AmoledBlack.pinPage(page);
                page.setPadding(0, 63, 0, 0);
                content.addView(page);
                activity.getWindow().getDecorView().getViewTreeObserver().dispatchOnPreDraw();
                return page.getPaddingTop() == 0 && scroller.getPaddingTop() == 63;
            } finally {
                AmoledPinPage.pinFrame = -1;
                AmoledPinPage.pinContainer = -1;
                AmoledPinPage.pinList = -1;
                AmoledPinPage.pinScroller = -1;
                AmoledPinPage.pinTopBar = -1;
                AmoledPinPage.pinGradient = -1;
                AmoledPinPage.pinOverflowStub = -1;
                AmoledPinPage.pinOverflow = -1;
            }
        }
    }

    /**
     * A page padded for the clock with a list of pins on it, in a window started a moment before:
     * true when its first frame took the list up to the top of the page, so the pins scroll under
     * the clock (#56).
     */
    public static boolean listScrollsUnderTheClock() {
        try (org.robolectric.android.controller.ActivityController<android.app.Activity> controller =
                     org.robolectric.Robolectric.buildActivity(android.app.Activity.class).setup()) {
            android.app.Activity activity = controller.get();
            FrameLayout window = (FrameLayout) activity.getWindow().getDecorView();
            AmoledBlack.windowStarting(activity);
            FrameLayout page = new FrameLayout(activity), empty = new FrameLayout(activity), list = new FrameLayout(activity);
            FrameLayout rows = new FrameLayout(activity);
            list.setId(View.generateViewId());
            rows.setId(View.generateViewId());
            list.addView(rows);
            empty.addView(list);
            page.addView(empty);
            page.setPadding(0, 63, 0, 0);
            try {
                AmoledPinPage.pinWindowTopForTests = 63;
                AmoledListPages.pager = 0;
                AmoledListPages.scroller = rows.getId();
                AmoledListPages.listIds = new int[] {list.getId()};
                AmoledListPages.headerIds = new int[0];
                AmoledBlack.listPage(page);
                window.addView(page);
                window.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
                window.layout(0, 0, 400, 800);
                window.getViewTreeObserver().dispatchOnPreDraw();
                return list.getTop() == -63 && rows.getPaddingTop() == 63;
            } finally {
                AmoledPinPage.pinWindowTopForTests = -1;
                AmoledListPages.pager = -1;
                AmoledListPages.scroller = -1;
                AmoledListPages.listIds = null;
                AmoledListPages.headerIds = null;
            }
        }
    }

    private static boolean hidden(View view, boolean held) {
        return held ? CloseupButtons.visibility(view, View.VISIBLE) != View.VISIBLE : view.getVisibility() == View.GONE;
    }
}
