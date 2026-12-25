// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.ultra;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * How Sync credits Google under a translation: with a {@code translate} link, which it draws as a badge from its
 * server. Translations stored before the patch keep the link, and any comment can hold one, so the badges go as well.
 */
public final class TranslationCredit {
    private TranslationCredit() {}

    private static final String BADGE_SERVER = "https://todo.syncforreddit.com/";
    public static final List<String> BADGES = Collections.unmodifiableList(
            Arrays.asList(BADGE_SERVER + "translate_white.png", BADGE_SERVER + "translate_grey.png"));

    public static final String LINK = "[Translated by Google](translate)";
    public static final String TEXT = "Translated by Google";
}
