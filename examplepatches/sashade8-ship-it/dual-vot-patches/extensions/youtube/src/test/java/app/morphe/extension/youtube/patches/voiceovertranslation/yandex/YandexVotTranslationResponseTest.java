/*
 * Copyright (C) 2026 Dual VoT contributors
 *
 * Licensed under the GNU General Public License v3.0.
 */

package app.morphe.extension.youtube.patches.voiceovertranslation.yandex;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class YandexVotTranslationResponseTest {
    @Test
    public void missingStatusIsDistinctFromExplicitFailure() {
        // Protobuf field 5 (remainingTime), with no field 4 (status).
        var incomplete = YandexVotProtobuf.decodeTranslationResponse(new byte[] {0x28, 15});
        assertEquals(YandexVotProtobuf.STATUS_MISSING, incomplete.status);
        assertEquals(15, incomplete.remainingTime);

        var rejected = YandexVotProtobuf.decodeTranslationResponse(new byte[] {0x20, 0});
        assertEquals(0, rejected.status);

        var audioRequested = YandexVotProtobuf.decodeTranslationResponse(new byte[] {0x20, 6});
        assertEquals(6, audioRequested.status);
    }
}
