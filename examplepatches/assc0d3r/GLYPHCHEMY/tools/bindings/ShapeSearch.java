import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Finds declarations by the shape of their members and the instructions inside their bodies.
 *
 * A release renames everything, so a port is derived from shape: the method that takes this type
 * and returns that one, the class that is the only subclass of a builder, the constant a string
 * literal is stored into, the members a call site touches next. {@code ProposeRetarget} cannot do
 * any of this - it only proposes same-name candidates - and the ad-hoc probes that do it are lost
 * with the terminal they ran in. This keeps them in the repository.
 *
 * Usage: java -cp "libs/morphe-cli.jar" tools/bindings/ShapeSearch.java <gboard.apk> <query> [args]
 *
 *   subclasses <type>                 classes whose superclass is <type>, with their access flags
 *   returns    <type> [<params>]      methods returning <type>; <params> is an exact descriptor
 *                                     list such as 'Landroid/content/Context;I' or omitted for any
 *   holds      <type>                 classes declaring a field of <type>
 *   calls      <owner;> <name> [<n>]  every reference to that method, with n instructions either
 *                                     side (default 4), which is how a call site's path is read
 *   literal    <text>                 string literals, and the field the nearest following sput
 *                                     writes - the enum-constant and flag-definition derivation
 *   shape      [options]              methods matched by body shape:
 *                --return <type>       exact return type
 *                --params <params>     exact descriptor list
 *                --regs <n>            exact register count
 *                --static | --instance
 *                --abstract            declared without a body
 *                --contains <text>     an instruction whose printed form contains <text>, e.g.
 *                                      'Loig;->f()', 'sput-object Lbatv;->c', 'invoke-virtual'
 *
 * Exits 0 when something matched, 1 when nothing did, 2 on a usage or read error, so an empty
 * result stays distinguishable from a bad invocation.
 */
public final class ShapeSearch {

    private static final String USAGE = String.join("\n",
            "usage: ShapeSearch <gboard.apk> <query> [args]",
            "  subclasses <type>",
            "  returns <type> [<params>]",
            "  holds <type>",
            "  calls <owner;> <name> [<window>]",
            "  literal <text>",
            "  shape [--return <type>] [--params <params>] [--regs <n>]",
            "        [--static|--instance] [--abstract] [--contains <text>]...");

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println(USAGE);
            System.exit(2);
        }
        File apk = new File(args[0]);
        if (!apk.isFile()) {
            System.err.println("error: APK not found: " + apk);
            System.exit(2);
        }
        List<ClassDef> classes = readClasses(apk);
        String query = args[1];
        List<String> rest = new ArrayList<>();
        for (int index = 2; index < args.length; index++) {
            rest.add(args[index]);
        }
        int matched;
        switch (query) {
            case "subclasses" -> matched = subclasses(classes, require(rest, 1, query));
            case "returns" -> matched = returns(classes, require(rest, 1, query),
                    rest.size() > 1 ? rest.get(1) : null);
            case "holds" -> matched = holds(classes, require(rest, 1, query));
            case "calls" -> matched = calls(classes, require(rest, 2, query), rest.get(1),
                    rest.size() > 2 ? Integer.parseInt(rest.get(2)) : 4);
            case "literal" -> matched = literal(classes, require(rest, 1, query));
            case "shape" -> matched = shape(classes, rest);
            default -> {
                System.err.println("error: unknown query: " + query);
                System.err.println(USAGE);
                System.exit(2);
                return;
            }
        }
        if (matched == 0) {
            System.err.println("no match for " + query + " in " + apk.getName());
            System.exit(1);
        }
    }

    private static String require(List<String> arguments, int count, String query) {
        if (arguments.size() < count) {
            System.err.println("error: " + query + " needs " + count + " argument(s)");
            System.err.println(USAGE);
            System.exit(2);
        }
        return arguments.get(0);
    }

    private static int subclasses(List<ClassDef> classes, String type) {
        int matched = 0;
        for (ClassDef classDef : classes) {
            if (!type.equals(String.valueOf(classDef.getSuperclass()))) {
                continue;
            }
            System.out.println("sub " + classDef.getType()
                    + " access=0x" + Integer.toHexString(classDef.getAccessFlags()));
            matched++;
        }
        return matched;
    }

    private static int returns(List<ClassDef> classes, String type, String parameters) {
        int matched = 0;
        for (ClassDef classDef : classes) {
            for (Method method : classDef.getMethods()) {
                if (!method.getReturnType().equals(type)) {
                    continue;
                }
                if (parameters != null && !parameterList(method).equals(parameters)) {
                    continue;
                }
                System.out.println("ret " + descriptor(method) + " registers=" + registerCount(method)
                        + " access=0x" + Integer.toHexString(method.getAccessFlags()));
                matched++;
            }
        }
        return matched;
    }

    private static int holds(List<ClassDef> classes, String type) {
        int matched = 0;
        for (ClassDef classDef : classes) {
            for (Field field : classDef.getFields()) {
                if (!field.getType().equals(type)) {
                    continue;
                }
                System.out.println("field " + classDef.getType() + "->" + field.getName()
                        + ":" + field.getType()
                        + " access=0x" + Integer.toHexString(field.getAccessFlags()));
                matched++;
            }
        }
        return matched;
    }

    private static int calls(List<ClassDef> classes, String owner, String name, int window) {
        int matched = 0;
        for (ClassDef classDef : classes) {
            for (Method method : classDef.getMethods()) {
                if (method.getImplementation() == null) {
                    continue;
                }
                List<Instruction> instructions = instructions(method);
                for (int index = 0; index < instructions.size(); index++) {
                    Instruction instruction = instructions.get(index);
                    Object reference = reference(instruction);
                    if (!(reference instanceof com.android.tools.smali.dexlib2.iface.reference.MethodReference method1)) {
                        continue;
                    }
                    if (!method1.getDefiningClass().equals(owner) || !method1.getName().equals(name)) {
                        continue;
                    }
                    System.out.println("call " + descriptor(method) + "  hits " + method1);
                    for (int from = Math.max(0, index - window);
                            from < Math.min(instructions.size(), index + window + 1); from++) {
                        System.out.println("  " + (from == index ? ">" : " ") + " " + from + ": "
                                + format(instructions.get(from)));
                    }
                    matched++;
                }
            }
        }
        return matched;
    }

    private static int literal(List<ClassDef> classes, String text) {
        int matched = 0;
        for (ClassDef classDef : classes) {
            for (Method method : classDef.getMethods()) {
                if (method.getImplementation() == null) {
                    continue;
                }
                List<Instruction> instructions = instructions(method);
                for (int index = 0; index < instructions.size(); index++) {
                    Object reference = reference(instructions.get(index));
                    if (!(reference instanceof StringReference literal)) {
                        continue;
                    }
                    if (!literal.getString().equals(text)) {
                        continue;
                    }
                    System.out.println("literal " + descriptor(method) + "  \"" + text + "\"");
                    matched++;
                    for (int next = index + 1; next < Math.min(index + 9, instructions.size());
                            next++) {
                        Instruction candidate = instructions.get(next);
                        if (!candidate.getOpcode().name.startsWith("sput")) {
                            continue;
                        }
                        Object store = reference(candidate);
                        if (store instanceof FieldReference field) {
                            System.out.println("  stores at " + next + ": " + field);
                        }
                    }
                }
            }
        }
        return matched;
    }

    private static int shape(List<ClassDef> classes, List<String> options) {
        String returnType = null;
        String parameters = null;
        Integer registers = null;
        Boolean mustBeStatic = null;
        boolean mustBeAbstract = false;
        List<String> contains = new ArrayList<>();
        for (int index = 0; index < options.size(); index++) {
            String option = options.get(index);
            switch (option) {
                case "--return" -> returnType = options.get(++index);
                case "--params" -> parameters = options.get(++index);
                case "--regs" -> registers = Integer.parseInt(options.get(++index));
                case "--static" -> mustBeStatic = Boolean.TRUE;
                case "--instance" -> mustBeStatic = Boolean.FALSE;
                case "--abstract" -> mustBeAbstract = true;
                case "--contains" -> contains.add(options.get(++index));
                default -> {
                    System.err.println("error: unknown shape option: " + option);
                    System.err.println(USAGE);
                    System.exit(2);
                }
            }
        }
        if (returnType == null && parameters == null && registers == null && mustBeStatic == null
                && !mustBeAbstract && contains.isEmpty()) {
            System.err.println("error: shape needs at least one predicate");
            System.err.println(USAGE);
            System.exit(2);
        }

        int matched = 0;
        for (ClassDef classDef : classes) {
            for (Method method : classDef.getMethods()) {
                if (returnType != null && !method.getReturnType().equals(returnType)) {
                    continue;
                }
                if (parameters != null && !parameterList(method).equals(parameters)) {
                    continue;
                }
                if (registers != null && registerCount(method) != registers) {
                    continue;
                }
                boolean isStatic = (method.getAccessFlags() & 0x8) != 0;
                if (mustBeStatic != null && isStatic != mustBeStatic) {
                    continue;
                }
                boolean isAbstract = (method.getAccessFlags() & 0x400) != 0;
                if (mustBeAbstract && !isAbstract) {
                    continue;
                }
                if (!contains.isEmpty()) {
                    List<Instruction> instructions = instructions(method);
                    boolean all = true;
                    for (String needle : contains) {
                        boolean found = false;
                        for (Instruction instruction : instructions) {
                            if (format(instruction).contains(needle)) {
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
                            all = false;
                            break;
                        }
                    }
                    if (!all) {
                        continue;
                    }
                }
                System.out.println("shape " + descriptor(method)
                        + " registers=" + registerCount(method)
                        + " access=0x" + Integer.toHexString(method.getAccessFlags()));
                matched++;
            }
        }
        return matched;
    }

    private static List<Instruction> instructions(Method method) {
        List<Instruction> instructions = new ArrayList<>();
        if (method.getImplementation() == null) {
            return instructions;
        }
        for (Instruction instruction : method.getImplementation().getInstructions()) {
            instructions.add(instruction);
        }
        return instructions;
    }

    private static Object reference(Instruction instruction) {
        return instruction instanceof ReferenceInstruction reference ? reference.getReference() : null;
    }

    private static String parameterList(Method method) {
        StringBuilder parameters = new StringBuilder();
        for (CharSequence parameter : method.getParameterTypes()) {
            parameters.append(parameter);
        }
        return parameters.toString();
    }

    private static String descriptor(Method method) {
        return method.getDefiningClass() + "->" + method.getName()
                + "(" + parameterList(method) + ")" + method.getReturnType();
    }

    private static int registerCount(Method method) {
        return method.getImplementation() == null ? 0 : method.getImplementation().getRegisterCount();
    }

    private static String format(Instruction instruction) {
        StringBuilder line = new StringBuilder(instruction.getOpcode().name);
        if (instruction instanceof FiveRegisterInstruction five) {
            int count = five.getRegisterCount();
            int[] registers = {five.getRegisterC(), five.getRegisterD(), five.getRegisterE(),
                    five.getRegisterF(), five.getRegisterG()};
            line.append(" {");
            for (int slot = 0; slot < count; slot++) {
                line.append(slot == 0 ? "v" : ", v").append(registers[slot]);
            }
            line.append("}");
        } else if (instruction instanceof RegisterRangeInstruction range) {
            line.append(" {v").append(range.getStartRegister())
                    .append(" .. v").append(range.getStartRegister() + range.getRegisterCount() - 1)
                    .append("}");
        } else if (instruction instanceof ThreeRegisterInstruction three) {
            line.append(" v").append(three.getRegisterA()).append(", v").append(three.getRegisterB())
                    .append(", v").append(three.getRegisterC());
        } else if (instruction instanceof TwoRegisterInstruction two) {
            line.append(" v").append(two.getRegisterA()).append(", v").append(two.getRegisterB());
        } else if (instruction instanceof OneRegisterInstruction one) {
            line.append(" v").append(one.getRegisterA());
        }
        Object reference = reference(instruction);
        if (reference != null) {
            line.append("  ").append(reference);
        } else if (instruction instanceof NarrowLiteralInstruction literal) {
            line.append("  #").append(literal.getNarrowLiteral());
        } else if (instruction instanceof WideLiteralInstruction literal) {
            line.append("  #").append(literal.getWideLiteral());
        }
        return line.toString();
    }

    private static List<ClassDef> readClasses(File apk) throws Exception {
        List<ClassDef> classes = new ArrayList<>();
        try (ZipFile zip = new ZipFile(apk)) {
            for (ZipEntry entry : Collections.list(zip.entries())) {
                if (!entry.getName().endsWith(".dex")) {
                    continue;
                }
                byte[] bytes;
                try (InputStream stream = zip.getInputStream(entry)) {
                    bytes = stream.readAllBytes();
                }
                DexBackedDexFile dex = DexBackedDexFile.fromInputStream(
                        Opcodes.getDefault(), new ByteArrayInputStream(bytes));
                classes.addAll(dex.getClasses());
            }
        }
        return classes;
    }
}
