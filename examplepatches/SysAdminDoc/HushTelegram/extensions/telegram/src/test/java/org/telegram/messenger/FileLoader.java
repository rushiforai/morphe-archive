/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package org.telegram.messenger;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

/** Test stand-in for where Telegram keeps its files, by its own folder numbers. None until a test says so. */
public class FileLoader {
    public static final Map<Integer, File> FOLDERS = new LinkedHashMap<>();

    public static File getDirectory(int type) {
        return FOLDERS.get(type);
    }
}
