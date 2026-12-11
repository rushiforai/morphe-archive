// extensions/zalo/src/test/java/app/zaxor/extension/zalo/shared/ZaloReflectCacheTest.java
// Java / Pure JVM JUnit 4 / Concurrency, superclass traversal & negative-cache tests for ZaloReflectCache

package app.zaxor.extension.zalo.shared;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public final class ZaloReflectCacheTest {

    static class ParentFixture {
        @SuppressWarnings("unused")
        private final String inheritedSecret = "kazexor-parent";

        @SuppressWarnings("unused")
        private String computeTag(int count) {
            return "tag-" + count;
        }
    }

    static final class ChildFixture extends ParentFixture {
        public static final String PUBLIC_CONST = "public-ok";
        @SuppressWarnings("unused")
        private final int code;

        private ChildFixture(int code) {
            this.code = code;
        }
    }

    @Before
    public void setUp() {
        ZaloReflectCache.clearForTest();
    }

    @After
    public void tearDown() {
        ZaloReflectCache.clearForTest();
    }

    @Test
    public void resolvesAndCachesInheritedPrivateFieldsMethodsConstructorsAndNegativeMisses() throws Exception {
        Constructor<?> ctor = ZaloReflectCache.findConstructor(ChildFixture.class, int.class);
        assertNotNull(ctor);
        assertSame(ctor, ZaloReflectCache.findConstructor(ChildFixture.class, int.class));

        Object instance = ctor.newInstance(42);
        assertEquals("kazexor-parent", ZaloReflectCache.readField(instance, "inheritedSecret"));
        assertEquals(42, ZaloReflectCache.readField(instance, "code"));

        Field f1 = ZaloReflectCache.findField(ChildFixture.class, "inheritedSecret");
        Field f2 = ZaloReflectCache.findField(ChildFixture.class, "inheritedSecret");
        assertNotNull(f1);
        assertSame(f1, f2);

        Field pub = ZaloReflectCache.findPublicField(ChildFixture.class, "PUBLIC_CONST");
        assertNotNull(pub);
        assertEquals("public-ok", pub.get(null));

        Method m1 = ZaloReflectCache.findMethod(ChildFixture.class, "computeTag", int.class);
        Method m2 = ZaloReflectCache.findMethod(ChildFixture.class, "computeTag", int.class);
        assertNotNull(m1);
        assertSame(m1, m2);
        assertEquals("tag-7", m1.invoke(instance, 7));

        // Negative lookups must return null and populate negative sentinel entries
        int beforeMiss = ZaloReflectCache.cachedEntryCountForTest();
        assertNull(ZaloReflectCache.findClass("com.nonexistent.ZaloMissingClass"));
        assertNull(ZaloReflectCache.findField(ChildFixture.class, "doesNotExist"));
        assertNull(ZaloReflectCache.findMethod(ChildFixture.class, "missingMethod", String.class));
        assertNull(ZaloReflectCache.findConstructor(ChildFixture.class, String.class, Boolean.class));
        int afterMiss = ZaloReflectCache.cachedEntryCountForTest();
        assertEquals(beforeMiss + 4, afterMiss);

        // Repeat misses hit negative cache without growing map
        assertNull(ZaloReflectCache.findClass("com.nonexistent.ZaloMissingClass"));
        assertNull(ZaloReflectCache.findField(ChildFixture.class, "doesNotExist"));
        assertEquals(afterMiss, ZaloReflectCache.cachedEntryCountForTest());
    }

    @Test
    public void concurrentLookupsReturnConsistentHandlesWithoutErrors() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(6);
        try {
            List<Callable<Boolean>> tasks = new ArrayList<>();
            for (int i = 0; i < 24; i++) {
                tasks.add(() -> {
                    Constructor<?> ctor = ZaloReflectCache.findConstructor(ChildFixture.class, int.class);
                    Object inst = ctor.newInstance(99);
                    Method m = ZaloReflectCache.findMethod(ChildFixture.class, "computeTag", int.class);
                    return "kazexor-parent".equals(ZaloReflectCache.readField(inst, "inheritedSecret"))
                            && "tag-99".equals(m.invoke(inst, 99))
                            && ZaloReflectCache.findField(ChildFixture.class, "noSuchField") == null;
                });
            }
            for (Future<Boolean> f : pool.invokeAll(tasks)) {
                assertTrue(f.get());
            }
        } finally {
            pool.shutdownNow();
        }
    }
}
