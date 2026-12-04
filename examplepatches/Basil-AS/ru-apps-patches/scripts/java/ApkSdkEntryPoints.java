import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.util.ReferenceUtil;
import com.google.gson.GsonBuilder;
import java.nio.file.*;
import java.util.*;

/** Read-only API-shape evidence. Compile together with ApkCorpusScan.java. */
public final class ApkSdkEntryPoints {
    public static void main(String[] args) throws Exception {
        var apk = Path.of(args[0]);
        var container = DexFileFactory.loadDexContainer(apk.toFile(), Opcodes.getDefault());
        var sdk = new ArrayList<Object>();
        Set<String> facades = Set.of("Lio/appmetrica/analytics/AppMetrica;",
            "Lio/appmetrica/analytics/AppMetricaConfig;", "Lio/appmetrica/analytics/ReporterConfig;",
            "Lcom/my/tracker/MyTracker;", "Lcom/appsflyer/AppsFlyerLib;");
        for (String dex : container.getDexEntryNames()) {
            for (ClassDef type : container.getEntry(dex).getDexFile().getClasses()) {
                if (!facades.contains(type.getType()) && !"Lcom/appsflyer/AppsFlyerLib;".equals(type.getSuperclass())) continue;
                var methods = new ArrayList<Object>();
                var fields = new ArrayList<String>();
                for (Field field : type.getFields()) fields.add(ReferenceUtil.getFieldDescriptor(field));
                for (Method method : type.getMethods()) methods.add(ApkCorpusScan.obj(
                    "method", ReferenceUtil.getMethodDescriptor(method), "has_code", method.getImplementation() != null));
                sdk.add(ApkCorpusScan.obj("class", type.getType(), "superclass", type.getSuperclass(),
                    "fields", fields, "methods", methods));
            }
        }
        var output = ApkCorpusScan.obj("apk_sha256", ApkCorpusScan.sha(apk), "sdk_facades", sdk);
        Files.writeString(Path.of(args[1]), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(output) + "\n");
    }
}
