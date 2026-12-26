import com.reandroid.apk.ApkBundle
import java.io.File

fun main(args: Array<String>) {
    val bundle = ApkBundle()
    bundle.loadApkDirectory(File(args[0]), false)
    bundle.mergeModules(true).use { module ->
        module.createApkFileWriter(File(args[1])).use { writer ->
            writer.write()
        }
    }
}
