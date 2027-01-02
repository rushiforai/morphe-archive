package com.google.android.patch.cameralooks;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Toast;

public final class TomteReviewRequest implements Runnable {
    private static final String PROCESSING_URI = "processing_uri_intent_extra";
    private static final long WAIT_MILLIS = 15_000;
    private static TomteReviewRequest pendingReview;

    private final Activity activity;
    private final Intent viewIntent;
    private final Uri uri;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private long deadline;

    private TomteReviewRequest(Activity activity, Intent viewIntent) {
        this.activity = activity;
        this.viewIntent = viewIntent;
        uri = viewIntent.getData();
    }

    public static boolean handle(Activity activity, Intent review, String gallery,
                                 boolean secureSession) {
        Uri uri = review.getData();
        KeyguardManager keyguard = activity.getSystemService(KeyguardManager.class);
        boolean locked = keyguard == null || keyguard.isKeyguardLocked() || keyguard.isDeviceLocked();
        if (gallery == null) {
            if (!secureSession && !locked) {
                preparePhotosReview(activity, review, uri);
            }
            return false;
        }

        if (uri == null || !"content".equals(uri.getScheme())) {
            return false;
        }
        String path = uri.getPath();
        boolean mediaItem = "media".equals(uri.getAuthority()) && path != null;
        boolean mediaImage = mediaItem && path.contains("/images/media/");
        boolean mediaVideo = mediaItem && path.contains("/video/media/");

        String type = review.getType();
        if (type == null) {
            if (mediaImage) {
                type = "image/*";
            } else if (mediaVideo) {
                type = "video/*";
            } else if (!locked) {
                try {
                    type = activity.getContentResolver().getType(uri);
                } catch (SecurityException unavailable) {
                    return false;
                }
            }
        }
        if (type == null || !(type.startsWith("image/") || type.startsWith("video/"))) {
            return false;
        }
        Intent view = new Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, type)
                .setPackage(gallery)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        TomteReviewRequest request = new TomteReviewRequest(activity, view);
        if (locked) {
            if (keyguard != null) {
                keyguard.requestDismissKeyguard(activity, new KeyguardManager.KeyguardDismissCallback() {
                    @Override
                    public void onDismissSucceeded() {
                        request.begin(mediaImage, review);
                    }
                });
            }
        } else {
            request.begin(mediaImage, review);
        }
        return true;
    }

    private static void preparePhotosReview(Activity activity, Intent review, Uri uri) {
        if (pendingReview != null) {
            pendingReview.cancelWait();
        }
        String path = uri == null ? null : uri.getPath();
        boolean mediaImage = path != null && "media".equals(uri.getAuthority())
                && path.contains("/images/media/");
        if (mediaImage && isPublished(activity, uri)) {
            review.removeExtra(PROCESSING_URI);
        } else if (mediaImage || review.hasExtra(PROCESSING_URI)) {
            toast(activity, processingMessage(activity, review));
        }
    }

    private void begin(boolean mediaImage, Intent review) {
        if (!canShowReview()) {
            return;
        }
        if (pendingReview != null) {
            pendingReview.cancelWait();
        }
        if (!mediaImage || isPublished(activity, uri)) {
            open();
            return;
        }

        pendingReview = this;
        deadline = SystemClock.uptimeMillis() + WAIT_MILLIS;
        toast(activity, processingMessage(activity, review));
        handler.postDelayed(this, 250);
    }

    @Override
    public void run() {
        if (pendingReview != this) {
            return;
        }
        if (!canShowReview() || SystemClock.uptimeMillis() >= deadline) {
            cancelWait();
        } else if (activity.hasWindowFocus() && isPublished(activity, uri)) {
            cancelWait();
            open();
        } else {
            handler.postDelayed(this, 500);
        }
    }

    private void cancelWait() {
        handler.removeCallbacks(this);
        pendingReview = null;
    }

    private boolean canShowReview() {
        KeyguardManager keyguard = activity.getSystemService(KeyguardManager.class);
        return keyguard != null && !keyguard.isKeyguardLocked() && !keyguard.isDeviceLocked()
                && !activity.isFinishing() && !activity.isDestroyed()
                && activity.getWindow().getDecorView().getWindowVisibility() == View.VISIBLE;
    }

    private void open() {
        if (!canShowReview()) {
            return;
        }
        try {
            activity.startActivity(viewIntent);
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            toast(activity, "The selected photo viewer could not open this file.");
        }
    }

    @SuppressWarnings("deprecation")
    private static String processingMessage(Activity activity, Intent review) {
        try {
            Object processing = review.getParcelableExtra(PROCESSING_URI);
            if (processing instanceof Uri) {
                try (Cursor cursor = activity.getContentResolver().query(
                        (Uri) processing, new String[]{"processing_text"}, null, null, null)) {
                    if (cursor != null && cursor.moveToFirst()) {
                        String message = cursor.getString(0);
                        if (message != null && !message.isEmpty()) {
                            return message;
                        }
                    }
                }
            }
        } catch (RuntimeException unavailable) {
            // Some capture paths have no processing provider entry.
        }
        return "Photo is still processing\u2026";
    }

    private static void toast(Activity activity, CharSequence message) {
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
    }

    private static boolean isPublished(Activity activity, Uri image) {
        String[] columns = {MediaStore.MediaColumns.IS_PENDING, MediaStore.MediaColumns.SIZE};
        try (Cursor cursor = activity.getContentResolver().query(image, columns, null, null, null)) {
            return cursor != null && cursor.moveToFirst()
                    && cursor.getInt(0) == 0 && cursor.getLong(1) > 0;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }
}
