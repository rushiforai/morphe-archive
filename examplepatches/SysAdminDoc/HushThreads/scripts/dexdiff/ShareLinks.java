package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static dexdiff.Flow.*;
import static dexdiff.Names.*;
import static dexdiff.Prints.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Sanitize sharing links. */
final class ShareLinks {
    static int ownedPermalinkStore(Method parser, Map<String, String> parents) {
        List<Instruction> body = instructions(parser);
        Set<Integer> stores = new HashSet<>();
        for (int t = 0; t < body.size(); t++) {
            if (!reference(body.get(t)).equals("XDTPermalinkResponse")) continue;
            int nameRegister = ((OneRegisterInstruction) body.get(t)).getRegisterA();
            for (int n = t + 1; n < body.size(); n++) {
                if (body.get(n).getOpcode() != Opcode.NEW_INSTANCE) continue;
                String owner = reference(body.get(n));
                Set<String> constructorOwners = new HashSet<>();
                String ancestor = owner;
                while (ancestor != null && constructorOwners.size() < 20 && constructorOwners.add(ancestor)) ancestor = parents.get(ancestor);
                Set<Integer> aliases = new HashSet<>(Set.of(((OneRegisterInstruction) body.get(n)).getRegisterA()));
                boolean named = false, nameAlive = true;
                for (int k = t + 1; k <= n; k++) if (body.get(k).getOpcode().setsRegister()
                        && (((OneRegisterInstruction) body.get(k)).getRegisterA() == nameRegister
                        || body.get(k).getOpcode().setsWideRegister() && ((OneRegisterInstruction) body.get(k)).getRegisterA() == nameRegister - 1)) nameAlive = false;
                for (int k = n + 1; k < body.size() && !aliases.isEmpty(); k++) {
                    Instruction i = body.get(k);
                    if (i instanceof OffsetInstruction || !i.getOpcode().canContinue()) break;
                    if ((i.getOpcode() == Opcode.INVOKE_DIRECT || i.getOpcode() == Opcode.INVOKE_DIRECT_RANGE)
                            && ((ReferenceInstruction) i).getReference() instanceof MethodReference) {
                        MethodReference call = (MethodReference) ((ReferenceInstruction) i).getReference();
                        int[] registers = invokeRegisters(i);
                        int word = 1;
                        for (CharSequence p : call.getParameterTypes()) {
                            if (call.getName().equals("<init>") && constructorOwners.contains(call.getDefiningClass())
                                    && call.getReturnType().equals("V") && aliases.contains(registers[0]) && nameAlive
                                    && p.toString().equals("Ljava/lang/String;") && registers[word] == nameRegister) named = true;
                            word += slots(p.toString());
                        }
                    }
                    if (named && i.getOpcode() == Opcode.IPUT_OBJECT) {
                        FieldReference field = (FieldReference) ((ReferenceInstruction) i).getReference();
                        if (field.getDefiningClass().equals(owner) && field.getType().equals("Ljava/lang/String;")
                                && aliases.contains(((TwoRegisterInstruction) i).getRegisterB())) stores.add(k);
                    }
                    if (i.getOpcode().setsRegister()) {
                        int dest = ((OneRegisterInstruction) i).getRegisterA();
                        boolean carries = (i.getOpcode() == Opcode.MOVE_OBJECT || i.getOpcode() == Opcode.MOVE_OBJECT_FROM16
                                || i.getOpcode() == Opcode.MOVE_OBJECT_16) && aliases.contains(((TwoRegisterInstruction) i).getRegisterB());
                        if (i.getOpcode() == Opcode.CHECK_CAST) carries = aliases.contains(dest);
                        aliases.remove(dest);
                        if (i.getOpcode().setsWideRegister()) aliases.remove(dest + 1);
                        if (carries) aliases.add(dest);
                        if (dest == nameRegister || i.getOpcode().setsWideRegister() && dest + 1 == nameRegister) nameAlive = false;
                    }
                }
            }
        }
        requireFeature(stores.size() == 1, "permalink has " + stores.size() + " owned String stores");
        return stores.iterator().next();
    }

    static void featureLinks(Map<String, List<Method>> clean, Map<String, List<Method>> patched, Map<String, String> parents) {
        Method parser = featureTarget(clean, m -> m.getName().equals("unsafeParseFromJson")
                && m.getReturnType().equals("Ljava/lang/Object;") && holds(m, "permalink", "XDTPermalinkResponse"), "permalink parser");
        int store = ownedPermalinkStore(parser, parents);
        int link = ((TwoRegisterInstruction) instructions(parser).get(store)).getRegisterA();
        featureBody(parser, featureMethod(patched, featureSig(parser)), 0, Map.of(store, link), CLEAN_LINK);
        featureHostCalls(patched, CLEAN_LINK, Map.of(featureSig(parser), 1));

        // The share sheet's fetch reads that link through the response's getter of the same field,
        // and each read is followed by the post's code and author's name going to the extension.
        FieldReference field = (FieldReference) ((ReferenceInstruction) instructions(parser).get(store)).getReference();
        Set<String> chain = new HashSet<>();
        for (String type = field.getDefiningClass(); type != null && chain.add(type); type = parents.get(type)) { }
        Set<String> owners = new HashSet<>(chain);
        for (String type : chain) owners.addAll(INTERFACES.getOrDefault(type, List.of()));
        Set<String> getters = new HashSet<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (chain.contains(m.getDefiningClass()) && m.getParameterTypes().isEmpty() && m.getReturnType().equals("Ljava/lang/String;")
                    && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.IGET_OBJECT && reference(i).equals(field.toString()))) {
                getters.add(m.getName());
            }
        }
        // The network-only fetch also names itas-android on 451. Its caller owns the resume state.
        // Old synthetic fixtures have one labelled fetch and no coroutine prologue.
        FeaturePostReads postReads = featurePostReads();
        String media = postReads.post().type();
        List<Method> labelledFetches = clean.values().stream().flatMap(List::stream).filter(m ->
                m.getDefiningClass().equals(PERMALINK_REPOSITORY) && m.getReturnType().equals("Ljava/lang/Object;")
                && m.getParameterTypes().size() == 4 && m.getParameterTypes().get(1).toString().equals(media)
                && holds(m, "itas-android")).toList();
        List<Method> resumedFetches = labelledFetches.stream()
                .filter(m -> holds(m, "call to 'resume' before 'invoke' with coroutine")).toList();
        Method fetch = featureOne(resumedFetches.isEmpty() ? labelledFetches : resumedFetches, "post link fetch");
        List<Instruction> body = instructions(fetch);
        List<Integer> reads = linkReads(body, owners, getters);
        requireFeature(!reads.isEmpty(), "post link fetch never reads the permalink");
        List<Integer> posts = new ArrayList<>();
        for (int k = reads.get(reads.size() - 1); k < body.size(); k++) {
            if (body.get(k).getOpcode() == Opcode.IPUT_OBJECT && ((FieldReference) ((ReferenceInstruction) body.get(k)).getReference()).getType().equals(media)) posts.add(k);
        }
        requireFeature(posts.size() == 1, "post link fetch stores " + posts.size() + " posts with the link");
        int post = ((TwoRegisterInstruction) body.get(posts.get(0))).getRegisterA();
        FeatureFlow fetchFlow = new FeatureFlow(fetch);
        Map<Integer, FeatureBlock> blocks = new HashMap<>();
        for (int read : reads) {
            int value = ((OneRegisterInstruction) body.get(read + 1)).getRegisterA();
            blocks.put(read + 2, (now, at) -> featureLowLink(now, at, value, fetchFlow, read + 2, "post link hook",
                    (from, low) -> featureFetchLink(postReads, POST_LINK, now, from, low, post, fetchFlow, read + 2)));
        }
        featureBody(fetch, featureMethod(patched, featureSig(fetch)), 0, Map.of(), POST_LINK, null, blocks);

        // Copy link and the other rows read the link themselves, in an object that holds its post
        // in one post field. Each read is followed by the post out of that field, then the same hook.
        Map<String, List<String>> postFields = new HashMap<>();
        for (List<ClassDef> found : CLEAN_CLASSES.values()) for (ClassDef cd : found) {
            for (Field f : cd.getInstanceFields()) if (f.getType().equals(media)) postFields.computeIfAbsent(cd.getType(), k -> new ArrayList<>()).add(f.getName());
        }
        Map<String, Integer> calls = new HashMap<>(Map.of(featureSig(fetch), reads.size()));
        // The methods whose link stays inside Meta's apps, which have to call the other hook.
        Set<String> inApp = new HashSet<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            String type = m.getDefiningClass();
            List<String> heldPosts = postFields.getOrDefault(type, List.of());
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getImplementation() == null || heldPosts.size() != 1
                    || type.equals(PERMALINK_REPOSITORY) || type.startsWith("Lapp/morphe/extension/")) continue;
            List<Instruction> holder = instructions(m);
            List<Integer> holderReads = linkReads(holder, owners, getters);
            if (holderReads.isEmpty()) continue;
            int self = m.getImplementation().getRegisterCount() - m.getParameterTypes().size() - 1
                    - (int) m.getParameterTypes().stream().filter(p -> p.toString().equals("J") || p.toString().equals("D")).count();
            String held = type + "->" + heldPosts.get(0) + ":" + media;
            FeatureFlow holderFlow = new FeatureFlow(m);
            String holderHook = sharesInsideMeta(m) ? IN_APP_LINK : POST_LINK;
            if (holderHook.equals(IN_APP_LINK)) inApp.add(featureSig(m));
            Map<Integer, FeatureBlock> holderBlocks = new HashMap<>();
            for (int read : holderReads) {
                int value = ((OneRegisterInstruction) holder.get(read + 1)).getRegisterA();
                holderBlocks.put(read + 2, (now, at) -> featureLowLink(now, at, value, holderFlow, read + 2, "holder link hook",
                        (from, low) -> featureHolderLink(postReads, holderHook, now, from, low, self, held, holderFlow, read + 2)));
            }
            featureBody(m, featureMethod(patched, featureSig(m)), 0, Map.of(), POST_LINK, null, holderBlocks);
            calls.put(featureSig(m), holderReads.size());
        }
        requireFeature(calls.size() > 1, "nothing that holds a post reads the permalink");

        // Send, WhatsApp status or Instagram story, and WhatsApp quick sends read the link in a
        // coroutine that has let go of its post. The post goes to the extension against the
        // coroutine before the wait, and comes back out for the same hook after each read.
        Map<String, Integer> remembers = new TreeMap<>(), recalls = new TreeMap<>(), stories = new TreeMap<>();
        boolean fetcher = false;
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            String type = m.getDefiningClass();
            if (m.getImplementation() == null || calls.containsKey(featureSig(m)) || type.equals(PERMALINK_REPOSITORY)
                    || type.startsWith("Lapp/morphe/extension/")) continue;
            List<Instruction> stock = instructions(m);
            List<Integer> stockReads = linkReads(stock, owners, getters);
            if (stockReads.isEmpty()) continue;
            List<Integer> fetches = new ArrayList<>();
            for (int k = 0; k < stock.size(); k++) if (plainFetch(stock.get(k), fetch)) fetches.add(k);
            int self = m.getImplementation().getRegisterCount() - 2;
            FeatureFlow resumedFlow = new FeatureFlow(m);
            Map<Integer, FeatureBlock> resumed = new HashMap<>();
            List<Integer> recalled = stockReads;
            String resumedHook = sharesInsideMeta(m) ? IN_APP_LINK : POST_LINK;
            final int key, recall;
            if (!fetches.isEmpty()) {
                // The receiver, then the four arguments: the post is the second and the continuation the last.
                key = invokeRegisters(stock.get(fetches.get(0)))[4];
                recall = key;
                for (int call : fetches) {
                    int[] arguments = invokeRegisters(stock.get(call));
                    requireFeature(arguments[4] == key, featureSig(m) + " hands the plain fetch more than one continuation");
                    resumed.put(call, (now, at) -> featureObjectPair(REMEMBER_POST, now, at, key, arguments[2], resumedFlow, call));
                }
                fetcher = true;
            } else if (m.getName().equals("invokeSuspend") && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                    && m.getParameterTypes().size() == 1 && m.getParameterTypes().get(0).toString().equals("Ljava/lang/Object;")
                    && m.getReturnType().equals("Ljava/lang/Object;")) {
                if (featureHandsLinkStraightBack(resumedFlow, stockReads, type)) {
                    featureStoryLink(clean, m, featureMethod(patched, featureSig(m)), resumedFlow, stockReads, self);
                    remembers.put(featureSig(m), 1);
                    stories.put(featureSig(m), stockReads.size());
                    continue;
                }
                List<Integer> ownCasts = java.util.stream.IntStream.range(1, stock.size()).boxed()
                        .filter(cast -> ownPostCast(resumedFlow, cast, self, type)).toList();
                Set<Integer> postCasts = new TreeSet<>();
                Map<Integer, Integer> castAfter = new TreeMap<>();
                for (int read : stockReads) {
                    List<Integer> casts = ownCasts.stream()
                            .filter(cast -> cast < read && !resumedFlow.reachableWithoutEdge(read, cast, cast + 1)).toList();
                    if (casts.isEmpty()) {
                        castAfter.put(read, featureCastAfterRead(resumedFlow, ownCasts, read, featureSig(m)));
                    } else {
                        postCasts.add(featureOne(casts, featureSig(m) + " own post cast completed on every path to link read " + read));
                    }
                }
                recalled = stockReads.stream().filter(read -> !castAfter.containsKey(read)).toList();
                key = postCasts.isEmpty() ? -1 : featureOne(postCasts.stream().map(cast -> ((TwoRegisterInstruction) stock.get(cast - 1)).getRegisterB())
                        .distinct().toList(), featureSig(m) + " coroutine field receiver");
                for (int cast : postCasts) {
                    requireFeature(resumedFlow.parameterOnEveryPath(cast + 1, key, self),
                            featureSig(m) + " loses its coroutine alias before remembering the post");
                    int kept = registerA(stock.get(cast));
                    resumed.put(cast + 1, (now, at) -> featureObjectPair(REMEMBER_POST, now, at, key, kept, resumedFlow, cast + 1));
                }
                // 459's Share to Instagram reads the link a few instructions before it casts its post.
                // There the hook waits for the cast and takes the post the cast just made, and a branch
                // to the instruction after the cast skips it, since that one came with no link.
                for (Map.Entry<Integer, Integer> later : castAfter.entrySet()) {
                    int read = later.getKey(), cast = later.getValue();
                    requireFeature(!resumed.containsKey(cast + 1), featureSig(m) + " hooks the cast at " + cast + " twice");
                    int value = registerA(stock.get(read + 1)), made = registerA(stock.get(cast));
                    resumed.put(cast + 1, (FeatureInsert) (now, at) -> featureLowLink(now, at, value, resumedFlow, cast + 1, "after-cast link hook",
                            (from, low) -> featureFetchLink(postReads, resumedHook, now, from, low, made, resumedFlow, cast + 1)));
                }
                // The recall goes through this itself: 452 reuses the alias for an instance-of
                // between the cast and the read.
                recall = self;
                for (int read : stockReads) requireFeature(resumedFlow.parameterOnEveryPath(read + 2, self, self),
                        featureSig(m) + " lets go of this before recalling the post");
            } else {
                continue;
            }
            int remembered = (int) resumed.values().stream().filter(block -> !(block instanceof FeatureInsert)).count();
            if (remembered > 0) remembers.put(featureSig(m), remembered);
            for (int read : recalled) {
                int value = registerA(stock.get(read + 1));
                requireFeature(!resumed.containsKey(read + 2), featureSig(m) + " hooks instruction " + (read + 2) + " twice");
                resumed.put(read + 2, (now, at) -> featureLowLink(now, at, value, resumedFlow, read + 2, "resumed link hook",
                        (from, low) -> featureResumeLink(postReads, resumedHook, now, from, low, recall, resumedFlow, read + 2)));
            }
            featureBody(m, featureMethod(patched, featureSig(m)), 0, Map.of(), POST_LINK, null, resumed);
            if (!recalled.isEmpty()) recalls.put(featureSig(m), recalled.size());
            calls.put(featureSig(m), stockReads.size());
            if (resumedHook.equals(IN_APP_LINK)) inApp.add(featureSig(m));
        }
        requireFeature(fetcher, "nothing outside a holder hands the plain fetch a post and reads the permalink");
        Map<String, Integer> inAppCalls = new TreeMap<>(calls);
        inAppCalls.keySet().retainAll(inApp);
        calls.keySet().removeAll(inApp);
        featureHostCalls(patched, POST_LINK, calls);
        requireFeature(inAppCalls.size() == 3, "expected Send, the story share and Share to Instagram to keep Threads' address, found " + inAppCalls.keySet());
        featureHostCalls(patched, IN_APP_LINK, inAppCalls);
        requireFeature(!stories.isEmpty(), "nothing reads a post's link with only the server's record of the post, so an Instagram story would keep the short link");
        featureHostCalls(patched, STORY_LINK, stories);
        featureHostCalls(patched, REMEMBER_POST, remembers);
        featureHostCalls(patched, REMEMBERED_POST, recalls);
    }

    /**
     * The story route [stock], which has only a server record of the post. Just before its one call to
     * the link request's builder, the record's post ID goes to the extension against the coroutine,
     * read with the field and helper the builder itself reads it with. After each of [reads] the link
     * goes to [STORY_LINK] with the coroutine, and the answer takes the link's place.
     */
    static void featureStoryLink(Map<String, List<Method>> clean, Method stock, Method patched, FeatureFlow flow, List<Integer> reads, int self) {
        String where = featureSig(stock);
        List<Instruction> body = instructions(stock);
        Method builder = featureTarget(clean, m -> holds(m, LINK_REQUEST), "link request builder");
        List<Instruction> steps = instructions(builder);
        int address = 0;
        while (!reference(steps.get(address)).equals(LINK_REQUEST)) address++;
        int locals = featureParameterRegister(builder, 0);
        List<Integer> asked = new ArrayList<>();
        for (int k = 1; k < address; k++) {
            if (steps.get(k).getOpcode() == Opcode.INVOKE_STATIC && steps.get(k - 1).getOpcode() == Opcode.IGET_OBJECT
                    && ((TwoRegisterInstruction) steps.get(k - 1)).getRegisterB() >= locals
                    && Arrays.equals(invokeRegisters(steps.get(k)), new int[]{registerA(steps.get(k - 1))})
                    && reference(steps.get(k)).endsWith(")Ljava/lang/String;")) asked.add(k);
        }
        int ask = featureOne(asked, featureSig(builder) + " read of the post's ID");
        String field = reference(steps.get(ask - 1)), reader = reference(steps.get(ask));
        int argument = ((TwoRegisterInstruction) steps.get(ask - 1)).getRegisterB() - locals;
        requireFeature(builder.getParameterTypes().subList(0, argument).stream().allMatch(p -> slots(p.toString()) == 1),
                featureSig(builder) + " takes a wide argument before the post's record");

        List<Integer> requests = new ArrayList<>();
        for (int k = 0; k < body.size(); k++) if (isStaticInvoke(body.get(k).getOpcode()) && reference(body.get(k)).equals(featureSig(builder))) requests.add(k);
        int call = featureOne(requests, where + " link request");
        int record = invokeRegisters(body.get(call))[argument];
        requireFeature(flow.parameterOnEveryPath(call, self, self), where + " lets go of this before its link request");

        Map<Integer, FeatureBlock> blocks = new HashMap<>();
        blocks.put(call, (now, at) -> {
            requireFeature(at + 4 < now.size() && now.get(at).getOpcode() == Opcode.MOVE_OBJECT_FROM16
                    && ((TwoRegisterInstruction) now.get(at)).getRegisterB() == record, where + " doesn't take the request's record at " + at);
            int id = registerA(now.get(at));
            requireFeature(id < 16 && now.get(at + 1).getOpcode() == Opcode.IGET_OBJECT && registerA(now.get(at + 1)) == id
                    && ((TwoRegisterInstruction) now.get(at + 1)).getRegisterB() == id && reference(now.get(at + 1)).equals(field)
                    && now.get(at + 2).getOpcode() == Opcode.INVOKE_STATIC && reference(now.get(at + 2)).equals(reader)
                    && Arrays.equals(invokeRegisters(now.get(at + 2)), new int[]{id})
                    && now.get(at + 3).getOpcode() == Opcode.MOVE_RESULT_OBJECT && registerA(now.get(at + 3)) == id,
                    where + " doesn't read the post's ID the way " + featureSig(builder) + " does at " + at);
            featureScratch(flow, call, where + " post ID at instruction " + at, id);
            return 4 + featureObjectPair(REMEMBER_POST, now, at + 4, self, id, flow, call);
        });
        for (int read : reads) {
            int value = registerA(body.get(read + 1));
            requireFeature(flow.parameterOnEveryPath(read + 2, self, self), where + " lets go of this before the story link");
            blocks.put(read + 2, (FeatureInsert) (now, at) -> {
                int hook = featureObjectPair(STORY_LINK, now, at, value, self, flow, read + 2);
                requireFeature(at + hook < now.size() && now.get(at + hook).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                        && registerA(now.get(at + hook)) == value, where + " drops the story link's answer at " + (at + hook));
                return hook + 1;
            });
        }
        featureBody(stock, patched, 0, Map.of(), STORY_LINK, null, blocks);
    }

    /**
     * A body that never holds a post and answers each link it reads as its own result. 456's route
     * for opening a post in an Instagram story is one: it has only the post's server tree, so it gets
     * the story hook. Quick send's body looks the same once its cast to a post is gone, so every Object field of
     * its own [owner] that such a body reads on the way from its switch to a read has to be cast on the spot.
     */
    static boolean featureHandsLinkStraightBack(FeatureFlow flow, List<Integer> reads, String owner) {
        List<Instruction> body = flow.layout.instructions;
        String post = featurePost().type();
        if (body.stream().anyMatch(i -> i.getOpcode() == Opcode.CHECK_CAST && reference(i).equals(post))) return false;
        for (int read : reads) {
            if (read + 2 >= body.size() || body.get(read + 2).getOpcode() != Opcode.RETURN_OBJECT
                    || registerA(body.get(read + 2)) != registerA(body.get(read + 1))) return false;
            // The read's own case: whatever leads to it, back to the switch. 460's waits on a fetch in between.
            Set<Integer> before = new TreeSet<>();
            for (boolean grew = true; grew; ) {
                grew = false;
                for (int at = 0; at < body.size(); at++) {
                    Opcode opcode = body.get(at).getOpcode();
                    if (before.contains(at) || opcode == Opcode.PACKED_SWITCH || opcode == Opcode.SPARSE_SWITCH) continue;
                    if (flow.normal.get(at).stream().anyMatch(next -> next == read || before.contains(next))) grew |= before.add(at);
                }
            }
            List<Integer> held = new ArrayList<>();
            for (int at : before) {
                if (body.get(at).getOpcode() == Opcode.IGET_OBJECT
                        && ((ReferenceInstruction) body.get(at)).getReference() instanceof FieldReference f
                        && f.getDefiningClass().equals(owner) && f.getType().equals("Ljava/lang/Object;")) held.add(at);
            }
            if (held.isEmpty()) return false;
            for (int at : held) {
                Instruction cast = body.get(at + 1);
                if (cast.getOpcode() != Opcode.CHECK_CAST || registerA(cast) != registerA(body.get(at))) return false;
            }
        }
        return true;
    }

    /** A call to the repository's plain fetch: a post in, the answer out, and not [own], the fetch hooked inside. */
    static boolean plainFetch(Instruction i, Method own) {
        if ((i.getOpcode() != Opcode.INVOKE_VIRTUAL && i.getOpcode() != Opcode.INVOKE_VIRTUAL_RANGE)
                || !(((ReferenceInstruction) i).getReference() instanceof MethodReference)) return false;
        MethodReference call = (MethodReference) ((ReferenceInstruction) i).getReference();
        return call.getDefiningClass().equals(PERMALINK_REPOSITORY) && call.getReturnType().equals("Ljava/lang/Object;")
                && call.getParameterTypes().size() == 4 && call.getParameterTypes().get(1).toString().equals(featurePost().type())
                && !featureSig(call).equals(featureSig(own));
    }

    /** A post field read through the coroutine's entry this, including proven low-register copies. */
    static boolean ownPostCast(FeatureFlow flow, int k, int self, String owner) {
        List<Instruction> body = flow.layout.instructions;
        if (body.get(k).getOpcode() != Opcode.CHECK_CAST || !reference(body.get(k)).equals(featurePost().type())
                || body.get(k - 1).getOpcode() != Opcode.IGET_OBJECT) return false;
        TwoRegisterInstruction load = (TwoRegisterInstruction) body.get(k - 1);
        if (load.getRegisterA() != registerA(body.get(k))
                || !((FieldReference) ((ReferenceInstruction) load).getReference()).getDefiningClass().equals(owner)
                || !flow.parameterOnEveryPath(k - 1, load.getRegisterB(), self)) return false;
        for (int from = 0; from < body.size(); from++) {
            if (from != k - 1 && flow.normal.get(from).contains(k) || flow.guarded.get(from).contains(k)) return false;
        }
        return true;
    }

    /**
     * The cast of the coroutine's own post in [casts] that the run from the link read at [read] gets
     * to straight, with the link still in its register: each instruction leads only to the next,
     * nothing else leads into the next and nothing on the way can throw to a handler.
     */
    static int featureCastAfterRead(FeatureFlow flow, List<Integer> casts, int read, String where) {
        List<Instruction> body = flow.layout.instructions;
        int link = registerA(body.get(read + 1));
        int[] into = new int[body.size()];
        for (int from = 0; from < body.size(); from++) {
            for (int to : flow.normal.get(from)) into[to]++;
            for (int to : flow.exceptional.get(from)) into[to]++;
        }
        for (int at = read + 1; at < body.size() - 1; at++) {
            if (!flow.normal.get(at).equals(List.of(at + 1)) || !flow.exceptional.get(at).isEmpty() || into[at + 1] != 1) break;
            if (casts.contains(at + 1)) return at + 1;
            Instruction next = body.get(at + 1);
            if (next.getOpcode().setsRegister() && (registerA(next) == link || next.getOpcode().setsWideRegister() && registerA(next) + 1 == link)) break;
        }
        requireFeature(false, where + " reads the link at " + read + " without one cast of its own post field on every path there or straight after");
        return -1;
    }

    /**
     * An extension call on two objects, just before [stock]'s instruction [site]. Each argument
     * above v15 is first copied, in order, into a local nothing reads from the site on (#20).
     */
    static int featureObjectPair(String hook, List<Instruction> body, int at, int first, int second, FeatureFlow stock, int site) {
        List<Integer> high = java.util.stream.IntStream.of(first, second).filter(r -> r > 15).distinct().boxed().toList();
        int locals = featureParameterRegister(stock.method, 0) - (AccessFlags.STATIC.isSet(stock.method.getAccessFlags()) ? 0 : 1);
        Map<Integer, Integer> low = new HashMap<>();
        for (int n = 0; n < high.size(); n++) {
            int from = high.get(n), k = at + n;
            requireFeature(k < body.size() && body.get(k).getOpcode() == Opcode.MOVE_OBJECT_FROM16
                    && ((TwoRegisterInstruction) body.get(k)).getRegisterB() == from, hook + " doesn't copy v" + from + " down at instruction " + k);
            int copy = registerA(body.get(k));
            requireFeature(copy < 16 && copy < locals && copy != first && copy != second && !low.containsValue(copy),
                    hook + " copies v" + from + " into v" + copy + " at instruction " + k);
            featureScratch(stock, site, hook + " copy at instruction " + k, copy);
            low.put(from, copy);
        }
        int call = at + high.size();
        requireFeature(call < body.size() && isStaticInvoke(body.get(call).getOpcode()) && reference(body.get(call)).equals(hook)
                && Arrays.equals(invokeRegisters(body.get(call)), new int[]{low.getOrDefault(first, first), low.getOrDefault(second, second)}),
                "missing or miswired " + hook + " at instruction " + call);
        return high.size() + 1;
    }

    /**
     * [hook] on the link [stock] read into [value], in front of its instruction [site], answering the
     * hook's length from where it starts and the register it gets the link in. The hook's calls take
     * 4-bit registers, so a link above v15, and only such a link, goes down into a free local first
     * and back up after (454's ARMv7 and x86 Share to Instagram).
     */
    static int featureLowLink(List<Instruction> body, int at, int value, FeatureFlow stock, int site, String what,
            java.util.function.IntBinaryOperator hook) {
        if (value <= 15) return hook.applyAsInt(at, value);
        requireFeature(at < body.size() && body.get(at).getOpcode() == Opcode.MOVE_OBJECT_FROM16
                && ((TwoRegisterInstruction) body.get(at)).getRegisterB() == value, what + " doesn't copy the link in v" + value + " down at " + at);
        int link = registerA(body.get(at));
        requireFeature(link < 16, what + " copies the link into v" + link + ", above v15, at " + at);
        featureScratch(stock, site, what + " at instruction " + at, link);
        int back = at + 1 + hook.applyAsInt(at + 1, link);
        requireFeature(back < body.size() && body.get(back).getOpcode() == Opcode.MOVE_OBJECT_FROM16 && registerA(body.get(back)) == value
                && ((TwoRegisterInstruction) body.get(back)).getRegisterB() == link, what + " doesn't copy the link back into v" + value + " at " + back);
        return back + 1 - at;
    }

    /**
     * Whether the link [m] reads stays inside Meta's apps: Send, the story or WhatsApp status share, or
     * Share to Instagram, whose coroutine casts to its use case after the wait for the link.
     */
    static boolean sharesInsideMeta(Method m) {
        String share = "Lcom/instagram/barcelona/share/";
        return m.getDefiningClass().equals(share + "viewmodel/usecases/SendUseCase;")
                || m.getDefiningClass().equals(share + "usecase/CreateWAStatusOrIGStoryUseCase;")
                || instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.CHECK_CAST
                        && reference(i).equals(share + "usecase/ShareToInstagramFeedUseCase;"));
    }

    /**
     * The fetch's hook on the link in [link]: the post the fetch stores, in [post], and copied into
     * a free local first when it sits above v15, since the hook's getters name 4-bit registers.
     */
    static int featureFetchLink(FeaturePostReads reads, String hook, List<Instruction> body, int at, int link, int post,
            FeatureFlow stock, int site) {
        if (post <= 15) return featurePostLink(reads, hook, body, at, link, post, stock, site);
        requireFeature(at < body.size() && body.get(at).getOpcode() == Opcode.MOVE_OBJECT_FROM16
                && ((TwoRegisterInstruction) body.get(at)).getRegisterB() == post, "post link hook doesn't copy the post in v" + post + " down at " + at);
        int held = registerA(body.get(at));
        requireFeature(held < 16 && held != link, "post link hook copies the post into v" + held + " at " + at);
        featureScratch(stock, site, "post link hook at instruction " + at, held);
        return 1 + featurePostLink(reads, hook, body, at + 1, link, held, stock, site);
    }

    /**
     * A resumed share's hook in front of [stock]'s instruction [site]: the post kept against [key]
     * back out of the extension into a free local, cast to a post, then the fetch's hook with it.
     */
    static int featureResumeLink(FeaturePostReads reads, String hook, List<Instruction> body, int at, int link, int key,
            FeatureFlow stock, int site) {
        requireFeature(at + 3 <= body.size() && isStaticInvoke(body.get(at).getOpcode()) && reference(body.get(at)).equals(REMEMBERED_POST)
                && Arrays.equals(invokeRegisters(body.get(at)), new int[]{key}) && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT,
                "missing or miswired " + REMEMBERED_POST + " at instruction " + at);
        int post = registerA(body.get(at + 1));
        requireFeature(post != key && post != link && body.get(at + 2).getOpcode() == Opcode.CHECK_CAST
                && registerA(body.get(at + 2)) == post && reference(body.get(at + 2)).equals(reads.post().type()),
                "resumed link hook doesn't cast the post it got back at " + (at + 2));
        featureScratch(stock, site, "resumed link hook at instruction " + at, post);
        return 3 + featurePostLink(reads, hook, body, at + 3, link, post, stock, site);
    }

    /** The reads of the permalink in [body]: a call to one of [getters] on [owners], and its result. */
    static List<Integer> linkReads(List<Instruction> body, Set<String> owners, Set<String> getters) {
        List<Integer> reads = new ArrayList<>();
        for (int k = 0; k + 1 < body.size(); k++) {
            Instruction i = body.get(k);
            if ((i.getOpcode() != Opcode.INVOKE_INTERFACE && i.getOpcode() != Opcode.INVOKE_VIRTUAL)
                    || !(((ReferenceInstruction) i).getReference() instanceof MethodReference)) continue;
            MethodReference call = (MethodReference) ((ReferenceInstruction) i).getReference();
            if (owners.contains(call.getDefiningClass()) && getters.contains(call.getName()) && call.getParameterTypes().isEmpty()
                    && call.getReturnType().equals("Ljava/lang/String;") && body.get(k + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT) reads.add(k);
        }
        return reads;
    }

    /**
     * A holder's hook in front of [stock]'s instruction [site]: this into a free local, the post out
     * of the holder's post field, then the fetch's hook with that post.
     */
    static int featureHolderLink(FeaturePostReads reads, String hook, List<Instruction> body, int at, int link, int self, String post,
            FeatureFlow stock, int site) {
        requireFeature(at + 2 <= body.size() && body.get(at).getOpcode() == Opcode.MOVE_OBJECT_FROM16
                && body.get(at + 1).getOpcode() == Opcode.IGET_OBJECT, "holder link hook doesn't load its post at " + at);
        TwoRegisterInstruction copy = (TwoRegisterInstruction) body.get(at), load = (TwoRegisterInstruction) body.get(at + 1);
        int media = copy.getRegisterA();
        requireFeature(copy.getRegisterB() == self && media < self, "holder link hook reads its post through another register than this");
        requireFeature(load.getRegisterA() == media && load.getRegisterB() == media && reference(body.get(at + 1)).equals(post),
                "holder link hook reads another field than " + post);
        featureScratch(stock, site, "holder link hook at instruction " + at, media);
        return 2 + featurePostLink(reads, hook, body, at + 2, link, media, stock, site);
    }

    /**
     * What the post link hook reads, found as Sanitize sharing links finds it: the post's and the
     * user's live tree models, and the fields of their data the post answers "code" and "user" with
     * and the user "username".
     */
    record FeaturePostReads(TreeModel post, FieldReference code, FieldReference author, TreeModel user, FieldReference username) {}

    static FeaturePostReads featurePostReads() {
        TreeModel post = featurePost(), user = featureUser();
        return new FeaturePostReads(post, featureModelField(post, "code", "Ljava/lang/String;"), featureModelField(post, "user", user.type()),
                user, featureModelField(user, "username", "Ljava/lang/String;"));
    }

    /**
     * The hook after one link read, in front of [stock]'s instruction [site]: null code and name,
     * the post's code and its author's username when there is a post and an author, then [hook] in
     * the extension with the link, the name and the code, its answer replacing the link. Since 458 each
     * value is two reads into its own register, the model's data then the field on it, and only the
     * post and the author are checked for null. The code and the name go in registers nothing reads
     * from the site on.
     */
    static int featurePostLink(FeaturePostReads reads, String hook, List<Instruction> body, int at, int link, int post,
            FeatureFlow stock, int site) {
        Opcode[] shape = {Opcode.CONST_4, Opcode.CONST_4, Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT,
                Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT,
                Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT};
        requireFeature(at + shape.length <= body.size(), "post link hook cut short at " + at);
        for (int n = 0; n < shape.length; n++) requireFeature(body.get(at + n).getOpcode() == shape[n], "post link hook differs at " + (at + n));
        int code = registerA(body.get(at)), name = registerA(body.get(at + 1));
        requireFeature(((WideLiteralInstruction) body.get(at)).getWideLiteral() == 0 && ((WideLiteralInstruction) body.get(at + 1)).getWideLiteral() == 0,
                "post link hook doesn't start from null");
        requireFeature(new HashSet<>(List.of(code, name, link, post)).size() == 4, "post link hook shares a register");
        requireFeature(registerA(body.get(at + 2)) == post && lands(body, at + 2) == at + 10, "post link hook's post check skips the wrong way");
        requireFeature(featureReadsInto(body, at + 3, post, code, reads.post().reads(reads.code())),
                "post link hook doesn't read " + reads.post().reads(reads.code()) + " off the post into v" + code);
        requireFeature(featureReadsInto(body, at + 5, post, name, reads.post().reads(reads.author())),
                "post link hook doesn't read " + reads.post().reads(reads.author()) + " off the post into v" + name);
        requireFeature(registerA(body.get(at + 7)) == name && lands(body, at + 7) == at + 10, "post link hook's author check skips the wrong way");
        requireFeature(featureReadsInto(body, at + 8, name, name, reads.user().reads(reads.username())),
                "post link hook doesn't read " + reads.user().reads(reads.username()) + " off the author into v" + name);
        requireFeature(reference(body.get(at + 10)).equals(hook) && Arrays.equals(invokeRegisters(body.get(at + 10)), new int[]{link, name, code})
                && registerA(body.get(at + 11)) == link, "missing or miswired " + hook + " at instruction " + (at + 10));
        featureScratch(stock, site, "post link hook at instruction " + at, code, name);
        return shape.length;
    }

    /** Whether [body] from [at] reads each of [reads] into [into] with iget-object, the first off [from] and each next off the one before. */
    static boolean featureReadsInto(List<Instruction> body, int at, int from, int into, List<String> reads) {
        for (int n = 0; n < reads.size(); n++) {
            Instruction read = body.get(at + n);
            if (read.getOpcode() != Opcode.IGET_OBJECT || registerA(read) != into || !reference(read).equals(reads.get(n))
                    || ((TwoRegisterInstruction) read).getRegisterB() != (n == 0 ? from : into)) return false;
        }
        return true;
    }
}
