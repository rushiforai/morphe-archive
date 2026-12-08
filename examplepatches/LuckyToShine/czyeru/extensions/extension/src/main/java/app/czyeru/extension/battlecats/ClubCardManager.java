package app.czyeru.extension.battlecats;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.net.Uri;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayDeque;

/**
 * Puts the user's pictures into the Officers' Club textures as the game decodes them. Pictures
 * chosen in the game win over the ones added while patching.
 * <p>
 * MyApplication::initNyankoClub (native) loads img061_00_nyankoClub.png, then img001.png, then
 * uni_nyankoClub_0.png. It can run outside the club screen, so the scene is not part of the match.
 * Every PNG reaches Java only through MyActivity.newBitmap(ByteBuffer), with no file name. So the
 * sheet is found by its size and its pixels, and the avatar is the next small landscape bitmap.
 * The avatar is its own texture, drawn on top of the sheet's icon frame.
 * <p>
 * The sheet's exact size is not known: it is downloaded by the game, only its imgcut is in the APK.
 */
@SuppressWarnings("unused")
public final class ClubCardManager implements BattleCatsBridge.Listener {
    private static final String TAG = "ClubCard";
    private static final String BACKGROUND = "background";
    private static final String AVATAR = "avatar";

    private static final int REQUEST_BACKGROUND = BattleCatsBridge.REQUEST_BASE;
    private static final int REQUEST_AVATAR = BattleCatsBridge.REQUEST_BASE + 1;
    private static final int REQUEST_EXPORT = BattleCatsBridge.REQUEST_BASE + 2;
    private static final int REQUEST_EXPORT_SHEETS = BattleCatsBridge.REQUEST_BASE + 3;

    private static final int MAX_IMPORT_BYTES = 16 * 1024 * 1024;
    private static final int MAX_SIDE = 1024;

    // Regions of img061_00_nyankoClub.imgcut as x, y, width, height. Neither overlaps another
    // region. CARD is the card's multiply layer ("カード乗算"): the game multiplies it over the
    // rank-coloured card base, so the picture is shown tinted by the rank colour.
    private static final int[] CARD = {2, 270, 388, 240};
    private static final int[] ICON_FRAME = {393, 272, 166, 128};

    /** uni_nyankoClub_0.png is a unit icon (uni.imgcut), wider than high. */
    private static final int MAX_AVATAR_SIDE = 512;
    /** img001.png may be decoded between the sheet and the avatar icon. */
    private static final int AVATAR_WINDOW = 3;
    private static final int MAX_DIAGNOSTICS = 16;
    private static final int MAX_KEPT_SHEETS = 3;

    /** Every region with an area, used to recognise the sheet. */
    static final int[][] REGIONS = {
            {700, 4, 1, 1}, {890, 154, 88, 88}, {934, 96, 61, 53}, {194, 187, 76, 68}, {0, 0, 1, 1},
            {975, 258, 48, 62}, {1, 193, 175, 30}, {564, 169, 38, 34}, {482, 222, 39, 33},
            {482, 188, 39, 32}, {604, 215, 35, 35}, {1, 155, 191, 36}, {765, 154, 123, 31},
            {150, 225, 31, 30}, {844, 222, 31, 30}, {272, 226, 104, 21}, {688, 169, 24, 33},
            {823, 222, 19, 33}, {641, 222, 24, 33}, {997, 96, 24, 32}, {667, 222, 24, 33},
            {693, 222, 24, 33}, {719, 222, 24, 33}, {745, 222, 24, 33}, {771, 222, 24, 33},
            {797, 222, 24, 33}, {1, 7, 374, 140}, {488, 130, 67, 21}, {1, 225, 147, 24},
            {576, 133, 140, 34}, {980, 206, 37, 21}, {378, 226, 36, 22}, {388, 155, 91, 28},
            {940, 68, 65, 26}, {980, 151, 25, 26}, {740, 192, 21, 25}, {980, 179, 24, 25},
            {776, 1, 155, 36}, {426, 116, 60, 35}, {776, 115, 155, 37}, {776, 76, 156, 37},
            {765, 187, 61, 27}, {828, 187, 56, 33}, {487, 153, 34, 33}, {272, 187, 142, 37},
            {2, 270, 388, 240}, {578, 8, 195, 121}, {946, 1, 64, 65}, {416, 185, 64, 65},
            {523, 153, 39, 46}, {718, 133, 45, 57}, {569, 205, 33, 33}, {194, 155, 192, 30},
            {1, 1, 708, 3}, {394, 262, 506, 3}, {1, 257, 697, 3}, {394, 267, 506, 3},
            {446, 215, 4, 4}, {975, 33, 4, 4}, {541, 170, 4, 12}, {738, 151, 4, 22},
            {583, 219, 4, 4}, {968, 244, 8, 12}, {878, 244, 8, 12}, {888, 244, 8, 12},
            {898, 244, 8, 12}, {908, 244, 8, 12}, {918, 244, 8, 12}, {928, 244, 8, 12},
            {938, 244, 8, 12}, {948, 244, 8, 12}, {958, 244, 8, 12}, {393, 272, 166, 128},
            {561, 272, 34, 35}, {597, 272, 74, 36}, {413, 7, 162, 97}, {1, 1, 1, 1},
            {673, 272, 26, 35}, {701, 272, 26, 35}, {729, 272, 26, 35}, {757, 272, 26, 35},
            {785, 272, 26, 35}, {813, 272, 26, 35}, {841, 272, 26, 35}, {869, 272, 26, 35},
            {897, 272, 26, 35}, {925, 272, 26, 35},
    };
    private static final int RIGHT = 1023;
    private static final int BOTTOM = 510;
    private static final int MAX_SHEET_WIDTH = 1024;
    private static final int MAX_SHEET_HEIGHT = 1024;
    /** Pixels this close to a region may belong to its edge and are not judged. */
    private static final int MARGIN = 2;

    private static final ClubCardManager INSTANCE = new ClubCardManager();

    private static final Object LOCK = new Object();
    /** Guarded by LOCK. */
    private static boolean loaded;
    private static Bitmap background;
    private static Bitmap avatar;

    /** Decodes left in which the avatar icon may come, after the sheet. */
    private static volatile int avatarWindow;
    /** Guarded by itself. Recent decisions, shown in the Diagnostics dialog. */
    private static final ArrayDeque<String> DIAGNOSTICS = new ArrayDeque<>();
    /** Guarded by DIAGNOSTICS. Copies of recent sheet-sized bitmaps, for export. */
    private static final ArrayDeque<Bitmap> KEPT_SHEETS = new ArrayDeque<>();
    private static volatile String sheetStatus = "not found yet";
    private static volatile String avatarStatus = "not found yet";

    /** UI thread only. */
    private View button;

    private ClubCardManager() {
    }

    public static void init() {
        try {
            BattleCatsBridge.register(INSTANCE);
        } catch (Throwable t) {
            Log.w(TAG, "init", t);
        }
    }

    // Sheet.

    @Override
    public Bitmap onBitmap(Bitmap b) {
        int w = b.getWidth();
        int h = b.getHeight();
        if (sizeFits(w, h)) return onSheet(b);
        int left = avatarWindow;
        if (left <= 0) return b;
        avatarWindow = left - 1;
        if (w > h && w <= MAX_AVATAR_SIDE) {
            avatarWindow = 0;
            return onAvatar(b);
        }
        diagnose("after sheet, skipped " + w + "x" + h);
        return b;
    }

    private static Bitmap onSheet(Bitmap b) {
        int w = b.getWidth();
        int h = b.getHeight();
        // BitmapFactory gives ARGB_8888 here, but a HARDWARE bitmap could not be read.
        Bitmap src = b.getConfig() == Bitmap.Config.ARGB_8888 ? b
                : b.copy(Bitmap.Config.ARGB_8888, false);
        if (src == null) {
            Log.w(TAG, "Sheet candidate " + w + "x" + h + " " + b.getConfig() + " is unreadable");
            return b;
        }
        int[] px = new int[w * h];
        src.getPixels(px, 0, w, 0, 0, w, h);
        int[] s = sheetStats(px, w, h);
        // shortcut: the real sheet was never seen (downloaded at runtime), so up to 10% of the
        // space between sprites may be visible. Tune with Diagnostics > Export sheets.
        boolean match = s[0] <= 3 && s[2] > 0 && s[1] * 10L < s[2];
        keep(src);
        diagnose("sheet? " + w + "x" + h + " " + b.getConfig() + " scene=" + BattleCatsBridge.scene()
                + " empty=" + s[0] + " dirty=" + s[1] + "/" + s[2] + (match ? " MATCH" : " no"));
        if (!match) {
            sheetStatus = "rejected " + w + "x" + h + ", " + s[0] + " empty sprites, dirty "
                    + (s[2] == 0 ? 100 : s[1] * 100L / s[2]) + "%";
            return b;
        }
        avatarWindow = AVATAR_WINDOW;

        Bitmap card = picture(BACKGROUND);
        if (card == null) {
            sheetStatus = "found, no background chosen";
            return b;
        }
        Bitmap copy = src.copy(Bitmap.Config.ARGB_8888, true);
        if (copy == null) {
            sheetStatus = "found, out of memory";
            return b;
        }
        drawCropped(new Canvas(copy), card, rect(CARD), PorterDuff.Mode.SRC);
        sheetStatus = "background drawn";
        Log.d(TAG, "Background drawn into the sheet");
        return copy;
    }

    /** Replaces the whole icon: the game draws it on top of the sheet's frame. */
    private static Bitmap onAvatar(Bitmap b) {
        int w = b.getWidth();
        int h = b.getHeight();
        Bitmap face = picture(AVATAR);
        diagnose("avatar icon " + w + "x" + h + " " + b.getConfig() + " custom=" + (face != null));
        if (face == null) {
            avatarStatus = "found " + w + "x" + h + ", no avatar chosen";
            return b;
        }
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        drawCropped(new Canvas(out), face, new Rect(0, 0, w, h), PorterDuff.Mode.SRC);
        avatarStatus = "replaced " + w + "x" + h;
        return out;
    }

    private static void diagnose(String line) {
        Log.d(TAG, line);
        synchronized (DIAGNOSTICS) {
            if (DIAGNOSTICS.size() >= MAX_DIAGNOSTICS) DIAGNOSTICS.removeFirst();
            DIAGNOSTICS.addLast(line);
        }
    }

    private static void keep(Bitmap sheet) {
        Bitmap copy = sheet.copy(Bitmap.Config.ARGB_8888, false);
        if (copy == null) return;
        synchronized (DIAGNOSTICS) {
            if (KEPT_SHEETS.size() >= MAX_KEPT_SHEETS) KEPT_SHEETS.removeFirst();
            KEPT_SHEETS.addLast(copy);
        }
    }

    static boolean sizeFits(int w, int h) {
        return w >= RIGHT && w <= MAX_SHEET_WIDTH && h >= BOTTOM && h <= MAX_SHEET_HEIGHT;
    }

    /**
     * Returns the sprites that are nearly empty, the visible pixels between sprites and the
     * pixels between sprites. The game's other sheets have up to 3 empty sprites.
     */
    static int[] sheetStats(int[] px, int w, int h) {
        boolean[] used = new boolean[w * h];
        int empty = 0;
        for (int[] r : REGIONS) {
            int visible = 0;
            for (int y = r[1]; y < r[1] + r[3]; y++) {
                for (int x = r[0]; x < r[0] + r[2]; x++) {
                    if ((px[y * w + x] >>> 24) > 16) visible++;
                }
            }
            if (r[2] >= 8 && r[3] >= 8 && visible * 20 < r[2] * r[3]) empty++;
            for (int y = Math.max(0, r[1] - MARGIN); y < Math.min(h, r[1] + r[3] + MARGIN); y++) {
                for (int x = Math.max(0, r[0] - MARGIN); x < Math.min(w, r[0] + r[2] + MARGIN); x++) {
                    used[y * w + x] = true;
                }
            }
        }
        int gap = 0;
        int dirty = 0;
        for (int i = 0; i < px.length; i++) {
            if (used[i]) continue;
            gap++;
            if ((px[i] >>> 24) > 16) dirty++;
        }
        return new int[] {empty, dirty, gap};
    }

    private static Rect rect(int[] r) {
        return new Rect(r[0], r[1], r[0] + r[2], r[1] + r[3]);
    }

    /** Fills {@code dst} without stretching and never draws outside it. */
    private static void drawCropped(Canvas canvas, Bitmap src, Rect dst, PorterDuff.Mode mode) {
        float scale = Math.max((float) dst.width() / src.getWidth(),
                (float) dst.height() / src.getHeight());
        int cropW = Math.max(1, Math.min(src.getWidth(), Math.round(dst.width() / scale)));
        int cropH = Math.max(1, Math.min(src.getHeight(), Math.round(dst.height() / scale)));
        int left = (src.getWidth() - cropW) / 2;
        int top = (src.getHeight() - cropH) / 2;
        Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        paint.setXfermode(new PorterDuffXfermode(mode));
        int save = canvas.save();
        canvas.clipRect(dst);
        canvas.drawBitmap(src, new Rect(left, top, left + cropW, top + cropH), dst, paint);
        canvas.restoreToCount(save);
    }

    // Pictures.

    private static Bitmap picture(String name) {
        synchronized (LOCK) {
            if (!loaded) {
                Activity a = BattleCatsBridge.activity();
                if (a == null) return null;
                background = load(a, BACKGROUND);
                avatar = load(a, AVATAR);
                loaded = true;
            }
            return name.equals(BACKGROUND) ? background : avatar;
        }
    }

    private static Bitmap load(Context c, String name) {
        File file = file(c, name);
        if (file.isFile()) {
            try (InputStream in = new FileInputStream(file)) {
                Bitmap b = decode(readAll(in));
                if (b != null) return b;
            } catch (Throwable t) {
                Log.w(TAG, "Could not read " + file, t);
            }
        }
        try (InputStream in = c.getAssets().open("custom_club_" + name + ".png")) {
            return decode(readAll(in));
        } catch (java.io.FileNotFoundException e) {
            return null; // No picture was added while patching.
        } catch (Throwable t) {
            Log.w(TAG, "Could not read the built-in " + name, t);
            return null;
        }
    }

    private static File file(Context c, String name) {
        return new File(new File(c.getFilesDir(), "custom_club"), name + ".png");
    }

    private static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[64 * 1024];
        int n;
        while ((n = in.read(buffer)) > 0) {
            out.write(buffer, 0, n);
            if (out.size() > MAX_IMPORT_BYTES) throw new Exception("The picture is over 16 MB");
        }
        return out.toByteArray();
    }

    /** At most MAX_SIDE per side, or null if the bytes are not a picture. */
    private static Bitmap decode(byte[] data) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(data, 0, data.length, o);
        if (o.outWidth <= 0 || o.outHeight <= 0) return null;
        o.inJustDecodeBounds = false;
        o.inPreferredConfig = Bitmap.Config.ARGB_8888;
        o.inSampleSize = 1;
        while (Math.max(o.outWidth, o.outHeight) / o.inSampleSize > MAX_SIDE) o.inSampleSize *= 2;
        return BitmapFactory.decodeByteArray(data, 0, data.length, o);
    }

    private static void importPicture(final Activity a, final Uri uri, final String name) {
        new Thread(() -> {
            String message;
            File tmp = new File(a.getFilesDir(), "custom_club_" + name + ".tmp");
            try (InputStream in = a.getContentResolver().openInputStream(uri)) {
                Bitmap b = in == null ? null : decode(readAll(in));
                if (b == null) throw new Exception("This file is not a readable picture");
                File target = file(a, name);
                File dir = target.getParentFile();
                if (dir != null && !dir.isDirectory() && !dir.mkdirs()) {
                    throw new Exception("No storage space");
                }
                try (OutputStream out = new FileOutputStream(tmp)) {
                    if (!b.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                        throw new Exception("The picture could not be saved");
                    }
                }
                if (!tmp.renameTo(target)) throw new Exception("The picture could not be saved");
                reload();
                message = "Saved. Reopen the club screen. If nothing changes, restart the game.";
            } catch (Throwable t) {
                Log.w(TAG, "import", t);
                tmp.delete();
                message = "Not saved: " + t.getMessage();
            }
            toast(message);
        }, "ClubCardImport").start();
    }

    private static void reload() {
        synchronized (LOCK) {
            loaded = false;
        }
    }

    // Screen button and menu.

    @Override
    public void onScene(String scene) {
        remove();
        if (!"NyankoClubInit_E".equals(scene)) return;
        FrameLayout overlay = BattleCatsBridge.overlay();
        if (overlay == null) return;
        TextView t = new TextView(overlay.getContext());
        t.setText("Card");
        t.setContentDescription("Custom club card");
        t.setTextColor(Color.WHITE);
        t.setBackgroundColor(0xB0202020);
        t.setGravity(Gravity.CENTER);
        int size = dp(overlay.getContext(), 48);
        t.setOnClickListener(v -> guarded(this::menu));
        BattleCatsBridge.makeDraggable(t, t, null);
        button = t;
        overlay.addView(t, new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.START));
        t.setY(size * 2);
    }

    private void remove() {
        if (button != null && button.getParent() instanceof ViewGroup) {
            ((ViewGroup) button.getParent()).removeView(button);
        }
        button = null;
    }

    private void menu() {
        Activity a = BattleCatsBridge.activity();
        if (a == null) return;
        String[] items = {"Card preview", "Choose background", "Choose avatar",
                "Remove chosen pictures", "Diagnostics", "Hide this button"};
        new AlertDialog.Builder(a)
                .setTitle("Card: " + sheetStatus + ". Avatar: " + avatarStatus + ".")
                .setItems(items, (d, which) -> guarded(() -> {
                    if (which == 0) preview(a);
                    else if (which == 1) pick(a, REQUEST_BACKGROUND);
                    else if (which == 2) pick(a, REQUEST_AVATAR);
                    else if (which == 3) confirmReset(a);
                    else if (which == 4) diagnostics(a);
                    else remove();
                }))
                .setNegativeButton("Close", null)
                .show();
    }

    private static void confirmReset(Activity a) {
        new AlertDialog.Builder(a)
                .setMessage("Remove the pictures you chose in the game?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Remove", (d, w) -> guarded(() -> {
                    File b = file(a, BACKGROUND);
                    File f = file(a, AVATAR);
                    boolean gone = (!b.exists() || b.delete()) & (!f.exists() || f.delete());
                    reload();
                    toast(gone ? "Removed. Reopen the club screen or restart the game."
                            : "Some pictures could not be removed");
                }))
                .show();
    }

    private static void pick(Activity a, int request) {
        a.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("image/*"), request);
    }

    private static void preview(Activity a) {
        ImageView image = new ImageView(a);
        image.setImageBitmap(renderPreview());
        image.setAdjustViewBounds(true);
        image.setContentDescription("Preview of your club card");
        new AlertDialog.Builder(a)
                .setTitle("Preview (the game's card may look different)")
                .setView(image)
                .setPositiveButton("Export", (d, w) -> guarded(() -> a.startActivityForResult(
                        new Intent(Intent.ACTION_CREATE_DOCUMENT)
                                .addCategory(Intent.CATEGORY_OPENABLE)
                                .setType("image/png")
                                .putExtra(Intent.EXTRA_TITLE, "club_card.png"), REQUEST_EXPORT)))
                .setNegativeButton("Close", null)
                .show();
    }

    /** Twice the size of the sheet's card region, with the avatar in the shape of its frame. */
    private static Bitmap renderPreview() {
        Bitmap out = Bitmap.createBitmap(CARD[2] * 2, CARD[3] * 2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        canvas.drawColor(0xFFD4AF37);
        Bitmap card = picture(BACKGROUND);
        if (card != null) {
            drawCropped(canvas, card, new Rect(0, 0, out.getWidth(), out.getHeight()),
                    PorterDuff.Mode.SRC_OVER);
        }
        Rect frame = new Rect(40, 112, 40 + ICON_FRAME[2] * 2, 112 + ICON_FRAME[3] * 2);
        Paint paint = new Paint();
        paint.setColor(Color.WHITE);
        canvas.drawRect(frame, paint);
        frame.inset(8, 8);
        Bitmap face = picture(AVATAR);
        if (face != null) drawCropped(canvas, face, frame, PorterDuff.Mode.SRC_OVER);
        return out;
    }

    private static void diagnostics(Activity a) {
        StringBuilder text = new StringBuilder();
        synchronized (DIAGNOSTICS) {
            for (String line : DIAGNOSTICS) text.append(line).append('\n');
        }
        if (text.length() == 0) text.append("No sheet-sized picture decoded since the game started.");
        TextView view = new TextView(a);
        view.setText(text);
        view.setTextIsSelectable(true);
        int pad = dp(a, 16);
        view.setPadding(pad, pad, pad, pad);
        android.widget.ScrollView scroll = new android.widget.ScrollView(a);
        scroll.addView(view);
        new AlertDialog.Builder(a)
                .setTitle("Club card diagnostics")
                .setView(scroll)
                .setPositiveButton("Export sheets", (d, w) -> guarded(() -> a.startActivityForResult(
                        new Intent(Intent.ACTION_CREATE_DOCUMENT)
                                .addCategory(Intent.CATEGORY_OPENABLE)
                                .setType("image/png")
                                .putExtra(Intent.EXTRA_TITLE, "club_sheets.png"),
                        REQUEST_EXPORT_SHEETS)))
                .setNegativeButton("Close", null)
                .show();
    }

    /** The kept sheet-sized pictures, one below the other. */
    private static Bitmap renderSheets() {
        synchronized (DIAGNOSTICS) {
            int w = 1;
            int h = 0;
            for (Bitmap b : KEPT_SHEETS) {
                w = Math.max(w, b.getWidth());
                h += b.getHeight();
            }
            if (h == 0) return null;
            Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(out);
            int y = 0;
            for (Bitmap b : KEPT_SHEETS) {
                canvas.drawBitmap(b, 0, y, null);
                y += b.getHeight();
            }
            return out;
        }
    }

    @Override
    public void onActivityResult(int req, int res, Intent data) {
        if (res != Activity.RESULT_OK || data == null || data.getData() == null) return;
        Activity a = BattleCatsBridge.activity();
        if (a == null) return;
        Uri uri = data.getData();
        if (req == REQUEST_BACKGROUND) importPicture(a, uri, BACKGROUND);
        else if (req == REQUEST_AVATAR) importPicture(a, uri, AVATAR);
        else if (req == REQUEST_EXPORT) export(a, uri, false);
        else if (req == REQUEST_EXPORT_SHEETS) export(a, uri, true);
    }

    private static void export(final Activity a, final Uri uri, final boolean sheets) {
        new Thread(() -> {
            try (OutputStream out = a.getContentResolver().openOutputStream(uri, "wt")) {
                Bitmap image = sheets ? renderSheets() : renderPreview();
                if (image == null) throw new Exception("No sheet-sized picture was decoded");
                if (out == null || !image.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    throw new Exception("The file could not be written");
                }
                toast("Exported");
            } catch (Throwable t) {
                Log.w(TAG, "export", t);
                toast("Not exported: " + t.getMessage());
            }
        }, "ClubCardExport").start();
    }

    private static void guarded(Runnable r) {
        try {
            r.run();
        } catch (Throwable t) {
            Log.w(TAG, "menu", t);
            toast("This did not work: " + t.getMessage());
        }
    }

    private static void toast(final String text) {
        BattleCatsBridge.runOnUi(() -> {
            Activity a = BattleCatsBridge.activity();
            if (a != null) Toast.makeText(a, text, Toast.LENGTH_LONG).show();
        });
    }

    private static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }
}
