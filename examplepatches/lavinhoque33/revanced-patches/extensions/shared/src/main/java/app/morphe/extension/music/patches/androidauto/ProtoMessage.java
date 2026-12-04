/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3852
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-02: outline a response without reading it.
 * Modified by lavinhoque33, 2026-10-24: ported to the RVX fork (fork extension, version check and utility
 * packages; skipped with a warning before YouTube Music 9.15, where the Android Auto classes differ).
 */

package app.morphe.extension.music.patches.androidauto;

import com.google.protobuf.CodedInputStream;
import com.google.protobuf.WireFormat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Reads protobuf fields on demand. Absent fields return empty values or zero for varints.
 * Field reads throw {@link IllegalArgumentException} for detected malformed wire data, unsupported wire types,
 * unexpected wire types for requested fields, or repeated singular fields.
 * Nested message contents are inspected only when their fields are read.
 */
final class ProtoMessage {
    private static final int WIRE_VARINT = WireFormat.WIRETYPE_VARINT;
    private static final int WIRE_FIXED64 = WireFormat.WIRETYPE_FIXED64;
    static final int WIRE_LENGTH_DELIMITED = WireFormat.WIRETYPE_LENGTH_DELIMITED;
    private static final int WIRE_FIXED32 = WireFormat.WIRETYPE_FIXED32;
    static final ProtoMessage EMPTY = new ProtoMessage(new byte[0]);
    private static final int OUTLINE_LIMIT = 1500;
    private final byte[] data;
    private final int start;
    private final int end;

    ProtoMessage(byte[] data) { this(data, 0, data.length); }

    private ProtoMessage(byte[] data, int start, int end) {
        this.data = data;
        this.start = start;
        this.end = end;
    }

    boolean isEmpty() { return start == end; }
    String utf8Text() { return new String(data, start, end - start, StandardCharsets.UTF_8); }
    String stringField(int fieldNumber) { return messageField(fieldNumber).utf8Text(); }
    byte[] serializedBytes() { return Arrays.copyOfRange(data, start, end); }

    ProtoMessage messagePath(int... fieldNumbers) {
        ProtoMessage nestedMessage = this;
        for (int fieldNumber : fieldNumbers) nestedMessage = nestedMessage.messageField(fieldNumber);
        return nestedMessage;
    }

    ProtoMessage messageField(int fieldNumber) {
        return messageField(fieldNumber, WIRE_LENGTH_DELIMITED);
    }

    private ProtoMessage messageField(int fieldNumber, int wireType) {
        List<ProtoMessage> matches = repeatedMessageField(fieldNumber, wireType);
        if (matches.size() > 1) throw new IllegalArgumentException("Repeated singular field: " + fieldNumber);
        return matches.isEmpty() ? EMPTY : matches.get(0);
    }

    long varintField(int fieldNumber) {
        ProtoMessage field = messageField(fieldNumber, WIRE_VARINT);
        if (field.isEmpty()) return 0;
        try {
            return CodedInputStream.newInstance(data, field.start, field.end - field.start).readRawVarint64();
        } catch (IOException ex) {
            throw new IllegalArgumentException("Invalid protobuf response", ex);
        }
    }

    List<ProtoMessage> repeatedMessageField(int fieldNumber) {
        return repeatedMessageField(fieldNumber, WIRE_LENGTH_DELIMITED);
    }

    private List<ProtoMessage> repeatedMessageField(int fieldNumber, int expectedWireType) {
        List<ProtoMessage> matches = new ArrayList<>();
        CodedInputStream input = CodedInputStream.newInstance(data, start, end - start);
        try {
            for (int tag; (tag = input.readTag()) != 0;) {
                int currentFieldNumber = WireFormat.getTagFieldNumber(tag);
                int wireType = WireFormat.getTagWireType(tag);
                if (currentFieldNumber == fieldNumber && wireType != expectedWireType)
                    throw new IllegalArgumentException("Unexpected protobuf field type");
                int valueStart = start + input.getTotalBytesRead();
                if (wireType == WIRE_LENGTH_DELIMITED) {
                    int length = input.readRawVarint32();
                    valueStart = start + input.getTotalBytesRead();
                    input.skipRawBytes(length);
                } else if (wireType == WIRE_VARINT || wireType == WIRE_FIXED64 || wireType == WIRE_FIXED32) {
                    input.skipField(tag);
                } else {
                    throw new IllegalArgumentException("Unsupported protobuf wire type");
                }
                if (currentFieldNumber == fieldNumber)
                    matches.add(new ProtoMessage(data, valueStart, start + input.getTotalBytesRead()));
            }
        } catch (IOException ex) {
            throw new IllegalArgumentException("Invalid protobuf response", ex);
        }
        return matches;
    }

    /** The field numbers of the nested messages, such as {@code 9{58173949{1{58174010{4{49399797}}}}}}, for logs. */
    String outline(int maxDepth) {
        StringBuilder outline = new StringBuilder();
        appendOutline(outline, maxDepth);
        return outline.toString();
    }

    private void appendOutline(StringBuilder outline, int depth) {
        List<Field> fields = lengthDelimitedFields();
        if (fields == null || fields.isEmpty() || depth < 0 || outline.length() > OUTLINE_LIMIT) return;
        outline.append('{');
        for (int i = 0; i < fields.size() && outline.length() <= OUTLINE_LIMIT; i++) {
            if (i > 0) outline.append(',');
            outline.append(fields.get(i).number);
            fields.get(i).value.appendOutline(outline, depth - 1);
        }
        outline.append('}');
    }

    /** The length-delimited fields in wire order, or null when the bytes are not a protobuf message. */
    private List<Field> lengthDelimitedFields() {
        List<Field> fields = new ArrayList<>();
        CodedInputStream input = CodedInputStream.newInstance(data, start, end - start);
        try {
            for (int tag; (tag = input.readTag()) != 0;) {
                int wireType = WireFormat.getTagWireType(tag);
                if (wireType == WIRE_LENGTH_DELIMITED) {
                    int length = input.readRawVarint32();
                    int valueStart = start + input.getTotalBytesRead();
                    input.skipRawBytes(length);
                    fields.add(new Field(WireFormat.getTagFieldNumber(tag),
                            new ProtoMessage(data, valueStart, valueStart + length)));
                } else if (wireType == WIRE_VARINT || wireType == WIRE_FIXED64 || wireType == WIRE_FIXED32) {
                    input.skipField(tag);
                } else {
                    return null;
                }
            }
        } catch (IOException ex) {
            return null;
        }
        return fields;
    }

    private record Field(int number, ProtoMessage value) {
    }
}
