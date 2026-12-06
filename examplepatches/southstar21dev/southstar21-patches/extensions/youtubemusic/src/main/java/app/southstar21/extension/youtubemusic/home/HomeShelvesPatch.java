package app.southstar21.extension.youtubemusic.home;

import android.app.Activity;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Hide Home shelves: drops the shelves you pick (by their title) and the speed dial.
 * <p>
 * Home is built from Litho components, each from YouTube Music's server data. The patch hands
 * every component it builds to {@link #mayHide} with its conversion context (which holds its
 * path in the tree) and then, if asked, to {@link #hide} with its data; a hidden one is swapped
 * for an empty component.
 * <p>
 * The titles come from the shelves' headers (music_shelf_header.eml), whose data has the
 * title right after their name. A shelf is a top component (its path is empty), and its own data holds its
 * header's title near its start or its end (before or after its items), so that's where the
 * title is looked for: the same words as an item's name in the middle don't count.
 * <p>
 * The speed dial keeps its shelf, with only its spacing: its content (the grid and its controls,
 * the shelf's parts) goes instead. An empty first item would leave the next shelf right under
 * the chips, and YouTube Music, whose list then guesses it's scrolled, shows the line under the
 * top bar it keeps for a scrolled Home.
 * <p>
 * Premium's smart downloads prompts come two ways. On Home, a "Turn on Smart downloads" banner
 * (music_compact_banner.eml, smart_downloads_promo) in the Your downloads shelf, which goes like
 * a shelf. In the downloads, a card of its own (music_auto_offline_education_shelf), not Litho:
 * it's collapsed in its page's list before each frame that follows a layout.
 */
@SuppressWarnings("unused")
public final class HomeShelvesPatch {
    private static final String HEADER = "music_shelf_header.eml";
    private static final String SPEED_DIAL = "music_speed_dial_shelf.eml";
    /** What the names of the speed dial's parts start with. */
    private static final String SPEED_DIAL_PART = "music_speed_dial_shelf_";
    /** "Your downloads", which YouTube Music builds itself; its header and banner sit one level deeper. */
    private static final String DOWNLOADS = "music_downloads_shelf.eml";
    private static final String BANNER = "music_compact_banner.eml";
    private static final byte[] SMART_DOWNLOADS_PROMO = "smart_downloads_promo".getBytes(StandardCharsets.ISO_8859_1);
    /** How far from a shelf's start or end its title may be. */
    private static final int TITLE_WINDOW = 2048;

    private static Field pathField;
    private static boolean pathFieldSearched;

    private static WeakReference<Activity> installedOn = new WeakReference<>(null);
    private static boolean layoutPending = true;
    private static int smartDownloadsId;
    /** The cards this collapsed, with their height, margins and visibility to give back. */
    private static final Map<View, int[]> collapsed = new WeakHashMap<>();

    private HomeShelvesPatch() {
    }

    /** The patch makes this return true. */
    public static boolean isIncluded() {
        return false;
    }

    /**
     * Called by the patch for each component built, from Litho's threads. True asks for its data
     * ({@link #hide}): for a shelf's parts (one of them is its header, to note the title), and
     * for top components while something is hidden.
     */
    public static boolean mayHide(Object context) {
        try {
            if (!isIncluded()) return false;
            CharSequence path = path(context);
            if (!(path instanceof StringBuilder)) return false;
            StringBuilder builder = (StringBuilder) path;
            int length = builder.length();
            if (length == 0) return Settings.hideSpeedDial() || !Settings.hiddenShelves().isEmpty();
            // A header is one of a shelf's parts ("<shelf>|<hash>|CellType|"), or of a grid
            // shelf's inner part ("...|<shelf>_internal.eml-fe|<hash>|ContainerType|"). In Your
            // downloads, the header and the smart downloads banner are one level deeper
            // ("<shelf>|<hash>|CellType|ContainerType|").
            if (builder.lastIndexOf("Type|") != length - 5) return false;
            int bars = 0;
            for (int i = 0; i < length; i++) if (builder.charAt(i) == '|') bars++;
            if (builder.indexOf(SPEED_DIAL) == 0) return bars == 3 && Settings.hideSpeedDial();
            if (bars == 4) return builder.indexOf(DOWNLOADS) == 0;
            return bars == 3 || (bars == 6 && builder.indexOf("_internal.eml") >= 0);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Home shelves", t);
            return false;
        }
    }

    /** Called by the patch with a component {@link #mayHide} asked for. True swaps it for an empty one. */
    public static boolean hide(Object context, byte[] data) {
        try {
            if (data == null) return false;
            String start = new String(data, 0, Math.min(80, data.length), StandardCharsets.ISO_8859_1);
            if (start.contains(HEADER)) {
                String title = headerTitle(data);
                if (title != null && !title.isEmpty()) Settings.noteShelf(title);
                return false;
            }
            // The speed dial's parts (music_speed_dial_shelf_with_controller.eml, its content);
            // the shelf itself stays.
            if (start.contains(SPEED_DIAL_PART) && !start.contains(SPEED_DIAL)) return Settings.hideSpeedDial();
            // The "Turn on Smart downloads" banner in Your downloads.
            if (start.contains(BANNER)) return Settings.hideSmartDownloads() && contains(data, SMART_DOWNLOADS_PROMO);
            for (String title : Settings.hiddenShelves()) {
                if (hasTitle(data, title)) return true;
            }
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Home shelves", t);
        }
        return false;
    }

    /**
     * A header's title: the first text in its data after its identifier (a protobuf string: its
     * length, then UTF-8), skipping the identifier-like ones ("capabilities|...").
     */
    private static String headerTitle(byte[] data) {
        String latin = new String(data, 0, Math.min(200, data.length), StandardCharsets.ISO_8859_1);
        int at = latin.indexOf(HEADER);
        if (at < 0) return null;
        // Past the identifier: its name, a '|' and a hash.
        int i = latin.indexOf('|', at);
        if (i < 0) return null;
        while (i < data.length && (data[i] & 0xff) >= 0x20) i++;
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
        for (int limit = Math.min(data.length, 600); i < limit; i++) {
            int length = data[i] & 0xff;
            if (length < 2 || length > 100 || i + 1 + length > data.length) continue;
            String text = text(decoder, data, i + 1, length);
            if (text == null || text.indexOf('|') >= 0 || text.startsWith("http")) continue;
            return text.trim();
        }
        return null;
    }

    /** The bytes as text, if they're whole UTF-8 with no control characters. */
    private static String text(CharsetDecoder decoder, byte[] data, int offset, int length) {
        for (int k = offset; k < offset + length; k++) {
            if ((data[k] & 0xff) < 0x20) return null;
        }
        try {
            return decoder.reset().decode(ByteBuffer.wrap(data, offset, length)).toString();
        } catch (CharacterCodingException e) {
            return null;
        }
    }

    /** Whether the shelf's data has this title, as a whole protobuf string, near its start or end. */
    private static boolean hasTitle(byte[] data, String title) {
        byte[] wanted = title.getBytes(StandardCharsets.UTF_8);
        if (wanted.length == 0 || wanted.length > 127) return false;
        return find(data, wanted, 1, Math.min(data.length, TITLE_WINDOW))
                || find(data, wanted, Math.max(1, data.length - TITLE_WINDOW), data.length);
    }

    private static boolean contains(byte[] data, byte[] wanted) {
        outer:
        for (int i = 0; i <= data.length - wanted.length; i++) {
            for (int k = 0; k < wanted.length; k++) {
                if (data[i + k] != wanted[k]) continue outer;
            }
            return true;
        }
        return false;
    }

    /** Whether {@code wanted}, right after its length, starts between {@code from} and {@code to}. */
    private static boolean find(byte[] data, byte[] wanted, int from, int to) {
        int last = Math.min(to, data.length - wanted.length);
        outer:
        for (int i = from; i <= last; i++) {
            if ((data[i - 1] & 0xff) != wanted.length) continue;
            for (int k = 0; k < wanted.length; k++) {
                if (data[i + k] != wanted[k]) continue outer;
            }
            return true;
        }
        return false;
    }

    /** The component's path in its tree (empty for a top component), from the conversion context. */
    private static CharSequence path(Object context) throws IllegalAccessException {
        Field field = pathField;
        if (field == null) {
            if (pathFieldSearched) return null;
            for (Field f : context.getClass().getDeclaredFields()) {
                if (f.getType() == StringBuilder.class) {
                    f.setAccessible(true);
                    field = f;
                    break;
                }
            }
            pathField = field;
            pathFieldSearched = true;
            if (field == null) return null;
        }
        return (CharSequence) field.get(context);
    }

    /** Called by YouTubeMusicHooks whenever the main activity gains or loses focus. */
    public static void onMainActivityReady(Activity activity) {
        try {
            if (installedOn.get() == activity) return;
            installedOn = new WeakReference<>(activity);
            smartDownloadsId = LiquidGlassNavBarPatch.id(activity, "music_auto_offline_education_shelf");
            if (smartDownloadsId == 0) return;
            ViewTreeObserver observer = activity.getWindow().getDecorView().getViewTreeObserver();
            observer.addOnGlobalLayoutListener(() -> layoutPending = true);
            // Before the frame is drawn; a frame with the card still in it is skipped.
            observer.addOnPreDrawListener(() -> {
                if (!layoutPending) return true;
                layoutPending = false;
                return !apply(activity);
            });
            apply(activity);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Hide Home shelves", t);
        }
    }

    /** The setting changed: collapses the card, or gives it back. */
    public static void refresh() {
        Activity activity = installedOn.get();
        if (activity == null) return;
        if (Settings.hideSmartDownloads()) {
            apply(activity);
            return;
        }
        for (Map.Entry<View, int[]> entry : collapsed.entrySet()) {
            View view = entry.getKey();
            if (view == null) continue;
            int[] saved = entry.getValue();
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (params != null) {
                params.height = saved[0];
                if (params instanceof ViewGroup.MarginLayoutParams) {
                    ((ViewGroup.MarginLayoutParams) params).topMargin = saved[1];
                    ((ViewGroup.MarginLayoutParams) params).bottomMargin = saved[2];
                }
                view.setLayoutParams(params);
            }
            view.setVisibility(saved[3]);
        }
        collapsed.clear();
    }

    /** @return whether a card was collapsed just now. */
    private static boolean apply(Activity activity) {
        try {
            if (!isIncluded() || smartDownloadsId == 0 || !Settings.hideSmartDownloads()) return false;
            return collapseAll(activity.getWindow().getDecorView());
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Hide Home shelves", t);
            return false;
        }
    }

    /** The card is an item of a page's list: lists are looked into one level only. */
    private static boolean collapseAll(View view) {
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) view;
        boolean list = group.getClass().getName().endsWith("RecyclerView");
        boolean changed = false;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (list) {
                if (child.getId() == smartDownloadsId) changed |= collapse(child);
            } else {
                changed |= collapseAll(child);
            }
        }
        return changed;
    }

    private static boolean collapse(View card) {
        ViewGroup.LayoutParams params = card.getLayoutParams();
        if (params == null) return false;
        boolean margins = params instanceof ViewGroup.MarginLayoutParams;
        ViewGroup.MarginLayoutParams marginParams = margins ? (ViewGroup.MarginLayoutParams) params : null;
        if (card.getVisibility() == View.GONE && params.height == 0
                && (!margins || (marginParams.topMargin == 0 && marginParams.bottomMargin == 0))) {
            return false;
        }
        if (!collapsed.containsKey(card)) {
            collapsed.put(card, new int[]{params.height, margins ? marginParams.topMargin : 0,
                    margins ? marginParams.bottomMargin : 0, card.getVisibility()});
        }
        // Gone alone still takes its room in the list: no height and no margins either.
        params.height = 0;
        if (margins) {
            marginParams.topMargin = 0;
            marginParams.bottomMargin = 0;
        }
        card.setLayoutParams(params);
        card.setVisibility(View.GONE);
        return true;
    }

    /** The shelves to list in the menu: those seen lately (newest first), then any other hidden ones. */
    public static List<String> knownShelves() {
        List<String> titles = new ArrayList<>(Settings.seenShelves());
        for (String hidden : Settings.hiddenShelves()) {
            if (!titles.contains(hidden)) titles.add(hidden);
        }
        return titles;
    }
}
