package dev.jason.gboardpatches.extension.settings.keyboardpreview;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class GboardKeyboardPreviewControllerSourceTest {
    private final Path root = Path.of(".").toAbsolutePath().normalize();
    @Test public void sharedShellOwnsSafeAreaLauncherAndFocusedRichContentEditor() throws Exception {
        String source = read(root.resolve("src/main/java/dev/jason/gboardpatches/extension/settings/keyboardpreview/" + "GboardKeyboardPreviewController.java"));
        assertContainsNone(source, "TARGET_KEYBOARD_DRAWABLE_ID", "R.drawable.ic_gboard_patches_keyboard");
        assertContainsAll(source, "new KeyboardIconDrawable(iconColor)", "canvas.drawRoundRect", "drawKeyboardKey", "BUTTON_SIZE_DP = 56");
        assertContainsAll(source, "CONTENT_CLEARANCE_DP = 88", "InputType.TYPE_TEXT_FLAG_MULTI_LINE", "input.setSingleLine(false)");
        assertContainsAll(source, "input.setHorizontallyScrolling(false)", "input.setMaxLines(6)", "RichContentSinkEditText", "\"image/gif\"");
        assertContainsAll(source, "\"image/*\"", "outAttrs.contentMimeTypes", "boolean commitContent(", "input.requestFocus()");
        assertContainsAll(source, "InputMethodManager.SHOW_IMPLICIT", "SOFT_INPUT_STATE_ALWAYS_VISIBLE", "runSafely(\"open keyboard preview\"");
        assertContainsAll(source, "runSafely(\"initialize keyboard preview dialog\"", "runSafely(\"show keyboard from preview\"", "runCallbackSafely");
        assertContainsAll(source, "catch (Throwable throwable)");
    }
    @Test public void patchesActivityHostsPreviewOutsideFeaturePackages() throws Exception {
        String source = read(root.resolve("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java"));
        assertContainsAll(source, "GboardKeyboardPreviewController", "keyboardPreviewController.attachTo(root)", "contentBottomPadding(bottomInset)");
        assertContainsAll(source, "updateSafeAreaInsets(resolveRightInset(insets)", "detachKeyboardPreviewSafely");
    }
    private static String read(Path path) throws Exception { return new String(Files.readAllBytes(path), StandardCharsets.UTF_8); }
}
