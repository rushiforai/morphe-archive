package app.template.extension.zalo.labels;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Bridge to Zalo's conversation labels (chat tags), by reflection like the rest of the extension.
 *
 * <p>Zalo 26.12.01 names: {@code xn4.a()} is the tag repository ({@code bo4}); {@code bo4.f()} the tags
 * in display order (list of {@code un4}: a = id, b = text, c = colour, {@code un4.a()} = checked colour);
 * {@code bo4.d(tagId)} the conversations of a tag (list of {@code wn4}: b = thread id without prefix,
 * c = thread type, 1 = group). Screens open through {@code ryc.t(Class, Bundle, int)}, implemented by
 * ZaloActivity: ManageConversationLabelSetting opens ManageChatTagView with it
 * (EXTRA_ENTRY_POINT = chat_filter_setting), ManageChatTagView opens EditChatTagView the same way
 * (EXTRA_ENTRY_POINT = view_manage_label, plus EXTRA_TAG_ID for an existing label).
 */
public final class LabelTags {
    private LabelTags() { }

    private static final String TAG = "LabelTags";
    private static final Patch PATCH = Patch.CONVERSATION_LABELS;
    private static final String VIEW_PACKAGE = "com.zing.zalo.comm.chatfilter.ui.view.";
    private static final int SCREEN_MODE = 2;

    private static volatile Method repositoryMethod;
    private static volatile Method tagsMethod;
    private static volatile Method membersMethod;
    private static volatile Method colorMethod;
    private static volatile Field idField;
    private static volatile Field nameField;
    private static volatile Field memberIdField;
    private static volatile Field memberTypeField;

    static Object repository() throws ReflectiveOperationException {
        Method method = repositoryMethod;
        if (method == null) {
            method = Class.forName("xn4").getMethod("a");
            repositoryMethod = method;
        }
        return method.invoke(null);
    }

    /** Every label in Zalo's order; empty when they are not available (nothing synced yet, or reflection failed). */
    public static List<LabelTag> all() {
        List<LabelTag> result = new ArrayList<>();
        try {
            Object repository = repository();
            if (repository == null) return result;
            Method list = tagsMethod;
            if (list == null || !list.getDeclaringClass().isInstance(repository)) {
                list = repository.getClass().getMethod("f");
                tagsMethod = list;
            }
            for (Object tag : (List<?>) list.invoke(repository)) {
                Field id = idField;
                if (id == null) {
                    id = tag.getClass().getField("a");
                    idField = id;
                    nameField = tag.getClass().getField("b");
                    colorMethod = tag.getClass().getMethod("a");
                }
                result.add(new LabelTag(id.getInt(tag), (String) nameField.get(tag), (String) colorMethod.invoke(tag)));
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "labels unavailable (xn4.a().f)", failure);
        }
        return result;
    }

    public static List<Integer> ids(List<LabelTag> tags) {
        List<Integer> ids = new ArrayList<>(tags.size());
        for (LabelTag tag : tags) ids.add(tag.id);
        return ids;
    }

    /** Changes whenever a label is added, removed, renamed, recoloured or moved. */
    public static String signature(List<LabelTag> tags) {
        StringBuilder out = new StringBuilder();
        for (LabelTag tag : tags) out.append(tag.id).append('=').append(tag.name).append('=').append(tag.color).append('|');
        return out.toString();
    }

    /**
     * The conversations carrying label {@code tagId}, as the thread ids Messages rows have (a user id,
     * or {@code group_<id>}); null when Zalo could not be asked.
     */
    public static Set<String> members(int tagId) {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                Object repository = repository();
                Method method = membersMethod;
                if (method == null || !method.getDeclaringClass().isInstance(repository)) {
                    method = repository.getClass().getMethod("d", int.class);
                    membersMethod = method;
                }
                Set<String> uids = new HashSet<>();
                for (Object item : (List<?>) method.invoke(repository, tagId)) {
                    Field id = memberIdField;
                    if (id == null) {
                        id = item.getClass().getField("b");
                        memberIdField = id;
                        memberTypeField = item.getClass().getField("c");
                    }
                    String uid = (String) id.get(item);
                    if (uid == null) continue;
                    uids.add(memberTypeField.getByte(item) == 1 ? "group_" + uid : uid);
                }
                return uids;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                // Zalo's map can change under us (ConcurrentModificationException): one more try.
                if (attempt == 1) NezumiLog.swallowedOnce(PATCH, TAG, "label members unavailable (bo4.d)", failure);
            }
        }
        return null;
    }

    // ==================== opening Zalo's own screens ====================

    /** Zalo's "Manage labels" screen (the list of labels, with create and edit). */
    public static boolean openManage(Context context) {
        Bundle extras = new Bundle();
        extras.putString("EXTRA_ENTRY_POINT", "chat_filter_setting");
        return open(context, "ManageChatTagView", extras);
    }

    /** Zalo's "Create label" screen; falls back to the manage screen when the label limit is reached. */
    public static boolean openCreate(Context context) {
        if (limitReached()) return openManage(context);
        Bundle extras = new Bundle();
        extras.putString("EXTRA_ENTRY_POINT", "view_manage_label");
        return open(context, "EditChatTagView", extras);
    }

    /** Zalo's edit screen (name, colour, conversations, delete) for one label. */
    public static boolean openEdit(Context context, int tagId) {
        Bundle extras = new Bundle();
        extras.putInt("EXTRA_TAG_ID", tagId);
        extras.putString("EXTRA_ENTRY_POINT", "view_manage_label");
        return open(context, "EditChatTagView", extras);
    }

    /** j24.b().a: how many labels an account may have; 0 when unknown. */
    static int limit() {
        try {
            Object limits = Class.forName("j24").getMethod("b").invoke(null);
            return limits.getClass().getField("a").getInt(limits);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "label limit unavailable (j24.b().a)", failure);
            return 0;
        }
    }

    private static boolean limitReached() {
        int max = limit();
        return max > 0 && all().size() >= max;
    }

    /** j24.b().d, else the static list mn4.h: the colours Zalo offers for a new label; never empty. */
    static List<String> palette() {
        List<String> colors = new ArrayList<>();
        try {
            Object limits = Class.forName("j24").getMethod("b").invoke(null);
            addColors(colors, limits.getClass().getField("d").get(limits));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "label colours unavailable (j24.b().d)", failure);
        }
        if (colors.isEmpty()) {
            try {
                addColors(colors, Class.forName("mn4").getField("h").get(null));
            } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                NezumiLog.swallowedOnce(PATCH, TAG, "label colours unavailable (mn4.h)", failure);
            }
        }
        if (colors.isEmpty()) {
            Collections.addAll(colors, "#d91b1b", "#f31bc8", "#ff6905", "#fac000", "#4bc377", "#2ac5bb", "#0068ff", "#6f3fcf");
        }
        return colors;
    }

    private static void addColors(List<String> into, Object list) {
        if (!(list instanceof List)) return;
        for (Object color : (List<?>) list) if (color instanceof String && !((String) color).isEmpty()) into.add((String) color);
    }

    /** bo4.e(threadId): ids of the labels the conversation carries ({@code group_<id>} for groups); empty when unknown. */
    static Set<Integer> tagsOf(String threadId) {
        Set<Integer> ids = new HashSet<>();
        try {
            Object repository = repository();
            Method method = repository.getClass().getMethod("e", String.class);
            for (Object tag : (List<?>) method.invoke(repository, threadId)) {
                ids.add(tag.getClass().getField("a").getInt(tag));
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "conversation labels unavailable (bo4.e)", failure);
        }
        return ids;
    }

    private static boolean open(Context context, String view, Bundle extras) {
        try {
            Activity activity = ZaloEnv.activityOf(context);
            if (activity == null) activity = LabelTabs.activity();
            Class<?> navigator = Class.forName("ryc");
            if (activity == null || activity.isFinishing() || !navigator.isInstance(activity)) {
                NezumiLog.w(PATCH, TAG, "no Zalo activity to open " + view);
                return false;
            }
            navigator.getMethod("t", Class.class, Bundle.class, int.class)
                .invoke(activity, Class.forName(VIEW_PACKAGE + view), extras, SCREEN_MODE);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.w(PATCH, TAG, "cannot open " + view + " (ryc.t)", failure);
            return false;
        }
    }
}
