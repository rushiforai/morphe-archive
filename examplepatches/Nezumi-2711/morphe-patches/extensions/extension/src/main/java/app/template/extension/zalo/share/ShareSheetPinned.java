package app.template.extension.zalo.share;

import android.content.Context;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * The "Pinned" section at the top of Zalo's in-app share / forward sheet. {@code ShareView.O7()} rebuilds
 * the flat row list (a section header row, then one {@code ContactProfile} per chat) and hands it to the
 * adapter; the hook calls {@link #addSection} just before that, so the section is built from the same
 * {@code ContactProfile} objects as Recent / Group / Person. Chats stay in those sections too, and
 * selecting one works like anywhere else because selection is keyed by the profile's uid.
 *
 * <p>Native pins come from Zalo's pin store ({@code l0j.a().b()}: thread ids of the pinned conversations,
 * in memory). Manual additions and removals are kept in {@link NezumiPrefs}; see {@link PinnedChats}.
 */
public final class ShareSheetPinned {
    private ShareSheetPinned() { }

    private static final String TAG = "ShareSheetPinned";
    private static final String CONTACT_PROFILE = "com.zing.zalo.control.ContactProfile";
    private static final String SHARE_VIEW_PREFIX = "com.zing.zalo.ui.zviews.share.ShareView";
    /** ShareView subclass that reuses the sheet for a different purpose (inviting family members). */
    private static final String INVITE_FAMILY_VIEW = "InviteFamilyView";
    /** ShareView fields holding the source profiles, in lookup order: recents (D2), groups (E2), contacts (F2). */
    private static final String[] SOURCE_FIELDS = { "D2", "E2", "F2" };

    private static volatile Method pinStore;
    private static volatile Method pinnedIds;

    /** Zalo's natively pinned conversation ids; empty when unavailable. */
    static Set<String> nativePinned() {
        try {
            Method store = pinStore;
            Method ids = pinnedIds;
            if (store == null || ids == null) {
                store = Class.forName("l0j").getMethod("a");
                ids = store.getReturnType().getMethod("b");
                pinStore = store;
                pinnedIds = ids;
            }
            Object value = ids.invoke(store.invoke(null));
            Set<String> result = new HashSet<>();
            if (value instanceof Iterable) {
                for (Object id : (Iterable<?>) value) {
                    if (id instanceof String) result.add((String) id);
                }
            }
            return result;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.SHARE_SHEET_PINNED_CHATS, TAG, "native pins unavailable (l0j.a().b())", failure);
            return new HashSet<>();
        }
    }

    static Set<String> added(Context context) {
        return stored(context, NezumiPrefs.SHARE_PINNED_ADDED);
    }

    static Set<String> removed(Context context) {
        return stored(context, NezumiPrefs.SHARE_PINNED_REMOVED);
    }

    private static Set<String> stored(Context context, String key) {
        Set<String> value = context == null ? null : NezumiPrefs.of(context).getStringSet(key, null);
        return value == null ? new HashSet<>() : new HashSet<>(value);
    }

    /** Effective pin state of one conversation. */
    static boolean isPinned(Context context, String id) {
        return PinnedChats.isPinned(id, nativePinned(), added(context), removed(context));
    }

    /** Records the manual choice so that {@code id} is (not) pinned. */
    static void setPinned(Context context, String id, boolean pin) {
        Set<String> added = added(context);
        Set<String> removed = removed(context);
        PinnedChats.setPinned(id, pin, added, removed);
        NezumiPrefs.of(context).edit()
            .putStringSet(NezumiPrefs.SHARE_PINNED_ADDED, added)
            .putStringSet(NezumiPrefs.SHARE_PINNED_REMOVED, removed)
            .apply();
    }

    /**
     * Hook in {@code ShareView.O7()}: {@code rows} is the list about to be shown, already holding the
     * other sections. Inserts the Pinned header and rows, then a divider.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void addSection(Object shareView, ArrayList rows) {
        try {
            if (shareView == null || rows == null) return;
            if (shareView.getClass().getName().contains(INVITE_FAMILY_VIEW)) return;
            Context context = ZaloEnv.appContext(Patch.SHARE_SHEET_PINNED_CHATS);
            if (context == null) return;
            Set<String> pinned = PinnedChats.effective(nativePinned(), added(context), removed(context));
            if (pinned.isEmpty()) return;
            List<Object> profiles = profilesFor(shareView, pinned);
            if (profiles.isEmpty()) return;

            Class<?> profileClass = Class.forName(CONTACT_PROFILE);
            Field uid = profileClass.getField("c");
            Object header = profileClass.getConstructor().newInstance();
            profileClass.getField("d").set(header, title(context));
            profileClass.getField("p").setBoolean(header, false);
            profileClass.getField("M1").setBoolean(header, true);

            List<String> ids = new ArrayList<>(rows.size());
            for (Object row : rows) {
                Object id = row == null ? null : uid.get(row);
                ids.add(id instanceof String ? (String) id : "");
            }
            int index = PinnedChats.sectionIndex(ids);
            List<Object> section = new ArrayList<>(profiles.size() + 2);
            section.add(header);
            section.addAll(profiles);
            section.add(profileClass.getConstructor(String.class).newInstance(PinnedChats.DIVIDER_ID));
            rows.addAll(index, section);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.SHARE_SHEET_PINNED_CHATS, TAG, "unable to add the Pinned section", failure);
        }
    }

    /** One ContactProfile per pinned id that the sheet can show (it is in the recents, group or contact list). */
    private static List<Object> profilesFor(Object shareView, Set<String> pinned) throws ReflectiveOperationException {
        Class<?> profileClass = Class.forName(CONTACT_PROFILE);
        Field uid = profileClass.getField("c");
        Map<String, Object> found = new LinkedHashMap<>();
        // Recents order first (most recent on top), then groups and contacts in their own order.
        for (String name : SOURCE_FIELDS) {
            Field field = shareView.getClass().getField(name);
            Object list = field.get(shareView);
            if (!(list instanceof Iterable)) continue;
            for (Object profile : (Iterable<?>) list) {
                if (profile == null || !profileClass.isInstance(profile)) continue;
                Object id = uid.get(profile);
                if (id instanceof String && pinned.contains(id) && !found.containsKey(id)) found.put((String) id, profile);
            }
        }
        return new ArrayList<>(found.values());
    }

    private static String title(Context context) {
        return ZaloEnv.isVietnamese(Patch.SHARE_SHEET_PINNED_CHATS, context) ? "Đã ghim" : "Pinned";
    }
}
