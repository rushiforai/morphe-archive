package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import android.media.audiofx.DynamicsProcessing;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** P2: the player on screen's audio session gets one dynamics effect while the switch is on, and loses it when off. */
public class EvenSoundTest {
    private PlayerFixture fixture;
    private MockedStatic<EvenSound> bridges;
    private MockedConstruction<DynamicsProcessing> effects;
    private final List<Integer> sessions = new ArrayList<>();
    private final Object presenter = new Object();
    private final Object media = new Object();
    private int session;

    @Before
    public void start() {
        fixture = new PlayerFixture();
        View view = fixture.theatreView();
        fixture.onScreen(presenter, view, media, 60_000L);
        bridges = mockStatic(EvenSound.class, CALLS_REAL_METHODS);
        bridges.when(() -> EvenSound.sessionOf(media)).thenAnswer(call -> session);
        effects = made();
        PlayerFixture.write(EvenSound.class, "effect", null);
        PlayerFixture.write(EvenSound.class, "session", 0);
        PlayerFixture.write(EvenSound.class, "unavailable", false);
        PlayerFixture.write(EvenSound.class, "refused", 0);
        PlayerFixture.write(EvenSound.class, "failures", 0);
        EvenSound.sdk = 28;
    }

    private MockedConstruction<DynamicsProcessing> made() {
        return mockConstruction(DynamicsProcessing.class, (effect, context) -> sessions.add((Integer) context.arguments().get(1)));
    }

    @After
    public void stop() {
        EvenSound.sdk = 0;
        if (!effects.isClosed()) effects.close();
        bridges.close();
        fixture.close();
    }

    @Test
    public void aSessionGetsOneEffectAndANewSessionANewOne() {
        session = 0;
        EvenSound.tick(presenter);
        assertTrue("no session yet: the phone's whole output is never touched", effects.constructed().isEmpty());
        session = 41;
        EvenSound.tick(presenter);
        EvenSound.tick(presenter);
        assertEquals(List.of(41), sessions);
        DynamicsProcessing first = effects.constructed().get(0);
        verify(first).setEnabled(true);
        session = 57;
        EvenSound.tick(presenter);
        verify(first).release();
        assertEquals(List.of(41, 57), sessions);
        assertEquals(57, PlayerFixture.read(EvenSound.class, "session"));
    }

    @Test
    public void offTheEffectIsReleasedAndNoneIsMade() {
        session = 41;
        EvenSound.tick(presenter);
        DynamicsProcessing first = effects.constructed().get(0);
        Switches.set(Features.PLAYBACK_EVEN_SOUND, false);
        EvenSound.tick(presenter);
        verify(first).release();
        assertNull(PlayerFixture.read(EvenSound.class, "effect"));
        EvenSound.tick(presenter);
        assertEquals(1, effects.constructed().size());
        Switches.set(Features.PLAYBACK_EVEN_SOUND, true);
        EvenSound.tick(presenter);
        assertEquals(2, effects.constructed().size());
    }

    @Test
    public void aSessionTheEffectFailsOnIsLeftAndThePhoneAfterSoMany() {
        effects.close();
        effects = mockConstruction(DynamicsProcessing.class, (effect, context) -> {
            sessions.add((Integer) context.arguments().get(1));
            throw new UnsupportedOperationException("no dynamics processing");
        });
        session = 41;
        EvenSound.tick(presenter);
        EvenSound.tick(presenter);
        assertEquals("a session that failed is not tried again", List.of(41), sessions);
        assertFalse((boolean) PlayerFixture.read(EvenSound.class, "unavailable"));
        assertEquals(0, PlayerFixture.read(EvenSound.class, "session"));
        for (int next = 42; next < 41 + EvenSound.TRIES; next++) {
            session = next;
            EvenSound.tick(presenter);
        }
        assertTrue((boolean) PlayerFixture.read(EvenSound.class, "unavailable"));
        session = 99;
        EvenSound.tick(presenter);
        bridges.verify(() -> EvenSound.make(99), never());
        assertEquals(EvenSound.TRIES, sessions.size());
        assertFalse(Guard.failed(Features.PLAYBACK_EVEN_SOUND));
    }

    @Test
    public void aSessionGoneAMomentLaterIsLeftAndTheNextGetsTheEffect() {
        effects.close();
        effects = mockConstruction(DynamicsProcessing.class, (effect, context) -> {
            int on = (Integer) context.arguments().get(1);
            sessions.add(on);
            if (on == 41) org.mockito.Mockito.doThrow(new IllegalStateException("session gone")).when(effect).setEnabled(true);
        });
        session = 41;
        EvenSound.tick(presenter);
        verify(effects.constructed().get(0)).release();
        assertNull(PlayerFixture.read(EvenSound.class, "effect"));
        session = 57;
        EvenSound.tick(presenter);
        assertEquals(List.of(41, 57), sessions);
        assertEquals(57, PlayerFixture.read(EvenSound.class, "session"));
        assertFalse(Guard.failed(Features.PLAYBACK_EVEN_SOUND));
    }

    @Test
    public void thePlayerLeavingTheScreenLetsTheEffectGo() {
        session = 41;
        OnScreen.tick();
        DynamicsProcessing first = effects.constructed().get(0);
        org.mockito.Mockito.when(OnScreen.view().isAttachedToWindow()).thenReturn(false);
        OnScreen.tick();
        verify(first).release();
        assertEquals(0, PlayerFixture.read(EvenSound.class, "session"));
        // Back on screen, the session gets an effect again.
        org.mockito.Mockito.when(OnScreen.view().isAttachedToWindow()).thenReturn(true);
        EvenSound.tick(presenter);
        assertEquals(List.of(41, 41), sessions);
    }

    @Test
    public void anEffectThatCantBeLetGoTurnsTheFeatureOff() {
        session = 41;
        EvenSound.tick(presenter);
        org.mockito.Mockito.doThrow(new IllegalStateException("released twice")).when(effects.constructed().get(0)).release();
        EvenSound.left();
        assertTrue(Guard.failed(Features.PLAYBACK_EVEN_SOUND));
        assertNull(PlayerFixture.read(EvenSound.class, "effect"));
    }

    @Test
    public void beforeAndroid9NoEffectIsTried() {
        EvenSound.sdk = 27;
        session = 41;
        EvenSound.tick(presenter);
        assertTrue(effects.constructed().isEmpty());
        assertFalse(Guard.failed(Features.PLAYBACK_EVEN_SOUND));
    }

    @Test
    public void noPlayerNoEffect() {
        session = 41;
        EvenSound.tick(new Object());
        assertTrue(effects.constructed().isEmpty());
    }

    @Test
    public void anErrorTurnsTheFeatureOffAndLetsTheEffectGo() {
        session = 41;
        EvenSound.tick(presenter);
        DynamicsProcessing first = effects.constructed().get(0);
        bridges.when(() -> EvenSound.sessionOf(any())).thenThrow(new IllegalStateException("broken"));
        EvenSound.tick(presenter);
        assertTrue(Guard.failed(Features.PLAYBACK_EVEN_SOUND));
        assertFalse(EvenSound.on());
        verify(first).release(); // at the failure, not at a later tick
        assertNull(PlayerFixture.read(EvenSound.class, "effect"));
        EvenSound.tick(presenter);
        verify(first).release();
    }

    @Test
    public void thePlayerOnScreenTicksIt() {
        session = 41;
        OnScreen.tick();
        assertEquals(List.of(41), sessions);
    }

    @Test
    public void theBridgeIsEmptyUntilPatched() {
        bridges.close();
        assertEquals(0, EvenSound.sessionOf(media));
        bridges = mockStatic(EvenSound.class, CALLS_REAL_METHODS);
    }
}
