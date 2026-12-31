package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class LocketSendWhooshTest {
    @AfterEach
    void clear() {
        LocketSendWhoosh.resetForTest();
    }

    @Test
    void onlyPublishedUploadPlaysOncePerId() {
        assertFalse(LocketSendWhoosh.shouldPlay("draft-1", "UPLOADING"));
        assertFalse(LocketSendWhoosh.shouldPlay("draft-1", "FAILED"));
        assertTrue(LocketSendWhoosh.shouldPlay("draft-1", "PUBLISHED"));
        assertFalse(LocketSendWhoosh.shouldPlay("draft-1", "PUBLISHED"));
        assertTrue(LocketSendWhoosh.shouldPlay("draft-2", "PUBLISHED"));
        assertFalse(LocketSendWhoosh.shouldPlay("", "PUBLISHED"));
    }

    @Test
    void synthesizedSoundIsShortAndFadesOut() {
        short[] pcm = LocketSendWhoosh.renderPcm();
        assertEquals(5733, pcm.length);
        assertEquals(0, pcm[0]);
        long first = 0;
        long last = 0;
        for (int i = 0; i < 500; i++) {
            first += Math.abs((int) pcm[i]);
            last += Math.abs((int) pcm[pcm.length - 500 + i]);
        }
        assertTrue(first > 0);
        assertTrue(last < first / 10);
    }
}
