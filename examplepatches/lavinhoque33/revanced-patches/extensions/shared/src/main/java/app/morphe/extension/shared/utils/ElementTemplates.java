/*
 * Copyright (C) 2026 lavinhoque33
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-01.
 *
 * Ported from Morphe. See NOTICE for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.extension.shared.utils;

import java.util.regex.Pattern;

/**
 * Names of the templates of the Elements components, such as the "lockup.eml-fe|8c3f407b04ae7a1f|CellType|"
 * of the Litho paths and the uris of the elements.
 * <p>
 * A name is the name of the root, an extension, a variant that starts with "-" such as "-fe" or "-js-fe",
 * and the "|" before the hash. The extension is ".eml", or ".e" in a newer A/B test.
 * <p>
 * A template is written as the name of the root and ".e", such as "lockup.e", which both extensions have.
 * What follows ".e" is never taken as the name of the template: only ".eml" and the variant can follow it,
 * so "lockup.e" is not "lockup.eml_x" or "lockup.element".
 */
public final class ElementTemplates {

    /**
     * Start of the extension of the template names, which both ".eml" and ".e" have.
     */
    public static final String EXTENSION = ".e";

    private static final String LONG_EXTENSION_END = "ml";
    private static final char HASH_SEPARATOR = '|';
    private static final char VARIANT_SEPARATOR = '-';

    /**
     * The hash of the uri of a template, with the "|" before it, which can have another "|" after it.
     */
    private static final Pattern URI_HASH_PATTERN = Pattern.compile("\\|[0-9a-f]+\\|?");

    private ElementTemplates() {
    }

    /**
     * @param template The template, such as "lockup.e".
     * @return The index after the extension of the template at the start index, where the text ends or the "|" of
     *         the hash or a variant follows, or -1 if the text has no such template there. For example,
     *         "lockup.eml-fe|" and "lockup.e-w|" are templates of "lockup.e", and "lockup.eml_x|" and
     *         "video_lockup.eml|" are not.
     */
    public static int endOfExtension(CharSequence text, int start, String template) {
        if (!startsWith(text, start, template)) {
            return -1;
        }

        int index = start + template.length();
        if (startsWith(text, index, LONG_EXTENSION_END)) {
            index += LONG_EXTENSION_END.length();
        }
        if (index >= text.length()) {
            return index;
        }

        final char next = text.charAt(index);
        return next == HASH_SEPARATOR || next == VARIANT_SEPARATOR ? index : -1;
    }

    /**
     * @param template The template, such as "lockup.e".
     * @return The index of the "|" that ends the name of the template at the start index, such as the one of
     *         "lockup.eml-fe|hash" or "lockup.e-w|hash", or -1 if the text has no such template there.
     */
    public static int endOfName(CharSequence text, int start, String template) {
        int index = endOfExtension(text, start, template);
        if (index < 0) {
            return -1;
        }

        for (final int length = text.length(); index < length; index++) {
            final char character = text.charAt(index);
            if (character == HASH_SEPARATOR) {
                return index;
            }
            if (character != VARIANT_SEPARATOR && !isVariantCharacter(character)) {
                return -1;
            }
        }
        return -1;
    }

    /**
     * @param template The template, such as "lockup.e".
     * @return If the text starts with the template and its extension, which a variant or the "|" of the hash
     *         follows, or which ends the text. Used for the identifiers and for the component names without a hash.
     */
    public static boolean startsWithTemplate(CharSequence text, String template) {
        return endOfExtension(text, 0, template) >= 0;
    }

    /**
     * @param template The template, such as "lockup.e".
     * @return If the text is the uri of the template, such as "lockup.eml-fe|8c3f407b04ae7a1f",
     *         which can end with a "|" after the hash.
     */
    public static boolean isTemplateUri(String text, String template) {
        final int hashStart = endOfName(text, 0, template);
        return hashStart >= 0 && URI_HASH_PATTERN.matcher(text).region(hashStart, text.length()).matches();
    }

    /**
     * @param path A path of Litho components, such as "lockup.eml-fe|hash|CellType|button.eml-fe|hash|".
     * @param template The template, such as "button.e".
     * @return The index of the first component of the path that is the template, which is the whole name of the
     *         component, or -1 if no component is.
     */
    public static int indexOfTemplate(CharSequence path, String template) {
        int index = 0;
        while (index >= 0 && index < path.length()) {
            if (endOfName(path, index, template) >= 0) {
                return index;
            }
            // Components follow the "|" of the hash and the "|" of each of their types.
            index = indexOf(path, HASH_SEPARATOR, index);
            if (index >= 0) {
                index++;
            }
        }
        return -1;
    }

    /**
     * @return The index of the extension of the first template name in the text, such as "lockup.eml-fe|hash"
     *         or "lockup.e-w|hash", at or after the start index, or -1 if the text has no template name.
     *         Used for the texts of an element, which can have the name of its template among other texts.
     */
    public static int indexOfExtension(String text, int start) {
        for (int index = text.indexOf(EXTENSION, start); index >= 0; index = text.indexOf(EXTENSION, index + 1)) {
            final int afterExtension = index + EXTENSION.length();
            if (text.startsWith(LONG_EXTENSION_END, afterExtension)) {
                return index;
            }

            // The extension ".e" has the variant of the name after it, such as "-w", or has the "|" right after it.
            int end = afterExtension;
            while (end < text.length() && (text.charAt(end) == VARIANT_SEPARATOR
                    || (end > afterExtension && isVariantCharacter(text.charAt(end))))) {
                end++;
            }
            if (end < text.length() && text.charAt(end) == HASH_SEPARATOR) {
                return index;
            }
        }
        return -1;
    }

    /**
     * @return If the text has the name of a template, such as the identifier of an element.
     */
    public static boolean hasTemplate(String text) {
        return indexOfExtension(text, 0) >= 0;
    }

    private static boolean isVariantCharacter(char character) {
        return Character.isLetterOrDigit(character) || character == '_';
    }

    private static boolean startsWith(CharSequence text, int start, String prefix) {
        final int length = prefix.length();
        if (start < 0 || start + length > text.length()) {
            return false;
        }
        for (int i = 0; i < length; i++) {
            if (text.charAt(start + i) != prefix.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    private static int indexOf(CharSequence text, char character, int start) {
        for (int i = start, length = text.length(); i < length; i++) {
            if (text.charAt(i) == character) {
                return i;
            }
        }
        return -1;
    }
}
