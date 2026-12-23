/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * One request of Telegram's own, made by name, sent and waited for. It goes out with the flag that
 * has it fail on a server error, so a flood wait comes back here at once. Without it Telegram waits
 * the time out by itself and sends the request again. Never called on the main thread.
 */
final class ServerCall {
    static final String TLRPC = "org.telegram.tgnet.TLRPC$";
    /** Telegram's own flag for a request that fails on a server error instead of being sent again. */
    static final int FAIL_ON_ERROR = 2;
    private static final int FLOOD = 420;

    /** How long an answer may take. A test shortens it. */
    static volatile long answerMs = 30_000L;

    /** The server's no, with its own number and word for it. */
    static final class Refused extends Exception {
        final int code;

        Refused(int code, String word) {
            super(code + " " + word);
            this.code = code;
        }

        /** Whether the server asked for a pause, as against turning the request down. */
        boolean asksToWait() {
            return code == FLOOD || String.valueOf(getMessage()).contains("FLOOD_WAIT");
        }
    }

    /** No answer in time. The request was called off. */
    static final class Silent extends Exception {
        Silent() {
            super("no answer");
        }
    }

    private final Object connections;
    private final ClassLoader loader;

    /** [connections] is the account's connection manager. */
    ServerCall(Object connections) {
        this.connections = connections;
        loader = connections.getClass().getClassLoader();
    }

    Class<?> type(String name) throws ClassNotFoundException {
        return Class.forName(name, true, loader);
    }

    /** A new, empty request or piece of one. */
    Object make(String name) throws Exception {
        return type(TLRPC + name).getConstructor().newInstance();
    }

    /** Sends [request] and hands back the server's answer. */
    Object send(Object request) throws Exception {
        Object[] answer = new Object[2];
        CountDownLatch done = new CountDownLatch(1);
        Class<?> delegate = type("org.telegram.tgnet.RequestDelegate");
        Object heard = Proxy.newProxyInstance(delegate.getClassLoader(), new Class<?>[]{delegate}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals": return proxy == args[0];
                    case "hashCode": return System.identityHashCode(proxy);
                    default: return "HushTelegram request";
                }
            }
            if (args != null && args.length > 1) {
                answer[0] = args[0];
                answer[1] = args[1];
            }
            done.countDown();
            return null;
        });
        Object token = connections.getClass().getMethod("sendRequest", type("org.telegram.tgnet.TLObject"), delegate, int.class)
                .invoke(connections, request, heard, FAIL_ON_ERROR);
        if (!done.await(answerMs, TimeUnit.MILLISECONDS)) {
            // Called off, so it can't go out later, after the screen has said it stopped.
            Method cancel = connections.getClass().getMethod("cancelRequest", int.class, boolean.class);
            cancel.invoke(connections, token, true);
            throw new Silent();
        }
        Object error = answer[1];
        if (error != null) {
            throw new Refused(error.getClass().getField("code").getInt(error), String.valueOf(error.getClass().getField("text").get(error)));
        }
        if (answer[0] == null) throw new Silent();
        return answer[0];
    }

    static Object get(Object of, String field) throws Exception {
        return HostNames.field(of.getClass(), field).get(of);
    }

    static int number(Object of, String field) throws Exception {
        return HostNames.field(of.getClass(), field).getInt(of);
    }

    static long big(Object of, String field) throws Exception {
        return HostNames.field(of.getClass(), field).getLong(of);
    }

    static void set(Object of, String field, Object value) throws Exception {
        HostNames.field(of.getClass(), field).set(of, value);
    }

    /** A peer the way Telegram counts it: a person's own number, or a group's or channel's below zero. 0 for none. */
    static long peer(Object peer) throws Exception {
        if (peer == null) return 0;
        long user = big(peer, "user_id");
        if (user != 0) return user;
        long channel = big(peer, "channel_id");
        return channel != 0 ? -channel : -big(peer, "chat_id");
    }
}
