package dev.jason.gboardpatches.extension.spacebarlogo;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import dev.jason.gboardpatches.extension.zhuyinslide.GboardZhuyinSlideTargetFixture;
import org.junit.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
public final class GboardSpacebarLogoSourceContractTest {
    private final Path root = Path.of(".").toAbsolutePath().normalize();
    @Test public void versionAdapterOwnsAllSymbols() throws Exception {
        String source = read(root.resolve("src/main/java/dev/jason/gboardpatches/extension/spacebarlogo/" + "GboardSpacebarLogoAdapter.java"));
        assertContainsAll(source, "ACTION_TYPE_CLASS = \"qae\"", "com.google.android.libraries.inputmethod.metadata.ActionDef");
        assertContainsAll(source, "ACTION_ENTRY_CLASS = \"qbc\"", "SPACEBAR_VIEW_ID = 0x7f0b05b5", "PRIMARY_LABEL_VIEW_ID = 0x7f0b05f5");
        assertContainsAll(source, "GOOGLE_G_DRAWABLE_ID = 0x7f080467", "HEART_DRAWABLE_ID = 0x7f080452", "EMOJI_DRAWABLE_ID = 0x7f0804a0");
    }
    @Test public void productRuntimeIsVersionNeutralAndTracksWeakViews() throws Exception {
        String source = read(root.resolve("src/main/java/dev/jason/gboardpatches/extension/spacebarlogo/" + "GboardSpacebarLogoRuntime.java"));
        assertContainsAll(source, "WeakHashMap", "IMPORTANT_FOR_ACCESSIBILITY_NO", "setVisibility(View.INVISIBLE)");
        assertContainsNone(source, "0x7f", "Class.forName");
    }
    @Test public void keyboardAppearanceGroupIncludesSpacebarLogo() throws Exception {
        String source = read(root.resolve("src/main/java/dev/jason/gboardpatches/extension/keyboard/" + "GboardKeyboardAppearanceSettingsGroupFeature.java"));
        int list = source.indexOf("Arrays.asList("); int logo = source.indexOf("new GboardSpacebarLogoSettingsFeature", list);
        int emoji = source.indexOf("new GboardEmojiSizeSettingsFeature", list); assertTrue(logo > list); assertTrue(logo < emoji);
    }
    @Test public void featureDoesNotOwnSharedKeyboardPreview() throws Exception {
        Path featureRoot = root.resolve("src/main/java/dev/jason/gboardpatches/extension/spacebarlogo");
        try(var files = Files.walk(featureRoot)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) { assertFalse(read(file).contains("KeyboardPreview")); }
        }
    }
    @Test public void decoderAcceptsOnlyPressActionKeyCode62() throws Exception {
        Object space = targetMetadataWithKeyCode(62); Object enter = targetMetadataWithKeyCode(66); Class<?> metadataClass = space.getClass();
        java.lang.reflect.Method resolver = GboardSpacebarLogoAdapter.class.getDeclaredMethod("decoder", ClassLoader.class); resolver.setAccessible(true);
        Object decoder = resolver.invoke(null, metadataClass.getClassLoader());
        java.lang.reflect.Method method = decoder.getClass().getDeclaredMethod("isSpaceAction", Object.class); method.setAccessible(true);
        assertEquals(Boolean.TRUE, method.invoke(decoder, space)); assertEquals(Boolean.FALSE, method.invoke(decoder, enter));
    }
    @Test public void incomingSpaceClassificationSurvivesReturnMetadataMutation() throws Exception {
        Object incomingSpace = targetMetadataWithKeyCode(62); Object mutatedReturnMetadata = targetMetadataWithKeyCode(66); Object receiver = new Object();
        GboardSpacebarLogoAdapter.class.getMethod("beforeSoftKeyBound", Object.class, Object.class).invoke(null, receiver, incomingSpace);
        java.lang.reflect.Method resolver = GboardSpacebarLogoAdapter.class.getDeclaredMethod("resolveSpaceAction", Object.class, Object.class);
        resolver.setAccessible(true); assertEquals(Boolean.TRUE, resolver.invoke(null, receiver, mutatedReturnMetadata));
    }
    private static Object targetMetadataWithKeyCode(int keyCode) throws Exception {
        java.lang.reflect.Field metadataClassField = GboardZhuyinSlideTargetFixture.class.getDeclaredField("METADATA_CLASS");
        metadataClassField.setAccessible(true); Class<?> metadataClass = (Class<?>) metadataClassField.get(null);
        return metadataClass.getMethod("actionWithKeyCode", int.class, int.class).invoke(null, Integer.valueOf(1), Integer.valueOf(keyCode));
    }
    @Test public void runtimeAndDialogCallbacksFailClosedAtHostBoundaries() throws Exception {
        String adapter = read(root.resolve("src/main/java/dev/jason/gboardpatches/extension/spacebarlogo/" + "GboardSpacebarLogoAdapter.java"));
        String runtime = read(root.resolve("src/main/java/dev/jason/gboardpatches/extension/spacebarlogo/" + "GboardSpacebarLogoRuntime.java"));
        String dialogs = read(root.resolve("src/main/java/dev/jason/gboardpatches/extension/spacebarlogo/" + "GboardSpacebarLogoDialogs.java"));
        String picker = read(root.resolve("src/main/java/dev/jason/gboardpatches/extension/spacebarlogo/" + "GboardSpacebarLogoColorPickerView.java"));
        assertContainsAll(adapter, "restoreDisabledAppearanceSafely", "forgetIncomingSpaceActionSafely");
        assertContainsAll(runtime, "safeRestoreStockAppearance", "Failed to refresh bound spacebar", "softKeyView.post(() ->");
        assertContainsAll(runtime, "refreshBoundSpacebarSafely", "Failed to schedule bound spacebar refresh");
        assertContainsAll(dialogs, "runSafely(\"handle icon selection\"", "runSafely(\"save custom color\"");
        assertContainsAll(dialogs, "runSafely(\"dismiss spacebar logo dialog\"");
        assertContainsAll(picker, "Failed to handle color picker touch", "Failed to notify color picker listener");
    }
    @Test public void dialogsKeepEqualTileHeightsAndAccessibleTouchTargets() throws Exception {
        String dialogs = read(root.resolve("src/main/java/dev/jason/gboardpatches/extension/spacebarlogo/" + "GboardSpacebarLogoDialogs.java"));
        String picker = read(root.resolve("src/main/java/dev/jason/gboardpatches/extension/spacebarlogo/" + "GboardSpacebarLogoColorPickerView.java"));
        assertContainsAll(dialogs, "ICON_TILE_HEIGHT_DP = 120", "COLOR_TILE_HEIGHT_DP = 136", "setSelected(selected)", "RippleDrawable");
        assertTrue(picker.contains("hueHeight = dp(48)"));
    }
    private static String read(Path path) throws Exception { return new String(Files.readAllBytes(path), StandardCharsets.UTF_8); }
}
