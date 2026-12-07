/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.music.patches;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MusicGlassTranslationShiftTest {
    @Test
    public void shiftAddsToTheTranslationOfTheApp() {
        MusicGlassTranslationShift shift = new MusicGlassTranslationShift();

        assertEquals(30f, shift.shift(12f, 18f), 0f);
    }

    @Test
    public void repeatedShiftsOfTheSameViewDoNotAccumulate() {
        MusicGlassTranslationShift shift = new MusicGlassTranslationShift();

        float translation = shift.shift(0f, 10f);
        translation = shift.shift(translation, 10f);
        translation = shift.shift(translation, 10f);

        assertEquals(10f, translation, 0f);
        assertEquals(10f, shift.getShift(translation), 0f);
    }

    @Test
    public void changingTheOffsetMovesFromTheSameBase() {
        MusicGlassTranslationShift shift = new MusicGlassTranslationShift();

        float translation = shift.shift(4f, 10f);
        translation = shift.shift(translation, 6f);

        assertEquals(10f, translation, 0f);
        assertEquals(6f, shift.getShift(translation), 0f);
    }

    @Test
    public void restoreReturnsTheTranslationOfTheAppExactly() {
        MusicGlassTranslationShift shift = new MusicGlassTranslationShift();

        float translation = shift.shift(0.1f, 9.7f);

        assertEquals(0.1f, shift.restore(translation), 0f);
        assertEquals(0f, shift.getShift(0.1f), 0f);
    }

    @Test
    public void restoreWithoutShiftKeepsTheTranslation() {
        assertEquals(7f, new MusicGlassTranslationShift().restore(7f), 0f);
    }

    @Test
    public void restoreTwiceDoesNotMoveTheViewAgain() {
        MusicGlassTranslationShift shift = new MusicGlassTranslationShift();

        final float restored = shift.restore(shift.shift(3f, 8f));

        assertEquals(restored, shift.restore(restored), 0f);
    }

    @Test
    public void shiftIsMadeAgainWhenTheAppSetsTheTranslationItself() {
        MusicGlassTranslationShift shift = new MusicGlassTranslationShift();
        shift.shift(0f, 10f);

        // The app resets the translation to its own value while the player moves.
        assertEquals(0f, shift.getShift(0f), 0f);
        assertEquals(10f, shift.shift(0f, 10f), 0f);

        // And to a value it animates to.
        assertEquals(25f, shift.shift(15f, 10f), 0f);
    }

    @Test
    public void restoreNeverTakesAwayWhatTheAppSetSinceTheShift() {
        MusicGlassTranslationShift shift = new MusicGlassTranslationShift();
        shift.shift(0f, 10f);

        assertEquals(42f, shift.restore(42f), 0f);
    }

    @Test
    public void viewsOfTheSameFrameAreTrackedIndependently() {
        MusicGlassTranslationShift miniplayer = new MusicGlassTranslationShift();
        MusicGlassTranslationShift artwork = new MusicGlassTranslationShift();

        final float moved = miniplayer.shift(0f, 10f);
        final float artworkMoved = artwork.shift(-5f, 10f);

        assertEquals(10f, moved, 0f);
        assertEquals(5f, artworkMoved, 0f);
        assertEquals(0f, miniplayer.restore(moved), 0f);
        assertEquals(-5f, artwork.restore(artworkMoved), 0f);
    }
}
