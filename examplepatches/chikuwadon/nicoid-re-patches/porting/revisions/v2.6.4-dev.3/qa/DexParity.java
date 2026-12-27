import com.android.tools.smali.baksmali.Adaptors.ClassDefinition;
import com.android.tools.smali.baksmali.BaksmaliOptions;
import com.android.tools.smali.baksmali.formatter.BaksmaliWriter;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.TreeMap;
import java.util.zip.ZipFile;

/** Canonical symbolic class hashes. Where DEX pool indices change, names, targets,
 * instructions, labels, debug directives, annotations and member access still compare. */
final class DexParity {
    public static void main(String[] args) throws Exception {
        var options = new BaksmaliOptions();
        options.debugInfo = true;
        options.accessorComments = false;
        options.sequentialLabels = true;
        var result = new TreeMap<String,String>();
        var digest = MessageDigest.getInstance("SHA-256");
        try (var zip = new ZipFile(args[0])) {
            var dex = new DexBackedDexFile(null, zip.getInputStream(zip.getEntry("nicoid/helpers.mpe")).readAllBytes());
            for (ClassDef type : dex.getClasses()) {
                var text = new StringWriter();
                var definition = new ClassDefinition(options, type);
                definition.writeTo(new BaksmaliWriter(text));
                if (definition.hadValidationErrors()) throw new IllegalStateException("Invalid class structure");
                String hash = HexFormat.of().formatHex(digest.digest(text.toString().getBytes(StandardCharsets.UTF_8)));
                if (result.put(type.getType(), hash) != null) throw new IllegalStateException("Duplicate descriptor");
            }
        }
        // Machine input only; the CI launcher captures the map, does not print the inventory.
        for (var entry : result.entrySet()) System.out.println(entry.getKey()+"\t"+entry.getValue());
    }
}
