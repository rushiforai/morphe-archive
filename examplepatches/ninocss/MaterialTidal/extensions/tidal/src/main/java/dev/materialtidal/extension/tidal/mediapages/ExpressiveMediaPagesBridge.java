package dev.materialtidal.extension.tidal.mediapages;

import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;

import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;
import dev.materialtidal.extension.tidal.theme.MaterialYouConfig;

/**
 * Static hook bridge invoked from patched DynamicPage ({@code Album}, {@code Artist}),
 * {@code FadingToolbar}, {@code FavoriteTracksFragment}, {@code MyAlbumsView}, and
 * {@code MyArtistsView} bytecode.
 */
@SuppressWarnings("unused")
public final class ExpressiveMediaPagesBridge {

    private ExpressiveMediaPagesBridge() {
    }

    public static void onDynamicPageViewCreated(Object fragment, View rootView) {
        try {
            ExpressiveDynamicPageController.onViewCreated(fragment, rootView);
        } catch (Throwable ignored) {
        }
    }

    public static void onDynamicPageDestroyView(Object fragment) {
        try {
            ExpressiveDynamicPageController.onDestroyView(fragment);
        } catch (Throwable ignored) {
        }
    }

    public static void onFadingToolbarInit(View toolbar) {
        try {
            ExpressiveDynamicPageController.onFadingToolbarInit(toolbar);
        } catch (Throwable ignored) {
        }
    }

    public static void onFadingToolbarAlphaUpdated(View toolbar, float alphaFraction) {
        try {
            ExpressiveDynamicPageController.onFadingToolbarAlphaUpdated(toolbar, alphaFraction);
        } catch (Throwable ignored) {
        }
    }

    public static void onAlbumHeaderBound(RecyclerView.ViewHolder vh) {
        try {
            View itemView = vh != null ? vh.itemView : null;
            if (itemView != null) {
                ExpressiveAlbumHeaderController.onHeaderBound(
                        itemView,
                        ExpressiveDynamicPageController.findForDescendant(itemView)
                );
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onArtistHeaderCreated(RecyclerView.ViewHolder vh) {
        try {
            View itemView = vh != null ? vh.itemView : null;
            if (itemView != null) {
                ExpressiveArtistHeaderController.onHeaderCreated(itemView);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onArtistHeaderBound(RecyclerView.ViewHolder vh) {
        try {
            View itemView = vh != null ? vh.itemView : null;
            if (itemView != null) {
                ExpressiveArtistHeaderController.onHeaderBound(
                        itemView,
                        ExpressiveDynamicPageController.findForDescendant(itemView)
                );
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onMyTracksViewCreated(Object fragment, View rootView) {
        try {
            ExpressiveMyTracksController.onMyTracksViewCreated(fragment, rootView);
        } catch (Throwable ignored) {
        }
    }

    public static void onMyTracksDestroyView(Object fragment) {
        try {
            ExpressiveMyTracksController.onMyTracksDestroyView(fragment);
        } catch (Throwable ignored) {
        }
    }

    public static void onMyTracksStateUpdated(Object fragment) {
        try {
            ExpressiveMyTracksController.onMyTracksStateUpdated(fragment);
        } catch (Throwable ignored) {
        }
    }

    public static void onMyTracksMenuUpdated(Object fragment) {
        try {
            ExpressiveMyTracksController.onMyTracksMenuUpdated(fragment);
        } catch (Throwable ignored) {
        }
    }

    public static void onMyAlbumsViewCreated(View rootView) {
        try {
            ExpressiveMyTracksController.styleMyAlbums(rootView);
        } catch (Throwable ignored) {
        }
    }

    public static void onMyArtistsViewCreated(View rootView) {
        try {
            ExpressiveMyTracksController.styleMyArtists(rootView);
        } catch (Throwable ignored) {
        }
    }

    public static void onMediaItemViewHolderBound(View itemView) {
        try {
            ExpressiveMyTracksController.styleBoundTrackRow(itemView);
        } catch (Throwable ignored) {
        }
    }

    // ---- Compose Square Market Style Reflection Helpers (Zero Compose/Market imports in tidal.mpe) ----

    private static volatile Constructor<?> marketColorIntCtor;

    private static volatile Class<?> buttonStyleClass;
    private static volatile Field[] buttonStyleFields;
    private static volatile Constructor<?> buttonStyleCtor;

    private static volatile Class<?> rectStyleClass;
    private static volatile Field[] rectStyleFields;
    private static volatile Constructor<?> rectStyleCtor;

    private static volatile Class<?> stateColorsClass;
    private static volatile Constructor<?> stateColors12Ctor;

    private static volatile Class<?> pagingTabsStyleClass;
    private static volatile Field[] pagingTabsFields;
    private static volatile Constructor<?> pagingTabsCtor;

    private static volatile Class<?> indicatorStyleClass;
    private static volatile Field[] indicatorFields;
    private static volatile Constructor<?> indicatorCtor;

    private static volatile Class<?> dividerStyleClass;
    private static volatile Field[] dividerFields;
    private static volatile Constructor<?> dividerCtor;

    private static Field[] sortedInstanceFields(Class<?> cls) {
        Field[] all = cls.getDeclaredFields();
        int count = 0;
        for (Field f : all) {
            if (!Modifier.isStatic(f.getModifiers())) {
                count++;
            }
        }
        Field[] result = new Field[count];
        int idx = 0;
        for (Field f : all) {
            if (!Modifier.isStatic(f.getModifiers())) {
                f.setAccessible(true);
                result[idx++] = f;
            }
        }
        Arrays.sort(result, new Comparator<Field>() {
            @Override
            public int compare(Field a, Field b) {
                return a.getName().compareTo(b.getName());
            }
        });
        return result;
    }

    private static Constructor<?> findMatchingConstructor(Class<?> cls, Field[] fields) {
        for (Constructor<?> ctor : cls.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length != fields.length) {
                continue;
            }
            boolean match = true;
            for (int i = 0; i < params.length; i++) {
                if (!params[i].equals(fields[i].getType())) {
                    match = false;
                    break;
                }
            }
            if (match) {
                ctor.setAccessible(true);
                return ctor;
            }
        }
        return null;
    }

    private static Object newMarketColor(Class<?> colorCls, int argb) throws Exception {
        Constructor<?> ctor = marketColorIntCtor;
        if (ctor == null || ctor.getDeclaringClass() != colorCls) {
            ctor = colorCls.getDeclaredConstructor(int.class);
            ctor.setAccessible(true);
            marketColorIntCtor = ctor;
        }
        return ctor.newInstance(argb);
    }

    private static Object makeMarketStateColors(Class<?> stateColorsCls, Class<?> colorCls, int argb) throws Exception {
        Constructor<?> ctor = stateColors12Ctor;
        if (ctor == null || stateColorsClass != stateColorsCls) {
            for (Constructor<?> c : stateColorsCls.getDeclaredConstructors()) {
                Class<?>[] params = c.getParameterTypes();
                if (params.length == 12 && params[0].equals(colorCls)) {
                    boolean allSame = true;
                    for (int i = 1; i < 12; i++) {
                        if (!params[i].equals(colorCls)) {
                            allSame = false;
                            break;
                        }
                    }
                    if (allSame) {
                        c.setAccessible(true);
                        ctor = c;
                        stateColors12Ctor = c;
                        stateColorsClass = stateColorsCls;
                        break;
                    }
                }
            }
        }
        if (ctor == null) {
            return null;
        }
        Object color = newMarketColor(colorCls, argb);
        return ctor.newInstance(
                color, color, color, color, color, color,
                color, color, color, color, color, color
        );
    }

    public static Object styleSaveForLaterFilterChipStyle(Object style, boolean selected) {
        if (style == null || !MaterialYouConfig.isMaterialYouEnabled()) {
            return style;
        }
        try {
            Class<?> btnCls = style.getClass();
            Field[] btnFields = buttonStyleFields;
            Constructor<?> btnCtor = buttonStyleCtor;
            if (btnFields == null || btnCtor == null || buttonStyleClass != btnCls) {
                btnFields = sortedInstanceFields(btnCls);
                btnCtor = findMatchingConstructor(btnCls, btnFields);
                if (btnCtor == null || btnFields.length != 7) {
                    return style;
                }
                buttonStyleFields = btnFields;
                buttonStyleCtor = btnCtor;
                buttonStyleClass = btnCls;
            }

            Object[] btnArgs = new Object[7];
            for (int i = 0; i < 7; i++) {
                btnArgs[i] = btnFields[i].get(style);
            }

            Object rectStyle = btnArgs[5];
            if (rectStyle == null) {
                return style;
            }
            Class<?> rCls = rectStyle.getClass();
            Field[] rFields = rectStyleFields;
            Constructor<?> rCtor = rectStyleCtor;
            if (rFields == null || rCtor == null || rectStyleClass != rCls) {
                rFields = sortedInstanceFields(rCls);
                rCtor = findMatchingConstructor(rCls, rFields);
                if (rCtor == null || rFields.length != 4) {
                    return style;
                }
                rectStyleFields = rFields;
                rectStyleCtor = rCtor;
                rectStyleClass = rCls;
            }

            Object[] rectArgs = new Object[4];
            for (int i = 0; i < 4; i++) {
                rectArgs[i] = rFields[i].get(rectStyle);
            }

            Class<?> scCls = btnFields[1].getType();
            Class<?> colorCls = null;
            for (Constructor<?> c : scCls.getDeclaredConstructors()) {
                Class<?>[] p = c.getParameterTypes();
                if (p.length == 12) {
                    colorCls = p[0];
                    break;
                }
            }
            if (colorCls == null) {
                return style;
            }

            int bgColor = selected
                    ? MaterialYouColorEngine.getPrimaryAccent()
                    : (MaterialYouColorEngine.isLightMode()
                            ? MaterialYouColorEngine.blendRgb(
                                    MaterialYouColorEngine.getSurfaceContainerHigh(),
                                    MaterialYouColorEngine.getPrimaryContainer(),
                                    0.20f)
                            : MaterialYouColorEngine.getSurfaceContainerHigh());
            int fgColor = selected
                    ? MaterialYouColorEngine.getOnPrimary()
                    : MaterialYouColorEngine.getOnSurface();

            Object bgStateColors = makeMarketStateColors(scCls, colorCls, bgColor);
            Object clearBorderColors = makeMarketStateColors(scCls, colorCls, 0x00000000);
            Object fgStateColors = makeMarketStateColors(scCls, colorCls, fgColor);
            if (bgStateColors == null || clearBorderColors == null || fgStateColors == null) {
                return style;
            }

            rectArgs[1] = bgStateColors;
            rectArgs[2] = clearBorderColors;
            Object newRectStyle = rCtor.newInstance(rectArgs);

            btnArgs[1] = fgStateColors;
            if (btnArgs[3] != null) {
                btnArgs[3] = fgStateColors;
            }
            btnArgs[5] = newRectStyle;

            return btnCtor.newInstance(btnArgs);
        } catch (Throwable ignored) {
            return style;
        }
    }

    public static Object styleMarketPagingTabsStyle(Object style) {
        if (style == null || !MaterialYouConfig.isMaterialYouEnabled()) {
            return style;
        }
        try {
            Class<?> tabsCls = style.getClass();
            Field[] tabsFields = pagingTabsFields;
            Constructor<?> tabsCtor = pagingTabsCtor;
            if (tabsFields == null || tabsCtor == null || pagingTabsStyleClass != tabsCls) {
                tabsFields = sortedInstanceFields(tabsCls);
                tabsCtor = findMatchingConstructor(tabsCls, tabsFields);
                if (tabsCtor == null || tabsFields.length != 9) {
                    return style;
                }
                pagingTabsFields = tabsFields;
                pagingTabsCtor = tabsCtor;
                pagingTabsStyleClass = tabsCls;
            }

            Object[] tabsArgs = new Object[9];
            for (int i = 0; i < 9; i++) {
                tabsArgs[i] = tabsFields[i].get(style);
            }

            Class<?> colorCls = tabsFields[5].getType();

            // 1. Update IndicatorStyle (index 3) color -> primaryAccent
            Object indStyle = tabsArgs[3];
            if (indStyle != null) {
                Class<?> indCls = indStyle.getClass();
                Field[] indFields = indicatorFields;
                Constructor<?> indCtor = indicatorCtor;
                if (indFields == null || indCtor == null || indicatorStyleClass != indCls) {
                    indFields = sortedInstanceFields(indCls);
                    indCtor = findMatchingConstructor(indCls, indFields);
                    if (indCtor != null && indFields.length == 3) {
                        indicatorFields = indFields;
                        indicatorCtor = indCtor;
                        indicatorStyleClass = indCls;
                    }
                }
                if (indicatorFields != null && indicatorCtor != null) {
                    Object[] indArgs = new Object[3];
                    for (int i = 0; i < 3; i++) {
                        indArgs[i] = indicatorFields[i].get(indStyle);
                    }
                    Object accentColors = makeMarketStateColors(indicatorFields[1].getType(), colorCls,
                            MaterialYouColorEngine.getPrimaryAccent());
                    if (accentColors != null) {
                        indArgs[1] = accentColors;
                        tabsArgs[3] = indicatorCtor.newInstance(indArgs);
                    }
                }
            }

            // 2. Update overflow gradientColor (index 5) -> surfaceBase
            tabsArgs[5] = newMarketColor(colorCls, MaterialYouColorEngine.getSurfaceBase());

            // 3. Update DividerStyle (index 7) color -> transparent (no harsh bottom divider)
            Object divStyle = tabsArgs[7];
            if (divStyle != null) {
                Class<?> divCls = divStyle.getClass();
                Field[] divFields = dividerFields;
                Constructor<?> divCtor = dividerCtor;
                if (divFields == null || divCtor == null || dividerStyleClass != divCls) {
                    divFields = sortedInstanceFields(divCls);
                    divCtor = findMatchingConstructor(divCls, divFields);
                    if (divCtor != null && divFields.length == 4) {
                        dividerFields = divFields;
                        dividerCtor = divCtor;
                        dividerStyleClass = divCls;
                    }
                }
                if (dividerFields != null && dividerCtor != null) {
                    Object[] divArgs = new Object[4];
                    for (int i = 0; i < 4; i++) {
                        divArgs[i] = dividerFields[i].get(divStyle);
                    }
                    divArgs[0] = newMarketColor(colorCls, 0x00000000);
                    tabsArgs[7] = dividerCtor.newInstance(divArgs);
                }
            }

            return tabsCtor.newInstance(tabsArgs);
        } catch (Throwable ignored) {
            return style;
        }
    }
}
