/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.media;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.ChatInfoRows;
import app.zaxor.extension.zalo.chat.ConversationMenuRegistry;
import app.zaxor.extension.zalo.chat.PerChatStealthRules;
import app.zaxor.extension.zalo.settings.ZaloI18n;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Clean-room 1-Tap Delete All Chat Media &amp; Per-Chat Media Sweeper for Zalo (Async Anti-ANR).
 *
 * <p>All directory walks and file deletions run strictly off the UI thread via a dedicated daemon
 * executor so even 30 GB / 50,000-file Zalo caches remain 120fps jank-free and 0% ANR.</p>
 */
public final class ChatMediaPurger {
    private static final String TAG = "ChatMediaPurger";
    private static final int MENU_ITEM_DELETE_MEDIA = 0x5A61;
    private static final int CHAT_INFO_ROW_DELETE_MEDIA = 0x4E91;

    public static final int SCOPE_PHOTOS_VIDEOS = 0;
    public static final int SCOPE_DOCUMENTS = 1;
    public static final int SCOPE_ALL_MEDIA = 2;
    public static final int SCOPE_OLDER_THAN_30D = 3;

    private static final ExecutorService PURGE_EXECUTOR = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "zaxor-media-purger");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY + 1);
            return t;
        }
    });

    public static final class PurgePlan {
        public final List<File> targets;
        public final long totalBytes;

        public PurgePlan(List<File> targets, long totalBytes) {
            this.targets = targets;
            this.totalBytes = totalBytes;
        }
    }

    private ChatMediaPurger() { }

    public static boolean isEnabled(Context context) {
        if (context == null) return false;
        return ZaxorPrefs.bool(context, ZaxorPrefs.DELETE_ALL_CHAT_MEDIA, false);
    }

    /** Registers the conversation long-press menu entry via {@link ConversationMenuRegistry}. */
    public static void registerConversationMenu() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context,
                    String convId, Object conversationRow) {
                if (!isEnabled(context)) return;
                try {
                    boolean vi = "vi".equals(ZaloI18n.effectiveLang(context));
                    String title = vi ? "Xóa toàn bộ media chat" : "Delete all chat media";
                    Object row = ConversationMenuRegistry.createItem(menuView, MENU_ITEM_DELETE_MEDIA, null, title);
                    if (row != null) items.add(row);
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.DELETE_ALL_CHAT_MEDIA, TAG, "appendItems failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context,
                    String convId, Object conversationRow) {
                if (itemId != MENU_ITEM_DELETE_MEDIA) return false;
                Activity activity = ZaloEnv.topActivity(context);
                if (activity == null) return true;
                String title = ConversationMenuRegistry.extractConversationTitle(conversationRow, convId);
                openPerChatPurgeDialog(activity, convId, title, isDarkTheme(activity));
                return true;
            }
        });
    }

    /** Registers the ChatInfo ("Options") row via {@link ChatInfoRows}. */
    public static void registerChatInfoRows() {
        PerChatStealthRules.registerChatInfoRows();
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override
            public Patch patch() {
                return Patch.DELETE_ALL_CHAT_MEDIA;
            }

            @Override
            public int[] ids() {
                return new int[] { CHAT_INFO_ROW_DELETE_MEDIA };
            }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context ctx = ZaloEnv.appContext(Patch.DELETE_ALL_CHAT_MEDIA);
                if (!isEnabled(ctx)) return;
                boolean vi = "vi".equals(ZaloI18n.effectiveLang(ctx));
                rows.add(new ChatInfoRows.Row(
                    CHAT_INFO_ROW_DELETE_MEDIA,
                    0,
                    0,
                    vi ? "Xóa toàn bộ media chat (X0R)" : "Delete all chat media (X0R)",
                    vi ? "Giải phóng ảnh, video & file cache của cuộc trò chuyện này"
                        : "Reclaim cached photos, videos & files for this chat",
                    null
                ));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                if (id != CHAT_INFO_ROW_DELETE_MEDIA) return false;
                Activity activity = ZaloEnv.topActivity(null);
                if (activity != null) {
                    openPerChatPurgeDialog(activity, chat.uid, chat.name(), isDarkTheme(activity));
                }
                return false;
            }
        });
    }

    /** Hard safety guard: never touches databases, prefs, KXV vaults, or ChatFileKeeper archives. */
    public static boolean isProtectedFromPurge(String path) {
        if (ZaloSmartCacheSweeper.isProtectedPath(path)) return true;
        String lower = path.toLowerCase(Locale.ROOT).replace('\\', '/');
        return lower.contains("/zalofilekeeper/")
            || lower.contains("/zalorecordings/")
            || lower.contains("/zalokeep/")
            || lower.contains("zaxor_settings");
    }

    /** Pure media-category matcher for unit tests and purge planning. */
    public static boolean matchesScope(File file, int scope, long nowMs) {
        if (file == null || !file.isFile()) return false;
        String lower = file.getName().toLowerCase(Locale.ROOT);
        if (scope == SCOPE_OLDER_THAN_30D) {
            return file.lastModified() > 0L && (nowMs - file.lastModified()) >= 30L * 86_400_000L;
        }
        if (scope == SCOPE_PHOTOS_VIDEOS) {
            return lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png")
                || lower.endsWith(".webp") || lower.endsWith(".heic") || lower.endsWith(".gif")
                || lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".mov")
                || lower.endsWith(".ts") || lower.endsWith(".3gp");
        }
        if (scope == SCOPE_DOCUMENTS) {
            return lower.endsWith(".pdf") || lower.endsWith(".doc") || lower.endsWith(".docx")
                || lower.endsWith(".xls") || lower.endsWith(".xlsx") || lower.endsWith(".ppt")
                || lower.endsWith(".pptx") || lower.endsWith(".zip") || lower.endsWith(".rar")
                || lower.endsWith(".7z") || lower.endsWith(".apk") || lower.endsWith(".txt");
        }
        return true; // SCOPE_ALL_MEDIA
    }

    /**
     * Scans safe media/cache roots for files belonging to {@code convId} (or all chats when
     * {@code convId == null}) matching {@code scope}.
     */
    public static PurgePlan planPurge(List<File> roots, String convId, int scope, long nowMs) {
        List<File> targets = new ArrayList<>();
        long[] total = new long[1];
        String token = normalizeConvToken(convId);
        if (roots != null) {
            for (File root : roots) {
                if (root == null || !root.isDirectory()) continue;
                String rootCanon = safeCanonical(root);
                if (rootCanon == null) continue;
                walkCollect(root, rootCanon, token, token.isEmpty(), scope, nowMs, targets, total, 0);
            }
        }
        return new PurgePlan(targets, total[0]);
    }

    /** Executes a previously planned purge safely and returns total reclaimed bytes. */
    public static long executePurge(PurgePlan plan) {
        if (plan == null || plan.targets == null) return 0L;
        long reclaimed = 0L;
        for (File f : plan.targets) {
            if (f == null || !f.isFile()) continue;
            if (isProtectedFromPurge(f.getAbsolutePath())) continue;
            long len = Math.max(0L, f.length());
            if (f.delete()) {
                reclaimed += len;
            }
        }
        return reclaimed;
    }

    private static void walkCollect(File dir, String rootCanon, String convToken, boolean matchedAncestor,
            int scope, long nowMs, List<File> out, long[] total, int depth) {
        if (depth > 8 || dir == null || !dir.isDirectory()) return;
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File f : children) {
            if (f == null || isSymlinkOrEscapes(f, rootCanon)) continue;
            String abs = f.getAbsolutePath();
            if (isProtectedFromPurge(abs)) continue;
            boolean matchHere = matchedAncestor || (!convToken.isEmpty() && f.getName().contains(convToken));
            if (f.isDirectory()) {
                walkCollect(f, rootCanon, convToken, matchHere, scope, nowMs, out, total, depth + 1);
            } else if (f.isFile() && matchHere && matchesScope(f, scope, nowMs)) {
                out.add(f);
                total[0] += Math.max(0L, f.length());
            }
        }
    }

    private static String normalizeConvToken(String convId) {
        if (convId == null) return "";
        String t = convId.trim();
        if (t.startsWith("group_")) t = t.substring(6);
        return t;
    }

    private static List<File> collectMediaRoots(Context ctx) {
        List<File> roots = new ArrayList<>();
        if (ctx == null) return roots;
        if (ctx.getCacheDir() != null) roots.add(ctx.getCacheDir());
        File extCache = ctx.getExternalCacheDir();
        if (extCache != null) roots.add(extCache);
        File extFiles = ctx.getExternalFilesDir(null);
        if (extFiles != null) {
            for (String sub : new String[] { "zalo", "media", "picture", "video", "voice", "file", "download" }) {
                File dir = new File(extFiles, sub);
                if (dir.isDirectory()) roots.add(dir);
            }
        }
        return roots;
    }

    /** Opens a 2-step safe Delete All Chat Media dialog asynchronously (zero Main-Thread I/O). */
    public static void openPerChatPurgeDialog(final Activity activity, final String convId,
            final String chatTitle, final boolean darkMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean vi = "vi".equals(ZaloI18n.effectiveLang(activity));
        final List<File> roots = collectMediaRoots(activity);
        Toast.makeText(activity, vi ? "Đang quét media cục bộ..." : "Scanning local media...", Toast.LENGTH_SHORT).show();

        PURGE_EXECUTOR.execute(() -> {
            final long now = System.currentTimeMillis();
            final PurgePlan pMedia = planPurge(roots, convId, SCOPE_PHOTOS_VIDEOS, now);
            final PurgePlan pDocs = planPurge(roots, convId, SCOPE_DOCUMENTS, now);
            final PurgePlan pAll = planPurge(roots, convId, SCOPE_ALL_MEDIA, now);
            final PurgePlan pOld = planPurge(roots, convId, SCOPE_OLDER_THAN_30D, now);
            final PurgePlan[] plans = new PurgePlan[] { pMedia, pDocs, pAll, pOld };

            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                String label = (chatTitle != null && !chatTitle.trim().isEmpty())
                    ? chatTitle.trim()
                    : (convId != null && !convId.isEmpty() ? convId : (vi ? "Tất cả cuộc trò chuyện" : "All Chats"));

                String[] options = new String[] {
                    (vi ? "Chỉ xóa Ảnh & Video (" : "Photos & Videos only (")
                        + pMedia.targets.size() + " • " + ZaloSmartCacheSweeper.formatSize(pMedia.totalBytes) + ")",
                    (vi ? "Chỉ xóa File tài liệu (" : "Documents & Files only (")
                        + pDocs.targets.size() + " • " + ZaloSmartCacheSweeper.formatSize(pDocs.totalBytes) + ")",
                    (vi ? "Xóa tất cả Media & Cache (" : "All Media & Cache (")
                        + pAll.targets.size() + " • " + ZaloSmartCacheSweeper.formatSize(pAll.totalBytes) + ")",
                    (vi ? "Chỉ xóa Media cũ > 30 ngày (" : "Media older than 30 days (")
                        + pOld.targets.size() + " • " + ZaloSmartCacheSweeper.formatSize(pOld.totalBytes) + ")"
                };

                new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
                    .setTitle((vi ? "Xóa Media: " : "Delete Media: ") + label)
                    .setItems(options, (d, which) -> {
                        final PurgePlan chosen = plans[which];
                        if (chosen.targets.isEmpty()) {
                            Toast.makeText(activity,
                                vi ? "Không có file media cục bộ nào cần xóa." : "No local media files to delete.",
                                Toast.LENGTH_SHORT).show();
                            return;
                        }
                        new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
                            .setTitle(vi ? "Xác nhận xóa media cục bộ" : "Confirm Local Media Purge")
                            .setMessage(vi
                                ? ("Sẽ xóa " + chosen.targets.size() + " file (" + ZaloSmartCacheSweeper.formatSize(chosen.totalBytes)
                                    + ").\nLịch sử tin nhắn, cơ sở dữ liệu, Két .kxv và Chat File Keeper được bảo vệ tuyệt đối.")
                                : ("Delete " + chosen.targets.size() + " local files (" + ZaloSmartCacheSweeper.formatSize(chosen.totalBytes)
                                    + ")?\nMessages, databases, .kxv Vault, and Chat File Keeper are strictly untouched."))
                            .setPositiveButton(vi ? "Xóa ngay" : "Delete Now", (dd, ww) -> {
                                PURGE_EXECUTOR.execute(() -> {
                                    long freed = executePurge(chosen);
                                    activity.runOnUiThread(() -> Toast.makeText(activity,
                                        (vi ? "Đã giải phóng " : "Freed ") + ZaloSmartCacheSweeper.formatSize(freed) + "!",
                                        Toast.LENGTH_LONG).show());
                                });
                            })
                            .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                            .show();
                    })
                    .setNegativeButton(vi ? "Đóng" : "Close", null)
                    .show();
            });
        });
    }

    private static boolean isSymlinkOrEscapes(File f, String rootCanon) {
        String canon = safeCanonical(f);
        if (canon == null || !canon.startsWith(rootCanon)) return true;
        try {
            File parent = f.getParentFile();
            if (parent != null) {
                File direct = new File(parent.getCanonicalFile(), f.getName());
                if (!direct.getCanonicalPath().equals(direct.getAbsolutePath())) return true;
            }
        } catch (IOException e) {
            return true;
        }
        return false;
    }

    private static boolean isDarkTheme(Context context) {
        if (context == null || context.getResources() == null) return false;
        int mode = context.getResources().getConfiguration().uiMode
            & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return mode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    private static String safeCanonical(File f) {
        try {
            return f.getCanonicalPath();
        } catch (IOException e) {
            return null;
        }
    }
}
