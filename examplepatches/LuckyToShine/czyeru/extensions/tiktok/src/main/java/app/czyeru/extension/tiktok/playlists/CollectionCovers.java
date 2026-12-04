package app.czyeru.extension.tiktok.playlists;

import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.LruCache;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.tiktok.SignedInUser;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;

/** Own pictures on collection cards. They stay on this phone, per account and collection. */
public final class CollectionCovers {
    private static final int SIZE = 512;
    private static final LruCache<String, Bitmap> cache = new LruCache<>(24);

    private CollectionCovers() {
    }

    static boolean enabled() {
        return SettingsStatus.collectionCoversEnabled && Settings.COLLECTION_COVERS.get();
    }

    private static final class CoverView extends ImageView {
        String wanted;

        CoverView(Context context) {
            super(context);
        }
    }

    private static File file(Context context, String uid, String id) {
        return new File(new File(context.getFilesDir(), "czyeru_covers"),
                (uid + "_" + id).replaceAll("[^A-Za-z0-9_]", "") + ".jpg");
    }

    private static File file(String id) {
        Context context = Utils.getContext();
        String uid = SignedInUser.id();
        return context == null || uid == null || id == null ? null : file(context, uid, id);
    }

    static boolean has(String id) {
        File file = file(id);
        return file != null && file.isFile();
    }

    static void remove(String id) {
        File file = file(id);
        if (file != null) {
            if (!file.delete()) {
                Logger.printDebug(() -> "Cover was not deleted");
            }
            cache.remove(file.getPath());
        }
    }

    /** Puts the own cover over TikTok's, or takes it off a card that is used again. */
    static void show(FrameLayout card, String id) {
        CoverView view = card.findViewWithTag(CollectionCovers.class);
        File file = enabled() ? file(id) : null;
        if (file == null || !file.isFile()) {
            if (view != null) {
                view.wanted = null;
                view.setImageDrawable(null);
                view.setVisibility(View.GONE);
            }
            return;
        }
        if (view == null) {
            View cover = findCover(card);
            if (cover == null) {
                return;
            }
            ViewGroup parent = (ViewGroup) cover.getParent();
            view = new CoverView(card.getContext());
            view.setTag(CollectionCovers.class);
            view.setScaleType(ImageView.ScaleType.CENTER_CROP);
            view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            // Right above TikTok's cover, so the name and icons stay on top.
            parent.addView(view, parent.indexOfChild(cover) + 1, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        String path = file.getPath();
        view.wanted = path;
        Bitmap ready = cache.get(path);
        view.setImageBitmap(ready);
        view.setVisibility(ready == null ? View.GONE : View.VISIBLE);
        if (ready != null) {
            return;
        }
        CoverView target = view;
        Utils.runOnBackgroundThread(() -> {
            Bitmap loaded = BitmapFactory.decodeFile(path);
            if (loaded == null) {
                return;
            }
            cache.put(path, loaded);
            Utils.runOnMainThread(() -> {
                if (path.equals(target.wanted)) {
                    target.setImageBitmap(loaded);
                    target.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    private static View findCover(View view) {
        if (view.getClass().getName().endsWith(".SmartImageView")) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                View cover = findCover(group.getChildAt(index));
                if (cover != null) {
                    return cover;
                }
            }
        }
        return null;
    }

    static void pick(Activity activity, String id) {
        String uid = SignedInUser.id();
        if (uid == null) {
            return;
        }
        Bundle arguments = new Bundle();
        arguments.putString("uid", uid);
        arguments.putString("id", id);
        Picker picker = new Picker();
        picker.setArguments(arguments);
        activity.getFragmentManager().beginTransaction().add(picker, "czyeru_cover_picker").commitAllowingStateLoss();
    }

    /** Opens the picture picker, saves the choice and removes itself. */
    @SuppressWarnings("deprecation")
    public static final class Picker extends Fragment {
        private static final int REQUEST = 0x15D;

        public Picker() {
        }

        @Override
        public void onCreate(Bundle state) {
            super.onCreate(state);
            if (state != null) {
                return;
            }
            try {
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.setType("image/*");
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                startActivityForResult(intent, REQUEST);
            } catch (RuntimeException failure) {
                leave();
                Logger.printException(() -> "Could not open the picture picker", failure);
                Utils.showToastShort("Could not open your pictures");
            }
        }

        @Override
        public void onActivityResult(int request, int result, Intent data) {
            if (request != REQUEST) {
                return;
            }
            Activity activity = getActivity();
            Uri uri = result == Activity.RESULT_OK && data != null ? data.getData() : null;
            Bundle arguments = getArguments();
            leave();
            if (uri == null || activity == null || arguments == null) {
                return;
            }
            Context app = activity.getApplicationContext();
            File target = file(app, arguments.getString("uid"), arguments.getString("id"));
            Utils.runOnBackgroundThread(() -> {
                try {
                    save(app, uri, target);
                    Utils.showToastShort("Cover saved. It shows the next time the list loads.");
                } catch (Throwable failure) {
                    Logger.printException(() -> "Could not save the cover", failure);
                    Utils.showToastShort("Could not use that picture");
                }
            });
        }

        private void leave() {
            if (getFragmentManager() != null) {
                getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
            }
        }
    }

    private static void save(Context context, Uri uri, File target) throws IOException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        decode(context, uri, options);
        int smaller = Math.min(options.outWidth, options.outHeight);
        if (smaller <= 0) {
            throw new IOException("not a picture");
        }
        options.inJustDecodeBounds = false;
        options.inSampleSize = Math.max(1, Integer.highestOneBit(Math.max(1, smaller / SIZE)));
        // shortcut: a photo's rotation mark is not read, add it if sideways covers are reported.
        Bitmap picture = decode(context, uri, options);
        if (picture == null) {
            throw new IOException("unreadable picture");
        }
        int side = Math.min(picture.getWidth(), picture.getHeight());
        Bitmap square = Bitmap.createBitmap(picture, (picture.getWidth() - side) / 2,
                (picture.getHeight() - side) / 2, side, side);
        Bitmap small = Bitmap.createScaledBitmap(square, Math.min(side, SIZE), Math.min(side, SIZE), true);

        File folder = target.getParentFile();
        if (!folder.isDirectory() && !folder.mkdirs()) {
            throw new IOException("no folder");
        }
        File temporary = new File(target.getPath() + ".tmp");
        try (FileOutputStream output = new FileOutputStream(temporary)) {
            if (!small.compress(Bitmap.CompressFormat.JPEG, 90, output)) {
                throw new IOException("could not write");
            }
        }
        if (!temporary.renameTo(target)) {
            throw new IOException("could not replace");
        }
        cache.remove(target.getPath());
    }

    private static Bitmap decode(Context context, Uri uri, BitmapFactory.Options options) throws IOException {
        try (InputStream input = context.getContentResolver().openInputStream(uri)) {
            return BitmapFactory.decodeStream(input, null, options);
        }
    }
}
