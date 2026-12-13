package app.template.extension.zalo.media;

import android.app.Activity;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.Toast;

import java.util.List;
import java.util.regex.Pattern;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * "Custom gallery picker": the gallery button of Zalo's chat picker (QuickPickerView) normally opens
 * Google Photos, and only shows when a server flag is on and Google Photos is installed. The patch makes
 * the button always show in chats, with the chosen app's icon (else Google Photos', else a generic photo
 * icon), and makes a tap open the chosen app, asking with {@link GalleryPickerDialog} when none is chosen
 * yet. A long-press on the button opens the same chooser to change it. The choice is the stored
 * preference, else the patch option baked into {@link #defaultPackage()}. The Google Photos package and
 * provider constants in Zalo's picker are swapped for {@link #launchPackage()} / {@link #providerRegex()} /
 * {@link #containsProvider}. Everything is read on each use, so a change applies without a restart.
 * Approach adapted from quang-patches by mnhqngl (GPL-3.0), which rewrote the strings at patch time.
 */
public final class CustomGalleryPicker {
    private static final String TAG = "CustomGalleryPicker";

    public static final String GOOGLE_PHOTOS = "com.google.android.apps.photos";
    private static final String PROVIDER_SUFFIX = ".contentprovider";
    private static final String ORIGINAL_PROVIDER_REGEX = "content://.*com.google.android.apps.photos.contentprovider/.*";
    /** Request code Zalo's own result handling expects for the gallery app launch. */
    private static final int REQUEST_CODE = 11116;

    /** Package the current launch resolved to; set by {@link #beginLaunch}, read by the picker's own lookups. */
    private static volatile String launchPackage = GOOGLE_PHOTOS;

    private CustomGalleryPicker() { }

    /** Replaced at patch time with the "photosPackage" option; empty means no default was chosen. */
    public static String defaultPackage() {
        return "";
    }

    /** Stored choice, else the patch option; null when nothing is chosen. Not checked for being installed. */
    public static String chosenPackage() {
        try {
            Context context = ZaloEnv.appContext(Patch.CUSTOM_GALLERY_PICKER);
            if (context != null) {
                String stored = NezumiPrefs.of(context).getString(NezumiPrefs.GALLERY_PICKER_PACKAGE, null);
                if (stored != null && !stored.trim().isEmpty()) return stored.trim();
            }
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_GALLERY_PICKER, TAG, "stored gallery app unreadable, using the default", failure);
        }
        String baked = defaultPackage();
        return baked == null || baked.trim().isEmpty() ? null : baked.trim();
    }

    /** Whether {@code packageName} is installed, visible to Zalo and answers GET_CONTENT for any file type. */
    public static boolean isUsable(PackageManager packageManager, String packageName) {
        return findHandler(packageManager, packageName) != null;
    }

    private static ActivityInfo findHandler(PackageManager packageManager, String packageName) {
        try {
            List<ResolveInfo> handlers = packageManager.queryIntentActivities(getContentIntent(), 0);
            for (ResolveInfo handler : handlers) {
                if (handler != null && handler.activityInfo != null && packageName.equals(handler.activityInfo.packageName)) {
                    return handler.activityInfo;
                }
            }
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_GALLERY_PICKER, TAG, "GET_CONTENT lookup failed", failure);
        }
        return null;
    }

    /** The same GET_CONTENT intent Zalo's picker sends; also what the chooser queries. */
    public static Intent getContentIntent() {
        Intent intent = new Intent("android.intent.action.GET_CONTENT");
        intent.setType("*/*");
        intent.addCategory("android.intent.category.OPENABLE");
        intent.putExtra("android.intent.extra.ALLOW_MULTIPLE", true);
        return intent;
    }

    /**
     * Stands in for the Google Photos package in the button's own install check (getPackageInfo), which
     * must pass whether or not Google Photos exists: "android" is always installed and visible.
     */
    public static String alwaysInstalledPackage() {
        return "android";
    }

    /**
     * Replaces {@code PackageManager.getApplicationIcon(googlePhotos)} when the button is built: the
     * chosen app's icon when usable, else Google Photos' when installed, else the generic photo icon.
     */
    public static Drawable buttonIcon(PackageManager packageManager, String ignored) {
        try {
            String chosen = chosenPackage();
            if (chosen != null && isUsable(packageManager, chosen)) return packageManager.getApplicationIcon(chosen);
        } catch (PackageManager.NameNotFoundException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_GALLERY_PICKER, TAG, "chosen gallery app icon unavailable", failure);
        }
        try {
            return packageManager.getApplicationIcon(GOOGLE_PHOTOS);
        } catch (PackageManager.NameNotFoundException | RuntimeException notInstalled) {
            // Falls through to the generic icon.
        }
        try {
            Context context = ZaloEnv.appContext(Patch.CUSTOM_GALLERY_PICKER);
            Drawable photo = context == null ? null : ZaloUi.icon(context, "photo", ZaloUi.isDarkMode(context));
            if (photo != null) return photo;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_GALLERY_PICKER, TAG, "photo icon unavailable", failure);
        }
        return packageManager.getDefaultActivityIcon();
    }

    /** Called with the button right after Zalo creates it: a long-press opens the chooser to change the app. */
    public static void attachLongPress(View button) {
        try {
            button.setOnLongClickListener(view -> {
                Activity activity = ZaloEnv.activityOf(view.getContext());
                if (activity == null) return false;
                chooseAndLaunch(activity);
                return true;
            });
        } catch (RuntimeException failure) {
            NezumiLog.e(Patch.CUSTOM_GALLERY_PICKER, TAG, "long-press on the gallery button not attached", failure);
        }
    }

    /**
     * Hooked at the start of Zalo's launch method (QuickPickerView.N6). Returns true when Zalo's own launch
     * should go on (with {@link #launchPackage()} set), false when it must stop because the chooser opens or
     * nothing can be opened.
     */
    public static boolean beginLaunch(Activity activity) {
        try {
            PackageManager packageManager = activity.getPackageManager();
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.CUSTOM_GALLERY_PICKER, activity);
            String chosen = chosenPackage();
            if (chosen == null) {
                NezumiLog.i(Patch.CUSTOM_GALLERY_PICKER, TAG, "no gallery app chosen, asking");
                chooseAndLaunch(activity);
                return false;
            }
            if (isUsable(packageManager, chosen)) {
                launchPackage = chosen;
                NezumiLog.i(Patch.CUSTOM_GALLERY_PICKER, TAG, "opening gallery app " + chosen);
                return true;
            }
            if (isUsable(packageManager, GOOGLE_PHOTOS)) {
                NezumiLog.w(Patch.CUSTOM_GALLERY_PICKER, TAG, "gallery app " + chosen + " unavailable, using Google Photos");
                Toast.makeText(activity, vietnamese
                    ? "Không tìm thấy ứng dụng đã chọn, dùng Google Photos"
                    : "Chosen app not found, using Google Photos", Toast.LENGTH_SHORT).show();
                launchPackage = GOOGLE_PHOTOS;
                return true;
            }
            NezumiLog.w(Patch.CUSTOM_GALLERY_PICKER, TAG, "gallery app " + chosen + " unavailable, asking");
            Toast.makeText(activity, vietnamese
                ? "Không tìm thấy ứng dụng đã chọn, hãy chọn ứng dụng khác"
                : "Chosen app not found, pick another", Toast.LENGTH_SHORT).show();
            chooseAndLaunch(activity);
            return false;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_GALLERY_PICKER, TAG, "launch resolution failed, using Google Photos", failure);
            launchPackage = GOOGLE_PHOTOS;
            return true;
        }
    }

    /** The package {@link #beginLaunch} chose for the launch in progress. */
    public static String launchPackage() {
        return launchPackage;
    }

    /** Shows the chooser; the picked app is saved as the choice and opened right away. */
    private static void chooseAndLaunch(Activity activity) {
        try {
            GalleryPickerDialog.show(activity, chosenPackage(), packageName -> {
                try {
                    NezumiPrefs.of(activity).edit().putString(NezumiPrefs.GALLERY_PICKER_PACKAGE, packageName).apply();
                    NezumiLog.i(Patch.CUSTOM_GALLERY_PICKER, TAG, "setting gallery_picker_package=" + packageName);
                } catch (RuntimeException failure) {
                    NezumiLog.e(Patch.CUSTOM_GALLERY_PICKER, TAG, "gallery app choice not saved", failure);
                }
                launch(activity, packageName);
            });
        } catch (RuntimeException failure) {
            NezumiLog.e(Patch.CUSTOM_GALLERY_PICKER, TAG, "gallery app chooser failed", failure);
        }
    }

    /** Zalo's own launch for {@code packageName}: GET_CONTENT aimed at its activity, same request code. */
    private static void launch(Activity activity, String packageName) {
        try {
            ActivityInfo handler = findHandler(activity.getPackageManager(), packageName);
            if (handler != null) {
                Intent intent = getContentIntent();
                intent.setComponent(new ComponentName(handler.packageName, handler.name));
                activity.startActivityForResult(intent, REQUEST_CODE);
                return;
            }
            NezumiLog.w(Patch.CUSTOM_GALLERY_PICKER, TAG, "picked gallery app " + packageName + " has no GET_CONTENT activity");
        } catch (RuntimeException failure) {
            NezumiLog.e(Patch.CUSTOM_GALLERY_PICKER, TAG, "opening gallery app " + packageName + " failed", failure);
        }
        Toast.makeText(activity, ZaloEnv.isVietnamese(Patch.CUSTOM_GALLERY_PICKER, activity)
            ? "Không mở được ứng dụng đã chọn" : "Could not open the chosen app", Toast.LENGTH_SHORT).show();
    }

    /**
     * Called with the gallery app's result before Zalo reads it. Zalo only looks at the ClipData, but a
     * single pick from a file app (DocumentsUI) is returned through getData(): wrap it in a ClipData.
     */
    public static void normalizeResult(Intent result) {
        try {
            if (result != null && result.getClipData() == null && result.getData() != null) {
                result.setClipData(ClipData.newRawUri(null, result.getData()));
            }
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_GALLERY_PICKER, TAG, "gallery result not normalized", failure);
        }
    }

    /** Regex Zalo matches picked URIs against: Google Photos' provider, plus the chosen app's when custom. */
    public static String providerRegex() {
        String chosen = chosenPackage();
        if (chosen == null || GOOGLE_PHOTOS.equals(chosen)) return ORIGINAL_PROVIDER_REGEX;
        return "content://.*(?:com.google.android.apps.photos.contentprovider|"
            + Pattern.quote(chosen + PROVIDER_SUFFIX) + ")/.*";
    }

    /** {@code text.contains(googlePhotosProvider)}, also true for the chosen app's provider authority. */
    public static boolean containsProvider(String text, CharSequence googlePhotosProvider) {
        if (text.contains(googlePhotosProvider)) return true;
        String chosen = chosenPackage();
        return chosen != null && !GOOGLE_PHOTOS.equals(chosen) && text.contains(chosen + PROVIDER_SUFFIX);
    }
}
