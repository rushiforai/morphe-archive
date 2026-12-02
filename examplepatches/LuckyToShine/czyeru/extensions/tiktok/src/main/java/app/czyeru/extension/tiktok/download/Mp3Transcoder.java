/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Stand-in for Hushfeed's Mp3Transcoder (b05529fe9), which encodes with the jump3r library.
 */
package app.czyeru.extension.tiktok.download;

import java.io.File;

/**
 * shortcut: czyeru ships no MP3 encoder (Hushfeed's needs the jump3r dependency), so MP3 is never
 * offered (SoundFormat.mp3() is false) and a sound save stays M4A. Add jump3r to bring it back.
 */
final class Mp3Transcoder {
    static final String EXTENSION = "mp3";
    static final String MIME_TYPE = "audio/mpeg";

    private Mp3Transcoder() {
    }

    static boolean isMp3(File source) {
        return false;
    }

    static boolean transcodeOrKeep(File source, File output) {
        return false;
    }
}
