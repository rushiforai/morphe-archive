package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Size;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import fr.josselinonduty.snapchat.ui.Ui;

/**
 * SnapVault browser: lists media that SnapVault and Link Vault saved into the shared
 * Pictures / Movies / Music / Download → SnapVault folders, with thumbnails, open, share,
 * delete, BC47 favourites/search-by-type and CC06 exact-duplicate review.
 */
public final class VaultBrowserDialog extends Dialog {
    private static final int MAX_ITEMS = 800;

    private static final class Item {
        Uri uri;
        String name;
        String mime;
        String favKey;
        long size;
        long dateMs;
        boolean image;
        boolean video;
        boolean audio;
    }

    private final Activity activity;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "SnapTweaksVaultBrowser");
        t.setDaemon(true);
        return t;
    });

    private LinearLayout listBox;
    private LinearLayout filterRow;
    private EditText searchField;
    private TextView status;
    private boolean loading;
    private boolean reviewAfterReload;
    private String filterMode = "all";
    private String query = "";
    private final List<Item> allItems = new ArrayList<>();
    private AlertDialog duplicatesDialog;

    public VaultBrowserDialog(Activity activity) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        this.activity = activity;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.dimAmount = 0.6f;
            window.setAttributes(lp);
        }
        buildUi();
        reload();
    }

    private void buildUi() {
        Context c = getContext();
        int topInset = Ui.statusBarHeight(c);
        int navInset = Ui.navBarHeight(c);

        FrameLayout root = new FrameLayout(c);
        root.setPadding(Ui.dp(c, 8f), topInset + Ui.dp(c, 8f), Ui.dp(c, 8f), navInset + Ui.dp(c, 8f));

        LinearLayout panel = Ui.vertical(c);
        panel.setBackground(Ui.panelBackground(c));
        panel.setElevation(Ui.dpf(c, 18f));
        panel.setPadding(Ui.dp(c, 14f), Ui.dp(c, 12f), Ui.dp(c, 14f), Ui.dp(c, 12f));

        LinearLayout header = Ui.horizontal(c);
        LinearLayout titles = Ui.vertical(c);
        titles.addView(Ui.title(c, "SnapVault", 22f, Ui.textPrimary(c)));
        TextView sub = Ui.text(c, "Saved snaps, videos & Link Vault downloads", 11.5f, Ui.textSecondary(c), 0);
        sub.setPadding(0, Ui.dp(c, 3f), 0, 0);
        titles.addView(sub);
        header.addView(titles, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView refresh = Ui.button(c, "Refresh", false);
        refresh.setOnClickListener(v -> reload());
        header.addView(refresh, Ui.margins(Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(c, 36f)), 0, 0, Ui.dp(c, 6f), 0));
        TextView close = Ui.button(c, "Close", false);
        close.setOnClickListener(v -> dismiss());
        header.addView(close, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(c, 36f)));
        panel.addView(header);

        status = Ui.text(c, "Reading SnapVault…", 12f, Ui.textSecondary(c), 0);
        status.setPadding(Ui.dp(c, 2f), Ui.dp(c, 8f), Ui.dp(c, 2f), Ui.dp(c, 6f));
        panel.addView(status);

        LinearLayout tools = Ui.horizontal(c);
        searchField = new EditText(c);
        searchField.setHint(Loc.t("Search name or type (photo, video, audio, file)"));
        searchField.setSingleLine(true);
        searchField.setTextSize(13f);
        searchField.setTextColor(Ui.textPrimary(c));
        searchField.setHintTextColor(Ui.textSecondary(c));
        searchField.setBackground(Ui.softButtonDrawable(c, 14f));
        searchField.setPadding(Ui.dp(c, 12f), 0, Ui.dp(c, 12f), 0);
        searchField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                query = s == null ? "" : s.toString().trim().toLowerCase(Locale.US);
                renderFiltered();
            }
        });
        tools.addView(searchField, Ui.lp(0, Ui.dp(c, 38f), 1f));
        TextView dup = Ui.button(c, "Duplicates", false);
        dup.setOnClickListener(v -> reviewDuplicates());
        tools.addView(dup, Ui.margins(Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(c, 38f)), Ui.dp(c, 6f), 0, 0, 0));
        panel.addView(tools);

        HorizontalScrollView chipScroll = new HorizontalScrollView(c);
        chipScroll.setHorizontalScrollBarEnabled(false);
        filterRow = Ui.horizontal(c);
        filterRow.setPadding(0, Ui.dp(c, 8f), 0, Ui.dp(c, 4f));
        chipScroll.addView(filterRow);
        panel.addView(chipScroll);

        ScrollView scroll = new ScrollView(c);
        scroll.setFillViewport(true);
        listBox = Ui.vertical(c);
        scroll.addView(listBox, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        panel.addView(scroll, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        root.addView(panel, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

    private void rebuildFilterChips() {
        Context c = getContext();
        filterRow.removeAllViews();
        String[][] chips = {
                {"all", "All"}, {"fav", "\u2605 Favs"}, {"image", "Photos"}, {"video", "Videos"},
                {"audio", "Audio"}, {"file", "Files"}
        };
        for (final String[] chip : chips) {
            boolean active = chip[0].equals(filterMode);
            TextView btn = Ui.button(c, chip[1], active);
            btn.setMinWidth(0);
            btn.setMinimumWidth(0);
            btn.setPadding(Ui.dp(c, 10f), 0, Ui.dp(c, 10f), 0);
            btn.setOnClickListener(v -> {
                filterMode = chip[0];
                rebuildFilterChips();
                renderFiltered();
            });
            filterRow.addView(btn, Ui.margins(Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(c, 34f)), 0, 0, Ui.dp(c, 6f), 0));
        }
    }

    private void reload() {
        if (loading) return;
        loading = true;
        status.setText(Loc.t("Reading SnapVault…"));
        listBox.removeAllViews();
        io.execute(() -> {
            final List<Item> items = queryItems();
            main.post(() -> {
                loading = false;
                if (!isShowing()) return;
                allItems.clear();
                allItems.addAll(items);
                if (items.size() < MAX_ITEMS) {
                    List<String> available = new ArrayList<>();
                    for (Item item : items) available.add(item.favKey);
                    VaultTools.pruneFavourites(available);
                }
                rebuildFilterChips();
                renderFiltered();
                if (reviewAfterReload) {
                    reviewAfterReload = false;
                    reviewDuplicates();
                }
            });
        });
    }

    private List<Item> queryItems() {
        List<Item> out = new ArrayList<>();
        ContentResolver resolver = activity.getContentResolver();
        if (Build.VERSION.SDK_INT >= 29) {
            collect(resolver, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "Pictures/SnapVault%", "image/*", out);
            collect(resolver, MediaStore.Video.Media.EXTERNAL_CONTENT_URI, "Movies/SnapVault%", "video/*", out);
            collect(resolver, MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, "Music/SnapVault%", "audio/*", out);
            collect(resolver, MediaStore.Files.getContentUri("external"), "Download/SnapVault%", "application/octet-stream", out);
        } else {
            collectLegacy(resolver, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*", out);
            collectLegacy(resolver, MediaStore.Video.Media.EXTERNAL_CONTENT_URI, "video/*", out);
            collectLegacy(resolver, MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, "audio/*", out);
            collectLegacy(resolver, MediaStore.Files.getContentUri("external"), "application/octet-stream", out);
        }
        Collections.sort(out, new Comparator<Item>() {
            @Override
            public int compare(Item a, Item b) {
                return Long.compare(b.dateMs, a.dateMs);
            }
        });
        if (out.size() > MAX_ITEMS) out = new ArrayList<>(out.subList(0, MAX_ITEMS));
        return out;
    }

    private void collect(ContentResolver resolver, Uri collection, String prefix, String fallbackMime, List<Item> out) {
        String[] projection = {
                MediaStore.MediaColumns._ID,
                MediaStore.MediaColumns.DISPLAY_NAME,
                MediaStore.MediaColumns.SIZE,
                MediaStore.MediaColumns.DATE_ADDED,
                MediaStore.MediaColumns.MIME_TYPE
        };
        String selection = MediaStore.MediaColumns.RELATIVE_PATH + " LIKE ?";
        try (Cursor cursor = resolver.query(collection, projection, selection, new String[]{prefix},
                MediaStore.MediaColumns.DATE_ADDED + " DESC")) {
            if (cursor == null) return;
            int idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID);
            int nameCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME);
            int sizeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE);
            int dateCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED);
            int mimeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.MIME_TYPE);
            while (cursor.moveToNext() && out.size() < MAX_ITEMS) {
                Item item = new Item();
                item.uri = ContentUris.withAppendedId(collection, cursor.getLong(idCol));
                item.favKey = item.uri.toString();
                item.name = safeName(cursor.getString(nameCol));
                item.size = cursor.getLong(sizeCol);
                item.dateMs = cursor.getLong(dateCol) * 1000L;
                item.mime = cursor.isNull(mimeCol) ? fallbackMime : cursor.getString(mimeCol);
                classify(item, fallbackMime);
                out.add(item);
            }
        } catch (Throwable ignored) {
        }
    }

    private void collectLegacy(ContentResolver resolver, Uri collection, String fallbackMime, List<Item> out) {
        String[] projection = {
                MediaStore.MediaColumns._ID,
                MediaStore.MediaColumns.DISPLAY_NAME,
                MediaStore.MediaColumns.SIZE,
                MediaStore.MediaColumns.DATE_ADDED,
                MediaStore.MediaColumns.MIME_TYPE
        };
        String selection = MediaStore.MediaColumns.DATA + " LIKE ?";
        try (Cursor cursor = resolver.query(collection, projection, selection, new String[]{"%/SnapVault/%"}, null)) {
            if (cursor == null) return;
            int idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID);
            int nameCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME);
            int sizeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE);
            int dateCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED);
            int mimeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.MIME_TYPE);
            while (cursor.moveToNext() && out.size() < MAX_ITEMS) {
                Item item = new Item();
                item.uri = ContentUris.withAppendedId(collection, cursor.getLong(idCol));
                item.favKey = item.uri.toString();
                item.name = safeName(cursor.getString(nameCol));
                item.size = cursor.getLong(sizeCol);
                item.dateMs = cursor.getLong(dateCol) * 1000L;
                item.mime = cursor.isNull(mimeCol) ? fallbackMime : cursor.getString(mimeCol);
                classify(item, fallbackMime);
                out.add(item);
            }
        } catch (Throwable ignored) {
        }
    }

    private static String safeName(String name) {
        return (name == null || name.trim().isEmpty()) ? "SnapVault item" : name;
    }

    private static void classify(Item item, String fallbackMime) {
        String mime = item.mime == null ? fallbackMime : item.mime;
        if (mime.startsWith("image/") || fallbackMime.startsWith("image/")) {
            item.image = true;
            if (!mime.startsWith("image/")) item.mime = "image/*";
        } else if (mime.startsWith("video/") || fallbackMime.startsWith("video/")) {
            item.video = true;
            if (!mime.startsWith("video/")) item.mime = "video/*";
        } else if (mime.startsWith("audio/") || fallbackMime.startsWith("audio/")) {
            item.audio = true;
            if (!mime.startsWith("audio/")) item.mime = "audio/*";
        } else if (item.mime == null) {
            item.mime = "application/octet-stream";
        }
    }

    private static String kindOf(Item item) {
        return item.image ? "photo" : item.video ? "video" : item.audio ? "audio" : "file";
    }

    private List<Item> filteredItems() {
        List<Item> out = new ArrayList<>();
        for (Item item : allItems) {
            if ("image".equals(filterMode) && !item.image) continue;
            if ("video".equals(filterMode) && !item.video) continue;
            if ("audio".equals(filterMode) && !item.audio) continue;
            if ("file".equals(filterMode) && (item.image || item.video || item.audio)) continue;
            if ("fav".equals(filterMode) && !VaultTools.isFavourite(item.favKey)) continue;
            if (!query.isEmpty()) {
                String hay = (item.name + " " + kindOf(item) + " " + (item.mime == null ? "" : item.mime)).toLowerCase(Locale.US);
                if (!hay.contains(query)) continue;
            }
            out.add(item);
        }
        return out;
    }

    private void renderFiltered() {
        if (listBox == null || status == null) return;
        Context c = getContext();
        listBox.removeAllViews();
        int favCount = 0;
        for (Item item : allItems) if (VaultTools.isFavourite(item.favKey)) favCount++;
        if (allItems.isEmpty()) {
            status.setText(Loc.t("No SnapVault items yet"));
            TextView empty = Ui.text(c, "Nothing saved yet.\n\nEnable Auto-save received media in Home (or download a link with Link Vault) and new photos, videos and files will appear here.", 13f, Ui.textSecondary(c), 0);
            empty.setLineSpacing(Ui.dpf(c, 3f), 1.1f);
            empty.setPadding(Ui.dp(c, 6f), Ui.dp(c, 18f), Ui.dp(c, 6f), Ui.dp(c, 18f));
            listBox.addView(empty, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return;
        }
        List<Item> items = filteredItems();
        if (items.isEmpty()) {
            status.setText(allItems.size() + Loc.t(" items · ") + favCount + Loc.t(" favourite") + (favCount == 1 ? "" : "s")
                    + Loc.t(" · no item matches this filter/search"));
            TextView empty = Ui.text(c, "No SnapVault item matches this filter or search.", 13f, Ui.textSecondary(c), 0);
            empty.setPadding(Ui.dp(c, 6f), Ui.dp(c, 18f), Ui.dp(c, 6f), Ui.dp(c, 18f));
            listBox.addView(empty, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return;
        }
        long total = 0;
        for (Item item : items) total += Math.max(0L, item.size);
        status.setText(items.size() + (items.size() == 1 ? " item · " : " items · ") + CacheCleaner.formatBytes(total)
                + Loc.t(" · ") + favCount + Loc.t(" favourite") + (favCount == 1 ? "" : "s")
                + Loc.t("  ·  Tap to open, ★ to favourite, long-press for more"));

        SimpleDateFormat fmt = new SimpleDateFormat("MMM d, HH:mm", Locale.US);
        int thumbLimit = Math.min(items.size(), 60);
        for (int i = 0; i < items.size(); i++) {
            final Item item = items.get(i);
            LinearLayout row = Ui.horizontal(c);
            row.setBackground(Ui.softButtonDrawable(c, 14f));
            row.setPadding(Ui.dp(c, 9f), Ui.dp(c, 8f), Ui.dp(c, 4f), Ui.dp(c, 8f));
            row.setClickable(true);
            row.setOnClickListener(v -> openItem(item));
            row.setOnLongClickListener(v -> {
                showItemMenu(item);
                return true;
            });

            ImageView thumb = new ImageView(c);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            thumb.setBackground(Ui.rounded(Ui.themeMode() == 0 ? 0x14000000 : 0x1AFFFFFF, Ui.dpf(c, 10f), Ui.stroke(c), Ui.dpf(c, 1f)));
            thumb.setClipToOutline(true);
            row.addView(thumb, Ui.lp(Ui.dp(c, 54f), Ui.dp(c, 54f)));

            LinearLayout texts = Ui.vertical(c);
            texts.setPadding(Ui.dp(c, 10f), 0, Ui.dp(c, 8f), 0);
            TextView name = Ui.title(c, item.name, 13.5f, Ui.textPrimary(c));
            name.setSingleLine(true);
            name.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            texts.addView(name);
            String meta = CacheCleaner.formatBytes(Math.max(0L, item.size)) + " · " + fmt.format(new Date(item.dateMs)) + " · " + kindOf(item);
            TextView metaView = Ui.text(c, meta, 11.5f, Ui.textSecondary(c), 0);
            metaView.setPadding(0, Ui.dp(c, 3f), 0, 0);
            metaView.setSingleLine(true);
            texts.addView(metaView);
            row.addView(texts, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            final boolean fav = VaultTools.isFavourite(item.favKey);
            TextView star = Ui.text(c, fav ? "\u2605" : "\u2606", 21f, fav ? Ui.accent(c) : Ui.textSecondary(c), 0);
            star.setGravity(Gravity.CENTER);
            star.setContentDescription(fav ? Loc.t("Remove favourite ") + item.name : Loc.t("Favourite ") + item.name);
            star.setPadding(Ui.dp(c, 6f), 0, Ui.dp(c, 6f), 0);
            star.setClickable(true);
            star.setOnClickListener(v -> {
                boolean now = VaultTools.toggleFavourite(item.favKey);
                Toast.makeText(activity, now ? Loc.t("Added to favourites (original kept)") : Loc.t("Removed from favourites (file kept)"), Toast.LENGTH_SHORT).show();
                renderFiltered();
            });
            row.addView(star, Ui.lp(Ui.dp(c, 34f), Ui.dp(c, 40f)));

            TextView chevron = Ui.text(c, "›", 20f, Ui.textSecondary(c), 0);
            chevron.setGravity(Gravity.CENTER);
            row.addView(chevron, Ui.lp(Ui.dp(c, 14f), Ui.dp(c, 30f)));

            listBox.addView(row, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, Ui.dp(c, 6f)));

            if (i < thumbLimit && (item.image || item.video)) {
                loadThumb(item, thumb);
            }
        }
    }

    private void loadThumb(final Item item, final ImageView target) {
        io.execute(() -> {
            Bitmap bitmap = null;
            try {
                ContentResolver resolver = activity.getContentResolver();
                if (Build.VERSION.SDK_INT >= 29) {
                    bitmap = resolver.loadThumbnail(item.uri, new Size(144, 144), null);
                }
                if (bitmap == null) {
                    BitmapFactory.Options bounds = new BitmapFactory.Options();
                    bounds.inJustDecodeBounds = true;
                    try (InputStream in = resolver.openInputStream(item.uri)) {
                        BitmapFactory.decodeStream(in, null, bounds);
                    }
                    int sample = 1;
                    while (bounds.outWidth / sample > 256 || bounds.outHeight / sample > 256) sample *= 2;
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inSampleSize = sample;
                    try (InputStream in = resolver.openInputStream(item.uri)) {
                        bitmap = BitmapFactory.decodeStream(in, null, opts);
                    }
                }
            } catch (Throwable ignored) {
            }
            if (bitmap == null) return;
            final Bitmap result = bitmap;
            main.post(() -> {
                if (isShowing()) target.setImageBitmap(result);
            });
        });
    }

    private void openItem(Item item) {
        if (item != null && item.audio) {
            VaultAudioPlayer.play(activity.getApplicationContext(), item.uri, item.name);
            Toast.makeText(activity, Loc.t("Playing saved audio \u00b7 mini player controls"), Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(item.uri, item.mime);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(intent);
        } catch (Throwable t) {
            Toast.makeText(activity, Loc.t("No app can open this file"), Toast.LENGTH_SHORT).show();
        }
    }

    private void shareItem(Item item) {
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType(item.mime);
            intent.putExtra(Intent.EXTRA_STREAM, item.uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(Intent.createChooser(intent, "Share " + item.name));
        } catch (Throwable t) {
            Toast.makeText(activity, Loc.t("Sharing failed"), Toast.LENGTH_SHORT).show();
        }
    }

    private void showItemMenu(final Item item) {
        try {
            final boolean fav = VaultTools.isFavourite(item.favKey);
            final String[] menu = new String[]{
                    fav ? "Remove from favourites" : "Add to favourites",
                    "Details",
                    item.image ? "Edit copy" : null,
                    "Share",
                    "Delete"
            };
            int count = 0;
            for (String m : menu) if (m != null) count++;
            final String[] labels = new String[count];
            final String[] keys = new String[count];
            int at = 0;
            for (String m : menu) {
                if (m != null) { labels[at] = m; keys[at] = m; at++; }
            }
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t(item.name))
                    .setItems(labels, (d, which) -> {
                        String key = keys[which];
                        if (key.endsWith("favourites")) {
                            boolean now = VaultTools.toggleFavourite(item.favKey);
                            Toast.makeText(activity, now ? Loc.t("Added to favourites (original kept)") : Loc.t("Removed from favourites (file kept)"), Toast.LENGTH_SHORT).show();
                            renderFiltered();
                        } else if ("Details".equals(key)) {
                            showItemDetails(item);
                        } else if ("Edit copy".equals(key)) {
                            editCopy(item);
                        } else if ("Share".equals(key)) {
                            shareItem(item);
                        } else if ("Delete".equals(key)) {
                            confirmDelete(item);
                        }
                    })
                    .setNegativeButton(Loc.t("Cancel"), null)
                    .show();
        } catch (Throwable ignored) {
        }
    }

    /** BC43: media details dialog with dimensions when decodable. */
    private void showItemDetails(final Item item) {
        try {
            String dims = "Dimensions: unavailable";
            if (item.image) {
                try {
                    BitmapFactory.Options bounds = new BitmapFactory.Options();
                    bounds.inJustDecodeBounds = true;
                    try (InputStream in = activity.getContentResolver().openInputStream(item.uri)) {
                        BitmapFactory.decodeStream(in, null, bounds);
                    }
                    if (bounds.outWidth > 0 && bounds.outHeight > 0) dims = "Dimensions: " + bounds.outWidth + " x " + bounds.outHeight;
                } catch (Throwable ignored) {
                }
            } else if (item.video || item.audio) {
                android.media.MediaMetadataRetriever mmr = new android.media.MediaMetadataRetriever();
                try {
                    mmr.setDataSource(activity, item.uri);
                    String w = mmr.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
                    String h = mmr.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
                    String dur = mmr.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION);
                    if (w != null && h != null) dims = "Dimensions: " + w + " x " + h;
                    if (dur != null) dims += " \u00B7 Duration: " + Math.round(Long.parseLong(dur) / 1000.0) + " s";
                } catch (Throwable ignored) {
                } finally {
                    try { mmr.release(); } catch (Throwable ignored) {}
                }
            }
            SimpleDateFormat fmt = new SimpleDateFormat("MMM d, yyyy HH:mm", Locale.US);
            String body = "Name: " + item.name
                    + "\nType: " + kindOf(item) + (item.mime == null ? "" : " (" + item.mime + ")")
                    + "\nSize: " + CacheCleaner.formatBytes(Math.max(0L, item.size))
                    + "\nDate: " + fmt.format(new Date(item.dateMs))
                    + "\n" + dims
                    + "\nURI: " + item.favKey
                    + (item.image ? "\n\nEligible actions: Details, Edit copy, Share" : "\n\nEligible actions: Details, Share");
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Media details"))
                    .setMessage(Loc.t(body))
                    .setPositiveButton(Loc.t("Close"), null)
                    .setNeutralButton(Loc.t("Edit copy"), item.image ? (d, w) -> editCopy(item) : null)
                    .show();
        } catch (Throwable ignored) {
        }
    }

    /** BC43: only offered for image items; opens the non-destructive editor on a copy. */
    private void editCopy(final Item item) {
        if (item == null || !item.image) {
            Toast.makeText(activity, Loc.t("Edit copy is only available for photos"), Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(activity, fr.josselinonduty.snapchat.ui.PhotoSnapActivity.class);
            intent.putExtra("chapchap_image_uri", item.uri.toString());
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(intent);
        } catch (Throwable t) {
            Toast.makeText(activity, Loc.t("Could not open editor"), Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete(final Item item) {
        try {
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Delete from SnapVault?"))
                    .setMessage(item.name + Loc.t("\n\nThis removes the saved copy from your gallery. The original snap in Snapchat is not affected."))
                    .setPositiveButton(Loc.t("Delete"), (d, w) -> deleteItem(item))
                    .setNegativeButton(Loc.t("Cancel"), null)
                    .show();
        } catch (Throwable ignored) {
        }
    }

    private void deleteItem(final Item item) {
        deleteItem(item, null);
    }

    private void deleteItem(final Item item, final Runnable onDeleted) {
        io.execute(() -> {
            int deleted = 0;
            String error = null;
            try {
                deleted = activity.getContentResolver().delete(item.uri, null, null);
            } catch (Throwable t) {
                error = t.getClass().getSimpleName();
            }
            final int count = deleted;
            final String err = error;
            main.post(() -> {
                if (!isShowing()) return;
                if (count > 0) {
                    try { VaultAudioPlayer.stopIfUri(item.uri); } catch (Throwable ignored) {}
                    Toast.makeText(activity, Loc.t("Deleted from SnapVault"), Toast.LENGTH_SHORT).show();
                    if (onDeleted != null) onDeleted.run();
                    else reload();
                } else {
                    Toast.makeText(activity, Loc.t("Could not delete") + (err == null ? "" : " (" + err + ")"), Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    // ---------------------------------------------------------------- CC06 duplicate review

    private void reviewDuplicates() {
        if (loading) return;
        if (allItems.isEmpty()) {
            Toast.makeText(activity, Loc.t("No SnapVault items to scan"), Toast.LENGTH_SHORT).show();
            return;
        }
        final List<Item> snapshot = new ArrayList<>(allItems);
        status.setText(Loc.t("Hashing ") + snapshot.size() + Loc.t(" SnapVault items for exact-duplicate review…"));
        io.execute(() -> {
            final List<VaultTools.HashItem> hashed = new ArrayList<>();
            final Map<String, Item> byKey = new HashMap<>();
            SimpleDateFormat fmt = new SimpleDateFormat("MMM d, HH:mm", Locale.US);
            for (Item item : snapshot) {
                String h = VaultTools.hashUri(activity, item.uri);
                if (h == null || h.isEmpty()) continue;
                VaultTools.HashItem hi = new VaultTools.HashItem();
                hi.key = item.favKey;
                hi.name = item.name;
                hi.size = item.size;
                hi.hash = h;
                hi.detail = CacheCleaner.formatBytes(Math.max(0L, item.size)) + " · "
                        + fmt.format(new Date(item.dateMs)) + " · " + item.favKey;
                hashed.add(hi);
                byKey.put(hi.key, item);
            }
            final List<List<VaultTools.HashItem>> groups = VaultTools.duplicateGroups(hashed);
            final int scanned = snapshot.size();
            main.post(() -> {
                if (!isShowing()) return;
                status.setText(scanned + Loc.t(" items scanned · ") + groups.size() + Loc.t(" duplicate group") + (groups.size() == 1 ? "" : "s"));
                showDuplicates(groups, byKey, scanned);
            });
        });
    }

    private void showDuplicates(final List<List<VaultTools.HashItem>> groups, final Map<String, Item> byKey, final int scanned) {
        Context c = activity;
        LinearLayout box = Ui.vertical(c);
        box.setPadding(Ui.dp(c, 18f), Ui.dp(c, 8f), Ui.dp(c, 18f), Ui.dp(c, 8f));
        ScrollView scroll = new ScrollView(c);
        if (groups.isEmpty()) {
            TextView empty = Ui.text(c, "No exact duplicates among " + scanned + " SnapVault items.\n\nEvery saved file has a different SHA-256 hash.", 13f, Ui.textSecondary(c), 0);
            empty.setLineSpacing(Ui.dpf(c, 3f), 1.1f);
            box.addView(empty);
        } else {
            SimpleDateFormat fmt = new SimpleDateFormat("MMM d, HH:mm", Locale.US);
            for (int g = 0; g < groups.size(); g++) {
                List<VaultTools.HashItem> group = groups.get(g);
                if (group == null || group.isEmpty()) continue;
                VaultTools.HashItem first = group.get(0);
                TextView header = Ui.title(c, "Group " + (g + 1) + " · " + group.size() + " copies · "
                        + CacheCleaner.formatBytes(Math.max(0L, first.size)) + " each", 14f, Ui.textPrimary(c));
                header.setPadding(0, Ui.dp(c, 10f), 0, Ui.dp(c, 2f));
                box.addView(header);
                TextView hash = Ui.text(c, "SHA-256 " + first.hash, 10.5f, Ui.textSecondary(c), 0);
                hash.setTextIsSelectable(true);
                box.addView(hash);
                for (final VaultTools.HashItem entry : group) {
                    LinearLayout row = Ui.horizontal(c);
                    row.setPadding(0, Ui.dp(c, 7f), 0, Ui.dp(c, 7f));
                    LinearLayout texts = Ui.vertical(c);
                    TextView name = Ui.title(c, entry.name, 13f, Ui.textPrimary(c));
                    name.setSingleLine(true);
                    name.setEllipsize(TextUtils.TruncateAt.MIDDLE);
                    texts.addView(name);
                    TextView detail = Ui.text(c, CacheCleaner.formatBytes(Math.max(0L, entry.size)) + " · " + fmt.format(new Date(byKey.containsKey(entry.key) ? byKey.get(entry.key).dateMs : 0L)) + "\n" + entry.key, 10.5f, Ui.textSecondary(c), 0);
                    detail.setLineSpacing(Ui.dpf(c, 1.5f), 1.05f);
                    texts.addView(detail);
                    row.addView(texts, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    if (VaultTools.canRemoveCopy(group.size())) {
                        TextView rm = Ui.button(c, "Remove", false);
                        rm.setOnClickListener(v -> confirmDuplicateRemoval(entry, byKey.get(entry.key), group.size()));
                        row.addView(rm, Ui.margins(Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(c, 36f)), Ui.dp(c, 8f), 0, 0, 0));
                    } else {
                        TextView kept = Ui.text(c, "Last copy kept", 11f, Ui.textSecondary(c), 0);
                        row.addView(kept, Ui.margins(Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), Ui.dp(c, 8f), 0, 0, 0));
                    }
                    box.addView(row);
                }
                box.addView(Ui.divider(c));
            }
            TextView note = Ui.text(c, "Exact matches only (identical SHA-256). Removing a copy is a separate confirmed action; the last copy of each file cannot be removed here.", 11f, Ui.textSecondary(c), 0);
            note.setLineSpacing(Ui.dpf(c, 2f), 1.05f);
            note.setPadding(0, Ui.dp(c, 10f), 0, 0);
            box.addView(note);
        }
        scroll.addView(box, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        duplicatesDialog = new AlertDialog.Builder(c, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("SnapVault duplicate review"))
                .setView(scroll)
                .setNegativeButton(Loc.t("Close"), null)
                .show();
    }

    private void confirmDuplicateRemoval(final VaultTools.HashItem entry, final Item item, final int groupSize) {
        if (!VaultTools.canRemoveCopy(groupSize)) {
            Toast.makeText(activity, Loc.t("At least one copy must stay in SnapVault"), Toast.LENGTH_SHORT).show();
            return;
        }
        if (item == null) {
            Toast.makeText(activity, Loc.t("This copy is no longer available"), Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Remove this copy?"))
                .setMessage(entry.name + Loc.t("\n") + CacheCleaner.formatBytes(Math.max(0L, entry.size))
                        + Loc.t("\n\n") + entry.detail + Loc.t("\n\nOnly this saved copy is removed. At least one identical copy stays in SnapVault."))
                .setPositiveButton(Loc.t("Remove copy"), (d, w) -> deleteItem(item, () -> {
                    if (duplicatesDialog != null) {
                        try { duplicatesDialog.dismiss(); } catch (Throwable ignored) {}
                    }
                    reviewAfterReload = true;
                    reload();
                }))
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    @Override
    public void dismiss() {
        main.removeCallbacksAndMessages(null);
        try {
            if (duplicatesDialog != null) duplicatesDialog.dismiss();
        } catch (Throwable ignored) {
        }
        try {
            io.shutdownNow();
        } catch (Throwable ignored) {
        }
        super.dismiss();
    }
}
