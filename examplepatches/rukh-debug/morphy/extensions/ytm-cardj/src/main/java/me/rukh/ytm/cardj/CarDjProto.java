package me.rukh.ytm.cardj;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Minimal zero-dependency protobuf encoder for YouTube Music's QueueAddEndpoint Command.
 *
 * Wire schema (InnerTube Command extension):
 *   Command {
 *     [field 163_162_354] QueueAddEndpoint {
 *       [field 1] QueueTarget {
 *         [field 1] videoId: string
 *       }
 *       [field 2] queueInsertPosition: varint (1 = PLAY_NEXT, 2 = INSERT_AT_END)
 *     }
 *   }
 */
public final class CarDjProto {

    private static final int WIRE_VARINT = 0;
    private static final int WIRE_LENGTH_DELIMITED = 2;

    private static final int QUEUE_ADD_ENDPOINT_FIELD = 163_162_354;
    private static final int QUEUE_TARGET_FIELD = 1;
    private static final int VIDEO_ID_FIELD = 1;
    private static final int QUEUE_INSERT_POSITION_FIELD = 2;

    private static final int INSERT_AFTER_CURRENT_VIDEO = 1;
    private static final int INSERT_AT_END = 2;

    private CarDjProto() {}

    public static boolean isValidVideoId(String videoId) {
        if (videoId == null || videoId.length() != 11) {
            return false;
        }
        for (int i = 0; i < 11; i++) {
            char c = videoId.charAt(i);
            boolean ok = (c >= 'A' && c <= 'Z')
                    || (c >= 'a' && c <= 'z')
                    || (c >= '0' && c <= '9')
                    || c == '-'
                    || c == '_';
            if (!ok) return false;
        }
        return true;
    }

    public static byte[] encodeQueueAdd(String videoId, boolean playNext) {
        if (!isValidVideoId(videoId)) {
            throw new IllegalArgumentException("Invalid YouTube videoId: " + videoId);
        }

        ByteArrayOutputStream target = new ByteArrayOutputStream(16);
        writeString(target, VIDEO_ID_FIELD, videoId);

        ByteArrayOutputStream endpoint = new ByteArrayOutputStream(24);
        writeBytes(endpoint, QUEUE_TARGET_FIELD, target.toByteArray());
        writeVarintField(endpoint, QUEUE_INSERT_POSITION_FIELD, playNext ? INSERT_AFTER_CURRENT_VIDEO : INSERT_AT_END);

        ByteArrayOutputStream command = new ByteArrayOutputStream(32);
        writeBytes(command, QUEUE_ADD_ENDPOINT_FIELD, endpoint.toByteArray());
        return command.toByteArray();
    }

    private static void writeString(ByteArrayOutputStream out, int fieldNumber, String value) {
        writeBytes(out, fieldNumber, value.getBytes(StandardCharsets.UTF_8));
    }

    private static void writeBytes(ByteArrayOutputStream out, int fieldNumber, byte[] bytes) {
        writeTag(out, fieldNumber, WIRE_LENGTH_DELIMITED);
        writeRawVarint(out, bytes.length);
        out.write(bytes, 0, bytes.length);
    }

    private static void writeVarintField(ByteArrayOutputStream out, int fieldNumber, int value) {
        writeTag(out, fieldNumber, WIRE_VARINT);
        writeRawVarint(out, value);
    }

    private static void writeTag(ByteArrayOutputStream out, int fieldNumber, int wireType) {
        writeRawVarint(out, ((long) fieldNumber << 3) | wireType);
    }

    private static void writeRawVarint(ByteArrayOutputStream out, long value) {
        long v = value;
        while ((v & ~0x7FL) != 0L) {
            out.write((int) ((v & 0x7FL) | 0x80L));
            v >>>= 7;
        }
        out.write((int) v);
    }
}
