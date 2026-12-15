package app.pcx.patches

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

/** Coil ImageRequest.Builder.build() (A6.i.a()): the one place every image request of the app is made (Compose AsyncImage and views alike). */
internal object ImageRequestBuildFingerprint : Fingerprint(
    definingClass = "LA6/i;",
    name = "a",
    returnType = "LA6/k;",
    custom = { m: Method, _: ClassDef -> m.parameterTypes.isEmpty() },
)

/** Coil EngineInterceptor.key(request, data, options, eventListener) (rw.w.b): the memory cache key, built from the keyer's string. */
internal object ImageMemoryKeyFingerprint : Fingerprint(
    definingClass = "Lrw/w;",
    name = "b",
    returnType = "Ly6/a;",
    custom = { m: Method, _: ClassDef -> m.parameterTypes.size == 4 && m.parameterTypes[0] == "LA6/k;" },
)

/** Coil BitmapFactoryDecoder.decode lambda (i0.D0.invoke(), case 6 of its switch): BitmapFactory.decodeStream, optional rotation, BitmapDrawable, DecodeResult. */
internal object ImageDecodeFingerprint : Fingerprint(
    definingClass = "Li0/D0;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    custom = { m: Method, _: ClassDef -> m.parameterTypes.isEmpty() && m.instructionList().any { it.methodRef()?.name == "decodeStream" } },
)

/** bm.a getter d(PcxColorV2): the hard-coded brand red #ee3124 of the app's own Compose buttons and bars. */
internal object BrandRedGetterFingerprint : Fingerprint(
    definingClass = "Lbm/a;",
    name = "d",
    returnType = "J",
    custom = { m: Method, _: ClassDef -> m.parameterTypes.size == 1 && m.parameterTypes[0] == "Lcom/loblaw/sdui/sdk/theme/generated/pcx/PcxColorV2;" },
)
