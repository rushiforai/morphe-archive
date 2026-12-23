package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.DexFile;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MultiDexContainer;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchElement;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static dexdiff.CopyText.*;
import static dexdiff.Flow.*;
import static dexdiff.Names.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** The HushThreads row in Threads' settings. */
final class SettingsRow {
    /**
     * Where the HushThreads settings row hooks: Threads' settings list and the goto that ends its
     * More settings case, the composer's register there, Threads' settings row and its Accounts
     * Center row, and the modifier field the run the case goes to passes the settings row.
     */
    record SettingsRowSites(Method list, int hook, int composer, Method row, Method accounts, String modifier) {}

    /**
     * The HushThreads row in Threads' settings. The settings list asks ThreadsSettingsRow.add once,
     * right before the goto that ends its More settings case (or the case's own call of a shortened
     * row, where it makes one), on the composer that case starts its group on, with the list
     * otherwise stock and every branch to that instruction landing on the call.
     * showRow calls Threads' Accounts Center row with that composer, the modifier the case's run
     * passes Threads' own row, the title, subtitle, click and icon, and three zeros, and nothing else.
     * The click is a kotlin Function0, which Threads' row takes. Both of Threads' rows stay stock,
     * and the list is the only host method that calls add. Copy text on long press, which the
     * settings patch depends on, comes with the row and is held to its own contract.
     */
    static void featureSettingsRow(Map<String, List<Method>> clean, Map<String, List<Method>> patched, File patchedApk) throws Exception {
        SettingsRowSites sites = featureSettingsRowSites(clean);
        FeatureBlock hook = (body, at) -> {
            requireFeature(at < body.size() && isStaticInvoke(body.get(at).getOpcode()) && reference(body.get(at)).equals(ADD_ROW)
                    && Arrays.equals(invokeRegisters(body.get(at)), new int[]{sites.composer()}),
                    "missing or miswired " + ADD_ROW + " at instruction " + at + ", which has to pass the More settings case's composer, v" + sites.composer());
            return 1;
        };
        featureBody(sites.list(), featureMethod(patched, featureSig(sites.list())), 0, Map.of(), ADD_ROW, null, Map.of(sites.hook(), hook));
        featureHostCalls(patched, ADD_ROW, Map.of(featureSig(sites.list()), 1));
        for (Method row : List.of(sites.row(), sites.accounts())) featureBody(row, featureMethod(patched, featureSig(row)), 0, Map.of(), "");
        featureShowRow(featureMethod(patched, SHOW_ROW), sites);
        List<ClassDef> clicks = new ArrayList<>();
        MultiDexContainer<? extends DexFile> dex = DexFileFactory.loadDexContainer(patchedApk, Opcodes.getDefault());
        for (String entry : dex.getDexEntryNames()) for (ClassDef cd : dex.getEntry(entry).getDexFile().getClasses()) {
            if (cd.getType().equals(ROW_CLICK)) clicks.add(cd);
        }
        ClassDef click = featureOne(clicks, ROW_CLICK);
        requireFeature(click.getInterfaces().equals(List.of(FUNCTION0)),
                ROW_CLICK + " implements " + click.getInterfaces() + ", not " + FUNCTION0 + ", so Threads' row can't take it");
        Method invoke = featureMethod(patched, ROW_CLICK + "->invoke()Ljava/lang/Object;");
        requireFeature(AccessFlags.PUBLIC.isSet(invoke.getAccessFlags()) && !AccessFlags.STATIC.isSet(invoke.getAccessFlags()),
                ROW_CLICK + "'s invoke() isn't a public instance method");
        featureCopyText(clean, patched);
    }

    /**
     * showRow as the settings patch writes it: straight-line copies, casts, the modifier's static
     * read and zeros into one call to Threads' Accounts Center row, then return-void. Each argument
     * is read back to what it holds: the composer cast to the row's composer type, the modifier, the
     * title, the subtitle, the click cast to Function0, the icon, and zero for the changed and
     * defaults words and the badge.
     */
    static void featureShowRow(Method stub, SettingsRowSites sites) {
        requireFeature(AccessFlags.STATIC.isSet(stub.getAccessFlags()) && stub.getImplementation() != null
                && stub.getImplementation().getTryBlocks().isEmpty(), SHOW_ROW + " isn't a static method with an unprotected body");
        List<Instruction> body = instructions(stub);
        // The arguments sit at the top of the frame: the composer, the click, the title, the subtitle and the icon.
        int first = stub.getImplementation().getRegisterCount() - 5;
        Map<Integer, String> held = new HashMap<>();
        for (int p = 0; p < 5; p++) held.put(first + p, "p" + p);
        List<String> passed = null;
        for (int k = 0; k < body.size(); k++) {
            Instruction i = body.get(k);
            switch (i.getOpcode()) {
                case MOVE: case MOVE_FROM16: case MOVE_16: case MOVE_OBJECT: case MOVE_OBJECT_FROM16: case MOVE_OBJECT_16:
                    held.put(registerA(i), held.get(((TwoRegisterInstruction) i).getRegisterB()));
                    break;
                case CHECK_CAST:
                    held.put(registerA(i), held.get(registerA(i)) + " as " + reference(i));
                    break;
                case SGET_OBJECT:
                    held.put(registerA(i), reference(i));
                    break;
                case CONST_4: case CONST_16:
                    held.put(registerA(i), String.valueOf(((WideLiteralInstruction) i).getWideLiteral()));
                    break;
                case INVOKE_STATIC: case INVOKE_STATIC_RANGE:
                    requireFeature(passed == null && reference(i).equals(featureSig(sites.accounts())),
                            SHOW_ROW + " calls " + reference(i) + ", not Threads' Accounts Center row once");
                    passed = new ArrayList<>();
                    for (int register : invokeRegisters(i)) passed.add(held.get(register));
                    break;
                case RETURN_VOID:
                    requireFeature(passed != null && k == body.size() - 1, SHOW_ROW + " returns before it calls Threads' Accounts Center row");
                    break;
                default:
                    throw new IllegalArgumentException(SHOW_ROW + " runs " + i.getOpcode().name + ", which the settings patch doesn't write");
            }
        }
        requireFeature(passed != null && body.get(body.size() - 1).getOpcode() == Opcode.RETURN_VOID,
                SHOW_ROW + " doesn't return right after its call");
        List<String> expected = List.of("p0 as " + sites.accounts().getParameterTypes().get(0), sites.modifier(), "p2", "p3",
                "p1 as " + FUNCTION0, "p4", "0", "0", "0");
        requireFeature(expected.equals(passed), SHOW_ROW + " passes Threads' Accounts Center row " + passed + ", not " + expected);
    }

    /**
     * Where the row goes, read the way the settings patch reads it and never by obfuscated name.
     * Threads' settings row and its Accounts Center row are the one method holding each one's note,
     * taking (composer, modifier, Integer, Function0, four ints, boolean) and (composer, modifier,
     * two Strings, Function0, three ints, boolean). The list is the one method holding the list note
     * that switches and calls the settings row. It switches on the ordinal of an entry enum whose
     * static initializer names MORE, and that case starts its group on the composer once and runs
     * straight to a goto, reached by no branch, onto a run that calls the settings row with that
     * composer copied in and a modifier read from a static field. 458's ARMv7 build has the case read
     * the modifier and call a shortened overload of the row itself, and the hook goes before that call.
     */
    static SettingsRowSites featureSettingsRowSites(Map<String, List<Method>> clean) {
        Method row = featureTarget(clean, m -> holdsNote(m, SETTINGS_ROW_NOTE), "Threads' settings row");
        Method accounts = featureTarget(clean, m -> holdsNote(m, ACCOUNTS_ROW_NOTE), "Threads' Accounts Center row");
        List<String> params = row.getParameterTypes().stream().map(CharSequence::toString).toList();
        requireFeature(AccessFlags.STATIC.isSet(row.getAccessFlags()) && row.getReturnType().equals("V") && params.size() == 9
                && params.get(2).equals("Ljava/lang/Integer;") && params.get(3).equals(FUNCTION0)
                && params.subList(4, 8).stream().allMatch("I"::equals) && params.get(8).equals("Z"),
                "Threads' settings row has changed shape: " + featureSig(row));
        requireFeature(AccessFlags.STATIC.isSet(accounts.getAccessFlags()) && accounts.getReturnType().equals("V")
                && accounts.getParameterTypes().stream().map(CharSequence::toString).toList().equals(List.of(params.get(0), params.get(1),
                        "Ljava/lang/String;", "Ljava/lang/String;", FUNCTION0, "I", "I", "I", "Z")),
                "Threads' Accounts Center row has changed shape: " + featureSig(accounts));
        String rowSig = featureSig(row);
        Method list = featureTarget(clean, m -> holdsNote(m, SETTINGS_LIST_NOTE) && !callSites(m, rowSig).isEmpty()
                && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.PACKED_SWITCH), "Threads' settings list");
        FeatureFlow flow = new FeatureFlow(list);
        List<Instruction> body = flow.layout.instructions;
        int switchAt = featureOne(java.util.stream.IntStream.range(0, body.size()).boxed()
                .filter(k -> body.get(k).getOpcode() == Opcode.PACKED_SWITCH).toList(), "Threads' settings list's packed switch");

        // The switch reads an enum's ordinal straight from ordinal(), called on a value cast to the entry enum.
        int ordinalAt = featureLastWrite(body, switchAt, registerA(body.get(switchAt)));
        requireFeature(ordinalAt >= 1 && body.get(ordinalAt).getOpcode() == Opcode.MOVE_RESULT
                && body.get(ordinalAt - 1) instanceof FiveRegisterInstruction && reference(body.get(ordinalAt - 1)).endsWith("->ordinal()I"),
                "Threads' settings list doesn't switch on an enum's ordinal");
        int castAt = featureLastWrite(body, ordinalAt - 1, invokeRegisters(body.get(ordinalAt - 1))[0]);
        requireFeature(castAt >= 0 && body.get(castAt).getOpcode() == Opcode.CHECK_CAST, "Threads' settings list switches on an ordinal of no known type");
        String entries = reference(body.get(castAt));
        int ordinal = featureEnumOrdinal(clean, entries, MORE_ENTRY);

        int switchAddress = flow.layout.addresses.get(switchAt);
        Instruction payload = flow.layout.byAddress.get(switchAddress + ((OffsetInstruction) body.get(switchAt)).getCodeOffset());
        requireFeature(payload instanceof SwitchPayload, "Threads' settings list's switch has no payload");
        SwitchElement more = featureOne(((SwitchPayload) payload).getSwitchElements().stream().filter(e -> e.getKey() == ordinal).map(e -> (SwitchElement) e).toList(),
                "Threads' settings list's case for " + MORE_ENTRY);
        int caseAt = flow.layout.addresses.indexOf(switchAddress + more.getOffset());
        requireFeature(caseAt >= 0, "Threads' settings list's " + MORE_ENTRY + " case lands between instructions");
        int gotoAt = caseAt;
        while (gotoAt < body.size() && !(body.get(gotoAt) instanceof OffsetInstruction) && body.get(gotoAt).getOpcode().canContinue()) gotoAt++;
        requireFeature(gotoAt < body.size() && body.get(gotoAt).getOpcode().name.startsWith("goto"),
                "Threads' " + MORE_ENTRY + " case doesn't end in a goto to the settings row");
        for (int n = 0; n < body.size(); n++) {
            if (n >= caseAt && n < gotoAt) continue;
            List<Integer> next = new ArrayList<>(flow.normal.get(n));
            next.addAll(flow.exceptional.get(n));
            for (int target : next) requireFeature(target <= caseAt || target > gotoAt,
                    "Threads' settings list branches into its " + MORE_ENTRY + " case, from instruction " + n);
        }
        // 458's ARMv7 build draws the case's row with a shortened overload of the row, called from the
        // case itself, which copies its five parameters into the row's call beside literals. The hook
        // goes in front of that call there.
        List<Integer> shortened = new ArrayList<>();
        for (int k = caseAt; k < gotoAt; k++) {
            if (isStaticInvoke(body.get(k).getOpcode()) && reference(body.get(k)).startsWith(row.getDefiningClass() + "->")
                    && !reference(body.get(k)).equals(rowSig)) shortened.add(k);
        }
        requireFeature(shortened.size() <= 1, "Threads' " + MORE_ENTRY + " case calls " + shortened.size() + " other methods of the settings row's class");
        int shortAt = shortened.isEmpty() ? -1 : shortened.get(0);
        int hookAt = shortAt < 0 ? gotoAt : shortAt;
        List<Integer> path = new ArrayList<>();
        int[] arguments;
        if (shortAt < 0) {
            int tailAt = flow.layout.addresses.indexOf(flow.layout.addresses.get(gotoAt) + ((OffsetInstruction) body.get(gotoAt)).getCodeOffset());
            requireFeature(tailAt >= 0, "Threads' " + MORE_ENTRY + " case's goto lands between instructions");
            int callAt = tailAt;
            while (callAt < body.size() && !(body.get(callAt) instanceof OffsetInstruction) && body.get(callAt).getOpcode().canContinue()
                    && !reference(body.get(callAt)).equals(rowSig)) callAt++;
            requireFeature(callAt < body.size() && isStaticInvoke(body.get(callAt).getOpcode()) && reference(body.get(callAt)).equals(rowSig),
                    "Threads' " + MORE_ENTRY + " case reaches something other than the settings row first");
            for (int k = caseAt; k < gotoAt; k++) path.add(k);
            for (int k = tailAt; k < callAt; k++) path.add(k);
            arguments = invokeRegisters(body.get(callAt));
        } else {
            featureShortenedRow(clean, row, reference(body.get(shortAt)));
            for (int k = caseAt; k < shortAt; k++) path.add(k);
            // Only the composer and the modifier are read below, and the overload takes both first.
            arguments = invokeRegisters(body.get(shortAt));
        }

        // The composer: the one call the case makes on the composer's type, starting its group, and
        // nothing writes it again before the hook reads it.
        String composerType = params.get(0);
        int startAt = featureOne(java.util.stream.IntStream.range(caseAt, gotoAt).boxed()
                .filter(k -> body.get(k).getOpcode() == Opcode.INVOKE_INTERFACE && reference(body.get(k)).startsWith(composerType + "->")).toList(),
                "the " + MORE_ENTRY + " case's call on its composer");
        requireFeature(startAt < hookAt, "Threads' " + MORE_ENTRY + " case draws its row before it starts its group");
        int composer = invokeRegisters(body.get(startAt))[0];
        requireFeature(featureLastWrite(body, hookAt, composer) < startAt, "Threads' " + MORE_ENTRY + " case overwrites its composer, v" + composer);

        // The row's composer is copied from that register, and its modifier comes, through copies,
        // from a static field the shared run reads (or the case itself, where it calls the overload).
        if (arguments[0] == composer) {
            // Up to 455 the shared run copies the composer into the call's first register; 456 keeps it there the whole way.
            requireFeature(featureLastWrite(body, path, path.size(), composer) < startAt - caseAt,
                    "Threads' " + MORE_ENTRY + " case overwrites its composer, v" + composer + ", before the settings row");
        } else {
            int copy = featureLastWrite(body, path, path.size(), arguments[0]);
            requireFeature(copy >= 0 && body.get(path.get(copy)).getOpcode().name.startsWith("move-object")
                    && ((TwoRegisterInstruction) body.get(path.get(copy))).getRegisterB() == composer,
                    "Threads' settings row isn't passed the composer the " + MORE_ENTRY + " case starts its group on");
        }
        int at = path.size(), register = arguments[1];
        Instruction modifier;
        while (true) {
            at = featureLastWrite(body, path, at, register);
            requireFeature(at >= 0, "Threads' " + MORE_ENTRY + " case doesn't set the settings row's modifier");
            modifier = body.get(path.get(at));
            if (!ROW_ARGUMENT_MOVES.contains(modifier.getOpcode())) break;
            register = ((TwoRegisterInstruction) modifier).getRegisterB();
        }
        requireFeature(modifier.getOpcode() == Opcode.SGET_OBJECT && (shortAt >= 0 || at >= gotoAt - caseAt),
                "Threads' settings row isn't passed a modifier from a static field the shared run reads");
        return new SettingsRowSites(list, hookAt, composer, row, accounts, reference(modifier));
    }

    /**
     * Refuses [signature] unless it is a shortened overload of the settings row [row]: a static void
     * method of the row's class taking the composer, the modifier, the click, the label and the icon,
     * whose body copies them into one range call of the row as its arguments 0, 1, 3, 4 and 5, with
     * literals for the Integer, the changed and defaults words and the badge, then returns.
     */
    static void featureShortenedRow(Map<String, List<Method>> clean, Method row, String signature) {
        Method overload = featureMethod(clean, signature);
        List<String> params = row.getParameterTypes().stream().map(CharSequence::toString).toList();
        requireFeature(AccessFlags.STATIC.isSet(overload.getAccessFlags()) && overload.getReturnType().equals("V")
                && overload.getParameterTypes().stream().map(CharSequence::toString).toList().equals(List.of(params.get(0), params.get(1), FUNCTION0, "I", "I")),
                "Threads' " + MORE_ENTRY + " case calls " + signature + ", which isn't a shortened settings row");
        List<Instruction> body = instructions(overload).stream().filter(i -> i.getOpcode() != Opcode.NOP).toList();
        int callAt = body.size() - 2;
        requireFeature(callAt >= 0 && body.get(callAt + 1).getOpcode() == Opcode.RETURN_VOID
                && body.get(callAt).getOpcode() == Opcode.INVOKE_STATIC_RANGE && reference(body.get(callAt)).equals(featureSig(row))
                && body.subList(0, callAt).stream().allMatch(i -> !(i instanceof OffsetInstruction) && i.getOpcode().canContinue()
                        && !(i instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference)),
                signature + " doesn't just call the settings row");
        int[] passed = invokeRegisters(body.get(callAt));
        int first = overload.getImplementation().getRegisterCount() - 5;
        int[] fromParameter = {0, 1, -1, 2, 3, 4, -1, -1, -1};
        for (int argument = 0; argument < passed.length; argument++) {
            int register = passed[argument], before = callAt, at;
            while ((at = featureLastWrite(body, before, register)) >= 0 && ROW_ARGUMENT_MOVES.contains(body.get(at).getOpcode())) {
                register = ((TwoRegisterInstruction) body.get(at)).getRegisterB();
                before = at;
            }
            if (fromParameter[argument] >= 0) {
                requireFeature(at < 0 && register == first + fromParameter[argument],
                        signature + " doesn't hand the settings row its parameter " + fromParameter[argument] + " as argument " + argument);
            } else {
                requireFeature(at >= 0 && body.get(at) instanceof NarrowLiteralInstruction && body.get(at).getOpcode().name.startsWith("const"),
                        signature + " passes the settings row's argument " + argument + " from no literal");
            }
        }
    }
}
