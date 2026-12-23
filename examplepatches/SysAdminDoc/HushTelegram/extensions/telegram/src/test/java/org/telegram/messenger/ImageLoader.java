/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package org.telegram.messenger;

import java.util.ArrayList;
import java.util.List;

/** Test stand-in that notes which places were asked to load again. */
public class ImageLoader {
    private static final ImageLoader ONE = new ImageLoader();
    public static final List<ImageReceiver> LOADED = new ArrayList<>();

    public static ImageLoader getInstance() {
        return ONE;
    }

    public void loadImageForImageReceiver(ImageReceiver receiver, List<Runnable> later) {
        LOADED.add(receiver);
    }
}
