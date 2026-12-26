package app.noam.extension.bump;

import android.content.Context;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.function.Consumer;

/**
 * Calls Bump's own suspend functions from here. Each call gets a {@link Suspend} continuation whose completion
 * is a proxy of Bump's renamed Continuation interface. Its coroutine context is a new Job and nothing else, so the
 * function runs on whatever dispatcher it picks for itself; Bump's image loader doesn't start without a Job. The repositories it calls into are kept as Bump
 * makes them.
 */
public final class Bridge {
    /** Bump's sticker core (gets a sticker's images by its content uid). */
    static volatile Object stickers;
    /** Bump's super-send repository (marks friends' stickers as received). */
    static volatile Object superSends;
    /** Bump's picture maker (turns a friend's profile picture, still or moving, into a still one). */
    static volatile Object pictures;

    private Bridge() {
    }

    /** The patch puts Bump's renamed kotlin.coroutines.Continuation here. */
    static String continuationInterface() {
        return "";
    }

    /** The patch puts Bump's own maker of a Job here. */
    private static Object job() {
        return null;
    }

    /** Bump's renamed CoroutineSingletons, whose COROUTINE_SUSPENDED a suspend function returns while it waits. */
    static String suspendedMarker() {
        return "";
    }

    /** The sticker core's getSticker(contentUid, continuation). */
    static String stickerLookup() {
        return "";
    }

    /** The class with Bump's static stickerUid -> contentUid conversion. */
    static String stickerContentClass() {
        return "";
    }

    /** And its method. */
    static String stickerContentMethod() {
        return "";
    }

    /** Looks a sticker up by the uid a friend's event carries; done gets Bump's GetStickerOutput(variant=...). */
    static void sticker(Object stickerUid, Consumer<Object> done) {
        Object core = stickers;
        if (core == null || stickerUid == null) {
            done.accept(core == null ? "no sticker core yet" : "no sticker uid");
            return;
        }
        try {
            Class<?> type = Class.forName(stickerContentClass(), true, Bridge.class.getClassLoader());
            for (Method method : type.getDeclaredMethods()) {
                if (method.getName().equals(stickerContentMethod()) && method.getParameterTypes().length == 1
                        && method.getParameterTypes()[0].isInstance(stickerUid)) {
                    method.setAccessible(true);
                    call(core, stickerLookup(), method.invoke(null, stickerUid), done);
                    return;
                }
            }
            throw new NoSuchMethodException(stickerContentClass() + "." + stickerContentMethod());
        } catch (Throwable error) {
            done.accept(error);
        }
    }

    /**
     * Loads an image the way Bump does for its own screens: by a sticker's uid, or by what still() gives. done gets
     * Bump's result, good or bad. Not for the main thread.
     */
    static void image(Context context, Object data, int size, Consumer<Object> done) {
        Object result;
        try {
            result = load(context, data, size, new Suspend(completion(done)));
        } catch (Throwable error) {
            result = error;
        }
        if (!suspended(result)) done.accept(result);
    }

    /** The patch puts loader.execute(ImageRequest(context, data, size), continuation) here. */
    private static Object load(Context context, Object data, int size, Object continuation) {
        return null;
    }

    /** The image in a good result, or null. The patch fills this in. */
    static Object imageOf(Object result) {
        return null;
    }

    /** The formats and addresses inside GetStickerOutput(variant=...), or null. The patch fills this in. */
    static Object variant(Object output) {
        return null;
    }

    /** What to load for the still picture of an animated sticker, or null. The patch fills this in. */
    static Object still(Object variant) {
        return null;
    }

    /** The super-send repository's markAsRead(events, continuation). */
    static String markAsRead() {
        return "";
    }

    public static void stickers(Object repository) {
        stickers = repository;
    }

    public static void superSends(Object repository) {
        superSends = repository;
    }

    public static void pictures(Object maker) {
        pictures = maker;
    }

    /** A friend's profile picture the way Bump draws it standing still; done gets its image. Not for the main thread. */
    static void picture(long user, long avatar, Consumer<Object> done) {
        Object maker = pictures;
        if (maker == null) {
            done.accept("no picture maker yet");
            return;
        }
        try {
            Object result = stillPicture(maker, user, avatar, new Suspend(completion(done)));
            if (!suspended(result)) done.accept(result);
        } catch (Throwable error) {
            done.accept(error);
        }
    }

    /** Sends one sticker of an open send session; done gets whether the core took it, on whichever thread it lands. */
    static void sendSticker(Object repository, long session, Consumer<Boolean> done) {
        // Unit or a failure, and in Bump's own box, Either(value=...), when the answer came later.
        Consumer<Object> answer = result -> {
            String text = String.valueOf(result);
            done.accept(text.equals("kotlin.Unit") || text.equals("Either(value=kotlin.Unit)"));
        };
        Object result;
        try {
            result = send(repository, session, new Suspend(completion(answer)));
        } catch (Throwable error) {
            result = error;
        }
        if (!suspended(result)) answer.accept(result);
    }

    /** The patch puts repository.send(session, continuation) here. */
    private static Object send(Object repository, long session, Object continuation) {
        return null;
    }

    /** The patch replaces this with maker.still(User(user, Avatar(avatar)), typeOf(avatar), continuation). */
    private static Object stillPicture(Object maker, long user, long avatar, Object continuation) {
        return null;
    }

    /** Runs target.name(argument, continuation); done gets the result, on whichever thread it lands. */
    static void call(Object target, String name, Object argument, Consumer<Object> done) {
        try {
            Method method = null;
            for (Class<?> type = target.getClass(); type != null && method == null; type = type.getSuperclass()) {
                for (Method candidate : type.getDeclaredMethods()) {
                    Class<?>[] parameters = candidate.getParameterTypes();
                    if (candidate.getName().equals(name) && parameters.length == 2 && parameters[0].isInstance(argument)) {
                        method = candidate;
                        break;
                    }
                }
            }
            if (method == null) throw new NoSuchMethodException(target.getClass().getName() + "." + name);
            method.setAccessible(true);
            Object result = method.invoke(target, argument, new Suspend(completion(done)));
            if (!suspended(result)) done.accept(result);
        } catch (InvocationTargetException error) {
            done.accept(error.getCause());
        } catch (Throwable error) {
            done.accept(error);
        }
    }

    private static boolean suspended(Object result) {
        return result != null && result.getClass().getName().equals(suspendedMarker());
    }

    private static Object completion(Consumer<Object> done) throws Exception {
        ClassLoader loader = Bridge.class.getClassLoader();
        Class<?> continuation = Class.forName(continuationInterface(), true, loader);
        Object context = job();
        return Proxy.newProxyInstance(loader, new Class<?>[] {continuation}, (proxy, method, arguments) -> {
            switch (method.getName()) {
                case "getContext":
                    return context;
                case "resumeWith":
                    done.accept(arguments[0]);
                    return null;
                case "toString":
                    return "NoamBridge";
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == arguments[0];
                default:
                    return null;
            }
        });
    }
}
