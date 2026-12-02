package app.glassworks.extension.tidal.artist;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Restyles the artist page's tabs (Square Market's paging tabs, as TIDAL uses them) into chips
 * like those on TIDAL's Home: the selected tab white with dark text, the others glass (added per
 * tab by {@link ArtistPageHook#tabModifier}), spaced apart, with no underline, divider or edge fade.
 * <p>
 * The style classes are obfuscated Kotlin data classes, so they are rebuilt reflectively: their
 * instance fields are read in declaration order and passed to the constructor taking the same
 * types. The field and constructor orders are checked against each other.
 */
final class TabChips {

    /** android.R.attr.state_selected and state_enabled. */
    private static final int STATE_SELECTED = 16842913;
    private static final int STATE_ENABLED = 16842910;

    private static final int SELECTED_BACKGROUND = 0xFFFFFFFF;
    private static final int SELECTED_TEXT = 0xFF000000;
    private static final int TRANSPARENT = 0;

    /** Fully rounded chips: Compose clamps the radius to half the chip's height. */
    private static final float CHIP_RADIUS_DP = 100f;
    private static final float CHIP_PADDING_DP = 16f;
    private static final float CHIP_SPACING_DP = 8f;

    // Field positions in the paging tabs style (hra).
    private static final int STYLE_TAB = 0;
    private static final int STYLE_ROW = 1;
    private static final int STYLE_INDICATOR = 3;
    private static final int STYLE_FADE_COLOR = 5;
    private static final int STYLE_DIVIDER = 7;
    // In the tab style (dva).
    private static final int TAB_LABEL = 0;
    private static final int TAB_BACKGROUND = 2;
    private static final int TAB_RADIUS = 3;
    private static final int TAB_PADDING = 4;
    // In the label style (bqa), the row style (hra$b), the indicator (hra$a) and the divider (uma).
    private static final int LABEL_COLOR = 1;
    private static final int ROW_SPACING = 2;
    private static final int INDICATOR_COLOR = 1;
    private static final int DIVIDER_COLOR = 0;
    private static final int DIVIDER_HEIGHT = 1;
    private static final int DIVIDER_PADDING = 3;

    private TabChips() {
    }

    /** The paging tabs style with chip tabs. */
    static Object restyle(Object style) throws ReflectiveOperationException {
        Object[] values = values(style, 9);
        ClassLoader loader = style.getClass().getClassLoader();

        Object[] indicator = values(values[STYLE_INDICATOR], 3);
        Class<?> colorsClass = indicator[INDICATOR_COLOR].getClass();
        Class<?> tokenClass = values[STYLE_FADE_COLOR].getClass();

        Object[] tab = values(values[STYLE_TAB], 6);
        Object[] label = values(tab[TAB_LABEL], 5);
        label[LABEL_COLOR] = labelColors(label[LABEL_COLOR], colorsClass, tokenClass);
        tab[TAB_LABEL] = create(tab[TAB_LABEL].getClass(), label);
        tab[TAB_BACKGROUND] = solidColors(colorsClass, tokenClass, SELECTED_BACKGROUND);
        tab[TAB_RADIUS] = dp(loader, CHIP_RADIUS_DP);
        tab[TAB_PADDING] = dp(loader, CHIP_PADDING_DP);
        values[STYLE_TAB] = create(values[STYLE_TAB].getClass(), tab);

        Object[] row = values(values[STYLE_ROW], 3);
        row[ROW_SPACING] = dp(loader, CHIP_SPACING_DP);
        values[STYLE_ROW] = create(values[STYLE_ROW].getClass(), row);

        indicator[INDICATOR_COLOR] = solidColors(colorsClass, tokenClass, TRANSPARENT);
        values[STYLE_INDICATOR] = create(values[STYLE_INDICATOR].getClass(), indicator);

        // No divider, and no room kept for it under the tabs.
        Object[] divider = values(values[STYLE_DIVIDER], 4);
        divider[DIVIDER_COLOR] = token(tokenClass, TRANSPARENT);
        divider[DIVIDER_HEIGHT] = dp(loader, 0f);
        divider[DIVIDER_PADDING] = dp(loader, 0f);
        values[STYLE_DIVIDER] = create(values[STYLE_DIVIDER].getClass(), divider);

        values[STYLE_FADE_COLOR] = token(tokenClass, TRANSPARENT);
        return create(style.getClass(), values);
    }

    /** The tab style inside a paging tabs style. */
    static Object tabStyle(Object style) throws ReflectiveOperationException {
        return values(style, 9)[STYLE_TAB];
    }

    /**
     * The label's color set with dark text for the selected tab; other tabs keep TIDAL's color.
     * Built with the color set's builder (a Kotlin lambda, through TIDAL's renamed Function1), as
     * its twelve-color constructor has no selected state.
     */
    private static Object labelColors(Object original, Class<?> colorsClass, Class<?> tokenClass)
            throws ReflectiveOperationException {
        Object normal = null;
        for (Method method : colorsClass.getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (method.getReturnType() == tokenClass && types.length == 1 && types[0] == int[].class) {
                normal = method.invoke(original, (Object) new int[]{STATE_ENABLED});
                break;
            }
        }
        if (normal == null) {
            throw new NoSuchMethodException("No color lookup in " + colorsClass);
        }
        Object selected = token(tokenClass, SELECTED_TEXT);
        Object normalColor = normal;
        for (Constructor<?> constructor : colorsClass.getConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();
            if (types.length != 1 || !types[0].isInterface()) {
                continue;
            }
            Object block = Proxy.newProxyInstance(types[0].getClassLoader(), new Class<?>[]{types[0]},
                    (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "equals":
                                return proxy == args[0];
                            case "hashCode":
                                return System.identityHashCode(proxy);
                            case "toString":
                                return "Glassworks.TabLabelColors";
                            default:
                                Object builder = args[0];
                                Method add = builderAdd(builder.getClass());
                                add.invoke(builder, selected, new int[]{STATE_SELECTED});
                                add.invoke(builder, normalColor, new int[]{STATE_ENABLED});
                                add.invoke(builder, normalColor, new int[0]);
                                return null;
                        }
                    });
            return constructor.newInstance(block);
        }
        throw new NoSuchMethodException("No builder constructor in " + colorsClass);
    }

    /** The color set builder's {@code add(value, vararg states)}. */
    private static Method builderAdd(Class<?> builderClass) throws NoSuchMethodException {
        for (Method method : builderClass.getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (types.length == 2 && types[0] == Object.class && types[1] == int[].class) {
                return method;
            }
        }
        throw new NoSuchMethodException("No add method in " + builderClass);
    }

    /** A color set with one color for all of its twelve states. */
    private static Object solidColors(Class<?> colorsClass, Class<?> tokenClass, int argb)
            throws ReflectiveOperationException {
        for (Constructor<?> constructor : colorsClass.getConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();
            if (types.length == 12 && Arrays.stream(types).allMatch(t -> t == tokenClass)) {
                Object[] arguments = new Object[12];
                Arrays.fill(arguments, token(tokenClass, argb));
                return constructor.newInstance(arguments);
            }
        }
        throw new NoSuchMethodException("No twelve-color constructor in " + colorsClass);
    }

    /** A color token: TIDAL's obfuscated color class, constructed from an ARGB value. */
    static Object token(Class<?> tokenClass, int argb) throws ReflectiveOperationException {
        Constructor<?> constructor = tokenClass.getDeclaredConstructor(long.class);
        constructor.setAccessible(true);
        // TIDAL passes Color.toArgb() (an int), sign-extended to a long.
        return constructor.newInstance((long) argb);
    }

    /** A Market dimension in dp. */
    private static Object dp(ClassLoader loader, float value) throws ReflectiveOperationException {
        Class<?> fixed = Class.forName("com.squareup.ui.model.resources.FixedDimen", true, loader);
        Class<?> unit = Class.forName("com.squareup.ui.model.resources.FixedDimen$Unit", true, loader);
        @SuppressWarnings({"unchecked", "rawtypes"})
        Object dp = Enum.valueOf((Class) unit, "DP");
        return fixed.getConstructor(float.class, unit).newInstance(value, dp);
    }

    /** The instance field values of a data class, in declaration (constructor) order. */
    private static Object[] values(Object object, int expected) throws ReflectiveOperationException {
        List<Field> fields = instanceFields(object.getClass());
        if (fields.size() != expected) {
            throw new IllegalStateException("Unexpected fields in " + object.getClass() + ": " + fields);
        }
        Object[] values = new Object[fields.size()];
        for (int i = 0; i < values.length; i++) {
            Field field = fields.get(i);
            field.setAccessible(true);
            values[i] = field.get(object);
        }
        return values;
    }

    /** A new instance of a data class from its field values. */
    private static Object create(Class<?> type, Object[] values) throws ReflectiveOperationException {
        List<Field> fields = instanceFields(type);
        Class<?>[] types = new Class<?>[fields.size()];
        for (int i = 0; i < types.length; i++) {
            types[i] = fields.get(i).getType();
        }
        Constructor<?> constructor = type.getDeclaredConstructor(types);
        constructor.setAccessible(true);
        return constructor.newInstance(values);
    }

    private static List<Field> instanceFields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        for (Field field : type.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
                fields.add(field);
            }
        }
        return fields;
    }
}
