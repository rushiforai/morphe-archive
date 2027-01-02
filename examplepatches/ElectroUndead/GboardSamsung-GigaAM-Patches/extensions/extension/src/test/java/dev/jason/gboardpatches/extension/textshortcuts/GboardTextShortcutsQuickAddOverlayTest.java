package dev.jason.gboardpatches.extension.textshortcuts;

import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.lang.reflect.Method;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class GboardTextShortcutsQuickAddOverlayTest {

    public interface FakeInputConnectionProvider {
        InputConnection getCurrentInputConnection();
        EditorInfo getCurrentInputEditorInfo();
    }

    public static final class FakeEditTextOnKeyboard implements FakeInputConnectionProvider {
        @Override public InputConnection getCurrentInputConnection() {
            return null;
        }
        @Override public EditorInfo getCurrentInputEditorInfo() {
            return null;
        }
    }

    public static class FakeGboardIms {
        FakeInputConnectionProvider bound;

        public final void dY(FakeInputConnectionProvider provider) {
            this.bound = provider;
        }

        public final void ab(FakeInputConnectionProvider provider, boolean reset) {
            this.bound = provider;
        }

        public final void k(FakeInputConnectionProvider provider, int flags) {
            this.bound = provider;
        }
    }

    @Test public void layoutAndModifierKeysPassThroughToGboard() {
        Assert.assertTrue(GboardTextShortcutsQuickAddOverlay.isLayoutOrModifierKey(
                KeyEvent.KEYCODE_SHIFT_LEFT));
        Assert.assertTrue(GboardTextShortcutsQuickAddOverlay.isLayoutOrModifierKey(
                KeyEvent.KEYCODE_LANGUAGE_SWITCH));
        Assert.assertTrue(GboardTextShortcutsQuickAddOverlay.isLayoutOrModifierKey(-10002));
        Assert.assertTrue(GboardTextShortcutsQuickAddOverlay.isLayoutOrModifierKey(-10004));
        Assert.assertTrue(GboardTextShortcutsQuickAddOverlay.isLayoutOrModifierKey(-10011));

        Assert.assertFalse(GboardTextShortcutsQuickAddOverlay.isLayoutOrModifierKey(-10000));
        Assert.assertFalse(GboardTextShortcutsQuickAddOverlay.isLayoutOrModifierKey(-10009));
        Assert.assertFalse(GboardTextShortcutsQuickAddOverlay.isLayoutOrModifierKey(-10027));
        Assert.assertFalse(GboardTextShortcutsQuickAddOverlay.isLayoutOrModifierKey(-10043));
        Assert.assertFalse(GboardTextShortcutsQuickAddOverlay.isLayoutOrModifierKey(
                KeyEvent.KEYCODE_DEL));
        Assert.assertFalse(GboardTextShortcutsQuickAddOverlay.isLayoutOrModifierKey(
                KeyEvent.KEYCODE_SPACE));

        Assert.assertTrue(GboardTextShortcutsQuickAddOverlay.isTypingNegativeCode(-10043, null));
        Assert.assertTrue(GboardTextShortcutsQuickAddOverlay.isTypingNegativeCode(-10043, "DECODE"));
        Assert.assertTrue(GboardTextShortcutsQuickAddOverlay.isTypingNegativeCode(-10009, "COMMIT"));
        Assert.assertTrue(GboardTextShortcutsQuickAddOverlay.isTypingNegativeCode(-10099, "DECODE"));
        Assert.assertFalse(GboardTextShortcutsQuickAddOverlay.isTypingNegativeCode(-10004, "DECODE"));
        Assert.assertFalse(GboardTextShortcutsQuickAddOverlay.isTypingNegativeCode(-10011, "COMMIT"));
        Assert.assertFalse(GboardTextShortcutsQuickAddOverlay.isTypingNegativeCode(-10002, null));
    }

    @Test public void backspaceAndTypedTextResolveCorrectly() {
        Assert.assertTrue(GboardTextShortcutsQuickAddOverlay.isBackspaceCode(KeyEvent.KEYCODE_DEL));
        Assert.assertTrue(GboardTextShortcutsQuickAddOverlay.isBackspaceCode(-10000));
        Assert.assertFalse(GboardTextShortcutsQuickAddOverlay.isBackspaceCode(KeyEvent.KEYCODE_SPACE));

        Assert.assertEquals("\n",
                GboardTextShortcutsQuickAddOverlay.resolveTypedText(null, null, KeyEvent.KEYCODE_ENTER));
        Assert.assertEquals(" ",
                GboardTextShortcutsQuickAddOverlay.resolveTypedText(null, null, KeyEvent.KEYCODE_SPACE));
        Assert.assertEquals("А",
                GboardTextShortcutsQuickAddOverlay.resolveTypedText("А", "а", 1040));
        Assert.assertEquals("/",
                GboardTextShortcutsQuickAddOverlay.resolveTypedText("/", null, 47));
        Assert.assertEquals("x",
                GboardTextShortcutsQuickAddOverlay.resolveTypedText(null, "x", 120));
        // Explicit text payload must win over colliding Android KeyEvent constants.
        Assert.assertEquals("B",
                GboardTextShortcutsQuickAddOverlay.resolveTypedText("B", "b", 'B'));
        Assert.assertEquals("C",
                GboardTextShortcutsQuickAddOverlay.resolveTypedText("C", "c", 'C'));
        Assert.assertEquals(">",
                GboardTextShortcutsQuickAddOverlay.resolveTypedText(">", ".", '>'));
        Assert.assertEquals("s",
                GboardTextShortcutsQuickAddOverlay.resolveTypedText("s", "s", 's'));
    }

    @Test public void nativeEditorSetterResolvesObfuscatedGboardProviderMethod() throws Exception {
        Class<?> providerIface = GboardTextShortcutsQuickAddOverlay
                .resolveInputConnectionProviderInterface(FakeEditTextOnKeyboard.class);
        Assert.assertEquals(FakeInputConnectionProvider.class, providerIface);

        Method setter = GboardTextShortcutsQuickAddOverlay.resolveNativeEditorSetter(
                FakeGboardIms.class, FakeEditTextOnKeyboard.class);
        Assert.assertNotNull(setter);
        Assert.assertEquals("dY", setter.getName());

        FakeGboardIms ims = new FakeGboardIms();
        FakeEditTextOnKeyboard editor = new FakeEditTextOnKeyboard();
        setter.invoke(ims, editor);
        Assert.assertSame(editor, ims.bound);
        setter.invoke(ims, (Object) null);
        Assert.assertNull(ims.bound);
    }

    @Test public void silentBackspaceWrapperConsumesDeleteKeyUpOnly() {
        final int[] forwarded = {0};
        android.view.inputmethod.InputConnectionWrapper stubTarget =
                new android.view.inputmethod.InputConnectionWrapper(null, false) {
                    @Override public boolean sendKeyEvent(KeyEvent event) {
                        forwarded[0]++;
                        return true;
                    }
                };
        GboardTextShortcutsQuickAddOverlay.SilentBackspaceInputConnection wrapped =
                new GboardTextShortcutsQuickAddOverlay.SilentBackspaceInputConnection(stubTarget);

        Assert.assertTrue(wrapped.sendKeyEvent(
                new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL)));
        Assert.assertTrue(wrapped.sendKeyEvent(
                new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_FORWARD_DEL)));
        Assert.assertEquals(0, forwarded[0]);

        Assert.assertTrue(wrapped.sendKeyEvent(
                new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL)));
        Assert.assertTrue(wrapped.sendKeyEvent(
                new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER)));
        Assert.assertEquals(2, forwarded[0]);
    }

    @Test public void computeOverlayGeometryHandlesFullscreenGboardImeWindow() {
        // Reproduces Samsung One UI Android 16 IME window:
        // VRI[InputMethod] frame=[0,81][1080,2340], inputArea=[0,81][1080,2340],
        // .keyboard-base-area.keyboard-outline top=1392.
        GboardTextShortcutsQuickAddOverlay.OverlayGeometry geometry =
                GboardTextShortcutsQuickAddOverlay.computeOverlayGeometry(
                        2340,   // screenHeight
                        81,     // topFrameOffset (status bar)
                        1392,   // baseAreaTop (.keyboard-base-area.keyboard-outline)
                        1392,   // headerTop (keyboard_header_view_holder)
                        -1,     // softKeyboardTop
                        81,     // inputAreaTop (spans full IME window!)
                        2259,   // inputAreaHeight
                        2259,   // decorHeight
                        210);   // fullSpanTolerancePx (~80dp)
        Assert.assertEquals(1311, geometry.popupHeight);
        Assert.assertEquals(81, geometry.topFrameOffset);
        Assert.assertEquals(1392, geometry.keyboardScreenTop);
        Assert.assertEquals("keyboard-base-area", geometry.source);
    }

    @Test public void computeOverlayGeometryRespectsSecondToolbarAboveBaseArea() {
        GboardTextShortcutsQuickAddOverlay.OverlayGeometry geometry =
                GboardTextShortcutsQuickAddOverlay.computeOverlayGeometry(
                        2340,
                        81,
                        1392,   // baseAreaTop
                        1277,   // header/keyboardHolder top with second toolbar above header
                        -1,
                        81,
                        2259,
                        2259,
                        210);
        Assert.assertEquals(1196, geometry.popupHeight);
        Assert.assertEquals(1277, geometry.keyboardScreenTop);
        Assert.assertEquals("keyboard-holder", geometry.source);
    }

    @Test public void computeOverlayGeometryIgnoresFullWindowInputAreaWhenNoKeyboardViewFound() {
        GboardTextShortcutsQuickAddOverlay.OverlayGeometry geometry =
                GboardTextShortcutsQuickAddOverlay.computeOverlayGeometry(
                        2340,
                        81,
                        -1,
                        -1,
                        -1,
                        81,     // inputAreaTop == status bar, NOT keyboard top
                        2259,
                        2259,
                        210);
        Assert.assertEquals(0, geometry.popupHeight);
        Assert.assertEquals("none", geometry.source);
    }

    @Test public void computeOverlayGeometrySupportsCompactImeWindowFallback() {
        GboardTextShortcutsQuickAddOverlay.OverlayGeometry geometry =
                GboardTextShortcutsQuickAddOverlay.computeOverlayGeometry(
                        2340,
                        81,
                        -1,
                        -1,
                        -1,
                        1392,   // compact IME window where inputArea starts at keyboard top
                        948,
                        948,
                        210);
        Assert.assertEquals(1311, geometry.popupHeight);
        Assert.assertEquals("inputArea-top", geometry.source);
    }
}
