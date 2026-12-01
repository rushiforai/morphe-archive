package app.syncit.extension;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Keeps the spans Sync builds for a post body when it draws a feed preview.
 *
 * <p>Sync parses the body into styled text and then, for a preview, drops every span it built
 * and keeps the bare characters. A link is left as ordinary words: drawn in the colour of the
 * text around it, and doing nothing when tapped, because the span that would have answered is
 * gone.
 *
 * <p>Only the link spans are put back. The other spans are left dropped on purpose: the app
 * scales a link's text by 1.25 when its "large link sources" setting is on, and restoring the
 * size spans alongside the links would draw them larger than the text size the user chose.
 *
 * <p>Based on the approach of Patcheddit and Sync Up (GPL-3.0), adapted for this patch bundle.
 *
 * @noinspection unused
 */
public final class KeepPreviewLinksPatch {
    /** The list of spans a builder is holding, and the span each entry stands for. */
    private static volatile Field spans;
    private static volatile Field span;

    /** What each builder had before its spans were dropped, between save and restore. */
    private static final Map<oc.c, List<Object>> saved =
            Collections.synchronizedMap(new WeakHashMap<oc.c, List<Object>>());

    private KeepPreviewLinksPatch() {}

    /**
     * Called before Sync drops the spans, to remember the ones worth keeping.
     *
     * <p>The dropping itself is left in place, so another patch that replaces that call still
     * finds it and can apply. What survives is put back by {@link #restore(oc.c)}.
     */
    public static void save(oc.c builder) {
        if (builder == null) {
            return;
        }

        try {
            saved.put(builder, worthKeeping(builder));
        } catch (Throwable ignored) {
            // If the spans cannot be told apart, fall back to Sync's own behaviour.
            saved.remove(builder);
        }
    }

    /** Called after Sync dropped the spans, to put the remembered links back. */
    public static void restore(oc.c builder) {
        if (builder == null) {
            return;
        }

        List<Object> kept = saved.remove(builder);
        if (kept == null || kept.isEmpty()) {
            return;
        }

        try {
            held(builder).addAll(kept);
        } catch (Throwable ignored) {
            // A preview without links is better than a post that does not draw.
        }
    }

    /** The links standing over the text, and nothing else. */
    private static List<Object> worthKeeping(oc.c builder) throws Exception {
        List<Object> kept = new ArrayList<>();
        for (Object entry : held(builder)) {
            if (spanOf(entry) instanceof mb.d) {
                kept.add(entry);
            }
        }
        return kept;
    }

    @SuppressWarnings("unchecked")
    private static Collection<Object> held(oc.c builder) throws Exception {
        Field field = spans;
        if (field == null) {
            field = onlyOfType(builder.getClass(), Collection.class);
            field.setAccessible(true);
            spans = field;
        }
        return (Collection<Object>) field.get(builder);
    }

    private static Object spanOf(Object entry) throws Exception {
        Field field = span;
        if (field == null || field.getDeclaringClass() != entry.getClass()) {
            field = onlyOfType(entry.getClass(), Object.class);
            field.setAccessible(true);
            span = field;
        }
        return field.get(entry);
    }

    /**
     * The one field of the given kind. Named fields are not an option here: these classes are
     * obfuscated, and their names change with every build of the app.
     */
    private static Field onlyOfType(Class<?> owner, Class<?> kind) throws NoSuchFieldException {
        for (Field field : owner.getDeclaredFields()) {
            boolean matches = kind == Object.class
                    ? field.getType() == Object.class
                    : kind.isAssignableFrom(field.getType());
            if (matches) {
                return field;
            }
        }
        throw new NoSuchFieldException("No " + kind.getSimpleName() + " on " + owner.getName());
    }
}
