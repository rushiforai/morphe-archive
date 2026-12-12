package app.morphe.extension.syncforreddit.ui.feedback.record;

import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;

import androidx.annotation.Nullable;

import java.io.File;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import app.morphe.extension.shared.Logger;

/**
 * The screen recording, kept as a run of short pieces of which only the newest are kept.
 *
 * <p><b>Why pieces.</b> A video is only worth sending while it fits what GitHub accepts, 10 MB,
 * which is under a minute on a phone — and an intermittent problem can take far longer than
 * that to turn up. So the recorder writes a piece at a time and moves on to the next as each one
 * fills, the oldest are deleted as new ones begin, and whatever the recording ran for, what is
 * left is the last minute or so before it stopped. Android hands a recorder its next file
 * itself ({@code MediaRecorder.setNextOutputFile}, from Android 8), so no frame is lost between
 * one piece and the next.
 *
 * <p><b>Joined once it stops</b>, into the one video a report carries, off the drawing thread.
 * A piece that will not open — the one being written when the app was taken down, which never
 * had its index written — is left out rather than failing the rest.
 */
final class ScreenPieces {
    /** One piece's size. Five of them are the whole of what is kept. */
    static final long PIECE_BYTES = RecordingService.MOST_VIDEO_BYTES / 5;

    /** How many pieces are kept, including the one being written. */
    static final int KEPT = 5;

    private static final String PREFIX = "screen-";

    private static final String SUFFIX = ".mp4";

    private ScreenPieces() {}

    /** @return The file the given piece is written into. */
    static File piece(File folder, int number) {
        return new File(folder, String.format(Locale.US, "%s%04d%s", PREFIX, number, SUFFIX));
    }

    /** @return Every piece there is, oldest first. */
    static List<File> all(File folder) {
        File[] found = folder.listFiles((dir, name) ->
                name.startsWith(PREFIX) && name.endsWith(SUFFIX)
                        && name.length() == PREFIX.length() + 4 + SUFFIX.length());
        List<File> pieces = new ArrayList<>();
        if (found != null) {
            Arrays.sort(found);
            pieces.addAll(Arrays.asList(found));
        }
        return pieces;
    }

    /**
     * Deletes the oldest pieces, keeping {@link #KEPT}. Called as a new piece begins, which is
     * also when the one before it has been finished.
     */
    static void keepNewest(File folder) {
        List<File> pieces = all(folder);
        for (int i = 0; i < pieces.size() - KEPT; i++) {
            File old = pieces.get(i);
            if (old.delete()) {
                Logger.printDebug(() -> "record: let go of " + old.getName());
                Recording.videoRolling();
            }
        }
    }

    /**
     * Joins the pieces into one video and deletes them.
     *
     * @return How long the video is, in microseconds, or -1 where there is none.
     */
    static long join(File folder, File into) {
        List<File> pieces = all(folder);
        if (pieces.isEmpty()) {
            return -1;
        }
        long length = -1;
        MediaMuxer muxer = null;
        int track = -1;
        // Where the next piece's frames begin, and the gap a frame takes, so the pieces follow
        // one another rather than all starting at nought.
        long base = 0;
        long frame = 1_000_000L / 30;
        ByteBuffer buffer = ByteBuffer.allocate(2 * 1024 * 1024);
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        try {
            for (File piece : pieces) {
                MediaExtractor reading = new MediaExtractor();
                try {
                    reading.setDataSource(piece.getPath());
                    int video = videoTrack(reading);
                    if (video < 0) {
                        continue;
                    }
                    reading.selectTrack(video);
                    MediaFormat format = reading.getTrackFormat(video);
                    if (muxer == null) {
                        into.delete();
                        muxer = new MediaMuxer(into.getPath(),
                                MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
                        track = muxer.addTrack(format);
                        muxer.start();
                    }
                    long first = -1;
                    long last = -1;
                    boolean started = false;
                    while (true) {
                        int size = reading.readSampleData(buffer, 0);
                        if (size < 0) {
                            break;
                        }
                        boolean sync = (reading.getSampleFlags()
                                & MediaExtractor.SAMPLE_FLAG_SYNC) != 0;
                        // A piece can only be followed into from a frame that stands alone.
                        if (!started && !sync) {
                            reading.advance();
                            continue;
                        }
                        started = true;
                        long time = reading.getSampleTime();
                        if (first < 0) {
                            first = time;
                        }
                        info.offset = 0;
                        info.size = size;
                        info.presentationTimeUs = base + (time - first);
                        info.flags = sync ? MediaCodec.BUFFER_FLAG_KEY_FRAME : 0;
                        muxer.writeSampleData(track, buffer, info);
                        if (last >= 0 && time > last) {
                            frame = time - last;
                        }
                        last = time;
                        reading.advance();
                    }
                    if (first >= 0) {
                        base += (last - first) + frame;
                        length = base;
                    }
                } catch (Throwable ex) {
                    Logger.printInfo(() -> "record: left out " + piece.getName() + ": " + ex);
                } finally {
                    reading.release();
                }
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "record: could not join the video: " + ex);
            length = -1;
        } finally {
            if (muxer != null) {
                try {
                    muxer.stop();
                } catch (Throwable ex) {
                    // Nothing was written, which stopping says by throwing.
                    length = -1;
                }
                muxer.release();
            }
        }
        if (length < 0) {
            into.delete();
        }
        for (File piece : pieces) {
            piece.delete();
        }
        return length;
    }

    private static int videoTrack(MediaExtractor reading) {
        for (int i = 0; i < reading.getTrackCount(); i++) {
            String type = reading.getTrackFormat(i).getString(MediaFormat.KEY_MIME);
            if (type != null && type.startsWith("video/")) {
                return i;
            }
        }
        return -1;
    }

    /** @return How long a single file's video is, in microseconds, or -1. */
    static long lengthOf(@Nullable File video) {
        if (video == null || !video.isFile()) {
            return -1;
        }
        MediaExtractor reading = new MediaExtractor();
        try {
            reading.setDataSource(video.getPath());
            int track = videoTrack(reading);
            if (track < 0) {
                return -1;
            }
            MediaFormat format = reading.getTrackFormat(track);
            return format.containsKey(MediaFormat.KEY_DURATION)
                    ? format.getLong(MediaFormat.KEY_DURATION) : -1;
        } catch (Throwable ex) {
            return -1;
        } finally {
            reading.release();
        }
    }
}
