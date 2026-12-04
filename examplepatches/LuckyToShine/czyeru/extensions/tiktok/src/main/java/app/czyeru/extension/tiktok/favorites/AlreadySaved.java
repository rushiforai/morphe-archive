package app.czyeru.extension.tiktok.favorites;

import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.tiktok.SignedInUser;
import app.czyeru.extension.tiktok.blockauthor.Reflect;
import app.czyeru.extension.tiktok.privacy.FavoritesLibrary;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;

/** Marks the collections that already hold a video, and keeps the scan up to date with saves in the app. */
@SuppressWarnings("unused")
public final class AlreadySaved {
    private static final String MARK = "✓ ";
    private static final int CREATE = 1;
    private static final int DELETE = 2;

    /** One thread, so a save and its undo are written in order. */
    private static final ExecutorService worker = Executors.newSingleThreadExecutor();
    private static volatile String sheetVideo;
    private static WeakReference<Object> popupBuilder = new WeakReference<>(null);

    private AlreadySaved() {
    }

    private static boolean enabled() {
        return SettingsStatus.alreadySavedEnabled && Settings.ALREADY_SAVED.get();
    }

    // region Marks

    /** Start of ChooseCollectionSheetFragment.onViewCreated. A sheet without one video leaves no marks. */
    public static void onSheet(Object fragment) {
        try {
            Object arguments = Reflect.invoke(fragment, "getArguments");
            sheetVideo = arguments instanceof android.os.Bundle
                    ? ((android.os.Bundle) arguments).getString("awemeId") : null;
        } catch (Throwable throwable) {
            sheetVideo = null;
            Logger.printException(() -> "Already saved sheet failed", throwable);
        }
    }

    /** Start of the save sheet adapter's bind. TikTok writes the row's name after this. */
    public static void onSheetRow(Object holder) {
        try {
            String video = sheetVideo;
            Object view = Reflect.readField(holder, "itemView");
            if (video == null || !enabled() || !(view instanceof View)) return;
            ((View) view).post(() -> mark(video, () -> {
                if (video.equals(sheetVideo)) return detailIn(holder);
                return null;
            }, (View) view));
        } catch (Throwable throwable) {
            Logger.printException(() -> "Already saved row failed", throwable);
        }
    }

    /** Start of the method that builds the quick-save popup, which holds its video. */
    public static void onPopupBuild(Object builder) {
        popupBuilder = new WeakReference<>(builder);
    }

    /** Every return of that method. */
    public static void onPopupShown(Object dialog) {
        try {
            Object builder = popupBuilder.get();
            if (!enabled() || builder == null || !(dialog instanceof Dialog)) return;
            Object video = Reflect.invoke(fieldOf(builder, ".Aweme"), "getAid");
            Window window = ((Dialog) dialog).getWindow();
            View content = window == null ? null : window.findViewById(android.R.id.content);
            if (!(video instanceof String) || content == null) return;
            List<View> rows = new ArrayList<>();
            collectRows(content, rows);
            for (View row : rows) mark((String) video, () -> detailIn(row.getTag()), row);
        } catch (Throwable throwable) {
            Logger.printException(() -> "Already saved popup failed", throwable);
        }
    }

    private static void collectRows(View view, List<View> rows) {
        if (detailIn(view.getTag()) != null) {
            rows.add(view);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) collectRows(group.getChildAt(at), rows);
        }
    }

    private interface Detail {
        Object get();
    }

    /** The row may show another collection by the time the lookup ends, so its collection is read then. */
    private static void mark(String video, Detail detail, View row) {
        Context context = row.getContext().getApplicationContext();
        worker.execute(() -> {
            Set<String> collections = FavoritesLibrary.collectionsOf(context, video);
            if (collections.isEmpty()) return;
            Utils.runOnMainThread(() -> {
                Object shown = detail.get();
                Object id = shown == null ? null : Reflect.readField(shown, "id");
                Object name = shown == null ? null : Reflect.readField(shown, "name");
                if (!(name instanceof String) || !collections.contains(id)) return;
                TextView text = findText(row, ((String) name).trim());
                if (text != null) text.setText(MARK + text.getText());
            });
        });
    }

    private static TextView findText(View view, String wanted) {
        if (view instanceof TextView) {
            return ((TextView) view).getText().toString().trim().equals(wanted) ? (TextView) view : null;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                TextView found = findText(group.getChildAt(at), wanted);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static Object detailIn(Object holder) {
        return holder == null ? null : fieldOf(holder, ".CollectionDetail");
    }

    private static Object fieldOf(Object holder, String type) {
        for (Field field : holder.getClass().getDeclaredFields()) {
            if (!field.getType().getName().endsWith(type)) continue;
            try {
                field.setAccessible(true);
                return field.get(holder);
            } catch (IllegalAccessException | RuntimeException unreadable) {
                return null;
            }
        }
        return null;
    }

    // endregion

    // region Keeping the scan up to date

    /** Start of what TikTok runs once the server has answered a collection request. */
    public static void onManaged(Object consumer, Object response) {
        try {
            Object request = fieldOf(consumer, ".CollectionManageRequest");
            Object status = Reflect.readField(response, "status_code");
            if (request == null || status instanceof Integer && (Integer) status != 0) return;
            Object operation = Reflect.readField(request, "operation");
            String id = text(Reflect.readField(Integer.valueOf(CREATE).equals(operation) ? response : request,
                    "collectionId"));
            String name = text(Reflect.readField(request, "collectionName"));
            String from = text(Reflect.readField(request, "moveFromCollectionId"));
            String to = text(Reflect.readField(request, "moveToCollectionId"));
            List<String> added = ids(Reflect.readField(request, "addIds"));
            List<String> removed = ids(Reflect.readField(request, "removeIds"));
            List<String> moved = ids(Reflect.readField(request, "moveIds"));
            boolean delete = Integer.valueOf(DELETE).equals(operation);
            change(SignedInUser.id(), index -> apply(index, id, name, from, to, added, removed, moved, delete));
        } catch (Throwable throwable) {
            Logger.printException(() -> "Already saved update failed", throwable);
        }
    }

    static void apply(FavoritesLibrary.Index index, String id, String name, String from, String to,
                      List<String> added, List<String> removed, List<String> moved, boolean delete) {
        if (id != null && delete) {
            index.collections.remove(id);
            for (FavoritesLibrary.Video video : index.videos.values()) video.collections.remove(id);
            return;
        }
        if (id != null && name != null) index.collections.put(id, name);
        if (id != null) {
            for (String video : added) FavoritesLibrary.put(index, video, id);
            for (String video : removed) FavoritesLibrary.take(index, video, id);
        }
        for (String video : moved) {
            if (from != null) FavoritesLibrary.take(index, video, from);
            if (to != null) FavoritesLibrary.put(index, video, to);
        }
    }

    /** Start of AwemeCollectionAgent's request method. See {@link DefaultCollection#wrapSuccess}. */
    public static Object wrapSuccess(Object agent, String aid, boolean collect, Object params,
                                     Object onError, Object onSuccess) {
        try {
            if (aid == null || aid.isEmpty()) return onSuccess;
            String uid = SignedInUser.id();
            return FavoritesRetryPatch.proxy(onSuccess, args -> {
                if (!Boolean.FALSE.equals(args[1])) return;
                change(uid, index -> {
                    if (collect) FavoritesLibrary.put(index, aid, null);
                    else index.videos.remove(aid);
                });
            });
        } catch (Throwable throwable) {
            Logger.printException(() -> "Already saved favorite failed", throwable);
            return onSuccess;
        }
    }

    /** A save the extension made itself. */
    static void saved(String uid, String collection, String video) {
        change(uid, index -> FavoritesLibrary.put(index, video, collection));
    }

    private static void change(String uid, FavoritesLibrary.Change change) {
        Context context = Utils.getContext();
        if (uid == null || context == null) return;
        worker.execute(() -> {
            try {
                FavoritesLibrary.change(context, uid, change);
            } catch (Throwable failure) {
                Logger.printException(() -> "Could not update the favorites scan", failure);
            }
        });
    }

    private static String text(Object value) {
        return value == null || value.toString().isEmpty() ? null : value.toString();
    }

    private static List<String> ids(Object list) {
        List<String> ids = new ArrayList<>();
        if (list instanceof List) {
            for (Object id : (List<?>) list) {
                if (text(id) != null) ids.add(id.toString());
            }
        }
        return ids;
    }

    // endregion
}
