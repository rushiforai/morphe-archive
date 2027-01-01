package app.template.extension.zalo.modernui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ReplyMotionTest {
    private static final float FRAME = 1f / 60f;

    @Test
    public void opensWithASmallOvershootAndOneSweepThenRests() {
        ReplyMotion motion = new ReplyMotion();
        motion.setOpen(true);
        float peak = 0f;
        boolean swept = false;
        int sweeps = 0;
        int frames = 0;
        while (!motion.atRest() && frames < 200) {
            motion.step(FRAME);
            peak = Math.max(peak, motion.rise.value);
            boolean sweeping = motion.sweepProgress() >= 0f;
            if (sweeping && !swept) sweeps++;
            swept = sweeping;
            // The content waits until the body is mostly out.
            if (motion.rise.value < 0.8f) assertEquals(0f, motion.contentAlpha(), 0.001f);
            frames++;
        }
        assertTrue("frames: " + frames, frames < 90);
        assertTrue("peak: " + peak, peak > 1.03f && peak < 1.2f);
        assertEquals(1, sweeps);
        assertEquals(1f, motion.rise.value, 0.001f);
        assertEquals(1f, motion.contentAlpha(), 0.001f);
    }

    @Test
    public void reversingKeepsValueAndVelocityAndHidesTheContentAtOnce() {
        ReplyMotion motion = new ReplyMotion();
        motion.setOpen(true);
        for (int frame = 0; frame < 10; frame++) motion.step(FRAME);
        float value = motion.rise.value;
        float velocity = motion.rise.velocity;
        motion.setOpen(false);
        assertEquals(value, motion.rise.value, 0f);
        assertEquals(velocity, motion.rise.velocity, 0f);
        assertEquals(0f, motion.contentAlpha(), 0f);
        int frames = 0;
        while (!motion.atRest() && frames < 200) {
            motion.step(FRAME);
            frames++;
        }
        assertTrue("frames: " + frames, frames < 90);
        assertEquals(0f, motion.rise.value, 0.001f);
        assertEquals(0f, motion.squash.value, 0.001f);
    }

    @Test
    public void settlesAtOnceWithoutAnimation() {
        ReplyMotion motion = new ReplyMotion();
        motion.settle(true);
        assertTrue(motion.atRest());
        assertEquals(1f, motion.contentAlpha(), 0f);
        motion.settle(false);
        assertTrue(motion.atRest());
        assertEquals(0f, motion.rise.value, 0f);
    }
}
