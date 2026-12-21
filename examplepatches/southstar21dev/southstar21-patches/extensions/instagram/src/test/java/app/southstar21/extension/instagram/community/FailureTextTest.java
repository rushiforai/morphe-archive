package app.southstar21.extension.instagram.community;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.southstar21.extension.instagram.Health;

public class FailureTextTest {
    @Test
    public void copiedDetailsAreFiltered() {
        Health.Feature feature = Health.feature("Look", "Copy test part");
        Health.report(feature, new IllegalStateException("Cannot find \"someone@example.com\" at https://x.example/y"));
        Health.Failure failure = null;
        for (Health.Failure f : Health.snapshot()) if ("Copy test part".equals(f.feature)) failure = f;
        String text = FailureText.details(failure);
        assertTrue(text, text.contains("Copy test part (Look)"));
        assertTrue(text, text.contains("IllegalStateException"));
        assertFalse(text, text.contains("someone@example.com"));
        assertFalse(text, text.contains("x.example"));
    }
}
