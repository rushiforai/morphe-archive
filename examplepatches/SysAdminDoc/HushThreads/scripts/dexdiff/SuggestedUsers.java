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

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static dexdiff.FeedPage.*;
import static dexdiff.Flow.*;
import static dexdiff.Names.*;
import static dexdiff.ProfileSuggestions.*;
import static dexdiff.Registers.*;
import static dexdiff.RelatedThreads.*;
import static dexdiff.SearchCarousel.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Hide suggested users in the feed. */
final class SuggestedUsers {
    /** Resolve the selected content from the allocation that consumes each target raw slot.
     * A populated raw slot alone does not prove the vendor selected it as the active card. */
    static FieldReference featureActiveContent(List<ItemScope> scopes, FieldReference slot, MethodReference wrapper, String item) {
        Set<FieldReference> stores = new HashSet<>();
        for (ItemScope scope : scopes) {
            FeatureFlow flow = scope.flow();
            Set<Integer> constructors = new HashSet<>();
            List<Instruction> body = flow.layout.instructions;
            for (int n = 0; n < body.size(); n++) {
                if (body.get(n).getOpcode() != Opcode.IGET_OBJECT || !reference(body.get(n)).equals(slot.toString())) continue;
                for (FeatureUse use : flow.uses(n, -1)) {
                    Instruction call = body.get(use.index());
                    if (isPlainInvoke(call.getOpcode()) && reference(call).equals(featureSig(wrapper))
                            && invokeRegisters(call).length == 2 && invokeRegisters(call)[1] == use.register()) constructors.add(use.index());
                }
            }
            for (int n = 0; n < body.size(); n++) {
                if (body.get(n).getOpcode() != Opcode.NEW_INSTANCE || !reference(body.get(n)).equals(wrapper.getDefiningClass())) continue;
                Set<FeatureUse> allocations = flow.uses(n, -1);
                boolean constructs = allocations.stream().anyMatch(use -> constructors.contains(use.index())
                        && invokeRegisters(body.get(use.index()))[0] == use.register());
                if (!constructs) continue;
                for (FeatureUse use : allocations) {
                    Instruction i = body.get(use.index());
                    if (i.getOpcode() != Opcode.IPUT_OBJECT || ((TwoRegisterInstruction) i).getRegisterA() != use.register()
                            || !scope.items().contains(new FeatureUse(use.index(), ((TwoRegisterInstruction) i).getRegisterB()))) continue;
                    FieldReference field = (FieldReference) ((ReferenceInstruction) i).getReference();
                    if (field.getDefiningClass().equals(item) && field.getType().startsWith("L")) stores.add(field);
                }
            }
        }
        return featureOne(new ArrayList<>(stores), "active content field consuming " + slot);
    }

    static void featureRecordableWrapper(Method wrapper, String model) {
        requireFeature(wrapper.getParameterTypes().equals(List.of(model)) && !AccessFlags.STATIC.isSet(wrapper.getAccessFlags())
                && wrapper.getReturnType().equals("V") && wrapper.getImplementation() != null, "raw wrapper constructor signature changed");
        int input = wrapper.getImplementation().getRegisterCount() - 1;
        requireFeature(input - 1 >= 2 && wrapper.getImplementation().getTryBlocks().isEmpty(), "raw wrapper has no safe unprotected recorder registers");
        boolean returns = false;
        for (Instruction i : wrapper.getImplementation().getInstructions()) {
            if (i.getOpcode() == Opcode.RETURN_VOID) returns = true;
            if (!i.getOpcode().setsRegister()) continue;
            int destination = ((OneRegisterInstruction) i).getRegisterA();
            int last = destination + (i.getOpcode().setsWideRegister() ? 1 : 0);
            requireFeature(last < input - 1 || destination > input, "raw wrapper overwrites its original receiver or parameter");
        }
        requireFeature(returns, "raw wrapper has no constructor return to record");
    }

    static void featurePreserveCards(Map<String, ClassDef> before, Map<String, ClassDef> after,
            Map<String, List<Method>> patched, Method wrapper, Field recordedRaw) {
        for (String owner : before.keySet()) {
            ClassDef stock = before.get(owner), actual = after.get(owner);
            requireFeature(stock.getAccessFlags() == actual.getAccessFlags() && java.util.Objects.equals(stock.getSuperclass(), actual.getSuperclass())
                    && stock.getInterfaces().equals(actual.getInterfaces()) && java.util.Objects.equals(stock.getSourceFile(), actual.getSourceFile())
                    && stock.getAnnotations().equals(actual.getAnnotations()), "stock card class declaration changed: " + owner);
            Map<String, Field> fields = new HashMap<>(), actualFields = new HashMap<>();
            for (Field field : stock.getFields()) requireFeature(fields.put(field.toString(), field) == null, "duplicate stock card field: " + field);
            if (recordedRaw != null && owner.equals(wrapper.getDefiningClass())) fields.put(recordedRaw.toString(), recordedRaw);
            for (Field field : actual.getFields()) requireFeature(actualFields.put(field.toString(), field) == null, "duplicate patched card field: " + field);
            requireFeature(fields.keySet().equals(actualFields.keySet()), "stock card fields changed: " + owner);
            for (String field : fields.keySet()) featureFieldDeclaration(fields.get(field), actualFields.get(field));
            Set<String> methods = new HashSet<>(), actualMethods = new HashSet<>();
            for (Method m : actual.getMethods()) actualMethods.add(featureSig(m));
            for (Method m : stock.getMethods()) {
                methods.add(featureSig(m));
                Method p = featureMethod(patched, featureSig(m));
                if (m.getImplementation() == null) {
                    featureDeclaration(m, p);
                    requireFeature(p.getImplementation() == null, "stock card declaration changed: " + featureSig(m));
                } else featureBody(m, p, 0, Map.of(), "", recordedRaw != null && featureSig(m).equals(featureSig(wrapper)) ? recordedRaw : null);
            }
            requireFeature(methods.equals(actualMethods), "stock card methods added or removed: " + owner);
        }
    }

    /**
     * The id field of the row Threads builds on the phone after a follow. Stock methods that load
     * [CHAINING_WIRE] hand the SUGGESTED_USERS kind, on every path, to one item constructor taking
     * one kind and one String, and that constructor stores its String parameter in this field.
     */
    static FieldReference featureChainingId(Map<String, List<Method>> clean, String item, String enumType, FieldReference suggestedKind) {
        Set<String> constructors = new TreeSet<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (m.getImplementation() == null || !holds(m, CHAINING_WIRE)) continue;
            FeatureFlow flow = new FeatureFlow(m);
            List<Instruction> code = flow.layout.instructions;
            for (int at = 0; at < code.size(); at++) {
                Instruction call = code.get(at);
                if (call.getOpcode() != Opcode.INVOKE_DIRECT && call.getOpcode() != Opcode.INVOKE_DIRECT_RANGE) continue;
                MethodReference callee = (MethodReference) ((ReferenceInstruction) call).getReference();
                if (!callee.getDefiningClass().equals(item) || !callee.getName().equals("<init>")) continue;
                List<String> types = callee.getParameterTypes().stream().map(CharSequence::toString).toList();
                if (java.util.Collections.frequency(types, enumType) != 1 || java.util.Collections.frequency(types, FEATURE_STRING) != 1) continue;
                int word = 1;
                for (int k = 0; k < types.indexOf(enumType); k++) word += slots(types.get(k));
                int register = invokeRegisters(call)[word], site = at;
                List<Integer> loads = new ArrayList<>();
                for (int n = 0; n < code.size(); n++) if (code.get(n).getOpcode() == Opcode.SGET_OBJECT
                        && reference(code.get(n)).equals(suggestedKind.toString()) && flow.uses(n, -1).contains(new FeatureUse(site, register))) loads.add(n);
                if (loads.isEmpty()) continue;
                int load = featureOne(loads, "SUGGESTED_USERS load for the chaining row in " + featureSig(m));
                requireFeature(flow.sourceOnEveryPath(load, -1, at, register, false), "chaining row kind is not SUGGESTED_USERS on every path in " + featureSig(m));
                constructors.add(featureSig(callee));
            }
        }
        Method constructor = featureMethod(clean, featureOne(new ArrayList<>(constructors), "chaining row constructor"));
        List<String> types = constructor.getParameterTypes().stream().map(CharSequence::toString).toList();
        int thisRegister = constructor.getImplementation().getRegisterCount() - 1 - types.stream().mapToInt(Registers::slots).sum();
        int parameterRegister = thisRegister + 1;
        for (int n = 0; n < types.indexOf(FEATURE_STRING); n++) parameterRegister += slots(types.get(n));
        FeatureFlow flow = new FeatureFlow(constructor);
        int parameter = parameterRegister;
        FieldReference field = featureOne(flow.uses(-1, parameter).stream().filter(use -> {
            Instruction i = flow.layout.instructions.get(use.index());
            return i.getOpcode() == Opcode.IPUT_OBJECT && ((TwoRegisterInstruction) i).getRegisterA() == use.register()
                    && ((TwoRegisterInstruction) i).getRegisterB() == thisRegister;
        }).map(use -> (FieldReference) ((ReferenceInstruction) flow.layout.instructions.get(use.index())).getReference())
                .filter(f -> f.getDefiningClass().equals(item) && f.getType().equals(FEATURE_STRING)).distinct().toList(), "chaining row id field");
        for (int n = 0; n < flow.layout.instructions.size(); n++) {
            Instruction i = flow.layout.instructions.get(n);
            if (i.getOpcode() != Opcode.IPUT_OBJECT || !reference(i).equals(field.toString())) continue;
            requireFeature(flow.parameterOnEveryPath(n, ((TwoRegisterInstruction) i).getRegisterA(), parameter)
                    && flow.parameterOnEveryPath(n, ((TwoRegisterInstruction) i).getRegisterB(), thisRegister),
                    "chaining row id writer does not store the constructor's String on every path");
        }
        return field;
    }

    /** The feed item's getter for its unit type: its method naming "feedItemType", or, since 460 moved
     * that name into a static that only throws, its one method calling that static. */
    static Method featureItemType(Map<String, List<Method>> clean, String item, String label) {
        Method named = featureTarget(clean, m -> m.getDefiningClass().equals(item) && holds(m, "feedItemType"), label + "'s name");
        boolean thrower = AccessFlags.STATIC.isSet(named.getAccessFlags());
        String call = featureSig(named);
        return featureTarget(clean, m -> m.getDefiningClass().equals(item) && m.getParameterTypes().isEmpty()
                && m.getReturnType().startsWith("L") && m.getReturnType().equals(named.getReturnType())
                && !AccessFlags.STATIC.isSet(m.getAccessFlags()) && AccessFlags.PUBLIC.isSet(m.getAccessFlags())
                && (thrower ? instructions(m).stream().anyMatch(i -> reference(i).equals(call)) : holds(m, "feedItemType")), label);
    }

    /** Card fields are resolved from stock JSON keys, constructor arguments and enum allocation.
     * The generated predicate must then match every guard, receiver, branch and result register. */
    static void featureSuggested(Map<String, List<Method>> clean, Map<String, List<Method>> patched,
            File cleanApk, File patchedApk) throws Exception {
        MethodReference media = featureFeedPage(clean, patched);
        String item = media.getDefiningClass();
        Method kind = featureItemType(clean, item, "feedItemType getter");
        String enumType = kind.getReturnType();
        Method initializer = featureMethod(clean, enumType + "-><clinit>()V");
        FieldReference suggestedKind = featureEnum(initializer, SUGGESTED_WIRE, "SUGGESTED_USERS", enumType);
        FieldReference kickstartKind = featureEnum(initializer, KICKSTART_WIRE, "KICKSTART_FEED_UNIT", enumType);
        Method constructor = featureTarget(clean, m -> m.getName().equals("<init>") && m.getReturnType().equals("V")
                && holds(m, "XDTSuggestedUsers"), "raw suggestion constructor");
        String model = constructor.getDefiningClass();
        Method parser = featureTarget(clean, m -> m.getName().equals("unsafeParseFromJson") && m.getReturnType().equals("Ljava/lang/Object;")
                && m.getParameterTypes().size() == 1 && holds(m, SUGGESTED_WIRE, KICKSTART_WIRE), "suggestion response parser");
        FeatureFlow root = new FeatureFlow(parser);
        int allocation = featureOne(java.util.stream.IntStream.range(0, root.layout.instructions.size()).boxed()
                .filter(n -> root.layout.instructions.get(n).getOpcode() == Opcode.NEW_INSTANCE
                        && reference(root.layout.instructions.get(n)).equals(item)).toList(), "parsed feed-item allocation");
        Set<FeatureUse> receivers = root.uses(allocation, -1);
        ParsedFeatureValue suggested = root.parsed(SUGGESTED_WIRE, model), kickstart = root.parsed(KICKSTART_WIRE, model);
        FieldReference suggestedSlot = featureSlot(clean, root, suggested, item, model, receivers, allocation);
        FieldReference kickstartSlot = featureSlot(clean, root, kickstart, item, model, receivers, allocation);
        List<ItemScope> scopes = featureItemScopes(clean, root, receivers);
        requireFeature(!suggestedSlot.equals(kickstartSlot) && suggested.parser().equals(kickstart.parser()), "card slots are not distinct with one raw parser");
        Method rawParser = featureTarget(clean, m -> m.getDefiningClass().equals(suggested.parser()) && m.getName().equals("unsafeParseFromJson")
                && m.getReturnType().equals("Ljava/lang/Object;") && m.getParameterTypes().equals(parser.getParameterTypes()) && holds(m, "netego_type"), "raw netego_type parser");
        FeatureFlow raw = new FeatureFlow(rawParser);
        ParsedFeatureValue rawValue = raw.parsed("netego_type", FEATURE_STRING);
        Set<Integer> arguments = new HashSet<>();
        for (FeatureUse use : raw.uses(rawValue.result(), -1)) {
            Instruction call = raw.layout.instructions.get(use.index());
            if (!isPlainInvoke(call.getOpcode()) || !reference(call).equals(featureSig(constructor))) continue;
            int[] args = invokeRegisters(call);
            int word = 1;
            for (int n = 0; n < constructor.getParameterTypes().size(); n++) {
                CharSequence parameter = constructor.getParameterTypes().get(n);
                if (word < args.length && args[word] == use.register() && parameter.equals(FEATURE_STRING)) arguments.add(n);
                word += slots(parameter);
            }
        }
        int argument = featureOne(new ArrayList<>(arguments), "netego_type constructor argument");
        int argumentWord = 1;
        for (int n = 0; n < argument; n++) argumentWord += slots(constructor.getParameterTypes().get(n));
        for (int n = 0; n < raw.layout.instructions.size(); n++) {
            Instruction i = raw.layout.instructions.get(n);
            if (!isPlainInvoke(i.getOpcode()) || !reference(i).equals(featureSig(constructor))) continue;
            int[] args = invokeRegisters(i);
            requireFeature(argumentWord < args.length && raw.parsedOnEveryPath(rawValue.result(), n, args[argumentWord]),
                    "netego_type constructor argument does not preserve its exact parsed result or explicit null on every path");
        }
        int thisRegister = constructor.getImplementation().getRegisterCount() - 1 - constructor.getParameterTypes().stream().mapToInt(Registers::slots).sum();
        int parameterRegister = thisRegister + 1;
        for (int n = 0; n < argument; n++) parameterRegister += slots(constructor.getParameterTypes().get(n));
        FeatureFlow modelFlow = new FeatureFlow(constructor);
        FieldReference rawType = featureOne(modelFlow.uses(-1, parameterRegister).stream().filter(use -> {
            Instruction i = modelFlow.layout.instructions.get(use.index());
            return i.getOpcode() == Opcode.IPUT_OBJECT && ((TwoRegisterInstruction) i).getRegisterA() == use.register()
                    && ((TwoRegisterInstruction) i).getRegisterB() == thisRegister;
        }).map(use -> (FieldReference) ((ReferenceInstruction) modelFlow.layout.instructions.get(use.index())).getReference())
                .filter(f -> f.getDefiningClass().equals(model) && f.getType().equals(FEATURE_STRING)).distinct().toList(), "constructor-owned netego_type field");
        List<Integer> rawStores = new ArrayList<>();
        for (int n = 0; n < modelFlow.layout.instructions.size(); n++) {
            Instruction i = modelFlow.layout.instructions.get(n);
            if (i.getOpcode() == Opcode.IPUT_OBJECT && reference(i).equals(rawType.toString())) rawStores.add(n);
        }
        int rawStore = featureOne(rawStores, "single netego_type constructor writer");
        TwoRegisterInstruction rawWrite = (TwoRegisterInstruction) modelFlow.layout.instructions.get(rawStore);
        requireFeature(modelFlow.parameterOnEveryPath(rawStore, rawWrite.getRegisterB(), thisRegister)
                && modelFlow.parameterOnEveryPath(rawStore, rawWrite.getRegisterA(), parameterRegister),
                "netego_type writer does not preserve the parsed constructor parameter on every path");
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (!m.getDefiningClass().equals(model) || featureSig(m).equals(featureSig(constructor))) continue;
            requireFeature(instructions(m).stream().noneMatch(i -> i.getOpcode() == Opcode.IPUT_OBJECT && reference(i).equals(rawType.toString())),
                    "netego_type has another model writer: " + featureSig(m));
        }
        MethodReference wrapperCall = featureWrapper(scopes, suggestedSlot, model);
        requireFeature(featureSig(wrapperCall).equals(featureSig(featureWrapper(scopes, kickstartSlot, model))), "card slots use different wrappers");
        Method wrapper = featureMethod(clean, featureSig(wrapperCall));
        FieldReference activeContent = featureActiveContent(scopes, suggestedSlot, wrapperCall, item);
        requireFeature(activeContent.equals(featureActiveContent(scopes, kickstartSlot, wrapperCall, item)), "card slots do not select one active content field");
        featureRecordableWrapper(wrapper, model);
        FeatureFlow wrapperFlow = new FeatureFlow(wrapper);
        Set<Integer> mapReads = new HashSet<>();
        for (int n = 0; n < wrapperFlow.layout.instructions.size(); n++) {
            Instruction i = wrapperFlow.layout.instructions.get(n);
            if (i.getOpcode() != Opcode.IGET_OBJECT || !reference(i).equals(rawType.toString())) continue;
            for (FeatureUse use : wrapperFlow.uses(n, -1)) {
                int at = use.index();
                Instruction call = wrapperFlow.layout.instructions.get(at);
                if (reference(call).equals("Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;") && invokeRegisters(call)[1] == use.register()
                        && at + 2 < wrapperFlow.layout.instructions.size() && wrapperFlow.layout.instructions.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                        && wrapperFlow.layout.instructions.get(at + 2).getOpcode() == Opcode.CHECK_CAST
                        && reference(wrapperFlow.layout.instructions.get(at + 2)).equals(enumType)
                        && ((OneRegisterInstruction) wrapperFlow.layout.instructions.get(at + 1)).getRegisterA()
                        == ((OneRegisterInstruction) wrapperFlow.layout.instructions.get(at + 2)).getRegisterA()) {
                    int input = wrapper.getImplementation().getRegisterCount() - 1;
                    requireFeature(wrapperFlow.parameterOnEveryPath(n, ((TwoRegisterInstruction) i).getRegisterB(), input)
                            && wrapperFlow.lookupOnEveryPath(n, at, invokeRegisters(call)[1], input),
                            "raw netego_type lookup does not preserve its original raw tag on every path");
                    mapReads.add(at);
                }
            }
        }
        requireFeature(mapReads.size() == 1, "raw netego_type does not select the wrapper's feed enum");
        Set<String> owners = Set.of(item, enumType, model, parser.getDefiningClass(), rawParser.getDefiningClass(), wrapper.getDefiningClass());
        Map<String, ClassDef> before = featureClasses(cleanApk, owners), after = featureClasses(patchedApk, owners);
        String wrapperType = wrapper.getDefiningClass();
        List<Field> captureFields = new ArrayList<>();
        for (Field field : before.get(wrapperType).getFields()) requireFeature(!field.getName().equals(RECORDED_RAW), "stock wrapper already has a recording field");
        for (Field field : after.get(wrapperType).getFields()) if (field.getName().equals(RECORDED_RAW)) captureFields.add(field);
        Field recordedRaw = featureOne(captureFields, "owned raw-wrapper recording field");
        requireFeature(recordedRaw.getType().equals(model) && recordedRaw.getAccessFlags() == (AccessFlags.PUBLIC.getValue() | AccessFlags.FINAL.getValue())
                && recordedRaw.getInitialValue() == null && recordedRaw.getAnnotations().isEmpty()
                && recordedRaw.getHiddenApiRestrictions().isEmpty(), "raw-wrapper recording field has a different declaration");
        requireFeature(before.get(enumType).getSuperclass().equals("Ljava/lang/Enum;") && AccessFlags.PUBLIC.isSet(before.get(enumType).getAccessFlags())
                && AccessFlags.PUBLIC.isSet(before.get(model).getAccessFlags()), "card enum/model is inaccessible");
        featureField(before.get(enumType), suggestedKind, true);
        featureField(before.get(enumType), kickstartKind, true);
        featureField(before.get(item), suggestedSlot, false);
        featureField(before.get(item), kickstartSlot, false);
        featureField(before.get(item), activeContent, false);
        requireFeature(AccessFlags.FINAL.isSet(featureField(before.get(model), rawType, false).getAccessFlags()), "raw netego_type field is mutable");
        featurePreserveCards(before, after, patched, wrapper, recordedRaw);
        FieldReference chainingId = featureChainingId(clean, item, enumType, suggestedKind);
        featureField(before.get(item), chainingId, false);
        Method stub = featureMethod(patched, ADS + "isSuggestedUserItem(Ljava/lang/Object;)Z");
        List<Instruction> body = instructions(stub);
        // A SUGGESTED_USERS item whose id starts with CHAINING_WIRE is the row built on the phone
        // after a follow and returns true at 36; every other card keeps the server-slot proof.
        Opcode[] expected = { Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT,
                Opcode.IF_NEZ, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.SGET_OBJECT, Opcode.IF_EQ, Opcode.SGET_OBJECT,
                Opcode.IF_NE, Opcode.IGET_OBJECT, Opcode.CONST_STRING, Opcode.GOTO,
                Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.CONST_STRING, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_NEZ,
                Opcode.IGET_OBJECT, Opcode.CONST_STRING,
                Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET_OBJECT,
                Opcode.IF_NE, Opcode.IGET_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN,
                Opcode.CONST_4, Opcode.RETURN };
        int[][] registers = { {0, 4}, {0}, {4}, {4}, {0}, {0}, {4}, {0}, {1}, {0, 1}, {1}, {0, 1}, {0, 4}, {1}, {},
                {0, 4}, {0}, {1}, {0, 1}, {0}, {0},
                {0, 4}, {1}, {0}, {2, 4}, {3, 2}, {3}, {2}, {2, 2}, {0, 2}, {0, 0}, {1, 0}, {0}, {0}, {0}, {0}, {0}, {0} };
        requireFeature(body.size() == expected.length && AccessFlags.STATIC.isSet(stub.getAccessFlags())
                && stub.getImplementation().getRegisterCount() == 5 && stub.getImplementation().getTryBlocks().isEmpty(), "suggestion predicate is a stub or has a different declaration");
        Map<Integer, String> references = Map.ofEntries(Map.entry(0, item), Map.entry(2, item), Map.entry(3, featureSig(media)), Map.entry(6, featureSig(kind)),
                Map.entry(8, suggestedKind.toString()), Map.entry(10, kickstartKind.toString()), Map.entry(12, kickstartSlot.toString()), Map.entry(13, KICKSTART_WIRE),
                Map.entry(15, chainingId.toString()), Map.entry(17, CHAINING_WIRE), Map.entry(18, STRING_STARTS_WITH),
                Map.entry(21, suggestedSlot.toString()), Map.entry(22, SUGGESTED_WIRE), Map.entry(24, activeContent.toString()), Map.entry(25, wrapperType),
                Map.entry(27, wrapperType), Map.entry(28, recordedRaw.toString()), Map.entry(30, rawType.toString()), Map.entry(31, STRING_EQUALS));
        Layout layout = new Layout(stub.getImplementation());
        Map<Integer, Integer> branches = Map.of(1, 34, 5, 34, 9, 15, 11, 34, 14, 23, 16, 21, 20, 36, 23, 34, 26, 34, 29, 34);
        for (int n = 0; n < body.size(); n++) {
            Instruction i = body.get(n);
            requireFeature(i.getOpcode() == expected[n] || expected[n] == Opcode.CONST_STRING && i.getOpcode() == Opcode.CONST_STRING_JUMBO,
                    "suggestion predicate instruction " + n + " changed");
            int[] actualRegisters = isPlainInvoke(i.getOpcode()) ? invokeRegisters(i)
                    : i instanceof TwoRegisterInstruction ? new int[]{ ((TwoRegisterInstruction) i).getRegisterA(), ((TwoRegisterInstruction) i).getRegisterB() }
                    : i instanceof OneRegisterInstruction ? new int[]{ ((OneRegisterInstruction) i).getRegisterA() } : new int[0];
            requireFeature(Arrays.equals(actualRegisters, registers[n]), "suggestion predicate registers changed at " + n);
            if (references.containsKey(n)) requireFeature(reference(i).equals(references.get(n)), "suggestion predicate target changed at " + n);
            if (branches.containsKey(n)) requireFeature(layout.addresses.get(n) + ((OffsetInstruction) i).getCodeOffset()
                    == layout.addresses.get(branches.get(n)), "suggestion predicate guard changed at " + n);
        }
        requireFeature(((WideLiteralInstruction) body.get(34)).getWideLiteral() == 0, "unknown suggestion cards do not return false");
        requireFeature(((WideLiteralInstruction) body.get(36)).getWideLiteral() == 1, "chaining suggestion rows do not return true");
        featureHostCalls(patched, featureSig(stub), Map.of());
        featureSearchCarousel(clean, patched);
        featureProfileSuggestions(clean, patched);
        featureRelatedThreads(clean, patched, cleanApk);
    }
}
