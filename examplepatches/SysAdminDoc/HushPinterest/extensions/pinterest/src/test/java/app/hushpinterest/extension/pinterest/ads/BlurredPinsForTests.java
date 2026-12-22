/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import android.graphics.Canvas;
import android.view.View;

import org.robolectric.RuntimeEnvironment;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.hushpinterest.extension.pinterest.settings.Settings;

/** Reaches the blurred pins' package-level parts from other packages' tests. */
public final class BlurredPinsForTests {
    private BlurredPinsForTests() {}

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Json {
        String value();

        String[] alternate() default {};
    }

    /** A pin with an ID, which a blurred cell is told apart by, Pinterest's AI label and who saved it. */
    static final class Pin {
        @Json("id") String id;
        @Json("grid_title") String gridTitle = "";
        @Json("ai_disclosures") List<Integer> aiDisclosures;
        @Json("pinner") User pinner;

        Pin(String id, boolean labeled) {
            this.id = id;
            this.aiDisclosures = labeled ? Collections.singletonList(1) : null;
        }
    }

    /** Someone who saves pins. */
    static final class User {
        @Json("id") String id;
        @Json("username") String username;

        User(String id, String username) {
            this.id = id;
            this.username = username;
        }
    }

    /** Forgets every mark and every pin shown. */
    public static void clear() {
        BlurredPins.clearForTests();
    }

    /**
     * Whether a page with an AI-labeled pin keeps it in place with its grid cell blurred, so a tap
     * shows it rather than opening it. Blur AI pins only acts on what Hide AI-labeled pins takes out,
     * so that switch is turned on for the run.
     */
    public static boolean blursAiPin() {
        boolean hide = Settings.HIDE_AI_PINS.savedValue();
        if (!hide) Settings.HIDE_AI_PINS.save(true);
        try {
            return blursOnTap(new Pin("4848", true));
        } finally {
            if (!hide) Settings.HIDE_AI_PINS.save(false);
        }
    }

    /**
     * The same for a pin a muted word takes out. Blur muted pins only acts on what the muted words
     * take out, so a word is muted for the run.
     */
    public static boolean blursMutedPin() {
        String muted = Settings.MUTED_WORDS.savedValue();
        Settings.MUTED_WORDS.save("cake");
        try {
            Pin cake = new Pin("5050", false);
            cake.gridTitle = "Wedding Cake Ideas";
            return blursOnTap(cake);
        } finally {
            Settings.MUTED_WORDS.save(muted);
        }
    }

    /**
     * The same for a pin saved by someone you've blocked. Blur blocked people's pins only acts on what
     * Hide pins from people you've blocked takes out, so that switch is on and the block noted for the run.
     */
    public static boolean blursBlockedPin() {
        boolean hide = Settings.HIDE_BLOCKED_PEOPLE.savedValue();
        if (!hide) Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.clearForTests();
        try {
            User blocked = new User("7070", "probe_blurred");
            BlockedPeople.changed(blocked, blocked.id, 1);
            Pin theirs = new Pin("7071", false);
            theirs.pinner = blocked;
            return blursOnTap(theirs);
        } finally {
            BlockedPeople.clearForTests();
            if (!hide) Settings.HIDE_BLOCKED_PEOPLE.save(false);
        }
    }

    /** Filters a page of [pin] and a plain one, then taps a cell showing [pin]: true when the tap showed it. */
    private static boolean blursOnTap(Pin pin) {
        BlurredPins.clearForTests();
        try {
            FeedFilter.filter(new ArrayList<>(Arrays.asList(pin, new Pin("4949", false))));
            View cell = new View(RuntimeEnvironment.getApplication());
            BlurredPins.hostForTests = new BlurredPins.Host() {
                @Override public Object pinOf(Object asked) {
                    return asked == cell ? pin : null;
                }

                @Override public void drawCell(Object asked, Canvas canvas) {}
            };
            return BlurredPins.click(cell);
        } finally {
            BlurredPins.clearForTests();
        }
    }
}
