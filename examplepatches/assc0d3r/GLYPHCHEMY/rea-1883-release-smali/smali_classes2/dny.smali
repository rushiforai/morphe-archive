.class public final Ldny;
.super Ldob;
.source "PG"


# instance fields
.field private final a:Landroid/view/SurfaceControlViewHost$SurfacePackage;


# direct methods
.method public constructor <init>(Landroid/view/SurfaceControlViewHost$SurfacePackage;)V
    .locals 1

    .line 1
    const-string v0, "surfacePackage"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x2

    .line 7
    invoke-direct {p0, v0}, Ldob;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Ldny;->a:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a()Landroid/view/SurfaceControlViewHost$SurfacePackage;
    .locals 0

    .line 1
    iget-object p0, p0, Ldny;->a:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 2
    .line 3
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Ldny;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Ldny;

    .line 10
    .line 11
    iget-object p0, p0, Ldny;->a:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 12
    .line 13
    iget-object p1, p1, Ldny;->a:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 14
    .line 15
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-nez p0, :cond_1

    .line 20
    .line 21
    :cond_0
    move v0, v2

    .line 22
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Ldny;->a:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 2
    .line 3
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControlViewHost$SurfacePackage;)I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
