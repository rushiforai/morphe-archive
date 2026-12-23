package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;

import java.util.List;
import java.util.Map;

import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Hide Meta AI. */
final class MetaAi {
    /** Hide Meta AI's three questions, as the extension declares them, and the search use case Threads keeps the name of. */
    static final String META_AI = "Lapp/morphe/extension/hushthreads/metaai/MetaAi;->";
    static final String META_AI_HIDES = META_AI + "hides(Ljava/lang/String;)Z";
    static final String META_AI_SUGGESTION = META_AI + "hidesSuggestion(Ljava/lang/String;)Z";
    static final String META_AI_MENU = META_AI + "menuRow(I)Z";
    static final String TYPEAHEAD_SEARCH = "Lcom/instagram/barcelona/search/typeahead/viewmodel/TypeaheadSearchUseCase;";

    /**
     * Hide Meta AI asks first thing in each of the four composables that draw an Ask Meta AI entry
     * point and returns on a yes, before Threads' own first instruction; once in the search use
     * case's suggestion loop; and at each Ask Meta AI gate of the post menu's one builder, its
     * answer going back into the register the gate branches on. The scoped rules pick the two
     * composables that hold strings and the loop; the other two and the menu hold none to pick by.
     */
    static void featureMetaAi(Map<String, List<Method>> patched) {
        requireFeature(featureConstant(patched, "hideMetaAi", "Z") == 1, "Hide Meta AI's switch isn't on");
        Map<String, Integer> drawn = featureCallers(patched, META_AI_HIDES);
        requireFeature(drawn.size() == 4 && drawn.values().stream().allMatch(n -> n == 1),
                META_AI_HIDES + " host calls: expected one in each of four composables, found " + drawn);
        for (String caller : drawn.keySet()) {
            Method composable = featureMethod(patched, caller);
            List<Instruction> body = instructions(composable);
            requireFeature(AccessFlags.STATIC.isSet(composable.getAccessFlags()) && composable.getReturnType().equals("V")
                    && body.size() > 5 && body.get(0).getOpcode() == Opcode.CONST_STRING
                    && body.get(1).getOpcode() == Opcode.INVOKE_STATIC && reference(body.get(1)).equals(META_AI_HIDES)
                    && body.get(2).getOpcode() == Opcode.MOVE_RESULT && body.get(3).getOpcode() == Opcode.IF_EQZ
                    && body.get(4).getOpcode() == Opcode.RETURN_VOID && lands(body, 3) == 5,
                    caller + " doesn't ask " + META_AI_HIDES + " first thing and return on a yes");
        }
        Map<String, Integer> suggestions = featureCallers(patched, META_AI_SUGGESTION);
        requireFeature(suggestions.size() == 1 && suggestions.values().iterator().next() == 1
                && suggestions.keySet().iterator().next().startsWith(TYPEAHEAD_SEARCH + "->"),
                META_AI_SUGGESTION + " host calls: expected one in " + TYPEAHEAD_SEARCH + ", found " + suggestions);
        Map<String, Integer> menu = featureCallers(patched, META_AI_MENU);
        requireFeature(menu.size() == 1, META_AI_MENU + " host calls: expected them all in the post menu's builder, found " + menu);
        List<Instruction> builder = instructions(featureMethod(patched, menu.keySet().iterator().next()));
        for (int at : callSites(builder, META_AI_MENU)) {
            // A switch read into a register above v15 reaches the call through a copy in a low local.
            int asked = invokeRegisters(builder.get(at))[0];
            Instruction before = builder.get(at - 1);
            boolean copied = before.getOpcode() == Opcode.MOVE_FROM16;
            Instruction read = builder.get(at - (copied ? 2 : 1));
            int switchRegister = copied ? ((TwoRegisterInstruction) before).getRegisterB() : asked;
            requireFeature(at + 2 < builder.size() && read.getOpcode() == Opcode.IGET_BOOLEAN && registerA(read) == switchRegister
                    && (!copied || registerA(before) == asked)
                    && builder.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && registerA(builder.get(at + 1)) == switchRegister
                    && builder.get(at + 2).getOpcode() == Opcode.IF_EQZ && registerA(builder.get(at + 2)) == switchRegister,
                    "the post menu's builder doesn't hand its Ask Meta AI switch to " + META_AI_MENU + " at " + at);
        }
    }

    /** Left out, Hide Meta AI leaves every entry point as Threads drew it: nothing in the host asks the extension. */
    static void featureOmittedMetaAi(Map<String, List<Method>> patched) {
        featureHostCalls(patched, META_AI_HIDES, Map.of());
        featureHostCalls(patched, META_AI_SUGGESTION, Map.of());
        featureHostCalls(patched, META_AI_MENU, Map.of());
    }
}
