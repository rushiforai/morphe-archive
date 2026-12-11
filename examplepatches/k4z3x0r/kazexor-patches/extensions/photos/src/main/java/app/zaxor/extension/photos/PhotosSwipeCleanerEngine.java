/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosSwipeCleanerEngine.java
// Java / Android API 26+ / Clean-room Tinder-Style Swipe Photo Cleaner (#5) with Undo Stack & Reversible API 30+ System Trash

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.Dialog;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Clean-room Tinder-style Swipe Photo Cleaner (#5):
 * <ul>
 *   <li>Select any calendar Month ({@code YYYY-MM}) or Device Folder ({@code Screenshots}, {@code Camera}, {@code Zalo}…).</li>
 *   <li>Swipe <b>Left</b> to queue for Android 11+ System Trash, <b>Right</b> to Keep, <b>Up</b> to lock into
 *       AES-256 Vault ({@code .kxv}), with instant 1-tap <b>Undo</b> history.</li>
 *   <li>Commits queued deletions in a single reversible {@code MediaStore.createTrashRequest} batch.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosSwipeCleanerEngine {

    public static final int ACTION_KEEP = 0;
    public static final int ACTION_TRASH = 1;
    public static final int ACTION_VAULT = 2;

    public static final class SwipeItem {
        public final long id;
        public final Uri uri;
        public final String displayName;
        public final String folderName;
        public final long sizeBytes;
        public final long dateTakenMs;
        public final String monthKey;

        public SwipeItem(long id, Uri uri, String displayName, String folderName, long sizeBytes, long dateTakenMs) {
            this.id = id;
            this.uri = uri;
            this.displayName = displayName != null ? displayName : "";
            this.folderName = folderName != null ? folderName : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.dateTakenMs = dateTakenMs;
            this.monthKey = formatMonthKey(dateTakenMs);
        }
    }

    public static final class ActionRecord {
        public final SwipeItem item;
        public final int action;

        public ActionRecord(SwipeItem item, int action) {
            this.item = item;
            this.action = action;
        }
    }

    /** Pure deterministic Swipe Cleaner session state machine (100% unit-testable). */
    public static final class SwipeSession {
        private final List<SwipeItem> deck;
        private final List<ActionRecord> history = new ArrayList<>();
        private final List<SwipeItem> trashQueue = new ArrayList<>();
        private final List<SwipeItem> keepQueue = new ArrayList<>();
        private final List<SwipeItem> vaultQueue = new ArrayList<>();
        private int cursor;

        public SwipeSession(List<SwipeItem> items) {
            this.deck = items != null ? new ArrayList<>(items) : new ArrayList<>();
            this.cursor = 0;
        }

        public boolean hasCurrent() {
            return cursor < deck.size();
        }

        public SwipeItem current() {
            return hasCurrent() ? deck.get(cursor) : null;
        }

        public int totalCount() {
            return deck.size();
        }

        public int processedCount() {
            return cursor;
        }

        public int remainingCount() {
            return Math.max(0, deck.size() - cursor);
        }

        public boolean decide(int action) {
            if (!hasCurrent()) return false;
            SwipeItem item = deck.get(cursor++);
            history.add(new ActionRecord(item, action));
            if (action == ACTION_TRASH) {
                trashQueue.add(item);
            } else if (action == ACTION_VAULT) {
                vaultQueue.add(item);
            } else {
                keepQueue.add(item);
            }
            return true;
        }

        public ActionRecord undo() {
            if (history.isEmpty() || cursor <= 0) return null;
            ActionRecord rec = history.remove(history.size() - 1);
            cursor--;
            if (rec.action == ACTION_TRASH && !trashQueue.isEmpty()) {
                trashQueue.remove(trashQueue.size() - 1);
            } else if (rec.action == ACTION_VAULT && !vaultQueue.isEmpty()) {
                vaultQueue.remove(vaultQueue.size() - 1);
            } else if (rec.action == ACTION_KEEP && !keepQueue.isEmpty()) {
                keepQueue.remove(keepQueue.size() - 1);
            }
            return rec;
        }

        public List<SwipeItem> getTrashQueue() {
            return Collections.unmodifiableList(trashQueue);
        }

        public List<SwipeItem> getKeepQueue() {
            return Collections.unmodifiableList(keepQueue);
        }

        public List<SwipeItem> getVaultQueue() {
            return Collections.unmodifiableList(vaultQueue);
        }

        public long getQueuedTrashBytes() {
            long sum = 0L;
            for (SwipeItem it : trashQueue) sum += it.sizeBytes;
            return sum;
        }
    }

    private PhotosSwipeCleanerEngine() {
    }

    public static String formatMonthKey(long epochMs) {
        if (epochMs <= 0L) return "Unknown";
        return new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date(epochMs));
    }

    public static Map<String, List<SwipeItem>> groupByMonth(List<SwipeItem> items) {
        Map<String, List<SwipeItem>> map = new LinkedHashMap<>();
        if (items == null) return map;
        for (SwipeItem it : items) {
            if (it == null) continue;
            List<SwipeItem> bucket = map.get(it.monthKey);
            if (bucket == null) {
                bucket = new ArrayList<>();
                map.put(it.monthKey, bucket);
            }
            bucket.add(it);
        }
        return map;
    }

    public static Map<String, List<SwipeItem>> groupByFolder(List<SwipeItem> items) {
        Map<String, List<SwipeItem>> map = new LinkedHashMap<>();
        if (items == null) return map;
        for (SwipeItem it : items) {
            if (it == null) continue;
            String key = it.folderName.isEmpty() ? "Other" : it.folderName;
            List<SwipeItem> bucket = map.get(key);
            if (bucket == null) {
                bucket = new ArrayList<>();
                map.put(key, bucket);
            }
            bucket.add(it);
        }
        return map;
    }

    private static List<SwipeItem> loadRecentPhotos(Context ctx, int limit) {
        List<SwipeItem> out = new ArrayList<>();
        if (ctx == null) return out;
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return out;
        String[] cols = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.DATE_TAKEN,
                MediaStore.Images.Media.DATE_MODIFIED
        };
        try (Cursor c = cr.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cols,
                null, null, MediaStore.Images.Media.DATE_MODIFIED + " DESC")) {
            if (c != null) {
                while (c.moveToNext() && out.size() < limit) {
                    long id = c.getLong(0);
                    String name = c.getString(1);
                    String folder = c.getString(2);
                    long size = c.getLong(3);
                    long taken = c.getLong(4);
                    long modSec = c.getLong(5);
                    Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
                    out.add(new SwipeItem(id, uri, name, folder, size, taken > 0L ? taken : (modSec * 1000L)));
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Swipe cleaner scan failed", e);
        }
        return out;
    }

    public static void openSwipeCleanerStudio(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Toast.makeText(activity,
                PhotosI18n.t("Preparing monthly & folder swipe decks…", "Đang tạo bộ bài dọn ảnh theo tháng & thư mục…"),
                Toast.LENGTH_SHORT).show();
        final Context appCtx = activity.getApplicationContext();
        new Thread(() -> {
            List<SwipeItem> all = loadRecentPhotos(appCtx, 2500);
            Map<String, List<SwipeItem>> byMonth = groupByMonth(all);
            Map<String, List<SwipeItem>> byFolder = groupByFolder(all);
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (all.isEmpty()) {
                    Toast.makeText(activity,
                            PhotosI18n.t("No photos found in MediaStore", "Không tìm thấy ảnh trong thư viện"),
                            Toast.LENGTH_LONG).show();
                    return;
                }
                List<String> labels = new ArrayList<>();
                List<List<SwipeItem>> decks = new ArrayList<>();
                labels.add(PhotosI18n.t("⚡ Quick Deck: Latest 80 Photos", "⚡ Dọn nhanh: 80 ảnh mới nhất"));
                decks.add(all.subList(0, Math.min(80, all.size())));

                int mAdded = 0;
                for (Map.Entry<String, List<SwipeItem>> e : byMonth.entrySet()) {
                    if (mAdded++ >= 8) break;
                    long bytes = 0L;
                    for (SwipeItem s : e.getValue()) bytes += s.sizeBytes;
                    labels.add("📅 " + e.getKey() + " (" + e.getValue().size() + " · "
                            + PhotosStorageHygieneEngine.formatBytes(bytes) + ")");
                    decks.add(e.getValue());
                }
                int fAdded = 0;
                for (Map.Entry<String, List<SwipeItem>> e : byFolder.entrySet()) {
                    if (fAdded++ >= 6) break;
                    labels.add("📁 " + e.getKey() + " (" + e.getValue().size() + ")");
                    decks.add(e.getValue());
                }
                PhotosAuroraModal.showActions(activity,
                        PhotosI18n.t("Swipe Photo Cleaner (Tinder Mode)", "Quẹt Trái/Phải Dọn Rác Ảnh"),
                        PhotosI18n.t("Swipe Left=Trash · Right=Keep · Up=Vault · 1-Tap Undo",
                                "Vuốt Trái=Xóa · Phải=Giữ · Lên=Két sắt · Hoàn tác 1 chạm"),
                        labels.toArray(new String[0]), which -> {
                            if (which >= 0 && which < decks.size()) {
                                launchInteractiveSwipeDeck(activity, labels.get(which), new SwipeSession(decks.get(which)));
                            }
                        });
            });
        }, "PhotosX0R-SwipeScan").start();
    }

    private static void launchInteractiveSwipeDeck(Activity activity, String deckTitle, SwipeSession session) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        PhotosHooks.recordHit("swipe_cleaner_opened");

        final Dialog dlg = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(0xFF070A10));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        int pad = Math.round(14 * dm.density);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF070A10);
        root.setPadding(pad, Math.round(28 * dm.density), pad, Math.round(20 * dm.density));

        // Top Header
        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        TextView titleTv = new TextView(activity);
        titleTv.setText(deckTitle);
        titleTv.setTextColor(Color.WHITE);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setMaxLines(1);
        titleTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        topBar.addView(titleTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView closeTv = makePillButton(activity, PhotosI18n.t("Finish", "Xong"), 0xFF1F2937, dm);
        topBar.addView(closeTv);
        root.addView(topBar);

        TextView statsTv = new TextView(activity);
        statsTv.setTextColor(0xFF94A3B8);
        statsTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        statsTv.setPadding(0, Math.round(6 * dm.density), 0, Math.round(10 * dm.density));
        root.addView(statsTv);

        // Card Stage
        FrameLayout stage = new FrameLayout(activity);
        LinearLayout.LayoutParams stageLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(stage, stageLp);

        FrameLayout card = new FrameLayout(activity);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(0xFF111827);
        cardBg.setCornerRadius(18 * dm.density);
        cardBg.setStroke(Math.max(1, Math.round(dm.density)), 0xFF334155);
        card.setBackground(cardBg);
        card.setClipToOutline(true);
        stage.addView(card, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        ImageView photoView = new ImageView(activity);
        photoView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        card.addView(photoView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView badgeTv = new TextView(activity);
        badgeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        badgeTv.setTypeface(Typeface.DEFAULT_BOLD);
        badgeTv.setTextColor(Color.WHITE);
        badgeTv.setPadding(Math.round(16 * dm.density), Math.round(8 * dm.density),
                Math.round(16 * dm.density), Math.round(8 * dm.density));
        badgeTv.setAlpha(0f);
        FrameLayout.LayoutParams badgeLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        badgeLp.topMargin = Math.round(24 * dm.density);
        card.addView(badgeTv, badgeLp);

        TextView captionTv = new TextView(activity);
        captionTv.setTextColor(Color.WHITE);
        captionTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        captionTv.setBackgroundColor(0xAA000000);
        captionTv.setPadding(Math.round(12 * dm.density), Math.round(8 * dm.density),
                Math.round(12 * dm.density), Math.round(8 * dm.density));
        FrameLayout.LayoutParams capLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        card.addView(captionTv, capLp);

        // Bottom Controls
        LinearLayout btnBar = new LinearLayout(activity);
        btnBar.setOrientation(LinearLayout.HORIZONTAL);
        btnBar.setGravity(Gravity.CENTER);
        btnBar.setPadding(0, Math.round(12 * dm.density), 0, 0);

        TextView trashBtn = makePillButton(activity, PhotosI18n.t("🗑 Trash", "🗑 Xóa"), 0xFFDC2626, dm);
        TextView undoBtn = makePillButton(activity, PhotosI18n.t("↩ Undo", "↩ Lùi"), 0xFF475569, dm);
        TextView vaultBtn = makePillButton(activity, PhotosI18n.t("🔒 Vault", "🔒 Két"), 0xFF7C3AED, dm);
        TextView keepBtn = makePillButton(activity, PhotosI18n.t("✓ Keep", "✓ Giữ"), 0xFF16A34A, dm);

        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        blp.setMargins(Math.round(4 * dm.density), 0, Math.round(4 * dm.density), 0);
        btnBar.addView(trashBtn, blp);
        btnBar.addView(undoBtn, blp);
        btnBar.addView(vaultBtn, blp);
        btnBar.addView(keepBtn, blp);
        root.addView(btnBar);

        final Bitmap[] currentBmp = {null};
        final Runnable[] renderCurrent = new Runnable[1];
        final Runnable commitSession = () -> {
            dlg.dismiss();
            if (currentBmp[0] != null && !currentBmp[0].isRecycled()) {
                currentBmp[0].recycle();
                currentBmp[0] = null;
            }
            List<SwipeItem> toVault = session.getVaultQueue();
            for (SwipeItem vItem : toVault) {
                if (vItem.uri != null) {
                    PhotosLocalVaultEngine.encryptUriIntoLocalVault(activity, vItem.uri, vItem.displayName, "image/jpeg");
                }
            }
            List<SwipeItem> toTrash = session.getTrashQueue();
            if (!toTrash.isEmpty()) {
                List<Uri> uris = new ArrayList<>();
                for (SwipeItem t : toTrash) {
                    if (t.uri != null) uris.add(t.uri);
                }
                PhotosStorageHygieneEngine.requestSystemTrash(activity, uris);
            } else {
                Toast.makeText(activity,
                        PhotosI18n.t("Swipe session complete (" + session.getKeepQueue().size() + " kept, "
                                        + toVault.size() + " vaulted)",
                                "Đã hoàn tất phiên dọn (" + session.getKeepQueue().size() + " giữ lại, "
                                        + toVault.size() + " cất két)"),
                        Toast.LENGTH_LONG).show();
            }
        };

        renderCurrent[0] = () -> {
            statsTv.setText(PhotosI18n.t(
                    session.processedCount() + "/" + session.totalCount()
                            + "  ·  Trash: " + session.getTrashQueue().size()
                            + " (" + PhotosStorageHygieneEngine.formatBytes(session.getQueuedTrashBytes()) + ")"
                            + "  ·  Keep: " + session.getKeepQueue().size()
                            + "  ·  Vault: " + session.getVaultQueue().size(),
                    session.processedCount() + "/" + session.totalCount()
                            + "  ·  Xóa: " + session.getTrashQueue().size()
                            + " (" + PhotosStorageHygieneEngine.formatBytes(session.getQueuedTrashBytes()) + ")"
                            + "  ·  Giữ: " + session.getKeepQueue().size()
                            + "  ·  Két: " + session.getVaultQueue().size()));
            card.setTranslationX(0f);
            card.setTranslationY(0f);
            card.setRotation(0f);
            badgeTv.setAlpha(0f);

            SwipeItem cur = session.current();
            if (cur == null) {
                commitSession.run();
                return;
            }
            captionTv.setText(cur.displayName + "\n" + cur.folderName + " · "
                    + PhotosStorageHygieneEngine.formatBytes(cur.sizeBytes) + " · " + cur.monthKey);
            final Uri targetUri = cur.uri;
            final Context appCtx = activity.getApplicationContext();
            new Thread(() -> {
                Bitmap bmp = decodeScaledBitmap(appCtx, targetUri, 1080);
                activity.runOnUiThread(() -> {
                    if (!dlg.isShowing()) {
                        if (bmp != null && !bmp.isRecycled()) bmp.recycle();
                        return;
                    }
                    SwipeItem now = session.current();
                    if (now == null || now.uri != targetUri) {
                        if (bmp != null && !bmp.isRecycled()) bmp.recycle();
                        return;
                    }
                    photoView.setImageBitmap(bmp);
                    if (currentBmp[0] != null && currentBmp[0] != bmp && !currentBmp[0].isRecycled()) {
                        currentBmp[0].recycle();
                    }
                    currentBmp[0] = bmp;
                });
            }, "PhotosX0R-SwipeLoad").start();
        };

        final float[] touchStart = new float[2];
        final float thresholdPx = Math.max(110f * dm.density, dm.widthPixels * 0.25f);
        card.setOnTouchListener((v, ev) -> {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    touchStart[0] = ev.getRawX();
                    touchStart[1] = ev.getRawY();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = ev.getRawX() - touchStart[0];
                    float dy = ev.getRawY() - touchStart[1];
                    card.setTranslationX(dx);
                    card.setTranslationY(dy * 0.6f);
                    card.setRotation((dx / dm.widthPixels) * 18f);
                    if (dy < -thresholdPx * 0.65f && Math.abs(dy) > Math.abs(dx)) {
                        badgeTv.setText(PhotosI18n.t("🔒 VAULT", "🔒 CẤT KÉT"));
                        badgeTv.setBackgroundColor(0xDD7C3AED);
                        badgeTv.setAlpha(Math.min(1f, Math.abs(dy) / thresholdPx));
                    } else if (dx < -24f) {
                        badgeTv.setText(PhotosI18n.t("🗑 TRASH", "🗑 XÓA"));
                        badgeTv.setBackgroundColor(0xDDDC2626);
                        badgeTv.setAlpha(Math.min(1f, Math.abs(dx) / thresholdPx));
                    } else if (dx > 24f) {
                        badgeTv.setText(PhotosI18n.t("✓ KEEP", "✓ GIỮ"));
                        badgeTv.setBackgroundColor(0xDD16A34A);
                        badgeTv.setAlpha(Math.min(1f, Math.abs(dx) / thresholdPx));
                    } else {
                        badgeTv.setAlpha(0f);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    float fdx = ev.getRawX() - touchStart[0];
                    float fdy = ev.getRawY() - touchStart[1];
                    if (fdy < -thresholdPx * 0.85f && Math.abs(fdy) > Math.abs(fdx)) {
                        session.decide(ACTION_VAULT);
                        renderCurrent[0].run();
                    } else if (fdx < -thresholdPx) {
                        session.decide(ACTION_TRASH);
                        renderCurrent[0].run();
                    } else if (fdx > thresholdPx) {
                        session.decide(ACTION_KEEP);
                        renderCurrent[0].run();
                    } else {
                        card.animate().translationX(0f).translationY(0f).rotation(0f).setDuration(140L).start();
                        badgeTv.setAlpha(0f);
                    }
                    return true;
                default:
                    return false;
            }
        });

        trashBtn.setOnClickListener(v -> {
            session.decide(ACTION_TRASH);
            renderCurrent[0].run();
        });
        keepBtn.setOnClickListener(v -> {
            session.decide(ACTION_KEEP);
            renderCurrent[0].run();
        });
        vaultBtn.setOnClickListener(v -> {
            session.decide(ACTION_VAULT);
            renderCurrent[0].run();
        });
        undoBtn.setOnClickListener(v -> {
            if (session.undo() != null) {
                renderCurrent[0].run();
            } else {
                Toast.makeText(activity, PhotosI18n.t("Nothing to undo", "Chưa có thao tác để hoàn tác"),
                        Toast.LENGTH_SHORT).show();
            }
        });
        closeTv.setOnClickListener(v -> commitSession.run());

        dlg.setContentView(root);
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
        renderCurrent[0].run();
    }

    private static TextView makePillButton(Activity activity, String label, int bgColor, DisplayMetrics dm) {
        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(Math.round(10 * dm.density), Math.round(10 * dm.density),
                Math.round(10 * dm.density), Math.round(10 * dm.density));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(12 * dm.density);
        tv.setBackground(bg);
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
    }

    static Bitmap decodeScaledBitmap(Context ctx, Uri uri, int maxSide) {
        if (ctx == null || uri == null) return null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
                if (in == null) return null;
                BitmapFactory.decodeStream(in, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            int sample = 1;
            int longest = Math.max(bounds.outWidth, bounds.outHeight);
            while (longest / sample > maxSide) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
                if (in == null) return null;
                return BitmapFactory.decodeStream(in, null, opts);
            }
        } catch (Throwable ignored) {
            return null;
        }
    }
}
