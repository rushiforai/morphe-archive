import com.android.tools.smali.baksmali.Adaptors.ClassDefinition;
import com.android.tools.smali.baksmali.BaksmaliOptions;
import com.android.tools.smali.baksmali.formatter.BaksmaliWriter;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.ZipFile;

/** Canonical class hash including all members, code, annotations and debug info,
 * with independent string-index range checks for complete applied APKs. */
final class DexParity {
    // Applied DEX re-pooling can legally move a string above/below index 65535.
    // Normalize only the opcode width, not literal, register, labels or other opcodes.
    private static String appliedStringWidth(String text) {
        return text.replaceAll("(?m)^([ \t]+const-string)/jumbo(?= [vp][0-9]+, )", "$1");
    }
    private static void probeWidth() {
        String low="    const-string p1, \"xor(...)\"\n    return-void";
        String high=low.replace("const-string ", "const-string/jumbo ");
        if(!appliedStringWidth(high).equals(low) ||
           appliedStringWidth(high.replace("xor", "and")).equals(low) ||
           appliedStringWidth(high.replace("p1", "p0")).equals(low) ||
           appliedStringWidth(high.replace("return-void", "nop")).equals(low))
            throw new AssertionError("applied width normalization changed semantics");
    }
    public static void main(String[] args) throws Exception {
        if (args.length != 2 || !Set.of("mpp", "material", "root", "apk").contains(args[1])) throw new IllegalArgumentException("file mpp|material|root|apk");
        var options = new BaksmaliOptions();
        options.debugInfo = true;
        options.accessorComments = false;
        options.sequentialLabels = true;
        var result = new TreeMap<String,String>();
        var digest = MessageDigest.getInstance("SHA-256");
        boolean apk = args[1].equals("apk");
        if(apk)probeWidth();
        String target = args[1].equals("root") ? "classes.dex" : args[1].equals("material") ? "nicoid/material-slider.mpe" : "nicoid/helpers.mpe";
        int files = 0;
        try (var zip = new ZipFile(args[0])) {
            for(var e : Collections.list(zip.entries())) {
                String name = e.getName();
                if (! (apk ? name.matches("classes(?:[2-9][0-9]*|1[0-9]+)?\\.dex") : name.equals(target))) continue;
                var d = new DexBackedDexFile(null, zip.getInputStream(e).readAllBytes());
                var strings = new HashMap<String,Integer>();
                var refs = d.getStringReferences();
                for (int i=0;i<refs.size();i++) strings.put(refs.get(i).getString(), i);
                int jumbo = 0, requiredJumbo = 0;
                for (ClassDef type : d.getClasses()) {
                    var text = new StringWriter();
                    var definition = new ClassDefinition(options, type);
                    definition.writeTo(new BaksmaliWriter(text));
                    if (definition.hadValidationErrors()) throw new IllegalStateException("Invalid class structure");
                    String canonical=text.toString();
                    if(apk)canonical=appliedStringWidth(canonical);
                    String hash = HexFormat.of().formatHex(digest.digest(canonical.getBytes(StandardCharsets.UTF_8)));
                    if (result.put(type.getType(), hash) != null) throw new IllegalStateException("Duplicate descriptor");
                    for(var m:type.getMethods()) {
                        var body=m.getImplementation(); if(body==null)continue;
                        for(var ins:body.getInstructions()) {
                            var op=ins.getOpcode();
                            if(op!=Opcode.CONST_STRING && op!=Opcode.CONST_STRING_JUMBO)continue;
                            int idx=strings.get(((StringReference)((ReferenceInstruction)ins).getReference()).getString());
                            if(op==Opcode.CONST_STRING_JUMBO){ jumbo++;if(idx>65535)requiredJumbo++; }
                            else if(idx>65535)throw new IllegalStateException("invalid 16-bit string index");
                        }
                    }
                }
                System.err.printf("DEX %s classes=%d jumbo=%d required=%d%n", name,d.getClasses().size(),jumbo,requiredJumbo);
                files++;
            }
        }
        if (files != (apk?4:1))throw new IllegalStateException("DEX count");
        for (var entry : result.entrySet()) System.out.println(entry.getKey()+"\t"+entry.getValue());
    }
}
