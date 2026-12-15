.class public final Lkvy;
.super Leml;
.source "PG"

# interfaces
.implements Landroid/os/IInterface;


# instance fields
.field private final a:Ljava/util/concurrent/atomic/AtomicReference;


# direct methods
.method public constructor <init>(Lyld;)V
    .locals 1

    .line 1
    const-string v0, "com.google.android.apps.miphone.astrea.supericon.aidl.ISuperIconSurfacePackageResultCallback"

    .line 2
    .line 3
    invoke-direct {p0, v0}, Leml;-><init>(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 7
    .line 8
    invoke-direct {v0, p1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lkvy;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method protected final B(ILandroid/os/Parcel;Landroid/os/Parcel;)Z
    .locals 2

    .line 1
    const/4 p3, 0x1

    .line 2
    if-ne p1, p3, :cond_1

    .line 3
    .line 4
    invoke-static {}, La$$ExternalSyntheticApiModelOutline0;->m()Landroid/os/Parcelable$Creator;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    invoke-static {p2, p1}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 17
    .line 18
    .line 19
    const-string p2, "result"

    .line 20
    .line 21
    invoke-static {p1, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0}, Lkvy;->b()Lyld;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    if-eqz p0, :cond_0

    .line 29
    .line 30
    const-string p2, "surfacePackage"

    .line 31
    .line 32
    invoke-static {p1, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    iget-object p2, p0, Lyld;->a:Ljava/lang/Object;

    .line 36
    .line 37
    iget-object p0, p0, Lyld;->b:Ljava/lang/Object;

    .line 38
    .line 39
    sget-object v0, Lnqi;->a:Lnqi;

    .line 40
    .line 41
    new-instance v1, Ltqs;

    .line 42
    .line 43
    check-cast p0, Ltqv;

    .line 44
    .line 45
    check-cast p2, Landroid/view/SurfaceView;

    .line 46
    .line 47
    invoke-direct {v1, p2, p1, p0}, Ltqs;-><init>(Landroid/view/SurfaceView;Landroid/view/SurfaceControlViewHost$SurfacePackage;Ltqv;)V

    .line 48
    .line 49
    .line 50
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 55
    .line 56
    const/16 p2, 0x1e

    .line 57
    .line 58
    if-lt p0, p2, :cond_2

    .line 59
    .line 60
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControlViewHost$SurfacePackage;)V

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_1
    const/4 p3, 0x0

    .line 65
    :cond_2
    :goto_0
    return p3
.end method

.method public final b()Lyld;
    .locals 1

    .line 1
    iget-object p0, p0, Lkvy;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lyld;

    .line 9
    .line 10
    return-object p0
.end method
