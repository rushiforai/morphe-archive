package org.telegram.tgnet;

/**
 * Compile-time-only minimal shape of org.telegram.tgnet.TLRPC
 * verified in Telegram Android 13.4.6 (build 74211).
 */
public final class TLRPC {
    public static class TL_error extends TLObject {
        public int code;
        public String text;
    }

    public static class UserStatus extends TLObject {
        public int expires;
    }

    public static class User extends TLObject {
        public boolean self;
        public boolean bot;
        public UserStatus status;
    }
}
