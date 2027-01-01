/*
 * [INPUT]: PlaylistVideoView、Canvas 字幕層、語言選單與設定頁容器
 * [OUTPUT]: 播放、主字幕繪製、選單與設定頁靜態回呼
 * [POS]: 分派設定頁與全螢幕播放事件
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import android.content.Context;
import android.content.ContextWrapper;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;

/**
 * Static entry points called from injected smali hooks in Netflix.
 * Guards against browse/trailer preview cards reusing PlaylistVideoView by accepting only
 * instances hosted inside Netflix's fullscreen PlayerActivity (including subclasses such as oAU).
 */
@SuppressWarnings("unused")
public final class DualSubsRuntime {
    static final String PLAYER_ACTIVITY_CLASS = "com.netflix.mediaclient.ui.player.PlayerActivity";
    private static final int MAX_CONTEXT_UNWRAP_DEPTH = 12;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final DualSubsOverlayController CONTROLLER = new DualSubsOverlayController();

    private DualSubsRuntime() {}

    public static void onSessionAttached(final Object playlistVideoView, final Object session) {
        if (!(playlistVideoView instanceof FrameLayout)) {
            return;
        }
        final FrameLayout host = (FrameLayout) playlistVideoView;
        if (!isFullscreenPlayerView(host)) {
            return;
        }
        runOnMain(new Runnable() {
            @Override
            public void run() {
                try {
                    CONTROLLER.attach(host, session);
                } catch (Throwable t) {
                    DualSubsLog.w("onSessionAttached failed", t);
                }
            }
        });
    }

    public static void onViewReleased(final Object playlistVideoView) {
        if (!(playlistVideoView instanceof View) || !isFullscreenPlayerView((View) playlistVideoView)) {
            return;
        }
        runOnMain(new Runnable() {
            @Override
            public void run() {
                try {
                    CONTROLLER.releaseIfHost(playlistVideoView);
                } catch (Throwable t) {
                    DualSubsLog.w("onViewReleased failed", t);
                }
            }
        });
    }

    public static void preparePrimarySubtitleDraw(View output) {
        CONTROLLER.preparePrimary(output);
    }

    public static void onAppSettings(View content) {
        try {
            DualSubsSettingsEntry.attach(content, CONTROLLER::refreshDefaults);
        } catch (Throwable t) {
            DualSubsLog.w("onAppSettings failed", t);
        }
    }

    public static void onLanguageDialog(Window window) {
        try {
            CONTROLLER.attachLanguageMenu(window);
        } catch (Throwable t) {
            DualSubsLog.w("onLanguageDialog failed", t);
        }
    }

    static boolean isFullscreenPlayerView(View view) {
        return playerContext(view) != null;
    }

    static Context playerContext(View view) {
        Context ctx = view == null ? null : view.getContext();
        int depth = 0;
        while (ctx != null && depth++ < MAX_CONTEXT_UNWRAP_DEPTH) {
            if (isPlayerActivityClass(ctx.getClass())) {
                return ctx;
            }
            if (ctx instanceof ContextWrapper) {
                Context base = ((ContextWrapper) ctx).getBaseContext();
                if (base == ctx) {
                    break;
                }
                ctx = base;
            } else {
                break;
            }
        }
        return null;
    }

    static boolean isPlayerActivityClass(Class<?> cls) {
        Class<?> cur = cls;
        int depth = 0;
        while (cur != null && depth++ < 16) {
            if (PLAYER_ACTIVITY_CLASS.equals(cur.getName())) {
                return true;
            }
            cur = cur.getSuperclass();
        }
        return false;
    }

    private static void runOnMain(Runnable task) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            MAIN_HANDLER.post(task);
        }
    }
}
