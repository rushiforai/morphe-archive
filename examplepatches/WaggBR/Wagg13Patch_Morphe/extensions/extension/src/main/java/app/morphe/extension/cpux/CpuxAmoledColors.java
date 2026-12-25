package app.morphe.extension.cpux;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Converte o ColorScheme escuro do CPU X 4.1.8 (Material 3 ofuscado pelo R8) em AMOLED.
 *
 * No dex desta build o ColorScheme {@code Lyu0} tem 48 campos {@code public final long}
 * sem setters. A ordem dos parâmetros do construtor (e dos nomes em yu0.toString())
 * é a..z, A..V — NÃO a ordem de declaração dos campos no dex (A..V, a..z):
 *   a=primary, ..., n=background, p=surface, i=surfaceDim, j=surfaceContainer,
 *   ..., n=surfaceContainerLowest, ... fixed colors.
 *
 * A extensão não pode referenciar a classe ofuscada, então lê os campos por nome
 * nessa ordem e falha de forma segura: qualquer divergência devolve o esquema
 * original (tema Dark normal) e registra a primeira falha uma vez.
 */
final class CpuxAmoledColors {

    private static final String[] FIELD_NAMES = {
        "a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m",
        "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z",
        "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M",
        "N", "O", "P", "Q", "R", "S", "T", "U", "V",
    };

    private static final int FIELD_COUNT = FIELD_NAMES.length;
    // Preto puro (alpha 255 em bits 56..63, RGB 0, sRGB id 0 em bits 0..5).
    private static final long BLACK = 0xFF000000L << 32;

    // Índices na ordem do construtor: 13=background, 15=surface, 30=surfaceDim,
    // 35=surfaceContainerLowest; containers com leve elevação para manter camadas.
    private static final int[] PURE_BLACK = { 13, 15, 30, 35 };
    private static final int[] DIM_INDEX = { 34, 31, 32, 33, 29 };
    private static final float[] DIM_FACTOR = { 0.50f, 0.60f, 0.70f, 0.80f, 0.90f };

    private static final Class<?>[] LONG_TYPES = new Class<?>[FIELD_COUNT];
    static {
        java.util.Arrays.fill(LONG_TYPES, long.class);
    }

    private static Object lastInput;
    private static Object lastOutput;
    private static volatile Throwable failure;

    private CpuxAmoledColors() {}

    static Throwable failure() {
        return failure;
    }

    static synchronized Object toBlack(Object scheme) {
        if (scheme == null || failure != null) return scheme;
        if (scheme == lastInput) return lastOutput;
        try {
            Class<?> type = scheme.getClass();
            long[] colors = new long[FIELD_COUNT];
            for (int i = 0; i < FIELD_COUNT; i++) {
                Field field = type.getField(FIELD_NAMES[i]);
                if (field.getType() != long.class) {
                    throw new NoSuchFieldException(FIELD_NAMES[i] + " não é long");
                }
                colors[i] = field.getLong(scheme);
            }
            long[] black = blacken(colors);

            Object[] args = new Object[FIELD_COUNT];
            for (int i = 0; i < FIELD_COUNT; i++) args[i] = black[i];
            Constructor<?> constructor = type.getConstructor(LONG_TYPES);
            Object result = constructor.newInstance(args);

            lastInput = scheme;
            lastOutput = result;
            return result;
        } catch (Throwable t) {
            failure = t;
            return scheme;
        }
    }

    static long[] blacken(long[] colors) {
        long[] out = colors.clone();
        for (int index : PURE_BLACK) out[index] = BLACK;
        for (int i = 0; i < DIM_INDEX.length; i++) {
            out[DIM_INDEX[i]] = scaleSrgb(out[DIM_INDEX[i]], DIM_FACTOR[i]);
        }
        return out;
    }

    /**
     * Multiplica R, G e B de uma cor sRGB empacotada pelo Compose nesta build
     * (lu0): alpha em bits 56..63, R em 48..55, G em 40..47, B em 32..39 e
     * colorSpace em 0..5 (0 = sRGB).
     */
    static long scaleSrgb(long color, float factor) {
        if ((color & 0x3FL) != 0L) return color;
        long a = color & (0xFFL << 56);
        int r = Math.round(((color >>> 48) & 0xFF) * factor);
        int g = Math.round(((color >>> 40) & 0xFF) * factor);
        int b = Math.round(((color >>> 32) & 0xFF) * factor);
        return a | ((long) r << 48) | ((long) g << 40) | ((long) b << 32);
    }
}
