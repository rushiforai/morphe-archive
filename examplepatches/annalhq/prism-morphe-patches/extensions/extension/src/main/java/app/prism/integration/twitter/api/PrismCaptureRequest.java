package app.prism.integration.twitter.api;

import java.util.UUID;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** One logical save. Reuse this request after an uncertain outcome to replay the same operation. */
public final class PrismCaptureRequest {
    private static final Pattern PERMALINK = Pattern.compile(
            "https://x\\.com/(?:[A-Za-z0-9_]{1,15}|i/web)/status/[0-9]{1,25}");

    private final UUID operationId;
    private final UUID bookmarkId;
    private final String title;
    private final String permalink;
    private final String savedPayload;
    private final UUID tagId;

    public PrismCaptureRequest(String title, String permalink) {
        this(title, permalink, null);
    }

    PrismCaptureRequest(String title, String permalink, UUID tagId) {
        this(UUID.randomUUID(), UUID.randomUUID(), title, permalink, tagId, null);
    }

    private PrismCaptureRequest(UUID operationId, UUID bookmarkId, String title, String permalink, UUID tagId,
            String savedPayload) {
        if (!validTitle(title)) {
            throw new IllegalArgumentException("Prism requires a nonempty title of at most 500 characters.");
        }
        if (permalink == null || !PERMALINK.matcher(permalink).matches()) {
            throw new IllegalArgumentException("Enter a canonical X post permalink.");
        }
        this.operationId = operationId;
        this.bookmarkId = bookmarkId;
        this.title = title;
        this.permalink = permalink;
        this.tagId = tagId;
        this.savedPayload = savedPayload;
    }

    static PrismCaptureRequest restore(String payload) throws JSONException {
        JSONObject envelope = new JSONObject(payload);
        JSONObject command = envelope.getJSONObject("command");
        if (envelope.getInt("protocolVersion") != 1 || !"extension.bookmark.create".equals(command.getString("type"))) {
            throw new JSONException("Invalid queued Prism command.");
        }
        return new PrismCaptureRequest(UUID.fromString(envelope.getString("operationId")),
                UUID.fromString(command.getString("id")), command.getString("title"), command.getString("url"), null, payload);
    }

    public static boolean validTitle(String title) {
        if (title == null) {
            return false;
        }
        boolean hasText = false;
        int characters = 0;
        for (int i = 0; i < title.length(); ) {
            int codePoint = title.codePointAt(i);
            characters++;
            if (codePoint == 0 || (codePoint >= Character.MIN_SURROGATE && codePoint <= Character.MAX_SURROGATE)
                    || characters > 500) {
                return false;
            }
            hasText |= codePoint != 0xfeff && !Character.isWhitespace(codePoint) && !Character.isSpaceChar(codePoint);
            i += Character.charCount(codePoint);
        }
        return hasText;
    }

    public UUID operationId() {
        return operationId;
    }

    public UUID bookmarkId() {
        return bookmarkId;
    }

    String json() throws JSONException {
        if (savedPayload != null) return savedPayload;
        JSONArray tagIds = new JSONArray();
        if (tagId != null) tagIds.put(tagId.toString());
        JSONObject command = new JSONObject()
                .put("type", "extension.bookmark.create")
                .put("id", bookmarkId.toString())
                .put("kind", "social")
                .put("title", title)
                .put("url", permalink)
                .put("tagIds", tagIds);
        return new JSONObject()
                .put("protocolVersion", 1)
                .put("operationId", operationId.toString())
                .put("command", command)
                .toString();
    }
}
