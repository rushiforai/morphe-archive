package dexdiff;

import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction;

import java.util.List;
import java.util.Map;

import static dexdiff.Contracts.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Push registration. */
final class PushRegistration {
    /** Fix notification setup crash: the stand-in, the call it takes the place of, and the package only that sign-up names. */
    static final String IMMUTABLE_BROADCAST = "Lapp/morphe/extension/hushthreads/misc/PushRegistration;->immutableBroadcast("
            + "Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;";
    static final String GET_BROADCAST = "Landroid/app/PendingIntent;->getBroadcast("
            + "Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;";
    static final String INVALID_PACKAGE = "com.google.example.invalidpackage";

    /** Firebase's legacy push sign-up, found as the patch finds it: the one host method holding [INVALID_PACKAGE], calling getBroadcast once. */
    static Method featurePushSite(Map<String, List<Method>> clean) {
        Method signUp = featureTarget(clean, m -> !m.getDefiningClass().startsWith(OWN) && holds(m, INVALID_PACKAGE),
                "the push sign-up holding \"" + INVALID_PACKAGE + "\"");
        requireFeature(callSites(signUp, GET_BROADCAST).size() == 1, featureSig(signUp) + " doesn't call getBroadcast once");
        return signUp;
    }

    /**
     * Fix notification setup crash sends the push sign-up's one getBroadcast to the extension, in
     * its place and on its registers, and changes nothing else there. Nothing else in the host calls
     * the stand-in.
     */
    static void featurePushRegistration(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        Method stock = featurePushSite(clean);
        List<Instruction> body = instructions(stock);
        int call = callSites(body, GET_BROADCAST).get(0);
        Instruction original = body.get(call);
        System.out.println("[diff] threads-feature fixPushRegistration: the sign-up is " + featureSig(stock) + ", getBroadcast at " + call);
        FeatureSwap standIn = (now, at) -> {
            Instruction hook = now.get(at);
            requireFeature(hook.getOpcode() == (original instanceof RegisterRangeInstruction ? Opcode.INVOKE_STATIC_RANGE : Opcode.INVOKE_STATIC)
                    && reference(hook).equals(IMMUTABLE_BROADCAST) && callRegisters(hook).equals(callRegisters(original)),
                    featureSig(stock) + " doesn't hand getBroadcast's own registers to " + IMMUTABLE_BROADCAST + " in its place");
            return 1;
        };
        featureBody(stock, featureMethod(patched, featureSig(stock)), 0, Map.of(), "", null, Map.of(call, standIn));
        featureHostCalls(patched, IMMUTABLE_BROADCAST, Map.of(featureSig(stock), 1));
    }

    /** Left out, the sign-up is as Threads shipped it and nothing in the host calls the stand-in. */
    static void featureOmittedPushRegistration(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, IMMUTABLE_BROADCAST, Map.of());
        featureShipped(patched, featurePushSite(clean));
    }
}
