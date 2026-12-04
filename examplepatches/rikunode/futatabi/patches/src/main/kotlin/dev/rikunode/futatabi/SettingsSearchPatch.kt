package dev.rikunode.futatabi

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourcePatch
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.attribute.FileTime
import org.w3c.dom.Element

/** Reserve two immutable 30dp spacers at the front of the original settings ListView.
 * The leaf moves already-owned references within the same short backing array,
 * adds only old immutable objects, performs no allocation or safepoint, and
 * branches to the original constructor with the original BL return address. */
internal object SettingsSearchAot {
    const val indexPath = "assets/futatabi-settings-search/index.tsv"
    private const val site = 0x90a1b8
    private const val cave = 0xaa6b00
    private const val original = 0x97f55bf7.toInt()
    private const val hooked = 0x94067252.toInt()
    private fun layout(b: ByteArray) = ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN)
    private val stub = "51b040b83fba0071600000543fda0071c102005450f040b810821c8b19b240b8311200113f03116b03020054311a0051317a1f53103e0091196a71b831220091196a31b8313200f18affff5479a74091394f44f9190200b9190600b951b040b83112001151b000b88be9ee17"
        .chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    fun installed(b: ByteArray): Boolean {
        if (b.size != 0xab03a0) return false
        val e=layout(b)
        return e.getInt(site)==hooked &&
            e.getLong(0xd0)>=cave+stub.size-0x420000 &&
            e.getLong(0xd0)==e.getLong(0xd8) &&
            b.copyOfRange(cave,cave+stub.size).contentEquals(stub)
    }
    fun applyVerified(b: ByteArray) {
        if(installed(b))return
        if(b.size!=0xab03a0)throw PatchException("futatabi: settings search ELF length")
        val e=layout(b)
        if(e.getLong(32)!=64L||e.getShort(54).toInt()!=56||e.getShort(56).toInt()!=7||
            e.getInt(0xb0)!=1||e.getInt(0xb4)!=5||e.getLong(0xb8)!=0x420000L||
            e.getLong(0xc0)!=0x420000L||e.getLong(0xd0)!=e.getLong(0xd8)||
            e.getLong(0xd0) !in 0x686160L..0x687800L||
            e.getInt(site)!=original||
            b.copyOfRange(cave,cave+stub.size).any{it!=0.toByte()})
            throw PatchException("futatabi: unsupported settings search AOT layout")
        stub.copyInto(b,cave)
        e.putInt(site,hooked)
        val end=maxOf(e.getLong(0xd0),(cave+stub.size-0x420000).toLong())
        e.putLong(0xd0,end);e.putLong(0xd8,end)
        if(!installed(b))throw PatchException("futatabi: settings search output verification failed")
    }
}

private val settingsSearchResources=rawResourcePatch {
    dependsOn(arm64TargetGuard)
    execute {
        val target=get(SettingsSearchAot.indexPath,copy=false)
        val src=SettingsSearchAot::class.java.classLoader.getResourceAsStream("futatabi-settings-search/index.tsv")
            ?:throw PatchException("futatabi: settings search index missing")
        target.parentFile.mkdirs()
        src.use{target.outputStream().use{out->it.copyTo(out)}}
    }
    finalize {
        val lib=get(ImageNgAot.libPath)
        val bytes=lib.readBytes()
        if(!SettingsSearchAot.installed(bytes)){
            // Branding finalizer applies all staged layout changes together.
            // Without branding, accept the stock hash or a verified NG layout.
            if(!ImageNgAot.installed(bytes)){
                if(!ImageNgAot.supportsUnbranded(bytes))throw PatchException("futatabi: unsupported settings search snapshot")
                if(get(ImageNgAot.nativePath,copy=false).isFile)ImageNgAot.applyUnbranded(bytes)
            }
            SettingsSearchAot.applyVerified(bytes)
            val stamp=Files.getLastModifiedTime(lib.toPath())
            lib.writeBytes(bytes)
            if(Files.getLastModifiedTime(lib.toPath())==stamp)
                Files.setLastModifiedTime(lib.toPath(),FileTime.fromMillis(stamp.toMillis()+2000))
        }
    }
}
private val settingsSearchManifest=resourcePatch {
    dependsOn(settingsSearchResources)
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest=doc.documentElement
            val app=manifest.getElementsByTagName("application").item(0) as Element
            val p=doc.createElement("provider")
            p.setAttribute("android:name","dev.rikunode.futatabi.settings.SettingsSearchProvider")
            p.setAttribute("android:authorities",manifest.getAttribute("package")+".futatabi.settingssearch")
            p.setAttribute("android:exported","false")
            p.setAttribute("android:initOrder","104")
            app.appendChild(p)
        }
    }
}
@Suppress("unused")
val settingsSearchPatch=bytecodePatch(
    name="Settings search",
    description="Search the existing settings labels and navigate to their original category or row.",
    default=true,
){
    compatibleWith(Compatibility(
        name="futatter",packageName="com.Nanasaki.ftutter",apkFileType=ApkFileType.APK,
        targets=listOf(AppTarget(version="3.1.1",versionCodes=mapOf(app.morphe.patcher.patch.SupportedAbi.ARM64_V8A to 65))),
    ))
    dependsOn(settingsSearchManifest)
    extendWith("extensions/futatter.mpe")
    execute {}
}
