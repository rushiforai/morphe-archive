package app.schweizerle.extension.beeper;

/** What the chat stage needs from the stand-ins in tools/fakes. */
public interface BeeperFakes {
    Object modifier();
    int lastColor();
    Object date(long time);
    Object message(long time);
    /** A reaction with the message it belongs to, its emoji and when it was sent. */
    Object reaction(String message, String emoji, long time);
    /** Coordinates that fail like Compose's once the element has left the screen. */
    Object coordinates(java.util.function.BooleanSupplier attached);
    /** Hands coordinates to the callback the last modifier got. */
    void place(Object coordinates);
    long brush(Object brush);
}
