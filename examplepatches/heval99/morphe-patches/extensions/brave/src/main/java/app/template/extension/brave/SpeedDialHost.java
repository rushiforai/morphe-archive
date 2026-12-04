package app.template.extension.brave;

import java.util.List;

/**
 * Bridges to Brave members whose names R8 renames. Every body here is a placeholder: the
 * "Bookmark speed dial" patch replaces each one with a call to the member it resolved at patch
 * time (by kept class names, kept strings and method shape), so nothing is looked up by name at
 * runtime. Unpatched (never the case when the extension is merged by that patch) they return
 * null/false and the speed dial stays hidden.
 *
 * Do not change a signature without changing the patch: it finds these stubs by name.
 */
final class SpeedDialHost {
    private SpeedDialHost() { }

    /** The new tab page's Profile field. */
    static Object profile(Object newTabPageLayout) {
        return null;
    }

    /** The new tab page's TabImpl field. */
    static Object tab(Object newTabPageLayout) {
        return null;
    }

    /** BookmarkModel.getForProfile(Profile). */
    static Object bookmarkModel(Object profile) {
        return null;
    }

    /** BookmarkBridge.getMobileFolderId() (local or syncable Mobile bookmarks). */
    static Object mobileFolder(Object model) {
        return null;
    }

    /** BookmarkBridge.getAccountMobileFolderId(). */
    static Object accountMobileFolder(Object model) {
        return null;
    }

    /** BookmarkBridge.getDesktopFolderId() (local Bookmarks bar). */
    static Object desktopFolder(Object model) {
        return null;
    }

    /** BookmarkBridge.getAccountDesktopFolderId() (account Bookmarks bar). */
    static Object accountDesktopFolder(Object model) {
        return null;
    }

    /** BookmarkBridge.getOtherFolderId() (Other bookmarks). */
    static Object otherFolder(Object model) {
        return null;
    }

    /** BookmarkBridge.getBookmarkById(BookmarkId). */
    static Object item(Object model, Object bookmarkId) {
        return null;
    }

    /** BookmarkBridge.getChildIds(BookmarkId): the folder's children, in order. */
    static List<?> children(Object model, Object folderId) {
        return null;
    }

    /** BookmarkBridge.deleteBookmark(BookmarkId). */
    static void delete(Object model, Object bookmarkId) {
    }

    /** BookmarkBridge.finishLoadingBookmarkModel(Runnable): runs now, or once the model has loaded. */
    static void runAfterLoaded(Object model, Runnable runnable) {
    }

    /** BookmarkItem's title. */
    static String itemTitle(Object item) {
        return null;
    }

    /** BookmarkItem's GURL. */
    static Object itemUrl(Object item) {
        return null;
    }

    /** BookmarkItem's isFolder flag. */
    static boolean itemIsFolder(Object item) {
        return false;
    }

    /** GURL's spec. */
    static String gurlSpec(Object gurl) {
        return null;
    }

    /** new LargeIconBridge(BrowserContextHandle profile). */
    static Object newLargeIconBridge(Object profile) {
        return null;
    }

    /** LargeIconBridge.getLargeIconForUrl(GURL, minSizePx, desiredSizePx, LargeIconCallback). */
    static boolean largeIcon(Object bridge, Object gurl, int minSizePx, int desiredSizePx, Object callback) {
        return false;
    }
}
