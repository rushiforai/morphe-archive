/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.content.Context;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.I18n;

/**
 * Makes Enter in the global search open the category the user picked, such as Repositories, instead of Code. The patch
 * calls {@link #install} when the search screen is built, and fills the {@code open*} methods with calls to the
 * screen's own category buttons.
 */
@SuppressWarnings("unused")
public final class SearchDefault {
    static final String KEY = "fakh_search_default";
    static final String DEFAULT = "default";
    static final String CODE = "code";
    static final String REPOSITORIES = "repositories";
    static final String ISSUES = "issues";
    static final String PULLS = "pulls";
    static final String PEOPLE = "people";
    static final String ORGANIZATIONS = "organizations";
    static final String[] CATEGORIES = {DEFAULT, CODE, REPOSITORIES, ISSUES, PULLS, PEOPLE, ORGANIZATIONS};

    private SearchDefault() {
    }

    /** The chosen category, {@code "default"} (what the app does) unless the user picked another. */
    static String category() {
        String saved = Features.text(KEY, DEFAULT);
        for (String category : CATEGORIES) if (category.equals(saved)) return saved;
        return DEFAULT;
    }

    /** The label of a category in the sheet and under the row. */
    static String choice(String category) {
        if (DEFAULT.equals(category)) return I18n.tr("All");
        if (REPOSITORIES.equals(category)) return I18n.tr("Repositories");
        if (ISSUES.equals(category)) return I18n.tr("Issues");
        if (PULLS.equals(category)) return I18n.tr("Pull requests");
        if (PEOPLE.equals(category)) return I18n.tr("People");
        if (ORGANIZATIONS.equals(category)) return I18n.tr("Organizations");
        return I18n.tr("Code");
    }

    /**
     * Injected at the end of GlobalSearchFragment.onViewCreated. Takes over Enter on the keyboard, which the app
     * answers with Code, and opens the chosen category instead.
     *
     * @param searchView the search field of the screen, null while the screen has none
     * @param fragment   the search screen
     */
    public static void install(View searchView, Object fragment) {
        try {
            if (searchView == null || !Features.has(KEY) || DEFAULT.equals(category())) return;
            Context context = searchView.getContext();
            int id = context.getResources().getIdentifier("search_src_text", "id", context.getPackageName());
            View input = id == 0 ? null : searchView.findViewById(id);
            if (!(input instanceof TextView)) return;
            ((TextView) input).setOnEditorActionListener((view, action, event) -> {
                try {
                    // A key event that is not Enter, such as its release, is left alone.
                    if (event != null && event.getAction() != android.view.KeyEvent.ACTION_DOWN) return true;
                    if (view.getText().toString().trim().isEmpty()) return true;
                    open(fragment, category());
                    InputMethodManager keyboard = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (keyboard != null) keyboard.hideSoftInputFromWindow(view.getWindowToken(), 0);
                    return true;
                } catch (RuntimeException error) {
                    Log.w("FakhPatches", "Search default", error);
                    return false;
                }
            });
        } catch (RuntimeException error) {
            Log.w("FakhPatches", "Search default", error);
        }
    }

    /** Opens the results of [category] for the text in the search field. */
    private static void open(Object fragment, String category) {
        if (REPOSITORIES.equals(category)) openRepositories(fragment);
        else if (ISSUES.equals(category)) openIssues(fragment);
        else if (PULLS.equals(category)) openPulls(fragment);
        else if (PEOPLE.equals(category)) openPeople(fragment);
        else if (ORGANIZATIONS.equals(category)) openOrganizations(fragment);
        else openCode(fragment);
    }

    /** Filled by the patch with the call of the screen's Code button. */
    static void openCode(Object fragment) {
    }

    /** Filled by the patch with the call of the screen's Repositories button. */
    static void openRepositories(Object fragment) {
    }

    /** Filled by the patch with the call of the screen's Issues button. */
    static void openIssues(Object fragment) {
    }

    /** Filled by the patch with the call of the screen's Pull Requests button. */
    static void openPulls(Object fragment) {
    }

    /** Filled by the patch with the call of the screen's People button. */
    static void openPeople(Object fragment) {
    }

    /** Filled by the patch with the call of the screen's Organizations button. */
    static void openOrganizations(Object fragment) {
    }
}
