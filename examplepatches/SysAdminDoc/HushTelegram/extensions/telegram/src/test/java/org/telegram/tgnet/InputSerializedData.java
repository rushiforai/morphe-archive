/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package org.telegram.tgnet;

/** The bytes of one stored message, which here just hold the message they'd be read into. */
public class InputSerializedData {
    public TLRPC.Message message;

    public int readInt32(boolean exception) { return 0; }

    public void reuse() { }
}
