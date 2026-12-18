package app.morphe.extension.fdroid;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Converte o ColorScheme escuro do F-Droid 2.0.3 (Material 3) em um esquema AMOLED.
 *
 * Java puro, sem dependência de Android, para poder ser testado na JVM.
 *
 * Por que reflexão: no material3 embutido no app o ColorScheme é imutável (48 campos
 * {@code public final long}, sem setters nem copy utilizável pelo Java). O único jeito de gerar
 * uma variante é chamar o construtor público de 48 longs. A extensão não pode referenciar a
 * classe direto (ela não existe no classpath de compilação e não pode ser empacotada), e o
 * `copy` do Kotlin tem nome mangled com hífen, que o Java não consegue escrever.
 *
 * Tudo falha de forma segura: qualquer problema devolve o esquema original (o tema vira o
 * "Dark" normal, nunca uma tela quebrada) e a falha fica registrada em {@link #failure()}.
 */
final class AmoledColors {

    static final String COLOR_SCHEME_CLASS = "androidx.compose.material3.ColorScheme";

    /**
     * Campos do ColorScheme na ORDEM EXATA dos parâmetros do construtor
     * {@code <init>(J x 48)} (conferido no smali do F-Droid 2.0.3, ColorScheme.smali: a sequência
     * de iput-wide é a ordem dos parâmetros; repare que surfaceDim vem ANTES de surfaceContainer,
     * diferente da ordem de darkColorScheme()).
     */
    static final String[] FIELDS = {
        "primary", "onPrimary", "primaryContainer", "onPrimaryContainer", "inversePrimary",
        "secondary", "onSecondary", "secondaryContainer", "onSecondaryContainer",
        "tertiary", "onTertiary", "tertiaryContainer", "onTertiaryContainer",
        "background", "onBackground", "surface", "onSurface", "surfaceVariant", "onSurfaceVariant",
        "surfaceTint", "inverseSurface", "inverseOnSurface",
        "error", "onError", "errorContainer", "onErrorContainer",
        "outline", "outlineVariant", "scrim",
        "surfaceBright", "surfaceDim", "surfaceContainer", "surfaceContainerHigh",
        "surfaceContainerHighest", "surfaceContainerLow", "surfaceContainerLowest",
        "primaryFixed", "primaryFixedDim", "onPrimaryFixed", "onPrimaryFixedVariant",
        "secondaryFixed", "secondaryFixedDim", "onSecondaryFixed", "onSecondaryFixedVariant",
        "tertiaryFixed", "tertiaryFixedDim", "onTertiaryFixed", "onTertiaryFixedVariant",
    };

    /** Color.Black em Compose: ARGB de 8 bits nos 32 bits altos, espaço de cor sRGB (0) nos baixos. */
    static final long BLACK = 0xFF000000L << 32;

    /** Fundos que viram preto absoluto (pixel desligado em tela AMOLED). */
    private static final String[] PURE_BLACK = {
        "background", "surface", "surfaceDim", "surfaceContainerLowest",
    };

    /**
     * Contêineres escurecidos em direção ao preto, mantendo a matiz do esquema (no estático e
     * no Material You). Fator crescente para as camadas continuarem distinguíveis:
     * cartões, barras, diálogos e bottom sheets não podem sumir no fundo preto.
     */
    private static final String[] DIM_NAMES = {
        "surfaceContainerLow", "surfaceContainer", "surfaceContainerHigh",
        "surfaceContainerHighest", "surfaceBright",
    };
    private static final float[] DIM_FACTORS = {0.50f, 0.60f, 0.70f, 0.80f, 0.90f};

    private static final Class<?>[] LONG_TYPES = new Class<?>[FIELDS.length];
    static {
        java.util.Arrays.fill(LONG_TYPES, long.class);
    }

    private static Object lastInput;
    private static Object lastOutput;
    private static volatile Throwable failure;

    private AmoledColors() {}

    /** Primeira falha de reflexão, ou null. Usado pela cola Android para logar uma vez. */
    static Throwable failure() {
        return failure;
    }

    /** Devolve a versão AMOLED de {@code scheme}, ou o próprio {@code scheme} se algo não bater. */
    static synchronized Object toBlack(Object scheme) {
        if (scheme == null || failure != null) return scheme;
        if (scheme == lastInput) return lastOutput;
        try {
            Class<?> type = scheme.getClass();
            if (!COLOR_SCHEME_CLASS.equals(type.getName())) return scheme;

            long[] colors = new long[FIELDS.length];
            for (int i = 0; i < FIELDS.length; i++) {
                Field field = type.getField(FIELDS[i]);
                if (field.getType() != long.class) {
                    throw new NoSuchFieldException(FIELDS[i] + " não é long");
                }
                colors[i] = field.getLong(scheme);
            }

            long[] black = blacken(colors);

            Object[] args = new Object[black.length];
            for (int i = 0; i < black.length; i++) args[i] = black[i];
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

    /** Parte pura: aplica as regras AMOLED sobre os 48 valores (ordem de {@link #FIELDS}). */
    static long[] blacken(long[] colors) {
        long[] out = colors.clone();
        for (String name : PURE_BLACK) out[indexOf(name)] = BLACK;
        for (int i = 0; i < DIM_NAMES.length; i++) {
            int index = indexOf(DIM_NAMES[i]);
            out[index] = scaleSrgb(out[index], DIM_FACTORS[i]);
        }
        return out;
    }

    /**
     * Multiplica R, G e B por {@code factor}. Só mexe em cores sRGB de 8 bits (id do espaço de
     * cor, nos 6 bits baixos, igual a 0); qualquer outro formato volta intacto.
     */
    static long scaleSrgb(long color, float factor) {
        if ((color & 0x3FL) != 0L) return color;
        int argb = (int) (color >>> 32);
        int a = (argb >>> 24) & 0xFF;
        int r = Math.round(((argb >>> 16) & 0xFF) * factor);
        int g = Math.round(((argb >>> 8) & 0xFF) * factor);
        int b = Math.round((argb & 0xFF) * factor);
        long packed = ((long) a << 24) | ((long) r << 16) | ((long) g << 8) | (long) b;
        return packed << 32;
    }

    private static int indexOf(String name) {
        for (int i = 0; i < FIELDS.length; i++) {
            if (FIELDS[i].equals(name)) return i;
        }
        throw new IllegalStateException("campo desconhecido: " + name);
    }
}
