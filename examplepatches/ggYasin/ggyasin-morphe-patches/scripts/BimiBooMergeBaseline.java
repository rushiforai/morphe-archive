import app.morphe.patcher.apk.ApkMerger;
import java.io.File;

/** No patch execution: establishes the independently merged original baseline. */
public class BimiBooMergeBaseline {
    public static void main(String[] args) throws Exception {
        File output = new File(args[1]);
        if (output.exists()) throw new IllegalArgumentException("Refusing to overwrite baseline");
        new ApkMerger().merge(new File(args[0]), output, true, null, true, Boolean.TRUE, false);
        if (!output.isFile()) throw new AssertionError("No merged baseline created");
        System.out.println("PASS merged untouched Play splits: " + output.length() + " bytes");
    }
}
