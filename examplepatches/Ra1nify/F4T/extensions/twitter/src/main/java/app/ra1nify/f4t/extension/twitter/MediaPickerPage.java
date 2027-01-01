package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.util.LruCache;
import android.util.Size;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** MediaStore picker with permission gating, filters, and multi-select. */
final class MediaPickerPage implements HarpyPage {

    interface Host {
        void onMediaPickerCancel();

        void onMediaPickerPicked(List<Uri> uris, int targetThreadIndex);
    }

    private static final String TAG = "F4THarpyMediaPicker";
    private static final int REQUEST_PERMISSION = 4310;
    private static final int REQUEST_CAPTURE_PHOTO = 4311;
    private static final int REQUEST_CAPTURE_VIDEO = 4312;
    private static final int FILTER_ALL = 0;
    private static final int FILTER_IMAGES = 1;
    private static final int FILTER_VIDEOS = 2;
    private static final int MAX_SELECTED = 4;
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();

    private static final class MediaItem {
        Uri uri;
        String mime;
        String bucket;
        int mediaType;
        long durationMs;
        long dateAdded;
    }

    private final Activity activity;
    private final Host host;
    private final HarpyTheme theme;
    private final int topInsetPx;
    private final int targetThreadIndex;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private LinearLayout rootView;
    private GridView gridView;
    private LinearLayout loadingView;
    private LinearLayout emptyView;
    private TextView emptyTitle;
    private TextView emptyHint;
    private TextView grantButton;
    private TextView confirmButton;
    private TextView titleView;
    private ImageView backButton;
    private final List<TextView> tabViews = new ArrayList<>();
    private final List<TextView> albumViews = new ArrayList<>();
    private LinearLayout albumRow;
    private HorizontalScrollView albumScroll;

    private final List<MediaItem> allItems = new ArrayList<>();
    private final List<MediaItem> visibleItems = new ArrayList<>();
    private final List<String> albums = new ArrayList<>();
    private final LinkedHashMap<String, MediaItem> selected = new LinkedHashMap<>();
    private final LruCache<String, Bitmap> thumbCache =
            new LruCache<String, Bitmap>(12 * 1024 * 1024) {
                @Override
                protected int sizeOf(String key, Bitmap value) {
                    return value != null ? value.getByteCount() : 0;
                }
            };

    private MediaAdapter adapter;
    private int filterMode = FILTER_ALL;
    private String activeAlbum = "";
    private boolean loading;
    private boolean destroyed;
    private int thumbSizePx;
    private Uri pendingCaptureUri;

    MediaPickerPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                    int targetThreadIndex) {
        this.activity = activity;
        this.host = host;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.topInsetPx = Math.max(0, topInsetPx);
        this.targetThreadIndex = targetThreadIndex;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        destroyed = false;
        thumbSizePx = Math.max(dp(96), dp(140));

        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.VERTICAL);
        rootView.setBackgroundColor(theme.background);

        View topSpacer = new View(activity);
        rootView.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        rootView.addView(buildHeader(), new LinearLayout.LayoutParams(-1, dp(52)));
        rootView.addView(buildTabStrip(), new LinearLayout.LayoutParams(-1, -2));
        rootView.addView(buildAlbumStrip(), new LinearLayout.LayoutParams(-1, -2));
        rootView.addView(buildContent(), new LinearLayout.LayoutParams(-1, 0, 1f));

        updateConfirmState();
        updateTabStyles();
        ensureLoaded();
        return rootView;
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), 0, dp(12), 0);

        backButton = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.text);
        int size = dp(40);
        int pad = dp(10);
        backButton.setPadding(pad, pad, pad, pad);
        backButton.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        HarpyA11y.button(backButton, HarpyI18n.t("common.back", "back"));
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (host != null) host.onMediaPickerCancel();
            }
        });
        header.addView(backButton, new LinearLayout.LayoutParams(size, size));

        titleView = new TextView(activity);
        titleView.setText(HarpyI18n.t("media_picker.title", "choose media"));
        titleView.setTextSize(18 + theme.fontDelta);
        titleView.setTypeface(Fonts.comfortaa(activity, true));
        titleView.setTextColor(theme.text);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, -2, 1f);
        titleLp.leftMargin = dp(8);
        header.addView(titleView, titleLp);

        ImageView cameraButton = HarpyIcons.create(activity,
                HarpyIcons.Icon.VIDEO, dp(20), theme.text);
        cameraButton.setPadding(pad, pad, pad, pad);
        cameraButton.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        HarpyA11y.button(cameraButton, HarpyI18n.t("media_picker.camera", "camera"));
        cameraButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCameraDialog();
            }
        });
        LinearLayout.LayoutParams camLp = new LinearLayout.LayoutParams(size, size);
        camLp.rightMargin = dp(4);
        header.addView(cameraButton, camLp);

        confirmButton = new TextView(activity);
        confirmButton.setTextSize(13 + theme.fontDelta);
        confirmButton.setTypeface(Fonts.comfortaa(activity, true));
        confirmButton.setGravity(Gravity.CENTER);
        confirmButton.setSingleLine(true);
        confirmButton.setPadding(dp(14), dp(8), dp(14), dp(8));
        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loading || selected.isEmpty()) return;
                List<Uri> uris = new ArrayList<>();
                for (MediaItem item : selected.values()) {
                    if (item != null && item.uri != null) uris.add(item.uri);
                }
                if (uris.isEmpty()) return;
                if (host != null) host.onMediaPickerPicked(uris, targetThreadIndex);
            }
        });
        header.addView(confirmButton, new LinearLayout.LayoutParams(-2, -2));
        return header;
    }

    private void showCameraDialog() {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        final HarpyDialog[] holder = new HarpyDialog[1];

        TextView photoRow = new TextView(activity);
        photoRow.setText(HarpyI18n.t("media_picker.take_photo", "take photo"));
        photoRow.setTextSize(15);
        photoRow.setTypeface(Fonts.openSans(activity, false));
        photoRow.setTextColor(theme.text);
        photoRow.setPadding(dp(12), dp(14), dp(12), dp(14));
        photoRow.setBackground(HarpyButtons.transparentRipple(activity, theme, 10));
        photoRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
                launchCameraPhoto();
            }
        });
        list.addView(photoRow, new LinearLayout.LayoutParams(-1, -2));

        TextView videoRow = new TextView(activity);
        videoRow.setText(HarpyI18n.t("media_picker.record_video", "record video"));
        videoRow.setTextSize(15);
        videoRow.setTypeface(Fonts.openSans(activity, false));
        videoRow.setTextColor(theme.text);
        videoRow.setPadding(dp(12), dp(14), dp(12), dp(14));
        videoRow.setBackground(HarpyButtons.transparentRipple(activity, theme, 10));
        videoRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
                launchCameraVideo();
            }
        });
        list.addView(videoRow, new LinearLayout.LayoutParams(-1, -2));

        holder[0] = new HarpyDialog.Builder(activity, theme)
                .tag("f4t_camera_picker_dialog")
                .title(HarpyI18n.t("media_picker.camera", "camera"))
                .view(list)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .show();
    }

    private void launchCameraPhoto() {
        try {
            android.content.ContentValues values = new android.content.ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME,
                    "harpy_" + System.currentTimeMillis() + ".jpg");
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            Uri out = activity.getContentResolver().insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (out == null) {
                HarpyToast.show(activity, theme,
                        HarpyI18n.t("media_picker.camera_unavailable", "camera unavailable"), true);
                return;
            }
            pendingCaptureUri = out;
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, out);
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivityForResult(intent, REQUEST_CAPTURE_PHOTO);
        } catch (Throwable t) {
            cleanupPendingCapture();
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("media_picker.camera_unavailable", "camera unavailable"), true);
        }
    }

    private void launchCameraVideo() {
        try {
            android.content.ContentValues values = new android.content.ContentValues();
            values.put(MediaStore.Video.Media.DISPLAY_NAME,
                    "harpy_" + System.currentTimeMillis() + ".mp4");
            values.put(MediaStore.Video.Media.MIME_TYPE, "video/mp4");
            Uri out = activity.getContentResolver().insert(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
            Intent intent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
            if (out != null) {
                pendingCaptureUri = out;
                intent.putExtra(MediaStore.EXTRA_OUTPUT, out);
                intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }
            activity.startActivityForResult(intent, REQUEST_CAPTURE_VIDEO);
        } catch (Throwable t) {
            cleanupPendingCapture();
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("media_picker.camera_unavailable", "camera unavailable"), true);
        }
    }

    private void cleanupPendingCapture() {
        if (pendingCaptureUri != null) {
            try {
                activity.getContentResolver().delete(pendingCaptureUri, null, null);
            } catch (Throwable ignored) {
            }
            pendingCaptureUri = null;
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_CAPTURE_PHOTO && requestCode != REQUEST_CAPTURE_VIDEO) {
            return;
        }
        if (resultCode == Activity.RESULT_OK) {
            Uri out = (data != null && data.getData() != null)
                    ? data.getData() : pendingCaptureUri;
            pendingCaptureUri = null;
            if (out != null && host != null) {
                host.onMediaPickerPicked(
                        java.util.Collections.singletonList(out), targetThreadIndex);
            }
        } else {
            cleanupPendingCapture();
        }
    }

    private View buildTabStrip() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(4), dp(16), dp(6));

        String[] labels = new String[] {
                HarpyI18n.t("media_picker.tab_all", "all"),
                HarpyI18n.t("media_picker.tab_images", "photos"),
                HarpyI18n.t("media_picker.tab_videos", "videos")
        };
        tabViews.clear();
        for (int i = 0; i < labels.length; i++) {
            final int mode = i;
            TextView tab = new TextView(activity);
            tab.setText(labels[i]);
            tab.setTextSize(13 + theme.fontDelta);
            tab.setTypeface(Fonts.comfortaa(activity, false));
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(dp(14), dp(7), dp(14), dp(7));
            tab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (filterMode == mode) return;
                    filterMode = mode;
                    updateTabStyles();
                    applyFilters();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            if (i > 0) lp.leftMargin = dp(8);
            row.addView(tab, lp);
            tabViews.add(tab);
        }
        return row;
    }

    private View buildAlbumStrip() {
        albumScroll = new HorizontalScrollView(activity);
        albumScroll.setHorizontalScrollBarEnabled(false);
        albumScroll.setClipToPadding(false);
        albumScroll.setPadding(dp(16), 0, dp(16), dp(8));
        albumRow = new LinearLayout(activity);
        albumRow.setOrientation(LinearLayout.HORIZONTAL);
        albumRow.setGravity(Gravity.CENTER_VERTICAL);
        albumScroll.addView(albumRow, new HorizontalScrollView.LayoutParams(-2, -2));
        rebuildAlbumChips();
        return albumScroll;
    }

    private void rebuildAlbumChips() {
        if (albumRow == null) return;
        albumRow.removeAllViews();
        albumViews.clear();
        List<String> entries = new ArrayList<>();
        entries.add("");
        entries.addAll(albums);
        for (int i = 0; i < entries.size(); i++) {
            final String album = entries.get(i);
            TextView chip = new TextView(activity);
            chip.setText(album.isEmpty()
                    ? HarpyI18n.t("media_picker.recent", "recent")
                    : album);
            chip.setTag(album);
            chip.setTextSize(12 + theme.fontDelta);
            chip.setTypeface(Fonts.comfortaa(activity, false));
            chip.setSingleLine(true);
            chip.setPadding(dp(12), dp(5), dp(12), dp(5));
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (album.equals(activeAlbum)) return;
                    activeAlbum = album;
                    updateAlbumStyles();
                    applyFilters();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            if (i > 0) lp.leftMargin = dp(8);
            albumRow.addView(chip, lp);
            albumViews.add(chip);
        }
        updateAlbumStyles();
    }

    private View buildContent() {
        FrameLayout content = new FrameLayout(activity);

        gridView = new GridView(activity);
        gridView.setNumColumns(3);
        gridView.setHorizontalSpacing(dp(4));
        gridView.setVerticalSpacing(dp(4));
        gridView.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        gridView.setPadding(dp(12), dp(4), dp(12), dp(16));
        gridView.setClipToPadding(false);
        gridView.setSelector(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        gridView.setVerticalScrollBarEnabled(false);
        gridView.setVisibility(View.GONE);
        adapter = new MediaAdapter();
        gridView.setAdapter(adapter);
        content.addView(gridView, new FrameLayout.LayoutParams(-1, -1));

        loadingView = new LinearLayout(activity);
        loadingView.setOrientation(LinearLayout.VERTICAL);
        loadingView.setGravity(Gravity.CENTER);
        HarpySpinner spinner = new HarpySpinner(activity, theme);
        loadingView.addView(spinner, new LinearLayout.LayoutParams(dp(36), dp(36)));
        TextView loadingText = new TextView(activity);
        loadingText.setText(HarpyI18n.t("media_picker.loading", "loading media..."));
        loadingText.setTextSize(13 + theme.fontDelta);
        loadingText.setTypeface(Fonts.openSans(activity, false));
        loadingText.setTextColor(theme.subtext);
        LinearLayout.LayoutParams ltp = new LinearLayout.LayoutParams(-2, -2);
        ltp.topMargin = dp(10);
        loadingView.addView(loadingText, ltp);
        content.addView(loadingView, new FrameLayout.LayoutParams(-1, -1));

        emptyView = new LinearLayout(activity);
        emptyView.setOrientation(LinearLayout.VERTICAL);
        emptyView.setGravity(Gravity.CENTER);
        emptyView.setPadding(dp(24), dp(24), dp(24), dp(24));
        ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.PHOTO, dp(42),
                HarpyTheme.withAlpha(theme.subtext, 0xAA));
        emptyView.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));
        emptyTitle = new TextView(activity);
        emptyTitle.setTextSize(16 + theme.fontDelta);
        emptyTitle.setTypeface(Fonts.comfortaa(activity, false));
        emptyTitle.setTextColor(theme.text);
        emptyTitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams etl = new LinearLayout.LayoutParams(-2, -2);
        etl.topMargin = dp(12);
        emptyView.addView(emptyTitle, etl);
        emptyHint = new TextView(activity);
        emptyHint.setTextSize(13 + theme.fontDelta);
        emptyHint.setTypeface(Fonts.openSans(activity, false));
        emptyHint.setTextColor(theme.subtext);
        emptyHint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams ehl = new LinearLayout.LayoutParams(-2, -2);
        ehl.topMargin = dp(6);
        emptyView.addView(emptyHint, ehl);
        grantButton = new TextView(activity);
        grantButton.setText(HarpyI18n.t("media_picker.grant_access", "allow photo access"));
        grantButton.setTextSize(13 + theme.fontDelta);
        grantButton.setTypeface(Fonts.comfortaa(activity, true));
        grantButton.setGravity(Gravity.CENTER);
        grantButton.setPadding(dp(18), dp(10), dp(18), dp(10));
        grantButton.setBackground(rounded(theme.primary, 18f));
        grantButton.setTextColor(theme.onPrimary);
        grantButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requestMediaPermissions();
            }
        });
        LinearLayout.LayoutParams gbl = new LinearLayout.LayoutParams(-2, -2);
        gbl.topMargin = dp(16);
        emptyView.addView(grantButton, gbl);
        emptyView.setVisibility(View.GONE);
        content.addView(emptyView, new FrameLayout.LayoutParams(-1, -1));

        return content;
    }

    private String[] requiredPermissions() {
        if (Build.VERSION.SDK_INT >= 34) {
            return new String[] {
                    android.Manifest.permission.READ_MEDIA_IMAGES,
                    android.Manifest.permission.READ_MEDIA_VIDEO,
                    "android.permission.READ_MEDIA_VISUAL_USER_SELECTED"
            };
        }
        if (Build.VERSION.SDK_INT >= 33) {
            return new String[] {
                    android.Manifest.permission.READ_MEDIA_IMAGES,
                    android.Manifest.permission.READ_MEDIA_VIDEO
            };
        }
        return new String[] { android.Manifest.permission.READ_EXTERNAL_STORAGE };
    }

    private boolean hasMediaPermission() {
        if (Build.VERSION.SDK_INT >= 23) {
            for (String perm : requiredPermissions()) {
                if (activity.checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }

    private void requestMediaPermissions() {
        if (Build.VERSION.SDK_INT < 23) {
            loadMedia();
            return;
        }
        activity.requestPermissions(requiredPermissions(), REQUEST_PERMISSION);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        if (requestCode != REQUEST_PERMISSION) return;
        if (hasMediaPermission()) {
            loadMedia();
        } else {
            showEmpty(HarpyI18n.t("media_picker.permission_title", "photo access needed"),
                    HarpyI18n.t("media_picker.permission_hint",
                            "allow access to pick photos and videos"),
                    true);
        }
    }

    private void ensureLoaded() {
        if (!hasMediaPermission()) {
            showEmpty(HarpyI18n.t("media_picker.permission_title", "photo access needed"),
                    HarpyI18n.t("media_picker.permission_hint",
                            "allow access to pick photos and videos"),
                    true);
            return;
        }
        loadMedia();
    }

    private void loadMedia() {
        if (destroyed || loading) return;
        loading = true;
        loadingView.setVisibility(View.VISIBLE);
        emptyView.setVisibility(View.GONE);
        gridView.setVisibility(View.GONE);

        WORKER.execute(new Runnable() {
            @Override
            public void run() {
                final List<MediaItem> loaded = new ArrayList<>();
                final LinkedHashSet<String> bucketSet = new LinkedHashSet<>();
                Cursor cursor = null;
                try {
                    ContentResolver resolver = activity.getContentResolver();
                    Uri collection = MediaStore.Files.getContentUri("external");
                    String[] projection = new String[] {
                            MediaStore.Files.FileColumns._ID,
                            MediaStore.Files.FileColumns.MEDIA_TYPE,
                            MediaStore.Files.FileColumns.MIME_TYPE,
                            MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME,
                            MediaStore.Files.FileColumns.DATE_ADDED,
                            MediaStore.Files.FileColumns.DURATION
                    };
                    String selection = MediaStore.Files.FileColumns.MEDIA_TYPE + " IN (?, ?)";
                    String[] args = new String[] {
                            String.valueOf(MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE),
                            String.valueOf(MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO)
                    };
                    String sort = MediaStore.Files.FileColumns.DATE_ADDED + " DESC";
                    cursor = resolver.query(collection, projection, selection, args, sort);
                    if (cursor != null) {
                        int idCol = cursor.getColumnIndex(MediaStore.Files.FileColumns._ID);
                        int typeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.MEDIA_TYPE);
                        int mimeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.MIME_TYPE);
                        int bucketCol = cursor.getColumnIndex(
                                MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME);
                        int dateCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATE_ADDED);
                        int durCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DURATION);
                        while (cursor.moveToNext() && loaded.size() < 300) {
                            long id = idCol >= 0 ? cursor.getLong(idCol) : -1L;
                            if (id < 0L) continue;
                            int type = typeCol >= 0
                                    ? cursor.getInt(typeCol)
                                    : MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE;
                            String mime = mimeCol >= 0 ? cursor.getString(mimeCol) : null;
                            if (mime != null && mime.startsWith("image/gif")) continue;
                            MediaItem item = new MediaItem();
                            item.mediaType = type;
                            item.mime = mime;
                            item.bucket = bucketCol >= 0 && cursor.getString(bucketCol) != null
                                    ? cursor.getString(bucketCol) : "";
                            item.durationMs = durCol >= 0 ? cursor.getLong(durCol) : 0L;
                            item.dateAdded = dateCol >= 0 ? cursor.getLong(dateCol) : 0L;
                            Uri base = type == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO
                                    ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                                    : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                            item.uri = ContentUris.withAppendedId(base, id);
                            loaded.add(item);
                            if (!item.bucket.isEmpty()) bucketSet.add(item.bucket);
                        }
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "media query failed", t);
                } finally {
                    if (cursor != null) {
                        try {
                            cursor.close();
                        } catch (Throwable ignored) {
                        }
                    }
                }
                final List<String> bucketList = new ArrayList<>(bucketSet);
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (destroyed) return;
                        loading = false;
                        allItems.clear();
                        allItems.addAll(loaded);
                        albums.clear();
                        albums.addAll(bucketList);
                        if (!activeAlbum.isEmpty() && !albums.contains(activeAlbum)) {
                            activeAlbum = "";
                        }
                        rebuildAlbumChips();
                        applyFilters();
                        if (allItems.isEmpty()) {
                            showEmpty(HarpyI18n.t("media_picker.empty_title", "no photos or videos"),
                                    HarpyI18n.t("media_picker.empty_hint",
                                            "media you save on this device will appear here"),
                                    false);
                        }
                    }
                });
            }
        });
    }

    private void showEmpty(String title, String hint, boolean showGrant) {
        if (destroyed) return;
        loadingView.setVisibility(View.GONE);
        gridView.setVisibility(View.GONE);
        emptyView.setVisibility(View.VISIBLE);
        emptyTitle.setText(title);
        emptyHint.setText(hint);
        grantButton.setVisibility(showGrant ? View.VISIBLE : View.GONE);
    }

    private void applyFilters() {
        visibleItems.clear();
        for (MediaItem item : allItems) {
            if (item == null) continue;
            if (filterMode == FILTER_IMAGES
                    && item.mediaType != MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE) {
                continue;
            }
            if (filterMode == FILTER_VIDEOS
                    && item.mediaType != MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO) {
                continue;
            }
            if (!activeAlbum.isEmpty() && !activeAlbum.equals(item.bucket)) continue;
            visibleItems.add(item);
        }
        if (adapter != null) adapter.notifyDataSetChanged();
        if (visibleItems.isEmpty()) {
            if (allItems.isEmpty()) return;
            showEmpty(HarpyI18n.t("media_picker.empty_title", "no photos or videos"),
                    HarpyI18n.t("media_picker.empty_hint",
                            "media you save on this device will appear here"),
                    false);
        } else {
            loadingView.setVisibility(View.GONE);
            emptyView.setVisibility(View.GONE);
            gridView.setVisibility(View.VISIBLE);
        }
    }

    private void updateTabStyles() {
        for (int i = 0; i < tabViews.size(); i++) {
            TextView tab = tabViews.get(i);
            boolean selected = i == filterMode;
            tab.setTextColor(selected ? theme.onPrimary : theme.text);
            tab.setBackground(rounded(selected ? theme.primary : theme.card, 16f));
            tab.setTypeface(Fonts.comfortaa(activity, selected));
            HarpyA11y.tab(tab, tab.getText(), selected);
        }
    }

    private void updateAlbumStyles() {
        for (TextView chip : albumViews) {
            if (chip == null) continue;
            boolean selected = String.valueOf(chip.getTag()).equals(activeAlbum);
            chip.setTextColor(selected ? theme.primary : theme.subtext);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(selected
                    ? HarpyTheme.withAlpha(theme.primary, 0x22) : theme.card);
            bg.setCornerRadius(dp(14));
            bg.setStroke(Math.max(1, dp(1)),
                    selected ? theme.primary : HarpyTheme.withAlpha(theme.divider, 0x55));
            chip.setBackground(bg);
            chip.setTypeface(Fonts.comfortaa(activity, selected));
        }
    }

    private void updateConfirmState() {
        if (confirmButton == null) return;
        boolean enabled = !loading && !selected.isEmpty();
        confirmButton.setText(selected.isEmpty()
                ? HarpyI18n.t("media_picker.add", "add")
                : HarpyI18n.tf("media_picker.add_count", "add (%d)", selected.size()));
        confirmButton.setTextColor(enabled ? theme.onPrimary : theme.subtext);
        confirmButton.setBackground(rounded(enabled ? theme.primary : theme.card, 18f));
        confirmButton.setEnabled(enabled);
        confirmButton.setAlpha(enabled ? 1f : 0.7f);
    }

    private void toggleItem(MediaItem item) {
        if (item == null || item.uri == null) return;
        String key = item.uri.toString();
        if (selected.containsKey(key)) {
            selected.remove(key);
        } else {
            boolean isVideo = item.mediaType == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO;
            if (isVideo && !selected.isEmpty()) {
                selected.clear();
                selected.put(key, item);
            } else if (!isVideo) {
                for (MediaItem existing : selected.values()) {
                    if (existing != null && existing.mediaType
                            == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO) {
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("compose.invalid_selection",
                                        "invalid selection\nadd up to 4 images, 1 gif or 1 video"),
                                true);
                        return;
                    }
                }
                if (selected.size() >= MAX_SELECTED) {
                    HarpyToast.show(activity, theme,
                            HarpyI18n.t("compose.too_many_images",
                                    "only up to 4 images can be attached"),
                            false);
                    return;
                }
                selected.put(key, item);
            } else {
                selected.put(key, item);
            }
        }
        updateConfirmState();
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    private void loadThumb(final MediaItem item, final ImageView target) {
        if (item == null || target == null) return;
        final String key = item.uri.toString();
        Bitmap cached = thumbCache.get(key);
        if (cached != null && !cached.isRecycled()) {
            target.setImageBitmap(cached);
            return;
        }
        final int size = thumbSizePx;
        target.setTag(key);
        target.setImageDrawable(null);
        target.setBackgroundColor(0xFF16161C);
        WORKER.execute(new Runnable() {
            @Override
            public void run() {
                Bitmap bmp = null;
                try {
                    if (Build.VERSION.SDK_INT >= 29) {
                        bmp = activity.getContentResolver().loadThumbnail(
                                item.uri, new Size(size, size), null);
                    } else {
                        bmp = MediaStore.Images.Thumbnails.getThumbnail(
                                activity.getContentResolver(), ContentUris.parseId(item.uri),
                                MediaStore.Images.Thumbnails.MINI_KIND, null);
                    }
                } catch (Throwable ignored) {
                }
                final Bitmap loaded = bmp;
                if (loaded != null) thumbCache.put(key, loaded);
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (destroyed || loaded == null) return;
                        if (target.getTag() != null && key.equals(target.getTag().toString())) {
                            target.setImageBitmap(loaded);
                        }
                    }
                });
            }
        });
    }

    private final class MediaAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return visibleItems.size();
        }

        @Override
        public Object getItem(int position) {
            return position >= 0 && position < visibleItems.size()
                    ? visibleItems.get(position) : null;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            TileHolder holder;
            if (convertView instanceof FrameLayout && convertView.getTag() instanceof TileHolder) {
                holder = (TileHolder) convertView.getTag();
            } else {
                FrameLayout tile = new FrameLayout(activity);
                int contentWidth = HarpyLayout.pageContentWidthPx(activity);
                if (contentWidth <= 0) contentWidth = HarpyLayout.windowWidthPx(activity);
                int size = Math.max(dp(88), (contentWidth - dp(40)) / 3);
                tile.setLayoutParams(new GridView.LayoutParams(size, size));

                ImageView image = new ImageView(activity);
                image.setScaleType(ImageView.ScaleType.CENTER_CROP);
                tile.addView(image, new FrameLayout.LayoutParams(-1, -1));

                TextView badge = new TextView(activity);
                badge.setTextSize(10);
                badge.setTypeface(Fonts.openSans(activity, true));
                badge.setTextColor(Color.WHITE);
                badge.setPadding(dp(6), dp(2), dp(6), dp(2));
                badge.setBackground(rounded(0xAA000000, 6f));
                FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(-2, -2);
                blp.gravity = Gravity.BOTTOM | Gravity.END;
                blp.rightMargin = dp(6);
                blp.bottomMargin = dp(6);
                tile.addView(badge, blp);

                TextView check = new TextView(activity);
                check.setTextSize(12);
                check.setTextColor(Color.WHITE);
                check.setGravity(Gravity.CENTER);
                FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(dp(24), dp(24));
                clp.gravity = Gravity.TOP | Gravity.END;
                clp.topMargin = dp(6);
                clp.rightMargin = dp(6);
                tile.addView(check, clp);

                holder = new TileHolder();
                holder.image = image;
                holder.badge = badge;
                holder.check = check;
                tile.setTag(holder);
                convertView = tile;
            }
            final MediaItem item = visibleItems.get(position);
            holder.badge.setVisibility(View.GONE);
            if (item != null) {
                if (item.mediaType == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO) {
                    holder.badge.setVisibility(View.VISIBLE);
                    holder.badge.setText("\u25B6 " + formatDuration(item.durationMs));
                }
                boolean isSelected = selected.containsKey(item.uri.toString());
                holder.check.setVisibility(isSelected ? View.VISIBLE : View.GONE);
                holder.check.setText("\u2713");
                holder.check.setBackground(oval(isSelected ? theme.primary : 0x88000000));
                holder.image.setPadding(isSelected ? dp(3) : 0, isSelected ? dp(3) : 0,
                        isSelected ? dp(3) : 0, isSelected ? dp(3) : 0);
                holder.image.setBackgroundColor(isSelected ? theme.primary : 0xFF16161C);
                loadThumb(item, holder.image);
                final MediaItem clickItem = item;
                convertView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        toggleItem(clickItem);
                    }
                });
            }
            return convertView;
        }
    }

    private static final class TileHolder {
        ImageView image;
        TextView badge;
        TextView check;
    }

    private static String formatDuration(long ms) {
        if (ms <= 0L) return "0:00";
        long total = ms / 1000L;
        long min = total / 60L;
        long sec = total % 60L;
        return min + ":" + (sec < 10 ? "0" : "") + sec;
    }

    private GradientDrawable rounded(int color, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private GradientDrawable oval(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        return d;
    }

    private int dp(float value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    @Override
    public boolean onBackPressed() {
        if (host != null) {
            host.onMediaPickerCancel();
            return true;
        }
        return false;
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        mainHandler.removeCallbacksAndMessages(null);
        if (gridView != null) gridView.setAdapter(null);
        thumbCache.evictAll();
    }
}
