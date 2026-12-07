package app.morphe.extension.chmate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A bounded list of explicit, category-qualified toggle operations. */
public final class SettingLinkBatch {
    static final int MAX_ITEMS = 8;
    private static final String FIRST = "batch=1";
    public final List<SettingLinkRequest> changes;

    public SettingLinkBatch(List<SettingLinkRequest> changes) {
        if (changes.size() < 2 || changes.size() > MAX_ITEMS)
            throw new IllegalArgumentException("設定は2〜" + MAX_ITEMS + "件選んでください。");
        this.changes = Collections.unmodifiableList(new ArrayList<>(changes));
        Set<String> seen = new HashSet<>();
        for (SettingLinkRequest change : changes) {
            if (change.value == null || change.category.isEmpty()
                    || !change.name.matches("[0-9a-f]{12}")
                    || !seen.add(change.category + ":" + change.name))
                throw new IllegalArgumentException("同じ設定は1回だけ選択してください。");
        }
        if (url().length() > SettingLinkRequest.MAX_URI_LENGTH)
            throw new IllegalArgumentException("リンクが長すぎます。選ぶ設定を減らしてください。");
    }

    static boolean isBatch(String input) {
        int query = input.indexOf('?');
        return query >= 0 && input.startsWith("batch=", query + 1);
    }

    public static SettingLinkBatch parse(String input) {
        try {
            if (input == null || input.length() > SettingLinkRequest.MAX_URI_LENGTH)
                throw new IllegalArgumentException();
            String[] query = SettingLinkRequest.uriQuery(input).split("&", -1);
            if (!FIRST.equals(query[0]) || query.length < 3 || query.length > MAX_ITEMS + 1)
                throw new IllegalArgumentException();
            List<SettingLinkRequest> changes = new ArrayList<>();
            for (int i = 1; i < query.length; i++) {
                if (!query[i].startsWith("set=")) throw new IllegalArgumentException();
                String[] fields = query[i].substring(4).split(":", 3);
                if (fields.length != 3 || !SettingLinkRequest.CATEGORIES.contains(fields[0])
                        || !("1".equals(fields[1]) || "0".equals(fields[1])))
                    throw new IllegalArgumentException();
                changes.add(new SettingLinkRequest(fields[2], fields[0], "1".equals(fields[1])));
            }
            return new SettingLinkBatch(changes);
        } catch (Exception invalid) {
            throw new IllegalArgumentException("対応していない一括設定リンクです。");
        }
    }

    static String settingId(String locator) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(SettingLinkRequest.normalize(locator).getBytes(StandardCharsets.UTF_8));
            StringBuilder id = new StringBuilder(12);
            for (int i = 0; i < 6; i++) {
                id.append(Character.forDigit((digest[i] >>> 4) & 15, 16));
                id.append(Character.forDigit(digest[i] & 15, 16));
            }
            return id.toString();
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
    }

    public String url() {
        StringBuilder url = new StringBuilder(SettingLinkRequest.URI_PREFIX).append(FIRST);
        for (SettingLinkRequest change : changes)
            url.append("&set=").append(change.category).append(':')
                    .append(change.value ? '1' : '0').append(':').append(change.name);
        return url.toString();
    }
}
