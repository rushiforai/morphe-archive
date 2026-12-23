package app.tikkamasalla.stremio.creditstext;

import app.tikkamasalla.stremio.oneahead.OneAheadStores;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.zip.CRC32;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;

/**
 * The text-scan result beside the audio detector result: one file per video id in the same
 * store dir (subdir {@code text}), bound to the measured file identity. A finished-empty text
 * result IS stored (found=false, start NaN), so a later run for the same file sees it and
 * never reruns. Corrupt or old-version files are a miss, never a crash. No URL is ever
 * written: keys are video id + file identity only.
 */
public final class CreditsTextStore {
    /** Bump when the stored shape changes in a way old readers must not reuse. */
    public static final int TEXT_VERSION = 1;
    /**
     * The credits-over-story guard's version: a stored result carries it only when the guard
     * decided it. Results without it (stored before the guard, or no picture statistics) are
     * never skipped automatically: they show the button only.
     */
    public static final int GUARD_VERSION = 1;

    private CreditsTextStore() {
    }

    /** One stored text result (found or finished-empty marker). */
    public static final class TextResult {
        public final String videoId;
        public final long fileSize, headHash;
        public final int textVersion;
        public final boolean found;
        public final double startSec;
        /** The rule that fired ("T3"/"R6"), "none" when empty. */
        public final String rule;
        public final int frames;
        public final long bytes;
        public final long decodeMs, detMs, recMs;
        public final long peakNativeMB;
        /** Next-episode preview card from the same scan (false when none). */
        public final boolean previewFound;
        public final double previewStartSec;
        /** The card rule that fired, "none" when no preview. */
        public final String previewRule;
        /** Card line (first 24 chars) for the log line. */
        public final String previewText;
        /** Guard version that decided this result, 0 = none (see {@link #GUARD_VERSION}). */
        public final int guardVersion;
        /** The guard allows an automatic skip (a dark/still roll was found) and the scan was not mark-only. */
        public final boolean auto;
        /** The raw text start before the guard moved it, NaN when none; the roll start and the credits end likewise. */
        public final double overlayStartSec, rollStartSec, endSec;
        /**
         * The second credits span after a mid-credits story run (the guard's
         * middle-run cut): false/NaN when there is none. Stored as an appended tail
         * (never version-bumped), so files written before it load with
         * {@code postFound == false}.
         */
        public final boolean postFound;
        /** The post span allows an automatic skip (a dark/still roll was found there). */
        public final boolean postAuto;
        /** The post span [start, end) and its roll start, NaN when {@code !postFound}. */
        public final double postStartSec, postRollStartSec, postEndSec;
        /**
         * CR-28: the last run of names seen on the frames, NaN when none or stored before CR-28: a credits range that ends at
         * {@code namesFromSec} or later may be lengthened to {@code namesEndSec}. {@link #endSec} is the file's
         * end when no long scene was found, so it never lengthens one.
         */
        public final double namesFromSec, namesEndSec;

        public TextResult(String videoId, long fileSize, long headHash, int textVersion,
                          boolean found, double startSec, String rule, int frames, long bytes,
                          long decodeMs, long detMs, long recMs, long peakNativeMB) {
            this(videoId, fileSize, headHash, textVersion, found, startSec, rule, frames,
                    bytes, decodeMs, detMs, recMs, peakNativeMB, false, Double.NaN, "none",
                    "");
        }

        public TextResult(String videoId, long fileSize, long headHash, int textVersion,
                          boolean found, double startSec, String rule, int frames, long bytes,
                          long decodeMs, long detMs, long recMs, long peakNativeMB,
                          boolean previewFound, double previewStartSec, String previewRule,
                          String previewText) {
            this(videoId, fileSize, headHash, textVersion, found, startSec, rule, frames, bytes,
                    decodeMs, detMs, recMs, peakNativeMB, previewFound, previewStartSec,
                    previewRule, previewText, 0, false, Double.NaN, Double.NaN, Double.NaN);
        }

        public TextResult(String videoId, long fileSize, long headHash, int textVersion,
                          boolean found, double startSec, String rule, int frames, long bytes,
                          long decodeMs, long detMs, long recMs, long peakNativeMB,
                          boolean previewFound, double previewStartSec, String previewRule,
                          String previewText, int guardVersion, boolean auto,
                          double overlayStartSec, double rollStartSec, double endSec) {
            this(videoId, fileSize, headHash, textVersion, found, startSec, rule, frames,
                    bytes, decodeMs, detMs, recMs, peakNativeMB, previewFound,
                    previewStartSec, previewRule, previewText, guardVersion, auto,
                    overlayStartSec, rollStartSec, endSec,
                    false, false, Double.NaN, Double.NaN, Double.NaN);
        }

        public TextResult(String videoId, long fileSize, long headHash, int textVersion,
                          boolean found, double startSec, String rule, int frames, long bytes,
                          long decodeMs, long detMs, long recMs, long peakNativeMB,
                          boolean previewFound, double previewStartSec, String previewRule,
                          String previewText, int guardVersion, boolean auto,
                          double overlayStartSec, double rollStartSec, double endSec,
                          boolean postFound, boolean postAuto,
                          double postStartSec, double postRollStartSec, double postEndSec) {
            this(videoId, fileSize, headHash, textVersion, found, startSec, rule, frames, bytes, decodeMs, detMs, recMs,
                    peakNativeMB, previewFound, previewStartSec, previewRule, previewText, guardVersion, auto,
                    overlayStartSec, rollStartSec, endSec, postFound, postAuto, postStartSec, postRollStartSec, postEndSec,
                    Double.NaN, Double.NaN);
        }

        /** CR-28: with the last run of names seen on the frames. */
        TextResult(String videoId, long fileSize, long headHash, int textVersion,
                          boolean found, double startSec, String rule, int frames, long bytes,
                          long decodeMs, long detMs, long recMs, long peakNativeMB,
                          boolean previewFound, double previewStartSec, String previewRule,
                          String previewText, int guardVersion, boolean auto,
                          double overlayStartSec, double rollStartSec, double endSec,
                          boolean postFound, boolean postAuto,
                          double postStartSec, double postRollStartSec, double postEndSec,
                          double namesFromSec, double namesEndSec) {
            this.namesFromSec = namesFromSec;
            this.namesEndSec = namesEndSec;
            this.videoId = videoId;
            this.fileSize = fileSize;
            this.headHash = headHash;
            this.textVersion = textVersion;
            this.found = found;
            this.startSec = startSec;
            this.rule = rule;
            this.frames = frames;
            this.bytes = bytes;
            this.decodeMs = decodeMs;
            this.detMs = detMs;
            this.recMs = recMs;
            this.peakNativeMB = peakNativeMB;
            this.previewFound = previewFound;
            this.previewStartSec = previewStartSec;
            this.previewRule = previewRule == null ? "none" : previewRule;
            this.previewText = previewText == null ? "" : previewText;
            this.guardVersion = guardVersion;
            this.auto = auto;
            this.overlayStartSec = overlayStartSec;
            this.rollStartSec = rollStartSec;
            this.endSec = endSec;
            this.postFound = postFound;
            this.postAuto = postAuto;
            this.postStartSec = postStartSec;
            this.postRollStartSec = postRollStartSec;
            this.postEndSec = postEndSec;
        }

        /**
         * May the credits start be skipped without a button press? Only a guard-decided result
         * whose picture showed a roll (dark or held) and that was not stored mark-only.
         */
        public boolean autoOk() {
            return found && guardVersion >= GUARD_VERSION && auto;
        }

        /**
         * The guard found a roll (dark or held picture) but the result was stored mark-only (the
         * playing-episode scan). The merge may skip it automatically, like a next-episode result, and so
         * may an external player (VIMU-2, OneAheadTrigger.playerCredits). A guard MARK has no
         * roll, and a result stored before the guard has no guard version: both stay button-only.
         */
        public boolean rollAuto() {
            return found && guardVersion >= GUARD_VERSION && !Double.isNaN(rollStartSec)
                    && !Double.isInfinite(rollStartSec);
        }

        /** A result applies only to the same file identity it was measured on. */
        public boolean appliesTo(long size, long hash) {
            return fileSize != 0 && fileSize == size && headHash != 0 && headHash == hash
                    && textVersion == TEXT_VERSION;
        }
    }

    /** Maps a scan result into a stored one (empty stays empty: stored, never rerun). */
    public static TextResult fromScan(String videoId, long fileSize, long headHash,
                                      CreditsTextScan.Result r) {
        return fromScan(videoId, fileSize, headHash, r, false);
    }

    /**
     * Same, with {@code markOnly}: the result is never an automatic skip, whatever the guard
     * said (the playing-episode scan, which may only show a button).
     */
    public static TextResult fromScan(String videoId, long fileSize, long headHash,
                                      CreditsTextScan.Result r, boolean markOnly) {
        boolean guarded = r.found && r.guardMode != CreditsGuard.NONE;
        String pt = r.previewText == null ? "" : r.previewText;
        if (pt.codePointCount(0, pt.length()) > 24) {
            pt = pt.substring(0, pt.offsetByCodePoints(0, 24));
        }
        return new TextResult(videoId, fileSize, headHash, TEXT_VERSION,
                r.found, r.found ? r.startSec : Double.NaN, r.found ? r.rule : "none",
                r.frames, r.bytes, r.decodeMs, r.detMs, r.recMs, r.peakNativeMB,
                r.previewFound, r.previewFound ? r.previewStartSec : Double.NaN,
                r.previewFound ? r.previewRule : "none", pt,
                guarded ? GUARD_VERSION : 0, guarded && r.guardMode == CreditsGuard.AUTO && !markOnly,
                guarded ? r.overlayStartSec : Double.NaN, guarded ? r.rollStartSec : Double.NaN,
                guarded ? r.endSec : Double.NaN,
                // No post span: CreditsTextScan.Result in this tree carries none (Job 5).
                false, false, Double.NaN, Double.NaN, Double.NaN,
                guarded ? r.namesFromSec : Double.NaN, guarded ? r.namesEndSec : Double.NaN);
    }

    public static final class Store {
        private static final int MAGIC = 0x43545253, VERSION = 1;
        private final File dir;

        public Store(File storeDir) {
            this.dir = new File(storeDir, "text");
            this.dir.mkdirs();
        }

        public synchronized void save(TextResult r) throws IOException {
            dir.mkdirs();
            File tmp = new File(dir, OneAheadStores.key(r.videoId, 0, 0) + ".tmp");
            File dst = new File(dir, OneAheadStores.key(r.videoId, 0, 0) + ".oatrs");
            CRC32 crc = new CRC32();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            DataOutputStream o = new DataOutputStream(bos);
            o.writeInt(MAGIC);
            o.writeShort(VERSION);
            o.writeInt(r.textVersion);
            o.writeLong(r.fileSize);
            o.writeLong(r.headHash);
            o.writeBoolean(r.found);
            o.writeDouble(r.found ? r.startSec : Double.NaN);
            o.writeUTF(r.rule == null ? "none" : r.rule);
            o.writeInt(r.frames);
            o.writeLong(r.bytes);
            o.writeLong(r.decodeMs);
            o.writeLong(r.detMs);
            o.writeLong(r.recMs);
            o.writeLong(r.peakNativeMB);
            // Preview tail (appended, never version-bumped): old readers parse the base
            // fields and ignore the rest (CRC covers the whole file on both sides), and
            // new readers default absent fields on pre-preview files, so stored results
            // are never rerun for this addition.
            o.writeBoolean(r.previewFound);
            o.writeDouble(r.previewFound ? r.previewStartSec : Double.NaN);
            o.writeUTF(r.previewRule == null ? "none" : r.previewRule);
            o.writeUTF(r.previewText == null ? "" : r.previewText);
            // Guard tail (appended after the preview, never version-bumped, same as the preview).
            o.writeInt(r.guardVersion);
            o.writeBoolean(r.auto);
            o.writeDouble(r.overlayStartSec);
            o.writeDouble(r.rollStartSec);
            o.writeDouble(r.endSec);
            // Post-span tail (appended after the guard, never version-bumped, same rule:
            // old readers ignore it through the CRC-covered whole-file parse, new readers
            // default absent fields, so stored results are never rerun for this addition).
            o.writeBoolean(r.postFound);
            o.writeBoolean(r.postAuto);
            o.writeDouble(r.postStartSec);
            o.writeDouble(r.postRollStartSec);
            o.writeDouble(r.postEndSec);
            // CR-28 tail (appended after the post span, never version-bumped, same rule).
            o.writeDouble(r.namesFromSec);
            o.writeDouble(r.namesEndSec);
            o.flush();
            crc.update(bos.toByteArray());
            OutputStream f = new FileOutputStream(tmp);
            try {
                f.write(bos.toByteArray());
                DataOutputStream d = new DataOutputStream(f);
                d.writeInt((int) crc.getValue());
                d.flush();
            } finally {
                f.close();
            }
            move(tmp, dst);
        }        /** A text result file exists for this video id; says nothing about its file identity. */
        public synchronized boolean has(String videoId) {
            return new File(dir, OneAheadStores.key(videoId, 0, 0) + ".oatrs").isFile();
        }

        /** The stored result, or null when absent, corrupt, old-version, or for another file. */
        public synchronized TextResult load(String videoId, long size, long hash) {
            File f = new File(dir, OneAheadStores.key(videoId, 0, 0) + ".oatrs");
            if (!f.isFile()) return null;
            try {
                byte[] all = Files.readAllBytes(f.toPath());
                if (all.length < 8) return null;
                CRC32 crc = new CRC32();
                crc.update(all, 0, all.length - 4);
                int stored = 0;
                for (int i = all.length - 4; i < all.length; i++) {
                    stored = (stored << 8) | (all[i] & 0xFF);
                }
                if ((int) crc.getValue() != stored) return null;
                DataInputStream d = new DataInputStream(new ByteArrayInputStream(all));
                if (d.readInt() != MAGIC || d.readUnsignedShort() != VERSION) return null;
                int tv = d.readInt();
                long fs = d.readLong(), hh = d.readLong();
                boolean found = d.readBoolean();
                double start = d.readDouble();
                String rule = d.readUTF();
                int frames = d.readInt();
                long bytes = d.readLong(), dec = d.readLong(), det = d.readLong(),
                        rec = d.readLong(), peak = d.readLong();
                boolean pvFound = false;
                double pvStart = Double.NaN;
                String pvRule = "none", pvText = "";
                if (d.available() > 0) {
                    // Pre-preview files end here; the preview defaults mean "none".
                    try {
                        pvFound = d.readBoolean();
                        pvStart = d.readDouble();
                        pvRule = d.readUTF();
                        pvText = d.readUTF();
                    } catch (IOException truncated) {
                        pvFound = false;
                        pvStart = Double.NaN;
                        pvRule = "none";
                        pvText = "";
                    }
                }
                int gv = 0;
                boolean gAuto = false;
                double gOverlay = Double.NaN, gRoll = Double.NaN, gEnd = Double.NaN;
                if (d.available() > 0) {
                    // Pre-guard files end after the preview: guard version 0 = button only.
                    try {
                        gv = d.readInt();
                        gAuto = d.readBoolean();
                        gOverlay = d.readDouble();
                        gRoll = d.readDouble();
                        gEnd = d.readDouble();
                    } catch (IOException truncated) {
                        gv = 0;
                        gAuto = false;
                        gOverlay = gRoll = gEnd = Double.NaN;
                    }
                }
                boolean poFound = false;
                boolean poAuto = false;
                double poStart = Double.NaN, poRoll = Double.NaN, poEnd = Double.NaN;
                if (d.available() > 0) {
                    // Pre-post files end after the guard: no second span.
                    try {
                        poFound = d.readBoolean();
                        poAuto = d.readBoolean();
                        poStart = d.readDouble();
                        poRoll = d.readDouble();
                        poEnd = d.readDouble();
                    } catch (IOException truncated) {
                        poFound = false;
                        poAuto = false;
                        poStart = poRoll = poEnd = Double.NaN;
                    }
                }
                // Files from before CR-28 end after the post span (the 4 bytes left are the checksum).
                boolean names = d.available() >= 2 * Double.BYTES + 4;
                double nFrom = names ? d.readDouble() : Double.NaN, nEnd = names ? d.readDouble() : Double.NaN;
                TextResult r = new TextResult(videoId, fs, hh, tv, found, start, rule,
                        frames, bytes, dec, det, rec, peak, pvFound, pvStart, pvRule,
                        pvText, gv, gAuto, gOverlay, gRoll, gEnd,
                        poFound, poAuto, poStart, poRoll, poEnd, nFrom, nEnd);
                return r.appliesTo(size, hash) ? r : null;
            } catch (IOException | RuntimeException bad) {
                return null;
            }
        }

        static void move(File tmp, File dst) throws IOException {
            try {
                Files.move(tmp.toPath(), dst.toPath(), StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp.toPath(), dst.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }
}
