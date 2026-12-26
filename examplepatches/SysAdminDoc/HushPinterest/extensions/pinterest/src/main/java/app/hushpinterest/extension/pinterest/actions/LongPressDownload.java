/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import android.content.Context;
import android.graphics.Rect;
import android.os.Build;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * A Download button in the circular menu a long-pressed pin opens.
 *
 * <p>Pinterest gives the menu its buttons first and shows it second, and only the show call says
 * what was long-pressed. So the hook runs at the head of the show call. For anything but a pin, or
 * with a switch off, it returns without touching the menu. For a pin it takes the buttons the menu
 * just laid out, adds Pinterest's own Download button after them and has the menu lay them out
 * again, so the arc, the entry animation and release-to-select all come from Pinterest.
 *
 * <p>Pinterest's buttons are taken out and put back for that, and a button taken out marks its
 * springs detached for good, so the hook clears that mark on each one it put back.
 *
 * <p>The menu's touch handling calls performClick() on the button under the finger before it
 * closes, so a plain click listener is enough. The pin is held weakly, and a click only downloads
 * while the menu still names that pin: Pinterest clears the name when the menu closes.
 *
 * <p>The same relayout leaves out the Pinterest buttons whose hide switch is on: Save, Send and
 * Search image, told apart by the id Pinterest's builder gives each, never by their localized
 * labels. A pin whose menu would be left with no button at all keeps Pinterest's whole menu.
 *
 * <p>Accounts in Pinterest's android_longpress_menu_v2 test get a newer list instead, and the round
 * menu's show method never runs for them. That list is built from option objects, so the same
 * switches work on those: {@link #composeItems} adds an option of ours and drops the hidden ones
 * before the list is shown, and {@link #composeClick} takes the tap on ours ahead of Pinterest's
 * own actions.
 *
 * <p>Long-press View (#37) adds one more button after Download, built the same way with Pinterest's
 * full-screen icon and its own localized "View" string. Releasing on it opens the pin's picture full
 * screen in {@link PinViewer}. It has its own switch and needs neither Download pins nor Download,
 * and a video pin, which has no picture to show, never gets it.
 *
 * <p>Long-press copy (#72) adds a last button the same way, with Pinterest's clipboard icon and its own
 * localized "Copy" string. Releasing on it puts the pin's full-size picture on the clipboard through
 * {@link CopyImage}. Like View it has its own switch, needs nothing of Download, and skips videos.
 *
 * <p>Long-press delete adds a last button to pins of yours and to no other pin, with Pinterest's trash can
 * and its own words: "Delete" for a pin you made, "Unsave Pin" for one you saved. Pinterest's own check
 * says whether a pin is yours. Releasing on it opens the alert the pin's edit screen opens, and that
 * alert's own button deletes the pin the way Pinterest does. Nothing here sends anything.
 *
 * <p>Keep the long-press menu open (#48) changes what the lift that opened the round menu does when it
 * lands on no button: Pinterest closes the menu, and with the switch on it stays open for a tap.
 * {@link #menuTouch} runs ahead of the menu's own touch handling for that. The newer list has its
 * own version in Pinterest, a group of the list's experiment, which {@code Experiments} answers
 * when the list is picked and the switch is on.
 */
public final class LongPressDownload {
    private LongPressDownload() {}

    static final String ITEM_TAG = "hushpinterest_long_press_download";
    static final String VIEW_TAG = "hushpinterest_long_press_view";
    static final String COPY_TAG = "hushpinterest_long_press_copy";
    static final String DELETE_TAG = "hushpinterest_long_press_delete";

    /** What {@link #buttonKind} answers: one of Pinterest's buttons the switches can hide, or anything else. */
    static final int OTHER = 0, SAVE = 1, SEND = 2, SEARCH = 3, SEND_APP = 4;

    /** Rewritten to return the long-pressed model the show event carries when it's a pin, else null. */
    private static Object eventPin(Object event) { return null; }

    /** Rewritten to read the id the menu keeps for the model it's showing, cleared when it closes. */
    private static String menuModel(Object menu) { return null; }

    /** Rewritten to read a model's id through the getter Pinterest fills the menu's id from. */
    private static String modelId(Object model) { return null; }

    /** Rewritten to return the menu's laid-out buttons: its own origin marker first, then each button in order. */
    private static ArrayList<Object> menuItems(Object menu) { return null; }

    /** Rewritten to hand the menu a new button list through its own layout method. */
    private static void layoutItems(Object menu, List<Object> buttons) {}

    /**
     * Rewritten to clear a menu button's detached mark and the spring driver its detach cancelled.
     * Taking a button out of the menu runs its detach handler, which marks it detached for good,
     * and a marked button never starts its springs again, so it would stay at the zero size it
     * starts at.
     */
    private static void springsReattached(Object button) {}

    /**
     * Rewritten to build Pinterest's own menu button with its Download icon and "Download" label,
     * styled the way Pinterest styles the rest.
     */
    private static View downloadItem(Context context) { return null; }

    /**
     * Rewritten to build the same menu button with Pinterest's full-screen icon and the string
     * resource [label], {@link #viewLabel}'s answer.
     */
    private static View viewItem(Context context, int label) { return null; }

    /** Rewritten to Pinterest's Pair of its full-screen icon and the string resource [label]. */
    private static Object composeViewIconAndLabel(int label) { return null; }

    /** Rewritten to build the menu button Copy gets: Pinterest's clipboard icon and the string resource [label]. */
    private static View copyItem(Context context, int label) { return null; }

    /** Rewritten to Pinterest's Pair of its clipboard icon and the string resource [label]. */
    private static Object composeCopyIconAndLabel(int label) { return null; }

    /** Rewritten to build the menu button Delete gets: Pinterest's trash can and the string resource [label]. */
    private static View deleteItem(Context context, int label) { return null; }

    /** Rewritten to Pinterest's Pair of its trash can icon and the string resource [label]. */
    private static Object composeDeleteIconAndLabel(int label) { return null; }

    /** Rewritten to Pinterest's own check that the signed-in account is the one who pinned [pin]. */
    private static boolean ownPin(Object pin) { return false; }

    /**
     * Rewritten to show the alert Pinterest's edit screen shows when you tap Delete there, its cancel
     * and its delete included. Nothing is deleted until the alert's own button is tapped.
     */
    private static void confirmDelete(Context context, Object pin) {}

    private static volatile int foundViewLabel, foundCopyLabel, foundDeleteLabel, foundUnsaveLabel;

    /** Pinterest's own "View" string, translated in every language it ships, or 0 in a build without it. */
    static int viewLabel(Context context) {
        int known = foundViewLabel;
        return known != 0 ? known : (foundViewLabel = label(context, "view"));
    }

    /** Pinterest's own "Copy" string, the same way. */
    static int copyLabel(Context context) {
        int known = foundCopyLabel;
        return known != 0 ? known : (foundCopyLabel = label(context, "copy"));
    }

    /**
     * Pinterest's own words for taking a pin of yours away, the same way: "Unsave Pin" for one you
     * [saved], "Delete" for one you made, or for both in a build without the first.
     */
    static int deleteLabel(Context context, boolean saved) {
        if (saved) {
            int unsave = foundUnsaveLabel;
            if (unsave == 0) unsave = foundUnsaveLabel = label(context, "one_tap_unsave_pin");
            if (unsave != 0) return unsave;
        }
        int known = foundDeleteLabel;
        return known != 0 ? known : (foundDeleteLabel = label(context, "delete_confirm"));
    }

    private static int label(Context context, String name) {
        if (context == null) return 0;
        int found = context.getResources().getIdentifier(name, "string", context.getPackageName());
        return found != 0 ? found : context.getResources().getIdentifier(name, "string", "com.pinterest");
    }

    /**
     * Rewritten to read the id Pinterest's builder gave a menu button, the one the menu's hover test
     * compares, and answer {@link #SAVE}, {@link #SEND}, {@link #SEARCH} or {@link #SEND_APP} (the button
     * that sends straight to WhatsApp or the app last shared with) for those buttons. Everything else
     * is {@link #OTHER}: Download, and the buttons Pinterest builds without an id.
     */
    private static int buttonKind(Object button) { return OTHER; }

    /** Rewritten to the newer native menu's two-method option interface. */
    private static Class<?> composeOptionType() { return null; }

    /** Rewritten to Pinterest's Pair of its Download icon and string resource. */
    private static Object composeIconAndLabel() { return null; }

    /** Rewritten to compare the native Save, Send and Search option constants. */
    private static int composeKind(Object option) { return OTHER; }

    /**
     * Rewritten to the round menu's own pick of the button a release at (x, y) chooses, the one its
     * release handler clicks, or null for none.
     */
    private static Object menuChoice(Object menu, int x, int y) { return null; }

    /** Rewritten to the round menu's own close: animated, or at once the way it closes after a click. */
    private static void closeMenu(Object menu, boolean animated) {}

    private static final WeakReference<ViewGroup> NO_MENU = new WeakReference<>(null);
    private static final WeakReference<View> NO_BUTTON = new WeakReference<>(null);

    /** The round menu the last show call was for, and when that was. Main thread only, like the menu. */
    private static WeakReference<ViewGroup> heldMenu = NO_MENU;
    private static long openedAt;
    /** Set while a lift left the menu open, with the button a finger is down on, if any. */
    private static boolean kept;
    private static WeakReference<View> pressed = NO_BUTTON;
    private static int wasFocusable;
    private static boolean wasFocusableInTouchMode;

    static boolean active() {
        try {
            return Utils.settingsReady() && PatchFamily.Capability.LONG_PRESS_MENU.installed()
                    && Settings.LONG_PRESS_DOWNLOAD.get() && PinDownloads.active();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "switch read", failure);
            return false;
        }
    }

    /** Whether any of Pinterest's buttons is to go. Off, paused or a build without the ids, none does. */
    static boolean choosing() {
        try {
            return Utils.settingsReady() && PatchFamily.Capability.LONG_PRESS_CHOICES.installed()
                    && (Settings.LONG_PRESS_HIDE_SAVE.get() || Settings.LONG_PRESS_HIDE_SEND.get()
                        || Settings.LONG_PRESS_HIDE_SEARCH.get() || Settings.LONG_PRESS_HIDE_SEND_APP.get());
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "hide switch read", failure);
            return false;
        }
    }

    /** Whether View goes in. It needs its switch and its hook, and nothing of Download. */
    static boolean viewing() {
        try {
            return Utils.settingsReady() && PatchFamily.Capability.LONG_PRESS_VIEW.installed()
                    && Settings.LONG_PRESS_VIEW.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "view switch read", failure);
            return false;
        }
    }

    /** Whether Copy goes in. It needs its switch and its hook, and nothing of Download or Copy image. */
    static boolean copying() {
        try {
            return Utils.settingsReady() && PatchFamily.Capability.LONG_PRESS_COPY.installed()
                    && Settings.LONG_PRESS_COPY.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "copy switch read", failure);
            return false;
        }
    }

    /** Whether Delete goes in on a pin of yours. It needs its switch and its hook, and nothing of Download. */
    static boolean deleting() {
        try {
            return Utils.settingsReady() && PatchFamily.Capability.LONG_PRESS_DELETE.installed()
                    && Settings.LONG_PRESS_DELETE.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "delete switch read", failure);
            return false;
        }
    }

    /** Whether the signed-in account pinned [pin]. A check that fails reads as someone else's pin. */
    private static boolean yours(Object pin) {
        try {
            return pin != null && ownPin(pin);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "own pin check", failure);
            return false;
        }
    }

    /** Whether a pin of yours is one you saved from somebody else, by the flag Pinterest sends with it. */
    private static boolean saved(Object pin) {
        return Boolean.TRUE.equals(PinMedia.field(pin, "is_repin"));
    }

    /** Whether a lift on no button leaves the round menu open. It needs its switch and its hook only. */
    static boolean staying() {
        try {
            return Utils.settingsReady() && PatchFamily.Capability.LONG_PRESS_STAYS.installed()
                    && Settings.LONG_PRESS_STAYS.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "stay switch read", failure);
            return false;
        }
    }

    /** True when the pin carries a picture View can show and Copy can copy. */
    private static boolean viewable(Object pin) {
        return PinViewer.offered(PinMedia.resolve(pin));
    }

    private static boolean hidden(Object button) {
        return hidden(buttonKind(button));
    }

    private static boolean hidden(int kind) {
        switch (kind) {
            case SAVE: return Settings.LONG_PRESS_HIDE_SAVE.get();
            case SEND: return Settings.LONG_PRESS_HIDE_SEND.get();
            case SEARCH: return Settings.LONG_PRESS_HIDE_SEARCH.get();
            case SEND_APP: return Settings.LONG_PRESS_HIDE_SEND_APP.get();
            default: return false;
        }
    }

    /** Extend the newer native menu's options. Its separate app shortcuts stay native. */
    public static ArrayList<Object> composeItems(ArrayList<Object> nativeItems, Object event) {
        HookStatus.invoked(FamilyNames.LONG_PRESS_DOWNLOAD);
        boolean download = active(), choosing = choosing(), viewing = viewing(), copying = copying(), deleting = deleting();
        if (!(download || choosing || viewing || copying || deleting) || nativeItems == null) return nativeItems;
        try {
            Object pin = eventPin(event);
            if (pin == null) return nativeItems;
            for (Object item : nativeItems) if (owned(item) != null) return nativeItems;
            ArrayList<Object> items = new ArrayList<>();
            for (Object item : nativeItems) if (!choosing || !hidden(composeKind(item))) items.add(item);
            String id = modelId(pin);
            int added = 0;
            if (download && id != null) {
                Class<?> face = composeOptionType();
                Object icon = composeIconAndLabel();
                if (face == null || icon == null) return nativeItems;
                items.add(Proxy.newProxyInstance(face.getClassLoader(), new Class<?>[]{face}, new MenuOption(id, icon, DOWNLOAD)));
                added++;
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "download added to newer long-press menu");
            }
            boolean picture = (viewing || copying) && id != null && viewable(pin);
            int label = viewing && picture ? viewLabel(Utils.getContext()) : 0;
            if (label != 0) {
                Class<?> face = composeOptionType();
                Object icon = composeViewIconAndLabel(label);
                if (face == null || icon == null) return nativeItems;
                items.add(Proxy.newProxyInstance(face.getClassLoader(), new Class<?>[]{face}, new MenuOption(id, icon, VIEW)));
                added++;
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "view added to newer long-press menu");
            }
            int copyLabel = copying && picture ? copyLabel(Utils.getContext()) : 0;
            if (copyLabel != 0) {
                Class<?> face = composeOptionType();
                Object icon = composeCopyIconAndLabel(copyLabel);
                if (face == null || icon == null) return nativeItems;
                items.add(Proxy.newProxyInstance(face.getClassLoader(), new Class<?>[]{face}, new MenuOption(id, icon, COPY)));
                added++;
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "copy added to newer long-press menu");
            }
            int deleteLabel = deleting && id != null && yours(pin) ? deleteLabel(Utils.getContext(), saved(pin)) : 0;
            if (deleteLabel != 0) {
                Class<?> face = composeOptionType();
                Object icon = composeDeleteIconAndLabel(deleteLabel);
                if (face == null || icon == null) return nativeItems;
                items.add(Proxy.newProxyInstance(face.getClassLoader(), new Class<?>[]{face}, new MenuOption(id, icon, DELETE)));
                added++;
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "delete added to newer long-press menu");
            }
            if (items.isEmpty() || items.equals(nativeItems)) return nativeItems;
            if (choosing && items.size() < nativeItems.size() + added) {
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "native options hidden in newer long-press menu");
            }
            return items;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "change newer long-press menu", failure);
            return nativeItems;
        }
    }

    /** Consume only our own option. The native caller still handles the menu's dismissal. */
    public static boolean composeClick(Object item, Object selectedPin) {
        MenuOption option = owned(item);
        if (option == null) return false;
        if (option.kind == VIEW) {
            try {
                if (!option.used.compareAndSet(false, true) || !viewing() || selectedPin == null
                        || !option.id.equals(modelId(selectedPin))) {
                    HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "stale newer menu view refused");
                } else if (PinViewer.open(selectedPin, Utils.getActivity())) {
                    HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "newer long-press view opened");
                }
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "newer long-press view", failure);
            }
            return true;
        }
        if (option.kind == COPY) {
            try {
                if (!option.used.compareAndSet(false, true) || !copying() || selectedPin == null
                        || !option.id.equals(modelId(selectedPin))) {
                    HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "stale newer menu copy refused");
                } else if (CopyImage.start(selectedPin, Utils.getContext(), LongPressDownload::copying)) {
                    HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "newer long-press copy started");
                }
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "newer long-press copy", failure);
            }
            return true;
        }
        if (option.kind == DELETE) {
            try {
                Context context = Utils.getActivity();
                if (!option.used.compareAndSet(false, true) || context == null || !deleting() || selectedPin == null
                        || !option.id.equals(modelId(selectedPin)) || !yours(selectedPin)) {
                    HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "stale newer menu delete refused");
                } else {
                    confirmDelete(context, selectedPin);
                    HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "newer long-press delete asked");
                }
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "newer long-press delete", failure);
            }
            return true;
        }
        try {
            if (!option.used.compareAndSet(false, true) || !active() || selectedPin == null
                    || !option.id.equals(modelId(selectedPin))) {
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "stale newer menu download refused");
            } else if (PinDownloads.start(selectedPin, Utils.getContext())) {
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "newer long-press download started");
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "newer long-press download", failure);
        }
        return true;
    }

    private static MenuOption owned(Object item) {
        if (item == null || !Proxy.isProxyClass(item.getClass())) return null;
        InvocationHandler handler = Proxy.getInvocationHandler(item);
        return handler instanceof MenuOption ? (MenuOption) handler : null;
    }

    /** Which of our options a {@link MenuOption} is. */
    private static final int DOWNLOAD = 0, VIEW = 1, COPY = 2, DELETE = 3;
    private static final String[] NAMES = {"Download", "View", "Copy", "Delete"};

    /** Our Download, View, Copy or Delete option in the newer list. */
    private static final class MenuOption implements InvocationHandler {
        final String id;
        final Object icon;
        final int kind;
        final AtomicBoolean used = new AtomicBoolean();

        MenuOption(String id, Object icon, int kind) {
            this.id = id;
            this.icon = icon;
            this.kind = kind;
        }

        @Override public Object invoke(Object proxy, Method method, Object[] args) {
            switch (method.getName()) {
                case "iconAndLabel": return icon;
                case "getAnalyticsName": return NAMES[kind].toLowerCase(Locale.ROOT);
                case "equals": return args != null && args.length == 1 && proxy == args[0];
                case "hashCode": return System.identityHashCode(proxy);
                case "toString": return NAMES[kind] + " pin option";
                default: throw new UnsupportedOperationException("Unknown menu option method");
            }
        }
    }

    /**
     * The menu is about to show for [event]. A long-pressed pin gets the Download button after
     * Pinterest's own and loses the ones switched off. Anything else keeps the menu exactly as
     * Pinterest laid it out.
     */
    public static void show(Object menu, Object event) {
        HookStatus.invoked(FamilyNames.LONG_PRESS_DOWNLOAD);
        opened(menu);
        boolean download = active(), choosing = choosing(), viewing = viewing(), copying = copying(), deleting = deleting();
        if (!(download || choosing || viewing || copying || deleting) || !(menu instanceof ViewGroup)) return;
        try {
            Object pin = eventPin(event);
            if (pin == null) return;
            String id = modelId(pin);
            ArrayList<Object> laidOut = menuItems(menu);
            ViewGroup group = (ViewGroup) menu;
            Logger.printDebug(() -> "Long-press menu before changes: " + (laidOut == null ? "no list" : laidOut.size() + " laid out")
                    + ", " + group.getChildCount() + " children");
            if (laidOut == null || laidOut.isEmpty()) return;
            for (Object laid : laidOut) {
                if (!(laid instanceof View)) return;
                Object tag = ((View) laid).getTag();
                if (ITEM_TAG.equals(tag) || VIEW_TAG.equals(tag) || COPY_TAG.equals(tag) || DELETE_TAG.equals(tag)) return;
            }
            List<Object> buttons = new ArrayList<>();
            int dropped = 0;
            for (Object laid : laidOut.subList(1, laidOut.size())) {
                if (choosing && hidden(laid)) dropped++;
                else buttons.add(laid);
            }
            int kept = buttons.size();
            View item = download && id != null ? downloadItem(group.getContext()) : null;
            if (item != null) {
                item.setTag(ITEM_TAG);
                WeakReference<Object> heldMenu = new WeakReference<>(menu);
                WeakReference<Object> heldPin = new WeakReference<>(pin);
                item.setOnClickListener(clicked -> download(clicked, heldMenu, heldPin, id));
                buttons.add(item);
            }
            boolean picture = (viewing || copying) && id != null && viewable(pin);
            int label = viewing && picture ? viewLabel(group.getContext()) : 0;
            View view = label != 0 ? viewItem(group.getContext(), label) : null;
            if (view != null) {
                view.setTag(VIEW_TAG);
                WeakReference<Object> heldMenu = new WeakReference<>(menu);
                WeakReference<Object> heldPin = new WeakReference<>(pin);
                view.setOnClickListener(clicked -> openView(clicked, heldMenu, heldPin, id));
                buttons.add(view);
            }
            int copyLabel = copying && picture ? copyLabel(group.getContext()) : 0;
            View copy = copyLabel != 0 ? copyItem(group.getContext(), copyLabel) : null;
            if (copy != null) {
                copy.setTag(COPY_TAG);
                WeakReference<Object> heldMenu = new WeakReference<>(menu);
                WeakReference<Object> heldPin = new WeakReference<>(pin);
                copy.setOnClickListener(clicked -> copy(clicked, heldMenu, heldPin, id));
                buttons.add(copy);
            }
            int deleteLabel = deleting && id != null && yours(pin) ? deleteLabel(group.getContext(), saved(pin)) : 0;
            View delete = deleteLabel != 0 ? deleteItem(group.getContext(), deleteLabel) : null;
            if (delete != null) {
                delete.setTag(DELETE_TAG);
                WeakReference<Object> heldMenu = new WeakReference<>(menu);
                WeakReference<Object> heldPin = new WeakReference<>(pin);
                delete.setOnClickListener(clicked -> askToDelete(clicked, heldMenu, heldPin, id));
                buttons.add(delete);
            }
            if (item == null && view == null && copy == null && delete == null && dropped == 0) return;
            if (buttons.isEmpty()) {
                // A menu with no button would open on nothing, so this pin keeps Pinterest's.
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "long-press menu kept whole, every button was hidden");
                return;
            }
            // Everything that can fail has run. The menu's layout puts back an origin marker of its
            // own, so it starts from a menu with no buttons at all, as it did a moment ago.
            for (Object laid : laidOut) group.removeView((View) laid);
            laidOut.clear();
            layoutItems(menu, buttons);
            // Pinterest's buttons went out of the menu and back in, so they get their springs back
            // before the show method springs them in. Download, View, Copy and Delete were never out.
            for (int at = 0; at < kept; at++) springsReattached(buttons.get(at));
            Logger.printDebug(() -> "Long-press menu after changes: " + laidOut.size() + " laid out, " + group.getChildCount() + " children");
            if (item != null) HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "download button added to long-press menu");
            if (view != null) HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "view button added to long-press menu");
            if (copy != null) HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "copy button added to long-press menu");
            if (delete != null) HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "delete button added to long-press menu");
            if (dropped > 0) HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "Pinterest buttons hidden in long-press menu");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "change long-press menu", failure);
        }
    }

    /** The finger let go on the button: the pin saves the way the pin menu's Download pin saves it. */
    private static void download(View clicked, WeakReference<Object> heldMenu, WeakReference<Object> heldPin, String id) {
        try {
            if (!active()) return;
            Object menu = heldMenu.get();
            Object pin = heldPin.get();
            if (menu == null || pin == null || !id.equals(menuModel(menu))) {
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "closed menu download refused");
                return;
            }
            if (PinDownloads.start(pin, clicked.getContext())) {
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "long-press download started");
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "long-press download", failure);
        }
    }

    /** The finger let go on View: the pin's picture opens full screen over the grid. */
    private static void openView(View clicked, WeakReference<Object> heldMenu, WeakReference<Object> heldPin, String id) {
        try {
            if (!viewing()) return;
            Object menu = heldMenu.get();
            Object pin = heldPin.get();
            if (menu == null || pin == null || !id.equals(menuModel(menu))) {
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "closed menu view refused");
                return;
            }
            if (PinViewer.open(pin, clicked.getContext())) {
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "long-press view opened");
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "long-press view", failure);
        }
    }

    /** The finger let go on Copy: the pin's full-size picture goes on the clipboard. */
    private static void copy(View clicked, WeakReference<Object> heldMenu, WeakReference<Object> heldPin, String id) {
        try {
            if (!copying()) return;
            Object menu = heldMenu.get();
            Object pin = heldPin.get();
            if (menu == null || pin == null || !id.equals(menuModel(menu))) {
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "closed menu copy refused");
                return;
            }
            if (CopyImage.start(pin, clicked.getContext(), LongPressDownload::copying)) {
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "long-press copy started");
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "long-press copy", failure);
        }
    }

    /** The finger let go on Delete: Pinterest asks first, in its own alert, and deletes only from there. */
    private static void askToDelete(View clicked, WeakReference<Object> heldMenu, WeakReference<Object> heldPin, String id) {
        try {
            if (!deleting()) return;
            Object menu = heldMenu.get();
            Object pin = heldPin.get();
            if (menu == null || pin == null || !id.equals(menuModel(menu)) || !yours(pin)) {
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "closed menu delete refused");
                return;
            }
            confirmDelete(clicked.getContext(), pin);
            HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "long-press delete asked");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "long-press delete", failure);
        }
    }

    /** The round menu is opening: one a lift left open before lets go, and this one starts fresh. Null forgets it. */
    static void opened(Object menu) {
        release();
        heldMenu = menu instanceof ViewGroup ? new WeakReference<>((ViewGroup) menu) : NO_MENU;
        openedAt = SystemClock.uptimeMillis();
    }

    /**
     * The round menu's touch handling, ahead of Pinterest's: 0 lets Pinterest's run, 1 means this took
     * the touch and Pinterest's doesn't see it.
     *
     * <p>Pinterest closes the menu when the lift that opened it lands on no button. With the switch on
     * that lift leaves it open instead, told apart from later ones by its press starting before the
     * menu showed. While it stays, Pinterest still hands the menu every touch on the screen: a tap on
     * a button clicks it and closes the menu the way a release on it does, and a press anywhere else
     * goes to Pinterest, which closes the menu on it. The menu's own pick can't serve the tap, since it
     * measures from where the latest press began, so buttons are found by where they're drawn.
     */
    public static int menuTouch(Object menu, MotionEvent event) {
        try {
            if (event == null) return 0;
            int action = event.getActionMasked();
            if (!kept && action != MotionEvent.ACTION_UP) return 0;
            ViewGroup group = heldMenu.get();
            if (group == null || group != menu || !group.isShown() || !staying()) {
                release();
                return 0;
            }
            if (!kept) {
                if (event.getDownTime() > openedAt || menuChoice(menu, (int) event.getX(), (int) event.getY()) != null) return 0;
                keep(group);
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "long-press menu kept open");
                return 1;
            }
            switch (action) {
                case MotionEvent.ACTION_DOWN: {
                    // Pinterest hands a press to this twice, from the menu's intercept and its listener.
                    View button = buttonAt(menu, group, event);
                    if (button == null) {
                        release();
                        return 0;
                    }
                    pressed = new WeakReference<>(button);
                    return 1;
                }
                case MotionEvent.ACTION_UP: {
                    View button = pressed.get();
                    pressed = NO_BUTTON;
                    if (button == null || button != buttonAt(menu, group, event)) return 1;
                    release();
                    button.performClick();
                    closeMenu(menu, false);
                    HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "button tapped in kept long-press menu");
                    return 1;
                }
                case MotionEvent.ACTION_CANCEL:
                    pressed = NO_BUTTON;
                    return 1;
                default:
                    return 1;
            }
        } catch (Throwable failure) {
            release();
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "kept long-press menu", failure);
            return 0;
        }
    }

    /** The menu's button drawn under the touch, a little past its edge as a tap allows, or null. */
    private static View buttonAt(Object menu, ViewGroup group, MotionEvent event) {
        ArrayList<Object> items = menuItems(menu);
        if (items == null) return null;
        int slop = ViewConfiguration.get(group.getContext()).getScaledTouchSlop();
        Rect bounds = new Rect();
        // The first item is the menu's origin marker, not a button.
        for (int at = items.size() - 1; at > 0; at--) {
            Object item = items.get(at);
            if (!(item instanceof View)) continue;
            View button = (View) item;
            if (button.getParent() != group || button.getVisibility() != View.VISIBLE) continue;
            button.getHitRect(bounds);
            bounds.inset(-slop, -slop);
            if (bounds.contains((int) event.getX(), (int) event.getY())) return button;
        }
        return null;
    }

    /** Back closes a menu a lift left open. Pinterest 14.47.0 opts out of back callbacks, so the key reaches the focused menu. */
    private static final View.OnKeyListener BACK = (view, keyCode, event) -> {
        if (keyCode != KeyEvent.KEYCODE_BACK) return false;
        if (!kept || heldMenu.get() != view || !view.isShown()) {
            release();
            return false;
        }
        if (event.getAction() == KeyEvent.ACTION_UP) closedByBack(view);
        return true;
    };

    private static void closedByBack(View menu) {
        release();
        closeMenu(menu, true);
        HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "kept long-press menu closed by Back");
    }

    /** The kept menu's back callback and the dispatcher of its window that has it, or null without one. */
    private static Object backCallback;
    private static WeakReference<Object> backDispatcher;

    /**
     * Registers Android 13's back callback beside {@link #BACK}. Android sends no Back key to an app
     * that takes back callbacks, and drops this callback while Pinterest opts out of them, so one of
     * the two hears each Back. The callback is a proxy and its type stays inside this guard and
     * {@link #stopListeningForBack}'s, since older Android has no such type.
     */
    private static void listenForBack(ViewGroup group) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        try {
            OnBackInvokedDispatcher dispatcher = group.findOnBackInvokedDispatcher();
            if (dispatcher == null) return;
            Object callback = Proxy.newProxyInstance(LongPressDownload.class.getClassLoader(),
                    new Class<?>[]{OnBackInvokedCallback.class}, new BackCallback());
            dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_OVERLAY, (OnBackInvokedCallback) callback);
            backCallback = callback;
            backDispatcher = new WeakReference<>(dispatcher);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "listen for Back", failure);
        }
    }

    private static void stopListeningForBack() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || backCallback == null) return;
        try {
            Object dispatcher = backDispatcher.get();
            if (dispatcher != null) {
                ((OnBackInvokedDispatcher) dispatcher).unregisterOnBackInvokedCallback((OnBackInvokedCallback) backCallback);
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "stop listening for Back", failure);
        } finally {
            backCallback = null;
            backDispatcher = null;
        }
    }

    /** What the back callback does: closes the menu it was registered for, if that's still open. */
    private static final class BackCallback implements InvocationHandler {
        @Override public Object invoke(Object proxy, Method method, Object[] args) {
            switch (method.getName()) {
                case "equals": return args != null && args.length == 1 && proxy == args[0];
                case "hashCode": return System.identityHashCode(proxy);
                case "toString": return "Kept long-press menu back callback";
                case "onBackInvoked": {
                    try {
                        View menu = heldMenu.get();
                        if (kept && menu != null && menu.isShown()) closedByBack(menu);
                        else release();
                    } catch (Throwable failure) {
                        HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "close kept long-press menu on Back", failure);
                    }
                    return null;
                }
                default: return null;
            }
        }
    }

    private static void keep(ViewGroup group) {
        kept = true;
        pressed = NO_BUTTON;
        wasFocusable = group.getFocusable();
        wasFocusableInTouchMode = group.isFocusableInTouchMode();
        group.setFocusableInTouchMode(true);
        group.setOnKeyListener(BACK);
        group.requestFocus();
        listenForBack(group);
    }

    /** Lets go of a menu a lift left open, giving its focus back. Nothing to do for any other. */
    private static void release() {
        stopListeningForBack();
        ViewGroup group = heldMenu.get();
        if (kept && group != null) {
            group.setOnKeyListener(null);
            if (group.isFocused()) group.clearFocus();
            group.setFocusable(wasFocusable);
            group.setFocusableInTouchMode(wasFocusableInTouchMode);
        }
        kept = false;
        pressed = NO_BUTTON;
    }
}
