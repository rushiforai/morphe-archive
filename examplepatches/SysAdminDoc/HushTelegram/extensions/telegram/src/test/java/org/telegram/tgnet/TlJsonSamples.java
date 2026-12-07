/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package org.telegram.tgnet;

import java.util.ArrayList;
import java.util.LinkedHashMap;

/** TL-shaped classes for View JSON's writer (#144): constructors, bytes, lists, a loop and fields it skips. */
public final class TlJsonSamples {
    private TlJsonSamples() {}

    public enum Kind { PHOTO, VIDEO }

    /** A base class with one field of its own, the way TLRPC.Message holds most of a message's. */
    public static class Base extends TLObject {
        public int id;
        public String message;
    }

    /** A constructor-carrying subclass that adds fields after the base's, and some the writer leaves out. */
    public static class TL_sample extends Base {
        public static final int constructor = 0x94345242;
        public static int counter = 7;
        public transient Object cached = new Object();
        public long zeta;
        public boolean alpha;
        public double ratio;
        public float scale;
        public byte[] bytes;
        public int[] numbers;
        public ArrayList<Object> items = new ArrayList<>();
        public LinkedHashMap<String, Object> extra;
        public Kind kind;
        public Object linked;
        public Object helper;
    }

    /** Fields that work as keys, which the writer hides unless asked, beside ones that only share a name. */
    public static class TL_keyed extends TLObject {
        public long id;
        public long access_hash;
        public byte[] file_reference;
        public byte[] key;
        public byte[] iv;
        public byte[] thumb_reference;
        public Object nothing_hidden;
        public TL_named named;
    }

    /** A JSON value's name, text that only shares a key field's name. */
    public static class TL_named extends TLObject {
        public String key;
        public byte[] file_reference;
    }

    /** A class whose static constructor field isn't an int, which the writer leaves out. */
    public static class TL_oddConstructor extends TLObject {
        public static final long constructor = 5L;
        public int value;
    }
}
