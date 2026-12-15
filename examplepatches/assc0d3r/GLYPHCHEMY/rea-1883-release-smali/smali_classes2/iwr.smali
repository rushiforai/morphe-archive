.class final Liwr;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxx;


# direct methods
.method public constructor <init>(Lacvx;)V
    .locals 1

    .line 1
    const/4 v0, 0x3

    .line 2
    invoke-direct {p0, v0, p1}, Lacws;-><init>(ILacvx;)V

    .line 3
    .line 4
    .line 5
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ldlv;

    .line 2
    .line 3
    invoke-static {p2}, La$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 4
    .line 5
    .line 6
    check-cast p3, Lacvx;

    .line 7
    .line 8
    new-instance p0, Liwr;

    .line 9
    .line 10
    invoke-direct {p0, p3}, Liwr;-><init>(Lacvx;)V

    .line 11
    .line 12
    .line 13
    sget-object p1, Lactx;->a:Lactx;

    .line 14
    .line 15
    invoke-virtual {p0, p1}, Liwr;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    new-instance p0, Liwq;

    .line 5
    .line 6
    invoke-direct {p0}, Liwq;-><init>()V

    .line 7
    .line 8
    .line 9
    throw p0
.end method
