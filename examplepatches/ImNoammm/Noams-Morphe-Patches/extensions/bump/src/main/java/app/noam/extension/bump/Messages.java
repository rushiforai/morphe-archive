package app.noam.extension.bump;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Hebrew and Arabic in chat messages. Bump lays every message out left to right and puts it at the left, as English,
 * and it makes the bubble exactly as wide as the sender's phone measured it. That phone may have a narrower Hebrew
 * font than this one, and then the last letter of a word drops to a line of its own.
 */
public final class Messages {
    // Compose's own numbers.
    private static final int ALIGN_LEFT = 1, ALIGN_START = 5, DIRECTION_CONTENT = 3;
    /** Which arguments of TextStyle's constructor to leave at their defaults: all but textDirection, the 17th. */
    private static final int ONLY_DIRECTION = 0xFFFFFF & ~(1 << 16);
    private static final long TYPE_OF_SIZE = 0xFF00000000L, SP = 0x100000000L;

    /** The height the sender's phone gave the bubble Bump is drawing now. */
    private static float height;
    private static Object contentDirection;

    private Messages() {
    }

    /** The patch puts Bump's renamed TextAutoSize here. */
    private static String autoSizeClass() {
        return "";
    }

    /** And the class and method of Modifier.sizeIn. */
    private static String sizeInClass() {
        return "";
    }

    private static String sizeInMethod() {
        return "";
    }

    /** The style a message is drawn in: each paragraph runs in the direction of its first letter. */
    public static Object style(Object style, Object text) {
        return rightToLeft(text) ? followText(style) : style;
    }

    /** The same for a text box, where the text is still being typed. English stays as it is. */
    public static Object followText(Object style) {
        try {
            if (contentDirection == null) contentDirection = contentDirection(style.getClass());
            for (Method method : style.getClass().getDeclaredMethods()) {
                Class<?>[] types = method.getParameterTypes();
                // TextStyle.merge(TextStyle), the only method that takes one and gives one.
                if (types.length == 1 && types[0] == style.getClass() && method.getReturnType() == types[0]) {
                    return method.invoke(style, contentDirection);
                }
            }
            throw new NoSuchMethodException("TextStyle.merge");
        } catch (Throwable ignored) {
            return style;
        }
    }

    /** A text style that says nothing but the direction. */
    private static Object contentDirection(Class<?> textStyle) throws ReflectiveOperationException {
        for (Constructor<?> constructor : textStyle.getConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();
            List<Integer> ints = new ArrayList<>();
            Object[] values = new Object[types.length];
            for (int i = 0; i < types.length; i++) {
                if (types[i] == int.class) ints.add(i);
                values[i] = types[i] == int.class ? (Object) 0 : types[i] == long.class ? (Object) 0L : null;
            }
            // textAlign, textDirection and the defaults.
            if (types.length < 12 || ints.size() != 3) continue;
            values[ints.get(1)] = DIRECTION_CONTENT;
            values[ints.get(2)] = ONLY_DIRECTION;
            return constructor.newInstance(values);
        }
        throw new NoSuchMethodException("TextStyle constructor");
    }

    /** Where a message's lines start: at the left stays there for English and becomes the right for Hebrew. */
    public static int align(Object text, Object style, Object modifier, Object font, long size, int align) {
        return rightToLeft(text) ? alignInBox(align) : align;
    }

    /** The same for a text box. */
    public static int alignInBox(int align) {
        return align == ALIGN_LEFT ? ALIGN_START : align;
    }

    /**
     * The bubble style's font. It has no Hebrew, so a Hebrew message came out in two fonts: its letters in Android's,
     * its spaces and marks in the style's, where a space can be as wide as a letter. Now it's all in Android's.
     */
    public static Object font(Object text, Object style, Object modifier, Object font) {
        boolean letters = false;
        String message = String.valueOf(text);
        for (int i = 0, letter; i < message.length(); i += Character.charCount(letter)) {
            letter = message.codePointAt(i);
            if (!Character.isLetter(letter)) continue;
            if (!rightToLeft(letter)) return font;
            letters = true;
        }
        return letters ? null : font;
    }

    /** Bump is about to size a bubble the way its sender saw it. */
    public static void height(float dp) {
        height = dp;
    }

    /** Keeps the bubble as high as its sender saw it, so {@link #autoSize} has something to fit the text in. */
    public static Object modifier(Object text, Object style, Object modifier, Object fonts, long size) {
        if (!fits(text, size)) return modifier;
        try {
            for (Method method : Class.forName(sizeInClass(), true, Messages.class.getClassLoader()).getDeclaredMethods()) {
                Class<?>[] types = method.getParameterTypes();
                if (method.getName().equals(sizeInMethod()) && types.length == 5 && types[0].isInstance(modifier) && types[4] == float.class) {
                    return method.invoke(null, modifier, Float.NaN, Float.NaN, Float.NaN, height * 1.05f + 1);
                }
            }
        } catch (Throwable ignored) {
        }
        return modifier;
    }

    /** Makes the letters of a message a little smaller when it doesn't fit in the bubble its sender saw. */
    public static Object autoSize(Object text, Object style, Object modifier, Object fonts, long size) {
        if (!fits(text, size)) return null;
        try {
            // TextAutoSize.StepBased(min, max, step)
            return Class.forName(autoSizeClass(), true, Messages.class.getClassLoader()).getConstructor(long.class, long.class, long.class)
                    .newInstance(times(size, 0.5f), size, times(size, 0.02f));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static long times(long size, float by) {
        return size & TYPE_OF_SIZE | Float.floatToRawIntBits(Float.intBitsToFloat((int) size) * by);
    }

    /** Whether to fit the message: letters the styles' own fonts lack come from the phone's fonts, which differ. */
    private static boolean fits(Object text, long size) {
        if ((size & TYPE_OF_SIZE) != SP) return false;
        return String.valueOf(text).codePoints().anyMatch(letter -> Character.isLetter(letter)
                && Character.UnicodeScript.of(letter) != Character.UnicodeScript.LATIN);
    }

    private static boolean rightToLeft(Object text) {
        return String.valueOf(text).codePoints().anyMatch(Messages::rightToLeft);
    }

    private static boolean rightToLeft(int letter) {
        byte direction = Character.getDirectionality(letter);
        return direction == Character.DIRECTIONALITY_RIGHT_TO_LEFT || direction == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC;
    }
}
