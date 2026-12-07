package io.github.sabopura.violatv.privacy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** "Can Engage be used": no while on; Twitch's answer, or the suspension marker, otherwise. */
public class EngageTest {
    private static final Object SUSPENDED = new Object();

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    @Test
    public void onTheAnswerIsNo() {
        assertEquals(Boolean.FALSE, Engage.available(Boolean.TRUE));
        assertEquals(Boolean.FALSE, Engage.available(Boolean.FALSE));
    }

    @Test
    public void aSuspensionGoesThrough() {
        assertSame(SUSPENDED, Engage.available(SUSPENDED));
        assertSame(null, Engage.available(null));
    }

    @Test
    public void offTwitchAnswers() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PRIVACY_ENGAGE] = false;
        switches(values);
        assertEquals(Boolean.TRUE, Engage.available(Boolean.TRUE));
    }

    @Test
    public void aFailureLetsTwitchAnswer() throws ReflectiveOperationException {
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.PRIVACY_ENGAGE));
        assertEquals(Boolean.TRUE, Engage.available(Boolean.TRUE));
        assertTrue(Guard.failed(Features.PRIVACY_ENGAGE));
        switches(Features.DEFAULT_ON.clone());
        assertEquals(Boolean.TRUE, Engage.available(Boolean.TRUE));
    }
}
