package app.czyeru.extension.tiktok.privacy;

import java.util.HashMap;
import java.util.Map;

import app.czyeru.extension.tiktok.SignedInUser;
import app.czyeru.extension.tiktok.privacy.CleanupRunner.End;
import app.czyeru.extension.tiktok.privacy.CleanupRunner.Failure;

/** The two requests that change saved videos outside Account cleanup. Not for the main thread. */
public final class CollectionRequests {
    private static final String MANAGE = "/tiktok/collection/item_archive/manage/v1";
    /** What TikTok's own "add to collection" sends (48.0.2 X.0Iqd.LJI). */
    private static final int ADD = 10;
    /** The one collection type TikTok names in that request. */
    private static final int NAMED_TYPE = 4;

    private CollectionRequests() {
    }

    private static void sameAccount(String uid) throws Failure {
        if (uid == null || !uid.equals(SignedInUser.id())) throw new Failure(End.STOPPED, "the account changed");
    }

    public static void add(String uid, String collection, int type, String video) throws Failure {
        sameAccount(uid);
        if (!video.matches("\\d+")) throw new Failure(End.UNSUPPORTED, "not a video id");
        Map<String, Object> form = new HashMap<>();
        form.put("operation", ADD);
        form.put("item_archive_id", collection);
        form.put("add_ids", "[" + video + "]");
        form.put("collaborative_uids", "");
        if (type == NAMED_TYPE) form.put("biz_type", type);
        form.put("is_immediate_add_after_create", 0);
        send(AccountCleanupSources.favoritesService(), MANAGE, form);
    }

    /** Removes saved videos that no longer exist, and nothing else. */
    public static void removeUnavailable(String uid) throws Failure {
        sameAccount(uid);
        Map<String, Object> query = new HashMap<>();
        // From the start of the list.
        query.put("cursor", 0L);
        send(AccountCleanupSources.unavailableFavoritesService(), AccountCleanupSources.REMOVE_UNAVAILABLE, query);
    }

    private static void send(Object service, String path, Map<String, Object> arguments) throws Failure {
        if (service == null) throw new Failure(End.UNSUPPORTED, "no service for " + path);
        TikTokCalls.checkStatus(TikTokCalls.await(TikTokCalls.call(service, path, null, arguments)));
    }
}
