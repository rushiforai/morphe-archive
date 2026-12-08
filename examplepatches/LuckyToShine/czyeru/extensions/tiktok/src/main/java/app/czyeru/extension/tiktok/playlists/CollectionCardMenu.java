package app.czyeru.extension.tiktok.playlists;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.tiktok.SignedInUser;
import app.czyeru.extension.tiktok.favorites.DefaultCollection;

/** What holding a collection card does: pin it, or a menu when there is more than that to choose. */
final class CollectionCardMenu {
    private CollectionCardMenu() {
    }

    static boolean enabled() {
        return PinnedCollections.enabled() || CollectionCovers.enabled() || DefaultCollection.enabled()
                || CollectionExport.enabled();
    }

    static boolean open(View view, Object detail, Runnable changed) {
        try {
            String id = CollectionListPatch.getId(detail);
            if (id == null) {
                return false;
            }
            boolean pin = PinnedCollections.enabled();
            boolean covers = CollectionCovers.enabled();
            String uid = SignedInUser.id();
            // Only an own collection can take new favorites.
            boolean own = uid != null && uid.equals(CollectionListPatch.readField(detail, "uid"));
            boolean choose = DefaultCollection.enabled() && own;
            boolean export = CollectionExport.enabled();
            Activity activity = Utils.getVisibleActivity();
            if (!covers && !choose && !export || activity == null) {
                boolean handled = pin && PinnedCollections.onLongPress(view, detail);
                changed.run();
                return handled;
            }

            List<String> labels = new ArrayList<>();
            List<Runnable> actions = new ArrayList<>();
            if (pin) {
                labels.add(PinnedCollections.isPinned(detail) ? "Unpin" : "Pin");
                actions.add(() -> PinnedCollections.onLongPress(view, detail));
            }
            if (covers) {
                labels.add("Change cover");
                actions.add(() -> CollectionCovers.pick(activity, id));
                if (CollectionCovers.has(id)) {
                    labels.add("Remove cover");
                    actions.add(() -> CollectionCovers.remove(id));
                }
            }
            if (choose) {
                boolean chosen = DefaultCollection.isChosen(id);
                labels.add(chosen ? "Stop saving new favorites here" : "Save new favorites here");
                actions.add(() -> {
                    Object name = CollectionListPatch.readField(detail, "name");
                    Object type = CollectionListPatch.readField(detail, "type");
                    DefaultCollection.choose(chosen ? null : id, name instanceof String ? (String) name : "",
                            type instanceof Integer ? (Integer) type : 0);
                });
            }
            if (export) {
                labels.add("Export");
                actions.add(() -> {
                    Object name = CollectionListPatch.readField(detail, "name");
                    CollectionExport.open(activity, id, name instanceof String ? (String) name : "");
                });
            }
            new AlertDialog.Builder(activity)
                    .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                        actions.get(which).run();
                        changed.run();
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
            return true;
        } catch (Throwable throwable) {
            Logger.printException(() -> "Collection menu failed", throwable);
            return false;
        }
    }
}
