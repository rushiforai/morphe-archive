/*
 * [INPUT]: DualSubsConfig 的 Playgraph 符號與 Netflix 播放工作階段
 * [OUTPUT]: 當前視窗的 manifest、選軌與獨立的 hydration 選項
 * [POS]: NetflixBridge 的 Playgraph 讀取路徑
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import java.lang.reflect.Method;
import java.util.List;

import static io.github.nekoouo.extension.netflix.dualsubs.ReflectionHelper.readObjectField;

final class PlaygraphBridge {
    private PlaygraphBridge() {}

    static boolean supports(Object session) {
        return session != null && session.getClass().getName().equals(DualSubsConfig.graphSessionClass());
    }

    private static Object call(Object target, String method) throws ReflectiveOperationException {
        if (target == null) {
            return null;
        }
        // Playback mode includes default interface methods, inherited by concrete modes.
        Method getter = target.getClass().getMethod(method);
        getter.setAccessible(true);
        return getter.invoke(target);
    }

    static Object player(Object session) {
        return readObjectField(session, DualSubsConfig.graphPlayer());
    }

    static long currentMovieId(Object session) throws ReflectiveOperationException {
        Object current = call(player(session), DualSubsConfig.graphCurrent());
        Object manifest = readObjectField(current, DualSubsConfig.graphManifest());
        Long id = (Long) call(manifest, DualSubsConfig.manifestMovieId());
        return id == null ? -1L : id;
    }

    private static boolean matches(Object window, long id) throws ReflectiveOperationException {
        Object manifest = readObjectField(window, DualSubsConfig.graphManifest());
        return Long.valueOf(id).equals(call(manifest, DualSubsConfig.manifestMovieId()));
    }

    private static Object window(Object session, long id) throws ReflectiveOperationException {
        Object player = player(session);
        Object current = call(player, DualSubsConfig.graphCurrent());
        if (matches(current, id)) {
            return current;
        }
        Object windows = call(player, DualSubsConfig.graphWindows());
        if (windows instanceof List) {
            for (Object item : (List<?>) windows) {
                if (matches(item, id)) {
                    return item;
                }
            }
        }
        return null;
    }

    static Object manifest(Object session, long id) throws ReflectiveOperationException {
        return readObjectField(window(session, id), DualSubsConfig.graphManifest());
    }

    static Object cache(Object session) {
        Object store = readObjectField(session, DualSubsConfig.graphStore());
        return readObjectField(store, DualSubsConfig.graphCache());
    }

    static Object selection(Object session, long id) throws ReflectiveOperationException {
        return readObjectField(window(session, id), DualSubsConfig.graphSelection());
    }

    static Object options(Object session) throws ReflectiveOperationException {
        Object args = readObjectField(session, DualSubsConfig.graphArgs());
        Object mode = readObjectField(args, DualSubsConfig.graphMode());
        Object kind = call(mode, DualSubsConfig.graphPlaybackKind());
        Object store = readObjectField(session, DualSubsConfig.graphStore());
        Object reporter = readObjectField(store, DualSubsConfig.graphReporter());
        Class<?> type = Class.forName(DualSubsConfig.manifestOptionsClass(), false, session.getClass().getClassLoader());
        // Mirror the 9.96.1 session factory and per-playable XID. Each request owns its map.
        Class<?> language = args.getClass().getDeclaredField(DualSubsConfig.graphLanguage()).getType();
        Class<?> canvas = mode.getClass().getMethod(DualSubsConfig.graphCanvas()).getReturnType();
        return type.getConstructor(boolean.class, boolean.class, String.class, language, String.class,
                boolean.class, boolean.class, String.class, boolean.class, String.class, canvas, String.class)
                .newInstance(
                        call(mode, DualSubsConfig.graphPreferClear()),
                        call(mode, DualSubsConfig.graphSupportsLanguages()),
                        readObjectField(args, DualSubsConfig.graphPin()),
                        readObjectField(args, DualSubsConfig.graphLanguage()),
                        call(session, DualSubsConfig.graphPlaybackId()),
                        "live".equals(readObjectField(kind, DualSubsConfig.graphKind())),
                        false, null, readObjectField(args, DualSubsConfig.graphVertical()), null,
                        call(mode, DualSubsConfig.graphCanvas()),
                        readObjectField(reporter, DualSubsConfig.graphParentId()));
    }
}
