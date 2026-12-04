/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-29.
 * Modified by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.navigation;

import static app.morphe.extension.shared.utils.StringRef.str;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.protobuf.CodedOutputStream;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.PackageUtils;
import app.morphe.extension.shared.utils.Utils;

/**
 * Puts a Samples tab back into the navigation bar when the server no longer sends one.
 * <p>
 * Google moved Samples out of the bar, so the pivot list the app receives holds only Home, Explore and Library. The
 * tab is built the way the server used to send it: a pivot item with the Samples icon whose command is a seedless
 * reel watch endpoint. The endpoint carries the samples parameters and names the tab it was opened from, which makes
 * the app open the global Samples feed as the tab and not as the preview of a song, album or playlist. Like the
 * Samples commands the server still sends inside albums and playlists, it also names the RPC sequence provider with
 * the sequence parameters of the global feed and marks the Samples presentation, so the app loads the track overlay
 * and the videos to swipe to. The item is created by the stock pivot item class (see {@link PivotTabFactory}) so the
 * app treats it like any other tab.
 */
public final class SamplesTab {
    /**
     * Implemented by the stock pivot-tab model at patch time: builds another tab of its own class from bytes. The
     * Samples tab and the Settings tab (see {@link SettingsTab}) are built with it.
     */
    public interface PivotTabFactory {
        Object rvxPivotTabFromBytes(byte[] bytes);
    }

    static final String SAMPLES_TAB_ID = "FEmusic_immersive";
    private static final String HOME_TAB_ID = "FEmusic_home";
    /** Every version with a Samples feed is newer than this one: the 8.x builds are the oldest that have it. */
    private static final String SAMPLES_MIN_VERSION = "8.00.00";

    /** Fields of a pivot item: its identifier, command, title and icon. */
    static final int TAB_ID = 1;
    static final int TAB_COMMAND = 2;
    static final int TAB_TITLE = 3;
    static final int TAB_ICON = 5;
    /** Field of the runs of a text, and of the text of a run. */
    static final int RUNS = 1;
    static final int RUN_TEXT = 1;
    /** Field of the icon type of an icon, and the wire value of the TAB_SAMPLES icon. */
    static final int ICON_TYPE = 1;
    static final int TAB_SAMPLES_ICON = 1060;

    /** Extension of a command that holds a reel watch endpoint, and the fields of that endpoint. */
    static final int REEL_WATCH_ENDPOINT = 139608561;
    static final int REEL_PARAMS = 11;
    static final int REEL_SEQUENCE_PROVIDER = 12;
    static final int REEL_SEQUENCE_PARAMS = 13;
    static final int REEL_INPUT_TYPE = 15;
    static final int REEL_PAGE_UI_TYPE = 27;
    static final int REEL_PARENT_TAB = 30;
    static final int REEL_VIDEO_TYPE = 31;
    static final int REEL_PRESENTATION = 39;
    static final int PRESENTATION_TYPE = 1;
    static final int REEL_EXPERIENCE = 50;
    static final int EXPERIENCE_TYPE = 2;
    /** The reel parameters of the Samples feed, as the server sends them in its own Samples commands. */
    static final String SAMPLES_PARAMS = "KgIIAjAJ";
    /** REEL_WATCH_INPUT_TYPE_SEEDLESS: the feed starts from no video. */
    static final int INPUT_SEEDLESS = 2;
    /** REEL_WATCH_SEQUENCE_PROVIDER_RPC: the next videos come from the reel watch sequence request. */
    static final int SEQUENCE_PROVIDER_RPC = 2;
    /** The sequence parameters that make the reel watch sequence request return the global Samples feed. */
    static final String SAMPLES_SEQUENCE_PARAMS = "QgIIAg==";
    /** REEL_WATCH_PRESENTER_TYPE_SAMPLES. */
    static final int PRESENTER_TYPE_SAMPLES = 2;
    static final int SAMPLES_PAGE_UI_TYPE = 171502;
    /** REEL_VIDEO_TYPE_MUSIC_SAMPLES and REEL_WATCH_EXPERIENCE_TYPE_MUSIC_SAMPLES. */
    static final int VIDEO_TYPE_SAMPLES = 8;
    static final int EXPERIENCE_TYPE_SAMPLES = 3;

    private SamplesTab() {
    }

    /** The tabs with a Samples tab after Home when the setting asks for one and the server sent none. */
    public static List<?> restore(@Nullable List<?> tabs) {
        // An older app has no Samples feed, even though its pivot item class can build the tab of the Settings button.
        if (tabs == null || !Settings.RESTORE_NAVIGATION_SAMPLES_TAB.get()
                || !PackageUtils.isVersionOrGreater(SAMPLES_MIN_VERSION)) {
            return tabs;
        }

        try {
            return withSamplesTab(tabs, Settings.HIDE_NAVIGATION_SAMPLES_BUTTON.get(),
                    Utils.isInternetReachable(), str("revanced_change_start_page_entry_samples"));
        } catch (Exception ex) {
            Logger.printException(() -> "SamplesTab: could not restore the Samples tab", ex);
            return tabs;
        }
    }

    /**
     * The tabs with a Samples tab after Home, or the same list when the tab is not wanted, not usable, or already
     * there. Samples needs the network and the stock offline bar never lists it; a user who hides the Samples
     * button does not want it either.
     */
    static List<?> withSamplesTab(@NonNull List<?> tabs, boolean hiddenByUser, boolean internetReachable,
                                  @NonNull String label) throws IOException {
        if (hiddenByUser || !internetReachable) {
            return tabs;
        }

        PivotTabFactory factory = null;
        int homeIndex = -1;
        for (int index = 0, size = tabs.size(); index < size; index++) {
            Object tab = tabs.get(index);
            if (tab instanceof NavigationPatch.PivotTab pivotTab) {
                String id = pivotTab.rvxPivotBrowseId();
                if (SAMPLES_TAB_ID.equals(id)) {
                    return tabs;
                }
                if (homeIndex < 0 && HOME_TAB_ID.equals(id)) {
                    homeIndex = index;
                }
            }
            if (factory == null && tab instanceof PivotTabFactory tabFactory) {
                factory = tabFactory;
            }
        }
        if (factory == null) {
            return tabs;
        }

        Object samplesTab = factory.rvxPivotTabFromBytes(samplesTabBytes(label));
        if (samplesTab == null) {
            return tabs;
        }

        int insertIndex = homeIndex + 1;
        List<Object> restored = new ArrayList<>(tabs.size() + 1);
        restored.addAll(tabs);
        restored.add(insertIndex, samplesTab);
        Logger.printDebug(() -> "SamplesTab: Samples tab restored at index " + insertIndex + " of " + tabs.size());
        return restored;
    }

    /** A serialized pivot item: the Samples icon and title, and the seedless Samples feed as its command. */
    static byte[] samplesTabBytes(String label) throws IOException {
        byte[] reelWatch = concat(
                string(REEL_PARAMS, SAMPLES_PARAMS),
                varint(REEL_SEQUENCE_PROVIDER, SEQUENCE_PROVIDER_RPC),
                string(REEL_SEQUENCE_PARAMS, SAMPLES_SEQUENCE_PARAMS),
                varint(REEL_INPUT_TYPE, INPUT_SEEDLESS),
                varint(REEL_PAGE_UI_TYPE, SAMPLES_PAGE_UI_TYPE),
                string(REEL_PARENT_TAB, SAMPLES_TAB_ID),
                varint(REEL_VIDEO_TYPE, VIDEO_TYPE_SAMPLES),
                message(REEL_PRESENTATION, varint(PRESENTATION_TYPE, PRESENTER_TYPE_SAMPLES)),
                message(REEL_EXPERIENCE, varint(EXPERIENCE_TYPE, EXPERIENCE_TYPE_SAMPLES)));

        return concat(
                string(TAB_ID, SAMPLES_TAB_ID),
                message(TAB_COMMAND, message(REEL_WATCH_ENDPOINT, reelWatch)),
                message(TAB_TITLE, message(RUNS, string(RUN_TEXT, label))),
                message(TAB_ICON, varint(ICON_TYPE, TAB_SAMPLES_ICON)));
    }

    static byte[] string(int field, String value) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        CodedOutputStream out = CodedOutputStream.newInstance(bytes);
        out.writeString(field, value);
        out.flush();
        return bytes.toByteArray();
    }

    static byte[] varint(int field, int value) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        CodedOutputStream out = CodedOutputStream.newInstance(bytes);
        out.writeInt32(field, value);
        out.flush();
        return bytes.toByteArray();
    }

    static byte[] message(int field, byte[] encoded) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        CodedOutputStream out = CodedOutputStream.newInstance(bytes);
        out.writeByteArray(field, encoded);
        out.flush();
        return bytes.toByteArray();
    }

    static byte[] concat(byte[]... parts) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        for (byte[] part : parts) {
            bytes.write(part, 0, part.length);
        }
        return bytes.toByteArray();
    }
}
