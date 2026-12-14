package app.template.extension.zalo.deleteall;

import android.content.Context;

import java.util.List;

/**
 * Typed access to the Media Store classes of Zalo for Delete all media. Every body is a placeholder: the Delete all
 * media patch replaces each with the call into Zalo it stands for. Surviving placeholders return null / 0 / false,
 * which makes the action do nothing.
 *
 * <p>"controller" is the current tab's page controller (AbstractC0792f), "store" its data model (b2g), "param" a
 * load request, "page" one DB page result, "item" a MediaStoreItem and "wrapped" Zalo's adapter around one.
 */
final class DeleteAllBridge {
    private DeleteAllBridge() { }

    /** The controller of the current tab of a MediaStoreView; null while searching or without a page. */
    static Object controller(Object view) { return null; }

    /** The MediaStoreView a menu presenter (d7g) belongs to. */
    static Object viewOfPresenter(Object presenter) { return null; }

    /** The view's "Chon ..." (select) menu item, a TextView; null before the menu exists. */
    static Object selectItem(Object view) { return null; }

    /** The view's context (the activity). */
    static Context contextOf(Object view) { return null; }

    /**
     * Creates a popup menu entry with [id] and [label], adds it to the view's three-dots menu and returns it (a
     * TextView); null when the menu is missing.
     */
    static Object addMenuItem(Object view, int id, String label) { return null; }

    /** The tab's media type enum constant. */
    static Object mediaType(Object controller) { return null; }

    /** The tab's data model. */
    static Object store(Object controller) { return null; }

    /** The Media tab filter enum constant of [store]. */
    static Object filter(Object store) { return null; }

    /** A load request for [mediaType] (only its type is read by the DB loader). */
    static Object newParam(Object mediaType) { return null; }

    /** One page of [store]'s local DB: [limit] rows from [offset], through Zalo's own filter handling. May throw. */
    static Object loadPage(Object store, Object param, int offset, int limit) { return null; }

    /** The offset after [page] (offset plus the rows read). */
    static int pageOffset(Object page) { return 0; }

    /** The items of [page], a java.util.List; may be null. */
    static Object pageItems(Object page) { return null; }

    /** The message id of [item]; equal ids are the same chat message. May be null. */
    static Object messageId(Object item) { return null; }

    /** Zalo's adapter around [item] for the delete call. */
    static Object wrap(Object item) { return null; }

    /**
     * Deletes the messages of [wrapped] for the current user only, without Zalo's undo window, and notifies the
     * store's listeners. Asynchronous: [callback] is told per message. False when nothing was started.
     */
    static boolean deleteWrapped(Object store, Object mediaType, List<Object> wrapped, Object callback) { return false; }

    /** The interface type of the delete callback. */
    static Class<?> callbackType() { return null; }
}
