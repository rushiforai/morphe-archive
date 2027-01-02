/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.shared.reflect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class ReflectTest {

    public static class Parent {
        public String shadowed = "parent-public";
        public int number = 10;
        public static int staticNumber = 3;
        private int secret = 7;

        public int parentMethod() {
            return 41;
        }

        public static String staticEcho(String value) {
            return "echo:" + value;
        }
    }

    public static class Child extends Parent {
        private String shadowed = "child-private";
        private long counter;
        public int publicValue = 5;

        private int privateMethod(int value) {
            return value * 2;
        }

        public String overloaded() {
            return "zero";
        }

        public String overloaded(int value) {
            return "one:" + value;
        }

        public void failChecked() throws IOException {
            throw new IOException("target failure");
        }

        public void failUnchecked() {
            throw new IllegalStateException("unchecked target failure");
        }
    }

    public interface Greeter {
        default String greet() {
            return "hello";
        }
    }

    public static class Friendly implements Greeter {
    }

    private static class PrivateCtor {
        final String label;

        private PrivateCtor(String label) {
            this.label = label;
        }
    }

    private static class FailingCtor {
        private FailingCtor() {
            throw new IllegalArgumentException("ctor failure");
        }
    }

    enum Mode {
        ALPHA,
        BETA
    }

    public interface Counter {
        String call(String value);

        int number();
    }

    @Test
    void classLoadingFindsExistingAndFailsOpenOrClosedAsRequested() {
        assertEquals(Child.class, Reflect.loadClass(Child.class.getName()));
        assertEquals(Child.class, Reflect.findClass(Child.class.getName()));
        assertNull(Reflect.findClass("me.toidicakhia.extension.shared.reflect.Missing"));
        assertSame(Greeter.class, Reflect.findClassOr("missing.Class", null, Greeter.class));
        assertNull(Reflect.findClass(null));

        ReflectionException error =
                assertThrows(ReflectionException.class, () -> Reflect.loadClass("missing.Class"));
        assertNotNull(error.getCause());
    }

    @Test
    void fieldResolutionMatchesPublicFirstThenDeclaredHierarchy() {
        Child child = new Child();
        ReflectField publicShadow = Reflect.findField(Child.class, "shadowed");
        assertNotNull(publicShadow);
        assertEquals("parent-public", publicShadow.get(child));
        assertEquals("parent-public", Reflect.readField(child, "shadowed"));

        ReflectField declaredShadow = Reflect.findDeclaredField(Child.class, "shadowed");
        assertNotNull(declaredShadow);
        assertEquals("child-private", declaredShadow.get(child));

        ReflectField inheritedSecret = Reflect.findField(Child.class, "secret");
        assertNotNull(inheritedSecret);
        assertEquals(7, inheritedSecret.getInt(child));

        ReflectField publicValue = Reflect.findField(Child.class, "publicValue");
        assertNotNull(publicValue);
        assertEquals(5, publicValue.getInt(child));
        publicValue.setInt(child, 9);
        assertEquals(9, child.publicValue);

        ReflectField counter = Reflect.findField(Child.class, "counter");
        assertNotNull(counter);
        counter.setLong(child, 123L);
        assertEquals(123L, counter.getLong(child));

        assertNull(Reflect.findField(Child.class, "missing"));
        assertThrows(ReflectionException.class, () -> Reflect.field(Child.class, "missing"));
    }

    @Test
    void staticFieldReadWriteAndMetadataWork() {
        ReflectField base = Reflect.field(Parent.class, "staticNumber");
        assertTrue(base.isStatic());
        base.setStatic(77);
        int staticValue = Reflect.readStaticField(Parent.class, "staticNumber");
        assertEquals(77, staticValue);
        assertEquals(77, Parent.staticNumber);

        Reflect.writeStaticField(Parent.class, "staticNumber", 3);
        assertEquals(3, Parent.staticNumber);
        assertEquals("staticNumber", base.getName());
        assertEquals(int.class, base.getType());
        assertEquals(Parent.class, base.getDeclaringClass());
        assertFalse(base.isFinal());
    }

    @Test
    void fieldScanningAndMatchingSeeDeclaredMembers() {
        List<ReflectField> declared = Reflect.declaredFields(Child.class);
        assertFalse(declared.isEmpty());
        assertTrue(declared.stream().anyMatch(field -> field.getName().equals("counter")));
        assertThrows(UnsupportedOperationException.class, () -> declared.add(declared.get(0)));

        ReflectField counter =
                Reflect.findDeclaredFieldMatching(Child.class, field -> field.getType() == long.class);
        assertNotNull(counter);
        assertEquals("counter", counter.getName());

        ReflectField inherited = Reflect.findFieldMatching(
                Child.class, field -> field.getName().equals("secret"));
        assertNotNull(inherited);
        assertEquals(Parent.class, inherited.getDeclaringClass());
    }

    @Test
    void methodResolutionCoversPrivateInheritedStaticAndInterfaceDefaults() {
        Child child = new Child();
        ReflectMethod privateMethod = Reflect.findMethod(Child.class, "privateMethod", int.class);
        assertNotNull(privateMethod);
        int doubled = privateMethod.invoke(child, 21);
        assertEquals(42, doubled);
        int doubledAgain =
                Reflect.findMethod(Child.class, "privateMethod", int.class).invoke(child, 21);
        assertEquals(42, doubledAgain);

        int parentResult = Reflect.findMethod(Child.class, "parentMethod").invoke(child);
        assertEquals(41, parentResult);
        assertEquals("echo:ok", Reflect.findMethod(Child.class, "staticEcho", String.class)
                .invokeStatic("ok"));
        assertEquals("hello", Reflect.findMethod(Friendly.class, "greet").invoke(new Friendly()));

        ReflectMethod overloaded = Reflect.findMethodByCount(Child.class, "overloaded", 1);
        assertNotNull(overloaded);
        assertEquals("one:3", overloaded.invoke(child, 3));
        assertNull(Reflect.findMethodByCount(Child.class, "overloaded", 9));
        assertEquals("zero", Reflect.methodByCount(Child.class, "overloaded", 0).invoke(child));

        ReflectMethod matched = Reflect.findMethodMatching(Child.class, "privateMethod", null);
        assertNotNull(matched);
        assertTrue(matched.matches("privateMethod", 1));
        assertEquals(int.class, matched.getReturnType());
        assertEquals(1, matched.getParameterTypes().length);
        assertFalse(matched.isStatic());

        assertNull(Reflect.findMethod(Child.class, "missing"));
        assertThrows(ReflectionException.class, () -> Reflect.method(Child.class, "missing"));
    }

    @Test
    void methodListsAreCachedAndFilterable() {
        List<ReflectMethod> declared = Reflect.declaredMethods(Child.class);
        assertTrue(declared.stream().anyMatch(method -> method.getName().equals("privateMethod")));
        assertFalse(declared.stream().anyMatch(method -> method.getName().equals("parentMethod")));
        assertThrows(UnsupportedOperationException.class, () -> declared.add(declared.get(0)));

        List<ReflectMethod> publicMethods = Reflect.methods(Child.class);
        assertTrue(publicMethods.stream().anyMatch(method -> method.getName().equals("failChecked")));

        ReflectMethod found = Reflect.findDeclaredMethodMatching(
                Child.class, "privateMethod", method -> method.getParameterCount() == 1);
        assertNotNull(found);
    }

    @Test
    void invocationPropagatesTargetExceptionsUnchanged() {
        Child child = new Child();
        ReflectMethod checked = Reflect.findMethod(Child.class, "failChecked");
        IOException checkedError = assertThrows(IOException.class, () -> checked.invoke(child));
        assertEquals("target failure", checkedError.getMessage());

        ReflectMethod unchecked = Reflect.findMethod(Child.class, "failUnchecked");
        IllegalStateException uncheckedError =
                assertThrows(IllegalStateException.class, () -> unchecked.invoke(child));
        assertEquals("unchecked target failure", uncheckedError.getMessage());
    }

    @Test
    void constructorsResolveAndPropagateTargetExceptions() {
        ReflectConstructor constructor = Reflect.findConstructor(PrivateCtor.class, String.class);
        assertNotNull(constructor);
        PrivateCtor instance = constructor.newInstance("made");
        assertEquals("made", instance.label);
        assertEquals(1, constructor.getParameterCount());
        assertEquals(String.class, constructor.getParameterTypes()[0]);

        ReflectConstructor matched = Reflect.findConstructorMatching(
                PrivateCtor.class, candidate -> candidate.getParameterCount() == 1);
        assertNotNull(matched);

        ReflectConstructor failing = Reflect.findConstructor(FailingCtor.class);
        IllegalArgumentException error =
                assertThrows(IllegalArgumentException.class, failing::newInstance);
        assertEquals("ctor failure", error.getMessage());

        assertNull(Reflect.findConstructor(PrivateCtor.class, int.class));
        assertThrows(ReflectionException.class,
                () -> Reflect.constructor(PrivateCtor.class, int.class));
    }

    @Test
    void enumHelpersHandleValidAndInvalidLookups() {
        assertEquals(Mode.ALPHA, Reflect.enumConstantAt(Mode.class, 0));
        assertEquals(Mode.BETA, Reflect.enumConstantByName(Mode.class, "BETA"));
        assertNull(Reflect.enumConstantAt(Mode.class, 5));
        assertNull(Reflect.enumConstantByName(Mode.class, "GAMMA"));
        assertEquals(2, Reflect.enumConstants(Mode.class).length);
        assertNull(Reflect.enumConstants(String.class));
    }

    @Test
    void proxyHelperWrapsInvocationAndExposesHandler() {
        AtomicInteger calls = new AtomicInteger();
        ReflectProxy.Handler handler = (proxy, method, args) -> {
            calls.incrementAndGet();
            assertEquals(Counter.class, method.getDeclaringClass());
            if (method.getName().equals("call")) {
                return "proxied:" + args[0];
            }
            if (method.getName().equals("number")) {
                return 7;
            }
            return null;
        };

        Counter proxy = ReflectProxy.newProxy(Counter.class, handler);
        assertTrue(ReflectProxy.isProxy(proxy));
        assertSame(handler, ReflectProxy.handlerOf(proxy));
        assertEquals("proxied:x", proxy.call("x"));
        assertEquals(7, proxy.number());
        assertEquals(2, calls.get());
        assertNull(ReflectProxy.handlerOf(new Object()));
        assertFalse(ReflectProxy.isProxy(null));

        assertThrows(ReflectionException.class,
                () -> ReflectProxy.newProxy(Child.class, (p, method, args) -> null));
    }

    @Test
    void proxyHelperDelegatesToTargetMethodAndPropagatesExceptions() {
        Counter delegate = new Counter() {
            @Override
            public String call(String value) {
                if ("boom".equals(value)) {
                    throw new IllegalStateException("delegate failure");
                }
                return value.toUpperCase();
            }

            @Override
            public int number() {
                return 3;
            }
        };
        Counter proxy = ReflectProxy.newProxy(Counter.class, (p, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return method.getName().equals("equals")
                        ? p == (args != null && args.length > 0 ? args[0] : null)
                        : method.getName().equals("hashCode")
                                ? System.identityHashCode(p)
                                : "CounterProxy";
            }
            return method.invoke(delegate, args);
        });

        assertEquals("ABC", proxy.call("abc"));
        assertEquals(3, proxy.number());
        assertEquals("CounterProxy", proxy.toString());
        assertEquals(proxy, proxy);
        IllegalStateException error =
                assertThrows(IllegalStateException.class, () -> proxy.call("boom"));
        assertEquals("delegate failure", error.getMessage());
    }

    @Test
    void productionSourcesUseSharedReflectToolkit() throws IOException {
        Path root = Files.isDirectory(Paths.get("src/main/java"))
                ? Paths.get("src/main/java")
                : Paths.get("extensions/extension/src/main/java");
        List<String> forbidden = List.of(
                "Class.forName(",
                ".getDeclaredField(",
                ".getDeclaredMethod(",
                ".getDeclaredConstructor(",
                ".setAccessible(",
                "Proxy.newProxyInstance(",
                "InvocationHandler");
        List<String> violations = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : paths.filter(p -> p.toString().endsWith(".java")).toList()) {
                String normalized = root.relativize(path).toString().replace('\\', '/');
                if (normalized.startsWith("me/toidicakhia/extension/shared/reflect/")) {
                    continue;
                }
                String code = stripComments(Files.readString(path, StandardCharsets.UTF_8));
                for (String token : forbidden) {
                    if (code.contains(token)) {
                        violations.add(normalized + " contains " + token);
                    }
                }
            }
        }
        assertTrue(violations.isEmpty(),
                "Use me.toidicakhia.extension.shared.reflect instead of raw reflection: " + violations);
    }

    private static String stripComments(String source) {
        StringBuilder out = new StringBuilder(source.length());
        int n = source.length();
        int i = 0;
        while (i < n) {
            char c = source.charAt(i);
            if (c == '/' && i + 1 < n && source.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && source.charAt(i) != '\n') {
                    i++;
                }
            } else if (c == '/' && i + 1 < n && source.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < n && !(source.charAt(i) == '*' && source.charAt(i + 1) == '/')) {
                    i++;
                }
                i += 2;
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }
}
