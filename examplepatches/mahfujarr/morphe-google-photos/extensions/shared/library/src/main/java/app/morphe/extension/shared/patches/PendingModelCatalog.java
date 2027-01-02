package app.morphe.extension.shared.patches;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Bootstrap native MDD lookups without importing the snapshot's downloaded state. */
final class PendingModelCatalog {
    private static final String GROUPS = "gms_icing_mdd_groups";
    private static final String FILES = "gms_icing_mdd_shared_files";
    private static final int BOOKKEEPING = 248813966;
    private static final Pattern ENTRY = Pattern.compile("<string name=\"[^\"]+\">([^<]+)</string>");

    static int register(Context context, Set<String> excluded, Map<String, String> filenames) {
        SharedPreferences groups = context.getSharedPreferences(GROUPS, Context.MODE_PRIVATE);
        SharedPreferences files = context.getSharedPreferences(FILES, Context.MODE_PRIVATE);
        SharedPreferences.Editor groupEditor = groups.edit();
        SharedPreferences.Editor fileEditor = files.edit();
        String owner = context.getPackageName();
        Set<String> added = new HashSet<>();
        long now = System.currentTimeMillis();
        Matcher entries = ENTRY.matcher(MddManifests.MANIFESTS.get(GROUPS + ".xml"));
        while (entries.find()) {
            Group group = new Group(Base64.decode(entries.group(1), Base64.DEFAULT), owner, now);
            if (excluded.contains(group.name) || group.name.contains("promo") || group.expired
                    || group.hashes.isEmpty() || !filenames.keySet().containsAll(group.hashes)) continue;
            String pending = group.key(owner, false);
            if (groups.contains(pending) || groups.contains(group.key(owner, true)) || !added.add(pending)) continue;
            for (String hash : group.hashes) {
                String key = hash + "|0";
                if (!files.contains(key)) {
                    // SharedFile.file_name = 4, file_status = 5 (SUBSCRIBED, never DOWNLOAD_COMPLETE).
                    fileEditor.putString(key, new Message().text(4, filenames.get(hash)).number(5, 1).encode());
                }
            }
            groupEditor.putString(pending, group.data.encode());
        }
        if (!added.isEmpty()) {
            // apply updates the in-process preferences immediately. Publish file references first.
            fileEditor.apply();
            groupEditor.apply();
        }
        return added.size();
    }

    private static final class Group {
        String name;
        boolean expired;
        final Set<String> hashes = new HashSet<>();
        final Message data = new Message();

        Group(byte[] snapshot, String owner, long now) {
            Fields fields = new Fields(snapshot);
            while (fields.next()) {
                switch (fields.field) {
                    case 1: name = fields.text(); break;
                    case 2:
                        Fields file = new Fields(fields.bytes);
                        while (file.next()) if (file.field == 5) hashes.add(file.text());
                        break;
                    case 6: data.text(6, owner); continue;
                    case 11: expired = fields.value > 0 && fields.value <= now / 1000; break;
                    case BOOKKEEPING:
                        // Keep only the new-files timestamp, dropping prior attempts and completion.
                        data.blob(BOOKKEEPING, new Message().number(2, now).toByteArray());
                        continue;
                }
                data.write(snapshot, fields.start, fields.pos - fields.start);
            }
            if (name == null) throw new IllegalArgumentException("Missing MDD group name");
        }

        String key(String owner, boolean downloaded) {
            return new Message().text(1, name).text(2, owner).number(4, downloaded ? 1 : 0).encode();
        }
    }

    // The bundled snapshot contains only varints and length-delimited protobuf fields.
    private static final class Fields {
        final byte[] input;
        int start, pos, field;
        long value;
        byte[] bytes;

        Fields(byte[] input) { this.input = input; }

        boolean next() {
            if (pos == input.length) return false;
            start = pos;
            long tag = read();
            field = (int) (tag >>> 3);
            value = read();
            if ((tag & 7) == 2 && value >= 0 && value <= input.length - pos) {
                bytes = java.util.Arrays.copyOfRange(input, pos, pos + (int) value);
                pos += (int) value;
            } else if ((tag & 7) != 0) {
                throw new IllegalArgumentException("Unsupported MDD field");
            }
            return true;
        }

        String text() { return new String(bytes, StandardCharsets.UTF_8); }

        long read() {
            long n = 0;
            for (int shift = 0; shift < 64 && pos < input.length; shift += 7) {
                int b = input[pos++] & 255;
                n |= (long) (b & 127) << shift;
                if (b < 128) return n;
            }
            throw new IllegalArgumentException("Invalid MDD varint");
        }
    }

    private static final class Message extends ByteArrayOutputStream {
        void varint(long v) {
            while (v > 127) {
                write((int) (v & 127) | 128);
                v >>>= 7;
            }
            write((int) v);
        }

        Message number(int field, long value) {
            varint((long) field << 3);
            varint(value);
            return this;
        }

        Message text(int field, String text) {
            return blob(field, text.getBytes(StandardCharsets.UTF_8));
        }

        Message blob(int field, byte[] bytes) {
            varint(((long) field << 3) | 2);
            varint(bytes.length);
            write(bytes, 0, bytes.length);
            return this;
        }

        String encode() {
            return Base64.encodeToString(toByteArray(), Base64.NO_WRAP | Base64.NO_PADDING);
        }
    }
}
