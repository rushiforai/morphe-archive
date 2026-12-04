package dev.jason.gboardpatches.extension.spacebarlogo;

import org.junit.Assert;
import org.junit.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public final class GboardSpacebarLogoSourceContractTest {
    private final Path root = Path.of(".").toAbsolutePath().normalize();

    @Test
    public void versionAdapterOwnsAllSymbols() throws Exception {
        String source = read(root.resolve(
                "src/main/java/dev/jason/gboardpatches/extension/spacebarlogo/" +
                        "GboardSpacebarLogoAdapter.java"));

        Assert.assertTrue(source.contains("ACTION_TYPE_CLASS = \"qae\""));
        Assert.assertTrue(source.contains(
                "com.google.android.libraries.inputmethod.metadata.ActionDef"));
        Assert.assertTrue(source.contains("ACTION_ENTRY_CLASS = \"qbc\""));
        Assert.assertTrue(source.contains("SPACEBAR_VIEW_ID = 0x7f0b05b5"));
        Assert.assertTrue(source.contains("PRIMARY_LABEL_VIEW_ID = 0x7f0b05f5"));
        Assert.assertTrue(source.contains("GOOGLE_G_DRAWABLE_ID = 0x7f080467"));
        Assert.assertTrue(source.contains("HEART_DRAWABLE_ID = 0x7f080452"));
        Assert.assertTrue(source.contains("EMOJI_DRAWABLE_ID = 0x7f0804a0"));
    }

    @Test
    public void productRuntimeIsVersionNeutralAndTracksWeakViews() throws Exception {
        String source = read(root.resolve(
                "src/main/java/dev/jason/gboardpatches/extension/spacebarlogo/" +
                        "GboardSpacebarLogoRuntime.java"));

        Assert.assertTrue(source.contains("WeakHashMap"));
        Assert.assertTrue(source.contains("IMPORTANT_FOR_ACCESSIBILITY_NO"));
        Assert.assertTrue(source.contains("setVisibility(View.INVISIBLE)"));
        Assert.assertFalse(source.contains("0x7f"));
        Assert.assertFalse(source.contains("Class.forName"));
    }

    @Test
    public void keyboardGroupKeepsGLogoFirst() throws Exception {
        String source = read(root.resolve(
                "src/main/java/dev/jason/gboardpatches/extension/keyboard/" +
                        "GboardKeyboardLayoutSettingsGroupFeature.java"));
        int list = source.indexOf("Arrays.asList(");
        int logo = source.indexOf("new GboardSpacebarLogoSettingsFeature", list);
        int next = source.indexOf("new GboardLatinGlobeKeyIgnoreIntervalSettingsFeature", list);

        Assert.assertTrue(logo > list);
        Assert.assertTrue(logo < next);
    }

    @Test
    public void featureDoesNotOwnSharedKeyboardPreview() throws Exception {
        Path featureRoot = root.resolve(
                "src/main/java/dev/jason/gboardpatches/extension/spacebarlogo");
        try (var files = Files.walk(featureRoot)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) {
                Assert.assertFalse(read(file).contains("KeyboardPreview"));
            }
        }
    }

    @Test
    public void decoderAcceptsOnlyPressActionKeyCode62() throws Exception {
        Object space = targetMetadataWithKeyCode(62);
        Object enter = targetMetadataWithKeyCode(66);
        Class<?> metadataClass = space.getClass();
        java.lang.reflect.Method resolver = GboardSpacebarLogoAdapter.class
                .getDeclaredMethod("decoder", ClassLoader.class);
        resolver.setAccessible(true);
        Object decoder = resolver.invoke(null, metadataClass.getClassLoader());
        java.lang.reflect.Method method = decoder.getClass()
                .getDeclaredMethod("isSpaceAction", Object.class);
        method.setAccessible(true);

        Assert.assertEquals(Boolean.TRUE, method.invoke(decoder, space));
        Assert.assertEquals(Boolean.FALSE, method.invoke(decoder, enter));
    }

    @Test
    public void incomingSpaceClassificationSurvivesReturnMetadataMutation() throws Exception {
        Object incomingSpace = targetMetadataWithKeyCode(62);
        Object mutatedReturnMetadata = targetMetadataWithKeyCode(66);
        Object receiver = new Object();

        GboardSpacebarLogoAdapter.class
                .getMethod("beforeSoftKeyBound", Object.class, Object.class)
                .invoke(null, receiver, incomingSpace);
        java.lang.reflect.Method resolver = GboardSpacebarLogoAdapter.class
                .getDeclaredMethod("resolveSpaceAction", Object.class, Object.class);
        resolver.setAccessible(true);

        Assert.assertEquals(Boolean.TRUE,
                resolver.invoke(null, receiver, mutatedReturnMetadata));
    }

    private static Object targetMetadataWithKeyCode(int keyCode) throws Exception {
        return METADATA_CLASS.getMethod("actionWithKeyCode", int.class, int.class)
                .invoke(null, Integer.valueOf(1), Integer.valueOf(keyCode));
    }

    private static final Class<?> METADATA_CLASS = createMetadataFixtureClass();

    private static Class<?> createMetadataFixtureClass() {
        String actionType = "qae";
        String actionEntry = "qbc";
        String actionDef = "com/google/android/libraries/inputmethod/metadata/ActionDef";
        String softKeyDef = "com/google/android/libraries/inputmethod/metadata/SoftKeyDef";
        String softKeyView = "com/google/android/libraries/inputmethod/widgets/SoftKeyView";

        ClassWriter qaeWriter = new ClassWriter(ClassWriter.COMPUTE_FRAMES);
        qaeWriter.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC | Opcodes.ACC_FINAL | Opcodes.ACC_ENUM,
                actionType, "Ljava/lang/Enum<Lqae;>;", "java/lang/Enum", null);
        qaeWriter.visitField(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC | Opcodes.ACC_FINAL | Opcodes.ACC_ENUM,
                "PRESS", "Lqae;", null, null).visitEnd();
        qaeWriter.visitField(Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC | Opcodes.ACC_FINAL | Opcodes.ACC_SYNTHETIC,
                "$VALUES", "[Lqae;", null, null).visitEnd();
        MethodVisitor qaeInit = qaeWriter.visitMethod(Opcodes.ACC_PRIVATE, "<init>", "(Ljava/lang/String;I)V", null, null);
        qaeInit.visitCode();
        qaeInit.visitVarInsn(Opcodes.ALOAD, 0);
        qaeInit.visitVarInsn(Opcodes.ALOAD, 1);
        qaeInit.visitVarInsn(Opcodes.ILOAD, 2);
        qaeInit.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Enum", "<init>", "(Ljava/lang/String;I)V", false);
        qaeInit.visitInsn(Opcodes.RETURN);
        qaeInit.visitMaxs(0, 0);
        qaeInit.visitEnd();
        MethodVisitor qaeClinit = qaeWriter.visitMethod(Opcodes.ACC_STATIC, "<clinit>", "()V", null, null);
        qaeClinit.visitCode();
        qaeClinit.visitTypeInsn(Opcodes.NEW, actionType);
        qaeClinit.visitInsn(Opcodes.DUP);
        qaeClinit.visitLdcInsn("PRESS");
        qaeClinit.visitInsn(Opcodes.ICONST_0);
        qaeClinit.visitMethodInsn(Opcodes.INVOKESPECIAL, actionType, "<init>", "(Ljava/lang/String;I)V", false);
        qaeClinit.visitFieldInsn(Opcodes.PUTSTATIC, actionType, "PRESS", "Lqae;");
        qaeClinit.visitInsn(Opcodes.ICONST_1);
        qaeClinit.visitTypeInsn(Opcodes.ANEWARRAY, actionType);
        qaeClinit.visitInsn(Opcodes.DUP);
        qaeClinit.visitInsn(Opcodes.ICONST_0);
        qaeClinit.visitFieldInsn(Opcodes.GETSTATIC, actionType, "PRESS", "Lqae;");
        qaeClinit.visitInsn(Opcodes.AASTORE);
        qaeClinit.visitFieldInsn(Opcodes.PUTSTATIC, actionType, "$VALUES", "[Lqae;");
        qaeClinit.visitInsn(Opcodes.RETURN);
        qaeClinit.visitMaxs(0, 0);
        qaeClinit.visitEnd();
        MethodVisitor qaeValues = qaeWriter.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "values", "()[Lqae;", null, null);
        qaeValues.visitCode();
        qaeValues.visitFieldInsn(Opcodes.GETSTATIC, actionType, "$VALUES", "[Lqae;");
        qaeValues.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "[Lqae;", "clone", "()Ljava/lang/Object;", false);
        qaeValues.visitTypeInsn(Opcodes.CHECKCAST, "[Lqae;");
        qaeValues.visitInsn(Opcodes.ARETURN);
        qaeValues.visitMaxs(0, 0);
        qaeValues.visitEnd();
        MethodVisitor qaeValueOf = qaeWriter.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "valueOf", "(Ljava/lang/String;)Lqae;", null, null);
        qaeValueOf.visitCode();
        qaeValueOf.visitLdcInsn(org.objectweb.asm.Type.getObjectType(actionType));
        qaeValueOf.visitVarInsn(Opcodes.ALOAD, 0);
        qaeValueOf.visitMethodInsn(Opcodes.INVOKESTATIC, "java/lang/Enum", "valueOf", "(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/Enum;", false);
        qaeValueOf.visitTypeInsn(Opcodes.CHECKCAST, actionType);
        qaeValueOf.visitInsn(Opcodes.ARETURN);
        qaeValueOf.visitMaxs(0, 0);
        qaeValueOf.visitEnd();
        qaeWriter.visitEnd();

        ClassWriter qbcWriter = new ClassWriter(ClassWriter.COMPUTE_FRAMES);
        qbcWriter.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC | Opcodes.ACC_FINAL, actionEntry, null, "java/lang/Object", null);
        qbcWriter.visitField(Opcodes.ACC_PUBLIC | Opcodes.ACC_FINAL, "c", "I", null, null).visitEnd();
        MethodVisitor qbcInit = qbcWriter.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "(I)V", null, null);
        qbcInit.visitCode();
        qbcInit.visitVarInsn(Opcodes.ALOAD, 0);
        qbcInit.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        qbcInit.visitVarInsn(Opcodes.ALOAD, 0);
        qbcInit.visitVarInsn(Opcodes.ILOAD, 1);
        qbcInit.visitFieldInsn(Opcodes.PUTFIELD, actionEntry, "c", "I");
        qbcInit.visitInsn(Opcodes.RETURN);
        qbcInit.visitMaxs(0, 0);
        qbcInit.visitEnd();
        qbcWriter.visitEnd();

        ClassWriter actionDefWriter = new ClassWriter(ClassWriter.COMPUTE_FRAMES);
        actionDefWriter.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC | Opcodes.ACC_FINAL, actionDef, null, "java/lang/Object", null);
        actionDefWriter.visitField(Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL, "entry", "Lqbc;", null, null).visitEnd();
        MethodVisitor actionDefInit = actionDefWriter.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "(Lqbc;)V", null, null);
        actionDefInit.visitCode();
        actionDefInit.visitVarInsn(Opcodes.ALOAD, 0);
        actionDefInit.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        actionDefInit.visitVarInsn(Opcodes.ALOAD, 0);
        actionDefInit.visitVarInsn(Opcodes.ALOAD, 1);
        actionDefInit.visitFieldInsn(Opcodes.PUTFIELD, actionDef, "entry", "Lqbc;");
        actionDefInit.visitInsn(Opcodes.RETURN);
        actionDefInit.visitMaxs(0, 0);
        actionDefInit.visitEnd();
        MethodVisitor actionDefB = actionDefWriter.visitMethod(Opcodes.ACC_PUBLIC, "b", "()Lqbc;", null, null);
        actionDefB.visitCode();
        actionDefB.visitVarInsn(Opcodes.ALOAD, 0);
        actionDefB.visitFieldInsn(Opcodes.GETFIELD, actionDef, "entry", "Lqbc;");
        actionDefB.visitInsn(Opcodes.ARETURN);
        actionDefB.visitMaxs(0, 0);
        actionDefB.visitEnd();
        actionDefWriter.visitEnd();

        ClassWriter softKeyDefWriter = new ClassWriter(ClassWriter.COMPUTE_FRAMES);
        softKeyDefWriter.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC | Opcodes.ACC_FINAL, softKeyDef, null, "java/lang/Object", null);
        softKeyDefWriter.visitField(Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL, "action", "L" + actionDef + ";", null, null).visitEnd();
        MethodVisitor skInit = softKeyDefWriter.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "(I)V", null, null);
        skInit.visitCode();
        skInit.visitVarInsn(Opcodes.ALOAD, 0);
        skInit.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        skInit.visitVarInsn(Opcodes.ALOAD, 0);
        skInit.visitTypeInsn(Opcodes.NEW, actionDef);
        skInit.visitInsn(Opcodes.DUP);
        skInit.visitTypeInsn(Opcodes.NEW, actionEntry);
        skInit.visitInsn(Opcodes.DUP);
        skInit.visitVarInsn(Opcodes.ILOAD, 1);
        skInit.visitMethodInsn(Opcodes.INVOKESPECIAL, actionEntry, "<init>", "(I)V", false);
        skInit.visitMethodInsn(Opcodes.INVOKESPECIAL, actionDef, "<init>", "(Lqbc;)V", false);
        skInit.visitFieldInsn(Opcodes.PUTFIELD, softKeyDef, "action", "L" + actionDef + ";");
        skInit.visitInsn(Opcodes.RETURN);
        skInit.visitMaxs(0, 0);
        skInit.visitEnd();
        MethodVisitor skG = softKeyDefWriter.visitMethod(Opcodes.ACC_PUBLIC, "g", "(Lqae;)L" + actionDef + ";", null, null);
        skG.visitCode();
        skG.visitVarInsn(Opcodes.ALOAD, 0);
        skG.visitFieldInsn(Opcodes.GETFIELD, softKeyDef, "action", "L" + actionDef + ";");
        skG.visitInsn(Opcodes.ARETURN);
        skG.visitMaxs(0, 0);
        skG.visitEnd();
        MethodVisitor skFactory = softKeyDefWriter.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
                "actionWithKeyCode", "(II)L" + softKeyDef + ";", null, null);
        skFactory.visitCode();
        skFactory.visitTypeInsn(Opcodes.NEW, softKeyDef);
        skFactory.visitInsn(Opcodes.DUP);
        skFactory.visitVarInsn(Opcodes.ILOAD, 1);
        skFactory.visitMethodInsn(Opcodes.INVOKESPECIAL, softKeyDef, "<init>", "(I)V", false);
        skFactory.visitInsn(Opcodes.ARETURN);
        skFactory.visitMaxs(0, 0);
        skFactory.visitEnd();
        softKeyDefWriter.visitEnd();

        ClassWriter softKeyViewWriter = new ClassWriter(ClassWriter.COMPUTE_FRAMES);
        softKeyViewWriter.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC | Opcodes.ACC_FINAL, softKeyView, null, "java/lang/Object", null);
        softKeyViewWriter.visitField(Opcodes.ACC_PUBLIC, "e", "L" + softKeyDef + ";", null, null).visitEnd();
        softKeyViewWriter.visitEnd();

        Map<String, byte[]> classes = Map.of(
                "qae", qaeWriter.toByteArray(),
                "qbc", qbcWriter.toByteArray(),
                "com.google.android.libraries.inputmethod.metadata.ActionDef", actionDefWriter.toByteArray(),
                "com.google.android.libraries.inputmethod.metadata.SoftKeyDef", softKeyDefWriter.toByteArray(),
                "com.google.android.libraries.inputmethod.widgets.SoftKeyView", softKeyViewWriter.toByteArray());
        ClassLoader loader = new ClassLoader(GboardSpacebarLogoSourceContractTest.class.getClassLoader()) {
            @Override
            protected Class<?> findClass(String name) throws ClassNotFoundException {
                byte[] bytes = classes.get(name);
                if (bytes != null) {
                    return defineClass(name, bytes, 0, bytes.length);
                }
                throw new ClassNotFoundException(name);
            }
            @Override
            protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                if (classes.containsKey(name)) {
                    synchronized (this) {
                        Class<?> loaded = findLoadedClass(name);
                        if (loaded == null) loaded = findClass(name);
                        if (resolve) resolveClass(loaded);
                        return loaded;
                    }
                }
                return super.loadClass(name, resolve);
            }
        };
        try {
            return loader.loadClass("com.google.android.libraries.inputmethod.metadata.SoftKeyDef");
        } catch (ClassNotFoundException e) {
            throw new AssertionError(e);
        }
    }

    @Test
    public void runtimeAndDialogCallbacksFailClosedAtHostBoundaries() throws Exception {
        String adapter = read(root.resolve(
                "src/main/java/dev/jason/gboardpatches/extension/spacebarlogo/" +
                        "GboardSpacebarLogoAdapter.java"));
        String runtime = read(root.resolve(
                "src/main/java/dev/jason/gboardpatches/extension/spacebarlogo/" +
                        "GboardSpacebarLogoRuntime.java"));
        String dialogs = read(root.resolve(
                "src/main/java/dev/jason/gboardpatches/extension/spacebarlogo/" +
                        "GboardSpacebarLogoDialogs.java"));
        String picker = read(root.resolve(
                "src/main/java/dev/jason/gboardpatches/extension/spacebarlogo/" +
                        "GboardSpacebarLogoColorPickerView.java"));

        Assert.assertTrue(adapter.contains("restoreDisabledAppearanceSafely"));
        Assert.assertTrue(adapter.contains("forgetIncomingSpaceActionSafely"));
        Assert.assertTrue(runtime.contains("safeRestoreStockAppearance"));
        Assert.assertTrue(runtime.contains("Failed to refresh bound spacebar"));
        Assert.assertTrue(runtime.contains("softKeyView.post(() ->"));
        Assert.assertTrue(runtime.contains("refreshBoundSpacebarSafely"));
        Assert.assertTrue(runtime.contains("Failed to schedule bound spacebar refresh"));
        Assert.assertTrue(dialogs.contains("runSafely(\"handle icon selection\""));
        Assert.assertTrue(dialogs.contains("runSafely(\"save custom color\""));
        Assert.assertTrue(dialogs.contains("runSafely(\"dismiss spacebar logo dialog\""));
        Assert.assertTrue(picker.contains("Failed to handle color picker touch"));
        Assert.assertTrue(picker.contains("Failed to notify color picker listener"));
    }

    @Test
    public void dialogsKeepEqualTileHeightsAndAccessibleTouchTargets() throws Exception {
        String dialogs = read(root.resolve(
                "src/main/java/dev/jason/gboardpatches/extension/spacebarlogo/" +
                        "GboardSpacebarLogoDialogs.java"));
        String picker = read(root.resolve(
                "src/main/java/dev/jason/gboardpatches/extension/spacebarlogo/" +
                        "GboardSpacebarLogoColorPickerView.java"));

        Assert.assertTrue(dialogs.contains("ICON_TILE_HEIGHT_DP = 120"));
        Assert.assertTrue(dialogs.contains("COLOR_TILE_HEIGHT_DP = 136"));
        Assert.assertTrue(dialogs.contains("setSelected(selected)"));
        Assert.assertTrue(dialogs.contains("RippleDrawable"));
        Assert.assertTrue(picker.contains("hueHeight = dp(48)"));
    }

    private static String read(Path path) throws Exception {
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }
}
