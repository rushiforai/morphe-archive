package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;

import java.util.List;
import java.util.Map;

import static dexdiff.Contracts.*;
import static dexdiff.Flow.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Typing and seen receipts in messages. */
final class Messages {
    /** Hide that you're typing: the extension's question, and the mutation, its field and the parameters its sender is found by. */
    static final String HOLD_TYPING = "Lapp/morphe/extension/hushthreads/misc/TypingStatus;->hold(I)Z";
    static final String TYPING_MUTATION = "BcnPublishTypingIndicatorEventMutation", TYPING_FIELD = "activityStatus";
    static final List<String> TYPING_PARAMETERS = List.of("J", FEATURE_STRING, "Z");

    /** The method that tells a chat you're typing, found as the patch finds it. */
    static Method featureTypingSite(Map<String, List<Method>> clean) {
        return featureTarget(clean, m -> !m.getDefiningClass().startsWith(OWN) && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("V") && featureParams(m).equals(TYPING_PARAMETERS)
                && holds(m, TYPING_MUTATION, TYPING_FIELD), "the method that tells a chat you're typing");
    }

    /**
     * Hide that you're typing asks first thing in that method, handing over the typing flag's own
     * register, and returns on a yes. Nothing else in the host asks.
     */
    static void featureTyping(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        Method stock = featureTypingSite(clean);
        String signature = featureSig(stock);
        int flag = featureParameterRegister(stock, 2);
        FeatureInsert ask = featureAskFirst(signature, HOLD_TYPING, Opcode.IF_EQZ, List.of(Opcode.RETURN_VOID), flag);
        featureBody(stock, featureMethod(patched, signature), 0, Map.of(), "", null, Map.of(0, ask));
        System.out.println("[diff] threads-feature hideTyping: " + signature + " asks about v" + flag);
        featureHostCalls(patched, HOLD_TYPING, Map.of(signature, 1));
    }

    /** Left out, the sender is as Threads shipped it and nothing in the host asks the extension. */
    static void featureOmittedTyping(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, HOLD_TYPING, Map.of());
        featureShipped(patched, featureTypingSite(clean));
    }

    /** Hide that you've seen messages: the extension's question, and the mutation and request its sender is found by. */
    static final String HOLD_SEEN = "Lapp/morphe/extension/hushthreads/misc/SeenReceipts;->hold()Z";
    static final String SEEN_MUTATION = "BcnMarkThreadReadMutation", SEEN_REQUEST = "slide_mark_thread_read";

    /** The method that sends a chat's seen receipt, found as the patch finds it. */
    static Method featureSeenSite(Map<String, List<Method>> clean) {
        return featureTarget(clean, m -> !m.getDefiningClass().startsWith(OWN) && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("Ljava/lang/Object;") && holds(m, SEEN_MUTATION, SEEN_REQUEST),
                "the method that sends a chat's seen receipt");
    }

    /**
     * Hide that you've seen messages asks first thing in that method and answers null on a yes.
     * Nothing else in the host asks.
     */
    static void featureSeen(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        Method stock = featureSeenSite(clean);
        String signature = featureSig(stock);
        FeatureInsert ask = featureAskFirst(signature, HOLD_SEEN, Opcode.IF_EQZ, List.of(Opcode.CONST_4, Opcode.RETURN_OBJECT));
        Method now = featureMethod(patched, signature);
        featureBody(stock, now, 0, Map.of(), "", null, Map.of(0, ask));
        List<Instruction> body = instructions(now);
        requireFeature(registerA(body.get(3)) == 0 && ((NarrowLiteralInstruction) body.get(3)).getNarrowLiteral() == 0
                && registerA(body.get(4)) == 0, signature + " doesn't answer null on " + HOLD_SEEN + "'s yes");
        System.out.println("[diff] threads-feature hideSeen: " + signature + " asks before it sends");
        featureHostCalls(patched, HOLD_SEEN, Map.of(signature, 1));
    }

    /** Left out, the sender is as Threads shipped it and nothing in the host asks the extension. */
    static void featureOmittedSeen(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, HOLD_SEEN, Map.of());
        featureShipped(patched, featureSeenSite(clean));
    }
}
