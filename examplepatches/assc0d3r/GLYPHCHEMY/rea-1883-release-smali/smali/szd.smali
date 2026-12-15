.class public final Lszd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# instance fields
.field public final a:Ladjd;

.field public final b:Luci;

.field private final c:Ladci;

.field private final d:Lsnt;


# direct methods
.method public constructor <init>(Luci;Ladci;)V
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "keyboardStateManager"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p2, :cond_1

    .line 9
    .line 10
    const-string v0, "lightweightScope"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Lszd;->b:Luci;

    .line 19
    .line 20
    iput-object p2, p0, Lszd;->c:Ladci;

    .line 21
    .line 22
    sget-object p1, Lszc;->a:Lszc;

    .line 23
    .line 24
    invoke-static {p1}, Ladje;->a(Ljava/lang/Object;)Ladjd;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    iput-object p1, p0, Lszd;->a:Ladjd;

    .line 29
    .line 30
    new-instance p2, Lsnt;

    .line 31
    .line 32
    invoke-direct {p2}, Lsnt;-><init>()V

    .line 33
    .line 34
    .line 35
    iput-object p2, p0, Lszd;->d:Lsnt;

    .line 36
    .line 37
    new-instance p0, Lsnu;

    .line 38
    .line 39
    const/4 v0, 0x0

    .line 40
    const/4 v1, 0x0

    .line 41
    invoke-direct {p0, p1, p2, v0, v1}, Lsnu;-><init>(Ladhd;Lsnt;Lacvx;I)V

    .line 42
    .line 43
    .line 44
    new-instance p1, Ladgz;

    .line 45
    .line 46
    invoke-direct {p1, p0}, Ladgz;-><init>(Lacxw;)V

    .line 47
    .line 48
    .line 49
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 4

    .line 1
    new-instance v0, Lbtr;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/16 v2, 0xb

    .line 5
    .line 6
    invoke-direct {v0, p0, v1, v2}, Lbtr;-><init>(Lszd;Lacvx;I)V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lszd;->c:Ladci;

    .line 10
    .line 11
    sget-object v1, Lacwd;->a:Lacwd;

    .line 12
    .line 13
    if-nez p0, :cond_0

    .line 14
    .line 15
    const-string v2, "<this>"

    .line 16
    .line 17
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    const/4 v2, 0x1

    .line 21
    invoke-static {p0, v1, v2, v0}, Lacyz;->s(Ladci;Lacwc;ILacxw;)Lycb;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    new-instance v0, Lspc;

    .line 26
    .line 27
    const/16 v1, 0xe

    .line 28
    .line 29
    invoke-direct {v0, v1}, Lspc;-><init>(I)V

    .line 30
    .line 31
    .line 32
    sget-object v1, Lyav;->a:Lyav;

    .line 33
    .line 34
    sget v2, Lwnx;->a:I

    .line 35
    .line 36
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    new-instance v3, Lwnv;

    .line 41
    .line 42
    invoke-direct {v3, v2, v0}, Lwnv;-><init>(Lwnp;Lwqz;)V

    .line 43
    .line 44
    .line 45
    sget v0, Lyab;->c:I

    .line 46
    .line 47
    new-instance v0, Lyaa;

    .line 48
    .line 49
    invoke-direct {v0, p0, v3}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 50
    .line 51
    .line 52
    invoke-static {v1, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    invoke-interface {p0, v0, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 57
    .line 58
    .line 59
    return-object v0
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Lszd;->d:Lsnt;

    .line 2
    .line 3
    invoke-virtual {p0}, Lsnt;->close()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
