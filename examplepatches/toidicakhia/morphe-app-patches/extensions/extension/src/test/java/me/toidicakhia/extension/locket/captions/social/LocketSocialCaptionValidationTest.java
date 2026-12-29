/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.captions.social;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class LocketSocialCaptionValidationTest {
    @Test void acceptsGoogleAndOtherWebMapUrlsWithoutFetching() {
        for (String url : new String[] {"https://maps.google.com/?q=River+Park",
                "https://www.google.com/maps/@10.8,106.6,15z",
                "https://osm.org/?mlat=10&mlon=106#map=15/10/106",
                "geo:0,0?q=River%20Park"}) {
            assertTrue(MapLocationCaption.create(spec(url, "", "", "label")) != null, url);
        }
        assertNull(MapLocationCaption.create(spec("javascript:alert(1)", "", "", "")));
        assertNull(MapLocationCaption.create(spec("https://user:secret@maps.google.com", "", "", "")));
        assertNull(MapLocationCaption.create(spec("not a map URL", "", "", "")));
    }

    @Test void signedCoordinateBoundsAreInclusiveAndNormalized() {
        for (String lat : new String[] {"-90", "+90", "0", ".5", "20.910111"}) {
            assertTrue(MapLocationCaption.create(spec("", lat, "-0", "label")) != null, lat);
        }
        for (String lon : new String[] {"-180", "+180", "0", ".5", "106.660172"}) {
            assertTrue(MapLocationCaption.create(spec("", "0", lon, "label")) != null, lon);
        }
        assertEquals("Edge • -90, 180\nhttps://www.google.com/maps/search/?api=1&query=-90%2C180",
                MapLocationCaption.create(spec("", "-90.0", "+180.000", "Edge")).text());
    }

    @Test
    void rejectsInvalidLatitudes() {
        for (String latitude : new String[] {"90.0001", "-90.1", "+91", "NaN", "Infinity", "1e2", "0x1", "abc", "", " "}) {
            assertNull(MapLocationCaption.create(spec("", latitude, "0", "label")), latitude);
        }
    }

    @Test
    void rejectsInvalidLongitudes() {
        for (String longitude : new String[] {"180.0001", "-180.1", "+181", "NaN", "Infinity", "1e2", "0x1", "abc", "", " "}) {
            assertNull(MapLocationCaption.create(spec("", "0", longitude, "label")), longitude);
        }
    }

    @Test void coordinatesRequireBothOrdinatesButOptionalUrlAndLabelDoNotInvertGrammar() {
        assertNull(MapLocationCaption.create(spec(null, "10", null, "a place")));
        assertNull(MapLocationCaption.create(spec(null, null, "106", "a place")));
        assertNull(MapLocationCaption.create(spec("", "", "", "")));
        assertEquals("Open map\nhttps://maps.google.com/?q=River+Park",
                MapLocationCaption.create(spec("https://maps.google.com/?q=River+Park", "", "", "")).text());
    }

    @Test void instagramMatchesThirtyCharactersAndNeverImportsRemoteMetadata() {
        assertEquals("Instagram\n@river_park", InstagramCaption.create(
                new InstagramCaption.Spec("@river_park", "")).text());
        assertTrue(InstagramCaption.create(new InstagramCaption.Spec("a".repeat(30), null)) != null);
        assertEquals(30, "a".repeat(30).length());
        assertTrue(InstagramCaption.create(new InstagramCaption.Spec("a", "12345678901234567890")) != null);
        assertTrue(InstagramCaption.create(new InstagramCaption.Spec("user", "opaque-id:123")) != null);
        assertNull(InstagramCaption.create(new InstagramCaption.Spec("a".repeat(31), "")));
        assertNull(InstagramCaption.create(new InstagramCaption.Spec("", "")));
        assertNull(InstagramCaption.create(new InstagramCaption.Spec(null, "")));
        assertNull(InstagramCaption.create(new InstagramCaption.Spec(".river", "")));
        assertNull(InstagramCaption.create(new InstagramCaption.Spec("river.", "")));
        assertNull(InstagramCaption.create(new InstagramCaption.Spec("river..park", "")));
        assertNull(InstagramCaption.create(new InstagramCaption.Spec("river park", "")));
        assertNull(InstagramCaption.create(new InstagramCaption.Spec(" river\npark ", "")));
        assertTrue(InstagramCaption.create(new InstagramCaption.Spec("river", "a".repeat(128))) != null);
        assertNull(InstagramCaption.create(new InstagramCaption.Spec("river", "a".repeat(129))));
        assertNull(InstagramCaption.create(new InstagramCaption.Spec("river", "bad/id")));
    }

    private static MapLocationCaption.Spec spec(String url, String lat, String lon, String label) {
        return new MapLocationCaption.Spec(url, lat, lon, label);
    }
}
