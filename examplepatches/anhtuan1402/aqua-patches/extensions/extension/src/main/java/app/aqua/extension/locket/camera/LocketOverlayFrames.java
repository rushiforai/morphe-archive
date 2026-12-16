package app.aqua.extension.locket.camera;

import android.app.Activity;
import android.app.Dialog;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.aqua.extension.locket.settings.LocketSettings;

/**
 * Lightweight transparent WebP live camera frame overlays for single-shot Locket photos:
 * - Idol & Photoism cutouts (pose live alongside Idol/Couple frames)
 * - Mascot & Cute frames (Capybara, Kuromi Bunny, Cloud Puppy, Plush Cat)
 * - Magazine, Camcorder REC, Coquette, Y2K Wings, Manga, Cherry, Matcha, Gold VIP
 * - Custom Idol PNG/WebP importer (pick from phone gallery or paste direct URL, saved locally as WebP)
 */
@SuppressWarnings("unused")
public final class LocketOverlayFrames {

    public static final String NONE_ID = "none";
    public static final String CUSTOM_ID = "custom";
    public static final String ASSET_DIR = "aqua_frames";
    private static final String CUSTOM_FILE_NAME = "aqua_custom_frame.webp";

    public static final String CAT_IOS = "ios";
    public static final String CAT_IDOL = "idol";
    public static final String CAT_CUTE = "cute";
    public static final String CAT_TREND = "trend";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor();

    private static final Object FULL_CACHE_LOCK = new Object();
    private static String cachedFullId;
    private static Bitmap cachedFullBitmap;

    private static final LruCache<String, Bitmap> THUMB_CACHE = new LruCache<>(36);

    public static final class FrameItem {
        public final String id;
        public final String label;
        public final String category;
        public final String assetName;
        public final int previewBg;

        FrameItem(String id, String label, String category, String assetName, int previewBg) {
            this.id = id;
            this.label = label;
            this.category = category;
            this.assetName = assetName;
            this.previewBg = previewBg;
        }
    }

    public static final FrameItem[] BUILTIN_FRAMES = {
        // iOS Locket & Dazz Viral Frames
        new FrameItem("ios_camera", "iOS Camera Pro", CAT_IOS, "ios_camera.webp", 0xFF141418),
        new FrameItem("macos_y2k", "MacOS Y2K", CAT_IOS, "macos_y2k.webp", 0xFF232630),
        new FrameItem("fuji_cam_ui", "Máy Ảnh Fuji", CAT_IOS, "fuji_cam_ui.webp", 0xFF141B16),
        new FrameItem("haru_film", "Haru Film Xanh", CAT_IOS, "haru_film.webp", 0xFF1A283A),
        new FrameItem("staff_id", "Thẻ Nhân Viên", CAT_IOS, "staff_id.webp", 0xFF1A2236),
        new FrameItem("love_receipt", "Hóa Đơn Tình Yêu", CAT_IOS, "love_receipt.webp", 0xFF282622),
        new FrameItem("cd_player", "Đĩa CD Nhạc", CAT_IOS, "cd_player.webp", 0xFF181822),
        new FrameItem("ig_post", "Khung Instagram", CAT_IOS, "ig_post.webp", 0xFF2A2428),
        new FrameItem("doodle_cute", "Doodle Cute", CAT_IOS, "doodle_cute.webp", 0xFF2E281E),
        new FrameItem("love_letter", "Thư Tình", CAT_IOS, "love_letter.webp", 0xFF2C2022),
        new FrameItem("vhs_tape", "Băng VHS 1998", CAT_IOS, "vhs_tape.webp", 0xFF18141E),
        new FrameItem("ghibli_sky", "Mây Trời Ghibli", CAT_IOS, "ghibli_sky.webp", 0xFF182A38),
        // Idol & Photoism
        new FrameItem("idol_heart", "Idol Ghép Tim", CAT_IDOL, "idol_heart.webp", 0xFF281822),
        new FrameItem("idol_peace", "Idol Pose V", CAT_IDOL, "idol_peace.webp", 0xFF162436),
        new FrameItem("idol_photocard", "Photocard Bias", CAT_IDOL, "idol_photocard.webp", 0xFF2B1C30),
        new FrameItem("idol_concert", "Concert Fan", CAT_IDOL, "idol_concert.webp", 0xFF1C1430),
        new FrameItem("idol_fansign", "Fansign Ký Tên", CAT_IDOL, "idol_fansign.webp", 0xFF2B2128),
        new FrameItem("couple_polaroid", "Khung Đôi ♡", CAT_IDOL, "couple_polaroid.webp", 0xFF2E1A22),
        // Linh vật & Cute
        new FrameItem("capybara_chill", "Capybara Chill", CAT_CUTE, "capybara_chill.webp", 0xFF2A241A),
        new FrameItem("bunny_kuromi", "Thỏ Y2K", CAT_CUTE, "bunny_kuromi.webp", 0xFF1E162B),
        new FrameItem("cloud_puppy", "Cún Mây Xanh", CAT_CUTE, "cloud_puppy.webp", 0xFF162533),
        new FrameItem("cat_plushie", "Tai Mèo Bông", CAT_CUTE, "cat_plushie.webp", 0xFF2E1E26),
        // Tạp chí & Trend
        new FrameItem("vogue_mag", "Bìa Tạp Chí", CAT_TREND, "vogue_mag.webp", 0xFF1C1C20),
        new FrameItem("camcorder_rec", "Máy Quay REC", CAT_TREND, "camcorder_rec.webp", 0xFF141B16),
        new FrameItem("coquette_bow", "Nơ Coquette", CAT_TREND, "coquette_bow.webp", 0xFF2D1E26),
        new FrameItem("y2k_wings", "Cánh Thiên Thần", CAT_TREND, "y2k_wings.webp", 0xFF1A2233),
        new FrameItem("manga_panel", "Anime Manga", CAT_TREND, "manga_panel.webp", 0xFF1E1E22),
        new FrameItem("cherry_picnic", "Cherry Hè", CAT_TREND, "cherry_picnic.webp", 0xFF2C191D),
        new FrameItem("matcha_cafe", "Matcha Café", CAT_TREND, "matcha_cafe.webp", 0xFF1B291E),
        new FrameItem("sparkle_gold", "Locket Gold VIP", CAT_TREND, "sparkle_gold.webp", 0xFF2B2314),
    };

    private LocketOverlayFrames() { }

    public static boolean isActive(String frameId) {
        return frameId != null && !frameId.isEmpty() && !NONE_ID.equals(frameId);
    }

    public static FrameItem findById(String id) {
        if (id == null) return null;
        for (FrameItem item : BUILTIN_FRAMES) {
            if (item.id.equals(id)) return item;
        }
        return null;
    }

    public static String labelFor(String id) {
        if (!isActive(id)) return "Tắt";
        if (CUSTOM_ID.equals(id)) return "Idol riêng";
        FrameItem item = findById(id);
        return item != null ? item.label : "Tắt";
    }

    public static void cycleFrame(Context ctx) {
        String cur = LocketSettings.getCameraFrameId();
        List<String> ids = new ArrayList<>();
        ids.add(NONE_ID);
        for (FrameItem item : BUILTIN_FRAMES) {
            ids.add(item.id);
        }
        if (hasCustomFrame(ctx)) {
            ids.add(CUSTOM_ID);
        }
        int idx = ids.indexOf(cur);
        String next = ids.get((idx + 1) % ids.size());
        LocketSettings.setCameraFrameId(next);
    }

    public static File getCustomFrameFile(Context ctx) {
        if (ctx == null) return null;
        return new File(ctx.getFilesDir(), CUSTOM_FILE_NAME);
    }

    public static boolean hasCustomFrame(Context ctx) {
        File f = getCustomFrameFile(ctx);
        return f != null && f.isFile() && f.length() > 64;
    }

    public static void invalidateCustomCache() {
        synchronized (FULL_CACHE_LOCK) {
            if (CUSTOM_ID.equals(cachedFullId)) {
                cachedFullId = null;
                cachedFullBitmap = null;
            }
        }
        THUMB_CACHE.remove(CUSTOM_ID);
    }

    /**
     * Loads full-resolution transparent WebP frame (cached in a single active slot).
     */
    public static Bitmap loadFullBitmap(Context ctx, String frameId) {
        if (ctx == null || !isActive(frameId)) return null;
        synchronized (FULL_CACHE_LOCK) {
            if (frameId.equals(cachedFullId) && cachedFullBitmap != null && !cachedFullBitmap.isRecycled()) {
                return cachedFullBitmap;
            }
        }

        Bitmap decoded = decodeFrame(ctx, frameId, 1);
        if (decoded != null) {
            synchronized (FULL_CACHE_LOCK) {
                cachedFullId = frameId;
                cachedFullBitmap = decoded;
            }
        }
        return decoded;
    }

    /**
     * Asynchronously loads a lightweight downsampled thumbnail into an ImageView.
     */
    public static void bindThumbnail(Context ctx, String frameId, ImageView target) {
        if (ctx == null || target == null || !isActive(frameId)) return;
        Bitmap cached = THUMB_CACHE.get(frameId);
        if (cached != null && !cached.isRecycled()) {
            target.setImageBitmap(cached);
            return;
        }
        target.setTag(frameId);
        Context appCtx = ctx.getApplicationContext();
        IO_EXEC.execute(() -> {
            Bitmap bmp = decodeFrame(appCtx, frameId, 4);
            if (bmp != null) {
                THUMB_CACHE.put(frameId, bmp);
                MAIN.post(() -> {
                    if (frameId.equals(target.getTag())) {
                        target.setImageBitmap(bmp);
                    }
                });
            }
        });
    }

    private static Bitmap decodeFrame(Context ctx, String frameId, int sampleSize) {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = Math.max(1, sampleSize);
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        try {
            if (CUSTOM_ID.equals(frameId)) {
                File f = getCustomFrameFile(ctx);
                if (f != null && f.isFile()) {
                    return BitmapFactory.decodeFile(f.getAbsolutePath(), opts);
                }
                return null;
            }
            FrameItem item = findById(frameId);
            if (item == null) return null;
            try (InputStream is = ctx.getAssets().open(ASSET_DIR + "/" + item.assetName)) {
                return BitmapFactory.decodeStream(is, null, opts);
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Composites the active WebP frame onto a captured Locket bitmap.
     */
    public static Bitmap compositeOnBitmap(Context ctx, Bitmap photo, String frameId) {
        if (ctx == null || photo == null || photo.isRecycled() || !isActive(frameId)) {
            return photo;
        }
        try {
            Bitmap overlay = loadFullBitmap(ctx, frameId);
            if (overlay == null || overlay.isRecycled()) {
                return photo;
            }
            int w = photo.getWidth();
            int h = photo.getHeight();
            if (w <= 0 || h <= 0) return photo;

            Bitmap out;
            if (photo.isMutable() && photo.getConfig() == Bitmap.Config.ARGB_8888) {
                out = photo;
            } else {
                out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                new Canvas(out).drawBitmap(photo, 0f, 0f, null);
            }

            Canvas canvas = new Canvas(out);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            canvas.drawBitmap(overlay, null, new Rect(0, 0, w, h), p);
            return out;
        } catch (Throwable ignored) {
            return photo;
        }
    }

    /**
     * Normalizes an imported Idol cutout/frame into a lightweight 1080x1080 transparent WebP file
     * (preserving aspect ratio, bottom-aligned so portrait Idol cutouts stand naturally).
     */
    private static boolean saveAsCustomWebp(Context ctx, Bitmap raw) {
        if (ctx == null || raw == null || raw.isRecycled()
                || raw.getWidth() <= 0 || raw.getHeight() <= 0) {
            return false;
        }
        final int targetSize = 1080;
        Bitmap square = null;
        try {
            square = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(square);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

            float rw = raw.getWidth();
            float rh = raw.getHeight();
            float scale = Math.min(targetSize / rw, targetSize / rh);
            float dw = rw * scale;
            float dh = rh * scale;
            float left = (targetSize - dw) / 2f;
            float top = targetSize - dh; // bottom-aligned so idol stands cleanly on bottom edge
            c.drawBitmap(raw, null, new RectF(left, top, left + dw, top + dh), p);

            File outFile = getCustomFrameFile(ctx);
            if (outFile == null) return false;
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                Bitmap.CompressFormat fmt = Build.VERSION.SDK_INT >= 30
                    ? Bitmap.CompressFormat.WEBP_LOSSY
                    : Bitmap.CompressFormat.WEBP;
                square.compress(fmt, 86, fos);
            }
            invalidateCustomCache();
            return true;
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (square != null && !square.isRecycled()) {
                square.recycle();
            }
        }
    }

    /**
     * Builds a rounded thumbnail tile for the Bottom Sheet frame selector.
     */
    public static View createFrameThumbTile(Context ctx, FrameItem item, boolean selected) {
        FrameLayout box = new FrameLayout(ctx);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(item.previewBg);
        bg.setCornerRadius(dp(ctx, 14));
        bg.setStroke(dp(ctx, selected ? 2 : 1), selected ? 0xFFFFB000 : 0x33FFFFFF);
        box.setBackground(bg);
        box.setClipToOutline(true);
        box.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(ctx, 14));
            }
        });

        // Subtle inner guide silhouette so transparent center reads clearly
        View inner = new View(ctx);
        GradientDrawable innerBg = new GradientDrawable();
        innerBg.setColor(0x18FFFFFF);
        innerBg.setCornerRadius(dp(ctx, 8));
        inner.setBackground(innerBg);
        FrameLayout.LayoutParams iLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        int m = dp(ctx, 8);
        iLp.setMargins(m, m, m, m);
        box.addView(inner, iLp);

        ImageView iv = new ImageView(ctx);
        iv.setScaleType(ImageView.ScaleType.FIT_XY);
        box.addView(iv, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        bindThumbnail(ctx, item.id, iv);

        return box;
    }

    // ------------------------------------------------------------------
    // Custom Idol Frame Importer Dialog (Gallery PNG/WebP + Direct URL)
    // ------------------------------------------------------------------

    public static void showCustomFramePicker(Activity activity, Runnable onPicked) {
        if (activity == null || activity.isFinishing()) return;

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF16161A);
        bg.setCornerRadius(dp(activity, 24));
        bg.setStroke(2, 0xFF2C2C34);
        root.setBackground(bg);
        root.setPadding(dp(activity, 16), dp(activity, 16), dp(activity, 16), dp(activity, 16));

        // Header
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(activity);
        title.setText("🌟 Khung Idol riêng (PNG/WebP)");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFFF5F5F7);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView closeBtn = new TextView(activity);
        closeBtn.setText("✕");
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        closeBtn.setTextColor(0xFFA1A1AA);
        closeBtn.setPadding(dp(activity, 8), dp(activity, 4), dp(activity, 4), dp(activity, 4));
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        header.addView(closeBtn);
        root.addView(header);

        TextView sub = new TextView(activity);
        sub.setText("Chọn ảnh tách nền PNG/WebP có trong máy (tải từ Pinterest/Google) hoặc dán link ảnh trực tiếp. Tự động nén sang WebP siêu nhẹ!");
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        sub.setTextColor(0xFFA1A1AA);
        sub.setPadding(0, dp(activity, 6), 0, dp(activity, 10));
        root.addView(sub);

        // URL import bar
        LinearLayout urlBar = new LinearLayout(activity);
        urlBar.setOrientation(LinearLayout.HORIZONTAL);
        urlBar.setGravity(Gravity.CENTER_VERTICAL);
        EditText urlInput = new EditText(activity);
        urlInput.setHint("Dán link ảnh PNG / WebP...");
        urlInput.setHintTextColor(0xFF71717A);
        urlInput.setTextColor(0xFFF5F5F7);
        urlInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        urlInput.setSingleLine(true);
        urlInput.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 12), dp(activity, 8));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setColor(0xFF23232A);
        inBg.setCornerRadius(dp(activity, 12));
        inBg.setStroke(1, 0xFF34343E);
        urlInput.setBackground(inBg);
        LinearLayout.LayoutParams inLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        inLp.rightMargin = dp(activity, 8);
        urlBar.addView(urlInput, inLp);

        TextView fetchBtn = new TextView(activity);
        fetchBtn.setText("Tải");
        fetchBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        fetchBtn.setTypeface(Typeface.DEFAULT_BOLD);
        fetchBtn.setTextColor(0xFF111113);
        fetchBtn.setPadding(dp(activity, 14), dp(activity, 9), dp(activity, 14), dp(activity, 9));
        GradientDrawable fBg = new GradientDrawable();
        fBg.setColor(0xFFFFB000);
        fBg.setCornerRadius(dp(activity, 12));
        fetchBtn.setBackground(fBg);
        urlBar.addView(fetchBtn);
        root.addView(urlBar);

        fetchBtn.setOnClickListener(v -> {
            String rawUrl = urlInput.getText() == null ? "" : urlInput.getText().toString().trim();
            if (!rawUrl.startsWith("http://") && !rawUrl.startsWith("https://")) {
                Toast.makeText(activity, "Vui lòng nhập link http(s) hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }
            fetchBtn.setEnabled(false);
            fetchBtn.setText("...");
            IO_EXEC.execute(() -> {
                boolean ok = false;
                try {
                    HttpURLConnection conn = (HttpURLConnection) new URL(rawUrl).openConnection();
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(12000);
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                    try (InputStream is = conn.getInputStream()) {
                        Bitmap bmp = BitmapFactory.decodeStream(is);
                        if (bmp != null) {
                            ok = saveAsCustomWebp(activity, bmp);
                            bmp.recycle();
                        }
                    } finally {
                        conn.disconnect();
                    }
                } catch (Throwable ignored) {
                }
                final boolean success = ok;
                MAIN.post(() -> {
                    fetchBtn.setEnabled(true);
                    fetchBtn.setText("Tải");
                    if (success) {
                        LocketSettings.setCameraFrameId(CUSTOM_ID);
                        Toast.makeText(activity, "Đã lưu khung Idol (WebP)!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        if (onPicked != null) onPicked.run();
                    } else {
                        Toast.makeText(activity, "Không tải được ảnh từ link này", Toast.LENGTH_SHORT).show();
                    }
                });
            });
        });

        // Gallery section title
        TextView galHdr = new TextView(activity);
        galHdr.setText("📁 Ảnh PNG / WebP trong máy");
        galHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        galHdr.setTypeface(Typeface.DEFAULT_BOLD);
        galHdr.setTextColor(0xFFE4E4E7);
        galHdr.setPadding(0, dp(activity, 12), 0, dp(activity, 6));
        root.addView(galHdr);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout grid = new LinearLayout(activity);
        grid.setOrientation(LinearLayout.VERTICAL);

        TextView statusTv = new TextView(activity);
        statusTv.setText("Đang tìm ảnh PNG / WebP trong thư viện...");
        statusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        statusTv.setTextColor(0xFFA1A1AA);
        statusTv.setGravity(Gravity.CENTER);
        statusTv.setPadding(0, dp(activity, 24), 0, dp(activity, 24));
        grid.addView(statusTv);

        scroll.addView(grid);
        root.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 280)));

        // Action footer if custom frame exists
        if (hasCustomFrame(activity)) {
            LinearLayout footer = new LinearLayout(activity);
            footer.setOrientation(LinearLayout.HORIZONTAL);
            footer.setGravity(Gravity.END);
            footer.setPadding(0, dp(activity, 10), 0, 0);

            TextView delBtn = new TextView(activity);
            delBtn.setText("Xóa khung riêng");
            delBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            delBtn.setTextColor(0xFFFF6B6B);
            delBtn.setPadding(dp(activity, 12), dp(activity, 7), dp(activity, 12), dp(activity, 7));
            delBtn.setOnClickListener(v -> {
                File f = getCustomFrameFile(activity);
                if (f != null && f.exists()) f.delete();
                invalidateCustomCache();
                if (CUSTOM_ID.equals(LocketSettings.getCameraFrameId())) {
                    LocketSettings.setCameraFrameId(NONE_ID);
                }
                dialog.dismiss();
                if (onPicked != null) onPicked.run();
            });
            footer.addView(delBtn);

            TextView useBtn = new TextView(activity);
            useBtn.setText("Dùng khung đã lưu");
            useBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            useBtn.setTypeface(Typeface.DEFAULT_BOLD);
            useBtn.setTextColor(0xFF111113);
            useBtn.setPadding(dp(activity, 14), dp(activity, 7), dp(activity, 14), dp(activity, 7));
            GradientDrawable uBg = new GradientDrawable();
            uBg.setColor(0xFFFFB000);
            uBg.setCornerRadius(dp(activity, 12));
            useBtn.setBackground(uBg);
            useBtn.setOnClickListener(v -> {
                LocketSettings.setCameraFrameId(CUSTOM_ID);
                dialog.dismiss();
                if (onPicked != null) onPicked.run();
            });
            footer.addView(useBtn);
            root.addView(footer);
        }

        dialog.setContentView(root);
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawableResource(android.R.color.transparent);
            int width = Math.min(dp(activity, 340),
                activity.getResources().getDisplayMetrics().widthPixels - dp(activity, 32));
            win.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();

        // Load transparent PNG / WebP images from MediaStore on background thread
        Context appCtx = activity.getApplicationContext();
        IO_EXEC.execute(() -> {
            List<Uri> uris = queryTransparentImages(appCtx, 36);
            MAIN.post(() -> {
                if (!dialog.isShowing() || activity.isFinishing()) return;
                grid.removeAllViews();
                if (uris.isEmpty()) {
                    TextView empty = new TextView(activity);
                    empty.setText("Chưa tìm thấy file PNG/WebP nào trong thư viện.\nHãy tải ảnh Idol tách nền (PNG/WebP) về máy hoặc dán link ảnh trực tiếp ở ô trên!");
                    empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    empty.setTextColor(0xFFA1A1AA);
                    empty.setGravity(Gravity.CENTER);
                    empty.setPadding(dp(activity, 12), dp(activity, 28), dp(activity, 12), dp(activity, 28));
                    grid.addView(empty);
                    return;
                }

                int cols = 3;
                int rows = (uris.size() + cols - 1) / cols;
                int tileSize = dp(activity, 92);
                for (int r = 0; r < rows; r++) {
                    LinearLayout row = new LinearLayout(activity);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_HORIZONTAL);
                    for (int c = 0; c < cols; c++) {
                        int idx = r * cols + c;
                        if (idx >= uris.size()) {
                            View spacer = new View(activity);
                            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(tileSize, tileSize);
                            sLp.setMargins(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));
                            row.addView(spacer, sLp);
                            continue;
                        }
                        Uri uri = uris.get(idx);
                        ImageView iv = new ImageView(activity);
                        iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                        GradientDrawable tBg = new GradientDrawable();
                        tBg.setColor(0xFF26262E);
                        tBg.setCornerRadius(dp(activity, 12));
                        tBg.setStroke(1, 0x33FFFFFF);
                        iv.setBackground(tBg);
                        iv.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));

                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(tileSize, tileSize);
                        lp.setMargins(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));
                        row.addView(iv, lp);

                        loadUriThumbInto(appCtx, uri, iv);
                        iv.setOnClickListener(v -> {
                            Toast.makeText(activity, "Đang chuyển sang khung WebP...", Toast.LENGTH_SHORT).show();
                            IO_EXEC.execute(() -> {
                                boolean ok = importUriAsCustomWebp(appCtx, uri);
                                MAIN.post(() -> {
                                    if (ok) {
                                        LocketSettings.setCameraFrameId(CUSTOM_ID);
                                        Toast.makeText(activity, "Đã áp dụng khung Idol riêng!", Toast.LENGTH_SHORT).show();
                                        dialog.dismiss();
                                        if (onPicked != null) onPicked.run();
                                    } else {
                                        Toast.makeText(activity, "Không đọc được ảnh này", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            });
                        });
                    }
                    grid.addView(row);
                }
            });
        });
    }

    private static List<Uri> queryTransparentImages(Context ctx, int limit) {
        List<Uri> results = new ArrayList<>();
        String[] proj = { MediaStore.Images.Media._ID, MediaStore.Images.Media.MIME_TYPE };
        String sel = MediaStore.Images.Media.MIME_TYPE + " IN (?, ?)";
        String[] selArgs = { "image/png", "image/webp" };
        String order = MediaStore.Images.Media.DATE_MODIFIED + " DESC";
        try (Cursor c = ctx.getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj, sel, selArgs, order)) {
            if (c != null) {
                int idCol = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
                while (c.moveToNext() && results.size() < limit) {
                    long id = c.getLong(idCol);
                    results.add(ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id));
                }
            }
        } catch (Throwable ignored) {
        }
        return results;
    }

    private static void loadUriThumbInto(Context ctx, Uri uri, ImageView target) {
        target.setTag(uri);
        IO_EXEC.execute(() -> {
            Bitmap bmp = decodeUriScaled(ctx, uri, 220);
            if (bmp != null) {
                MAIN.post(() -> {
                    if (uri.equals(target.getTag())) {
                        target.setImageBitmap(bmp);
                    }
                });
            }
        });
    }

    private static boolean importUriAsCustomWebp(Context ctx, Uri uri) {
        Bitmap bmp = decodeUriScaled(ctx, uri, 1280);
        if (bmp == null) return false;
        try {
            return saveAsCustomWebp(ctx, bmp);
        } finally {
            if (!bmp.isRecycled()) bmp.recycle();
        }
    }

    private static Bitmap decodeUriScaled(Context ctx, Uri uri, int maxDim) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
                if (is == null) return null;
                BitmapFactory.decodeStream(is, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;

            int sample = 1;
            int largest = Math.max(bounds.outWidth, bounds.outHeight);
            while (largest / (sample * 2) >= maxDim) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
                if (is == null) return null;
                return BitmapFactory.decodeStream(is, null, opts);
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }
}
