package app.voidhack.extension.applemusic.shared;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class MusicReflectionTest {
    public static final class Row {
        private final int width;
        private final boolean active;

        public Row(int width, boolean active) {
            this.width = width;
            this.active = active;
        }

        public float slide(float progress) {
            return active ? width * progress : 0f;
        }

        public static double sum(double value, long offset, short count, byte step, char code) {
            return value + offset + count * step + code;
        }
    }

    @Test public void matchesBoxedArgumentsForAllPrimitiveTypes() throws ReflectiveOperationException {
        Object row = MusicReflection.create(Row.class.getName(), 8, true);
        assertEquals(2f, MusicReflection.call(row, "slide", 0.25f));
        assertEquals(72.5, MusicReflection.invoke(Row.class.getName(), "sum", 0.5, 1L, (short) 2, (byte) 3, 'A'));
    }

    @Test public void rejectsNullAndIncompatiblePrimitiveArguments() {
        Row row = new Row(8, true);
        assertThrows(NoSuchMethodException.class, () -> MusicReflection.call(row, "slide", (Object) null));
        assertThrows(NoSuchMethodException.class, () -> MusicReflection.call(row, "slide", 0.25));
    }
}
