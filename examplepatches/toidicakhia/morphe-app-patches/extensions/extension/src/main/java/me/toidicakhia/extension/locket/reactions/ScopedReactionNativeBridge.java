package me.toidicakhia.extension.locket.reactions;

import java.lang.reflect.Field;
import android.content.Context;

import java.lang.reflect.Modifier;
import java.util.concurrent.ConcurrentHashMap;

/** Native-selection adapter. Its selection call belongs inside one stock explicit callback. */
public final class ScopedReactionNativeBridge {
    private ScopedReactionNativeBridge() {}

    /** The feature patch invokes this once, at the existing Application.onCreate extension anchor. */
    public static void initialize(Context context) {
        ScopedReactionBridge.initialize(context);
        if (context != null) {
            me.toidicakhia.extension.locket.LocketSettings.markApplied("scopedReactionSelection");
        }
    }

    /** One-shot capture hook from HistoryActiveMomentRightSlot's method entry. No sender calls. */
    public static void onActiveMomentComposed(Object moment) {
        try {
            ScopedReactionTarget target = readMoment(moment);
            if (target == null) {
                ScopedReactionBridge.clearMoment();
            } else {
                ScopedReactionBridge.observeMoment(target.uid, target.authorUid,
                        target.senderName, target.isOwn);
            }
        } catch (Throwable ignored) {
            // A model mismatch must leave stock behavior and never retain a previous target.
            ScopedReactionBridge.clearMoment();
        }
    }

    /** One explicit qd.e moment ID and emoji; check the captured active ID before changing p2. */
    public static String selectForExplicitMoment(String uid, String stockReaction) {
        try {
            ScopedReactionTarget visible = ScopedReactionBridge.getCurrentMoment();
            if (visible == null || uid == null || !visible.uid.equals(uid)
                    || me.toidicakhia.extension.locket.LocketSettings.isPaused()) {
                return stockReaction;
            }
            return ScopedReactionBridge.reactViaService(visible, stockReaction);
        } catch (Throwable ignored) {
            return stockReaction;
        }
    }

    /**
     * Allowed existing-Pill adapter. uid/authorUid/isOwn MUST come from the same explicit callback.
     * Missing agreement with the captured model keeps stock rather than risking a mis-scoped tap.
     */
    public static String selectForExplicitReaction(String uid, String authorUid, boolean isOwn,
                                                   String stockReaction) {
        try {
            ScopedReactionTarget visible = ScopedReactionBridge.getCurrentMoment();
            if (visible == null || !visible.uid.equals(uid) || !visible.authorUid.equals(authorUid)
                    || visible.isOwn != isOwn) {
                return stockReaction;
            }
            return ScopedReactionBridge.reactViaService(uid, authorUid, isOwn, stockReaction);
        } catch (Throwable ignored) {
            return stockReaction;
        }
    }

    /** Older parent-react-button adapter: never uses a moment ID that the callback did not carry. */
    public static String selectForExplicitAuthor(String authorUid, String stockReaction) {
        try {
            return ScopedReactionBridge.decideForCurrentAuthor(authorUid, stockReaction).reaction;
        } catch (Throwable ignored) {
            return stockReaction;
        }
    }

    static ScopedReactionTarget readMoment(Object moment) {
        if (moment == null) {
            return null;
        }
        Accessors access = ACCESSORS.computeIfAbsent(moment.getClass(), Accessors::find);
        Field uid = access.field("a", String.class);
        Field author = access.field("b", String.class);
        Field timestamp = access.field("e", long.class);
        Field sender = access.field("h", String.class);
        Field own = access.field("i", boolean.class);
        if (uid == null || author == null || timestamp == null || own == null) {
            return null;
        }
        try {
            return new ScopedReactionTarget((String) uid.get(moment), (String) author.get(moment),
                    sender == null ? "" : (String) sender.get(moment), own.getBoolean(moment));
        } catch (ReflectiveOperationException | IllegalArgumentException ignored) {
            return null;
        }
    }

    private static final ConcurrentHashMap<Class<?>, Accessors> ACCESSORS = new ConcurrentHashMap<>();

    private static final class Accessors {
        private final Field[] fields;

        private Accessors(Field[] fields) { this.fields = fields; }

        static Accessors find(Class<?> type) {
            return new Accessors(type.getFields());
        }

        Field field(String name, Class<?> type) {
            for (Field candidate : fields) {
                if (!candidate.getName().equals(name) || candidate.getType() != type
                        || !Modifier.isPublic(candidate.getModifiers())
                        || Modifier.isStatic(candidate.getModifiers())) {
                    continue;
                }
                return candidate;
            }
            return null;
        }
    }
}
