/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-19.
 */
package app.morphe.extension.youtube.patches.feed;

import androidx.annotation.Nullable;

import com.google.protobuf.ByteString;
import com.google.protobuf.CodedOutputStream;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ComponentType;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.VideoWithContextStyle;

/**
 * The model of every native Classic video has fields that the converted videos did not have: a block of flags,
 * the entity key of the app settings, three more flags and the client of the card. Without them a converted
 * video that is scrolled into view did not start the inline player, which only the native elements and the
 * first card did (issue #191). The layout of the native element, which has the same values in every video,
 * is copied here.
 */
final class ClassicNativeFields {
    /**
     * Fields of the model of the video, that of the Classic template, see VideoWithContextModel.
     */
    private static final int MODEL_FIELD = 5;
    private static final int DATA_FIELD = 18;

    private static final int FLAGS_FIELD = 7;
    private static final int APP_SETTINGS_FIELD = 14;
    private static final int PLAYBACK_FLAG_FIELD = 19;
    private static final int FLAG_FIELD_20 = 20;
    private static final int CLIENT_FIELD = 24;
    private static final int FLAG_FIELD_39 = 39;

    /**
     * Entity key of the app settings, the same one that the subscription of the native element has.
     */
    private static final String APP_SETTINGS_KEY = "Eh5hcHBfc2V0dGluZ3NfZW50aXR5X2lkZW50aWZpZXIgowIoAQ%3D%3D";
    /**
     * Fields of the block of flags that the native elements turn on, and the one that they turn off.
     */
    private static final int[] FLAGS_ON = {1, 3, 29, 39, 56, 73, 76, 91, 92};
    private static final int FLAG_OFF = 4;
    private static final int DECORATED_AVATAR = VideoWithContextStyle.SHOWDECORATEDAVATAR_FIELD_NUMBER;

    /**
     * Path of the inline commands to the client that the card sends, and the fields of the client that
     * the card has: time, screen and place, but not the field that the commands have after them.
     */
    private static final int[] COMMAND_CLIENT_PATH = {6, 1, 217165905, 37, 1, 2};
    private static final int[] CLIENT_FIELDS = {1, 2, 4};
    private static final int CLIENT_UNKNOWN_FIELD = 3;

    private ClassicNativeFields() {
    }

    /**
     * @param modelField Field of the Classic model in the model of the component, 232954548 on YouTube 21.49.
     * @return The converted component with the fields of the native model, or the component as it is
     * if the fields cannot be written.
     */
    static ComponentType apply(ComponentType converted, int modelField) {
        ByteString data = RawProto.at(converted.toByteString(), MODEL_FIELD, modelField, DATA_FIELD);
        if (data == null) {
            return converted;
        }

        try {
            byte[] bytes = RawProto.setField(converted.toByteArray(), new int[] {MODEL_FIELD, modelField},
                    DATA_FIELD, withNativeFields(data.toByteArray()));

            return ComponentType.parseFrom(bytes);
        } catch (IOException ex) {
            return converted;
        }
    }

    /**
     * @return The data of the video with the fields of the native one that it lacks.
     */
    static byte[] withNativeFields(byte[] data) throws IOException {
        ByteString source = ByteString.copyFrom(data);
        ByteString style = RawProto.field(source, FLAGS_FIELD);
        boolean decorated = style != null && Long.valueOf(1).equals(RawProto.varint(style, DECORATED_AVATAR));
        byte[] result = RawProto.setField(data, new int[0], FLAGS_FIELD, flags(decorated));
        result = RawProto.setField(result, new int[0], APP_SETTINGS_FIELD,
                APP_SETTINGS_KEY.getBytes(StandardCharsets.US_ASCII));
        result = RawProto.setVarint(result, new int[0], PLAYBACK_FLAG_FIELD, 1);
        result = RawProto.setVarint(result, new int[0], FLAG_FIELD_20, 0);
        result = RawProto.setVarint(result, new int[0], FLAG_FIELD_39, 0);

        byte[] client = client(source);
        if (client != null) {
            result = RawProto.setField(result, new int[0], CLIENT_FIELD, client);
        }

        return result;
    }

    private static byte[] flags(boolean decorated) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(FLAGS_ON.length * 2 + 2);
        CodedOutputStream writer = CodedOutputStream.newInstance(out);
        for (int flag : FLAGS_ON) {
            writer.writeUInt32(flag, 1);
        }
        writer.writeUInt32(FLAG_OFF, 0);
        if (decorated) {
            writer.writeBool(DECORATED_AVATAR, true);
        }
        writer.flush();

        return out.toByteArray();
    }

    /**
     * @return The client of the card, made of the client of the inline commands, or null if they have none.
     */
    @Nullable
    private static byte[] client(ByteString data) throws IOException {
        ByteString source = RawProto.at(data, COMMAND_CLIENT_PATH);
        if (source == null) {
            return null;
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream(source.size());
        out.write(RawProto.copyFields(source.toByteArray(), CLIENT_FIELDS));
        CodedOutputStream writer = CodedOutputStream.newInstance(out);
        writer.writeUInt32(CLIENT_UNKNOWN_FIELD, 0);
        writer.flush();

        return out.toByteArray();
    }
}
