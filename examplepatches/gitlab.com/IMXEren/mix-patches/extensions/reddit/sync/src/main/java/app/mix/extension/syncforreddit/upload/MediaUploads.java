/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.upload;

import android.app.Activity;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Response;
import com.android.volley.VolleyError;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.mix.extension.syncforreddit.CurrentAccount;
import app.mix.extension.syncforreddit.oauth.AccessTokens;
import app.mix.extension.syncforreddit.oauth.OAuthClientSettings;
import app.mix.extension.syncforreddit.upload.RedditMediaUpload.Staged;
import app.mix.extension.syncforreddit.web.WebUploads;

/** Replaces Sync's Imgur upload and widens the submit picker to videos and multiple images. */
@SuppressWarnings("unused")
public final class MediaUploads {
    private static final String TAG = "MixSyncUpload";
    private static final int SUBMIT_PICK_REQUEST = 1;
    private static final String GALLERY_IMAGES_ONLY = "A gallery can only contain images. Pick images only, or a single video.";
    private static final String POST_EDIT_UPLOAD = "Media cannot be added when editing a post.";
    private static final String VIDEO_NEW_COMMENT_ONLY = "Videos can only be added to a new comment.";
    private static final String VIDEO_NOT_ALLOWED = "This community doesn't allow videos in comments.";
    private static final String COMMENT_MEDIA_LIMIT = "A comment can contain only one video and no other media.";
    private static final String ACCOUNT_CHANGED = "The selected account changed during upload.";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    private static final Map<View, Boolean> POST_EDITORS =
            Collections.synchronizedMap(new WeakHashMap<>());

    /** The last editor Sync opened; it is the active one while its view is attached. */
    private static volatile WeakReference<View> composeView = new WeakReference<>(null);
    private static volatile String composeSubreddit;
    private static volatile boolean composeEditing;

    private static Uri selectionKey;
    private static List<Uri> selection = Collections.emptyList();

    private MediaUploads() {
    }

    /** Replaces Sync's UploadManager: the listener receives the uploaded media link. */
    public static void upload(Context context, Uri uri, Response.Listener<String> listener,
                              Response.ErrorListener errorListener) {
        Context application = context.getApplicationContext();
        boolean comment = commentEditor();
        boolean editing = composeEditing;
        String subreddit = composeSubreddit;
        String account = CurrentAccount.name();
        View editor = composeView.get();
        String draft = comment && editor != null ? editorText(editor) : "";
        List<Uri> uris = selected(uri);
        EXECUTOR.execute(() -> {
            try {
                if (!RedditMediaUpload.sameAccount(account)) throw new IllegalStateException(ACCOUNT_CHANGED);
                if (comment && draft == null) throw new IllegalStateException("The comment editor is unavailable");
                if (RedditMediaUpload.foreignIn(draft, null, null)) {
                    throw new IllegalStateException("An upload in this draft belongs to another account.");
                }
                if (uris.size() > 1) {
                    for (Uri item : uris) {
                        String type = application.getContentResolver().getType(item);
                        if (type != null && type.startsWith("video/")) {
                            throw new IllegalStateException(GALLERY_IMAGES_ONLY);
                        }
                    }
                }
                String type = application.getContentResolver().getType(uris.get(0));
                if (comment) {
                    boolean newVideo = type != null && type.startsWith("video/");
                    for (Staged item : RedditMediaUpload.stagedIn(draft).values()) {
                        if (newVideo || item.video()) throw new IllegalStateException(COMMENT_MEDIA_LIMIT);
                    }
                }
                if (comment && type != null && type.startsWith("video/")) {
                    if (editing) throw new IllegalStateException(VIDEO_NEW_COMMENT_ONLY);
                    if (!WebUploads.allowsVideoComments(subreddit)) throw new IllegalStateException(VIDEO_NOT_ALLOWED);
                    String link = RedditMediaUpload.uploadWebVideo(application, uris.get(0), account).location;
                    deliver(link, account, listener, errorListener);
                    return;
                }
                String token = AccessTokens.current(application);
                if (token == null) throw new IllegalStateException("Sign in to upload media");
                List<Staged> staged = new ArrayList<>();
                for (Uri item : uris) {
                    staged.add(RedditMediaUpload.upload(application, item, token, OAuthClientSettings.userAgent(), account));
                }
                String link = staged.size() == 1 ? staged.get(0).location : RedditMediaUpload.stageGallery(staged);
                deliver(link, account, listener, errorListener);
            } catch (Exception error) {
                Log.w(TAG, "upload failed: " + error.getClass().getSimpleName());
                String message = error.getMessage() == null ? "Upload failed" : error.getMessage();
                MAIN.post(() -> errorListener.onErrorResponse(new VolleyError(message)));
            }
        });
    }

    private static String editorText(View editor) {
        int id = editor.getResources().getIdentifier("editor_input", "id", editor.getContext().getPackageName());
        View input = editor.findViewById(id);
        return input instanceof TextView ? ((TextView) input).getText().toString() : null;
    }

    private static void deliver(String link, String account, Response.Listener<String> listener,
                                Response.ErrorListener errorListener) {
        MAIN.post(() -> {
            if (account == null || !RedditMediaUpload.sameAccount(account)) {
                errorListener.onErrorResponse(new VolleyError(ACCOUNT_CHANGED));
            } else {
                listener.onResponse(link);
            }
        });
    }

    /** Records the comment or message editor Sync just opened; {@code thing} is null for messages. */
    public static void composing(View root, Object thing, boolean editing, String subredditGetter) {
        composeView = new WeakReference<>(root);
        composeEditing = editing;
        String subreddit = null;
        if (thing != null) {
            try {
                subreddit = (String) thing.getClass().getMethod(subredditGetter).invoke(thing);
            } catch (ReflectiveOperationException | ClassCastException error) {
                Log.w(TAG, "editor community unavailable: " + error.getClass().getSimpleName());
            }
        }
        composeSubreddit = subreddit;
    }

    /** A post's gallery cannot be changed after submitting. */
    public static void editingPost(View editor) {
        if (editor == null) return;
        POST_EDITORS.put(editor, Boolean.TRUE);
        editorButtons(editor);
    }

    /** Sync re-applies the formatting buttons' visibility from its settings. */
    public static void editorButtons(View editor) {
        if (!POST_EDITORS.containsKey(editor)) return;
        Context context = editor.getContext();
        View button = editor.findViewById(context.getResources()
                .getIdentifier("format_image", "id", context.getPackageName()));
        if (button != null) {
            button.setAlpha(0.5f);
            button.setOnClickListener(v -> Toast.makeText(context, POST_EDIT_UPLOAD, Toast.LENGTH_LONG).show());
        }
    }

    /** Comment editors' upload dialogs can pick a video; post and message editors stay image-only. */
    public static void editorPicker(Intent intent) {
        if (commentEditor()) intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
    }

    private static boolean commentEditor() {
        View view = composeView.get();
        return view != null && view.isAttachedToWindow() && composeSubreddit != null;
    }

    /** Lets the submit screen's image picker select videos and several images. */
    public static void submitPicker(Intent intent) {
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
    }

    /** Remembers a multi-selection and hands Sync its first item. */
    public static void picked(int requestCode, int resultCode, Intent data) {
        if (requestCode != SUBMIT_PICK_REQUEST) return;
        if (resultCode != Activity.RESULT_OK || data == null) {
            synchronized (MediaUploads.class) {
                selectionKey = null;
                selection = Collections.emptyList();
            }
            return;
        }
        ClipData clip = data.getClipData();
        List<Uri> uris = new ArrayList<>();
        if (clip != null) {
            for (int i = 0; i < clip.getItemCount(); i++) {
                Uri uri = clip.getItemAt(i).getUri();
                if (uri != null) uris.add(uri);
            }
        }
        if (uris.isEmpty() && data.getData() != null) uris.add(data.getData());
        synchronized (MediaUploads.class) {
            selectionKey = uris.isEmpty() ? null : uris.get(0);
            selection = uris;
        }
        if (uris.isEmpty()) return;
        data.setData(uris.get(0));
        if (uris.size() > 1) {
            Context context = app.morphe.extension.shared.Utils.getContext();
            boolean hasVideo = false;
            for (Uri item : uris) {
                String type = context.getContentResolver().getType(item);
                hasVideo |= type != null && type.startsWith("video/");
            }
            Toast.makeText(context, hasVideo ? GALLERY_IMAGES_ONLY
                    : uris.size() + " images selected for a gallery", Toast.LENGTH_LONG).show();
        }
    }

    private static synchronized List<Uri> selected(Uri uri) {
        List<Uri> result = uri.equals(selectionKey) ? new ArrayList<>(selection) : Collections.singletonList(uri);
        selectionKey = null;
        selection = Collections.emptyList();
        return result;
    }
}
