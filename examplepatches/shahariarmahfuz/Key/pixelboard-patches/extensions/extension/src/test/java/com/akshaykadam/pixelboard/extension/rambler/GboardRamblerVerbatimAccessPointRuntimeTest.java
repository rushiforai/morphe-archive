package com.akshaykadam.pixelboard.extension.rambler;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

public final class GboardRamblerVerbatimAccessPointRuntimeTest {

    private static final int ACC_PUBLIC = 0x0001;
    private static final int ACC_FINAL = 0x0010;
    private static final int ACC_SUPER = 0x0020;
    private static final int ACC_ENUM = 0x4000;

    private static ClassLoader loaderWith(Map<String, Boolean> classIsEnum) {
        return new ClassLoader(null) {
            @Override
            protected Class<?> findClass(String name) throws ClassNotFoundException {
                Boolean isEnum = classIsEnum.get(name);
                if (isEnum == null) {
                    throw new ClassNotFoundException(name);
                }
                try {
                    byte[] bytecode = minimalClassBytes(name, isEnum.booleanValue());
                    return defineClass(name, bytecode, 0, bytecode.length);
                } catch (IOException ex) {
                    throw new ClassNotFoundException(name, ex);
                }
            }
        };
    }

    /** Builds a minimal valid JVM class file without requiring javax.tools on Android unit-test classpath. */
    private static byte[] minimalClassBytes(String internalName, boolean isEnum) throws IOException {
        String superName = isEnum ? "java/lang/Enum" : "java/lang/Object";
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(baos);
        out.writeInt(0xCAFEBABE);
        out.writeShort(0);
        out.writeShort(52); // Java 8 classfile version
        // Constant pool (5 entries => count 5: 1..4)
        out.writeShort(5);
        out.writeByte(1); // Utf8 this class name
        out.writeUTF(internalName);
        out.writeByte(7); // Class this
        out.writeShort(1);
        out.writeByte(1); // Utf8 super class name
        out.writeUTF(superName);
        out.writeByte(7); // Class super
        out.writeShort(3);

        int flags = ACC_PUBLIC | ACC_FINAL | ACC_SUPER | (isEnum ? ACC_ENUM : 0);
        out.writeShort(flags);
        out.writeShort(2); // this_class
        out.writeShort(4); // super_class
        out.writeShort(0); // interfaces_count
        out.writeShort(0); // fields_count
        out.writeShort(0); // methods_count
        out.writeShort(0); // attributes_count
        out.flush();
        return baos.toByteArray();
    }

    @Test
    public void resolveWidgetModesEnumSelectsEnumCandidateOverNonEnumClass() {
        Map<String, Boolean> classes = new HashMap<String, Boolean>();
        classes.put("msa", Boolean.TRUE);
        classes.put("pwu", Boolean.FALSE);
        Class<?> resolved = GboardRamblerVerbatimAccessPointRuntime.resolveWidgetModesEnum(
                loaderWith(classes));
        Assert.assertNotNull(resolved);
        Assert.assertEquals("msa", resolved.getName());
        Assert.assertTrue(resolved.isEnum());
    }

    @Test
    public void resolveWidgetModesEnumFallsBackToPwuWhenEnum() {
        Map<String, Boolean> classes = new HashMap<String, Boolean>();
        classes.put("pwu", Boolean.TRUE);
        Class<?> resolved = GboardRamblerVerbatimAccessPointRuntime.resolveWidgetModesEnum(
                loaderWith(classes));
        Assert.assertNotNull(resolved);
        Assert.assertEquals("pwu", resolved.getName());
        Assert.assertTrue(resolved.isEnum());
    }

    @Test
    public void resolveWidgetModesEnumSkipsNonEnumPwuAndReturnsNull() {
        Map<String, Boolean> classes = new HashMap<String, Boolean>();
        classes.put("msa", Boolean.FALSE);
        classes.put("pwu", Boolean.FALSE);
        Assert.assertNull(GboardRamblerVerbatimAccessPointRuntime.resolveWidgetModesEnum(
                loaderWith(classes)));
        Assert.assertNull(GboardRamblerVerbatimAccessPointRuntime.resolveWidgetModesEnum(null));
    }

    public static final class FakeBuilder {
        boolean nCalled;
        @SuppressWarnings("unused")
        public void n() {
            nCalled = true;
        }
    }

    @Test
    public void invokeEnableExpandIconCallsBuilderN() {
        FakeBuilder builder = new FakeBuilder();
        GboardRamblerVerbatimAccessPointRuntime.invokeEnableExpandIcon(builder, null);
        Assert.assertTrue(builder.nCalled);
    }
}
