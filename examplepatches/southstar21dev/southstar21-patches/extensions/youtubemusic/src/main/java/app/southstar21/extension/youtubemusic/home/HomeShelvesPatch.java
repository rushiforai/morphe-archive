package app.southstar21.extension.youtubemusic.home;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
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

import app.southstar21.extension.youtubemusic.Pages;
import app.southstar21.extension.youtubemusic.Res;
import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.litho.LithoPaths;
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
    private static final String HEADER = LithoPaths.MUSIC_SHELF_HEADER;
    private static final String SPEED_DIAL = LithoPaths.MUSIC_SPEED_DIAL_SHELF;
    /** What the names of the speed dial's parts start with. */
    private static final String SPEED_DIAL_PART = "music_speed_dial_shelf_";
    /** "Your downloads", which YouTube Music builds itself; its header and banner sit one level deeper. */
    private static final String DOWNLOADS = LithoPaths.MUSIC_DOWNLOADS_SHELF;
    private static final String BANNER = LithoPaths.MUSIC_COMPACT_BANNER;
    private static final byte[] SMART_DOWNLOADS_PROMO = "smart_downloads_promo".getBytes(StandardCharsets.ISO_8859_1);
    /** How far from a shelf's start or end its title may be. */
    private static final int TITLE_WINDOW = 2048;

    /** Found on a Litho thread, read on others. */
    private static volatile Field contextField;
    private static volatile int playerPageId = -1;
    private static volatile WeakReference<View> playerPage = new WeakReference<>(null);

    /**
     * What mayHide answered for the component this thread is building, for hide (called right
     * after it on the same thread, also for components only another patch asked for).
     */
    private static final int NOT_ASKED = 0, ASKED_ELSEWHERE = 1, ASKED_ON_HOME = 2;
    private static final ThreadLocal<int[]> ASKED = new ThreadLocal<int[]>() {
        @Override
        protected int[] initialValue() {
            return new int[1];
        }
    };

    private static WeakReference<Activity> installedOn = new WeakReference<>(null);
    private static boolean layoutPending = true;
    /** Frames skipped in a row (see onPreDraw): a few at most, so a fight can never freeze the app. */
    private static int skippedFrames;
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
     * for top components while something is hidden. Titles are noted and hidden on Home only:
     * other pages (Search, an artist's) have shelves of their own, some with the same titles.
     */
    public static boolean mayHide(Object context, Object componentContext) {
        int[] state = ASKED.get();
        state[0] = NOT_ASKED;
        try {
            if (!isIncluded()) return false;
            CharSequence path = LithoPaths.path(context);
            if (!(path instanceof StringBuilder)) return false;
            StringBuilder builder = (StringBuilder) path;
            int length = builder.length();
            if (length == 0) {
                boolean titles = (!Settings.hiddenShelves().isEmpty() || Settings.hideYourDownloads())
                        && onHome(componentContext);
                return ask(state, titles, titles || Settings.hideSpeedDial());
            }
            // A header is one of a shelf's parts ("<shelf>|<hash>|CellType|"), or of a grid
            // shelf's inner part ("...|<shelf>_internal.eml-fe|<hash>|ContainerType|"). In Your
            // downloads, the header and the smart downloads banner are one level deeper
            // ("<shelf>|<hash>|CellType|ContainerType|").
            if (builder.lastIndexOf("Type|") != length - 5) return false;
            int bars = 0;
            for (int i = 0; i < length; i++) if (builder.charAt(i) == '|') bars++;
            if (builder.indexOf(SPEED_DIAL) == 0) return ask(state, false, bars == 3 && Settings.hideSpeedDial());
            if (bars == 4) {
                return builder.indexOf(DOWNLOADS) == 0 && ask(state, onHome(componentContext), true);
            }
            if (bars == 3 || (bars == 6 && builder.indexOf("_internal.eml") >= 0)) {
                // Only for its title, which is noted from Home only.
                return onHome(componentContext) && ask(state, true, true);
            }
            return false;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Home shelves", t);
            return false;
        }
    }

    /** Notes for {@link #hide} what was asked, and whether it's on Home. */
    private static boolean ask(int[] state, boolean home, boolean asked) {
        state[0] = !asked ? NOT_ASKED : home ? ASKED_ON_HOME : ASKED_ELSEWHERE;
        return asked;
    }

    /**
     * Called by the patch with a component a patch asked for in mayHide, on the same thread. True
     * swaps it for an empty one.
     */
    public static boolean hide(Object context, byte[] data) {
        int[] state = ASKED.get();
        int asked = state[0];
        state[0] = NOT_ASKED;
        try {
            // Not for components only another patch asked for.
            if (data == null || asked == NOT_ASKED) return false;
            boolean home = asked == ASKED_ON_HOME;
            String start = new String(data, 0, Math.min(80, data.length), StandardCharsets.ISO_8859_1);
            if (start.contains(HEADER)) {
                String title = headerTitle(data);
                if (home && title != null && !title.isEmpty()) Settings.noteShelf(title);
                return false;
            }
            // The speed dial's parts (music_speed_dial_shelf_with_controller.eml, its content);
            // the shelf itself stays.
            if (start.contains(SPEED_DIAL_PART) && !start.contains(SPEED_DIAL)) return Settings.hideSpeedDial();
            // The "Turn on Smart downloads" banner in Your downloads.
            if (start.contains(BANNER)) return Settings.hideSmartDownloads() && contains(data, SMART_DOWNLOADS_PROMO);
            if (!home) return false;
            // Your downloads by its own name, whatever its title is in the phone's language.
            if (start.contains(DOWNLOADS)) {
                if (Settings.hideYourDownloads()) return true;
            }
            for (String title : Settings.hiddenShelves()) {
                if (hasTitle(data, title)) return true;
            }
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Home shelves", t);
        }
        return false;
    }

    /**
     * Whether a component is built for Home: whether Home is the page on top of the activity its
     * component context belongs to, as pages are built when they show, and the player isn't open
     * over it (its Related tab has shelves of its own). When the page can't be told (no
     * activity, no pages), it counts as Home, as before pages were told apart.
     */
    private static boolean onHome(Object componentContext) {
        try {
            Activity activity = activityOf(componentContext);
            if (activity == null) return true;
            String page = Pages.top(activity);
            return (page == null || Pages.HOME.equals(page)) && !playerOpen(activity);
        } catch (Throwable t) {
            return true;
        }
    }

    /** Whether the player is open: its page is up in the top half of the window, as when open. */
    private static boolean playerOpen(Activity activity) {
        View page = playerPage.get();
        if (page == null || !page.isAttachedToWindow()) {
            if (playerPageId == -1) playerPageId = Res.id(activity, "player_page");
            page = playerPageId == 0 ? null : activity.findViewById(playerPageId);
            if (page == null) return false;
            playerPage = new WeakReference<>(page);
        }
        if (!page.isShown() || !(page.getParent() instanceof View)) return false;
        return page.getTop() + page.getTranslationY() < ((View) page.getParent()).getHeight() / 2f;
    }

    /** The activity of a Litho component context: its first Context field, unwrapped. */
    private static Activity activityOf(Object componentContext) throws IllegalAccessException {
        if (componentContext == null) return null;
        Field field = contextField;
        if (field == null || !field.getDeclaringClass().isInstance(componentContext)) {
            field = null;
            for (Class<?> type = componentContext.getClass(); type != null && field == null; type = type.getSuperclass()) {
                for (Field f : type.getDeclaredFields()) {
                    if (Context.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        field = f;
                        break;
                    }
                }
            }
            if (field == null) return null;
            contextField = field;
        }
        Object context = field.get(componentContext);
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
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

    /** Called by YouTubeMusicHooks whenever the main activity gains or loses focus. */
    public static void onMainActivityReady(Activity activity) {
        try {
            if (installedOn.get() == activity) return;
            installedOn = new WeakReference<>(activity);
            smartDownloadsId = Res.id(activity, "music_auto_offline_education_shelf");
            if (smartDownloadsId == 0) return;
            ViewTreeObserver observer = activity.getWindow().getDecorView().getViewTreeObserver();
            observer.addOnGlobalLayoutListener(() -> layoutPending = true);
            // Before the frame is drawn; a frame with the card still in it is skipped.
            observer.addOnPreDrawListener(() -> {
                if (!layoutPending) return true;
                layoutPending = false;
                if (apply(activity) && skippedFrames < 2) {
                    skippedFrames++;
                    return false;
                }
                skippedFrames = 0;
                return true;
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
