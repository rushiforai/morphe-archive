package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import java.util.List;

/**
 * Тела методов этого класса полностью заменяются на этапе патчинга в TrackDownloadPatch.kt,
 * чтобы extension не зависел от R8-имён и внутренних классов SoundCloud.
 */
public final class TrackDownloadBridge {
    private TrackDownloadBridge() {}

    public static Object getOfflineContentOperations(Object trackEngagements) { return null; }
    public static Object makeTrackAvailableOffline(Object offlineOps, Object urn) { return null; }
    public static Object makeTrackNotAvailableOffline(Object offlineOps, Object urn) { return null; }
    public static Object queryTrackDownloadsMapSingle(Object offlineOps) { return null; }
    public static void subscribeCompletable(Object completable, Object completableObserver) {}
    public static void subscribeSingle(Object single, Object singleObserver) {}
    public static void subscribeObservable(Object observable, Object observer) {}
    public static void dispose(Object disposable) {}

    public static Object userTracksLargePage(Object userProfileOps, Object urn) { return null; }
    public static Object userTracksNext(Object userProfileOps, String nextLink) { return null; }
    public static Object userLikesFirst(Object userProfileOps, Object urn) { return null; }
    public static Object userLikesNext(Object userProfileOps, String nextLink) { return null; }
    public static Object userRepostsFirst(Object userProfileOps, Object urn) { return null; }
    public static Object userRepostsNext(Object userProfileOps, String nextLink) { return null; }

    public static List<?> apiCollectionItems(Object apiCollection) { return null; }
    public static String apiCollectionNextPage(Object apiCollection) { return null; }
    public static Object playableToTrack(Object playable) { return null; }
    public static boolean isTrackPlayable(Object trackItem) { return false; }
    public static Object trackUrn(Object trackItem) { return null; }

    public static List<?> userHeaderTracks(Object userHeaderItem) { return null; }
    public static Object userUrnFromArgs(Object fragment) { return null; }
    public static Context fragmentContext(Object fragment) { return null; }
    public static int toolbarId() { return 0; }
    public static boolean isToolbar(Object view) { return false; }
    public static void addToolbarEndButton(ViewGroup toolbar, View button, int sizePx, int marginEndPx) {}

    public static Object downloadStateEnum(String name) { return null; }
    public static int downloadStateIconRes(Object stateEnum) { return 0; }
    public static int downloadStateDescRes(Object stateEnum) { return 0; }

    public static Object createMutableState(Object initialValue) { return null; }
    public static Object readMutableState(Object mutableState) { return null; }
    public static void writeMutableState(Object mutableState, Object value) {}
    public static void renderComposeDownloadButton(Object stateEnum, Object function0, Object composer) {}
    public static Object composeLocalView(Object composer) { return null; }
    public static Object kotlinUnit() { return null; }
}