package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.DexFile;
import com.android.tools.smali.dexlib2.iface.ExceptionHandler;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MultiDexContainer;
import com.android.tools.smali.dexlib2.iface.TryBlock;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchElement;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static dexdiff.Comments.*;
import static dexdiff.Contracts.*;
import static dexdiff.CopyText.*;
import static dexdiff.DexDiff.*;
import static dexdiff.FeedPage.*;
import static dexdiff.Flow.*;
import static dexdiff.Names.*;
import static dexdiff.Prints.*;
import static dexdiff.ProfileSuggestions.*;
import static dexdiff.PureBlack.*;
import static dexdiff.Registers.*;
import static dexdiff.RelatedThreads.*;
import static dexdiff.ReturnRefresh.*;
import static dexdiff.SaveMedia.*;
import static dexdiff.SearchCarousel.*;
import static dexdiff.SettingsRow.*;
import static dexdiff.Structure.*;
import static dexdiff.SuggestedUsers.*;
import static dexdiff.VideoAutoplay.*;

/** The lookups and comparisons the feature contracts share. */
final class Support {
    /** Keep duplicate definitions visible: choosing whichever dex was visited last hides corruption. */
    static Map<String, List<Method>> featureMethods(File apk, Map<String, String> parents) throws Exception {
        Map<String, List<Method>> methods = new HashMap<>();
        MultiDexContainer<? extends DexFile> dex = DexFileFactory.loadDexContainer(apk, Opcodes.getDefault());
        for (String entry : dex.getDexEntryNames()) for (ClassDef cd : dex.getEntry(entry).getDexFile().getClasses()) {
            if (parents != null) {
                parents.put(cd.getType(), cd.getSuperclass());
                INTERFACES.put(cd.getType(), new ArrayList<>(cd.getInterfaces()));
                CLEAN_CLASSES.computeIfAbsent(cd.getType(), k -> new ArrayList<>()).add(cd);
            }
            for (Method m : cd.getMethods()) methods.computeIfAbsent(sig(cd, m), k -> new ArrayList<>()).add(m);
        }
        return methods;
    }

    /**
     * A live tree model: the class [type], and its field [data] holding the object every field the
     * server sent is kept on. 458 drops the model's getters, so the patches read that object's
     * fields themselves, two reads, as the model's own field-by-hash readers do.
     */
    record TreeModel(String type, FieldReference data) {
        String holder() {
            return data.getType();
        }

        /** The two reads that leave [field], one of the data's, in a register: the data off the model, then the field off the data. */
        List<String> reads(FieldReference field) {
            return List.of(data.toString(), field.toString());
        }
    }

    static TreeModel postModel, userModel;

    /** The post's live tree model in the clean build, see featureTreeModel. */
    static TreeModel featurePost() {
        if (postModel == null) postModel = featureTreeModel(POST_TYPE_NAME);
        return postModel;
    }

    /** The user's live tree model in the clean build, see featureTreeModel. */
    static TreeModel featureUser() {
        if (userModel == null) userModel = featureTreeModel(USER_TYPE_NAME);
        return userModel;
    }

    /**
     * The live tree model answering [typeName] in the clean build, found as the patches find it: the
     * one class whose getTypeName() answers it and whose constructor takes the scope, the tree and the
     * session, then the model's data, and the one instance field holding that data, whose class
     * answers the same name. The model, its data's class and that field have to be public, since the
     * extension and hooks in other packages read them.
     */
    static TreeModel featureTreeModel(String typeName) {
        List<ClassDef> models = new ArrayList<>();
        for (List<ClassDef> found : CLEAN_CLASSES.values()) for (ClassDef cd : found) {
            if (featureAnswersTypeName(cd, typeName) && !featureTreeConstructors(cd).isEmpty()) models.add(cd);
        }
        ClassDef model = featureOne(models, "the live tree model named " + typeName + ",");
        Set<String> holders = new TreeSet<>();
        for (Method constructor : featureTreeConstructors(model)) holders.add(constructor.getParameterTypes().get(TREE_MODEL_PARAMETERS.size()).toString());
        String holder = featureOne(new ArrayList<>(holders), model.getType() + "'s data class, which its constructors take after the session,");
        List<Field> fields = new ArrayList<>();
        for (Field f : model.getInstanceFields()) if (f.getType().equals(holder)) fields.add(f);
        Field data = featureOne(fields, model.getType() + "'s field holding its " + holder + ",");
        ClassDef holderClass = featureSaveClass(CLEAN_CLASSES, holder);
        requireFeature(featureAnswersTypeName(holderClass, typeName), holder + ", " + model.getType() + "'s data, doesn't answer " + typeName);
        requireFeature(AccessFlags.PUBLIC.isSet(model.getAccessFlags()) && AccessFlags.PUBLIC.isSet(holderClass.getAccessFlags())
                && AccessFlags.PUBLIC.isSet(data.getAccessFlags()), model.getType() + ", its " + holder + " or the field holding it isn't public");
        return new TreeModel(model.getType(), data);
    }

    /** Whether [cd]'s getTypeName() answers [typeName] and nothing else. */
    static boolean featureAnswersTypeName(ClassDef cd, String typeName) {
        for (Method m : cd.getMethods()) {
            if (!m.getName().equals("getTypeName") || !m.getParameterTypes().isEmpty() || !m.getReturnType().equals("Ljava/lang/String;")) continue;
            List<Instruction> body = instructions(m);
            if (body.size() == 2 && body.get(1).getOpcode() == Opcode.RETURN_OBJECT && featureIsString(body.get(0), typeName)) return true;
        }
        return false;
    }

    /** [cd]'s live tree model constructors: the scope, the tree and the session, then the model's data. */
    static List<Method> featureTreeConstructors(ClassDef cd) {
        List<Method> found = new ArrayList<>();
        for (Method m : cd.getDirectMethods()) {
            if (!m.getName().equals("<init>") || m.getParameterTypes().size() <= TREE_MODEL_PARAMETERS.size()) continue;
            if (featureParams(m).subList(0, TREE_MODEL_PARAMETERS.size()).equals(TREE_MODEL_PARAMETERS)) found.add(m);
        }
        return found;
    }

    /**
     * The field of [model]'s data holding the server's field [name], answering [type] unless that's
     * null, found as the patches find it. The model hands a field to whoever asks by the Java hash of
     * its name, through methods taking that hash (and the model, when static) and switching on it;
     * the case for [name] reads the data off the model and the field off the data first thing. Every
     * such case has to read the same field, a public instance field of the data's own class.
     */
    static FieldReference featureModelField(TreeModel model, String name, String type) {
        int key = name.hashCode();
        Map<String, FieldReference> fields = new TreeMap<>();
        for (Method m : featureSaveClass(CLEAN_CLASSES, model.type()).getMethods()) {
            List<String> wanted = AccessFlags.STATIC.isSet(m.getAccessFlags()) ? List.of(model.type(), "I") : List.of("I");
            if (!m.getReturnType().equals("Ljava/lang/Object;") || m.getImplementation() == null || !featureParams(m).equals(wanted)) continue;
            Layout layout = new Layout(m.getImplementation());
            List<Instruction> code = layout.instructions;
            for (int n = 0; n < code.size(); n++) {
                if (code.get(n).getOpcode() != Opcode.PACKED_SWITCH && code.get(n).getOpcode() != Opcode.SPARSE_SWITCH) continue;
                Instruction payload = layout.byAddress.get(layout.addresses.get(n) + ((OffsetInstruction) code.get(n)).getCodeOffset());
                if (!(payload instanceof SwitchPayload)) continue;
                for (SwitchElement e : ((SwitchPayload) payload).getSwitchElements()) {
                    int at = e.getKey() == key ? layout.addresses.indexOf(layout.addresses.get(n) + e.getOffset()) : -1;
                    if (at < 0 || at + 1 >= code.size()) continue;
                    Instruction data = code.get(at), read = code.get(at + 1);
                    if (data.getOpcode() != Opcode.IGET_OBJECT || read.getOpcode() != Opcode.IGET_OBJECT || !reference(data).equals(model.data().toString())
                            || ((TwoRegisterInstruction) read).getRegisterB() != registerA(data)) continue;
                    FieldReference field = (FieldReference) ((ReferenceInstruction) read).getReference();
                    if (field.getDefiningClass().equals(model.holder())) fields.put(field.toString(), field);
                }
            }
        }
        FieldReference field = featureOne(new ArrayList<>(fields.values()), "the field " + model.type() + " answers " + name + " with");
        requireFeature(type == null || field.getType().equals(type), model.type() + " answers " + name + " with " + field.getType() + ", not " + type);
        boolean open = false;
        for (Field f : featureSaveClass(CLEAN_CLASSES, model.holder()).getInstanceFields()) {
            open |= f.getName().equals(field.getName()) && f.getType().equals(field.getType()) && AccessFlags.PUBLIC.isSet(f.getAccessFlags());
        }
        requireFeature(open, field + ", which " + model.type() + " answers " + name + " with, isn't a public field of its own");
        return field;
    }

    static void requireFeature(boolean condition, String detail) {
        if (!condition) throw new IllegalArgumentException(detail);
    }

    static Method featureMethod(Map<String, List<Method>> methods, String signature) {
        List<Method> found = methods.getOrDefault(signature, List.of());
        requireFeature(found.size() == 1, "expected one definition of " + signature + ", found " + found.size());
        return found.get(0);
    }

    static Method featureTarget(Map<String, List<Method>> methods,
            java.util.function.Predicate<Method> predicate, String label) {
        Method target = null;
        int count = 0;
        for (List<Method> definitions : methods.values()) for (Method m : definitions) {
            if (predicate.test(m)) { target = m; count++; }
        }
        requireFeature(count == 1, label + " has " + count + " stock candidates");
        return target;
    }

    static String featureSig(MethodReference m) {
        return m.getDefiningClass() + "->" + m.getName() + "("
                + String.join("", m.getParameterTypes()) + ")" + m.getReturnType();
    }

    static String reference(Instruction i) {
        return i instanceof ReferenceInstruction ? ((ReferenceInstruction) i).getReference().toString() : "";
    }

    static boolean holds(Method m, String... strings) {
        Tells tells = Tells.of(m);
        for (String string : strings) if (!tells.mayLoad(string)) return false;
        Set<String> wanted = new HashSet<>(Arrays.asList(strings));
        for (Instruction i : instructions(m)) if (i instanceof ReferenceInstruction
                && ((ReferenceInstruction) i).getReference() instanceof StringReference) {
            wanted.remove(((StringReference) ((ReferenceInstruction) i).getReference()).getString());
        }
        return wanted.isEmpty();
    }

    static int featureConstant(Map<String, List<Method>> methods, String name, String returns) {
        Method m = featureMethod(methods, STATUS + name + "()" + returns);
        List<Instruction> body = instructions(m);
        requireFeature(AccessFlags.STATIC.isSet(m.getAccessFlags()) && body.size() >= 2
                && (returns.equals("Z") || body.size() == 2)
                && body.get(0) instanceof WideLiteralInstruction && body.get(0) instanceof OneRegisterInstruction
                && body.get(0).getOpcode().name.startsWith("const")
                && body.get(1).getOpcode() == Opcode.RETURN
                && ((OneRegisterInstruction) body.get(0)).getRegisterA() == ((OneRegisterInstruction) body.get(1)).getRegisterA(),
                name + " is not a constant status stub");
        return Math.toIntExact(((WideLiteralInstruction) body.get(0)).getWideLiteral());
    }

    static void featureCall(List<Instruction> body, int at, String callee, int input, int output) {
        // A hook answering a boolean hands it back with move-result, and one answering a long with
        // move-result-wide, taking the pair from [input]; the others answer an object.
        boolean wide = callee.endsWith(")J");
        Opcode result = callee.endsWith(")Z") ? Opcode.MOVE_RESULT : wide ? Opcode.MOVE_RESULT_WIDE : Opcode.MOVE_RESULT_OBJECT;
        requireFeature(at >= 0 && at + 1 < body.size() && isStaticInvoke(body.get(at).getOpcode())
                && reference(body.get(at)).equals(callee)
                && Arrays.equals(invokeRegisters(body.get(at)), wide ? new int[]{input, input + 1} : new int[]{input})
                && body.get(at + 1).getOpcode() == result
                && ((OneRegisterInstruction) body.get(at + 1)).getRegisterA() == output,
                "missing or miswired " + callee + " at instruction " + at);
    }

    /** Compare original operations separately from offsets, then check the relocated branch graph. */
    static String featureInstruction(Instruction i) {
        if (i instanceof SwitchPayload) {
            StringBuilder keys = new StringBuilder(i.getOpcode().name);
            for (SwitchElement e : ((SwitchPayload) i).getSwitchElements()) keys.append(' ').append(e.getKey());
            return keys.toString();
        }
        String key = render(i);
        if (i instanceof OffsetInstruction) key = key.replaceFirst(java.util.regex.Pattern.quote(
                ", " + String.format("%+d", ((OffsetInstruction) i).getCodeOffset())), "");
        return key.replace("const-string/jumbo ", "const-string ").replaceFirst("^goto(?:/16|/32)?", "goto");
    }

    /**
     * The original body must survive with exactly the declared call/result insertions. Branches
     * aimed at a wrapped instruction must reach the hook first, including switch cases.
     */
    static void featureBody(Method stock, Method patched, int prefix,
            Map<Integer, Integer> insertions, String callee) {
        featureBody(stock, patched, prefix, insertions, callee, null);
    }

    static void featureBody(Method stock, Method patched, int prefix,
            Map<Integer, Integer> insertions, String callee, FieldReference recordedRaw) {
        featureBody(stock, patched, prefix, insertions, callee, recordedRaw, Map.of());
    }

    /** A hook longer than a call and its result: checks the one at [at] and answers its length. */
    interface FeatureBlock {
        int check(List<Instruction> body, int at);
    }

    /**
     * A hook put in front of an original instruction whose branches skip the hook. Code inserted
     * with labels leaves a branch, case or handler aimed at that instruction landing on the
     * original, past the hook, so only the path that falls into it runs the hook.
     */
    interface FeatureInsert extends FeatureBlock {}

    /** A hook that stands in for the original instruction it is declared at, that instruction included. */
    interface FeatureSwap extends FeatureBlock {}

    /**
     * Where a body that should match its stock one, with nothing declared added, first changed, given
     * that the two agree up to original instruction [k]. Code added in front of instructions it
     * repeats matches them, so the change can start before [k]: as early as the first instruction
     * of the tail the two bodies still share.
     */
    static int featureChangedAt(Layout old, Layout now, int k) {
        int shared = 0;
        while (shared < old.instructions.size() && shared < now.instructions.size()
                && featureInstruction(old.instructions.get(old.instructions.size() - 1 - shared))
                        .equals(featureInstruction(now.instructions.get(now.instructions.size() - 1 - shared)))) shared++;
        return Math.min(k, old.instructions.size() - shared);
    }

    static void featureBody(Method stock, Method patched, int prefix,
            Map<Integer, Integer> insertions, String callee, FieldReference recordedRaw, Map<Integer, FeatureBlock> blocks) {
        featureDeclaration(stock, patched);
        requireFeature(stock.getImplementation() != null && patched.getImplementation() != null,
                featureSig(stock) + " lost its executable implementation");
        Layout old = new Layout(stock.getImplementation()), now = new Layout(patched.getImplementation());
        requireFeature(stock.getImplementation().getRegisterCount() == patched.getImplementation().getRegisterCount(),
                featureSig(stock) + " changed its register allocation");
        int[] operations = new int[old.instructions.size()];
        Map<Integer, Integer> relocated = new HashMap<>();
        int at = prefix;
        for (int k = 0; k < old.instructions.size(); k++) {
            requireFeature(at < now.instructions.size(), featureSig(stock) + " lost original instruction " + k);
            // The nop that aligns a payload comes and goes with the length of the code inserted above it.
            boolean oldPad = alignsPayload(old.instructions, k);
            if (oldPad && !alignsPayload(now.instructions, at)) {
                relocated.put(old.addresses.get(k), now.addresses.get(at));
                operations[k] = at;
                continue;
            }
            if (!oldPad && alignsPayload(now.instructions, at)) at++;
            relocated.put(old.addresses.get(k), now.addresses.get(at));
            Integer register = insertions.get(k);
            if (register != null) {
                featureCall(now.instructions, at, callee, register, register);
                at += 2;
            }
            FeatureBlock block = blocks.get(k);
            if (block instanceof FeatureSwap) {
                operations[k] = at;
                at += block.check(now.instructions, at);
                continue;
            }
            if (block != null) at += block.check(now.instructions, at);
            if (block instanceof FeatureInsert && at < now.addresses.size()) relocated.put(old.addresses.get(k), now.addresses.get(at));
            if (recordedRaw != null && old.instructions.get(k).getOpcode() == Opcode.RETURN_VOID) {
                requireFeature(at + 2 < now.instructions.size(), "raw wrapper lost its constructor recorder");
                Instruction receiver = now.instructions.get(at), value = now.instructions.get(at + 1), store = now.instructions.get(at + 2);
                int input = stock.getImplementation().getRegisterCount() - 1;
                requireFeature(receiver.getOpcode() == Opcode.MOVE_OBJECT_FROM16 && value.getOpcode() == Opcode.MOVE_OBJECT_FROM16
                        && store.getOpcode() == Opcode.IPUT_OBJECT
                        && ((TwoRegisterInstruction) receiver).getRegisterA() == 0 && ((TwoRegisterInstruction) receiver).getRegisterB() == input - 1
                        && ((TwoRegisterInstruction) value).getRegisterA() == 1 && ((TwoRegisterInstruction) value).getRegisterB() == input
                        && ((TwoRegisterInstruction) store).getRegisterA() == 1 && ((TwoRegisterInstruction) store).getRegisterB() == 0
                        && reference(store).equals(recordedRaw.toString()), "raw wrapper has a different constructor recorder");
                at += 3;
            }
            if (at >= now.instructions.size() || !featureInstruction(old.instructions.get(k)).equals(featureInstruction(now.instructions.get(at)))) {
                boolean declared = prefix != 0 || !insertions.isEmpty() || !blocks.isEmpty() || recordedRaw != null;
                requireFeature(false, featureSig(stock) + " changed original instruction " + (declared ? k : featureChangedAt(old, now, k)));
            }
            operations[k] = at++;
        }
        relocated.put(old.size, now.size);
        requireFeature(at == now.instructions.size(), featureSig(stock) + " contains undeclared operations");
        for (int k = 0; k < old.instructions.size(); k++) {
            Instruction before = old.instructions.get(k), after = now.instructions.get(operations[k]);
            if (!(before instanceof OffsetInstruction)) continue;
            int oldTarget = old.addresses.get(k) + ((OffsetInstruction) before).getCodeOffset();
            int newTarget = now.addresses.get(operations[k]) + ((OffsetInstruction) after).getCodeOffset();
            requireFeature(java.util.Objects.equals(relocated.get(oldTarget), newTarget),
                    featureSig(stock) + " bypasses a hook or changes a branch target");
            if (old.byAddress.get(oldTarget) instanceof SwitchPayload) {
                List<? extends SwitchElement> oldCases = ((SwitchPayload) old.byAddress.get(oldTarget)).getSwitchElements();
                List<? extends SwitchElement> newCases = ((SwitchPayload) now.byAddress.get(newTarget)).getSwitchElements();
                for (int n = 0; n < oldCases.size(); n++) {
                    int oldCase = old.addresses.get(k) + oldCases.get(n).getOffset();
                    int newCase = now.addresses.get(operations[k]) + newCases.get(n).getOffset();
                    requireFeature(java.util.Objects.equals(relocated.get(oldCase), newCase),
                            featureSig(stock) + " bypasses a hook or changes a switch target");
                }
            }
        }
        List<? extends TryBlock<? extends ExceptionHandler>> oldTries = stock.getImplementation().getTryBlocks();
        List<? extends TryBlock<? extends ExceptionHandler>> newTries = patched.getImplementation().getTryBlocks();
        List<List<String>> protectedRanges = new ArrayList<>();
        for (int side = 0; side < 2; side++) {
            List<String> ranges = new ArrayList<>(), previousHandlers = null;
            int start = -1, end = -1;
            for (TryBlock<? extends ExceptionHandler> block : side == 0 ? oldTries : newTries) {
                Integer from = block.getStartCodeAddress(), to = from + block.getCodeUnitCount();
                if (side == 0) { from = relocated.get(from); to = relocated.get(to); }
                requireFeature(from != null && to != null, featureSig(stock) + " lost an exception boundary");
                List<String> handlers = new ArrayList<>();
                for (ExceptionHandler handler : block.getExceptionHandlers()) {
                    Integer target = handler.getHandlerCodeAddress();
                    if (side == 0) target = relocated.get(target);
                    requireFeature(target != null, featureSig(stock) + " lost an exception target");
                    handlers.add(handler.getExceptionType() + "@" + target);
                }
                // A relocated protected span can exceed DEX's unsigned-short try-item limit.
                // Adjacent pieces are equivalent only when their ordered handlers are identical.
                if (from == end && handlers.equals(previousHandlers)) {
                    end = to;
                } else {
                    if (previousHandlers != null) ranges.add(start + ":" + end + ":" + previousHandlers);
                    start = from; end = to; previousHandlers = handlers;
                }
            }
            if (previousHandlers != null) ranges.add(start + ":" + end + ":" + previousHandlers);
            protectedRanges.add(ranges);
        }
        requireFeature(protectedRanges.get(0).equals(protectedRanges.get(1)),
                featureSig(stock) + " changed a protected range or ordered exception handlers");
    }

    /** Whether [body] at [index] is the nop dex puts before a payload to align it. */
    static boolean alignsPayload(List<Instruction> body, int index) {
        if (index + 1 >= body.size() || body.get(index).getOpcode() != Opcode.NOP) return false;
        Opcode next = body.get(index + 1).getOpcode();
        return next == Opcode.PACKED_SWITCH_PAYLOAD || next == Opcode.SPARSE_SWITCH_PAYLOAD || next == Opcode.ARRAY_PAYLOAD;
    }

    static void featureHostCalls(Map<String, List<Method>> methods, String callee, Map<String, Integer> expected) {
        Map<String, Integer> found = new TreeMap<>();
        for (List<Method> definitions : methods.values()) for (Method m : definitions) {
            if (m.getDefiningClass().startsWith(OWN)) continue;
            int count = callSites(m, callee).size();
            if (count > 0) found.merge(featureSig(m), count, Integer::sum);
        }
        requireFeature(found.equals(expected), callee + " host calls differ: expected " + expected + ", found " + found);
    }

    static void featureDeclaration(Method stock, Method patched) {
        requireFeature(featureSig(stock).equals(featureSig(patched)) && stock.getAccessFlags() == patched.getAccessFlags()
                && stock.getAnnotations().equals(patched.getAnnotations())
                && stock.getHiddenApiRestrictions().equals(patched.getHiddenApiRestrictions()),
                featureSig(stock) + " changed its method declaration");
        requireFeature(stock.getParameters().size() == patched.getParameters().size(), featureSig(stock) + " changed its parameters");
        for (int n = 0; n < stock.getParameters().size(); n++) {
            var before = stock.getParameters().get(n);
            var after = patched.getParameters().get(n);
            requireFeature(before.getType().equals(after.getType())
                    && java.util.Objects.equals(before.getName(), after.getName())
                    && java.util.Objects.equals(before.getSignature(), after.getSignature())
                    && before.getAnnotations().equals(after.getAnnotations()), featureSig(stock) + " changed parameter " + n);
        }
    }

    static void featureFieldDeclaration(Field stock, Field patched) {
        requireFeature(stock.toString().equals(patched.toString()) && stock.getAccessFlags() == patched.getAccessFlags()
                && java.util.Objects.equals(stock.getInitialValue(), patched.getInitialValue())
                && stock.getAnnotations().equals(patched.getAnnotations())
                && stock.getHiddenApiRestrictions().equals(patched.getHiddenApiRestrictions()),
                "stock card field declaration changed: " + stock);
    }

    static <T> T featureOne(List<T> values, String label) {
        requireFeature(values.size() == 1, label + " has " + values.size() + " candidates");
        return values.get(0);
    }

    static Map<String, ClassDef> featureClasses(File apk, Set<String> wanted) throws Exception {
        Map<String, ClassDef> classes = new HashMap<>();
        MultiDexContainer<? extends DexFile> dex = DexFileFactory.loadDexContainer(apk, Opcodes.getDefault());
        for (String entry : dex.getDexEntryNames()) for (ClassDef cd : dex.getEntry(entry).getDexFile().getClasses()) {
            if (wanted.contains(cd.getType())) requireFeature(classes.put(cd.getType(), cd) == null, "duplicate stock class " + cd.getType());
        }
        requireFeature(classes.keySet().equals(wanted), "missing stock card classes " + wanted);
        return classes;
    }

    static Field featureField(ClassDef owner, FieldReference reference, boolean enumConstant) {
        List<Field> fields = new ArrayList<>();
        for (Field field : owner.getFields()) if (field.getName().equals(reference.getName()) && field.getType().equals(reference.getType())) fields.add(field);
        Field field = featureOne(fields, "stock field " + reference);
        requireFeature(AccessFlags.PUBLIC.isSet(field.getAccessFlags())
                && AccessFlags.STATIC.isSet(field.getAccessFlags()) == enumConstant
                && (!enumConstant || AccessFlags.FINAL.isSet(field.getAccessFlags()) && AccessFlags.ENUM.isSet(field.getAccessFlags())),
                "inaccessible stock card field " + reference);
        return field;
    }

    static FieldReference featureEnum(Method initializer, String wire, String name, String enumType) {
        FeatureFlow flow = new FeatureFlow(initializer);
        List<Instruction> body = flow.layout.instructions;
        Set<FeatureUse> names = flow.uses(flow.string(name), -1);
        List<Integer> constructors = flow.uses(flow.string(wire), -1).stream().filter(use -> {
            Instruction i = body.get(use.index());
            if (!isPlainInvoke(i.getOpcode()) || !(i instanceof ReferenceInstruction)
                    || !(((ReferenceInstruction) i).getReference() instanceof MethodReference)) return false;
            MethodReference call = (MethodReference) ((ReferenceInstruction) i).getReference();
            int[] registers = invokeRegisters(i);
            return call.getDefiningClass().equals(enumType) && call.getName().equals("<init>") && call.getReturnType().equals("V")
                    && call.getParameterTypes().equals(List.of(FEATURE_STRING, "I", FEATURE_STRING)) && registers.length == 4
                    && registers[3] == use.register() && names.contains(new FeatureUse(use.index(), registers[1]));
        }).map(FeatureUse::index).distinct().toList();
        int constructor = featureOne(constructors, "enum construction for " + wire);
        int receiver = invokeRegisters(body.get(constructor))[0], allocation = -1;
        for (int n = 0; n < constructor; n++) if (body.get(n).getOpcode().setsRegister()
                && ((OneRegisterInstruction) body.get(n)).getRegisterA() == receiver) allocation = n;
        requireFeature(allocation >= 0 && body.get(allocation).getOpcode() == Opcode.NEW_INSTANCE
                && reference(body.get(allocation)).equals(enumType), "enum construction receiver is not allocated for " + wire);
        return featureOne(flow.uses(allocation, -1).stream().filter(use -> body.get(use.index()).getOpcode() == Opcode.SPUT_OBJECT
                && ((OneRegisterInstruction) body.get(use.index())).getRegisterA() == use.register())
                .map(use -> (FieldReference) ((ReferenceInstruction) body.get(use.index())).getReference())
                .filter(field -> field.getDefiningClass().equals(enumType) && field.getType().equals(enumType)).distinct().toList(), "enum field for " + wire);
    }

    static FieldReference featureSlot(Map<String, List<Method>> clean, FeatureFlow flow, ParsedFeatureValue value, String owner,
            String model, Set<FeatureUse> receivers, int allocation) {
        Set<FeatureUse> uses = flow.uses(value.result(), -1);
        List<FieldReference> direct = uses.stream().filter(use -> {
            Instruction i = flow.layout.instructions.get(use.index());
            return i.getOpcode() == Opcode.IPUT_OBJECT && ((TwoRegisterInstruction) i).getRegisterA() == use.register()
                    && receivers.contains(new FeatureUse(use.index(), ((TwoRegisterInstruction) i).getRegisterB()));
        }).map(use -> (FieldReference) ((ReferenceInstruction) flow.layout.instructions.get(use.index())).getReference())
                .filter(f -> f.getDefiningClass().equals(owner) && f.getType().equals(model)).distinct().toList();
        FieldReference slot = direct.isEmpty() ? featureOutlinedSlot(clean, flow, value, owner, model, receivers, uses) : featureOne(direct, "item-owned JSON slot");
        for (int n = 0; n < flow.layout.instructions.size(); n++) {
            Instruction i = flow.layout.instructions.get(n);
            if (i.getOpcode() != Opcode.IPUT_OBJECT || !reference(i).equals(slot.toString())) continue;
            TwoRegisterInstruction store = (TwoRegisterInstruction) i;
            requireFeature(flow.parsedOnEveryPath(value.result(), n, store.getRegisterA())
                    && flow.sourceOnEveryPath(allocation, -1, n, store.getRegisterB(), false),
                    "JSON slot does not preserve its exact parsed result or explicit null on every path: " + slot);
        }
        return slot;
    }

    /**
     * The item field a static helper stores the parsed value in, when the parser hands the helper
     * the value and the item instead of storing it itself, as 457's does with the kickstart unit's.
     * The parser hands over the parsed value itself, or null, on every path, and the helper stores
     * only that parameter, into only the item it was handed.
     */
    static FieldReference featureOutlinedSlot(Map<String, List<Method>> clean, FeatureFlow flow, ParsedFeatureValue value, String owner,
            String model, Set<FeatureUse> receivers, Set<FeatureUse> uses) {
        List<Instruction> body = flow.layout.instructions;
        FeatureUse handOff = featureOne(uses.stream().filter(use -> isStaticInvoke(body.get(use.index()).getOpcode())
                && Arrays.stream(invokeRegisters(body.get(use.index()))).anyMatch(r -> receivers.contains(new FeatureUse(use.index(), r)))).toList(),
                "item-owned JSON slot");
        int[] registers = invokeRegisters(body.get(handOff.index()));
        int valueAt = featureOne(java.util.stream.IntStream.range(0, registers.length).boxed().filter(k -> registers[k] == handOff.register()).toList(),
                "parsed value handed to its item helper");
        int itemAt = featureOne(java.util.stream.IntStream.range(0, registers.length).boxed()
                .filter(k -> receivers.contains(new FeatureUse(handOff.index(), registers[k]))).toList(), "item handed to the slot's helper");
        Map.Entry<Method, int[]> helper = featureStaticHelper(clean, body.get(handOff.index()));
        requireFeature(helper != null, reference(body.get(handOff.index())) + " isn't one static method taking what the parser hands it");
        int valueIn = helper.getValue()[valueAt], itemIn = helper.getValue()[itemAt];
        FeatureFlow helperFlow = new FeatureFlow(helper.getKey());
        List<Instruction> code = helperFlow.layout.instructions;
        Set<FeatureUse> items = helperFlow.uses(-1, itemIn);
        FieldReference slot = featureOne(helperFlow.uses(-1, valueIn).stream().filter(use -> {
            Instruction i = code.get(use.index());
            return i.getOpcode() == Opcode.IPUT_OBJECT && ((TwoRegisterInstruction) i).getRegisterA() == use.register()
                    && items.contains(new FeatureUse(use.index(), ((TwoRegisterInstruction) i).getRegisterB()));
        }).map(use -> (FieldReference) ((ReferenceInstruction) code.get(use.index())).getReference())
                .filter(f -> f.getDefiningClass().equals(owner) && f.getType().equals(model)).distinct().toList(),
                "item-owned JSON slot in " + featureSig(helper.getKey()));
        requireFeature(flow.parsedOnEveryPath(value.result(), handOff.index(), handOff.register()),
                "the parser doesn't hand its item helper the exact parsed result or explicit null on every path: " + slot);
        for (int n = 0; n < code.size(); n++) {
            Instruction i = code.get(n);
            if (i.getOpcode() != Opcode.IPUT_OBJECT || !reference(i).equals(slot.toString())) continue;
            TwoRegisterInstruction store = (TwoRegisterInstruction) i;
            requireFeature(helperFlow.sourceOnEveryPath(-1, valueIn, n, store.getRegisterA(), true)
                    && helperFlow.parameterOnEveryPath(n, store.getRegisterB(), itemIn),
                    "the item helper's JSON slot doesn't hold the value and item it was handed on every path: " + slot);
        }
        return slot;
    }

    /** The Compose note instruction [at] of [body] stands for (noteAt), or null. */
    static String featureNote(List<Instruction> body, int at) {
        String s = noteAt(body, at);
        return s != null && COMPOSE_NOTE.matcher(s).matches() ? s : null;
    }

    /** Whether [to] can run after [from], along branches, switches and the handlers of every try an instruction sits in. */
    static boolean featureReaches(FeatureFlow flow, int from, int to) {
        BitSet seen = new BitSet();
        Deque<Integer> work = new ArrayDeque<>(List.of(from));
        seen.set(from);
        while (!work.isEmpty()) {
            int at = work.removeFirst();
            if (at == to) return true;
            List<Integer> next = new ArrayList<>(flow.normal.get(at));
            next.addAll(flow.guarded.get(at));
            for (int n : next) if (!seen.get(n)) { seen.set(n); work.add(n); }
        }
        return false;
    }

    /**
     * Where the value [register] holds at [at] was made, followed back through object moves and casts:
     * {the write, the register it wrote}, or {-1, the register} for the value the method got. Null
     * when more than one write can reach it, or a write and the method's entry.
     */
    static int[] featureSource(FeatureFlow flow, int at, int register) {
        List<Instruction> body = flow.layout.instructions;
        int index = at, held = register;
        for (int step = 0; step < body.size(); step++) {
            Set<Integer> writes = flow.reaching(index, held);
            if (writes.size() != 1) return null;
            int write = writes.iterator().next();
            if (write < 0) return new int[]{-1, held};
            Opcode op = body.get(write).getOpcode();
            if (op == Opcode.CHECK_CAST) index = write;
            else if (op == Opcode.MOVE_OBJECT || op == Opcode.MOVE_OBJECT_FROM16 || op == Opcode.MOVE_OBJECT_16) {
                index = write;
                held = ((TwoRegisterInstruction) body.get(write)).getRegisterB();
            } else return new int[]{write, held};
        }
        return null;
    }

    /** The register [m] keeps this in, past its locals and parameters' words. */
    static int featureThis(Method m) {
        requireFeature(!AccessFlags.STATIC.isSet(m.getAccessFlags()), featureSig(m) + " is static, so it has no this");
        return m.getImplementation().getRegisterCount() - m.getParameterTypes().stream().mapToInt(Registers::slots).sum() - 1;
    }

    /** How many words come before parameter [index] in a call to [callee], this aside. */
    static int featureWord(MethodReference callee, int index) {
        int words = 0;
        for (int p = 0; p < index; p++) words += slots(callee.getParameterTypes().get(p));
        return words;
    }

    /**
     * {guard, start, away, before}: walks back from [target] while each instruction is reached only by
     * falling from the one above, and answers the conditional that is then the single way in, where
     * it goes otherwise, and the check's one way in, or -1 when it has more than one. Refuses a jump,
     * a switch or a handler into the stretch, or more than one way in.
     */
    static int[] featureSoleEntry(FeatureFlow flow, int target, String what) {
        List<Instruction> body = flow.layout.instructions;
        List<List<Integer>> into = new ArrayList<>();
        for (int n = 0; n < body.size(); n++) into.add(new ArrayList<>());
        for (int n = 0; n < body.size(); n++) {
            for (int next : flow.normal.get(n)) into.get(next).add(n);
            for (int next : flow.guarded.get(n)) into.get(next).add(n);
        }
        int start = target;
        while (start > 0 && into.get(start).equals(List.of(start - 1)) && !body.get(start - 1).getOpcode().name.startsWith("if-")) start--;
        requireFeature(into.get(start).size() == 1 && body.get(into.get(start).get(0)).getOpcode().name.startsWith("if-"),
                what + " in " + featureSig(flow.method) + " is reached from " + into.get(start) + " at instruction " + start + ", not through one check");
        int guard = into.get(start).get(0), entry = start;
        List<Integer> away = flow.normal.get(guard).stream().filter(n -> n != entry).toList();
        requireFeature(away.size() == 1, "the check at " + guard + " in " + featureSig(flow.method) + " has no way past " + what);
        return new int[]{guard, start, away.get(0), into.get(guard).size() == 1 ? into.get(guard).get(0) : -1};
    }

    /** Whether [i] makes a new [type]. */
    static boolean featureAllocates(Instruction i, String type) {
        return i.getOpcode() == Opcode.NEW_INSTANCE && reference(i).equals(type);
    }

    /**
     * Throws naming [hook] unless each of [scratch], registers a hook in front of [stock]'s
     * instruction [site] writes for itself, is one nothing reads from there on before writing it,
     * a handler of a try the site sits in included. Every path out of the hook goes to the site or
     * those handlers: featureBody holds branches to the site to the hook's first instruction and
     * relocates each try range around it. A register still read there would be swapped for the
     * hook's own value without a word; the method verifies all the same when the kinds agree.
     */
    static void featureScratch(FeatureFlow stock, int site, String hook, int... scratch) {
        for (int register : scratch) {
            List<Integer> reads = stock.readsFrom(site, register);
            requireFeature(reads.isEmpty(), hook + " writes v" + register + ", which " + featureSig(stock.method)
                    + " reads from its instruction " + site + " on, at " + reads);
        }
    }

    static int registerA(Instruction i) {
        return ((OneRegisterInstruction) i).getRegisterA();
    }

    /** The index a forward branch at [index] lands on, or -1 when it lands between instructions or behind. */
    static int lands(List<Instruction> body, int index) {
        int offset = ((OffsetInstruction) body.get(index)).getCodeOffset(), units = 0, k = index;
        while (units < offset && k < body.size()) units += body.get(k++).getCodeUnits();
        return offset > 0 && units == offset ? k : -1;
    }

    /** The strings a method holds, as {@link #holds} reads them. */
    static Set<String> featureStrings(Method m) {
        Set<String> strings = new HashSet<>();
        for (Instruction i : instructions(m)) if (i instanceof ReferenceInstruction r && r.getReference() instanceof StringReference s) {
            strings.add(s.getString());
        }
        return strings;
    }

    /** A Kotlin lambda's body: invoke or invokeSuspend, taking and answering an Object. */
    static boolean featureIsLambdaBody(Method m) {
        return (m.getName().equals("invoke") || m.getName().equals("invokeSuspend")) && m.getReturnType().equals("Ljava/lang/Object;")
                && m.getParameterTypes().stream().map(CharSequence::toString).toList().equals(List.of("Ljava/lang/Object;"));
    }

    static boolean featureLiteral(Instruction i, long value) {
        return i.getOpcode() == Opcode.CONST_4 && ((WideLiteralInstruction) i).getWideLiteral() == value;
    }

    /** Whether [i] loads an int constant. */
    static boolean featureConstant(Instruction i) {
        Opcode opcode = i.getOpcode();
        return opcode == Opcode.CONST_4 || opcode == Opcode.CONST_16 || opcode == Opcode.CONST || opcode == Opcode.CONST_HIGH16;
    }

    /** As FeatureFlow.origin, but through object moves. */
    static int[] featureObjectOrigin(FeatureFlow flow, int use, int register) {
        while (true) {
            Set<Integer> writes = flow.reaching(use, register);
            if (writes.size() != 1) return null;
            int write = writes.iterator().next();
            if (write < 0) return new int[]{-1, register};
            Opcode opcode = flow.layout.instructions.get(write).getOpcode();
            if (opcode != Opcode.MOVE_OBJECT && opcode != Opcode.MOVE_OBJECT_FROM16 && opcode != Opcode.MOVE_OBJECT_16) return new int[]{write, register};
            use = write;
            register = ((TwoRegisterInstruction) flow.layout.instructions.get(write)).getRegisterB();
        }
    }

    /** The parameter of [method] that arrives in [register], if it's a [type], or -1. */
    static int featureParameter(Method method, int register, String type) {
        int at = method.getImplementation().getRegisterCount() - method.getParameterTypes().stream().mapToInt(Registers::slots).sum();
        for (int p = 0; p < method.getParameterTypes().size(); at += slots(method.getParameterTypes().get(p++))) {
            if (at == register && method.getParameterTypes().get(p).toString().equals(type)) return p;
        }
        return -1;
    }

    /** Whether [register] is the one `this` arrives in. */
    static boolean featureIsThis(Method method, int register) {
        return !AccessFlags.STATIC.isSet(method.getAccessFlags()) && register
                == method.getImplementation().getRegisterCount() - method.getParameterTypes().stream().mapToInt(Registers::slots).sum() - 1;
    }

    /** The boolean parameters of static [method] that [register] holds at [use] on every path. */
    static List<Integer> featureBooleans(Method method, FeatureFlow flow, int use, int register) {
        List<Integer> held = new ArrayList<>();
        int at = method.getImplementation().getRegisterCount() - method.getParameterTypes().stream().mapToInt(Registers::slots).sum();
        for (int p = 0; p < method.getParameterTypes().size(); p++) {
            if (method.getParameterTypes().get(p).toString().equals("Z") && flow.booleanOnEveryPath(use, register, at)) held.add(p);
            at += slots(method.getParameterTypes().get(p));
        }
        return held;
    }

    /** Whether [m] carries a Compose note starting with [note], as Compose's source notes, which end in a line number, are matched. */
    static boolean holdsNote(Method m, String note) {
        for (String held : Tells.of(m).notes()) if (held.startsWith(note)) return true;
        return false;
    }

    /**
     * Where the patches keep the Compose notes Threads stopped shipping, relative to the repository:
     * each line a group key in hex, a tab and the note the group carried.
     */
    static final String NOTE_TABLE = "patches/src/main/resources/app/morphe/patches/threads/misc/extension/compose-notes.tsv";
    /** Each Compose group key compose-notes.tsv knows, and its note. Empty until readNoteTable finds the table. */
    static Map<Integer, String> noteTable = Map.of();

    /**
     * Reads compose-notes.tsv from the repository this script is in, or the one whose scripts folder
     * holds [contracts]. Up to 455 every composable loaded its source note as a string; from 456 on it
     * hands the trace call its group key alone, and the table is how the patches, and this check,
     * still know a group by its note. Without the table only the strings count.
     */
    static void readNoteTable(File contracts) throws Exception {
        List<File> roots = new ArrayList<>();
        String source = System.getProperty("jdk.launcher.sourcefile");
        if (source != null) roots.add(new File(source).getAbsoluteFile().getParentFile().getParentFile());
        if (contracts != null) roots.add(contracts.getAbsoluteFile().getParentFile().getParentFile());
        for (File root : roots) {
            if (root == null) continue;
            File table = new File(root, NOTE_TABLE);
            if (!table.isFile()) continue;
            Map<Integer, String> notes = new HashMap<>();
            for (String line : Files.readAllLines(table.toPath(), StandardCharsets.UTF_8)) {
                if (line.isEmpty()) continue;
                int tab = line.indexOf('\t');
                requireFeature(tab > 0, "Compose note table line without a key: " + line);
                String old = notes.put((int) Long.parseLong(line.substring(0, tab), 16), line.substring(tab + 1));
                requireFeature(old == null, "Compose note table names one key twice: " + line);
            }
            noteTable = notes;
            System.out.println("[diff] Compose note table: " + notes.size() + " keys from " + table);
            return;
        }
        System.out.println("[diff] no Compose note table found; Compose notes are read as strings only");
    }

    /**
     * The Compose note instruction [at] of [body] stands for: the note string it loads (up to 455), or
     * the note compose-notes.tsv has for the group key it loads into the one-int static void call
     * right after it, Compose's trace call (456 on). Null for anything else.
     */
    static String noteAt(List<Instruction> body, int at) {
        Instruction i = body.get(at);
        if (i.getOpcode() == Opcode.CONST_STRING || i.getOpcode() == Opcode.CONST_STRING_JUMBO) {
            return ((StringReference) ((ReferenceInstruction) i).getReference()).getString();
        }
        if ((i.getOpcode() != Opcode.CONST && i.getOpcode() != Opcode.CONST_HIGH16) || at + 1 >= body.size()) return null;
        Instruction call = body.get(at + 1);
        if ((call.getOpcode() != Opcode.INVOKE_STATIC && call.getOpcode() != Opcode.INVOKE_STATIC_RANGE)
                || !(((ReferenceInstruction) call).getReference() instanceof MethodReference trace)) return null;
        int[] registers = invokeRegisters(call);
        if (registers.length != 1 || registers[0] != registerA(i) || !trace.getReturnType().equals("V")
                || trace.getParameterTypes().size() != 1 || !trace.getParameterTypes().get(0).toString().equals("I")) return null;
        return noteTable.get(((NarrowLiteralInstruction) i).getNarrowLiteral());
    }

    /** The narrow and object copies the settings row's arguments are followed back through. */
    static final Set<Opcode> ROW_ARGUMENT_MOVES = Set.of(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
            Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16);

    /** The index of the last instruction before [before] in [body] that writes [register], or -1. */
    static int featureLastWrite(List<Instruction> body, int before, int register) {
        for (int k = before - 1; k >= 0; k--) if (featureWrites(body.get(k), register)) return k;
        return -1;
    }

    /** The last position before [end] in [path], a run of [body]'s indices, whose instruction writes [register], or -1. */
    static int featureLastWrite(List<Instruction> body, List<Integer> path, int end, int register) {
        for (int n = end - 1; n >= 0; n--) if (featureWrites(body.get(path.get(n)), register)) return n;
        return -1;
    }

    /** Whether [i] writes [register], as its destination or the upper half of a wide one. */
    static boolean featureWrites(Instruction i, int register) {
        return i.getOpcode().setsRegister() && i instanceof OneRegisterInstruction
                && (registerA(i) == register || i.getOpcode().setsWideRegister() && registerA(i) + 1 == register);
    }

    /** The ordinal [type]'s static initializer hands its constructor beside [name], as a string and an int literal. */
    static int featureEnumOrdinal(Map<String, List<Method>> clean, String type, String name) {
        Map<Integer, String> strings = new HashMap<>();
        Map<Integer, Long> literals = new HashMap<>();
        List<Long> ordinals = new ArrayList<>();
        for (Instruction i : instructions(featureMethod(clean, type + "-><clinit>()V"))) {
            if (isPlainInvoke(i.getOpcode()) && reference(i).startsWith(type + "-><init>(Ljava/lang/String;I")) {
                List<Integer> registers = callRegisters(i);
                if (name.equals(strings.get(registers.get(1))) && literals.containsKey(registers.get(2))) ordinals.add(literals.get(registers.get(2)));
                continue;
            }
            if (!i.getOpcode().setsRegister() || !(i instanceof OneRegisterInstruction)) continue;
            strings.remove(registerA(i));
            literals.remove(registerA(i));
            Opcode opcode = i.getOpcode();
            if (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) {
                strings.put(registerA(i), ((StringReference) ((ReferenceInstruction) i).getReference()).getString());
            } else if (opcode == Opcode.CONST_4 || opcode == Opcode.CONST_16 || opcode == Opcode.CONST || opcode == Opcode.CONST_HIGH16) {
                literals.put(registerA(i), ((WideLiteralInstruction) i).getWideLiteral());
            }
        }
        return Math.toIntExact(featureOne(ordinals, type + "'s " + name + " constant"));
    }

    static void featureFalseStub(Map<String, List<Method>> patched, String signature, boolean optional) {
        if (optional && !patched.containsKey(signature)) return;
        Method stub = featureMethod(patched, signature);
        List<Instruction> body = instructions(stub);
        requireFeature(AccessFlags.STATIC.isSet(stub.getAccessFlags()) && body.size() == 2 && body.get(0).getOpcode() == Opcode.CONST_4
                && ((WideLiteralInstruction) body.get(0)).getWideLiteral() == 0
                && body.get(1).getOpcode() == (stub.getReturnType().equals("Z") ? Opcode.RETURN : Opcode.RETURN_OBJECT)
                && ((OneRegisterInstruction) body.get(0)).getRegisterA() == ((OneRegisterInstruction) body.get(1)).getRegisterA()
                && stub.getImplementation().getTryBlocks().isEmpty(), "omitted feature has an active accessor: " + signature);
    }

    static void featurePreserveTargets(Map<String, List<Method>> clean, Map<String, List<Method>> patched,
            java.util.function.Predicate<Method> predicate) {
        for (List<Method> definitions : clean.values()) for (Method stock : definitions) if (predicate.test(stock)) {
            Method actual = featureMethod(patched, featureSig(stock));
            if (stock.getImplementation() != null) featureBody(stock, actual, 0, Map.of(), "");
            else {
                featureDeclaration(stock, actual);
                requireFeature(actual.getImplementation() == null, "omitted feature altered " + featureSig(stock));
            }
        }
    }

    static void featureOmittedSuggested(Map<String, List<Method>> clean, Map<String, List<Method>> patched,
            File cleanApk, File patchedApk) throws Exception {
        featureFalseStub(patched, ADS + "isSuggestedUserItem(Ljava/lang/Object;)Z", true);
        featureHostCalls(patched, ADS + "isSuggestedUserItem(Ljava/lang/Object;)Z", Map.of());
        featureOmittedSearchCarousel(clean, patched);
        featureOmittedProfileSuggestions(clean, patched);
        featureHostCalls(patched, RELATED_THREADS, Map.of());
        MultiDexContainer<? extends DexFile> dex = DexFileFactory.loadDexContainer(patchedApk, Opcodes.getDefault());
        for (String entry : dex.getDexEntryNames()) for (ClassDef cd : dex.getEntry(entry).getDexFile().getClasses())
            for (Field field : cd.getFields()) requireFeature(!field.getName().equals(RECORDED_RAW), "omitted suggestion feature added a raw recording field: " + field);
        // Old targets without these kept anchors still get predicate/capture absence checks.
        boolean hasModel = clean.values().stream().flatMap(List::stream).anyMatch(m -> m.getName().equals("<init>") && holds(m, "XDTSuggestedUsers"));
        boolean hasParser = clean.values().stream().flatMap(List::stream).anyMatch(m -> m.getName().equals("unsafeParseFromJson") && holds(m, SUGGESTED_WIRE, KICKSTART_WIRE));
        if (!hasModel || !hasParser) return;
        String item = featureStockMedia(clean).getDefiningClass();
        Method kind = featureItemType(clean, item, "omitted feedItemType getter");
        Method constructor = featureTarget(clean, m -> m.getName().equals("<init>") && holds(m, "XDTSuggestedUsers"), "omitted raw suggestion constructor");
        String model = constructor.getDefiningClass();
        Method parser = featureTarget(clean, m -> m.getName().equals("unsafeParseFromJson") && m.getReturnType().equals("Ljava/lang/Object;")
                && m.getParameterTypes().size() == 1 && holds(m, SUGGESTED_WIRE, KICKSTART_WIRE), "omitted suggestion response parser");
        FeatureFlow root = new FeatureFlow(parser);
        int allocation = featureOne(java.util.stream.IntStream.range(0, root.layout.instructions.size()).boxed()
                .filter(n -> root.layout.instructions.get(n).getOpcode() == Opcode.NEW_INSTANCE && reference(root.layout.instructions.get(n)).equals(item)).toList(), "omitted feed-item allocation");
        ParsedFeatureValue value = root.parsed(SUGGESTED_WIRE, model);
        Set<FeatureUse> receivers = root.uses(allocation, -1);
        FieldReference slot = featureSlot(clean, root, value, item, model, receivers, allocation);
        MethodReference wrapper = featureWrapper(featureItemScopes(clean, root, receivers), slot, model);
        Set<String> owners = Set.of(item, kind.getReturnType(), model, parser.getDefiningClass(), value.parser(), wrapper.getDefiningClass());
        featurePreserveCards(featureClasses(cleanApk, owners), featureClasses(patchedApk, owners), patched, null, null);
    }

    /** Left out, Block background-return feed refresh makes no call and leaves the four methods it hooks as Threads wrote them. */
    static void featureOmittedReturnRefresh(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        for (String callee : List.of(HOLD_HOT_START, RESET_TO_FEED, WARM_START, CACHED_POSTS)) featureHostCalls(patched, callee, Map.of());
        Set<String> hooked = new HashSet<>();
        for (ReturnSite site : featureReturnSites(clean).values()) hooked.add(featureSig(site.stock));
        hooked.add(featureSig(featureHotStartStore(clean).method()));
        featurePreserveTargets(clean, patched, m -> hooked.contains(featureSig(m)));
    }

    /**
     * Left out, Disable video autoplay makes no call and leaves PostVideo, its effect, the viewer
     * and the feed posts, Instagram posts, trend previews and ad cards that call it, and the
     * prefetch skip test with the data saver check and the methods around it, as Threads wrote them.
     */
    static void featureOmittedVideoAutoplay(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, HOLD_VIDEO, Map.of());
        featureHostCalls(patched, SKIP_PREFETCH, Map.of());
        VideoSites sites = featureVideoSites(clean);
        PrefetchSites prefetch = featurePrefetchSites(clean);
        Set<String> hooked = new HashSet<>(List.of(featureSig(sites.postVideo()), featureSig(sites.effect()), featureSig(prefetch.skip())));
        hooked.add(featureSig(prefetch.dispatcher()));
        for (Method kept : prefetch.savers()) hooked.add(featureSig(kept));
        for (Method kept : prefetch.others()) hooked.add(featureSig(kept));
        for (Method forwarder : sites.forwarders()) hooked.add(featureSig(forwarder));
        for (Method caller : sites.calls().keySet()) hooked.add(featureSig(caller));
        for (Method viewer : sites.viewers()) hooked.add(featureSig(viewer));
        featurePreserveTargets(clean, patched, m -> hooked.contains(featureSig(m)));
    }

    /** Left out, Pure black dark mode makes no call and leaves the theme, its color helpers and the schemes' initializer as Threads wrote them. */
    static void featureOmittedPureBlack(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, PURE_ARGB, Map.of());
        featureHostCalls(patched, PURE_COLOR, Map.of());
        PureBlackSites sites = featurePureBlackSites(clean);
        Set<String> hooked = new HashSet<>(List.of(featureSig(sites.initializer())));
        for (Method builder : sites.builders().keySet()) hooked.add(featureSig(builder));
        featurePreserveTargets(clean, patched, m -> hooked.contains(featureSig(m)));
    }

    /**
     * Left out, the settings row makes no call, leaves Threads' settings list and both its rows as
     * Threads wrote them, and leaves showRow, when the extension has it, the empty stub it ships as.
     * Copy text, which comes only with the settings patch, is left out along with it.
     */
    static void featureOmittedSettingsRow(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, ADD_ROW, Map.of());
        SettingsRowSites sites = featureSettingsRowSites(clean);
        Set<String> hooked = new HashSet<>(List.of(featureSig(sites.list()), featureSig(sites.row()), featureSig(sites.accounts())));
        featurePreserveTargets(clean, patched, m -> hooked.contains(featureSig(m)));
        if (patched.containsKey(SHOW_ROW)) requireFeature(instructions(featureMethod(patched, SHOW_ROW)).stream().map(Instruction::getOpcode)
                .toList().equals(List.of(Opcode.RETURN_VOID)), "omitted settings row wrote " + SHOW_ROW);
        featureOmittedCopyText(clean, patched);
    }

    /** Every class in [apk] by type, keeping duplicates so a lookup can refuse them. */
    static Map<String, List<ClassDef>> featureClassIndex(File apk) throws Exception {
        Map<String, List<ClassDef>> classes = new HashMap<>();
        MultiDexContainer<? extends DexFile> dex = DexFileFactory.loadDexContainer(apk, Opcodes.getDefault());
        for (String entry : dex.getDexEntryNames()) for (ClassDef cd : dex.getEntry(entry).getDexFile().getClasses())
            classes.computeIfAbsent(cd.getType(), k -> new ArrayList<>()).add(cd);
        return classes;
    }

    static MethodReference callee(Instruction i) {
        return (MethodReference) ((ReferenceInstruction) i).getReference();
    }

    static List<String> featureParams(MethodReference m) {
        List<String> params = new ArrayList<>();
        for (CharSequence type : m.getParameterTypes()) params.add(type.toString());
        return params;
    }

    /**
     * The getter on [type] for the model field [field]: the one instance method taking nothing and
     * answering [returns] that loads the Java hash of the field's name, which the models read the
     * server's tree by however the release shortened the getter's own name. It may load it in a
     * static method it shares, see [featurePandoReads].
     */
    static Method featurePandoGetter(Map<String, List<ClassDef>> classes, String type, String field, String returns) {
        int key = field.hashCode();
        List<Method> getters = new ArrayList<>();
        for (Method m : featureSaveClass(classes, type).getMethods()) {
            if (!m.getParameterTypes().isEmpty() || AccessFlags.STATIC.isSet(m.getAccessFlags())) continue;
            if (returns == null ? !m.getReturnType().startsWith("L") : !m.getReturnType().equals(returns)) continue;
            if (featurePandoReads(classes, m, key)) getters.add(m);
        }
        requireFeature(getters.size() == 1, "expected one getter on " + type + " answering " + returns + " for " + field + ", found "
                + (getters.isEmpty() ? "none" : String.join(", ", getters.stream().map(Method::getName).toList())));
        return getters.get(0);
    }

    /**
     * Whether [getter] loads [key] itself, or does nothing but hand itself to a static method that
     * loads it and answer with the result, as 460's arm64 builds do for a field many models have.
     */
    static boolean featurePandoReads(Map<String, List<ClassDef>> classes, Method getter, int key) {
        List<Instruction> body = instructions(getter);
        if (body.stream().anyMatch(i -> java.util.Objects.equals(featureSaveConstant(i), key))) return true;
        if (body.size() != 3 || body.get(0).getOpcode() != Opcode.INVOKE_STATIC || body.get(1).getOpcode() != Opcode.MOVE_RESULT_OBJECT
                || body.get(2).getOpcode() != Opcode.RETURN_OBJECT || registerA(body.get(1)) != registerA(body.get(2))
                || !Arrays.equals(invokeRegisters(body.get(0)), new int[]{getter.getImplementation().getRegisterCount() - 1})) return false;
        MethodReference shared = callee(body.get(0));
        if (!shared.getReturnType().equals(getter.getReturnType())) return false;
        for (ClassDef owner : classes.getOrDefault(shared.getDefiningClass(), List.of())) for (Method m : owner.getMethods()) {
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) && featureSig(m).equals(featureSig(shared))
                    && instructions(m).stream().anyMatch(i -> java.util.Objects.equals(featureSaveConstant(i), key))) return true;
        }
        return false;
    }

    /** Whether [owner] declares [name], taking nothing and answering [returns]. */
    static boolean featureDeclares(ClassDef owner, String name, String returns) {
        for (Method m : owner.getMethods()) if (m.getName().equals(name) && m.getParameterTypes().isEmpty() && m.getReturnType().equals(returns)) return true;
        return false;
    }

    /** The nullable counter unboxed and serialized under key on text_post_app_info, never the outer media. */
    static String featureCountGetter(Map<String, List<ClassDef>> classes, Method writer, List<Instruction> code,
                                             String info, String key) {
        // The outer media writes a count under the same key, on 460 in this same method.
        List<Integer> keys = new ArrayList<>();
        for (int i = 5; i < code.size(); i++) {
            if (featureIsString(code.get(i), key) && reference(code.get(i - 5)).startsWith(info + "->")) keys.add(i);
        }
        int n = featureOne(keys, key + " of " + info + " in " + featureSig(writer));
        requireFeature(n >= 5 && n + 1 < code.size() && code.get(n - 5).getOpcode() == Opcode.INVOKE_INTERFACE
                && code.get(n - 4).getOpcode() == Opcode.MOVE_RESULT_OBJECT && code.get(n - 3).getOpcode() == Opcode.IF_EQZ
                && code.get(n - 2).getOpcode() == Opcode.INVOKE_VIRTUAL && code.get(n - 1).getOpcode() == Opcode.MOVE_RESULT
                && code.get(n + 1).getOpcode() == Opcode.INVOKE_VIRTUAL, "unrecognized " + key + " write in " + featureSig(writer));
        MethodReference getter = callee(code.get(n - 5)), unbox = callee(code.get(n - 2)), write = callee(code.get(n + 1));
        int boxed = registerA(code.get(n - 4));
        int[] args = invokeRegisters(code.get(n + 1));
        requireFeature(getter.getDefiningClass().equals(info) && getter.getReturnType().equals("Ljava/lang/Integer;")
                && getter.getParameterTypes().isEmpty() && featureDeclares(featureSaveInterface(classes, info), getter.getName(), getter.getReturnType())
                && boxed == registerA(code.get(n - 3)) && Arrays.equals(invokeRegisters(code.get(n - 2)), new int[]{boxed})
                && Set.of("Ljava/lang/Number;->intValue()I", "Ljava/lang/Integer;->intValue()I").contains(unbox.toString())
                && featureParams(write).equals(List.of("Ljava/lang/String;", "I")) && write.getReturnType().equals("V")
                && args.length == 3 && args[1] == registerA(code.get(n)) && args[2] == registerA(code.get(n - 1)),
                key + " does not serialize a nullable Integer from " + info + " in " + featureSig(writer));
        return getter.toString();
    }

    static boolean featureIsString(Instruction i, String value) {
        return (i.getOpcode() == Opcode.CONST_STRING || i.getOpcode() == Opcode.CONST_STRING_JUMBO) && reference(i).equals(value);
    }

    /** Each host method calling [callee], with how many times, outside the extension. */
    static Map<String, Integer> featureCallers(Map<String, List<Method>> methods, String callee) {
        Map<String, Integer> found = new TreeMap<>();
        for (List<Method> definitions : methods.values()) for (Method m : definitions) {
            if (m.getDefiningClass().startsWith(OWN)) continue;
            int count = callSites(m, callee).size();
            if (count > 0) found.merge(featureSig(m), count, Integer::sum);
        }
        return found;
    }

    /** Whether the stub [signature] checks its argument is a [type] first, then calls exactly [calls], in order. */
    static void featureStubReads(Map<String, List<Method>> patched, String signature, String type, List<String> calls) {
        List<Instruction> stub = instructions(featureMethod(patched, signature));
        requireFeature(!stub.isEmpty() && stub.get(0).getOpcode() == Opcode.INSTANCE_OF && reference(stub.get(0)).equals(type),
                signature + " doesn't check its argument is a " + type + " first");
        List<String> called = new ArrayList<>();
        for (Instruction i : stub) {
            String r = reference(i);
            if (r.contains("->") && r.contains("(")) called.add(r);
        }
        requireFeature(called.equals(calls), signature + " calls " + called + ", expected " + calls);
    }

    /** The post's text read the patch writes in, as [featurePostTextRead] finds it. */
    static void featureTextStub(Map<String, List<Method>> patched) {
        String signature = COMMENTS + "mediaText(Ljava/lang/Object;)Ljava/lang/String;";
        PostTextRead text = featurePostTextRead(CLEAN_CLASSES);
        List<Instruction> stub = instructions(featureMethod(patched, signature));
        int at = featureCommentsRead(stub, signature, featurePost(), text.field());
        featureCommentsCall(stub, at, signature, Opcode.INVOKE_INTERFACE, featureSig(text.body()));
    }

    /** Whether [m] answers Pando's String field [field] and nothing else: the hash of its name, then the read. */
    static boolean featureReadsPandoString(Method m, String field) {
        List<Instruction> body = instructions(m);
        if (body.size() != 4 || body.get(0).getOpcode() != Opcode.CONST
                || ((NarrowLiteralInstruction) body.get(0)).getNarrowLiteral() != field.hashCode()) return false;
        if (!(body.get(1) instanceof ReferenceInstruction) || !(((ReferenceInstruction) body.get(1)).getReference() instanceof MethodReference)) return false;
        MethodReference read = (MethodReference) ((ReferenceInstruction) body.get(1)).getReference();
        return read.getName().equals("getStringValueByHashCode") && featureParams(read).equals(List.of("I"))
                && read.getReturnType().equals("Ljava/lang/String;")
                && body.get(2).getOpcode() == Opcode.MOVE_RESULT_OBJECT && body.get(3).getOpcode() == Opcode.RETURN_OBJECT;
    }

    /** Whether the extension's stub [signature] still calls something on [definingClass], as the patch wrote it. */
    static void featureStubCalls(Map<String, List<Method>> patched, String signature, String definingClass) {
        Method stub = featureMethod(patched, signature);
        boolean calls = instructions(stub).stream().map(Support::reference)
                .anyMatch(r -> r.startsWith(definingClass + "->"));
        requireFeature(calls, signature + " doesn't call " + definingClass);
    }

    /** The register [m]'s parameter [index] arrives in, and `this` for -1, a long or a double taking two. */
    static int featureParameterRegister(Method m, int index) {
        int at = m.getImplementation().getRegisterCount() - m.getParameterTypes().stream().mapToInt(Registers::slots).sum();
        if (index < 0) return at - 1;
        for (int p = 0; p < index; p++) at += slots(m.getParameterTypes().get(p));
        return at;
    }

    /** [stock] in the patched build as Threads shipped it: the same declaration, body, branches and handlers. */
    static void featureShipped(Map<String, List<Method>> patched, Method stock) {
        featureBody(stock, featureMethod(patched, featureSig(stock)), 0, Map.of(), "");
    }

    /** The code units [body] holds from [from] up to [to], not counting [to]. */
    static int featureUnits(List<Instruction> body, int from, int to) {
        int units = 0;
        for (int n = from; n < to; n++) units += body.get(n).getCodeUnits();
        return units;
    }

    /** Whether [i] is an [opcode] test of [register] whose jump lands [units] code units on. */
    static boolean featureBranch(Instruction i, Opcode opcode, int register, int units) {
        return i.getOpcode() == opcode && registerA(i) == register && ((OffsetInstruction) i).getCodeOffset() == units;
    }

    /** The host's methods loading [value]. */
    static List<Method> featureHolders(Map<String, List<Method>> clean, String value) {
        List<Method> found = new ArrayList<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (!m.getDefiningClass().startsWith(OWN) && holds(m, value)) found.add(m);
        }
        return found;
    }

    /**
     * A question put first in a method, as the patches that let the extension stop one write it: the
     * extension's static boolean [asked], taking the registers [handed], answered into v0, then a test
     * of v0 by [test] that jumps past [leave] to the method's own first instruction. Answers the
     * hook's length.
     */
    static FeatureInsert featureAskFirst(String signature, String asked, Opcode test, List<Opcode> leave, int... handed) {
        return (now, at) -> {
            int end = at + 3 + leave.size();
            requireFeature(end <= now.size() && isStaticInvoke(now.get(at).getOpcode()) && reference(now.get(at)).equals(asked)
                    && Arrays.equals(invokeRegisters(now.get(at)), handed) && now.get(at + 1).getOpcode() == Opcode.MOVE_RESULT
                    && registerA(now.get(at + 1)) == 0, signature + " doesn't ask " + asked + " into v0 first thing");
            requireFeature(featureBranch(now.get(at + 2), test, 0, featureUnits(now, at + 2, end)),
                    signature + " doesn't go on to its own first instruction on " + asked + "'s " + (test == Opcode.IF_NEZ ? "yes" : "no"));
            for (int n = 0; n < leave.size(); n++) {
                requireFeature(now.get(at + 3 + n).getOpcode() == leave.get(n), signature + " leaves another way than "
                        + leave.stream().map(o -> o.name).toList() + " past " + asked);
            }
            return end - at;
        };
    }

    static final Set<Opcode> FEATURE_OBJECT_MOVES = Set.of(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16);

    static final Set<Opcode> FEATURE_NARROW_MOVES = Set.of(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16);

    /** [signature], when the extension has it, still the empty stub it ships as: return-void, or a zero or null returned. */
    static void featureStubShipped(Map<String, List<Method>> patched, String signature) {
        if (!patched.containsKey(signature)) return;
        List<Instruction> body = instructions(featureMethod(patched, signature));
        boolean shipped = body.size() == 1 ? body.get(0).getOpcode() == Opcode.RETURN_VOID
                : body.size() == 2 && body.get(0).getOpcode() == Opcode.CONST_4 && ((WideLiteralInstruction) body.get(0)).getWideLiteral() == 0
                        && (body.get(1).getOpcode() == Opcode.RETURN || body.get(1).getOpcode() == Opcode.RETURN_OBJECT)
                        && registerA(body.get(0)) == registerA(body.get(1));
        requireFeature(shipped, "omitted feature wrote " + signature);
    }

    /** Whether [body] runs exactly [opcodes], in order. */
    static boolean featureRuns(List<Instruction> body, List<Opcode> opcodes) {
        return body.stream().map(Instruction::getOpcode).toList().equals(opcodes);
    }
    static final Set<Opcode> FEATURE_INSTANCE_CALLS = Set.of(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE,
            Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE);

    /** Whether [i] is a call on an object that takes nothing and answers a boolean, as a question to the pacer is. */
    static boolean featureAsks(Instruction i) {
        return FEATURE_INSTANCE_CALLS.contains(i.getOpcode()) && ((ReferenceInstruction) i).getReference() instanceof MethodReference called
                && called.getParameterTypes().isEmpty() && called.getReturnType().equals("Z");
    }

    /** The register the move-result right after the call at [ask] in [body] takes the answer into, or -1 without one. */
    static int featureAnswer(List<Instruction> body, int ask) {
        return ask + 1 < body.size() && body.get(ask + 1).getOpcode() == Opcode.MOVE_RESULT ? registerA(body.get(ask + 1)) : -1;
    }
}
