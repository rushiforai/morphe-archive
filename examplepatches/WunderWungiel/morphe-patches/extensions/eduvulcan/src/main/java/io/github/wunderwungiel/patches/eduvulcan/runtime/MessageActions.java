package io.github.wunderwungiel.patches.eduvulcan.runtime;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.github.wunderwungiel.patches.eduvulcan.runtime.SessionException.Reason;
import java.util.ArrayList;
import java.util.List;

/**
 * Changes messages on the web. Each change first finds the message, writes only what differs and succeeds only once the
 * web shows the wanted state, because the app replaces its own row from a later sync.
 */
final class MessageActions {
    private MessageActions() { }

    static void markRead(WebSession session, String box, String key) throws Exception {
        setFlag(session, box, key, WebFolder.RECEIVED, "przeczytana", true, "api/WiadomoscSzczegoly");
    }

    static void setImportance(WebSession session, String box, String key, boolean wanted) throws Exception {
        setFlag(session, box, key, WebFolder.RECEIVED, "wazna", wanted, "api/WiadomoscWazna");
    }

    static void withdraw(WebSession session, String box, String key) throws Exception {
        setFlag(session, box, key, WebFolder.SENT, "wycofana", true, "api/WiadomoscWycofaj");
    }

    /** Status 2 moves to the trash, 3 removes from it. A batch must hold one status. */
    static void remove(WebSession session, String box, List<JsonObject> items, List<String> keys) throws Exception {
        int status = items.get(0).get("Status").getAsInt();
        if (status != 2 && status != 3) throw new UnsupportedOperationException();
        for (JsonObject item : items) if (item.get("Status").getAsInt() != status) throw new SessionException(Reason.UNAVAILABLE);
        boolean toTrash = status == 2;
        WebFolder.Lookup trash = WebFolder.DELETED.find(session, box, keys);
        List<String> pending = new ArrayList<>(keys);
        if (toTrash) pending.removeAll(trash.rows.keySet());
        else pending.retainAll(trash.rows.keySet());
        if (!toTrash && pending.size() < keys.size()) requireGone(session, box, keys, trash);
        // An earlier attempt whose answer was lost has already done the rest.
        if (pending.isEmpty()) return;
        JsonArray body = new JsonArray();
        for (String key : pending) body.add(key);
        session.write("POST", toTrash ? "api/MoveTrash" : "api/Delete", body);
        int left = WebFolder.DELETED.find(session, box, pending).rows.size();
        if (left != (toTrash ? pending.size() : 0)) throw new SessionException(Reason.UNAVAILABLE);
    }

    /** Messages missing from the trash count as deleted only if every folder was read to its end without them. */
    private static void requireGone(WebSession session, String box, List<String> keys, WebFolder.Lookup trash) throws Exception {
        List<String> missing = new ArrayList<>(keys);
        missing.removeAll(trash.rows.keySet());
        if (!trash.whole || !absent(WebFolder.RECEIVED.find(session, box, missing)) ||
            !absent(WebFolder.SENT.find(session, box, missing))) throw new SessionException(Reason.UNAVAILABLE);
    }

    private static boolean absent(WebFolder.Lookup lookup) {
        return lookup.whole && lookup.rows.isEmpty();
    }

    /** The web only toggles importance, so the current value must decide whether to write. */
    private static void setFlag(WebSession session, String box, String key, WebFolder folder, String flag, boolean wanted,
        String path) throws Exception {
        if (flag(session, box, key, folder, flag) == wanted) return;
        JsonObject body = new JsonObject();
        body.addProperty("apiGlobalKey", key);
        session.write("PUT", path, body);
        if (flag(session, box, key, folder, flag) != wanted) throw new SessionException(Reason.UNAVAILABLE);
    }

    private static boolean flag(WebSession session, String box, String key, WebFolder folder, String flag) throws Exception {
        JsonObject row = folder.find(session, box, key);
        if (row == null) throw new SessionException(Reason.UNAVAILABLE);
        return MessageMapper.flag(row, flag);
    }
}
