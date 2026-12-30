package app.morphe.extension.newx.bookmarks;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.shared.Utils;

/**
 * Headless {@link Fragment} that bridges Android's Storage Access Framework
 * ({@link Intent#ACTION_CREATE_DOCUMENT} / {@link Intent#ACTION_OPEN_DOCUMENT}) for dialogs
 * hosted over any Activity without requiring hooks in the host Activity's {@code onActivityResult}.
 */
@SuppressWarnings("deprecation")
public final class BookmarkSafBridgeFragment extends Fragment {
    private static final String ARG_REQUEST_ID = "piko_saf_request_id";
    private static final String FRAGMENT_TAG_PREFIX = "piko_bookmark_saf_";
    private static final AtomicInteger NEXT_REQUEST_ID = new AtomicInteger(41000);
    private static final Map<Integer, PendingRequest> PENDING = new ConcurrentHashMap<>();

    interface UriCallback {
        void onUriSelected(Uri uri);
    }

    private static final class PendingRequest {
        final Intent intent;
        final UriCallback callback;
        final String unavailableMessage;

        PendingRequest(Intent intent, UriCallback callback, String unavailableMessage) {
            this.intent = intent;
            this.callback = callback;
            this.unavailableMessage = unavailableMessage;
        }
    }

    public BookmarkSafBridgeFragment() {
    }

    static void launchCreateDocument(
            Activity activity,
            String mimeType,
            String suggestedFileName,
            String unavailableMessage,
            UriCallback callback
    ) {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(mimeType);
        intent.putExtra(Intent.EXTRA_TITLE, suggestedFileName);
        launch(activity, intent, unavailableMessage, callback);
    }

    static void launchOpenDocument(
            Activity activity,
            String[] mimeTypes,
            String unavailableMessage,
            UriCallback callback
    ) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        if (mimeTypes != null && mimeTypes.length > 0) {
            intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        }
        launch(activity, intent, unavailableMessage, callback);
    }

    private static void launch(
            Activity activity,
            Intent intent,
            String unavailableMessage,
            UriCallback callback
    ) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        FragmentManager fm = activity.getFragmentManager();
        if (fm == null) return;

        int requestId = NEXT_REQUEST_ID.incrementAndGet();
        PENDING.put(requestId, new PendingRequest(intent, callback, unavailableMessage));

        BookmarkSafBridgeFragment fragment = new BookmarkSafBridgeFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_REQUEST_ID, requestId);
        fragment.setArguments(args);

        try {
            fm.beginTransaction()
                    .add(fragment, FRAGMENT_TAG_PREFIX + requestId)
                    .commitAllowingStateLoss();
        } catch (Throwable throwable) {
            PENDING.remove(requestId);
            NewXLogger.printException(() -> "Failed to attach SAF bridge fragment", throwable);
            Utils.showToastShort(unavailableMessage);
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle args = getArguments();
        int requestId = args != null ? args.getInt(ARG_REQUEST_ID, -1) : -1;
        PendingRequest pending = requestId >= 0 ? PENDING.get(requestId) : null;
        if (pending == null) {
            detachSelf();
            return;
        }
        try {
            startActivityForResult(pending.intent, requestId);
        } catch (ActivityNotFoundException exception) {
            PENDING.remove(requestId);
            Utils.showToastShort(pending.unavailableMessage);
            detachSelf();
        } catch (Throwable throwable) {
            PENDING.remove(requestId);
            NewXLogger.printException(() -> "Failed to launch SAF file picker", throwable);
            Utils.showToastShort(pending.unavailableMessage);
            detachSelf();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        PendingRequest pending = PENDING.remove(requestCode);
        detachSelf();
        if (pending == null) return;
        if (resultCode != Activity.RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri != null) {
            pending.callback.onUriSelected(uri);
        }
    }

    private void detachSelf() {
        try {
            FragmentManager fm = getFragmentManager();
            if (fm != null) {
                fm.beginTransaction().remove(this).commitAllowingStateLoss();
            }
        } catch (Throwable ignored) {
        }
    }
}
