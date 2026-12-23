package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static dexdiff.Contracts.*;
import static dexdiff.Flow.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Notification prompts and Activity suggestions. */
final class Notifications {
    /** Hide notification prompts' two questions, and the strings the patch finds Threads' prompt checks by. */
    static final String PROMPT_ACTIVITY = "Lapp/morphe/extension/hushthreads/notifications/NotificationPrompts;->activity(I)Z";
    static final String PROMPT_PROMOTION = "Lapp/morphe/extension/hushthreads/notifications/NotificationPrompts;->promotion(I)Z";
    static final String PACING_FILTER = "ThreadsReachabilityGlobalPacingFilter";
    static final String PACING_LAST_DISMISS = "THREADS_REACHABILITY_LAST_DISMISS_TIMESTAMP";
    static final String NOTIFICATION_PERMISSION = "android.permission.POST_NOTIFICATIONS";

    /**
     * Where Threads decides on a "Turn on notifications" prompt: the promotions' pacing [filter],
     * whose one return at [filterReturn] hands back the pacer's answer in [filterAnswer], and
     * Activity's check [activity], whose branch at [activityCheck] reads the answer in [activityAnswer].
     */
    record PromptSites(Method filter, int filterReturn, int filterAnswer, Method activity, int activityCheck, int activityAnswer) {}

    /**
     * Both checks, found as the patch finds them: the pacing filter is the one boolean method naming
     * [PACING_FILTER], with one question to a pacer that reads [PACING_LAST_DISMISS] and one return
     * of its answer; Activity's check is the one method reading [NOTIFICATION_PERMISSION] that asks
     * the same pacer, once, and branches on the answer right after.
     */
    static PromptSites featurePromptSites(Map<String, List<Method>> clean) {
        Method filter = featureTarget(clean, m -> !m.getDefiningClass().startsWith(OWN) && m.getReturnType().equals("Z")
                && holds(m, PACING_FILTER), "the reachability pacing filter naming \"" + PACING_FILTER + "\"");
        List<Instruction> filterBody = instructions(filter);
        List<Integer> asks = new ArrayList<>(), returns = new ArrayList<>();
        for (int k = 0; k < filterBody.size(); k++) {
            if (featureAsks(filterBody.get(k))) asks.add(k);
            if (filterBody.get(k).getOpcode() == Opcode.RETURN) returns.add(k);
        }
        requireFeature(asks.size() == 1 && returns.size() == 1, featureSig(filter) + " doesn't ask its pacer once and return once");
        MethodReference pacer = (MethodReference) ((ReferenceInstruction) filterBody.get(asks.get(0))).getReference();
        Method pacerBody = featureMethod(clean, featureSig(pacer));
        requireFeature(pacerBody.getImplementation() != null && !AccessFlags.STATIC.isSet(pacerBody.getAccessFlags())
                && holds(pacerBody, PACING_LAST_DISMISS), pacer + ", which the pacing filter asks, doesn't read \"" + PACING_LAST_DISMISS + "\"");
        int filterAnswer = featureAnswer(filterBody, asks.get(0));
        requireFeature(filterAnswer >= 0 && filterAnswer == registerA(filterBody.get(returns.get(0))),
                featureSig(filter) + " doesn't return the pacer's answer");

        java.util.function.Predicate<Instruction> asksPacer = i -> featureAsks(i)
                && ((ReferenceInstruction) i).getReference() instanceof MethodReference called
                && called.getDefiningClass().equals(pacer.getDefiningClass()) && called.getName().equals(pacer.getName());
        Method activity = featureTarget(clean, m -> !m.getDefiningClass().startsWith(OWN) && holds(m, NOTIFICATION_PERMISSION)
                && instructions(m).stream().anyMatch(asksPacer),
                "Activity's notification prompt check, reading \"" + NOTIFICATION_PERMISSION + "\" and asking the pacer");
        List<Instruction> activityBody = instructions(activity);
        List<Integer> activityAsks = new ArrayList<>();
        for (int k = 0; k < activityBody.size(); k++) if (asksPacer.test(activityBody.get(k))) activityAsks.add(k);
        requireFeature(activityAsks.size() == 1, featureSig(activity) + " asks the pacer " + activityAsks.size() + " times, not once");
        int ask = activityAsks.get(0), activityAnswer = featureAnswer(activityBody, ask);
        Instruction branch = ask + 2 < activityBody.size() ? activityBody.get(ask + 2) : null;
        requireFeature(activityAnswer >= 0 && branch != null && (branch.getOpcode() == Opcode.IF_EQZ || branch.getOpcode() == Opcode.IF_NEZ)
                && registerA(branch) == activityAnswer, featureSig(activity) + " doesn't branch on the pacer's answer right after asking");
        return new PromptSites(filter, returns.get(0), filterAnswer, activity, ask + 2, activityAnswer);
    }

    /**
     * Hide notification prompts hands each answer to the extension right where Threads acts on it:
     * at Activity's branch on the pacer's answer, which every path into that branch reaches first,
     * and at the pacing filter's one return. Each puts the extension's answer back in the answer's
     * own register. Nothing else in the host asks.
     */
    static void featureNotificationPrompts(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        PromptSites sites = featurePromptSites(clean);
        System.out.println("[diff] threads-feature hideNotificationPrompts: the pacing filter is " + featureSig(sites.filter())
                + ", Activity's check " + featureSig(sites.activity()));
        featureBody(sites.filter(), featureMethod(patched, featureSig(sites.filter())), 0,
                Map.of(sites.filterReturn(), sites.filterAnswer()), PROMPT_PROMOTION);
        featureBody(sites.activity(), featureMethod(patched, featureSig(sites.activity())), 0,
                Map.of(sites.activityCheck(), sites.activityAnswer()), PROMPT_ACTIVITY);
        featureHostCalls(patched, PROMPT_PROMOTION, Map.of(featureSig(sites.filter()), 1));
        featureHostCalls(patched, PROMPT_ACTIVITY, Map.of(featureSig(sites.activity()), 1));
    }

    /** Left out, both checks are as Threads shipped them and nothing in the host asks the extension. */
    static void featureOmittedNotificationPrompts(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, PROMPT_PROMOTION, Map.of());
        featureHostCalls(patched, PROMPT_ACTIVITY, Map.of());
        PromptSites sites = featurePromptSites(clean);
        featureShipped(patched, sites.filter());
        featureShipped(patched, sites.activity());
    }

    /** Hide Activity suggestions: the extension's list filter and name read, and what its sites are found by. */
    static final String ACTIVITY_SUGGESTIONS = "Lapp/morphe/extension/hushthreads/notifications/ActivitySuggestions;->";
    static final String ACTIVITY_ENTRIES = ACTIVITY_SUGGESTIONS + "entries(Ljava/util/List;)Ljava/util/List;";
    static final String ACTIVITY_ENTRY_NAME = ACTIVITY_SUGGESTIONS + "entryName(Ljava/lang/Object;)Ljava/lang/String;";
    static final String ACTIVITY_USE_CASE = "Lcom/instagram/barcelona/activityfeed/usecase/ActivityFeedUseCase;";
    static final String ACTIVITY_PENDING_REPLY = "text_post_app_pending_reply_approval";

    /** Activity's use case method, the instruction after each read of a list with the list's register, and an entry's name field. */
    record ActivitySites(Method builder, Map<Integer, Integer> lists, FieldReference name) {}

    /** The instruction after each read of a list off [m]'s second parameter, the server's answer, with the list's register. */
    static Map<Integer, Integer> featureActivityLists(Method m) {
        Map<Integer, Integer> lists = new TreeMap<>();
        List<String> parameters = featureParams(m);
        if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) || parameters.size() < 2 || !parameters.get(0).equals(ACTIVITY_USE_CASE)) return lists;
        List<Instruction> body = instructions(m);
        for (int k = 0; k < body.size(); k++) {
            if (body.get(k).getOpcode() != Opcode.IGET_OBJECT) continue;
            FieldReference read = (FieldReference) ((ReferenceInstruction) body.get(k)).getReference();
            if (read.getDefiningClass().equals(parameters.get(1)) && read.getType().equals("Ljava/util/List;")) lists.put(k + 1, registerA(body.get(k)));
        }
        return lists;
    }

    /**
     * Both of Activity's sites, found as the patch finds them: the use case's one method reading
     * three lists off the server's answer, and the name field the coroutine it makes compares with
     * the pending replies' kind.
     */
    static ActivitySites featureActivitySites(Map<String, List<Method>> clean) {
        List<Method> builders = new ArrayList<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (m.getDefiningClass().equals(ACTIVITY_USE_CASE) && !featureActivityLists(m).isEmpty()) builders.add(m);
        }
        Method builder = featureOne(builders, "the method of " + ACTIVITY_USE_CASE + " that reads the answer's lists");
        Map<Integer, Integer> lists = featureActivityLists(builder);
        List<Instruction> body = instructions(builder);
        Set<String> fields = new TreeSet<>(), made = new TreeSet<>();
        for (int after : lists.keySet()) fields.add(reference(body.get(after - 1)));
        requireFeature(fields.size() == 3, featureSig(builder) + " reads " + fields.size() + " lists off the answer, not 3");
        for (Instruction i : body) if (i.getOpcode() == Opcode.NEW_INSTANCE) made.add(reference(i));

        Map<String, FieldReference> names = new TreeMap<>();
        for (Method m : featureHolders(clean, ACTIVITY_PENDING_REPLY)) {
            if (!made.contains(m.getDefiningClass())) continue;
            List<Instruction> drawer = instructions(m);
            for (int k = 1; k + 1 < drawer.size(); k++) {
                if (!(drawer.get(k) instanceof ReferenceInstruction)
                        || !(((ReferenceInstruction) drawer.get(k)).getReference() instanceof StringReference)
                        || !((StringReference) ((ReferenceInstruction) drawer.get(k)).getReference()).getString().equals(ACTIVITY_PENDING_REPLY)) continue;
                Instruction read = drawer.get(k - 1), compare = drawer.get(k + 1);
                requireFeature(read.getOpcode() == Opcode.IGET_OBJECT && reference(compare).equals("Ljava/lang/String;->equals(Ljava/lang/Object;)Z"),
                        featureSig(m) + " doesn't compare an entry's name with " + ACTIVITY_PENDING_REPLY);
                FieldReference name = (FieldReference) ((ReferenceInstruction) read).getReference();
                requireFeature(name.getType().equals(FEATURE_STRING), "an Activity entry's name isn't a String: " + name);
                names.put(name.toString(), name);
            }
        }
        return new ActivitySites(builder, lists, featureOne(new ArrayList<>(names.values()), "the name field of an Activity entry"));
    }

    /**
     * Hide Activity suggestions: each list goes to the extension right after it's read off the
     * server's answer and comes back into its own register, and the extension's read of an entry's
     * name is written against Threads' entry class. Nothing else in Threads asks.
     */
    static void featureActivitySuggestions(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        ActivitySites sites = featureActivitySites(clean);
        String builder = featureSig(sites.builder());
        System.out.println("[diff] threads-feature hideActivitySuggestions: " + builder + " hands over " + sites.lists().size()
                + " lists, and an entry's name is " + sites.name());
        featureBody(sites.builder(), featureMethod(patched, builder), 0, sites.lists(), ACTIVITY_ENTRIES);
        featureHostCalls(patched, ACTIVITY_ENTRIES, Map.of(builder, sites.lists().size()));
        featureStubReads(patched, ACTIVITY_ENTRY_NAME, sites.name().getDefiningClass(), List.of());
        List<String> read = new ArrayList<>();
        for (Instruction i : instructions(featureMethod(patched, ACTIVITY_ENTRY_NAME))) if (i.getOpcode() == Opcode.IGET_OBJECT) read.add(reference(i));
        requireFeature(read.equals(List.of(sites.name().toString())), ACTIVITY_ENTRY_NAME + " reads " + read + ", not " + sites.name());
    }

    /** Left out, Activity's lists are as Threads shipped them and the extension's name read is empty. */
    static void featureOmittedActivitySuggestions(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, ACTIVITY_ENTRIES, Map.of());
        featureStubShipped(patched, ACTIVITY_ENTRY_NAME);
        featureShipped(patched, featureActivitySites(clean).builder());
    }
}
