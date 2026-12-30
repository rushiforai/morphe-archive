package app.template.extension.cleanlinks;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.Intent;
import android.net.Uri;

import org.junit.Test;

public class LinkCallsTest {
    private static final String TRACKED = "https://e.com/a?utm_source=x&id=1";

    /** The android.jar stubs hold no values, so the fakes answer for them. */
    private static final class Clip extends ClipData {
        private final String text;
        private final int items;

        Clip(String text, int items) {
            super((ClipDescription) null, null);
            this.text = text;
            this.items = items;
        }

        @Override public int getItemCount() {
            return items;
        }

        @Override public Item getItemAt(int index) {
            return new Item(text) {
                @Override public CharSequence getText() {
                    return text;
                }

                @Override public String getHtmlText() {
                    return null;
                }

                @Override public Uri getUri() {
                    return null;
                }

                @Override public Intent getIntent() {
                    return null;
                }
            };
        }
    }

    private static final class Extras extends Intent {
        String name;
        String value;

        @Override public Intent putExtra(String name, String value) {
            this.name = name;
            this.value = value;
            return this;
        }
    }

    private static String shared(String name, String value) {
        Extras intent = new Extras();
        assertSame("the call still returns the intent", intent, LinkCalls.putExtra(intent, name, value));
        assertEquals(name, intent.name);
        return intent.value;
    }

    @Test
    public void onlyALinkWithTrackingMakesANewClip() {
        ClipData link = new Clip(TRACKED, 1);
        assertNotSame(link, LinkCalls.clean(link, false));
        for (String text : new String[] {"plain text", "e.com/a?utm_source=x", "https://e.com/a?id=1", "", null}) {
            ClipData clip = new Clip(text, 1);
            assertSame(String.valueOf(text), clip, LinkCalls.clean(clip, false));
        }
    }

    @Test
    public void sensitiveAndUnusualClipsAreLeftAlone() {
        for (String text : new String[] {"hunter2 " + TRACKED, TRACKED + " hunter2", "hunter2"}) {
            ClipData password = new Clip(text, 1);
            assertSame(text, password, LinkCalls.clean(password, true));
        }
        ClipData several = new Clip(TRACKED, 2);
        assertSame(several, LinkCalls.clean(several, false));
        assertNull(LinkCalls.clean(null, false));
    }

    /** Firefox marks what is copied in a private tab as sensitive. */
    @Test
    public void linksFromPrivateTabsAreCleaned() {
        for (String text : new String[] {TRACKED, "https://f.com/b\n" + TRACKED}) {
            ClipData link = new Clip(text, 1);
            assertNotSame(text, link, LinkCalls.clean(link, true));
        }
    }

    @Test
    public void theSharedTextIsCleaned() {
        assertEquals("https://e.com/a?id=1", shared(Intent.EXTRA_TEXT, TRACKED));
        assertEquals("One https://e.com/a?id=1\n\nTwo https://f.com/b",
                shared(Intent.EXTRA_TEXT, "One " + TRACKED + "\n\nTwo https://f.com/b?fbclid=9"));
    }

    @Test
    public void otherTextIsPassedOnAsItIs() {
        for (String text : new String[] {"plain text", "e.com/a?utm_source=x", null}) {
            assertSame(text, shared(Intent.EXTRA_TEXT, text));
        }
        assertSame(TRACKED, shared(Intent.EXTRA_SUBJECT, TRACKED));
        assertSame(TRACKED, shared("title", TRACKED));
    }
}
