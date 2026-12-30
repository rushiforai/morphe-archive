package app.template.extension.zalo.call;

/** One saved recording as {@link RecordingIndex} keeps it. */
final class CallRecording {
    /** MediaStore row or SAF document. */
    final String uri;
    /** The file's name when it was saved. */
    final String name;
    /** The Zalo account that was on the call. */
    final String account;
    /** Conversation uid: a user id or {@code group_<id>}. */
    final String uid;
    /** Zalo's id of the call, as in its chat message; 0 when unknown. */
    final int callId;
    final boolean video;
    final boolean outgoing;
    /** Epoch ms of the recording, which can start later and end earlier than the call. */
    final long startedAt;
    final long endedAt;
    /** Without pauses; negative when unknown. */
    final long durationMs;

    CallRecording(String uri, String name, String account, String uid, int callId, boolean video, boolean outgoing,
            long startedAt, long endedAt, long durationMs) {
        this.uri = uri;
        this.name = name;
        this.account = account;
        this.uid = uid;
        this.callId = callId;
        this.video = video;
        this.outgoing = outgoing;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.durationMs = durationMs;
    }

    /** Everything but the uri, one field per line; the name is last as only it could hold a line break. */
    String encode() {
        return account + "\n" + uid + (callId == 0 ? "" : "/" + callId) + "\n" + video + "\n" + outgoing + "\n" + startedAt + "\n" + endedAt + "\n"
            + durationMs + "\n" + name;
    }

    /** Null when {@code value} is not an {@link #encode}d recording. */
    static CallRecording decode(String uri, Object value) {
        if (!(value instanceof String)) return null;
        String[] fields = ((String) value).split("\n", 8);
        if (fields.length < 8) return null;
        String[] chat = fields[1].split("/", 2);
        try {
            return new CallRecording(uri, fields[7], fields[0], chat[0],
                chat.length < 2 ? 0 : Integer.parseInt(chat[1]), Boolean.parseBoolean(fields[2]),
                Boolean.parseBoolean(fields[3]), Long.parseLong(fields[4]), Long.parseLong(fields[5]),
                Long.parseLong(fields[6]));
        } catch (NumberFormatException damaged) {
            return null;
        }
    }
}
