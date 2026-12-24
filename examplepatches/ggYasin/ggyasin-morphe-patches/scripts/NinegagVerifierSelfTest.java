/* Unit regressions for verifier canonicalization; no APKs or app execution.
 * javac -cp MORPHE.jar -d SCRATCH scripts/NinegagVerifier{,SelfTest}.java
 * java -cp SCRATCH:MORPHE.jar NinegagVerifierSelfTest
 */
import java.util.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.immutable.*;
import com.android.tools.smali.dexlib2.immutable.instruction.*;
import com.android.tools.smali.dexlib2.immutable.reference.*;

public class NinegagVerifierSelfTest {
    static Method method(List<Instruction> code, List<ImmutableTryBlock> tries) {
        return new ImmutableMethod("Ltest;", "test", List.of(), "V", 9, Set.of(), Set.of(),
            new ImmutableMethodImplementation(1, code, tries, List.of()));
    }
    static Method sample(boolean jumbo, int branch, String text, int handler) {
        List<Instruction> code = new ArrayList<>();
        code.add(new ImmutableInstruction21t(Opcode.IF_EQZ, 0, branch));
        code.add(jumbo ? new ImmutableInstruction31c(Opcode.CONST_STRING_JUMBO, 0, new ImmutableStringReference(text))
                       : new ImmutableInstruction21c(Opcode.CONST_STRING, 0, new ImmutableStringReference(text)));
        code.add(new ImmutableInstruction10x(Opcode.RETURN_VOID));
        return method(code, List.of(new ImmutableTryBlock(2, jumbo ? 3 : 2,
            List.of(new ImmutableExceptionHandler("Ljava/lang/Exception;", handler)))));
    }
    static String hash(Method m) throws Exception { return NinegagVerifier.bodyHash(m, Set.of("ads.example")); }
    static int checks;
    static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
        checks++;
        System.out.println("PASS " + label);
    }
    public static void main(String[] args) throws Exception {
        Method base = sample(false, 4, "hello", 4);
        check(hash(base).equals(hash(sample(true, 5, "hello", 5))), "jumbo relocation preserves branch and handler targets");
        check(!hash(base).equals(hash(sample(false, 2, "hello", 4))), "changed branch destination detected");
        check(!hash(base).equals(hash(sample(false, 4, "changed", 4))), "changed string operand detected");
        check(!hash(base).equals(hash(sample(false, 4, "hello", 2))), "changed exception handler destination detected");
        check(hash(sample(false, 4, "https://ads.example/path", 4)).equals(
              hash(sample(false, 4, "https://0.0.0.0/path", 4))), "only listed host substitution normalized");
        check(!hash(sample(false, 4, "https://other.example/path", 4)).equals(
               hash(sample(false, 4, "https://0.0.0.0/path", 4))), "unlisted host substitution detected");
        List<Instruction> first = List.of(new ImmutableInstruction31t(Opcode.PACKED_SWITCH, 0, 4),
            new ImmutableInstruction10x(Opcode.RETURN_VOID),
            new ImmutablePackedSwitchPayload(List.of(new ImmutableSwitchElement(7, 3))));
        List<Instruction> relocated = List.of(new ImmutableInstruction31t(Opcode.PACKED_SWITCH, 0, 6),
            new ImmutableInstruction21c(Opcode.CONST_STRING, 0, new ImmutableStringReference("x")),
            new ImmutableInstruction10x(Opcode.RETURN_VOID),
            new ImmutablePackedSwitchPayload(List.of(new ImmutableSwitchElement(7, 5))));
        List<Instruction> padded = List.of(new ImmutableInstruction31t(Opcode.PACKED_SWITCH, 0, 6),
            new ImmutableInstruction31c(Opcode.CONST_STRING_JUMBO, 0, new ImmutableStringReference("x")),
            new ImmutableInstruction10x(Opcode.RETURN_VOID),
            new ImmutableInstruction10x(Opcode.NOP),
            new ImmutablePackedSwitchPayload(List.of(new ImmutableSwitchElement(7, 6))));
        // Align the padded payload at address 8, not 6; switch offsets are
        // relative to the owning switch rather than to the payload itself.
        padded = new ArrayList<>(padded);
        padded.set(0, new ImmutableInstruction31t(Opcode.PACKED_SWITCH, 0, 8));
        check(hash(method(relocated, List.of())).equals(hash(method(padded, List.of()))),
              "switch targets and payload padding survive jumbo relocation");
        var badCase = new ArrayList<Instruction>(first);
        badCase.set(2, new ImmutablePackedSwitchPayload(List.of(new ImmutableSwitchElement(8, 3))));
        check(!hash(method(first, List.of())).equals(hash(method(badCase, List.of()))), "changed switch key detected");
        badCase.set(2, new ImmutablePackedSwitchPayload(List.of(new ImmutableSwitchElement(7, 0))));
        check(!hash(method(first, List.of())).equals(hash(method(badCase, List.of()))), "changed switch destination detected");
        System.out.println("RESULT PASS: " + checks + " canonicalization checks");
    }
}
