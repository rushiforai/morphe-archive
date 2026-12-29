/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6268
 * Copyright (C) 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.extension.youtube.patches.ghostplay;

import androidx.annotation.Nullable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import app.morphe.extension.youtube.patches.utils.ProtoNode;

/** Only opens known InnerTube messages. Search terms, continuation tokens and player data stay opaque. */
final class GhostRequestBody {
    private static final int CONTEXT = 1;
    private static final int CLIENT = 1;
    private static final int AUTH_REQUIRED = 107;
    private static final int USER = 3;
    private static final int ON_BEHALF_OF_USER = 3;
    private static final int PLAYER_REQUEST = 2;
    private static final int NEXT_REQUEST = 3;
    private static final int VIDEO_ID = 2;
    private static final int CONTINUATION = 8;
    private static final int TOKEN_TYPE = 3;
    private static final long COMMENTS = 6;

    private final List<ProtoNode> fields;
    private final boolean gzip;

    private GhostRequestBody(List<ProtoNode> fields, boolean gzip) {
        this.fields = fields;
        this.gzip = gzip;
    }

    @Nullable
    static GhostRequestBody parse(@Nullable byte[] body) {
        if (body == null || body.length == 0) return null;

        boolean gzip = body.length >= 2 && body[0] == 0x1f && body[1] == (byte) 0x8b;
        if (gzip) {
            try (var input = new GZIPInputStream(new ByteArrayInputStream(body));
                 var output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                for (int count; (count = input.read(buffer)) != -1; ) output.write(buffer, 0, count);
                body = output.toByteArray();
            } catch (IOException ignored) {
                return null;
            }
        }

        List<ProtoNode> fields = ProtoNode.parseShallow(body);
        return fields == null ? null : new GhostRequestBody(fields, gzip);
    }

    @Nullable
    String videoId(boolean nested) {
        List<ProtoNode> player = fields;
        if (nested) {
            ProtoNode request = ProtoNode.field(fields, PLAYER_REQUEST);
            if (request == null) return null;
            player = request.parseChildren();
        }

        ProtoNode field = ProtoNode.field(player, VIDEO_ID);
        if (field == null || !field.isLengthDelimited()) return null;
        String id = field.decodeUtf8();
        return GhostPlayPatch.validVideoId(id) ? id : null;
    }

    boolean isPlaylistStart(boolean nested) {
        List<ProtoNode> next = fields;
        if (nested) {
            ProtoNode request = ProtoNode.field(fields, NEXT_REQUEST);
            if (request == null) return false;
            next = request.parseChildren();
        }
        ProtoNode playlist = ProtoNode.field(next, 4);
        return playlist != null && playlist.isLengthDelimited() && playlist.hasPayload()
                && ProtoNode.field(next, VIDEO_ID) == null && ProtoNode.field(next, CONTINUATION) == null;
    }

    /** Comments share /next with watch pages. Only a recognized comments token is an account action. */
    boolean isCommentsContinuation() {
        if (ProtoNode.field(fields, VIDEO_ID) != null) return false;
        ProtoNode continuation = ProtoNode.field(fields, CONTINUATION);
        if (continuation == null || !continuation.isLengthDelimited()) return false;

        try {
            String token = continuation.decodeUtf8().replace("%3D", "");
            List<ProtoNode> decoded = ProtoNode.parseShallow(Base64.getUrlDecoder().decode(token));
            if (decoded == null) return false;
            ProtoNode type = ProtoNode.field(decoded, TOKEN_TYPE);
            return type != null && Long.valueOf(COMMENTS).equals(type.getVarint());
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    /** A request without credentials must not still require authentication or name a Brand Account. */
    byte[] anonymize(byte[] original, boolean nestedPlayer, boolean nestedNext) {
        removeAccount(fields);
        if (nestedPlayer) {
            for (ProtoNode field : fields) {
                int number = field.getFieldNumber();
                if (number == PLAYER_REQUEST || (nestedNext && number == NEXT_REQUEST)) {
                    removeAccount(field.parseChildren());
                }
            }
        }
        if (!ProtoNode.isModified(fields)) return original;

        try {
            byte[] result = ProtoNode.write(fields);
            if (!gzip) return result;

            var bytes = new ByteArrayOutputStream(original.length);
            try (var output = new GZIPOutputStream(bytes)) {
                output.write(result);
            }
            return bytes.toByteArray();
        } catch (IOException ignored) {
            return original;
        }
    }

    private static void removeAccount(List<ProtoNode> request) {
        for (ProtoNode field : request) {
            if (field.getFieldNumber() != CONTEXT) continue;
            for (ProtoNode part : field.parseChildren()) {
                int number = part.getFieldNumber();
                if (number != CLIENT && number != USER) continue;

                int target = number == CLIENT ? AUTH_REQUIRED : ON_BEHALF_OF_USER;
                List<ProtoNode> children = part.parseChildren();
                for (int i = children.size() - 1; i >= 0; i--) {
                    ProtoNode child = children.get(i);
                    if (child.getFieldNumber() == target) child.remove();
                }
            }
        }
    }
}
