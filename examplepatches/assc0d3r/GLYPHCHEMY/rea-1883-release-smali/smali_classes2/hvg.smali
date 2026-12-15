.class public final Lhvg;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lhvg;

.field public static final b:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lhvg;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lhvg;->a:Lhvg;

    .line 7
    .line 8
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/accesspoint/RemoteJarvisAccessPointUtil"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lhvg;->b:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public static final a(Lrmn;Lqhw;Lmvg;)Lrmo;
    .locals 1

    .line 1
    const-string v0, "metrics"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    invoke-static {p0, p1, p2, v0}, Lhvg;->b(Lrmn;Lqhw;Lmvg;I)Lrmo;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public static final b(Lrmn;Lqhw;Lmvg;I)Lrmo;
    .locals 9

    .line 1
    const-string v0, "metrics"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "position"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sget-object v0, Lmvg;->f:Lmvg;

    .line 12
    .line 13
    if-ne p2, v0, :cond_0

    .line 14
    .line 15
    sget-object v0, Lxtw;->y:Lxtw;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    sget-object v0, Lxtw;->x:Lxtw;

    .line 19
    .line 20
    :goto_0
    new-instance v1, Lrmo;

    .line 21
    .line 22
    new-instance v2, Lhvf;

    .line 23
    .line 24
    invoke-direct {v2, p0, v0, p1, p2}, Lhvf;-><init>(Lrmn;Lxtw;Lqhw;Lmvg;)V

    .line 25
    .line 26
    .line 27
    new-instance v6, Lext;

    .line 28
    .line 29
    const/16 p0, 0xe

    .line 30
    .line 31
    invoke-direct {v6, p0}, Lext;-><init>(I)V

    .line 32
    .line 33
    .line 34
    new-instance v8, Lext;

    .line 35
    .line 36
    const/16 p0, 0xf

    .line 37
    .line 38
    invoke-direct {v8, p0}, Lext;-><init>(I)V

    .line 39
    .line 40
    .line 41
    move-object v7, v6

    .line 42
    move-object v3, p1

    .line 43
    move-object v4, p2

    .line 44
    move v5, p3

    .line 45
    invoke-direct/range {v1 .. v8}, Lrmo;-><init>(Lrmn;Lqhw;Lmvg;ILacxs;Lacxs;Lacxs;)V

    .line 46
    .line 47
    .line 48
    return-object v1
.end method
