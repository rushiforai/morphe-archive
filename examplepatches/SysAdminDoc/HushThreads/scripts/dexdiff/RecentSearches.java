package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static dexdiff.Flow.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Don't save recent searches. */
final class RecentSearches {
    /** Don't save recent searches: the extension's question, and the strings, kept class and list calls its three sites are found by. */
    static final String KEEP_SEARCH = "Lapp/morphe/extension/hushthreads/search/RecentSearches;->keep()Z";
    /** The question 460's job for Recent asks. */
    static final String ALLOW_SYNC = "Lapp/morphe/extension/hushthreads/search/RecentSearches;->allowSync()Z";
    static final String REGISTER_RECENT = "fbsearch/register_recent_search_click/";
    static final List<String> REGISTER_PARAMETERS = List.of("Lcom/instagram/common/session/UserSession;", FEATURE_STRING, FEATURE_STRING, "I");
    static final String RECENT_CACHE = "RecentSearchCache", RECENT_CACHE_FAILED = "Error saving recent searches. Clearing results.";
    static final String MESSAGES_SEARCH = "Lcom/instagram/barcelona/messaging/search/data/BcnSlideSearchRepository;";
    static final String LIST_ADD_AT = "Ljava/util/List;->add(ILjava/lang/Object;)V";
    static final String ABSTRACT_LIST_ADD_AT = "Ljava/util/AbstractList;->add(ILjava/lang/Object;)V";

    /** Whether [m] takes [REGISTER_PARAMETERS] first and returns nothing. */
    static boolean featureSendsOneResult(Method m) {
        List<String> types = featureParams(m);
        return m.getReturnType().equals("V") && types.size() >= REGISTER_PARAMETERS.size()
                && types.subList(0, REGISTER_PARAMETERS.size()).equals(REGISTER_PARAMETERS);
    }

    /** Whether [m] makes its class from the session alone. */
    static boolean featureFromSession(Method m) {
        return m.getName().equals("<init>") && featureParams(m).equals(REGISTER_PARAMETERS.subList(0, 1));
    }

    /** The types [m] makes. */
    static Set<String> featureMakes(Method m) {
        Set<String> made = new TreeSet<>();
        for (Instruction i : instructions(m)) if (i.getOpcode() == Opcode.NEW_INSTANCE) made.add(reference(i));
        return made;
    }

    /**
     * Where 460's job for Recent starts. The one other method sending [REGISTER_RECENT] is a lambda
     * for the searches saved on the phone. The uploader is made from the session alone and makes that
     * lambda. The job is made from the session alone, makes the uploader and has an onAppForegrounded,
     * and it starts in its one static method that takes the job, returns nothing and reads the uploader.
     */
    static Method featureSavedSearchSync(Map<String, List<Method>> clean) {
        String lambda = featureOne(featureHolders(clean, REGISTER_RECENT).stream().filter(m -> !featureSendsOneResult(m)).toList(),
                "the method sending \"" + REGISTER_RECENT + "\" for the searches saved on the phone,").getDefiningClass();
        Map<String, Set<String>> makes = new TreeMap<>();
        Set<String> foregrounded = new TreeSet<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (featureFromSession(m)) makes.put(m.getDefiningClass(), featureMakes(m));
            if (m.getName().equals("onAppForegrounded")) foregrounded.add(m.getDefiningClass());
        }
        Set<String> uploaders = new TreeSet<>(), jobs = new TreeSet<>();
        makes.forEach((type, made) -> { if (made.contains(lambda)) uploaders.add(type); });
        makes.forEach((type, made) -> { if (foregrounded.contains(type) && made.stream().anyMatch(uploaders::contains)) jobs.add(type); });
        return featureTarget(clean, m -> jobs.contains(m.getDefiningClass()) && AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("V") && featureParams(m).equals(List.of(m.getDefiningClass()))
                && instructions(m).stream().anyMatch(i -> i instanceof ReferenceInstruction named
                        && named.getReference() instanceof FieldReference field && uploaders.contains(field.getType())),
                "the start of the job that syncs recent searches");
    }

    /**
     * The three writes Don't save recent searches stops first thing, found as the patch finds them: the
     * method sending [REGISTER_RECENT] for a result you open; the recent searches cache's add, in the one class holding both
     * [RECENT_CACHE] and [RECENT_CACHE_FAILED], the instance (Object)V method putting the entry at
     * the top of its list; and the messages search's add in [MESSAGES_SEARCH], its one instance void
     * method doing the same.
     */
    static List<Method> featureSearchSites(Map<String, List<Method>> clean) {
        Method register = featureOne(featureHolders(clean, REGISTER_RECENT).stream().filter(RecentSearches::featureSendsOneResult).toList(),
                "the method sending \"" + REGISTER_RECENT + "\" for a result you open,");
        Set<String> caches = new TreeSet<>();
        for (Method m : featureHolders(clean, RECENT_CACHE_FAILED)) caches.add(m.getDefiningClass());
        Set<String> named = new TreeSet<>();
        for (Method m : featureHolders(clean, RECENT_CACHE)) named.add(m.getDefiningClass());
        caches.retainAll(named);
        String cache = featureOne(new ArrayList<>(caches), "the recent searches cache holding \"" + RECENT_CACHE + "\" and \"" + RECENT_CACHE_FAILED + "\",");
        Method cacheAdd = featureTarget(clean, m -> m.getDefiningClass().equals(cache) && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("V") && featureParams(m).equals(List.of("Ljava/lang/Object;"))
                && !callSites(m, LIST_ADD_AT).isEmpty(), "the recent searches cache's add");
        Method messagesAdd = featureTarget(clean, m -> m.getDefiningClass().equals(MESSAGES_SEARCH) && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("V") && !callSites(m, ABSTRACT_LIST_ADD_AT).isEmpty(), "the messages search's add");
        return List.of(register, cacheAdd, messagesAdd);
    }

    /**
     * Don't save recent searches asks first thing in each of the three, into v0, and returns on a no
     * before anything is sent or saved. The job that sends the phone's searches and then swaps the
     * list for the servers' asks its own question the same way. Nothing else in the host asks either.
     */
    static void featureRecentSearches(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        Map<String, Integer> asked = new TreeMap<>();
        for (Method stock : featureSearchSites(clean)) {
            featureAsksFirst(patched, stock, KEEP_SEARCH);
            asked.put(featureSig(stock), 1);
        }
        Method sync = featureSavedSearchSync(clean);
        featureAsksFirst(patched, sync, ALLOW_SYNC);
        System.out.println("[diff] threads-feature dontSaveRecentSearches: asked in " + asked.keySet() + ", and before the sync in " + featureSig(sync));
        featureHostCalls(patched, KEEP_SEARCH, asked);
        featureHostCalls(patched, ALLOW_SYNC, Map.of(featureSig(sync), 1));
    }

    private static void featureAsksFirst(Map<String, List<Method>> patched, Method stock, String question) {
        String signature = featureSig(stock);
        FeatureInsert ask = featureAskFirst(signature, question, Opcode.IF_NEZ, List.of(Opcode.RETURN_VOID));
        featureBody(stock, featureMethod(patched, signature), 0, Map.of(), "", null, Map.of(0, ask));
    }

    /** Left out, the three and the job are as Threads shipped them and nothing in the host asks the extension. */
    static void featureOmittedRecentSearches(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, KEEP_SEARCH, Map.of());
        featureHostCalls(patched, ALLOW_SYNC, Map.of());
        for (Method stock : featureSearchSites(clean)) featureShipped(patched, stock);
        featureShipped(patched, featureSavedSearchSync(clean));
    }
}
