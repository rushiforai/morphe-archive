.class public final Liwt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lixg;


# static fields
.field public static final a:J

.field public static final d:Ladno;

.field public static final e:Lfhf;


# instance fields
.field public final b:Lacxh;

.field public final c:J

.field private final f:Ladci;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lfhf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Liwt;->e:Lfhf;

    .line 7
    .line 8
    sget v0, Ladba;->b:I

    .line 9
    .line 10
    const/4 v0, 0x3

    .line 11
    sget-object v1, Ladbc;->d:Ladbc;

    .line 12
    .line 13
    invoke-static {v0, v1}, Lacyo;->M(ILadbc;)J

    .line 14
    .line 15
    .line 16
    move-result-wide v0

    .line 17
    sput-wide v0, Liwt;->a:J

    .line 18
    .line 19
    new-instance v0, Ladno;

    .line 20
    .line 21
    invoke-direct {v0}, Ladno;-><init>()V

    .line 22
    .line 23
    .line 24
    sput-object v0, Liwt;->d:Ladno;

    .line 25
    .line 26
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 4

    .line 1
    const-string v0, "appContext"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p1}, Lnyw;->b(Landroid/content/Context;)Lacwc;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    new-instance v0, Lcti;

    .line 11
    .line 12
    const/16 v1, 0xe

    .line 13
    .line 14
    invoke-direct {v0, v1}, Lcti;-><init>(I)V

    .line 15
    .line 16
    .line 17
    sget-wide v1, Liwt;->a:J

    .line 18
    .line 19
    const-string v3, "coroutineContext"

    .line 20
    .line 21
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 25
    .line 26
    .line 27
    iput-object v0, p0, Liwt;->b:Lacxh;

    .line 28
    .line 29
    iput-wide v1, p0, Liwt;->c:J

    .line 30
    .line 31
    new-instance v0, Ladfb;

    .line 32
    .line 33
    const/4 v1, 0x0

    .line 34
    invoke-direct {v0, v1}, Laddu;-><init>(Ladds;)V

    .line 35
    .line 36
    .line 37
    invoke-interface {p1, v0}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    invoke-static {p1}, Ladcl;->g(Lacwc;)Ladci;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    iput-object p1, p0, Liwt;->f:Ladci;

    .line 46
    .line 47
    return-void
.end method


# virtual methods
.method public final a(Landroid/content/Context;Ljava/util/Set;)Lycb;
    .locals 9

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v1, "AceProber.probeAceAsync"

    .line 7
    .line 8
    invoke-static {v1}, Lrxk;->a(Ljava/lang/String;)I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    :try_start_0
    iget-object v0, p0, Liwt;->f:Ladci;

    .line 13
    .line 14
    new-instance v3, Laeq;

    .line 15
    .line 16
    const/4 v7, 0x0

    .line 17
    const/4 v8, 0x7

    .line 18
    move-object v4, p0

    .line 19
    move-object v5, p1

    .line 20
    move-object v6, p2

    .line 21
    invoke-direct/range {v3 .. v8}, Laeq;-><init>(Liwt;Landroid/content/Context;Ljava/util/Set;Lacvx;I)V

    .line 22
    .line 23
    .line 24
    const/4 p0, 0x0

    .line 25
    const/4 p1, 0x3

    .line 26
    invoke-static {v0, p0, v3, p1}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    new-instance p1, Liwu;

    .line 31
    .line 32
    const/4 p2, 0x1

    .line 33
    invoke-direct {p1, v2, p2}, Liwu;-><init>(II)V

    .line 34
    .line 35
    .line 36
    new-instance p2, Lcss;

    .line 37
    .line 38
    const/4 v0, 0x5

    .line 39
    invoke-direct {p2, v0}, Lcss;-><init>(I)V

    .line 40
    .line 41
    .line 42
    invoke-interface {p0, p1, p2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 43
    .line 44
    .line 45
    return-object p0

    .line 46
    :catchall_0
    move-exception v0

    .line 47
    move-object p0, v0

    .line 48
    invoke-static {v1, v2}, Lrxk;->c(Ljava/lang/String;I)V

    .line 49
    .line 50
    .line 51
    throw p0
.end method

.method public final b()V
    .locals 1

    .line 1
    iget-object p0, p0, Liwt;->f:Ladci;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-static {p0, v0}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method
