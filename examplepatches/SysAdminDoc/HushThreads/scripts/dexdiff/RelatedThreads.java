package dexdiff;

import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.DexFile;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MultiDexContainer;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static dexdiff.Comments.*;
import static dexdiff.Contracts.*;
import static dexdiff.Names.*;
import static dexdiff.Prints.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Hide related threads under a post. */
final class RelatedThreads {
    static final String RELATED_THREADS = "Lapp/morphe/extension/hushthreads/comments/SuggestedThreads;->relatedThreads(Ljava/util/List;)Ljava/util/List;";

    /** What the query fetching an opened post's suggested threads logs when it fails. */
    static final String RELATED_THREADS_QUERY_FAILED = "Permalink chaining query failed";

    /**
     * Hide suggested users on an opened post: the reply parser hands relatedThreads() the list it
     * just read off the answer, once, right after that read's move-result-object, and walks what
     * comes back in the same register. Since 455 the suggested threads also come from a query of
     * their own: its emit, the one logging its failure, builds an answer and hands it on, and the one
     * collector whose emit first casts to that answer hands relatedThreads() the answer's List right
     * after its iget-object, keeping what comes back in the same register. Checked where this build's
     * extension carries the call; an older one has none, and a build without that query has the
     * parser's call alone.
     */
    static void featureRelatedThreads(Map<String, List<Method>> clean, Map<String, List<Method>> patched,
            File cleanApk) throws Exception {
        if (!patched.containsKey(RELATED_THREADS)) return;
        Method parser = featureRepliesParser(clean);
        List<Method> emits = new ArrayList<>();
        MultiDexContainer<? extends DexFile> dex = DexFileFactory.loadDexContainer(cleanApk, Opcodes.getDefault());
        for (String entry : dex.getDexEntryNames()) for (ClassDef cd : dex.getEntry(entry).getDexFile().getClasses()) {
            if (cd.getType().startsWith(OWN)) continue;
            for (Method m : cd.getMethods()) {
                if (m.getName().equals("emit") && m.getReturnType().equals("Ljava/lang/Object;") && m.getParameterTypes().size() == 2) emits.add(m);
            }
        }
        List<Method> queries = emits.stream().filter(m -> holds(m, RELATED_THREADS_QUERY_FAILED)).toList();
        requireFeature(queries.size() <= 1, "fetched suggested threads have " + queries.size() + " queries");
        Set<String> answers = new TreeSet<>();
        for (Method query : queries) {
            List<Instruction> body = instructions(query);
            for (int n = 0; n < body.size(); n++) {
                Instruction i = body.get(n);
                if (i.getOpcode() != Opcode.INVOKE_INTERFACE && i.getOpcode() != Opcode.INVOKE_INTERFACE_RANGE) continue;
                if (!(((ReferenceInstruction) i).getReference() instanceof MethodReference call) || !call.getName().equals("emit")
                        || call.getParameterTypes().size() != 2 || !call.getReturnType().equals("Ljava/lang/Object;")) continue;
                int[] passed = invokeRegisters(i);
                if (passed.length < 2) continue;
                for (int back = n - 1; back >= 0; back--) {
                    Instruction w = body.get(back);
                    if (!w.getOpcode().setsRegister() || !(w instanceof OneRegisterInstruction) || registerA(w) != passed[1]) continue;
                    if (w.getOpcode() == Opcode.NEW_INSTANCE) answers.add(reference(w));
                    break;
                }
            }
        }
        requireFeature(queries.isEmpty() || answers.size() == 1, "fetched suggested threads' query hands on " + answers);
        List<String> collectors = new ArrayList<>();
        for (Method m : emits) {
            String cast = instructions(m).stream().filter(i -> i.getOpcode() == Opcode.CHECK_CAST).map(Support::reference).findFirst().orElse("");
            if (answers.contains(cast)) collectors.add(featureSig(m));
        }
        requireFeature(collectors.size() <= 1, "fetched suggested threads have " + collectors.size() + " collectors: " + collectors);
        Map<String, Integer> hosts = new TreeMap<>(Map.of(featureSig(parser), 1));
        for (String collector : collectors) hosts.put(collector, 1);
        featureHostCalls(patched, RELATED_THREADS, hosts);
        for (String collector : collectors) {
            String answer = instructions(featureMethod(clean, collector)).stream()
                    .filter(i -> i.getOpcode() == Opcode.CHECK_CAST).map(Support::reference).findFirst().orElse("");
            List<Instruction> fetch = instructions(featureMethod(patched, collector));
            int call = featureOne(java.util.stream.IntStream.range(0, fetch.size()).boxed()
                    .filter(n -> reference(fetch.get(n)).equals(RELATED_THREADS)).toList(), "fetched suggested threads hook");
            requireFeature(call >= 1 && isStaticInvoke(fetch.get(call).getOpcode()) && invokeRegisters(fetch.get(call)).length == 1
                    && call + 1 < fetch.size() && fetch.get(call + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT,
                    "fetched suggested threads hook doesn't take the list and hand one back");
            int threads = invokeRegisters(fetch.get(call))[0];
            Instruction read = fetch.get(call - 1);
            requireFeature(!answer.isEmpty() && read.getOpcode() == Opcode.IGET_OBJECT && registerA(read) == threads
                    && registerA(fetch.get(call + 1)) == threads && reference(read).startsWith(answer + "->")
                    && reference(read).endsWith(":Ljava/util/List;"),
                    "fetched suggested threads hook isn't on the List " + collector + " just read off its answer");
        }
        List<Instruction> body = instructions(featureMethod(patched, featureSig(parser)));
        int at = featureOne(java.util.stream.IntStream.range(0, body.size()).boxed()
                .filter(n -> reference(body.get(n)).equals(RELATED_THREADS)).toList(), "suggested threads hook");
        requireFeature(at >= 2 && isStaticInvoke(body.get(at).getOpcode()) && invokeRegisters(body.get(at)).length == 1
                && at + 1 < body.size() && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT,
                "suggested threads hook doesn't take the list and hand one back");
        int list = invokeRegisters(body.get(at))[0];
        requireFeature(body.get(at - 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && registerA(body.get(at - 1)) == list
                && registerA(body.get(at + 1)) == list && reference(body.get(at - 2)).startsWith(REPLIES_RESPONSE + "->")
                && reference(body.get(at - 2)).endsWith("()Ljava/util/List;"),
                "suggested threads hook isn't on the list the answer's read just handed back");
    }
}
