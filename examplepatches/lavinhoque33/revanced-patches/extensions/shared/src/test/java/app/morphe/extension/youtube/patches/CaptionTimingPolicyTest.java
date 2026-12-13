package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CaptionTimingPolicyTest {
    @Test
    public void translatedTracksKeepTheTimingOfTheirSource() {
        for (String id : new String[]{".en", "t.en.ko"}) {
            assertEquals(0, CaptionTimingPolicy.effectiveOffset(-2000, CaptionTimingPolicy.automaticTrack(id), false));
        }
        for (String id : new String[]{"a.en", "ta.en.ko", null, ""}) {
            assertEquals(-2000, CaptionTimingPolicy.effectiveOffset(-2000, CaptionTimingPolicy.automaticTrack(id), false));
        }
    }

    @Test
    public void zeroOffsetKeepsEveryTime() {
        assertEquals(1234, CaptionTimingPolicy.shiftStart(1234, 0));
        assertEquals(5678, CaptionTimingPolicy.shiftEnd(5678, 0));
        assertEquals(4321, CaptionTimingPolicy.toSourceTime(4321, 0));
    }

    @Test
    public void positiveOffsetShowsCuesLaterAndNegativeEarlier() {
        assertEquals(11_500, CaptionTimingPolicy.shiftStart(11_000, 500));
        assertEquals(12_500, CaptionTimingPolicy.shiftEnd(12_000, 500));
        assertEquals(10_500, CaptionTimingPolicy.shiftStart(11_000, -500));
        assertEquals(11_500, CaptionTimingPolicy.shiftEnd(12_000, -500));
    }

    @Test
    public void offsetIsClampedToTheSettingRange() {
        assertEquals(CaptionTimingPolicy.MAX_OFFSET_MS, CaptionTimingPolicy.clampOffset(Integer.MAX_VALUE));
        assertEquals(CaptionTimingPolicy.MIN_OFFSET_MS, CaptionTimingPolicy.clampOffset(Integer.MIN_VALUE));
        assertEquals(300, CaptionTimingPolicy.clampOffset(300));

        // A corrupt stored value never moves cues more than the slider allows.
        assertEquals(12_000, CaptionTimingPolicy.shiftStart(10_000, 90_000));
        assertEquals(15_000, CaptionTimingPolicy.shiftStart(20_000, -90_000));
        assertEquals(20_000, CaptionTimingPolicy.toSourceTime(15_000, -90_000));
        assertEquals(8_000, CaptionTimingPolicy.toSourceTime(10_000, 90_000));
    }

    @Test
    public void cueNeverStartsBeforeTheVideoStart() {
        for (int offset = CaptionTimingPolicy.MIN_OFFSET_MS; offset <= CaptionTimingPolicy.MAX_OFFSET_MS;
             offset += CaptionTimingPolicy.OFFSET_STEP_MS) {
            for (long source : new long[]{0, 1, 300, 800, 2_000, 5_000}) {
                assertTrue(CaptionTimingPolicy.shiftStart(source, offset) >= 0);
                assertTrue(CaptionTimingPolicy.shiftEnd(source, offset) >= 0);
            }
        }
        assertEquals(0, CaptionTimingPolicy.shiftStart(0, -2000));
        assertEquals(0, CaptionTimingPolicy.toSourceTime(300, 1000));
    }

    @Test
    public void negativeOffsetNeverDropsTheFirstCues() {
        // A plain five-second advance would discard this entire cue.
        assertEquals(533, CaptionTimingPolicy.shiftStart(800, -5_000));
        assertEquals(1433, CaptionTimingPolicy.shiftEnd(2_150, -5_000));

        long[] boundaries = {0, 800, 2_150, 3_000, 4_400, 6_000, 8_300, 9_000, 12_000, 20_000};
        for (int offset = CaptionTimingPolicy.MIN_OFFSET_MS; offset < 0;
             offset += CaptionTimingPolicy.OFFSET_STEP_MS) {
            long previousEnd = 0;
            for (int i = 1; i < boundaries.length; i++) {
                long start = CaptionTimingPolicy.shiftStart(boundaries[i - 1], offset);
                long end = CaptionTimingPolicy.shiftEnd(boundaries[i], offset);

                // Cues stay in order without overlap, and keep at least two thirds of their length.
                assertEquals(previousEnd, start);
                assertTrue("cue " + i + " offset " + offset, end > start);
                long length = boundaries[i] - boundaries[i - 1];
                assertTrue("cue " + i + " offset " + offset, end - start >= length * 2 / 3 - 1);
                previousEnd = end;
            }
        }
    }

    @Test
    public void fullOffsetAppliesAfterTheEasedStart() {
        // 3 * |offset| after the video start the plain shift is reached, so later cues are exact.
        assertEquals(10_000, CaptionTimingPolicy.shiftStart(15_000, -5_000));
        assertEquals(15_000, CaptionTimingPolicy.toSourceTime(10_000, -5_000));
        assertEquals(15_000, CaptionTimingPolicy.shiftEnd(20_000, -5_000));
        assertEquals(6_000 - 2_000, CaptionTimingPolicy.shiftStart(6_000, -2_000));
        assertEquals(20_000 - 2_000, CaptionTimingPolicy.shiftStart(20_000, -2_000));
        assertEquals(1_500 - 500, CaptionTimingPolicy.shiftStart(1_500, -500));
        assertEquals(1_500 + 500, CaptionTimingPolicy.shiftStart(1_500, 500));
    }

    @Test
    public void openEndOfTheLastCueStaysOpen() {
        long open = CaptionTimingPolicy.OPEN_END_MS;
        assertEquals(open, CaptionTimingPolicy.shiftEnd(open, 700));
        assertEquals(open, CaptionTimingPolicy.shiftEnd(open, -700));
    }

    @Test
    public void uploadedCaptionsKeepTheirTimingUnlessTheOffsetAppliesToAll() {
        assertEquals(0, CaptionTimingPolicy.effectiveOffset(-1500, false, false));
        assertEquals(-1500, CaptionTimingPolicy.effectiveOffset(-1500, false, true));
    }

    @Test
    public void automaticAndUnknownTracksAlwaysUseTheOffset() {
        assertEquals(-1500, CaptionTimingPolicy.effectiveOffset(-1500, true, false));
        assertEquals(-1500, CaptionTimingPolicy.effectiveOffset(-1500, true, true));
        assertEquals(700, CaptionTimingPolicy.effectiveOffset(700, null, false));
    }

    @Test
    public void uploadedCaptionClockIsNotMappedWhileTheAutomaticClockIs() {
        int uploaded = CaptionTimingPolicy.effectiveOffset(1000, false, false);
        int automatic = CaptionTimingPolicy.effectiveOffset(1000, true, false);

        assertEquals(5_000, CaptionTimingPolicy.toSourceTime(5_000, uploaded));
        assertEquals(4_000, CaptionTimingPolicy.toSourceTime(5_000, automatic));
        assertEquals(5_000, CaptionTimingPolicy.shiftStart(5_000, uploaded));
        assertEquals(6_000, CaptionTimingPolicy.shiftStart(5_000, automatic));
    }

    @Test
    public void unknownClockStaysUnknown() {
        assertEquals(-1, CaptionTimingPolicy.toSourceTime(-1, 500));
        assertEquals(-1, CaptionTimingPolicy.toSourceTime(-1, -500));
    }

    @Test
    public void cuesStayBackToBackAndKeepTheirLength() {
        long[] boundaries = {0, 400, 1_800, 4_000, 9_500};
        for (int offset = CaptionTimingPolicy.MIN_OFFSET_MS; offset <= CaptionTimingPolicy.MAX_OFFSET_MS;
             offset += CaptionTimingPolicy.OFFSET_STEP_MS) {
            for (int i = 1; i < boundaries.length; i++) {
                // The end of a cue is the start of the next cue, so no gap or overlap appears.
                assertEquals(CaptionTimingPolicy.shiftStart(boundaries[i], offset),
                        CaptionTimingPolicy.shiftEnd(boundaries[i], offset));

                // With a positive offset the cues keep their length.
                if (offset >= 0) {
                    assertEquals(boundaries[i] - boundaries[i - 1],
                            CaptionTimingPolicy.shiftEnd(boundaries[i], offset)
                                    - CaptionTimingPolicy.shiftStart(boundaries[i - 1], offset));
                }
            }
        }
    }

    /**
     * A cue is on screen at a playback time, like the native schedule decides it, exactly if the mapped source
     * time is inside the source cue. Seeking to any time is the same as playing to it.
     */
    @Test
    public void scheduleAndSourceClockAgreeAtEveryPositionAfterSeeking() {
        // A late cue, a cue crossing the five-second advance's ramp boundary, and an early cue.
        long[][] cues = {{20_000, 23_000}, {14_400, 15_600}, {800, 2_150}};
        for (long[] cue : cues) {
            long sourceStart = cue[0], sourceEnd = cue[1];
            for (int offset : new int[]{-5000, -4100, -2000, -500, 0, 500, 2000}) {
                long shownFrom = CaptionTimingPolicy.shiftStart(sourceStart, offset);
                long shownUntil = CaptionTimingPolicy.shiftEnd(sourceEnd, offset);

                // Seek back and forth over the cue and its edges. The two clocks agree within a millisecond
                // of the edges, since the eased start of a negative offset rounds to whole milliseconds.
                long[] seekPositions = {0, 400, 19_000, shownFrom - 2, shownFrom + 2, (shownFrom + shownUntil) / 2,
                        shownUntil - 2, shownUntil + 2, 40_000, 5_000, shownFrom + 2};
                for (long position : seekPositions) {
                    if (position < 0) continue;

                    boolean scheduled = position >= shownFrom && position < shownUntil;
                    long source = CaptionTimingPolicy.toSourceTime(position, offset);
                    boolean fromSource = source >= sourceStart && source < sourceEnd;
                    assertEquals("cue " + sourceStart + " offset " + offset + " position " + position,
                            scheduled, fromSource);
                }
            }
        }
    }

    @Test
    public void pausedSeekSamplesTheCueOfTheShiftedClock() {
        // A creator track with offset -5000 applied to every caption, paused at 1:49: the player samples the
        // cues on screen at once, and the cue of the clock is the one that the schedule shows at 1:49.
        assertEquals(114_000, CaptionTimingPolicy.toSampleSourceTime(109_000, -5_000));
        assertEquals(109_000 - 700, CaptionTimingPolicy.toSampleSourceTime(109_000, 700));
        assertEquals(CaptionTimingPolicy.toSourceTime(109_000, -5_000),
                CaptionTimingPolicy.toSampleSourceTime(109_000, -5_000));

        // The exempt creator track keeps the clock, and so does a zero offset.
        int uploaded = CaptionTimingPolicy.effectiveOffset(-5_000, false, false);
        assertEquals(109_000, CaptionTimingPolicy.toSampleSourceTime(109_000, uploaded));
        assertEquals(109_000, CaptionTimingPolicy.toSampleSourceTime(109_000, 0));
    }

    @Test
    public void sampleBeforeThePositiveOffsetStartHasNoCueYet() {
        assertEquals(CaptionTimingPolicy.BEFORE_SOURCE_START_MS, CaptionTimingPolicy.toSampleSourceTime(0, 2_000));
        assertEquals(CaptionTimingPolicy.BEFORE_SOURCE_START_MS, CaptionTimingPolicy.toSampleSourceTime(1_999, 2_000));
        assertEquals(0, CaptionTimingPolicy.toSampleSourceTime(2_000, 2_000));
        assertEquals(500, CaptionTimingPolicy.toSampleSourceTime(2_500, 2_000));

        // The cue cache is indexed from the video start, so its clock never leaves the source.
        assertEquals(0, CaptionTimingPolicy.toSourceTime(1_000, 2_000));
    }

    @Test
    public void sampleClockOfAnUnknownClockStaysUnknown() {
        assertEquals(-1, CaptionTimingPolicy.toSampleSourceTime(-1, 500));
        assertEquals(-1, CaptionTimingPolicy.toSampleSourceTime(-1, -500));
    }

    @Test
    public void sampleClockNeverReachesBelowTheVideoStartWithANegativeOffset() {
        for (int offset = CaptionTimingPolicy.MIN_OFFSET_MS; offset <= 0;
             offset += CaptionTimingPolicy.OFFSET_STEP_MS) {
            for (long position : new long[]{0, 1, 300, 4_999, 15_000, 109_000}) {
                assertTrue(CaptionTimingPolicy.toSampleSourceTime(position, offset) >= 0);
            }
        }
    }

    /**
     * Taking the cues on screen at a clock, after a seek while paused, gives the cue that the shifted schedule
     * shows at the clock, including a cue that starts with the video and the clock before a positive offset.
     */
    @Test
    public void sampledCueAndScheduleAgreeAtEverySeekPosition() {
        long[][] cues = {{0, 1_280}, {800, 2_150}, {14_400, 15_600}, {114_000, 117_500}};
        for (long[] cue : cues) {
            long sourceStart = cue[0], sourceEnd = cue[1];
            for (int offset : new int[]{-5000, -4100, -2000, -500, 0, 500, 2000}) {
                long shownFrom = CaptionTimingPolicy.shiftStart(sourceStart, offset);
                long shownUntil = CaptionTimingPolicy.shiftEnd(sourceEnd, offset);

                long[] seekPositions = {0, 500, 1_999, 2_000, shownFrom - 2, shownFrom + 2,
                        (shownFrom + shownUntil) / 2, shownUntil - 2, shownUntil + 2, 109_000};
                for (long position : seekPositions) {
                    if (position < 0) continue;

                    boolean scheduled = position >= shownFrom && position < shownUntil;
                    long source = CaptionTimingPolicy.toSampleSourceTime(position, offset);
                    boolean sampled = source >= sourceStart && source < sourceEnd;
                    assertEquals("cue " + sourceStart + " offset " + offset + " position " + position,
                            scheduled, sampled);
                }
            }
        }
    }
}
