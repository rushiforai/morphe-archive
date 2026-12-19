package app.morphe.patches.mojepmdp.location

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.toInstructions
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.writer.builder.DexBuilder
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.smali.LexerErrorInterface
import com.android.tools.smali.smali.smaliFlexLexer
import com.android.tools.smali.smali.smaliParser
import com.android.tools.smali.smali.smaliTreeWalker
import org.antlr.runtime.CommonTokenStream
import org.antlr.runtime.TokenSource
import org.antlr.runtime.tree.CommonTreeNodeStream
import java.io.ByteArrayInputStream
import java.io.StringReader

// Raw smali source for the one new class this patch needs. See
// smali_patches/NativeLocation.smali.new for the confirmed-working, on-device-tested
// copy of this exact class -- this string must stay identical to it.
//
// It plugs into com.patloew.rxlocation (vendored, un-obfuscated package name) as a
// drop-in android.location.LocationManager-backed implementation of the three
// interfaces FusedLocation.a() currently wires up via Google's old GoogleApiClient
// path: Lh8/f; (RxJava3's FlowableOnSubscribe, renamed by R8), Lm8/f; (Cancellable,
// renamed), and the real android.location.LocationListener.
private val NATIVE_LOCATION_SMALI = """
.class Lcom/patloew/rxlocation/NativeLocation;
.super Ljava/lang/Object;
.source "NativeLocation.java"

# interfaces
.implements Lh8/f;
.implements Landroid/location/LocationListener;
.implements Lm8/f;


# instance fields
.field private final a:Landroid/location/LocationManager;

.field private b:Lh8/e;


# direct methods
.method constructor <init>(Landroid/content/Context;)V
    .locals 1

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string v0, "location"

    invoke-virtual {p1, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/location/LocationManager;

    iput-object v0, p0, Lcom/patloew/rxlocation/NativeLocation;->a:Landroid/location/LocationManager;

    return-void
.end method


# virtual methods

# Lh8/f;->a(Lh8/e;)V -- FlowableOnSubscribe.subscribe(FlowableEmitter<Location>)
.method public a(Lh8/e;)V
    .locals 8
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Lh8/e<",
            "Landroid/location/Location;",
            ">;)V"
        }
    .end annotation

    iput-object p1, p0, Lcom/patloew/rxlocation/NativeLocation;->b:Lh8/e;

    invoke-interface {p1, p0}, Lh8/e;->b(Lm8/f;)V

    iget-object v0, p0, Lcom/patloew/rxlocation/NativeLocation;->a:Landroid/location/LocationManager;

    :try_start_0
    const-string v1, "gps"

    const-wide/16 v2, 0x0

    const/4 v4, 0x0

    move-object v5, p0

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v6

    invoke-virtual/range {v0 .. v6}, Landroid/location/LocationManager;->requestLocationUpdates(Ljava/lang/String;JFLandroid/location/LocationListener;Landroid/os/Looper;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception v1

    :goto_0
    :try_start_1
    const-string v1, "network"

    const-wide/16 v2, 0x0

    const/4 v4, 0x0

    move-object v5, p0

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v6

    invoke-virtual/range {v0 .. v6}, Landroid/location/LocationManager;->requestLocationUpdates(Ljava/lang/String;JFLandroid/location/LocationListener;Landroid/os/Looper;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    goto :goto_1

    :catch_1
    move-exception v1

    :goto_1
    const-string v1, "gps"

    invoke-virtual {v0, v1}, Landroid/location/LocationManager;->getLastKnownLocation(Ljava/lang/String;)Landroid/location/Location;

    move-result-object v7

    if-nez v7, :cond_0

    const-string v1, "network"

    invoke-virtual {v0, v1}, Landroid/location/LocationManager;->getLastKnownLocation(Ljava/lang/String;)Landroid/location/Location;

    move-result-object v7

    :cond_0
    if-eqz v7, :cond_1

    invoke-interface {p1, v7}, Lh8/c;->c(Ljava/lang/Object;)V

    :cond_1
    return-void
.end method

.method public onLocationChanged(Landroid/location/Location;)V
    .locals 1

    iget-object v0, p0, Lcom/patloew/rxlocation/NativeLocation;->b:Lh8/e;

    if-eqz v0, :cond_0

    invoke-interface {v0, p1}, Lh8/c;->c(Ljava/lang/Object;)V

    :cond_0
    return-void
.end method

.method public onProviderDisabled(Ljava/lang/String;)V
    .locals 0

    return-void
.end method

.method public onProviderEnabled(Ljava/lang/String;)V
    .locals 0

    return-void
.end method

.method public onStatusChanged(Ljava/lang/String;ILandroid/os/Bundle;)V
    .locals 0

    return-void
.end method

# Lm8/f;->cancel()V -- Cancellable, invoked by FlowableEmitter on dispose
.method public cancel()V
    .locals 1

    :try_start_0
    iget-object v0, p0, Lcom/patloew/rxlocation/NativeLocation;->a:Landroid/location/LocationManager;

    invoke-virtual {v0, p0}, Landroid/location/LocationManager;->removeUpdates(Landroid/location/LocationListener;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-void
.end method
""".trimIndent()

// Assembles NATIVE_LOCATION_SMALI into a one-class .dex in memory, to merge into the
// patched app as an extension (see extendWith() below). This patcher version has no
// public API to add a whole new ClassDef directly -- only to merge a precompiled
// extension dex before the patch's execute block runs -- so this uses the same
// lexer/parser/tree-walker pipeline morphe-patcher's own InlineSmaliCompiler uses
// internally for compiling smali text.
private fun assembleNativeLocationDex(): ByteArray {
    val dexBuilder = DexBuilder(Opcodes.getDefault())

    val lexer: LexerErrorInterface = smaliFlexLexer(StringReader(NATIVE_LOCATION_SMALI), 15)
    val tokens = CommonTokenStream(lexer as TokenSource)
    val parser = smaliParser(tokens)
    val result = parser.smali_file()
    check(parser.numberOfSyntaxErrors == 0 && lexer.numberOfSyntaxErrors == 0) {
        "Could not parse NativeLocation.smali"
    }

    val treeStream = CommonTreeNodeStream(result.tree)
    treeStream.tokenStream = tokens
    val dexGen = smaliTreeWalker(treeStream)
    dexGen.setDexBuilder(dexBuilder)
    dexGen.smali_file()
    check(dexGen.numberOfSyntaxErrors == 0) { "Could not compile NativeLocation.smali" }

    val dataStore = MemoryDataStore()
    dexBuilder.writeTo(dataStore)
    return dataStore.buffer
}

val nativeLocationPatch = bytecodePatch(
    name = "Use Android location instead of Google Play Services",
    description = "Replaces the app's vendored RxLocation library (which wraps Google " +
        "Play Services' old GoogleApiClient-based Fused Location Provider) with a " +
        "drop-in implementation backed by the system android.location.LocationManager " +
        "(GPS + network providers). Used by the connection/stop/departure search " +
        "screens to prefill the user's current location -- works without Play " +
        "Services installed, at the cost of being less precise than the fused " +
        "provider.",
    default = true
) {
    compatibleWith(
        Compatibility(
            packageName = "cz.programm.dpmp.mojepmdp",
            name = "Moje PMDP",
            targets = listOf(AppTarget(version = "1.0.175"))
        )
    )

    // Merges the new NativeLocation class in before execute{} below runs.
    extendWith {
        ByteArrayInputStream(assembleNativeLocationDex())
    }

    execute {
        // The CONFIRMED-WORKING version of this exact change is also available as a raw
        // smali patch: apply smali_patches/native-location-provider.patch to
        // com/patloew/rxlocation/b.smali and drop in smali_patches/NativeLocation.smali.new
        // as com/patloew/rxlocation/NativeLocation.smali, then rebuild with apktool. That
        // round-tripped cleanly through apktool's smali assembler and disassembler
        // (3.0.3) -- see the repo README for the full verification notes.

        // ── Rewrite FusedLocation.a(LocationRequest) to use it ───────────────────────
        //
        // com/patloew/rxlocation/b.smali ("FusedLocation.java") is the single
        // chokepoint: all three app presenters that use location (ConnectionSearch,
        // StopsAutocomplete, DeparturesSearch) call exactly
        // `rxLocation.fusedLocation().a(locationRequest)` and nothing else in the
        // GMS location surface. Replacing this one method's body means none of the
        // three call sites need to change at all.
        mutableClassDefByOrNull("Lcom/patloew/rxlocation/b;")?.let { clazz ->
            clazz.methods.firstOrNull {
                it.name == "a" && it.parameterTypes.size == 1 &&
                    it.returnType == "Lh8/j;"
            }?.let { method ->
                val impl = method.implementation ?: return@let
                val count = impl.instructions.size
                impl.removeInstructions(0, count)
                impl.addInstructions(
                    0,
                    """
                        iget-object v0, p0, Lcom/patloew/rxlocation/b;->a:Lcom/patloew/rxlocation/g;
                        iget-object v0, v0, Lcom/patloew/rxlocation/g;->a:Landroid/content/Context;
                        new-instance v1, Lcom/patloew/rxlocation/NativeLocation;
                        invoke-direct {v1, v0}, Lcom/patloew/rxlocation/NativeLocation;-><init>(Landroid/content/Context;)V
                        sget-object v2, Lh8/a;->m:Lh8/a;
                        invoke-static {v1, v2}, Lh8/d;->j(Lh8/f;Lh8/a;)Lh8/d;
                        move-result-object v3
                        invoke-virtual {v3}, Lh8/d;->r()Lh8/j;
                        move-result-object v3
                        return-object v3
                    """.trimIndent().toInstructions(method)
                )
            }
        }
    }
}
