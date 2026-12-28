import app.schweizerle.extension.beeper.BeeperFakes;

import androidx.compose.ui.layout.LayoutCoordinates;

import java.util.function.BooleanSupplier;

/** Beeper's classes sit in the default package, which named packages cannot import. */
public final class Fakes implements BeeperFakes {
    @Override public Object modifier() {
        return x39.c;
    }

    @Override public int lastColor() {
        return (int) (x38.color >>> 32);
    }

    @Override public Object date(long time) {
        return new yw2(time);
    }

    @Override public Object message(long time) {
        return new lx2() {
            @Override public long j() { return time; }
        };
    }

    @Override public Object reaction(String message, String emoji, long time) {
        return new eza(message, emoji, time);
    }

    @Override public Object coordinates(BooleanSupplier attached) {
        return (LayoutCoordinates) point -> {
            if (!attached.getAsBoolean()) throw new IllegalStateException("isAttached");
            return 0L;
        };
    }

    @Override public void place(Object coordinates) {
        fjh.moved.invoke(coordinates);
    }

    @Override public long brush(Object brush) {
        return ((wkc) brush).a;
    }
}
