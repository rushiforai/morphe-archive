package app.hushmessenger.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.content.res.Resources;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * #224: Your own chat sounds. Messenger plays its send, sent, in-app message, seen, typing and keyboard sounds through one method
 * of its sound player, which opens the sound's raw resource as a file descriptor and hands that to a MediaPlayer. The
 * patch sends the open here. A sound picked in settings answers with a descriptor of its copy in Messenger's files, and
 * every other sound gets Messenger's own open, so the player and everything that decides when a sound plays stay
 * Messenger's. No sound is a copy too: a tenth of a second of quiet, so Messenger's player runs as it always does.
 *
 * <p>A sound is known by its resource's name, or by the stock file's SHA-256 in a build that renames it, so a sound
 * swapped in by Custom chat sounds at patch time is still known by its name. Off, Pause, safe mode, a sound with nothing
 * picked and every failure play Messenger's own. Public, since the call comes from Messenger's sound code.
 *
 * <p>The patch also hands this class the stream each sound plays on, which Messenger always passes as the system
 * stream, so the page's volume choice moves every sound it lists, Messenger's own included, to the notification or media
 * volume, and the volume Messenger sets its player to, so the page's level plays them at a share of it ({@link #level}).
 * Delivered is the one sound Messenger doesn't have: the open chat's delivery receipt calls {@link #delivered()}, which
 * plays the file picked for it and nothing when there's none.
 */
public final class OwnChatSounds {
    static final String KEY = "own_chat_sounds";
    /**
     * The sounds the settings page offers: out, through, one coming in, then the two Messenger plays in the open chat,
     * your message seen and the other person typing, then the new-message notification (#393), which rings through a
     * channel of HushMessenger's rather than this player ([MessageSound]), then Delivered (#224), which Messenger doesn't
     * have, then Keyboard, the pop a chat's message box plays when it opens the keyboard (#224). New ones go at the end,
     * since a sound's place is how it's known.
     */
    static final String[] SOUNDS = {"send", "sent", "in_app", "seen", "typing", MessageSound.SOUND, "delivered", "keyboard"};
    /** The sound Messenger has none of, so nothing plays for it until one is picked. */
    static final String DELIVERED = "delivered";
    /** Which of the phone's volumes the sounds follow, by the stream they play on. */
    static final String VOLUME = "own_chat_sounds_volume";
    static final String[] VOLUMES = {"system", "notification", "media"};
    private static final int[] STREAMS = {AudioManager.STREAM_SYSTEM, AudioManager.STREAM_NOTIFICATION, AudioManager.STREAM_MUSIC};
    static final String DEFAULT_VOLUME = "system";
    /**
     * How loud the sounds play, in percent of the volume Messenger plays them at (#224): Full, three quarters, half or a
     * quarter, the way HushPinterest offers its save sound.
     */
    static final String LEVEL = "own_chat_sounds_level";
    static final String[] LEVELS = {"100", "75", "50", "25"};
    static final String DEFAULT_LEVEL = "100";
    /** Messenger's resources, for a sound's name. Tests put their own in. */
    static Function<Context, Resources> resources = Context::getResources;
    /** Plays a picked file on a stream. Tests put their own in, since Robolectric's MediaPlayer plays nothing. */
    static Player player = OwnChatSounds::play;
    /** Delivered sounds still playing, held so none is collected halfway. */
    private static final Set<MediaPlayer> PLAYING = Collections.newSetFromMap(new ConcurrentHashMap<>());

    /** Plays [file] on [stream]. */
    interface Player {
        void play(File file, int stream) throws IOException;
    }
    /**
     * Messenger's raw resources these sounds are, Seen's two being the one-to-one and the group chat one. The keyboard's
     * is the composer's tab sound, which the message box plays through the same player when tapping it opens the keyboard.
     */
    private static final String[] RESOURCES = {"sound_send", "sound_sent", "in_app_notification", "sound_seen", "group_read", "sound_typing",
        "orca_composer_tab_selected"};
    /** Which of {@link #SOUNDS} each of {@link #RESOURCES} is. */
    private static final int[] RESOURCE_SOUND = {0, 1, 2, 3, 3, 4, 7};
    /**
     * Each stock sound file's SHA-256, in the order of {@link #RESOURCES}, read from Messenger 588, the keyboard's from
     * 591 (the same file on every 591 build). Tests put their own in.
     */
    static String[] stockHashes = {
        "f4751c0839ad07327aec9c097221e4a3fcbdd461bc6b303a2522051366498c9c",
        "e765cf8d429db8aa6e24cfea5ecb7a147b940ebf837523ca0161df63365524f7",
        "dfcdabe221fe3b72b3d052d446b5249cf0470af8defc1ac316c5d68a3704f60f",
        "41935f4db4d82631fd172e38caa427418d698b4da7e152a55552636546a11af0",
        "fa8b2c9f98d45cba8c106772a21d21c591b01eb8ceead16f0ac87fabbf6082c2",
        "238b366b969d692493de1dccbf968eec86b77572bb2e05161bc4dd65ff410e64",
        "f44e04bbb16350a45a92ed3e3b7729202d341a24a0afd578e194f9b6b610ff46",
    };
    /** No sound: a tenth of a second of quiet as a mono 16-bit .wav at 8 kHz, a file every Android player takes. */
    private static final byte[] SILENCE = wave(8000, 800);
    /** The largest file taken, the same limit Custom chat sounds has at patch time. */
    static final int MAX_MEGABYTES = 1;
    static final long MAX_BYTES = MAX_MEGABYTES * 1024L * 1024L;
    /** The copy of a picked sound, in Messenger's files. */
    static final String FILE = "hushmessenger-sound-";
    /** Whether a copy plays, asked of Android's media reader. Tests put their own in, since Robolectric's reads nothing. */
    static Predicate<File> playCheck = OwnChatSounds::plays;
    /** Which of {@link #SOUNDS} each resource id is, or -1 for another sound. Ids don't change while Messenger runs. */
    private static final ConcurrentHashMap<Integer, Integer> SOUND_OF = new ConcurrentHashMap<>();

    /** Why a picked file wasn't taken. Each reaches the person as a sentence of its own. */
    enum Refusal { UNREADABLE, NOT_A_SOUND, TOO_LARGE, NOT_SAVED }

    /** A file turned down. Nothing was written, and the copy it would have replaced is still there. */
    static final class Refused extends Exception {
        final Refusal reason;

        Refused(Refusal reason, String message) {
            super(message);
            this.reason = reason;
        }
    }

    private OwnChatSounds() { }

    /**
     * The descriptor Messenger plays the raw sound [id] from: the picked copy's, or Messenger's own open. Messenger closes
     * it once the player has it. Only Messenger's own open can throw, as it always could.
     */
    public static AssetFileDescriptor rawSound(Resources resources, int id) {
        AssetFileDescriptor own = null;
        try {
            own = picked(resources, id);
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't play your chat sound", error);
        }
        return own != null ? own : resources.openRawResourceFd(id);
    }

    /**
     * The stream Messenger plays the raw sound [id] on: the picked volume's for a sound the page lists, and [stream], the
     * one Messenger asked for, for every other sound, with System volume picked, and whenever the switch isn't in effect.
     */
    public static int stream(int id, int stream) {
        try {
            if (!Settings.wouldUse(KEY)) return stream;
            String volume = volumePicked(Settings.preferences);
            Context context = Settings.appContext;
            if (DEFAULT_VOLUME.equals(volume) || context == null || soundOf(resources.apply(context), id) < 0) return stream;
            Settings.enabled(KEY);
            return streamOf(volume);
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't move your chat sounds to another volume", error);
            return stream;
        }
    }

    /** The picked volume, one of {@link #VOLUMES}. One this build doesn't offer, or none, reads as System volume. */
    static String volumePicked(SharedPreferences prefs) {
        Object saved;
        try {
            saved = prefs == null ? null : prefs.getString(VOLUME, null);
        } catch (ClassCastException damaged) {
            saved = null;
        }
        for (String volume : VOLUMES) if (volume.equals(saved)) return volume;
        return DEFAULT_VOLUME;
    }

    /**
     * The volume Messenger sets its player to for the raw sound [id]: [volume], the one Messenger picked, times the level
     * picked for a sound the page lists, and [volume] as it came for every other sound, at Full, and whenever the switch
     * isn't in effect. Public, since the call comes from Messenger's sound code.
     */
    public static float level(float volume, int id) {
        try {
            if (!Settings.wouldUse(KEY)) return volume;
            String level = levelPicked(Settings.preferences);
            Context context = Settings.appContext;
            if (DEFAULT_LEVEL.equals(level) || context == null || soundOf(resources.apply(context), id) < 0) return volume;
            Settings.enabled(KEY);
            return volume * share(level);
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't set how loud your chat sounds play", error);
            return volume;
        }
    }

    /** The picked level, one of {@link #LEVELS}. One this build doesn't offer, or none, reads as Full. */
    static String levelPicked(SharedPreferences prefs) {
        Object saved;
        try {
            saved = prefs == null ? null : prefs.getString(LEVEL, null);
        } catch (ClassCastException damaged) {
            saved = null;
        }
        for (String level : LEVELS) if (level.equals(saved)) return level;
        return DEFAULT_LEVEL;
    }

    /** [level] as a share of the volume, 1 for Full. */
    static float share(String level) {
        for (String offered : LEVELS) if (offered.equals(level)) return Integer.parseInt(level) / 100f;
        return 1f;
    }

    /** The stream [volume] plays on. */
    static int streamOf(String volume) {
        for (int i = 0; i < VOLUMES.length; i++) if (VOLUMES[i].equals(volume)) return STREAMS[i];
        return AudioManager.STREAM_SYSTEM;
    }

    /**
     * Messenger has a delivery receipt for your message in the chat you have open: the sound picked for Delivered plays on
     * the picked volume. Nothing plays with none picked, No sound, or the switch off. Public, since the call comes from
     * Messenger's receiver.
     */
    public static void delivered() {
        try {
            if (!Settings.wouldUse(KEY)) return;
            Context context = Settings.appContext;
            if (context == null) return;
            File copy = file(context, DELIVERED);
            if (!copy.isFile() || copy.length() <= 0 || silent(context, DELIVERED)) return;
            Settings.enabled(KEY);
            player.play(copy, streamOf(volumePicked(Settings.preferences)));
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't play your Delivered sound", error);
        }
    }

    /**
     * Plays [file] once on [stream] at the picked level, getting it ready off the caller's thread, and lets the player go
     * when it's done.
     */
    private static void play(File file, int stream) throws IOException {
        MediaPlayer media = new MediaPlayer();
        try {
            media.setAudioAttributes(new AudioAttributes.Builder().setLegacyStreamType(stream).build());
            float share = share(levelPicked(Settings.preferences));
            media.setVolume(share, share);
            media.setDataSource(file.getPath());
            media.setOnPreparedListener(MediaPlayer::start);
            media.setOnCompletionListener(OwnChatSounds::done);
            media.setOnErrorListener((failed, what, extra) -> {
                done(failed);
                return true;
            });
            PLAYING.add(media);
            media.prepareAsync();
        } catch (IOException | RuntimeException error) {
            done(media);
            throw error;
        }
    }

    private static void done(MediaPlayer media) {
        PLAYING.remove(media);
        media.release();
    }

    private static AssetFileDescriptor picked(Resources resources, int id) throws IOException {
        if (resources == null || !Settings.wouldUse(KEY)) return null;
        Context context = Settings.appContext;
        if (context == null) return null;
        int sound = soundOf(resources, id);
        if (sound < 0) return null;
        File copy = file(context, SOUNDS[sound]);
        if (!copy.isFile()) return null;
        ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(copy, ParcelFileDescriptor.MODE_READ_ONLY);
        long length = descriptor.getStatSize();
        if (length <= 0) {
            descriptor.close();
            return null;
        }
        Settings.enabled(KEY);
        return new AssetFileDescriptor(descriptor, 0, length);
    }

    /** Which of {@link #SOUNDS} the raw resource [id] is, or -1. */
    static int soundOf(Resources resources, int id) {
        Integer known = SOUND_OF.get(id);
        if (known != null) return known;
        int sound = byName(resources, id);
        if (sound < 0) sound = byStockFile(resources, id);
        SOUND_OF.put(id, sound);
        return sound;
    }

    private static int byName(Resources resources, int id) {
        try {
            if (!"raw".equals(resources.getResourceTypeName(id))) return -1;
            String name = resources.getResourceEntryName(id);
            for (int i = 0; i < RESOURCES.length; i++) if (RESOURCES[i].equals(name)) return RESOURCE_SOUND[i];
        } catch (Resources.NotFoundException unnamed) {
            // An id the table has no name for is matched by its file below.
        }
        return -1;
    }

    /** The raw file's SHA-256 against the stock sounds'. A file past the size limit is none of them. */
    private static int byStockFile(Resources resources, int id) {
        String hash;
        try (InputStream input = resources.openRawResource(id)) {
            hash = sha256(input);
        } catch (IOException | RuntimeException unreadable) {
            return -1;
        }
        if (hash == null) return -1;
        for (int i = 0; i < stockHashes.length && i < RESOURCE_SOUND.length; i++)
            if (stockHashes[i].equals(hash)) return RESOURCE_SOUND[i];
        return -1;
    }

    private static String sha256(InputStream input) throws IOException {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException missing) {
            throw new IOException("No SHA-256", missing);
        }
        byte[] buffer = new byte[16 * 1024];
        long total = 0;
        for (int read; (read = input.read(buffer)) != -1; ) {
            total += read;
            if (total > MAX_BYTES) return null;
            digest.update(buffer, 0, read);
        }
        StringBuilder hex = new StringBuilder();
        for (byte b : digest.digest()) hex.append(Character.forDigit((b >> 4) & 15, 16)).append(Character.forDigit(b & 15, 16));
        return hex.toString();
    }

    /** The resource ids read so far, for a test that swaps the stock sounds. */
    static void forget() {
        SOUND_OF.clear();
    }

    /** The copy of the file picked for [sound]. */
    static File file(Context context, String sound) {
        return new File(context.getFilesDir(), FILE + sound);
    }

    /** Makes [sound] quiet, in place of any copy it had. False when the quiet copy couldn't be written. */
    static boolean silence(Context context, String sound) {
        return HomeHeaderPicture.restore(SILENCE, file(context, sound), () -> { });
    }

    /** Whether [sound]'s copy is the quiet one. */
    static boolean silent(Context context, String sound) {
        File copy = file(context, sound);
        if (copy.length() != SILENCE.length) return false;
        try {
            return java.util.Arrays.equals(SILENCE, Files.readAllBytes(copy.toPath()));
        } catch (IOException | RuntimeException unreadable) {
            return false;
        }
    }

    /** A .wav of [samples] quiet mono 16-bit samples at [rate] a second. */
    private static byte[] wave(int rate, int samples) {
        int data = samples * 2;
        java.nio.ByteBuffer out = java.nio.ByteBuffer.allocate(44 + data).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        out.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(36 + data).put("WAVE".getBytes(StandardCharsets.US_ASCII));
        out.put("fmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16).putShort((short) 1).putShort((short) 1)
            .putInt(rate).putInt(rate * 2).putShort((short) 2).putShort((short) 16);
        out.put("data".getBytes(StandardCharsets.US_ASCII)).putInt(data);
        // The samples are the buffer's zeros.
        return out.array();
    }

    /** Whether any sound has a copy, so Save to a file makes a zip. */
    static boolean anyPicked(Context context) {
        for (String sound : SOUNDS) if (file(context, sound).isFile()) return true;
        return false;
    }

    /** Whether [bytes] start like an .ogg, .mp3, .m4a or .wav file, the formats Custom chat sounds takes. */
    static boolean looksLikeSound(byte[] bytes) {
        if (startsWith(bytes, "OggS") || startsWith(bytes, "ID3")) return true;
        if (bytes.length > 1 && bytes[0] == (byte) 0xFF && (bytes[1] & 0xE0) == 0xE0) return true;
        if (bytes.length > 8 && "ftyp".equals(new String(bytes, 4, 4, StandardCharsets.US_ASCII))) return true;
        return startsWith(bytes, "RIFF") && bytes.length > 12 && "WAVE".equals(new String(bytes, 8, 4, StandardCharsets.US_ASCII));
    }

    private static boolean startsWith(byte[] bytes, String head) {
        if (bytes.length < head.length()) return false;
        for (int i = 0; i < head.length(); i++) if (bytes[i] != (byte) head.charAt(i)) return false;
        return true;
    }

    /** Whether Android reads audio out of [copy]. A file that starts like a sound and isn't one plays nothing. */
    private static boolean plays(File copy) {
        MediaMetadataRetriever reader = new MediaMetadataRetriever();
        try {
            reader.setDataSource(copy.getPath());
            return "yes".equals(reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO));
        } catch (RuntimeException unreadable) {
            return false;
        } finally {
            try {
                reader.release();
            } catch (IOException | RuntimeException ignored) {
                // Read already, or never opened.
            }
        }
    }

    /**
     * Copies [input] to [target] and closes [input]. The bytes go to a file beside [target] first, which takes its place
     * in one rename once it's whole, plays, and [wanted] still says yes, so a refused file, one that stops halfway and a
     * pick that was given up on all leave [target] as it was.
     */
    static void copy(InputStream input, File target, BooleanSupplier wanted) throws Refused {
        if (input == null) throw new Refused(Refusal.UNREADABLE, "No stream to read");
        File partial = HomeHeaderPicture.partial(target);
        boolean kept = false;
        try {
            byte[] bytes = readAll(input);
            if (!looksLikeSound(bytes)) throw new Refused(Refusal.NOT_A_SOUND, "Doesn't start like a sound file");
            try {
                Files.write(partial.toPath(), bytes);
            } catch (IOException | RuntimeException failure) {
                // The class only: a message can carry a path.
                throw new Refused(Refusal.NOT_SAVED, failure.getClass().getSimpleName());
            }
            if (!playCheck.test(partial)) throw new Refused(Refusal.NOT_A_SOUND, "Android reads no audio in it");
            if (!wanted.getAsBoolean()) throw new Refused(Refusal.NOT_SAVED, "Given up on");
            try {
                Files.move(partial.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException | RuntimeException failure) {
                throw new Refused(Refusal.NOT_SAVED, failure.getClass().getSimpleName());
            }
            kept = true;
        } finally {
            try {
                input.close();
            } catch (IOException | RuntimeException ignored) {
                // Every byte wanted was read, or the copy was already turned down.
            }
            // A leftover that won't go is written over by the next pick.
            if (!kept) partial.delete();
        }
    }

    /** Every byte of [input], at most {@link #MAX_BYTES}, so a stream that never ends is turned down too. Empty isn't a sound. */
    static byte[] readAll(InputStream input) throws Refused {
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[64 * 1024];
        long total = 0;
        while (true) {
            int count;
            try {
                count = input.read(buffer);
            } catch (IOException | RuntimeException error) {
                throw new Refused(Refusal.UNREADABLE, error.getClass().getSimpleName());
            }
            if (count == -1) break;
            total += count;
            if (total > MAX_BYTES) throw new Refused(Refusal.TOO_LARGE, "Larger than " + MAX_BYTES + " bytes");
            bytes.write(buffer, 0, count);
        }
        if (total == 0) throw new Refused(Refusal.NOT_A_SOUND, "Empty file");
        return bytes.toByteArray();
    }
}
