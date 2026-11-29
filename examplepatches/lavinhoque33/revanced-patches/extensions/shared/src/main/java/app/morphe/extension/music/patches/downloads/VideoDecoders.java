/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-28.
 */
package app.morphe.extension.music.patches.downloads;

/**
 * What this device can decode, as the choice of a video copy needs it. An interface so that the choice
 * ({@link VideoCopyLogic}) holds no Android code; {@link VideoDecoderProbe} answers it from the platform's codec
 * list. An answer may be slow the first time, so callers ask off the main thread.
 */
@FunctionalInterface
interface VideoDecoders {
    /** How well a device decodes one stream, from nothing to a decoder with its own chip. */
    enum Support {
        /** Decoders are listed for the codec, none of them takes this size and frame rate. */
        NONE,
        /** The capability could not be read (an old Android version, an error): only AVC is assumed. */
        UNKNOWN,
        /** Only a decoder that runs on the CPU takes it. */
        SOFTWARE,
        /** A hardware decoder takes it. */
        HARDWARE
    }

    /** The support for a stream of {@code codec}, coded at the size and frame rate. Never throws. */
    Support support(VideoFormats.Codec codec, int width, int height, int fps);
}
