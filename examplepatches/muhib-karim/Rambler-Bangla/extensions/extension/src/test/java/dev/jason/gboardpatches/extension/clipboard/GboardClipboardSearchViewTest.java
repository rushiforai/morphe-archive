package dev.jason.gboardpatches.extension.clipboard;

import android.app.Activity;
import android.inputmethodservice.InputMethodService;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class GboardClipboardSearchViewTest {
    @After public void tearDown() {
        GboardClipboardInlineSearch.setBridgeForTesting(null);
    }

    @Test public void filterIsCaseInsensitiveAndHonoursLimit() {
        assertEquals(Arrays.asList("Hello World", "hello again"),
                GboardClipboardInlineSearch.filterEntries(Arrays.asList("Hello World", "hello again"), "HELLO", 10));
        assertEquals(Arrays.asList("Hello World"),
                GboardClipboardInlineSearch.filterEntries(Arrays.asList("Hello World", "hello again"), "", 1));
        assertTrue(GboardClipboardInlineSearch.filterEntries(
                Arrays.asList("Hello World", "hello again"), "zzz", 10).isEmpty());
        assertTrue(GboardClipboardInlineSearch.filterEntries(null, "x", 10).isEmpty());
    }

    @Test public void createSearchInputFallsBackToPlainEditTextOutsideGboard() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        EditText input = GboardClipboardInlineSearch.createSearchInput(activity);
        assertNotNull(input);
        activity.finish();
    }

    @Test public void commitToHostDetachesOwnedProviderAndCommitsIntoHostConnection() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        RecordingIc hostIc = new RecordingIc(new EditText(activity));
        RecordingIc ownIc = new RecordingIc(new EditText(activity));
        Object provider = new Object();
        List<String> events = new ArrayList<>();
        GboardClipboardInlineSearch.InputTargetBridge bridge = new GboardClipboardInlineSearch.InputTargetBridge() {
            @Override public boolean attach(Object service, Object p) { events.add("attach"); return true; }
            @Override public boolean shouldReattach(Object service, Object p) { return false; }
            @Override public void detachIfOwned(Object service, Object p) { events.add("detach"); }
            @Override public InputConnection hostInputConnection(Object service, Object p) {
                events.add("hostIc");
                return hostIc;
            }
            @Override public InputConnection providerInputConnection(Object p) { return ownIc; }
        };
        boolean committed = GboardClipboardInlineSearch.commitToHost(
                activity, (InputMethodService) null, provider, bridge, "alphaclip");
        assertTrue(committed);
        assertEquals(Arrays.asList("hostIc", "detach"), events);
        assertEquals(Arrays.asList("alphaclip"), hostIc.committed);
        assertTrue("result must never be committed into the search field", ownIc.committed.isEmpty());
        activity.finish();
    }

    private static final class RecordingIc extends BaseInputConnection {
        final List<String> committed = new ArrayList<>();
        RecordingIc(EditText target) { super(target, false); }
        @Override public boolean finishComposingText() { return true; }
        @Override public boolean commitText(CharSequence text, int newCursorPosition) {
            committed.add(String.valueOf(text));
            return true;
        }
    }
}
