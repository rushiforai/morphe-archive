/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-11-28.
 */
package app.morphe.extension.youtube.patches.components;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;

import android.content.pm.PackageInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.youtube.settings.Settings;

/**
 * The page header of the You tab (issue 99) is hidden by removing the buttons from its data.
 * <p>
 * The headers below are synthetic wire format fixtures that follow the structure
 * {@link FeedComponentsFilter#hidePageHeaderButtons(byte[])} reads: a list of wrappers that each hold a
 * button view model. They are not captured buffers of the account that shows the pill header.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class PageHeaderButtonsFilterTest {
    /** Field of the button view model, the same value as in the filter. */
    private static final int BUTTON_VIEW_MODEL_FIELD = 461054335;
    private static final String PAGE_HEADER = "page_header.eml-fe|8f2c1d0a";
    /** Template of the You tab header in the 21.45.90 emulator log. The bytes around the name are synthetic. */
    private static final String PAGE_HEADER_SLIM = "page_header_slim.eml-js|1de0c3b0d63c21ab";
    private static final String VIEW_CHANNEL = "View channel";
    private static final String VIEW_CHANNEL_BROWSE_ID = "UCsyntheticChannelId0000";
    private static final String GET_PREMIUM = "Get Premium";
    private static final String GET_PREMIUM_BROWSE_ID = "SPunlimited";
    private static final String JOIN_BUTTON_ID = "sponsor_button";

    @Before
    public void setUp() {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "21.45.90";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);

        Utils.setContext(application);
        Settings.HIDE_GET_PREMIUM_BUTTON.save(false);
        Settings.HIDE_JOIN_BUTTON_IN_CHANNEL_PAGE.save(false);
        Settings.HIDE_COMMUNITY_BUTTON.save(false);
        Settings.HIDE_STORE_BUTTON.save(false);
        Settings.HIDE_SUBSCRIBE_BUTTON_IN_CHANNEL_PAGE.save(false);
    }

    @Test
    public void removesGetPremiumSoViewChannelIsTheOnlyButtonLeft() throws IOException {
        byte[] header = pageHeader(PAGE_HEADER,
                button(VIEW_CHANNEL, VIEW_CHANNEL_BROWSE_ID), button(GET_PREMIUM, GET_PREMIUM_BROWSE_ID));
        Settings.HIDE_GET_PREMIUM_BUTTON.save(true);

        byte[] filtered = FeedComponentsFilter.hidePageHeaderButtons(header);

        assertNotSame(header, filtered);
        List<String> texts = textsOf(filtered);
        assertEquals(List.of(PAGE_HEADER, VIEW_CHANNEL, VIEW_CHANNEL_BROWSE_ID), texts);
        assertEquals(1, buttonCount(filtered));
    }

    @Test
    public void keepsBothButtonsWhileTheSwitchIsOff() throws IOException {
        byte[] header = pageHeader(PAGE_HEADER,
                button(VIEW_CHANNEL, VIEW_CHANNEL_BROWSE_ID), button(GET_PREMIUM, GET_PREMIUM_BROWSE_ID));

        assertSame(header, FeedComponentsFilter.hidePageHeaderButtons(header));

        // The other header switches do not touch the Get Premium button either.
        Settings.HIDE_JOIN_BUTTON_IN_CHANNEL_PAGE.save(true);
        Settings.HIDE_COMMUNITY_BUTTON.save(true);
        Settings.HIDE_STORE_BUTTON.save(true);
        assertSame(header, FeedComponentsFilter.hidePageHeaderButtons(header));
    }

    @Test
    public void hidesOnlyTheButtonsThatAreSwitchedOn() throws IOException {
        byte[] header = pageHeader(PAGE_HEADER,
                button(VIEW_CHANNEL, VIEW_CHANNEL_BROWSE_ID),
                button(GET_PREMIUM, GET_PREMIUM_BROWSE_ID),
                button("Join", JOIN_BUTTON_ID));

        // Join stays while its own switch is off.
        Settings.HIDE_GET_PREMIUM_BUTTON.save(true);
        List<String> texts = textsOf(FeedComponentsFilter.hidePageHeaderButtons(header));
        assertEquals(List.of(PAGE_HEADER, VIEW_CHANNEL, VIEW_CHANNEL_BROWSE_ID, "Join", JOIN_BUTTON_ID), texts);

        // Get Premium stays while its own switch is off.
        Settings.HIDE_GET_PREMIUM_BUTTON.save(false);
        Settings.HIDE_JOIN_BUTTON_IN_CHANNEL_PAGE.save(true);
        texts = textsOf(FeedComponentsFilter.hidePageHeaderButtons(header));
        assertEquals(List.of(PAGE_HEADER, VIEW_CHANNEL, VIEW_CHANNEL_BROWSE_ID, GET_PREMIUM, GET_PREMIUM_BROWSE_ID),
                texts);
    }

    @Test
    public void neverTouchesElementsThatAreNotAPageHeader() throws IOException {
        Settings.HIDE_GET_PREMIUM_BUTTON.save(true);
        byte[] otherElement = pageHeader("compact_video.eml-fe|8f2c1d0a",
                button(VIEW_CHANNEL, VIEW_CHANNEL_BROWSE_ID), button(GET_PREMIUM, GET_PREMIUM_BROWSE_ID));

        assertSame(otherElement, FeedComponentsFilter.hidePageHeaderButtons(otherElement));

        // Other templates that only start with the same words are not page headers either.
        byte[] headerTitle = pageHeader("page_header_title.eml-fe|8f2c1d0a",
                button(VIEW_CHANNEL, VIEW_CHANNEL_BROWSE_ID), button(GET_PREMIUM, GET_PREMIUM_BROWSE_ID));
        assertSame(headerTitle, FeedComponentsFilter.hidePageHeaderButtons(headerTitle));
    }

    @Test
    public void removesGetPremiumFromTheSlimHeaderOfTheYouTab() throws IOException {
        byte[] header = pageHeader(PAGE_HEADER_SLIM,
                button(VIEW_CHANNEL, VIEW_CHANNEL_BROWSE_ID), button(GET_PREMIUM, GET_PREMIUM_BROWSE_ID));
        assertSame(header, FeedComponentsFilter.hidePageHeaderButtons(header));

        Settings.HIDE_GET_PREMIUM_BUTTON.save(true);
        byte[] filtered = FeedComponentsFilter.hidePageHeaderButtons(header);

        assertNotSame(header, filtered);
        assertEquals(List.of(PAGE_HEADER_SLIM, VIEW_CHANNEL, VIEW_CHANNEL_BROWSE_ID), textsOf(filtered));
        assertEquals(1, buttonCount(filtered));
    }

    @Test
    public void leavesAHeaderWithoutTheHiddenButtonUnchanged() throws IOException {
        Settings.HIDE_GET_PREMIUM_BUTTON.save(true);
        byte[] header = pageHeader(PAGE_HEADER, button(VIEW_CHANNEL, VIEW_CHANNEL_BROWSE_ID));

        assertArrayEquals(header, FeedComponentsFilter.hidePageHeaderButtons(header));
    }

    private static List<String> textsOf(byte[] header) {
        List<ProtoNode> parsed = ProtoNode.parse(header);
        assertNotNull(parsed);
        return ProtoNode.texts(parsed);
    }

    private static int buttonCount(byte[] header) {
        List<ProtoNode> parsed = ProtoNode.parse(header);
        assertNotNull(parsed);
        return ProtoNode.findMessages(parsed, BUTTON_VIEW_MODEL_FIELD).size();
    }

    /** A page header element: its identifier and one list of button wrappers. */
    private static byte[] pageHeader(String identifier, byte[]... buttons) throws IOException {
        ByteArrayOutputStream list = new ByteArrayOutputStream();
        for (byte[] button : buttons) {
            list.write(message(1, button));
        }
        return concat(text(1, identifier), message(2, list.toByteArray()));
    }

    /** A wrapper that holds a button view model with its label and the id of the page it opens. */
    private static byte[] button(String label, String targetId) throws IOException {
        byte[] viewModel = concat(text(1, label), message(2, text(1, targetId)));
        return message(BUTTON_VIEW_MODEL_FIELD, viewModel);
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
}
