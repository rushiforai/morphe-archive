package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Hide suggested people when sharing. */
final class ShareSuggestions {
    /** Hide suggested people when sharing: the extension's filter, its check for a person, and the share sheet's own data classes. */
    static final String SHARE_SUGGESTIONS = "Lapp/morphe/extension/hushthreads/share/ShareSuggestions;->";
    static final String SHARE_PEOPLE = SHARE_SUGGESTIONS + "people(Ljava/lang/Iterable;)Ljava/lang/Iterable;";
    static final String SHARE_IS_PERSON = SHARE_SUGGESTIONS + "isPerson(Ljava/lang/Object;)Z";
    static final String SHARE_DATA = "Lcom/instagram/barcelona/share/data/messaging/";
    /** What Threads' disk cache of the share sheet's list writes a person's entry down as. */
    static final String SHARE_CACHED_PERSON = "threads_user";

    /** The method merging the share sheet's list, and its call that copies the list right before the return, with the list's register. */
    record ShareSite(Method merging, int copy, int list) {}

    /** The merging method, found as the patch finds it: the repository's static method handed all three sessions. */
    static ShareSite featureShareSite(Map<String, List<Method>> clean) {
        Method merging = featureTarget(clean, m -> m.getDefiningClass().equals(SHARE_DATA + "MessageCandidatesSuggestionsRepository;")
                && AccessFlags.STATIC.isSet(m.getAccessFlags()) && featureParams(m).containsAll(List.of(SHARE_DATA + "FreshnessBoostSession;",
                        SHARE_DATA + "RecentTargetPromotionSession;", SHARE_DATA + "TrendChatPromotionSession;")),
                "the method that merges the share sheet's list");
        List<Instruction> body = instructions(merging);
        List<Integer> copies = new ArrayList<>();
        for (int k = 0; k + 2 < body.size(); k++) {
            if (body.get(k).getOpcode() == Opcode.INVOKE_STATIC && reference(body.get(k)).contains("(Ljava/lang/Iterable;)L")
                    && body.get(k + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && body.get(k + 2).getOpcode() == Opcode.RETURN_OBJECT
                    && registerA(body.get(k + 1)) == registerA(body.get(k + 2))) copies.add(k);
        }
        int copy = featureOne(copies, "the copy of the merged list " + featureSig(merging) + " returns");
        return new ShareSite(merging, copy, invokeRegisters(body.get(copy))[0]);
    }

    /**
     * The class of a person on the share sheet. Threads' disk cache casts an entry to it right after
     * writing its kind down, a place the patch doesn't read.
     */
    static String featureSharePerson(Map<String, List<Method>> clean) {
        Method writer = featureTarget(clean, m -> m.getDefiningClass().equals(SHARE_DATA + "ShareSheetNullStateDiskCache;")
                && !featureParams(m).isEmpty() && featureParams(m).get(0).equals("Ljava/util/List;") && holds(m, SHARE_CACHED_PERSON),
                "the method that writes the share sheet's list to disk");
        boolean named = false;
        for (Instruction i : instructions(writer)) {
            if (i instanceof ReferenceInstruction && ((ReferenceInstruction) i).getReference() instanceof StringReference
                    && ((StringReference) ((ReferenceInstruction) i).getReference()).getString().equals(SHARE_CACHED_PERSON)) named = true;
            else if (named && i.getOpcode() == Opcode.CHECK_CAST) return reference(i);
        }
        throw new IllegalArgumentException(featureSig(writer) + " casts nothing after writing " + SHARE_CACHED_PERSON);
    }

    /**
     * Hide suggested people when sharing: the merged list goes to the extension right before it's
     * copied and returned and comes back into its own register, and the extension's check asks for
     * a person's class and nothing else. Nothing else in Threads asks.
     */
    static void featureShareSuggestions(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        ShareSite site = featureShareSite(clean);
        String merging = featureSig(site.merging()), person = featureSharePerson(clean);
        System.out.println("[diff] threads-feature hideShareSuggestions: " + merging + " hands over its list, and a person is " + person);
        featureBody(site.merging(), featureMethod(patched, merging), 0, Map.of(site.copy(), site.list()), SHARE_PEOPLE);
        featureHostCalls(patched, SHARE_PEOPLE, Map.of(merging, 1));
        List<Instruction> check = instructions(featureMethod(patched, SHARE_IS_PERSON));
        requireFeature(featureRuns(check, List.of(Opcode.INSTANCE_OF, Opcode.RETURN)) && reference(check.get(0)).equals(person)
                && registerA(check.get(0)) == registerA(check.get(1)), SHARE_IS_PERSON + " doesn't answer whether its argument is a " + person);
    }

    /** Left out, the merging is as Threads shipped it and the extension's check is empty. */
    static void featureOmittedShareSuggestions(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, SHARE_PEOPLE, Map.of());
        featureStubShipped(patched, SHARE_IS_PERSON);
        featureShipped(patched, featureShareSite(clean).merging());
    }
}
