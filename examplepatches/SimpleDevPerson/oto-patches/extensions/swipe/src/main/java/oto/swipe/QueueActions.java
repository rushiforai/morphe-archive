package oto.swipe;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

final class QueueActions {
    private static QueueActions instance;
    private final Field service;
    private final Method helper;
    private final Method append;
    private final Method openQueue;
    private final Method queue;

    private QueueActions(ClassLoader loader) throws ReflectiveOperationException {
        Class<?> commands = Class.forName("j\u07a8", false, loader);
        service = commands.getField("a\u0302");
        helper = service.getType().getMethod("a\u030e");
        append = helper.getReturnType().getMethod("a\u0300", int.class, List.class);
        openQueue = commands.getMethod("a\u030e", List.class, int.class, boolean.class, int.class);
        queue = commands.getMethod("a\u0304");
    }

    static boolean add(Object song) throws ReflectiveOperationException {
        if (instance == null) instance = new QueueActions(song.getClass().getClassLoader());
        return instance.appendSong(song);
    }

    private boolean appendSong(Object song) throws ReflectiveOperationException {
        Object owner = service.get(null);
        if (owner == null) return false;
        List<?> songs = Collections.singletonList(song);
        if (((List<?>) queue.invoke(null)).isEmpty()) openQueue.invoke(null, songs, 0, false, 8);
        else append.invoke(helper.invoke(owner), -1, songs);
        return true;
    }
}
