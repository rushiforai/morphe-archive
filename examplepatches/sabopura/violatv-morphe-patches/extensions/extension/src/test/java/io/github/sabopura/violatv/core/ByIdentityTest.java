package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Map;

import org.junit.Test;

/** Values by the identity of their keys, held weakly. */
public class ByIdentityTest {
    /** A key equal by a field that changes afterwards, as Twitch's data classes are. */
    static final class Changing {
        String field;

        @Override
        public boolean equals(Object other) {
            return other instanceof Changing && java.util.Objects.equals(field, ((Changing) other).field);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hashCode(field);
        }
    }

    @Test
    public void aKeyIsFoundByItselfThoughItsHashChangedAndNotByAnEqualOne() {
        ByIdentity<String> held = new ByIdentity<>();
        Changing key = new Changing();
        held.put(key, "a");
        key.field = "written later";
        assertEquals("a", held.get(key));
        Changing equal = new Changing();
        equal.field = "written later";
        assertNull("an equal key is another key", held.get(equal));
        held.put(equal, "b");
        assertEquals("a", held.get(key));
        assertEquals("b", held.get(equal));
        held.put(key, "c");
        assertEquals("c", held.get(key));
    }

    @Test
    public void noKeyHoldsNothing() throws ReflectiveOperationException {
        ByIdentity<String> held = new ByIdentity<>();
        held.put(null, "a");
        assertNull(held.get(null));
        held.remove(null);
        held.remove(new Object());
        Object first = new Object();
        Object second = new Object();
        held.put(first, "one");
        // Inject a synthetic hash-bucket sibling to exercise non-empty bucket retention on remove().
        java.lang.reflect.Field field = ByIdentity.class.getDeclaredField("keys");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, java.util.List<Object>> rawKeys = (Map<Integer, java.util.List<Object>>) field.get(held);
        held.put(second, "two");
        int firstHash = System.identityHashCode(first);
        int secondHash = System.identityHashCode(second);
        if (firstHash != secondHash) {
            rawKeys.get(firstHash).addAll(rawKeys.remove(secondHash));
        }
        held.remove(new Object());
        held.remove(first);
        assertNull(held.get(first));
        rawKeys.clear();
        held.put(first, "again");
        held.remove(first);
        assertNull(held.get(first));
    }

    @Test
    public void theKeysAreLetGoWhenCollected() throws InterruptedException, ReflectiveOperationException {
        ByIdentity<Long> held = new ByIdentity<>();
        Object kept = new Object();
        held.put(kept, 5L);
        held.put(kept, 6L);
        assertEquals(Long.valueOf(6), held.get(kept));
        assertNull(held.get(new Object()));
        held.put(new Object(), 7L);
        java.lang.reflect.Field field = ByIdentity.class.getDeclaredField("keys");
        field.setAccessible(true);
        Map<?, ?> keys = (Map<?, ?>) field.get(held);
        for (int i = 0; i < 100 && keys.size() > 1; i++) {
            System.gc();
            Thread.sleep(10);
            held.get(kept);
        }
        assertEquals("the collected key is let go", 1, keys.size());
        assertEquals(Long.valueOf(6), held.get(kept));
    }
}
