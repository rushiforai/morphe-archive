/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package org.telegram.messenger;

/** Test stand-in for one of Telegram's threads, which runs what it's handed right away. */
public class DispatchQueue {
    public boolean postRunnable(Runnable task) {
        task.run();
        return true;
    }
}
