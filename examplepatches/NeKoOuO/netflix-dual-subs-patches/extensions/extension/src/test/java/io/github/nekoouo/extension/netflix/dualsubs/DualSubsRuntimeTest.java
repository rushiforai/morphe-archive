package io.github.nekoouo.extension.netflix.dualsubs;

import com.netflix.mediaclient.ui.player.PlayerActivity;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DualSubsRuntimeTest {

    private static final class MockNonMemberPlayerActivity extends PlayerActivity {
    }

    private static final class MockBrowsePreviewActivity {
    }

    @Test
    public void acceptsOnlyPlayerActivityHierarchy() {
        assertTrue(DualSubsRuntime.isPlayerActivityClass(PlayerActivity.class));
        assertTrue(DualSubsRuntime.isPlayerActivityClass(MockNonMemberPlayerActivity.class));
        assertFalse(DualSubsRuntime.isPlayerActivityClass(MockBrowsePreviewActivity.class));
        assertFalse(DualSubsRuntime.isPlayerActivityClass(Object.class));
        assertFalse(DualSubsRuntime.isPlayerActivityClass(null));
    }
}
