package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;

public class CoreTest {
    @Test
    public void anEntryThatThrowsNeverSkipsTwitchsCode() {
        // Not a Context: the entry fails inside, records it, and still answers "do not skip".
        assertFalse(Startup.onCreate(new Object()));
        // A second failure of the same feature is recorded once.
        Guard.failed(Features.CORE_SELF_REPAIR, new IllegalStateException("again"));
    }

    @Test
    public void beforePatchingNoFeatureIsRecorded() {
        // The patches replace this body with the ledger of the patching run.
        assertEquals("{}", Applied.json());
    }
}
