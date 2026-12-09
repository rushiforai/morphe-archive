package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;

import android.text.TextUtils;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** chat.full_replies: the "Replying to" line keeps all its lines while on, and is cut as Twitch cuts it while off. */
public class FullRepliesTest {
    private final TextView line = mock(TextView.class);

    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    @Test
    public void onTheLineIsNeverCut() {
        FullReplies.lines(line, 1);
        FullReplies.cut(line, TextUtils.TruncateAt.END);
        verify(line).setMaxLines(Integer.MAX_VALUE);
        verify(line).setEllipsize(null);
    }

    @Test
    public void offTwitchCutsItToOneLine() {
        Switches.set(Features.CHAT_FULL_REPLIES, false);
        FullReplies.lines(line, 1);
        FullReplies.cut(line, TextUtils.TruncateAt.END);
        verify(line).setMaxLines(1);
        verify(line).setEllipsize(TextUtils.TruncateAt.END);
    }

    @Test
    public void aFailureLeavesTwitchsValues() {
        try (MockedStatic<Settings> settings = mockStatic(Settings.class)) {
            settings.when(() -> Settings.enabled(anyInt())).thenThrow(new IllegalStateException("broken")).thenReturn(true)
                    .thenThrow(new IllegalStateException("broken")).thenReturn(true);
            FullReplies.lines(line, 1);
            FullReplies.cut(line, TextUtils.TruncateAt.END);
        }
        verify(line).setMaxLines(1);
        verify(line).setEllipsize(TextUtils.TruncateAt.END);
        assertTrue(Guard.failed(Features.CHAT_FULL_REPLIES));
    }
}
