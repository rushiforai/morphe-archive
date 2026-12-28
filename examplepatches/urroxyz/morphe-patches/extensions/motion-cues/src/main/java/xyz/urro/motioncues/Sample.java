package xyz.urro.motioncues;

import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * One activity reading, decoded from the bytes Play services sends. The app's own copy of Google's
 * classes is renamed and stripped, but this format is shared with Play services and never changes.
 */
final class Sample {
    private static final int OBJECT = 0x4f45, MAX_ACTIVITIES = 64;

    /** Highest confidence, 0-100, seen for each group of activities. */
    final int vehicle, moving;
    /** When the reading was made, on the clock that keeps running while the phone sleeps. */
    final long elapsedMillis;

    Sample(int vehicle, int moving, long elapsedMillis) {
        this.vehicle = vehicle;
        this.moving = moving;
        this.elapsedMillis = elapsedMillis;
    }

    /** Null when the bytes aren't a reading. */
    static Sample decode(byte[] payload) {
        if (payload == null) return null;
        try {
            ByteBuffer in = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
            int end = begin(in), vehicle = -1, moving = 0;
            long elapsed = 0;
            while (in.position() < end) {
                int header = in.getInt(), next = end(in, header);
                if ((header & 0xffff) == 1) {
                    int count = in.getInt();
                    if (count < 0 || count > MAX_ACTIVITIES) return null;
                    vehicle = 0;
                    for (int i = 0; i < count; i++) {
                        if (in.getInt() == 0) continue;
                        int itemEnd = begin(in), type = -1, confidence = 0;
                        while (in.position() < itemEnd) {
                            int field = in.getInt(), fieldEnd = end(in, field);
                            if ((field & 0xffff) == 1) type = in.getInt();
                            else if ((field & 0xffff) == 2) confidence = in.getInt();
                            in.position(fieldEnd);
                        }
                        if (isVehicle(type)) vehicle = Math.max(vehicle, confidence);
                        else if (isMoving(type)) moving = Math.max(moving, confidence);
                    }
                } else if ((header & 0xffff) == 3) elapsed = in.getLong();
                in.position(next);
            }
            return vehicle < 0 ? null : new Sample(vehicle, moving, elapsed);
        } catch (BufferUnderflowException | IllegalArgumentException e) {
            return null;
        }
    }

    /** In a vehicle, or the finer road, rail, two-wheeler and four-wheeler types. */
    private static boolean isVehicle(int type) { return type == 0 || type >= 16 && type <= 19; }
    /** Cycling, on foot, walking or running: whichever it is, the ride is over. */
    private static boolean isMoving(int type) { return type == 1 || type == 2 || type == 7 || type == 8; }

    private static int begin(ByteBuffer in) {
        int header = in.getInt();
        if ((header & 0xffff) != OBJECT) throw new IllegalArgumentException("Not a Play services object");
        return end(in, header);
    }
    private static int end(ByteBuffer in, int header) {
        int size = (header & 0xffff0000) == 0xffff0000 ? in.getInt() : header >>> 16;
        if (size < 0 || size > in.remaining()) throw new IllegalArgumentException("Invalid field size");
        return in.position() + size;
    }
}
