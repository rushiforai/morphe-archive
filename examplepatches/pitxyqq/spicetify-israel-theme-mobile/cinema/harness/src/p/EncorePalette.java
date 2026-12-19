package p;

/** The parts of Encore's palette this app draws with, in fields named as in Spotify. */
public final class EncorePalette {
    public static final class Background {
        public final long c;
        public final long d;

        public Background(long c, long d) {
            this.c = c;
            this.d = d;
        }
    }

    public static final class Text {
        public final long a;
        public final long b;

        public Text(long a, long b) {
            this.a = a;
            this.b = b;
        }
    }

    public static final class Base {
        public final Background a;
        public final Text b;

        public Base(Background a, Text b) {
            this.a = a;
            this.b = b;
        }
    }

    public static final EncorePalette DARK = make();
    public final Base a;

    public EncorePalette(Base a) {
        this.a = a;
    }

    public static EncorePalette make() {
        return new EncorePalette(new Base(new Background(ddp.h(0xFF121212L), ddp.h(0xFF1A1A1AL)),
                new Text(ddp.h(0xFFFFFFFFL), ddp.h(0xFFB3B3B3L))));
    }

    public static EncorePalette advertising() {
        return make();
    }
}
