import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import java.util.*;

/** Checks the actual emitted DEX hooks and runs the ordering helpers in a small JVM model. */
class VerifyPinnedClipboardPatch {
    static final String ORDER = "Lapp/morphe/extension/swiftkey/PinnedClipboardOrder;";
    record Clip(String id, boolean pinned) {}
    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    static int indexOfCall(List<Instruction> code, String target) {
        for (int i = 0; i < code.size(); i++) {
            if (code.get(i) instanceof ReferenceInstruction ref && ref.getReference().toString().equals(target))
                return i;
        }
        throw new AssertionError("Missing call " + target);
    }

    static List<Instruction> code(Map<String, ClassDef> classes, String type, String name) {
        return VerifyClipboardPatch.body(VerifyClipboardPatch.method(classes, type, name));
    }

    static int target(List<Instruction> code, int from) {
        int address = 0;
        for (int i = 0; i < from; i++) address += code.get(i).getCodeUnits();
        int destination = address + ((OffsetInstruction) code.get(from)).getCodeOffset();
        address = 0;
        for (int i = 0; i < code.size(); i++) {
            if (address == destination) return i;
            address += code.get(i).getCodeUnits();
        }
        throw new AssertionError("Branch has no target");
    }

    static int execute(Map<String, ClassDef> classes, String name, Object... args) {
        Method method = VerifyClipboardPatch.method(classes, ORDER, name);
        var code = VerifyClipboardPatch.body(method);
        var regs = new Object[method.getImplementation().getRegisterCount()];
        System.arraycopy(args, 0, regs, regs.length - args.length, args.length);
        Object result = null;
        int pc = 0;
        for (int step = 0; step < 1000; step++) {
            Instruction op = code.get(pc);
            int a = op instanceof OneRegisterInstruction x ? x.getRegisterA() : -1;
            int b = op instanceof TwoRegisterInstruction x ? x.getRegisterB() : -1;
            boolean jump = false;
            switch (op.getOpcode()) {
                case CONST_4 -> regs[a] = ((NarrowLiteralInstruction) op).getNarrowLiteral();
                case CHECK_CAST -> check(regs[a] instanceof Clip, "Unexpected clip type");
                case IGET_BOOLEAN -> {
                    check(((ReferenceInstruction) op).getReference().toString().equals("Lu90/v;->h:Z"), "Wrong pin flag");
                    regs[a] = ((Clip) regs[b]).pinned() ? 1 : 0;
                }
                case INVOKE_INTERFACE, INVOKE_STATIC -> {
                    var call = (FiveRegisterInstruction) op;
                    Object first = regs[call.getRegisterC()];
                    Object second = regs[call.getRegisterD()];
                    String ref = ((ReferenceInstruction) op).getReference().toString();
                    result = switch (ref) {
                        case "Ljava/util/List;->size()I" -> ((List<?>) first).size();
                        case "Ljava/util/List;->get(I)Ljava/lang/Object;" -> ((List<?>) first).get((int) second);
                        case "Ljava/util/List;->iterator()Ljava/util/Iterator;" -> ((List<?>) first).iterator();
                        case "Ljava/util/Iterator;->hasNext()Z" -> ((Iterator<?>) first).hasNext() ? 1 : 0;
                        case "Ljava/util/Iterator;->next()Ljava/lang/Object;" -> ((Iterator<?>) first).next();
                        case ORDER + "->isPinned(Ljava/lang/Object;)Z" -> execute(classes, "isPinned", first);
                        case "Ljava/lang/Boolean;->compare(ZZ)I" -> Integer.compare((int) first, (int) second);
                        default -> throw new AssertionError("Unsupported call " + ref);
                    };
                }
                case MOVE_RESULT, MOVE_RESULT_OBJECT -> regs[a] = result;
                case ADD_INT_LIT8 -> regs[a] = (int) regs[b] + ((NarrowLiteralInstruction) op).getNarrowLiteral();
                case IF_EQZ -> jump = (int) regs[a] == 0;
                case IF_LTZ -> jump = (int) regs[a] < 0;
                case IF_GE -> jump = (int) regs[a] >= (int) regs[b];
                case IF_NE -> jump = (int) regs[a] != (int) regs[b];
                case GOTO -> jump = true;
                case RETURN -> { return (int) regs[a]; }
                default -> throw new AssertionError("Unsupported opcode " + op.getOpcode());
            }
            pc = jump ? target(code, pc) : pc + 1;
        }
        throw new AssertionError("Ordering helper did not return");
    }

    public static void main(String[] args) throws Exception {
        var original = VerifyClipboardPatch.load(args[0]);
        var patched = VerifyClipboardPatch.load(args[1]);
        var add = code(patched, "Lu90/o;", "a");
        int scan = indexOfCall(add, ORDER + "->firstUnpinned(Ljava/util/List;)I");
        int insert = indexOfCall(add, "Lu90/x;->a(ILu90/v;)Z");
        int notify = indexOfCall(add, "Lu90/j;->h(I)V");
        check(scan < insert && insert < notify && target(add, scan - 2) == insert, "Pinned insertion path miswired");
        check(((OneRegisterInstruction) add.get(scan + 1)).getRegisterA() ==
              ((FiveRegisterInstruction) add.get(insert)).getRegisterD(), "Insert uses wrong index");
        check(((FiveRegisterInstruction) add.get(insert)).getRegisterD() ==
              ((FiveRegisterInstruction) add.get(notify)).getRegisterD(), "UI insertion index differs");

        var toggle = code(patched, "Lu90/o;", "g");
        int count = indexOfCall(toggle, ORDER + "->pinCount(Ljava/util/List;)I");
        int move = indexOfCall(toggle, "Lu90/o;->e(IIZLpz/p0;)V");
        check(target(toggle, count - 4) < move && target(toggle, count - 4) > count, "Pin branch must skip count");
        check(((OneRegisterInstruction) toggle.get(count + 1)).getRegisterA() ==
              ((FiveRegisterInstruction) toggle.get(move)).getRegisterE(), "Unpin uses wrong destination");
        var load = code(patched, "Lu90/l;", "a");
        int group = indexOfCall(load, ORDER + "->group(Ljava/util/List;)V");
        check(group > indexOfCall(load, "Lu90/x;->a(ILu90/v;)Z") &&
              load.get(group + 1).getOpcode() == Opcode.IPUT_BOOLEAN, "Load must group before marking ready");

        for (String[] target : List.of(new String[]{"Lu90/o;", "e"}, new String[]{"Lv90/b;", "n"}))
            indexOfCall(code(patched, target[0], target[1]), ORDER + "->canMove(Ljava/util/List;II)Z");
        for (String name : List.of("a", "h", "i"))
            indexOfCall(code(patched, "Lv90/f;", name), ORDER + "->group(Ljava/util/List;)V");
        check(VerifyClipboardPatch.signatures(VerifyClipboardPatch.method(original, "Lu90/o;", "h")).equals(
            VerifyClipboardPatch.signatures(VerifyClipboardPatch.method(patched, "Lu90/o;", "h"))),
            "Delete path changed");

        Clip pinA = new Clip("A", true), pinB = new Clip("B", true);
        Clip copy = new Clip("copy", false), older = new Clip("older", false);
        var clips = new ArrayList<>(List.of(copy, pinB, older, pinA));
        indexOfCall(code(patched, ORDER, "group"), "Ljava/util/List;->sort(Ljava/util/Comparator;)V");
        clips.sort((first, second) -> execute(patched, "lambda$group$0", first, second));
        check(clips.equals(List.of(pinB, pinA, copy, older)), "Grouping must preserve order within each group");
        check(execute(patched, "firstUnpinned", clips) == 2, "New copy should follow both pins");
        check(execute(patched, "firstUnpinned", List.of(pinA, pinB)) == 2, "Copy should follow an all-pinned list");
        check(execute(patched, "firstUnpinned", List.of()) == 0, "Empty-list insertion");
        check(execute(patched, "canMove", clips, 0, 1) == 1, "Cannot reorder pins");
        check(execute(patched, "canMove", clips, 2, 3) == 1, "Cannot reorder unpinned clips");
        check(execute(patched, "canMove", clips, 0, 2) == 0, "Pinned item could cross boundary");
        check(execute(patched, "canMove", clips, 3, 0) == 0, "Unpinned item could cross boundary");
        check(execute(patched, "canMove", clips, -1, 0) == 0, "Invalid source");
        check(execute(patched, "canMove", clips, 0, clips.size()) == 0, "Invalid destination");
        clips.set(0, new Clip("B", false));
        check(execute(patched, "pinCount", clips) == 1, "Unpinned clip should move below the remaining pin");
        System.out.println("PASS: emitted pin grouping, insertion, unpin, drag bounds and UI notification wiring.");
    }
}
