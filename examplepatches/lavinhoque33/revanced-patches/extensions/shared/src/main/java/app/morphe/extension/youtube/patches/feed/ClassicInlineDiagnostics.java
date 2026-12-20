/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-19.
 */
package app.morphe.extension.youtube.patches.feed;

import androidx.annotation.Nullable;

import com.google.protobuf.ByteString;
import com.google.protobuf.CodedInputStream;
import com.google.protobuf.WireFormat;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ComponentType;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.LockupViewModel;
import app.morphe.extension.youtube.shared.NavigationBar;
import app.morphe.extension.youtube.shared.PlayerType;

/**
 * Builds the debug lines (prefix {@link #PREFIX}) that tell why a lockup converted to the Classic layout
 * does or does not play inline in the feed (issue #191). Every method is called only from a log lambda,
 * so nothing runs while the debug logging is off.
 */
final class ClassicInlineDiagnostics {
    static final String PREFIX = "Classic191: ";

    /**
     * Subscription that fills the inline player state of the Classic template.
     */
    private static final int INLINE_SUBSCRIPTION = 386334484;
    /**
     * Subscription of native Classic elements that the conversion drops (device and app settings).
     */
    private static final int SETTINGS_SUBSCRIPTION = 188490103;
    private static final int MAX_NESTED_DEPTH = 3;
    private static final int MAX_STRING_LENGTH = 48;
    private static final int MAX_LINE_LENGTH = 900;

    private ClassicInlineDiagnostics() {
    }

    /**
     * The line logged once per lockup converted to Classic.
     *
     * @param source      The lockup element as the server sent it.
     * @param templateUri The Classic template uri the converted element gets.
     * @param uriSource   Where the uri was learned from, see {@link #describeUriSource}.
     * @param written     The inline commands written to the converted element.
     */
    static String describeLockup(LockupViewModel lockup, ComponentType source, String templateUri,
                                 String uriSource, ByteString written) {
        StringBuilder line = new StringBuilder(PREFIX).append("lockup id=").append(lockup.getContentId())
                .append(" type=").append(lockup.getContentType());

        ByteString playbackSource = lockup.getPlaybackSource();
        ByteString newer = field(playbackSource, 1);
        line.append(" | 7 arms=").append(fieldNumbers(playbackSource));
        line.append(" 7.1=").append(newer == null ? "absent" : describeNewerCommands(newer));

        ByteString legacy = lockup.getInlinePlayback().getInlinePlayback();
        line.append(" | 6 present=").append(lockup.hasInlinePlayback()).append(" 6.1.len=").append(legacy.size());

        line.append(" | ").append(describeSubscriptions(source.getSubscriptionConfig().toByteString()));

        line.append(" | template=").append(templateUri).append(" via ").append(uriSource);
        line.append(" | written.len=").append(written.size()).append(" from=")
                .append(describeChosenArm(written, newer, legacy));
        line.append(" wroteInlineSubscription=").append(!written.isEmpty());
        line.append(" | now ").append(describeScreen());
        return limit(line);
    }

    /**
     * The line logged for an element of the native Classic layout that is used as the template.
     */
    static String describeElement(String event, String uri, ComponentType element) {
        StringBuilder line = new StringBuilder(PREFIX).append(event).append(" uri=").append(uri);
        line.append(" | inline.len=").append(inlineLength(element));
        line.append(" | ").append(describeSubscriptions(element.getSubscriptionConfig().toByteString()));
        line.append(" | now ").append(describeScreen());
        return limit(line);
    }

    /**
     * The line logged when the learned Classic uri is replaced by the one of the template cache of the app.
     */
    static String describeCacheUri(@Nullable String previous, @Nullable String uri) {
        return PREFIX + "template uri from cache=" + uri + " previous=" + previous + " | now " + describeScreen();
    }

    /**
     * Where the uri of the template came from, with what its element carried.
     */
    static String describeUriSource(boolean fromElement, @Nullable ComponentType element,
                                    @Nullable String screen, @Nullable PlayerType player, long ageMillis) {
        if (!fromElement) {
            return "cache";
        }
        if (element == null) {
            return "element(unknown)";
        }

        return "element(learned on " + screen + "/" + player + " " + ageMillis + "ms ago, inline.len="
                + inlineLength(element) + " "
                + describeSubscriptions(element.getSubscriptionConfig().toByteString()) + ")";
    }

    static String describeScreen() {
        return "nav=" + NavigationBar.getLastAppNavigationEnum() + " player=" + PlayerType.getCurrent();
    }

    private static int inlineLength(ComponentType element) {
        if (!element.getModel().hasVideoWithContextModel()) {
            return -1;
        }

        return element.getModel().getVideoWithContextModel().getData().getInlinePlayback().size();
    }

    private static String describeNewerCommands(ByteString commands) {
        ByteString start = field(commands, 1);
        ByteString stop = field(commands, 2);
        Long disabled = varint(commands, 8);

        return "{fields=" + fieldNumbers(commands)
                + " has1(start)=" + (start != null) + (start != null ? "/" + start.size() + "B" : "")
                + " has2(stop)=" + (stop != null) + (stop != null ? "/" + stop.size() + "B" : "")
                + " f8(disabled)=" + (disabled == null ? "absent" : disabled) + "}";
    }

    private static String describeChosenArm(ByteString written, @Nullable ByteString newer, ByteString legacy) {
        if (written.isEmpty()) {
            return "none";
        }
        if (written.equals(newer)) {
            return "7.1";
        }

        return written.equals(legacy) ? "6.1" : "other";
    }

    private static String describeSubscriptions(ByteString config) {
        ByteString inline = field(config, INLINE_SUBSCRIPTION);
        ByteString settings = field(config, SETTINGS_SUBSCRIPTION);

        return "subs=" + fieldNumbers(config)
                + " 386334484=" + (inline == null ? "absent" : dump(inline))
                + " 188490103=" + (settings == null ? "absent" : dump(settings));
    }

    private static String limit(StringBuilder line) {
        if (line.length() > MAX_LINE_LENGTH) {
            line.setLength(MAX_LINE_LENGTH);
            line.append("...");
        }

        return line.toString();
    }

    /**
     * @return The bytes of the first length-delimited field with the number, or null if absent.
     */
    @Nullable
    private static ByteString field(ByteString message, int number) {
        try {
            CodedInputStream input = message.newCodedInput();
            while (!input.isAtEnd()) {
                final int tag = input.readTag();
                if (tag == 0) {
                    return null;
                }

                if (WireFormat.getTagFieldNumber(tag) == number
                        && WireFormat.getTagWireType(tag) == WireFormat.WIRETYPE_LENGTH_DELIMITED) {
                    return input.readBytes();
                }
                input.skipField(tag);
            }
        } catch (IOException ex) {
            // Not a message of the expected shape.
        }

        return null;
    }

    /**
     * @return The value of the first varint field with the number, or null if absent.
     */
    @Nullable
    private static Long varint(ByteString message, int number) {
        try {
            CodedInputStream input = message.newCodedInput();
            while (!input.isAtEnd()) {
                final int tag = input.readTag();
                if (tag == 0) {
                    return null;
                }

                if (WireFormat.getTagFieldNumber(tag) == number
                        && WireFormat.getTagWireType(tag) == WireFormat.WIRETYPE_VARINT) {
                    return input.readInt64();
                }
                input.skipField(tag);
            }
        } catch (IOException ex) {
            // Not a message of the expected shape.
        }

        return null;
    }

    /**
     * @return The numbers of the fields of the message, in order and without repeats.
     */
    private static List<Integer> fieldNumbers(ByteString message) {
        List<Integer> numbers = new ArrayList<>();
        try {
            CodedInputStream input = message.newCodedInput();
            while (!input.isAtEnd()) {
                final int tag = input.readTag();
                if (tag == 0) {
                    break;
                }

                Integer number = WireFormat.getTagFieldNumber(tag);
                if (!numbers.contains(number)) {
                    numbers.add(number);
                }
                input.skipField(tag);
            }
        } catch (IOException ex) {
            numbers.add(-1);
        }

        return numbers;
    }

    /**
     * Prints a message without its schema: varints as numbers, printable bytes as text,
     * other bytes as a nested message or as their length.
     */
    private static String dump(ByteString message) {
        StringBuilder out = new StringBuilder();
        out.append('{');
        if (!appendFields(message.toByteArray(), MAX_NESTED_DEPTH, out)) {
            out.append("unparsable ").append(message.size()).append('B');
        }

        return out.append('}').toString();
    }

    private static boolean appendFields(byte[] data, int depth, StringBuilder out) {
        StringBuilder fields = new StringBuilder();
        try {
            CodedInputStream input = CodedInputStream.newInstance(data);
            while (!input.isAtEnd()) {
                final int tag = input.readTag();
                if (tag == 0) {
                    return false;
                }

                if (fields.length() > 0) {
                    fields.append(',');
                }
                fields.append(WireFormat.getTagFieldNumber(tag)).append('=');
                switch (WireFormat.getTagWireType(tag)) {
                    case WireFormat.WIRETYPE_VARINT -> fields.append(input.readInt64());
                    case WireFormat.WIRETYPE_FIXED32 -> fields.append("f32:").append(input.readFixed32());
                    case WireFormat.WIRETYPE_FIXED64 -> fields.append("f64:").append(input.readFixed64());
                    case WireFormat.WIRETYPE_LENGTH_DELIMITED -> appendBytes(input.readByteArray(), depth, fields);
                    default -> {
                        return false;
                    }
                }
            }
        } catch (IOException ex) {
            return false;
        }

        out.append(fields);
        return true;
    }

    private static void appendBytes(byte[] bytes, int depth, StringBuilder out) {
        if (bytes.length == 0) {
            out.append("{}");
            return;
        }

        if (isPrintable(bytes)) {
            out.append('"').append(new String(bytes, 0, Math.min(bytes.length, MAX_STRING_LENGTH),
                    java.nio.charset.StandardCharsets.US_ASCII));
            out.append(bytes.length > MAX_STRING_LENGTH ? "...\"" : "\"");
            return;
        }

        if (depth > 0) {
            StringBuilder nested = new StringBuilder();
            if (appendFields(bytes, depth - 1, nested)) {
                out.append('{').append(nested).append('}');
                return;
            }
        }
        out.append(bytes.length).append('B');
    }

    private static boolean isPrintable(byte[] bytes) {
        for (byte value : bytes) {
            if (value < 0x20 || value > 0x7e) {
                return false;
            }
        }

        return true;
    }
}
