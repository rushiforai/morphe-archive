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
import java.security.MessageDigest
import org.w3c.dom.Element

internal object ImageNgAot {
    const val nativePath = "assets/futatabi-image-ng/runtime.bin"
    const val libPath = "lib/arm64-v8a/libapp.so"
    private val supported = setOf(
        "dd542fe3af5f266096e07f823da3880d3a6e7c771aa80afe6324137e63c5041a",
        "f46c85060c997990099d8a6848d119680346bccd84371d7e34c45ac66e18a5b0",
        LOGIN_ONLY_LIBAPP_SHA256,
        "a076ce46ff02e598d1e8c183ef8306ce447ec1f5117e2198bcad379bd07ec5d7",
        REPLY_ONLY_LIBAPP_SHA256, REPLY_BANNER_LIBAPP_SHA256,
        REPLY_LOGIN_LIBAPP_SHA256, REPLY_ALL_LIBAPP_SHA256
    )
    private fun hash(b: ByteArray) = MessageDigest.getInstance("SHA-256")
        .digest(b).joinToString("") { "%02x".format(it) }
    private fun hex(s: String) = s.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    private fun resource(name: String, sha: String): ByteArray {
        val b = ImageNgAot::class.java.classLoader.getResourceAsStream("futatabi-image-ng/$name")
            ?.use { it.readBytes() } ?: throw PatchException("futatabi: missing image NG resource $name")
        if(hash(b)!=sha)throw PatchException("futatabi: image NG resource hash mismatch: $name")
        return b
    }
    fun nativeBytes()=resource("libfutatabi_imageng.so","92b081dc5304308f5c5691ca626716e0a4d481d97670ab19e9d636779bb504f4")
    private fun wrapper()=resource("wrapper.bin","96c73273b0fa357b176b84ebb53ad192c980a6b38c24d6d986d267bb7afcaeaf")
    private fun probe()=resource("probe.bin","98932e1adfe10722fee69270cae1fd6a678db3f9738768ff60493f8306135d86")
    private fun capture()=resource("capture.bin","7a54ad04616eafd859445e75550e31af9ab20e74cfba3273d16cea4f4111c4b7")
    // Existing immutable Flutter spacers reserve actual list space for native
    // image-NG rows. No new Dart calls, allocations or stock action changes.
    private fun menuSlots()=hex("503042b8503003b850f041b850f002b870a74091104e44f950f001b8503002b8507002b850b002b8614372f98733f717")
    private fun settingsSlot()=hex("a1035cf830b043b8303004b8307043b830f003b8303043b830b003b830f042b8307003b830b042b8303003b8307042b830f002b870a74091104e44f9307002b830b002b8614372f9f00cf917")
    private val lengths=mapOf(0x873e94 to 0xd2800282.toInt(),0x873eec to 0xd2800280.toInt(),
        0x8ea1c4 to 0xd2800382.toInt(),0x8ea7cc to 0xd2800380.toInt())
    private val hooks=mapOf(0x73786c to 0xaa7000,0x873880 to 0xaa7400,0x873958 to 0xaa7420,
        0x873af4 to 0xaa7440,0x873ed4 to 0xaa7090,0x8ea7b4 to 0xaa73b0)
    private fun branch(site: Int,target: Int)=0x14000000 or (((target-site)/4) and 0x3ffffff)
    private fun layout(b: ByteArray)=ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN)
    fun installed(b: ByteArray): Boolean {
        if(b.size!=0xab03a0)return false
        val e=layout(b)
        return e.getLong(0xd0)==0x687800L&&e.getLong(0xd8)==0x687800L&&
            e.getLong(0x110)==0x20000L&&hooks.all{(s,t)->e.getInt(s)==branch(s,t)}&&
            lengths.all{(s,v)->e.getInt(s)==v}&&
            b.copyOfRange(0xaa7090,0xaa7090+menuSlots().size).contentEquals(menuSlots())&&
            b.copyOfRange(0xaa73b0,0xaa73b0+settingsSlot().size).contentEquals(settingsSlot())&&
            b.copyOfRange(0xaa7000,0xaa7000+wrapper().size).contentEquals(wrapper())&&
            b.copyOfRange(0xaa7100,0xaa7100+probe().size).contentEquals(probe())&&
            b.copyOfRange(0xaa7400,0xaa7400+capture().size).contentEquals(capture())
    }
    /** Only called after the branding finalizer has verified its full input hash. */
    fun supportsUnbranded(b: ByteArray)=hash(b) in supported
    fun applyVerifiedBranding(b: ByteArray){apply(b,true)}
    fun applyUnbranded(b: ByteArray){apply(b,false)}
    private fun apply(b: ByteArray,brandingVerified: Boolean){
        if(installed(b))return
        if(!brandingVerified&&hash(b) !in supported)throw PatchException("futatabi: unsupported image NG AOT hash")
        if(b.size!=0xab03a0)throw PatchException("futatabi: image NG ELF length")
        val e=layout(b)
        // ELF64, exact program header layout and original RX/RW segments.
        if(e.getLong(32)!=64L||e.getShort(54).toInt()!=56||e.getShort(56).toInt()!=7||
            e.getInt(0xb0)!=1||e.getInt(0xb4)!=5||e.getLong(0xb8)!=0x420000L||e.getLong(0xc0)!=0x420000L||
            e.getLong(0xd0)!=e.getLong(0xd8)||e.getLong(0xd0)>0x687000L||
            e.getLong(0xe0)!=0x10000L||e.getInt(0xe8)!=1||e.getInt(0xec)!=6||
            e.getLong(0xf0)!=0xab0000L||e.getLong(0xf8)!=0xab0000L||
            e.getLong(0x108)!=0x80L||e.getLong(0x110)!=0x80L||e.getLong(0x118)!=0x10000L)
            throw PatchException("futatabi: unsupported image NG ELF layout")
        val expected=mapOf(0x73786c to "ef031daafd79c1a8c0035fd6",
            0x873880 to "01b040b8",0x873958 to "01b040b8",0x873af4 to "810080d2",
            0x873e94 to "820180d2",0x873ed4 to "614372f9",0x873eec to "800180d2",
            0x8ea1c4 to "020380d2",0x8ea7b4 to "614372f9",0x8ea7cc to "000380d2")
        for((at,s) in expected){val x=hex(s);if(!b.copyOfRange(at,at+x.size).contentEquals(x))
            throw PatchException("futatabi: image NG instruction mismatch at ${at.toString(16)}")}
        if(b.copyOfRange(0xaa7000,0xaa7800).any{it!=0.toByte()})
            throw PatchException("futatabi: image NG executable padding not empty")
        wrapper().copyInto(b,0xaa7000);probe().copyInto(b,0xaa7100);capture().copyInto(b,0xaa7400)
        menuSlots().copyInto(b,0xaa7090);settingsSlot().copyInto(b,0xaa73b0)
        for((s,t) in hooks)e.putInt(s,branch(s,t))
        for((s,v) in lengths)e.putInt(s,v)
        e.putLong(0xd0,0x687800L);e.putLong(0xd8,0x687800L);e.putLong(0x110,0x20000L)
        if(!installed(b))throw PatchException("futatabi: image NG output verification failed")
    }
}
private val imageNgNativeResources=rawResourcePatch {
    dependsOn(arm64TargetGuard)
    execute {
        if(ImageNgAot.nativePath in listApkEntries("assets/"))
            throw PatchException("futatabi: image NG native library already present")
        val native=get(ImageNgAot.nativePath,copy=false)
        native.parentFile.mkdirs()
        native.writeBytes(ImageNgAot.nativeBytes())
    }
    finalize {
        val lib=get(ImageNgAot.libPath)
        val bytes=lib.readBytes()
        if(!ImageNgAot.installed(bytes)){
            ImageNgAot.applyUnbranded(bytes)
            val stamp=Files.getLastModifiedTime(lib.toPath())
            lib.writeBytes(bytes)
            if(Files.getLastModifiedTime(lib.toPath())==stamp)
                Files.setLastModifiedTime(lib.toPath(),FileTime.fromMillis(stamp.toMillis()+2000))
        }
    }
}
private val imageNgManifest=resourcePatch {
    dependsOn(imageNgNativeResources)
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest=doc.documentElement
            val app=manifest.getElementsByTagName("application").item(0) as Element
            val p=doc.createElement("provider")
            p.setAttribute("android:name","dev.rikunode.futatabi.imageng.ImageNgRuntimeProvider")
            p.setAttribute("android:authorities",manifest.getAttribute("package")+".futatabi.imageng")
            p.setAttribute("android:exported","false")
            p.setAttribute("android:initOrder","103")
            app.appendChild(p)
        }
    }
}
@Suppress("unused")
val imageNgPatch=bytecodePatch(
    name="Image NG (experimental)",
    description="Enable this patch explicitly (OFF by default) / 要有効化。画像NG登録・管理をカタログとピックアップ・NG管理に追加。Android 10+, ARM64. Manual refresh may be required.",
    default=false,
){
    compatibleWith(Compatibility(
        name="futatter",packageName="com.Nanasaki.ftutter",apkFileType=ApkFileType.APK,
        targets=listOf(AppTarget(version="3.1.1",versionCodes=mapOf(app.morphe.patcher.patch.SupportedAbi.ARM64_V8A to 65))),
    ))
    dependsOn(imageNgManifest)
    extendWith("extensions/futatter.mpe")
    execute {}
}
