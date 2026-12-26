/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.content.Context;
import android.media.MediaPlayer;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.ads.ModelFields;
import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.BooleanSetting;

/** Runtime decisions for the specific UI paths matched by the patch bundle. */
public final class UiHooks {
    private UiHooks() {}

    static boolean enabled(String family, BooleanSetting setting) {
        HookStatus.invoked(family);
        try {
            return Utils.settingsReady() && setting.get();
        } catch (Throwable failure) {
            HookStatus.threw(family, "switch read", failure);
            return false;
        }
    }

    public static boolean hideScreenshotShare() {
        return enabled(FamilyNames.HIDE_SCREENSHOT_SHARE, Settings.HIDE_SCREENSHOT_SHARE);
    }

    public static boolean hideAssistant() {
        return enabled(FamilyNames.HIDE_ASSISTANT, Settings.HIDE_ASSISTANT);
    }

    public static boolean quietEmailReminder() {
        return enabled(FamilyNames.QUIET_EMAIL_REMINDER, Settings.QUIET_EMAIL_REMINDER);
    }

    /**
     * The Inbox is about to add its Updates section to the page. True leaves it out, and with it
     * the request that fills it. Off or paused, Updates load as they always did.
     */
    public static boolean hideInboxUpdates() {
        return enabled(FamilyNames.HIDE_INBOX_UPDATES, Settings.HIDE_INBOX_UPDATES);
    }

    /**
     * A pin's answer to whether it shows the "See more like this?" bubble, on its way out of the
     * pin. With Hide Home suggestions on, the answer is no; otherwise it's the pin's own, null
     * included. Never throws.
     */
    public static Boolean feedbackFlyout(Boolean shown) {
        return enabled(FamilyNames.FILTER_FEED, Settings.HIDE_HOME_SUGGESTIONS) ? Boolean.FALSE : shown;
    }

    /**
     * Pinterest has built a "Got a minute?" survey invite and is about to post it. True hands the
     * invite Maybe later's dismissal instead, so Pinterest marks it dismissed the way it would if
     * you'd tapped that, and it never shows. Off or paused, the invite shows as it always did.
     */
    public static boolean hideSurveyPrompts() {
        if (!enabled(FamilyNames.HIDE_SURVEY_PROMPTS, Settings.HIDE_SURVEY_PROMPTS)) return false;
        HookStatus.counted(FamilyNames.HIDE_SURVEY_PROMPTS, "survey invite declined");
        return true;
    }

    /**
     * Pinterest is about to open an advertiser sponsored poll, a survey of its own kind that pops up
     * rather than sitting in the feed. True skips it before anything is built, the way Pinterest
     * skips one when a poll is already open. Off or paused, the poll opens as it always did.
     */
    public static boolean hideSponsoredPolls() {
        if (!enabled(FamilyNames.HIDE_SURVEY_PROMPTS, Settings.HIDE_SURVEY_PROMPTS)) return false;
        HookStatus.counted(FamilyNames.HIDE_SURVEY_PROMPTS, "sponsored poll skipped");
        return true;
    }

    /**
     * Injected at the start of the main activity's connection handler, with whether the phone is
     * [online], non-zero for yes (#48). Offline, it puts up the bar that says so, and back online it swaps that bar for
     * "back online", which shows only after an offline bar. True returns before the offline bar is
     * built or shown, so neither appears. Coming back online always goes through, so a bar that was
     * already up when the switch went on still clears. Off or paused, the bar works as before.
     */
    public static boolean hideOfflineBanner(int online) {
        if (online != 0) return false;
        if (!enabled(FamilyNames.HIDE_POPUP_BANNERS, Settings.HIDE_OFFLINE_BANNER)) return false;
        HookStatus.counted(FamilyNames.HIDE_POPUP_BANNERS, "offline banner skipped");
        return true;
    }

    /** The close button on Pinterest's pop-up banner, a resource name it keeps. */
    static final String BANNER_DISMISS = "bannerOverlay_dismiss_icon_button";

    /** {@link #BANNER_DISMISS}'s id once looked up, 0 when the build has none; null until the first banner. */
    @Nullable
    private static volatile Integer bannerDismissId;

    /** The X's id, looked up by name once per process: a resource's id doesn't change while the app runs. */
    private static int bannerDismissId(View banner) {
        Integer known = bannerDismissId;
        if (known != null) return known;
        int id = banner.getResources().getIdentifier(BANNER_DISMISS, "id", banner.getContext().getPackageName());
        bannerDismissId = id;
        return id;
    }

    static void forgetBannerDismissIdForTests() {
        bannerDismissId = null;
    }

    /**
     * Pinterest has finished putting up a pop-up banner over the feed, such as "Shop recommended
     * merchants", the education container's banner it hands over before anything is drawn. With
     * Hide pop-up banners on, the banner's own X is clicked, so Pinterest closes it and marks it
     * dismissed the way it does when you tap that. A banner whose X has no listener is hidden
     * instead. Null, already hidden, off or paused, the banner is left as it is. Never throws.
     */
    public static void popupBanner(View banner) {
        if (!enabled(FamilyNames.HIDE_POPUP_BANNERS, Settings.HIDE_POPUP_BANNERS)) return;
        if (banner == null || banner.getVisibility() != View.VISIBLE) return;
        try {
            int id = bannerDismissId(banner);
            View dismiss = id == 0 ? null : banner.findViewById(id);
            if (dismiss != null && dismiss.performClick()) {
                HookStatus.counted(FamilyNames.HIDE_POPUP_BANNERS, "pop-up banner dismissed");
                return;
            }
            banner.setVisibility(View.GONE);
            HookStatus.counted(FamilyNames.HIDE_POPUP_BANNERS, "pop-up banner hidden without its X");
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.HIDE_POPUP_BANNERS, "pop-up banner", failure);
        }
    }

    /**
     * A pin page is about to add its related pins grid, or the refined list that stands in for it.
     * True leaves that list out of the page, so it never loads. Off or paused, the grid shows as it
     * always did.
     */
    public static boolean hideRelatedPins() {
        if (!enabled(FamilyNames.HIDE_RELATED_PINS, Settings.HIDE_RELATED_PINS)) return false;
        HookStatus.counted(FamilyNames.HIDE_RELATED_PINS, "related pins left out");
        return true;
    }

    /**
     * A pin page is about to wait for its related pins grid to load, showing gray placeholder tiles
     * until it does. With Hide related pins on the grid was never added, and folded it won't load
     * until the arrow is tapped, so either way true tells the page there's nothing to wait for.
     * Otherwise, or paused, the page waits as usual. Never throws.
     */
    public static boolean relatedPinsLoading() {
        if (enabled(FamilyNames.HIDE_RELATED_PINS, Settings.HIDE_RELATED_PINS)) {
            HookStatus.counted(FamilyNames.HIDE_RELATED_PINS, "related pins loading skipped");
            return true;
        }
        if (!RelatedPinsFold.folded()) return false;
        HookStatus.counted(FamilyNames.FOLD_RELATED_PINS, "related pins wait skipped");
        return true;
    }

    /**
     * Pinterest is about to place its pulsing blue ring over a button it wants to point out. True
     * with Hide blue highlight ring on, which leaves the ring unplaced and invisible. Never throws.
     */
    public static boolean hideHighlightRing() {
        if (!enabled(FamilyNames.HIDE_HIGHLIGHT_RING, Settings.HIDE_HIGHLIGHT_RING)) return false;
        HookStatus.counted(FamilyNames.HIDE_HIGHLIGHT_RING, "highlight ring skipped");
        return true;
    }

    /**
     * A pin in a grid (Home, search, a board, related pins) asks for the title it shows under the
     * image. True answers a blank one, and Pinterest then leaves the title line out with no space
     * kept for it. Off or paused, Pinterest's title goes through. Never throws.
     */
    public static boolean hideGridTitles() {
        if (!enabled(FamilyNames.HIDE_PIN_DESCRIPTION, Settings.HIDE_GRID_TITLES)) return false;
        HookStatus.counted(FamilyNames.HIDE_PIN_DESCRIPTION, "grid title left off");
        return true;
    }

    /**
     * A pin in a grid decides whether its footer gets the "..." button, non-zero for yes. Zero takes
     * the path Pinterest uses for a pin you hid, which draws no button. Long-pressing the pin still
     * opens its menu. Off or paused, Pinterest's answer goes through. Never throws.
     */
    public static int gridMenuButton(int shown) {
        if (!enabled(FamilyNames.HIDE_PIN_DESCRIPTION, Settings.HIDE_GRID_MENU_BUTTON) || shown == 0) return shown;
        HookStatus.counted(FamilyNames.HIDE_PIN_DESCRIPTION, "grid menu button left off");
        return 0;
    }

    /**
     * Pinterest's video view asks to hold the screen on, which it does for as long as the video
     * sits on the screen, playing or not. With Let the screen sleep on the view asks for nothing,
     * so the phone's own screen timeout applies. Off or paused, Pinterest's value goes through.
     */
    public static void keepScreenOn(View view, boolean on) {
        if (view == null) return;
        if (on && enabled(FamilyNames.LET_SCREEN_SLEEP, Settings.LET_SCREEN_SLEEP)) {
            HookStatus.counted(FamilyNames.LET_SCREEN_SLEEP, "screen hold skipped");
            on = false;
        }
        view.setKeepScreenOn(on);
    }

    /**
     * A pin page with a video asks its whole window to hold the screen on, when it opens and again a
     * few seconds later. With Let the screen sleep on that one flag stays off and the rest go through.
     */
    public static void addWindowFlags(Window window, int flags) {
        if (window == null) return;
        if ((flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0
                && enabled(FamilyNames.LET_SCREEN_SLEEP, Settings.LET_SCREEN_SLEEP)) {
            HookStatus.counted(FamilyNames.LET_SCREEN_SLEEP, "screen hold skipped");
            flags &= ~WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;
        }
        window.addFlags(flags);
    }

    /** The same for a window's flags set under a mask: the hold comes off, the mask still clears it. */
    public static void setWindowFlags(Window window, int flags, int mask) {
        if (window == null) return;
        if ((flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0
                && enabled(FamilyNames.LET_SCREEN_SLEEP, Settings.LET_SCREEN_SLEEP)) {
            HookStatus.counted(FamilyNames.LET_SCREEN_SLEEP, "screen hold skipped");
            flags &= ~WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;
        }
        window.setFlags(flags, mask);
    }

    /**
     * A pin page read the pin's visual search crops for its lens button. With Hide visual search
     * thumbnails on it gets none, which is how a pin without crops reads, so the button stays the
     * plain lens. Never throws.
     */
    public static ArrayList<?> visualSearchThumbnails(ArrayList<?> found) {
        if (found == null || !enabled(FamilyNames.HIDE_VISUAL_SEARCH_THUMBNAILS, Settings.HIDE_VISUAL_SEARCH_THUMBNAILS)) return found;
        HookStatus.counted(FamilyNames.HIDE_VISUAL_SEARCH_THUMBNAILS, "visual search thumbnails hidden");
        return null;
    }

    /**
     * A pin's creator row has been drawn, handed over by its avatar. With Hide creator name on pins
     * on, everything next to the avatar in its row goes: the name and its badges. The row keeps its
     * own click, so the avatar still opens the profile. Null, off or paused, the row stays as it is.
     * Never throws.
     */
    public static void creatorName(View avatar) {
        if (!enabled(FamilyNames.HIDE_CREATOR_NAME, Settings.HIDE_CREATOR_NAME)) return;
        if (avatar == null || !(avatar.getParent() instanceof ViewGroup)) return;
        try {
            ViewGroup row = (ViewGroup) avatar.getParent();
            boolean hid = false;
            for (int i = 0; i < row.getChildCount(); i++) {
                View child = row.getChildAt(i);
                if (child == avatar || child.getVisibility() == View.GONE) continue;
                child.setVisibility(View.GONE);
                hid = true;
            }
            if (hid) HookStatus.counted(FamilyNames.HIDE_CREATOR_NAME, "creator name hidden");
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.HIDE_CREATOR_NAME, "creator row", failure);
        }
    }

    /**
     * Pinterest is making the player for the chime it plays when a pin is saved, and {@code sound}
     * is that chime. With Custom save sound on and a file picked, the file plays on a player of its
     * own and Pinterest gets none, which it checks for before playing. Its own player would be
     * freed as the Save to sheet or the pin page stops, cutting the sound off. Off, paused, with
     * nothing picked, or with a file that no longer opens, Pinterest gets the player for its own
     * chime, made the way it makes it.
     */
    @Nullable
    public static MediaPlayer saveSound(Context context, int sound) {
        return playPickedSaveSound(context, false) ? null : MediaPlayer.create(context, sound);
    }

    /**
     * Pinterest is making the player for a sound it plays as a save is tapped: its tap sound on a
     * Save button, or the chime a pin page plays at the tap before the save has landed and plays
     * again once it has (#63). With Custom save sound on and a save sound picked, Pinterest gets no
     * player and the save's own sound is armed instead. It plays once: at the board pick when a Save
     * to sheet opens, when the save lands, or a moment after the tap. With No tap sound when saving
     * on (#67), the tap sound gets no player either, and doesn't stand in for a picked file that
     * won't open. Otherwise Pinterest gets the player for its own sound, made the way it makes it.
     */
    @Nullable
    public static MediaPlayer saveTapSound(Context context, int sound) {
        try {
            boolean quiet = SilentSaves.quiets(context, sound);
            if (context != null && pickedSoundReady(false)) {
                SaveSound.tap(context, false, quiet ? 0 : sound);
                HookStatus.counted(FamilyNames.CUSTOM_SAVE_SOUND, "save tap sound held");
                return null;
            }
            if (quiet) {
                HookStatus.counted(FamilyNames.CUSTOM_SAVE_SOUND, "save tap sound silenced");
                return null;
            }
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.CUSTOM_SAVE_SOUND, "save tap sound", failure);
        }
        return MediaPlayer.create(context, sound);
    }

    /** Set when {@link #boardPickSound} played the sound for the board pick its helper is sounding. */
    private static boolean pickSounded;

    /**
     * Pinterest's helper for the chime on a save into a picked board is starting, and
     * {@code soundOn} is Pinterest's own sound setting. Pinterest chimes there only when the Save to
     * sheet came from a pin page's own Save button, so a save tapped anywhere else, a long press
     * slid onto Save or the Save under a pin on the grid, sounded at the tap before any board was
     * picked (#63). When a tap opened this Save to sheet, its sound plays here, at the pick, and the
     * chime check that follows stays quiet.
     */
    public static void boardPickSound(int soundOn, Context context) {
        pickSounded = false;
        try {
            if (soundOn == 0 || context == null || !pickedSoundReady(true) || !SaveSound.picking()) return;
            pickSounded = SaveSound.landed(context, true, false) != SaveSound.Outcome.FAILED;
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.CUSTOM_SAVE_SOUND, "board pick sound", failure);
        }
    }

    /**
     * Pinterest is about to play its chime for a pin saved into a board you picked on the Save to
     * sheet, and {@code allowed} is its own answer to whether sound may play: its sound setting, the
     * ringer and the media volume. Non-zero lets Pinterest's chime play. With Custom save sound on,
     * the board save sound plays instead, or the save sound when no board one is picked, and the
     * answer is zero so the chime doesn't play over it. When {@link #boardPickSound} already sounded
     * this pick, nothing more plays.
     */
    public static int boardSaveSound(int allowed, Context context) {
        boolean sounded = pickSounded;
        pickSounded = false;
        if (allowed == 0 || sounded) return 0;
        return playPickedSaveSound(context, true) ? 0 : allowed;
    }

    /**
     * A pin is being saved with one tap on the Save button under it or a long press slid onto Save,
     * and Pinterest plays nothing for the save itself (#48). {@code soundOn} is Pinterest's own sound
     * setting. With Custom save sound on and that setting on, the save's sound is armed, the board
     * one when picked: it plays at the board pick when a Save to sheet opens, and a moment after the
     * tap when the pin goes straight into a board (#63).
     */
    public static void quickSaveSound(int soundOn) {
        try {
            if (soundOn == 0) return;
            Context context = Utils.getContext();
            if (context == null || !pickedSoundReady(true)) return;
            SaveSound.tap(context, true, 0);
            HookStatus.counted(FamilyNames.CUSTOM_SAVE_SOUND, "one-tap save sound held");
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.CUSTOM_SAVE_SOUND, "one-tap save sound", failure);
        }
    }

    /**
     * A pin on a board tab is being saved straight into that tab's board, and Pinterest plays
     * nothing for it (#48, #67). {@code soundOn} is Pinterest's own sound setting. No Save to sheet
     * opens on this way and no chime follows, so with Custom save sound on the picked sound, the
     * board one first, plays right at the tap.
     */
    public static void boardTabSaveSound(int soundOn) {
        try {
            if (soundOn == 0) return;
            Context context = Utils.getContext();
            if (context == null || !pickedSoundReady(true)) return;
            SaveSound.saved(context);
            HookStatus.counted(FamilyNames.CUSTOM_SAVE_SOUND, "board tab save sounded");
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.CUSTOM_SAVE_SOUND, "board tab save sound", failure);
        }
    }

    /**
     * A Save to sheet or a board made while saving is opening. The sound of the save tapped just
     * before it waits for the board pick (#63).
     */
    public static void savePickerOpening() {
        try {
            if (!enabled(FamilyNames.CUSTOM_SAVE_SOUND, Settings.CUSTOM_SAVE_SOUND)) return;
            SaveSound.pickerOpened();
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.CUSTOM_SAVE_SOUND, "save sheet opening", failure);
        }
    }

    /** True with Custom save sound on and a sound picked for this kind of save. */
    static boolean pickedSoundReady(boolean board) {
        if (!enabled(FamilyNames.CUSTOM_SAVE_SOUND, Settings.CUSTOM_SAVE_SOUND)) return false;
        return board && SaveSound.BOARD.picked() != null || SaveSound.MAIN.picked() != null;
    }

    /**
     * A save landed where Pinterest sounds it. Plays the picked sound while Custom save sound is
     * on, for a save into a board the board sound when one is picked and the save sound otherwise,
     * unless this save's sound already played.
     *
     * @return true when the picked sound played or this save's sound already did, false for Pinterest's own.
     */
    static boolean playPickedSaveSound(@Nullable Context context, boolean board) {
        if (context == null) return false;
        try {
            if (!pickedSoundReady(board)) return false;
            // Pinterest is making its own sound's player at both of these landings.
            return SaveSound.landed(context, board, true) != SaveSound.Outcome.FAILED;
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.CUSTOM_SAVE_SOUND, "picked sound", failure);
            return false;
        }
    }

    /** The toast class a test stands in for the save toasts patching names. */
    static volatile Class<?> saveToastForTests;
    static volatile Class<?> downloadToastForTests;

    /** The toast class a test stands in for the ones patching names as showing a text they were handed. */
    static volatile Class<?> messageToastForTests;

    /** True drops a save confirmation or follow suggestion before Pinterest's toast container builds it. */
    public static boolean hideSaveToast(Object toast) {
        boolean on = enabled(FamilyNames.HIDE_SAVE_TOASTS, Settings.HIDE_SAVE_TOASTS);
        boolean hide = on && saveToast(toast);
        // Asked in this order so a toast that isn't a download never counts as a use of its switch.
        boolean download = !hide && downloadToast(toast) && quietDownloads();
        // With Debug logging on, every toast that reaches the container is named with what became
        // of it. A save toast that still shows then either prints as shown, which names a model
        // patching didn't know, or prints nothing, which means Pinterest showed it some other way.
        Logger.printDebug(() -> "Toast " + (toast == null ? "null" : toast.getClass().getName())
                + (hide || download ? " hidden" : on ? " shown" : " shown, switch off or paused"));
        if (download) {
            HookStatus.counted(FamilyNames.HIDE_SAVE_TOASTS, "download toast hidden");
            return true;
        }
        if (!hide) return false;
        HookStatus.counted(FamilyNames.HIDE_SAVE_TOASTS, "save toast hidden");
        return true;
    }

    /** True while Hide download toasts is on, which also quiets Hush's own download messages. */
    public static boolean quietDownloads() {
        return enabled(FamilyNames.HIDE_SAVE_TOASTS, Settings.HIDE_DOWNLOAD_TOASTS);
    }

    /**
     * A toast model that only ever says a pin reached the phone, or any toast holding the words or
     * text id of "Image downloaded!" or "Video downloaded!". Those fields are read only with the
     * switch on, so a toast costs nothing extra otherwise.
     */
    private static boolean downloadToast(Object toast) {
        Class<?> forced = downloadToastForTests;
        if (forced != null) return forced.isInstance(toast);
        try {
            return isDownloadToast(toast) || Utils.settingsReady() && Settings.HIDE_DOWNLOAD_TOASTS.get()
                    && DownloadToastTexts.holdsDownload(toast, Utils.getActivity(), Utils.getContext());
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_SAVE_TOASTS, "download toast model", failure);
            return false;
        }
    }

    private static boolean saveToast(Object toast) {
        Class<?> forced = saveToastForTests;
        if (forced != null) return forced.isInstance(toast);
        try {
            return isSaveToast(toast) || isSaveTextToast(toast)
                    || messageToast(toast) && SaveToastTexts.holdsSave(toast, Utils.getActivity(), Utils.getContext());
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_SAVE_TOASTS, "toast model", failure);
            return false;
        }
    }

    private static boolean messageToast(Object toast) {
        Class<?> forced = messageToastForTests;
        return forced != null ? forced.isInstance(toast) : isMessageToast(toast);
    }

    /** Answers false here. Patching writes instance checks for the save toast models found in that build. */
    public static boolean isSaveToast(Object toast) {
        return false;
    }

    /**
     * Answers false here. Patching writes checks for the toast models that show whatever text an
     * object they hold builds, true when that object is one that builds a save confirmation.
     */
    public static boolean isSaveTextToast(Object toast) {
        return false;
    }

    /**
     * Answers false here. Patching writes instance checks for the toast models that say a pin was
     * downloaded to the phone.
     */
    public static boolean isDownloadToast(Object toast) {
        return false;
    }

    /**
     * Answers false here. Patching writes instance checks for the toast models that show a text
     * they were handed and that a screen that saves pins builds. The same models carry "Moved Pin"
     * and "Section created", so one of them is a save toast only when its text reads as a save.
     */
    public static boolean isMessageToast(Object toast) {
        return false;
    }

    /**
     * Stands in for Toast.makeText in the screens that save a pin. Pinterest confirms some saves
     * with an Android toast instead of its own: from the board picker while it counts a browser
     * tab it opened as still open, for a pin saved from another app's share sheet, and for a save
     * to a board section outside its home screen. None of those reach the toast container. With
     * the switch on, a save confirmation comes back as a toast that never shows. Any other text,
     * and every text while the switch is off or HushPinterest is paused, is the toast Android makes.
     */
    public static Toast androidToast(Context context, CharSequence text, int duration) {
        if (hideAndroidToast(context, text)) return new QuietToast(context);
        return Toast.makeText(context, text, duration);
    }

    /** The same for a toast made from a text's resource id. */
    public static Toast androidToast(Context context, int text, int duration) {
        if (hideAndroidToast(context, resourceText(context, text))) return new QuietToast(context);
        return Toast.makeText(context, text, duration);
    }

    private static boolean hideAndroidToast(Context context, CharSequence text) {
        boolean on = enabled(FamilyNames.HIDE_SAVE_TOASTS, Settings.HIDE_SAVE_TOASTS);
        boolean hide = on && context != null && saveText(context, text);
        // The line for a toast that never reaches the container. The text stays out of the log: it
        // can hold a board's name.
        Logger.printDebug(() -> "Android toast from a save screen"
                + (hide ? " hidden" : on ? " shown" : " shown, switch off or paused"));
        if (!hide) return false;
        HookStatus.counted(FamilyNames.HIDE_SAVE_TOASTS, "save toast hidden");
        return true;
    }

    private static boolean saveText(Context context, CharSequence text) {
        try {
            return SaveToastTexts.matches(text, context, Utils.getActivity(), Utils.getContext());
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_SAVE_TOASTS, "toast text", failure);
            return false;
        }
    }

    private static CharSequence resourceText(Context context, int text) {
        try {
            return context.getText(text);
        } catch (RuntimeException missing) {
            return null;
        }
    }

    /** What Pinterest gets back in place of a save confirmation: a toast whose show() does nothing. */
    private static final class QuietToast extends Toast {
        QuietToast(Context context) {
            super(context);
        }

        @Override public void show() {
        }
    }

    /**
     * Stands in for the Save to sheet's add of the board Pinterest suggests for the pin, which goes
     * under your own boards. The cell goes into the list unless the switch is on, so off or paused
     * the sheet keeps it. The add runs outside any catch, so nothing here can drop the cell by failing.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void suggestedBoard(Collection cells, Object board) {
        if (enabled(FamilyNames.HIDE_SUGGESTED_BOARDS, Settings.HIDE_SUGGESTED_BOARDS)) {
            HookStatus.counted(FamilyNames.HIDE_SUGGESTED_BOARDS, "suggested board hidden");
            return;
        }
        cells.add(board);
    }

    /** Whether the last suggested names to go into the list Save to sheet were taken out. */
    private static volatile boolean suggestedNamesHidden;

    /**
     * The list Save to sheet's suggested board names (#32), right before they go in under your
     * boards and Profile. With the switch on they're taken out, so the list ends with your boards.
     * Off, paused, or a list that can't be changed, they go in as they were.
     */
    @SuppressWarnings("rawtypes")
    public static void suggestedBoardNames(List names) {
        suggestedNamesHidden = false;
        if (names == null || !enabled(FamilyNames.HIDE_SUGGESTED_BOARDS, Settings.HIDE_SUGGESTED_BOARDS)) return;
        try {
            boolean had = !names.isEmpty();
            names.clear();
            suggestedNamesHidden = true;
            if (had) HookStatus.counted(FamilyNames.HIDE_SUGGESTED_BOARDS, "suggested board names hidden");
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.HIDE_SUGGESTED_BOARDS, "suggested board names", failure);
        }
    }

    /**
     * How many suggested names the list Save to sheet notes it holds, right after they went in. It's
     * none once {@link #suggestedBoardNames} took them out, so no row is laid out as one; otherwise
     * it's Pinterest's count.
     */
    public static int suggestedBoardNameCount(int count) {
        if (count <= 0 || !suggestedNamesHidden) return count;
        return enabled(FamilyNames.HIDE_SUGGESTED_BOARDS, Settings.HIDE_SUGGESTED_BOARDS) ? 0 : count;
    }

    /**
     * Stands in for the add that puts the Creator Hub button in the row of buttons under your own
     * profile's header (#62). The button goes in unless the switch is on, so off or paused the row
     * is as Pinterest built it. Creator Hub is still in Pinterest's own settings.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void creatorHubButton(Collection buttons, Object button) {
        if (enabled(FamilyNames.HIDE_HEADER_BUTTONS, Settings.HIDE_CREATOR_HUB)) {
            HookStatus.counted(FamilyNames.HIDE_HEADER_BUTTONS, "Creator Hub button hidden");
            return;
        }
        buttons.add(button);
    }

    /**
     * The board suggestions card on your profile, titled "Keep track of what inspires you" until
     * Pinterest has suggestions and "Board suggestions" after. Every screen that shows it uses the
     * same card view, which measures zero while the switch is on.
     */
    public static int boardSuggestionsVisibility(int requested) {
        return enabled(FamilyNames.HIDE_HEADER_BUTTONS, Settings.HIDE_CREATOR_HUB) ? View.GONE : requested;
    }

    public static int boardSuggestionsMeasureSpec(int requested) {
        return enabled(FamilyNames.HIDE_HEADER_BUTTONS, Settings.HIDE_CREATOR_HUB)
                ? View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.EXACTLY) : requested;
    }

    /** All the way up, in the percent of the screen the Save to sheet opens at. */
    static final int FULL_SHEET = 100;

    /**
     * The grid Save to sheet's opening height, in percent of the screen. Pinterest opens it part way
     * up for anything under 100. While the switch is on with Full screen picked it opens all the way.
     * Fit your boards opens it at Pinterest's height and {@link #saveSheetView} then fits it to the
     * boards. Pinterest's own height keeps it as it is. Off or paused, it opens at the height Pinterest gave.
     */
    public static int saveSheetHeight(int percent) {
        if (!enabled(FamilyNames.EXPAND_BOARD_LIST, Settings.EXPAND_BOARD_LIST) || percent >= FULL_SHEET) return percent;
        if (!BoardSheet.FULL.equals(BoardSheet.size())) return percent;
        HookStatus.counted(FamilyNames.EXPAND_BOARD_LIST, "sheet opened all the way");
        return FULL_SHEET;
    }

    /**
     * Called with the grid Save to sheet's view first thing in its onViewCreated. With Fit your
     * boards picked, the sheet takes the height of its boards once they're laid out, so Create new
     * board sits right under the last one rather than at the bottom of a sheet sized for three.
     */
    public static void saveSheetView(View sheet) {
        if (sheet == null || !enabled(FamilyNames.EXPAND_BOARD_LIST, Settings.EXPAND_BOARD_LIST)) return;
        if (!BoardSheet.FIT.equals(BoardSheet.size())) return;
        try {
            BoardSheet.gridSheet(sheet);
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.EXPAND_BOARD_LIST, "grid sheet size", failure);
        }
    }

    /**
     * The state the list Save to sheet (#33), the one people with more than three boards get, is
     * about to open in, with the fragment showing it. Pinterest opens it part way up. While the
     * switch is on it opens all the way, sized by {@link BoardSheet}, unless Pinterest's own height
     * is picked. Other states, or off or paused, go through as they were.
     */
    public static int boardSheetState(Object fragment, int state) {
        if (state != BoardSheet.COLLAPSED && state != BoardSheet.EXPANDED) return state;
        if (!enabled(FamilyNames.EXPAND_BOARD_LIST, Settings.EXPAND_BOARD_LIST)) return state;
        String size = BoardSheet.size();
        if (BoardSheet.OWN.equals(size)) {
            HookStatus.counted(FamilyNames.EXPAND_BOARD_LIST, "list sheet left at Pinterest's height");
            return state;
        }
        try {
            BoardSheet.open(fragment, size);
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.EXPAND_BOARD_LIST, "list sheet size", failure);
        }
        if (state == BoardSheet.COLLAPSED) HookStatus.counted(FamilyNames.EXPAND_BOARD_LIST, "list sheet opened all the way");
        return BoardSheet.EXPANDED;
    }

    /** The board order keys Pinterest's API takes, as the profile's sort options name them (14.45.0). */
    static final List<String> BOARD_SORTS = Arrays.asList("alphabetical", "custom", "last_pinned_to", "newest", "oldest");
    /** The order a profile shows its boards in until you pick one, Pinterest's most recent first. */
    static final String DEFAULT_PROFILE_SORT = "last_pinned_to";
    /** The board order key the signed-in user last came with, "" for none, null before any user was read. */
    private static volatile String profileSortKey;

    /**
     * Injected in front of each return of Pinterest's getter for the signed-in user, with the board
     * order key that user chose on their profile. Only noted here, and only while the switch is on
     * and nothing's paused; the board picker reads it. Pinterest reads the user often, so a switch
     * turned on picks the order up on the next read.
     */
    public static void profileBoardSort(String key) {
        if (!enabled(FamilyNames.BOARD_ORDER_WHEN_SAVING, Settings.BOARD_ORDER_WHEN_SAVING)) return;
        profileSortKey = key == null ? "" : key;
    }

    static void forgetProfileSort() {
        profileSortKey = null;
    }

    /**
     * The sort the Save to sheet's request for your boards asks for. Pinterest asks for A to Z. While
     * the switch is on it asks for the order your profile shows them in, its default when you never
     * picked one; otherwise, paused, or before Pinterest read who you are, Pinterest's own sort.
     */
    public static String boardPickerSort(String sort) {
        if (!enabled(FamilyNames.BOARD_ORDER_WHEN_SAVING, Settings.BOARD_ORDER_WHEN_SAVING)) return sort;
        String key = profileSortKey;
        if (key == null) return sort;
        String wanted = BOARD_SORTS.contains(key) ? key : DEFAULT_PROFILE_SORT;
        if (wanted.equals(sort)) return sort;
        HookStatus.counted(FamilyNames.BOARD_ORDER_WHEN_SAVING, "boards listed in the profile's order");
        return wanted;
    }

    /**
     * #48, Save right away. The pause in milliseconds Pinterest waits after you tap a board on the
     * list Save to sheet opened from a pin, before it sends the save. Nothing waits on the server
     * then: it's a fixed pause so the board's row can show its tap. The sheet closes and the save
     * starts as soon as it's over, and a save that fails still says so. While the switch is on there's
     * no pause; off or paused, Pinterest's.
     */
    public static long boardSavePause(long pause) {
        if (pause <= 0 || !enabled(FamilyNames.EXPAND_BOARD_LIST, Settings.SAVE_RIGHT_AWAY)) return pause;
        HookStatus.counted(FamilyNames.EXPAND_BOARD_LIST, "save sent without the pause");
        return 0;
    }

    /**
     * #48, Don't autoplay pin videos. 1 when a video Pinterest has nothing saved for should wait
     * paused for a tap on play, and when a pin page you leave should keep its video paused for when
     * you come back. Idea pin pages ask too before they play their page's video. 0 keeps Pinterest's
     * own start. The answer goes straight into Pinterest's paused flag, so it's only ever 0 or 1.
     */
    public static int pinVideoWaits() {
        if (!enabled(FamilyNames.PIN_VIDEO_PLAYBACK, Settings.NO_PIN_VIDEO_AUTOPLAY)) return 0;
        HookStatus.counted(FamilyNames.PIN_VIDEO_PLAYBACK, "video waits for play");
        return 1;
    }

    /**
     * #48, Start pin videos muted. 1 when the video of a pin you just opened or swiped to should
     * start with the sound off. The answer goes straight into Pinterest's sound flag, so it's only
     * ever 0 or 1. The speaker button still turns the sound on for that video.
     */
    public static int pinVideoStartsMuted() {
        if (!enabled(FamilyNames.PIN_VIDEO_PLAYBACK, Settings.START_PIN_VIDEOS_MUTED)) return 0;
        HookStatus.counted(FamilyNames.PIN_VIDEO_PLAYBACK, "video started muted");
        return 1;
    }

    /** True has Pinterest's image model answer its original rendition first, where it has one. */
    public static boolean originalImages() {
        return enabled(FamilyNames.ORIGINAL_IMAGES, Settings.ORIGINAL_IMAGES);
    }

    /**
     * The images key that asks Pinterest's API for a pin's original. Its collage requests name the
     * original originals, but a pin request with that key fails and the home feed doesn't load
     * (S25, 2026-10-06), so pins ask for orig. An originals entry Pinterest sent anyway still counts.
     */
    static final String ORIGINAL = "orig", ORIGINALS = "originals";

    /** Adds the original to the image sizes Pinterest asks its API to send with each pin. */
    public static void imageSizes(Set<String> sizes) {
        if (sizes == null || !originalImages()) return;
        try {
            sizes.add(ORIGINAL);
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.ORIGINAL_IMAGES, "image sizes", failure);
        }
    }

    /**
     * #61. The field lists Pinterest sends only when it writes a pin: a new pin, shared from a browser
     * or picked from the gallery, a new idea pin, a scheduled pin and a pin edit. Each is built from
     * the same size set [imageSizes] adds the original to, and a new pin that asked for it failed with
     * "we found an error while creating your pin" while the switch was on. Feeds, closeups and saves
     * keep asking for it. Names of Pinterest's field list types, which its builder keeps in 14.46.0.
     */
    static final List<String> WRITE_FIELD_TYPES = Collections.unmodifiableList(Arrays.asList(
            "BOARD_SECTION_PIN_JOIN", "IDEA_PIN_CREATE_FIELDS", "SCHEDULED_PIN_FEED", "PIN_EDIT_ADD", "DID_IT_EDIT_ADD"));

    /**
     * The fields text Pinterest built for a request of [type], without the original size when the
     * request writes a pin. Every other request keeps its text as built, and so does every request
     * while the switch is off or paused, since only [imageSizes] with the switch on puts orig there.
     */
    public static String requestFields(Object type, String fields) {
        if (!(type instanceof Enum<?>) || fields == null || !WRITE_FIELD_TYPES.contains(((Enum<?>) type).name())) return fields;
        if (!originalImages()) return fields;
        try {
            String kept = withoutOriginalSize(fields);
            if (!kept.equals(fields)) HookStatus.counted(FamilyNames.ORIGINAL_IMAGES, "original left out of a pin write");
            return kept;
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.ORIGINAL_IMAGES, "request fields", failure);
            return fields;
        }
    }

    /**
     * [fields] with orig taken out of every size list. Pinterest writes a list as key[a,b,c] and puts
     * commas between fields, so a list left with no size goes too. Text with no orig comes back as is.
     */
    static String withoutOriginalSize(String fields) {
        List<String> entries = new ArrayList<>();
        int depth = 0, start = 0;
        for (int at = 0; at < fields.length(); at++) {
            char c = fields.charAt(at);
            if (c == '[') depth++;
            else if (c == ']') depth = Math.max(0, depth - 1);
            else if (c == ',' && depth == 0) {
                entries.add(fields.substring(start, at));
                start = at + 1;
            }
        }
        entries.add(fields.substring(start));
        StringBuilder out = new StringBuilder(fields.length());
        boolean changed = false, first = true;
        for (String entry : entries) {
            String kept = entryWithoutOriginal(entry);
            if (kept != entry) changed = true;
            if (kept == null) continue;
            if (!first) out.append(',');
            out.append(kept);
            first = false;
        }
        return changed ? out.toString() : fields;
    }

    /** One field without orig in its size list, the same object when it had none, or null when orig was its only size. */
    private static String entryWithoutOriginal(String entry) {
        int open = entry.indexOf('['), close = entry.length() - 1;
        if (open < 0 || close <= open || entry.charAt(close) != ']') return entry;
        StringBuilder kept = new StringBuilder();
        boolean dropped = false;
        for (String size : entry.substring(open + 1, close).split(",", -1)) {
            if (ORIGINAL.equals(size)) {
                dropped = true;
                continue;
            }
            if (kept.length() > 0) kept.append(',');
            kept.append(size);
        }
        if (!dropped) return entry;
        return kept.length() == 0 ? null : entry.substring(0, open + 1) + kept + "]";
    }

    /**
     * The pin's original image in place of the large one its closeup shows. Pinterest's large image
     * stays when the switch is off, or when no original arrived as the same kind of image model
     * with its dimensions and a Pinterest media address.
     */
    public static Object closeupImage(Object pin, Object large) {
        if (pin == null || large == null || !originalImages()) return large;
        try {
            Object images = ModelFields.read(ModelFields.of(pin.getClass()), pin, "images");
            if (!(images instanceof Map<?, ?>)) return large;
            Object original = ((Map<?, ?>) images).get(ORIGINAL);
            if (original == null) original = ((Map<?, ?>) images).get(ORIGINALS);
            if (original == null || original.getClass() != large.getClass()) return large;
            Map<String, Field> fields = ModelFields.of(original.getClass());
            if (!dimension(ModelFields.read(fields, original, "width")) || !dimension(ModelFields.read(fields, original, "height"))
                    || !mediaAddress(ModelFields.read(fields, original, "url"))) return large;
            HookStatus.counted(FamilyNames.ORIGINAL_IMAGES, "closeup original shown");
            return original;
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.ORIGINAL_IMAGES, "closeup image", failure);
            return large;
        }
    }

    /**
     * Android refuses to draw a bitmap over 100 MB, about 25 million pixels, and a page's image view
     * gives its loader no target size to shrink to.
     */
    private static final double MAX_PAGE_PIXELS = 24_000_000d;

    /** The width from which a size is a page's picture, not a thumbnail or a placeholder. */
    private static final int LARGE_PAGE_WIDTH = 736;

    /**
     * An idea pin page's original address, or null to keep what Pinterest picked. A page chooses its
     * picture by size from its own image list, so the pin image [closeupImage] replaces never reaches
     * it (14.45.0). Only large sizes change.
     */
    public static String pageImage(Map<?, ?> images, String size) {
        if (images == null || !largeSize(size) || !originalImages()) return null;
        try {
            Object original = images.get(ORIGINAL);
            if (original == null) original = images.get(ORIGINALS);
            if (original == null) return null;
            Map<String, Field> fields = ModelFields.of(original.getClass());
            Object width = ModelFields.read(fields, original, "width");
            Object height = ModelFields.read(fields, original, "height");
            Object url = ModelFields.read(fields, original, "url");
            if (!dimension(width) || !dimension(height) || !mediaAddress(url)
                    || ((Number) width).doubleValue() * ((Number) height).doubleValue() > MAX_PAGE_PIXELS) return null;
            HookStatus.counted(FamilyNames.ORIGINAL_IMAGES, "idea pin original shown");
            return (String) url;
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.ORIGINAL_IMAGES, "page image", failure);
            return null;
        }
    }

    private static final String IMAGE_HOST = "i.pinimg.com", ORIGINALS_PATH = "/originals/";

    /**
     * Where to ask next after the image host refused an original, or null to let the answer stand.
     * Pinterest's data can name a .jpg original for a picture uploaded as a .png or .webp. The host
     * answers that address 403, and the picture stayed a grey box (14.45.0).
     */
    public static String originalRetry(int status, Object address) {
        if (status != 403 && status != 404 || address == null || !originalImages()) return null;
        try {
            String next = nextOriginal(address.toString());
            if (next != null) HookStatus.counted(FamilyNames.ORIGINAL_IMAGES, "refused original retried");
            return next;
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.ORIGINAL_IMAGES, "original retry", failure);
            return null;
        }
    }

    /**
     * The next address for a refused original: .jpg, then .png, then .webp, then the 736x copy every
     * picture has. Only an original has a next address, so the walk always ends.
     */
    static String nextOriginal(String address) {
        URI uri;
        try {
            uri = new URI(address);
        } catch (URISyntaxException malformed) {
            return null;
        }
        String path = uri.getRawPath();
        if (!"https".equalsIgnoreCase(uri.getScheme()) || !IMAGE_HOST.equalsIgnoreCase(uri.getHost())
                || uri.getPort() != -1 || uri.getRawUserInfo() != null || path == null || !path.startsWith(ORIGINALS_PATH)) return null;
        int dot = path.lastIndexOf('.');
        if (dot <= path.lastIndexOf('/')) return null;
        String stem = path.substring(0, dot), base = "https://" + IMAGE_HOST;
        switch (path.substring(dot + 1).toLowerCase(Locale.ROOT)) {
            case "jpg":
            case "jpeg":
                return base + stem + ".png";
            case "png":
                return base + stem + ".webp";
            default:
                return base + "/736x/" + stem.substring(ORIGINALS_PATH.length()) + ".jpg";
        }
    }

    /** Whether a size key such as 1200x names a width of at least [LARGE_PAGE_WIDTH]. */
    private static boolean largeSize(String size) {
        if (size == null || !size.endsWith("x")) return false;
        try {
            return Integer.parseInt(size.substring(0, size.length() - 1)) >= LARGE_PAGE_WIDTH;
        } catch (NumberFormatException notAWidth) {
            return false;
        }
    }

    /**
     * Pinterest's closeup reads both dimensions as doubles and reads a missing one as zero, which
     * would size the image wrong. It also steps down to a smaller size for an image past the
     * screen's texture limit, so an original wider or taller than 8192 keeps the large image.
     */
    private static boolean dimension(Object value) {
        if (!(value instanceof Number)) return false;
        double number = ((Number) value).doubleValue();
        return number >= 1 && number <= 8192;
    }

    private static boolean mediaAddress(Object value) {
        if (!(value instanceof String)) return false;
        try {
            URI uri = new URI((String) value);
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
            return "https".equalsIgnoreCase(uri.getScheme()) && uri.getRawUserInfo() == null
                    && (host.equals("pinimg.com") || host.endsWith(".pinimg.com"));
        } catch (URISyntaxException malformed) {
            return false;
        }
    }

    public static boolean disableUpdateNag() {
        return enabled(FamilyNames.DISABLE_UPDATE_NAG, Settings.DISABLE_UPDATE_NAG);
    }

    public static int searchHistoryVisibility(int requested) {
        return enabled(FamilyNames.HIDE_SEARCH_HISTORY, Settings.HIDE_SEARCH_HISTORY) ? View.GONE : requested;
    }

    public static int searchHistoryMeasureSpec(int requested) {
        return enabled(FamilyNames.HIDE_SEARCH_HISTORY, Settings.HIDE_SEARCH_HISTORY)
                ? View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.EXACTLY) : requested;
    }

    /** The typing-screen rows HushPinterest hid, held weakly like {@link #HIDDEN_TOPIC_ROWS}. */
    private static final Set<View> HIDDEN_RECENT_ROWS = Collections.synchronizedSet(
            Collections.newSetFromMap(new WeakHashMap<>()));

    /**
     * Pinterest is binding a row of the screen tapping the search bar opens. The same row shows a
     * recent search or a suggestion for typed text, and Pinterest gives only a recent search the
     * button that clears it, which is what {@code recent} says. With the switch on a recent search
     * goes GONE and joins the hidden rows. A row bound again as a suggestion, or bound with the switch
     * off or paused, comes back if HushPinterest hid it.
     */
    public static void recentSearchRow(View row, boolean recent) {
        if (row == null) return;
        try {
            boolean hide = enabled(FamilyNames.HIDE_SEARCH_HISTORY, Settings.HIDE_SEARCH_HISTORY) && recent;
            hideRow(HIDDEN_RECENT_ROWS, row, hide);
            if (hide && HIDDEN_RECENT_ROWS.contains(row)) HookStatus.counted(FamilyNames.HIDE_SEARCH_HISTORY, "recent search row hidden");
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.HIDE_SEARCH_HISTORY, "recent search row", failure);
        }
    }

    /** A hidden typing-screen row measures zero, the same way {@link #topicSuggestionsMeasureSpec} folds a topic row. */
    public static int recentSearchRowMeasureSpec(View row, int requested) {
        return foldedMeasure(HIDDEN_RECENT_ROWS, FamilyNames.HIDE_SEARCH_HISTORY, Settings.HIDE_SEARCH_HISTORY, row, requested);
    }

    /** The Shop the look section under a pin (#6), its own closeup module, folds under Hide shopping. */
    public static int closeupShoppingVisibility(int requested) {
        return enabled(FamilyNames.HIDE_SHOPPING, Settings.HIDE_SHOPPING) ? View.GONE : requested;
    }

    public static int closeupShoppingMeasureSpec(int requested) {
        return enabled(FamilyNames.HIDE_SHOPPING, Settings.HIDE_SHOPPING)
                ? View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.EXACTLY) : requested;
    }

    public static int commentsVisibility(int requested) {
        return enabled(FamilyNames.HIDE_COMMENTS, Settings.HIDE_COMMENTS) ? View.GONE : requested;
    }

    public static int commentsMeasureSpec(int requested) {
        return enabled(FamilyNames.HIDE_COMMENTS, Settings.HIDE_COMMENTS)
                ? View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.EXACTLY) : requested;
    }

    public static boolean commentsVisible(boolean requested) {
        return enabled(FamilyNames.HIDE_COMMENTS, Settings.HIDE_COMMENTS) ? false : requested;
    }

    /**
     * The comment previews and comment photos under a pin. Hide comments folds them with the rest
     * of the module, and Hide comment previews folds only them, so the module's title, comment
     * box and button to all comments stay. Off or paused, Pinterest's own value goes through.
     */
    public static int commentPreviewsVisibility(int requested) {
        return previewsHidden() ? View.GONE : requested;
    }

    public static int commentPreviewsMeasureSpec(int requested) {
        return previewsHidden() ? View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.EXACTLY) : requested;
    }

    private static boolean previewsHidden() {
        return enabled(FamilyNames.HIDE_COMMENTS, Settings.HIDE_COMMENTS)
                || enabled(FamilyNames.HIDE_COMMENTS, Settings.HIDE_COMMENT_PREVIEWS);
    }

    /**
     * The row of suggested replies by the comment box. It has its own switch in the Hide comments
     * family, so neither switch turns the other on. Pinterest 14.41.0 never sets the row's
     * visibility, so the zero measure is what folds it and its scroller.
     */
    public static int suggestedRepliesVisibility(int requested) {
        return enabled(FamilyNames.HIDE_COMMENTS, Settings.HIDE_SUGGESTED_REPLIES) ? View.GONE : requested;
    }

    public static int suggestedRepliesMeasureSpec(int requested) {
        return enabled(FamilyNames.HIDE_COMMENTS, Settings.HIDE_SUGGESTED_REPLIES)
                ? View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.EXACTLY) : requested;
    }

    /**
     * The topic rows HushPinterest hid, so it brings back only its own. Held weakly: a row Pinterest
     * lets go of leaves with it.
     */
    private static final Set<View> HIDDEN_TOPIC_ROWS = Collections.synchronizedSet(
            Collections.newSetFromMap(new WeakHashMap<>()));

    public static boolean hideTopicSuggestions() {
        return enabled(FamilyNames.HIDE_TOPIC_SUGGESTIONS, Settings.HIDE_TOPIC_SUGGESTIONS);
    }

    /**
     * Pinterest is binding its "Ideas you might love" row of topic bubbles. With the switch on the
     * row goes GONE and joins the hidden rows, whose measure then answers zero. Off or paused, a
     * row HushPinterest hid comes back. A row Pinterest made GONE itself is left as it is.
     */
    public static void topicSuggestions(Object section) {
        if (!(section instanceof View)) return;
        View row = (View) section;
        try {
            boolean hide = hideTopicSuggestions();
            hideRow(HIDDEN_TOPIC_ROWS, row, hide);
            if (hide && HIDDEN_TOPIC_ROWS.contains(row)) HookStatus.counted(FamilyNames.HIDE_TOPIC_SUGGESTIONS, "topic row hidden");
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.HIDE_TOPIC_SUGGESTIONS, "topic row", failure);
        }
    }

    /**
     * The topic row sits straight in Pinterest's grid, a RecyclerView, and that lays out a GONE
     * child at its measured size, a blank gap. A row HushPinterest hid measures zero instead.
     */
    public static int topicSuggestionsMeasureSpec(View row, int requested) {
        return foldedMeasure(HIDDEN_TOPIC_ROWS, FamilyNames.HIDE_TOPIC_SUGGESTIONS, Settings.HIDE_TOPIC_SUGGESTIONS, row, requested);
    }

    /**
     * Hides a row being bound and adds it to {@code hidden}, or gives back a row HushPinterest hid.
     * A row Pinterest made GONE itself is left as it is.
     */
    private static void hideRow(Set<View> hidden, View row, boolean hide) {
        if (hide) {
            if (row.getVisibility() != View.GONE) {
                hidden.add(row);
                row.setVisibility(View.GONE);
            }
        } else if (hidden.remove(row)) {
            row.setVisibility(View.VISIBLE);
        }
    }

    /**
     * A row in {@code hidden} measures zero. Once the switch is off or Pause is on, the row measures
     * as Pinterest asks and is shown again after this layout pass, rather than waiting for Pinterest
     * to bind it again. A row whose switch is back on by then stays hidden.
     */
    private static int foldedMeasure(Set<View> hidden, String family, BooleanSetting setting, View row, int requested) {
        if (row == null || !hidden.contains(row)) return requested;
        if (rowsStayHidden(family, setting)) return View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.EXACTLY);
        Utils.runOnMainThread(() -> {
            if (!rowsStayHidden(family, setting) && hidden.remove(row)) row.setVisibility(View.VISIBLE);
        });
        return requested;
    }

    /**
     * The switch read again for a measure, which Pinterest runs far more often than a bind, so it
     * isn't counted as another call.
     */
    private static boolean rowsStayHidden(String family, BooleanSetting setting) {
        try {
            return Utils.settingsReady() && setting.get();
        } catch (Throwable failure) {
            HookStatus.threw(family, "switch read", failure);
            return false;
        }
    }
}
