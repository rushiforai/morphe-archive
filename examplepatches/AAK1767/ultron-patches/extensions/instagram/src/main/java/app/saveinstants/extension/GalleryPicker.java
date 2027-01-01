/*
 * Adapted from Meta Patches' gallery picker and video loader, derived from Wagg13Patch_Morphe.
 * https://github.com/hemk651/meta-patches
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.saveinstants.extension;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ColorSpace;
import android.graphics.ImageDecoder;
import android.graphics.Rect;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.webkit.MimeTypeMap;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.TimeUnit;

/** Routes Android's picker result and prepares the selected media on a worker thread. */
@SuppressWarnings("deprecation")
public final class GalleryPicker extends Fragment {
    private static final String TAG = "save-instants-camera-picker";
    private static final String TOKEN = "pickToken";
    private static final int REQUEST = 1;
    private static final long MAX_DURATION_MS = 6500L;

    static final class Selection {
        final Bitmap preview;
        final File file;
        final int width;
        final int height;

        Selection(Bitmap preview, File file, int width, int height) {
            this.preview = preview;
            this.file = file;
            this.width = width;
            this.height = height;
        }

        void discard() { VaultMedia.discard(file); }
    }

    private static final class VideoTooLong extends IOException {}

    static void open(Activity activity) {
        FragmentManager fragments = activity.getFragmentManager();
        if (fragments.findFragmentByTag(TAG) != null || fragments.isStateSaved()) return;
        int token = CameraGallery.beginPick();
        if (token == 0) return;
        GalleryPicker picker = new GalleryPicker();
        Bundle args = new Bundle();
        args.putInt(TOKEN, token);
        picker.setArguments(args);
        try {
            fragments.beginTransaction().add(picker, TAG).commitNow();
            picker.launch();
        } catch (RuntimeException failure) {
            picker.detach();
            CameraGallery.finishPick(token);
            Logger.printException(() -> "Save Instants: could not open the camera gallery", failure);
            Utils.showToastShort(L10n.t("Couldn't open the gallery"));
        }
    }

    private void launch() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                startActivityForResult(new Intent(MediaStore.ACTION_PICK_IMAGES), REQUEST);
                return;
            } catch (ActivityNotFoundException unavailable) {
                // Fall back to the generic content picker.
            }
        }
        Intent picker = new Intent(Intent.ACTION_GET_CONTENT)
                .setType("*/*")
                .putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"})
                .addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(picker, REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST) return;
        Activity activity = getActivity();
        Bundle args = getArguments();
        detach();
        if (args == null) return;
        int token = args.getInt(TOKEN);
        Uri uri = resultCode == Activity.RESULT_OK && data != null ? data.getData() : null;
        if (activity == null || uri == null) {
            CameraGallery.finishPick(token);
            return;
        }
        Context application = activity.getApplicationContext();
        if (!Utils.runOnBackgroundThread(() -> prepare(application, uri, token))) {
            showError(token, "Couldn't open the selected media");
        }
    }

    private void detach() {
        FragmentManager manager = getFragmentManager();
        if (manager != null) manager.beginTransaction().remove(this).commitAllowingStateLoss();
    }

    private static void prepare(Context context, Uri uri, int token) {
        if (!CameraGallery.isPickCurrent(token)) return;
        try {
            Selection media = load(context, uri);
            Utils.runOnMainThread(() -> {
                if (CameraGallery.acceptPick(token, media)) {
                    Utils.showToastShort(L10n.t(media.file == null
                            ? "Tap the shutter to post the selected photo"
                            : "Hold the shutter to post the selected video"));
                }
            });
        } catch (VideoTooLong tooLong) {
            showError(token, "Choose a video up to 6.5 seconds long");
        } catch (IOException | RuntimeException failure) {
            Logger.printException(() -> "Save Instants: could not prepare selected camera media", failure);
            showError(token, "Couldn't open the selected media");
        }
    }

    private static void showError(int token, String message) {
        Utils.runOnMainThread(() -> {
            if (CameraGallery.finishPick(token)) Utils.showToastShort(L10n.t(message));
        });
    }

    private static Selection load(Context context, Uri uri) throws IOException {
        String type = context.getContentResolver().getType(uri);
        if (type != null && type.startsWith("video/")) return video(context, uri, type);
        if (type != null && type.startsWith("image/")) return photo(context, uri);
        try {
            return photo(context, uri);
        } catch (IOException notAnImage) {
            return video(context, uri, type);
        }
    }

    private static Selection photo(Context context, Uri uri) throws IOException {
        Bitmap image = ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.getContentResolver(), uri),
                (decoder, details, source) -> {
                    int width = details.getSize().getWidth();
                    int height = details.getSize().getHeight();
                    double scale = Math.min(1d, Math.min(
                            1440d / Math.min(width, height), 4096d / Math.max(width, height)));
                    int scaledWidth = Math.max(1, (int) (width * scale));
                    int scaledHeight = Math.max(1, (int) (height * scale));
                    int side = Math.min(scaledWidth, scaledHeight);
                    int left = (scaledWidth - side) / 2;
                    int top = (scaledHeight - side) / 2;
                    decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                    decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB));
                    decoder.setTargetSize(scaledWidth, scaledHeight);
                    decoder.setCrop(new Rect(left, top, left + side, top + side));
                });
        return new Selection(image, null, image.getWidth(), image.getHeight());
    }

    private static Selection video(Context context, Uri uri, String type) throws IOException {
        File directory = new File(context.getCacheDir(), "save-instants-camera");
        if (!directory.isDirectory() && !directory.mkdirs() && !directory.isDirectory()) {
            throw new IOException("Couldn't prepare a video file");
        }
        File[] previous = directory.listFiles();
        long cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1);
        if (previous != null) {
            for (File file : previous) {
                if (file.isFile() && file.getName().startsWith("gallery-") && file.lastModified() < cutoff) {
                    VaultMedia.discard(file);
                }
            }
        }
        String extension = type == null ? null : MimeTypeMap.getSingleton().getExtensionFromMimeType(type);
        File clip = File.createTempFile("gallery-", extension == null ? ".mp4" : "." + extension, directory);
        try {
            try (InputStream input = context.getContentResolver().openInputStream(uri);
                 OutputStream output = new FileOutputStream(clip)) {
                if (input == null) throw new IOException("The picker did not provide a video");
                VaultMedia.copy(input, output, VaultMedia.MAX_VIDEO_BYTES);
            }
            MediaMetadataRetriever retriever = new MediaMetadataRetriever();
            try {
                retriever.setDataSource(clip.getPath());
                long duration = Long.parseLong(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
                if (duration > MAX_DURATION_MS) throw new VideoTooLong();
                int width = Integer.parseInt(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
                int height = Integer.parseInt(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
                if (duration <= 0 || width <= 0 || height <= 0) throw new IOException("Incomplete video");
                String rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);
                boolean rotated = "90".equals(rotation) || "270".equals(rotation);
                int displayWidth = rotated ? height : width;
                int displayHeight = rotated ? width : height;
                double scale = Math.min(1d, 256d / Math.max(displayWidth, displayHeight));
                int previewWidth = Math.max(1, (int) Math.round(displayWidth * scale));
                int previewHeight = Math.max(1, (int) Math.round(displayHeight * scale));
                Bitmap preview = retriever.getScaledFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                        previewWidth, previewHeight);
                if (preview == null) throw new IOException("Couldn't preview the selected video");
                return new Selection(preview, clip, width, height);
            } finally {
                release(retriever);
            }
        } catch (IOException | RuntimeException failure) {
            VaultMedia.discard(clip);
            throw failure;
        }
    }

    static void release(MediaMetadataRetriever retriever) {
        try {
            retriever.release();
        } catch (IOException | RuntimeException unused) {
            // The picker has finished using this decoder.
        }
    }
}
