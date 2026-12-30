package app.template.extension.bravemonkey;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** The Root Mount class swap: only the host's name with one of our own actions. */
public class ScreenHostTest {
    private static final String HOST = "com.example.HostActivity";

    @Test
    public void swapsTheHostForEachScreen() {
        for (Class<?> screen : new Class<?>[] {
                UserscriptManagerActivity.class, UserscriptEditorActivity.class, UserscriptInstallActivity.class}) {
            assertEquals(screen.getName(), ScreenHost.className(HOST, ScreenHost.action(screen), HOST));
        }
    }

    @Test
    public void leavesEveryOtherStartAlone() {
        String ours = ScreenHost.action(UserscriptManagerActivity.class);
        assertEquals(HOST, ScreenHost.className(HOST, null, HOST));
        assertEquals(HOST, ScreenHost.className(HOST, "android.intent.action.VIEW", HOST));
        assertEquals(HOST, ScreenHost.className(HOST, ours + "2", HOST));
        assertEquals("com.example.Other", ScreenHost.className("com.example.Other", ours, HOST));
        assertEquals(HOST, ScreenHost.className(HOST, ours, ""));
        assertEquals(HOST, ScreenHost.className(HOST, null));
        assertNull(ScreenHost.className(null, ours, HOST));
    }
}
