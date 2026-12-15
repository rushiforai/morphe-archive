.class public final Lhdt;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Lomh;

.field public static final synthetic b:I


# instance fields
.field private final c:Lqhw;

.field private final d:Lluk;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "enable_sticker_share_usage_histogram"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lhdt;->a:Lomh;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/util/concurrent/Executor;Lqhw;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lhdo;->a:Lhdo;

    .line 5
    .line 6
    sget-object v1, Lnzx;->a:Lxhg;

    .line 7
    .line 8
    new-instance v1, Lnzv;

    .line 9
    .line 10
    const-string v2, "protodatastore"

    .line 11
    .line 12
    const-string v3, "ExpressionUsageHistogram.pb"

    .line 13
    .line 14
    invoke-direct {v1, p1, v2, v3, v0}, Lnzv;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Laayi;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v1, p2}, Lnzv;->b(Ljava/util/concurrent/Executor;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v1}, Lnzv;->c()Lluk;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    iput-object p1, p0, Lhdt;->d:Lluk;

    .line 25
    .line 26
    iput-object p3, p0, Lhdt;->c:Lqhw;

    .line 27
    .line 28
    return-void
.end method


# virtual methods
.method public final varargs a([Lhdn;)Lorm;
    .locals 4

    .line 1
    sget-object v0, Lhdt;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-object v0, p0, Lhdt;->c:Lqhw;

    .line 22
    .line 23
    sget-object v1, Lgyr;->t:Lgyr;

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lqhw;->e(Lqif;)Lqib;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 34
    .line 35
    .line 36
    move-result-wide v1

    .line 37
    iget-object p0, p0, Lhdt;->d:Lluk;

    .line 38
    .line 39
    new-instance v3, Lhds;

    .line 40
    .line 41
    invoke-direct {v3, p1, v1, v2}, Lhds;-><init>([Lhdn;J)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0, v3}, Lluk;->i(Lbms;)Lycb;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    invoke-static {p0}, Lorm;->i(Lycb;)Lorm;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    invoke-virtual {p0}, Lorm;->r()Lorm;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    new-instance p1, Lghc;

    .line 60
    .line 61
    const/16 v1, 0x14

    .line 62
    .line 63
    invoke-direct {p1, v0, v1}, Lghc;-><init>(Ljava/lang/Object;I)V

    .line 64
    .line 65
    .line 66
    sget-object v0, Lyav;->a:Lyav;

    .line 67
    .line 68
    invoke-virtual {p0, p1, v0}, Lybk;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 69
    .line 70
    .line 71
    :goto_0
    return-object p0
.end method
