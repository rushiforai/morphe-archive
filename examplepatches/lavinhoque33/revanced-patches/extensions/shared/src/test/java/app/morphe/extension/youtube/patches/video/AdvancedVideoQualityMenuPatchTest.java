/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavin33, 2026-12-04
 * Written by lavinhoque33, 2026-12-01.
 */
package app.morphe.extension.youtube.patches.video;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.player.PlayerPatch;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.youtube.settings.Settings;

/**
 * The quality item of the player menu opens the advanced quality menu of the player (issue batch A, Morphe 63ff3acc,
 * a287c9e7 and 88f4f809).
 * <p>
 * The commands below are synthetic wire format fixtures that follow the structure
 * {@link AdvancedVideoQualityMenuPatch#openQualityMenuOfPlayer(byte[])} reads: a command that shows a sheet with the
 * quick quality template, with the tracking of the command. They are not captured buffers.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class AdvancedVideoQualityMenuPatchTest {
    private static final String QUICK_QUALITY_TEMPLATE = "quick_quality_sheet_content.eml-fe|8f2c1d0a";
    private static final String PLAYER_MENU_TEMPLATE = "player_menu_sheet.eml-fe|1de0c3b0";

    private static final int INNERTUBE_COMMAND_FIELD = 169495254;
    private static final int COMMAND_TRACKING_FIELD = 2;
    private static final int SHOW_SHEET_COMMAND_FIELD = 443434441;
    private static final int ELEMENTS_COMMAND_FIELD = 204158123;
    private static final int SERIAL_COMMAND_FIELD = 170382656;
    private static final int HIDE_SHEET_COMMAND_FIELD = 225399221;
    private static final int VIDEO_QUALITY_PICKER_ENDPOINT_FIELD = 77611383;
    /** A field of the element that holds a command. */
    private static final int COMMAND_HOLDER_FIELD = 7;

    @Before
    public void setUp() {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "21.45.90";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);

        Utils.setContext(application);
        Utils.setActivity(null);
        Settings.ADVANCED_VIDEO_QUALITY_MENU.save(true);
    }

    @Test
    public void replacesTheQuickMenuCommandWithTheCommandThatOpensTheQualityMenuOfThePlayer() throws IOException {
        byte[] tracking = text(1, "tracking-of-the-quality-item");
        byte[] quickMenuCommand = showSheetCommand(tracking, QUICK_QUALITY_TEMPLATE);
        byte[] element = element(COMMAND_HOLDER_FIELD, quickMenuCommand);

        byte[] replaced = AdvancedVideoQualityMenuPatch.openQualityMenuOfPlayer(element);

        assertNotSame(element, replaced);
        List<ProtoNode> command = ProtoNode.message(parse(replaced), COMMAND_HOLDER_FIELD);

        // The tracking of the quality item stays on the new command.
        assertArrayEquals(tracking, ProtoNode.field(command, COMMAND_TRACKING_FIELD).getPayload());

        // The player menu is hidden, then the quality menu of the player is opened.
        List<ProtoNode> commands = ProtoNode.message(command, ELEMENTS_COMMAND_FIELD, SERIAL_COMMAND_FIELD);
        assertEquals(2, commands.size());
        ProtoNode hidePlayerMenu = ProtoNode.field(commands.get(0).children, HIDE_SHEET_COMMAND_FIELD);
        assertNotNull(hidePlayerMenu);
        assertEquals(Long.valueOf(1), ProtoNode.message(commands.get(0).children, HIDE_SHEET_COMMAND_FIELD).get(0)
                .getVarint());
        List<ProtoNode> openMenu = ProtoNode.message(commands.get(1).children,
                INNERTUBE_COMMAND_FIELD, VIDEO_QUALITY_PICKER_ENDPOINT_FIELD);
        assertFalse(openMenu.isEmpty());

        // The replaced command stays in the new one, as the quick menu is found in the buffer of the quality item.
        assertArrayEquals(quickMenuCommand, ProtoNode.field(openMenu, 1).getPayload());
    }

    @Test
    public void replacesOnlyTheCommandThatShowsTheQuickMenuNotThePlayerMenuThatHoldsIt() throws IOException {
        byte[] quickMenuCommand = showSheetCommand(text(1, "tracking-of-the-quality-item"), QUICK_QUALITY_TEMPLATE);
        // The command of the player menu shows a sheet, whose items include the quality item.
        byte[] playerMenuCommand = showSheetCommand(text(1, "tracking-of-the-player-menu"), PLAYER_MENU_TEMPLATE,
                message(COMMAND_HOLDER_FIELD, quickMenuCommand));
        byte[] element = element(COMMAND_HOLDER_FIELD, playerMenuCommand);

        byte[] replaced = AdvancedVideoQualityMenuPatch.openQualityMenuOfPlayer(element);

        assertNotSame(element, replaced);
        List<ProtoNode> playerMenu = ProtoNode.message(parse(replaced), COMMAND_HOLDER_FIELD);

        // The command of the player menu still shows the sheet, as it closes the menu when the sheet is closed.
        assertNotNull(ProtoNode.field(playerMenu, SHOW_SHEET_COMMAND_FIELD));
        assertNull(ProtoNode.field(playerMenu, ELEMENTS_COMMAND_FIELD));

        // The command of the quality item inside of it was replaced.
        List<ProtoNode> qualityItem = ProtoNode.message(playerMenu, SHOW_SHEET_COMMAND_FIELD, COMMAND_HOLDER_FIELD);
        assertNotNull(ProtoNode.field(qualityItem, ELEMENTS_COMMAND_FIELD));
        assertNull(ProtoNode.field(qualityItem, SHOW_SHEET_COMMAND_FIELD));
    }

    @Test
    public void leavesElementsWithoutTheQuickMenuCommandUnchanged() throws IOException {
        byte[] otherSheet = element(COMMAND_HOLDER_FIELD,
                showSheetCommand(text(1, "tracking"), PLAYER_MENU_TEMPLATE));
        assertSame(otherSheet, AdvancedVideoQualityMenuPatch.openQualityMenuOfPlayer(otherSheet));

        // The template is only text of the element, so no command shows the quick menu.
        byte[] templateWithoutCommand = element(3, text(1, QUICK_QUALITY_TEMPLATE));
        assertSame(templateWithoutCommand,
                AdvancedVideoQualityMenuPatch.openQualityMenuOfPlayer(templateWithoutCommand));
    }

    @Test
    public void leavesTheQuickMenuCommandWhileTheSettingIsOff() throws IOException {
        byte[] element = element(COMMAND_HOLDER_FIELD, showSheetCommand(text(1, "tracking"), QUICK_QUALITY_TEMPLATE));
        Settings.ADVANCED_VIDEO_QUALITY_MENU.save(false);

        assertSame(element, AdvancedVideoQualityMenuPatch.openQualityMenuOfPlayer(element));
    }

    @Test
    public void opensTheMenuThatHasTheQualitiesWhenTheMenuOfAShortOpenedBeforeTheAppIsUnavailable() {
        Activity activity = Robolectric.buildActivity(Activity.class).get();
        FakeQualityMenu shortMenu = new FakeQualityMenu(false);
        FakeQualityMenu playerMenu = new FakeQualityMenu(true);
        AdvancedVideoQualityMenuPatch.setQualityMenu(shortMenu, activity);
        AdvancedVideoQualityMenuPatch.setQualityMenu(playerMenu, activity);

        assertTrue(AdvancedVideoQualityMenuPatch.openAvailableQualityMenu(shortMenu, false));

        assertEquals(1, playerMenu.advancedMenuOpened);
        assertEquals(0, shortMenu.advancedMenuOpened);
    }

    @Test
    public void opensTheMenuItselfWhenItHasTheQualities() {
        Activity activity = Robolectric.buildActivity(Activity.class).get();
        FakeQualityMenu menu = new FakeQualityMenu(true);
        FakeQualityMenu otherMenu = new FakeQualityMenu(true);
        AdvancedVideoQualityMenuPatch.setQualityMenu(menu, activity);
        AdvancedVideoQualityMenuPatch.setQualityMenu(otherMenu, activity);

        assertFalse(AdvancedVideoQualityMenuPatch.openAvailableQualityMenu(menu, false));

        assertEquals(0, menu.advancedMenuOpened);
        assertEquals(0, otherMenu.advancedMenuOpened);
    }

    @Test
    public void neverOpensTheMenuOfAnotherActivityNorWhenNoMenuHasQualities() {
        Activity activity = Robolectric.buildActivity(Activity.class).get();
        Activity otherActivity = Robolectric.buildActivity(Activity.class).get();
        FakeQualityMenu unavailableMenu = new FakeQualityMenu(false);
        FakeQualityMenu menuOfOtherActivity = new FakeQualityMenu(true);
        AdvancedVideoQualityMenuPatch.setQualityMenu(unavailableMenu, activity);
        AdvancedVideoQualityMenuPatch.setQualityMenu(menuOfOtherActivity, otherActivity);

        // The menu announces that the qualities are unavailable, as the stock menu does.
        assertFalse(AdvancedVideoQualityMenuPatch.openAvailableQualityMenu(unavailableMenu, false));
        assertEquals(0, menuOfOtherActivity.advancedMenuOpened);
    }

    @Test
    public void leavesTheMenuToTheAppWhileTheSettingIsOff() {
        Activity activity = Robolectric.buildActivity(Activity.class).get();
        FakeQualityMenu shortMenu = new FakeQualityMenu(false);
        FakeQualityMenu playerMenu = new FakeQualityMenu(true);
        AdvancedVideoQualityMenuPatch.setQualityMenu(shortMenu, activity);
        AdvancedVideoQualityMenuPatch.setQualityMenu(playerMenu, activity);
        Settings.ADVANCED_VIDEO_QUALITY_MENU.save(false);

        assertFalse(AdvancedVideoQualityMenuPatch.openAvailableQualityMenu(shortMenu, false));
        assertEquals(0, playerMenu.advancedMenuOpened);

        // Only the request of the app for the list of the qualities opens the list.
        assertFalse(AdvancedVideoQualityMenuPatch.openAdvancedQualityMenu(false));
        assertTrue(AdvancedVideoQualityMenuPatch.openAdvancedQualityMenu(true));
    }

    @Test
    public void showsTheDialogInTheActivityOfTheMenu() {
        Activity activity = Robolectric.buildActivity(Activity.class).get();
        Activity otherActivity = Robolectric.buildActivity(Activity.class).get();
        FakeQualityMenu menu = new FakeQualityMenu(true);
        AdvancedVideoQualityMenuPatch.setQualityMenu(menu, activity);
        Utils.setActivity(otherActivity);

        // The window of a dialog needs the token of an activity; Utils.getContext() is the application.
        assertSame(activity, AdvancedVideoQualityMenuPatch.getDialogActivity(menu));
    }

    @Test
    public void showsTheDialogInTheActivityOfTheAppWhenTheActivityOfTheMenuIsGone() {
        Activity finishedActivity = Robolectric.buildActivity(Activity.class).create().get();
        finishedActivity.finish();
        Activity appActivity = Robolectric.buildActivity(Activity.class).get();
        FakeQualityMenu menu = new FakeQualityMenu(true);
        FakeQualityMenu unregisteredMenu = new FakeQualityMenu(true);
        AdvancedVideoQualityMenuPatch.setQualityMenu(menu, finishedActivity);
        Utils.setActivity(appActivity);

        assertSame(appActivity, AdvancedVideoQualityMenuPatch.getDialogActivity(menu));
        assertSame(appActivity, AdvancedVideoQualityMenuPatch.getDialogActivity(unregisteredMenu));
    }

    @Test
    public void showsNoDialogWhenNoActivityCanShowIt() {
        Activity finishedActivity = Robolectric.buildActivity(Activity.class).create().get();
        finishedActivity.finish();
        FakeQualityMenu menu = new FakeQualityMenu(true);
        AdvancedVideoQualityMenuPatch.setQualityMenu(menu, finishedActivity);
        Utils.setActivity(finishedActivity);

        assertNull(AdvancedVideoQualityMenuPatch.getDialogActivity(menu));
        assertNull(AdvancedVideoQualityMenuPatch.getDialogActivity(new FakeQualityMenu(true)));
    }

    @Test
    @Config(qualifiers = "land")
    public void landscapeDragReachesLowerQualitiesEvenWhenTheSheetTakesVerticalDrags() {
        Activity context = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout sheet = new LinearLayout(context) {
            @Override
            public boolean onInterceptTouchEvent(MotionEvent event) {
                return event.getActionMasked() == MotionEvent.ACTION_MOVE;
            }

            @Override
            public boolean onStartNestedScroll(View child, View target, int axes) {
                return true;
            }

            @Override
            public void onNestedPreScroll(View target, int dx, int dy, int[] consumed) {
                consumed[1] = dy;
            }
        };
        sheet.setOrientation(LinearLayout.VERTICAL);
        ListView list = new ListView(context);
        list.setNestedScrollingEnabled(true);
        list.setAdapter(new ArrayAdapter<>(context, android.R.layout.simple_list_item_1,
                new String[]{"2160p", "1440p", "1080p", "720p", "480p", "360p", "240p", "144p", "Auto"}));
        sheet.addView(list);
        AdvancedVideoQualityMenuPatch.keepQualityListScrollable(sheet);
        context.setContentView(sheet);

        int width = View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY);
        int height = View.MeasureSpec.makeMeasureSpec(240, View.MeasureSpec.EXACTLY);
        sheet.measure(width, height);
        sheet.layout(0, 0, 400, 240);

        assertTrue("Quality rows must extend past the sheet", list.canScrollList(1));
        int firstVisible = list.getFirstVisiblePosition();
        int firstTop = list.getChildAt(0).getTop();

        touch(sheet, MotionEvent.ACTION_DOWN, 210, 0);
        touch(sheet, MotionEvent.ACTION_MOVE, 150, 40);
        touch(sheet, MotionEvent.ACTION_MOVE, 30, 100);
        touch(sheet, MotionEvent.ACTION_CANCEL, 30, 200);

        assertTrue("The drag must reveal lower choices", list.getFirstVisiblePosition() > firstVisible
                || list.getChildAt(0).getTop() < firstTop);
        assertTrue(list.canScrollList(-1));
        assertTrue(list.isNestedScrollingEnabled());
    }

    @Test
    @Config(qualifiers = "land")
    public void hiddenFooterDoesNotLeaveAnUnreachableRowAfter144p() {
        ListView list = new ListView(RuntimeEnvironment.getApplication());
        Settings.HIDE_PLAYER_FLYOUT_MENU_QUALITY_FOOTER.save(true);
        setQualityRows(list, new View(list.getContext()));

        assertEquals(7, list.getCount());
        assertEquals("144p", list.getItemAtPosition(list.getCount() - 1));
        assertFalse(list.canScrollList(1));
    }

    @Test
    @Config(qualifiers = "land")
    public void dragOverWrappedChoicesReachesTheVisibleFooterAndReturnsToTheHeader() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout sheet = new LinearLayout(activity) {
            @Override
            public boolean onInterceptTouchEvent(MotionEvent event) {
                return event.getActionMasked() == MotionEvent.ACTION_MOVE;
            }
        };
        FrameLayout panel = new FrameLayout(activity);
        ListView list = new ListView(activity);
        panel.addView(list);
        sheet.addView(panel);
        activity.setContentView(sheet);
        Settings.HIDE_PLAYER_FLYOUT_MENU_QUALITY_FOOTER.save(false);
        View footer = new View(activity);
        setQualityRows(list, footer);
        AdvancedVideoQualityMenuPatch.keepQualityListScrollable(sheet);

        sheet.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(280, View.MeasureSpec.EXACTLY));
        sheet.layout(0, 0, 400, 280);
        assertTrue(list.canScrollList(1));

        touch(sheet, MotionEvent.ACTION_DOWN, 220, 0);
        touch(sheet, MotionEvent.ACTION_MOVE, 80, 100);
        touch(sheet, MotionEvent.ACTION_CANCEL, 80, 200);

        assertSame(footer, list.getChildAt(list.getChildCount() - 1));
        assertEquals(list.getHeight(), footer.getBottom());
        assertFalse(list.canScrollList(1));

        touch(sheet, MotionEvent.ACTION_DOWN, 80, 300);
        touch(sheet, MotionEvent.ACTION_MOVE, 220, 400);
        touch(sheet, MotionEvent.ACTION_CANCEL, 220, 500);
        assertFalse(list.canScrollList(-1));
    }

    private static void setQualityRows(ListView list, View footer) {
        var context = list.getContext();
        list.setPadding(0, 0, 0, 0);
        list.setDivider(null);
        View header = new View(context);
        header.setLayoutParams(new ListView.LayoutParams(400, 40));
        list.addHeaderView(header, null, false);
        footer.setLayoutParams(new ListView.LayoutParams(400, 40));
        PlayerPatch.hidePlayerFlyoutMenuQualityFooter(list, footer, null, false);
        list.setAdapter(new ArrayAdapter<String>(context, android.R.layout.simple_list_item_1,
                new String[]{"1080p", "720p", "480p", "360p", "240p", "144p"}) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View row = super.getView(position, convertView, parent);
                row.setLayoutParams(new ListView.LayoutParams(400, 40));
                return row;
            }
        });
        list.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(280, View.MeasureSpec.EXACTLY));
        list.layout(0, 0, 400, 280);
    }

    private static void touch(View view, int action, int y, long time) {
        MotionEvent event = MotionEvent.obtain(0, time, action, 100, y, 0);
        try {
            view.dispatchTouchEvent(event);
        } finally {
            event.recycle();
        }
    }

    private static List<ProtoNode> parse(byte[] bytes) {
        List<ProtoNode> parsed = ProtoNode.parse(bytes);
        assertNotNull(parsed);
        return parsed;
    }

    /** An element that holds a command in a field, with the template of the element. */
    private static byte[] element(int commandField, byte[] command) throws IOException {
        return concat(text(1, "player_menu_item.eml-fe|8f2c1d0a"), message(commandField, command));
    }

    /**
     * A command with its tracking, that shows a sheet. The sheet has the template of the content it shows,
     * and the commands of the items of the content.
     */
    private static byte[] showSheetCommand(byte[] tracking, String template, byte[]... items) throws IOException {
        byte[] sheet = concat(message(1, text(1, template)), concat(items));
        return concat(message(COMMAND_TRACKING_FIELD, tracking), message(SHOW_SHEET_COMMAND_FIELD, sheet));
    }

    private static byte[] text(int fieldNumber, String value) throws IOException {
        return ProtoNode.encode(output -> output.writeString(fieldNumber, value));
    }

    private static byte[] message(int fieldNumber, byte[] payload) throws IOException {
        return ProtoNode.encode(output -> output.writeByteArray(fieldNumber, payload));
    }

    private static byte[] concat(byte[]... parts) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        for (byte[] part : parts) {
            bytes.write(part);
        }
        return bytes.toByteArray();
    }

    private static final class FakeQualityMenu implements AdvancedVideoQualityMenuPatch.QualityMenu {
        private final boolean available;
        int advancedMenuOpened;

        FakeQualityMenu(boolean available) {
            this.available = available;
        }

        @Override
        public boolean patch_isAvailable() {
            return available;
        }

        @Override
        public void patch_openAdvancedQualityMenu() {
            advancedMenuOpened++;
        }
    }
}
