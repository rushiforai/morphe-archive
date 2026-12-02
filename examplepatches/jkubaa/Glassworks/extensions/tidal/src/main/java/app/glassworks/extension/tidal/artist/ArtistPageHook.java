package app.glassworks.extension.tidal.artist;

import android.util.Log;

import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Brush;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.unit.Density;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import app.glassworks.extension.tidal.settings.GlassworksSettings;

/**
 * Entry points called from bytecode injected into TIDAL's artist (profile v2) page composables,
 * for the Glassworks artist header: the name, fan count and buttons centred, the buttons ordered
 * Follow, Play, Share with Play in the middle, glass circles for the buttons other than Play, and
 * the tabs as centred chips (or no tab row, when the tabs are turned off).
 * <p>
 * TIDAL's identity is kept: its own icons, text styles and white Play button.
 * <p>
 * Compose's layout classes (Arrangement) are not on the extension's compile classpath, so they are
 * handled reflectively, and the custom arrangement is a {@link Proxy}.
 */
@SuppressWarnings("unused")
public final class ArtistPageHook {

    private static final String TAG = "Glassworks";
    private static final String ARRANGEMENT = "androidx.compose.foundation.layout.Arrangement";
    private static final String HORIZONTAL_OR_VERTICAL = ARRANGEMENT + "$HorizontalOrVertical";

    /**
     * Modifiers this class already returned. ProfileInfoDetails' restart lambda passes its
     * (already wrapped) modifier back in on recomposition, so wrapping must be idempotent.
     */
    private static final Set<Modifier> WRAPPED =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    /** Whether the CircularAction being composed is the primary (Play) button. */
    private static boolean currentPrimary;

    private static Object centerArrangement;
    private static Object actionsArrangement;
    private static float actionsSpacingDp = Float.NaN;

    private ArtistPageHook() {
    }

    private static boolean styled() {
        return GlassworksSettings.isArtistHeaderStyled();
    }

    /**
     * Injected at the start of TIDAL's ProfileTabsRow composable. Returning false makes it emit
     * nothing, so the page has no tab row and stays on its default tab (All).
     */
    public static boolean showTabs() {
        return GlassworksSettings.isArtistTabsShown();
    }

    // region Name and fan count

    /** Injected at the start of ProfileInfoDetails, on its Modifier: full width, so it can centre. */
    public static Modifier infoModifier(Modifier modifier) {
        if (!styled() || modifier == null || WRAPPED.contains(modifier)) {
            return modifier;
        }
        Modifier wrapped = modifier.then(FillWidth.MODIFIER);
        WRAPPED.add(wrapped);
        return wrapped;
    }

    /** Replaces the horizontal alignment of ProfileInfoDetails' Column (start) with centre. */
    public static Alignment.Horizontal infoAlignment(Alignment.Horizontal alignment) {
        if (!styled()) {
            return alignment;
        }
        return Alignment.Companion.getCenterHorizontally();
    }

    /** Replaces the Rows' horizontal arrangement in ProfileInfoDetails (start) with centre. */
    public static Object infoRowArrangement(Object arrangement) {
        if (!styled()) {
            return arrangement;
        }
        Object center = center();
        return center != null ? center : arrangement;
    }

    private static synchronized Object center() {
        if (centerArrangement == null) {
            try {
                Class<?> cls = Class.forName(ARRANGEMENT);
                Object instance = cls.getField("INSTANCE").get(null);
                centerArrangement = cls.getMethod("getCenter").invoke(instance);
            } catch (ReflectiveOperationException | RuntimeException e) {
                Log.e(TAG, "Arrangement.Center not found", e);
            }
        }
        return centerArrangement;
    }

    // endregion

    // region Page color

    /** Injected at the start of ProfileHeaderView, with its ProfileHeaderViewState. */
    public static void header(Object state) {
        if (!styled() || state == null) {
            return;
        }
        try {
            String cover = null;
            Object colors = null;
            for (java.lang.reflect.Field field : state.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                // The photo URL is the third String field (title, handle, cover); the page colors
                // are the only field whose type holds two Integer fields.
                if (field.getName().equals(COVER_FIELD) && field.getType() == String.class) {
                    cover = (String) field.get(state);
                } else if (isPageColors(field.getType())) {
                    colors = field.get(state);
                }
            }
            ArtistColors.onHeader(cover, colors);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to read the artist header", t);
        }
    }

    /** The field of ProfileHeaderViewState holding the cover (photo) URL in TIDAL 2.221.0. */
    private static final String COVER_FIELD = "c";

    private static boolean isPageColors(Class<?> type) {
        if (type.isPrimitive() || type.getName().startsWith("java.")) {
            return false;
        }
        java.lang.reflect.Field[] fields = type.getDeclaredFields();
        int integers = 0;
        for (java.lang.reflect.Field field : fields) {
            if (field.getType() == Integer.class) {
                integers++;
            }
        }
        return integers == 2 && fields.length == 2;
    }

    /**
     * Injected at the start of ProfilePageTheme, on its page colors: for artists without a color
     * of their own, a dark color from their photo (see {@link ArtistColors}).
     */
    public static Object pageColors(Object colors) {
        if (!styled()) {
            return colors;
        }
        return ArtistColors.pageColors(colors);
    }

    /**
     * Replaces the header photo's fade (a linear gradient from transparent to the page color) on
     * photo-colored pages with an eased one: the photo stays clear for the upper part, then melts
     * into the color, so the color is reached gradually and the end of the photo cannot be seen.
     */
    public static Brush headerGradient(Brush brush) {
        if (!styled() || !ArtistColors.hasColorForLastHeader()) {
            return brush;
        }
        Integer rgb = ArtistColors.colorForLastHeader();
        if (rgb == null) {
            return brush;
        }
        try {
            List<Object> colors = new ArrayList<>();
            Method box = Color.class.getMethod("box-impl", long.class);
            for (int i = 0; i < FADE_STEPS; i++) {
                float t = i / (float) (FADE_STEPS - 1);
                // Clear until FADE_START, then a smoothstep to fully opaque at the bottom.
                float x = Math.max(0f, (t - FADE_START) / (1f - FADE_START));
                float alpha = x * x * (3f - 2f * x);
                int argb = (Math.round(alpha * 255f) << 24) | (rgb & 0xFFFFFF);
                colors.add(box.invoke(null, ColorKt.Color(argb)));
            }
            Object companion = Brush.class.getField("Companion").get(null);
            Method vertical = companion.getClass().getMethod("verticalGradient-8A-3gB4",
                    List.class, float.class, float.class, int.class);
            return (Brush) vertical.invoke(companion, colors, 0f, Float.POSITIVE_INFINITY, 0);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.e(TAG, "Failed to ease the artist photo fade", e);
            return brush;
        }
    }

    /** Where the photo starts fading, as a fraction of its height. */
    private static final float FADE_START = 0.3f;
    private static final int FADE_STEPS = 12;

    /**
     * Replaces the number of tabs where the page's list decides whether to add the tab row item.
     * While the tabs are hidden it is 1, so no (empty) item is added and the list's spacing does
     * not appear twice between the header and the first section.
     */
    public static int tabCount(int count) {
        return showTabs() ? count : Math.min(count, 1);
    }

    /** Size of the round buttons with the Glassworks header (TIDAL: 48dp), in dp. */
    private static final float ACTION_SIZE_DP = 60f;
    /** Size of their icons (TIDAL: 20dp), in dp. */
    private static final float ACTION_ICON_DP = 26f;
    /** Space between the round buttons, at least, in dp. */
    private static final float ACTION_SPACING_DP = 22f;

    /** Height the button row takes in the layout: TIDAL's 48dp, so the bigger buttons add no height. */
    private static final float ACTION_SLOT_DP = 48f;

    /**
     * Injected at the start of RefreshedActions, on its Modifier. The row keeps TIDAL's 48dp in
     * the layout while its 60dp buttons overflow it evenly above and below, so the header is no
     * taller than TIDAL's and the gap above the first section stays small.
     */
    public static Modifier actionsModifier(Modifier modifier) {
        if (!styled() || modifier == null || WRAPPED.contains(modifier)) {
            return modifier;
        }
        Modifier slot = ActionSlot.MODIFIER;
        if (slot == null) {
            return modifier;
        }
        Modifier wrapped = modifier.then(slot);
        WRAPPED.add(wrapped);
        return wrapped;
    }

    /** {@code Modifier.height(48.dp).wrapContentHeight(unbounded = true)}, created once. */
    private static final class ActionSlot {
        static final Modifier MODIFIER = create();

        private static Modifier create() {
            try {
                Class<?> size = Class.forName("androidx.compose.foundation.layout.SizeKt");
                Modifier height = (Modifier) size.getMethod("height-3ABfNKs", Modifier.class, float.class)
                        .invoke(null, Modifier.Companion, ACTION_SLOT_DP);
                return (Modifier) size.getMethod("wrapContentHeight", Modifier.class, Alignment.Vertical.class,
                        boolean.class).invoke(null, height, Alignment.Companion.getCenterVertically(), true);
            } catch (ReflectiveOperationException | RuntimeException e) {
                Log.e(TAG, "Failed to create the artist button row slot", e);
                return null;
            }
        }
    }

    /**
     * Injected before ProfileTabsRow passes its Modifier to TIDAL's tabs (Square's Market paging
     * tabs). With the Glassworks header the tabs are only as wide as they need, and centred.
     */
    public static Modifier tabsModifier(Modifier modifier) {
        if (!styled() || modifier == null || WRAPPED.contains(modifier)) {
            return modifier;
        }
        Modifier centred = TabsCentring.MODIFIER;
        if (centred == null) {
            return modifier;
        }
        Modifier wrapped = modifier.then(centred);
        WRAPPED.add(wrapped);
        return wrapped;
    }

    /**
     * Injected after ProfileTabsRow builds the style of its tabs. With the Glassworks header, the
     * tabs become chips like those on TIDAL's Home: the selected one white with dark text, the
     * others glass (see {@link #tabModifier}), with no underline, divider or edge fade.
     */
    public static Object tabsStyle(Object style) {
        if (!styled() || style == null) {
            return style;
        }
        try {
            Object chips = TabChips.restyle(style);
            CHIP_TAB_STYLES.add(TabChips.tabStyle(chips));
            return chips;
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.e(TAG, "Failed to restyle the artist tabs", e);
            return style;
        }
    }

    /** Tab styles (TIDAL's obfuscated tab style class) of the artist page's chip tabs. */
    private static final Set<Object> CHIP_TAB_STYLES =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    /** Whether the tab being composed is an unselected artist page chip. */
    private static boolean currentGlassTab;
    /** Whether the tab being composed is an artist page chip. */
    private static boolean currentChipTab;

    /**
     * How far a chip's label moves down, in dp. The label is centred by its line height, which
     * leaves room below for descenders the tab names do not have, so it looks high in the chip.
     */
    private static final float CHIP_TEXT_OFFSET_DP = 3f;

    /**
     * Injected at the start of Square Market's Tab composable (used by all of TIDAL's tab rows),
     * with whether the tab is selected and its style. Only tabs with an artist page chip style
     * are changed.
     */
    public static void beginTab(boolean selected, Object tabStyle) {
        currentChipTab = tabStyle != null && CHIP_TAB_STYLES.contains(tabStyle);
        currentGlassTab = !selected && currentChipTab;
    }

    /** Wraps the Modifier of a tab's label: an artist page chip's label is moved down to look centred. */
    public static Modifier tabTextModifier(Modifier modifier) {
        if (!currentChipTab || modifier == null) {
            return modifier;
        }
        currentChipTab = false;
        return app.glassworks.extension.tidal.pill.FrostedPillPatch.offset(modifier, 0f, CHIP_TEXT_OFFSET_DP);
    }

    /** Wraps a tab's clipped Modifier: an unselected artist page chip gets a glass background. */
    public static Modifier tabModifier(Modifier modifier) {
        if (!currentGlassTab || modifier == null) {
            return modifier;
        }
        currentGlassTab = false;
        return modifier.then(GlassCircleElement.INSTANCE);
    }

    /**
     * Height the tab row keeps in the layout, in dp: TIDAL's row (4dp above the chips, about 35dp
     * of chip) less 8dp, so the first section sits a little closer. The chips overflow the slot
     * downwards into the list's spacing; the row's own padding under them cannot shrink, as the
     * selected chip is drawn into it.
     */
    private static final float TABS_SLOT_DP = 31f;

    /**
     * {@code Modifier.fillMaxWidth().wrapContentWidth(CenterHorizontally)
     * .height(TABS_SLOT_DP).wrapContentHeight(Top, unbounded = true)}, created once.
     */
    private static final class TabsCentring {
        static final Modifier MODIFIER = create();

        private static Modifier create() {
            try {
                Class<?> size = Class.forName("androidx.compose.foundation.layout.SizeKt");
                Modifier full = (Modifier) size.getMethod("fillMaxWidth", Modifier.class, float.class)
                        .invoke(null, Modifier.Companion, 1f);
                Modifier centred = (Modifier) size.getMethod("wrapContentWidth", Modifier.class,
                        Alignment.Horizontal.class, boolean.class)
                        .invoke(null, full, Alignment.Companion.getCenterHorizontally(), true);
                Modifier slot = (Modifier) size.getMethod("height-3ABfNKs", Modifier.class, float.class)
                        .invoke(null, centred, TABS_SLOT_DP);
                return (Modifier) size.getMethod("wrapContentHeight", Modifier.class, Alignment.Vertical.class,
                        boolean.class).invoke(null, slot, Alignment.Companion.getTop(), true);
            } catch (ReflectiveOperationException | RuntimeException e) {
                Log.e(TAG, "Failed to centre the artist tabs", e);
                return null;
            }
        }
    }

    /** Replaces the round buttons' size. */
    public static float circularActionSize(float size) {
        return styled() ? ACTION_SIZE_DP : size;
    }

    /** Replaces the size of the round buttons' icons. */
    public static float circularActionIconSize(float size) {
        return styled() ? ACTION_ICON_DP : size;
    }

    /** Compose's BlendMode.SrcOver (BlendMode is an inline class over this int). */
    private static final int BLEND_SRC_OVER = 3;

    /**
     * Replaces the header photo's gradient blend mode where TIDAL picks Multiply (pages without a
     * color of their own). Multiply fades the photo into black; into a color it leaves an edge
     * where the photo ends. Pages colored from the photo use SrcOver, as TIDAL does for artists
     * with their own color, so the photo fades into the color.
     */
    public static int headerBlend(int multiply) {
        if (!styled() || !ArtistColors.hasColorForLastHeader()) {
            return multiply;
        }
        return BLEND_SRC_OVER;
    }

    // endregion

    // region Main link

    /**
     * Replaces the main link's {@code fillMaxWidth()} modifier: with the Glassworks header the line
     * is only as wide as its text, so the centred column centres it.
     */
    public static Modifier mainLinkWidth(Modifier modifier) {
        return styled() ? Modifier.Companion : modifier;
    }

    // endregion

    // region Buttons

    /**
     * Replaces the spacing arrangement of RefreshedActions' Row (Play, then the other buttons) with
     * one that keeps the spacing but centres the buttons and, with three of them, puts the first
     * (Play) in the middle: Follow, Play, Share.
     */
    public static Object actionsArrangement(Object original) {
        if (!styled() || original == null) {
            return original;
        }
        try {
            float spacing = spacingOf(original);
            synchronized (ArtistPageHook.class) {
                if (actionsArrangement == null || spacing != actionsSpacingDp) {
                    Class<?> type = Class.forName(HORIZONTAL_OR_VERTICAL, false, original.getClass().getClassLoader());
                    actionsArrangement = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                            new CenteredActions(Math.max(spacing, ACTION_SPACING_DP)));
                    actionsSpacingDp = spacing;
                }
                return actionsArrangement;
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to centre the artist buttons", t);
            return original;
        }
    }

    private static float spacingOf(Object arrangement) throws ReflectiveOperationException {
        for (Method method : arrangement.getClass().getMethods()) {
            if (method.getName().startsWith("getSpacing") && method.getParameterTypes().length == 0
                    && method.getReturnType() == float.class) {
                return (Float) method.invoke(arrangement);
            }
        }
        return 12f;
    }

    /** Lays the buttons out centred, the first one in the middle when there are three. */
    private static final class CenteredActions implements InvocationHandler {
        private final float spacingDp;

        CenteredActions(float spacingDp) {
            this.spacingDp = spacingDp;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if (name.startsWith("getSpacing")) {
                return spacingDp;
            }
            if ("arrange".equals(name) && args != null && args.length >= 4) {
                Object density = args[0];
                int total = (Integer) args[1];
                int[] sizes = (int[]) args[2];
                int[] out = (int[]) args[args.length - 1];
                arrange(density, total, sizes, out);
                return null;
            }
            switch (name) {
                case "equals":
                    return proxy == args[0];
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "toString":
                    return "Glassworks.CenteredActions";
                default:
                    return null;
            }
        }

        private void arrange(Object density, int total, int[] sizes, int[] out) {
            int count = sizes.length;
            float scale = densityOf(density);
            int gap = Math.round(spacingDp * scale);
            int[] order = new int[count];
            for (int i = 0; i < count; i++) {
                order[i] = i;
            }
            if (count == 3) {
                // Play (first) in the middle.
                order[0] = 1;
                order[1] = 0;
                order[2] = 2;
            }
            int used = gap * Math.max(0, count - 1);
            for (int size : sizes) {
                used += size;
            }
            int x = Math.max(0, (total - used) / 2);
            for (int slot = 0; slot < count; slot++) {
                int index = order[slot];
                out[index] = x;
                x += sizes[index] + gap;
            }
        }

        private static float densityOf(Object density) {
            return density instanceof Density ? ((Density) density).getDensity() : 1f;
        }
    }

    /** Injected at the start of CircularAction, with whether it is the primary (Play) button. */
    public static void beginCircularAction(boolean primary) {
        currentPrimary = primary;
    }

    /** Wraps CircularAction's clipped Modifier: buttons other than Play get a glass circle. */
    public static Modifier circularActionModifier(Modifier modifier) {
        if (!styled() || currentPrimary || modifier == null) {
            return modifier;
        }
        return GlassCircleElement.INSTANCE.then(modifier);
    }

    /**
     * Replaces the container color of CircularAction's Button. Buttons other than Play lose TIDAL's
     * dark fill, so the glass circle shows instead.
     */
    public static long circularActionContainer(long color) {
        if (!styled() || currentPrimary) {
            return color;
        }
        return 0L; // Color.Transparent
    }

    // endregion

    /** {@code Modifier.fillMaxWidth()}, created once by reflection. */
    private static final class FillWidth {
        static final Modifier MODIFIER = create();

        private static Modifier create() {
            try {
                Class<?> size = Class.forName("androidx.compose.foundation.layout.SizeKt");
                Method method = size.getMethod("fillMaxWidth", Modifier.class, float.class);
                return (Modifier) method.invoke(null, Modifier.Companion, 1f);
            } catch (ReflectiveOperationException | RuntimeException e) {
                Log.e(TAG, "fillMaxWidth not found", e);
                return Modifier.Companion;
            }
        }
    }
}
