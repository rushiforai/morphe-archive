/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.fakh.extension.shared.AppRuntime;
import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.I18n;

/**
 * Profile enhancements: showing a "Follows you" row when a user follows the signed-in account, and opening a user's
 * location in Maps when tapped.
 */
@SuppressWarnings("unused")
public final class ProfileExtras {
    private static final String TAG = "FakhProfile";

    // The login in the toString of a profile header item.
    private static final Pattern LOGIN = Pattern.compile(", login=([^,]*),");

    // The login of the profile the contributions row was last drawn for.
    private static String contributionsLogin;

    // Whether the profile drawn last is a user's with the graph on, which the card after the header asks.
    private static boolean contributionsActive;

    private ProfileExtras() {
    }

    /** Whether the given {@code UserOrOrganization} model represents another user who follows the signed-in account. */
    public static boolean isFollowingViewer(Object user) {
        if (user == null) return false;
        String text = String.valueOf(user);
        return text.contains(", isFollowingViewer=true, isViewer=false,")
                && text.contains(", isOrganization=false,");
    }

    /** Whether to show the "Follows you" indicator on user profiles. */
    public static boolean followsYouEnabled() {
        return Features.on("fakh_follows_you");
    }

    /** Localized label for the "Follows you" row. */
    public static String followsYouText() {
        return I18n.tr("Follows you");
    }

    /** Drawable resource id for the "Follows you" icon. */
    @SuppressWarnings("DiscouragedApi")
    public static int followsYouIcon() {
        Application app = AppRuntime.application();
        return app.getResources().getIdentifier("ic_people_16", "drawable", app.getPackageName());
    }

    /**
     * Whether a profile gets the join date, which only users have. Remembers whose profile it is and whether the
     * graph is on for it.
     *
     * @param header The profile header item.
     * @return True while the join date switch is on and the profile is a user's.
     */
    public static boolean contributionsFor(Object header) {
        contributionsActive = false;
        String text = String.valueOf(header);
        Matcher login = LOGIN.matcher(text);
        if (!login.find() || !text.contains(", isOrganization=false,")) return false;
        contributionsLogin = login.group(1);
        contributionsActive = Features.on("fakh_contributions");
        return Features.on("fakh_join_date");
    }

    /** Whether the card of the graph is drawn after the header of the profile. */
    public static boolean contributionsActive() {
        return contributionsActive;
    }

    /**
     * The contribution graph's view, which the app's factory callbacks ask for, once with a context and then with the
     * view itself.
     *
     * @param argument The context, or the view the app hands back to its update and release callbacks.
     * @return The graph for a context, null otherwise.
     */
    public static Object contributionsView(Object argument) {
        return argument instanceof Context ? ContributionGraph.inline((Context) argument, contributionsLogin, false) : null;
    }

    /** The card of the contribution graph, asked for as {@link #contributionsView} is. */
    public static Object contributionsCardView(Object argument) {
        return argument instanceof Context ? ContributionGraph.inline((Context) argument, contributionsLogin, true) : null;
    }

    /** Whether tapping a user's location on their profile opens Maps. */
    public static boolean linkifyLocationEnabled() {
        return Features.on("fakh_linkify_location");
    }

    /**
     * Opens the given location string in Google Maps (or the user's maps/browser handler).
     *
     * @param location The location text from the user's profile.
     */
    public static void openLocation(String location) {
        if (location == null || location.trim().isEmpty()) return;
        Application app = AppRuntime.application();
        if (app == null) return;
        Uri uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(location.trim()));
        Intent intent = new Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            app.startActivity(intent);
        } catch (ActivityNotFoundException error) {
            Log.w(TAG, "Location link", error);
        }
    }
}
