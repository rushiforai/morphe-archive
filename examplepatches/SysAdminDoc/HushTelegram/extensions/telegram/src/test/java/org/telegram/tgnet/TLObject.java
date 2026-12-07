/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package org.telegram.tgnet;

/** Test stand-in for the base of every TL class, with the bookkeeping fields Telegram's own carries. */
public class TLObject {
    public int networkType;
    public boolean disableFree = false;
}
