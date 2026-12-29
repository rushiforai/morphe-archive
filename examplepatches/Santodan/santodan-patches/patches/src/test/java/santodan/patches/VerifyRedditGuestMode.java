package santodan.patches;

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import java.io.*;
import java.util.*;

/** Structural check of the guest callback hook against Reddit's real DEX files. */
public final class VerifyRedditGuestMode {
    public static void main(String[] args) throws Exception {
        String version = args[0];
        java.util.Map<String, ClassDef> all = new java.util.HashMap<>();
        ClassDef found = null, credentialPicker = null;
        for (String path : java.util.Arrays.copyOfRange(args, 1, args.length)) try (InputStream input = new BufferedInputStream(new FileInputStream(path))) {
            DexBackedDexFile dex = DexBackedDexFile.fromInputStream(null, input);
            for (ClassDef candidate : dex.getClasses()) if (all.putIfAbsent(candidate.getType(), candidate) == null)
                if (RedditGuestModePatch.VIEW_MODEL.equals(candidate.getType())) found = candidate;
                else if (RedditGuestModePatch.CREDENTIAL_PICKER.equals(candidate.getType())) credentialPicker = candidate;
        }
        if (found == null) throw new AssertionError("WelcomeV2ViewModel not found");
        MutableMethod constructor = RedditGuestModePatch.findConstructor(new MutableClass(found), version);
        int before = RedditContentFilterPatch.instructions(constructor).size();
        RedditGuestModePatch.hookGuestCallback(constructor, version);
        List<Instruction> after = RedditContentFilterPatch.instructions(constructor);
        if (after.size() != before + 1) throw new AssertionError("Expected one injected instruction");
        int calls = 0;
        for (Instruction instruction : after) {
            if (instruction.getOpcode() != Opcode.INVOKE_STATIC || !(instruction instanceof ReferenceInstruction)) continue;
            Object reference = ((ReferenceInstruction) instruction).getReference();
            if (reference instanceof MethodReference) {
                MethodReference method = (MethodReference) reference;
                if (RedditGuestModePatch.EXTENSION.equals(method.getDefiningClass())
                    && "schedule".equals(method.getName())) calls++;
            }
        }
        if (calls != 1) throw new AssertionError("Expected exactly one native guest callback invocation; found " + calls);
        if (credentialPicker == null) throw new AssertionError("Startup credential picker not found");
        MutableClass picker = new MutableClass(credentialPicker);
        RedditGuestModePatch.suppressCredentialPicker(picker);
        MutableMethod invokeSuspend = picker.getMethods().stream()
            .filter(m -> "invokeSuspend".equals(m.getName())).findFirst().orElseThrow();
        List<Instruction> suppressed = RedditContentFilterPatch.instructions(invokeSuspend);
        if (suppressed.size() != 2 || suppressed.get(0).getOpcode() != Opcode.SGET_OBJECT
            || suppressed.get(1).getOpcode() != Opcode.RETURN_OBJECT)
            throw new AssertionError("Credential picker was not replaced with a no-op");
        if (RedditGuestModePatch.VERSION.equals(version)) requireRuntime(all, "Lzbc;", "Llz80;", "w", "Ltre0;", "u0",
            "Lcpw;", "b5", "Lcom/reddit/session/j;", "Lcom/reddit/session/i;", "D", "ZZI");
        else requireRuntime(all, "Ldvb;", "Lis50;", "p", "Ltkp;", "i0",
            "Lk9u;", "g5", "Lcom/reddit/session/c;", "Lcom/reddit/session/c;", "x", "ZI");
        System.out.println("PASS: Reddit " + version + " anonymous-session hook and credential-picker suppression");
    }

    /** Every obfuscated name RedditGuestMode reads through reflection. */
    private static void requireRuntime(java.util.Map<String, ClassDef> all, String holder, String graph, String resolve,
            String accessor, String accessorField, String component, String getter, String managerType,
            String manager, String enter, String eventTail) {
        String event = "Lcom/reddit/session/mode/event/InternalSessionEvent;";
        requireField(all, holder, "a", graph);
        requireMethod(all, graph, resolve, "(Lkotlin/jvm/functions/Function1;Z)Ljava/lang/Object;");
        requireField(all, accessor, accessorField, accessor);
        requireMethod(all, component, getter, "()" + managerType);
        requireMethod(all, manager, enter, "(" + event + ")V");
        if (!manager.equals(managerType) && !all.get(manager).getInterfaces().contains(managerType))
            throw new AssertionError(manager + " no longer implements " + managerType);
        requireMethod(all, event, "<init>", "(Ljava/lang/String;Ljava/lang/String;ZZLjava/lang/String;" + eventTail + ")V");
    }
    private static void requireField(java.util.Map<String, ClassDef> all, String owner, String name, String type) {
        if (all.get(owner) != null) for (com.android.tools.smali.dexlib2.iface.Field field : all.get(owner).getFields())
            if (name.equals(field.getName()) && type.equals(field.getType())) return;
        throw new AssertionError("Missing " + owner + "->" + name + ":" + type);
    }
    private static void requireMethod(java.util.Map<String, ClassDef> all, String owner, String name, String signature) {
        if (all.get(owner) != null) for (com.android.tools.smali.dexlib2.iface.Method method : all.get(owner).getMethods())
            if (name.equals(method.getName())
                && signature.equals("(" + String.join("", method.getParameterTypes()) + ")" + method.getReturnType())) return;
        throw new AssertionError("Missing " + owner + "->" + name + signature);
    }
}
