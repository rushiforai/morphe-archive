/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.Before;
import org.junit.Test;

public final class AuroraReflectCacheTest {

    private static class BaseSample {
        private String secret = "base-secret";
        private static final String STATIC_TAG = "kazexor-static";

        private String concat(String suffix) {
            return secret + ":" + suffix;
        }
    }

    private static final class ChildSample extends BaseSample {
        public final int publicCode;

        private ChildSample(int code) {
            this.publicCode = code;
        }

        public static String greet(String name) {
            return "hi-" + name;
        }

        public String publicOnPrivateClass() {
            return "accessible-" + publicCode;
        }
    }

    @Before
    public void reset() {
        AuroraReflectCache.clearForTest();
    }

    @Test
    public void cachesClassHitsAndNegativeMisses() {
        Class<?> found1 = AuroraReflectCache.findClass(String.class.getName());
        Class<?> found2 = AuroraReflectCache.findClass(String.class.getName());
        assertSame(String.class, found1);
        assertSame(found1, found2);

        int beforeMiss = AuroraReflectCache.cachedEntryCountForTest();
        assertNull(AuroraReflectCache.findClass("app.zaxor.nonexistent.MissingType"));
        int afterFirstMiss = AuroraReflectCache.cachedEntryCountForTest();
        assertEquals(beforeMiss + 1, afterFirstMiss);
        assertNull(AuroraReflectCache.findClass("app.zaxor.nonexistent.MissingType"));
        assertEquals(afterFirstMiss, AuroraReflectCache.cachedEntryCountForTest());
    }

    @Test
    public void walksHierarchyAndCachesFieldMethodAndCtor() {
        Constructor<?> ctor = AuroraReflectCache.findConstructor(ChildSample.class, int.class);
        assertNotNull(ctor);
        Object instance = AuroraReflectCache.newInstance(
                ChildSample.class, new Class<?>[] { int.class }, 42);
        assertTrue(instance instanceof ChildSample);

        Field inherited = AuroraReflectCache.findField(ChildSample.class, "secret");
        assertNotNull(inherited);
        assertSame(inherited, AuroraReflectCache.findField(ChildSample.class, "secret"));
        assertEquals("base-secret", AuroraReflectCache.readField(instance, "secret"));
        assertTrue(AuroraReflectCache.writeField(instance, "secret", "updated"));
        assertEquals("updated", AuroraReflectCache.readField(instance, "secret"));
        assertFalse(AuroraReflectCache.writeField(instance, "missingField", "x"));

        assertEquals("kazexor-static", AuroraReflectCache.readStaticField(ChildSample.class, "STATIC_TAG"));

        Field pub = AuroraReflectCache.findPublicField(ChildSample.class, "publicCode");
        assertNotNull(pub);
        assertNull(AuroraReflectCache.findPublicField(ChildSample.class, "secret"));

        Method priv = AuroraReflectCache.findMethod(ChildSample.class, "concat", String.class);
        assertNotNull(priv);
        assertEquals(
                "updated:ok",
                AuroraReflectCache.invoke(instance, "concat", new Class<?>[] { String.class }, "ok"));
        assertEquals(
                "hi-x0r",
                AuroraReflectCache.invokeStatic(
                        ChildSample.class, "greet", new Class<?>[] { String.class }, "x0r"));
        assertEquals("accessible-42", AuroraReflectCache.invoke(instance, "publicOnPrivateClass"));
    }
}
