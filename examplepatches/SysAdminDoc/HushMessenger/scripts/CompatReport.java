/**
 * Retired. The compat report, the record writer and the Kotlin printer are CompatTool now
 * (patches/src/tools/kotlin/app/hushmessenger/tools/CompatTool.kt), which runs the patches' own finders and checks
 * instead of a Java copy of them:
 *
 *   gradlew :patches:compatReport -Papk=<apk> [-Psave=<profiles dir> -Pdesktop=<desktop.jar> -Pbundle=<bundle.mpp>]
 *   gradlew :patches:recordControl -Pcontrols=<control>[,<control>...] [-PapkDir=<stock APK dir>]
 *   gradlew :patches:recordProfiles -Pout=<dir> [-PapkDir=<stock APK dir>] [-Pcodes=<code>,...]
 *   gradlew :patches:profileKotlin -Precord=<record.txt>
 *
 * Outside Gradle, with the classpath gradlew -q :patches:compatToolClasspath prints:
 *
 *   java -cp <classpath> app.hushmessenger.tools.CompatTool report <apk> <repository root> [--save <dir> <desktop.jar> <bundle.mpp>]
 */
public class CompatReport {
    public static void main(String[] args) {
        System.err.println("scripts/CompatReport.java is retired: run gradlew :patches:compatReport -Papk=<apk> (CompatTool). See this file for the rest.");
        System.exit(2);
    }
}
