/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.util.Log;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

import app.fakh.extension.shared.Features;

/**
 * Shapes the back stack the deep-link router builds for a repository link: keeps the repository itself underneath a
 * sub-screen, and opens a pull request instead of one of its reviews.
 */
@SuppressWarnings("unused")
public final class RepositoryBackStack {
    private static final String TAG = "FakhRepoBackStack";
    private static final String REPO_ROUTE = "com.github.android.repository.navigation.DefaultRepositoryDetailRoute";
    private static final String REVIEW_ROUTE = "com.github.android.navigation.PullRequestReviewRoute";

    private static Class<?> repoRouteClass;
    private static Constructor<?> repoRouteCtor;
    private static boolean lookupDone;

    private RepositoryBackStack() {
    }

    /**
     * Prepends a {@code DefaultRepositoryDetailRoute} to a repository deep-link route list when one is not already at
     * the base of the list, so pressing Back returns to the repository instead of Home.
     *
     * @param owner  Repository owner login, or null for non-repository links.
     * @param repo   Repository name, or null for non-repository links.
     * @param routes The route list built by the deep-link router.
     * @return The original list, or a new list with the repository route prepended.
     */
    public static List<?> prepend(String owner, String repo, List<?> routes) {
        if (!Features.on("fakh_return_to_repository")
                || owner == null || owner.isEmpty()
                || repo == null || repo.isEmpty()
                || routes == null || routes.isEmpty()) {
            return routes;
        }
        try {
            if (!resolve()) return routes;
            if (repoRouteClass.isInstance(routes.get(0))) return routes;
            Object repoRoute = repoRouteCtor.newInstance(repo, owner, null, null, null);
            ArrayList<Object> combined = new ArrayList<>(routes.size() + 1);
            combined.add(repoRoute);
            combined.addAll(routes);
            return combined;
        } catch (Throwable t) {
            Log.w(TAG, "Failed to prepend repository route", t);
            return routes;
        }
    }

    /**
     * Drops the review screen from a pull request review link. The router stacks the review on top of its pull
     * request, so a review notification such as "approved these changes" opens only that review; without it the
     * pull request opens.
     *
     * @param routes The route list built by the deep-link router.
     * @return The original list, or a new list without the review route.
     */
    public static List<?> dropReview(List<?> routes) {
        if (!Features.on("fakh_open_pull_request_from_review") || routes == null || routes.size() < 2) return routes;
        ArrayList<Object> kept = new ArrayList<>(routes.size());
        for (Object route : routes) {
            if (route == null || !REVIEW_ROUTE.equals(route.getClass().getName())) kept.add(route);
        }
        return kept.size() == routes.size() || kept.isEmpty() ? routes : kept;
    }

    private static boolean resolve() {
        if (lookupDone) return repoRouteCtor != null;
        lookupDone = true;
        try {
            Class<?> cls = Class.forName(REPO_ROUTE);
            for (Constructor<?> ctor : cls.getDeclaredConstructors()) {
                Class<?>[] params = ctor.getParameterTypes();
                if (params.length == 5
                        && params[0] == String.class
                        && params[1] == String.class
                        && params[2] == String.class
                        && params[3] == String.class) {
                    ctor.setAccessible(true);
                    repoRouteClass = cls;
                    repoRouteCtor = ctor;
                    return true;
                }
            }
            Log.w(TAG, "DefaultRepositoryDetailRoute constructor not found");
        } catch (Throwable t) {
            Log.w(TAG, "DefaultRepositoryDetailRoute lookup failed", t);
        }
        return false;
    }
}
